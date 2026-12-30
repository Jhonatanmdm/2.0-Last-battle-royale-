package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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

/** Deterministic 9-digit numeric ID for player profile and post-match screens (Free Fire style). */
internal fun computeNumericPlayerId(uid: String, callsign: String): String {
    val seed = "${uid}|${callsign}".ifBlank { "SOLARIS" }
    var h = 1125899906842597L
    for (ch in seed) {
        h = 31L * h + ch.code.toLong()
    }
    val positive = abs(h % 899_999_999L) + 100_000_000L
    return positive.toString()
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
    val hasElitePass = ElitePassCatalog.UNLOCK_KEY in profile.ownedSkinIds
    val passBadges = remember(profile.matchesPlayed, profile.wins, profile.eliminations) {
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

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Visão Geral, 1 = Cosméticos
    var justLiked by remember { mutableStateOf(false) }
    val likeScale by animateFloatAsState(
        targetValue = if (justLiked) 1.24f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "profile_like_bounce"
    )
    LaunchedEffect(justLiked) {
        if (justLiked) {
            delay(220L)
            justLiked = false
        }
    }

    val kd = remember(profile.matchesPlayed, profile.wins, profile.eliminations) {
        val deaths = (profile.matchesPlayed - profile.wins).coerceAtLeast(1L)
        if (profile.matchesPlayed == 0L) "0.00" else String.format("%.2f", profile.eliminations.toFloat() / deaths.toFloat())
    }
    val winRate = remember(profile.matchesPlayed, profile.wins) {
        if (profile.matchesPlayed == 0L) "0%" else "${((profile.wins * 100L) / profile.matchesPlayed)}%"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xD80A2550), Color(0xCC103468), Color(0xE0071B3B))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = if (rm.isCompactWidth) 10.dp else 16.dp, vertical = 10.dp)
            .testTag("player_profile_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // TOP BAR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                        IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar ao lobby", tint = TextPrimary)
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "PERFIL",
                            fontFamily = BarlowCondensedFont,
                            fontSize = rm.sp(22f),
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 1.sp,
                            color = TacticalGoldBright
                        )
                        Text(
                            text = "${profile.callsign}  •  ID $numericId",
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 9.5.sp,
                            color = CyberCyan
                        )
                    }
                }

                // Compact likes button + segmented tab group
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(TacticalChamferSm)
                            .clickable {
                                onLikeProfile()
                                justLiked = true
                            }
                            .testTag("profile_like_button")
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawChamferPlate(
                                cutPx = 7f,
                                topColor = if (likedBySelf) Color(0xFF4C0519) else TacticalCarbonTop,
                                bottomColor = if (likedBySelf) Color(0xFF280410) else TacticalCarbonBottom,
                                borderColor = if (likedBySelf) Color(0xFFFB7185) else TacticalGoldMid.copy(alpha = 0.85f),
                                strokePx = 1.6f,
                                cornerAccent = if (likedBySelf) Color(0xFFFDA4AF) else TacticalGoldBright
                            )
                        }
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .scale(likeScale),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ThumbUp,
                                contentDescription = "Curtir perfil",
                                tint = if (likedBySelf) Color(0xFFFB7185) else TacticalGoldBright,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "$profileLikes",
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = if (likedBySelf) "CURTIDO" else "CURTIR",
                                fontFamily = BarlowCondensedFont,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (likedBySelf) Color(0xFFFDA4AF) else TacticalGoldBright
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(TacticalChamferSm)
                            .background(Color(0xAA081120))
                            .border(1.dp, TacticalSteelBorder, TacticalChamferSm)
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        ProfileTabChip("RESUMO", activeTab == 0) { activeTab = 0 }
                        ProfileTabChip("EQUIPADO", activeTab == 1) { activeTab = 1 }
                    }
                }
            }

            // MAIN SPLIT CONTENT
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // LEFT: Player identity hero card
                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxHeight()
                        .clip(TacticalChamferLg)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawChamferPlate(
                            cutPx = 12f,
                            topColor = Color(0xF0101D34),
                            bottomColor = Color(0xF5070D19),
                            borderColor = TacticalGoldMid.copy(alpha = 0.72f),
                            strokePx = 1.8f,
                            cornerAccent = TacticalGoldBright
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Header: Logo/Char portrait + Name + Edit + Copy ID
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(TacticalChamferSm)
                                    .background(Brush.verticalGradient(listOf(charAccentColor.copy(alpha = 0.25f), charPrimaryColor)))
                                    .border(1.8.dp, TacticalGoldBright, TacticalChamferSm)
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
                                        modifier = Modifier.fillMaxSize().padding(3.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = profile.displayName,
                                        fontFamily = BarlowCondensedFont,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0x33FACC15))
                                            .border(1.dp, TacticalGoldMid, RoundedCornerShape(6.dp))
                                            .clickable(onClick = onEditNickname)
                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                            .testTag("profile_edit_nick_button")
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Editar nick", tint = TacticalGoldBright, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Color(0xFF0B1424))
                                        .border(1.dp, TacticalSteelBorder, RoundedCornerShape(5.dp))
                                        .clickable {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            cm?.setPrimaryClip(ClipData.newPlainText("Player ID", numericId))
                                            onShowToast("ID $numericId copiado!")
                                        }
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                        .testTag("profile_copy_id_button")
                                ) {
                                    Text("ID: $numericId", fontFamily = JetBrainsMonoFont, fontSize = 10.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copiar ID", tint = CyberCyan, modifier = Modifier.size(12.dp))
                                }
                                Text(
                                    text = "Personagem: ${charDef.name}",
                                    fontFamily = RajdhaniFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }

                        // Level & XP Bar
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("NÍVEL ${profile.level}", fontFamily = BarlowCondensedFont, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = TacticalGoldBright)
                                Text("${profile.xp % 1000L} / 1000 XP", fontFamily = JetBrainsMonoFont, fontSize = 9.5.sp, color = TextSecondary)
                            }
                            TacticalSegmentedProgressBar(
                                progress = ((profile.xp % 1000L) / 1000f).coerceIn(0.05f, 1f),
                                fillColor = TacticalGoldBright,
                                trackColor = Color(0xFF1E293B),
                                segments = 14,
                                heightDp = 7.dp
                            )
                        }

                        // Patente Card (clickable -> opens Ranked)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(TacticalChamferSm)
                                .background(Color(0xFF0A1426))
                                .border(1.3.dp, tierColor.copy(alpha = 0.78f), TacticalChamferSm)
                                .clickable(onClick = onOpenRanked)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RankEmblemCanvas(
                                primary = tierColor,
                                secondary = tierSecondary,
                                division = rankStatus.divisionLabel,
                                tierIndex = RankedCatalog.tiers.indexOf(rankStatus.tier),
                                sizeDp = 44.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("PATENTE RANQUEADA", fontFamily = JetBrainsMonoFont, fontSize = 8.5.sp, color = CyberCyan, fontWeight = FontWeight.Bold)
                                Text(rankStatus.fullTitle.uppercase(), fontFamily = BarlowCondensedFont, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = tierColor)
                                Text("${rankStatus.currentRp} RP • Temporada 1", fontFamily = RajdhaniFont, fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
                            }
                            Text("VER »", fontFamily = BarlowCondensedFont, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tierColor)
                        }

                        // Passe de Elite Badge Card (clickable -> opens Elite Pass)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(TacticalChamferSm)
                                .background(if (hasElitePass) Color(0x33FACC15) else Color(0xFF0A1426))
                                .border(1.3.dp, if (hasElitePass) TacticalGoldBright else TacticalSteelBorder, TacticalChamferSm)
                                .clickable(onClick = onOpenElitePass)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WorkspacePremium,
                                contentDescription = null,
                                tint = if (hasElitePass) TacticalGoldBright else TextSecondary,
                                modifier = Modifier.size(30.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (hasElitePass) "PASSE DE ELITE ATIVO" else "PASSE GRÁTIS • TEMPORADA 1",
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (hasElitePass) TacticalGoldBright else TextSecondary
                                )
                                Text(
                                    text = "Nível $passLevel • $passBadges Emblemas",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = if (hasElitePass) "RESGATAR »" else "ATIVAR »",
                                fontFamily = BarlowCondensedFont,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasElitePass) TacticalGoldBright else CyberCyan
                            )
                        }
                    }
                }

                // RIGHT: Overview stats OR Equipped cosmetics showcase
                Box(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxHeight()
                        .clip(TacticalChamferLg)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawChamferPlate(
                            cutPx = 12f,
                            topColor = Color(0xF00B1528),
                            bottomColor = Color(0xF5060B16),
                            borderColor = TacticalSteelBorder,
                            strokePx = 1.6f
                        )
                    }
                    if (activeTab == 0) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "ESTATÍSTICAS DE COMBATE",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TacticalGoldBright
                                )
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Filled.Favorite, null, tint = Color(0xFFFB7185), modifier = Modifier.size(14.dp))
                                    Text("$profileLikes Likes", fontFamily = JetBrainsMonoFont, fontSize = 10.sp, color = Color(0xFFFDA4AF), fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ProfileStatBox("PARTIDAS", "${profile.matchesPlayed}", Icons.Filled.SportsEsports, CyberCyan, Modifier.weight(1f))
                                ProfileStatBox("BOOYAHS", "${profile.wins}", Icons.Filled.EmojiEvents, TacticalGoldBright, Modifier.weight(1f))
                                ProfileStatBox("ABATES", "${profile.eliminations}", Icons.Filled.Shield, Color(0xFFF87171), Modifier.weight(1f))
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ProfileStatBox("TAXA K/D", kd, Icons.Filled.Person, EmeraldReady, Modifier.weight(1f))
                                ProfileStatBox("VITÓRIAS %", winRate, Icons.Filled.WorkspacePremium, SunsetGold, Modifier.weight(1f))
                                ProfileStatBox("CURTIDAS", "$profileLikes", Icons.Filled.ThumbUp, Color(0xFFFB7185), Modifier.weight(1f))
                            }

                            // Equipped quick preview row (real character, weapon skin, backpack & gloo!)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "DESTAQUES EQUIPADOS",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "VER COFRE »",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable(onClick = onOpenVault)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val charThumbRes = characterDrawableRes(profile.selectedCharacterId)
                                EquippedMiniSlot(
                                    label = "HERÓI",
                                    title = charDef.name,
                                    imageRes = charThumbRes,
                                    accent = CyberCyan,
                                    cropImage = true,
                                    modifier = Modifier.weight(1f),
                                    customPreview = if (charThumbRes == null) {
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
                                EquippedMiniSlot(
                                    label = "ARMA",
                                    title = weaponSkinLabel,
                                    imageRes = null,
                                    accent = SunsetGold,
                                    modifier = Modifier.weight(1f),
                                    customPreview = {
                                        WeaponSkinThumb(
                                            skinId = profile.selectedWeaponSkinId,
                                            primary = weaponSkinColor,
                                            secondary = Color(0xFF0F172A),
                                            modifier = Modifier.fillMaxSize().padding(4.dp)
                                        )
                                    },
                                    onClick = onOpenVault
                                )
                                EquippedMiniSlot(
                                    label = "MOCHILA",
                                    title = packDef?.name ?: "Militar",
                                    imageRes = backpackDrawableRes(vaultLoadout.backpackId),
                                    accent = TacticalGoldBright,
                                    modifier = Modifier.weight(1f),
                                    onClick = onOpenVault
                                )
                                EquippedMiniSlot(
                                    label = "GELO",
                                    title = glooDef?.name ?: "Glacial",
                                    imageRes = glooSkinDrawableRes(selectedGlooSkinId),
                                    accent = Color(0xFF38BDF8),
                                    modifier = Modifier.weight(1f),
                                    onClick = onOpenVault
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "ARSENAL & COSMÉTICOS EQUIPADOS",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TacticalGoldBright
                                )
                                Text(
                                    text = "ABRIR COFRE »",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable(onClick = onOpenVault)
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                        .testTag("profile_open_vault_button")
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                val charRes2 = characterDrawableRes(profile.selectedCharacterId)
                                EquippedMiniSlot(
                                    label = "PERSONAGEM ATIVO",
                                    title = charDef.name,
                                    imageRes = charRes2,
                                    accent = CyberCyan,
                                    cropImage = true,
                                    modifier = Modifier.weight(1f),
                                    tall = true,
                                    customPreview = if (charRes2 == null) {
                                        {
                                            CharacterSkinThumb(
                                                primary = charAccentColor,
                                                secondary = charPrimaryColor,
                                                modifier = Modifier.fillMaxSize().padding(6.dp)
                                            )
                                        }
                                    } else null,
                                    onClick = onOpenVault
                                )
                                EquippedMiniSlot(
                                    label = "MOCHILA EQUIPADA",
                                    title = packDef?.name ?: "Mochila Militar",
                                    imageRes = backpackDrawableRes(vaultLoadout.backpackId),
                                    accent = Color(0xFFEC4899),
                                    modifier = Modifier.weight(1f),
                                    tall = true,
                                    onClick = onOpenVault
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                EquippedMiniSlot(
                                    label = "SKIN DE ARMA",
                                    title = weaponSkinLabel,
                                    imageRes = null,
                                    accent = SunsetGold,
                                    modifier = Modifier.weight(1f),
                                    tall = true,
                                    customPreview = {
                                        WeaponSkinThumb(
                                            skinId = profile.selectedWeaponSkinId,
                                            primary = weaponSkinColor,
                                            secondary = Color(0xFF0F172A),
                                            modifier = Modifier.fillMaxSize().padding(6.dp)
                                        )
                                    },
                                    onClick = onOpenVault
                                )
                                EquippedMiniSlot(
                                    label = "PAREDE DE GELO",
                                    title = glooDef?.name ?: "Gelo Glacial",
                                    imageRes = glooSkinDrawableRes(selectedGlooSkinId),
                                    accent = CyberCyan,
                                    modifier = Modifier.weight(1f),
                                    tall = true,
                                    onClick = onOpenVault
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
private fun ProfileTabChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(TacticalChamferSm)
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawChamferPlate(
                cutPx = 6f,
                topColor = if (selected) TacticalGoldBright else TacticalCarbonTop,
                bottomColor = if (selected) TacticalGoldMid else TacticalCarbonBottom,
                borderColor = if (selected) TacticalGoldDeep else TacticalSteelBorder,
                strokePx = 1.4f
            )
        }
        Text(
            text = label,
            fontFamily = BarlowCondensedFont,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) TacticalGoldInk else TextSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun ProfileStatBox(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.clip(TacticalChamferSm)) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawChamferPlate(
                cutPx = 6f,
                topColor = TacticalCarbonTop,
                bottomColor = TacticalCarbonBottom,
                borderColor = accent.copy(alpha = 0.55f),
                strokePx = 1.4f
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(16.dp))
            Text(value, fontFamily = JetBrainsMonoFont, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(label, fontFamily = BarlowCondensedFont, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = TextSecondary, maxLines = 1)
        }
    }
}

@Composable
private fun EquippedMiniSlot(
    label: String,
    title: String,
    imageRes: Int?,
    accent: Color,
    modifier: Modifier = Modifier,
    tall: Boolean = false,
    cropImage: Boolean = false,
    customPreview: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(TacticalChamferSm)
            .background(Color(0xFF0A1426))
            .border(1.2.dp, accent.copy(alpha = 0.65f), TacticalChamferSm)
            .clickable(onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (tall) 82.dp else 52.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.22f), Color(0xFF050B16)))),
            contentAlignment = Alignment.Center
        ) {
            when {
                customPreview != null -> customPreview()
                imageRes != null -> Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    contentScale = if (cropImage) ContentScale.Crop else ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(if (cropImage) 0.dp else 4.dp)
                )
                else -> Icon(Icons.Filled.Backpack, contentDescription = title, tint = accent, modifier = Modifier.size(26.dp))
            }
        }
        Text(label, fontFamily = JetBrainsMonoFont, fontSize = 7.5.sp, color = accent, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(title, fontFamily = BarlowCondensedFont, fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
