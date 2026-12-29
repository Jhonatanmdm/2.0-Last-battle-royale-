package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.GenericShape
import com.example.ui.theme.BarlowCondensedFont
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianDeep

// Handcrafted tactical Battle Royale palette: smoked carbon, gunmetal, esports gold & restrained cyan
internal val TacticalCarbonTop = Color(0xEC161F31)
internal val TacticalCarbonBottom = Color(0xF2080D17)
internal val TacticalCarbonSolid = Color(0xF20C1322)
internal val TacticalSteelBorder = Color(0x884A5D7A)
internal val TacticalSteelHighlight = Color(0x44CBD5E1)
internal val TacticalGoldBright = Color(0xFFFFE135)
internal val TacticalGoldMid = Color(0xFFF5B700)
internal val TacticalGoldDeep = Color(0xFF9A6000)
internal val TacticalGoldInk = Color(0xFF101318)
internal val TacticalCyanAccent = Color(0xFF22D3EE)
internal val TacticalPaperTop = Color(0xFFF8FAFC)
internal val TacticalPaperBottom = Color(0xFFDCE3EC)

internal fun chamferShape(cutDp: Float): Shape = GenericShape { size, _ ->
    val c = (cutDp * (size.height / 34f).coerceIn(0.6f, 1.5f)).coerceAtMost(size.minDimension * 0.42f)
    moveTo(c, 0f)
    lineTo(size.width - c, 0f)
    lineTo(size.width, c)
    lineTo(size.width, size.height - c)
    lineTo(size.width - c, size.height)
    lineTo(c, size.height)
    lineTo(0f, size.height - c)
    lineTo(0f, c)
    close()
}

internal val TacticalChamferSm: Shape = chamferShape(4.5f)
internal val TacticalChamferMd: Shape = chamferShape(6f)
internal val TacticalChamferLg: Shape = chamferShape(8f)

internal val MenuBladeShape: Shape = GenericShape { size, _ ->
    val slant = size.height * 0.25f
    val corner = size.height * 0.14f
    moveTo(corner, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width - slant, size.height)
    lineTo(0f, size.height)
    lineTo(0f, corner)
    close()
}

internal val SlantedBannerRightShape: Shape = GenericShape { size, _ ->
    val cut = size.height * 0.34f
    moveTo(cut, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

internal val SlantedStartCtaShape: Shape = GenericShape { size, _ ->
    val slant = size.height * 0.30f
    moveTo(slant, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width - slant * 0.55f, size.height)
    lineTo(0f, size.height)
    close()
}

internal fun DrawScope.drawChamferPlate(
    cutPx: Float,
    topColor: Color,
    bottomColor: Color,
    borderColor: Color,
    strokePx: Float = 2f,
    topHighlight: Color = TacticalSteelHighlight,
    cornerAccent: Color? = null
) {
    val w = size.width
    val h = size.height
    val c = cutPx.coerceAtMost(minOf(w, h) * 0.42f)
    val path = Path().apply {
        moveTo(c, 0f)
        lineTo(w - c, 0f)
        lineTo(w, c)
        lineTo(w, h - c)
        lineTo(w - c, h)
        lineTo(c, h)
        lineTo(0f, h - c)
        lineTo(0f, c)
        close()
    }
    drawPath(path, Brush.verticalGradient(listOf(topColor, bottomColor)))
    // Crisp top bevel specular line
    drawLine(
        color = topHighlight,
        start = Offset(c + 1f, 1.5f),
        end = Offset(w - c - 1f, 1.5f),
        strokeWidth = 1.6f
    )
    // Subtle dark lower edge for grounded weight
    drawLine(
        color = Color(0xBB02060F),
        start = Offset(c + 1f, h - 1.2f),
        end = Offset(w - c - 1f, h - 1.2f),
        strokeWidth = 2f
    )
    drawPath(path, color = borderColor, style = Stroke(width = strokePx))
    if (cornerAccent != null) {
        val len = (c * 1.4f + 6f).coerceAtMost(w * 0.25f)
        drawLine(cornerAccent, Offset(c, 1.4f), Offset(c + len, 1.4f), strokeWidth = 2.6f)
        drawLine(cornerAccent, Offset(w - c - len, h - 1.4f), Offset(w - c, h - 1.4f), strokeWidth = 2.6f)
    }
}

/**
 * Handcrafted Battle Royale menu blade button.
 * Primary highlight mode (LOJA) uses solid forged gold with dark ink, mirroring authentic BR lobbies.
 */
@Composable
internal fun TacticalMenuBladeButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    primaryGoldFill: Boolean = false,
    goldTrim: Boolean = false,
    modifier: Modifier = Modifier,
    tag: String,
    onClick: () -> Unit
) {
    val rm = LocalResponsiveMetrics.current
    val interaction = remember { MutableInteractionSource() }
    val heightDp = if (primaryGoldFill) rm.lobbyMenuRowHeight + 3.dp else rm.lobbyMenuRowHeight

    Box(
        modifier = modifier
            .height(heightDp)
            .clip(MenuBladeShape)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = if (primaryGoldFill) ObsidianDeep else TacticalGoldBright),
                onClick = onClick
            )
            .testTag(tag)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val slant = h * 0.25f
            val corner = h * 0.14f

            val blade = Path().apply {
                moveTo(corner, 0f)
                lineTo(w, 0f)
                lineTo(w - slant, h)
                lineTo(0f, h)
                lineTo(0f, corner)
                close()
            }

            if (primaryGoldFill) {
                drawPath(
                    blade,
                    Brush.verticalGradient(listOf(TacticalGoldBright, TacticalGoldMid))
                )
                // Grounded forged bottom lip
                drawLine(TacticalGoldDeep, Offset(0f, h - 2.2f), Offset(w - slant, h - 2.2f), strokeWidth = 4.4f)
                // Top specular bevel
                drawLine(Color(0xDDFFFBEB), Offset(corner + 1f, 1.4f), Offset(w - 2f, 1.4f), strokeWidth = 2f)
                // Subtle diagonal grip ticks on the angled right tip
                for (i in 0..1) {
                    val tx = w - slant - 10f - i * 8f
                    if (tx > w * 0.65f) {
                        drawLine(
                            color = Color(0x38101318),
                            start = Offset(tx + slant * 0.65f, h * 0.18f),
                            end = Offset(tx, h * 0.82f),
                            strokeWidth = 2.5f
                        )
                    }
                }
                drawPath(blade, color = Color(0xFF784B00), style = Stroke(width = 1.6f))
            } else {
                val topCol = when {
                    selected -> Color(0xF217375F)
                    goldTrim -> Color(0xF0251D10)
                    else -> Color(0xEE182233)
                }
                val botCol = when {
                    selected -> Color(0xF50B1D36)
                    goldTrim -> Color(0xF2110E08)
                    else -> Color(0xF20A101B)
                }
                drawPath(blade, Brush.verticalGradient(listOf(topCol, botCol)))

                // Diagonal carbon sheen stripe strictly clipped inside blade
                clipPath(blade) {
                    drawPath(
                        Path().apply {
                            moveTo(w * 0.58f, 0f)
                            lineTo(w * 0.72f, 0f)
                            lineTo(w * 0.58f, h)
                            lineTo(w * 0.44f, h)
                            close()
                        },
                        color = Color(0x0AFFFFFF)
                    )
                }

                // Crisp left accent bar
                val accent = when {
                    selected -> TacticalCyanAccent
                    goldTrim -> TacticalGoldMid
                    else -> Color(0xB394A3B8)
                }
                drawRect(color = accent, topLeft = Offset(0f, corner), size = Size(6.5f, h - corner))

                // Right slanted micro-stripe detail
                val stripeColor = when {
                    selected -> TacticalCyanAccent.copy(alpha = 0.7f)
                    goldTrim -> TacticalGoldMid.copy(alpha = 0.7f)
                    else -> Color(0x44CBD5E1)
                }
                drawLine(
                    color = stripeColor,
                    start = Offset(w - 9f, 0f),
                    end = Offset(w - slant - 9f, h),
                    strokeWidth = 2.6f
                )

                // Top bevel + dark bottom shadow edge
                drawLine(Color(0x36FFFFFF), Offset(corner + 6f, 1.3f), Offset(w - 2f, 1.3f), strokeWidth = 1.4f)
                drawLine(Color(0xCC03060E), Offset(0f, h - 1.3f), Offset(w - slant, h - 1.3f), strokeWidth = 2f)

                val strokeCol = when {
                    selected -> TacticalCyanAccent.copy(alpha = 0.85f)
                    goldTrim -> TacticalGoldMid.copy(alpha = 0.65f)
                    else -> Color(0x6643546E)
                }
                drawPath(blade, color = strokeCol, style = Stroke(width = if (selected || goldTrim) 2f else 1.5f))
            }
        }

        val contentColor = when {
            primaryGoldFill -> TacticalGoldInk
            selected -> TacticalCyanAccent
            goldTrim -> TacticalGoldBright
            else -> Color(0xFFF1F5F9)
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = if (primaryGoldFill) 10.dp else 11.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(if (primaryGoldFill) 16.dp else 14.5.dp)
            )
            Text(
                text = label,
                color = contentColor,
                fontFamily = BarlowCondensedFont,
                fontSize = when {
                    primaryGoldFill && rm.isCompactHeight -> 14.5.sp
                    primaryGoldFill -> 16.sp
                    rm.isCompactHeight -> 12.5.sp
                    else -> 13.5.sp
                },
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                letterSpacing = 0.7.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Chamfered dark-carbon currency counter with a fused angled gold [+] action block.
 */
@Composable
internal fun TacticalCurrencyBar(
    amount: String,
    icon: ImageVector,
    iconTint: Color,
    iconDesc: String,
    addDesc: String,
    tag: String,
    isCompact: Boolean,
    onClick: () -> Unit
) {
    val rm = LocalResponsiveMetrics.current
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .height(32.dp)
            .clip(TacticalChamferSm)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = TacticalGoldBright),
                onClick = onClick
            )
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .background(Brush.verticalGradient(listOf(TacticalCarbonTop, TacticalCarbonBottom)))
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawLine(Color(0x33FFFFFF), Offset(0f, 1.2f), Offset(size.width, 1.2f), strokeWidth = 1.4f)
                drawLine(TacticalSteelBorder, Offset(0f, size.height - 1.2f), Offset(size.width, size.height - 1.2f), strokeWidth = 1.6f)
                drawLine(TacticalSteelBorder, Offset(1f, 0f), Offset(1f, size.height), strokeWidth = 1.6f)
            }
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(start = if (isCompact) 6.dp else 8.dp, end = if (isCompact) 6.dp else 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, iconDesc, tint = iconTint, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = amount,
                    color = Color(0xFFF8FAFC),
                    fontFamily = JetBrainsMonoFont,
                    fontSize = rm.sp(11f),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
        // Fused solid angled gold [+] cap
        Box(
            modifier = Modifier
                .width(24.dp)
                .fillMaxHeight()
                .background(Brush.verticalGradient(listOf(TacticalGoldBright, TacticalGoldMid))),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawLine(TacticalGoldDeep, Offset(0f, size.height - 1.8f), Offset(size.width, size.height - 1.8f), strokeWidth = 3f)
                drawLine(Color(0xCCFFFFFF), Offset(0f, 1.2f), Offset(size.width, 1.2f), strokeWidth = 1.4f)
            }
            Icon(Icons.Filled.Add, addDesc, tint = TacticalGoldInk, modifier = Modifier.size(14.dp))
        }
    }
}

/**
 * Sharp chamfered utility rail icon button (replaces generic soft rounded squares).
 */
@Composable
internal fun TacticalRailIconButton(
    icon: ImageVector,
    label: String,
    tint: Color = Color(0xFFF1F5F9),
    badgeDot: Boolean = false,
    selected: Boolean = false,
    tag: String,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(TacticalChamferSm)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = TacticalGoldBright),
                onClick = onClick
            )
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawChamferPlate(
                cutPx = 8f,
                topColor = if (selected) Color(0xF01C3B66) else TacticalCarbonTop,
                bottomColor = if (selected) Color(0xF50B1D36) else TacticalCarbonBottom,
                borderColor = if (selected) TacticalGoldMid else TacticalSteelBorder,
                strokePx = if (selected) 2.2f else 1.5f,
                cornerAccent = if (selected) TacticalGoldBright else null
            )
        }
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
        if (badgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp)
                    .size(6.dp)
                    .background(CrimsonAlert)
            )
        }
    }
}

/**
 * Segmented esports XP / progress bar with beveled ticks (no generic M3 capsule bar).
 */
@Composable
internal fun TacticalSegmentedProgressBar(
    progress: Float,
    fillColor: Color,
    trackColor: Color = Color(0x4494A3B8),
    segments: Int = 8,
    heightDp: Dp = 4.dp,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp)
    ) {
        val gap = 2.5f
        val segW = ((size.width - gap * (segments - 1)) / segments).coerceAtLeast(2f)
        val filled = clamped * segments
        for (i in 0 until segments) {
            val x = i * (segW + gap)
            val amt = (filled - i).coerceIn(0f, 1f)
            drawRect(color = trackColor, topLeft = Offset(x, 0f), size = Size(segW, size.height))
            if (amt > 0f) {
                drawRect(color = fillColor, topLeft = Offset(x, 0f), size = Size(segW * amt, size.height))
            }
        }
    }
}

/**
 * Signature DECOLAR » CTA: layered dark offset base, forged metallic gold parallelogram,
 * tactical left chevron bars, and a strictly clipped specular sheen sweep.
 */
@Composable
internal fun TacticalStartButton(
    label: String,
    modifier: Modifier = Modifier,
    tag: String = "play_button",
    onClick: () -> Unit
) {
    val rm = LocalResponsiveMetrics.current
    val interaction = remember { MutableInteractionSource() }
    val shimmerAnim = rememberInfiniteTransition(label = "start_glint")
    val glintX by shimmerAnim.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glint_x"
    )

    Box(
        modifier = modifier
            .height(48.dp)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = ObsidianDeep),
                onClick = onClick
            )
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val slant = h * 0.30f

            // Grounded dark-carbon backing shadow plate (subtle 3D lift)
            val basePlate = Path().apply {
                moveTo(slant + 2f, 3f)
                lineTo(w, 3f)
                lineTo(w - slant * 0.55f, h)
                lineTo(2f, h)
                close()
            }
            drawPath(basePlate, color = Color(0xEE090D16))

            // Main forged gold blade
            val topH = h - 3f
            val bodyPath = Path().apply {
                moveTo(slant, 0f)
                lineTo(w - 2f, 0f)
                lineTo(w - 2f - slant * 0.55f, topH)
                lineTo(0f, topH)
                close()
            }
            drawPath(
                path = bodyPath,
                brush = Brush.verticalGradient(
                    0f to Color(0xFFFFEC59),
                    0.55f to TacticalGoldMid,
                    1f to Color(0xFFD98200)
                )
            )

            // Strictly clipped details inside the parallelogram
            clipPath(bodyPath) {
                // Dark tactical slash stripes at the left edge
                for (i in 0 until 2) {
                    val xOff = 10f + i * 11f
                    drawPath(
                        Path().apply {
                            moveTo(xOff + slant * 0.5f, 0f)
                            lineTo(xOff + slant * 0.5f + 5.5f, 0f)
                            lineTo(xOff + 5.5f, topH)
                            lineTo(xOff, topH)
                            close()
                        },
                        color = Color(0xD8101318)
                    )
                }

                // Subtle clipped diagonal metallic sheen (never spills outside edge!)
                val gx = w * glintX
                drawPath(
                    Path().apply {
                        moveTo(gx + 18f, 0f)
                        lineTo(gx + 34f, 0f)
                        lineTo(gx + 10f, topH)
                        lineTo(gx - 6f, topH)
                        close()
                    },
                    color = Color(0x46FFFDF0)
                )
            }

            // Crisp top specular highlight + deep bottom bevel + hairline border
            drawLine(Color(0xF0FFFBEB), Offset(slant + 2f, 1.8f), Offset(w - 4f, 1.8f), strokeWidth = 2f)
            drawLine(TacticalGoldDeep, Offset(1f, topH - 1.8f), Offset(w - 3f - slant * 0.55f, topH - 1.8f), strokeWidth = 3.2f)
            drawPath(bodyPath, color = Color(0xFF704200), style = Stroke(width = 1.6f))
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 18.dp, end = 8.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = label.replace("»", "").trim(),
                color = TacticalGoldInk,
                fontFamily = BarlowCondensedFont,
                fontSize = rm.sp(22f),
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                letterSpacing = 1.4.sp,
                maxLines = 1
            )
            Spacer(Modifier.width(5.dp))
            // Crisp hand-drawn double chevron arrow (no stretched unicode glyphs)
            Canvas(modifier = Modifier.size(width = 16.dp, height = 14.dp)) {
                val stroke = Stroke(width = 3.4f)
                val c1 = Path().apply {
                    moveTo(1f, 1.5f)
                    lineTo(7f, size.height / 2f)
                    lineTo(1f, size.height - 1.5f)
                }
                val c2 = Path().apply {
                    moveTo(8.5f, 1.5f)
                    lineTo(14.5f, size.height / 2f)
                    lineTo(8.5f, size.height - 1.5f)
                }
                drawPath(c1, color = TacticalGoldInk.copy(alpha = 0.72f), style = stroke)
                drawPath(c2, color = TacticalGoldInk, style = stroke)
            }
        }
    }
}
