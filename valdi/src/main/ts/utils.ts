export function dumpObject(obj: any, indent = 0) {
    if (typeof obj !== "object") return console.log(obj);
    let prefix = ""
    for (let i = 0; i < indent; i++) {
        prefix += "    ";
    }
    for (let key of Object.keys(obj)) {
        try {
            console.log(prefix, key, typeof obj[key], obj[key]);
            if (key == "renderer") continue
            if (typeof obj[key] === "object" && indent < 10) dumpObject(obj[key], indent + 1);
        } catch (e) {}
    }
}

type ProxyHandler = (target: any, thisArg: any, args: any[], newTarget?: any) => any;

const wrappedComponents = new WeakSet<object>();

export function proxyProperty(module: any, functionName: string, handler: ProxyHandler): boolean {
    if (!module || typeof module[functionName] !== "function") {
        console.warn("Function not found", functionName);
        return false;
    }
    try {
        module[functionName] = new Proxy(module[functionName], {
            apply: (target, thisArg, args) => handler(target, thisArg, args),
            construct: (target, args, newTarget) => handler(target, undefined, args, newTarget)
        });
        return true;
    } catch (e) {
        console.warn("Failed to wrap function", functionName, e);
        return false;
    }
}

export function interceptComponent(moduleName: string, className: string, functions: any) {
    const module = require(moduleName);
    const componentClass = module?.[className];
    if (typeof componentClass !== "function") {
        console.warn("Component not found", className, "in", moduleName);
        return;
    }
    if (wrappedComponents.has(componentClass)) {
        return;
    }

    proxyProperty(module, className, (target: any, thisArg: any, args: any[], newTarget?: any) => {
        let initProxy = functions["<init>"]
        let component: any;
        let constructed = false;

        const construct = (newArgs?: any[]) => {
            if (constructed) return;
            constructed = true;
            const finalArgs = newArgs || args;
            component = newTarget
                ? Reflect.construct(target, finalArgs, newTarget)
                : Reflect.apply(target, thisArg, finalArgs);
        };

        if (initProxy) {
            try {
                initProxy(args, construct);
            } catch (e) {
                console.error("Error in <init> hook for", className, e);
            }
            if (!constructed) construct();
        } else {
            construct();
        }

        if (component == null) return component;

        for (let funcName of Object.keys(functions)) {
            if (funcName == "<init>" || typeof component[funcName] !== "function") continue;
            proxyProperty(component, funcName, (method: any, methodThisArg: any, argumentsList: any[]) => {
                let result: any;
                let called = false;
                const callOriginal = (newArgs?: any[]) => {
                    if (called) return;
                    called = true;
                    result = Reflect.apply(method, methodThisArg, newArgs || argumentsList);
                };
                try {
                    functions[funcName](component, argumentsList, callOriginal);
                } catch (e) {
                    console.error("Error in", funcName, e);
                }
                if (!called) {
                    try {
                        callOriginal();
                    } catch (e) {
                        console.error("Error in fallback for", funcName, e);
                    }
                }
                return result;
            });
        }

        return component;
    });
    wrappedComponents.add(module[className]);
}
