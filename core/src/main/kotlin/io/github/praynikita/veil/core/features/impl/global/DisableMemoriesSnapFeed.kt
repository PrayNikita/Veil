package io.github.praynikita.veil.core.features.impl.global

import io.github.praynikita.veil.core.features.Feature
import io.github.praynikita.veil.core.util.hook.HookStage
import io.github.praynikita.veil.core.util.hook.hook
import io.github.praynikita.veil.mapper.impl.MemoriesPresenterMapper

class DisableMemoriesSnapFeed : Feature("Disable Memories Snap Feed") {
    override fun init() {
        if (!context.config.global.disableMemoriesSnapFeed.get()) return
        onNextActivityCreate {
            context.mappings.useMapper(MemoriesPresenterMapper::class) {
                classReference.get()?.apply {
                    val getNameMethod = getMethod("getName") ?: return@apply

                    hook(onNavigationEventMethod.get()!!, HookStage.BEFORE) { param ->
                        val instance = param.thisObject<Any>()

                        if (getNameMethod.invoke(instance) == "MemoriesAsyncPresenterFragmentSubscriber") {
                            param.setResult(null)
                        }
                    }
                }
            }
        }
    }
}