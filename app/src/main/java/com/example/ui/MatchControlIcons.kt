package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

/**
 * Custom crisp white vector silhouettes matching the Battle Royale match HUD reference.
 */
@Composable
internal fun FireBulletGlyph(tint: Color = Color.White, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        rotate(degrees = -42f, pivot = Offset(cx, cy)) {
            // Kinetic burst lines behind bullet tail
            drawLine(
                color = tint,
                start = Offset(cx - w * 0.16f, cy + h * 0.16f),
                end = Offset(cx - w * 0.30f, cy + h * 0.28f),
                strokeWidth = w * 0.045f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = tint,
                start = Offset(cx + w * 0.16f, cy + h * 0.16f),
                end = Offset(cx + w * 0.30f, cy + h * 0.28f),
                strokeWidth = w * 0.045f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = tint,
                start = Offset(cx, cy + h * 0.22f),
                end = Offset(cx, cy + h * 0.36f),
                strokeWidth = w * 0.045f,
                cap = StrokeCap.Round
            )

            // Cartridge body
            val bodyW = w * 0.20f
            val bodyH = h * 0.30f
            drawRoundRect(
                color = tint,
                topLeft = Offset(cx - bodyW / 2f, cy - bodyH * 0.35f),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(3f, 3f)
            )
            // Base rim
            drawRoundRect(
                color = tint,
                topLeft = Offset(cx - bodyW * 0.58f, cy + bodyH * 0.58f),
                size = Size(bodyW * 1.16f, h * 0.06f),
                cornerRadius = CornerRadius(2f, 2f)
            )
            // Pointed warhead tip
            val tip = Path().apply {
                moveTo(cx, cy - h * 0.34f)
                quadraticTo(cx + bodyW * 0.52f, cy - h * 0.18f, cx + bodyW * 0.48f, cy - bodyH * 0.40f)
                lineTo(cx - bodyW * 0.48f, cy - bodyH * 0.40f)
                quadraticTo(cx - bodyW * 0.52f, cy - h * 0.18f, cx, cy - h * 0.34f)
                close()
            }
            drawPath(tip, color = tint)
        }
    }
}

@Composable
internal fun WeaponSilhouetteGlyph(kind: String, tint: Color = Color.White, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (kind) {
            "RIFLE" -> {
                val p = Path().apply {
                    // Stock
                    moveTo(w * 0.04f, h * 0.46f)
                    lineTo(w * 0.22f, h * 0.40f)
                    lineTo(w * 0.24f, h * 0.56f)
                    lineTo(w * 0.06f, h * 0.66f)
                    close()
                    // Receiver + barrel
                    moveTo(w * 0.22f, h * 0.34f)
                    lineTo(w * 0.72f, h * 0.34f)
                    lineTo(w * 0.72f, h * 0.48f)
                    lineTo(w * 0.22f, h * 0.50f)
                    close()
                    // Extended barrel
                    moveTo(w * 0.72f, h * 0.37f)
                    lineTo(w * 0.96f, h * 0.37f)
                    lineTo(w * 0.96f, h * 0.43f)
                    lineTo(w * 0.72f, h * 0.43f)
                    close()
                    // Magazine curve
                    moveTo(w * 0.49f, h * 0.49f)
                    lineTo(w * 0.56f, h * 0.49f)
                    lineTo(w * 0.60f, h * 0.80f)
                    lineTo(w * 0.52f, h * 0.82f)
                    close()
                    // Grip
                    moveTo(w * 0.30f, h * 0.50f)
                    lineTo(w * 0.36f, h * 0.50f)
                    lineTo(w * 0.31f, h * 0.74f)
                    lineTo(w * 0.25f, h * 0.72f)
                    close()
                    // Sight block
                    moveTo(w * 0.34f, h * 0.25f)
                    lineTo(w * 0.52f, h * 0.25f)
                    lineTo(w * 0.50f, h * 0.34f)
                    lineTo(w * 0.36f, h * 0.34f)
                    close()
                }
                drawPath(p, color = tint)
            }
            "SHOTGUN" -> {
                rotate(degrees = -22f, pivot = Offset(w / 2f, h / 2f)) {
                    val p = Path().apply {
                        moveTo(w * 0.06f, h * 0.54f)
                        lineTo(w * 0.28f, h * 0.44f)
                        lineTo(w * 0.94f, h * 0.44f)
                        lineTo(w * 0.94f, h * 0.52f)
                        lineTo(w * 0.32f, h * 0.52f)
                        lineTo(w * 0.14f, h * 0.68f)
                        close()
                    }
                    drawPath(p, color = tint)
                    drawLine(tint, Offset(w * 0.42f, h * 0.56f), Offset(w * 0.66f, h * 0.56f), strokeWidth = h * 0.12f, cap = StrokeCap.Round)
                }
            }
            "SNIPER" -> {
                val p = Path().apply {
                    // Buttstock
                    moveTo(w * 0.03f, h * 0.50f)
                    lineTo(w * 0.22f, h * 0.44f)
                    lineTo(w * 0.24f, h * 0.56f)
                    lineTo(w * 0.05f, h * 0.68f)
                    close()
                    // Receiver
                    moveTo(w * 0.22f, h * 0.40f)
                    lineTo(w * 0.58f, h * 0.40f)
                    lineTo(w * 0.58f, h * 0.52f)
                    lineTo(w * 0.22f, h * 0.53f)
                    close()
                    // Long precision barrel + muzzle brake
                    moveTo(w * 0.58f, h * 0.43f)
                    lineTo(w * 0.94f, h * 0.43f)
                    lineTo(w * 0.94f, h * 0.48f)
                    lineTo(w * 0.58f, h * 0.48f)
                    close()
                    moveTo(w * 0.93f, h * 0.40f)
                    lineTo(w * 0.98f, h * 0.40f)
                    lineTo(w * 0.98f, h * 0.51f)
                    lineTo(w * 0.93f, h * 0.51f)
                    close()
                    // Raised tactical scope
                    moveTo(w * 0.26f, h * 0.20f)
                    lineTo(w * 0.56f, h * 0.20f)
                    lineTo(w * 0.56f, h * 0.30f)
                    lineTo(w * 0.26f, h * 0.30f)
                    close()
                    // Scope mounts
                    moveTo(w * 0.31f, h * 0.30f)
                    lineTo(w * 0.35f, h * 0.30f)
                    lineTo(w * 0.35f, h * 0.40f)
                    lineTo(w * 0.31f, h * 0.40f)
                    close()
                    moveTo(w * 0.47f, h * 0.30f)
                    lineTo(w * 0.51f, h * 0.30f)
                    lineTo(w * 0.51f, h * 0.40f)
                    lineTo(w * 0.47f, h * 0.40f)
                    close()
                    // Short mag & grip
                    moveTo(w * 0.41f, h * 0.52f)
                    lineTo(w * 0.47f, h * 0.52f)
                    lineTo(w * 0.48f, h * 0.72f)
                    lineTo(w * 0.42f, h * 0.72f)
                    close()
                    moveTo(w * 0.28f, h * 0.52f)
                    lineTo(w * 0.34f, h * 0.52f)
                    lineTo(w * 0.29f, h * 0.74f)
                    lineTo(w * 0.23f, h * 0.72f)
                    close()
                }
                drawPath(p, color = tint)
            }
            else -> { // PISTOL
                rotate(degrees = -14f, pivot = Offset(w / 2f, h / 2f)) {
                    val p = Path().apply {
                        moveTo(w * 0.18f, h * 0.28f)
                        lineTo(w * 0.84f, h * 0.28f)
                        lineTo(w * 0.84f, h * 0.46f)
                        lineTo(w * 0.44f, h * 0.46f)
                        lineTo(w * 0.36f, h * 0.84f)
                        lineTo(w * 0.16f, h * 0.80f)
                        lineTo(w * 0.26f, h * 0.46f)
                        lineTo(w * 0.18f, h * 0.46f)
                        close()
                    }
                    drawPath(p, color = tint)
                }
            }
        }
    }
}

@Composable
internal fun CrosshairRingGlyph(tint: Color = Color.White, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.34f
        drawCircle(tint, radius = r, center = Offset(cx, cy), style = Stroke(width = w * 0.065f))
        drawCircle(tint, radius = r * 0.22f, center = Offset(cx, cy))
        drawLine(tint, Offset(cx - r * 1.38f, cy), Offset(cx - r * 0.42f, cy), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
        drawLine(tint, Offset(cx + r * 0.42f, cy), Offset(cx + r * 1.38f, cy), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
        drawLine(tint, Offset(cx, cy - r * 1.38f), Offset(cx, cy - r * 0.42f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
        drawLine(tint, Offset(cx, cy + r * 0.42f), Offset(cx, cy + r * 1.38f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
    }
}
