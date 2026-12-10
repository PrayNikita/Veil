package io.github.praynikita.veil.core.features.impl.experiments

import io.github.praynikita.veil.core.features.Feature
import io.github.praynikita.veil.core.util.hook.HookStage
import io.github.praynikita.veil.core.util.hook.hook
import io.github.praynikita.veil.mapper.impl.BCryptClassMapper

class MeoPasscodeBypass : Feature("Meo Passcode Bypass") {
    override fun init() {
        if (!context.config.experimental.meoPasscodeBypass.get()) return

        onNextActivityCreate(defer = true) {
            context.mappings.useMapper(BCryptClassMapper::class) {
                classReference.get()?.hook(
                    hashMethod.get()!!,
                    HookStage.BEFORE,
                ) { param ->
                    //set the hash to the result of the method
                    param.setResult(param.arg(1))
                }
            }
        }
    }
}