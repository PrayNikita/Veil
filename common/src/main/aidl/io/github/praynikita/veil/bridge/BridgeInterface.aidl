package io.github.praynikita.veil.bridge;

import java.util.List;
import java.util.Map;
import android.content.Intent;
import android.os.ParcelFileDescriptor;

import io.github.praynikita.veil.bridge.DownloadCallback;
import io.github.praynikita.veil.bridge.SyncCallback;
import io.github.praynikita.veil.bridge.scripting.IScripting;
import io.github.praynikita.veil.bridge.e2ee.E2eeInterface;
import io.github.praynikita.veil.bridge.logger.LoggerInterface;
import io.github.praynikita.veil.bridge.logger.TrackerInterface;
import io.github.praynikita.veil.bridge.ConfigStateListener;
import io.github.praynikita.veil.bridge.snapclient.MessagingBridge;
import io.github.praynikita.veil.bridge.AccountStorage;
import io.github.praynikita.veil.bridge.storage.FileHandleManager;
import io.github.praynikita.veil.bridge.location.LocationManager;
import io.github.praynikita.veil.bridge.call.CallDownloadSession;
import io.github.praynikita.veil.bridge.task.TaskInterface;

interface BridgeInterface {
    /**
    * Get the Veil APK path (used in LSPatch updater and for auto bridge restart)
    */
    String getApplicationApkPath();

    /**
    * broadcast a log message
    */
    oneway void broadcastLog(String tag, String level, String message);

    /**
     * Enqueue a download
     */
    oneway void enqueueDownload(in Intent intent, DownloadCallback callback);

    /**
     * File conversation
     */
    @nullable ParcelFileDescriptor convertMedia(in ParcelFileDescriptor input, String inputExtension, String outputExtension, @nullable String audioCodec, @nullable String videoCodec);

    /**
    * Get rules for a given user or conversation
    * @return list of rules (MessagingRuleType)
    */
    List<String> getRules(String uuid);

    /**
    * Get all ids for a specific rule
    * @param type rule type (MessagingRuleType)
    * @return list of ids
    */
    List<String> getRuleIds(String type);

    /**
    * Update rule for a giver user or conversation
    *
    * @param type rule type (MessagingRuleType)
    */
    oneway void setRule(String uuid, String type, boolean state);

    /**
    * Sync groups and friends
    */
    oneway void sync(SyncCallback callback);

    /**
    * Trigger sync for an id
    */
    oneway void triggerSync(String scope, String id);

    /**
    * Pass all groups and friends to be able to add them to the database
    * @param groups list of groups (MessagingGroupInfo as parcelable)
    * @param friends list of friends (MessagingFriendInfo as parcelable)
    */
    oneway void passGroupsAndFriends(in List<String> groups, in List<String> friends, int chunkIndex, int totalChunks);

    @nullable String getScopeNotes(String id);

    oneway void setScopeNotes(String id, String content);

    Map<String, String> getAllScopeNotes();

    oneway void setAllScopeNotes(in Map<String, String> notes);

    IScripting getScriptingInterface();

    E2eeInterface getE2eeInterface();

    LoggerInterface getLogger();

    TrackerInterface getTracker();

    AccountStorage getAccountStorage();

    FileHandleManager getFileHandleManager();

    LocationManager getLocationManager();

    TaskInterface getTaskInterface();

    oneway void registerMessagingBridge(MessagingBridge bridge);

    oneway void openOverlay(String type);

    oneway void closeOverlay();

    oneway void registerConfigStateListener(in ConfigStateListener listener);

    @nullable String getDebugProp(String key, @nullable String defaultValue);

    String getRedditFeaturesJson();

    String getWhatsAppFeaturesJson();

    String getInstagramFeaturesJson();

    CallDownloadSession startCallDownload(long startTimestamp, String author);
}
