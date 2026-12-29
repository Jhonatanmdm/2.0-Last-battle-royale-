package com.example.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CrosshairColor
import com.example.data.CrosshairConfig
import com.example.data.CrosshairStyle
import com.example.ui.theme.BarlowCondensedFont
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Safe lightweight Android haptic tick for hit confirmations and headshots. */
fun triggerCombatHaptic(context: Context, isHeadshot: Boolean, isElim: Boolean) {
    try {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator == null || !vibrator.hasVibrator()) return
        val durationMs = when {
            isHeadshot && isElim -> 65L
            isHeadshot -> 42L
            isElim -> 48L
            else -> 22L
        }
        val amp = when {
            isHeadshot -> 220
            isElim -> 185
            else -> 115
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amp))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(durationMs)
        }
    } catch (_: Exception) {
        // Device without vibration motor or restricted OEM policy
    }
}

/** Crisp 60 FPS customizable crosshair + hitmarker confirmation X + headshot burst ring. */
@Composable
fun DynamicCrosshairCanvas(
    config: CrosshairConfig,
    aiming: Boolean,
    firing: Boolean,
    recoilSpread: Float,
    tightPosture: Boolean,
    hitSeq: Int,
    hitHeadshot: Boolean,
    hitCrit: Boolean,
    modifier: Modifier = Modifier
) {
    val hitAnim = remember { Animatable(0f) }
    LaunchedEffect(hitSeq) {
        if (hitSeq > 0) {
            hitAnim.snapTo(1f)
            hitAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = if (hitHeadshot) 260 else 160, easing = FastOutSlowInEasing)
            )
        }
    }

    val targetSpread = when {
        config.style == CrosshairStyle.DYNAMIC -> {
            val base = when {
                aiming -> 0.55f
                tightPosture -> 0.72f
                else -> 1.0f
            }
            val fireBoost = (if (firing) 0.75f else 0f) + recoilSpread.coerceIn(0f, 1f) * 0.85f
            base + fireBoost
        }
        aiming -> 0.72f
        tightPosture -> 0.84f
        firing -> 1.15f
        else -> 1.0f
    }

    val animatedSpread by animateFloatAsState(
        targetValue = targetSpread,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
        label = "crosshair_spread"
    )

    val mainColor = remember(config.color, config.alpha) {
        Color(config.color.argb).copy(alpha = config.alpha.coerceIn(0.3f, 1f))
    }
    val outlineColor = Color.Black.copy(alpha = (config.alpha * 0.65f).coerceIn(0.2f, 0.72f))

    Canvas(modifier = modifier.size((84f * config.sizeScale.coerceIn(0.6f, 1.8f)).dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val s = density * config.sizeScale.coerceIn(0.6f, 1.8f)
        val strokeW = (2.1f * s).coerceAtLeast(1.8f)
        val outW = strokeW + 1.8f
        val gap = (5.2f * s) * animatedSpread
        val arm = (9.5f * s)

        when (config.style) {
            CrosshairStyle.STANDARD, CrosshairStyle.DYNAMIC -> {
                // Dark readability outline first
                drawLine(outlineColor, Offset(cx - gap - arm, cy), Offset(cx - gap, cy), outW, StrokeCap.Round)
                drawLine(outlineColor, Offset(cx + gap, cy), Offset(cx + gap + arm, cy), outW, StrokeCap.Round)
                drawLine(outlineColor, Offset(cx, cy - gap - arm), Offset(cx, cy - gap), outW, StrokeCap.Round)
                drawLine(outlineColor, Offset(cx, cy + gap), Offset(cx, cy + gap + arm), outW, StrokeCap.Round)
                // Main crisp arms
                drawLine(mainColor, Offset(cx - gap - arm, cy), Offset(cx - gap, cy), strokeW, StrokeCap.Round)
                drawLine(mainColor, Offset(cx + gap, cy), Offset(cx + gap + arm, cy), strokeW, StrokeCap.Round)
                drawLine(mainColor, Offset(cx, cy - gap - arm), Offset(cx, cy - gap), strokeW, StrokeCap.Round)
                drawLine(mainColor, Offset(cx, cy + gap), Offset(cx, cy + gap + arm), strokeW, StrokeCap.Round)
                // Center precision dot
                drawCircle(outlineColor, radius = (2.2f * s) + 1.1f, center = Offset(cx, cy))
                drawCircle(mainColor, radius = 2.0f * s, center = Offset(cx, cy))
            }
            CrosshairStyle.DOT -> {
                val r = (3.4f * s) * if (firing) 1.25f else 1f
                drawCircle(outlineColor, radius = r + 1.4f, center = Offset(cx, cy))
                drawCircle(mainColor, radius = r, center = Offset(cx, cy))
            }
            CrosshairStyle.CIRCLE -> {
                val r = (11.5f * s) * animatedSpread.coerceIn(0.68f, 1.55f)
                drawCircle(outlineColor, radius = r, center = Offset(cx, cy), style = Stroke(width = outW))
                drawCircle(mainColor, radius = r, center = Offset(cx, cy), style = Stroke(width = strokeW))
                drawCircle(outlineColor, radius = (2.0f * s) + 1.0f, center = Offset(cx, cy))
                drawCircle(mainColor, radius = 1.9f * s, center = Offset(cx, cy))
            }
        }

        // Hit confirmation X overlay & headshot shockwave ring
        val hv = hitAnim.value
        if (hv > 0.01f) {
            val hColor = when {
                hitHeadshot -> Color(0xFFEF4444).copy(alpha = hv)
                hitCrit -> Color(0xFFFACC15).copy(alpha = hv)
                else -> Color.White.copy(alpha = hv)
            }
            val inner = (4.5f + (1f - hv) * (if (hitHeadshot) 7f else 3.5f)) * s
            val outer = (if (hitHeadshot) 19f else 13.5f) * s + (1f - hv) * 6f * s
            val hw = if (hitHeadshot) 3.4f * s else 2.5f * s
            listOf(-1f to -1f, 1f to -1f, -1f to 1f, 1f to 1f).forEach { (dx, dy) ->
                drawLine(
                    color = Color.Black.copy(alpha = hv * 0.65f),
                    start = Offset(cx + dx * inner, cy + dy * inner),
                    end = Offset(cx + dx * outer, cy + dy * outer),
                    strokeWidth = hw + 1.8f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = hColor,
                    start = Offset(cx + dx * inner, cy + dy * inner),
                    end = Offset(cx + dx * outer, cy + dy * outer),
                    strokeWidth = hw,
                    cap = StrokeCap.Round
                )
            }
            if (hitHeadshot) {
                val ringR = (10f + (1f - hv) * 26f) * s
                drawCircle(
                    color = Color(0xFFEF4444).copy(alpha = hv * 0.85f),
                    radius = ringR,
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.6f * hv + 0.8f)
                )
            }
        }
    }
}

/** Custom crisp skull icon + tabular kill count badge. */
@Composable
fun SkullKillCounterBadge(kills: Int, modifier: Modifier = Modifier) {
    Surface(
        color = Color(0xDC991B1B),
        shape = RoundedCornerShape(5.dp),
        border = BorderStroke(1.dp, Color(0xFFFCA5A5).copy(alpha = 0.65f)),
        modifier = modifier.testTag("hud_skull_kill_counter")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SkullGlyph(tint = Color.White, sizeDp = 14.dp)
            Text(
                text = "$kills",
                color = Color.White,
                fontFamily = JetBrainsMonoFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp
            )
        }
    }
}

@Composable
fun SkullGlyph(tint: Color, sizeDp: Dp = 14.dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        // Cranium
        drawCircle(
            color = tint,
            radius = w * 0.36f,
            center = Offset(w * 0.5f, h * 0.38f)
        )
        // Jaw
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.28f, h * 0.56f),
            size = Size(w * 0.44f, h * 0.30f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        // Dark eye sockets
        drawCircle(Color(0xFF0A0F1A), radius = w * 0.105f, center = Offset(w * 0.36f, h * 0.41f))
        drawCircle(Color(0xFF0A0F1A), radius = w * 0.105f, center = Offset(w * 0.64f, h * 0.41f))
        // Nose & jaw notches
        drawLine(Color(0xFF0A0F1A), Offset(w * 0.5f, h * 0.50f), Offset(w * 0.5f, h * 0.59f), strokeWidth = w * 0.07f)
        drawLine(Color(0xFF0A0F1A), Offset(w * 0.42f, h * 0.72f), Offset(w * 0.42f, h * 0.86f), strokeWidth = w * 0.06f)
        drawLine(Color(0xFF0A0F1A), Offset(w * 0.58f, h * 0.72f), Offset(w * 0.58f, h * 0.86f), strokeWidth = w * 0.06f)
    }
}

/** Structured top-left kill feed: [Killer] [Weapon Icon] [HS Icon] [Victim]. */
@Composable
fun TacticalKillFeed(
    entries: List<KillFeedEntry>,
    modifier: Modifier = Modifier
) {
    if (entries.isEmpty()) return
    Column(
        modifier = modifier.widthIn(max = 232.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        entries.take(4).forEach { e ->
            if (e.killer.isNotBlank() && e.victim.isNotBlank()) {
                val accent = when {
                    e.isLocalKill && e.headshot -> Color(0xFFEF4444)
                    e.isLocalKill -> SunsetGold
                    e.headshot -> Color(0xFFF97316)
                    else -> Color(0x9938BDF8)
                }
                val glyphKind = weaponGlyphKind(e.weaponId)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    if (e.isLocalKill) Color(0xCC1E1608) else Color(0xBB071120),
                                    Color(0x88071120)
                                )
                            )
                        )
                        .border(0.8.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(4.dp)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.width(3.dp).height(20.dp).background(accent))
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = e.killer,
                            color = if (e.isLocalKill) SunsetGold else Color(0xFFE2E8F0),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 68.dp)
                        )
                        WeaponSilhouetteGlyph(
                            kind = glyphKind,
                            tint = if (e.headshot) Color(0xFFFCA5A5) else Color.White,
                            modifier = Modifier.width(24.dp).height(11.dp)
                        )
                        if (e.headshot) {
                            HeadshotTargetBadge(sizeDp = 12.dp)
                        }
                        Text(
                            text = e.victim,
                            color = if (e.headshot) Color(0xFFFECACA) else Color(0xFFCBD5E1),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 68.dp)
                        )
                    }
                }
            } else if (e.systemText.isNotBlank()) {
                Surface(
                    color = Color(0xB8071120),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(0.8.dp, CyberCyan.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = e.systemText,
                        color = Color(0xFFE2E8F0),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

private fun weaponGlyphKind(weaponId: String): String = when {
    weaponId.startsWith("sniper") -> "SNIPER"
    weaponId.startsWith("sg_") -> "SHOTGUN"
    weaponId.startsWith("pistol") || weaponId.contains("desert") -> "PISTOL"
    weaponId.startsWith("melee") -> "FIST"
    else -> "RIFLE"
}

@Composable
private fun HeadshotTargetBadge(sizeDp: Dp = 12.dp) {
    Canvas(modifier = Modifier.size(sizeDp)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.42f
        drawCircle(Color(0xFFEF4444), radius = r, center = c, style = Stroke(width = 1.6f))
        drawLine(Color(0xFFEF4444), Offset(c.x - r * 1.25f, c.y), Offset(c.x + r * 1.25f, c.y), strokeWidth = 1.4f)
        drawLine(Color(0xFFEF4444), Offset(c.x, c.y - r * 1.25f), Offset(c.x, c.y + r * 1.25f), strokeWidth = 1.4f)
        drawCircle(Color(0xFFFACC15), radius = r * 0.35f, center = c)
    }
}

/** Center animated Elimination Banner + 8-tier Kill Streak Banner with burst particles. */
@Composable
fun EliminationAndStreakBanner(
    hud: HudState,
    modifier: Modifier = Modifier
) {
    var showElim by remember { mutableStateOf(false) }
    val burst = remember { Animatable(0f) }

    LaunchedEffect(hud.elimSeq) {
        if (hud.elimSeq > 0 && hud.elimVictimName.isNotBlank()) {
            showElim = true
            burst.snapTo(0f)
            burst.animateTo(1f, animationSpec = tween(680, easing = FastOutSlowInEasing))
            delay(1800L)
            showElim = false
        }
    }

    val streakStyle = remember(hud.streakCount) { streakVisualFor(hud.streakCount) }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Particle burst ring behind center banner
        if (showElim && burst.value < 0.99f) {
            val p = burst.value
            val pColor = if (hud.elimHeadshot) Color(0xFFEF4444) else SunsetGold
            Canvas(modifier = Modifier.size(210.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawCircle(
                    color = pColor.copy(alpha = (1f - p) * 0.65f),
                    radius = 22f + p * 82f,
                    center = Offset(cx, cy),
                    style = Stroke(width = (5f * (1f - p)).coerceAtLeast(1f))
                )
                for (i in 0 until 12) {
                    val angle = (i * 30.0) * PI / 180.0
                    val dist = 26f + p * 74f
                    val px = cx + (cos(angle) * dist).toFloat()
                    val py = cy + (sin(angle) * dist).toFloat()
                    val dotCol = if (i % 2 == 0) pColor else Color.White
                    drawCircle(
                        color = dotCol.copy(alpha = (1f - p).coerceIn(0f, 1f)),
                        radius = (5.2f * (1f - p * 0.5f)),
                        center = Offset(px, py)
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
            AnimatedVisibility(
                visible = showElim && hud.elimVictimName.isNotBlank(),
                enter = scaleIn(initialScale = 0.68f, animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium)) + fadeIn(),
                exit = scaleOut(targetScale = 1.08f) + fadeOut()
            ) {
                val primary = if (hud.elimHeadshot) Color(0xFFEF4444) else SunsetGold
                val secondary = if (hud.elimHeadshot) Color(0xFF7F1D1D) else Color(0xFF1E293B)
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, secondary.copy(alpha = 0.88f), Color.Transparent)
                            )
                        )
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SkullGlyph(tint = primary, sizeDp = 18.dp)
                        Text(
                            text = if (hud.elimHeadshot) "HEADSHOT!" else "ELIMINADO!",
                            fontFamily = BarlowCondensedFont,
                            fontSize = if (hud.elimHeadshot) 28.sp else 24.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 1.4.sp,
                            color = primary
                        )
                    }
                    Text(
                        text = "Você eliminou ${hud.elimVictimName}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }

            AnimatedVisibility(
                visible = hud.streakBanner.isNotBlank() && showElim,
                enter = scaleIn(initialScale = 0.55f, animationSpec = spring(dampingRatio = 0.52f)) + fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Brush.horizontalGradient(listOf(streakStyle.first, streakStyle.second)))
                        .border(1.4.dp, Color.White.copy(alpha = 0.78f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 14.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = hud.streakBanner,
                        fontFamily = BarlowCondensedFont,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 1.2.sp,
                        color = streakStyle.third
                    )
                }
            }
        }
    }
}

private fun streakVisualFor(streak: Int): Triple<Color, Color, Color> = when {
    streak >= 8 -> Triple(Color(0xFFFACC15), Color(0xFFEA580C), Color(0xFF140B02)) // Legendary
    streak == 7 -> Triple(Color(0xFFFDE047), Color(0xFFEAB308), Color(0xFF1C1917)) // Godlike
    streak == 6 -> Triple(Color(0xFF9333EA), Color(0xFFEC4899), Color.White)       // Monster Kill
    streak == 5 -> Triple(Color(0xFFDC2626), Color(0xFFBE185D), Color.White)       // Penta Kill
    streak == 4 -> Triple(Color(0xFFEA580C), Color(0xFFDC2626), Color.White)       // Quadra Kill
    streak == 3 -> Triple(Color(0xFFF59E0B), Color(0xFFEA580C), Color(0xFF0A0F1A)) // Triple Kill
    streak == 2 -> Triple(Color(0xFFFACC15), Color(0xFFF59E0B), Color(0xFF0A0F1A)) // Double Kill
    else        -> Triple(Color(0xFF0EA5E9), Color(0xFF22D3EE), Color(0xFF041422)) // 1 Abate
}

/** Interactive Crosshair Customizer embedded inside SettingsPanel. */
@Composable
fun CrosshairSettingsSection(
    config: CrosshairConfig,
    onConfigChanged: (CrosshairConfig) -> Unit
) {
    var testFiring by remember { mutableStateOf(false) }
    var testHitSeq by remember { mutableStateOf(0) }
    var testHeadshot by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0B1526),
        border = BorderStroke(1.2.dp, CyberCyan.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "MIRA DE COMBATE",
                        fontFamily = BarlowCondensedFont,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = CyberCyan
                    )
                    Text(
                        "Prévia ao vivo • 60 FPS",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (testFiring) Color(0xFFDC2626) else Color(0xFF1E293B),
                        border = BorderStroke(1.dp, if (testFiring) Color(0xFFFCA5A5) else CyberCyan.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable {
                                testFiring = !testFiring
                                if (testFiring) {
                                    testHeadshot = !testHeadshot
                                    testHitSeq++
                                }
                            }
                            .testTag("crosshair_preview_test_btn")
                    ) {
                        Text(
                            text = if (testFiring) "PARAR" else "TESTAR",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Live dark tactical preview viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF16335A), Color(0xFF0E1D34), Color(0xFF1B2B22)))
                    )
                    .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                DynamicCrosshairCanvas(
                    config = config,
                    aiming = false,
                    firing = testFiring,
                    recoilSpread = if (testFiring) 0.7f else 0f,
                    tightPosture = false,
                    hitSeq = testHitSeq,
                    hitHeadshot = testHeadshot,
                    hitCrit = !testHeadshot
                )
            }

            // Style chips
            Text("ESTILO DA MIRA", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CrosshairStyle.entries.forEach { style ->
                    val selected = config.style == style
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (selected) CyberCyan.copy(alpha = 0.22f) else Color(0xFF111C2F))
                            .border(1.2.dp, if (selected) CyberCyan else Color(0x33FFFFFF), RoundedCornerShape(7.dp))
                            .clickable { onConfigChanged(config.copy(style = style)) }
                            .padding(vertical = 8.dp)
                            .testTag("crosshair_style_${style.id.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = style.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selected) CyberCyan else TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Color swatches
            Text("COR DA MIRA", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CrosshairColor.entries.forEach { colorOpt ->
                    val selected = config.color == colorOpt
                    val c = Color(colorOpt.argb)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (selected) Color(0xFF1E293B) else Color(0xFF111C2F))
                            .border(1.4.dp, if (selected) c else Color(0x28FFFFFF), RoundedCornerShape(7.dp))
                            .clickable { onConfigChanged(config.copy(color = colorOpt)) }
                            .padding(vertical = 6.dp)
                            .testTag("crosshair_color_${colorOpt.id.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(1.dp, Color.Black.copy(alpha = 0.6f), CircleShape)
                        )
                        Text(
                            text = colorOpt.label,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Size & Opacity sliders
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "TAMANHO: ${(config.sizeScale * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary
                )
                Slider(
                    value = config.sizeScale,
                    onValueChange = { onConfigChanged(config.copy(sizeScale = it)) },
                    valueRange = 0.6f..1.8f,
                    colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan)
                )
                Text(
                    "TRANSPARÊNCIA: ${(config.alpha * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary
                )
                Slider(
                    value = config.alpha,
                    onValueChange = { onConfigChanged(config.copy(alpha = it)) },
                    valueRange = 0.3f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = SunsetGold, activeTrackColor = SunsetGold)
                )
            }
        }
    }
}
