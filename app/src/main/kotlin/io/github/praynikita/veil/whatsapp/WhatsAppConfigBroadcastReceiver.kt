package io.github.praynikita.veil.whatsapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import io.github.praynikita.veil.SharedContextHolder
import io.github.praynikita.veil.common.Constants

class WhatsAppConfigBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Constants.WHATSAPP_CONFIG_REQUEST_ACTION) return

        runCatching {
            val remoteContext = SharedContextHolder.remote(context)
            val json = remoteContext.getWhatsAppFeaturesJson()
            setResultExtras(
                Bundle().apply {
                    putString(Constants.WHATSAPP_CONFIG_JSON_EXTRA, json)
                }
            )
            remoteContext.mirrorWhatsAppFeaturePrefs()
        }
    }
}
