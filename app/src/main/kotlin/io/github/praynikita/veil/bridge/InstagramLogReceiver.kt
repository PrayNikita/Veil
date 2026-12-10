package io.github.praynikita.veil.bridge

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.praynikita.veil.SharedContextHolder
import io.github.praynikita.veil.common.logger.LogLevel

class InstagramLogReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_INSTAGRAM_LOG) return
        val tag = intent.getStringExtra("tag") ?: "VeilInsta"
        val level = LogLevel.fromLetter(intent.getStringExtra("level").orEmpty()) ?: LogLevel.INFO
        val message = intent.getStringExtra("message") ?: return
        runCatching {
            SharedContextHolder.remote(context).log.internalLog(tag, level, message)
        }
    }

    companion object {
        const val ACTION_INSTAGRAM_LOG = "io.github.praynikita.veil.INSTAGRAM_LOG"
    }
}
