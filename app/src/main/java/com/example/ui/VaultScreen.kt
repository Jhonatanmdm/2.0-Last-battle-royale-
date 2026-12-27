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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DryCleaning
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Masks
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Paragliding
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.GlooSkinCatalog
import com.example.data.UserProfile
import com.example.data.VaultCatalog
import com.example.data.VaultCategory
import com.example.data.VaultItemDef
import com.example.data.VaultLoadout
import org.json.JSONObject

private val VaultBgDeep = Color(0xFF050A16)
private val VaultGlass = Color(0xDF09142B)
private val VaultCardBg = Color(0xE00C1A35)
private val VaultYellow = Color(0xFFFACC15)
private val VaultCyan = Color(0xFF22D3EE)
private val VaultEmerald = Color(0xFF10B981)

private fun vaultRarityColor(rarity: String): Color = when (rarity.uppercase()) {
    "LENDÁRIO" -> Color(0xFFFACC15)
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
    VaultCategory.ARMAS -> "wskin:$selectedWeaponId:${item.targetSkinId ?: "skin_default"}"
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
            obj.put("previewType", "WEAPON")
            obj.put("weaponId", profile.selectedWeaponId)
            obj.put("skinId", item.targetSkinId ?: "skin_default")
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
            obj.put("emoteId", item.emoteId ?: "emote_aura")
        }
        else -> {
            // CABELO, CAMISAS, CALCAS, SAPATOS, CAPACETES, MASCARAS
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
    val categoryItems = remember(activeCategory) { VaultCatalog.itemsFor(activeCategory) }
    var selectedItem by remember {
        mutableStateOf(
            categoryItems.firstOrNull { isVaultItemEquipped(it, profile, loadout, selectedGlooSkinId) }
                ?: categoryItems.first()
        )
    }

    LaunchedEffect(activeCategory) {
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

    val rm = LocalResponsiveMetrics.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    0f to VaultBgDeep.copy(alpha = 0.92f),
                    0.22f to VaultBgDeep.copy(alpha = 0.14f),
                    0.48f to Color.Transparent,
                    0.60f to VaultBgDeep.copy(alpha = 0.78f),
                    1f to VaultBgDeep.copy(alpha = 0.96f)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar: Back + COFRE title + balances + Shop button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = VaultGlass,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, VaultCyan.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("vault_back_button")
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar ao Lobby",
                                tint = Color.White
                            )
                        }
                    }

                    Surface(
                        color = VaultGlass,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, VaultYellow.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                Icons.Filled.Inventory2,
                                contentDescription = "Cofre",
                                tint = VaultYellow,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                "COFRE",
                                color = VaultYellow,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                            if (!rm.isCompactWidth) {
                                Text(
                                    "• INVENTÁRIO",
                                    color = Color(0xFF94A3B8),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VaultBalancePill(Icons.Filled.MonetizationOn, VaultYellow, profile.coins.toString())
                    VaultBalancePill(Icons.Filled.Diamond, VaultCyan, profile.gems.toString())
                    Surface(
                        color = VaultYellow,
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onGoShop() }
                            .testTag("vault_open_shop")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Filled.ShoppingCart,
                                contentDescription = "Abrir Loja",
                                tint = VaultBgDeep,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                "LOJA",
                                color = VaultBgDeep,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }
            }

            // Main horizontal 16:9 split: Left Sidebar | Open Center 3D Stage | Right Item Grid
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // LEFT VERTICAL CATEGORY SIDEBAR (12 categories)
                Surface(
                    color = VaultGlass,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, VaultCyan.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .width(rm.shopRailWidth)
                        .fillMaxHeight()
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(VaultCategory.entries) { cat ->
                            val active = cat == activeCategory
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .background(
                                        if (active) Brush.horizontalGradient(
                                            listOf(VaultYellow.copy(alpha = 0.28f), Color.Transparent)
                                        ) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                    )
                                    .border(
                                        width = if (active) 1.dp else 0.dp,
                                        color = if (active) VaultYellow.copy(alpha = 0.72f) else Color.Transparent,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable { activeCategory = cat }
                                    .padding(horizontal = 9.dp)
                                    .testTag("vault_cat_${cat.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    vaultCategoryIcon(cat),
                                    contentDescription = cat.label,
                                    tint = if (active) VaultYellow else Color(0xFFB6C6E3),
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    cat.shortLabel,
                                    color = if (active) VaultYellow else Color.White,
                                    fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // OPEN CENTER 3D CHARACTER/ITEM VIEWPORT (drag-to-rotate passes straight through!)
                Box(
                    modifier = Modifier
                        .weight(1.04f)
                        .fillMaxHeight()
                ) {
                    // Subtle context chip top-left
                    Surface(
                        color = VaultGlass,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, VaultCyan.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                    ) {
                        val hintText = when (activeCategory) {
                            VaultCategory.MOCHILAS -> "COSTAS • GIRE 360°"
                            VaultCategory.PARAQUEDAS -> "PARAQUEDAS 3D"
                            VaultCategory.EMOTES -> "ANIMAÇÃO AO VIVO"
                            VaultCategory.GELOS -> "PAREDE 3D • GIRE"
                            VaultCategory.ARMAS -> "SKIN DE ARMA 3D"
                            else -> "PERSONAGEM 3D • GIRE"
                        }
                        Text(
                            hintText,
                            color = VaultCyan,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }

                    // Top-right reset rotation + replay emote action
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (activeCategory == VaultCategory.EMOTES && selectedItem.emoteId != null) {
                            Surface(
                                color = VaultYellow,
                                shape = CircleShape,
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
                            color = VaultGlass,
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

                    // Bottom-center selected item showcase + EQUIPAR / EQUIPADO / BLOQUEADO CTA
                    val rarityCol = vaultRarityColor(selectedItem.rarity)
                    val glooArt = selectedItem.targetGlooId?.let { glooSkinDrawableRes(it) }
                    val packArt = backpackDrawableRes(selectedItem.id)
                    val charArt = selectedItem.targetCharId?.let { characterDrawableRes(it) }
                        ?: characterDrawableRes(selectedItem.id)
                    Surface(
                        color = VaultGlass,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, rarityCol.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(bottom = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val c1 = vaultHex(selectedItem.swatchHex)
                                val c2 = vaultHex(selectedItem.secondaryHex)
                                val selRealThumb = ShopThumbCache[vaultThumbKey(selectedItem, profile.selectedWeaponId)]
                                when {
                                    selRealThumb != null -> {
                                        val wideThumb = selectedItem.category == VaultCategory.GELOS || selectedItem.category == VaultCategory.ARMAS
                                        Image(
                                            bitmap = selRealThumb,
                                            contentDescription = selectedItem.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(width = if (wideThumb) 58.dp else 44.dp, height = if (wideThumb) 36.dp else 44.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .border(1.dp, rarityCol, RoundedCornerShape(8.dp))
                                        )
                                    }
                                    glooArt != null -> {
                                        Image(
                                            painter = painterResource(id = glooArt),
                                            contentDescription = selectedItem.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(width = 58.dp, height = 36.dp)
                                                .clip(RoundedCornerShape(7.dp))
                                                .border(1.dp, rarityCol, RoundedCornerShape(7.dp))
                                        )
                                    }
                                    packArt != null -> {
                                        Image(
                                            painter = painterResource(id = packArt),
                                            contentDescription = selectedItem.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .border(1.dp, rarityCol, RoundedCornerShape(8.dp))
                                        )
                                    }
                                    selectedItem.category == VaultCategory.ARMAS -> {
                                        Box(
                                            modifier = Modifier
                                                .size(width = 58.dp, height = 36.dp)
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(Color(0xFF0A1428))
                                                .border(1.dp, rarityCol, RoundedCornerShape(7.dp))
                                        ) {
                                            WeaponSkinThumb(
                                                skinId = selectedItem.targetSkinId ?: "skin_default",
                                                primary = c1,
                                                secondary = c2,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                    selectedItem.category == VaultCategory.MOCHILAS -> {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFF0A1428))
                                                .border(1.dp, rarityCol, RoundedCornerShape(8.dp))
                                        ) {
                                            BackpackShapeThumb(
                                                backpackId = selectedItem.id,
                                                primary = c1,
                                                secondary = c2,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                    selectedItem.category == VaultCategory.ROUPAS -> {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFF0A1428))
                                                .border(1.dp, rarityCol, RoundedCornerShape(8.dp))
                                        ) {
                                            CharacterSkinThumb(
                                                primary = c1,
                                                secondary = c2,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                    else -> {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Brush.linearGradient(listOf(c1, c2)))
                                                .border(1.dp, rarityCol, RoundedCornerShape(8.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                vaultCategoryIcon(selectedItem.category),
                                                contentDescription = selectedItem.name,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Surface(
                                            color = rarityCol.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(4.dp),
                                            border = BorderStroke(0.8.dp, rarityCol.copy(alpha = 0.65f))
                                        ) {
                                            Text(
                                                selectedItem.rarity,
                                                color = rarityCol,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Black,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                        Surface(
                                            color = Color(0x55132544),
                                            shape = RoundedCornerShape(4.dp),
                                            border = BorderStroke(0.8.dp, VaultCyan.copy(alpha = 0.35f))
                                        ) {
                                            Text(
                                                selectedItem.category.label.uppercase(),
                                                color = Color(0xFFBAE6FD),
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                        if (isEquipped) {
                                            Text(
                                                "EM USO",
                                                color = VaultEmerald,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        } else if (!isOwned) {
                                            Text(
                                                "BLOQUEADO",
                                                color = Color(0xFFF87171),
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        } else {
                                            Text(
                                                "LIBERADO",
                                                color = VaultCyan,
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                        }
                                    }
                                    Text(
                                        selectedItem.name,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        selectedItem.description,
                                        color = Color(0xFFCBD5E1),
                                        fontSize = 9.5.sp,
                                        lineHeight = 12.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            val isEmoteCategory = selectedItem.category == VaultCategory.EMOTES && selectedItem.emoteId != null
                            val emoteSlotIndex = if (isEmoteCategory) loadout.equippedEmotes.indexOf(selectedItem.emoteId) else -1
                            val buttonEnabled = isEmoteCategory || !isEquipped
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
                                    disabledContainerColor = Color(0x4410B981),
                                    disabledContentColor = Color(0xFF6EE7B7)
                                ),
                                shape = RoundedCornerShape(9.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag(if (isOwned) "vault_equip_button" else "vault_go_shop_locked")
                            ) {
                                Icon(
                                    when {
                                        isEmoteCategory && isEquipped -> Icons.Filled.Close
                                        isEquipped -> Icons.Filled.CheckCircle
                                        !isOwned -> Icons.Filled.Lock
                                        else -> vaultCategoryIcon(selectedItem.category)
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    when {
                                        isEmoteCategory && isEquipped -> "REMOVER DO SLOT #${emoteSlotIndex + 1}"
                                        isEmoteCategory -> "EQUIPAR (${loadout.equippedEmotes.size}/${VaultLoadout.MAX_EQUIPPED_EMOTES})"
                                        isEquipped -> "EQUIPADO"
                                        !isOwned -> "BLOQUEADO • DESBLOQUEAR NA LOJA"
                                        else -> "EQUIPAR"
                                    },
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }

                // RIGHT PANEL: Organized Inventory Grid
                Column(
                    modifier = Modifier
                        .weight(1.22f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(VaultGlass)
                        .border(1.dp, VaultCyan.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(7.dp)
                ) {
                    // Category Header + unlocked count pill + sleek collection progress bar
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x99102242))
                            .border(1.dp, VaultCyan.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    vaultCategoryIcon(activeCategory),
                                    contentDescription = null,
                                    tint = VaultYellow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    activeCategory.label.uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                            }
                            Surface(
                                color = VaultYellow.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, VaultYellow.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    if (activeCategory == VaultCategory.EMOTES) {
                                        "EQUIPADOS ${loadout.equippedEmotes.size}/${VaultLoadout.MAX_EQUIPPED_EMOTES}"
                                    } else {
                                        "$unlockedCount/${categoryItems.size} LIBERADOS"
                                    },
                                    color = VaultYellow,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        val pct = if (categoryItems.isNotEmpty()) unlockedCount.toFloat() / categoryItems.size else 0f
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0x55334155))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(pct.coerceIn(0f, 1f))
                                    .fillMaxHeight()
                                    .background(Brush.horizontalGradient(listOf(VaultCyan, VaultYellow)))
                            )
                        }
                    }

                    Spacer(Modifier.height(7.dp))

                    val cols = if (activeCategory == VaultCategory.GELOS) 2 else rm.vaultGridColumns
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(cols),
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        contentPadding = PaddingValues(bottom = 6.dp)
                    ) {
                        items(categoryItems, key = { it.id }) { item ->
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
    val borderCol = when {
        selected -> VaultYellow
        equipped -> VaultEmerald
        owned -> rarityCol.copy(alpha = 0.65f)
        else -> Color(0xFF334155)
    }

    val rm = LocalResponsiveMetrics.current
    Surface(
        color = VaultCardBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderCol),
        modifier = Modifier
            .fillMaxWidth()
            .height(
                if (glooArt != null || packArt != null || item.category == VaultCategory.GELOS) rm.vaultCardHeight
                else (rm.vaultCardHeight - 8.dp).coerceAtLeast(86.dp)
            )
            .clickable { onClick() }
            .testTag("vault_item_${item.id}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Brush.radialGradient(listOf(c1.copy(alpha = 0.55f), c2.copy(alpha = 0.85f))))
            ) {
                when {
                    realThumb != null -> {
                        Image(
                            bitmap = realThumb,
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(if (owned) 1f else 0.48f)
                        )
                    }
                    glooArt != null -> {
                        Image(
                            painter = painterResource(id = glooArt),
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(if (owned) 1f else 0.42f)
                        )
                    }
                    packArt != null -> {
                        Image(
                            painter = painterResource(id = packArt),
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(if (owned) 1f else 0.42f)
                        )
                    }
                    item.category == VaultCategory.ARMAS -> {
                        WeaponSkinThumb(
                            skinId = item.targetSkinId ?: "skin_default",
                            primary = c1,
                            secondary = c2,
                            modifier = Modifier
                                .fillMaxSize()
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
                                .alpha(if (owned) 1f else 0.42f)
                        )
                    }
                    item.category == VaultCategory.ROUPAS -> {
                        CharacterSkinThumb(
                            primary = c1,
                            secondary = c2,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(if (owned) 1f else 0.42f)
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(40.dp)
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

                // Shape pill on gloo walls, backpacks & character skins
                val tagLabel = item.shapeTag ?: item.targetGlooId?.let { GlooSkinCatalog.byId(it).shapeLabel }
                if (tagLabel != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xCC050A16))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(tagLabel, color = VaultCyan, fontSize = 7.5.sp, fontWeight = FontWeight.Black)
                    }
                }

                // Equipped badge (shows slot #1-#5 for Emotes!)
                if (equipped) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (slotNumber != null) VaultYellow else VaultEmerald)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            if (slotNumber != null) "#$slotNumber" else "EQUIP.",
                            color = VaultBgDeep,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Distinct locked overlay when player doesn't own the item
                if (!owned) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x88040812))
                    ) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xCC0F172A))
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                Icons.Filled.Lock,
                                contentDescription = "Bloqueado",
                                tint = Color(0xFFFCA5A5),
                                modifier = Modifier.size(10.dp)
                            )
                            Text("LOJA", color = Color(0xFFFCA5A5), fontSize = 7.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(if (owned) rarityCol else Color(0xFF475569))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF081226))
                    .padding(horizontal = 6.dp, vertical = 5.dp)
            ) {
                Text(
                    item.name,
                    color = if (owned) Color.White else Color(0xFF94A3B8),
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    item.rarity,
                    color = if (owned) rarityCol else Color(0xFF64748B),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 7.5.sp,
                    maxLines = 1
                )
            }
        }
    }
}
