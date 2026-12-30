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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameCatalog
import com.example.data.GlooSkinCatalog
import com.example.data.ShopCategory
import com.example.data.ShopItemDef
import com.example.data.ShopSubTab
import androidx.compose.foundation.Canvas
import androidx.compose.material3.ripple
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.example.ui.theme.BarlowCondensedFont
import com.example.data.UserProfile
import org.json.JSONObject

// Original Last Stand identity: Deep Navy, Black, Gold Yellow, Cyan Accents
private val ShopBgNavy = Color(0xFF050A16)
private val ShopBgNavyMid = Color(0xFF0A1429)
private val ShopPanelGlass = Color(0xE80A142B)
private val ShopCardBg = Color(0xFF0C1833)
private val ShopNeonYellow = Color(0xFFFACC15)
private val ShopAmber = Color(0xFFF59E0B)
private val ShopNeonCyan = Color(0xFF22D3EE)
private val ShopDanger = Color(0xFFEF4444)
private val ShopEmerald = Color(0xFF10B981)

private fun rarityAccent(rarity: String): Color = when (rarity.uppercase()) {
    "LENDÁRIO" -> Color(0xFFFACC15)
    "ÉPICO" -> Color(0xFF38BDF8)
    "RARO" -> Color(0xFF22D3EE)
    else -> Color(0xFF94A3B8)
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

    val rm = LocalResponsiveMetrics.current
    var activeCategory by remember { mutableStateOf(ShopCategory.DESTAQUES) }
    var activeSubTab by remember { mutableStateOf(ShopSubTab.NORMAL) }
    var searchQuery by remember { mutableStateOf("") }
    var confirmItem by remember { mutableStateOf<ShopItemDef?>(null) }
    var inspect3D by remember { mutableStateOf(false) }

    val filteredItems = remember(activeCategory, activeSubTab, searchQuery) {
        GameCatalog.itemsFor(activeCategory, activeSubTab, searchQuery)
    }

    var selectedItem by remember {
        mutableStateOf(
            GameCatalog.itemsFor(ShopCategory.DESTAQUES, ShopSubTab.NORMAL, "")
                .firstOrNull() ?: GameCatalog.shopItems.first()
        )
    }

    LaunchedEffect(filteredItems) {
        if (filteredItems.isNotEmpty() && filteredItems.none { it.id == selectedItem.id }) {
            selectedItem = filteredItems.first()
        }
    }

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

    val onPrimaryAction: () -> Unit = {
        if (!isMissingModel) {
            if (isOwned) {
                onBuy(selectedItem)
            } else {
                confirmItem = selectedItem
            }
        }
    }

    val bgAlpha = if (inspect3D) 0.14f else 0.78f
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (inspect3D) {
                    Brush.verticalGradient(
                        listOf(
                            Color(0x990A224A),
                            Color.Transparent,
                            Color(0x99081B3A)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0D2754).copy(alpha = bgAlpha),
                            Color(0xFF103266).copy(alpha = 0.84f),
                            Color(0xFF081C3E).copy(alpha = 0.90f)
                        )
                    )
                }
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        if (inspect3D) {
            // Fullscreen live 3D inspection overlay (pointer events pass through middle to Three.js canvas!)
            ShopInspect3DOverlay(
                item = selectedItem,
                isOwned = isOwned,
                isEquipped = isEquipped,
                canAfford = canAfford,
                isMissingModel = isMissingModel,
                onResetRotation = onResetRotation,
                onClose3D = { inspect3D = false },
                onPrimaryAction = onPrimaryAction
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // 1. Compact Mobile-First Header (Profile, Level, Coins, Diamonds)
                ShopTopHeader(
                    profile = profile,
                    onBack = onBack
                )

                // 2. Compact Horizontal Category Navigation Bar
                ShopHorizontalCategories(
                    activeCategory = activeCategory,
                    onSelectCategory = { cat ->
                        activeCategory = cat
                        activeSubTab = ShopSubTab.NORMAL
                        searchQuery = ""
                    }
                )

                Spacer(Modifier.height(6.dp))

                if (rm.isPortrait) {
                    // VERTICAL PHONE LAYOUT (Mobile-First, 2 columns, enlarged preview + sticky COMPRAR)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp)
                    ) {
                        ShopControlsBlock(
                            activeCategory = activeCategory,
                            activeSubTab = activeSubTab,
                            searchQuery = searchQuery,
                            resultCount = filteredItems.size,
                            onSelectSubTab = { activeSubTab = it },
                            onSearchChange = { searchQuery = it }
                        )

                        Spacer(Modifier.height(8.dp))

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 12.dp)
                        ) {
                            // Full-width Enlarged Preview of Selected Product
                            item(span = { GridItemSpan(2) }, key = "selected_preview_card") {
                                ShopPreviewCard(
                                    item = selectedItem,
                                    isOwned = isOwned,
                                    isEquipped = isEquipped,
                                    isMissingModel = isMissingModel,
                                    compact = false,
                                    onInspect3D = { inspect3D = true },
                                    onResetRotation = onResetRotation,
                                    showBuyButton = false,
                                    canAfford = canAfford,
                                    onPrimaryAction = onPrimaryAction
                                )
                            }

                            if (filteredItems.isEmpty()) {
                                item(span = { GridItemSpan(2) }, key = "empty_search_state") {
                                    ShopEmptyState(
                                        query = searchQuery,
                                        onClear = { searchQuery = "" }
                                    )
                                }
                            } else {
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

                        // Sticky Accessible Bottom Buy Bar
                        ShopStickyBuyFooter(
                            item = selectedItem,
                            isOwned = isOwned,
                            isEquipped = isEquipped,
                            canAfford = canAfford,
                            isMissingModel = isMissingModel,
                            onPrimaryAction = onPrimaryAction
                        )
                    }
                } else {
                    // LANDSCAPE LAYOUT (Responsive split: grid left + enlarged preview & big COMPRAR right)
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp)
                            .padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Left: Sub-tabs + Full-width Search + Smooth 2/3-col Product Grid
                        Column(
                            modifier = Modifier
                                .weight(if (rm.isCompactWidth) 1.24f else 1.38f)
                                .fillMaxHeight()
                        ) {
                            ShopControlsBlock(
                                activeCategory = activeCategory,
                                activeSubTab = activeSubTab,
                                searchQuery = searchQuery,
                                resultCount = filteredItems.size,
                                onSelectSubTab = { activeSubTab = it },
                                onSearchChange = { searchQuery = it }
                            )

                            Spacer(Modifier.height(6.dp))

                            if (filteredItems.isEmpty()) {
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ShopEmptyState(
                                        query = searchQuery,
                                        onClear = { searchQuery = "" }
                                    )
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(rm.shopGridColumns),
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(bottom = 6.dp)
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
                        }

                        // Right: Enlarged Selected Product Showcase + Big Yellow COMPRAR Button
                        Column(
                            modifier = Modifier
                                .weight(if (rm.isCompactWidth) 0.90f else 0.88f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            ShopPreviewCard(
                                item = selectedItem,
                                isOwned = isOwned,
                                isEquipped = isEquipped,
                                isMissingModel = isMissingModel,
                                compact = rm.isCompactHeight,
                                onInspect3D = { inspect3D = true },
                                onResetRotation = onResetRotation,
                                showBuyButton = true,
                                canAfford = canAfford,
                                onPrimaryAction = onPrimaryAction,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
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
            containerColor = Color(0xFF0C1833),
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
private fun ShopTopHeader(
    profile: UserProfile,
    onBack: () -> Unit
) {
    val rm = LocalResponsiveMetrics.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xF0050B18))
            .border(width = 0.8.dp, color = ShopNeonCyan.copy(alpha = 0.22f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                color = Color(0xFF0C1936),
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, ShopNeonCyan.copy(alpha = 0.5f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clickable(onClick = onBack)
                    .testTag("shop_back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar ao Lobby",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Profile chip with compact level
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_lbr_logo),
                    contentDescription = "Perfil",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xFF052A77))
                        .border(1.1.dp, ShopNeonYellow.copy(alpha = 0.85f), RoundedCornerShape(7.dp))
                )
                Column {
                    Text(
                        profile.displayName,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = if (rm.isCompactWidth) 11.5.sp else 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            "Nv. ${profile.level}",
                            color = ShopNeonYellow,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            "• LOJA",
                            color = ShopNeonCyan,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // Live currency pills
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CurrencyPill(
                icon = Icons.Filled.MonetizationOn,
                iconTint = ShopNeonYellow,
                value = profile.coins.toString(),
                borderColor = ShopNeonYellow.copy(alpha = 0.6f)
            )
            CurrencyPill(
                icon = Icons.Filled.Diamond,
                iconTint = ShopNeonCyan,
                value = profile.gems.toString(),
                borderColor = ShopNeonCyan.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun ShopHorizontalCategories(
    activeCategory: ShopCategory,
    onSelectCategory: (ShopCategory) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xD8081227))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShopCategory.entries.forEach { cat ->
            val active = cat == activeCategory
            Surface(
                color = if (active) ShopNeonYellow else Color(0xFF0E1D3D),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    width = if (active) 1.4.dp else 0.9.dp,
                    color = if (active) Color(0xFFFEF08A) else ShopNeonCyan.copy(alpha = 0.25f)
                ),
                modifier = Modifier
                    .height(34.dp)
                    .clickable { onSelectCategory(cat) }
                    .testTag("shop_cat_${cat.name.lowercase()}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        categoryIcon(cat),
                        contentDescription = cat.label,
                        tint = if (active) ShopBgNavy else ShopNeonCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        cat.label,
                        color = if (active) ShopBgNavy else Color.White,
                        fontWeight = FontWeight.Black,
                        fontStyle = if (active) FontStyle.Italic else FontStyle.Normal,
                        fontSize = 10.5.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopControlsBlock(
    activeCategory: ShopCategory,
    activeSubTab: ShopSubTab,
    searchQuery: String,
    resultCount: Int,
    onSelectSubTab: (ShopSubTab) -> Unit,
    onSearchChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (activeCategory == ShopCategory.DESTAQUES && searchQuery.isBlank()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                ShopSubTab.entries.forEach { tab ->
                    val sel = tab == activeSubTab
                    Surface(
                        color = if (sel) ShopNeonCyan.copy(alpha = 0.22f) else Color(0xFF0A1630),
                        shape = RoundedCornerShape(7.dp),
                        border = BorderStroke(1.dp, if (sel) ShopNeonCyan else Color(0x3338BDF8)),
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                            .clickable { onSelectSubTab(tab) }
                            .testTag("shop_subtab_${tab.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                tab.label,
                                color = if (sel) ShopNeonCyan else Color(0xFFCBD5E1),
                                fontWeight = FontWeight.Black,
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFF0A1630))
                    .border(1.dp, ShopNeonCyan.copy(alpha = 0.25f), RoundedCornerShape(7.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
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
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        if (searchQuery.isNotBlank()) "BUSCA: \"$searchQuery\"" else activeCategory.label,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    "$resultCount ${if (resultCount == 1) "ITEM" else "ITENS"}",
                    color = ShopNeonYellow,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        // Responsive Search Field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Color(0xFF071024))
                .border(1.dp, ShopNeonCyan.copy(alpha = 0.35f), RoundedCornerShape(9.dp))
                .padding(start = 10.dp, end = if (searchQuery.isNotEmpty()) 2.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Search,
                contentDescription = "Buscar item",
                tint = ShopNeonCyan,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(7.dp))
            BasicTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                cursorBrush = SolidColor(ShopNeonYellow),
                modifier = Modifier
                    .weight(1f)
                    .testTag("shop_search_input"),
                decorationBox = { inner ->
                    if (searchQuery.isEmpty()) {
                        Text(
                            "Buscar skins, armas, gelos, roupas...",
                            color = Color(0xFF64748B),
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    inner()
                }
            )
            if (searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = { onSearchChange("") },
                    modifier = Modifier.testTag("shop_search_clear")
                ) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Limpar busca",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopPreviewCard(
    item: ShopItemDef,
    isOwned: Boolean,
    isEquipped: Boolean,
    isMissingModel: Boolean,
    compact: Boolean,
    canAfford: Boolean,
    showBuyButton: Boolean,
    onInspect3D: () -> Unit,
    onResetRotation: () -> Unit,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = rarityAccent(item.rarity)
    val swatch = parseHexColor(item.swatchHex)
    val secondary = parseHexColor(item.secondaryHex)
    val isGems = item.priceGems > 0
    val price = if (isGems) item.priceGems else item.priceCoins
    val orig = if (isGems) item.originalPriceGems else item.originalPriceCoins

    Surface(
        color = ShopPanelGlass,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.85f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .then(if (showBuyButton) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
                .padding(if (compact) 8.dp else 10.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
        ) {
            // Enlarged Product Artwork Showcase — balanced height in portrait so cards stay visible above the fold
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (showBuyButton) Modifier.weight(1f)
                        else Modifier.height(if (compact) 124.dp else 144.dp)
                    )
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(swatch.copy(alpha = 0.45f), Color(0xFF060E20))
                        )
                    )
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            ) {
                ShopArtwork(
                    item = item,
                    swatchCol = swatch,
                    secondaryCol = secondary,
                    modifier = Modifier.fillMaxSize(),
                    iconSize = 52
                )

                // Discount Badge Top-Left
                if (item.discountPercent > 0 && !isOwned) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .clip(RoundedCornerShape(bottomEnd = 10.dp))
                            .background(ShopNeonYellow)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            "-${item.discountPercent}%",
                            color = ShopBgNavy,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.5.sp
                        )
                    }
                }

                // Category + 3D inspect buttons Top-Right
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isMissingModel) {
                        Surface(
                            color = Color(0xCC060E20),
                            shape = RoundedCornerShape(7.dp),
                            border = BorderStroke(1.dp, ShopNeonCyan.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onInspect3D)
                                .testTag("shop_inspect_3d_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Filled.ViewInAr, "Girar em 3D", tint = ShopNeonCyan, modifier = Modifier.size(13.dp))
                                Text("GIRAR 3D", color = ShopNeonCyan, fontSize = 8.5.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Surface(
                            color = Color(0xCC060E20),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, ShopNeonCyan.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(30.dp)
                                .clickable(onClick = onResetRotation)
                                .testTag("shop_reset_rotation")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.RotateLeft, "Resetar rotação 3D", tint = ShopNeonCyan, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }

                // Status Pill Bottom-Left
                Surface(
                    color = when {
                        isMissingModel -> ShopDanger.copy(alpha = 0.9f)
                        isEquipped -> ShopEmerald
                        isOwned -> Color(0xEE0891B2)
                        else -> Color(0xCC050C1B)
                    },
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(0.8.dp, accent.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                ) {
                    Text(
                        when {
                            isMissingModel -> "SEM .GLB"
                            isEquipped -> "EQUIPADO"
                            isOwned -> "NO COFRE"
                            else -> item.category.label
                        },
                        color = if (isEquipped) ShopBgNavy else Color.White,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Item Info
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (compact && showBuyButton) Modifier else Modifier.verticalScroll(rememberScrollState(), enabled = false)),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        item.name,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = if (compact) 13.5.sp else 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        color = accent.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(5.dp),
                        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.7f))
                    ) {
                        Text(
                            item.rarity,
                            color = accent,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    item.description,
                    color = Color(0xFFCBD5E1),
                    fontSize = if (compact) 9.5.sp else 11.sp,
                    lineHeight = if (compact) 12.sp else 14.5.sp,
                    maxLines = if (compact) 2 else 3,
                    overflow = TextOverflow.Ellipsis
                )

                if (item.missingModelFile != null) {
                    Text(
                        "Arquivo necessário: ${item.missingModelFile}",
                        color = Color(0xFFFDE047),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Price + Discount row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    if (isOwned) {
                        Text(
                            if (isEquipped) "EQUIPADO ATUALMENTE" else "DISPONÍVEL NO SEU COFRE",
                            color = if (isEquipped) Color(0xFF34D399) else ShopNeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    } else if (price == 0) {
                        Text("GRÁTIS", color = Color(0xFF6EE7B7), fontSize = 15.sp, fontWeight = FontWeight.Black)
                    } else {
                        Icon(
                            if (isGems) Icons.Filled.Diamond else Icons.Filled.MonetizationOn,
                            contentDescription = null,
                            tint = if (isGems) ShopNeonCyan else ShopNeonYellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            price.toString(),
                            color = if (isGems) ShopNeonCyan else ShopNeonYellow,
                            fontSize = if (compact) 16.sp else 19.sp,
                            fontWeight = FontWeight.Black
                        )
                        if (orig > price) {
                            Text(
                                orig.toString(),
                                color = Color(0xFF94A3B8),
                                fontSize = 11.5.sp,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }
                }
            }

            if (showBuyButton) {
                ShopPrimaryCtaButton(
                    item = item,
                    isOwned = isOwned,
                    isEquipped = isEquipped,
                    canAfford = canAfford,
                    isMissingModel = isMissingModel,
                    onClick = onPrimaryAction
                )
            }
        }
    }
}

@Composable
private fun ShopStickyBuyFooter(
    item: ShopItemDef,
    isOwned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    isMissingModel: Boolean,
    onPrimaryAction: () -> Unit
) {
    val isGems = item.priceGems > 0
    val price = if (isGems) item.priceGems else item.priceCoins
    val orig = if (isGems) item.originalPriceGems else item.originalPriceCoins
    Surface(
        color = Color(0xF5050B18),
        shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
        border = BorderStroke(1.dp, ShopNeonCyan.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(0.85f)) {
                Text(
                    item.name,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isOwned) {
                        Text(
                            if (isEquipped) "EQUIPADO" else "NO COFRE",
                            color = if (isEquipped) Color(0xFF34D399) else ShopNeonCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    } else if (price == 0) {
                        Text("GRÁTIS", color = Color(0xFF6EE7B7), fontSize = 13.sp, fontWeight = FontWeight.Black)
                    } else {
                        Icon(
                            if (isGems) Icons.Filled.Diamond else Icons.Filled.MonetizationOn,
                            contentDescription = null,
                            tint = if (isGems) ShopNeonCyan else ShopNeonYellow,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            price.toString(),
                            color = if (isGems) ShopNeonCyan else ShopNeonYellow,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                        if (orig > price) {
                            Text(
                                orig.toString(),
                                color = Color(0xFF64748B),
                                fontSize = 10.5.sp,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }
                }
            }
            Box(modifier = Modifier.weight(1.15f)) {
                ShopPrimaryCtaButton(
                    item = item,
                    isOwned = isOwned,
                    isEquipped = isEquipped,
                    canAfford = canAfford,
                    isMissingModel = isMissingModel,
                    onClick = onPrimaryAction
                )
            }
        }
    }
}

@Composable
private fun ShopPrimaryCtaButton(
    item: ShopItemDef,
    isOwned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    isMissingModel: Boolean,
    onClick: () -> Unit
) {
    val label = when {
        isMissingModel -> "MODELO .GLB NECESSÁRIO"
        isEquipped -> "EQUIPADO"
        isOwned && (
            item.kind == "CHARACTER" ||
                item.kind == "SKIN" ||
                item.kind == "GLOO_SKIN" ||
                item.kind == "CAR_SKIN" ||
                item.kind == "PET_SKIN" ||
                item.kind == "BACKPACK_SKIN"
            ) -> "EQUIPAR"
        isOwned -> "JÁ ADQUIRIDO"
        !canAfford -> "SALDO INSUFICIENTE"
        item.priceGems > 0 -> "COMPRAR"
        item.priceCoins > 0 -> "COMPRAR"
        else -> "RESGATAR GRÁTIS"
    }
    val ctaIcon = when {
        isMissingModel -> Icons.Filled.WarningAmber
        isEquipped -> Icons.Filled.CheckCircle
        isOwned && item.kind == "GLOO_SKIN" -> Icons.Filled.Shield
        else -> Icons.Filled.ShoppingCart
    }
    val enabled = !isMissingModel && !isEquipped && (isOwned || canAfford)
    val topCol = when {
        !enabled && isEquipped -> Color(0xCC0D4F3B)
        !enabled -> Color(0xE01A2230)
        isOwned -> Color(0xFF38E8FF)
        else -> TacticalGoldBright
    }
    val botCol = when {
        !enabled && isEquipped -> Color(0xE0073327)
        !enabled -> Color(0xE8101621)
        isOwned -> Color(0xFF0891B2)
        else -> TacticalGoldMid
    }
    val borderCol = when {
        !enabled && isEquipped -> Color(0xFF10B981)
        !enabled -> TacticalSteelBorder
        isOwned -> Color(0xFF0E7490)
        else -> TacticalGoldDeep
    }
    val inkCol = when {
        !enabled && isEquipped -> Color(0xFF6EE7B7)
        !enabled -> Color(0xFF94A3B8)
        else -> TacticalGoldInk
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(TacticalChamferSm)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = if (enabled) TacticalGoldInk else Color.Transparent),
                onClick = onClick
            )
            .testTag("shop_buy_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawChamferPlate(
                cutPx = 9f,
                topColor = topCol,
                bottomColor = botCol,
                borderColor = borderCol,
                strokePx = 1.8f,
                topHighlight = if (enabled) Color(0xDDFFFBEB) else Color(0x28FFFFFF)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Icon(ctaIcon, contentDescription = null, tint = inkCol, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(7.dp))
            Text(
                text = label,
                color = inkCol,
                fontFamily = BarlowCondensedFont,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                letterSpacing = 0.8.sp,
                fontSize = 16.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ShopInspect3DOverlay(
    item: ShopItemDef,
    isOwned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    isMissingModel: Boolean,
    onResetRotation: () -> Unit,
    onClose3D: () -> Unit,
    onPrimaryAction: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = ShopPanelGlass,
                shape = RoundedCornerShape(9.dp),
                border = BorderStroke(1.dp, ShopNeonCyan.copy(alpha = 0.6f)),
                modifier = Modifier.clickable(onClick = onClose3D)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar para loja", tint = Color.White, modifier = Modifier.size(18.dp))
                    Text("VOLTAR À LOJA", color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                }
            }
            Surface(
                color = ShopPanelGlass,
                shape = CircleShape,
                border = BorderStroke(1.dp, ShopNeonCyan.copy(alpha = 0.6f)),
                modifier = Modifier
                    .size(44.dp)
                    .clickable(onClick = onResetRotation)
                    .testTag("shop_reset_rotation")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.RotateLeft, "Resetar rotação 3D", tint = ShopNeonCyan, modifier = Modifier.size(20.dp))
                }
            }
        }
        Surface(
            color = ShopPanelGlass,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.2.dp, rarityAccent(item.rarity).copy(alpha = 0.8f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Arraste na tela para girar o modelo 3D", color = ShopNeonCyan, fontSize = 10.sp)
                }
                Box(modifier = Modifier.width(168.dp)) {
                    ShopPrimaryCtaButton(
                        item = item,
                        isOwned = isOwned,
                        isEquipped = isEquipped,
                        canAfford = canAfford,
                        isMissingModel = isMissingModel,
                        onClick = onPrimaryAction
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopEmptyState(
    query: String,
    onClear: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = 28.dp, horizontal = 16.dp)
    ) {
        Icon(
            Icons.Filled.Search,
            contentDescription = null,
            tint = Color(0xFF64748B),
            modifier = Modifier.size(34.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Nenhum item encontrado para \"$query\"",
            color = Color(0xFFCBD5E1),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        TextButton(onClick = onClear, modifier = Modifier.height(48.dp)) {
            Text("Limpar busca", color = ShopNeonYellow, fontWeight = FontWeight.Black)
        }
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
        color = Color(0xFF0A152E),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                value,
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 11.5.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ShopArtwork(
    item: ShopItemDef,
    swatchCol: Color,
    secondaryCol: Color,
    modifier: Modifier = Modifier,
    iconSize: Int = 22
) {
    val realThumb = ShopThumbCache[shopThumbKey(item)]
    val glooExactArt = glooSkinDrawableRes(item.targetId)
    val productArtRes = shopProductDrawableRes(item.targetId, item.previewModelId)
    val isFitProductArt = item.kind == "BACKPACK_SKIN" ||
        item.previewModelId in setOf("mochila_militar", "supply_crate", "loot_case", "medkit_2")
    val isGrenade = item.previewModelId == "frag_grenade"
    val isWeaponLogoCard = !isGrenade && (
        item.kind == "SKIN" ||
            item.previewType == "WEAPON" ||
            item.category == ShopCategory.ARMAS
        )
    when {
        glooExactArt != null -> Image(
            painter = painterResource(id = glooExactArt),
            contentDescription = item.name,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
        productArtRes != null -> Image(
            painter = painterResource(id = productArtRes),
            contentDescription = item.name,
            contentScale = if (isFitProductArt) ContentScale.Fit else ContentScale.Crop,
            modifier = if (isFitProductArt) modifier.padding(6.dp) else modifier
        )
        realThumb != null -> Image(
            bitmap = realThumb,
            contentDescription = item.name,
            contentScale = ContentScale.Fit,
            modifier = modifier.padding(4.dp)
        )
        item.kind == "CAR_SKIN" -> CarSkinThumb(
            skinId = item.targetId,
            primary = swatchCol,
            secondary = secondaryCol,
            modifier = modifier.padding(6.dp)
        )
        item.kind == "PET_SKIN" -> PetSkinThumb(
            primary = swatchCol,
            secondary = secondaryCol,
            modifier = modifier.padding(6.dp)
        )
        isWeaponLogoCard -> WeaponSkinThumb(
            skinId = if (item.kind == "SKIN") item.targetId else "skin_default",
            primary = swatchCol,
            secondary = secondaryCol,
            modifier = modifier.padding(horizontal = 6.dp, vertical = 4.dp)
        )
        item.kind == "BACKPACK_SKIN" || item.previewModelId == "mochila_militar" -> BackpackShapeThumb(
            backpackId = if (item.kind == "BACKPACK_SKIN") item.targetId else "vault_pack_default",
            primary = swatchCol,
            secondary = secondaryCol,
            modifier = modifier.padding(6.dp)
        )
        item.kind == "CHARACTER" || item.kind == "FASHION" -> CharacterSkinThumb(
            primary = swatchCol,
            secondary = secondaryCol,
            modifier = modifier.padding(6.dp)
        )
        else -> Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size((iconSize + 28).dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(swatchCol.copy(alpha = 0.28f), Color(0x99060C1A))
                        )
                    )
                    .border(1.5.dp, swatchCol.copy(alpha = 0.78f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    itemKindIcon(item),
                    contentDescription = item.name,
                    tint = if (item.missingModelFile != null) Color(0xFFFDE047) else swatchCol,
                    modifier = Modifier.size((iconSize + 2).dp)
                )
            }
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
        equipped -> ShopEmerald
        else -> accentCol.copy(alpha = 0.55f)
    }
    val swatchCol = parseHexColor(item.swatchHex)
    val secondaryCol = parseHexColor(item.secondaryHex)
    val rm = LocalResponsiveMetrics.current

    Surface(
        color = ShopCardBg,
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(if (selected) 2.2.dp else 1.dp, borderCol),
        modifier = Modifier
            .fillMaxWidth()
            .height(rm.shopCardHeight)
            .clickable(onClick = onClick)
            .testTag("shop_item_${item.id}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(swatchCol.copy(alpha = 0.42f), Color(0xFF071022))
                        )
                    )
            ) {
                ShopArtwork(
                    item = item,
                    swatchCol = swatchCol,
                    secondaryCol = secondaryCol,
                    modifier = Modifier.fillMaxSize(),
                    iconSize = 24
                )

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
                                item.missingModelFile != null -> ShopDanger.copy(alpha = 0.9f)
                                equipped -> ShopEmerald
                                owned -> Color(0xEE0891B2)
                                else -> Color(0xCC060C1A)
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
                            item.kind == "GLOO_SKIN" -> GlooSkinCatalog.byId(item.targetId).shapeLabel
                            item.kind == "CHARACTER" -> "HERO"
                            item.kind == "SKIN" -> "SKIN"
                            item.category == ShopCategory.ARMAS -> "ARMA"
                            else -> "ITEM"
                        },
                        color = if (equipped) ShopBgNavy else Color.White,
                        fontSize = 7.8.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Rarity divider line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(if (selected) ShopNeonYellow else accentCol.copy(alpha = 0.85f))
            )

            // Dark crisp info strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF071126))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    item.name,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (rm.isPortrait) 11.5.sp else 10.5.sp,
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
                                fontSize = 8.5.sp,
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
                            fontSize = if (rm.isPortrait) 11.sp else 10.sp
                        )
                    }
                }
            }
        }
    }
}
