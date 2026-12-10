package io.github.praynikita.veil.core.event.events.impl

import io.github.praynikita.veil.core.event.events.AbstractHookEvent

class NativeUnaryCallEvent(
    val uri: String,
    var buffer: ByteArray
) : AbstractHookEvent()