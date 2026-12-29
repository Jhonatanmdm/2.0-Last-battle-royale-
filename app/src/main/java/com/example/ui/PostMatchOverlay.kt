package com.example.ui

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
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
import com.example.ui.theme.BarlowCondensedFont
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.RajdhaniFont
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextSecondary

/**
 * Free Fire-inspired BOOYAH! / Post-Match Results Overlay:
 * - Top-left numeric Player ID + BOOYAH! / ELIMINADO
 * - Top-right huge placement badge (#1 / 50)
 * - Scoreboard table (NAME | ABATES | RECOMPENSAS) with gold header line
 * - Right celebratory emblem + COMPARTILHAR & VOLTAR forged gold buttons + expandable item overview
 */
@Composable
fun PostMatchResultOverlay(
    hud: HudState,
    playerName: String,
    playerNumericId: String,
    activeWeaponName: String,
    modeLabel: String,
    onLeave: () -> Unit
) {
    val context = LocalContext.current
    var showOverview by remember { mutableStateOf(false) }

    val placement = remember(hud.victory, hud.aliveTargets) {
        if (hud.victory) 1 else hud.aliveTargets.coerceIn(2, 50)
    }
    val coinsEarned = remember(hud.victory, hud.kills) {
        (if (hud.victory) 220 else 80) + hud.kills * 12
    }
    val xpEarned = remember(hud.victory, hud.kills) {
        (if (hud.victory) 260 else 120) + hud.kills * 35
    }
    val rpDelta = remember(hud.victory, hud.kills) {
        (if (hud.victory) 120 else 25) + hud.kills * 18
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xB8040812), Color(0xCC060C18), Color(0xEE04070E))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 12.dp)
            .testTag("post_match_overlay")
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            // TOP HEADER: ID + BOOYAH! (left) | #1 / 50 (right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "ID: $playerNumericId",
                        fontFamily = JetBrainsMonoFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE2E8F0)
                    )
                    Text(
                        text = if (hud.victory) "BOOYAH!" else "ELIMINADO",
                        fontFamily = BarlowCondensedFont,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = 1.6.sp,
                        color = if (hud.victory) TacticalGoldBright else CrimsonAlert
                    )
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "#$placement",
                        fontFamily = BarlowCondensedFont,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        color = if (hud.victory) TacticalGoldBright else Color.White
                    )
                    Text(
                        text = " / 50",
                        fontFamily = BarlowCondensedFont,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }

            // MIDDLE SPLIT: Scoreboard table (left) | Emblem + Actions (right)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Scoreboard Table
                Column(
                    modifier = Modifier
                        .weight(1.35f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xC009111E))
                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(6.dp))
                ) {
                    // Gold-ruled table header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xD8040812))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("NOME", fontFamily = BarlowCondensedFont, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1.4f))
                        Text("ABATES", fontFamily = BarlowCondensedFont, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(0.55f))
                        Text("RECOMPENSAS", fontFamily = BarlowCondensedFont, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1.25f))
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(TacticalGoldBright))

                    // Highlighted Player Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        if (hud.victory) Color(0x7022C55E) else Color(0x66EF4444),
                                        Color(0x400E1B2F)
                                    )
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1.4f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_lbr_logo),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color(0xFF052A77))
                            )
                            Text(
                                text = playerName,
                                fontFamily = BarlowCondensedFont,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${hud.kills}",
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.weight(0.55f)
                        )
                        Column(modifier = Modifier.weight(1.25f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.MonetizationOn, null, tint = TacticalGoldBright, modifier = Modifier.size(14.dp))
                                Text("+$coinsEarned Ouro", fontFamily = JetBrainsMonoFont, fontSize = 11.sp, color = TacticalGoldBright, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "+$xpEarned XP  •  +$rpDelta RP",
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 10.sp,
                                color = EmeraldReady,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Match summary compact row (no fake human players)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x88070D19))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(color = Color(0xFF1E293B), shape = RoundedCornerShape(4.dp)) {
                                Icon(Icons.Filled.Add, null, tint = CyberCyan, modifier = Modifier.size(16.dp).padding(2.dp))
                            }
                            Text(
                                text = "Arma final: $activeWeaponName",
                                fontFamily = RajdhaniFont,
                                fontSize = 12.sp,
                                color = Color(0xFFE2E8F0),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Acertos: ${hud.hits}",
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 11.sp,
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Expandable Item Overview drawer
                    AnimatedVisibility(visible = showOverview) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0A1424))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OverviewPill("COLOCAÇÃO", "#$placement/50", TacticalGoldBright)
                            OverviewPill("ELIMINAÇÕES", "${hud.kills}", Color(0xFFF87171))
                            OverviewPill("ACERTOS", "${hud.hits}", CyberCyan)
                            OverviewPill("OURO GANHO", "+$coinsEarned", SunsetGold)
                        }
                    }
                }

                // Right Column: Victory Mascot Emblem + Share & Back Buttons
                Column(
                    modifier = Modifier.weight(0.68f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF052A77))
                            .border(2.dp, if (hud.victory) TacticalGoldBright else CrimsonAlert, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (hud.victory) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_lbr_logo),
                                contentDescription = "Vitória Booyah",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Filled.EmojiEvents, null, tint = Color(0xFF94A3B8), modifier = Modifier.size(46.dp))
                        }
                    }
                    Text(
                        text = if (hud.victory) "BOOYAH!" else "FIM DE PARTIDA",
                        fontFamily = BarlowCondensedFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (hud.victory) TacticalGoldBright else Color.White
                    )

                    // SHARE button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(TacticalChamferSm)
                            .clickable {
                                val text = if (hud.victory) {
                                    "BOOYAH! #1/50 no Last Stand Battle Royale com ${hud.kills} abates! ID: $playerNumericId"
                                } else {
                                    "Fiquei em #$placement/50 no Last Stand Battle Royale com ${hud.kills} abates! ID: $playerNumericId"
                                }
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                runCatching { context.startActivity(Intent.createChooser(send, "Compartilhar resultado")) }
                            }
                            .testTag("match_end_share_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawChamferPlate(
                                cutPx = 7f,
                                topColor = TacticalGoldBright,
                                bottomColor = TacticalGoldMid,
                                borderColor = TacticalGoldDeep,
                                strokePx = 1.6f
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Share, null, tint = TacticalGoldInk, modifier = Modifier.size(16.dp))
                            Text("COMPARTILHAR", fontFamily = BarlowCondensedFont, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TacticalGoldInk)
                        }
                    }

                    // BACK TO LOBBY button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(TacticalChamferSm)
                            .clickable(onClick = onLeave)
                            .testTag("match_end_lobby_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawChamferPlate(
                                cutPx = 7f,
                                topColor = TacticalGoldBright,
                                bottomColor = TacticalGoldMid,
                                borderColor = TacticalGoldDeep,
                                strokePx = 1.8f
                            )
                        }
                        Text("VOLTAR AO LOBBY", fontFamily = BarlowCondensedFont, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = TacticalGoldInk)
                    }
                }
            }

            // BOTTOM BAR: Mode/Map label (left) + Item Overview toggle (center)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xCC0D182B),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, TacticalSteelBorder)
                ) {
                    Text(
                        text = "$modeLabel  •  Ilha Solaris",
                        fontFamily = BarlowCondensedFont,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    color = Color(0xEE111C30),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, TacticalGoldMid.copy(alpha = 0.7f)),
                    modifier = Modifier.clickable { showOverview = !showOverview }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Filled.Inventory2, null, tint = TacticalGoldBright, modifier = Modifier.size(15.dp))
                        Text("RESUMO DA PARTIDA", fontFamily = BarlowCondensedFont, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Icon(if (showOverview) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = TacticalGoldBright, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewPill(label: String, value: String, color: Color) {
    Column {
        Text(label, fontFamily = JetBrainsMonoFont, fontSize = 8.sp, color = TextSecondary)
        Text(value, fontFamily = JetBrainsMonoFont, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = color)
    }
}
