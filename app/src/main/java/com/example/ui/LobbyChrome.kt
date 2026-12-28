package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Shape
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
import com.example.data.ElitePassCatalog
import com.example.data.GameModeOption
import com.example.data.RankedCatalog
import com.example.data.UserProfile
import com.example.data.VaultCatalog
import com.example.data.VaultLoadout
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.HudStartAmber
import com.example.ui.theme.HudStartYellow
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

// Deep midnight-navy, black, gold & cyan identity matching Last Stand Battle Royale
private val NavyPanel = Color(0xDC081124)
private val NavyPanelDeep = Color(0xEB050C1B)
private val NavyBorder = Color(0x5538BDF8)
private val IceBlue = Color(0xFF22D3EE)
private val LobbyGold = Color(0xFFFACC15)

private val SlantedRowShape: Shape = GenericShape { size, _ ->
    val cut = size.height * 0.28f
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width - cut, size.height)
    lineTo(0f, size.height)
    close()
}

private val SlantedRightBannerShape: Shape = GenericShape { size, _ ->
    val cut = size.height * 0.36f
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(cut, size.height)
    close()
}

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
                    0f to Color(0x88050B18),
                    0.26f to Color(0x14050B18),
                    0.50f to Color.Transparent,
                    0.76f to Color(0x14050B18),
                    1f to Color(0x8A050B18)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = if (rm.isCompactWidth) 8.dp else 12.dp, vertical = 5.dp)
    ) {
        // 1. TOP BAR: Profile + Gold/Diamond Pills (left) | LAST STAND wordmark + icons (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (rm.isCompactWidth) 5.dp else 7.dp)
            ) {
                // Player Profile Pill
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = NavyPanel,
                    border = BorderStroke(1.2.dp, LobbyGold.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .height(42.dp)
                        .clickable { onNavigate(AppScreen.INVENTORY) }
                        .testTag("profile_header_card")
                ) {
                    Row(
                        modifier = Modifier.padding(start = 4.dp, end = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .border(1.1.dp, LobbyGold.copy(alpha = 0.9f), RoundedCornerShape(5.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_lbr_logo),
                                contentDescription = "Perfil do jogador",
                                contentScale = ContentScale.Crop,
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
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = "Trocar nick",
                                    tint = LobbyGold,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { onEditNickname() }
                                        .testTag("lobby_edit_nickname_icon")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("NV. ${profile.level}", color = LobbyGold, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                                Text("${(profile.xp % 1000L)}/1000", color = Color(0xFFCBD5E1), fontSize = 7.5.sp)
                            }
                            Spacer(Modifier.height(1.5.dp))
                            LinearProgressIndicator(
                                progress = { ((profile.xp % 1000L) / 1000f).coerceIn(0.10f, 1f) },
                                color = LobbyGold,
                                trackColor = Color(0x4438BDF8),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }

                // Gold Pill
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = NavyPanel,
                    border = BorderStroke(1.1.dp, LobbyGold.copy(alpha = 0.78f)),
                    modifier = Modifier
                        .height(36.dp)
                        .clickable { onNavigate(AppScreen.SHOP) }
                        .testTag("top_add_coins_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (rm.isCompactWidth) 6.dp else 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.MonetizationOn, "Ouro", tint = LobbyGold, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            profile.coins.toString(),
                            color = Color.White,
                            fontSize = rm.sp(12f),
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Filled.Add, "Comprar moedas", tint = LobbyGold, modifier = Modifier.size(14.dp))
                    }
                }

                // Diamond Pill
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = NavyPanel,
                    border = BorderStroke(1.1.dp, IceBlue.copy(alpha = 0.78f)),
                    modifier = Modifier
                        .height(36.dp)
                        .clickable { onNavigate(AppScreen.SHOP) }
                        .testTag("top_add_currency_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (rm.isCompactWidth) 6.dp else 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Diamond, "Diamantes", tint = CyberCyan, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            profile.gems.toString(),
                            color = Color.White,
                            fontSize = rm.sp(12f),
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Filled.Add, "Abrir loja", tint = IceBlue, modifier = Modifier.size(14.dp))
                    }
                }

                // Account / Cloud button
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = NavyPanel,
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier
                        .size(36.dp)
                        .clickable { if (isGuest) onLinkGoogle() else onSignOut() }
                        .testTag(if (isGuest) "link_google_top_button" else "signout_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isGuest) Icons.Filled.CloudUpload else Icons.AutoMirrored.Filled.Logout,
                            if (isGuest) "Entrar com Google" else "Sair da conta",
                            tint = if (isGuest) LobbyGold else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Right: LAST STAND wordmark + sleek icon bar
            Surface(
                shape = RoundedCornerShape(7.dp),
                color = NavyPanel,
                border = BorderStroke(1.dp, NavyBorder),
                modifier = Modifier.height(38.dp)
            ) {
                Row(
                    modifier = Modifier.padding(start = 10.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!rm.isCompactWidth) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "LAST ",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            )
                            Text(
                                "STAND",
                                color = LobbyGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(18.dp)
                                .background(Color(0x44FFFFFF))
                        )
                    }
                    IconButton(onClick = { onNavigate(AppScreen.FRIENDS) }, modifier = Modifier.size(34.dp).testTag("top_friends_button")) {
                        Icon(Icons.Filled.Group, "Amigos", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    Box {
                        IconButton(onClick = { onNavigate(AppScreen.MAIL) }, modifier = Modifier.size(34.dp).testTag("top_mail_button")) {
                            Icon(Icons.Filled.Mail, "Correio", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(CrimsonAlert)
                                .border(1.dp, Color.White, CircleShape)
                        )
                    }
                    IconButton(onClick = { onNavigate(AppScreen.SETTINGS) }, modifier = Modifier.size(34.dp).testTag("settings_button")) {
                        Icon(
                            Icons.Filled.Settings,
                            "Configurações",
                            tint = if (currentScreen == AppScreen.SETTINGS) LobbyGold else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = onToggleMute, modifier = Modifier.size(34.dp).testTag("mute_button")) {
                        Icon(
                            if (muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            if (muted) "Ativar som" else "Silenciar",
                            tint = if (muted) MoltenOrange else IceBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = { onNavigate(AppScreen.RANKED) }, modifier = Modifier.size(34.dp).testTag("top_stats_button")) {
                        Icon(Icons.Filled.Wifi, "Conexão e Rank", tint = Color(0xFF4ADE80), modifier = Modifier.size(15.dp))
                    }
                }
            }
        }

        // 2. LEFT COLUMN: Promo Cluster (RECOMPENSAS + PASSE/EVENTO) + Slanted Tactical Menu Stack
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = rm.lobbyTopBarClearance, bottom = rm.lobbyBottomClearance)
                .width(rm.lobbyLeftWidth)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(if (rm.isCompactHeight) 3.dp else 4.dp)
        ) {
            // Top Promo Row (matches Image 1: Blue Chest card + Passe/Event mini-tiles beside it)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(leftPromoHeight),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // RECOMPENSAS chest card
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = NavyPanelDeep,
                    border = BorderStroke(1.2.dp, IceBlue.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .weight(1.06f)
                        .fillMaxHeight()
                        .clickable { onNavigate(AppScreen.MISSIONS) }
                        .testTag("daily_challenge_card")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_daily_crate),
                            contentDescription = "Recompensas grátis",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(Color(0x66060D1E), Color(0xE6060D1E))))
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "RECOMPENSAS",
                                color = LobbyGold,
                                fontSize = if (rm.isCompactHeight) 8.sp else 9.sp,
                                lineHeight = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                maxLines = 1
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(Icons.Filled.Schedule, null, tint = Color.White, modifier = Modifier.size(9.dp))
                                Text(
                                    dailyCountdown,
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    lineHeight = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Right stacked mini-tiles: PASSE + EVENTO
                Column(
                    modifier = Modifier
                        .weight(0.94f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = NavyPanelDeep,
                        border = BorderStroke(1.1.dp, LobbyGold.copy(alpha = 0.88f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(leftMiniCardHeight)
                            .clickable { onNavigate(AppScreen.ELITE_PASS) }
                            .testTag("lobby_elite_pass_banner")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_wskin_royal_gold),
                                contentDescription = "Passe de Elite",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xC2091224))
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 5.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    if (eliteUnlocked) "ELITE ATIVO" else "PASSE ELITE",
                                    color = LobbyGold,
                                    fontSize = 7.5.sp,
                                    lineHeight = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(1.5.dp))
                                LinearProgressIndicator(
                                    progress = { passFrac },
                                    color = LobbyGold,
                                    trackColor = Color(0x44FFFFFF),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.5.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = NavyPanelDeep,
                        border = BorderStroke(1.dp, IceBlue.copy(alpha = 0.72f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clickable { onNavigate(AppScreen.EVENTS) }
                            .testTag("right_event_card")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_event_summer),
                                contentDescription = "Evento Ilha Solaris",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(listOf(Color(0xE0061022), Color(0x44061022))))
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(horizontal = 5.dp)
                            ) {
                                Text("EVENTO", color = IceBlue, fontSize = 6.2.sp, lineHeight = 7.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text("ILHA SOLARIS", color = Color.White, fontSize = 7.3.sp, lineHeight = 8.5.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Iconic Slanted Tactical Stack (mirrors Image 1 cleanly!)
            val stackWidthFraction = 0.80f
            SlantedMenuButton(
                label = "LOJA",
                icon = Icons.Filled.ShoppingCart,
                selected = currentScreen == AppScreen.SHOP,
                highlightGold = true,
                modifier = Modifier.fillMaxWidth(stackWidthFraction),
                tag = "nav_shop"
            ) {
                onNavigate(if (currentScreen == AppScreen.SHOP) AppScreen.LOBBY else AppScreen.SHOP)
            }
            SlantedMenuButton(
                label = "PASSE DE ELITE",
                icon = Icons.Filled.WorkspacePremium,
                selected = currentScreen == AppScreen.ELITE_PASS,
                highlightGold = true,
                subtleGold = true,
                modifier = Modifier.fillMaxWidth(stackWidthFraction),
                tag = "dock_elite_pass"
            ) {
                onNavigate(if (currentScreen == AppScreen.ELITE_PASS) AppScreen.LOBBY else AppScreen.ELITE_PASS)
            }
            SlantedMenuButton(
                label = "PERSONAGEM",
                icon = Icons.Filled.Face,
                selected = currentScreen == AppScreen.CHARACTERS,
                modifier = Modifier.fillMaxWidth(stackWidthFraction),
                tag = "dock_characters"
            ) {
                onNavigate(if (currentScreen == AppScreen.CHARACTERS) AppScreen.LOBBY else AppScreen.CHARACTERS)
            }
            SlantedMenuButton(
                label = "COFRE",
                icon = Icons.Filled.Inventory2,
                selected = currentScreen == AppScreen.INVENTORY,
                modifier = Modifier.fillMaxWidth(stackWidthFraction),
                tag = "dock_vault"
            ) {
                onNavigate(if (currentScreen == AppScreen.INVENTORY) AppScreen.LOBBY else AppScreen.INVENTORY)
            }
            SlantedMenuButton(
                label = "ARMAS",
                icon = Icons.Filled.SportsEsports,
                selected = currentScreen == AppScreen.ARSENAL,
                modifier = Modifier.fillMaxWidth(stackWidthFraction),
                tag = "dock_weapons"
            ) {
                onNavigate(if (currentScreen == AppScreen.ARSENAL) AppScreen.LOBBY else AppScreen.ARSENAL)
            }
            SlantedMenuButton(
                label = "EMOTES",
                icon = Icons.Filled.SentimentSatisfiedAlt,
                selected = showEmoteBar,
                modifier = Modifier.fillMaxWidth(stackWidthFraction),
                tag = "lobby_emotes_button"
            ) {
                showEmoteBar = !showEmoteBar
            }
        }

        // 3. RIGHT EDGE: Slanted BATTLE ROYALE Banner | CONVIDAR | Icon Rail | Bottom DECOLAR >>
        if (currentScreen == AppScreen.LOBBY) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = rm.lobbyTopBarClearance, bottom = rm.lobbyRightBottomClearance)
                    .width(rm.lobbyRightWidth),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(if (rm.isCompactHeight) 4.dp else 5.dp)
            ) {
                // Iconic angled white/gold mode banner (Image 1 top-right)
                Surface(
                    shape = SlantedRightBannerShape,
                    color = Color(0xF5F8FAFC),
                    border = BorderStroke(1.5.dp, LobbyGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (rm.isCompactHeight) 40.dp else 46.dp)
                        .clickable { onNavigate(AppScreen.MODE_SELECT) }
                        .testTag("mode_selector_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 16.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedMode.trainingOnly) "BR COM BOTS" else "BATTLE ROYALE",
                                color = ObsidianDeep,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = if (rm.isCompactHeight) 11.sp else 12.sp,
                                lineHeight = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = selectedMode.mapName,
                                color = Color(0xFF334155),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.img_map_solaris),
                            contentDescription = "Mapa Ilha Solaris",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(if (rm.isCompactHeight) 28.dp else 32.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .border(1.dp, ObsidianDeep.copy(alpha = 0.25f), RoundedCornerShape(5.dp))
                        )
                    }
                }

                // Slim INVITE / CONVIDAR pill
                Surface(
                    shape = SlantedRightBannerShape,
                    color = Color(0xEAE2E8F0),
                    border = BorderStroke(1.dp, IceBlue.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .width(114.dp)
                        .height(26.dp)
                        .clickable { onNavigate(AppScreen.FRIENDS) }
                        .testTag("nav_friends")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 12.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Filled.PersonAdd, null, tint = ObsidianDeep, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "CONVIDAR",
                            color = ObsidianDeep,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 9.sp,
                            maxLines = 1
                        )
                    }
                }

                // Compact live status / guest save chip (cleanly separated from DECOLAR!)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isGuest) Color(0xE0261904) else NavyPanel,
                    border = BorderStroke(1.dp, if (isGuest) LobbyGold else IceBlue.copy(alpha = 0.7f)),
                    modifier = if (isGuest) Modifier.clickable(onClick = onLinkGoogle).testTag("guest_save_chip") else Modifier
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isGuest) Icons.Filled.CloudUpload else Icons.Filled.Wifi,
                            null,
                            tint = if (isGuest) LobbyGold else IceBlue,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isGuest) "Convidado • Salvar" else "$openRoomsCount salas • $onlinePlayersCount online",
                            color = if (isGuest) LobbyGold else Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                // Slim Vertical Right Icon Rail (Rank, Missões, Eventos, Estatísticas)
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    RightRailIcon(
                        icon = Icons.Filled.EmojiEvents,
                        label = "Rank",
                        tint = LobbyGold,
                        selected = currentScreen == AppScreen.RANKED,
                        tag = "nav_ranked"
                    ) { onNavigate(AppScreen.RANKED) }
                    RightRailIcon(
                        icon = Icons.Filled.Assignment,
                        label = "Missões",
                        badgeDot = true,
                        selected = currentScreen == AppScreen.MISSIONS,
                        tag = "nav_missions"
                    ) { onNavigate(AppScreen.MISSIONS) }
                    RightRailIcon(
                        icon = Icons.Filled.CalendarMonth,
                        label = "Eventos",
                        badgeDot = true,
                        selected = currentScreen == AppScreen.EVENTS,
                        tag = "nav_events"
                    ) { onNavigate(AppScreen.EVENTS) }
                    RightRailIcon(
                        icon = Icons.Filled.BarChart,
                        label = "Estatísticas",
                        selected = false,
                        tag = "right_stats_button"
                    ) { onNavigate(AppScreen.RANKED) }
                }
            }

            // Bottom-Right: Rank Shield Badge + Iconic Gold DECOLAR >> Button
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(rm.lobbyStartWidth),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyPanel,
                    border = BorderStroke(1.2.dp, LobbyGold.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onNavigate(AppScreen.RANKED) }
                        .testTag("ranked_badge_card")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        RankEmblemCanvas(
                            primary = rankedColor,
                            secondary = parseHexColor(rankedStatus.tier.secondaryHex, Color(0xFF1E293B)),
                            division = rankedStatus.divisionLabel,
                            tierIndex = RankedCatalog.tiers.indexOf(rankedStatus.tier),
                            sizeDp = 36.dp
                        )
                    }
                }
                SlantedStartButton(
                    label = "DECOLAR »",
                    modifier = Modifier.weight(1f),
                    onClick = onStartPlay
                )
            }
        }

        // 4. BOTTOM-LEFT: Emote Quick Bar (when toggled) + Sleek Wide Global Chat Strip (matches Image 1)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .widthIn(max = (rm.widthDp - rm.lobbyStartWidth.value - 28f).coerceAtLeast(220f).dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showEmoteBar && currentScreen == AppScreen.LOBBY) {
                val emotesToShow = equippedEmotes.mapNotNull { VaultCatalog.byId(it) }.take(5)
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = NavyPanelDeep,
                    border = BorderStroke(1.3.dp, LobbyGold.copy(alpha = 0.85f)),
                    modifier = Modifier.testTag("lobby_emote_bar")
                ) {
                    if (emotesToShow.isEmpty()) {
                        Text(
                            "Equipe até 5 emotes no Cofre",
                            color = Color(0xFFCBD5E1),
                            fontSize = 10.sp,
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
                                val accent = parseHexColor(emote.swatchHex, LobbyGold)
                                Surface(
                                    color = Color(0xCC112040),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.85f)),
                                    modifier = Modifier
                                        .widthIn(min = 58.dp)
                                        .height(42.dp)
                                        .clickable {
                                            onPlayEmote(emote.emoteId ?: emote.id)
                                            showEmoteBar = false
                                        }
                                        .testTag("lobby_emote_slot_${idx + 1}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text("${idx + 1}", color = accent, fontSize = 7.5.sp, fontWeight = FontWeight.Black)
                                        Text(
                                            emote.name.substringBefore(" "),
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                shape = SlantedRowShape,
                color = NavyPanel,
                border = BorderStroke(1.dp, IceBlue.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(28.dp)
                    .clickable { onNavigate(AppScreen.FRIENDS) }
                    .testTag("bottom_chat_button")
            ) {
                Row(
                    modifier = Modifier.padding(start = 8.dp, end = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, "Chat mundial", tint = LobbyGold, modifier = Modifier.size(13.dp))
                    Text(
                        text = "[Mundo] ${profile.displayName}: Bora jogar Last Stand?",
                        color = Color(0xFFE2E8F0),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SlantedMenuButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    highlightGold: Boolean = false,
    subtleGold: Boolean = false,
    modifier: Modifier = Modifier,
    tag: String,
    onClick: () -> Unit
) {
    val rm = LocalResponsiveMetrics.current
    val bgBrush = when {
        highlightGold && !subtleGold -> Brush.horizontalGradient(listOf(Color(0xF53B2804), Color(0xE0141E33)))
        highlightGold && subtleGold -> Brush.horizontalGradient(listOf(Color(0xF02B1F06), Color(0xD80A1428)))
        selected -> Brush.horizontalGradient(listOf(Color(0xF011325C), NavyPanel))
        else -> Brush.horizontalGradient(listOf(Color(0xE60B162C), Color(0xC8071020)))
    }
    val borderCol = when {
        highlightGold && !subtleGold -> LobbyGold
        highlightGold && subtleGold -> LobbyGold.copy(alpha = 0.72f)
        selected -> IceBlue
        else -> Color(0x45FFFFFF)
    }
    Box(
        modifier = modifier
            .height(rm.lobbyMenuRowHeight)
            .clip(SlantedRowShape)
            .background(bgBrush)
            .border(
                width = if (selected || (highlightGold && !subtleGold)) 1.3.dp else 0.9.dp,
                color = borderCol,
                shape = SlantedRowShape
            )
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(3.5.dp)
                .fillMaxHeight()
                .background(if (highlightGold) LobbyGold else if (selected) IceBlue else Color(0x55FFFFFF))
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 10.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlightGold) LobbyGold else if (selected) IceBlue else Color.White,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                color = if (highlightGold) LobbyGold else if (selected) IceBlue else Color.White,
                fontSize = if (rm.isCompactHeight) 10.sp else 11.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = 0.4.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RightRailIcon(
    icon: ImageVector,
    label: String,
    tint: Color = Color.White,
    badgeDot: Boolean = false,
    selected: Boolean = false,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) Color(0xDD112D56) else NavyPanel)
            .border(1.dp, if (selected) LobbyGold else NavyBorder, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(16.dp))
        if (badgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 3.dp, end = 3.dp)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(CrimsonAlert)
            )
        }
    }
}

@Composable
private fun SlantedStartButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shimmerAnim = rememberInfiniteTransition(label = "start_shimmer")
    val shimmerX by shimmerAnim.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    Box(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag("play_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val slant = 16f

            val bodyPath = Path().apply {
                moveTo(slant, 0f)
                lineTo(w, 0f)
                lineTo(w - slant * 0.6f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = bodyPath,
                brush = Brush.verticalGradient(listOf(HudStartYellow, HudStartAmber))
            )

            for (i in 0 until 2) {
                val xOff = 8f + i * 12f
                drawLine(
                    color = Color(0xCC0A1326),
                    start = Offset(xOff + 7f, 0f),
                    end = Offset(xOff - 5f, h),
                    strokeWidth = 5f
                )
            }

            val sx = w * shimmerX
            drawLine(
                color = Color(0x70FFFFFF),
                start = Offset(sx + 16f, 0f),
                end = Offset(sx - 16f, h),
                strokeWidth = 22f
            )

            drawLine(
                color = Color(0xEEFFFFFF),
                start = Offset(slant + 2f, 2f),
                end = Offset(w - 2f, 2f),
                strokeWidth = 2.2f
            )
            drawLine(
                color = Color(0xCC92400E),
                start = Offset(2f, h - 2f),
                end = Offset(w - slant * 0.6f - 2f, h - 2f),
                strokeWidth = 2.8f
            )
        }
        val rm = LocalResponsiveMetrics.current
        Text(
            text = label,
            color = ObsidianDeep,
            fontSize = rm.sp(18f),
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = 1.sp,
            maxLines = 1,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
