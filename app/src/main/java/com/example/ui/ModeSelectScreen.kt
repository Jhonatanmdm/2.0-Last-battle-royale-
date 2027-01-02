package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameModeOption
import com.example.ui.theme.BarlowCondensedFont
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.PurpleEpic
import com.example.ui.theme.RajdhaniFont
import com.example.ui.theme.TextSecondary

private enum class ModeCardKind { RANKED, CLASSIC, ARENA, TRAINING }

@Composable
fun ModeSelectPanel(
    selected: GameModeOption,
    isRankedSelected: Boolean = false,
    onSelect: (GameModeOption) -> Unit,
    onSelectWithRanked: ((mode: GameModeOption, ranked: Boolean) -> Unit)? = null,
    onOpenRankedScreen: (() -> Unit)? = null,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val rm = LocalResponsiveMetrics.current
    val initialKind = when {
        selected == GameModeOption.ARENA -> ModeCardKind.ARENA
        selected == GameModeOption.TRAINING -> ModeCardKind.TRAINING
        isRankedSelected -> ModeCardKind.RANKED
        else -> ModeCardKind.CLASSIC
    }
    val initialTeam = when (selected) {
        GameModeOption.DUO -> "DUO"
        GameModeOption.SQUAD -> "SQUAD"
        else -> "SOLO"
    }

    var activeKind by remember(selected, isRankedSelected) { mutableStateOf(initialKind) }
    var teamSize by remember(selected) { mutableStateOf(initialTeam) }

    val supportsTeamSize = activeKind == ModeCardKind.RANKED || activeKind == ModeCardKind.CLASSIC

    fun resolveMode(): GameModeOption = when (activeKind) {
        ModeCardKind.ARENA -> GameModeOption.ARENA
        ModeCardKind.TRAINING -> GameModeOption.TRAINING
        ModeCardKind.RANKED, ModeCardKind.CLASSIC -> GameModeOption.fromId(teamSize)
    }

    fun confirmSelection() {
        val nextMode = resolveMode()
        val rankedFlag = activeKind == ModeCardKind.RANKED
        if (onSelectWithRanked != null) {
            onSelectWithRanked(nextMode, rankedFlag)
        } else {
            onSelect(nextMode)
        }
        onClose()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050A14))
            .testTag("mode_select_screen_root")
    ) {
        // Atmospheric Solaris map artwork backdrop
        Image(
            painter = painterResource(id = R.drawable.img_map_solaris),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.26f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xF0050A14),
                        0.5f to Color(0xCC060D1B),
                        1.0f to Color(0xF6040812)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // === TOP HEADER ===
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (rm.isCompactHeight) 48.dp else 56.dp)
                    .background(Color(0xDD0A1324))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("mode_select_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "MODOS DE JOGO",
                        fontFamily = BarlowCondensedFont,
                        fontSize = if (rm.isCompactHeight) 20.sp else 23.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 1.sp,
                        color = Color.White
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF0E1B30),
                        border = BorderStroke(1.dp, TacticalGoldMid.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = when (activeKind) {
                                ModeCardKind.RANKED -> "BR RANQUEADA • $teamSize"
                                ModeCardKind.CLASSIC -> "BR CLÁSSICO • $teamSize"
                                ModeCardKind.ARENA -> "ARENA RÁPIDA • ONLINE"
                                ModeCardKind.TRAINING -> "BR COM BOTS • SOLO"
                            },
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TacticalGoldBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    if (onOpenRankedScreen != null) {
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(TacticalChamferSm)
                                .clickable { onOpenRankedScreen() }
                                .padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(38.dp)
                                    .clip(TacticalChamferSm)
                                    .background(TacticalGoldMid.copy(alpha = 0.22f))
                                    .border(1.2.dp, TacticalGoldBright, TacticalChamferSm)
                                    .padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.EmojiEvents,
                                        contentDescription = null,
                                        tint = TacticalGoldBright,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        "PATENTES",
                                        fontFamily = BarlowCondensedFont,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = TacticalGoldBright
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(TacticalGoldBright, CyberCyan.copy(alpha = 0.6f), Color.Transparent)
                        )
                    )
            )

            // === 2x2 FREE FIRE MODE CARDS GRID ===
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = if (rm.isCompactWidth) 10.dp else 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModeHeroCard(
                        title = "BR RANQUEADA",
                        subtitle = "Dispute pontos de patente e suba para Mestre!",
                        mapTag = "ILHA SOLARIS • 50 JOG.",
                        badge = "TEMPORADA 1",
                        imageRes = R.drawable.img_entry_keyart,
                        icon = Icons.Filled.EmojiEvents,
                        accent = TacticalGoldBright,
                        selected = activeKind == ModeCardKind.RANKED,
                        testTag = "mode_option_ranked",
                        teamPill = if (activeKind == ModeCardKind.RANKED) teamSize else "SOLO/DUO/SQUAD",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { activeKind = ModeCardKind.RANKED }
                    )
                    ModeHeroCard(
                        title = "BR CLÁSSICO",
                        subtitle = "Partida casual completa com 50 jogadores na ilha.",
                        mapTag = "ILHA SOLARIS • 50 JOG.",
                        badge = "CASUAL",
                        imageRes = R.drawable.img_map_solaris,
                        icon = Icons.Filled.Public,
                        accent = CyberCyan,
                        selected = activeKind == ModeCardKind.CLASSIC,
                        testTag = "mode_option_${teamSize.lowercase()}",
                        teamPill = if (activeKind == ModeCardKind.CLASSIC) teamSize else "SOLO/DUO/SQUAD",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { activeKind = ModeCardKind.CLASSIC }
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModeHeroCard(
                        title = "ARENA RÁPIDA",
                        subtitle = "Combate intenso em zona compacta contra jogadores.",
                        mapTag = "PORTO APEX • 6 JOG.",
                        badge = "ONLINE",
                        imageRes = R.drawable.img_armory_bg,
                        icon = Icons.Filled.Radar,
                        accent = PurpleEpic,
                        selected = activeKind == ModeCardKind.ARENA,
                        testTag = "mode_option_arena",
                        teamPill = "SOLO",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { activeKind = ModeCardKind.ARENA }
                    )
                    ModeHeroCard(
                        title = "BR COM BOTS",
                        subtitle = "Treine mira, rotação, airdrop e zona segura offline.",
                        mapTag = "ILHA SOLARIS • 12 JOG.",
                        badge = "TREINO",
                        imageRes = R.drawable.img_lobby_bg,
                        icon = Icons.Filled.SmartToy,
                        accent = EmeraldReady,
                        selected = activeKind == ModeCardKind.TRAINING,
                        testTag = "mode_option_training",
                        teamPill = "SOLO",
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        onClick = { activeKind = ModeCardKind.TRAINING }
                    )
                }
            }

            // === BOTTOM BAR: SOLO / DUO / SQUAD + CONFIRMAR ===
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color(0xE80A1324), Color(0xFA060B15)))
                    )
                    .border(BorderStroke(1.dp, TacticalSteelBorder.copy(alpha = 0.55f)))
                    .padding(horizontal = if (rm.isCompactWidth) 10.dp else 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Team Size Segmented Selector (always visible; active for Ranked & Classic!)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (!rm.isCompactWidth) {
                        Text(
                            text = if (supportsTeamSize) "EQUIPE:" else "FORMATO:",
                            fontFamily = BarlowCondensedFont,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Black,
                            color = TextSecondary,
                            letterSpacing = 0.7.sp
                        )
                    }
                    listOf(
                        Triple("SOLO", "1", Icons.Filled.Person),
                        Triple("DUO", "2", Icons.Filled.Group),
                        Triple("SQUAD", "4", Icons.Filled.Groups)
                    ).forEach { (id, count, icon) ->
                        val isSelected = if (supportsTeamSize) teamSize == id else id == "SOLO"
                        val enabled = supportsTeamSize
                        val accent = if (activeKind == ModeCardKind.RANKED) TacticalGoldBright else CyberCyan
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(TacticalChamferSm)
                                .alpha(if (enabled || id == "SOLO") 1f else 0.35f)
                                .clickable(enabled = enabled) { teamSize = id }
                                .testTag("mode_team_${id.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                drawChamferPlate(
                                    cutPx = 7f,
                                    topColor = if (isSelected) accent else Color(0xFF0E182B),
                                    bottomColor = if (isSelected) accent.copy(alpha = 0.78f) else Color(0xFF08101E),
                                    borderColor = if (isSelected) accent else TacticalSteelBorder,
                                    strokePx = if (isSelected) 2f else 1.3f
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = id,
                                    tint = if (isSelected) Color(0xFF090E17) else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "$id ($count)",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isSelected) Color(0xFF090E17) else Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                // Forged Gold Confirm CTA
                Box(
                    modifier = Modifier
                        .width(if (rm.isCompactWidth) 136.dp else 172.dp)
                        .height(48.dp)
                        .clip(TacticalChamferSm)
                        .clickable { confirmSelection() }
                        .testTag("mode_select_confirm_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawChamferPlate(
                            cutPx = 9f,
                            topColor = TacticalGoldBright,
                            bottomColor = TacticalGoldMid,
                            borderColor = TacticalGoldDeep,
                            strokePx = 2f
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = TacticalGoldInk,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "CONFIRMAR",
                            fontFamily = BarlowCondensedFont,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 0.8.sp,
                            color = TacticalGoldInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeHeroCard(
    title: String,
    subtitle: String,
    mapTag: String,
    badge: String,
    @DrawableRes imageRes: Int,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    testTag: String,
    teamPill: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(TacticalChamferLg)
            .border(
                width = if (selected) 2.5.dp else 1.2.dp,
                color = if (selected) accent else TacticalSteelBorder.copy(alpha = 0.7f),
                shape = TacticalChamferLg
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        // Real mode artwork
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Contrast scrim so text is crisp on every card
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xEC060C18),
                        0.55f to Color(0xB8081122),
                        1.0f to Color(0x66060C18)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x55000000),
                        1.0f to accent.copy(alpha = if (selected) 0.28f else 0.08f)
                    )
                )
        )

        // Left glowing accent strip when selected
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accent)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top badge row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = accent,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = badge,
                            fontFamily = BarlowCondensedFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF070C16),
                            letterSpacing = 0.6.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = Color(0xBB070D1A),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = teamPill,
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Selecionado",
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Bottom title + description
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = mapTag,
                    fontFamily = JetBrainsMonoFont,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Text(
                    text = title,
                    fontFamily = BarlowCondensedFont,
                    fontSize = 24.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 0.8.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontFamily = RajdhaniFont,
                    fontSize = 11.5.sp,
                    lineHeight = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
