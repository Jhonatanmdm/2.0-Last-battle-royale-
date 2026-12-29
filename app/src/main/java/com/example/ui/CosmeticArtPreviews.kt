package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** Real generated studio artwork emblem for custom 3D backpacks and military pack. */
internal fun backpackDrawableRes(id: String): Int? = when (id) {
    "pack_shadow_dragon" -> R.drawable.img_pack_shadow_dragon
    "pack_pink_bunny" -> R.drawable.img_pack_pink_bunny
    "pack_dragon_wings" -> R.drawable.img_pack_dragon_wings
    "pack_cyber_jetpack" -> R.drawable.img_pack_cyber_jetpack
    "pack_katana_shield" -> R.drawable.img_pack_katana_shield
    "pack_crystal_core" -> R.drawable.img_pack_crystal_core
    "pack_solar_drone" -> R.drawable.img_pack_solar_drone
    "item_mochila_militar", "mochila_militar", "vault_pack_default" -> R.drawable.img_item_mochila_militar
    else -> null
}

/** Real generated studio portrait icon for all 4 official 3D characters. */
internal fun characterDrawableRes(id: String): Int? = when {
    id == "defiers_anthem" || id == "bundle_defiers" -> R.drawable.img_char_defiers
    id == "bonebruiser" || id == "bundle_bonebruiser" -> R.drawable.img_char_bonebruiser
    id == "chisel_dream" || id == "bundle_chisel" -> R.drawable.img_char_chisel_alfa
    id == "chisel_dream_beta" || id == "bundle_chisel_beta" -> R.drawable.img_char_chisel_beta
    else -> null
}

/** Real generated studio render for the single original Opala Coupe vehicle. */
internal fun carSkinDrawableRes(id: String): Int? = when (id) {
    "car_default", "veh_opala_coupe" -> R.drawable.img_car_opala_default
    else -> null
}

/** Real generated studio pet portrait for the single original companion pet. */
internal fun petDrawableRes(id: String): Int? = when (id) {
    "pet_chicken_default", "chicken_pet" -> R.drawable.img_pet_chicken
    else -> null
}

/** Real generated studio artwork emblem for Shop tactical items (gloos, cars, pet, crates, medkit, loot case, backpack, characters). */
internal fun shopProductDrawableRes(targetId: String, previewModelId: String = ""): Int? =
    glooSkinDrawableRes(targetId)
        ?: carSkinDrawableRes(targetId)
        ?: petDrawableRes(targetId)
        ?: petDrawableRes(previewModelId)
        ?: backpackDrawableRes(targetId)
        ?: backpackDrawableRes(previewModelId)
        ?: characterDrawableRes(targetId)
        ?: characterDrawableRes(previewModelId)
        ?: when (previewModelId) {
            "supply_crate" -> R.drawable.img_item_supply_crate
            "loot_case" -> R.drawable.img_item_loot_case
            "medkit_2" -> R.drawable.img_item_medkit_pro
            "gloo_wall_free_fire" -> R.drawable.img_item_gloo_default
            "opala_coupe" -> R.drawable.img_car_opala_default
            else -> null
        }

/**
 * Full-wrap tactical rifle silhouette painted with each skin's real generated
 * seamless artwork (or marbled liquid pattern for extra variants) clipped to
 * the entire weapon body: stock, grip, magazine, receiver, rail, barrel, muzzle.
 */
@Composable
fun WeaponSkinThumb(
    skinId: String,
    primary: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val texResId = remember(skinId) {
        when (skinId) {
            "skin_plasma_magenta" -> R.drawable.img_wskin_splash_neon
            "skin_frost_diamond", "skin_arctic_blue" -> R.drawable.img_wskin_glacial_ice
            "skin_crimson_apex" -> R.drawable.img_wskin_inferno_lava
            "skin_obsidian_gold" -> R.drawable.img_wskin_obsidian_gold
            "skin_cyber_cyan" -> R.drawable.img_wskin_cyber_pulse
            "skin_toxic_venom" -> R.drawable.img_wskin_toxic_venom
            "skin_solar_amber" -> R.drawable.img_wskin_solar_amber
            "skin_royal_gold" -> R.drawable.img_wskin_royal_gold
            "skin_neon_violet" -> R.drawable.img_wskin_neon_violet
            "skin_emerald_ops" -> R.drawable.img_wskin_emerald_ops
            else -> null
        }
    }
    val texBitmap = remember(texResId) {
        texResId?.let { ImageBitmap.imageResource(context.resources, it) }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val padX = w * 0.05f
        val cy = h * 0.50f

        // Crisp dark studio aura behind full-wrap rifle
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.42f), Color.Transparent),
                center = Offset(w * 0.5f, cy),
                radius = w * 0.50f
            ),
            radius = w * 0.50f,
            center = Offset(w * 0.5f, cy)
        )

        // Sleek sculpted assault rifle silhouette matching showcase guns
        val gun = Path().apply {
            // Buttstock
            moveTo(padX, cy - h * 0.08f)
            lineTo(w * 0.25f, cy - h * 0.09f)
            // Receiver + raised carry rail / optic
            lineTo(w * 0.31f, cy - h * 0.16f)
            lineTo(w * 0.40f, cy - h * 0.16f)
            lineTo(w * 0.43f, cy - h * 0.25f)
            lineTo(w * 0.56f, cy - h * 0.24f)
            lineTo(w * 0.58f, cy - h * 0.16f)
            lineTo(w * 0.74f, cy - h * 0.12f)
            // Vented handguard + barrel + muzzle brake
            lineTo(w * 0.80f, cy - h * 0.06f)
            lineTo(w * 0.95f, cy - h * 0.05f)
            lineTo(w * 0.95f, cy + h * 0.015f)
            lineTo(w * 0.80f, cy + h * 0.025f)
            lineTo(w * 0.77f, cy + h * 0.08f)
            // Angled foregrip
            lineTo(w * 0.69f, cy + h * 0.16f)
            lineTo(w * 0.64f, cy + h * 0.16f)
            lineTo(w * 0.66f, cy + h * 0.07f)
            lineTo(w * 0.57f, cy + h * 0.07f)
            // Curved magazine
            lineTo(w * 0.61f, cy + h * 0.31f)
            lineTo(w * 0.51f, cy + h * 0.33f)
            lineTo(w * 0.47f, cy + h * 0.08f)
            // Trigger guard & pistol grip
            lineTo(w * 0.39f, cy + h * 0.08f)
            lineTo(w * 0.34f, cy + h * 0.28f)
            lineTo(w * 0.26f, cy + h * 0.26f)
            lineTo(w * 0.29f, cy + h * 0.07f)
            // Lower stock taper
            lineTo(w * 0.19f, cy + h * 0.06f)
            lineTo(padX, cy + h * 0.15f)
            close()
        }

        clipPath(gun) {
            if (texBitmap != null) {
                val colorTint = when (skinId) {
                    "skin_arctic_blue" -> ColorFilter.tint(Color(0xFF7DD3FC).copy(alpha = 0.32f), androidx.compose.ui.graphics.BlendMode.SrcAtop)
                    else -> null
                }
                drawImage(
                    image = texBitmap,
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(w.roundToInt().coerceAtLeast(1), h.roundToInt().coerceAtLeast(1)),
                    colorFilter = colorTint
                )
            } else if (skinId == "skin_default") {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF475569), Color(0xFF1E293B))
                    )
                )
                drawRect(
                    color = Color(0xFFF59E0B),
                    topLeft = Offset(w * 0.28f, cy - h * 0.01f),
                    size = Size(w * 0.44f, h * 0.03f)
                )
            } else {
                // Organic liquid marbled splashes for remaining skins
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(secondary, primary, secondary, primary.copy(alpha = 0.85f)),
                        start = Offset(0f, cy - h * 0.25f),
                        end = Offset(w, cy + h * 0.28f)
                    )
                )
                val swirl = Path().apply {
                    moveTo(0f, cy + h * 0.04f)
                    cubicTo(w * 0.25f, cy - h * 0.22f, w * 0.55f, cy + h * 0.22f, w, cy - h * 0.08f)
                }
                drawPath(swirl, Color.White.copy(alpha = 0.52f), style = Stroke(width = w * 0.036f, cap = StrokeCap.Round))
                val vein = Path().apply {
                    moveTo(w * 0.12f, cy - h * 0.10f)
                    lineTo(w * 0.38f, cy + h * 0.08f)
                    lineTo(w * 0.56f, cy - h * 0.12f)
                    lineTo(w * 0.82f, cy + h * 0.04f)
                }
                drawPath(vein, Color(0xFFFEF08A).copy(alpha = 0.72f), style = Stroke(width = w * 0.022f, cap = StrokeCap.Round))
            }

            // Crisp specular top sheen across the full weapon wrap
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                    startY = cy - h * 0.25f,
                    endY = cy
                )
            )
            // Internal weapon seam lines for authentic 3D relief
            drawLine(Color.Black.copy(alpha = 0.38f), Offset(w * 0.26f, cy + h * 0.04f), Offset(w * 0.76f, cy + h * 0.04f), strokeWidth = 1.6f)
            drawLine(Color.White.copy(alpha = 0.38f), Offset(w * 0.30f, cy - h * 0.10f), Offset(w * 0.72f, cy - h * 0.09f), strokeWidth = 1.2f)
        }

        // Sharp neon/ice silhouette rim outline
        drawPath(
            path = gun,
            color = when (skinId) {
                "skin_default" -> Color(0xFF94A3B8)
                "skin_frost_diamond" -> Color(0xFFE0F2FE)
                else -> primary.copy(alpha = 0.96f)
            },
            style = Stroke(width = if (skinId == "skin_frost_diamond") 2.6f else 2.1f)
        )
        // Bright optic lens glint
        drawCircle(
            color = Color.White,
            radius = w * 0.022f,
            center = Offset(w * 0.54f, cy - h * 0.19f)
        )
    }
}

/**
 * Distinct recognizable silhouettes for all 5 custom 3D backpacks + default military pack.
 */
@Composable
fun BackpackShapeThumb(
    backpackId: String,
    primary: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.38f), Color.Transparent),
                center = Offset(cx, cy),
                radius = minOf(w, h) * 0.48f
            ),
            radius = minOf(w, h) * 0.48f,
            center = Offset(cx, cy)
        )

        when (backpackId) {
            "pack_cyber_jetpack" -> {
                // Twin angled jetpack thruster pods + central reactor ring
                rotate(-10f, pivot = Offset(cx - w * 0.18f, cy)) {
                    drawRoundRect(
                        color = secondary,
                        topLeft = Offset(cx - w * 0.27f, cy - h * 0.26f),
                        size = Size(w * 0.16f, h * 0.48f),
                        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                    )
                    drawRect(primary, Offset(cx - w * 0.27f, cy - h * 0.14f), Size(w * 0.16f, h * 0.07f))
                }
                rotate(10f, pivot = Offset(cx + w * 0.18f, cy)) {
                    drawRoundRect(
                        color = secondary,
                        topLeft = Offset(cx + w * 0.11f, cy - h * 0.26f),
                        size = Size(w * 0.16f, h * 0.48f),
                        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                    )
                    drawRect(primary, Offset(cx + w * 0.11f, cy - h * 0.14f), Size(w * 0.16f, h * 0.07f))
                }
                // Exhaust jet flames
                val flameL = Path().apply {
                    moveTo(cx - w * 0.28f, cy + h * 0.20f)
                    lineTo(cx - w * 0.22f, cy + h * 0.42f)
                    lineTo(cx - w * 0.14f, cy + h * 0.20f)
                    close()
                }
                val flameR = Path().apply {
                    moveTo(cx + w * 0.14f, cy + h * 0.20f)
                    lineTo(cx + w * 0.22f, cy + h * 0.42f)
                    lineTo(cx + w * 0.28f, cy + h * 0.20f)
                    close()
                }
                drawPath(flameL, Color(0xFF67E8F9))
                drawPath(flameR, Color(0xFF67E8F9))
                // Central armored core + reactor circle
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(cx - w * 0.16f, cy - h * 0.20f),
                    size = Size(w * 0.32f, h * 0.40f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                drawCircle(primary, radius = w * 0.095f, center = Offset(cx, cy), style = Stroke(width = w * 0.032f))
                drawCircle(Color.White, radius = w * 0.045f, center = Offset(cx, cy))
            }

            "pack_dragon_wings" -> {
                // Sculpted flaring dragon wings
                val drawWing = { s: Float ->
                    val wing = Path().apply {
                        moveTo(cx, cy - h * 0.04f)
                        lineTo(cx + s * w * 0.18f, cy - h * 0.32f)
                        lineTo(cx + s * w * 0.44f, cy - h * 0.38f)
                        lineTo(cx + s * w * 0.34f, cy - h * 0.06f)
                        lineTo(cx + s * w * 0.46f, cy + h * 0.02f)
                        lineTo(cx + s * w * 0.28f, cy + h * 0.16f)
                        lineTo(cx + s * w * 0.34f, cy + h * 0.30f)
                        lineTo(cx + s * w * 0.14f, cy + h * 0.20f)
                        lineTo(cx, cy + h * 0.14f)
                        close()
                    }
                    drawPath(wing, secondary)
                    drawPath(wing, primary, style = Stroke(width = 3f))
                    drawLine(primary, Offset(cx, cy - h * 0.02f), Offset(cx + s * w * 0.40f, cy - h * 0.32f), strokeWidth = 3f)
                    drawLine(Color(0xFFF97316), Offset(cx, cy + h * 0.02f), Offset(cx + s * w * 0.38f, cy + h * 0.02f), strokeWidth = 2.6f)
                }
                drawWing(-1f)
                drawWing(1f)
                // Central diamond ember core
                val core = Path().apply {
                    moveTo(cx, cy - h * 0.14f)
                    lineTo(cx + w * 0.09f, cy)
                    lineTo(cx, cy + h * 0.16f)
                    lineTo(cx - w * 0.09f, cy)
                    close()
                }
                drawPath(core, primary)
                drawCircle(Color(0xFFFDE047), radius = w * 0.04f, center = Offset(cx, cy))
            }

            "pack_katana_shield" -> {
                // Crossed katanas rising behind hexagonal gold shield
                val drawKatana = { deg: Float ->
                    rotate(deg, pivot = Offset(cx, cy)) {
                        drawRoundRect(
                            color = Color(0xFFCBD5E1),
                            topLeft = Offset(cx - w * 0.022f, cy - h * 0.44f),
                            size = Size(w * 0.044f, h * 0.88f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                        // Red hilt wrap
                        drawRect(secondary, Offset(cx - w * 0.028f, cy - h * 0.44f), Size(w * 0.056f, h * 0.22f))
                        // Gold guard (tsuba)
                        drawRect(primary, Offset(cx - w * 0.075f, cy - h * 0.22f), Size(w * 0.15f, h * 0.036f))
                    }
                }
                drawKatana(-38f)
                drawKatana(38f)
                // Hexagonal samurai back shield
                val hex = Path().apply {
                    for (i in 0 until 6) {
                        val a = Math.toRadians((i * 60 - 90).toDouble())
                        val px = cx + (cos(a) * w * 0.21f).toFloat()
                        val py = cy + (sin(a) * h * 0.24f).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(hex, Color(0xFF1F2937))
                drawPath(hex, primary, style = Stroke(width = 4f))
                drawCircle(primary, radius = w * 0.07f, center = Offset(cx, cy))
            }

            "pack_crystal_core" -> {
                // Radiating crystal shard cluster + floating diamond halo
                val shards = listOf(
                    Triple(0f, -0.34f, 0.08f),
                    Triple(-0.22f, -0.22f, -0.5f),
                    Triple(0.22f, -0.22f, 0.5f),
                    Triple(-0.28f, 0.08f, -1.0f),
                    Triple(0.28f, 0.08f, 1.0f),
                    Triple(0f, 0.30f, 3.14f)
                )
                shards.forEach { (ox, oy, ang) ->
                    rotate(Math.toDegrees(ang.toDouble()).toFloat(), pivot = Offset(cx + ox * w * 0.55f, cy + oy * h * 0.55f)) {
                        val p = Path().apply {
                            val px = cx + ox * w * 0.55f
                            val py = cy + oy * h * 0.55f
                            moveTo(px, py - h * 0.16f)
                            lineTo(px + w * 0.075f, py + h * 0.06f)
                            lineTo(px - w * 0.075f, py + h * 0.06f)
                            close()
                        }
                        drawPath(p, primary.copy(alpha = 0.88f))
                        drawPath(p, Color.White.copy(alpha = 0.72f), style = Stroke(width = 1.6f))
                    }
                }
                drawCircle(Color.White.copy(alpha = 0.85f), radius = w * 0.24f, center = Offset(cx, cy), style = Stroke(width = 2.4f))
                val core = Path().apply {
                    moveTo(cx, cy - h * 0.17f)
                    lineTo(cx + w * 0.12f, cy)
                    lineTo(cx, cy + h * 0.17f)
                    lineTo(cx - w * 0.12f, cy)
                    close()
                }
                drawPath(core, Color(0xFFE0F2FE))
                drawPath(core, secondary, style = Stroke(width = 2.2f))
            }

            "pack_solar_drone" -> {
                // Quad-rotor solar drone pack
                val arms = listOf(
                    Offset(cx - w * 0.27f, cy - h * 0.24f),
                    Offset(cx + w * 0.27f, cy - h * 0.24f),
                    Offset(cx - w * 0.27f, cy + h * 0.24f),
                    Offset(cx + w * 0.27f, cy + h * 0.24f)
                )
                arms.forEach { pos ->
                    drawLine(Color(0xFF1E293B), Offset(cx, cy), pos, strokeWidth = 5f, cap = StrokeCap.Round)
                    drawCircle(secondary, radius = w * 0.095f, center = pos)
                    drawCircle(primary, radius = w * 0.095f, center = pos, style = Stroke(width = 3f))
                    drawLine(Color(0xFFFDE047), Offset(pos.x - w * 0.07f, pos.y), Offset(pos.x + w * 0.07f, pos.y), strokeWidth = 2.5f)
                }
                drawRoundRect(
                    color = secondary,
                    topLeft = Offset(cx - w * 0.16f, cy - h * 0.20f),
                    size = Size(w * 0.32f, h * 0.40f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                )
                drawCircle(primary, radius = w * 0.09f, center = Offset(cx, cy))
                drawCircle(Color(0xFFFDE047), radius = w * 0.045f, center = Offset(cx, cy))
            }

            "vault_pack_none" -> {
                drawCircle(Color(0xFF64748B), radius = w * 0.22f, center = Offset(cx, cy), style = Stroke(width = 4f))
                drawLine(Color(0xFFEF4444), Offset(cx - w * 0.16f, cy - h * 0.16f), Offset(cx + w * 0.16f, cy + h * 0.16f), strokeWidth = 4f)
            }

            else -> {
                // Default military tactical backpack silhouette
                drawRoundRect(
                    color = secondary,
                    topLeft = Offset(cx - w * 0.24f, cy - h * 0.24f),
                    size = Size(w * 0.48f, h * 0.56f),
                    cornerRadius = CornerRadius(w * 0.1f, w * 0.1f)
                )
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(cx - w * 0.18f, cy - h * 0.04f),
                    size = Size(w * 0.36f, h * 0.26f),
                    cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.28f),
                    topLeft = Offset(cx - w * 0.15f, cy - h * 0.28f),
                    size = Size(w * 0.30f, h * 0.10f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
            }
        }
    }
}

/**
 * Stylized operator bust silhouette tinted with each character skin's armor/glow colors.
 */
@Composable
fun CharacterSkinThumb(
    primary: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(cx, h * 0.48f),
                radius = minOf(w, h) * 0.48f
            ),
            radius = minOf(w, h) * 0.48f,
            center = Offset(cx, h * 0.48f)
        )

        // Shoulders & armored torso
        val torso = Path().apply {
            moveTo(cx - w * 0.30f, h * 0.88f)
            lineTo(cx - w * 0.24f, h * 0.52f)
            lineTo(cx - w * 0.09f, h * 0.44f)
            lineTo(cx + w * 0.09f, h * 0.44f)
            lineTo(cx + w * 0.24f, h * 0.52f)
            lineTo(cx + w * 0.30f, h * 0.88f)
            close()
        }
        drawPath(
            path = torso,
            brush = Brush.verticalGradient(colors = listOf(primary, secondary))
        )
        drawPath(torso, primary.copy(alpha = 0.95f), style = Stroke(width = 2.6f))
        // Chest core emblem
        drawRect(
            color = Color.White.copy(alpha = 0.82f),
            topLeft = Offset(cx - w * 0.06f, h * 0.58f),
            size = Size(w * 0.12f, h * 0.10f)
        )

        // Head & glowing tactical visor
        drawCircle(color = secondary, radius = w * 0.16f, center = Offset(cx, h * 0.30f))
        drawCircle(color = primary, radius = w * 0.16f, center = Offset(cx, h * 0.30f), style = Stroke(width = 2.8f))
        drawRoundRect(
            color = primary,
            topLeft = Offset(cx - w * 0.11f, h * 0.26f),
            size = Size(w * 0.22f, h * 0.065f),
            cornerRadius = CornerRadius(6f, 6f)
        )
    }
}

/**
 * Stylized Chevrolet Opala Coupé silhouette painted with each car skin's metallic finish and neon underglow.
 */
@Composable
fun CarSkinThumb(
    skinId: String,
    primary: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    val bodyTop = if (skinId == "car_default") Color(0xFF94A3B8) else primary
    val bodyBot = if (skinId == "car_default") Color(0xFF1E293B) else secondary
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cy = h * 0.54f

        // Ground neon underglow bar
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(w * 0.5f, cy + h * 0.19f),
                radius = w * 0.42f
            ),
            topLeft = Offset(w * 0.10f, cy + h * 0.08f),
            size = Size(w * 0.80f, h * 0.20f)
        )

        // Classic fastback coupe body
        val body = Path().apply {
            moveTo(w * 0.09f, cy + h * 0.09f)
            lineTo(w * 0.10f, cy - h * 0.04f)
            lineTo(w * 0.29f, cy - h * 0.07f)
            lineTo(w * 0.40f, cy - h * 0.23f)
            lineTo(w * 0.65f, cy - h * 0.23f)
            lineTo(w * 0.81f, cy - h * 0.06f)
            lineTo(w * 0.91f, cy - h * 0.03f)
            lineTo(w * 0.92f, cy + h * 0.09f)
            close()
        }
        drawPath(
            path = body,
            brush = Brush.verticalGradient(
                colors = listOf(bodyTop, bodyBot),
                startY = cy - h * 0.23f,
                endY = cy + h * 0.10f
            )
        )
        drawPath(body, primary.copy(alpha = 0.95f), style = Stroke(width = 2.2f))

        // Side window greenhouse
        val glass = Path().apply {
            moveTo(w * 0.34f, cy - h * 0.07f)
            lineTo(w * 0.43f, cy - h * 0.19f)
            lineTo(w * 0.63f, cy - h * 0.19f)
            lineTo(w * 0.75f, cy - h * 0.07f)
            close()
        }
        drawPath(glass, Color(0xCC0B1120))
        drawLine(Color.White.copy(alpha = 0.45f), Offset(w * 0.44f, cy - h * 0.17f), Offset(w * 0.61f, cy - h * 0.17f), strokeWidth = 1.6f)

        // Wheels & metallic rims
        listOf(w * 0.27f, w * 0.73f).forEach { wx ->
            drawCircle(Color(0xFF090D16), radius = h * 0.125f, center = Offset(wx, cy + h * 0.09f))
            drawCircle(Color(0xFFCBD5E1), radius = h * 0.065f, center = Offset(wx, cy + h * 0.09f), style = Stroke(width = 2.4f))
        }
        // Headlight & taillight accents
        drawRect(Color(0xFFFEF08A), topLeft = Offset(w * 0.87f, cy - h * 0.01f), size = Size(w * 0.045f, h * 0.045f))
        drawRect(Color(0xFFEF4444), topLeft = Offset(w * 0.085f, cy - h * 0.01f), size = Size(w * 0.035f, h * 0.045f))
    }
}

/**
 * Stylized animated Chicken Pet companion emblem tinted to each pet skin finish.
 */
@Composable
fun PetSkinThumb(
    primary: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.54f

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.42f), Color.Transparent),
                center = Offset(cx, cy),
                radius = minOf(w, h) * 0.46f
            ),
            radius = minOf(w, h) * 0.46f,
            center = Offset(cx, cy)
        )

        // Legs
        drawLine(Color(0xFFF97316), Offset(cx - w * 0.08f, cy + h * 0.18f), Offset(cx - w * 0.08f, cy + h * 0.32f), strokeWidth = 3.2f, cap = StrokeCap.Round)
        drawLine(Color(0xFFF97316), Offset(cx + w * 0.08f, cy + h * 0.18f), Offset(cx + w * 0.08f, cy + h * 0.32f), strokeWidth = 3.2f, cap = StrokeCap.Round)

        // Plump body + wing
        drawOval(
            brush = Brush.verticalGradient(colors = listOf(primary, primary.copy(alpha = 0.85f))),
            topLeft = Offset(cx - w * 0.22f, cy - h * 0.12f),
            size = Size(w * 0.44f, h * 0.34f)
        )
        drawOval(secondary.copy(alpha = 0.85f), topLeft = Offset(cx - w * 0.14f, cy - h * 0.02f), size = Size(w * 0.20f, h * 0.16f))

        // Head & red comb crest
        drawCircle(primary, radius = h * 0.14f, center = Offset(cx + w * 0.10f, cy - h * 0.14f))
        drawCircle(Color(0xFFEF4444), radius = h * 0.055f, center = Offset(cx + w * 0.08f, cy - h * 0.28f))
        drawCircle(Color(0xFFEF4444), radius = h * 0.045f, center = Offset(cx + w * 0.14f, cy - h * 0.26f))

        // Beak & eye
        val beak = Path().apply {
            moveTo(cx + w * 0.22f, cy - h * 0.16f)
            lineTo(cx + w * 0.31f, cy - h * 0.12f)
            lineTo(cx + w * 0.22f, cy - h * 0.08f)
            close()
        }
        drawPath(beak, Color(0xFFF59E0B))
        drawCircle(Color(0xFF0F172A), radius = h * 0.026f, center = Offset(cx + w * 0.15f, cy - h * 0.16f))
    }
}
