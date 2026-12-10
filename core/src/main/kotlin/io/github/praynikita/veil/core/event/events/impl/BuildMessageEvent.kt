package io.github.praynikita.veil.core.event.events.impl

import io.github.praynikita.veil.core.event.Event
import io.github.praynikita.veil.core.wrapper.impl.Message

class BuildMessageEvent(
    val message: Message
): Event()