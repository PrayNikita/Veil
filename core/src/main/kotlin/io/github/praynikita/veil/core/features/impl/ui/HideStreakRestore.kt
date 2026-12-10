package io.github.praynikita.veil.core.features.impl.ui

import io.github.praynikita.veil.core.features.Feature
import io.github.praynikita.veil.core.features.impl.messaging.Messaging
import io.github.praynikita.veil.core.util.dataBuilder
import io.github.praynikita.veil.core.util.hook.HookStage
import io.github.praynikita.veil.core.util.hook.hookConstructor
import io.github.praynikita.veil.core.util.ktx.getObjectField
import io.github.praynikita.veil.core.util.ktx.getObjectFieldOrNull
import io.github.praynikita.veil.core.util.ktx.setObjectField
import io.github.praynikita.veil.core.wrapper.impl.SnapUUID

class HideStreakRestore : Feature("HideStreakRestore") {
    override fun init() {
        if (!context.config.userInterface.hideStreakRestore.get()) return

        findClass("com.snapchat.client.messaging.FeedEntry").hookConstructor(HookStage.AFTER) { param ->
            val instance = param.thisObject<Any>()
            if (instance.getObjectFieldOrNull("mDisplayInfo")
                    ?.getObjectFieldOrNull("mFeedItem")
                    ?.getObjectFieldOrNull("mConversation")
                    ?.getObjectFieldOrNull("mState")
                    ?.toString() == "STREAK_RESTORE") {
                instance.getObjectFieldOrNull("mDisplayInfo")
                    ?.getObjectFieldOrNull("mFeedItem")
                    ?.setObjectField("mConversation", null)
                val conversationId = SnapUUID(instance.getObjectField("mConversationId")).toString()
                context.feature(Messaging::class).conversationManager?.dismissStreakRestore(
                    conversationId,
                    onError = {
                        context.log.error("Failed to dismiss streak restore: $it")
                    }, onSuccess = {
                        context.log.info("Dismissed streak restore for conversation $conversationId")
                    }
                )
            }
        }

        findClass("com.snapchat.client.messaging.StreakMetadata").hookConstructor(HookStage.AFTER) { param ->
            param.thisObject<Any>().dataBuilder {
                set("mExpiredStreak", null)
            }
        }
    }
}