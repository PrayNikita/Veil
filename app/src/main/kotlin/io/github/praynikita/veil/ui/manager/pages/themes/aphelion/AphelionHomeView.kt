package io.github.praynikita.veil.ui.manager.pages.themes.aphelion

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavBackStackEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import io.github.praynikita.veil.R
import io.github.praynikita.veil.common.BuildConfig
import io.github.praynikita.veil.common.ui.rememberAsyncMutableState
import io.github.praynikita.veil.common.ui.rememberAsyncMutableStateList
import io.github.praynikita.veil.common.util.ktx.openLink
import io.github.praynikita.veil.storage.getQuickTiles
import io.github.praynikita.veil.storage.setQuickTiles
import io.github.praynikita.veil.ui.manager.components.AestheticDialog
import io.github.praynikita.veil.ui.manager.data.UpdateDownloader
import io.github.praynikita.veil.ui.manager.data.Updater
import io.github.praynikita.veil.ui.manager.data.Updater.Channel
import io.github.praynikita.veil.ui.manager.pages.home.HomeRootSection
import io.github.praynikita.veil.ui.manager.pages.home.QuickActionsDialog
import io.github.praynikita.veil.common.ui.theme.LocalVeilSkin
import io.github.praynikita.veil.ui.util.Motion
import io.github.praynikita.veil.ui.util.VeilMarqueeText
import io.github.praynikita.veil.ui.util.headerHeightTracker
import io.github.praynikita.veil.ui.util.scaleOnPress
import okhttp3.OkHttpClient
import okhttp3.Request

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomeRootSection.AphelionHomeView(
    nav: NavBackStackEntry,
    routes: io.github.praynikita.veil.ui.manager.Routes
) {
    val skin = LocalVeilSkin.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var controlsHeight by remember { mutableStateOf(100.dp) }

    // State logic restoration
    val displayFont = io.github.praynikita.veil.common.ui.VeilDisplay
    val betaTestingEnabled = context.config.root.global.updateSettings.betaTesting.getNullable() ?: false
    val updateChannel = if (betaTestingEnabled) Channel.PRERELEASE else Channel.STABLE
    val latestUpdate by rememberAsyncMutableState<io.github.praynikita.veil.ui.manager.data.Updater.LatestRelease?>(defaultValue = null, keys = arrayOf(updateChannel)) {
        Updater.getLatestRelease(updateChannel)
    }
    val downloadState by UpdateDownloader.downloadState.collectAsState()
    val downloadProgress by UpdateDownloader.downloadProgress.collectAsState()
    val isVeilAuraActive by rememberPreferenceBool("debug_test_mode", true)
    
    // Quick Actions Logic
    val activeCards = remember { cards }
    val allQuickTileNames = remember(activeCards) { activeCards.keys.map { it.first } }

    val selectedTiles = rememberAsyncMutableStateList<String>(defaultValue = emptyList()) {
        context.database.getQuickTiles()
    }

    val channelLabel = translation[if (betaTestingEnabled) "channel_label_prerelease" else "channel_label_stable"]

    var showQuickActionsMenu by rememberSaveable { mutableStateOf(false) }
    var showAnnouncementsDialog by rememberSaveable { mutableStateOf(false) }
    var announcementsText by rememberSaveable { mutableStateOf<String?>(null) }
    var showFullChangelogDialog by rememberSaveable { mutableStateOf(false) }
    var fullChangelogText by rememberSaveable { mutableStateOf<String?>(null) }
    var showWhatsNewDialog by rememberSaveable { mutableStateOf(false) }
    var whatsNewText by rememberSaveable { mutableStateOf<String?>(null) }
    var repatchNeeded by rememberSaveable { mutableStateOf(false) }
    var repatchDismissSignature by rememberSaveable { mutableStateOf<String?>(null) }

    fun openSnapchatRepatchSetup() {
        val hostContext = context.activity ?: context.androidContext
        Intent(hostContext, io.github.praynikita.veil.ui.setup.SetupActivity::class.java).apply {
            putExtra("requirements", io.github.praynikita.veil.ui.setup.Requirements.REPATCH_SNAPCHAT)
            if (hostContext !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            hostContext.startActivity(this)
        }
    }

    fun dismissWhatsNew() {
        showWhatsNewDialog = false
        if (repatchNeeded) {
            repatchDismissSignature?.let { signature ->
                context.sharedPreferences.edit().putString("repatch_prompt_dismissed_sig", signature).apply()
            }
        }
    }

    LaunchedEffect(Unit) {
        val prefs = context.sharedPreferences
        val currentVersion = runCatching {
            context.androidContext.packageManager
                .getPackageInfo(context.androidContext.packageName, 0).versionName
        }.getOrNull() ?: return@LaunchedEffect
        val versionChanged = prefs.getString("app_last_seen_version", null) != currentVersion

        val modulePackage = context.androidContext.packageName
        val currentSignature = withContext(Dispatchers.IO) {
            veilApkSignature(context.androidContext.applicationInfo?.sourceDir)
        }
        val patchState = withContext(Dispatchers.IO) {
            inspectSnapchatPatch(context.androidContext, modulePackage, currentSignature)
        }
        val repatchAvailable = patchState == SnapchatPatchState.OUTDATED || patchState == SnapchatPatchState.NOT_PATCHED
        val alreadyDismissed = repatchAvailable && currentSignature != null &&
            prefs.getString("repatch_prompt_dismissed_sig", null) == currentSignature
        val showRepatch = repatchAvailable && !alreadyDismissed

        if (!versionChanged && !showRepatch) {
            return@LaunchedEffect
        }

        val notes = if (versionChanged) {
            runCatching {
                context.androidContext.assets.open("changelog.txt").bufferedReader().use { it.readText() }
            }.getOrNull()?.trim()?.takeIf { it.isNotBlank() }
        } else null
        if (versionChanged) prefs.edit().putString("app_last_seen_version", currentVersion).apply()

        val hint = if (showRepatch) when (patchState) {
            SnapchatPatchState.OUTDATED -> context.translation["manager.sections.home_settings.repatch_outdated_hint"]
            SnapchatPatchState.NOT_PATCHED -> context.translation["manager.sections.home_settings.repatch_not_patched_hint"]
            else -> null
        } else null

        val body = listOfNotNull(notes, hint).joinToString("\n\n")
        repatchDismissSignature = currentSignature
        repatchNeeded = showRepatch
        whatsNewText = body
        showWhatsNewDialog = body.isNotBlank()
    }

    val onShowAnnouncements = {
        coroutineScope.launch {
            announcementsText = runCatching { fetchTextWithFallback(announcementsUrls) }
                .getOrElse { translation["announcements_dialog_error"] }
            showAnnouncementsDialog = true
        }
    }

    val changelogUrls = if (betaTestingEnabled) changelogPrereleaseUrls else changelogStableUrls
    val onShowFullChangelog = {
        coroutineScope.launch {
            fullChangelogText = runCatching { fetchTextWithFallback(changelogUrls) }
                .getOrElse { translation["changelog_dialog_error"] }
            showFullChangelogDialog = true
        }
    }

    val onShowQuickActionsMenu = { showQuickActionsMenu = true }
    fun onUpdateAction() {
        if (downloadState == UpdateDownloader.DownloadState.IDLE || downloadState == UpdateDownloader.DownloadState.FAILED) {
            latestUpdate?.let { update ->
                val deviceAbi = android.os.Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64"
                val downloadUrl = if (deviceAbi.contains("64")) {
                    update.assetDownloads["arm64"] ?: update.releaseUrl
                } else {
                    update.assetDownloads["armv7"] ?: update.assetDownloads["arm64"] ?: update.releaseUrl
                }
                
                UpdateDownloader.downloadAndInstall(
                    remoteContext = context,
                    downloadUrl = downloadUrl,
                    fileName = "VeilSnap-${update.versionName}.apk",
                    scope = coroutineScope
                )
            }
        }
    }

    if (showAnnouncementsDialog) {
        AestheticDialog(
            onDismissRequest = { showAnnouncementsDialog = false },
            title = translation["announcements_dialog_title"] ?: "Announcements",
            text = announcementsText ?: translation["announcements_dialog_loading"] ?: "Loading...",
            icon = Icons.Default.Campaign,
            confirmButtonText = translation["announcements_dialog_close_button"] ?: "Close",
            onConfirm = { showAnnouncementsDialog = false },
            showCloseButton = false
        )
    }

    if (showFullChangelogDialog) {
        AestheticDialog(
            onDismissRequest = { showFullChangelogDialog = false },
            title = translation["changelog_dialog_title"] ?: "Changelog",
            text = fullChangelogText ?: translation["changelog_dialog_loading"] ?: "Loading...",
            icon = Icons.Default.History,
            confirmButtonText = translation["announcements_dialog_close_button"] ?: "Close",
            onConfirm = { showFullChangelogDialog = false },
            showCloseButton = false
        )
    }

    if (showWhatsNewDialog) {
        AestheticDialog(
            onDismissRequest = { dismissWhatsNew() },
            title = context.translation["manager.sections.home_settings.whats_new_title"] ?: "What's New",
            text = whatsNewText.orEmpty(),
            icon = if (repatchNeeded) Icons.Default.Warning else Icons.Default.Campaign,
            confirmButtonText = if (repatchNeeded) {
                context.translation["manager.sections.home_settings.repatch_action"] ?: "Repatch Snapchat"
            } else {
                translation["announcements_dialog_close_button"] ?: "Close"
            },
            onConfirm = {
                if (repatchNeeded) {
                    showWhatsNewDialog = false
                    openSnapchatRepatchSetup()
                } else {
                    showWhatsNewDialog = false
                }
            },
            dismissButtonText = if (repatchNeeded) translation["announcements_dialog_close_button"] ?: "Close" else null,
            onDismiss = if (repatchNeeded) ({ dismissWhatsNew() }) else null,
            showCloseButton = !repatchNeeded
        )
    }

    if (showQuickActionsMenu) {
        QuickActionsDialog(
            quickActions = activeCards,
            selectedQuickActions = selectedTiles,
            onDismiss = { showQuickActionsMenu = false },
            onSave = { updatedTiles ->
                selectedTiles.clear()
                selectedTiles.addAll(updatedTiles)
                context.database.setQuickTiles(updatedTiles)
                showQuickActionsMenu = false
            },
            translation = translation
        )
    }

    @Composable
    fun LivingVeilAura(isActive: Boolean, haptic: HapticFeedback) {
        val infiniteTransition = rememberInfiniteTransition(label = "aura")
        val pulseScale by infiniteTransition.animateFloat(
            initialValue = 0.88f, targetValue = 1.12f,
            animationSpec = infiniteRepeatable(tween(1600, easing = EaseInOutSine), RepeatMode.Reverse),
            label = "pulse"
        )
        val glow1 by infiniteTransition.animateFloat(
            initialValue = 0f, targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
            label = "g1"
        )
        val glow2 by infiniteTransition.animateFloat(
            initialValue = 0f, targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3200, delayMillis = 1100, easing = LinearEasing), RepeatMode.Restart),
            label = "g2"
        )
        val glow3 by infiniteTransition.animateFloat(
            initialValue = 0f, targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3200, delayMillis = 2200, easing = LinearEasing), RepeatMode.Restart),
            label = "g3"
        )
        val coreColor by animateColorAsState(
            targetValue = if (isActive) skin.glowPrimary else (if (skin.isDark) Color(0xFF8C8CA3) else Color(0xFFC0C0C0)),
            animationSpec = tween(800), label = "coreColor"
        )
        val secondaryColor by animateColorAsState(
            targetValue = if (isActive) skin.glowSecondary else (if (skin.isDark) Color(0xFF6B6B7A) else Color(0xFFAAAAAA)),
            animationSpec = tween(800), label = "secondaryColor"
        )
        Canvas(modifier = Modifier.size(44.dp)) {
            val center = Offset(size.width / 2, size.height / 2)
            val baseRadius = 6.dp.toPx()
            fun drawAuroraGlow(progress: Float, alphaMultiplier: Float) {
                if (!isActive || progress <= 0f) return
                val auroraRadius = baseRadius * (1.2f + 4.5f * progress)
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to coreColor.copy(alpha = 0.25f * (1f - progress) * alphaMultiplier),
                        0.6f to secondaryColor.copy(alpha = 0.12f * (1f - progress) * alphaMultiplier),
                        1.0f to Color.Transparent,
                        center = center, radius = auroraRadius
                    ),
                    radius = auroraRadius, center = center
                )
            }
            drawAuroraGlow(glow1, 0.8f)
            drawAuroraGlow(glow2, 0.5f)
            drawAuroraGlow(glow3, 0.3f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(coreColor, secondaryColor),
                    center = center, radius = baseRadius * pulseScale
                ),
                radius = baseRadius * pulseScale, center = center
            )
            drawCircle(
                color = (if (skin.isDark) skin.textPrimary else Color.Black).copy(alpha = 0.5f),
                radius = (baseRadius * pulseScale) * 0.25f,
                center = Offset(center.x - (baseRadius * pulseScale) * 0.3f, center.y - (baseRadius * pulseScale) * 0.3f)
            )
        }
    }

    @Composable
    fun AphelionTopBarActionChip(
        icon: ImageVector,
        label: String? = null,
        contentDescription: String? = label,
        shrinkFactor: Float = 1f,
        haptic: HapticFeedback,
        onClick: () -> Unit,
    ) {
        val chipShape = RoundedCornerShape(40)
        val backgroundColor = if (skin.id == "AETHER") skin.cardOverlayColor else (if (skin.isDark) LocalVeilSkin.current.textPrimary else Color.Black).copy(alpha = 0.06f)
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(chipShape)
                .clickable { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onClick() },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.height(44.dp).widthIn(min = 44.dp),
                shape = chipShape,
                color = backgroundColor,
                border = BorderStroke(
                    1.dp,
                    if (skin.id == "AETHER") SolidColor(skin.glowPrimary) else Brush.linearGradient(
                        listOf(
                            skin.glowPrimary.copy(alpha = 0.55f),
                            skin.glowSecondary.copy(alpha = 0.35f)
                        )
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .wrapContentWidth()
                        .padding(vertical = 6.dp, horizontal = lerp(10.dp, 12.dp, shrinkFactor)),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon, contentDescription = contentDescription, tint = skin.textPrimary,
                        modifier = Modifier.size(20.dp).graphicsLayer {
                            val s = 0.82f + (0.18f * shrinkFactor)
                            scaleX = s; scaleY = s
                        }
                    )
                    if (label != null) {
                        val labelAlpha = (shrinkFactor - 0.1f).coerceIn(0f, 1f)
                        Spacer(modifier = Modifier.width((8 * shrinkFactor).dp))
                        Text(
                            text = label,
                            color = skin.textPrimary.copy(alpha = labelAlpha),
                            fontSize = 12.sp, fontWeight = FontWeight.Medium,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .graphicsLayer { alpha = labelAlpha; translationX = (-4 * (1f - shrinkFactor)).dp.toPx() }
                                .widthIn(max = (75 * shrinkFactor).dp)
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun RowScope.AphelionHomeActionChips(scrollState: ScrollState, haptic: HapticFeedback) {
        val focusFactor = (scrollState.value.toFloat() / Motion.HEADER_MORPH_THRESHOLD).coerceIn(0f, 1f)
        val shrinkFactor = (1f - focusFactor).coerceIn(0f, 1f)
        io.github.praynikita.veil.ui.manager.ManagerAssistantEntry(
            context = context,
            routes = routes,
            style = io.github.praynikita.veil.ui.manager.ManagerAssistantTriggerStyle.APHELION,
            shrinkFactor = shrinkFactor,
            modifier = Modifier.width(lerp(36.dp, 66.dp, shrinkFactor))
        )
        AphelionTopBarActionChip(
            icon = Icons.Filled.BugReport, label = context.translation["manager.routes.home_logs"],
            shrinkFactor = shrinkFactor, haptic = haptic
        ) { routes.homeLogs.navigate() }
        AphelionTopBarActionChip(
            icon = Icons.Filled.Settings, label = context.translation["manager.routes.home_settings"],
            shrinkFactor = shrinkFactor, haptic = haptic
        ) { routes.settings.navigate() }
    }

    @Composable
    fun HeroBadge(text: String, onClick: () -> Unit = {}) {
        val backgroundColor = if (skin.id == "AETHER") skin.cardOverlayColor else (if (skin.isDark) LocalVeilSkin.current.textPrimary else Color.Black).copy(alpha = 0.15f)
        Text(
            text = text,
            color = skin.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { onClick() }
                .background(backgroundColor)
                .then(if (skin.id == "AETHER") Modifier.border(1.dp, skin.textPrimary.copy(alpha = 0.15f), RoundedCornerShape(50)) else Modifier)
                .padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }

    @Composable
    fun ExternalLinkIcon(
        imageVector: ImageVector,
        onClick: () -> Unit,
        tint: Color,
        containerColor: Color,
        haptic: HapticFeedback,
        contentDescription: String? = null
    ) {
        val interactionSource = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(44.dp)
                .clip(RoundedCornerShape(50))
                .background(containerColor)
                .scaleOnPress(interactionSource)
                .clickable(interactionSource = interactionSource, indication = null) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.align(Alignment.Center).size(24.dp)
            )
        }
    }

    @Composable
    fun AphelionHeroSection(
        versionName: String,
        latestUpdate: io.github.praynikita.veil.ui.manager.data.Updater.LatestRelease?,
        downloadState: UpdateDownloader.DownloadState,
        downloadProgress: Float,
        onUpdateAction: () -> Unit,
        channelLabel: String,
        isVeilAuraActive: Boolean,
        onAboutClick: () -> Unit,
        displayFont: FontFamily,
        scrollOffset: () -> Int,
        haptic: HapticFeedback
    ) {
        val heroShape = if (skin.id == "AETHER") io.github.praynikita.veil.common.ui.util.G2RoundedRectangle(30.dp) else RoundedCornerShape(24.dp)
        val gitHashShort = remember { (context.installationSummary.modInfo?.gitHash ?: BuildConfig.GIT_HASH).take(7) }
        
        Box(
            modifier = Modifier
                .padding(horizontal = HomeRootSection.cardMargin, vertical = 6.dp)
                .clip(heroShape)
                .background(skin.panelGradient)
                .border(1.dp, if (skin.id == "AETHER") skin.glowPrimary else if (skin.isDark) skin.glassBorder else Color.Black.copy(alpha = 0.12f), heroShape)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    val titleTapSource = remember { MutableInteractionSource() }
                    val titleTapCount = remember { mutableIntStateOf(0) }
                    val lastTitleTapTime = remember { mutableLongStateOf(0L) }
                    
                    Text(
                        text = "Veil",
                        color = skin.textPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.5).sp,
                        fontFamily = displayFont,
                        modifier = Modifier.clickable(
                            interactionSource = titleTapSource,
                            indication = null,
                            onClick = {
                                val now = SystemClock.elapsedRealtime()
                                if (now - lastTitleTapTime.longValue > 1500L) {
                                    titleTapCount.intValue = 0
                                }
                                titleTapCount.intValue += 1
                                lastTitleTapTime.longValue = now
                                if (titleTapCount.intValue >= 5) {
                                    titleTapCount.intValue = 0
                                    val discovery = io.github.praynikita.veil.ui.manager.chimaera.ChimaeraDiscovery
                                    discovery.load(context.sharedPreferences)
                                    
                                    if (discovery.isWindowActive) {
                                        discovery.completeStage2(context.sharedPreferences)
                                        routes.navigation?.isFirstUnlock = true
                                        routes.navigation?.pendingTransmission = discovery.unlockMessage
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    } else if (discovery.unlocked) {
                                        routes.navigation?.isFirstUnlock = false
                                        routes.navigation?.showCinematic = true
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                }
                            }
                        )
                    )
                    Text(
                        text = "By PrayNikita",
                        color = skin.textPrimary.copy(alpha = 0.75f),
                        fontSize = 14.sp,
                        fontFamily = displayFont
                    )
                    Text(
                        text = translation["hero_tagline"] ?: "",
                        color = skin.textPrimary.copy(alpha = 0.9f),
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    var versionTapCount by remember { mutableIntStateOf(0) }
                    var lastVersionTapTime by remember { mutableLongStateOf(0L) }

                    HeroBadge(
                        text = translation.format("hero_version_label", "version" to versionName, "channel" to channelLabel),
                        onClick = {
                            val now = System.currentTimeMillis()
                            if (now - lastVersionTapTime > 500) {
                                versionTapCount = 1
                            } else {
                                versionTapCount++
                            }
                            lastVersionTapTime = now
                            if (versionTapCount >= 5) {
                                versionTapCount = 0
                                val discovery = io.github.praynikita.veil.ui.manager.chimaera.ChimaeraDiscovery
                                discovery.load(context.sharedPreferences) // Ensure fresh state
                                if (discovery.unlocked) {
                                    routes.navigation?.pendingTransmission = discovery.welcomeBackMessage
                                } else {
                                    discovery.triggerStage1(context.sharedPreferences)
                                    routes.navigation?.pendingTransmission = discovery.transmissionMessage
                                }
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        }
                    )
                    gitHashShort.takeIf { it.isNotBlank() && it.lowercase() != "unknown" }?.let {
                        HeroBadge(translation.format("hero_build_label", "build" to it))
                    }
                }

                if (latestUpdate != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = skin.cardOverlayColor,
                        border = BorderStroke(if (skin.id == "AETHER") 2.dp else 1.dp, if (skin.id == "AETHER") skin.glowPrimary.copy(alpha = 0.4f) else (if (skin.isDark) LocalVeilSkin.current.textPrimary else Color.Black).copy(alpha = 0.14f)),
                        tonalElevation = 0.dp,
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = translation["update_title"] ?: "Update Available",
                                    color = skin.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = translation.format(
                                        "update_content",
                                        "version" to latestUpdate!!.versionName
                                    ),
                                    color = skin.textPrimary.copy(alpha = 0.82f),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            androidx.compose.animation.AnimatedContent(
                                targetState = downloadState,
                                label = "UpdateDownloadHero"
                            ) { currentDownloadState ->
                                when (currentDownloadState) {
                                    io.github.praynikita.veil.ui.manager.data.UpdateDownloader.DownloadState.IDLE,
                                    io.github.praynikita.veil.ui.manager.data.UpdateDownloader.DownloadState.FAILED -> {
                                        Button(
                                            onClick = { onUpdateAction() },
                                            shape = RoundedCornerShape(50),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = skin.textPrimary,
                                                contentColor = skin.cardOverlayColor 
                                            ),
                                            border = BorderStroke(1.dp, skin.textPrimary.copy(alpha = 0.12f)),
                                            contentPadding = PaddingValues(12.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Download,
                                                contentDescription = translation["download_icon_description"],
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    io.github.praynikita.veil.ui.manager.data.UpdateDownloader.DownloadState.DOWNLOADING -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.padding(end = 6.dp)
                                        ) {
                                            if (skin.id == "AETHER") {
                                                io.github.praynikita.veil.ui.manager.theme.WavyCircularProgressIndicator(
                                                    modifier = Modifier.size(28.dp),
                                                    color = skin.textPrimary,
                                                    strokeWidth = 4.dp
                                                )
                                            } else {
                                                CircularProgressIndicator(
                                                    progress = { downloadProgress },
                                                    modifier = Modifier.size(28.dp),
                                                    strokeWidth = 3.dp,
                                                    color = skin.textPrimary
                                                )
                                            }
                                            Text(
                                                text = "${(downloadProgress * 100).toInt()}%",
                                                color = skin.textPrimary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    io.github.praynikita.veil.ui.manager.data.UpdateDownloader.DownloadState.COMPLETED -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = translation["completed_icon_description"],
                                                tint = Color(0xFFA3F0C2)
                                            )
                                            Text(
                                                text = translation["update_ready_label"] ?: "Ready to Install",
                                                color = skin.textPrimary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = skin.textPrimary.copy(alpha = 0.05f),
                        border = BorderStroke(1.dp, if (skin.id == "AETHER") skin.glowPrimary.copy(alpha = 0.35f) else skin.textPrimary.copy(alpha = 0.14f)),
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                                LivingVeilAura(isActive = isVeilAuraActive, haptic = haptic)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isVeilAuraActive) translation["veil_aura_active_label"] ?: "" else translation["veil_aura_inactive_label"] ?: "",
                                color = skin.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); onAboutClick() },
                        border = BorderStroke(1.dp, if (skin.id == "AETHER") skin.glowSecondary.copy(alpha = 0.45f) else skin.textPrimary.copy(alpha = 0.28f)),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = skin.textPrimary.copy(alpha = 0.04f), contentColor = skin.textPrimary),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = skin.textPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = translation.getOrNull("about_meet_team_button") ?: "About Us", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                HorizontalDivider(color = skin.textPrimary.copy(alpha = 0.08f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val androidContext = context.androidContext
                    OutlinedButton(
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        onClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); androidContext.openLink("https://github.com/PrayNikita/Veil", context.translation["toast_open_link_failed"]) },
                        border = BorderStroke(1.dp, if (skin.id == "AETHER") skin.glowPrimary.copy(alpha = 0.45f) else skin.textPrimary.copy(alpha = 0.28f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = skin.textPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(imageVector = ImageVector.vectorResource(id = R.drawable.ic_github), contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            VeilMarqueeText(text = translation["github_button"] ?: "", style = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Bold), color = skin.textPrimary)
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(scrollState.value) { routes.navigation?.globalScrollOffset = scrollState.value }

    val borderPath = remember { Path() }
    val uPath = remember { Path() }
    val quickActionsGradientColors = listOf(skin.glowPrimary.copy(alpha = 0.15f), skin.glowSecondary.copy(alpha = 0.05f))

    Box(modifier = Modifier.fillMaxSize().background(skin.backgroundGradient)) {

        val focusFactor by remember(scrollState.value) {
            derivedStateOf { (scrollState.value.toFloat() / Motion.HEADER_MORPH_THRESHOLD).coerceIn(0f, 1f) }
        }
        val stickyBrandingAlpha by remember(scrollState.value) {
            derivedStateOf { ((scrollState.value.toFloat() - 50f) / 100f).coerceIn(0f, 1f) }
        }
        val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val headerHeight = lerp(54.dp, 56.dp, focusFactor)
        val containerTopPadding = lerp(statusBarHeight + 2.dp, 0.dp, focusFactor)
        val internalTopPadding = lerp(0.dp, statusBarHeight, focusFactor)
        val topCorners = lerp(26.dp, 0.dp, focusFactor)
        val bottomCorners = lerp(26.dp, 28.dp, focusFactor)

        Box(modifier = Modifier.fillMaxWidth().zIndex(10f)) {
            val refractiveColor = skin.refractiveColor
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = containerTopPadding)
                    .height(internalTopPadding + headerHeight + 32.dp)
                    .background(
                        Brush.verticalGradient(
                            0.0f to refractiveColor.copy(alpha = 0.95f * focusFactor),
                            0.6f to refractiveColor.copy(alpha = 0.85f * focusFactor),
                            1.0f to Color.Transparent
                        )
                    )
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = containerTopPadding)
                    .headerHeightTracker { controlsHeight = it }
                    .drawBehind {
                        val strokeWidth = 1.dp.toPx()
                        val brush = Brush.linearGradient(
                            listOf(
                                skin.glowPrimary.copy(alpha = focusFactor * 0.6f),
                                skin.glowSecondary.copy(alpha = focusFactor * 0.4f)
                            )
                        )
                        val tr = topCorners.toPx()
                        val br = bottomCorners.toPx()
                        if (focusFactor > 0.9f) {
                            uPath.reset()
                            uPath.apply {
                                moveTo(0f, 0f)
                                lineTo(0f, size.height - br)
                                arcTo(androidx.compose.ui.geometry.Rect(0f, size.height - 2 * br, 2 * br, size.height), 180f, -90f, false)
                                lineTo(size.width - br, size.height)
                                arcTo(androidx.compose.ui.geometry.Rect(size.width - 2 * br, size.height - 2 * br, size.width, size.height), 90f, -90f, false)
                                lineTo(size.width, 0f)
                            }
                            drawPath(uPath, brush, style = Stroke(strokeWidth))
                        } else if (focusFactor > 0.01f) {
                            borderPath.reset()
                            borderPath.apply {
                                moveTo(tr, 0f)
                                lineTo(size.width - tr, 0f)
                                arcTo(androidx.compose.ui.geometry.Rect(size.width - 2 * tr, 0f, size.width, 2 * tr), 270f, 90f, false)
                                lineTo(size.width, size.height - br)
                                arcTo(androidx.compose.ui.geometry.Rect(size.width - 2 * br, size.height - 2 * br, size.width, size.height), 0f, 90f, false)
                                lineTo(br, size.height)
                                arcTo(androidx.compose.ui.geometry.Rect(0f, size.height - 2 * br, 2 * br, size.height), 90f, 90f, false)
                                lineTo(0f, tr)
                                arcTo(androidx.compose.ui.geometry.Rect(0f, 0f, 2 * tr, 2 * tr), 180f, 90f, false)
                            }
                            drawPath(borderPath, brush, style = Stroke(strokeWidth))
                        }
                    },
                shape = RoundedCornerShape(topStart = topCorners, topEnd = topCorners, bottomStart = bottomCorners, bottomEnd = bottomCorners),
                color = skin.cardOverlayColor.copy(alpha = focusFactor * 0.95f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = internalTopPadding)
                        .padding(horizontal = lerp(14.dp, 28.dp, focusFactor))
                        .height(headerHeight)
                ) {
                    val rowShrinkFactor = (1f - focusFactor).coerceIn(0f, 1f)
                    
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // LEADING BRANDING: Fades in and expands width to push icons
                        Box(modifier = Modifier.width(lerp(0.dp, 72.dp, focusFactor))) {
                            Text(
                                text = "Veil",
                                color = skin.textPrimary.copy(alpha = stickyBrandingAlpha),
                                fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = displayFont,
                                maxLines = 1,
                                modifier = Modifier.graphicsLayer { 
                                    alpha = stickyBrandingAlpha
                                    translationX = (-12 * (1f - stickyBrandingAlpha)).dp.toPx() 
                                }
                            )
                        }

                        // DYNAMIC SPACER: Only active during scroll
                        if (focusFactor > 0.1f) {
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        // UNIFIED ACTION CLUSTER: Spans wide when static, clumps when scrolling
                        BoxWithConstraints(
                            modifier = Modifier.then(if (focusFactor <= 0.1f) Modifier.weight(1f) else Modifier.wrapContentWidth())
                        ) {
                        val showTopBarLabels = maxWidth >= 380.dp
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = if (focusFactor <= 0.1f) Arrangement.SpaceBetween else Arrangement.spacedBy(8.dp)
                        ) {
                            AphelionTopBarActionChip(
                                icon = Icons.Filled.Notifications, label = null,
                                shrinkFactor = rowShrinkFactor,
                                contentDescription = translation["announcements_button_description"],
                                haptic = haptic
                            ) { onShowAnnouncements() }
                            
                            AphelionTopBarActionChip(
                                icon = Icons.Filled.Description, label = null,
                                shrinkFactor = rowShrinkFactor,
                                contentDescription = translation.getOrNull("changelog_button_description") ?: "Open full changelog",
                                haptic = haptic
                            ) { onShowFullChangelog() }

                            io.github.praynikita.veil.ui.manager.ManagerAssistantEntry(
                                context = context,
                                routes = routes,
                                style = io.github.praynikita.veil.ui.manager.ManagerAssistantTriggerStyle.APHELION,
                                shrinkFactor = rowShrinkFactor,
                                modifier = Modifier.width(lerp(36.dp, 66.dp, rowShrinkFactor))
                            )

                            AphelionTopBarActionChip(
                                icon = Icons.Filled.BugReport,
                                label = if (showTopBarLabels) context.translation["manager.routes.home_logs"] else null,
                                shrinkFactor = rowShrinkFactor,
                                contentDescription = context.translation["manager.routes.home_logs"],
                                haptic = haptic
                            ) { routes.homeLogs.navigate() }

                            AphelionTopBarActionChip(
                                icon = Icons.Filled.Settings,
                                label = if (showTopBarLabels) context.translation["manager.routes.home_settings"] else null,
                                shrinkFactor = rowShrinkFactor,
                                contentDescription = context.translation["manager.routes.home_settings"],
                                haptic = haptic
                            ) { routes.settings.navigate() }
                        }
                        }
                    }
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(bottom = routes.bottomPadding + 4.dp)) {
            Spacer(Modifier.height(controlsHeight + containerTopPadding))

            AphelionHeroSection(
                versionName = BuildConfig.VERSION_NAME,
                latestUpdate = latestUpdate,
                downloadState = downloadState,
                downloadProgress = downloadProgress,
                onUpdateAction = { onUpdateAction() },
                channelLabel = channelLabel,
                isVeilAuraActive = isVeilAuraActive,
                onAboutClick = { routes.about.navigate() },
                displayFont = displayFont,
                scrollOffset = { scrollState.value },
                haptic = haptic
            )

            Spacer(Modifier.height(12.dp))

            AnimatedContent<Boolean>(targetState = selectedTiles.isNotEmpty(), label = "QuickActions") { hasQuickActions ->
                Surface(
                    modifier = Modifier.padding(horizontal = HomeRootSection.cardMargin, vertical = 10.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, skin.glassBorder)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().background(if (hasQuickActions) Brush.linearGradient(quickActionsGradientColors) else SolidColor(skin.cardOverlayColor)).padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (!hasQuickActions) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(skin.glowPrimary.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Outlined.Widgets, contentDescription = null, modifier = Modifier.size(22.dp), tint = skin.glowPrimary)
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(translation["quick_actions_title"] ?: "Quick Actions", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = skin.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(translation["quick_actions_subtitle"] ?: "Pin the tools you use most", fontSize = 12.sp, color = skin.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = skin.glowPrimary.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, skin.glowPrimary.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { onShowQuickActionsMenu() }
                                            .padding(horizontal = 13.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = translation["quick_actions_add_tile_button"] ?: "Add",
                                            modifier = Modifier.size(18.dp),
                                            tint = skin.glowPrimary
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(translation["quick_actions_title"] ?: "Quick Actions", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = skin.textPrimary)
                                Text(translation.format("quick_actions_count_label", "count" to selectedTiles.size.toString()), fontSize = 12.sp, color = skin.textSecondary)
                                Spacer(Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { onShowQuickActionsMenu() },
                                    border = BorderStroke(1.dp, skin.glassBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = skin.textPrimary)
                                ) {
                                    Icon(imageVector = ImageVector.vectorResource(id = R.drawable.ic_manage), contentDescription = null, modifier = Modifier.size(16.dp))      
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(translation["quick_actions_manage_button"] ?: "Manage", fontSize = 12.sp)
                                }
                            }
                            var gridIsVisible by remember { mutableStateOf(false) }
                            var animationPhase by remember { mutableIntStateOf(1) }
                            LaunchedEffect(gridIsVisible) {
                                if (gridIsVisible) {
                                    delay(600); animationPhase = 2
                                    delay(1200); animationPhase = 3
                                }
                            }

                            BoxWithConstraints(
                                modifier = Modifier.fillMaxWidth().onGloballyPositioned { coords ->
                                    val windowHeight = context.androidContext.resources.displayMetrics.heightPixels
                                    val posY = coords.localToWindow(Offset.Zero).y
                                    if (posY > 0 && posY < windowHeight * 0.95f) gridIsVisible = true
                                }
                            ) {
                                val columns = (maxWidth / 110.dp).toInt().coerceIn(2, 4)
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    maxItemsInEachRow = columns
                                ) {
                                    for (tileName in selectedTiles) {
                                    val cardEntry = activeCards.entries.find { it.key.first == tileName }
                                        if (cardEntry != null) {
                                            val interactionSource = remember { MutableInteractionSource() }
                                            val animatedIconSize by animateDpAsState(
                                                targetValue = if (animationPhase >= 2) 28.dp else 44.dp,
                                                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
                                                label = "iconShrink"
                                            )
                                            Surface(
                                                modifier = Modifier.width(100.dp).aspectRatio(1.05f).scaleOnPress(interactionSource)
                                                    .clickable { haptic.performHapticFeedback(HapticFeedbackType.LongPress); cardEntry.value(routes) },
                                                shape = RoundedCornerShape(18.dp),
                                                color = (if (skin.isDark) LocalVeilSkin.current.textPrimary else Color.Black).copy(alpha = 0.06f),
                                                border = BorderStroke(1.dp, (if (skin.isDark) LocalVeilSkin.current.textPrimary else Color.Black).copy(alpha = 0.16f))
                                            ) {
                                                Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(skin.glowPrimary.copy(alpha = 0.3f), skin.glowSecondary.copy(alpha = 0.22f)))).clipToBounds()) {
                                                    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                                        Icon(cardEntry.key.second, contentDescription = null, tint = skin.textPrimary, modifier = Modifier.size(animatedIconSize))
                                                        Spacer(Modifier.height(8.dp))
                                                        VeilMarqueeText(
                                                            text = cardEntry.key.first,
                                                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                                                            color = skin.textPrimary,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

private enum class SnapchatPatchState {
    NONE,
    UP_TO_DATE,
    OUTDATED,
    NOT_PATCHED
}

private fun veilApkSignature(sourceDir: String?): String? = runCatching {
    val file = java.io.File(sourceDir ?: return@runCatching null)
    if (!file.isFile) return@runCatching null
    val crc = java.util.zip.CRC32()
    file.inputStream().use { input ->
        val buffer = ByteArray(1 shl 16)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            crc.update(buffer, 0, read)
        }
    }
    "${file.length()}:${crc.value}"
}.getOrNull()

private fun inspectSnapchatPatch(context: Context, modulePackage: String, currentSignature: String?): SnapchatPatchState {
    val appInfo = runCatching {
        context.packageManager.getPackageInfo("com.snapchat.android", 0).applicationInfo
    }.getOrNull() ?: return SnapchatPatchState.NONE
    val apkPath = appInfo.sourceDir ?: return SnapchatPatchState.NOT_PATCHED
    val entrySignature = runCatching {
        java.util.zip.ZipFile(apkPath).use { zip ->
            val entry = zip.getEntry("assets/lspatch/modules/$modulePackage.apk")
                ?: zip.entries().asSequence().firstOrNull { it.name.startsWith("assets/") && it.name.endsWith("/$modulePackage.apk") }
            entry?.let { "${it.size}:${it.crc}" }
        }
    }.getOrNull() ?: return SnapchatPatchState.NOT_PATCHED
    return if (currentSignature != null && entrySignature == currentSignature) {
        SnapchatPatchState.UP_TO_DATE
    } else {
        SnapchatPatchState.OUTDATED
    }
}
