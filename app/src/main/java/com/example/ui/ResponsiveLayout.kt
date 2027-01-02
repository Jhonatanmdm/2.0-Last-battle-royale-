package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

/**
 * Global landscape-first responsive layout metrics calibrated against the
 * 1920x1080 (16:9) primary reference and adapted across HD, HD+, Full HD, QHD
 * and ultrawide ratios (16:9, 18:9, 19.5:9, 20:9, 21:9) without forcing resolution.
 */
@Immutable
data class ResponsiveMetrics(
    val widthDp: Float,
    val heightDp: Float
) {
    val aspectRatio: Float = widthDp / heightDp.coerceAtLeast(1f)
    val isPortrait: Boolean = heightDp > widthDp
    val isCompactWidth: Boolean = widthDp < 720f
    val isCompactHeight: Boolean = heightDp < 382f
    val isUltraWide: Boolean = aspectRatio >= 2.02f
    val isLargeScreen: Boolean = widthDp >= 1000f && heightDp >= 520f

    val widthScale: Float = (widthDp / 800f).coerceIn(0.76f, 1.32f)
    val heightScale: Float = (heightDp / 400f).coerceIn(0.80f, 1.28f)
    val uiScale: Float = minOf(widthScale, heightScale).coerceIn(0.78f, 1.22f)
    val fontScale: Float = minOf(widthScale, heightScale).coerceIn(0.84f, 1.16f)
    val controlScale: Float = (heightDp / 400f).coerceIn(0.82f, 1.16f)

    // Lobby layout dimensions (fits cleanly from compact 600dp phones to tablets with zero overlap)
    val lobbyLeftWidth: Dp = (widthDp * (if (isCompactWidth) 0.245f else 0.255f)).coerceIn(156f, 224f).dp
    val lobbyRightWidth: Dp = (widthDp * (if (isCompactWidth) 0.21f else 0.22f)).coerceIn(140f, 192f).dp
    val lobbyStartWidth: Dp = (widthDp * (if (isCompactWidth) 0.27f else 0.275f)).coerceIn(176f, 242f).dp
    val lobbyProfileNameWidth: Dp = (widthDp * 0.12f).coerceIn(66f, 112f).dp
    val lobbyTopBarClearance: Dp = if (isCompactHeight) 49.dp else 54.dp
    val lobbyBottomClearance: Dp = if (isCompactHeight) 36.dp else 44.dp
    val lobbyRightBottomClearance: Dp = if (isCompactHeight) 60.dp else 68.dp
    val lobbyPromoHeight: Dp = if (isCompactHeight) 54.dp else 64.dp
    val lobbyBannerHeight: Dp = if (isCompactHeight) 36.dp else 46.dp
    val lobbyMenuRowHeight: Dp = if (isCompactHeight) 29.dp else 34.dp
    val lobbyRightHeroHeight: Dp = if (isCompactHeight) 52.dp else 58.dp
    val lobbyRightCardHeight: Dp = if (isCompactHeight) 42.dp else 48.dp
    val lobbyRightEventHeight: Dp = if (isCompactHeight) 46.dp else 52.dp

    // Shop & Vault responsive proportions
    val shopRailWidth: Dp = (widthDp * 0.148f).coerceIn(96f, 134f).dp
    val vaultGridColumns: Int = if (widthDp < 700f) 2 else 3
    val shopGridColumns: Int = when {
        isPortrait -> 2
        widthDp >= 1040f -> 3
        else -> 2
    }
    val shopCardHeight: Dp = when {
        isPortrait -> 182.dp
        isCompactHeight -> 120.dp
        else -> (heightDp * 0.34f).coerceIn(124f, 168f).dp
    }
    val vaultCardHeight: Dp = (heightDp * 0.265f).coerceIn(88f, 114f).dp

    // Elite Pass proportional sizing
    val eliteHeroWidth: Dp = (widthDp * 0.275f).coerceIn(170f, 242f).dp
    val eliteTrackLabelWidth: Dp = (widthDp * 0.072f).coerceIn(48f, 66f).dp
    val eliteTierWidth: Dp = (widthDp * 0.155f).coerceIn(112f, 138f).dp

    // In-match HUD proportional sizing (guarantees zero top-bar collision on 640x360 dp)
    val minimapSize: Dp = minOf(widthDp * 0.125f, heightDp * 0.245f).coerceIn(74f, 102f).dp
    val compassWidth: Dp = (widthDp * 0.245f).coerceIn(142f, 248f).dp
    val weaponSlotWidth: Dp = (widthDp * 0.225f).coerceIn(146f, 202f).dp
    val hpBarWidth: Dp = (widthDp * 0.22f).coerceIn(124f, 196f).dp

    // Entry / Auth scaling
    val entryTitleSp: TextUnit = (29f * fontScale).coerceIn(20f, 32f).sp
    val entryLogoSize: Dp = (56f * uiScale).coerceIn(42f, 62f).dp
    val entryProgressFraction: Float = when {
        isCompactWidth -> 0.86f
        isUltraWide -> 0.64f
        else -> 0.76f
    }

    fun dp(base: Float): Dp = (base * uiScale).dp
    fun sp(base: Float): TextUnit = (base * fontScale).sp
    fun drawerWidth(preferredDp: Int, maxFraction: Float = 0.50f): Dp {
        val maxAllowed = (widthDp * maxFraction).coerceAtLeast(248f)
        return preferredDp.toFloat().coerceAtMost(maxAllowed).coerceAtLeast(minOf(248f, widthDp - 24f)).dp
    }
}

val LocalResponsiveMetrics = staticCompositionLocalOf {
    ResponsiveMetrics(widthDp = 800f, heightDp = 400f)
}

@Composable
fun ProvideResponsiveMetrics(content: @Composable () -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val w = maxWidth.value.coerceAtLeast(320f)
        val h = maxHeight.value.coerceAtLeast(240f)
        val metrics = remember(w, h) { ResponsiveMetrics(widthDp = w, heightDp = h) }
        CompositionLocalProvider(LocalResponsiveMetrics provides metrics) {
            content()
        }
    }
}

/**
 * Shared offset clamping for custom HUD controls so HudEditorScreen and MatchHudOverlay
 * render at identical proportional coordinates and never clip outside the safe area.
 */
internal fun computeClampedHudOffset(
    xFrac: Float,
    yFrac: Float,
    sizePx: Float,
    maxWpx: Float,
    maxHpx: Float
): IntOffset {
    val half = sizePx / 2f
    val maxX = (maxWpx - sizePx).coerceAtLeast(0f)
    val maxY = (maxHpx - sizePx).coerceAtLeast(0f)
    return IntOffset(
        x = (xFrac * maxWpx - half).coerceIn(0f, maxX).roundToInt(),
        y = (yFrac * maxHpx - half).coerceIn(0f, maxY).roundToInt()
    )
}
