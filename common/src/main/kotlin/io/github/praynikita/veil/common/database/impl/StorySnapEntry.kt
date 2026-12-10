package io.github.praynikita.veil.common.database.impl

import android.database.Cursor
import io.github.praynikita.veil.common.database.DatabaseObject
import io.github.praynikita.veil.common.util.ktx.getStringOrNull

data class StorySnapEntry(
    var rawSnapId: String? = null,
    var mediaUrl: String? = null,
    var mediaKey: String? = null,
    var mediaIv: String? = null,
) : DatabaseObject {
    override fun write(cursor: Cursor) {
        with(cursor) {
            rawSnapId = getStringOrNull("rawSnapId")!!
            mediaUrl = getStringOrNull("mediaUrl")
            mediaKey = getStringOrNull("mediaKey")?.takeIf { it.isNotEmpty() }
            mediaIv = getStringOrNull("mediaIv")?.takeIf { it.isNotEmpty() }
        }
    }
}