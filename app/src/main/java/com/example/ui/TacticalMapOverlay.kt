package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SolarisMapData
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SolarYellow
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun DrawScope.drawSolarisGeography(
    worldToScreen: (Float, Float) -> Offset,
    scale: Float,
    detailed: Boolean
) {
    val coastPts = SolarisMapData.coastlineWorld

    // Shallow turquoise halo surrounding the entire island
    val haloPath = Path()
    coastPts.forEachIndexed { idx, (wx, wz) ->
        val p = worldToScreen(wx * 1.075f, wz * 1.075f)
        if (idx == 0) haloPath.moveTo(p.x, p.y) else haloPath.lineTo(p.x, p.y)
    }
    haloPath.close()
    drawPath(haloPath, color = Color(0x5522D3EE))

    // Golden beach rim
    val beachPath = Path()
    coastPts.forEachIndexed { idx, (wx, wz) ->
        val p = worldToScreen(wx, wz)
        if (idx == 0) beachPath.moveTo(p.x, p.y) else beachPath.lineTo(p.x, p.y)
    }
    beachPath.close()
    drawPath(beachPath, color = Color(0xFFEAD08F))
    drawPath(beachPath, color = Color(0x99E0F2FE), style = Stroke(width = (3.5f * scale).coerceAtLeast(1.4f)))

    // Lush green island interior
    val landPath = Path()
    coastPts.forEachIndexed { idx, (wx, wz) ->
        val p = worldToScreen(wx * 0.93f, wz * 0.93f)
        if (idx == 0) landPath.moveTo(p.x, p.y) else landPath.lineTo(p.x, p.y)
    }
    landPath.close()
    drawPath(landPath, color = Color(0xFF478A3A))

    // Subtle elevation contours & city biome pads
    if (detailed) {
        // Pico do Rádio mountain contour rings
        val radioC = worldToScreen(-16f, 14f)
        drawCircle(Color(0xFF3E7732), radius = 34f * scale, center = radioC)
        drawCircle(Color(0xFF6B7D60), radius = 22f * scale, center = radioC)
        drawCircle(Color(0xFF838A94), radius = 11f * scale, center = radioC)
        // Morro do Radar mountain contour rings
        val radarC = worldToScreen(-46f, -158f)
        drawCircle(Color(0xFF6B7D60), radius = 24f * scale, center = radarC)
        drawCircle(Color(0xFF8D959E), radius = 11f * scale, center = radarC)
    }

    // Distinct ground tints for each of the 6 cities
    val valeP = worldToScreen(4f, 128f)
    drawCircle(Color(0xFF524B45), radius = 40f * scale, center = valeP)
    drawCircle(Color(0xFF3E3A36), radius = 25f * scale, center = valeP)
    val solarisP = worldToScreen(-106f, -42f)
    drawCircle(Color(0xFF6B7888), radius = 34f * scale, center = solarisP)
    // Solaris City oval stadium silhouette
    drawOval(
        color = Color(0xFF22C55E),
        topLeft = worldToScreen(-114f, -42f),
        size = Size(30f * scale, 22f * scale)
    )
    drawOval(
        color = Color(0xFFB45309),
        topLeft = worldToScreen(-116f, -44f),
        size = Size(34f * scale, 26f * scale),
        style = Stroke(width = (3f * scale).coerceAtLeast(1.2f))
    )
    val forteP = worldToScreen(8f, -126f)
    drawCircle(Color(0xFF555E67), radius = 34f * scale, center = forteP)
    val portoP = worldToScreen(-128f, 70f)
    drawCircle(Color(0xFF64707C), radius = 34f * scale, center = portoP)
    val vilaP = worldToScreen(112f, -46f)
    drawCircle(Color(0xFF65A345), radius = 32f * scale, center = vilaP)
    val costaP = worldToScreen(126f, 76f)
    drawCircle(Color(0xFFECDA9F), radius = 32f * scale, center = costaP)
    // Costa Dourada resort pool marker
    drawRect(
        color = Color(0xFF06B6D4),
        topLeft = worldToScreen(116f, 74f),
        size = Size(12f * scale, 8f * scale)
    )

    // Offshore sea stacks
    SolarisMapData.seaStacks.forEach { (sx, sz, rad) ->
        drawCircle(Color(0xFF64748B), radius = (rad * scale).coerceAtLeast(1.5f), center = worldToScreen(sx, sz))
    }

    // Winding turquoise diagonal river
    val riverPath = Path()
    SolarisMapData.riverPoints.forEachIndexed { idx, (rx, rz) ->
        val p = worldToScreen(rx, rz)
        if (idx == 0) riverPath.moveTo(p.x, p.y) else riverPath.lineTo(p.x, p.y)
    }
    drawPath(
        riverPath,
        color = Color(0xFF0EA5E9),
        style = Stroke(width = (17.5f * scale).coerceAtLeast(2.6f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    if (detailed) {
        drawPath(
            riverPath,
            color = Color(0x8838BDF8),
            style = Stroke(width = (9.5f * scale).coerceAtLeast(1.4f), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    // Piers
    SolarisMapData.piers.forEach { p ->
        val cp = worldToScreen(p.x, p.z)
        val col = if (p.kind == "wood") Color(0xFFB4834E) else Color(0xFFCBD5E1)
        rotate(degrees = -Math.toDegrees(p.rotY.toDouble()).toFloat(), pivot = cp) {
            drawRect(
                color = col,
                topLeft = Offset(cp.x - (p.width * scale) / 2f, cp.y - (p.len * scale) / 2f),
                size = Size(p.width * scale, p.len * scale)
            )
        }
    }

    // 3-tier road network (dirt trails -> streets -> main highways)
    for (tier in listOf("dirt", "street", "highway")) {
        val color = when (tier) {
            "highway" -> Color(0xFFF1F5F9)
            "street" -> Color(0xFFCBD5E1)
            else -> Color(0xFFD6A972)
        }
        val baseStroke = when (tier) {
            "highway" -> (5.2f * scale).coerceAtLeast(1.5f)
            "street" -> (3.0f * scale).coerceAtLeast(1.0f)
            else -> (2.4f * scale).coerceAtLeast(0.8f)
        }
        val dash = if (tier == "dirt") PathEffect.dashPathEffect(floatArrayOf(5f, 4f)) else null
        SolarisMapData.roads.filter { it.kind == tier }.forEach { road ->
            val path = Path()
            road.pts.forEachIndexed { idx, (rx, rz) ->
                val p = worldToScreen(rx, rz)
                if (idx == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            if (tier == "highway") {
                drawPath(
                    path,
                    color = Color(0xFF1E293B),
                    style = Stroke(width = baseStroke + 1.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            drawPath(
                path,
                color = color,
                style = Stroke(width = baseStroke, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dash)
            )
        }
    }

    // 4 Arched bridges crossing the river
    SolarisMapData.bridges.forEach { b ->
        val p1 = worldToScreen(b.x1, b.z1)
        val p2 = worldToScreen(b.x2, b.z2)
        drawLine(Color(0xFF334155), p1, p2, strokeWidth = (b.width * scale + 2f).coerceAtLeast(3.5f), cap = StrokeCap.Butt)
        drawLine(Color(0xFFF8FAFC), p1, p2, strokeWidth = (b.width * scale * 0.72f).coerceAtLeast(2.2f), cap = StrokeCap.Butt)
    }

    // Forte Militar runway rectangle
    drawRect(
        color = Color(0xFF334155),
        topLeft = worldToScreen(-19f, -135f),
        size = Size(58f * scale, 14f * scale)
    )
    drawLine(
        color = Color(0xFFF8FAFC),
        start = worldToScreen(-15f, -128f),
        end = worldToScreen(35f, -128f),
        strokeWidth = (1.6f * scale).coerceAtLeast(1f),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))
    )
}

@Composable
fun TacticalMapOverlay(
    hud: HudState,
    markerPos: Pair<Float, Float>?,
    onSetMarker: (Float, Float) -> Unit,
    onClearMarker: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    val textMeasurer = rememberTextMeasurer()

    val markerDistM = markerPos?.let { (mx, mz) ->
        hypot(mx - hud.playerX, mz - hud.playerZ).roundToInt()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE8041224))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("tactical_map_overlay")
    ) {
        // Full interactive top-down island canvas with pinch zoom, drag pan & tap-to-pin
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, panChange, zoomChange, _ ->
                        val newZoom = (zoom * zoomChange).coerceIn(1f, 4f)
                        zoom = newZoom
                        val maxPan = (minOf(size.width, size.height) * 0.45f) * (newZoom - 1f)
                        pan = Offset(
                            x = (pan.x + panChange.x).coerceIn(-maxPan, maxPan),
                            y = (pan.y + panChange.y).coerceIn(-maxPan, maxPan)
                        )
                    }
                }
                .pointerInput(zoom, pan) {
                    detectTapGestures { tapOffset ->
                        val fitSize = minOf(size.width, size.height) * 0.90f
                        val scale = (fitSize / 520f) * zoom
                        val cx = size.width / 2f + pan.x
                        val cy = size.height / 2f + pan.y
                        val wx = ((tapOffset.x - cx) / scale).coerceIn(-250f, 250f)
                        val wz = ((tapOffset.y - cy) / scale).coerceIn(-250f, 250f)
                        onSetMarker(wx, wz)
                    }
                }
        ) {
            val w = size.width
            val h = size.height
            val fitSize = minOf(w, h) * 0.90f
            val scale = (fitSize / 520f) * zoom
            val cx = w / 2f + pan.x
            val cy = h / 2f + pan.y

            // Deep tropical ocean backdrop
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF0B6EA8), Color(0xFF063760)),
                    center = Offset(cx, cy),
                    radius = maxOf(w, h) * 0.72f
                )
            )

            // Subtle tactical coordinate grid
            val gridStep = 100f
            val gridColor = Color(0x1CFFFFFF)
            for (g in -300..300 step gridStep.toInt()) {
                val gx = cx + g * scale
                val gz = cy + g * scale
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                drawLine(gridColor, Offset(0f, gz), Offset(w, gz), strokeWidth = 1f)
            }

            fun toScreen(wx: Float, wz: Float): Offset = Offset(cx + wx * scale, cy + wz * scale)

            drawSolarisGeography(::toScreen, scale, detailed = true)

            // Plane flight line when airborne
            if (hud.phase == "PLANE") {
                val ang = Math.toRadians(hud.planeAngleDeg.toDouble())
                val dx = sin(ang).toFloat()
                val dz = cos(ang).toFloat()
                val pStart = toScreen(-dx * 265f, -dz * 265f)
                val pEnd = toScreen(dx * 265f, dz * 265f)
                drawLine(
                    color = SolarYellow,
                    start = pStart,
                    end = pEnd,
                    strokeWidth = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                )
            }

            // Safe zone circle
            val zCenter = toScreen(hud.zoneCenterX, hud.zoneCenterZ)
            drawCircle(
                color = if (hud.inZone) CyberCyan.copy(alpha = 0.85f) else CrimsonAlert,
                radius = (hud.zoneRadius * scale).coerceAtLeast(8f),
                center = zCenter,
                style = Stroke(width = 3f)
            )

            // Airdrop golden diamond
            if (hud.airdropActive) {
                val ap = toScreen(hud.airdropX, hud.airdropZ)
                val d = 8f
                val diamond = Path().apply {
                    moveTo(ap.x, ap.y - d)
                    lineTo(ap.x + d, ap.y)
                    lineTo(ap.x, ap.y + d)
                    lineTo(ap.x - d, ap.y)
                    close()
                }
                drawPath(diamond, color = SolarYellow)
                drawPath(diamond, color = ObsidianDeep, style = Stroke(width = 1.5f))
            }

            // Parked cars (clean white classic car markers)
            hud.carSpots.forEach { car ->
                val cp = toScreen(car.x, car.z)
                drawCircle(Color(0xFFF8FAFC).copy(alpha = 0.25f), radius = 10f, center = cp)
                drawRoundRect(
                    color = Color(0xFFF8FAFC),
                    topLeft = Offset(cp.x - 6.5f, cp.y - 4f),
                    size = Size(13f, 8f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.5f, 2.5f)
                )
                drawRoundRect(
                    color = ObsidianDeep,
                    topLeft = Offset(cp.x - 6.5f, cp.y - 4f),
                    size = Size(13f, 8f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.5f, 2.5f),
                    style = Stroke(width = 1.4f)
                )
            }

            // Destination marker + dashed route line from player
            val playerPt = toScreen(hud.playerX, hud.playerZ)
            markerPos?.let { (mx, mz) ->
                val mp = toScreen(mx, mz)
                drawLine(
                    color = AmberGold,
                    start = playerPt,
                    end = mp,
                    strokeWidth = 2.6f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f))
                )
                drawCircle(AmberGold.copy(alpha = 0.30f), radius = 14f, center = mp)
                drawCircle(AmberGold, radius = 6.5f, center = mp)
                drawCircle(Color.White, radius = 2.6f, center = mp)
            }

            // Enemy radar pings
            hud.radarBlips.forEach { b ->
                val bp = toScreen(b.x, b.z)
                drawCircle(
                    color = if (b.firing) CrimsonAlert else Color(0xFFFB923C),
                    radius = if (b.firing) 6.5f else 4.5f,
                    center = bp
                )
            }

            // Exact 6 City Names + Secondary Regions anchored cleanly to world positions
            SolarisMapData.cities.forEach { city ->
                val pt = toScreen(city.x, city.z)
                drawCityLabel(textMeasurer, city.name, pt, Color(city.accentHex), isMain = true)
            }
            if (zoom >= 1.25f) {
                SolarisMapData.regions.forEach { reg ->
                    val pt = toScreen(reg.x, reg.z)
                    drawCityLabel(textMeasurer, reg.name, pt, Color(0xFFDCE7F3), isMain = false)
                }
            } else {
                // Always show Pico do Rádio landmark label
                drawCityLabel(textMeasurer, "PICO DO RÁDIO", toScreen(-16f, 14f), Color(0xFFFCA5A5), isMain = false)
            }

            // Subtle compass cardinal labels anchored outside the island coast
            drawCityLabel(textMeasurer, "N", toScreen(0f, -242f), Color(0xFF93C5FD), isMain = false)
            drawCityLabel(textMeasurer, "S", toScreen(0f, 242f), Color(0xFF93C5FD), isMain = false)
            drawCityLabel(textMeasurer, "O", toScreen(-244f, 0f), Color(0xFF93C5FD), isMain = false)
            drawCityLabel(textMeasurer, "L", toScreen(244f, 0f), Color(0xFF93C5FD), isMain = false)

            // Player FOV cone + directional arrow
            val ang = hud.playerYaw
            val fx = -sin(ang)
            val fz = -cos(ang)
            val rx = cos(ang)
            val rz = -sin(ang)
            val fov = Path().apply {
                moveTo(playerPt.x, playerPt.y)
                lineTo(playerPt.x + fx * 30f + rx * 16f, playerPt.y + fz * 30f + rz * 16f)
                lineTo(playerPt.x + fx * 30f - rx * 16f, playerPt.y + fz * 30f - rz * 16f)
                close()
            }
            drawPath(fov, color = EmeraldReady.copy(alpha = 0.25f))
            val arrow = Path().apply {
                moveTo(playerPt.x + fx * 10f, playerPt.y + fz * 10f)
                lineTo(playerPt.x - fx * 6f + rx * 6.5f, playerPt.y - fz * 6f + rz * 6.5f)
                lineTo(playerPt.x - fx * 6f - rx * 6.5f, playerPt.y - fz * 6f - rz * 6.5f)
                close()
            }
            drawPath(arrow, color = EmeraldReady)
            drawPath(arrow, color = Color.White, style = Stroke(width = 1.5f))
        }

        // Top Bar: Title, live region, destination distance, Close button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color(0xD9071222),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = "ILHA SOLARIS • MAPA TÁTICO",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                        color = SolarYellow
                    )
                    Text(
                        text = if (markerDistM != null) {
                            "Região: ${hud.regionName}  •  Destino: ${markerDistM}m"
                        } else {
                            "Região: ${hud.regionName}  •  Toque no mapa para marcar destino"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (markerPos != null) {
                    Surface(
                        color = Color(0xD91E293B),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, AmberGold)
                    ) {
                        IconButton(onClick = onClearMarker, modifier = Modifier.testTag("map_clear_marker_button")) {
                            Icon(Icons.Filled.Place, contentDescription = "Limpar marcador", tint = AmberGold)
                        }
                    }
                }
                Surface(
                    color = Color(0xD97F1D1D),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f))
                ) {
                    IconButton(onClick = onClose, modifier = Modifier.testTag("map_close_button")) {
                        Icon(Icons.Filled.Close, contentDescription = "Fechar mapa", tint = TextPrimary)
                    }
                }
            }
        }

        // Right-side Zoom & Recenter controls (>= 48.dp touch targets)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(color = Color(0xD9071222), shape = CircleShape, border = BorderStroke(1.dp, Color(0x66FFFFFF))) {
                IconButton(
                    onClick = { zoom = (zoom + 0.5f).coerceAtMost(4f) },
                    modifier = Modifier.testTag("map_zoom_in_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Aumentar zoom", tint = TextPrimary)
                }
            }
            Surface(color = Color(0xD9071222), shape = CircleShape, border = BorderStroke(1.dp, Color(0x66FFFFFF))) {
                IconButton(
                    onClick = {
                        val next = (zoom - 0.5f).coerceAtLeast(1f)
                        zoom = next
                        if (next <= 1.05f) pan = Offset.Zero
                    },
                    modifier = Modifier.testTag("map_zoom_out_button")
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "Diminuir zoom", tint = TextPrimary)
                }
            }
            Surface(color = Color(0xD9071222), shape = CircleShape, border = BorderStroke(1.dp, CyberCyan)) {
                IconButton(
                    onClick = {
                        zoom = 1f
                        pan = Offset.Zero
                    },
                    modifier = Modifier.testTag("map_recenter_button")
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = "Centralizar mapa", tint = CyberCyan)
                }
            }
        }

        // Bottom-left compact Legend
        val rm = LocalResponsiveMetrics.current
        Surface(
            color = Color(0xCC071222),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color(0x33FFFFFF)),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
                .widthIn(max = (rm.widthDp - 86f).coerceAtLeast(220f).dp)
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendChip(EmeraldReady, "Você")
                LegendChip(CyberCyan, "Zona")
                LegendChip(AmberGold, "Destino")
                LegendChip(SolarYellow, "Airdrop")
                LegendChip(Color(0xFFF8FAFC), "Carro")
                Text("Zoom ${String.format("%.1f", zoom)}x", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LegendChip(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun DrawScope.drawCityLabel(
    measurer: TextMeasurer,
    text: String,
    center: Offset,
    accent: Color,
    isMain: Boolean
) {
    val style = TextStyle(
        color = if (isMain) Color.White else accent,
        fontSize = if (isMain) 10.5.sp else 8.5.sp,
        fontWeight = if (isMain) FontWeight.Black else FontWeight.Bold,
        letterSpacing = if (isMain) 0.5.sp else 0.2.sp
    )
    val measured = measurer.measure(text, style)
    val padH = if (isMain) 6f else 4f
    val padV = if (isMain) 2.5f else 1.5f
    val boxW = measured.size.width + padH * 2f
    val boxH = measured.size.height + padV * 2f
    val tl = Offset(center.x - boxW / 2f, center.y - boxH / 2f)
    drawRect(
        color = Color(if (isMain) 0xCC061224 else 0x99061224),
        topLeft = tl,
        size = Size(boxW, boxH)
    )
    if (isMain) {
        drawRect(
            color = accent.copy(alpha = 0.85f),
            topLeft = tl,
            size = Size(boxW, boxH),
            style = Stroke(width = 1.4f)
        )
    }
    drawText(measured, topLeft = Offset(tl.x + padH, tl.y + padV))
}
