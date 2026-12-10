package io.github.praynikita.veil.core.wrapper.impl.valdi

import io.github.praynikita.veil.core.Veil
import io.github.praynikita.veil.core.wrapper.AbstractWrapper

class ValdiViewNode(obj: Long) : AbstractWrapper(obj) {
    companion object {
        fun fromNode(viewNode: Any?): ValdiViewNode? {
            return (viewNode?.javaClass?.methods?.firstOrNull {
                it.name == "getNativeHandle"
            }?.invoke(viewNode) as? Long)?.let { ValdiViewNode(it) } ?: return null
        }
    }

    fun getAttribute(name: String): Any? {
        return Veil.classCache.nativeBridge?.methods?.firstOrNull {
            it.name == "getValueForAttribute"
        }?.invoke(null, instanceNonNull(), name)
    }

    fun setAttribute(name: String, value: Any) {
        Veil.classCache.nativeBridge?.methods?.firstOrNull {
            it.name == "setValueForAttribute"
        }?.invoke(null, instanceNonNull(), name, value, false)
    }

    fun getChildren(): List<ValdiViewNode> {
        val children = Veil.classCache.nativeBridge?.methods?.firstOrNull {
            it.name == "getRetainedViewNodeChildren"
        }?.invoke(null, instanceNonNull(), 1) as? LongArray ?: return emptyList()
        return children.map { ValdiViewNode(it) }
    }

    fun getClassName(): String {
        return Veil.classCache.nativeBridge?.methods?.firstOrNull {
            it.name == "getViewClassName"
        }?.invoke(null, instanceNonNull())?.toString() ?: ""
    }

    override fun toString(): String {
        return Veil.classCache.nativeBridge?.methods?.firstOrNull {
            it.name == "getViewNodeDebugDescription"
        }?.invoke(null, instanceNonNull())?.toString() ?: ""
    }
}
