package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DryCleaning
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Masks
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Paragliding
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.GlooSkinCatalog
import com.example.data.UserProfile
import com.example.data.VaultCatalog
import com.example.data.VaultCategory
import com.example.data.VaultItemDef
import com.example.data.VaultLoadout
import org.json.JSONObject

private val VaultBgDeep = Color(0xFF070B14)
private val VaultGlass = Color(0xE00C1322)
private val VaultCardBg = Color(0xFF0B111E)
private val VaultYellow = Color(0xFFF5A623)
private val VaultCyan = Color(0xFF22D3EE)
private val VaultEmerald = Color(0xFF10B981)

private val VAULT_RARITY_FILTERS = listOf("TODAS", "LENDÁRIO", "ÉPICO", "RARO", "PADRÃO")

private fun vaultRarityColor(rarity: String): Color = when (rarity.uppercase()) {
    "LENDÁRIO" -> Color(0xFFF59E0B)
    "ÉPICO" -> Color(0xFFA855F7)
    "RARO" -> Color(0xFF38BDF8)
    else -> Color(0xFF64748B)
}

private fun vaultHex(hex: String): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(VaultCyan)

private fun vaultCategoryIcon(cat: VaultCategory): ImageVector = when (cat) {
    VaultCategory.ROUPAS -> Icons.Filled.Checkroom
    VaultCategory.CABELO -> Icons.Filled.Face
    VaultCategory.CAMISAS -> Icons.Filled.AccessibilityNew
    VaultCategory.CALCAS -> Icons.Filled.DryCleaning
    VaultCategory.SAPATOS -> Icons.Filled.DirectionsRun
    VaultCategory.MOCHILAS -> Icons.Filled.Backpack
    VaultCategory.CAPACETES -> Icons.Filled.SportsMotorsports
    VaultCategory.MASCARAS -> Icons.Filled.Masks
    VaultCategory.ARMAS -> Icons.Filled.GpsFixed
    VaultCategory.PARAQUEDAS -> Icons.Filled.Paragliding
    VaultCategory.EMOTES -> Icons.Filled.SentimentSatisfiedAlt
    VaultCategory.GELOS -> Icons.Filled.AcUnit
}

private fun vaultThumbKey(item: VaultItemDef, selectedWeaponId: String): String = when (item.category) {
    VaultCategory.ROUPAS -> "char:${item.targetCharId ?: item.id}"
    VaultCategory.ARMAS -> {
        val skinId = item.targetSkinId ?: "skin_default"
        val previewWeapon = when {
            skinId.startsWith("skin_ak47_") -> "ar_ak47"
            skinId.startsWith("skin_xm8_") -> "ar_xm8"
            skinId.startsWith("skin_p90_") -> "smg_p90"
            skinId.startsWith("skin_scar_") -> "ar_scar"
            else -> selectedWeaponId
        }
        "wskin:$previewWeapon:$skinId"
    }
    VaultCategory.GELOS -> "item:${item.previewModelId ?: "gloo_wall_free_fire"}"
    else -> "vault:${item.id}"
}

private fun buildVaultPreviewJson(
    item: VaultItemDef,
    profile: UserProfile,
    loadout: VaultLoadout
): String {
    val obj = JSONObject()
    obj.put("thumbKey", vaultThumbKey(item, profile.selectedWeaponId))
    when (item.category) {
        VaultCategory.ROUPAS -> {
            obj.put("previewType", "CHARACTER")
            obj.put("charId", item.targetCharId ?: profile.selectedCharacterId)
            if (item.outfitOverrideJson != null) {
                runCatching { obj.put("fashionStyle", JSONObject(item.outfitOverrideJson)) }
            }
        }
        VaultCategory.ARMAS -> {
            val skinId = item.targetSkinId ?: "skin_default"
            val previewWeapon = when {
                skinId.startsWith("skin_ak47_") -> "ar_ak47"
                skinId.startsWith("skin_xm8_") -> "ar_xm8"
                skinId.startsWith("skin_p90_") -> "smg_p90"
                skinId.startsWith("skin_scar_") -> "ar_scar"
                else -> profile.selectedWeaponId
            }
            obj.put("previewType", "WEAPON")
            obj.put("weaponId", previewWeapon)
            obj.put("skinId", skinId)
        }
        VaultCategory.GELOS -> {
            obj.put("previewType", "GLOO")
            obj.put("modelId", item.previewModelId ?: "gloo_wall_free_fire")
        }
        VaultCategory.MOCHILAS -> {
            obj.put("previewType", "BACKPACK")
            obj.put("fashionStyle", VaultCatalog.buildFashionStyleJson(loadout, item))
        }
        VaultCategory.PARAQUEDAS -> {
            obj.put("previewType", "PARACHUTE")
            obj.put("charId", profile.selectedCharacterId)
            obj.put("chuteId", item.id)
            obj.put("chuteHex", item.swatchHex)
            obj.put("chuteAccentHex", item.secondaryHex)
        }
        VaultCategory.EMOTES -> {
            obj.put("previewType", "EMOTE")
            obj.put("charId", profile.selectedCharacterId)
            obj.put("emoteId", item.emoteId ?: "emote_provocar")
        }
        else -> {
            obj.put("previewType", "FASHION")
            obj.put("charId", profile.selectedCharacterId)
            obj.put("fashionStyle", VaultCatalog.buildFashionStyleJson(loadout, item))
        }
    }
    return obj.toString()
}

private fun isVaultItemEquipped(
    item: VaultItemDef,
    profile: UserProfile,
    loadout: VaultLoadout,
    selectedGlooSkinId: String
): Boolean = when (item.category) {
    VaultCategory.ROUPAS -> item.isCharacterBundle && profile.selectedCharacterId == item.targetCharId
    VaultCategory.CABELO -> loadout.hairId == item.id
    VaultCategory.CAMISAS -> loadout.shirtId == item.id
    VaultCategory.CALCAS -> loadout.pantsId == item.id
    VaultCategory.SAPATOS -> loadout.shoesId == item.id
    VaultCategory.MOCHILAS -> loadout.backpackId == item.id
    VaultCategory.CAPACETES -> loadout.helmetId == item.id
    VaultCategory.MASCARAS -> loadout.maskId == item.id
    VaultCategory.ARMAS -> profile.selectedWeaponSkinId == (item.targetSkinId ?: "")
    VaultCategory.PARAQUEDAS -> loadout.parachuteId == item.id
    VaultCategory.EMOTES -> item.emoteId != null && item.emoteId in loadout.equippedEmotes
    VaultCategory.GELOS -> selectedGlooSkinId == (item.targetGlooId ?: "")
}

@Composable
fun VaultScreen(
    profile: UserProfile,
    loadout: VaultLoadout,
    selectedGlooSkinId: String,
    onPreviewItem: (String) -> Unit,
    onPlayEmote: (String) -> Unit,
    onResetRotation: () -> Unit,
    onEquipItem: (VaultItemDef) -> Unit,
    onGoShop: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var activeCategory by remember { mutableStateOf(VaultCategory.ROUPAS) }
    var rarityFilter by remember { mutableStateOf("TODAS") }
    var showRarityMenu by remember { mutableStateOf(false) }

    val categoryItems = remember(activeCategory) { VaultCatalog.itemsFor(activeCategory) }
    val filteredItems = remember(categoryItems, rarityFilter) {
        if (rarityFilter == "TODAS") categoryItems
        else categoryItems.filter { it.rarity.equals(rarityFilter, ignoreCase = true) }
    }

    var selectedItem by remember {
        mutableStateOf(
            categoryItems.firstOrNull { isVaultItemEquipped(it, profile, loadout, selectedGlooSkinId) }
                ?: categoryItems.first()
        )
    }

    LaunchedEffect(activeCategory) {
        rarityFilter = "TODAS"
        val list = VaultCatalog.itemsFor(activeCategory)
        if (list.isNotEmpty()) {
            selectedItem = list.firstOrNull { isVaultItemEquipped(it, profile, loadout, selectedGlooSkinId) }
                ?: list.first()
        }
    }

    LaunchedEffect(selectedItem.id, loadout, profile.selectedWeaponId, profile.selectedCharacterId) {
        onPreviewItem(buildVaultPreviewJson(selectedItem, profile, loadout))
    }

    val isOwned = VaultCatalog.isOwned(selectedItem, profile)
    val isEquipped = isVaultItemEquipped(selectedItem, profile, loadout, selectedGlooSkinId)
    val unlockedCount = remember(categoryItems, profile.ownedSkinIds, profile.ownedCharacterIds) {
        categoryItems.count { VaultCatalog.isOwned(it, profile) }
    }
    val activeCharDef = remember(profile.selectedCharacterId) {
        GameCatalog.characterById(profile.selectedCharacterId)
    }

    val rm = LocalResponsiveMetrics.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    0.0f to VaultBgDeep.copy(alpha = 0.94f),
                    (if (rm.isCompactWidth) 0.44f else 0.39f) to VaultBgDeep.copy(alpha = 0.78f),
                    (if (rm.isCompactWidth) 0.56f else 0.50f) to Color.Transparent,
                    1.0f to Color.Transparent
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // TOP BAR: Player Banner + Balances (Left)  |  LOJA + COFRE + X (Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xE60B0F1A))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: compact player card + Coins + Gems
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF1F2937), Color(0xFF0F172A))))
                            .border(1.dp, VaultYellow.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0xFF090D16)),
                            contentAlignment = Alignment.Center
                        ) {
                            val avatarRes = characterDrawableRes(profile.selectedCharacterId)
                            if (avatarRes != null) {
                                Image(
                                    painter = painterResource(id = avatarRes),
                                    contentDescription = activeCharDef.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                CharacterSkinThumb(
                                    primary = vaultHex(activeCharDef.accentHex),
                                    secondary = vaultHex(activeCharDef.primaryHex),
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .background(Color(0xDD050A16))
                                    .padding(horizontal = 3.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "${profile.level}",
                                    color = VaultYellow,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        if (!rm.isCompactWidth) {
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = profile.displayName,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = activeCharDef.name,
                                    color = VaultYellow,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.5.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    VaultBalancePill(Icons.Filled.MonetizationOn, VaultYellow, profile.coins.toString())
                    VaultBalancePill(Icons.Filled.Diamond, VaultCyan, profile.gems.toString())
                }

                // Right: LOJA shortcut + COFRE title + X close button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, VaultYellow.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onGoShop() }
                            .testTag("vault_open_shop")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Filled.ShoppingCart,
                                contentDescription = "Abrir Loja",
                                tint = VaultYellow,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                "LOJA",
                                color = VaultYellow,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Text(
                        text = "COFRE",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("vault_back_button")
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Fechar Cofre",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // Thin subtle gold accent divider below top bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Brush.horizontalGradient(listOf(VaultYellow.copy(alpha = 0.65f), Color(0x33FFFFFF), Color.Transparent)))
            )

            // 3-PANE HORIZONTAL LAYOUT matching reference:
            // [Left Sidebar] | [Middle 3-Col Grid + Rarity Filter] | [Open Right 3D Showcase Stage]
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // 1. LEFT VERTICAL CATEGORY SIDEBAR (amber/gold solid active highlight!)
                Box(
                    modifier = Modifier
                        .width(rm.shopRailWidth)
                        .fillMaxHeight()
                        .background(Color(0xD90A0E18))
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(VaultCategory.entries) { cat ->
                            val active = cat == activeCategory
                            val catCount = remember(cat) { VaultCatalog.itemsFor(cat).size }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .padding(horizontal = if (active) 0.dp else 4.dp, vertical = 2.dp)
                                    .background(
                                        if (active) Brush.horizontalGradient(
                                            listOf(VaultYellow, Color(0xFFE58E12))
                                        ) else Brush.horizontalGradient(
                                            listOf(Color.Transparent, Color.Transparent)
                                        ),
                                        shape = RoundedCornerShape(if (active) 2.dp else 6.dp)
                                    )
                                    .clickable { activeCategory = cat }
                                    .padding(horizontal = 8.dp)
                                    .testTag("vault_cat_${cat.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        vaultCategoryIcon(cat),
                                        contentDescription = cat.label,
                                        tint = if (active) Color(0xFF0A0E18) else Color(0xFFCBD5E1),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        cat.shortLabel,
                                        color = if (active) Color(0xFF0A0E18) else Color(0xFFE2E8F0),
                                        fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "$catCount",
                                    color = if (active) Color(0xFF1F2937) else Color(0xFF94A3B8),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 2. MIDDLE INVENTORY GRID COLUMN (Rarity dropdown + crisp 3-col square tiles)
                Column(
                    modifier = Modifier
                        .weight(if (rm.isCompactWidth) 0.96f else 0.92f)
                        .fillMaxHeight()
                        .background(Color(0xA6090E18))
                        .border(0.8.dp, Color(0x28FFFFFF))
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Rarity filter bar + unlocked counter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF0F172A))
                                    .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(4.dp))
                                    .clickable { showRarityMenu = true }
                                    .padding(horizontal = 8.dp)
                                    .testTag("vault_rarity_filter"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (rarityFilter == "TODAS") "TODAS RARIDADES" else rarityFilter,
                                    color = if (rarityFilter == "TODAS") Color.White else vaultRarityColor(rarityFilter),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    Icons.Filled.ArrowDropDown,
                                    contentDescription = "Filtrar raridade",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showRarityMenu,
                                onDismissRequest = { showRarityMenu = false },
                                modifier = Modifier.background(Color(0xFF0F172A))
                            ) {
                                VAULT_RARITY_FILTERS.forEach { option ->
                                    val optColor = if (option == "TODAS") Color.White else vaultRarityColor(option)
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (option == "TODAS") "TODAS RARIDADES" else option,
                                                color = optColor,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        },
                                        onClick = {
                                            rarityFilter = option
                                            showRarityMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Surface(
                            color = Color(0xFF1E293B),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(0.8.dp, VaultYellow.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "$unlockedCount/${categoryItems.size}",
                                color = VaultYellow,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 7.dp)
                            )
                        }
                    }

                    // 3-Column Square Item Grid
                    val cols = if (rm.isCompactWidth) 2 else 3
                    if (filteredItems.isEmpty()) {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Nenhum item nesta raridade.",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(cols),
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            contentPadding = PaddingValues(bottom = 6.dp)
                        ) {
                            items(filteredItems, key = { it.id }) { item ->
                                val owned = VaultCatalog.isOwned(item, profile)
                                val equipped = isVaultItemEquipped(item, profile, loadout, selectedGlooSkinId)
                                val slotNumber = if (item.category == VaultCategory.EMOTES && item.emoteId != null) {
                                    loadout.equippedEmotes.indexOf(item.emoteId).takeIf { it >= 0 }?.plus(1)
                                } else null
                                VaultItemCard(
                                    item = item,
                                    selectedWeaponId = profile.selectedWeaponId,
                                    selected = item.id == selectedItem.id,
                                    owned = owned,
                                    equipped = equipped,
                                    slotNumber = slotNumber,
                                    onClick = { selectedItem = item }
                                )
                            }
                        }
                    }
                }

                // 3. WIDE OPEN RIGHT 3D SHOWCASE VIEWPORT (drag-to-rotate passes straight through!)
                Box(
                    modifier = Modifier
                        .weight(if (rm.isCompactWidth) 1.12f else 1.38f)
                        .fillMaxHeight()
                ) {
                    // Top-left subtle stage label
                    Surface(
                        color = Color(0x880B111E),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(0.8.dp, Color(0x33FFFFFF)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 6.dp, start = 4.dp)
                    ) {
                        val hintText = when (activeCategory) {
                            VaultCategory.MOCHILAS -> "COSTAS • 360°"
                            VaultCategory.PARAQUEDAS -> "PARAQUEDAS 3D"
                            VaultCategory.EMOTES -> "EMOTE AO VIVO"
                            VaultCategory.GELOS -> "PAREDE 3D"
                            VaultCategory.ARMAS -> "ARMA 3D"
                            else -> "GIRE 360°"
                        }
                        Text(
                            hintText,
                            color = Color(0xFFCBD5E1),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }

                    // Top-right reset rotation + replay emote controls
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (activeCategory == VaultCategory.EMOTES && selectedItem.emoteId != null) {
                            Surface(
                                color = VaultYellow,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clickable { onPlayEmote(selectedItem.emoteId!!) }
                                    .testTag("vault_replay_emote")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.PlayArrow,
                                        contentDescription = "Reproduzir emote",
                                        tint = VaultBgDeep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        "VER",
                                        color = VaultBgDeep,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                        Surface(
                            color = Color(0x880B111E),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, VaultCyan.copy(alpha = 0.45f))
                        ) {
                            IconButton(
                                onClick = onResetRotation,
                                modifier = Modifier.testTag("vault_reset_rotation")
                            ) {
                                Icon(
                                    Icons.Filled.RotateLeft,
                                    contentDescription = "Resetar rotação 3D",
                                    tint = VaultCyan
                                )
                            }
                        }
                    }

                    // Bottom floating info tag + EQUIPAR / EQUIPADO button (leaves center wide open!)
                    val rarityCol = vaultRarityColor(selectedItem.rarity)
                    val isEmoteCategory = selectedItem.category == VaultCategory.EMOTES && selectedItem.emoteId != null
                    val emoteSlotIndex = if (isEmoteCategory) loadout.equippedEmotes.indexOf(selectedItem.emoteId) else -1
                    val buttonEnabled = isEmoteCategory || !isEquipped

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(bottom = 8.dp, start = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Left item name & rarity strip
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp)
                                .background(
                                    Brush.horizontalGradient(listOf(Color(0xD9070B14), Color.Transparent)),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 3.dp, height = 11.dp)
                                        .background(rarityCol)
                                )
                                Text(
                                    text = "${selectedItem.rarity} • ${selectedItem.category.shortLabel}",
                                    color = rarityCol,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = selectedItem.name,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Right crisp EQUIPAR / EQUIPADO / LOJA button
                        Button(
                            onClick = {
                                if (!isOwned) {
                                    onGoShop()
                                } else if (isEmoteCategory || !isEquipped) {
                                    onEquipItem(selectedItem)
                                }
                            },
                            enabled = buttonEnabled,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    isEmoteCategory && isEquipped -> Color(0xFFDC2626)
                                    isOwned -> VaultYellow
                                    else -> VaultCyan
                                },
                                contentColor = if (isEmoteCategory && isEquipped) Color.White else VaultBgDeep,
                                disabledContainerColor = Color(0xB3475569),
                                disabledContentColor = Color(0xFFE2E8F0)
                            ),
                            shape = RoundedCornerShape(4.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag(if (isOwned) "vault_equip_button" else "vault_go_shop_locked")
                        ) {
                            Icon(
                                when {
                                    isEmoteCategory && isEquipped -> Icons.Filled.Close
                                    isEquipped -> Icons.Filled.CheckCircle
                                    !isOwned -> Icons.Filled.Lock
                                    else -> Icons.Filled.Check
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                when {
                                    isEmoteCategory && isEquipped -> "REMOVER #${emoteSlotIndex + 1}"
                                    isEmoteCategory -> "EQUIPAR (${loadout.equippedEmotes.size}/${VaultLoadout.MAX_EQUIPPED_EMOTES})"
                                    isEquipped -> "EQUIPADO"
                                    !isOwned -> "LOJA"
                                    else -> "EQUIPAR"
                                },
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultBalancePill(
    icon: ImageVector,
    tint: Color,
    value: String
) {
    Surface(
        color = VaultGlass,
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
            Text(value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp)
        }
    }
}

@Composable
private fun VaultItemCard(
    item: VaultItemDef,
    selectedWeaponId: String,
    selected: Boolean,
    owned: Boolean,
    equipped: Boolean,
    slotNumber: Int? = null,
    onClick: () -> Unit
) {
    val rarityCol = vaultRarityColor(item.rarity)
    val c1 = vaultHex(item.swatchHex)
    val c2 = vaultHex(item.secondaryHex)
    val realThumb = ShopThumbCache[vaultThumbKey(item, selectedWeaponId)]
    val glooArt = item.targetGlooId?.let { glooSkinDrawableRes(it) }
    val packArt = backpackDrawableRes(item.id)
    val charArt = item.targetCharId?.let { characterDrawableRes(it) } ?: characterDrawableRes(item.id)
    val borderCol = when {
        selected -> VaultYellow
        equipped -> VaultEmerald
        owned -> rarityCol.copy(alpha = 0.72f)
        else -> Color(0xFF334155)
    }

    Surface(
        color = VaultCardBg,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderCol),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable { onClick() }
            .testTag("vault_item_${item.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF141B29), rarityCol.copy(alpha = 0.28f))
                    )
                )
        ) {
            when {
                realThumb != null -> {
                    Image(
                        bitmap = realThumb,
                        contentDescription = item.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .alpha(if (owned) 1f else 0.45f)
                    )
                }
                glooArt != null -> {
                    Image(
                        painter = painterResource(id = glooArt),
                        contentDescription = item.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .alpha(if (owned) 1f else 0.42f)
                    )
                }
                packArt != null -> {
                    Image(
                        painter = painterResource(id = packArt),
                        contentDescription = item.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .alpha(if (owned) 1f else 0.42f)
                    )
                }
                charArt != null -> {
                    Image(
                        painter = painterResource(id = charArt),
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (owned) 1f else 0.45f)
                    )
                }
                item.category == VaultCategory.ARMAS -> {
                    WeaponSkinThumb(
                        skinId = item.targetSkinId ?: "skin_default",
                        primary = c1,
                        secondary = c2,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .alpha(if (owned) 1f else 0.42f)
                    )
                }
                item.category == VaultCategory.MOCHILAS -> {
                    BackpackShapeThumb(
                        backpackId = item.id,
                        primary = c1,
                        secondary = c2,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .alpha(if (owned) 1f else 0.42f)
                    )
                }
                item.category == VaultCategory.ROUPAS -> {
                    CharacterSkinThumb(
                        primary = c1,
                        secondary = c2,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .alpha(if (owned) 1f else 0.45f)
                    )
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0x66050A16))
                            .border(1.dp, c1.copy(alpha = if (owned) 0.8f else 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            vaultCategoryIcon(item.category),
                            contentDescription = item.name,
                            tint = if (owned) Color.White else Color(0xFF64748B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Bottom subtle rarity strip + clean 1-line label overlay
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0xCC060912))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = item.name,
                    color = if (owned) Color.White else Color(0xFF94A3B8),
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Thin glowing rarity bottom edge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(if (owned) rarityCol else Color(0xFF475569))
            )

            // Top-left gold star for equipped items (matching reference!) or slot number for emotes
            if (equipped) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(3.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xD9050A16))
                        .padding(horizontal = 3.dp, vertical = 2.dp)
                ) {
                    if (slotNumber != null) {
                        Text(
                            "#$slotNumber",
                            color = VaultYellow,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    } else {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = "Equipado",
                            tint = VaultYellow,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }

            // Corner lock badge for unowned items
            if (!owned) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xCC050A16))
                        .padding(3.dp)
                ) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = "Bloqueado",
                        tint = Color(0xFFFCA5A5),
                        modifier = Modifier.size(10.dp)
                    )
                }
            }

            // Selected checkmark indicator
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 3.dp, bottom = 18.dp)
                        .size(15.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(VaultYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Selecionado",
                        tint = VaultBgDeep,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}
