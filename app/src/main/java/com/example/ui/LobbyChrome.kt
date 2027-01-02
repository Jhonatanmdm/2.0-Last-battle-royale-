package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ElitePassCatalog
import com.example.data.GameModeOption
import com.example.data.RankedCatalog
import com.example.data.UserProfile
import com.example.data.VaultCatalog
import com.example.data.VaultLoadout
import com.example.ui.theme.BarlowCondensedFont
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.RajdhaniFont
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

@Composable
fun rememberUtcDailyCountdown(): String {
    var remainingSec by remember { mutableLongStateOf(secondsUntilUtcMidnight()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            remainingSec = secondsUntilUtcMidnight()
        }
    }
    val h = remainingSec / 3600
    val m = (remainingSec % 3600) / 60
    val s = remainingSec % 60
    return "%02d:%02d:%02d".format(h, m, s)
}

private fun secondsUntilUtcMidnight(): Long {
    val now = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    val elapsed = now.get(Calendar.HOUR_OF_DAY) * 3600L +
        now.get(Calendar.MINUTE) * 60L +
        now.get(Calendar.SECOND)
    return (86400L - elapsed).coerceAtLeast(0L)
}

@Composable
fun LobbyChromeOverlay(
    profile: UserProfile,
    currentScreen: AppScreen,
    selectedMode: GameModeOption,
    isRankedMode: Boolean = false,
    openRoomsCount: Int,
    onlinePlayersCount: Int,
    muted: Boolean,
    isGuest: Boolean = false,
    equippedEmotes: List<String> = VaultLoadout.DEFAULT_EQUIPPED_EMOTES,
    onPlayEmote: (String) -> Unit = {},
    onLinkGoogle: () -> Unit = {},
    onEditNickname: () -> Unit = {},
    onNavigate: (AppScreen) -> Unit,
    onToggleMute: () -> Unit,
    onSignOut: () -> Unit,
    onStartPlay: () -> Unit
) {
    val rm = LocalResponsiveMetrics.current
    val dailyCountdown = rememberUtcDailyCountdown()
    var showEmoteBar by remember { mutableStateOf(false) }

    val rankedStatus = remember(profile.matchesPlayed, profile.wins, profile.eliminations) {
        RankedCatalog.statusFor(profile)
    }
    val rankedColor = remember(rankedStatus.tier.accentHex) {
        parseHexColor(rankedStatus.tier.accentHex, SunsetGold)
    }
    val passBadges = remember(profile.matchesPlayed, profile.wins, profile.eliminations, profile.level) {
        ElitePassCatalog.badgesFor(profile)
    }
    val passMax = ElitePassCatalog.tiers.last().requiredBadges
    val passFrac = (passBadges.toFloat() / passMax.toFloat()).coerceIn(0f, 1f)
    val eliteUnlocked = remember(profile.ownedSkinIds) {
        ElitePassCatalog.isEliteUnlocked(profile)
    }
    val leftPromoHeight = rm.lobbyPromoHeight
    val leftMiniCardHeight = ((leftPromoHeight - 3.dp) / 2f).coerceAtLeast(24.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    0f to Color(0x88040812),
                    0.24f to Color(0x16040812),
                    0.50f to Color.Transparent,
                    0.76f to Color(0x16040812),
                    1f to Color(0x8A040812)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = if (rm.isCompactWidth) 8.dp else 12.dp, vertical = 4.dp)
    ) {
        // 1. TOP BAR: Chamfered Profile & Currency Bars (left) | LAST STAND Utility Bracket (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (rm.isCompactWidth) 4.dp else 6.dp)
            ) {
                // Player Profile Tactical Plate
                Box(
                    modifier = Modifier
                        .height(42.dp)
                        .clip(TacticalChamferSm)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = TacticalGoldBright),
                            onClick = { onNavigate(AppScreen.PROFILE) }
                        )
                        .testTag("profile_header_card")
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawChamferPlate(
                            cutPx = 8f,
                            topColor = TacticalCarbonTop,
                            bottomColor = TacticalCarbonBottom,
                            borderColor = TacticalGoldMid.copy(alpha = 0.72f),
                            strokePx = 1.8f,
                            cornerAccent = TacticalGoldBright
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(start = 5.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(31.dp)
                                .clip(TacticalChamferSm)
                                .background(Color(0xFF052A77))
                                .border(1.2.dp, TacticalGoldMid, TacticalChamferSm),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_lbr_logo),
                                contentDescription = "Perfil do jogador",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Column(modifier = Modifier.width(rm.lobbyProfileNameWidth)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = profile.displayName,
                                    color = Color(0xFFF8FAFC),
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.3.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = "Trocar nick",
                                    tint = TacticalGoldBright,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { onEditNickname() }
                                        .testTag("lobby_edit_nickname_icon")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "NV.${profile.level}",
                                    color = TacticalGoldBright,
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${(profile.xp % 1000L)}/1000",
                                    color = Color(0xFF94A3B8),
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 7.2.sp
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            TacticalSegmentedProgressBar(
                                progress = ((profile.xp % 1000L) / 1000f).coerceIn(0.10f, 1f),
                                fillColor = TacticalGoldBright,
                                trackColor = Color(0x4064748B),
                                segments = 10,
                                heightDp = 3.dp
                            )
                        }
                    }
                }

                // Gold Currency Bar with fused [+] block
                TacticalCurrencyBar(
                    amount = profile.coins.toString(),
                    icon = Icons.Filled.MonetizationOn,
                    iconTint = TacticalGoldBright,
                    iconDesc = "Ouro",
                    addDesc = "Comprar moedas",
                    tag = "top_add_coins_button",
                    isCompact = rm.isCompactWidth,
                    onClick = { onNavigate(AppScreen.SHOP) }
                )

                // Diamond Currency Bar with fused [+] block
                TacticalCurrencyBar(
                    amount = profile.gems.toString(),
                    icon = Icons.Filled.Diamond,
                    iconTint = CyberCyan,
                    iconDesc = "Diamantes",
                    addDesc = "Abrir loja",
                    tag = "top_add_currency_button",
                    isCompact = rm.isCompactWidth,
                    onClick = { onNavigate(AppScreen.SHOP) }
                )

                // Account / Cloud plate
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(32.dp)
                        .clip(TacticalChamferSm)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = TacticalGoldBright),
                            onClick = { if (isGuest) onLinkGoogle() else onSignOut() }
                        )
                        .testTag(if (isGuest) "link_google_top_button" else "signout_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawChamferPlate(
                            cutPx = 7f,
                            topColor = TacticalCarbonTop,
                            bottomColor = TacticalCarbonBottom,
                            borderColor = if (isGuest) TacticalGoldMid.copy(alpha = 0.8f) else TacticalSteelBorder,
                            strokePx = 1.5f
                        )
                    }
                    Icon(
                        if (isGuest) Icons.Filled.CloudUpload else Icons.AutoMirrored.Filled.Logout,
                        if (isGuest) "Entrar com Google" else "Sair da conta",
                        tint = if (isGuest) TacticalGoldBright else TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Right: Bold condensed LAST STAND wordmark + sharp utility icon row
            Box(
                modifier = Modifier
                    .height(42.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                // Visual chamfered backing sits tight while IconButtons keep full 48.dp hit areas
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(vertical = 3.dp)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height
                        val slant = h * 0.28f
                        val path = Path().apply {
                            moveTo(slant, 0f)
                            lineTo(w, 0f)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(path, Brush.verticalGradient(listOf(TacticalCarbonTop, TacticalCarbonBottom)))
                        drawLine(Color(0x36FFFFFF), Offset(slant, 1.2f), Offset(w, 1.2f), strokeWidth = 1.4f)
                        drawLine(TacticalGoldMid.copy(alpha = 0.65f), Offset(0f, h - 1.2f), Offset(w, h - 1.2f), strokeWidth = 1.8f)
                        drawLine(TacticalSteelBorder, Offset(slant, 0f), Offset(0f, h), strokeWidth = 1.8f)
                    }
                }
                Row(
                    modifier = Modifier.padding(start = if (rm.isCompactWidth) 10.dp else 14.dp, end = 0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!rm.isCompactWidth) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "LAST ",
                                color = Color(0xFFF8FAFC),
                                fontFamily = BarlowCondensedFont,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                "STAND",
                                color = TacticalGoldBright,
                                fontFamily = BarlowCondensedFont,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                letterSpacing = 0.8.sp
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(16.dp)
                                .background(TacticalSteelBorder)
                        )
                    }
                    IconButton(onClick = { onNavigate(AppScreen.FRIENDS) }, modifier = Modifier.testTag("top_friends_button")) {
                        Icon(Icons.Filled.Group, "Amigos", tint = Color(0xFFF1F5F9), modifier = Modifier.size(16.dp))
                    }
                    Box(contentAlignment = Alignment.Center) {
                        IconButton(onClick = { onNavigate(AppScreen.MAIL) }, modifier = Modifier.testTag("top_mail_button")) {
                            Icon(Icons.Filled.Mail, "Correio", tint = Color(0xFFF1F5F9), modifier = Modifier.size(16.dp))
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 12.dp, end = 12.dp)
                                .size(6.dp)
                                .background(CrimsonAlert)
                        )
                    }
                    IconButton(onClick = { onNavigate(AppScreen.SETTINGS) }, modifier = Modifier.testTag("settings_button")) {
                        Icon(
                            Icons.Filled.Settings,
                            "Configurações",
                            tint = if (currentScreen == AppScreen.SETTINGS) TacticalGoldBright else Color(0xFFF1F5F9),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = onToggleMute, modifier = Modifier.testTag("mute_button")) {
                        Icon(
                            if (muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            if (muted) "Ativar som" else "Silenciar",
                            tint = if (muted) MoltenOrange else TacticalCyanAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = { onNavigate(AppScreen.RANKED) }, modifier = Modifier.testTag("top_stats_button")) {
                        Icon(Icons.Filled.Wifi, "Conexão e Rank", tint = Color(0xFF4ADE80), modifier = Modifier.size(15.dp))
                    }
                }
            }
        }

        // 2. LEFT COLUMN: Chamfered Promo Cluster + Forged Tactical Menu Blade Stack
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = rm.lobbyTopBarClearance, bottom = rm.lobbyBottomClearance)
                .width(rm.lobbyLeftWidth)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(if (rm.isCompactHeight) 3.dp else 4.dp)
        ) {
            // Promo Cluster: RECOMPENSAS crate + PASSE / EVENTO tiles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(leftPromoHeight),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.06f)
                        .fillMaxHeight()
                        .clip(TacticalChamferMd)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = TacticalCyanAccent),
                            onClick = { onNavigate(AppScreen.MISSIONS) }
                        )
                        .testTag("daily_challenge_card")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_daily_crate),
                        contentDescription = "Recompensas grátis",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color(0x38050A14), Color(0xEB050A14))))
                    )
                    // Sharp top cyan accent strip + chamfer frame
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .background(TacticalCyanAccent)
                    )
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = 10f
                        val p = Path().apply {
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
                        drawPath(p, color = TacticalSteelBorder, style = Stroke(width = 2f))
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "RECOMPENSAS",
                            color = TacticalGoldBright,
                            fontFamily = BarlowCondensedFont,
                            fontSize = if (rm.isCompactHeight) 10.5.sp else 11.5.sp,
                            lineHeight = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 0.5.sp,
                            maxLines = 1
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(Icons.Filled.Schedule, null, tint = Color(0xFFE2E8F0), modifier = Modifier.size(9.dp))
                            Text(
                                dailyCountdown,
                                color = Color(0xFFF8FAFC),
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 7.8.sp,
                                lineHeight = 9.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Right stacked tiles: PASSE ELITE + EVENTO
                Column(
                    modifier = Modifier
                        .weight(0.94f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(leftMiniCardHeight)
                            .clip(TacticalChamferSm)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = TacticalGoldBright),
                                onClick = { onNavigate(AppScreen.ELITE_PASS) }
                            )
                            .testTag("lobby_elite_pass_banner")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_wskin_royal_gold),
                            contentDescription = "Passe de Elite",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xC8090F1D))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(TacticalGoldBright)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 5.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                if (eliteUnlocked) "ELITE ATIVO" else "PASSE ELITE",
                                color = TacticalGoldBright,
                                fontFamily = BarlowCondensedFont,
                                fontSize = 9.5.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                letterSpacing = 0.4.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            TacticalSegmentedProgressBar(
                                progress = passFrac,
                                fillColor = TacticalGoldBright,
                                trackColor = Color(0x44FFFFFF),
                                segments = 6,
                                heightDp = 2.5.dp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(TacticalChamferSm)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = TacticalCyanAccent),
                                onClick = { onNavigate(AppScreen.EVENTS) }
                            )
                            .testTag("right_event_card")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_event_summer),
                            contentDescription = "Evento Ilha Solaris",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.horizontalGradient(listOf(Color(0xE8070D19), Color(0x44070D19))))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .fillMaxHeight()
                                .width(2.5.dp)
                                .background(TacticalCyanAccent)
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 7.dp, end = 4.dp)
                        ) {
                            Text(
                                "EVENTO",
                                color = TacticalCyanAccent,
                                fontFamily = RajdhaniFont,
                                fontSize = 7.sp,
                                lineHeight = 7.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                "ILHA SOLARIS",
                                color = Color(0xFFF8FAFC),
                                fontFamily = BarlowCondensedFont,
                                fontSize = 9.5.sp,
                                lineHeight = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                letterSpacing = 0.4.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Forged Tactical Menu Stack (solid gold LOJA + smoked gunmetal blades)
            val stackWidthFraction = 0.80f
            TacticalMenuBladeButton(
                label = "LOJA",
                icon = Icons.Filled.ShoppingCart,
                selected = currentScreen == AppScreen.SHOP,
                primaryGoldFill = true,
                modifier = Modifier.fillMaxWidth(stackWidthFraction),
                tag = "nav_shop"
            ) {
                onNavigate(if (currentScreen == AppScreen.SHOP) AppScreen.LOBBY else AppScreen.SHOP)
            }
            TacticalMenuBladeButton(
                label = "PASSE DE ELITE",
                icon = Icons.Filled.WorkspacePremium,
                selected = currentScreen == AppScreen.ELITE_PASS,
                goldTrim = true,
                modifier = Modifier.fillMaxWidth(stackWidthFraction),
                tag = "dock_elite_pass"
            ) {
                onNavigate(if (currentScreen == AppScreen.ELITE_PASS) AppScreen.LOBBY else AppScreen.ELITE_PASS)
            }
            TacticalMenuBladeButton(
                label = "PERSONAGEM",
                icon = Icons.Filled.Face,
                selected = currentScreen == AppScreen.CHARACTERS,
                modifier = Modifier.fillMaxWidth(stackWidthFraction),
                tag = "dock_characters"
            ) {
                onNavigate(if (currentScreen == AppScreen.CHARACTERS) AppScreen.LOBBY else AppScreen.CHARACTERS)
            }
            TacticalMenuBladeButton(
                label = "COFRE",
                icon = Icons.Filled.Inventory2,
                selected = currentScreen == AppScreen.INVENTORY,
                modifier = Modifier.fillMaxWidth(stackWidthFraction),
                tag = "dock_vault"
            ) {
                onNavigate(if (currentScreen == AppScreen.INVENTORY) AppScreen.LOBBY else AppScreen.INVENTORY)
            }
            TacticalMenuBladeButton(
                label = "ARMAS",
                icon = Icons.Filled.SportsEsports,
                selected = currentScreen == AppScreen.ARSENAL,
                modifier = Modifier.fillMaxWidth(stackWidthFraction),
                tag = "dock_weapons"
            ) {
                onNavigate(if (currentScreen == AppScreen.ARSENAL) AppScreen.LOBBY else AppScreen.ARSENAL)
            }
            TacticalMenuBladeButton(
                label = "EMOTES",
                icon = Icons.Filled.SentimentSatisfiedAlt,
                selected = showEmoteBar,
                modifier = Modifier.fillMaxWidth(stackWidthFraction),
                tag = "lobby_emotes_button"
            ) {
                showEmoteBar = !showEmoteBar
            }
        }

        // 3. RIGHT EDGE: Slanted BATTLE ROYALE Banner | CONVIDAR | Icon Rail | Rank Shield + DECOLAR »
        if (currentScreen == AppScreen.LOBBY) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = rm.lobbyTopBarClearance, bottom = rm.lobbyRightBottomClearance)
                    .width(rm.lobbyRightWidth),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(if (rm.isCompactHeight) 4.dp else 5.dp)
            ) {
                // Iconic angled steel-white BATTLE ROYALE mode banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (rm.isCompactHeight) 41.dp else 47.dp)
                        .clip(SlantedBannerRightShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = ObsidianDeep),
                            onClick = { onNavigate(AppScreen.MODE_SELECT) }
                        )
                        .testTag("mode_selector_button")
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height
                        val cut = h * 0.34f
                        val p = Path().apply {
                            moveTo(cut, 0f)
                            lineTo(w, 0f)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(p, Brush.verticalGradient(listOf(TacticalPaperTop, TacticalPaperBottom)))
                        // Gold diagonal wedge accent on lower-left corner
                        drawLine(TacticalGoldMid, Offset(cut, 0f), Offset(0f, h), strokeWidth = 4.5f)
                        // Sharp dark-amber grounded bottom lip
                        drawLine(TacticalGoldMid, Offset(0f, h - 2f), Offset(w, h - 2f), strokeWidth = 4f)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 18.dp, end = 8.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val modeTitle = when {
                                selectedMode.trainingOnly -> "BR COM BOTS"
                                selectedMode == GameModeOption.ARENA -> "ARENA RÁPIDA"
                                isRankedMode -> "BR RANQUEADA"
                                else -> "BATTLE ROYALE"
                            }
                            val modeSub = when {
                                selectedMode.trainingOnly -> "SOLO • ${selectedMode.mapName.uppercase()}"
                                selectedMode == GameModeOption.ARENA -> "ONLINE • ${selectedMode.mapName.uppercase()}"
                                else -> "${selectedMode.id} • ${selectedMode.mapName.uppercase()}"
                            }
                            Text(
                                text = modeTitle,
                                color = TacticalGoldInk,
                                fontFamily = BarlowCondensedFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                fontSize = if (rm.isCompactHeight) 14.sp else 15.5.sp,
                                lineHeight = 15.sp,
                                letterSpacing = 0.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = modeSub,
                                color = Color(0xFF334155),
                                fontFamily = RajdhaniFont,
                                fontSize = 8.5.sp,
                                lineHeight = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                maxLines = 1
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.img_map_solaris),
                            contentDescription = "Mapa Ilha Solaris",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(if (rm.isCompactHeight) 28.dp else 32.dp)
                                .clip(TacticalChamferSm)
                                .border(1.3.dp, TacticalGoldInk.copy(alpha = 0.45f), TacticalChamferSm)
                        )
                    }
                }

                // Slim angled dark-carbon CONVIDAR strip
                Box(
                    modifier = Modifier
                        .width(114.dp)
                        .height(26.dp)
                        .clip(SlantedBannerRightShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = TacticalGoldBright),
                            onClick = { onNavigate(AppScreen.FRIENDS) }
                        )
                        .testTag("nav_friends")
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height
                        val cut = h * 0.34f
                        val p = Path().apply {
                            moveTo(cut, 0f)
                            lineTo(w, 0f)
                            lineTo(w, h)
                            lineTo(0f, h)
                            close()
                        }
                        drawPath(p, Brush.verticalGradient(listOf(TacticalCarbonTop, TacticalCarbonBottom)))
                        drawLine(TacticalSteelBorder, Offset(cut, 0f), Offset(0f, h), strokeWidth = 2f)
                        drawLine(TacticalSteelBorder, Offset(0f, h - 1.2f), Offset(w, h - 1.2f), strokeWidth = 1.6f)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 12.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Filled.PersonAdd, null, tint = TacticalGoldBright, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "CONVIDAR",
                            color = Color(0xFFF8FAFC),
                            fontFamily = BarlowCondensedFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 0.6.sp,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }

                // Compact live status / guest save chip
                Box(
                    modifier = Modifier
                        .clip(TacticalChamferSm)
                        .then(
                            if (isGuest) Modifier.clickable(onClick = onLinkGoogle).testTag("guest_save_chip")
                            else Modifier
                        )
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawChamferPlate(
                            cutPx = 6f,
                            topColor = if (isGuest) Color(0xEB2A1C05) else TacticalCarbonTop,
                            bottomColor = if (isGuest) Color(0xF0170F02) else TacticalCarbonBottom,
                            borderColor = if (isGuest) TacticalGoldMid else TacticalSteelBorder,
                            strokePx = 1.4f
                        )
                    }
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isGuest) Icons.Filled.CloudUpload else Icons.Filled.Wifi,
                            null,
                            tint = if (isGuest) TacticalGoldBright else Color(0xFF4ADE80),
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isGuest) "CONVIDADO • SALVAR" else "$openRoomsCount salas • $onlinePlayersCount online",
                            color = if (isGuest) TacticalGoldBright else Color(0xFFE2E8F0),
                            fontFamily = RajdhaniFont,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                // Chamfered Vertical Right Icon Rail
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    TacticalRailIconButton(
                        icon = Icons.Filled.EmojiEvents,
                        label = "Rank",
                        tint = TacticalGoldBright,
                        selected = currentScreen == AppScreen.RANKED,
                        tag = "nav_ranked"
                    ) { onNavigate(AppScreen.RANKED) }
                    TacticalRailIconButton(
                        icon = Icons.Filled.Assignment,
                        label = "Missões",
                        badgeDot = true,
                        selected = currentScreen == AppScreen.MISSIONS,
                        tag = "nav_missions"
                    ) { onNavigate(AppScreen.MISSIONS) }
                    TacticalRailIconButton(
                        icon = Icons.Filled.CalendarMonth,
                        label = "Eventos",
                        badgeDot = true,
                        selected = currentScreen == AppScreen.EVENTS,
                        tag = "nav_events"
                    ) { onNavigate(AppScreen.EVENTS) }
                    TacticalRailIconButton(
                        icon = Icons.Filled.BarChart,
                        label = "Estatísticas",
                        selected = false,
                        tag = "right_stats_button"
                    ) { onNavigate(AppScreen.RANKED) }
                }
            }

            // Bottom-Right: Chamfered Rank Shield Plate + Forged Gold DECOLAR » CTA
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(rm.lobbyStartWidth),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(TacticalChamferMd)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = TacticalGoldBright),
                            onClick = { onNavigate(AppScreen.RANKED) }
                        )
                        .testTag("ranked_badge_card"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawChamferPlate(
                            cutPx = 10f,
                            topColor = TacticalCarbonTop,
                            bottomColor = TacticalCarbonBottom,
                            borderColor = TacticalGoldMid.copy(alpha = 0.85f),
                            strokePx = 2f,
                            cornerAccent = TacticalGoldBright
                        )
                    }
                    RankEmblemCanvas(
                        primary = rankedColor,
                        secondary = parseHexColor(rankedStatus.tier.secondaryHex, Color(0xFF1E293B)),
                        division = rankedStatus.divisionLabel,
                        tierIndex = RankedCatalog.tiers.indexOf(rankedStatus.tier),
                        sizeDp = 36.dp
                    )
                }
                TacticalStartButton(
                    label = "DECOLAR »",
                    modifier = Modifier.weight(1f),
                    onClick = onStartPlay
                )
            }
        }

        // 4. BOTTOM-LEFT: Emote Quick Bar + Tactical Global Chat Strip
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .widthIn(max = (rm.widthDp - rm.lobbyStartWidth.value - 28f).coerceAtLeast(220f).dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showEmoteBar && currentScreen == AppScreen.LOBBY) {
                val emotesToShow = equippedEmotes.mapNotNull { VaultCatalog.byId(it) }.take(5)
                Box(
                    modifier = Modifier
                        .clip(TacticalChamferMd)
                        .testTag("lobby_emote_bar")
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawChamferPlate(
                            cutPx = 8f,
                            topColor = TacticalCarbonTop,
                            bottomColor = TacticalCarbonBottom,
                            borderColor = TacticalGoldMid.copy(alpha = 0.8f),
                            strokePx = 1.8f,
                            cornerAccent = TacticalGoldBright
                        )
                    }
                    if (emotesToShow.isEmpty()) {
                        Text(
                            "Equipe até 5 emotes no Cofre",
                            color = Color(0xFFCBD5E1),
                            fontFamily = RajdhaniFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 6.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            emotesToShow.forEachIndexed { idx, emote ->
                                val accent = parseHexColor(emote.swatchHex, TacticalGoldBright)
                                Box(
                                    modifier = Modifier
                                        .widthIn(min = 58.dp)
                                        .height(42.dp)
                                        .clip(TacticalChamferSm)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple(color = accent),
                                            onClick = {
                                                onPlayEmote(emote.emoteId ?: emote.id)
                                                showEmoteBar = false
                                            }
                                        )
                                        .testTag("lobby_emote_slot_${idx + 1}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.matchParentSize()) {
                                        drawChamferPlate(
                                            cutPx = 6f,
                                            topColor = Color(0xEE141E30),
                                            bottomColor = Color(0xF5090E19),
                                            borderColor = accent.copy(alpha = 0.85f),
                                            strokePx = 1.6f
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            "${idx + 1}",
                                            color = accent,
                                            fontFamily = JetBrainsMonoFont,
                                            fontSize = 7.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            emote.name.substringBefore(" "),
                                            color = Color(0xFFF8FAFC),
                                            fontFamily = BarlowCondensedFont,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sleek angled Global Chat Strip with solid gold icon tab
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(28.dp)
                    .clip(MenuBladeShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = TacticalGoldBright),
                        onClick = { onNavigate(AppScreen.FRIENDS) }
                    )
                    .testTag("bottom_chat_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .fillMaxHeight()
                        .background(Brush.verticalGradient(listOf(TacticalGoldBright, TacticalGoldMid))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Chat,
                        "Chat mundial",
                        tint = TacticalGoldInk,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Brush.verticalGradient(listOf(TacticalCarbonTop, TacticalCarbonBottom))),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawLine(TacticalSteelBorder, Offset(0f, 1f), Offset(size.width, 1f), strokeWidth = 1.4f)
                        drawLine(TacticalSteelBorder, Offset(0f, size.height - 1f), Offset(size.width, size.height - 1f), strokeWidth = 1.4f)
                    }
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "[Mundo] ",
                            color = TacticalGoldBright,
                            fontFamily = RajdhaniFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "${profile.displayName}: Bora jogar Last Stand?",
                            color = Color(0xFFE2E8F0),
                            fontFamily = RajdhaniFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
