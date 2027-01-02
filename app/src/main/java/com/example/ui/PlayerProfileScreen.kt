package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ElitePassCatalog
import com.example.data.GameCatalog
import com.example.data.RankedCatalog
import com.example.data.UserProfile
import com.example.data.VaultCatalog
import com.example.data.VaultLoadout
import com.example.ui.theme.BarlowCondensedFont
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.RajdhaniFont
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.abs

/** Deterministic 9-digit numeric ID for player profile and post-match screens. */
internal fun computeNumericPlayerId(uid: String, callsign: String): String {
    val seed = "${uid}|${callsign}".ifBlank { "SOLARIS" }
    var h = 1125899906842597L
    for (ch in seed) {
        h = 31L * h + ch.code.toLong()
    }
    val positive = abs(h % 899_999_999L) + 100_000_000L
    return positive.toString()
}

private val GlassCardBg = Color(0xD9101424)
private val GlassRailBg = Color(0xC20D1120)
private val GlassStripBg = Color(0xCC181C30)
private val GoldBright = Color(0xFFFACC15)
private val GoldMid = Color(0xFFEAB308)
private val GoldDeep = Color(0xFFCA8A04)

private val AngledTabShape: Shape = GenericShape { size, _ ->
    val cut = size.height * 0.28f
    moveTo(0f, 0f)
    lineTo(size.width - cut, 0f)
    lineTo(size.width, size.height * 0.5f)
    lineTo(size.width - cut, size.height)
    lineTo(0f, size.height)
    close()
}

private val RibbonBadgeShape: Shape = GenericShape { size, _ ->
    val tip = size.height * 0.42f
    moveTo(tip, 0f)
    lineTo(size.width - tip, 0f)
    lineTo(size.width, size.height * 0.5f)
    lineTo(size.width - tip, size.height)
    lineTo(tip, size.height)
    lineTo(0f, size.height * 0.5f)
    close()
}

private val ModeBannerShape: Shape = GenericShape { size, _ ->
    val cut = size.height * 0.42f
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width - cut, size.height)
    lineTo(0f, size.height)
    close()
}

@Composable
fun PlayerProfileScreen(
    profile: UserProfile,
    vaultLoadout: VaultLoadout,
    selectedGlooSkinId: String,
    profileLikes: Int,
    likedBySelf: Boolean,
    onLikeProfile: () -> Unit,
    onEditNickname: () -> Unit,
    onOpenRanked: () -> Unit,
    onOpenElitePass: () -> Unit,
    onOpenVault: () -> Unit,
    onResetRotation: () -> Unit = {},
    onShowToast: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val rm = LocalResponsiveMetrics.current
    val numericId = remember(profile.userId, profile.callsign) {
        computeNumericPlayerId(profile.userId, profile.callsign)
    }
    val rankStatus = remember(profile.matchesPlayed, profile.wins, profile.eliminations) {
        RankedCatalog.statusFor(profile)
    }
    val tierColor = remember(rankStatus.tier.accentHex) {
        parseHexColor(rankStatus.tier.accentHex, SunsetGold)
    }
    val tierSecondary = remember(rankStatus.tier.secondaryHex) {
        parseHexColor(rankStatus.tier.secondaryHex, Color(0xFF1E293B))
    }
    val tierIdx = remember(rankStatus.tier) {
        RankedCatalog.tiers.indexOf(rankStatus.tier).coerceAtLeast(0)
    }
    val hasElitePass = ElitePassCatalog.UNLOCK_KEY in profile.ownedSkinIds
    val passBadges = remember(profile.matchesPlayed, profile.wins, profile.eliminations, profile.level) {
        ElitePassCatalog.badgesFor(profile)
    }
    val passLevel = passBadges / 10 + 1
    val charDef = remember(profile.selectedCharacterId) {
        GameCatalog.characterById(profile.selectedCharacterId)
    }
    val packDef = remember(vaultLoadout.backpackId) {
        VaultCatalog.byId(vaultLoadout.backpackId)
    }
    val weaponSkinLabel = remember(profile.selectedWeaponSkinId) {
        GameCatalog.skinName(profile.selectedWeaponSkinId)
    }
    val weaponSkinColor = remember(profile.selectedWeaponSkinId) {
        parseHexColor(GameCatalog.skinHex(profile.selectedWeaponSkinId), SunsetGold)
    }
    val charAccentColor = remember(charDef.accentHex) {
        parseHexColor(charDef.accentHex, CyberCyan)
    }
    val charPrimaryColor = remember(charDef.primaryHex) {
        parseHexColor(charDef.primaryHex, Color(0xFF0F172A))
    }
    val glooDef = remember(selectedGlooSkinId) {
        VaultCatalog.items.firstOrNull { it.targetGlooId == selectedGlooSkinId }
    }

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Visão Geral, 1 = Estatísticas, 2 = Loadout
    var justLiked by remember { mutableStateOf(false) }
    val likeScale by animateFloatAsState(
        targetValue = if (justLiked) 1.24f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "profile_like_bounce"
    )
    LaunchedEffect(justLiked) {
        if (justLiked) {
            delay(240L)
            justLiked = false
        }
    }

    val kdRatio = remember(profile.matchesPlayed, profile.wins, profile.eliminations) {
        val deaths = (profile.matchesPlayed - profile.wins).coerceAtLeast(1L)
        if (profile.matchesPlayed == 0L) 0f else profile.eliminations.toFloat() / deaths.toFloat()
    }
    val kdText = remember(kdRatio) { String.format("%.2f", kdRatio) }
    val winRate = remember(profile.matchesPlayed, profile.wins) {
        if (profile.matchesPlayed == 0L) "0%" else "${((profile.wins * 100L) / profile.matchesPlayed)}%"
    }

    // Dynamic achievement ribbons computed strictly from real player stats
    val leftRibbon = remember(profile.wins, profile.matchesPlayed, profile.level) {
        when {
            profile.wins >= 10L -> "BOOYAH MASTER"
            profile.matchesPlayed >= 15L -> "VETERANO T1"
            profile.level >= 5L -> "ELITE SOLARIS"
            else -> "INICIANTE T1"
        }
    }
    val rightRibbon = remember(profile.eliminations, kdRatio) {
        when {
            kdRatio >= 3.0f && profile.eliminations >= 15L -> "MIRA DE OURO"
            profile.eliminations >= 25L -> "CAÇADOR APEX"
            profile.eliminations >= 5L -> "ATIRADOR T1"
            else -> "SOBREVIVENTE"
        }
    }

    val copyUid: () -> Unit = {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("Player UID", numericId))
        onShowToast("UID $numericId copiado!")
    }

    // Transparent root so the live 3D hangar + hero character show behind left-of-center!
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("player_profile_screen")
    ) {
        val availW = maxWidth
        val availH = maxHeight
        val isCompact = rm.isCompactHeight || availH < 410.dp
        val railWidth = (availW * 0.145f).coerceIn(96.dp, 134.dp)
        val cardWidth = (availW * 0.44f).coerceIn(256.dp, 368.dp)

        // Subtle atmospheric edge vignettes (center stays completely open for the 3D hero)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xAA080B18),
                        0.18f to Color(0x28080B18),
                        0.50f to Color.Transparent,
                        0.66f to Color(0x44080B18),
                        1.0f to Color(0xBB080B18)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(
                    Brush.verticalGradient(listOf(Color(0xCC0A0D1C), Color.Transparent))
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = if (rm.isCompactWidth) 6.dp else 10.dp, vertical = 4.dp)
        ) {
            // === TOP BAR ===
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isCompact) 44.dp else 48.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Mini player corner tag (mirrors reference top-left strip)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xCC121629))
                            .border(0.8.dp, Color(0x33FFFFFF), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column {
                            Text(
                                text = profile.displayName,
                                fontFamily = BarlowCondensedFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Lv. ${profile.level}",
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldBright
                            )
                        }
                    }

                    // Coins pill
                    TopCurrencyPill(
                        icon = Icons.Filled.MonetizationOn,
                        iconTint = GoldBright,
                        value = "${profile.coins}",
                        contentDesc = "Ouro"
                    )
                    // Gems pill
                    TopCurrencyPill(
                        icon = Icons.Filled.Diamond,
                        iconTint = CyberCyan,
                        value = "${profile.gems}",
                        contentDesc = "Diamantes"
                    )
                    if (!rm.isCompactWidth) {
                        RankEmblemCanvas(
                            primary = tierColor,
                            secondary = tierSecondary,
                            division = rankStatus.divisionLabel,
                            tierIndex = tierIdx,
                            sizeDp = 28.dp
                        )
                    }
                }

                // Right title + Back button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "PERFIL",
                        fontFamily = BarlowCondensedFont,
                        fontSize = if (isCompact) 18.sp else 21.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 1.2.sp,
                        color = Color.White
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("profile_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar ao lobby",
                            tint = Color.White
                        )
                    }
                }
            }

            // === MAIN STAGE: LEFT RAIL | LIVE 3D HERO | QUICK ACTIONS | RIGHT GLASS CARD ===
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT VERTICAL NAVIGATION RAIL (angled gold active tab)
                Column(
                    modifier = Modifier
                        .width(railWidth)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(if (isCompact) 5.dp else 7.dp)
                ) {
                    Spacer(Modifier.height(if (isCompact) 4.dp else 10.dp))
                    ProfileRailTab(
                        label = "VISÃO GERAL",
                        selected = activeTab == 0,
                        compact = isCompact,
                        testTag = "profile_tab_overview",
                        onClick = { activeTab = 0 }
                    )
                    ProfileRailTab(
                        label = "ESTATÍSTICAS",
                        selected = activeTab == 1,
                        compact = isCompact,
                        testTag = "profile_tab_stats",
                        onClick = { activeTab = 1 }
                    )
                    ProfileRailTab(
                        label = "LOADOUT",
                        selected = activeTab == 2,
                        compact = isCompact,
                        testTag = "profile_tab_loadout",
                        onClick = { activeTab = 2 }
                    )
                    Spacer(Modifier.weight(1f))
                    // Subtle rank pill tucked at bottom of left rail
                    Surface(
                        color = Color(0xBB101426),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(0.8.dp, tierColor.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onOpenRanked)
                            .testTag("profile_rail_rank_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            RankEmblemCanvas(
                                primary = tierColor,
                                secondary = tierSecondary,
                                division = rankStatus.divisionLabel,
                                tierIndex = tierIdx,
                                sizeDp = 22.dp
                            )
                            Text(
                                text = rankStatus.tier.name.uppercase(),
                                fontFamily = BarlowCondensedFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tierColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // OPEN 3D HERO STAGE (touches pass straight through to WebView for drag rotation!)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    // Subtle floating rank crest next to hero shoulder (just like the reference)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 6.dp, top = if (isCompact) 4.dp else 10.dp)
                    ) {
                        RankEmblemCanvas(
                            primary = tierColor,
                            secondary = tierSecondary,
                            division = rankStatus.divisionLabel,
                            tierIndex = tierIdx,
                            sizeDp = if (isCompact) 28.dp else 34.dp
                        )
                    }

                    // Bottom-right vertical quick-action strip nestled directly left of the profile card
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 6.dp, bottom = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        QuickActionButton(
                            icon = Icons.Filled.Edit,
                            desc = "Editar apelido",
                            highlighted = true,
                            testTag = "profile_edit_nick_button",
                            onClick = onEditNickname
                        )
                        QuickActionButton(
                            icon = Icons.Filled.ContentCopy,
                            desc = "Copiar UID",
                            testTag = "profile_quick_copy_uid",
                            onClick = copyUid
                        )
                        QuickActionButton(
                            icon = Icons.Filled.Refresh,
                            desc = "Centralizar personagem 3D",
                            testTag = "profile_reset_rotation_button",
                            onClick = onResetRotation
                        )
                        QuickActionButton(
                            icon = Icons.Filled.Backpack,
                            desc = "Abrir Cofre",
                            testTag = "profile_quick_vault_button",
                            onClick = onOpenVault
                        )
                    }
                }

                // RIGHT TRANSLUCENT DARK GLASS PROFILE CARD
                Box(
                    modifier = Modifier
                        .width(cardWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 6.dp, bottomStart = 8.dp, bottomEnd = 6.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xE816192C), GlassCardBg, Color(0xF00D1020))
                            )
                        )
                        .border(1.dp, Color(0x38FFFFFF), RoundedCornerShape(topStart = 8.dp, topEnd = 6.dp, bottomStart = 8.dp, bottomEnd = 6.dp))
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // 1. TOP BRAND STRIP (LAST STAND | RANK TITLE | GEAR)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xE00A0D18))
                                .padding(start = 10.dp, end = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "LAST STAND",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    letterSpacing = 0.8.sp,
                                    color = Color.White
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(GoldBright)
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "BR",
                                        fontFamily = JetBrainsMonoFont,
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF0A0D18)
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = rankStatus.fullTitle.uppercase(),
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE2E8F0),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                IconButton(
                                    onClick = onOpenVault,
                                    modifier = Modifier.testTag("profile_card_gear_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = "Abrir Cofre",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // 2. GOLD-BORDERED IDENTITY BANNER (Avatar + Lv.XX | Name + 👍 Likes)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(GoldBright, Color(0xFFFDE047), GoldMid)
                                    )
                                )
                                .padding(start = 8.dp, top = 6.dp, bottom = 6.dp, end = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Square Avatar with dark border & Lv. XX tag
                                Box(
                                    modifier = Modifier
                                        .size(if (isCompact) 54.dp else 62.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF141826))
                                        .border(1.5.dp, Color(0xFF0F172A), RoundedCornerShape(4.dp))
                                ) {
                                    val charRes = characterDrawableRes(profile.selectedCharacterId)
                                    if (charRes != null) {
                                        Image(
                                            painter = painterResource(id = charRes),
                                            contentDescription = charDef.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        CharacterSkinThumb(
                                            primary = charAccentColor,
                                            secondary = charPrimaryColor,
                                            modifier = Modifier.fillMaxSize().padding(2.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .background(Color(0xDD0A0D18))
                                            .padding(vertical = 1.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Lv. ${profile.level}",
                                            fontFamily = JetBrainsMonoFont,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = GoldBright
                                        )
                                    }
                                }

                                // Crisp white/silver slanted-feel nameplate with Name, Subtitle, & Clickable Likes
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 2.dp, bottomEnd = 2.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFFE8ECF4), Color(0xFFD6DCE8))
                                            )
                                        )
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        Text(
                                            text = profile.displayName,
                                            fontFamily = BarlowCondensedFont,
                                            fontSize = if (isCompact) 16.sp else 18.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF0F172A),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${charDef.name} • Ilha Solaris",
                                            fontFamily = RajdhaniFont,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF334155),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        // Mini badge icons row
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Filled.Shield, contentDescription = null, tint = Color(0xFF475569), modifier = Modifier.size(11.dp))
                                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(11.dp))
                                            Text(
                                                text = "RP ${rankStatus.currentRp}",
                                                fontFamily = JetBrainsMonoFont,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1E293B)
                                            )
                                        }
                                    }

                                    // Clickable 👍 Like counter with bounce
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (likedBySelf) Color(0x33DC2626) else Color(0x14000000))
                                            .clickable {
                                                onLikeProfile()
                                                justLiked = true
                                            }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                            .testTag("profile_like_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            modifier = Modifier.scale(likeScale),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ThumbUp,
                                                contentDescription = "Curtir perfil",
                                                tint = if (likedBySelf) Color(0xFFDC2626) else Color(0xFF1E293B),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "$profileLikes",
                                                fontFamily = BarlowCondensedFont,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFF0F172A)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 3. DARK UID + COPY BAR
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xD825293A))
                                .padding(start = 10.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "T1 • NÍVEL ${profile.level}",
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldBright
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(onClick = copyUid)
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .testTag("profile_copy_id_button")
                            ) {
                                Text(
                                    text = "UID: $numericId",
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE2E8F0)
                                )
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copiar UID",
                                    tint = Color(0xFFCBD5E1),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        // 4. MODE HEADER STRIP + 3-BADGE ROW
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(ModeBannerShape)
                                    .background(Color(0xD82D3248))
                                    .minimumInteractiveComponentSize()
                                    .clickable(onClick = onOpenRanked)
                                    .padding(start = 8.dp, end = 22.dp, top = 4.dp, bottom = 4.dp)
                                    .testTag("profile_mode_ranked_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SwapHoriz,
                                    contentDescription = null,
                                    tint = Color(0xFFE2E8F0),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "BATTLE ROYALE • RANQUEADA",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontStyle = FontStyle.Italic,
                                    color = Color.White
                                )
                            }
                        }

                        // 3 Centered Emblem Badges (Rank + Elite Pass + Combat Role)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = if (isCompact) 4.dp else 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Badge 1: Season Rank Tier + Stars
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(onClick = onOpenRanked)
                            ) {
                                RankEmblemCanvas(
                                    primary = tierColor,
                                    secondary = tierSecondary,
                                    division = rankStatus.divisionLabel,
                                    tierIndex = tierIdx,
                                    sizeDp = if (isCompact) 32.dp else 38.dp
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                                    repeat(3) { i ->
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = if (i <= tierIdx.coerceAtMost(2)) GoldBright else Color(0xFF475569),
                                            modifier = Modifier.size(9.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "T1",
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFCBD5E1)
                                )
                            }

                            // Badge 2: Elite Pass / Level Emblem
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(onClick = onOpenElitePass)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (isCompact) 34.dp else 40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                if (hasElitePass) listOf(Color(0xFFB45309), Color(0xFFDC2626))
                                                else listOf(Color(0xFF334155), Color(0xFF1E293B))
                                            )
                                        )
                                        .border(1.2.dp, if (hasElitePass) GoldBright else Color(0x66FFFFFF), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WorkspacePremium,
                                        contentDescription = "Passe de Elite",
                                        tint = if (hasElitePass) GoldBright else Color(0xFFCBD5E1),
                                        modifier = Modifier.size(if (isCompact) 20.dp else 24.dp)
                                    )
                                }
                                Text(
                                    text = if (hasElitePass) "ELITE NV.$passLevel" else "PASSE NV.$passLevel",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (hasElitePass) GoldBright else Color(0xFFCBD5E1),
                                    textAlign = TextAlign.Center
                                )
                            }

                            // Badge 3: Combat Role / K/D
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { activeTab = 1 }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (isCompact) 34.dp else 40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            Brush.verticalGradient(listOf(Color(0xFF6D28D9), Color(0xFF312E81)))
                                        )
                                        .border(1.2.dp, Color(0xFFA78BFA), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = "Desempenho K/D",
                                        tint = Color(0xFFFDE047),
                                        modifier = Modifier.size(if (isCompact) 20.dp else 24.dp)
                                    )
                                }
                                Text(
                                    text = "K/D $kdText",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                        }

                        // Subtle divider
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp)
                                .height(0.8.dp)
                                .background(Color(0x28FFFFFF))
                        )

                        // 5. MIDDLE DYNAMIC AREA (switches cleanly with left rail tab!)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            when (activeTab) {
                                0 -> {
                                    // Bio / Battle Signature (like screenshot center text)
                                    Text(
                                        text = "DOMINE A ILHA SOLARIS.\nLUTE ATÉ O ÚLTIMO SOBREVIVENTE.",
                                        fontFamily = BarlowCondensedFont,
                                        fontSize = if (isCompact) 12.sp else 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp,
                                        color = Color(0xFFE2E8F0),
                                        lineHeight = 16.sp
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MiniMetricTile("PARTIDAS", "${profile.matchesPlayed}", CyberCyan, Modifier.weight(1f))
                                        MiniMetricTile("BOOYAHS", "${profile.wins}", GoldBright, Modifier.weight(1f))
                                        MiniMetricTile("ABATES", "${profile.eliminations}", Color(0xFFF87171), Modifier.weight(1f))
                                    }
                                    // XP Progress strip
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "XP NÍVEL ${profile.level}",
                                                fontFamily = JetBrainsMonoFont,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GoldBright
                                            )
                                            Text(
                                                text = "${profile.xp % 1000L} / 1000",
                                                fontFamily = JetBrainsMonoFont,
                                                fontSize = 8.sp,
                                                color = TextSecondary
                                            )
                                        }
                                        TacticalSegmentedProgressBar(
                                            progress = ((profile.xp % 1000L) / 1000f).coerceIn(0.05f, 1f),
                                            fillColor = GoldBright,
                                            trackColor = Color(0xFF1E293B),
                                            segments = 10,
                                            heightDp = 5.dp
                                        )
                                    }
                                }
                                1 -> {
                                    // Detailed 2x3 Stats Grid
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ProfileStatTile("PARTIDAS", "${profile.matchesPlayed}", Icons.Filled.SportsEsports, CyberCyan, Modifier.weight(1f))
                                        ProfileStatTile("BOOYAHS", "${profile.wins}", Icons.Filled.EmojiEvents, GoldBright, Modifier.weight(1f))
                                        ProfileStatTile("ABATES", "${profile.eliminations}", Icons.Filled.Shield, Color(0xFFF87171), Modifier.weight(1f))
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ProfileStatTile("K/D", kdText, Icons.Filled.Person, EmeraldReady, Modifier.weight(1f))
                                        ProfileStatTile("VITÓRIAS", winRate, Icons.Filled.WorkspacePremium, SunsetGold, Modifier.weight(1f))
                                        ProfileStatTile("CURTIDAS", "$profileLikes", Icons.Filled.ThumbUp, Color(0xFFFB7185), Modifier.weight(1f))
                                    }
                                }
                                else -> {
                                    // Loadout 2x2 Slots + Open Vault button
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        val charThumb = characterDrawableRes(profile.selectedCharacterId)
                                        EquippedCompactCard(
                                            label = "HERÓI",
                                            title = charDef.name,
                                            imageRes = charThumb,
                                            accent = CyberCyan,
                                            cropImage = true,
                                            modifier = Modifier.weight(1f),
                                            customPreview = if (charThumb == null) {
                                                {
                                                    CharacterSkinThumb(
                                                        primary = charAccentColor,
                                                        secondary = charPrimaryColor,
                                                        modifier = Modifier.fillMaxSize().padding(3.dp)
                                                    )
                                                }
                                            } else null,
                                            onClick = onOpenVault
                                        )
                                        EquippedCompactCard(
                                            label = "ARMA",
                                            title = weaponSkinLabel,
                                            imageRes = null,
                                            accent = GoldBright,
                                            modifier = Modifier.weight(1f),
                                            customPreview = {
                                                WeaponSkinThumb(
                                                    skinId = profile.selectedWeaponSkinId,
                                                    primary = weaponSkinColor,
                                                    secondary = Color(0xFF0F172A),
                                                    modifier = Modifier.fillMaxSize().padding(3.dp)
                                                )
                                            },
                                            onClick = onOpenVault
                                        )
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        EquippedCompactCard(
                                            label = "MOCHILA",
                                            title = packDef?.name ?: "Militar",
                                            imageRes = backpackDrawableRes(vaultLoadout.backpackId),
                                            accent = EmeraldReady,
                                            modifier = Modifier.weight(1f),
                                            onClick = onOpenVault
                                        )
                                        EquippedCompactCard(
                                            label = "GELO",
                                            title = glooDef?.name ?: "Glacial",
                                            imageRes = glooSkinDrawableRes(selectedGlooSkinId),
                                            accent = Color(0xFF38BDF8),
                                            modifier = Modifier.weight(1f),
                                            onClick = onOpenVault
                                        )
                                    }
                                    Surface(
                                        color = GoldBright,
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .clickable(onClick = onOpenVault)
                                            .testTag("profile_open_vault_button")
                                    ) {
                                        Text(
                                            text = "ABRIR COFRE",
                                            fontFamily = BarlowCondensedFont,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            letterSpacing = 0.8.sp,
                                            color = Color(0xFF0A0D18),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 6. BOTTOM TWO ANGLED RED/GOLD RIBBON BADGES (signature reference footer!)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AchievementRibbonBadge(
                                text = leftRibbon,
                                modifier = Modifier.weight(1f)
                            )
                            AchievementRibbonBadge(
                                text = rightRibbon,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopCurrencyPill(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    contentDesc: String
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xB80E1222))
            .border(0.8.dp, Color(0x28FFFFFF), RoundedCornerShape(4.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = iconTint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFont,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
private fun ProfileRailTab(
    label: String,
    selected: Boolean,
    compact: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(if (selected) 1f else 0.92f)
            .minimumInteractiveComponentSize()
            .clip(if (selected) AngledTabShape else RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
            .background(
                if (selected) Brush.horizontalGradient(listOf(GoldBright, GoldMid))
                else Brush.horizontalGradient(listOf(GlassRailBg, Color(0x88101428)))
            )
            .border(
                width = if (selected) 1.dp else 0.6.dp,
                color = if (selected) Color(0xFFFEF08A) else Color(0x28FFFFFF),
                shape = if (selected) AngledTabShape else RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = if (compact) 8.dp else 11.dp)
            .testTag(testTag),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = label,
            fontFamily = BarlowCondensedFont,
            fontSize = if (compact) 11.sp else 12.5.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp,
            color = if (selected) Color(0xFF0A0D18) else Color(0xFFDDE3F0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    desc: String,
    highlighted: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = if (highlighted) Color(0xD93B3219) else GlassStripBg,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) GoldBright.copy(alpha = 0.8f) else Color(0x33FFFFFF)
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = desc,
                tint = if (highlighted) GoldBright else Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun MiniMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(5.dp))
            .background(Color(0xBB0A0E1B))
            .border(0.7.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(5.dp))
            .padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFont,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 1
        )
        Text(
            text = label,
            fontFamily = BarlowCondensedFont,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1
        )
    }
}

@Composable
private fun ProfileStatTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xCC0A0E1B))
            .border(0.8.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(6.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFont,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 1
        )
        Text(
            text = label,
            fontFamily = BarlowCondensedFont,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun EquippedCompactCard(
    label: String,
    title: String,
    imageRes: Int?,
    accent: Color,
    modifier: Modifier = Modifier,
    cropImage: Boolean = false,
    customPreview: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Surface(
        color = Color(0xCC0A0E1B),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.48f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.22f), Color(0xFF060912)))),
                contentAlignment = Alignment.Center
            ) {
                when {
                    customPreview != null -> customPreview()
                    imageRes != null -> Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = title,
                        contentScale = if (cropImage) ContentScale.Crop else ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(if (cropImage) 0.dp else 2.dp)
                    )
                    else -> Icon(Icons.Filled.Backpack, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontFamily = JetBrainsMonoFont,
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1
                )
                Text(
                    text = title,
                    fontFamily = BarlowCondensedFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AchievementRibbonBadge(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(26.dp)
            .clip(RibbonBadgeShape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF7F1D1D), Color(0xFFDC2626), Color(0xFFF97316), Color(0xFFDC2626), Color(0xFF7F1D1D))
                )
            )
            .border(1.dp, GoldBright.copy(alpha = 0.9f), RibbonBadgeShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = BarlowCondensedFont,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.6.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
    }
}
