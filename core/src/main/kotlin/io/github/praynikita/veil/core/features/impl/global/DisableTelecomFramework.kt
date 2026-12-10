package io.github.praynikita.veil.core.features.impl.global

import android.content.ContextWrapper
import io.github.praynikita.veil.core.features.Feature
import io.github.praynikita.veil.core.util.hook.HookStage
import io.github.praynikita.veil.core.util.hook.hook

class DisableTelecomFramework: Feature("Disable Telecom Framework") {
    override fun init() {
        if (!context.config.global.disableTelecomFramework.get() && !context.config.messaging.blockCalls.get()) return

        ContextWrapper::class.java.hook("getSystemService", HookStage.BEFORE) { param ->
            if (param.arg<Any>(0).toString() == "telecom") param.setResult(null)
        }
    }
}
