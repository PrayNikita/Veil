package io.github.praynikita.veil.mapper.impl

import io.github.praynikita.veil.mapper.AbstractClassMapper
import io.github.praynikita.veil.mapper.ext.findConstString
import io.github.praynikita.veil.mapper.ext.getClassName
import java.lang.reflect.Modifier

class StreaksExpirationMapper: AbstractClassMapper("StreaksExpirationMapper") {
    val simpleStreaksFormatterClass = classReference("simpleStreaksFormatterClass")
    val formatSimpleStreaksTextMethod = string("formatSimpleStreaksTextMethod")

    init {
        mapper {
            var streaksResultClass: String? = null
            for (clazz in classes) {
                val toStringMethod = clazz.methods.firstOrNull { it.name == "toString" } ?: continue
                if (toStringMethod.implementation?.findConstString("StreaksResult(", startsWith = true) != true) continue
                streaksResultClass = clazz.type
                break
            }

            if (streaksResultClass == null) return@mapper

            for (clazz in classes) {
                val formatStreaksTextDexMethod = clazz.methods.firstOrNull { method ->
                    Modifier.isStatic(method.accessFlags) &&
                    method.returnType == "Ljava/lang/String;" &&
                    method.parameterTypes.let {
                        it.size >= 3 && it.first() == streaksResultClass && it[1] == "Ljava/lang/String;" && it[2] == "J"
                    }
                } ?: continue
                simpleStreaksFormatterClass.set(clazz.getClassName())
                formatSimpleStreaksTextMethod.set(formatStreaksTextDexMethod.name)
                return@mapper
            }
        }
    }
}