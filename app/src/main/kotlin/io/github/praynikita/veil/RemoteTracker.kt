package io.github.praynikita.veil

import io.github.praynikita.veil.bridge.logger.TrackerInterface
import io.github.praynikita.veil.common.data.ScopedTrackerRule
import io.github.praynikita.veil.common.data.TrackerEventsResult
import io.github.praynikita.veil.common.data.TrackerRule
import io.github.praynikita.veil.common.data.TrackerRuleEvent
import io.github.praynikita.veil.common.util.toSerialized
import io.github.praynikita.veil.storage.getRuleTrackerScopes
import io.github.praynikita.veil.storage.getTrackerEvents
import io.github.praynikita.veil.storage.updateFriendScore


class RemoteTracker(
    private val context: RemoteSideContext
): TrackerInterface.Stub() {
    fun init() {}

    override fun getTrackedEvents(eventType: String): String? {
        val events = mutableMapOf<TrackerRule, MutableList<TrackerRuleEvent>>()

        context.database.getTrackerEvents(eventType).forEach { (event, rule) ->
            events.getOrPut(rule) { mutableListOf() }.add(event)
        }

        return TrackerEventsResult(events.mapKeys {
            ScopedTrackerRule(it.key, context.database.getRuleTrackerScopes(it.key.id))
        }).toSerialized()
    }

    override fun updateFriendScore(userId: String, score: Long): Long {
        return context.database.updateFriendScore(userId, score)
    }
}