package io.github.praynikita.veil.common.config.impl

import io.github.praynikita.veil.common.config.ConfigContainer
import io.github.praynikita.veil.common.util.PURGE_DISABLED_KEY
import io.github.praynikita.veil.common.util.PURGE_VALUES
import io.github.praynikita.veil.common.util.PURGE_TRANSLATION_KEY

class FriendTrackerConfig: ConfigContainer(hasGlobalState = true) {
    val recordMessagingEvents = boolean("record_messaging_events", false)
    val allowRunningInBackground = boolean("allow_running_in_background", false)
    val autoPurge = unique("auto_purge", *PURGE_VALUES) {
        customOptionTranslationPath = PURGE_TRANSLATION_KEY
        disabledKey = PURGE_DISABLED_KEY
    }.apply { set(PURGE_DISABLED_KEY) }
}