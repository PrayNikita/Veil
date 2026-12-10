package io.github.praynikita.veil.core.wrapper.impl.valdi

import io.github.praynikita.veil.core.Veil
import io.github.praynikita.veil.core.wrapper.AbstractWrapper

class ValdiFunction(obj: Any): AbstractWrapper(obj) {
    private val performMethod by lazy {
        instanceNonNull().javaClass.getMethod(
            "perform",
            Veil.classCache.valdiMarshaller
        )
    }

    fun perform(valdiMarshaller: ValdiMarshaller): Boolean {
        return performMethod.invoke(instanceNonNull(), valdiMarshaller.instanceNonNull()) as Boolean
    }
}
