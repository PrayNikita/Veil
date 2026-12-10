package io.github.praynikita.veil.mapper.impl

import io.github.praynikita.veil.mapper.AbstractClassMapper
import io.github.praynikita.veil.mapper.ext.getClassName

class PlatformPresenceActionWrapperMapper : AbstractClassMapper("PlatformPresenceActionWrapper") {
    val classReference = classReference("class")

    init {
        mapper {
            classes.firstOrNull { classDef ->
                classDef.fields.any { field ->
                    field.type == "Lcom/snap/presence/PlatformChatVisibleAction;"
                }
            }?.let { classReference.set(it.getClassName()) }
        }
    }
}
