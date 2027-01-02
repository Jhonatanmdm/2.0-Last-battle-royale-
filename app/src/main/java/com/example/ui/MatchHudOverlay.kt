package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AirlineSeatFlat
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FlightLand
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.data.CrosshairConfig
import com.example.data.GameCatalog
import com.example.data.HudLayoutConfig
import com.example.data.VaultCatalog
import com.example.data.VaultLoadout
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SolarYellow
import com.example.ui.theme.TextPrimary
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

private val RefControlFill = Color(0x660B1220)
private val RefControlActiveFill = Color(0xCC1E293B)
private val RefControlStroke = Color(0xCCFFFFFF)

@Composable
fun MatchHudOverlay(
    hud: HudState,
    weaponName: String,
    isTraining: Boolean,
    muted: Boolean,
    onJoystick: (Float, Float) -> Unit,
    onFireChanged: (Boolean) -> Unit,
    onToggleAim: () -> Unit,
    onToggleCrouch: () -> Unit,
    onToggleProne: () -> Unit = {},
    onToggleSprint: (Boolean) -> Unit,
    onSwitchWeapon: (String) -> Unit,
    onJump: () -> Unit,
    onReload: () -> Unit,
    onThrowGrenade: () -> Unit = {},
    onDeployGloo: () -> Unit = {},
    onUseMedkit: () -> Unit = {},
    onInteract: () -> Unit = {},
    onPickupLoot: (String) -> Unit = {},
    onEject: () -> Unit,
    onToggleMute: () -> Unit,
    onLeave: () -> Unit,
    hudLayout: HudLayoutConfig = HudLayoutConfig(),
    equippedEmotes: List<String> = VaultLoadout.DEFAULT_EQUIPPED_EMOTES,
    onPlayEmote: (String) -> Unit = {},
    playerName: String = "Operador",
    playerNumericId: String = "100000001",
    modeLabel: String = "Clássico",
    crosshairConfig: CrosshairConfig = CrosshairConfig()
) {
    val context = LocalContext.current
    var showInventory by remember { mutableStateOf(false) }
    var showFullMap by remember { mutableStateOf(false) }
    var showEmoteBar by remember { mutableStateOf(false) }
    var mapMarker by remember { mutableStateOf<Pair<Float, Float>?>(null) }

    LaunchedEffect(hud.hitSeq) {
        if (hud.hitSeq > 0 && hud.phase == "GROUND" && !hud.matchEnded) {
            triggerCombatHaptic(context, isHeadshot = hud.hitHeadshot, isElim = false)
        }
    }
    LaunchedEffect(hud.elimSeq) {
        if (hud.elimSeq > 0 && hud.phase == "GROUND" && !hud.matchEnded) {
            triggerCombatHaptic(context, isHeadshot = hud.elimHeadshot, isElim = true)
        }
    }

    val activeWeaponName = remember(hud.selectedWeaponId, weaponName) {
        GameCatalog.weaponById(hud.selectedWeaponId).name.ifEmpty { weaponName }
    }
    val zoneMin = (hud.zoneTimerSec / 60).toString().padStart(2, '0')
    val zoneSec = (hud.zoneTimerSec % 60).toString().padStart(2, '0')

    val rm = LocalResponsiveMetrics.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Directional damage arc indicator
        if (hud.damageDirDeg >= 0f && !hud.matchEnded) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = minOf(size.width, size.height) * 0.29f
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawArc(
                    color = CrimsonAlert.copy(alpha = 0.78f),
                    startAngle = hud.damageDirDeg - 118f,
                    sweepAngle = 56f,
                    useCenter = false,
                    topLeft = Offset(cx - r, cy - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 9f, cap = StrokeCap.Round)
                )
            }
        }

        // Pulsing crimson danger edge vignette when HP is critically low (<= 35)
        if (hud.phase == "GROUND" && hud.hp in 1..35 && !hud.matchEnded) {
            val pulseAnim = rememberInfiniteTransition(label = "low_hp_pulse")
            val pulseAlpha by pulseAnim.animateFloat(
                initialValue = 0.22f,
                targetValue = 0.56f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 650, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "low_hp_alpha"
            )
            val severity = ((35 - hud.hp).toFloat() / 35f).coerceIn(0.35f, 1f)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxDim = maxOf(size.width, size.height)
                drawRect(
                    brush = Brush.radialGradient(
                        0.45f to Color.Transparent,
                        1.0f to CrimsonAlert.copy(alpha = pulseAlpha * severity),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = maxDim * 0.62f
                    )
                )
            }
        }

        // Crosshair reticle & tactical mil-dot sniper scope (works for ALL 3 sniper rifles!)
        if (hud.phase == "GROUND" && !hud.matchEnded) {
            val isSniperEquipped = hud.selectedWeaponId == "sniper_apex" ||
                hud.selectedWeaponId == "sniper_kar98k"
            if (!(hud.aiming && isSniperEquipped)) {
                DynamicCrosshairCanvas(
                    config = crosshairConfig,
                    aiming = hud.aiming,
                    firing = hud.firing,
                    recoilSpread = hud.recoilSpread,
                    tightPosture = hud.proning || hud.crouching,
                    hitSeq = hud.hitSeq,
                    hitHeadshot = hud.hitHeadshot,
                    hitCrit = hud.hitCrit,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            if (hud.aiming && isSniperEquipped) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = minOf(size.width, size.height) * 0.37f
                    drawRect(color = Color(0xD8000000), topLeft = Offset.Zero, size = Size(cx - radius, size.height))
                    drawRect(color = Color(0xD8000000), topLeft = Offset(cx + radius, 0f), size = Size(size.width - (cx + radius), size.height))
                    drawCircle(color = CyberCyan.copy(alpha = 0.85f), radius = radius, center = Offset(cx, cy), style = Stroke(width = 3.2f))
                    drawCircle(color = Color(0x55FFFFFF), radius = radius + 6f, center = Offset(cx, cy), style = Stroke(width = 1.2f))
                    drawLine(CyberCyan.copy(alpha = 0.9f), Offset(cx - radius, cy), Offset(cx + radius, cy), strokeWidth = 1.5f)
                    drawLine(CyberCyan.copy(alpha = 0.9f), Offset(cx, cy - radius), Offset(cx, cy + radius), strokeWidth = 1.5f)
                    // Mil-dot rangefinder tick marks
                    for (step in -3..3) {
                        if (step == 0) continue
                        val d = step * (radius * 0.16f)
                        val tick = if (abs(step) == 2) 10f else 6f
                        drawLine(Color(0xDDF8FAFC), Offset(cx + d, cy - tick), Offset(cx + d, cy + tick), strokeWidth = 1.6f)
                        drawLine(Color(0xDDF8FAFC), Offset(cx - tick, cy + d), Offset(cx + tick, cy + d), strokeWidth = 1.6f)
                    }
                    drawCircle(CrimsonAlert, radius = 3.2f, center = Offset(cx, cy))
                }
                Surface(
                    color = Color(0xAA070A11),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp)
                ) {
                    Text(
                        "MIRA 4X • ${activeWeaponName.uppercase()}",
                        color = CyberCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // TOP-LEFT: Interactive Zoomed Minimap (tap to open full-screen map) + live region name
        Column(
            modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box {
                TacticalMiniMap(
                    hud = hud,
                    markerPos = mapMarker,
                    onClick = { showFullMap = true },
                    sizeDp = rm.minimapSize
                )
                Surface(
                    color = Color(0xD8070A11),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 3.dp)
                        .widthIn(max = (rm.minimapSize - 6.dp).coerceAtLeast(60.dp))
                ) {
                    Text(
                        hud.regionName.ifBlank { "ILHA SOLARIS" },
                        color = Color.White,
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
            if (isTraining) {
                Surface(color = Color(0xBB0F172A), shape = RoundedCornerShape(4.dp), modifier = Modifier.padding(top = 2.dp)) {
                    Text(
                        "BR BOTS",
                        color = AmberGold,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
            if (hud.phase == "GROUND" && !hud.matchEnded && hud.killFeedItems.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                TacticalKillFeed(
                    entries = hud.killFeedItems,
                    modifier = Modifier.align(Alignment.Start)
                )
            }
        }

        // TOP-CENTER: Compass + Safe Zone Banner + Kill Feed
        Column(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CompassStrip(
                playerYawRad = hud.playerYaw,
                playerX = hud.playerX,
                playerZ = hud.playerZ,
                markerPos = mapMarker,
                widthDp = rm.compassWidth
            )

            Surface(
                color = if (!hud.inZone) CrimsonAlert.copy(alpha = 0.88f) else Color(0x99071022),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, if (!hud.inZone) Color.White.copy(alpha = 0.8f) else SolarYellow.copy(alpha = 0.65f)),
                modifier = Modifier.widthIn(max = (rm.widthDp - rm.minimapSize.value - 246f).coerceAtLeast(148f).dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = if (rm.isCompactWidth) 7.dp else 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        Icons.Filled.HourglassEmpty,
                        contentDescription = "Zona segura",
                        tint = if (!hud.inZone) Color.White else SolarYellow,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = when {
                            !hud.inZone -> "FORA DA ZONA! (${hud.zoneDistance}m)"
                            hud.zoneShrinking -> "Zona Fase ${hud.zonePhase} diminuindo • $zoneMin:$zoneSec"
                            else -> "A zona segura irá diminuir em $zoneMin:$zoneSec"
                        },
                        color = if (!hud.inZone) Color.White else SolarYellow,
                        fontSize = if (rm.isCompactWidth) 9.5.sp else 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

        }

        // Dramatic centered Elimination & 8-tier Kill Streak Banner
        if (hud.phase == "GROUND" && !hud.matchEnded) {
            EliminationAndStreakBanner(
                hud = hud,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 74.dp)
            )
        }

        // TOP-RIGHT: Alive (Blue) + Kills (Red) + Audio/Leave + Reference-style Weapon Silhouette Cards
        Column(
            modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(if (rm.isCompactWidth) 2.dp else 4.dp)) {
                Surface(color = Color(0xD80284C7), shape = RoundedCornerShape(4.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (rm.isCompactWidth) 5.dp else 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = "Vivos", tint = Color.White, modifier = Modifier.size(13.dp))
                        Text("${hud.aliveTargets}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                }
                SkullKillCounterBadge(kills = hud.kills)
                if (hud.phase == "GROUND" && !hud.matchEnded) {
                    Surface(
                        color = if (showEmoteBar) Color(0xD8F59E0B) else RefControlFill,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, if (showEmoteBar) Color(0xFFFACC15) else Color(0x66FFFFFF))
                    ) {
                        IconButton(
                            onClick = { showEmoteBar = !showEmoteBar },
                            modifier = Modifier.testTag("hud_emotes_button")
                        ) {
                            Icon(
                                Icons.Filled.SentimentSatisfiedAlt,
                                contentDescription = "Emotes",
                                tint = if (showEmoteBar) Color(0xFF0A1326) else Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
                Surface(color = RefControlFill, shape = CircleShape, border = BorderStroke(1.dp, Color(0x66FFFFFF))) {
                    IconButton(onClick = onToggleMute, modifier = Modifier.testTag("hud_mute_button")) {
                        Icon(
                            if (muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            contentDescription = "Áudio",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(color = RefControlFill, shape = CircleShape, border = BorderStroke(1.dp, Color(0x66FFFFFF))) {
                    IconButton(onClick = onLeave, modifier = Modifier.testTag("hud_leave_button")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Sair da partida",
                            tint = Color(0xFFFCA5A5),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (hud.phase == "GROUND") {
                val hasPrimary = hud.primaryWeaponId.isNotBlank()
                val primaryActive = hasPrimary && hud.selectedWeaponId == hud.primaryWeaponId
                Surface(
                    color = if (primaryActive) Color(0xB80E2E54) else Color(0x880B182E),
                    shape = RoundedCornerShape(5.dp),
                    border = BorderStroke(if (primaryActive) 1.5.dp else 1.dp, if (primaryActive) Color.White else Color(0x66FFFFFF)),
                    modifier = Modifier
                        .width(rm.weaponSlotWidth)
                        .height(50.dp)
                        .clickable(enabled = hasPrimary) { onSwitchWeapon(hud.primaryWeaponId) }
                        .testTag("weapon_slot_primary")
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = when {
                                        !hasPrimary -> "VAZIO"
                                        primaryActive -> "${hud.ammo}/${hud.reserveAmmo}"
                                        else -> "${hud.slotAmmo[hud.primaryWeaponId] ?: GameCatalog.weaponById(hud.primaryWeaponId).magSize}"
                                    },
                                    color = if (hasPrimary) Color.White else Color(0xFF94A3B8),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = when {
                                        !hasPrimary -> "PEGUE ARMA NO CHÃO"
                                        hud.reloading && primaryActive -> "RECARREGANDO..."
                                        else -> GameCatalog.weaponById(hud.primaryWeaponId).name
                                    },
                                    color = if (hud.reloading && primaryActive) SolarYellow else if (hasPrimary) Color(0xFFDCE7F3) else Color(0xFFFACC15),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (hasPrimary) {
                                val glyphKind = when {
                                    hud.primaryWeaponId.startsWith("sniper") -> "SNIPER"
                                    hud.primaryWeaponId.startsWith("sg_") -> "SHOTGUN"
                                    else -> "RIFLE"
                                }
                                WeaponSilhouetteGlyph(glyphKind, Color.White, Modifier.width(74.dp).height(28.dp))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(Color(0x44FFFFFF))
                        ) {
                            val frac = if (hasPrimary) (hud.ammo.toFloat() / hud.magSize.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) else 0f
                            val lowAmmo = primaryActive && hasPrimary && frac <= 0.25f && !hud.reloading
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(if (primaryActive) frac else if (hasPrimary) 1f else 0f)
                                    .height(3.dp)
                                    .background(
                                        when {
                                            hud.reloading && primaryActive -> SolarYellow
                                            lowAmmo -> CrimsonAlert
                                            else -> Color.White
                                        }
                                    )
                            )
                        }
                    }
                }

                Row(modifier = Modifier.width(rm.weaponSlotWidth), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    listOf(
                        Triple(hud.secondaryWeaponId, "SHOTGUN", if (hud.secondaryWeaponId.isNotBlank()) (hud.slotAmmo[hud.secondaryWeaponId]?.toString() ?: "0") else "—"),
                        Triple(hud.pistolWeaponId, "PISTOL", if (hud.pistolWeaponId.isNotBlank()) (hud.slotAmmo[hud.pistolWeaponId]?.toString() ?: "0") else "—"),
                        Triple("melee_fists", "FIST", "∞")
                    ).forEach { (wId, kind, ammoTxt) ->
                        val hasSlot = wId.isNotBlank()
                        val active = hasSlot && hud.selectedWeaponId == wId
                        Surface(
                            color = if (active) Color(0xB80E2E54) else Color(0x880B182E),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) Color.White else Color(0x60FFFFFF)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable(enabled = hasSlot) { onSwitchWeapon(wId) }
                                .testTag("weapon_slot_${if (hasSlot) wId else kind.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(3.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (kind == "FIST") {
                                    Icon(Icons.Filled.SportsMma, contentDescription = "Punho", tint = Color.White, modifier = Modifier.size(22.dp))
                                } else {
                                    WeaponSilhouetteGlyph(kind, if (hasSlot) Color.White else Color(0x55FFFFFF), Modifier.width(42.dp).height(20.dp))
                                }
                                Text(
                                    text = if (active && wId != "melee_fists") "${hud.ammo}" else ammoTxt,
                                    color = if (hasSlot) Color.White else Color(0xFF94A3B8),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Expandable 5-slot universal Emotes quick bar during grounded match play
        if (showEmoteBar && hud.phase == "GROUND" && !hud.matchEnded) {
            val emotesToShow = equippedEmotes.mapNotNull { id -> VaultCatalog.byId(id) }.take(5)
            Surface(
                color = Color(0xE00A1326),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, Color(0xCCFACC15)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp)
                    .testTag("hud_emote_bar")
            ) {
                if (emotesToShow.isEmpty()) {
                    Text(
                        "Equipe emotes no Cofre (até 5)",
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .widthIn(max = (rm.widthDp - 32f).coerceAtLeast(220f).dp)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 6.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        emotesToShow.forEachIndexed { idx, emote ->
                            val accent = try {
                                Color(android.graphics.Color.parseColor(emote.swatchHex))
                            } catch (_: Exception) {
                                SolarYellow
                            }
                            Surface(
                                color = Color(0xCC111D38),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.85f)),
                                modifier = Modifier
                                    .widthIn(min = 60.dp)
                                    .height(50.dp)
                                    .clickable {
                                        onPlayEmote(emote.emoteId ?: emote.id)
                                        showEmoteBar = false
                                    }
                                    .testTag("hud_emote_slot_${idx + 1}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        "${idx + 1}",
                                        color = accent,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Text(
                                        emote.name.substringBefore(" "),
                                        color = Color.White,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Plane eject button + tactical flight progress bar
        if (hud.phase == "PLANE" && !hud.matchEnded) {
            val pct = (hud.planeProgress.coerceIn(0f, 1f) * 100f).toInt()
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 44.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xBB070D19),
                    border = BorderStroke(1.dp, SolarYellow.copy(alpha = 0.65f)),
                    modifier = Modifier.width(236.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "C-170 VALKYRIE • ALT 108m",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                            Text(
                                text = "$pct%",
                                color = SolarYellow,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            )
                        }
                        LinearProgressIndicator(
                            progress = { hud.planeProgress.coerceIn(0f, 1f) },
                            color = SolarYellow,
                            trackColor = Color(0x33FFFFFF),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onEject,
                    colors = ButtonDefaults.buttonColors(containerColor = SolarYellow, contentColor = ObsidianDeep),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("eject_plane_button")
                ) {
                    Icon(Icons.Filled.FlightTakeoff, contentDescription = "Saltar do avião")
                    Spacer(Modifier.width(8.dp))
                    Text("SALTAR DO AVIÃO", fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }
        }

        // Skydiving / Parachute stage banner & manual deploy trigger
        if (hud.phase == "DROPPING" && !hud.matchEnded) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.56f),
                    border = BorderStroke(1.dp, if (hud.dropStage == "FREEFALL") SolarYellow.copy(alpha = 0.7f) else CyberCyan.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = if (hud.dropStage == "FREEFALL") "QUEDA LIVRE • ${hud.altitudeM}m" else "PARAQUEDAS • ${hud.altitudeM}m",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                if (hud.dropStage == "FREEFALL") {
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onJump,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianDeep),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("deploy_parachute_button")
                    ) {
                        Icon(Icons.Filled.FlightLand, contentDescription = "Abrir paraquedas")
                        Spacer(Modifier.width(6.dp))
                        Text("ABRIR PARAQUEDAS", fontWeight = FontWeight.Black, fontSize = 13.sp)
                    }
                }
            }
        }

        // MOVABLE HUD CONTROLS (configured by Settings -> Personalizar Controles)
        if ((hud.phase == "GROUND" || hud.phase == "DROPPING") && !hud.matchEnded) {
            val density = LocalDensity.current
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val maxWpx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                val maxHpx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

                fun place(id: String, baseDp: Dp): Triple<IntOffset, Dp, Float> {
                    val slot = hudLayout.slot(id)
                    val visualDp = (baseDp * rm.controlScale * slot.scale).coerceAtLeast(48.dp)
                    val sizePx = with(density) { visualDp.toPx() }
                    return Triple(
                        computeClampedHudOffset(slot.xFrac, slot.yFrac, sizePx, maxWpx, maxHpx),
                        visualDp,
                        slot.alpha
                    )
                }

                // Virtual Joystick (ground + dropping)
                run {
                    val (off, sz, al) = place(HudLayoutConfig.ID_JOYSTICK, 132.dp)
                    VirtualJoystick(
                        onMove = onJoystick,
                        modifier = Modifier
                            .offset { off }
                            .size(sz)
                            .alpha(al)
                    )
                }

                if (hud.phase == "GROUND") {
                    // Sprint lock
                    run {
                        val (off, sz, al) = place(HudLayoutConfig.ID_SPRINT, 52.dp)
                        ReferenceCircleButton(
                            sizeDp = sz,
                            active = hud.sprintLocked,
                            activeRing = SolarYellow,
                            contentDesc = "Correr automático",
                            testTag = "hud_sprint_button",
                            modifier = Modifier.offset { off }.alpha(al),
                            onClick = { onToggleSprint(!hud.sprintLocked) }
                        ) {
                            Icon(
                                Icons.Filled.DirectionsRun,
                                contentDescription = "Correr",
                                tint = if (hud.sprintLocked) SolarYellow else Color.White,
                                modifier = Modifier.size(sz * 0.52f)
                            )
                        }
                    }

                    // Backpack
                    run {
                        val (off, sz, al) = place(HudLayoutConfig.ID_BACKPACK, 50.dp)
                        ReferenceConsumableButton(
                            icon = Icons.Filled.Backpack,
                            count = hud.nearbyLoot.size,
                            ringColor = SolarYellow,
                            contentDesc = "Abrir mochila",
                            active = true,
                            testTag = "hud_backpack_button",
                            sizeDp = sz,
                            modifier = Modifier.offset { off }.alpha(al)
                        ) { showInventory = true }
                    }

                    // Medkit
                    run {
                        val (off, sz, al) = place(HudLayoutConfig.ID_MEDKIT, 50.dp)
                        ReferenceConsumableButton(
                            icon = Icons.Filled.MedicalServices,
                            count = hud.medkits,
                            ringColor = if (hud.healing) EmeraldReady else RefControlStroke,
                            contentDesc = "Usar kit médico",
                            active = hud.healing,
                            testTag = "hud_medkit_button",
                            sizeDp = sz,
                            modifier = Modifier.offset { off }.alpha(al),
                            onClick = onUseMedkit
                        )
                    }

                    // Grenade
                    run {
                        val (off, sz, al) = place(HudLayoutConfig.ID_GRENADE, 50.dp)
                        ReferenceConsumableButton(
                            icon = Icons.Filled.Whatshot,
                            count = hud.grenades,
                            ringColor = RefControlStroke,
                            contentDesc = "Lançar granada",
                            active = false,
                            testTag = "hud_grenade_button",
                            sizeDp = sz,
                            modifier = Modifier.offset { off }.alpha(al),
                            onClick = onThrowGrenade
                        )
                    }

                    // Gloo Wall
                    run {
                        val (off, sz, al) = place(HudLayoutConfig.ID_GLOO, 50.dp)
                        ReferenceConsumableButton(
                            icon = Icons.Filled.AcUnit,
                            count = hud.glooWalls,
                            ringColor = CyberCyan.copy(alpha = 0.85f),
                            contentDesc = "Parede de gelo",
                            active = false,
                            testTag = "hud_gloo_button",
                            sizeDp = sz,
                            modifier = Modifier.offset { off }.alpha(al),
                            onClick = onDeployGloo
                        )
                    }

                    // Aim / Scope
                    run {
                        val (off, sz, al) = place(HudLayoutConfig.ID_AIM, 56.dp)
                        ReferenceCircleButton(
                            sizeDp = sz,
                            active = hud.aiming,
                            activeRing = CyberCyan,
                            contentDesc = "Mirar",
                            testTag = "hud_aim_button",
                            modifier = Modifier.offset { off }.alpha(al),
                            onClick = onToggleAim
                        ) {
                            CrosshairRingGlyph(
                                tint = if (hud.aiming) CyberCyan else Color.White,
                                modifier = Modifier.size(sz * 0.54f)
                            )
                        }
                    }

                    // Jump
                    run {
                        val (off, sz, al) = place(HudLayoutConfig.ID_JUMP, 56.dp)
                        ReferenceCircleButton(
                            sizeDp = sz,
                            active = false,
                            activeRing = Color.White,
                            contentDesc = "Pular",
                            testTag = "hud_jump_button",
                            modifier = Modifier.offset { off }.alpha(al),
                            onClick = onJump
                        ) {
                            Icon(
                                Icons.Filled.AccessibilityNew,
                                contentDescription = "Pular",
                                tint = Color.White,
                                modifier = Modifier.size(sz * 0.50f)
                            )
                        }
                    }

                    // Crouch
                    run {
                        val (off, sz, al) = place(HudLayoutConfig.ID_CROUCH, 56.dp)
                        ReferenceCircleButton(
                            sizeDp = sz,
                            active = hud.crouching,
                            activeRing = SolarYellow,
                            contentDesc = "Agachar",
                            testTag = "hud_crouch_button",
                            modifier = Modifier.offset { off }.alpha(al),
                            onClick = onToggleCrouch
                        ) {
                            Icon(
                                Icons.Filled.DirectionsWalk,
                                contentDescription = "Agachar",
                                tint = if (hud.crouching) SolarYellow else Color.White,
                                modifier = Modifier.size(sz * 0.48f)
                            )
                        }
                    }

                    // Prone
                    run {
                        val (off, sz, al) = place(HudLayoutConfig.ID_PRONE, 54.dp)
                        ReferenceCircleButton(
                            sizeDp = sz,
                            active = hud.proning,
                            activeRing = SolarYellow,
                            contentDesc = "Deitar",
                            testTag = "hud_prone_button",
                            modifier = Modifier.offset { off }.alpha(al),
                            onClick = onToggleProne
                        ) {
                            Icon(
                                Icons.Filled.AirlineSeatFlat,
                                contentDescription = "Deitar",
                                tint = if (hud.proning) SolarYellow else Color.White,
                                modifier = Modifier.size(sz * 0.48f)
                            )
                        }
                    }

                    // Reload
                    run {
                        val (off, sz, al) = place(HudLayoutConfig.ID_RELOAD, 48.dp)
                        ReferenceCircleButton(
                            sizeDp = sz,
                            active = hud.reloading,
                            activeRing = AmberGold,
                            contentDesc = "Recarregar",
                            testTag = "hud_reload_button",
                            modifier = Modifier.offset { off }.alpha(al),
                            onClick = onReload
                        ) {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = "Recarregar",
                                tint = if (hud.reloading) AmberGold else Color.White,
                                modifier = Modifier.size(sz * 0.46f)
                            )
                        }
                    }

                    // BIG FIRE
                    run {
                        val (off, sz, al) = place(HudLayoutConfig.ID_FIRE, 88.dp)
                        Box(
                            modifier = Modifier
                                .offset { off }
                                .size(sz)
                                .alpha(al)
                                .clip(CircleShape)
                                .background(RefControlFill)
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            onFireChanged(true)
                                            tryAwaitRelease()
                                            onFireChanged(false)
                                        }
                                    )
                                }
                                .testTag("hud_fire_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val r = minOf(size.width, size.height) / 2f
                                drawCircle(Color(0xDDFFFFFF), radius = r - 2.5f, style = Stroke(width = 3.2f))
                                drawCircle(Color(0x4DFFFFFF), radius = r - 9f, style = Stroke(width = 1.4f))
                            }
                            FireBulletGlyph(tint = Color.White, modifier = Modifier.size(sz * 0.58f))
                        }
                    }
                }
            }
        }

        // Contextual loot pickup button
        if (hud.phase == "GROUND" && !hud.matchEnded && hud.nearbyLoot.isNotEmpty()) {
            Button(
                onClick = onInteract,
                colors = ButtonDefaults.buttonColors(containerColor = SolarYellow, contentColor = ObsidianDeep),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 52.dp)
                    .height(48.dp)
                    .testTag("hud_interact_button")
            ) {
                Icon(Icons.Filled.PanTool, contentDescription = "Pegar item", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(hud.nearbyLoot.first().name.take(12), fontWeight = FontWeight.Black, fontSize = 10.sp)
            }
        }

        // BOTTOM-CENTER: Gold Helmet & Vest badges + Reference sleek white HP Bar
        if (hud.phase == "GROUND" && !hud.matchEnded) {
            Column(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (hud.healing) {
                    Surface(
                        color = Color(0xD9052E16),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, EmeraldReady),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("CURANDO...", color = EmeraldReady, fontWeight = FontWeight.Black, fontSize = 9.5.sp)
                            LinearProgressIndicator(
                                progress = { hud.healProgress },
                                modifier = Modifier.width(64.dp).height(6.dp),
                                color = EmeraldReady,
                                trackColor = Color(0xFF064E3B)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = "Capacete nível ${hud.helmetLevel}", tint = SolarYellow, modifier = Modifier.size(16.dp))
                        Text("${hud.helmetLevel}", color = SolarYellow, fontWeight = FontWeight.Black, fontSize = 10.sp)
                        Icon(Icons.Filled.Shield, contentDescription = "Colete nível ${hud.armorLevel}", tint = AmberGold, modifier = Modifier.size(16.dp))
                        Text("${hud.armorLevel}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 10.sp)
                    }

                    Text(
                        text = "HP ${hud.hp}/100",
                        color = if (hud.hp < 35) CrimsonAlert else Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )

                    Column(modifier = Modifier.width(rm.hpBarWidth), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        LinearProgressIndicator(
                            progress = { (hud.hp / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(3.dp)),
                            color = if (hud.hp < 35) CrimsonAlert else Color.White,
                            trackColor = Color(0x66000000)
                        )
                        LinearProgressIndicator(
                            progress = { (hud.shield / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(2.5.dp).clip(RoundedCornerShape(2.dp)),
                            color = CyberCyan,
                            trackColor = Color(0x44000000)
                        )
                    }
                }
            }
        }

        if (showInventory && hud.phase == "GROUND" && !hud.matchEnded) {
            MatchInventoryOverlay(
                hud = hud,
                onSwitchWeapon = onSwitchWeapon,
                onUseMedkit = onUseMedkit,
                onPickupLoot = onPickupLoot,
                onClose = { showInventory = false }
            )
        }

        if (showFullMap && !hud.matchEnded) {
            TacticalMapOverlay(
                hud = hud,
                markerPos = mapMarker,
                onSetMarker = { wx, wz -> mapMarker = wx to wz },
                onClearMarker = { mapMarker = null },
                onClose = { showFullMap = false }
            )
        }

        if (hud.matchEnded) {
            PostMatchResultOverlay(
                hud = hud,
                playerName = playerName,
                playerNumericId = playerNumericId,
                activeWeaponName = activeWeaponName,
                modeLabel = modeLabel,
                onLeave = onLeave
            )
        }
    }
}

@Composable
private fun CompassStrip(
    playerYawRad: Float,
    playerX: Float = 0f,
    playerZ: Float = 0f,
    markerPos: Pair<Float, Float>? = null,
    widthDp: Dp = 248.dp
) {
    val headingDeg = (((-Math.toDegrees(playerYawRad.toDouble())) % 360.0) + 360.0) % 360.0
    val headingInt = headingDeg.roundToInt() % 360
    val cardinals = listOf(0 to "N", 45 to "NE", 90 to "L", 135 to "SE", 180 to "S", 225 to "SO", 270 to "O", 315 to "NO")
    val markerInfo = markerPos?.let { (mx, mz) ->
        val dx = (mx - playerX).toDouble()
        val dz = (mz - playerZ).toDouble()
        val distM = hypot(dx, dz).roundToInt()
        val bearing = ((Math.toDegrees(atan2(dx, -dz)) % 360.0) + 360.0) % 360.0
        var delta = bearing - headingDeg
        if (delta > 180.0) delta -= 360.0
        if (delta < -180.0) delta += 360.0
        distM to delta.toFloat()
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Surface(
            color = Color(0x88071022),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
        ) {
            Box(modifier = Modifier.width(widthDp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(-30, -15, 0, 15, 30).forEach { offset ->
                        val deg = (headingInt + offset + 360) % 360
                        val match = cardinals.firstOrNull { abs(it.first - deg) <= 7 || abs(it.first - deg) >= 353 }
                        Text(
                            text = match?.second ?: deg.toString(),
                            color = if (offset == 0) SolarYellow else Color(0xFFE2E8F0),
                            fontWeight = if (offset == 0 || match != null) FontWeight.Black else FontWeight.Medium,
                            fontSize = if (offset == 0) 11.5.sp else 9.5.sp
                        )
                    }
                }
                // Crisp center heading tick
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .width(2.dp)
                        .height(4.dp)
                        .background(SolarYellow)
                )
            }
        }
        if (markerInfo != null) {
            val (distM, deltaDeg) = markerInfo
            val frac = (deltaDeg / 45f).coerceIn(-1f, 1f)
            val arrow = when {
                deltaDeg < -22f -> "◀ "
                deltaDeg > 22f -> " ▶"
                else -> "▼ "
            }
            Surface(
                color = Color(0xCC1E293B),
                shape = RoundedCornerShape(5.dp),
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.85f)),
                modifier = Modifier.offset(x = (frac * (widthDp.value * 0.31f)).dp)
            ) {
                Text(
                    text = if (deltaDeg > 22f) "DESTINO ${distM}m$arrow" else "${arrow}DESTINO ${distM}m",
                    color = AmberGold,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun ReferenceConsumableButton(
    icon: ImageVector,
    count: Int,
    ringColor: Color,
    contentDesc: String,
    active: Boolean,
    testTag: String,
    sizeDp: Dp = 50.dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (active) Color(0x88141E30) else RefControlFill,
        shape = CircleShape,
        border = BorderStroke(if (active) 2.2.dp else 1.5.dp, ringColor),
        modifier = modifier
            .size(sizeDp)
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDesc, tint = Color.White, modifier = Modifier.size(sizeDp * 0.46f))
            if (count > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(Color(0xEE0B1220))
                        .padding(horizontal = 4.dp)
                ) {
                    Text("$count", color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
private fun ReferenceCircleButton(
    sizeDp: Dp,
    active: Boolean,
    activeRing: Color,
    contentDesc: String,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        color = if (active) RefControlActiveFill else RefControlFill,
        shape = CircleShape,
        border = BorderStroke(if (active) 2.2.dp else 1.6.dp, if (active) activeRing else RefControlStroke),
        modifier = modifier
            .size(sizeDp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}
