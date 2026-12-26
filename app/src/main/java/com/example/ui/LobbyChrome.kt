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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Schedule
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
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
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

private val TacticalPanel = Color(0xD412161C)
private val TacticalBorder = Color(0x2EFFFFFF)
private val TacticalAccent = Color(0xFF9FB2C6)
private val TacticalGold = Color(0xFFD9A938)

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
    onLinkGoogle: () -> Unit = {},
    onNavigate: (AppScreen) -> Unit,
    onToggleMute: () -> Unit,
    onSignOut: () -> Unit,
    onStartPlay: () -> Unit
) {
    val dailyCountdown = rememberUtcDailyCountdown()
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
            // Subtle side vignettes preserve crisp HUD contrast while leaving the center 3D hero bright & open
            .background(
                Brush.horizontalGradient(
                    0f to Color(0x7A0C1016),
                    0.22f to Color(0x140C1016),
                    0.50f to Color.Transparent,
                    0.78f to Color(0x140C1016),
                    1f to Color(0x820C1016)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        // 1. TOP BAR: Clean aligned Profile | Currency | Utility cluster
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Player Profile
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = TacticalPanel,
                border = BorderStroke(1.2.dp, TacticalGold.copy(alpha = 0.72f)),
                modifier = Modifier
                    .height(44.dp)
                    .clickable { onNavigate(AppScreen.INVENTORY) }
                    .testTag("profile_header_card")
            ) {
                Row(
                    modifier = Modifier.padding(start = 4.dp, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF1E3A5F), Color(0xFF0A1428))))
                            .border(1.dp, TacticalGold.copy(alpha = 0.7f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_lbr_logo),
                            contentDescription = "Avatar do jogador",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.width(106.dp)) {
                        Text(
                            text = profile.displayName,
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("NV. ${profile.level}", color = TacticalGold, fontSize = 9.sp, fontWeight = FontWeight.Black)
                            Text("${(profile.xp % 1000L)}/1000", color = TextSecondary, fontSize = 8.sp)
                        }
                        Spacer(Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { ((profile.xp % 1000L) / 1000f).coerceIn(0.10f, 1f) },
                            color = TacticalGold,
                            trackColor = Color(0x38FFFFFF),
                            modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp))
                        )
                    }
                }
            }

            // Center: Clean Currency Pill
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = TacticalPanel,
                border = BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.height(44.dp)
            ) {
                Row(
                    modifier = Modifier.padding(start = 10.dp, end = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.MonetizationOn, "Ouro", tint = TacticalGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(profile.coins.toString(), color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.width(1.dp).height(18.dp).background(Color(0x2EFFFFFF)))
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Filled.Diamond, "Diamantes", tint = CyberCyan, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(profile.gems.toString(), color = TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Black)
                    IconButton(
                        onClick = { onNavigate(AppScreen.SHOP) },
                        modifier = Modifier.testTag("top_add_currency_button")
                    ) {
                        Icon(Icons.Filled.Add, "Abrir loja", tint = TacticalGold, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Right: Clean Utility Cluster
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = TacticalPanel,
                border = BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.height(44.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onNavigate(AppScreen.MAIL) }, modifier = Modifier.testTag("top_mail_button")) {
                        Icon(Icons.Filled.Mail, "Correio", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onNavigate(AppScreen.SETTINGS) }, modifier = Modifier.testTag("settings_button")) {
                        Icon(
                            Icons.Filled.Settings,
                            "Configurações",
                            tint = if (currentScreen == AppScreen.SETTINGS) TacticalGold else TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onToggleMute, modifier = Modifier.testTag("mute_button")) {
                        Icon(
                            if (muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            if (muted) "Ativar som" else "Silenciar",
                            tint = if (muted) MoltenOrange else TacticalAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (isGuest) {
                        IconButton(onClick = onLinkGoogle, modifier = Modifier.testTag("link_google_top_button")) {
                            Icon(Icons.Filled.CloudUpload, "Entrar com Google", tint = TacticalGold, modifier = Modifier.size(18.dp))
                        }
                    } else {
                        IconButton(onClick = onSignOut, modifier = Modifier.testTag("signout_button")) {
                            Icon(Icons.AutoMirrored.Filled.Logout, "Sair da conta", tint = TextSecondary, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }

        // 2. LEFT COLUMN: Spotlight Banner + 5 Clean Menu Buttons (no duplicates!)
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(top = 52.dp, bottom = 74.dp)
                .width(154.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = TacticalPanel,
                border = BorderStroke(1.3.dp, TacticalGold.copy(alpha = 0.78f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clickable { onNavigate(AppScreen.SHOP) }
                    .testTag("event_banner_card")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_entry_keyart),
                        contentDescription = "Destaque da Loja",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(Color(0xD812161C), Color(0x4412161C))))
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 9.dp)
                    ) {
                        Text(
                            text = "LOJA TÁTICA",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                        Text(
                            text = "CONFIRA AGORA",
                            color = TacticalGold,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            TacticalMenuRow("LOJA", Icons.Filled.ShoppingCart, currentScreen == AppScreen.SHOP, highlightGold = true, tag = "nav_shop") {
                onNavigate(if (currentScreen == AppScreen.SHOP) AppScreen.LOBBY else AppScreen.SHOP)
            }
            TacticalMenuRow("MISSÕES", Icons.Filled.Assignment, currentScreen == AppScreen.MISSIONS, tag = "nav_missions") {
                onNavigate(if (currentScreen == AppScreen.MISSIONS) AppScreen.LOBBY else AppScreen.MISSIONS)
            }
            TacticalMenuRow("EVENTOS", Icons.Filled.CalendarMonth, currentScreen == AppScreen.EVENTS, badgeDot = true, tag = "nav_events") {
                onNavigate(if (currentScreen == AppScreen.EVENTS) AppScreen.LOBBY else AppScreen.EVENTS)
            }
            TacticalMenuRow("RANK", Icons.Filled.EmojiEvents, currentScreen == AppScreen.RANKED, highlightGold = true, tag = "nav_ranked") {
                onNavigate(if (currentScreen == AppScreen.RANKED) AppScreen.LOBBY else AppScreen.RANKED)
            }
            TacticalMenuRow("AMIGOS", Icons.Filled.Group, currentScreen == AppScreen.FRIENDS, tag = "nav_friends") {
                onNavigate(if (currentScreen == AppScreen.FRIENDS) AppScreen.LOBBY else AppScreen.FRIENDS)
            }
        }

        // 3. RIGHT COLUMN: 3 Uniform Cards + Server Chip (well clear of bottom-right CTA)
        if (currentScreen == AppScreen.LOBBY) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 52.dp)
                    .width(164.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Card 1: PASSE DE ELITE
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = TacticalPanel,
                    border = BorderStroke(1.3.dp, TacticalGold.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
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
                                .background(Brush.horizontalGradient(listOf(Color(0xEB12161C), Color(0x6612161C))))
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.WorkspacePremium, null, tint = TacticalGold, modifier = Modifier.size(13.dp))
                                Text(
                                    text = if (eliteUnlocked) "ELITE ATIVO" else "PASSE DE ELITE",
                                    color = TacticalGold,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 10.sp
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { passFrac },
                                color = TacticalGold,
                                trackColor = Color(0x44FFFFFF),
                                modifier = Modifier.fillMaxWidth(0.76f).height(3.dp).clip(RoundedCornerShape(2.dp))
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "$passBadges/$passMax EMBLEMAS",
                                color = Color(0xFFE2E8F0),
                                fontSize = 7.8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Card 2: RECOMPENSAS GRÁTIS
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = TacticalPanel,
                    border = BorderStroke(1.1.dp, TacticalBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable { onNavigate(AppScreen.MISSIONS) }
                        .testTag("daily_challenge_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_daily_crate),
                            contentDescription = "Recompensas grátis",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(5.dp))
                        )
                        Column {
                            Text("RECOMPENSAS", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 9.5.sp, maxLines = 1)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Filled.Schedule, null, tint = TacticalGold, modifier = Modifier.size(10.dp))
                                Text(dailyCountdown, color = TacticalGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Card 3: NOVO EVENTO
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = TacticalPanel,
                    border = BorderStroke(1.1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clickable { onNavigate(AppScreen.EVENTS) }
                        .testTag("right_event_card")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_event_summer),
                            contentDescription = "Novo evento",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.horizontalGradient(listOf(Color(0xD812161C), Color(0x4412161C))))
                        )
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("NOVO EVENTO", color = Color.White, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, fontSize = 10.sp)
                                Text("ILHA SOLARIS", color = TacticalGold, fontWeight = FontWeight.Bold, fontSize = 8.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CrimsonAlert)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("AO VIVO", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }

                // Compact live status / guest save pill
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isGuest) Color(0xD92A1E05) else Color(0xCC12161C),
                    border = BorderStroke(0.9.dp, if (isGuest) TacticalGold else TacticalAccent.copy(alpha = 0.65f)),
                    modifier = if (isGuest) Modifier.clickable(onClick = onLinkGoogle).testTag("guest_save_chip") else Modifier
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isGuest) Icons.Filled.CloudUpload else Icons.Filled.Wifi,
                            null,
                            tint = if (isGuest) TacticalGold else TacticalAccent,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isGuest) "Convidado • Salvar" else "$openRoomsCount salas • $onlinePlayersCount online",
                            color = if (isGuest) TacticalGold else TextPrimary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Bottom-Right: Aligned Mode + Rank Card & Iconic Gold DECOLAR CTA
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .width(228.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = TacticalPanel,
                    border = BorderStroke(1.2.dp, rankedColor.copy(alpha = 0.85f)),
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
                        Box(modifier = Modifier.width(62.dp).fillMaxHeight()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_map_solaris),
                                contentDescription = "Mapa Ilha Solaris",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xCC12161C))))
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                        ) {
                            Text(
                                text = if (selectedMode.trainingOnly) "BR COM BOTS" else "BR RANQUEADO",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, null, tint = TacticalGold, modifier = Modifier.size(10.dp))
                                Spacer(Modifier.width(2.dp))
                                Text(selectedMode.mapName, color = TextSecondary, fontSize = 9.sp, maxLines = 1)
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
                        color = TacticalPanel,
                        border = BorderStroke(1.2.dp, TacticalGold.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { onNavigate(AppScreen.SHOP) }
                            .testTag("start_crate_shortcut")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_daily_crate),
                            contentDescription = "Abrir Loja",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().padding(3.dp).clip(RoundedCornerShape(5.dp))
                        )
                    }
                    SlantedStartButton(
                        label = "DECOLAR",
                        modifier = Modifier.weight(1f),
                        onClick = onStartPlay
                    )
                }
            }
        }

        // 4. BOTTOM-LEFT: Clean Chat Ticker + Navigation Dock (no logo inside!)
        Column(
            modifier = Modifier.align(Alignment.BottomStart),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xCC12161C),
                border = BorderStroke(0.8.dp, Color(0x30FFFFFF)),
                modifier = Modifier
                    .clickable { onNavigate(AppScreen.FRIENDS) }
                    .testTag("bottom_chat_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, "Chat mundial", tint = TacticalAccent, modifier = Modifier.size(12.dp))
                    Text(
                        text = "[Mundo] ${profile.displayName}: Bora jogar Last Stand?",
                        color = Color(0xFFE2E8F0),
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = TacticalPanel,
                border = BorderStroke(1.dp, TacticalBorder)
            ) {
                Row(
                    modifier = Modifier.height(48.dp).padding(horizontal = 4.dp),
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
        }
    }
}

@Composable
private fun TacticalMenuRow(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    highlightGold: Boolean = false,
    badgeDot: Boolean = false,
    tag: String,
    onClick: () -> Unit
) {
    val bgBrush = when {
        selected -> Brush.horizontalGradient(listOf(Color(0xE8232B35), TacticalPanel))
        highlightGold -> Brush.horizontalGradient(listOf(Color(0xEB261C06), TacticalPanel))
        else -> Brush.horizontalGradient(listOf(TacticalPanel, Color(0xA612161C)))
    }
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .fillMaxWidth()
            .height(36.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bgBrush)
            .border(
                width = if (selected || highlightGold) 1.dp else 0.7.dp,
                color = when {
                    selected -> TacticalAccent.copy(alpha = 0.85f)
                    highlightGold -> TacticalGold.copy(alpha = 0.65f)
                    else -> Color(0x2BFFFFFF)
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
                    .width(3.5.dp)
                    .fillMaxHeight()
                    .background(if (selected) TacticalAccent else TacticalGold)
            )
        }
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) TacticalAccent else if (highlightGold) TacticalGold else Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                color = if (selected) TacticalAccent else if (highlightGold) TacticalGold else Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = 0.4.sp,
                maxLines = 1
            )
        }
        if (badgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 5.dp, end = 6.dp)
                    .size(7.dp)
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
    val activeCol = if (selected) TacticalAccent else if (accentGold) TacticalGold else Color.White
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
                    .width(30.dp)
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (selected) TacticalAccent else TacticalGold)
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
            .background(Color(0x33FFFFFF))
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
            val slant = 14f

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
                    color = Color(0xCC0D111A),
                    start = Offset(xOff + 7f, 0f),
                    end = Offset(xOff - 5f, h),
                    strokeWidth = 5f
                )
            }

            val sx = w * shimmerX
            drawLine(
                color = Color(0x66FFFFFF),
                start = Offset(sx + 16f, 0f),
                end = Offset(sx - 16f, h),
                strokeWidth = 20f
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
        Text(
            text = label,
            color = ObsidianDeep,
            fontSize = 21.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = 1.4.sp,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
