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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BarlowCondensedFont
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianDeep
import kotlinx.coroutines.delay

private val LoadPurple = Color(0xFF8B5CF6)
private val LoadPurpleDeep = Color(0xFF6D28D9)
private val LoadYellow = Color(0xFFFACC15)
private val LoadTrackBlack = Color(0xE609090F)
private val LoadBarBg = Color(0xCC0A0A12)

@Composable
fun LoadingEntryScreen(
    onFinished: () -> Unit
) {
    val rm = LocalResponsiveMetrics.current
    var targetProgress by remember { mutableFloatStateOf(0.12f) }
    var statusText by remember { mutableStateOf("PREPARANDO PERSONAGENS, ARMAS E MAPA...") }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "loading_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "loading_minimal_fx")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1550, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bar_shimmer"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "accent_pulse"
    )

    LaunchedEffect(Unit) {
        delay(260L)
        targetProgress = 0.36f
        statusText = "PREPARANDO PERSONAGENS, ARMAS E MAPA..."
        delay(380L)
        targetProgress = 0.64f
        statusText = "PREPARANDO PERSONAGENS, ARMAS E MAPA..."
        delay(420L)
        targetProgress = 0.88f
        statusText = "FINALIZANDO MOTOR 3D..."
        delay(340L)
        targetProgress = 1.0f
        statusText = "PRONTO PARA O COMBATE!"
        delay(260L)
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
        val artAlignment = if (isPortrait) BiasAlignment(0.46f, -0.05f) else Alignment.CenterEnd

        // Exact existing key art background — untouched character, sky, plane, parachute and map
        Image(
            painter = painterResource(id = R.drawable.img_entry_keyart),
            contentDescription = "Cenário oficial Last Stand Battle Royale na Ilha Solaris",
            contentScale = ContentScale.Crop,
            alignment = artAlignment,
            modifier = Modifier.fillMaxSize()
        )

        // Minimal bottom/top contrast scrim so crisp white/yellow/purple text reads effortlessly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0x5A06060C),
                            0.18f to Color.Transparent,
                            0.70f to Color.Transparent,
                            0.88f to Color(0x8A06060C),
                            1.0f to Color(0xC805050A)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(
                    horizontal = if (rm.isCompactWidth) 14.dp else 24.dp,
                    vertical = if (rm.isCompactHeight) 10.dp else 14.dp
                ),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Minimalist top bar: small logo + thin season bar (left) | thin version bar (right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_lbr_logo),
                        contentDescription = "Logotipo Last Stand Battle Royale",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(if (rm.isCompactHeight) 28.dp else 32.dp)
                            .clip(RoundedCornerShape(7.dp))
                    )
                    Surface(
                        color = LoadBarBg,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(
                            0.8.dp,
                            Brush.horizontalGradient(
                                listOf(LoadPurple.copy(alpha = 0.8f), LoadYellow.copy(alpha = 0.55f))
                            )
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .background(LoadYellow, CircleShape)
                                    .graphicsLayer { alpha = pulseAlpha }
                            )
                            Text(
                                text = "TEMPORADA 1 • ILHA SOLARIS",
                                fontFamily = BarlowCondensedFont,
                                fontSize = if (rm.isCompactWidth) 10.5.sp else 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.0.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    color = LoadBarBg,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(0.8.dp, LoadPurple.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = "v1.0 • LIVE 3D",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = if (rm.isCompactWidth) 9.sp else 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Minimalist centered bottom progress area (~85% width)
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = if (rm.isCompactHeight) 2.dp else 6.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = statusText,
                    fontFamily = BarlowCondensedFont,
                    fontSize = if (rm.isCompactWidth) 11.sp else 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.1.sp,
                    color = Color.White.copy(alpha = 0.94f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Black progress track with purple & yellow fill + sweeping shimmer gleam
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (rm.isCompactHeight) 9.dp else 11.dp)
                            .clip(RoundedCornerShape(999.dp))
                    ) {
                        val w = size.width
                        val h = size.height
                        val cr = CornerRadius(h / 2f, h / 2f)

                        drawRoundRect(
                            color = LoadTrackBlack,
                            size = size,
                            cornerRadius = cr
                        )

                        val fillW = (w * animatedProgress).coerceIn(0f, w)
                        if (fillW > 2f) {
                            clipRect(left = 0f, top = 0f, right = fillW, bottom = h) {
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(
                                        colorStops = arrayOf(
                                            0.0f to LoadPurpleDeep,
                                            0.52f to LoadPurple,
                                            0.84f to LoadYellow,
                                            1.0f to Color(0xFFFFF7B2)
                                        )
                                    ),
                                    size = Size(fillW, h),
                                    cornerRadius = cr
                                )

                                // Smooth animated shine sweeping across the progress bar
                                val gleamCenter = w * shimmerOffset
                                val gleamWidth = w * 0.22f
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.58f),
                                            Color.Transparent
                                        ),
                                        startX = gleamCenter - gleamWidth / 2f,
                                        endX = gleamCenter + gleamWidth / 2f
                                    ),
                                    topLeft = Offset(0f, 0f),
                                    size = Size(w, h)
                                )
                            }
                        }

                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    LoadPurple.copy(alpha = 0.72f),
                                    Color.White.copy(alpha = 0.24f),
                                    LoadYellow.copy(alpha = 0.72f)
                                )
                            ),
                            size = size,
                            cornerRadius = cr,
                            style = Stroke(width = 1.4f)
                        )
                    }

                    // Percentage capsule on the right side of the bar
                    Surface(
                        color = LoadTrackBlack,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(
                            1.dp,
                            Brush.horizontalGradient(listOf(LoadPurple, LoadYellow))
                        )
                    ) {
                        Text(
                            text = "${(animatedProgress * 100).toInt().coerceIn(0, 100)}%",
                            fontFamily = JetBrainsMonoFont,
                            fontSize = if (rm.isCompactWidth) 10.sp else 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = LoadYellow,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
