package io.github.praynikita.veil.core.wrapper.impl.media.dash

import io.github.praynikita.veil.core.util.ktx.findFieldNamesByType
import io.github.praynikita.veil.core.util.ktx.getObjectField
import io.github.praynikita.veil.core.wrapper.AbstractWrapper

class LongformVideoPlaylistItem(obj: Any?) : AbstractWrapper(obj) {
    private val chapterListField by lazy {
        instanceNonNull().findFieldNamesByType(List::class.java).first()
    }
    val chapters: List<SnapChapter>
        get() = (instanceNonNull().getObjectField(chapterListField) as List<*>).map { SnapChapter(it) }
}
