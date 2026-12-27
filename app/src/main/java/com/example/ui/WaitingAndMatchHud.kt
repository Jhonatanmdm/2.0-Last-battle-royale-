package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AirlineSeatFlat
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.MatchRoom
import com.example.data.RoomPlayer
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BorderAmber
import com.example.ui.theme.BorderCyan
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CarbonBase
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SolarYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun WaitingRoomOverlay(
    room: MatchRoom?,
    players: List<RoomPlayer>,
    openRooms: List<MatchRoom>,
    currentUserId: String,
    countdownSec: Int,
    onToggleReady: (Boolean) -> Unit,
    onStartCountdown: () -> Unit,
    onJoinRoom: (MatchRoom) -> Unit,
    onSwitchTraining: () -> Unit,
    onLeave: () -> Unit
) {
    val myPlayer = players.firstOrNull { it.playerId == currentUserId }
    val isHost = room?.hostId == currentUserId
    val isReady = myPlayer?.ready == true

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8070A11))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left: Active Room Squad Roster
            Surface(
                modifier = Modifier
                    .weight(1.35f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(12.dp),
                color = GlassPanel,
                border = BorderStroke(1.dp, BorderAmber)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SALA DE ESPERA • ${room?.mode ?: "MATCHMAKING"}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = AmberGold
                            )
                            Text(
                                text = "Código: ${room?.roomCode ?: "..."}  •  Mapa: ${room?.mapName ?: "Ilha Solaris"}  •  ${players.size}/${room?.maxPlayers ?: 8} jogadores online",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan
                            )
                        }
                        if (countdownSec > 0) {
                            Surface(color = MoltenOrange, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "DECOLAGEM EM ${countdownSec}s",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = ObsidianDeep,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(players, key = { it.playerId }) { p ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SlateElevated,
                                border = BorderStroke(1.dp, if (p.ready) EmeraldReady else BorderSubtle)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = AmberGold.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "EQ.${p.teamSlot}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AmberGold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = p.displayName + if (p.playerId == room?.hostId) " (HOST)" else "",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${GameCatalog.characterById(p.characterId).name} • ${GameCatalog.weaponById(p.weaponId).name}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                    if (p.ready) {
                                        Icon(Icons.Filled.CheckCircle, "Pronto", tint = EmeraldReady)
                                    } else {
                                        Text("AGUARDANDO", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }
                            }
                        }

                        if (players.size < 2) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = CarbonBase,
                                    border = BorderStroke(1.dp, BorderCyan.copy(alpha = 0.5f))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "Aguardando jogadores online...",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CyberCyan
                                        )
                                        Text(
                                            text = "Compartilhe o código ${room?.roomCode ?: ""} com amigos para jogar online, ou entre agora no modo BR com 11 bots inteligentes.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onLeave,
                            border = BorderStroke(1.dp, CrimsonAlert),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("SAIR", color = CrimsonAlert, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = { onToggleReady(!isReady) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isReady) SlateElevated else EmeraldReady,
                                contentColor = if (isReady) TextPrimary else ObsidianDeep
                            ),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(if (isReady) "CANCELAR PRONTO" else "ESTOU PRONTO", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        }
                        if (isHost) {
                            Button(
                                onClick = onStartCountdown,
                                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianDeep),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("INICIAR PARTIDA", style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // Right: Other open rooms + BR com bots shortcut
            Surface(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(12.dp),
                color = GlassPanel,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Groups, null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("SALAS ABERTAS", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val others = openRooms.filter { it.id != room?.id && it.status in listOf("WAITING", "COUNTDOWN") }
                        if (others.isEmpty()) {
                            item {
                                Text(
                                    "Nenhuma outra sala pública aberta agora.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            items(others, key = { it.id }) { other ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SlateElevated,
                                    border = BorderStroke(1.dp, BorderSubtle),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onJoinRoom(other) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Sala ${other.roomCode} • ${other.mode}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                            Text("${other.playerIds.size}/${other.maxPlayers} online", style = MaterialTheme.typography.labelSmall, color = EmeraldReady)
                                        }
                                        Text("ENTRAR", style = MaterialTheme.typography.labelLarge, color = AmberGold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onSwitchTraining,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = ObsidianDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("JOGAR BR COM BOTS (12)", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
internal fun TacticalMiniMap(
    hud: HudState,
    markerPos: Pair<Float, Float>? = null,
    onClick: (() -> Unit)? = null,
    sizeDp: androidx.compose.ui.unit.Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(sizeDp)
            .let { base -> if (onClick != null) base.clickable(onClick = onClick) else base }
            .testTag("tactical_minimap"),
        shape = RoundedCornerShape(10.dp),
        color = Color(0xCC062E52),
        border = BorderStroke(1.5.dp, if (hud.inZone) CyberCyan.copy(alpha = 0.85f) else CrimsonAlert)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(9.dp))
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            // Zoomed player-centered window showing ~185m radius around player (smoothly tracks player!)
            val viewRadius = if (hud.phase == "PLANE") 250f else 175f
            val scale = (minOf(w, h) * 0.5f) / viewRadius
            val focusX = if (hud.phase == "PLANE") 0f else hud.playerX
            val focusZ = if (hud.phase == "PLANE") 0f else hud.playerZ

            fun toScreen(wx: Float, wz: Float): Offset =
                Offset(cx + (wx - focusX) * scale, cy + (wz - focusZ) * scale)

            drawSolarisGeography(::toScreen, scale, detailed = false)

            // Safe zone circle
            drawCircle(
                color = if (hud.inZone) CyberCyan.copy(alpha = 0.85f) else CrimsonAlert,
                radius = (hud.zoneRadius * scale).coerceAtLeast(4f),
                center = toScreen(hud.zoneCenterX, hud.zoneCenterZ),
                style = Stroke(width = 2f)
            )

            // Airdrop golden diamond beacon
            if (hud.airdropActive) {
                val raw = toScreen(hud.airdropX, hud.airdropZ)
                val ax = raw.x.coerceIn(5f, w - 5f)
                val ay = raw.y.coerceIn(5f, h - 5f)
                val diamond = Path().apply {
                    moveTo(ax, ay - 4.5f)
                    lineTo(ax + 4.5f, ay)
                    lineTo(ax, ay + 4.5f)
                    lineTo(ax - 4.5f, ay)
                    close()
                }
                drawPath(diamond, color = SolarYellow)
            }

            // Parked car markers (clean white classic car icon)
            hud.carSpots.forEach { car ->
                val rawC = toScreen(car.x, car.z)
                if (rawC.x in -3f..(w + 3f) && rawC.y in -3f..(h + 3f)) {
                    drawRoundRect(
                        color = Color(0xFFF8FAFC),
                        topLeft = Offset(rawC.x - 4.2f, rawC.y - 2.6f),
                        size = Size(8.4f, 5.2f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.8f, 1.8f)
                    )
                    drawRoundRect(
                        color = Color(0xFF071222),
                        topLeft = Offset(rawC.x - 4.2f, rawC.y - 2.6f),
                        size = Size(8.4f, 5.2f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.8f, 1.8f),
                        style = Stroke(width = 1f)
                    )
                }
            }

            // Player position & heading
            val rawPlayer = toScreen(hud.playerX, hud.playerZ)
            val px = rawPlayer.x.coerceIn(5f, w - 5f)
            val py = rawPlayer.y.coerceIn(5f, h - 5f)

            // Destination marker route line
            markerPos?.let { (mx, mz) ->
                val rawM = toScreen(mx, mz)
                val clampedM = Offset(rawM.x.coerceIn(5f, w - 5f), rawM.y.coerceIn(5f, h - 5f))
                drawLine(
                    color = AmberGold,
                    start = Offset(px, py),
                    end = clampedM,
                    strokeWidth = 1.6f
                )
                drawCircle(AmberGold, radius = 3.5f, center = clampedM)
            }

            // Enemy blips
            hud.radarBlips.forEach { b ->
                val rawB = toScreen(b.x, b.z)
                if (rawB.x in -2f..(w + 2f) && rawB.y in -2f..(h + 2f)) {
                    drawCircle(
                        color = if (b.firing) CrimsonAlert else MoltenOrange,
                        radius = if (b.firing) 4.0f else 2.6f,
                        center = rawB
                    )
                }
            }

            // Player FOV cone + directional arrow
            val angle = hud.playerYaw
            val fx = -sin(angle)
            val fz = -cos(angle)
            val rx = cos(angle)
            val rz = -sin(angle)
            val fov = Path().apply {
                moveTo(px, py)
                lineTo(px + fx * 18f + rx * 10f, py + fz * 18f + rz * 10f)
                lineTo(px + fx * 18f - rx * 10f, py + fz * 18f - rz * 10f)
                close()
            }
            drawPath(fov, color = EmeraldReady.copy(alpha = 0.28f))
            val arrow = Path().apply {
                moveTo(px + fx * 6f, py + fz * 6f)
                lineTo(px - fx * 4f + rx * 4f, py - fz * 4f + rz * 4f)
                lineTo(px - fx * 4f - rx * 4f, py - fz * 4f - rz * 4f)
                close()
            }
            drawPath(arrow, color = EmeraldReady)
            drawPath(arrow, color = Color.White, style = Stroke(width = 1f))
        }
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                "N",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                color = AmberGold,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 1.dp)
            )
        }
    }
}

@Composable
private fun HudPill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = GlassPanel,
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
internal fun CombatIconCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = if (active) accent else GlassPanel,
        border = BorderStroke(1.5.dp, if (active) Color.White else accent.copy(alpha = 0.7f)),
        modifier = modifier
            .size(50.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = desc,
                tint = if (active) ObsidianDeep else accent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
internal fun CrosshairReticle(tight: Boolean, modifier: Modifier = Modifier) {
    val gap = if (tight) 6f else 14f
    val len = if (tight) 10f else 13f
    Canvas(modifier = modifier.size(56.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val col = if (tight) Color(0xFFFACC15) else Color(0xFFF8FAFC)
        val shadow = Color(0x99050A14)
        drawLine(shadow, Offset(cx - gap - len, cy), Offset(cx - gap, cy), strokeWidth = 5.5f)
        drawLine(shadow, Offset(cx + gap, cy), Offset(cx + gap + len, cy), strokeWidth = 5.5f)
        drawLine(shadow, Offset(cx, cy - gap - len), Offset(cx, cy - gap), strokeWidth = 5.5f)
        drawLine(shadow, Offset(cx, cy + gap), Offset(cx, cy + gap + len), strokeWidth = 5.5f)
        drawCircle(shadow, radius = 4f, center = Offset(cx, cy))
        drawLine(col, Offset(cx - gap - len, cy), Offset(cx - gap, cy), strokeWidth = 3f)
        drawLine(col, Offset(cx + gap, cy), Offset(cx + gap + len, cy), strokeWidth = 3f)
        drawLine(col, Offset(cx, cy - gap - len), Offset(cx, cy - gap), strokeWidth = 3f)
        drawLine(col, Offset(cx, cy + gap), Offset(cx, cy + gap + len), strokeWidth = 3f)
        drawCircle(col, radius = 2.4f, center = Offset(cx, cy))
    }
}

@Composable
internal fun VirtualJoystick(
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobFrac by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(132.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val maxR = (minOf(size.width, size.height) * 0.34f).coerceAtLeast(24f)
                        val d = offset - c
                        val dist = hypot(d.x, d.y)
                        val clamped = if (dist > maxR) d * (maxR / dist) else d
                        val frac = clamped / maxR
                        knobFrac = frac
                        onMove(frac.x, frac.y)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val maxR = (minOf(size.width, size.height) * 0.34f).coerceAtLeast(24f)
                        val d = change.position - c
                        val dist = hypot(d.x, d.y)
                        val clamped = if (dist > maxR) d * (maxR / dist) else d
                        val frac = clamped / maxR
                        knobFrac = frac
                        onMove(frac.x, frac.y)
                    },
                    onDragEnd = {
                        knobFrac = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobFrac = Offset.Zero
                        onMove(0f, 0f)
                    }
                )
            }
            .testTag("virtual_joystick")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val outerR = minOf(size.width, size.height) * 0.46f

            // Translucent dark ring base + crisp white outline
            drawCircle(Color(0x5209111E), radius = outerR, center = c)
            drawCircle(Color(0xB8FFFFFF), radius = outerR, center = c, style = Stroke(width = 2.6f))
            drawCircle(Color(0x38FFFFFF), radius = outerR * 0.62f, center = c, style = Stroke(width = 1.4f))

            // Directional chevron ticks (^, v, <, >)
            val arrowColor = Color(0xCCFFFFFF)
            val dOff = outerR * 0.78f
            val aSz = outerR * 0.10f
            // Up
            drawPath(
                Path().apply {
                    moveTo(c.x, c.y - dOff - aSz)
                    lineTo(c.x - aSz, c.y - dOff + aSz * 0.6f)
                    lineTo(c.x + aSz, c.y - dOff + aSz * 0.6f)
                    close()
                },
                color = arrowColor
            )
            // Down
            drawPath(
                Path().apply {
                    moveTo(c.x, c.y + dOff + aSz)
                    lineTo(c.x - aSz, c.y + dOff - aSz * 0.6f)
                    lineTo(c.x + aSz, c.y + dOff - aSz * 0.6f)
                    close()
                },
                color = arrowColor
            )
            // Left
            drawPath(
                Path().apply {
                    moveTo(c.x - dOff - aSz, c.y)
                    lineTo(c.x - dOff + aSz * 0.6f, c.y - aSz)
                    lineTo(c.x - dOff + aSz * 0.6f, c.y + aSz)
                    close()
                },
                color = arrowColor
            )
            // Right
            drawPath(
                Path().apply {
                    moveTo(c.x + dOff + aSz, c.y)
                    lineTo(c.x + dOff - aSz * 0.6f, c.y - aSz)
                    lineTo(c.x + dOff - aSz * 0.6f, c.y + aSz)
                    close()
                },
                color = arrowColor
            )

            // Sleek white-ringed thumb knob
            val knobCenter = c + (knobFrac * (outerR * 0.74f))
            val knobR = outerR * 0.34f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xF5FFFFFF), Color(0xCCCBD5E1), Color(0x99475569)),
                    center = knobCenter - Offset(knobR * 0.25f, knobR * 0.25f),
                    radius = knobR * 1.4f
                ),
                radius = knobR,
                center = knobCenter
            )
            drawCircle(Color(0xEEFFFFFF), radius = knobR, center = knobCenter, style = Stroke(width = 2.4f))
        }
    }
}
