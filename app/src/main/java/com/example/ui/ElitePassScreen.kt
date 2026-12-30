package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ElitePassCatalog
import com.example.data.ElitePassReward
import com.example.data.ElitePassTierDef
import com.example.data.UserProfile
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.HudStartAmber
import com.example.ui.theme.HudStartYellow
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private data class RewardPalette(val primary: Color, val secondary: Color, val label: String)

private fun rarityAccentColor(rarity: String): Color = when (rarity) {
    "LENDÁRIO" -> HudStartYellow
    "ÉPICO" -> Color(0xFFC084FC)
    "RARO" -> CyberCyan
    else -> Color(0xFF94A3B8)
}

private fun rewardVisualPalette(reward: ElitePassReward): RewardPalette = when (reward.grantItemId) {
    "skin_solar_amber" -> RewardPalette(Color(0xFFF59E0B), Color(0xFF451A03), "RIFLE SOLAR")
    "skin_cyber_cyan" -> RewardPalette(Color(0xFF22D3EE), Color(0xFF082F49), "HOLO CIANO")
    "skin_neon_violet" -> RewardPalette(Color(0xFFA855F7), Color(0xFF2E1065), "NEON VIOLETA")
    "skin_crimson_apex" -> RewardPalette(Color(0xFFEF4444), Color(0xFF450A0A), "APEX RUBRO")
    "skin_royal_gold" -> RewardPalette(Color(0xFFFACC15), Color(0xFF422006), "OURO REAL")
    "pack_cyber_jetpack" -> RewardPalette(Color(0xFF22D3EE), Color(0xFF0F172A), "JETPACK CYBER")
    "pack_katana_shield" -> RewardPalette(Color(0xFFEF4444), Color(0xFF1E293B), "ESCUDO KATANA")
    "offer_gloo_ice" -> RewardPalette(Color(0xFF67E8F9), Color(0xFF0C4A6E), "GELO 3D")
    else -> when (reward.iconType) {
        "COIN" -> RewardPalette(SunsetGold, Color(0xFF422006), "${reward.coins} OURO")
        "GEM" -> RewardPalette(CyberCyan, Color(0xFF083344), "${reward.gems} GEMAS")
        else -> RewardPalette(Color(0xFFA855F7), Color(0xFF1E1B4B), reward.subtitle)
    }
}

private fun rewardArtDrawableRes(reward: ElitePassReward): Int? = when (reward.grantItemId) {
    "skin_solar_amber" -> R.drawable.img_wskin_solar_amber
    "skin_cyber_cyan" -> R.drawable.img_wskin_cyber_pulse
    "skin_neon_violet" -> R.drawable.img_wskin_neon_violet
    "skin_crimson_apex" -> R.drawable.img_wskin_inferno_lava
    "skin_royal_gold" -> R.drawable.img_wskin_royal_gold
    "pack_cyber_jetpack" -> R.drawable.img_pack_cyber_jetpack
    "pack_katana_shield" -> R.drawable.img_pack_katana_shield
    "offer_gloo_ice" -> R.drawable.img_item_gloo_default
    else -> null
}

@Composable
fun ElitePassScreen(
    profile: UserProfile,
    onUnlockElite: () -> Unit,
    onClaimTier: (ElitePassTierDef, Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val badges = remember(profile.matchesPlayed, profile.wins, profile.eliminations, profile.level) {
        ElitePassCatalog.badgesFor(profile)
    }
    val eliteUnlocked = remember(profile.ownedSkinIds) {
        ElitePassCatalog.isEliteUnlocked(profile)
    }
    var showUnlockDialog by remember { mutableStateOf(false) }

    // Selected reward drives the large visual Hero Showcase Panel on the left
    var selectedLevel by remember { mutableIntStateOf(12) }
    var selectedIsElite by remember { mutableStateOf(true) }

    val selectedTier = remember(selectedLevel) {
        ElitePassCatalog.tiers.firstOrNull { it.level == selectedLevel } ?: ElitePassCatalog.tiers.last()
    }
    val selectedReward = if (selectedIsElite) selectedTier.eliteReward else selectedTier.freeReward
    val selectedReached = badges >= selectedTier.requiredBadges
    val selectedClaimed = (if (selectedIsElite) selectedTier.eliteClaimKey else selectedTier.freeClaimKey) in profile.ownedSkinIds
    val selectedUnlocked = selectedReached && (!selectedIsElite || eliteUnlocked)

    val maxBadges = ElitePassCatalog.tiers.last().requiredBadges
    val progressFrac = (badges.toFloat() / maxBadges.toFloat()).coerceIn(0f, 1f)
    val hScroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val rm = LocalResponsiveMetrics.current
    val density = LocalDensity.current
    val columnStepPx = with(density) { (rm.eliteTierWidth + 8.dp).toPx() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xCC0D2454), Color(0xC21A2F68), Color(0xDA081B3F))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Subtle diagonal ambient solar glow behind header
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(260.dp)
                .background(
                    Brush.radialGradient(
                        listOf(HudStartYellow.copy(alpha = 0.14f), Color.Transparent)
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // 1. TOP HEADER BAR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color(0xD90B172E),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0x4DFFFFFF))
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("elite_pass_back_button")) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar ao lobby",
                                tint = TextPrimary
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Brush.verticalGradient(listOf(HudStartYellow, HudStartAmber))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.WorkspacePremium, null, tint = ObsidianDeep, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = ElitePassCatalog.SEASON_LABEL,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 17.sp
                                ),
                                color = HudStartYellow
                            )
                        }
                        Text(
                            text = "${ElitePassCatalog.SEASON_TITLE}  •  12 Níveis de Recompensas e Skins Exclusivas",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = CyberCyan,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = Color(0xD90A1428),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0x38FFFFFF))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.MonetizationOn, "Ouro", tint = SunsetGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${profile.coins}", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                            Spacer(Modifier.width(10.dp))
                            Icon(Icons.Filled.Diamond, "Diamantes", tint = CyberCyan, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${profile.gems}", color = TextPrimary, fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                        }
                    }

                    if (eliteUnlocked) {
                        Surface(
                            color = Color(0x33FACC15),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.5.dp, HudStartYellow)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.CheckCircle, null, tint = HudStartYellow, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("ELITE ATIVO", color = HudStartYellow, fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }
                    } else {
                        Button(
                            onClick = { showUnlockDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = HudStartYellow, contentColor = ObsidianDeep),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp).testTag("elite_pass_unlock_button")
                        ) {
                            Icon(Icons.Filled.Diamond, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "ATIVAR ELITE • ${ElitePassCatalog.UNLOCK_COST_GEMS}",
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(7.dp))

            // 2. PROGRESS BAR + QUICK SKIN JUMP CHIPS
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xCC091326),
                border = BorderStroke(1.dp, HudStartYellow.copy(alpha = 0.42f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "EMBLEMAS: $badges / $maxBadges",
                        color = HudStartYellow,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.5.sp
                    )
                    LinearProgressIndicator(
                        progress = { progressFrac },
                        modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = HudStartYellow,
                        trackColor = Color(0xFF1E293B)
                    )
                    Row(
                        modifier = Modifier
                            .weight(1.3f, fill = false)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("DESTAQUES:", color = TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        listOf(2, 6, 8, 9, 10, 12).forEach { lvl ->
                            val active = selectedLevel == lvl
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (active) HudStartYellow else Color(0xFF16233B),
                                border = BorderStroke(1.dp, if (active) Color.White else HudStartYellow.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        selectedLevel = lvl
                                        selectedIsElite = true
                                        scope.launch {
                                            val target = ((lvl - 2).coerceAtLeast(0) * columnStepPx).toInt()
                                            hScroll.animateScrollTo(target)
                                        }
                                    }
                                    .testTag("ep_jump_$lvl")
                            ) {
                                Text(
                                    text = "NV $lvl",
                                    color = if (active) ObsidianDeep else TextPrimary,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // 3. SPLIT CONTENT: Left Visual Skin Showcase Hero + Right Dual-Track Reward Timeline
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // LEFT: Large Featured Skin / Item Showcase Card
                HeroRewardShowcasePanel(
                    tier = selectedTier,
                    reward = selectedReward,
                    isEliteTrack = selectedIsElite,
                    unlocked = selectedUnlocked,
                    claimed = selectedClaimed,
                    eliteUnlocked = eliteUnlocked,
                    onAction = {
                        if (selectedIsElite && !eliteUnlocked) {
                            showUnlockDialog = true
                        } else if (selectedUnlocked && !selectedClaimed) {
                            onClaimTier(selectedTier, selectedIsElite)
                        }
                    },
                    modifier = Modifier.width(rm.eliteHeroWidth).fillMaxSize()
                )

                // RIGHT: Sticky Track Labels + Scrollable 12-Tier Dual Reward Track
                Row(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Column(
                        modifier = Modifier.width(rm.eliteTrackLabelWidth).padding(end = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Spacer(Modifier.height(22.dp))
                        Surface(
                            color = Color(0xCC0F223F),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Filled.Star, null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.height(4.dp))
                                Text("GRÁTIS", color = CyberCyan, fontWeight = FontWeight.Black, fontSize = 10.sp)
                            }
                        }
                        Surface(
                            color = Color(0xCC2A1C04),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.5.dp, HudStartYellow),
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Filled.WorkspacePremium, null, tint = HudStartYellow, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.height(4.dp))
                                Text("ELITE", color = HudStartYellow, fontWeight = FontWeight.Black, fontSize = 10.5.sp)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.weight(1f).horizontalScroll(hScroll),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ElitePassCatalog.tiers.forEach { tier ->
                            val reached = badges >= tier.requiredBadges
                            val freeClaimed = tier.freeClaimKey in profile.ownedSkinIds
                            val eliteClaimed = tier.eliteClaimKey in profile.ownedSkinIds

                            Column(
                                modifier = Modifier.width(rm.eliteTierWidth),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Level header pill
                                Surface(
                                    color = if (reached) HudStartYellow else Color(0xBB0F172A),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(
                                        width = if (selectedLevel == tier.level) 1.5.dp else 1.dp,
                                        color = if (selectedLevel == tier.level) CyberCyan else if (reached) Color.White else Color(0x33FFFFFF)
                                    ),
                                    modifier = Modifier.fillMaxWidth().height(22.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "NV ${tier.level} • ${tier.requiredBadges} EMB",
                                            color = if (reached) ObsidianDeep else TextSecondary,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 9.5.sp
                                        )
                                    }
                                }

                                PassRewardCard(
                                    reward = tier.freeReward,
                                    isEliteTrack = false,
                                    selected = selectedLevel == tier.level && !selectedIsElite,
                                    unlocked = reached,
                                    claimed = freeClaimed,
                                    tag = "ep_free_card_${tier.level}",
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    onClick = {
                                        selectedLevel = tier.level
                                        selectedIsElite = false
                                        if (reached && !freeClaimed) onClaimTier(tier, false)
                                    }
                                )

                                PassRewardCard(
                                    reward = tier.eliteReward,
                                    isEliteTrack = true,
                                    selected = selectedLevel == tier.level && selectedIsElite,
                                    unlocked = reached && eliteUnlocked,
                                    claimed = eliteClaimed,
                                    tag = "ep_elite_card_${tier.level}",
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    onClick = {
                                        selectedLevel = tier.level
                                        selectedIsElite = true
                                        if (reached && eliteUnlocked && !eliteClaimed) onClaimTier(tier, true)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. UNLOCK ELITE MODAL WITH HEADLINE SKIN PREVIEWS
        if (showUnlockDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xB8040812))
                    .clickable { showUnlockDialog = false },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFA0B162C),
                    border = BorderStroke(1.8.dp, Brush.horizontalGradient(listOf(HudStartYellow, MoltenOrange))),
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth(0.92f)
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.WorkspacePremium, null, tint = HudStartYellow, modifier = Modifier.size(30.dp))
                            Text(
                                text = "ATIVAR PASSE DE ELITE S1",
                                color = HudStartYellow,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Desbloqueie todas as skins exclusivas da temporada ${ElitePassCatalog.SEASON_TITLE}:",
                            color = TextSecondary,
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))

                        // Visual preview strip of top 3 Elite rewards (real silhouettes & uncropped art)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                ElitePassCatalog.tiers.last().eliteReward,
                                ElitePassCatalog.tiers.first { it.level == 10 }.eliteReward,
                                ElitePassCatalog.tiers.first { it.level == 8 }.eliteReward
                            ).forEach { previewReward ->
                                val pAccent = rarityAccentColor(previewReward.rarity)
                                val pPal = rewardVisualPalette(previewReward)
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = Color(0xFF071022),
                                    border = BorderStroke(1.dp, pAccent.copy(alpha = 0.7f)),
                                    modifier = Modifier.weight(1f).height(84.dp)
                                ) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .background(Brush.radialGradient(listOf(pPal.primary.copy(alpha = 0.4f), Color(0xFF060E20))))
                                        ) {
                                            RewardVisualArt(
                                                reward = previewReward,
                                                isHero = false,
                                                claimed = false,
                                                modifier = Modifier.fillMaxSize().padding(4.dp)
                                            )
                                        }
                                        Text(
                                            text = previewReward.title,
                                            color = pAccent,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 8.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth().background(Color(0xEE081226)).padding(horizontal = 3.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Surface(
                            color = Color(0xAA071022),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Diamond, null, tint = CyberCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Custo: ${ElitePassCatalog.UNLOCK_COST_GEMS} Diamantes  •  Seu saldo: ${profile.gems}",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { showUnlockDialog = false },
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("CANCELAR", color = TextPrimary, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    showUnlockDialog = false
                                    onUnlockElite()
                                },
                                enabled = profile.gems >= ElitePassCatalog.UNLOCK_COST_GEMS,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = HudStartYellow,
                                    contentColor = ObsidianDeep,
                                    disabledContainerColor = Color(0xFF334155),
                                    disabledContentColor = Color(0xFF94A3B8)
                                ),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("elite_pass_confirm_unlock")
                            ) {
                                Text("CONFIRMAR", fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroRewardShowcasePanel(
    tier: ElitePassTierDef,
    reward: ElitePassReward,
    isEliteTrack: Boolean,
    unlocked: Boolean,
    claimed: Boolean,
    eliteUnlocked: Boolean,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = rarityAccentColor(reward.rarity)
    val pal = rewardVisualPalette(reward)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xE0081327),
        border = BorderStroke(1.6.dp, accent.copy(alpha = 0.85f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = accent.copy(alpha = 0.2f),
                    border = BorderStroke(0.8.dp, accent.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = reward.rarity,
                        color = accent,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = if (isEliteTrack) HudStartYellow.copy(alpha = 0.18f) else CyberCyan.copy(alpha = 0.18f),
                    border = BorderStroke(0.8.dp, if (isEliteTrack) HudStartYellow else CyberCyan)
                ) {
                    Text(
                        text = "NV ${tier.level} • ${if (isEliteTrack) "ELITE" else "GRÁTIS"}",
                        color = if (isEliteTrack) HudStartYellow else CyberCyan,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Big visual art window showing the ACTUAL skin / gloo / item uncropped
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.radialGradient(listOf(pal.primary.copy(alpha = 0.45f), Color(0xFF060E20))))
                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                RewardVisualArt(
                    reward = reward,
                    isHero = true,
                    claimed = false,
                    modifier = Modifier.fillMaxSize().padding(bottom = 20.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color(0xC8040A16))
                        .padding(vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pal.label,
                        color = accent,
                        fontWeight = FontWeight.Black,
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Title & CTA
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = reward.title,
                    color = TextPrimary,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${reward.subtitle} • Requer ${tier.requiredBadges} emblemas",
                    color = TextSecondary,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(7.dp))
                Button(
                    onClick = onAction,
                    enabled = !claimed && (unlocked || (isEliteTrack && !eliteUnlocked)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            claimed -> EmeraldReady
                            isEliteTrack && !eliteUnlocked -> HudStartYellow
                            unlocked -> CyberCyan
                            else -> Color(0xFF1E293B)
                        },
                        contentColor = ObsidianDeep,
                        disabledContainerColor = if (claimed) EmeraldReady.copy(alpha = 0.25f) else Color(0xFF1E293B),
                        disabledContentColor = if (claimed) EmeraldReady else Color(0xFF64748B)
                    ),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ep_hero_action_button")
                ) {
                    Text(
                        text = when {
                            claimed -> "RESGATADO"
                            isEliteTrack && !eliteUnlocked -> "ATIVAR ELITE (${ElitePassCatalog.UNLOCK_COST_GEMS})"
                            unlocked -> "RESGATAR AGORA"
                            else -> "BLOQUEADO (${tier.requiredBadges} EMB)"
                        },
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun PassRewardCard(
    reward: ElitePassReward,
    isEliteTrack: Boolean,
    selected: Boolean,
    unlocked: Boolean,
    claimed: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accent = rarityAccentColor(reward.rarity)
    val pal = rewardVisualPalette(reward)
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = when {
            claimed -> Color(0xD90A241A)
            isEliteTrack -> Color(0xD9201606)
            else -> Color(0xD90C1930)
        },
        border = BorderStroke(
            width = if (selected) 2.2.dp else if (unlocked && !claimed) 1.6.dp else 1.dp,
            color = when {
                selected -> Color.White
                claimed -> EmeraldReady.copy(alpha = 0.8f)
                unlocked && !claimed -> accent
                isEliteTrack -> HudStartYellow.copy(alpha = 0.35f)
                else -> Color(0x33FFFFFF)
            }
        ),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top visual artwork area (real skin/gloo/fashion preview!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Brush.radialGradient(listOf(pal.primary.copy(alpha = 0.48f), Color(0xFF060E20))))
            ) {
                RewardVisualArt(
                    reward = reward,
                    isHero = false,
                    claimed = claimed,
                    modifier = Modifier.fillMaxSize().padding(top = 18.dp, bottom = 3.dp, start = 4.dp, end = 4.dp)
                )

                // Rarity badge top-left
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xD8050A16))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(reward.rarity, color = accent, fontSize = 7.sp, fontWeight = FontWeight.Black)
                }

                // Status icon top-right
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color(0xCC050A16)),
                    contentAlignment = Alignment.Center
                ) {
                    if (claimed) {
                        Icon(Icons.Filled.CheckCircle, "Resgatado", tint = EmeraldReady, modifier = Modifier.size(13.dp))
                    } else if (!unlocked) {
                        Icon(Icons.Filled.Lock, "Bloqueado", tint = Color(0xFFCBD5E1), modifier = Modifier.size(11.dp))
                    } else {
                        Icon(Icons.Filled.Star, "Disponível", tint = HudStartYellow, modifier = Modifier.size(11.dp))
                    }
                }
            }

            // Crisp rarity divider line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.8.dp)
                    .background(if (claimed) EmeraldReady else accent)
            )

            // Bottom label strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xF0071022))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = reward.title,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        claimed -> "RESGATADO"
                        unlocked -> "RESGATAR"
                        isEliteTrack -> "ELITE"
                        else -> reward.subtitle
                    },
                    color = when {
                        claimed -> EmeraldReady
                        unlocked -> HudStartYellow
                        else -> TextSecondary
                    },
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun RewardVisualArt(
    reward: ElitePassReward,
    isHero: Boolean,
    claimed: Boolean,
    modifier: Modifier = Modifier
) {
    val artRes = rewardArtDrawableRes(reward)
    val pal = rewardVisualPalette(reward)
    val itemId = reward.grantItemId.orEmpty()
    val glooRes = if (itemId.startsWith("skin_gloo_") || itemId == "gloo_default") glooSkinDrawableRes(itemId) else null
    val contentAlpha = if (claimed) 0.72f else 1f
    Box(modifier = modifier.alpha(contentAlpha), contentAlignment = Alignment.Center) {
        when {
            glooRes != null -> {
                Image(
                    painter = painterResource(id = glooRes),
                    contentDescription = reward.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(if (isHero) 12.dp else 4.dp)
                )
            }
            itemId.startsWith("skin_") -> {
                WeaponSkinThumb(
                    skinId = itemId,
                    primary = pal.primary,
                    secondary = pal.secondary,
                    modifier = Modifier.fillMaxSize().padding(if (isHero) 12.dp else 2.dp)
                )
            }
            artRes != null -> {
                Image(
                    painter = painterResource(id = artRes),
                    contentDescription = reward.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize().padding(if (isHero) 12.dp else 4.dp)
                )
            }
            itemId.startsWith("fashion_") -> {
                CharacterSkinThumb(
                    primary = pal.primary,
                    secondary = pal.secondary,
                    modifier = Modifier.fillMaxSize().padding(if (isHero) 8.dp else 2.dp)
                )
            }
            reward.iconType == "COIN" -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(if (isHero) 74.dp else 40.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(SunsetGold.copy(alpha = 0.45f), Color.Transparent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.MonetizationOn,
                            contentDescription = reward.title,
                            tint = SunsetGold,
                            modifier = Modifier.size(if (isHero) 52.dp else 28.dp)
                        )
                    }
                    if (isHero) {
                        Text("+${reward.coins}", color = SunsetGold, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    }
                }
            }
            reward.iconType == "GEM" -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(if (isHero) 74.dp else 40.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(CyberCyan.copy(alpha = 0.45f), Color.Transparent))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Diamond,
                            contentDescription = reward.title,
                            tint = CyberCyan,
                            modifier = Modifier.size(if (isHero) 50.dp else 26.dp)
                        )
                    }
                    if (isHero) {
                        Text("+${reward.gems}", color = CyberCyan, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    }
                }
            }
            else -> {
                Icon(
                    Icons.Filled.Checkroom,
                    contentDescription = reward.title,
                    tint = pal.primary,
                    modifier = Modifier.size(if (isHero) 54.dp else 28.dp)
                )
            }
        }
    }
}
