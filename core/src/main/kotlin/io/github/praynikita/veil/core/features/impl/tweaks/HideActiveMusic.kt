package io.github.praynikita.veil.core.features.impl.tweaks

import android.media.AudioManager
import io.github.praynikita.veil.core.features.Feature
import io.github.praynikita.veil.core.util.hook.HookStage
import io.github.praynikita.veil.core.util.hook.hook

class HideActiveMusic: Feature("Hide Active Music") {
    override fun init() {
        if (!context.config.global.hideActiveMusic.get()) return
        onNextActivityCreate {
            AudioManager::class.java.hook("isMusicActive", HookStage.BEFORE) {
                it.setResult(false)
            }
        }
    }
}