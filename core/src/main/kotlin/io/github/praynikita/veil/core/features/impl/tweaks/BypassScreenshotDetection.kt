package io.github.praynikita.veil.core.features.impl.tweaks

import android.app.Activity
import android.content.ContentResolver
import android.database.ContentObserver
import android.net.Uri
import io.github.praynikita.veil.common.logger.AbstractLogger
import io.github.praynikita.veil.core.features.Feature
import io.github.praynikita.veil.core.util.hook.HookStage
import io.github.praynikita.veil.core.util.hook.hook

class BypassScreenshotDetection : Feature("BypassScreenshotDetection") {
    override fun init() {
        if (!context.config.messaging.bypassScreenshotDetection.get()) return

        val observerMethods = ContentResolver::class.java.methods.filter { method ->
            method.name == "registerContentObserver" &&
                method.parameterTypes.any { it == Uri::class.java } &&
                method.parameterTypes.any { ContentObserver::class.java.isAssignableFrom(it) }
        }
        observerMethods.forEachIndexed { index, method ->
            installHook("contentResolver[$index]") {
                method.hook(HookStage.BEFORE) { param ->
                    val uri = param.args().filterIsInstance<Uri>().firstOrNull() ?: return@hook
                    if (uri.host != "media") return@hook
                    param.setResult(null)
                }
            }
        }

        installHook("activity") {
            Activity::class.java.hook("registerScreenCaptureCallback", HookStage.BEFORE) { param ->
                param.setResult(null)
            }
        }

        installHook("snapchat.contentObserver") {
            findClass("LRjh").hook("onChange", HookStage.BEFORE) { param ->
                param.setResult(null)
            }
        }

        installHook("snapchat.screenCaptureCallback") {
            findClass("LA30").hook("onScreenCaptured", HookStage.BEFORE) { param ->
                param.setResult(null)
            }
        }
    }

    private fun installHook(name: String, block: () -> Unit) {
        runCatching(block).onSuccess {
            AbstractLogger.directDebug("BypassScreenshotDetection installed $name hook")
        }.onFailure {
            AbstractLogger.directError("BypassScreenshotDetection failed to install $name hook", it)
        }
    }
}
