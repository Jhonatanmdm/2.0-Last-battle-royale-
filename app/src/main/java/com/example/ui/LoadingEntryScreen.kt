package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BarlowCondensedFont
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HudStartAmber
import com.example.ui.theme.HudStartYellow
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.RajdhaniFont
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlinx.coroutines.delay

@Composable
fun LoadingEntryScreen(
    onFinished: () -> Unit
) {
    val rm = LocalResponsiveMetrics.current
    var targetProgress by remember { mutableFloatStateOf(0.08f) }
    var statusText by remember { mutableStateOf("Inicializando motor 3D...") }
    var tipText by remember { mutableStateOf("Dica: arraste no lobby para inspecionar seu operador em 360°.") }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
        label = "loading_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "loading_hero_fx")
    val heroScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ken_burns_scale"
    )
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bar_shimmer"
    )

    val emberPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ember_drift"
    )

    LaunchedEffect(Unit) {
        delay(280L)
        targetProgress = 0.34f
        statusText = "Carregando Ilha Solaris..."
        delay(420L)
        targetProgress = 0.62f
        statusText = "Preparando personagens, armas e mapa..."
        tipText = "Dica: atire nos barris vermelhos para explodir inimigos próximos."
        delay(460L)
        targetProgress = 0.88f
        statusText = "Sincronizando física e áudio tático..."
        delay(380L)
        targetProgress = 1.0f
        statusText = "Pronto para o combate!"
        delay(320L)
        onFinished()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianDeep)
            .clipToBounds()
            .testTag("loading_entry_screen")
    ) {
        val isPortrait = maxHeight > maxWidth
        // img_entry_keyart has empty blue gradient on the left third and the hero on the right (55%-90%)
        val artAlignment = if (isPortrait) BiasAlignment(0.46f, -0.05f) else Alignment.CenterEnd

        // Full-bleed Battle Royale key art matching the game's island, plane, crates & explosive barrels
        Image(
            painter = painterResource(id = R.drawable.img_entry_keyart),
            contentDescription = "Arte oficial Last Stand Battle Royale na Ilha Solaris",
            contentScale = ContentScale.Crop,
            alignment = artAlignment,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = heroScale
                    scaleY = heroScale
                }
        )

        // Subtle horizontal + vertical vignette so logo, left blank edge and progress bar blend cinematically
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0x99040A18),
                            0.32f to Color(0x33040A18),
                            0.55f to Color.Transparent,
                            1.0f to Color(0x44040A18)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0x88050A14),
                            0.24f to Color.Transparent,
                            0.56f to Color(0x28050A14),
                            0.84f to Color(0xCC050A14),
                            1.0f to Color(0xF0040812)
                        )
                    )
                )
        )

        // Subtle drifting golden sunset embers
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0 until 18) {
                val seedX = ((i * 73 + 19) % 100) / 100f
                val seedY = ((i * 41 + 7) % 100) / 100f
                val px = ((seedX + emberPhase * 0.08f * (if (i % 2 == 0) 1f else -0.6f)) + 1f) % 1f * w
                val py = ((seedY - emberPhase * (0.45f + (i % 3) * 0.14f)) + 1f) % 1f * h
                val r = 1.6f + (i % 3) * 1.1f
                drawCircle(
                    color = if (i % 3 == 0) Color(0xBBFEE032) else Color(0x99F97316),
                    radius = r,
                    center = Offset(px, py)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = if (rm.isCompactWidth) 16.dp else 28.dp, vertical = if (rm.isCompactHeight) 10.dp else 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Season tag + Version badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.clip(TacticalChamferSm)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawChamferPlate(
                            cutPx = 7f,
                            topColor = TacticalCarbonTop,
                            bottomColor = TacticalCarbonBottom,
                            borderColor = TacticalGoldMid.copy(alpha = 0.78f),
                            strokePx = 1.6f,
                            cornerAccent = TacticalGoldBright
                        )
                    }
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_lbr_logo),
                            contentDescription = "Emblema do jogo",
                            modifier = Modifier
                                .size(22.dp)
                                .clip(TacticalChamferSm)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "TEMPORADA 1  •  ILHA SOLARIS",
                            fontFamily = BarlowCondensedFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                            color = TacticalGoldBright
                        )
                    }
                }

                Box(
                    modifier = Modifier.clip(TacticalChamferSm)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawChamferPlate(
                            cutPx = 6f,
                            topColor = TacticalCarbonTop,
                            bottomColor = TacticalCarbonBottom,
                            borderColor = TacticalSteelBorder,
                            strokePx = 1.5f
                        )
                    }
                    Text(
                        text = "v1.0 • LIVE 3D",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Bottom/left area: Official full logo + crisp slanted loading bar kept clear of the right-side hero
            Column(
                modifier = Modifier
                    .fillMaxWidth(if (isPortrait) 1f else 0.49f)
                    .align(if (isPortrait) Alignment.CenterHorizontally else Alignment.Start),
                horizontalAlignment = if (isPortrait) Alignment.CenterHorizontally else Alignment.Start
            ) {
                if (!isPortrait) {
                    // Display full crisp official Last Stand logo cleanly in open sky negative space
                    Box(
                        modifier = Modifier
                            .size(if (rm.isCompactHeight) 118.dp else 148.dp)
                            .clip(RoundedCornerShape(18.dp))
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(2.dp, SunsetGold.copy(alpha = 0.92f)),
                            shadowElevation = 10.dp,
                            color = Color(0xFF052A77)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_lbr_logo),
                                contentDescription = "Logotipo oficial Last Stand Battle Royale",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Spacer(Modifier.height(if (rm.isCompactHeight) 8.dp else 12.dp))
                    Text(
                        text = tipText,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = rm.sp(11.5f),
                            lineHeight = rm.sp(15f)
                        ),
                        color = Color(0xFFE2E8F0)
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (rm.isCompactWidth) 10.dp else 14.dp),
                        modifier = Modifier.widthIn(max = 640.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, SunsetGold.copy(alpha = 0.9f)),
                            shadowElevation = 6.dp,
                            color = Color(0xFF052A77)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_lbr_logo),
                                contentDescription = "Logotipo oficial Last Stand Battle Royale",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(rm.entryLogoSize)
                            )
                        }
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "LAST STAND BATTLE ROYALE",
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = (26f * rm.fontScale).coerceIn(17f, 30f).sp,
                                    lineHeight = (29f * rm.fontScale).coerceIn(19f, 34f).sp,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    letterSpacing = if (rm.isCompactWidth) 0.7.sp else 1.4.sp,
                                    brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFFE082), SunsetGold))
                                )
                            )
                            Text(
                                text = tipText,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = rm.sp(11.5f),
                                    lineHeight = rm.sp(14f)
                                ),
                                color = TextSecondary
                            )
                        }
                    }
                }
                Spacer(Modifier.height(if (rm.isCompactHeight) 8.dp else 12.dp))

                val barWidthFraction = if (isPortrait) rm.entryProgressFraction else 1f
                // Status row
                Row(
                    modifier = Modifier.fillMaxWidth(barWidthFraction),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = statusText.uppercase(),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        fontFamily = BarlowCondensedFont,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 0.9.sp,
                        color = TacticalGoldBright,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Text(
                        text = "${(animatedProgress * 100).toInt()}%",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Spacer(Modifier.height(6.dp))

                // Custom slanted tactical progress bar with strictly clipped gleam
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth(barWidthFraction)
                        .height(11.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val skew = 9f

                    val trackPath = Path().apply {
                        moveTo(skew, 0f)
                        lineTo(w, 0f)
                        lineTo(w - skew, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(trackPath, color = Color(0xDC080D17))

                    val fillW = (w * animatedProgress).coerceIn(0f, w)
                    if (fillW > skew + 2f) {
                        clipPath(trackPath) {
                            val fillPath = Path().apply {
                                moveTo(skew, 0f)
                                lineTo(fillW, 0f)
                                lineTo((fillW - skew).coerceAtLeast(0f), h)
                                lineTo(0f, h)
                                close()
                            }
                            drawPath(
                                path = fillPath,
                                brush = Brush.horizontalGradient(
                                    listOf(HudStartAmber, TacticalGoldBright, Color(0xFFFFF49C))
                                )
                            )
                            val gleamX = w * shimmerOffset
                            if (gleamX in 0f..fillW) {
                                drawPath(
                                    Path().apply {
                                        moveTo(gleamX + 10f, 0f)
                                        lineTo(gleamX + 24f, 0f)
                                        lineTo(gleamX + 14f - skew, h)
                                        lineTo(gleamX - skew, h)
                                        close()
                                    },
                                    color = Color(0x70FFFFFF)
                                )
                            }
                        }
                    }

                    drawPath(
                        path = trackPath,
                        color = TacticalSteelBorder,
                        style = Stroke(width = 1.6f)
                    )
                }
            }
        }
    }
}
