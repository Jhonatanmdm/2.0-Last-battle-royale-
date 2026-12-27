package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AirlineSeatFlat
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HudLayoutConfig
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.HudStartYellow
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SolarYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun HudEditorScreen(
    initialConfig: HudLayoutConfig,
    onSave: (HudLayoutConfig) -> Unit,
    onBack: () -> Unit
) {
    var draft by remember(initialConfig) { mutableStateOf(initialConfig) }
    var selectedId by remember { mutableStateOf(HudLayoutConfig.ID_FIRE) }
    val selectedSlot = draft.slot(selectedId)
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD9070D19))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Tactical grid + faint center reference guides
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 44.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(Color(0x16FFFFFF), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = step
            while (y < size.height) {
                drawLine(Color(0x16FFFFFF), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
            drawLine(Color(0x3322D3EE), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = 1.5f)
            drawLine(Color(0x3322D3EE), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 1.5f)
        }

        val rm = LocalResponsiveMetrics.current
        // Draggable controls layer
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val maxWpx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
            val maxHpx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

            HudLayoutConfig.orderedIds.forEach { id ->
                val slot = draft.slot(id)
                val baseDp = when (id) {
                    HudLayoutConfig.ID_JOYSTICK -> 132.dp
                    HudLayoutConfig.ID_FIRE -> 88.dp
                    HudLayoutConfig.ID_AIM, HudLayoutConfig.ID_JUMP, HudLayoutConfig.ID_CROUCH -> 56.dp
                    HudLayoutConfig.ID_PRONE -> 54.dp
                    HudLayoutConfig.ID_SPRINT -> 52.dp
                    HudLayoutConfig.ID_RELOAD -> 48.dp
                    else -> 50.dp
                }
                val visualDp = (baseDp * rm.controlScale * slot.scale).coerceAtLeast(48.dp)
                val sizePx = with(density) { visualDp.toPx() }
                val isSelected = id == selectedId

                Box(
                    modifier = Modifier
                        .offset {
                            computeClampedHudOffset(slot.xFrac, slot.yFrac, sizePx, maxWpx, maxHpx)
                        }
                        .size(visualDp)
                        .alpha(slot.alpha)
                        .clip(CircleShape)
                        .background(if (isSelected) Color(0x991E3A5F) else Color(0x700B1220))
                        .pointerInput(id) {
                            detectTapGestures { selectedId = id }
                        }
                        .pointerInput(id, maxWpx, maxHpx) {
                            detectDragGestures(
                                onDragStart = { selectedId = id },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    val cur = draft.slot(id)
                                    val nextX = cur.xFrac + (dragAmount.x / maxWpx)
                                    val nextY = cur.yFrac + (dragAmount.y / maxHpx)
                                    draft = draft.withUpdated(id, xFrac = nextX, yFrac = nextY)
                                }
                            )
                        }
                        .testTag("hud_editor_control_$id"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = minOf(size.width, size.height) / 2f
                        drawCircle(
                            color = if (isSelected) HudStartYellow else Color(0xCCFFFFFF),
                            radius = r - 2f,
                            style = Stroke(width = if (isSelected) 4f else 2f)
                        )
                    }
                    when (id) {
                        HudLayoutConfig.ID_FIRE -> FireBulletGlyph(Color.White, Modifier.size(visualDp * 0.56f))
                        HudLayoutConfig.ID_AIM -> CrosshairRingGlyph(Color.White, Modifier.size(visualDp * 0.56f))
                        HudLayoutConfig.ID_JOYSTICK -> Text("JOY", color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                        HudLayoutConfig.ID_SPRINT -> Icon(Icons.Filled.DirectionsRun, slot.label, tint = Color.White, modifier = Modifier.size(visualDp * 0.52f))
                        HudLayoutConfig.ID_JUMP -> Icon(Icons.Filled.AccessibilityNew, slot.label, tint = Color.White, modifier = Modifier.size(visualDp * 0.52f))
                        HudLayoutConfig.ID_CROUCH -> Icon(Icons.Filled.DirectionsWalk, slot.label, tint = Color.White, modifier = Modifier.size(visualDp * 0.50f))
                        HudLayoutConfig.ID_PRONE -> Icon(Icons.Filled.AirlineSeatFlat, slot.label, tint = Color.White, modifier = Modifier.size(visualDp * 0.50f))
                        HudLayoutConfig.ID_RELOAD -> Icon(Icons.Filled.Refresh, slot.label, tint = Color.White, modifier = Modifier.size(visualDp * 0.48f))
                        HudLayoutConfig.ID_BACKPACK -> Icon(Icons.Filled.Backpack, slot.label, tint = SolarYellow, modifier = Modifier.size(visualDp * 0.48f))
                        HudLayoutConfig.ID_MEDKIT -> Icon(Icons.Filled.MedicalServices, slot.label, tint = Color.White, modifier = Modifier.size(visualDp * 0.48f))
                        HudLayoutConfig.ID_GRENADE -> Icon(Icons.Filled.Whatshot, slot.label, tint = Color.White, modifier = Modifier.size(visualDp * 0.48f))
                        HudLayoutConfig.ID_GLOO -> Icon(Icons.Filled.AcUnit, slot.label, tint = CyberCyan, modifier = Modifier.size(visualDp * 0.48f))
                    }
                }
            }
        }

        // Top compact HUD customizer toolbar (does not block bottom play areas)
        Surface(
            color = Color(0xEC0A162B),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, HudStartYellow.copy(alpha = 0.7f)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp, start = 12.dp, end = 12.dp)
                .fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("hud_editor_back")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Cancelar", tint = TextPrimary)
                        }
                        Column(modifier = Modifier.weight(1f, fill = false).padding(end = 6.dp)) {
                            Text(
                                text = "PERSONALIZAR HUD • ${selectedSlot.label.uppercase()}",
                                color = HudStartYellow,
                                fontWeight = FontWeight.Black,
                                fontSize = rm.sp(12.5f),
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Arraste os botões para onde preferir",
                                color = TextSecondary,
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { draft = HudLayoutConfig() },
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                            modifier = Modifier.height(48.dp).testTag("hud_editor_reset")
                        ) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PADRÃO", color = CyberCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onSave(draft) },
                            colors = ButtonDefaults.buttonColors(containerColor = HudStartYellow, contentColor = ObsidianDeep),
                            modifier = Modifier.height(48.dp).testTag("hud_editor_save")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("SALVAR", fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "TAM. ${(selectedSlot.scale * 100).roundToInt()}%",
                            color = TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.width(if (rm.isCompactWidth) 54.dp else 62.dp)
                        )
                        Slider(
                            value = selectedSlot.scale,
                            onValueChange = { draft = draft.withUpdated(selectedId, scale = it) },
                            valueRange = 0.65f..1.55f,
                            colors = SliderDefaults.colors(thumbColor = HudStartYellow, activeTrackColor = HudStartYellow),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "OPAC. ${(selectedSlot.alpha * 100).roundToInt()}%",
                            color = TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.width(if (rm.isCompactWidth) 58.dp else 66.dp)
                        )
                        Slider(
                            value = selectedSlot.alpha,
                            onValueChange = { draft = draft.withUpdated(selectedId, alpha = it) },
                            valueRange = 0.35f..1.0f,
                            colors = SliderDefaults.colors(thumbColor = CyberCyan, activeTrackColor = CyberCyan),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
