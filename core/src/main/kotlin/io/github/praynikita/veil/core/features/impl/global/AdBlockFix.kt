package io.github.praynikita.veil.core.features.impl.global

import android.os.SystemClock
import android.view.View
import io.github.praynikita.veil.core.event.events.impl.BindViewEvent
import io.github.praynikita.veil.core.features.Feature
import io.github.praynikita.veil.core.ui.hideViewCompletely
import io.github.praynikita.veil.core.ui.dispatchSyntheticTap
import io.github.praynikita.veil.core.util.dataBuilder
import io.github.praynikita.veil.core.util.hook.HookStage
import io.github.praynikita.veil.core.util.hook.hook
import io.github.praynikita.veil.core.util.hook.hookConstructor
import io.github.praynikita.veil.core.util.ktx.getObjectField
import io.github.praynikita.veil.core.util.ktx.getObjectFieldOrNull
import io.github.praynikita.veil.core.wrapper.impl.SnapUUID
import io.github.praynikita.veil.core.wrapper.impl.media.opera.Layer
import io.github.praynikita.veil.core.wrapper.impl.media.opera.ParamMap
import io.github.praynikita.veil.mapper.impl.CallbackMapper
import io.github.praynikita.veil.mapper.impl.OperaPageViewControllerMapper
import java.util.ArrayList
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

class AdBlockFix : Feature("AdBlockFix") {
    companion object {
        private val AD_CONVERSATION_SUBTYPES = setOf(
            "CAMPAIGN", "AD", "ADS", "AD_CAMPAIGN", "CHAT_AD", "CHAT_AD_SHARE",
            "AD_SHARE", "SPONSORED", "SPONSORED_CHAT", "SPONSORED_SNAP",
            "PROMOTED", "PROMOTED_STORY", "COMMERCIAL"
        )

        private val AD_METADATA_FIELDS = listOf(
            "mCampaignMetadata", "mAdMetadata", "mSponsoredMetadata",
            "mPromotedMetadata", "mPromotedStoryMetadata", "mChatAdMetadata",
            "mAdShareMetadata", "mCommercialMetadata"
        )

        private val AD_DUMP_TOKENS = listOf(
            "CHAT_AD_SHARE", "CHAT_SPONSORED_SNAP", "SPONSORED_SNAP",
            "PROMOTED_STORY", "AD_CAMPAIGN", "AD_SHARE"
        )
    }

    private val adConversationIds = Collections.newSetFromMap(ConcurrentHashMap<String, Boolean>())

    @Volatile
    private var lastAutoSkippedOperaFingerprint: String? = null

    @Volatile
    private var lastAutoSkippedOperaAt = 0L

    override fun init() {
        if (!context.config.global.blockAds.get()) return

        hookFeedEntryTracking()
        hookMessagingFeedCallbacks()
        hookChatFeedRowSuppression()
        hookOperaAutoSkip()
    }

    private fun hookFeedEntryTracking() {
        findClass("com.snapchat.client.messaging.FeedEntry").hookConstructor(HookStage.AFTER) { param ->
            val feedEntry = param.thisObject<Any>()
            val conversationId = feedEntry.getObjectFieldOrNull("mConversationId")?.let(::SnapUUID)?.toString()
                ?: return@hookConstructor

            if (isAdFeedEntry(feedEntry)) {
                adConversationIds.add(conversationId)
            }
        }
    }

    private fun hookMessagingFeedCallbacks() {
        context.mappings.useMapper(CallbackMapper::class) {
            classLoader = context.androidContext.classLoader
            val callbackMap = callbacks.getAsMap().orEmpty()
            val hookedCallbacks = mutableSetOf<String>()

            fun hookOnce(
                callbackClassName: String,
                methodName: String,
                block: (param: io.github.praynikita.veil.core.util.hook.HookAdapter) -> Unit
            ) {
                val hookKey = "$callbackClassName#$methodName"
                if (!hookedCallbacks.add(hookKey)) return
                runCatching {
                    findClass(callbackClassName).hook(methodName, HookStage.BEFORE) { param ->
                        block(param)
                    }
                }.onFailure {
                    context.log.warn("Failed to hook $methodName on $callbackClassName")
                }
            }

            callbackMap.entries.forEach { (callbackName, callbackClassName) ->
                val className = callbackClassName ?: return@forEach
                when {
                    callbackName.startsWith("FetchAndSyncFeed") && callbackName.endsWith("Callback") -> {
                        hookOnce(className, "onFetchAndSyncFeedComplete") { param ->
                            val deletedEntries = param.argNullable<ArrayList<Any>>(2)
                            filterAdFeed(param.arg(0), deletedEntries)
                            if (deletedEntries?.isNotEmpty() == true) {
                                param.setArg(4, true)
                            }
                        }
                    }

                    callbackName.contains("SyncFeed") && callbackName.endsWith("Callback") -> {
                        hookOnce(className, "onSyncFeedComplete") { param ->
                            filterAdFeed(param.arg(0), param.argNullable(2))
                        }
                    }

                    callbackName == "FetchFeedCallback" || callbackName.contains("FetchFeedCallback") -> {
                        hookOnce(className, "onFetchFeedComplete") { param ->
                            filterAdFeed(param.arg(0))
                        }
                    }

                    callbackName == "FetchFeedEntriesCallback" || callbackName.contains("FetchFeedEntriesCallback") -> {
                        hookOnce(className, "onFetchFeedEntriesComplete") { param ->
                            filterAdFeed(param.arg(0))
                        }
                    }

                    callbackName == "QueryFeedCallback" || callbackName.contains("QueryFeedCallback") -> {
                        hookOnce(className, "onQueryFeedComplete") { param ->
                            filterAdFeed(param.arg(0))
                        }
                    }

                    callbackName == "FeedManagerDelegate" -> {
                        hookOnce(className, "onFeedEntriesUpdated") { param ->
                            filterAdFeed(param.arg(0))
                        }
                        hookOnce(className, "onInternalSyncFeed") { param ->
                            filterAdFeed(param.arg(0))
                        }
                    }
                }
            }
        }
    }

    private fun hookChatFeedRowSuppression() {
        context.event.subscribe(BindViewEvent::class) { event ->
            event.friendFeedItem { conversationId ->
                if (adConversationIds.contains(conversationId)) {
                    hideBoundChatFeedRow(event.view)
                }
            }
        }
    }

    private fun hideBoundChatFeedRow(view: View) {
        var current: View? = view
        repeat(4) {
            val parent = current?.parent as? View
            if (parent?.javaClass?.name?.contains("RecyclerView") == true) {
                current?.hideViewCompletely()
                return
            }
            current?.hideViewCompletely()
            current = parent
        }
    }

    private fun hookOperaAutoSkip() {
        onNextActivityCreate {
            context.mappings.useMapper(OperaPageViewControllerMapper::class) {
                arrayOf(onDisplayStateChange, onDisplayStateChangeGesture).forEach { methodName ->
                    val resolvedMethod = methodName.get() ?: return@forEach
                    classReference.get()?.hook(resolvedMethod, HookStage.AFTER) { param ->
                        val instance = param.thisObject<Any>()
                        val viewState = runCatching {
                            instance::class.java.methods.firstOrNull { it.name.contains("ViewState") || it.name == "g" }?.invoke(instance)?.toString()
                        }.getOrNull() ?: return@hook
                        if (viewState != "FULLY_DISPLAYED") return@hook

                        val layerList = runCatching {
                            instance::class.java.methods.firstOrNull { it.name.contains("LayerList") || it.name == "l" }?.invoke(instance) as? ArrayList<*>
                        }.getOrNull() ?: return@hook
                        val paramMap = runCatching {
                            layerList.map { Layer(it).paramMap }.firstOrNull()
                        }.getOrNull() ?: return@hook

                        if (!isSpotlightCommercialPage(paramMap)) return@hook

                        val fingerprint = buildOperaFingerprint(paramMap)
                        val now = SystemClock.elapsedRealtime()
                        if (fingerprint == lastAutoSkippedOperaFingerprint && now - lastAutoSkippedOperaAt < 3_500L) {
                            return@hook
                        }
                        lastAutoSkippedOperaFingerprint = fingerprint
                        lastAutoSkippedOperaAt = now

                        val delay = 800L + Random.nextLong(0L, 2_001L)
                        runOnUiThread {
                            context.mainActivity?.window?.decorView?.postDelayed({
                                context.mainActivity?.window?.decorView?.let { decorView ->
                                    val x = decorView.width * 0.88f
                                    val y = decorView.height * 0.5f
                                    decorView.dispatchSyntheticTap(x, y)
                                }
                            }, delay)
                        }
                    }
                }
            }
        }
    }

    private fun filterAdFeed(entries: ArrayList<Any>, deletedEntries: ArrayList<Any>? = null) {
        entries.removeIf { feedEntry ->
            val conversationIdInstance = feedEntry.getObjectFieldOrNull("mConversationId")
            val conversationId = conversationIdInstance?.let {
                runCatching { SnapUUID(it).toString() }.getOrNull()
            }
            val isAd = isAdFeedEntry(feedEntry) || (conversationId != null && adConversationIds.contains(conversationId))
            if (!isAd) return@removeIf false
            if (conversationId != null) {
                adConversationIds.add(conversationId)
            }
            if (conversationIdInstance != null) {
                deletedEntries?.add(createDeletedFeedEntry(conversationIdInstance))
            }
            true
        }
    }

    private fun createDeletedFeedEntry(conversationIdInstance: Any) =
        findClass("com.snapchat.client.messaging.DeletedFeedEntry").dataBuilder {
            from("mFeedEntryIdentifier") {
                set("mConversationId", conversationIdInstance)
            }
            set("mReason", "AD_CAMPAIGN_COMPLETE")
        }!!

    private fun isAdFeedEntry(feedEntry: Any?): Boolean {
        if (feedEntry == null) return false
        val subtype = feedEntry.getObjectFieldOrNull("mConversationSubType")?.toString()?.uppercase()
        if (subtype != null && subtype in AD_CONVERSATION_SUBTYPES) {
            return true
        }
        val metadata = feedEntry.getObjectFieldOrNull("mConversationSubTypeMetadata")
        if (metadata != null && AD_METADATA_FIELDS.any { metadata.getObjectFieldOrNull(it) != null }) {
            return true
        }
        val interactionDump = feedEntry.getObjectFieldOrNull("mInteractionInfo")?.toString().orEmpty()
        val displayDump = feedEntry.getObjectFieldOrNull("mDisplayInfo")?.toString().orEmpty()
        if (interactionDump.isBlank() && displayDump.isBlank()) return false
        val combined = "$interactionDump $displayDump".uppercase()
        return AD_DUMP_TOKENS.any { containsToken(combined, it) }
    }

    private fun containsToken(text: String, token: String): Boolean {
        var fromIndex = 0
        while (true) {
            val index = text.indexOf(token, fromIndex)
            if (index < 0) return false
            val beforeOk = index == 0 || !isTokenChar(text[index - 1])
            val end = index + token.length
            val afterOk = end == text.length || !isTokenChar(text[end])
            if (beforeOk && afterOk) return true
            fromIndex = index + 1
        }
    }

    private fun isTokenChar(c: Char): Boolean = c.isLetterOrDigit() || c == '_'

    private fun isSpotlightCommercialPage(paramMap: ParamMap): Boolean {
        val adProductType = paramMap["ad_product_type"]?.toString()
        if (!adProductType.isNullOrBlank() && adProductType != "UNKNOWN" && adProductType != "null") {
            return true
        }

        val snapSource = paramMap["SNAP_SOURCE"]?.toString()
        if (snapSource != "SINGLE_SNAP_STORY" && snapSource != "SPOTLIGHT" && snapSource != "PUBLIC_STORY") {
            return false
        }

        val pageDump = paramMap.toString().uppercase()
        return containsToken(pageDump, "COMMERCIAL") ||
            containsToken(pageDump, "PROMOTED_STORY") ||
            containsToken(pageDump, "SPONSORED")
    }

    private fun buildOperaFingerprint(paramMap: ParamMap): String {
        val storyId = paramMap["STORY_ID"]?.toString()
        val snapId = paramMap["SNAP_ID"]?.toString()
            ?: paramMap["snap_id"]?.toString()
        val index = paramMap["snap_index_in_story"]?.toString()
            ?: paramMap["SNAP_POSITION_IN_STORY"]?.toString()
        return listOfNotNull(storyId, snapId, index, paramMap["ad_product_type"]?.toString()).joinToString("|")
    }
}
