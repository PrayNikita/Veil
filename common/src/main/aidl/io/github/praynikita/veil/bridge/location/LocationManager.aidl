package io.github.praynikita.veil.bridge.location;

import io.github.praynikita.veil.bridge.location.FriendLocation;

interface LocationManager {
    void provideFriendsLocation(in List<FriendLocation> friendsLocation);
}