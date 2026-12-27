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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameCatalog
import com.example.data.ShopCategory
import com.example.data.ShopItemDef
import com.example.data.ShopSubTab
import com.example.data.UserProfile
import org.json.JSONObject

private val ShopBgNavy = Color(0xFF060C1A)
private val ShopPanelGlass = Color(0xD90A152C)
private val ShopNeonYellow = Color(0xFFFACC15)
private val ShopNeonCyan = Color(0xFF22D3EE)
private val ShopCardBg = Color(0xD00D1B36)
private val ShopDanger = Color(0xFFEF4444)

private fun rarityAccent(rarity: String): Color = when (rarity.uppercase()) {
    "LENDÁRIO" -> Color(0xFFFACC15)
    "ÉPICO" -> Color(0xFFA855F7)
    "RARO" -> Color(0xFF38BDF8)
    else -> Color(0xFF64748B)
}

private fun parseHexColor(hex: String): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(ShopNeonCyan)

internal fun glooSkinDrawableRes(skinId: String): Int? = when (skinId) {
    "gloo_default" -> R.drawable.img_item_gloo_default
    "skin_gloo_lbr" -> R.drawable.img_gloo_lbr_rare
    "skin_gloo_inferno" -> R.drawable.img_gloo_inferno_dragon
    "skin_gloo_cyber" -> R.drawable.img_gloo_cyber_pulse
    "skin_gloo_solar" -> R.drawable.img_gloo_solar_phoenix
    "skin_gloo_hex_aegis" -> R.drawable.img_gloo_hex_aegis
    "skin_gloo_crystal_spire" -> R.drawable.img_gloo_crystal_spire
    else -> null
}

private fun categoryIcon(cat: ShopCategory): ImageVector = when (cat) {
    ShopCategory.DESTAQUES -> Icons.Filled.Star
    ShopCategory.GELOS -> Icons.Filled.AcUnit
    ShopCategory.MODA -> Icons.Filled.Checkroom
    ShopCategory.PACOTES -> Icons.Filled.Inventory2
    ShopCategory.OFERTAS -> Icons.Filled.LocalOffer
    ShopCategory.TOKEN_ROYALE -> Icons.Filled.ConfirmationNumber
    ShopCategory.ARMAS -> Icons.Filled.GpsFixed
    ShopCategory.VEICULOS -> Icons.Filled.DirectionsCar
    ShopCategory.PETS -> Icons.Filled.Pets
}

private fun itemKindIcon(item: ShopItemDef): ImageVector = when {
    item.missingModelFile != null -> Icons.Filled.WarningAmber
    item.kind == "GLOO_SKIN" -> Icons.Filled.AcUnit
    item.kind == "FASHION" -> Icons.Filled.Checkroom
    item.kind == "CHARACTER" -> Icons.Filled.Inventory2
    item.kind == "SKIN" || item.previewType == "WEAPON" -> Icons.Filled.GpsFixed
    item.kind == "VEHICLE" || item.kind == "CAR_SKIN" -> Icons.Filled.DirectionsCar
    item.kind == "PET" || item.kind == "PET_SKIN" -> Icons.Filled.Pets
    item.kind == "TOKEN" -> Icons.Filled.ConfirmationNumber
    else -> Icons.Filled.ViewInAr
}

private fun shopThumbKey(item: ShopItemDef): String = when {
    item.kind == "GLOO_SKIN" || item.previewModelId.startsWith("gloo_wall_") -> "item:${item.previewModelId}"
    item.kind == "CAR_SKIN" || item.kind == "PET_SKIN" -> "item:${item.previewModelId}:${item.targetId}"
    item.previewType == "WEAPON" -> "wskin:${item.previewWeaponId}:${if (item.kind == "SKIN") item.targetId else "skin_default"}"
    item.previewType == "ITEM" -> "item:${item.previewModelId}"
    item.previewType == "CHARACTER" -> "char:${item.previewModelId.ifBlank { item.targetId }}"
    else -> "shop:${item.id}"
}

private fun buildPreviewJson(item: ShopItemDef): String {
    val obj = JSONObject().apply {
        put("previewType", if (item.previewType == "MISSING") "CHARACTER" else item.previewType)
        put("charId", if (item.previewType == "CHARACTER") item.previewModelId else "")
        put("weaponId", item.previewWeaponId)
        put("skinId", if (item.kind == "SKIN") item.targetId else "skin_default")
        put("modelId", item.previewModelId)
        put("variantId", if (item.kind == "CAR_SKIN" || item.kind == "PET_SKIN") item.targetId else "")
        put("thumbKey", shopThumbKey(item))
        item.fashionJson?.let { raw ->
            runCatching { put("fashionStyle", JSONObject(raw)) }
        }
    }
    return obj.toString()
}

@Composable
fun ShopScreen(
    profile: UserProfile,
    selectedGlooSkinId: String = "gloo_default",
    selectedCarSkinId: String = "car_default",
    selectedPetId: String = "pet_chicken_default",
    selectedBackpackId: String = "vault_pack_default",
    onPreviewItem: (String) -> Unit,
    onResetRotation: () -> Unit,
    onBuy: (ShopItemDef) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var activeCategory by remember { mutableStateOf(ShopCategory.DESTAQUES) }
    var activeSubTab by remember { mutableStateOf(ShopSubTab.NORMAL) }
    var searchQuery by remember { mutableStateOf("") }
    var confirmItem by remember { mutableStateOf<ShopItemDef?>(null) }

    val filteredItems = remember(activeCategory, activeSubTab, searchQuery) {
        GameCatalog.itemsFor(activeCategory, activeSubTab, searchQuery)
    }

    var selectedItem by remember {
        mutableStateOf(
            GameCatalog.itemsFor(ShopCategory.DESTAQUES, ShopSubTab.NORMAL, "")
                .firstOrNull() ?: GameCatalog.shopItems.first()
        )
    }

    // Keep selection aligned when switching tabs, categories, or searching
    LaunchedEffect(filteredItems) {
        if (filteredItems.isNotEmpty() && filteredItems.none { it.id == selectedItem.id }) {
            selectedItem = filteredItems.first()
        }
    }

    // Keep live 3D WebView synchronized with currently selected Shop product
    LaunchedEffect(selectedItem.id) {
        onPreviewItem(buildPreviewJson(selectedItem))
    }

    val isItemOwned: (ShopItemDef) -> Boolean = { item ->
        item.targetId == "gloo_default" ||
            item.targetId == "car_default" ||
            item.targetId == "pet_chicken_default" ||
            if (item.kind == "CHARACTER") {
                item.targetId in profile.ownedCharacterIds
            } else {
                item.targetId in profile.ownedSkinIds
            }
    }
    val isItemEquipped: (ShopItemDef) -> Boolean = { item ->
        (item.kind == "CHARACTER" && profile.selectedCharacterId == item.targetId) ||
            (item.kind == "SKIN" && profile.selectedWeaponSkinId == item.targetId) ||
            (item.kind == "GLOO_SKIN" && selectedGlooSkinId == item.targetId) ||
            (item.kind == "CAR_SKIN" && selectedCarSkinId == item.targetId) ||
            (item.kind == "PET_SKIN" && selectedPetId == item.targetId) ||
            (item.kind == "BACKPACK_SKIN" && selectedBackpackId == item.targetId)
    }

    val isOwned = isItemOwned(selectedItem)
    val isEquipped = isItemEquipped(selectedItem)
    val canAfford = (selectedItem.priceGems <= 0 || profile.gems >= selectedItem.priceGems) &&
        (selectedItem.priceCoins <= 0 || profile.coins >= selectedItem.priceCoins)
    val isMissingModel = selectedItem.missingModelFile != null

    val rm = LocalResponsiveMetrics.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.horizontalGradient(
                    0f to ShopBgNavy.copy(alpha = 0.88f),
                    0.22f to Color.Transparent,
                    0.50f to Color.Transparent,
                    0.62f to ShopBgNavy.copy(alpha = 0.72f),
                    1f to ShopBgNavy.copy(alpha = 0.94f)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar: Back + Player pill + Currency counters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = ShopPanelGlass,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ShopNeonCyan.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("shop_back_button")
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar ao Lobby",
                                tint = Color.White
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        color = ShopPanelGlass,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    profile.displayName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "Nv. ${profile.level}",
                                    color = ShopNeonYellow,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Live balances
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CurrencyPill(
                        icon = Icons.Filled.MonetizationOn,
                        iconTint = ShopNeonYellow,
                        value = profile.coins.toString(),
                        borderColor = ShopNeonYellow.copy(alpha = 0.5f)
                    )
                    CurrencyPill(
                        icon = Icons.Filled.Diamond,
                        iconTint = ShopNeonCyan,
                        value = profile.gems.toString(),
                        borderColor = ShopNeonCyan.copy(alpha = 0.55f)
                    )
                }
            }

            // Main horizontal split: Left rail | Open Center-Left 3D viewport | Right product grid
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // LEFT VERTICAL CATEGORY RAIL
                Surface(
                    color = ShopPanelGlass,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ShopNeonCyan.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .width(rm.shopRailWidth)
                        .fillMaxHeight()
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ShopNeonYellow)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.ShoppingCart,
                                    contentDescription = "Loja",
                                    tint = ShopBgNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "LOJA",
                                    color = ShopBgNavy,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                            }
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(ShopCategory.entries) { cat ->
                                val active = cat == activeCategory
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .background(
                                            if (active) Brush.horizontalGradient(
                                                listOf(ShopNeonYellow.copy(alpha = 0.28f), Color.Transparent)
                                            ) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                        )
                                        .border(
                                            width = if (active) 1.dp else 0.dp,
                                            color = if (active) ShopNeonYellow.copy(alpha = 0.7f) else Color.Transparent,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable {
                                            activeCategory = cat
                                            activeSubTab = ShopSubTab.NORMAL
                                            searchQuery = ""
                                        }
                                        .padding(horizontal = 10.dp)
                                        .testTag("shop_cat_${cat.name.lowercase()}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        categoryIcon(cat),
                                        contentDescription = cat.label,
                                        tint = if (active) ShopNeonYellow else Color(0xFFB6C6E3),
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        cat.label,
                                        color = if (active) ShopNeonYellow else Color.White,
                                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // OPEN CENTER-LEFT 3D VIEWPORT (pointer events pass through to Three.js canvas!)
                Box(
                    modifier = Modifier
                        .weight(1.04f)
                        .fillMaxHeight()
                ) {
                    // Subtle rotate hint button top-right of open 3D zone
                    Surface(
                        color = ShopPanelGlass,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ShopNeonCyan.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                    ) {
                        IconButton(
                            onClick = onResetRotation,
                            modifier = Modifier.testTag("shop_reset_rotation")
                        ) {
                            Icon(
                                Icons.Filled.RotateLeft,
                                contentDescription = "Resetar rotação 3D",
                                tint = ShopNeonCyan
                            )
                        }
                    }

                    // Bottom-left selected item summary card (kept compact so gloo walls never clip)
                    Surface(
                        color = ShopPanelGlass,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, rarityAccent(selectedItem.rarity).copy(alpha = 0.75f)),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(bottom = 2.dp)
                    ) {
                        val realThumb = ShopThumbCache[shopThumbKey(selectedItem)]
                        val glooExactArt = glooSkinDrawableRes(selectedItem.targetId)
                        val selectedArtRes = glooExactArt
                            ?: shopProductDrawableRes(selectedItem.targetId, selectedItem.previewModelId)
                        val isGlooSel = selectedItem.kind == "GLOO_SKIN"
                        val isCarSel = selectedItem.kind == "CAR_SKIN"
                        val isPetSel = selectedItem.kind == "PET_SKIN"
                        val isGunGlbSel = selectedItem.previewModelId in setOf("awm_cube", "p90_cat_attacc", "mac10_cat_attacc", "tactical_rifle")
                        val isWepSel = selectedItem.kind == "SKIN" || selectedItem.previewType == "WEAPON" || isGunGlbSel
                        val selRarityCol = rarityAccent(selectedItem.rarity)
                        val selPrimary = parseHexColor(selectedItem.swatchHex)
                        val selSecondary = parseHexColor(selectedItem.secondaryHex)
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = if (isGlooSel) 6.dp else 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            when {
                                selectedArtRes != null -> {
                                    Image(
                                        painter = painterResource(id = selectedArtRes),
                                        contentDescription = selectedItem.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(width = if (isGlooSel || isCarSel || isWepSel) 60.dp else 46.dp, height = if (isGlooSel || isCarSel || isWepSel) 40.dp else 46.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(1.dp, selRarityCol.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                                    )
                                }
                                realThumb != null -> {
                                    Image(
                                        bitmap = realThumb,
                                        contentDescription = selectedItem.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(width = if (isGlooSel || isWepSel || isCarSel) 60.dp else 46.dp, height = if (isGlooSel || isWepSel || isCarSel) 40.dp else 46.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(1.dp, selRarityCol.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                                    )
                                }
                                isCarSel -> {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 62.dp, height = 40.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF060E20))
                                            .border(1.dp, selRarityCol.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                                    ) {
                                        CarSkinThumb(
                                            skinId = selectedItem.targetId,
                                            primary = selPrimary,
                                            secondary = selSecondary,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                isPetSel -> {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF060E20))
                                            .border(1.dp, selRarityCol.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                                    ) {
                                        PetSkinThumb(
                                            primary = selPrimary,
                                            secondary = selSecondary,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                isWepSel -> {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 62.dp, height = 40.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF060E20))
                                            .border(1.dp, selRarityCol.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                                    ) {
                                        WeaponSkinThumb(
                                            skinId = if (selectedItem.kind == "SKIN") selectedItem.targetId else "skin_default",
                                            primary = selPrimary,
                                            secondary = selSecondary,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                selectedItem.kind == "CHARACTER" || selectedItem.kind == "FASHION" -> {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF0A1428))
                                            .border(1.dp, selRarityCol.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                                    ) {
                                        CharacterSkinThumb(
                                            primary = selPrimary,
                                            secondary = selSecondary,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Surface(
                                        color = rarityAccent(selectedItem.rarity).copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(4.dp),
                                        border = BorderStroke(0.8.dp, rarityAccent(selectedItem.rarity).copy(alpha = 0.65f))
                                    ) {
                                        Text(
                                            selectedItem.rarity,
                                            color = rarityAccent(selectedItem.rarity),
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                    Surface(
                                        color = Color(0x55132544),
                                        shape = RoundedCornerShape(4.dp),
                                        border = BorderStroke(0.8.dp, ShopNeonCyan.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            selectedItem.category.label,
                                            color = Color(0xFFBAE6FD),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                    Text(
                                        if (isMissingModel) "SEM .GLB" else "3D",
                                        color = if (isMissingModel) Color(0xFFFBBF24) else ShopNeonCyan,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    selectedItem.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val statusText = when {
                                        isEquipped -> "EQUIPADO"
                                        isOwned -> "NO COFRE"
                                        selectedItem.priceGems > 0 -> "${selectedItem.priceGems} DIAMANTES"
                                        selectedItem.priceCoins > 0 -> "${selectedItem.priceCoins} OURO"
                                        else -> "GRÁTIS"
                                    }
                                    val statusCol = when {
                                        isEquipped -> Color(0xFF34D399)
                                        isOwned -> ShopNeonCyan
                                        else -> ShopNeonYellow
                                    }
                                    Text(
                                        statusText,
                                        color = statusCol,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    val origPrice = when {
                                        selectedItem.priceGems > 0 && selectedItem.originalPriceGems > selectedItem.priceGems -> "${selectedItem.originalPriceGems}"
                                        selectedItem.priceCoins > 0 && selectedItem.originalPriceCoins > selectedItem.priceCoins -> "${selectedItem.originalPriceCoins}"
                                        else -> null
                                    }
                                    if (origPrice != null && !isOwned) {
                                        Text(
                                            origPrice,
                                            color = Color(0xFF94A3B8),
                                            fontSize = 8.5.sp,
                                            textDecoration = TextDecoration.LineThrough
                                        )
                                    }
                                }
                                if (selectedItem.missingModelFile != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0x55EF4444))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.WarningAmber,
                                            contentDescription = "Modelo ausente",
                                            tint = Color(0xFFFDE047),
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "Arquivo necessário: ${selectedItem.missingModelFile}",
                                            color = Color(0xFFFDE047),
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // RIGHT PANEL: Sub-tabs + Search + Product Grid + Big Yellow COMPRAR Button
                Column(
                    modifier = Modifier
                        .weight(1.24f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ShopPanelGlass)
                        .border(1.dp, ShopNeonCyan.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(6.dp)
                ) {
                    // Category header bar or sub-tabs (sub-tabs shown only on DESTAQUES)
                    if (activeCategory == ShopCategory.DESTAQUES && searchQuery.isBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ShopSubTab.entries.forEach { tab ->
                                val sel = tab == activeSubTab
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (sel) ShopNeonYellow else Color(0x66132544))
                                        .clickable { activeSubTab = tab }
                                        .testTag("shop_subtab_${tab.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        tab.label,
                                        color = if (sel) ShopBgNavy else Color(0xFFDBEAFE),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x88102242))
                                .border(1.dp, ShopNeonCyan.copy(alpha = 0.28f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    if (searchQuery.isNotBlank()) Icons.Filled.Search else categoryIcon(activeCategory),
                                    contentDescription = null,
                                    tint = ShopNeonYellow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    if (searchQuery.isNotBlank()) "RESULTADOS DA BUSCA" else activeCategory.label,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                            }
                            Surface(
                                color = ShopNeonYellow.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, ShopNeonYellow.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    "${filteredItems.size} ${if (filteredItems.size == 1) "ITEM" else "ITENS"}",
                                    color = ShopNeonYellow,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Search bar with clear button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x99071022))
                            .border(1.dp, ShopNeonCyan.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(start = 10.dp, end = if (searchQuery.isNotEmpty()) 0.dp else 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = "Buscar item",
                            tint = ShopNeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 12.sp),
                            cursorBrush = SolidColor(ShopNeonYellow),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("shop_search_input"),
                            decorationBox = { inner ->
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        "Buscar gelo, skins, roupas, armas...",
                                        color = Color(0xFF64748B),
                                        fontSize = 12.sp
                                    )
                                }
                                inner()
                            }
                        )
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("shop_search_clear")
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "Limpar busca",
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // 2-column Product Grid so wide 16:9 gloo wall skins show cleanly
                    if (filteredItems.isEmpty()) {
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Nenhum item encontrado para \"$searchQuery\"",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(8.dp))
                                TextButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Limpar busca", color = ShopNeonYellow, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 4.dp)
                        ) {
                            items(filteredItems, key = { it.id }) { item ->
                                ShopProductCard(
                                    item = item,
                                    selected = item.id == selectedItem.id,
                                    owned = isItemOwned(item),
                                    equipped = isItemEquipped(item),
                                    onClick = { selectedItem = item }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Bottom yellow COMPRAR / EQUIPAR CTA button
                    Button(
                        onClick = {
                            if (isMissingModel) return@Button
                            if (isOwned) {
                                onBuy(selectedItem)
                            } else {
                                confirmItem = selectedItem
                            }
                        },
                        enabled = !isMissingModel && !isEquipped && (isOwned || canAfford),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isOwned) ShopNeonCyan else ShopNeonYellow,
                            contentColor = ShopBgNavy,
                            disabledContainerColor = if (isEquipped) Color(0x4410B981) else Color(0xFF334155),
                            disabledContentColor = if (isEquipped) Color(0xFF6EE7B7) else Color(0xFF94A3B8)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("shop_buy_button")
                    ) {
                        val ctaIcon = when {
                            isMissingModel -> Icons.Filled.WarningAmber
                            isEquipped -> Icons.Filled.CheckCircle
                            isOwned && selectedItem.kind == "GLOO_SKIN" -> Icons.Filled.Shield
                            else -> Icons.Filled.ShoppingCart
                        }
                        Icon(
                            ctaIcon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        val label = when {
                            isMissingModel -> "MODELO .GLB NECESSÁRIO"
                            isEquipped -> "EQUIPADO"
                            isOwned && (
                                selectedItem.kind == "CHARACTER" ||
                                    selectedItem.kind == "SKIN" ||
                                    selectedItem.kind == "GLOO_SKIN" ||
                                    selectedItem.kind == "CAR_SKIN" ||
                                    selectedItem.kind == "PET_SKIN" ||
                                    selectedItem.kind == "BACKPACK_SKIN"
                                ) -> "EQUIPAR"
                            isOwned -> "JÁ ADQUIRIDO"
                            !canAfford -> "SALDO INSUFICIENTE"
                            selectedItem.priceGems > 0 -> "COMPRAR • ${selectedItem.priceGems} 💎"
                            selectedItem.priceCoins > 0 -> "COMPRAR • ${selectedItem.priceCoins} OURO"
                            else -> "RESGATAR GRÁTIS"
                        }
                        Text(label, fontWeight = FontWeight.Black, fontSize = 13.sp)
                    }
                }
            }
        }
    }

    // Confirmation Dialog before deducting coins or gems
    confirmItem?.let { item ->
        val priceText = when {
            item.priceGems > 0 -> "${item.priceGems} diamantes"
            item.priceCoins > 0 -> "${item.priceCoins} moedas de ouro"
            else -> "grátis"
        }
        AlertDialog(
            onDismissRequest = { confirmItem = null },
            containerColor = Color(0xFF0F1B33),
            title = {
                Text(
                    "Confirmar compra",
                    color = ShopNeonYellow,
                    fontWeight = FontWeight.Black
                )
            },
            text = {
                Text(
                    "Deseja adquirir \"${item.name}\" por $priceText? O item será salvo permanentemente no seu inventário.",
                    color = Color(0xFFE2E8F0)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onBuy(item)
                        confirmItem = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ShopNeonYellow,
                        contentColor = ShopBgNavy
                    ),
                    modifier = Modifier.testTag("shop_confirm_buy_button")
                ) {
                    Text("CONFIRMAR", fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmItem = null }) {
                    Text("CANCELAR", color = ShopNeonCyan)
                }
            }
        )
    }
}

@Composable
private fun CurrencyPill(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    borderColor: Color
) {
    Surface(
        color = ShopPanelGlass,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                value,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun ShopProductCard(
    item: ShopItemDef,
    selected: Boolean,
    owned: Boolean,
    equipped: Boolean,
    onClick: () -> Unit
) {
    val accentCol = rarityAccent(item.rarity)
    val borderCol = when {
        selected -> ShopNeonYellow
        equipped -> Color(0xFF10B981)
        else -> accentCol.copy(alpha = 0.65f)
    }
    val swatchCol = parseHexColor(item.swatchHex)
    val realThumb = ShopThumbCache[shopThumbKey(item)]
    val glooExactArt = glooSkinDrawableRes(item.targetId)
    val productArtRes = shopProductDrawableRes(item.targetId, item.previewModelId)

    val rm = LocalResponsiveMetrics.current
    Surface(
        color = ShopCardBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderCol),
        modifier = Modifier
            .fillMaxWidth()
            .height(rm.shopCardHeight)
            .clickable { onClick() }
            .testTag("shop_item_${item.id}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top artwork showcase area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(swatchCol.copy(alpha = 0.42f), Color(0xFF0A1428))
                        )
                    )
            ) {
                val secondaryCol = parseHexColor(item.secondaryHex)
                val isGunGlbCard = item.previewModelId in setOf("awm_cube", "p90_cat_attacc", "mac10_cat_attacc", "tactical_rifle")
                when {
                    glooExactArt != null -> {
                        Image(
                            painter = painterResource(id = glooExactArt),
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    productArtRes != null -> {
                        Image(
                            painter = painterResource(id = productArtRes),
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    realThumb != null -> {
                        Image(
                            bitmap = realThumb,
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    item.kind == "CAR_SKIN" -> {
                        CarSkinThumb(
                            skinId = item.targetId,
                            primary = swatchCol,
                            secondary = secondaryCol,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    item.kind == "PET_SKIN" -> {
                        PetSkinThumb(
                            primary = swatchCol,
                            secondary = secondaryCol,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    item.kind == "SKIN" || item.previewType == "WEAPON" || isGunGlbCard -> {
                        WeaponSkinThumb(
                            skinId = if (item.kind == "SKIN") item.targetId else "skin_default",
                            primary = swatchCol,
                            secondary = secondaryCol,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    item.kind == "BACKPACK_SKIN" || item.previewModelId == "mochila_militar" -> {
                        BackpackShapeThumb(
                            backpackId = if (item.kind == "BACKPACK_SKIN") item.targetId else "vault_pack_default",
                            primary = swatchCol,
                            secondary = secondaryCol,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    item.kind == "CHARACTER" || item.kind == "FASHION" -> {
                        CharacterSkinThumb(
                            primary = swatchCol,
                            secondary = secondaryCol,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0x66060C1A))
                                .border(1.dp, swatchCol.copy(alpha = 0.65f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                itemKindIcon(item),
                                contentDescription = item.name,
                                tint = if (item.missingModelFile != null) Color(0xFFFDE047) else swatchCol,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Discount tag top-left
                if (item.discountPercent > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .clip(RoundedCornerShape(bottomEnd = 8.dp))
                            .background(ShopNeonYellow)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            "-${item.discountPercent}%",
                            color = ShopBgNavy,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp
                        )
                    }
                }

                // Status badge top-right
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            when {
                                item.missingModelFile != null -> ShopDanger.copy(alpha = 0.88f)
                                equipped -> Color(0xEE10B981)
                                owned -> Color(0xDD0891B2)
                                else -> Color(0xBB060C1A)
                            }
                        )
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        when {
                            item.missingModelFile != null -> "SEM GLB"
                            equipped -> "EQUIP."
                            owned -> "OK"
                            item.shapeTag != null -> item.shapeTag
                            item.kind == "GLOO_SKIN" -> com.example.data.GlooSkinCatalog.byId(item.targetId).shapeLabel
                            else -> "3D"
                        },
                        color = if (equipped) ShopBgNavy else Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Rarity divider line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .background(accentCol.copy(alpha = 0.85f))
            )

            // Solid dark bottom info strip for high legibility
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF091326))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    item.name,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        item.rarity,
                        color = accentCol,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        val isGems = item.priceGems > 0
                        val price = if (isGems) item.priceGems else item.priceCoins
                        val orig = if (isGems) item.originalPriceGems else item.originalPriceCoins
                        if (orig > price) {
                            Text(
                                orig.toString(),
                                color = Color(0xFF64748B),
                                fontSize = 8.sp,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                        if (price > 0) {
                            Icon(
                                if (isGems) Icons.Filled.Diamond else Icons.Filled.MonetizationOn,
                                contentDescription = null,
                                tint = if (isGems) ShopNeonCyan else ShopNeonYellow,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Text(
                            if (price == 0) "GRÁTIS" else price.toString(),
                            color = when {
                                price == 0 -> Color(0xFF6EE7B7)
                                isGems -> ShopNeonCyan
                                else -> ShopNeonYellow
                            },
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}
