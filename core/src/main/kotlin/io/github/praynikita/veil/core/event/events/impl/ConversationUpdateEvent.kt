package io.github.praynikita.veil.core.event.events.impl

import io.github.praynikita.veil.core.event.events.AbstractHookEvent
import io.github.praynikita.veil.core.wrapper.impl.Message

class ConversationUpdateEvent(
    val conversationId: String,
    val conversation: Any?,
    val messages: List<Message>
) : AbstractHookEvent()