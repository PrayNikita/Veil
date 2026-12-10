package io.github.praynikita.veil.mapper.impl

import io.github.praynikita.veil.mapper.AbstractClassMapper
import io.github.praynikita.veil.mapper.ext.getClassName

class ChatEventDispatcherMapper : AbstractClassMapper("ChatEventDispatcher")  {
    val classReference = classReference("class")

    init {
        mapper {
            for (clazz in classes) {
                if (clazz.methods.firstOrNull { it.name == "onChatItemDoubleClickEvent" } == null) continue
                classReference.set(clazz.getClassName())
                return@mapper
            }
        }
    }
}