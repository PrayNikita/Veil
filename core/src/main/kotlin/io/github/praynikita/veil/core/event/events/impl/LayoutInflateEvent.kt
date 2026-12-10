package io.github.praynikita.veil.core.event.events.impl

import android.view.View
import android.view.ViewGroup
import io.github.praynikita.veil.core.event.events.AbstractHookEvent

class LayoutInflateEvent(
    val layoutId: Int,
    val parent: ViewGroup?,
    val view: View?
) : AbstractHookEvent()