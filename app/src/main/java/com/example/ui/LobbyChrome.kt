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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MonetizationOn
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

// Deep midnight-navy & electric-gold palette matching the Last Stand Battle Royale mockup
private val NavyPanel = Color(0xDB0B152B)
private val NavyPanelDeep = Color(0xEA081124)
private val NavyBorder = Color(0x5538BDF8)
private val IceBlue = Color(0xFF38BDF8)
private val LobbyGold = Color(0xFFFACC15)
private val LobbyAmber = Color(0xFFF59E0B)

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    0f to Color(0x88060D1E),
                    0.23f to Color(0x12060D1E),
                    0.50f to Color.Transparent,
                    0.77f to Color(0x12060D1E),
                    1f to Color(0x88060D1E)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        // 1. TOP BAR: Profile | Separate Gold & Diamond Pills | Utility Cluster
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Player Profile + XP bar + Edit icon
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = NavyPanel,
                border = BorderStroke(1.3.dp, LobbyGold.copy(alpha = 0.72f)),
                modifier = Modifier
                    .height(48.dp)
                    .clickable { onNavigate(AppScreen.INVENTORY) }
                    .testTag("profile_header_card")
            ) {
                Row(
                    modifier = Modifier.padding(start = 5.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .border(1.2.dp, LobbyGold.copy(alpha = 0.85f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_lbr_logo),
                            contentDescription = "Perfil do jogador",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.width(if (rm.isCompactWidth) 6.dp else 8.dp))
                    Column(modifier = Modifier.width(rm.lobbyProfileNameWidth)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = profile.displayName,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = null,
                                tint = Color(0xFFCBD5E1),
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("NV. ${profile.level}", color = LobbyGold, fontSize = 9.sp, fontWeight = FontWeight.Black)
                            Text("${(profile.xp % 1000L)}/1000", color = Color(0xFFCBD5E1), fontSize = 8.sp)
                        }
                        Spacer(Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { ((profile.xp % 1000L) / 1000f).coerceIn(0.10f, 1f) },
                            color = LobbyGold,
                            trackColor = Color(0x4438BDF8),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.5.dp)
                                .clip(RoundedCornerShape(2.dp))
                        )
                    }
                }
            }

            // Center: Two separate crisp currency pills (whole pill clickable >= 48.dp to prevent narrow-screen overflow)
            Row(
                horizontalArrangement = Arrangement.spacedBy(if (rm.isCompactWidth) 5.dp else 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyPanel,
                    border = BorderStroke(1.2.dp, LobbyGold.copy(alpha = 0.72f)),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onNavigate(AppScreen.SHOP) }
                        .testTag("top_add_coins_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (rm.isCompactWidth) 7.dp else 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.MonetizationOn, "Ouro", tint = LobbyGold, modifier = Modifier.size(if (rm.isCompactWidth) 16.dp else 18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            profile.coins.toString(),
                            color = Color.White,
                            fontSize = rm.sp(12.5f),
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(if (rm.isCompactWidth) 4.dp else 6.dp))
                        Icon(Icons.Filled.Add, "Comprar moedas", tint = LobbyGold, modifier = Modifier.size(16.dp))
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyPanel,
                    border = BorderStroke(1.2.dp, IceBlue.copy(alpha = 0.72f)),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onNavigate(AppScreen.SHOP) }
                        .testTag("top_add_currency_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (rm.isCompactWidth) 7.dp else 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Diamond, "Diamantes", tint = CyberCyan, modifier = Modifier.size(if (rm.isCompactWidth) 15.dp else 17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            profile.gems.toString(),
                            color = Color.White,
                            fontSize = rm.sp(12.5f),
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                        Spacer(Modifier.width(if (rm.isCompactWidth) 4.dp else 6.dp))
                        Icon(Icons.Filled.Add, "Abrir loja", tint = IceBlue, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Right: Sleek Navy Utility Bar (Friends, Mail w/ badge, Settings, Rank/Stats, Cloud/Mute)
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = NavyPanel,
                border = BorderStroke(1.1.dp, NavyBorder),
                modifier = Modifier.height(48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onNavigate(AppScreen.FRIENDS) }, modifier = Modifier.testTag("top_friends_button")) {
                        Icon(Icons.Filled.Group, "Amigos", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Box {
                        IconButton(onClick = { onNavigate(AppScreen.MAIL) }, modifier = Modifier.testTag("top_mail_button")) {
                            Icon(Icons.Filled.Mail, "Correio", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 8.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CrimsonAlert)
                                .border(1.dp, Color.White, CircleShape)
                        )
                    }
                    IconButton(onClick = { onNavigate(AppScreen.SETTINGS) }, modifier = Modifier.testTag("settings_button")) {
                        Icon(
                            Icons.Filled.Settings,
                            "Configurações",
                            tint = if (currentScreen == AppScreen.SETTINGS) LobbyGold else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = { onNavigate(AppScreen.RANKED) }, modifier = Modifier.testTag("top_stats_button")) {
                        Icon(Icons.Filled.BarChart, "Estatísticas", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onToggleMute, modifier = Modifier.testTag("mute_button")) {
                        Icon(
                            if (muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            if (muted) "Ativar som" else "Silenciar",
                            tint = if (muted) MoltenOrange else IceBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (isGuest) {
                        IconButton(onClick = onLinkGoogle, modifier = Modifier.testTag("link_google_top_button")) {
                            Icon(Icons.Filled.CloudUpload, "Entrar com Google", tint = LobbyGold, modifier = Modifier.size(18.dp))
                        }
                    } else {
                        IconButton(onClick = onSignOut, modifier = Modifier.testTag("signout_button")) {
                            Icon(Icons.AutoMirrored.Filled.Logout, "Sair da conta", tint = TextSecondary, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }

        // 2. LEFT COLUMN: Wide clean LAST STAND banner (NO square logo!) + Gold LOJA + Menu
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(top = rm.lobbyTopBarClearance, bottom = rm.lobbyBottomClearance)
                .width(rm.lobbyLeftWidth)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(if (rm.isCompactHeight) 4.dp else 5.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = NavyPanelDeep,
                border = BorderStroke(1.3.dp, IceBlue.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (rm.isCompactHeight) 48.dp else 58.dp)
                    .clickable { onNavigate(AppScreen.EVENTS) }
                    .testTag("event_banner_card")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_entry_keyart),
                        contentDescription = "Last Stand Battle Royale",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(Color(0xEE081124), Color(0x55081124))))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 10.dp)
                    ) {
                        Text(
                            text = "LAST STAND",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = "BATTLE ROYALE",
                            color = LobbyGold,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.1.sp
                        )
                    }
                }
            }

            TacticalMenuRow(
                label = "LOJA",
                icon = Icons.Filled.ShoppingCart,
                selected = currentScreen == AppScreen.SHOP,
                highlightGold = true,
                showChevron = true,
                tag = "nav_shop"
            ) {
                onNavigate(if (currentScreen == AppScreen.SHOP) AppScreen.LOBBY else AppScreen.SHOP)
            }
            TacticalMenuRow(
                label = "MISSÕES",
                icon = Icons.Filled.Assignment,
                selected = currentScreen == AppScreen.MISSIONS,
                badgeDot = true,
                tag = "nav_missions"
            ) {
                onNavigate(if (currentScreen == AppScreen.MISSIONS) AppScreen.LOBBY else AppScreen.MISSIONS)
            }
            TacticalMenuRow(
                label = "EVENTOS",
                icon = Icons.Filled.CalendarMonth,
                selected = currentScreen == AppScreen.EVENTS,
                badgeDot = true,
                tag = "nav_events"
            ) {
                onNavigate(if (currentScreen == AppScreen.EVENTS) AppScreen.LOBBY else AppScreen.EVENTS)
            }
            TacticalMenuRow(
                label = "RANK",
                icon = Icons.Filled.EmojiEvents,
                selected = currentScreen == AppScreen.RANKED,
                highlightGold = false,
                iconTintOverride = LobbyGold,
                tag = "nav_ranked"
            ) {
                onNavigate(if (currentScreen == AppScreen.RANKED) AppScreen.LOBBY else AppScreen.RANKED)
            }
            TacticalMenuRow(
                label = "AMIGOS",
                icon = Icons.Filled.Group,
                selected = currentScreen == AppScreen.FRIENDS,
                tag = "nav_friends"
            ) {
                onNavigate(if (currentScreen == AppScreen.FRIENDS) AppScreen.LOBBY else AppScreen.FRIENDS)
            }
        }

        // 3. RIGHT COLUMN: PASSE DE ELITE | RECOMPENSAS | NOVO EVENTO + Status Chip
        if (currentScreen == AppScreen.LOBBY) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = rm.lobbyTopBarClearance, bottom = if (rm.isCompactHeight) 104.dp else 112.dp)
                    .width(rm.lobbyRightWidth)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(if (rm.isCompactHeight) 4.dp else 6.dp)
            ) {
                // Card 1: PASSE DE ELITE (gold trim)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyPanel,
                    border = BorderStroke(1.4.dp, LobbyGold.copy(alpha = 0.9f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rm.lobbyRightHeroHeight)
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
                                .background(Brush.horizontalGradient(listOf(Color(0xF00B152B), Color(0x660B152B))))
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.WorkspacePremium, null, tint = LobbyGold, modifier = Modifier.size(14.dp))
                                Text(
                                    text = if (eliteUnlocked) "ELITE ATIVO" else "PASSE DE ELITE",
                                    color = LobbyGold,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 10.5.sp
                                )
                            }
                            Text(
                                text = "CONQUISTE RECOMPENSAS",
                                color = Color(0xFFE2E8F0),
                                fontSize = 7.2.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(3.dp))
                            LinearProgressIndicator(
                                progress = { passFrac },
                                color = LobbyGold,
                                trackColor = Color(0x44FFFFFF),
                                modifier = Modifier
                                    .fillMaxWidth(0.78f)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }

                // Card 2: RECOMPENSAS (electric ice-blue trim)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyPanel,
                    border = BorderStroke(1.3.dp, IceBlue.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rm.lobbyRightCardHeight)
                        .clickable { onNavigate(AppScreen.MISSIONS) }
                        .testTag("daily_challenge_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_daily_crate),
                            contentDescription = "Recompensas grátis",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, IceBlue.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        )
                        Column {
                            Text(
                                "RECOMPENSAS",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Filled.Schedule, null, tint = LobbyGold, modifier = Modifier.size(11.dp))
                                Text(dailyCountdown, color = LobbyGold, fontSize = 9.5.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }

                // Card 3: NOVO EVENTO / ILHA SOLARIS (ice-blue trim)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyPanel,
                    border = BorderStroke(1.2.dp, IceBlue.copy(alpha = 0.72f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rm.lobbyRightCardHeight)
                        .clickable { onNavigate(AppScreen.EVENTS) }
                        .testTag("right_event_card")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_event_summer),
                            contentDescription = "Novo evento Ilha Solaris",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.horizontalGradient(listOf(Color(0xE80B152B), Color(0x440B152B))))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    "NOVO EVENTO",
                                    color = Color(0xFFBAE6FD),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 7.5.sp
                                )
                                Text(
                                    "ILHA SOLARIS",
                                    color = Color.White,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 10.5.sp
                                )
                                Text(
                                    "DESCUBRA AGORA",
                                    color = LobbyGold,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 7.2.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CrimsonAlert)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("AO VIVO", color = Color.White, fontSize = 6.8.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }

                // Compact live status / guest save pill
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isGuest) Color(0xDC221806) else NavyPanel,
                    border = BorderStroke(0.9.dp, if (isGuest) LobbyGold else IceBlue.copy(alpha = 0.65f)),
                    modifier = if (isGuest) Modifier.clickable(onClick = onLinkGoogle).testTag("guest_save_chip") else Modifier
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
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
                            color = if (isGuest) LobbyGold else TextPrimary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Bottom-Right: Mode + Rank Card & Iconic Gold DECOLAR >> CTA
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(rm.lobbyStartWidth),
                verticalArrangement = Arrangement.spacedBy(if (rm.isCompactHeight) 4.dp else 6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyPanel,
                    border = BorderStroke(1.2.dp, IceBlue.copy(alpha = 0.72f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable { onNavigate(AppScreen.MODE_SELECT) }
                        .testTag("mode_selector_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.width(64.dp).fillMaxHeight()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_map_solaris),
                                contentDescription = "Mapa Ilha Solaris",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xCC0B152B))))
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                        ) {
                            Text(
                                text = if (selectedMode.trainingOnly) "BR COM BOTS" else "BR RANQUEADO",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.5.sp,
                                maxLines = 1
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, null, tint = LobbyGold, modifier = Modifier.size(10.dp))
                                Spacer(Modifier.width(2.dp))
                                Text(selectedMode.mapName, color = Color(0xFFBAE6FD), fontSize = 9.sp, maxLines = 1)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .clickable { onNavigate(AppScreen.RANKED) }
                                .testTag("ranked_badge_card")
                        ) {
                            RankEmblemCanvas(
                                primary = rankedColor,
                                secondary = parseHexColor(rankedStatus.tier.secondaryHex, Color(0xFF1E293B)),
                                division = rankedStatus.divisionLabel,
                                tierIndex = RankedCatalog.tiers.indexOf(rankedStatus.tier),
                                sizeDp = 34.dp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NavyPanel,
                        border = BorderStroke(1.2.dp, IceBlue.copy(alpha = 0.78f)),
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { onNavigate(AppScreen.SHOP) }
                            .testTag("start_crate_shortcut")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_daily_crate),
                            contentDescription = "Abrir Loja",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                                .clip(RoundedCornerShape(5.dp))
                        )
                    }
                    SlantedStartButton(
                        label = "DECOLAR »",
                        modifier = Modifier.weight(1f),
                        onClick = onStartPlay
                    )
                }
            }
        }

        // 4. BOTTOM-LEFT: Emote Quick Bar (when toggled) + Chat Ticker + Dock + EMOTES Button
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .widthIn(max = (rm.widthDp - rm.lobbyStartWidth.value - 26f).coerceAtLeast(220f).dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showEmoteBar && currentScreen == AppScreen.LOBBY) {
                val emotesToShow = equippedEmotes.mapNotNull { VaultCatalog.byId(it) }.take(5)
                Surface(
                    shape = RoundedCornerShape(10.dp),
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
                                        .height(48.dp)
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
                                        Text("${idx + 1}", color = accent, fontSize = 8.sp, fontWeight = FontWeight.Black)
                                        Text(
                                            emote.name.substringBefore(" "),
                                            color = Color.White,
                                            fontSize = 9.5.sp,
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
                shape = RoundedCornerShape(6.dp),
                color = NavyPanel,
                border = BorderStroke(0.9.dp, IceBlue.copy(alpha = 0.35f)),
                modifier = Modifier
                    .clickable { onNavigate(AppScreen.FRIENDS) }
                    .testTag("bottom_chat_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, "Chat mundial", tint = IceBlue, modifier = Modifier.size(12.dp))
                    Text(
                        text = "[Mundo] ${profile.displayName}: Bora jogar Last Stand?",
                        color = Color(0xFFE2E8F0),
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyPanel,
                    border = BorderStroke(1.1.dp, NavyBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomDockAction("COFRE", Icons.Filled.Inventory2, currentScreen == AppScreen.INVENTORY, "dock_vault") {
                            onNavigate(AppScreen.INVENTORY)
                        }
                        DockDivider()
                        BottomDockAction("ARMAS", Icons.Filled.SportsEsports, currentScreen == AppScreen.ARSENAL, "dock_weapons") {
                            onNavigate(AppScreen.ARSENAL)
                        }
                        DockDivider()
                        BottomDockAction("PERSONAGEM", Icons.Filled.Face, currentScreen == AppScreen.CHARACTERS, "dock_characters") {
                            onNavigate(AppScreen.CHARACTERS)
                        }
                        DockDivider()
                        BottomDockAction("PASSE", Icons.Filled.WorkspacePremium, currentScreen == AppScreen.ELITE_PASS, "dock_elite_pass", accentGold = true) {
                            onNavigate(AppScreen.ELITE_PASS)
                        }
                    }
                }

                // Quick universal Emotes button right in the Lobby
                if (currentScreen == AppScreen.LOBBY) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (showEmoteBar) LobbyGold else NavyPanel,
                        border = BorderStroke(1.2.dp, if (showEmoteBar) Color.White else LobbyGold.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { showEmoteBar = !showEmoteBar }
                            .testTag("lobby_emotes_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.SentimentSatisfiedAlt,
                                contentDescription = "Emotes",
                                tint = if (showEmoteBar) ObsidianDeep else LobbyGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TacticalMenuRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    highlightGold: Boolean = false,
    showChevron: Boolean = false,
    badgeDot: Boolean = false,
    iconTintOverride: Color? = null,
    tag: String,
    onClick: () -> Unit
) {
    val bgBrush = when {
        highlightGold -> Brush.horizontalGradient(listOf(Color(0xF03A2704), Color(0xD8151A26)))
        selected -> Brush.horizontalGradient(listOf(Color(0xEE142A54), NavyPanel))
        else -> Brush.horizontalGradient(listOf(NavyPanel, Color(0xB8081124)))
    }
    val rm = LocalResponsiveMetrics.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .fillMaxWidth()
            .height(rm.lobbyMenuRowHeight)
            .clip(RoundedCornerShape(7.dp))
            .background(bgBrush)
            .border(
                width = if (selected || highlightGold) 1.3.dp else 0.9.dp,
                color = when {
                    highlightGold -> LobbyGold.copy(alpha = 0.92f)
                    selected -> IceBlue.copy(alpha = 0.9f)
                    else -> Color(0x3838BDF8)
                },
                shape = RoundedCornerShape(7.dp)
            )
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        if (selected || highlightGold) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(if (highlightGold) LobbyGold else IceBlue)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTintOverride ?: when {
                        highlightGold -> LobbyGold
                        selected -> IceBlue
                        else -> Color.White
                    },
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(9.dp))
                Text(
                    text = label,
                    color = if (highlightGold) LobbyGold else if (selected) IceBlue else Color.White,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 0.5.sp,
                    maxLines = 1
                )
            }
            if (showChevron) {
                Text(
                    text = "»",
                    color = LobbyGold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
        if (badgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 5.dp, end = 6.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(CrimsonAlert)
                    .border(1.dp, Color.White, CircleShape)
            )
        }
    }
}

@Composable
private fun BottomDockAction(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    accentGold: Boolean = false,
    onClick: () -> Unit
) {
    val activeCol = if (selected) IceBlue else if (accentGold) LobbyGold else Color.White
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, label, tint = activeCol, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                color = activeCol,
                fontSize = 10.sp,
                fontWeight = if (selected || accentGold) FontWeight.Black else FontWeight.Bold,
                maxLines = 1
            )
        }
        if (selected || accentGold) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .width(34.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (selected) IceBlue else LobbyGold)
            )
        }
    }
}

@Composable
private fun DockDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(18.dp)
            .background(Color(0x3838BDF8))
    )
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
            fontSize = rm.sp(19f),
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = 1.1.sp,
            maxLines = 1,
            modifier = Modifier.padding(start = 14.dp)
        )
    }
}
