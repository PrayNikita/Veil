package io.github.praynikita.veil.ui.manager.pages.features

import io.github.praynikita.veil.RemoteSideContext
import org.json.JSONObject

internal object ScopedConfigJson {
    fun exportForActiveTarget(
        context: RemoteSideContext,
        exportSensitiveData: Boolean,
        includeSavedLocations: Boolean,
        savedLocations: List<io.github.praynikita.veil.bridge.location.LocationCoordinates>? = null
    ): String {
        val full = JSONObject(context.config.exportToString(exportSensitiveData, includeSavedLocations, savedLocations))
        full.remove("reddit")
        full.remove("whatsapp")
        full.remove("instagram")
        full.put("_target_app", "snapchat")
        return full.toString(2)
    }

    fun importForActiveTarget(context: RemoteSideContext, json: String): String {
        val input = JSONObject(json)
        input.remove("reddit")
        input.remove("whatsapp")
        input.remove("instagram")
        input.put("_target_app", "snapchat")
        return input.toString()
    }
}
