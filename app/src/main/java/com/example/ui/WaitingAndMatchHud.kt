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
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("SAIR", color = CrimsonAlert, style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { onToggleReady(!isReady) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isReady) SlateElevated else EmeraldReady,
                                contentColor = if (isReady) TextPrimary else ObsidianDeep
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(if (isReady) "CANCELAR PRONTO" else "ESTOU PRONTO", style = MaterialTheme.typography.labelLarge)
                        }
                        if (isHost) {
                            Button(
                                onClick = onStartCountdown,
                                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianDeep),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("INICIAR PARTIDA", style = MaterialTheme.typography.labelLarge)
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
internal fun TacticalMiniMap(hud: HudState, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(86.dp),
        shape = RoundedCornerShape(10.dp),
        color = Color(0xBB070A11),
        border = BorderStroke(1.dp, if (hud.inZone) CyberCyan.copy(alpha = 0.65f) else CrimsonAlert)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val scale = w / 340f

            // Subtle radar crosshairs, range rings & connected district roads
            drawCircle(Color(0x2822D3EE), radius = w * 0.44f, center = Offset(cx, cy), style = Stroke(1f))
            drawCircle(Color(0x2022D3EE), radius = w * 0.24f, center = Offset(cx, cy), style = Stroke(1f))
            drawLine(Color(0x22FFFFFF), Offset(cx, 0f), Offset(cx, h), strokeWidth = 1f)
            drawLine(Color(0x22FFFFFF), Offset(0f, cy), Offset(w, cy), strokeWidth = 1f)

            // Highway lines matching world.js roads across Base Solaris (0,0), Solstice Mill (0,-86), Arena Solaris (-86,20), Mirante Villa (72,-46), Porto Apex (72,42) & Píer Sul (0,82)
            val roadColor = Color(0x55CBD5E1)
            drawLine(roadColor, Offset(cx, cy - 10f * scale), Offset(cx, cy - 64f * scale), strokeWidth = 1.4f)
            drawLine(roadColor, Offset(cx + 12f * scale, cy + 6f * scale), Offset(cx + 62f * scale, cy + 36f * scale), strokeWidth = 1.4f)
            drawLine(roadColor, Offset(cx + 14f * scale, cy - 10f * scale), Offset(cx + 58f * scale, cy - 36f * scale), strokeWidth = 1.4f)
            drawLine(roadColor, Offset(cx, cy + 12f * scale), Offset(cx, cy + 74f * scale), strokeWidth = 1.4f)
            drawLine(roadColor, Offset(cx - 14f * scale, cy + 4f * scale), Offset(cx - 56f * scale, cy + 16f * scale), strokeWidth = 1.4f)
            drawLine(roadColor, Offset(cx + 72f * scale, cy - 26f * scale), Offset(cx + 72f * scale, cy + 24f * scale), strokeWidth = 1.1f)
            drawLine(roadColor, Offset(cx + 26f * scale, cy - 78f * scale), Offset(cx + 56f * scale, cy - 54f * scale), strokeWidth = 1.1f)

            // District compound footprint dots
            val poiColor = Color(0xAA94A3B8)
            drawCircle(poiColor, radius = 2.6f, center = Offset(cx, cy)) // Base Solaris
            drawCircle(poiColor, radius = 3.5f, center = Offset(cx, cy - 86f * scale)) // Solstice Mill
            drawCircle(poiColor, radius = 4.0f, center = Offset(cx - 86f * scale, cy + 20f * scale)) // Arena Solaris
            drawCircle(poiColor, radius = 2.6f, center = Offset(cx + 72f * scale, cy - 46f * scale)) // Mirante Villa
            drawCircle(poiColor, radius = 2.8f, center = Offset(cx + 72f * scale, cy + 42f * scale)) // Porto Apex
            drawCircle(poiColor, radius = 2.1f, center = Offset(cx, cy + 82f * scale)) // Píer Sul

            // Safe zone circle
            val zx = cx + hud.zoneCenterX * scale
            val zy = cy + hud.zoneCenterZ * scale
            drawCircle(
                color = if (hud.inZone) CyberCyan.copy(alpha = 0.7f) else CrimsonAlert,
                radius = (hud.zoneRadius * scale).coerceAtLeast(4f),
                center = Offset(zx, zy),
                style = Stroke(width = 2f)
            )

            // Airdrop golden diamond beacon on minimap
            if (hud.airdropActive) {
                val ax = (cx + hud.airdropX * scale).coerceIn(5f, w - 5f)
                val ay = (cy + hud.airdropZ * scale).coerceIn(5f, h - 5f)
                val diamond = Path().apply {
                    moveTo(ax, ay - 5f)
                    lineTo(ax + 5f, ay)
                    lineTo(ax, ay + 5f)
                    lineTo(ax - 5f, ay)
                    close()
                }
                drawPath(diamond, color = SolarYellow)
            }

            // Enemy blips
            hud.radarBlips.forEach { b ->
                val bx = (cx + b.x * scale).coerceIn(4f, w - 4f)
                val by = (cy + b.z * scale).coerceIn(4f, h - 4f)
                drawCircle(
                    color = if (b.firing) CrimsonAlert else MoltenOrange,
                    radius = if (b.firing) 4.2f else 2.8f,
                    center = Offset(bx, by)
                )
            }

            // Player FOV cone + arrow
            val px = (cx + hud.playerX * scale).coerceIn(5f, w - 5f)
            val py = (cy + hud.playerZ * scale).coerceIn(5f, h - 5f)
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
            drawPath(fov, color = EmeraldReady.copy(alpha = 0.22f))
            val arrow = Path().apply {
                moveTo(px + fx * 6f, py + fz * 6f)
                lineTo(px - fx * 4f + rx * 4f, py - fz * 4f + rz * 4f)
                lineTo(px - fx * 4f - rx * 4f, py - fz * 4f - rz * 4f)
                close()
            }
            drawPath(arrow, color = EmeraldReady)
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
        drawLine(col, Offset(cx - gap - len, cy), Offset(cx - gap, cy), strokeWidth = 3f)
        drawLine(col, Offset(cx + gap, cy), Offset(cx + gap + len, cy), strokeWidth = 3f)
        drawLine(col, Offset(cx, cy - gap - len), Offset(cx, cy - gap), strokeWidth = 3f)
        drawLine(col, Offset(cx, cy + gap), Offset(cx, cy + gap + len), strokeWidth = 3f)
        drawCircle(col, radius = 2.5f, center = Offset(cx, cy))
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
