package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RankedCatalog
import com.example.data.RankedTierDef
import com.example.data.UserProfile
import com.example.ui.theme.BarlowCondensedFont
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.HudStartYellow
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.RajdhaniFont
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RankedScreen(
    profile: UserProfile,
    selectedTeamMode: String = "SOLO",
    onSelectTeamMode: (String) -> Unit = {},
    onPlayRanked: () -> Unit,
    onBack: () -> Unit
) {
    val activeTeamMode = if (selectedTeamMode in listOf("SOLO", "DUO", "SQUAD")) selectedTeamMode else "SOLO"
    val status = remember(profile.matchesPlayed, profile.wins, profile.eliminations) {
        RankedCatalog.statusFor(profile)
    }
    val tierColor = remember(status.tier.accentHex) { parseHexColor(status.tier.accentHex, SunsetGold) }
    val tierSecondary = remember(status.tier.secondaryHex) { parseHexColor(status.tier.secondaryHex, Color(0xFF1E293B)) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xF0050A14), Color(0xEC091529), Color(0xF404070E))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        val rm = LocalResponsiveMetrics.current
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.clip(TacticalChamferSm)) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawChamferPlate(
                                cutPx = 7f,
                                topColor = TacticalCarbonTop,
                                bottomColor = TacticalCarbonBottom,
                                borderColor = TacticalSteelBorder,
                                strokePx = 1.6f
                            )
                        }
                        IconButton(onClick = onBack, modifier = Modifier.testTag("ranked_back_button")) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar ao lobby",
                                tint = TextPrimary
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "RANQUEADA • TEMPORADA 1",
                            fontFamily = BarlowCondensedFont,
                            fontSize = rm.sp(21f),
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 0.8.sp,
                            color = TacticalGoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "50 jogadores em todas as partidas • Suba de patente vencendo!",
                            fontFamily = RajdhaniFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CyberCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                TacticalStartButton(
                    label = "JOGAR AGORA »",
                    modifier = Modifier.width(168.dp),
                    tag = "ranked_play_button",
                    onClick = onPlayRanked
                )
            }

            Spacer(Modifier.height(10.dp))

            // Horizontal split layout for mobile landscape
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // LEFT: Player current tier hero card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xCC09162B),
                    border = BorderStroke(1.5.dp, tierColor.copy(alpha = 0.8f)),
                    modifier = Modifier.weight(0.95f).fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(tierColor.copy(alpha = 0.18f), Color.Transparent),
                                    center = Offset(300f, 160f),
                                    radius = 420f
                                )
                            )
                            .padding(if (rm.isCompactHeight) 10.dp else 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "SUA PATENTE ATUAL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                ),
                                color = CyberCyan
                            )
                            Spacer(Modifier.height(6.dp))
                            RankEmblemCanvas(
                                primary = tierColor,
                                secondary = tierSecondary,
                                division = status.divisionLabel,
                                tierIndex = RankedCatalog.tiers.indexOf(status.tier),
                                sizeDp = if (rm.isCompactHeight) 74.dp else 96.dp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = status.fullTitle.uppercase(),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black
                                ),
                                color = tierColor
                            )
                            Text(
                                text = "${status.currentRp} PONTOS DE PATENTE",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = TextPrimary
                            )
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (status.nextTierRp != null) "Próxima patente" else "Patente máxima!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = if (status.nextTierRp != null) "${status.currentRp}/${status.nextTierRp} RP" else "TOPO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = tierColor
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            TacticalSegmentedProgressBar(
                                progress = status.progressFraction,
                                fillColor = tierColor,
                                trackColor = Color(0xFF1E293B),
                                segments = 12,
                                heightDp = 7.dp
                            )
                        }

                        // Mini stats row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RankStatChip("PARTIDAS", "${profile.matchesPlayed}", CyberCyan, Modifier.weight(1f))
                            RankStatChip("VITÓRIAS", "${profile.wins}", HudStartYellow, Modifier.weight(1f))
                            RankStatChip("ABATES", "${profile.eliminations}", Color(0xFFF87171), Modifier.weight(1f))
                        }

                        // SOLO / DUO / SQUAD selector — 50 players total in every mode
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "MODO DA RANQUEADA",
                                    color = CyberCyan,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Surface(
                                    color = Color(0x33FACC15),
                                    shape = RoundedCornerShape(4.dp),
                                    border = BorderStroke(0.8.dp, HudStartYellow.copy(alpha = 0.7f))
                                ) {
                                    Text(
                                        text = "50 JOGADORES",
                                        color = HudStartYellow,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    Triple("SOLO", "SOLO", "1"),
                                    Triple("DUO", "DUO", "2"),
                                    Triple("SQUAD", "SQUAD", "4")
                                ).forEach { (id, label, count) ->
                                    val selected = activeTeamMode == id
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(TacticalChamferSm)
                                            .clickable { onSelectTeamMode(id) }
                                            .testTag("ranked_mode_${id.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.matchParentSize()) {
                                            drawChamferPlate(
                                                cutPx = 7f,
                                                topColor = if (selected) TacticalGoldBright else TacticalCarbonTop,
                                                bottomColor = if (selected) TacticalGoldMid else TacticalCarbonBottom,
                                                borderColor = if (selected) TacticalGoldDeep else TacticalSteelBorder,
                                                strokePx = if (selected) 2f else 1.5f,
                                                cornerAccent = if (selected) null else CyberCyan.copy(alpha = 0.5f)
                                            )
                                        }
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontFamily = BarlowCondensedFont,
                                                color = if (selected) TacticalGoldInk else Color.White,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontStyle = FontStyle.Italic,
                                                letterSpacing = 0.6.sp
                                            )
                                            Text(
                                                text = "$count/EQUIPE • 50",
                                                fontFamily = JetBrainsMonoFont,
                                                color = if (selected) TacticalGoldInk.copy(alpha = 0.8f) else CyberCyan,
                                                fontSize = 7.2.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = "+120 RP Vitória • +18 RP Abate • +25 RP Partida",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = TextSecondary
                        )
                    }
                }

                // RIGHT: Free Fire-style 8-tier Ladder
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xCC071122),
                    border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                    modifier = Modifier.weight(1.35f).fillMaxHeight()
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.WorkspacePremium, null, tint = HudStartYellow, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "PATENTES DA TEMPORADA",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "6 Ligas • ${RankedCatalog.totalDivisions} Patentes",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = HudStartYellow
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(RankedCatalog.tiers.reversed(), key = { it.id }) { tier ->
                                val isCurrent = tier.id == status.tier.id
                                val isUnlocked = status.currentRp >= tier.minRp
                                val currentDivIdx = if (isCurrent) RankedCatalog.divisionIndexFor(tier, status.currentRp) else -1
                                RankLadderRow(
                                    tier = tier,
                                    tierIndex = RankedCatalog.tiers.indexOf(tier),
                                    isCurrent = isCurrent,
                                    isUnlocked = isUnlocked,
                                    currentDivIdx = currentDivIdx
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RankStatChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.clip(TacticalChamferSm)) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawChamferPlate(
                cutPx = 6f,
                topColor = TacticalCarbonTop,
                bottomColor = TacticalCarbonBottom,
                borderColor = color.copy(alpha = 0.5f),
                strokePx = 1.4f
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = color, fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(label, color = TextSecondary, fontFamily = BarlowCondensedFont, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun RankLadderRow(
    tier: RankedTierDef,
    tierIndex: Int,
    isCurrent: Boolean,
    isUnlocked: Boolean,
    currentDivIdx: Int
) {
    val accent = remember(tier.accentHex) { parseHexColor(tier.accentHex, SunsetGold) }
    val secondary = remember(tier.secondaryHex) { parseHexColor(tier.secondaryHex, Color(0xFF1E293B)) }
    val rangeLabel = if (tier.maxRp == Long.MAX_VALUE) "${tier.minRp}+ RP" else "${tier.minRp}–${tier.maxRp} RP"
    val divText = "I – ${RankedCatalog.romanFor(tier.subdivisions - 1)} (${tier.subdivisions} níveis)"

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = when {
            isCurrent -> accent.copy(alpha = 0.2f)
            isUnlocked -> Color(0xCC0D1B30)
            else -> Color(0x8808101E)
        },
        border = BorderStroke(
            width = if (isCurrent) 1.8.dp else 1.dp,
            color = when {
                isCurrent -> accent
                isUnlocked -> accent.copy(alpha = 0.45f)
                else -> Color(0x22FFFFFF)
            }
        ),
        modifier = Modifier.fillMaxWidth().testTag("rank_tier_${tier.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RankEmblemCanvas(
                primary = accent,
                secondary = secondary,
                division = if (isCurrent) RankedCatalog.romanFor(currentDivIdx) else "",
                tierIndex = tierIndex,
                sizeDp = 44.dp
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tier.name.uppercase(),
                        color = if (isUnlocked) accent else Color(0xFF94A3B8),
                        fontWeight = FontWeight.Black,
                        fontSize = 13.5.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = Color(0x66000000),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = rangeLabel,
                            color = TextPrimary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    if (isCurrent) {
                        Spacer(Modifier.width(6.dp))
                        Surface(color = accent, shape = RoundedCornerShape(4.dp)) {
                            Text(
                                text = "ATUAL",
                                color = ObsidianDeep,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (d in 0 until tier.subdivisions) {
                        val reached = isUnlocked && (!isCurrent || d <= currentDivIdx)
                        val isDivHere = isCurrent && d == currentDivIdx
                        Surface(
                            shape = RoundedCornerShape(3.dp),
                            color = when {
                                isDivHere -> accent
                                reached -> accent.copy(alpha = 0.28f)
                                else -> Color(0x33FFFFFF)
                            }
                        ) {
                            Text(
                                text = RankedCatalog.romanFor(d),
                                color = if (isDivHere) ObsidianDeep else if (reached) Color.White else Color(0xFF94A3B8),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "$divText  •  ${tier.seasonReward}",
                    color = TextSecondary,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(6.dp))
            when {
                isCurrent -> Icon(Icons.Filled.LocalFireDepartment, "Patente atual", tint = accent, modifier = Modifier.size(20.dp))
                isUnlocked -> Icon(Icons.Filled.CheckCircle, "Desbloqueada", tint = EmeraldReady, modifier = Modifier.size(20.dp))
                else -> Icon(Icons.Filled.Lock, "Bloqueada", tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
internal fun RankEmblemCanvas(
    primary: Color,
    secondary: Color,
    division: String,
    tierIndex: Int,
    sizeDp: Dp
) {
    Box(modifier = Modifier.size(sizeDp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Double layered sharp wings matching LAST STAND rank crest chart
            val outerWings = Path().apply {
                // Left outer wing blades
                moveTo(cx - w * 0.48f, cy - h * 0.24f)
                lineTo(cx - w * 0.18f, cy - h * 0.10f)
                lineTo(cx - w * 0.24f, cy + h * 0.04f)
                lineTo(cx - w * 0.44f, cy - h * 0.06f)
                close()
                moveTo(cx - w * 0.42f, cy + h * 0.02f)
                lineTo(cx - w * 0.18f, cy + h * 0.06f)
                lineTo(cx - w * 0.22f, cy + h * 0.22f)
                close()
                // Right outer wing blades
                moveTo(cx + w * 0.48f, cy - h * 0.24f)
                lineTo(cx + w * 0.18f, cy - h * 0.10f)
                lineTo(cx + w * 0.24f, cy + h * 0.04f)
                lineTo(cx + w * 0.44f, cy - h * 0.06f)
                close()
                moveTo(cx + w * 0.42f, cy + h * 0.02f)
                lineTo(cx + w * 0.18f, cy + h * 0.06f)
                lineTo(cx + w * 0.22f, cy + h * 0.22f)
                close()
            }
            drawPath(
                outerWings,
                brush = Brush.verticalGradient(
                    if (tierIndex >= 5) listOf(Color.White, primary, secondary)
                    else listOf(primary.copy(alpha = 0.95f), secondary)
                )
            )

            // Angular dark-interior shield crest with metallic rim
            val shield = Path().apply {
                moveTo(cx, h * 0.08f)
                lineTo(cx + w * 0.29f, h * 0.22f)
                lineTo(cx + w * 0.24f, h * 0.66f)
                lineTo(cx, h * 0.90f)
                lineTo(cx - w * 0.24f, h * 0.66f)
                lineTo(cx - w * 0.29f, h * 0.22f)
                close()
            }
            drawPath(
                path = shield,
                brush = Brush.verticalGradient(listOf(Color(0xFF1A1C24), secondary.copy(alpha = 0.92f), Color(0xFF0A0B0F)))
            )
            drawPath(
                path = shield,
                brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.92f), primary, secondary)),
                style = Stroke(width = w * 0.055f)
            )

            // Crown silhouette inside shield top
            val crown = Path().apply {
                moveTo(cx - w * 0.13f, cy + h * 0.03f)
                lineTo(cx - w * 0.16f, cy - h * 0.16f)
                lineTo(cx - w * 0.06f, cy - h * 0.06f)
                lineTo(cx, cy - h * 0.20f)
                lineTo(cx + w * 0.06f, cy - h * 0.06f)
                lineTo(cx + w * 0.16f, cy - h * 0.16f)
                lineTo(cx + w * 0.13f, cy + h * 0.03f)
                close()
            }
            drawPath(crown, color = primary)

            // Bottom badge ribbon bar for Roman numeral / tier mark
            val ribbon = Path().apply {
                moveTo(cx - w * 0.22f, h * 0.60f)
                lineTo(cx + w * 0.22f, h * 0.60f)
                lineTo(cx + w * 0.17f, h * 0.80f)
                lineTo(cx - w * 0.17f, h * 0.80f)
                close()
            }
            drawPath(ribbon, color = Color(0xEE080B12))
            drawPath(ribbon, color = primary, style = Stroke(width = w * 0.025f))
        }
        if (division.isNotEmpty()) {
            Text(
                text = division,
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = if (sizeDp > 60.dp) 13.sp else 7.5.sp,
                modifier = Modifier.padding(top = sizeDp * 0.36f)
            )
        } else {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .padding(top = sizeDp * 0.36f)
                    .size(sizeDp * 0.16f)
            )
        }
    }
}

internal fun parseHexColor(hex: String, fallback: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        Color(fallback.toArgb())
    }
}
