package io.github.praynikita.veil.core.wrapper.impl.media.dash

import io.github.praynikita.veil.core.util.ktx.findFieldNamesByType
import io.github.praynikita.veil.core.util.ktx.getObjectField
import io.github.praynikita.veil.core.wrapper.AbstractWrapper

class SnapPlaylistItem (obj: Any?) : AbstractWrapper(obj) {
    private val longFields by lazy {
        instanceNonNull().findFieldNamesByType(Long::class.javaPrimitiveType ?: Long::class.java)
    }
    val snapId by lazy {
        instanceNonNull().getObjectField(longFields.first()) as Long
    }
}
