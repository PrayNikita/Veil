import { defineModule } from "../types";
import { log } from "../imports";
import { interceptComponent, proxyProperty } from "../utils";

const SELECTION_LIMIT = 9999999;
const TAG = "[BypassCameraRoll]";

function warn(message: string, error?: any) {
    const suffix = error === undefined ? "" : `: ${error}`;
    try {
        log("warn", `${TAG} ${message}${suffix}`);
    } catch (e) {}
}

function applyPickerSelectionLimit(target: any): boolean {
    if (!target) return false;
    try {
        if (typeof target.m60491i === "function") {
            target.m60491i(SELECTION_LIMIT);
            return true;
        }
        if ("selectionLimit" in target) {
            target.selectionLimit = SELECTION_LIMIT;
            return true;
        }
    } catch (e) {
        warn("Failed to apply picker selection limit", e);
        return false;
    }
    warn("Picker selection limit setter not found (Snapchat update?)");
    return false;
}

export default defineModule({
    name: "Bypass Camera Roll Selection Limit",
    enabled: config => config.bypassCameraRollLimit,
    init() {
        try {
            interceptComponent(
                'memories_ui/src/clickhandlers/MultiSelectClickHandler',
                'MultiSelectClickHandler',
                {
                    "<init>": (args: any[], superCall: () => void) => {
                        try {
                            if (args?.[1]) {
                                args[1].selectionLimit = SELECTION_LIMIT;
                            } else {
                                warn("Unexpected MultiSelectClickHandler arguments, limit not overridden");
                            }
                        } catch (e) {
                            warn("Failed to override selectionLimit", e);
                        } finally {
                            superCall();
                        }
                    }
                }
            );
        } catch (e) {
            warn("Failed to hook MultiSelectClickHandler", e);
        }

        try {
            const { MemoriesPickerView } = require('memories/src/MemoriesPicker');
            proxyProperty(MemoriesPickerView, 'create', (target: any, thisArg: any, args: any[], newTarget?: any) => {
                const pickerConfig = args?.[1];
                const appliedBefore = applyPickerSelectionLimit(pickerConfig);
                const result = newTarget
                    ? Reflect.construct(target, args, newTarget)
                    : Reflect.apply(target, thisArg, args);
                if (appliedBefore) {
                    applyPickerSelectionLimit(pickerConfig);
                }
                return result;
            });
        } catch (e) {
            warn("Failed to hook MemoriesPickerView.create", e);
        }
    }
});
