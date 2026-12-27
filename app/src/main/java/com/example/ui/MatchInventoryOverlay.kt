package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog

@Composable
fun MatchInventoryOverlay(
    hud: HudState,
    onSwitchWeapon: (String) -> Unit,
    onUseMedkit: () -> Unit,
    onPickupLoot: (String) -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA040812))
            .clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        val rm = LocalResponsiveMetrics.current
        Surface(
            color = Color(0xEC0A162E),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, Color(0xFF22D3EE).copy(alpha = 0.65f)),
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth(if (rm.isCompactWidth) 0.92f else 0.78f)
                .clickable(enabled = false) {}
                .padding(4.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Backpack,
                            contentDescription = "Mochila",
                            tint = Color(0xFFFACC15)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "MOCHILA TÁTICA",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("inventory_close_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Fechar mochila", tint = Color.White)
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left column: Equipment & Weapons
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("ARMAMENTO EQUIPADO", color = Color(0xFF22D3EE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        val slots = listOf(
                            hud.primaryWeaponId,
                            hud.secondaryWeaponId,
                            hud.pistolWeaponId,
                            "melee_fists"
                        ).filter { it.isNotBlank() }
                        slots.forEach { wId ->
                            val w = GameCatalog.weaponById(wId)
                            val active = hud.selectedWeaponId == wId
                            Surface(
                                color = if (active) Color(0x44FACC15) else Color(0x66122444),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (active) Color(0xFFFACC15) else Color.White.copy(alpha = 0.16f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSwitchWeapon(wId)
                                        onClose()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(w.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    Text(
                                        if (wId == "melee_fists") "∞" else "${hud.slotAmmo[wId] ?: w.magSize}",
                                        color = Color(0xFFFACC15),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                            Surface(color = Color(0x661E293B), shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Shield, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Colete Nv.${hud.armorLevel}", color = Color.White, fontSize = 10.sp)
                                }
                            }
                            Surface(color = Color(0x661E293B), shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.MedicalServices, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Kits: ${hud.medkits}", color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    // Right column: Consumables + Ground Loot
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("SUPRIMENTOS PRÓXIMOS", color = Color(0xFFFACC15), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        if (hud.nearbyLoot.isEmpty()) {
                            Surface(
                                color = Color(0x44122444),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Nenhum item no chão por perto (aproxime-se até 6m).",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.heightIn(max = (rm.heightDp * 0.38f).coerceIn(96f, 165f).dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(hud.nearbyLoot, key = { it.id }) { loot ->
                                    Surface(
                                        color = Color(0x6614284A),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color(0xFFFACC15).copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(loot.name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                Text("${loot.dist} m", color = Color(0xFF94A3B8), fontSize = 9.sp)
                                            }
                                            Button(
                                                onClick = { onPickupLoot(loot.id) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFFFACC15),
                                                    contentColor = Color(0xFF060C1A)
                                                ),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("loot_pickup_${loot.id}")
                                            ) {
                                                Text("PEGAR", fontWeight = FontWeight.Black, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (hud.medkits > 0 && hud.hp < 100) {
                            Button(
                                onClick = {
                                    onUseMedkit()
                                    onClose()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF10B981),
                                    contentColor = Color(0xFF042F2E)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("inventory_use_medkit")
                            ) {
                                Text("USAR KIT MÉDICO (${hud.medkits})", fontWeight = FontWeight.Black, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
