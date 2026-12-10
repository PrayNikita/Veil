package io.github.praynikita.veil.common.database.impl

import android.annotation.SuppressLint
import android.database.Cursor
import io.github.praynikita.veil.common.database.DatabaseObject
import io.github.praynikita.veil.common.util.ktx.getInteger
import io.github.praynikita.veil.common.util.ktx.getStringOrNull

class UserConversationLink(
    var userId: String? = null,
    var clientConversationId: String? = null,
    var conversationType: Int = 0
) : DatabaseObject {

    @SuppressLint("Range")
    override fun write(cursor: Cursor) {
        with(cursor) {
            userId = getStringOrNull("user_id")
            clientConversationId = getStringOrNull("client_conversation_id")
            conversationType = getInteger("conversation_type")
        }
    }
}
