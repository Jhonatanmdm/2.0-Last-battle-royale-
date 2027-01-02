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
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FriendEntry
import com.example.data.PublicPlayer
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
    friends: List<FriendEntry> = emptyList(),
    globalPlayers: List<PublicPlayer> = emptyList(),
    onPlayRanked: () -> Unit,
    onBack: () -> Unit
) {
    val activeTeamMode = if (selectedTeamMode in listOf("SOLO", "DUO", "SQUAD")) selectedTeamMode else "SOLO"
    val status = remember(profile.matchesPlayed, profile.wins, profile.eliminations) {
        RankedCatalog.statusFor(profile)
    }
    val tierColor = remember(status.tier.accentHex) { parseHexColor(status.tier.accentHex, SunsetGold) }
    val tierSecondary = remember(status.tier.secondaryHex) { parseHexColor(status.tier.secondaryHex, Color(0xFF1E293B)) }
    val currentTierIdx = remember(status.tier.id) { RankedCatalog.tiers.indexOf(status.tier).coerceAtLeast(0) }
    val nextTier = remember(currentTierIdx) { RankedCatalog.tiers.getOrNull(currentTierIdx + 1) }
    val kdRatio = remember(profile.matchesPlayed, profile.wins, profile.eliminations) {
        val deaths = (profile.matchesPlayed - profile.wins).coerceAtLeast(1L)
        if (profile.matchesPlayed == 0L) "0.00" else String.format("%.2f", profile.eliminations.toFloat() / deaths.toFloat())
    }
    val numericId = remember(profile.userId, profile.callsign) {
        computeNumericPlayerId(profile.userId, profile.callsign)
    }

    var rankTab by remember { mutableIntStateOf(0) } // 0 = Amigos, 1 = Global
    var showAllTiersDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xC80A2550), Color(0xBC103266), Color(0xD8081C3E))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("ranked_screen_root")
    ) {
        val rm = LocalResponsiveMetrics.current
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // TOP BAR: Back + Nick/ID + Season badge + RP Counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                    Column {
                        Text(
                            text = profile.displayName,
                            fontFamily = BarlowCondensedFont,
                            fontSize = rm.sp(20f),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ID: $numericId  •  RANQUEADA 50 JOGADORES",
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 9.5.sp,
                            color = CyberCyan,
                            maxLines = 1
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color(0x40FACC15),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, TacticalGoldBright.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Filled.EmojiEvents, null, tint = TacticalGoldBright, modifier = Modifier.size(15.dp))
                            Text(
                                text = "${status.currentRp} RP",
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TacticalGoldBright
                            )
                        }
                    }

                    TacticalStartButton(
                        label = "JOGAR »",
                        modifier = Modifier.width(138.dp),
                        tag = "ranked_play_button",
                        onClick = onPlayRanked
                    )
                }
            }

            // 3-COLUMN FREE FIRE RANKED LAYOUT
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // LEFT: Tabela de Rank (Amigos / Global)
                Column(
                    modifier = Modifier
                        .weight(0.76f)
                        .fillMaxHeight()
                        .clip(TacticalChamferSm)
                        .background(Color(0xD8080F1D))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(TacticalGoldBright, TacticalGoldMid)))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Icon(Icons.Filled.EmojiEvents, null, tint = TacticalGoldInk, modifier = Modifier.size(15.dp))
                            Text(
                                text = "TABELA DE RANK",
                                fontFamily = BarlowCondensedFont,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TacticalGoldInk
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        // Current player row always pinned at top
                        item(key = "self_row") {
                            RankedTableRow(
                                rank = 1,
                                name = profile.displayName,
                                subtitle = "${status.fullTitle} • ${status.currentRp} RP",
                                isSelf = true,
                                accent = tierColor
                            )
                        }

                        if (rankTab == 0) {
                            if (friends.isEmpty()) {
                                item(key = "empty_friends") {
                                    Text(
                                        text = "Adicione amigos para comparar patentes nesta temporada.",
                                        fontFamily = RajdhaniFont,
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 14.dp)
                                    )
                                }
                            } else {
                                items(friends.size) { idx ->
                                    val f = friends[idx]
                                    RankedTableRow(
                                        rank = idx + 2,
                                        name = f.displayName,
                                        subtitle = f.callsign,
                                        isSelf = false,
                                        accent = CyberCyan
                                    )
                                }
                            }
                        } else {
                            if (globalPlayers.isEmpty()) {
                                item(key = "empty_global") {
                                    Text(
                                        text = "Conecte-se com Google para ver o ranking global em tempo real.",
                                        fontFamily = RajdhaniFont,
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 14.dp)
                                    )
                                }
                            } else {
                                val others = globalPlayers.filter { it.userId != profile.userId }.take(15)
                                items(others.size) { idx ->
                                    val p = others[idx]
                                    RankedTableRow(
                                        rank = idx + 2,
                                        name = p.displayName,
                                        subtitle = "Nv.${p.level} • ${p.callsign}",
                                        isSelf = false,
                                        accent = SunsetGold
                                    )
                                }
                            }
                        }
                    }

                    // Amigos / Global bottom tab bar
                    Row(modifier = Modifier.fillMaxWidth().height(38.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (rankTab == 0) Color(0xFFF1F5F9) else Color(0xFF141E30))
                                .clickable { rankTab = 0 },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "AMIGOS",
                                fontFamily = BarlowCondensedFont,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (rankTab == 0) Color(0xFF0F172A) else TextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (rankTab == 1) Color(0xFFF1F5F9) else Color(0xFF141E30))
                                .clickable { rankTab = 1 },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "GLOBAL",
                                fontFamily = BarlowCondensedFont,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (rankTab == 1) Color(0xFF0F172A) else TextSecondary
                            )
                        }
                    }
                }

                // CENTER: Big Rank Emblem + Pontuação + Próximo Nível Rewards + SOLO/DUO/SQUAD
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .fillMaxHeight()
                        .clip(TacticalChamferLg)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(tierColor.copy(alpha = 0.22f), Color(0xD8081122)),
                                center = Offset(300f, 120f),
                                radius = 440f
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Season header pill
                    Surface(
                        color = Color(0x99050B16),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, TacticalGoldMid.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "TEMPORADA 1  •  ILHA SOLARIS",
                            fontFamily = BarlowCondensedFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 0.9.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 3.dp)
                        )
                    }

                    // Big central rank emblem + title + RP progress
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = status.fullTitle.uppercase(),
                            fontFamily = BarlowCondensedFont,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Black,
                            color = tierColor,
                            letterSpacing = 1.sp
                        )
                        RankEmblemCanvas(
                            primary = tierColor,
                            secondary = tierSecondary,
                            division = status.divisionLabel,
                            tierIndex = currentTierIdx,
                            sizeDp = if (rm.isCompactHeight) 68.dp else 86.dp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "PONTUAÇÃO ${status.currentRp}",
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TacticalGoldBright
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(modifier = Modifier.fillMaxWidth(0.86f)) {
                            TacticalSegmentedProgressBar(
                                progress = status.progressFraction,
                                fillColor = TacticalGoldBright,
                                trackColor = Color(0xFF1E293B),
                                segments = 14,
                                heightDp = 7.dp
                            )
                        }
                    }

                    // Próximo Nível Rewards Strip + Ver Todas
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = Color(0xD8040812), shape = RoundedCornerShape(4.dp)) {
                                Text(
                                    text = "PRÓXIMO NÍVEL",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TacticalGoldBright,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Surface(
                                color = Color(0xFFF1F5F9),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier
                                    .clickable { showAllTiersDialog = true }
                                    .testTag("ranked_view_all_tiers")
                            ) {
                                Text(
                                    text = "VER TUDO",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F172A),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RankedRewardBox(
                                label = nextTier?.name ?: "MÁXIMO",
                                color = nextTier?.let { parseHexColor(it.accentHex, SunsetGold) } ?: TacticalGoldBright,
                                modifier = Modifier.weight(1f)
                            )
                            RankedRewardBox(label = "+500 Ouro", color = TacticalGoldBright, modifier = Modifier.weight(1f))
                            RankedRewardBox(label = "+120 RP/Vit", color = EmeraldReady, modifier = Modifier.weight(1f))
                        }
                    }

                    // SOLO / DUO / SQUAD selector
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            Triple("SOLO", "1", Icons.Filled.Person),
                            Triple("DUO", "2", Icons.Filled.Group),
                            Triple("SQUAD", "4", Icons.Filled.Groups)
                        ).forEach { (id, count, icon) ->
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
                                        cutPx = 6f,
                                        topColor = if (selected) TacticalGoldBright else TacticalCarbonTop,
                                        bottomColor = if (selected) TacticalGoldMid else TacticalCarbonBottom,
                                        borderColor = if (selected) TacticalGoldDeep else TacticalSteelBorder,
                                        strokePx = if (selected) 2f else 1.4f
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = id,
                                        tint = if (selected) TacticalGoldInk else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "$id ($count)",
                                        fontFamily = BarlowCondensedFont,
                                        color = if (selected) TacticalGoldInk else Color.White,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // RIGHT: Missões Diárias + Estatísticas da Temporada
                Column(
                    modifier = Modifier.weight(0.84f).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Missões Diárias card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.75f)
                            .clip(TacticalChamferSm)
                            .background(Color(0xD80A1221))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xEE111E33))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("MISSÕES DIÁRIAS", fontFamily = BarlowCondensedFont, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = TacticalGoldBright)
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(1.5.dp).background(TacticalGoldMid))
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "• Jogar 1 partida Ranqueada (+25 RP)",
                                fontFamily = RajdhaniFont,
                                fontSize = 11.sp,
                                color = if (profile.matchesPlayed > 0) EmeraldReady else Color.White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "• Eliminar 3 inimigos (+18 RP/kill)",
                                fontFamily = RajdhaniFont,
                                fontSize = 11.sp,
                                color = if (profile.eliminations >= 3) EmeraldReady else Color.White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "• Conquistar 1 BOOYAH (+120 RP)",
                                fontFamily = RajdhaniFont,
                                fontSize = 11.sp,
                                color = if (profile.wins > 0) EmeraldReady else TextSecondary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Estatísticas da Temporada card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1.25f)
                            .clip(TacticalChamferSm)
                            .background(Color(0xD80A1221))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xEE111E33))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("ESTATÍSTICAS DA TEMP.", fontFamily = BarlowCondensedFont, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = TacticalGoldBright)
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(1.5.dp).background(TacticalGoldMid))
                        Column(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.SpaceEvenly
                        ) {
                            SeasonStatLine("Total de Jogos", "${profile.matchesPlayed}", Color.White)
                            SeasonStatLine("Abates Totais", "${profile.eliminations}", Color(0xFFF87171))
                            SeasonStatLine("Taxa de K/D", kdRatio, EmeraldReady)
                            SeasonStatLine("BOOYAHs", "${profile.wins}", TacticalGoldBright)
                            SeasonStatLine("Pontuação Atual", "${status.currentRp} RP", CyberCyan)
                        }
                    }
                }
            }
        }
    }

    // Modal showing all 6 season leagues / full ladder
    if (showAllTiersDialog) {
        AlertDialog(
            onDismissRequest = { showAllTiersDialog = false },
            containerColor = Color(0xFF0A1426),
            title = {
                Text(
                    "PATENTES DA TEMPORADA (${RankedCatalog.totalDivisions} DIVISÕES)",
                    fontFamily = BarlowCondensedFont,
                    fontWeight = FontWeight.ExtraBold,
                    color = TacticalGoldBright
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(260.dp),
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
            },
            confirmButton = {
                TextButton(onClick = { showAllTiersDialog = false }) {
                    Text("FECHAR", color = TacticalGoldBright, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun RankedTableRow(
    rank: Int,
    name: String,
    subtitle: String,
    isSelf: Boolean,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(5.dp))
            .background(if (isSelf) Color(0x38FACC15) else Color(0xFF101A2C))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            text = "$rank",
            fontFamily = JetBrainsMonoFont,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (isSelf || rank <= 3) TacticalGoldBright else TextSecondary,
            modifier = Modifier.width(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(name, fontFamily = BarlowCondensedFont, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontFamily = JetBrainsMonoFont, fontSize = 8.sp, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun RankedRewardBox(label: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(Color(0xFF0A1424)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawChamferPlate(
                cutPx = 4f,
                topColor = Color(0xFF111E33),
                bottomColor = Color(0xFF070D19),
                borderColor = color.copy(alpha = 0.6f),
                strokePx = 1.2f
            )
        }
        Text(
            text = label.uppercase(),
            fontFamily = BarlowCondensedFont,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SeasonStatLine(label: String, value: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("• $label", fontFamily = RajdhaniFont, fontSize = 11.5.sp, color = Color(0xFFE2E8F0), fontWeight = FontWeight.SemiBold)
        Text(value, fontFamily = JetBrainsMonoFont, fontSize = 11.5.sp, color = color, fontWeight = FontWeight.ExtraBold)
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
