package io.github.praynikita.veil.common.database

import android.database.Cursor

interface DatabaseObject {
    fun write(cursor: Cursor)
}
