package io.github.praynikita.veil.core.features.impl.messaging

import io.github.praynikita.veil.common.data.MessagingRuleType
import io.github.praynikita.veil.core.features.MessagingRuleFeature
import io.github.praynikita.veil.core.util.hook.HookStage
import io.github.praynikita.veil.core.util.hook.hook
import io.github.praynikita.veil.core.wrapper.impl.SnapUUID

class HideTypingIndicator : MessagingRuleFeature("Hide Typing Indicator", MessagingRuleType.HIDE_TYPING_INDICATOR) {
    private val messaging: Messaging by lazy { context.feature(Messaging::class) }
    
    private fun shouldHideTypingIndicator(conversationId: String?): Boolean {
        return conversationId?.let { canUseRule(it) } ?: false
    }

    private fun currentConversationId(): String? {
        return messaging.openedConversationUUID?.toString()
    }

    override fun init() {
        runCatching {
            context.classCache.conversationManager.hook("sendTypingNotification", HookStage.BEFORE, { param ->
                val conversationId = currentConversationId() ?: param.argNullable<Any>(0)?.let {
                    runCatching { SnapUUID(it).toString() }.getOrNull()
                }
                shouldHideTypingIndicator(conversationId)
            }) {
                it.setResult(null)
            }
        }
    }
}
