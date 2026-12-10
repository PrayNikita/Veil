package io.github.praynikita.veil.reddit

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.praynikita.veil.SharedContextHolder
import io.github.praynikita.veil.common.Constants

class RedditConfigBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Constants.REDDIT_CONFIG_REQUEST_ACTION) return

        runCatching {
            val remoteContext = SharedContextHolder.remote(context)
            remoteContext.mirrorRedditFeaturePrefs()
        }
    }
}
