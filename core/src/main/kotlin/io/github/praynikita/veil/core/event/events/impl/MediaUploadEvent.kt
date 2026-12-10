package io.github.praynikita.veil.core.event.events.impl

import io.github.praynikita.veil.core.event.events.AbstractHookEvent
import io.github.praynikita.veil.core.wrapper.impl.MessageContent
import io.github.praynikita.veil.core.wrapper.impl.MessageDestinations

class MediaUploadEvent(
    val localMessageContent: MessageContent,
    val destinations: MessageDestinations,
    val callback: Any,
): AbstractHookEvent() {
    class MediaUploadResult(
        val messageContent: MessageContent
    )

    val mediaUploadCallbacks = mutableListOf<(MediaUploadResult) -> Unit>()

    fun onMediaUploaded(callback: (MediaUploadResult) -> Unit) {
        mediaUploadCallbacks.add(callback)
    }
}