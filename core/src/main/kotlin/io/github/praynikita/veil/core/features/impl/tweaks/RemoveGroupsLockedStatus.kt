package io.github.praynikita.veil.core.features.impl.tweaks

import io.github.praynikita.veil.core.features.Feature
import io.github.praynikita.veil.core.util.dataBuilder
import io.github.praynikita.veil.core.util.hook.HookStage
import io.github.praynikita.veil.core.util.hook.hookConstructor

class RemoveGroupsLockedStatus : Feature("Remove Groups Locked Status") {
    override fun init() {
        if (!context.config.messaging.removeGroupsLockedStatus.get()) return
        onNextActivityCreate(defer = true) {
            context.classCache.conversation.hookConstructor(HookStage.AFTER) { param ->
                param.thisObject<Any>().dataBuilder {
                    set("mLockedState", "UNLOCKED")
                }
            }
        }
    }
}