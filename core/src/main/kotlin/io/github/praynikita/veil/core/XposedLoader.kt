package io.github.praynikita.veil.core

import android.app.Application
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.IXposedHookZygoteInit
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.callbacks.XC_LoadPackage
import io.github.praynikita.veil.common.BuildConfig
import io.github.praynikita.veil.common.Constants
import io.github.praynikita.veil.core.util.hook.HookStage
import io.github.praynikita.veil.core.util.hook.hook

class XposedLoader : IXposedHookLoadPackage, IXposedHookZygoteInit {
    override fun initZygote(startupParam: IXposedHookZygoteInit.StartupParam) = Unit

    override fun handleLoadPackage(param: XC_LoadPackage.LoadPackageParam) {
        if (param.packageName != Constants.SNAPCHAT_PACKAGE_NAME) return
        if (param.processName.contains(":")) return

        XposedBridge.log(
            "Loading Veil v${BuildConfig.VERSION_NAME}#${BuildConfig.GIT_HASH} (package: ${BuildConfig.APPLICATION_ID})"
        )
        Application::class.java.hook("attach", HookStage.BEFORE) { hookParam ->
            Veil().init(hookParam.arg(0))
        }
    }
}
