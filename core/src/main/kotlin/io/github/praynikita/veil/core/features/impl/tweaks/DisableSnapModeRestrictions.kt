package io.github.praynikita.veil.core.features.impl.tweaks

import io.github.praynikita.veil.core.features.Feature
import io.github.praynikita.veil.core.util.dataBuilder
import io.github.praynikita.veil.core.util.hook.HookStage
import io.github.praynikita.veil.core.util.hook.hookConstructor

class DisableSnapModeRestrictions: Feature("Disable Snap Mode Restrictions") {
    override fun init() {
        if (!context.config.messaging.disableSnapModeRestrictions.get()) return

        findClass("com.snapchat.client.messaging.SnapModeInfo").hookConstructor(HookStage.AFTER) { param ->
            param.thisObject<Any>().dataBuilder {
                set("mSelfDestructSnapDurationMs", null)
            }
        }
    }
}