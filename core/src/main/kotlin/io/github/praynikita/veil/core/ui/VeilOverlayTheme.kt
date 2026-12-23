package io.github.praynikita.veil.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import io.github.praynikita.veil.common.ui.VeilShapes
import io.github.praynikita.veil.common.ui.VeilTypography
import io.github.praynikita.veil.common.ui.theme.LocalVeilSkin
import io.github.praynikita.veil.common.ui.theme.VeilColorSet
import io.github.praynikita.veil.common.ui.theme.VeilSkins
import io.github.praynikita.veil.core.ModContext
import io.github.praynikita.veil.core.util.ktx.isDarkTheme
import android.content.Context

private val VALID_SKINS = setOf("LUMINA", "AETHER", "LUX", "UMBRA", "AMBER", "NOX", "CYBER")

val LocalModContext = compositionLocalOf<ModContext?> { null }

private data class SkinSettings(
    val skinId: String,
    val luminaMode: String,
    val luminaAccent: String,
    val aetherMode: String,
    val aetherAccent: String,
    val aetherAmoled: Boolean,
    val cyberwareStyle: String
)

private fun stringSetting(value: Any?): String? =
    (value as? String)?.takeIf { it.isNotBlank() && it != "null" }

private fun readSkinSettings(context: Context, modContext: ModContext?): SkinSettings {
    val prefs = context.getSharedPreferences("prefs", Context.MODE_PRIVATE)
    val ui = runCatching { modContext?.config?.global?.uiSettings }.getOrNull()

    val skinId = stringSetting(ui?.aphelionSkin?.get())?.takeIf { it in VALID_SKINS }
        ?: prefs.getString("aphelion_skin", null)?.takeIf { it in VALID_SKINS }
        ?: "LUMINA"
    val luminaMode = stringSetting(ui?.luminaMode?.get()) ?: prefs.getString("lumina_mode", null) ?: "AUTO"
    val luminaAccent = stringSetting(ui?.luminaAccent?.get()) ?: prefs.getString("lumina_accent", null) ?: "SAPPHIRE"
    val aetherMode = stringSetting(ui?.aetherMode?.get()) ?: prefs.getString("aether_mode", null) ?: "AUTO"
    val aetherAccent = stringSetting(ui?.aetherAccent?.get()) ?: prefs.getString("aether_accent", null) ?: "MAUVE"
    val aetherAmoled = (ui?.aetherAmoled?.get() as? Boolean) ?: prefs.getBoolean("aether_amoled", false)
    val cyberwareStyle = stringSetting(ui?.cyberwareStyle?.get()) ?: prefs.getString("cyberware_style", null) ?: "SYNTHWAVE"

    return SkinSettings(
        skinId = skinId,
        luminaMode = luminaMode,
        luminaAccent = luminaAccent,
        aetherMode = aetherMode,
        aetherAccent = aetherAccent,
        aetherAmoled = aetherAmoled,
        cyberwareStyle = cyberwareStyle
    )
}

/**
 * Resolves the active Aphelion skin outside of composition (used by View-based injected UI).
 */
fun resolveConfiguredSkin(context: Context, modContext: ModContext? = null): VeilColorSet {
    val settings = readSkinSettings(context, modContext)
    return VeilSkins.fromId(
        settings.skinId,
        context.isDarkTheme(),
        settings.luminaMode,
        settings.luminaAccent,
        settings.aetherMode,
        settings.aetherAccent,
        settings.aetherAmoled,
        settings.cyberwareStyle
    )
}

@Composable
fun resolveActiveSkin(modContext: ModContext?): VeilColorSet {
    val context = LocalContext.current
    val isDark = remember(context) { context.isDarkTheme() }
    val settings = readSkinSettings(context, modContext)

    return remember(settings, isDark) {
        VeilSkins.fromId(
            settings.skinId,
            isDark,
            settings.luminaMode,
            settings.luminaAccent,
            settings.aetherMode,
            settings.aetherAccent,
            settings.aetherAmoled,
            settings.cyberwareStyle
        )
    }
}

/**
 * Legacy support object for Core UI.
 * Provides easy access to the currently active skin's colors.
 */
@Immutable
object VeilOverlayPalette {
    val glowPrimary: Color @Composable get() = LocalVeilSkin.current.glowPrimary
    val glowSecondary: Color @Composable get() = LocalVeilSkin.current.glowSecondary
    val textPrimary: Color @Composable get() = LocalVeilSkin.current.textPrimary
    val textSecondary: Color @Composable get() = LocalVeilSkin.current.textSecondary
    val cardOverlay: Brush @Composable get() = SolidColor(LocalVeilSkin.current.cardOverlayColor)
    val cardOverlayColor: Color @Composable get() = LocalVeilSkin.current.cardOverlayColor
}

@Composable
fun VeilOverlayTheme(
    modContext: ModContext? = null,
    content: @Composable () -> Unit
) {
    val skin = resolveActiveSkin(modContext)

    val baseScheme = if (skin.isDark) darkColorScheme() else lightColorScheme()
    val scheme = baseScheme.copy(
        primary = skin.glowPrimary,
        onPrimary = skin.primaryButtonText,
        primaryContainer = skin.glowPrimary.copy(alpha = 0.18f),
        onPrimaryContainer = skin.textPrimary,
        secondary = skin.glowSecondary,
        onSecondary = skin.primaryButtonText,
        secondaryContainer = skin.glowSecondary.copy(alpha = 0.18f),
        onSecondaryContainer = skin.textPrimary,
        tertiary = skin.glowSecondary,
        onTertiary = skin.primaryButtonText,
        background = Color.Transparent,
        onBackground = skin.textPrimary,
        surface = skin.cardOverlayColor,
        onSurface = skin.textPrimary,
        surfaceVariant = skin.cardOverlayColor,
        onSurfaceVariant = skin.textSecondary,
        surfaceContainer = skin.cardOverlayColor,
        surfaceContainerLow = skin.cardOverlayColor,
        surfaceContainerHigh = skin.cardOverlayColor,
        surfaceContainerHighest = skin.cardOverlayColor,
        surfaceContainerLowest = skin.cardOverlayColor,
        outline = skin.glassBorder,
        outlineVariant = skin.glassBorder,
        error = Color(0xFFE5484D),
        onError = Color.White
    )

    MaterialTheme(
        colorScheme = scheme,
        typography = VeilTypography,
        shapes = VeilShapes,
        content = {
            CompositionLocalProvider(
                LocalModContext provides modContext,
                LocalVeilSkin provides skin,
                LocalContentColor provides skin.textPrimary,
                LocalTextStyle provides VeilTypography.bodyMedium.merge(
                    TextStyle(color = skin.textPrimary)
                )
            ) {
                content()
            }
        }
    )
}

@Composable
fun VeilGlassCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    icon: ImageVector? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val skin = LocalVeilSkin.current
    val isAether = skin.id == "AETHER"
    val shape = if (isAether) io.github.praynikita.veil.common.ui.util.G2RoundedRectangle(28.dp) else RoundedCornerShape(22.dp)

    Surface(
        modifier = modifier
            .shadow(
                elevation = 18.dp,
                shape = shape,
                spotColor = skin.glowPrimary.copy(alpha = 0.25f),
                ambientColor = skin.glowSecondary.copy(alpha = 0.18f),
            )
            .clip(shape)
            .border(
                BorderStroke(
                    1.dp,
                    if (isAether) SolidColor(skin.laserBorder.copy(alpha = 0.45f))
                    else Brush.linearGradient(
                        listOf(
                            skin.glowPrimary.copy(alpha = 0.55f),
                            skin.glowSecondary.copy(alpha = 0.35f),
                        )
                    )
                ),
                shape
            ),
        color = skin.cardOverlayColor,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column {
                if (title != null || subtitle != null || icon != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (icon != null) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(skin.textPrimary.copy(alpha = 0.08f))
                                    .border(1.dp, skin.textPrimary.copy(alpha = 0.10f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = skin.textPrimary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            if (title != null) {
                                Text(
                                    text = title,
                                    color = skin.textPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!subtitle.isNullOrBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = subtitle,
                                    color = skin.textSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
                Box(content = content)
            }
        }
    }
}
