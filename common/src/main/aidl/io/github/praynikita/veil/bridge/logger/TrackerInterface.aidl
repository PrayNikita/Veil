package io.github.praynikita.veil.bridge.logger;

interface TrackerInterface {
    String getTrackedEvents(String eventType); // returns serialized TrackerEventsResult

    long updateFriendScore(String userId, long score); // returns old score (-1 if not found)
}