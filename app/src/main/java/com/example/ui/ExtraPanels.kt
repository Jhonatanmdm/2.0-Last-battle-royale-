package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NicknameValidator
import com.example.data.RankedCatalog
import com.example.data.UserProfile
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.HudDarkGlass
import com.example.ui.theme.HudStartYellow
import com.example.ui.theme.HudStrokeBlue
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
private fun AccentDrawerFrame(
    title: String,
    subtitle: String,
    onClose: () -> Unit,
    widthDp: Int = 365,
    bgResId: Int = R.drawable.img_entry_keyart,
    content: @Composable () -> Unit
) {
    val rm = LocalResponsiveMetrics.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(
                top = rm.lobbyTopBarClearance,
                bottom = if (rm.isCompactHeight) 14.dp else 54.dp,
                end = if (rm.isCompactWidth) 10.dp else 14.dp
            )
    ) {
        Surface(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(rm.drawerWidth(widthDp, maxFraction = 0.54f))
                .fillMaxHeight(),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xF012161C),
            border = BorderStroke(1.2.dp, Color(0x3DFFFFFF))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = bgResId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xE010141A), Color(0xF212161C))
                            )
                        )
                )
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xEE1A2029), Color(0xE612161C))
                                )
                            )
                            .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.headlineMedium.copy(fontStyle = FontStyle.Italic),
                                color = Color(0xFFD9A938)
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(onClick = onClose, modifier = Modifier.testTag("close_extra_panel")) {
                            Icon(Icons.Filled.Close, contentDescription = "Fechar", tint = TextPrimary)
                        }
                    }
                    Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                        content()
                    }
                }
            }
        }
    }
}

private data class EventHubEntry(
    val id: String,
    val sideLabel: String,
    val highlightDot: Boolean,
    val posterRes: Int,
    val posterTitle: String,
    val posterSubtitle: String,
    val details: String,
    val period: String,
    val rows: List<EventRewardRowData>
)

private data class EventRewardRowData(
    val progressIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val progressText: String,
    val progressReady: Boolean,
    val rewardIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val rewardLabel: String,
    val rarityColor: Color,
    val statusCaption: String,
    val actionLabel: String,
    val enabled: Boolean = true,
    val onClick: () -> Unit
)

@Composable
fun EventsPanel(
    profile: UserProfile = UserProfile(userId = ""),
    onClaimCardEvent: (NicknameValidator.EventCardDef) -> Unit = {},
    onOpenModeSelect: () -> Unit,
    onOpenRanked: () -> Unit = onOpenModeSelect,
    onOpenShop: () -> Unit = onOpenModeSelect,
    onStartTraining: () -> Unit,
    onClose: () -> Unit
) {
    androidx.activity.compose.BackHandler(onBack = onClose)
    val matches = profile.matchesPlayed.toInt()
    val elims = profile.eliminations.toInt()
    val wins = profile.wins.toInt()
    val ranked = remember(profile.matchesPlayed, profile.wins, profile.eliminations) {
        RankedCatalog.statusFor(profile)
    }

    val goldAccent = Color(0xFFF5B727)
    val orangeDot = Color(0xFFFF6D1F)
    val barBg = Color(0xE6222933)
    val railBg = Color(0xE6141921)

    var topTab by remember { androidx.compose.runtime.mutableIntStateOf(1) } // 0 = Eventos, 1 = Temporada 1, 2 = Notícias
    var selectedEventIdx by remember { androidx.compose.runtime.mutableIntStateOf(0) }

    val cardEvents = NicknameValidator.CARD_EVENTS
    val hasClaimableCard = cardEvents.any { ev ->
        ev.id !in profile.ownedSkinIds && ev.usedMarker !in profile.ownedSkinIds && (ev.goalKills <= 0 || elims >= ev.goalKills)
    }

    val eventEntries = remember(profile.matchesPlayed, profile.eliminations, profile.wins, profile.ownedSkinIds, ranked) {
        listOf(
            EventHubEntry(
                id = "solaris_op",
                sideLabel = "Operação Solaris",
                highlightDot = matches < 5,
                posterRes = R.drawable.img_event_summer,
                posterTitle = "OPERAÇÃO\nSOLARIS",
                posterSubtitle = "TEMPORADA 1 • ILHA SOLARIS",
                details = "Salte na Ilha Solaris, colete armas e equipamentos no chão e conquiste ouro e XP a cada partida concluída.",
                period = "Temporada 1 • Ativo permanentemente",
                rows = listOf(
                    EventRewardRowData(
                        progressIcon = Icons.Filled.Schedule,
                        progressText = "${matches.coerceAtMost(5)}/5",
                        progressReady = matches >= 5,
                        rewardIcon = Icons.Filled.MonetizationOn,
                        rewardLabel = "x300",
                        rarityColor = Color(0xFF9333EA),
                        statusCaption = "Partidas jogadas",
                        actionLabel = "ESCOLHER MODO",
                        onClick = onOpenModeSelect
                    ),
                    EventRewardRowData(
                        progressIcon = Icons.Filled.EmojiEvents,
                        progressText = "${wins.coerceAtMost(1)}/1",
                        progressReady = wins >= 1,
                        rewardIcon = Icons.Filled.Shield,
                        rewardLabel = "x1",
                        rarityColor = goldAccent,
                        statusCaption = "Primeira vitória",
                        actionLabel = "JOGAR",
                        onClick = onStartTraining
                    ),
                    EventRewardRowData(
                        progressIcon = Icons.Filled.DirectionsCar,
                        progressText = "6/6",
                        progressReady = true,
                        rewardIcon = Icons.Filled.DirectionsCar,
                        rewardLabel = "MAPA",
                        rarityColor = Color(0xFF0EA5E9),
                        statusCaption = "Opalas ativos na ilha",
                        actionLabel = "CAÇAR",
                        onClick = onStartTraining
                    )
                )
            ),
            EventHubEntry(
                id = "rename_cards",
                sideLabel = "Troca-Nick Grátis",
                highlightDot = hasClaimableCard,
                posterRes = R.drawable.img_entry_keyart,
                posterTitle = "CARTÃO\nTROCA-NICK",
                posterSubtitle = "EVENTO DE IDENTIDADE",
                details = "Complete as metas de combate para resgatar Cartões Troca-Nick gratuitos e alterar seu nome exclusivo no servidor.",
                period = "Resgate único por conta",
                rows = cardEvents.map { ev ->
                    val claimed = ev.id in profile.ownedSkinIds
                    val used = ev.usedMarker in profile.ownedSkinIds
                    val cur = if (ev.goalKills <= 0) 1 else elims.coerceAtMost(ev.goalKills)
                    val goal = if (ev.goalKills <= 0) 1 else ev.goalKills
                    val ready = !claimed && !used && cur >= goal
                    EventRewardRowData(
                        progressIcon = Icons.Filled.ConfirmationNumber,
                        progressText = "$cur/$goal",
                        progressReady = ready || claimed,
                        rewardIcon = Icons.Filled.ConfirmationNumber,
                        rewardLabel = "x1",
                        rarityColor = if (ready) EmeraldReady else goldAccent,
                        statusCaption = ev.title,
                        actionLabel = when {
                            used -> "USADO"
                            claimed -> "RESGATADO"
                            ready -> "RESGATAR"
                            else -> "JOGAR"
                        },
                        enabled = !claimed && !used,
                        onClick = { if (ready) onClaimCardEvent(ev) else onStartTraining() }
                    )
                }
            ),
            EventHubEntry(
                id = "ranked_sprint",
                sideLabel = "Corrida Ranqueada",
                highlightDot = true,
                posterRes = R.drawable.img_map_solaris,
                posterTitle = "RUMO AO\nGRÃO-MESTRE",
                posterSubtitle = "${RankedCatalog.totalDivisions} DIVISÕES • ${ranked.fullTitle.uppercase()}",
                details = "Suba de Bronze I até Grão-Mestre VIII acumulando eliminações e vitórias nas partidas da Ilha Solaris.",
                period = "Temporada 1 • Ranking ao vivo",
                rows = listOf(
                    EventRewardRowData(
                        progressIcon = Icons.Filled.EmojiEvents,
                        progressText = "${ranked.currentRp} RP",
                        progressReady = ranked.currentRp > 0,
                        rewardIcon = Icons.Filled.EmojiEvents,
                        rewardLabel = "RANK",
                        rarityColor = goldAccent,
                        statusCaption = ranked.fullTitle,
                        actionLabel = "VER RANK",
                        onClick = onOpenRanked
                    ),
                    EventRewardRowData(
                        progressIcon = Icons.Filled.Shield,
                        progressText = "${elims.coerceAtMost(10)}/10",
                        progressReady = elims >= 10,
                        rewardIcon = Icons.Filled.MonetizationOn,
                        rewardLabel = "ELO",
                        rarityColor = Color(0xFF9333EA),
                        statusCaption = "Eliminações da temporada",
                        actionLabel = "JOGAR",
                        onClick = onStartTraining
                    )
                )
            ),
            EventHubEntry(
                id = "arsenal_gloo",
                sideLabel = "Arsenal & Gelo",
                highlightDot = elims >= 10,
                posterRes = R.drawable.img_lobby_bg,
                posterTitle = "MURALHA\nDE GELO",
                posterSubtitle = "DESTAQUES DA LOJA 3D",
                details = "Acumule eliminações em combate e confira as skins 3D de mochila, armas e paredes de gelo disponíveis na Loja.",
                period = "Catálogo atualizado",
                rows = listOf(
                    EventRewardRowData(
                        progressIcon = Icons.Filled.Shield,
                        progressText = "${elims.coerceAtMost(10)}/10",
                        progressReady = elims >= 10,
                        rewardIcon = Icons.Filled.Shield,
                        rewardLabel = "3D",
                        rarityColor = CyberCyan,
                        statusCaption = "Paredes de gelo",
                        actionLabel = "VER LOJA",
                        onClick = onOpenShop
                    ),
                    EventRewardRowData(
                        progressIcon = Icons.Filled.Pets,
                        progressText = "${wins.coerceAtMost(3)}/3",
                        progressReady = wins >= 3,
                        rewardIcon = Icons.Filled.Pets,
                        rewardLabel = "PET",
                        rarityColor = goldAccent,
                        statusCaption = "Frango Tático",
                        actionLabel = "JOGAR",
                        onClick = onStartTraining
                    )
                )
            )
        )
    }

    val safeIdx = selectedEventIdx.coerceIn(0, eventEntries.lastIndex)
    val activeEntry = eventEntries[safeIdx]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEB0B1322))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("events_hub_screen")
    ) {
        // Subtle atmospheric backdrop image
        Image(
            painter = painterResource(id = R.drawable.img_lobby_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.22f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xD80A1933), Color(0xCC112340), Color(0xEA081120))
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // TOP BAR (Free Fire 3-tab Events header + slanted orange-red close X)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Color(0xF0171D26)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EventTopTab(
                    label = "EVENTOS",
                    selected = topTab == 0,
                    highlighted = false,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    topTab = 0
                }
                Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color(0x28FFFFFF)))
                EventTopTab(
                    label = "TEMPORADA 1",
                    selected = topTab == 1,
                    highlighted = true,
                    showDot = hasClaimableCard,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    topTab = 1
                    selectedEventIdx = 0
                }
                Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color(0x28FFFFFF)))
                EventTopTab(
                    label = "NOTÍCIAS",
                    selected = topTab == 2,
                    highlighted = false,
                    showMailIcon = true,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    topTab = 2
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF9A3412))
                        .clickable(onClick = onClose)
                        .testTag("close_extra_panel"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Fechar eventos", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(1.5.dp).background(goldAccent.copy(alpha = 0.72f)))

            if (topTab == 2) {
                // NOTÍCIAS tab content
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        EventNewsCard(
                            badge = "ATUALIZAÇÃO",
                            title = "Novo Sistema de Mira, Dano & Feed de Abates",
                            body = "Configure estilo (Padrão, Ponto, Círculo ou Dinâmica), cor, tamanho e transparência da mira nas Configurações. Agora os tiros mostram dano branco, crítico amarelo e headshot vermelho maior com som exclusivo e sequência de até Legendary!",
                            accent = CyberCyan
                        )
                    }
                    item {
                        EventNewsCard(
                            badge = "TEMPORADA 1",
                            title = "Ilha Solaris & Cartões Troca-Nick",
                            body = "Garanta seu Cartão Troca-Nick na aba Eventos para personalizar seu apelido único no servidor. Complete partidas diárias para acumular ouro, XP e subir até Grão-Mestre VIII.",
                            accent = goldAccent
                        )
                    }
                    item {
                        Button(
                            onClick = onOpenModeSelect,
                            colors = ButtonDefaults.buttonColors(containerColor = goldAccent, contentColor = Color(0xFF10141A)),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("ESCOLHER MODO DE JOGO", fontWeight = FontWeight.Black)
                        }
                    }
                }
            } else {
                // 3-ZONE EVENTS HUB (Left Rail | Center Hero Poster | Right Action Rows)
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    // ZONE 1: Left sidebar list
                    Column(
                        modifier = Modifier
                            .width(148.dp)
                            .fillMaxHeight()
                            .background(railBg)
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        eventEntries.forEachIndexed { idx, entry ->
                            val isSelected = idx == safeIdx
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .background(
                                        if (isSelected) {
                                            Brush.horizontalGradient(listOf(goldAccent, Color(0xFFF6C84C)))
                                        } else {
                                            Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                        }
                                    )
                                    .clickable { selectedEventIdx = idx }
                                    .padding(horizontal = 10.dp)
                                    .testTag("event_tab_${entry.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = entry.sideLabel,
                                    color = if (isSelected) Color(0xFF111827) else Color(0xFFF1F5F9),
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                    maxLines = 2,
                                    lineHeight = 13.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                if (entry.highlightDot) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(
                                                if (isSelected) Color(0xFFB45309) else orangeDot,
                                                shape = androidx.compose.ui.graphics.RectangleShape
                                            )
                                            .let { m -> m }
                                    )
                                }
                            }
                        }
                    }

                    // ZONE 2: Center Hero Event Poster
                    Box(
                        modifier = Modifier
                            .weight(0.98f)
                            .fillMaxHeight()
                            .padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF0E1726))
                    ) {
                        Image(
                            painter = painterResource(id = activeEntry.posterRes),
                            contentDescription = activeEntry.posterTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color(0x280A1220),
                                        0.48f to Color(0x880A1220),
                                        1.0f to Color(0xF0080C14)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = activeEntry.posterSubtitle,
                                color = goldAccent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = activeEntry.posterTitle,
                                color = Color.White,
                                fontSize = 24.sp,
                                lineHeight = 23.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "| Detalhes do Evento",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = activeEntry.details,
                                color = Color(0xFFCBD5E1),
                                fontSize = 9.5.sp,
                                lineHeight = 12.5.sp,
                                maxLines = 3
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "| Período",
                                color = goldAccent,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = activeEntry.period,
                                color = Color(0xFFE2E8F0),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // ZONE 3: Right structured reward/action rows
                    LazyColumn(
                        modifier = Modifier
                            .weight(1.22f)
                            .fillMaxHeight()
                            .padding(start = 6.dp, top = 10.dp, bottom = 10.dp, end = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(activeEntry.rows.size) { rIdx ->
                            val row = activeEntry.rows[rIdx]
                            EventExchangeRow(row = row, bg = barBg)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EventTopTab(
    label: String,
    selected: Boolean,
    highlighted: Boolean,
    showDot: Boolean = false,
    showMailIcon: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgBrush = when {
        highlighted && selected -> Brush.horizontalGradient(listOf(Color(0xFFD99A1E), Color(0xFFF6C84C), Color(0xFFD99A1E)))
        selected -> Brush.horizontalGradient(listOf(Color(0xFF283447), Color(0xFF1E293B)))
        else -> Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
    }
    Box(
        modifier = modifier
            .background(bgBrush)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showMailIcon) {
                Icon(
                    Icons.Filled.Mail,
                    contentDescription = null,
                    tint = if (selected) Color.White else Color(0xFFCBD5E1),
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                color = if (highlighted && selected) Color(0xFF1A1203) else Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.6.sp
            )
            if (showDot) {
                Box(modifier = Modifier.size(7.dp).background(Color(0xFFDC2626), RoundedCornerShape(1.dp)))
            }
        }
    }
}

@Composable
private fun EventExchangeRow(row: EventRewardRowData, bg: Color) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = bg,
        border = BorderStroke(1.dp, if (row.progressReady && row.enabled) Color(0x66FACC15) else Color(0x26FFFFFF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Progress tile
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color(0xFF0E141D), RoundedCornerShape(3.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(row.progressIcon, contentDescription = null, tint = if (row.progressReady) EmeraldReady else SunsetGold, modifier = Modifier.size(22.dp))
                }
                Text(
                    text = row.progressText,
                    color = if (row.progressReady) EmeraldReady else Color(0xFFE2E8F0),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Text(
                text = "»",
                color = Color(0xFFDCE7F3),
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // Reward thumbnail tile with rarity badge dot
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color(0xFF0E141D), RoundedCornerShape(3.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(9.dp)
                            .background(row.rarityColor)
                    )
                    Icon(
                        row.rewardIcon,
                        contentDescription = null,
                        tint = row.rarityColor,
                        modifier = Modifier.align(Alignment.Center).size(22.dp)
                    )
                    Text(
                        text = row.rewardLabel,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(2.dp)
                    )
                }
                Text(
                    text = row.statusCaption,
                    color = Color(0xFFCBD5E1),
                    fontSize = 8.5.sp,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.width(68.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }

            // Action Button (crisp slanted white / gold / disabled look matching reference)
            val btnContainer = when {
                !row.enabled -> Color(0x3310B981)
                row.actionLabel == "RESGATAR" -> Color(0xFFFACC15)
                else -> Color(0xFFF8FAFC)
            }
            val btnContent = when {
                !row.enabled -> EmeraldReady
                else -> Color(0xFF0F172A)
            }
            Button(
                onClick = row.onClick,
                enabled = row.enabled,
                shape = RoundedCornerShape(3.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = btnContainer,
                    contentColor = btnContent,
                    disabledContainerColor = Color(0x2E10B981),
                    disabledContentColor = EmeraldReady
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier
                    .height(48.dp)
                    .width(104.dp)
                    .testTag("event_action_${row.statusCaption.lowercase().replace(" ", "_")}")
            ) {
                Text(
                    text = row.actionLabel,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun EventNewsCard(badge: String, title: String, body: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xE6182230),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Surface(color = accent.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp)) {
                Text(
                    badge,
                    color = accent,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Black)
            Text(body, color = Color(0xFFCBD5E1), fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
fun MissionsPanel(
    profile: UserProfile,
    countdownText: String,
    canClaimDaily: Boolean,
    onClaimDaily: () -> Unit,
    onStartTraining: () -> Unit,
    onClose: () -> Unit
) {
    val matches = profile.matchesPlayed.toInt()
    val elims = profile.eliminations.toInt()
    val wins = profile.wins.toInt()

    AccentDrawerFrame("MISSÕES DIÁRIAS", "Recompensas e progresso real", onClose, bgResId = R.drawable.img_daily_crate) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xCC0D234A),
                    border = BorderStroke(1.dp, ElectricBlue)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_daily_crate),
                                contentDescription = "Caixa do desafio diário",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "DESAFIO DIÁRIO",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = TextPrimary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Schedule, null, tint = SunsetGold, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Renova em $countdownText", style = MaterialTheme.typography.labelSmall, color = SunsetGold)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = onClaimDaily,
                            enabled = canClaimDaily,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HudStartYellow,
                                contentColor = ObsidianDeep,
                                disabledContainerColor = EmeraldReady.copy(alpha = 0.25f),
                                disabledContentColor = TextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("claim_daily_reward_button")
                        ) {
                            if (canClaimDaily) {
                                Icon(Icons.Filled.MonetizationOn, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "RESGATAR +300 OURO",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                )
                            } else {
                                Icon(Icons.Filled.CheckCircle, null, tint = EmeraldReady, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("RESGATADO HOJE", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
            item {
                MissionProgressRow("Jogue 3 partidas", matches, 3, "Progresso da Temporada")
            }
            item {
                MissionProgressRow("Consiga 5 eliminações", elims, 5, "Progresso Ranqueado")
            }
            item {
                MissionProgressRow("Conquiste 1 vitória", wins, 1, "Emblema Solaris")
            }
            item {
                Button(
                    onClick = onStartTraining,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricBlue,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(
                        "JOGAR NA ILHA SOLARIS",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                    )
                }
            }
        }
    }
}

@Composable
private fun MissionProgressRow(title: String, current: Int, goal: Int, reward: String) {
    val done = current >= goal
    val progress = (current.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SlateElevated,
        border = BorderStroke(1.dp, if (done) EmeraldReady else BorderSubtle)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                if (done) {
                    Icon(Icons.Filled.CheckCircle, "Concluída", tint = EmeraldReady, modifier = Modifier.size(20.dp))
                } else {
                    Text("${current.coerceAtMost(goal)}/$goal", style = MaterialTheme.typography.labelLarge, color = SunsetGold)
                }
            }
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress },
                color = if (done) EmeraldReady else ElectricBlue,
                trackColor = Color(0x33FFFFFF),
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
            )
            Spacer(Modifier.height(4.dp))
            Text(reward, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}

@Composable
fun MailPanel(
    isGuest: Boolean = false,
    onLinkGoogle: () -> Unit = {},
    onClose: () -> Unit
) {
    AccentDrawerFrame("CORREIO", "Avisos oficiais do jogo", onClose) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isGuest) {
                item {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xCC2B1D06),
                        border = BorderStroke(1.dp, SunsetGold)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.CloudUpload, null, tint = SunsetGold, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Proteja sua conta", style = MaterialTheme.typography.titleMedium, color = SunsetGold)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Você está jogando como convidado. Entre com Google para não perder skins, moedas e progresso.",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = onLinkGoogle,
                                colors = ButtonDefaults.buttonColors(containerColor = HudStartYellow, contentColor = ObsidianDeep),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("ENTRAR COM GOOGLE", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black))
                            }
                        }
                    }
                }
            }
            item {
                MailItemCard(
                    title = "Bem-vindo à Temporada 1",
                    body = "Explore a Ilha Solaris, personalize seu arsenal 3D e suba de nível jogando todos os dias."
                )
            }
            item {
                MailItemCard(
                    title = "Recompensa Diária Liberada",
                    body = "Abra o menu Missões para resgatar +300 ouro e +250 XP diariamente."
                )
            }
        }
    }
}

@Composable
private fun MailItemCard(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SlateElevated,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(Icons.Filled.Mail, null, tint = SunsetGold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(2.dp))
                Text(body, style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = TextSecondary)
            }
        }
    }
}
