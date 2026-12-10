package io.github.praynikita.veil.core.features.impl.messaging

import io.github.praynikita.veil.core.features.Feature
import io.github.praynikita.veil.core.util.hook.HookStage
import io.github.praynikita.veil.core.util.hook.hookConstructor
import io.github.praynikita.veil.core.util.ktx.getObjectField
import io.github.praynikita.veil.core.util.ktx.setEnumField

class DisableReplayInFF : Feature("DisableReplayInFF") {
    override fun init() {
        val state by context.config.messaging.disableReplayInFF

        onNextActivityCreate(defer = true) {
            findClass("com.snapchat.client.messaging.InteractionInfo")
                .hookConstructor(HookStage.AFTER, { state }) { param ->
                    val instance = param.thisObject<Any>()
                    if (instance.getObjectField("mLongPressActionState").toString() == "REQUEST_SNAP_REPLAY") {
                        instance.setEnumField("mLongPressActionState", "SHOW_CONVERSATION_ACTION_MENU")
                    }
                }
        }
    }
}