package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ElitePassCatalog
import com.example.data.ElitePassReward
import com.example.data.ElitePassTierDef
import com.example.data.UserProfile
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.HudStartYellow
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ElitePassScreen(
    profile: UserProfile,
    onUnlockElite: () -> Unit,
    onClaimTier: (ElitePassTierDef, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val badges = remember(profile.matchesPlayed, profile.wins, profile.eliminations, profile.level) {
        ElitePassCatalog.badgesFor(profile)
    }
    val eliteUnlocked = remember(profile.ownedSkinIds) {
        ElitePassCatalog.isEliteUnlocked(profile)
    }
    var showUnlockDialog by remember { mutableStateOf(false) }

    val maxBadges = ElitePassCatalog.tiers.last().requiredBadges
    val progressFrac = (badges.toFloat() / maxBadges.toFloat()).coerceIn(0f, 1f)
    val hScroll = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xF2060B18), Color(0xEE111936), Color(0xF6050810))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color(0xCC0D1B32),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0x55FFFFFF))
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
                            Icon(Icons.Filled.WorkspacePremium, null, tint = HudStartYellow, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = ElitePassCatalog.SEASON_LABEL,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 18.sp
                                ),
                                color = HudStartYellow
                            )
                        }
                        Text(
                            text = "${ElitePassCatalog.SEASON_TITLE}  •  Emblemas: $badges / $maxBadges",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = Color(0xCC0C172B),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0x33FFFFFF))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.MonetizationOn, "Ouro", tint = SunsetGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${profile.coins}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(Modifier.width(10.dp))
                            Icon(Icons.Filled.Diamond, "Diamantes", tint = CyberCyan, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${profile.gems}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    if (eliteUnlocked) {
                        Surface(
                            color = Color(0x44FACC15),
                            shape = RoundedCornerShape(8.dp),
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
                            shape = RoundedCornerShape(8.dp),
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

            Spacer(Modifier.height(8.dp))

            // Season progress bar
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xBB091529),
                border = BorderStroke(1.dp, HudStartYellow.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "PROGRESSO",
                        color = HudStartYellow,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                    LinearProgressIndicator(
                        progress = { progressFrac },
                        modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = HudStartYellow,
                        trackColor = Color(0xFF1E293B)
                    )
                    Text(
                        text = "$badges/$maxBadges EMBLEMAS  (+12 partida • +30 vitória • +6 abate)",
                        color = TextSecondary,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Track labels + scrollable dual tier track
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                // Sticky left track headers
                Column(
                    modifier = Modifier.width(86.dp).padding(end = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Spacer(Modifier.height(22.dp))
                    Surface(
                        color = Color(0xCC11223E),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.Star, null, tint = CyberCyan, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.height(4.dp))
                            Text("GRÁTIS", color = CyberCyan, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                    }
                    Surface(
                        color = Color(0xCC291D05),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.5.dp, HudStartYellow),
                        modifier = Modifier.fillMaxWidth().weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.WorkspacePremium, null, tint = HudStartYellow, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.height(4.dp))
                            Text("ELITE", color = HudStartYellow, fontWeight = FontWeight.Black, fontSize = 13.sp)
                        }
                    }
                }

                // Scrollable columns (12 levels)
                Row(
                    modifier = Modifier.weight(1f).horizontalScroll(hScroll),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ElitePassCatalog.tiers.forEach { tier ->
                        val reached = badges >= tier.requiredBadges
                        val freeClaimed = tier.freeClaimKey in profile.ownedSkinIds
                        val eliteClaimed = tier.eliteClaimKey in profile.ownedSkinIds

                        Column(
                            modifier = Modifier.width(126.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Level header pill
                            Surface(
                                color = if (reached) HudStartYellow else Color(0xAA0F172A),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, if (reached) Color.White else Color(0x33FFFFFF)),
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
                                unlocked = reached,
                                claimed = freeClaimed,
                                tag = "ep_free_card_${tier.level}",
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                onClick = { onClaimTier(tier, false) }
                            )

                            PassRewardCard(
                                reward = tier.eliteReward,
                                isEliteTrack = true,
                                unlocked = reached && eliteUnlocked,
                                claimed = eliteClaimed,
                                tag = "ep_elite_card_${tier.level}",
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                onClick = {
                                    if (!eliteUnlocked) showUnlockDialog = true
                                    else onClaimTier(tier, true)
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showUnlockDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xAA040812))
                    .clickable { showUnlockDialog = false },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xF50B162C),
                    border = BorderStroke(1.5.dp, HudStartYellow),
                    modifier = Modifier.width(380.dp).clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.WorkspacePremium, null, tint = HudStartYellow, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "ATIVAR PASSE DE ELITE",
                            color = HudStartYellow,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Desbloqueie todas as 12 recompensas da trilha Elite (${ElitePassCatalog.SEASON_TITLE}): skins lendárias, itens 3D, ouro e reembolso em diamantes.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            color = Color(0xAA071022),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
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
private fun PassRewardCard(
    reward: ElitePassReward,
    isEliteTrack: Boolean,
    unlocked: Boolean,
    claimed: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val accent = when (reward.rarity) {
        "LENDÁRIO" -> HudStartYellow
        "ÉPICO" -> Color(0xFFC084FC)
        "RARO" -> CyberCyan
        else -> Color(0xFF94A3B8)
    }
    val icon = when (reward.iconType) {
        "COIN" -> Icons.Filled.MonetizationOn
        "GEM" -> Icons.Filled.Diamond
        "SKIN" -> Icons.Filled.Palette
        "BUNDLE" -> Icons.Filled.WorkspacePremium
        else -> Icons.Filled.Checkroom
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = when {
            claimed -> Color(0xCC0A2218)
            isEliteTrack -> Color(0xCC211808)
            else -> Color(0xCC0D1B32)
        },
        border = BorderStroke(
            width = if (unlocked && !claimed) 1.8.dp else 1.dp,
            color = when {
                claimed -> EmeraldReady.copy(alpha = 0.7f)
                unlocked && !claimed -> accent
                isEliteTrack -> HudStartYellow.copy(alpha = 0.3f)
                else -> Color(0x33FFFFFF)
            }
        ),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = reward.rarity,
                    color = accent,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Black
                )
                if (claimed) {
                    Icon(Icons.Filled.CheckCircle, "Resgatado", tint = EmeraldReady, modifier = Modifier.size(14.dp))
                } else if (!unlocked) {
                    Icon(Icons.Filled.Lock, "Bloqueado", tint = Color(0xFF64748B), modifier = Modifier.size(13.dp))
                }
            }

            Icon(
                imageVector = if (reward.iconType == "ITEM" && reward.grantItemId == "offer_gloo_ice") Icons.Filled.Shield else icon,
                contentDescription = reward.title,
                tint = if (claimed) EmeraldReady else accent,
                modifier = Modifier.size(28.dp)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = reward.title,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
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
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1
                )
            }
        }
    }
}
