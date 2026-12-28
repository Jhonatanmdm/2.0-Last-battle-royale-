package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.remember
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
    val matches = profile.matchesPlayed.toInt()
    val elims = profile.eliminations.toInt()
    val wins = profile.wins.toInt()
    val ranked = remember(profile.matchesPlayed, profile.wins, profile.eliminations) {
        RankedCatalog.statusFor(profile)
    }

    val panelCard = Color(0xE6181E27)
    val accentGold = Color(0xFFD9A938)
    val accentSteel = Color(0xFF9FB2C6)

    AccentDrawerFrame(
        title = "EVENTOS",
        subtitle = "Temporada 1 • Last Stand Battle Royale",
        onClose = onClose,
        widthDp = 390,
        bgResId = R.drawable.img_event_summer
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                // 1. Featured Event: Operação Ilha Solaris
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = panelCard,
                    border = BorderStroke(1.3.dp, accentGold.copy(alpha = 0.85f))
                ) {
                    Column {
                        Box(modifier = Modifier.fillMaxWidth().height(104.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_event_summer),
                                contentDescription = "Operação Ilha Solaris",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0x5512161C), Color(0xE612161C))
                                        )
                                    )
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = accentGold,
                                modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                            ) {
                                Text(
                                    "ATIVO",
                                    color = Color(0xFF10141A),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "OPERAÇÃO ILHA SOLARIS",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        fontStyle = FontStyle.Italic
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "TEMPORADA 1 • ${matches}/5 PARTIDAS",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accentGold
                                )
                            }
                        }
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Salte desarmado na Ilha Solaris, colete armas no chão e conquiste ouro e XP a cada partida.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (matches.toFloat() / 5f).coerceIn(0f, 1f) },
                                color = accentGold,
                                trackColor = Color(0x2EFFFFFF),
                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp))
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = onOpenModeSelect,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentGold,
                                    contentColor = Color(0xFF10141A)
                                ),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("event_open_modes_btn")
                            ) {
                                Text(
                                    "ESCOLHER MODO",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                )
                            }
                        }
                    }
                }
            }

            NicknameValidator.CARD_EVENTS.forEach { cardEvent ->
                item(key = cardEvent.id) {
                    val claimed = cardEvent.id in profile.ownedSkinIds
                    val used = cardEvent.usedMarker in profile.ownedSkinIds
                    val progressCurrent = if (cardEvent.goalKills <= 0) 1 else elims.coerceAtMost(cardEvent.goalKills)
                    val progressGoal = if (cardEvent.goalKills <= 0) 1 else cardEvent.goalKills
                    val readyToClaim = !claimed && progressCurrent >= progressGoal
                    val label = when {
                        used -> "USADO"
                        claimed -> "RESGATADO"
                        readyToClaim -> "RESGATAR"
                        else -> "JOGAR"
                    }
                    EventActionCard(
                        icon = Icons.Filled.ConfirmationNumber,
                        badge = cardEvent.badge,
                        title = cardEvent.title,
                        description = cardEvent.description,
                        progressText = when {
                            used -> "Cartão já resgatado e utilizado"
                            claimed -> "1x Cartão Troca Nick no seu perfil!"
                            cardEvent.goalKills <= 0 -> "Disponível para resgate imediato"
                            else -> "$progressCurrent/$progressGoal eliminações"
                        },
                        progress = progressCurrent.toFloat() / progressGoal.toFloat(),
                        actionLabel = label,
                        accent = if (readyToClaim) EmeraldReady else accentGold,
                        enabled = !claimed && !used,
                        onClick = {
                            if (readyToClaim) onClaimCardEvent(cardEvent) else onStartTraining()
                        }
                    )
                }
            }

            item {
                // 2. Ranked 28-Tier Sprint
                EventActionCard(
                    icon = Icons.Filled.EmojiEvents,
                    badge = "RANQUEADA • ${RankedCatalog.totalDivisions} NÍVEIS",
                    title = "Corrida ao Grão-Mestre VIII",
                    description = "Patente atual: ${ranked.fullTitle} (${ranked.currentRp} RP). Suba de Bronze I até Grão-Mestre VIII.",
                    progressText = "${ranked.fullTitle} • ${ranked.currentRp} RP",
                    progress = ranked.progressFraction,
                    actionLabel = "VER RANK",
                    accent = accentGold,
                    onClick = onOpenRanked
                )
            }

            item {
                // 3. Classic Opala Coupé Hunt
                EventActionCard(
                    icon = Icons.Filled.DirectionsCar,
                    badge = "VEÍCULOS NO MAPA",
                    title = "Rota do Opala Coupé",
                    description = "6 Opalas estacionados pelas cidades e cruzamentos da Ilha Solaris. Use o minimapa para encontrar.",
                    progressText = "6 veículos ativos no mapa",
                    progress = 1f,
                    actionLabel = "CAÇAR",
                    accent = accentSteel,
                    onClick = onStartTraining
                )
            }

            item {
                // 4. Tactical Gloo & Arsenal Combat Challenge
                EventActionCard(
                    icon = Icons.Filled.Shield,
                    badge = "COMBATE TÁTICO",
                    title = "Muralha de Gelo & Arsenal",
                    description = "Acumule 10 eliminações na Ilha Solaris e confira as paredes de gelo 3D disponíveis na Loja.",
                    progressText = "${elims.coerceAtMost(10)}/10 eliminações",
                    progress = (elims.toFloat() / 10f).coerceIn(0f, 1f),
                    actionLabel = "VER LOJA",
                    accent = accentSteel,
                    onClick = onOpenShop
                )
            }

            item {
                // 5. Tactical Chicken Victory Event
                EventActionCard(
                    icon = Icons.Filled.Pets,
                    badge = "VITÓRIAS SOLARIS",
                    title = "Esquadrão Frango Tático",
                    description = "Conquiste 3 vitórias em qualquer modo da Ilha Solaris com o seu companheiro Frango Tático.",
                    progressText = "${wins.coerceAtMost(3)}/3 vitórias",
                    progress = (wins.toFloat() / 3f).coerceIn(0f, 1f),
                    actionLabel = "JOGAR",
                    accent = accentGold,
                    onClick = onStartTraining
                )
            }
        }
    }
}

@Composable
private fun EventActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badge: String,
    title: String,
    description: String,
    progressText: String,
    progress: Float,
    actionLabel: String,
    accent: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xE6181E27),
        border = BorderStroke(1.dp, if (enabled) Color(0x2EFFFFFF) else EmeraldReady.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = accent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.width(9.dp))
                    Column {
                        Text(
                            text = badge,
                            color = accent,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onClick,
                    enabled = enabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (accent == Color(0xFFD9A938) || accent == EmeraldReady) accent else Color(0xFF2B3543),
                        contentColor = if (accent == Color(0xFFD9A938) || accent == EmeraldReady) Color(0xFF10141A) else Color.White,
                        disabledContainerColor = EmeraldReady.copy(alpha = 0.22f),
                        disabledContentColor = EmeraldReady
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(actionLabel, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = accent,
                trackColor = Color(0x28FFFFFF),
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = progressText,
                fontSize = 10.sp,
                color = Color(0xFFCBD5E1),
                fontWeight = FontWeight.SemiBold
            )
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
