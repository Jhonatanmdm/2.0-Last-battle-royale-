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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Hardware
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.data.GameCatalog
import com.example.data.UserProfile
import com.example.data.VaultCatalog
import com.example.data.VaultCategory
import com.example.data.VaultItemDef
import com.example.data.WeaponDef

private val ArmoryBgDeep = Color(0xFF070B14)
private val ArmoryGlass = Color(0xE00C1322)
private val ArmoryCardBg = Color(0xFF0B111E)
private val ArmoryYellow = Color(0xFFF5A623)
private val ArmoryCyan = Color(0xFF22D3EE)
private val ArmoryEmerald = Color(0xFF10B981)
private val ArmoryOrange = Color(0xFFF97316)

private enum class ArmoryCategory(
    val matchKey: String,
    val shortLabel: String,
    val icon: ImageVector
) {
    TODAS("TODAS", "TODAS", Icons.Filled.GridView),
    FUZIS("Fuzil de Assalto", "FUZIS", Icons.Filled.GpsFixed),
    SMG("Submetralhadora", "SMG", Icons.Filled.FlashOn),
    DMR("Rifle de Precisão", "DMR", Icons.Filled.TrackChanges),
    SNIPER("Sniper", "SNIPER", Icons.Filled.TrackChanges),
    ESCOPETA("Escopeta", "ESCOPETA", Icons.Filled.LocalFireDepartment),
    LMG("Metralhadora Leve", "LMG", Icons.Filled.Security),
    CORPO("Corpo a Corpo", "CORPO", Icons.Filled.Hardware)
}

private enum class ArmoryGridTab { ARMAS, SKINS }

private fun armoryRarityColor(rarity: String): Color = when (rarity.uppercase()) {
    "LENDÁRIO" -> Color(0xFFF59E0B)
    "ÉPICO" -> Color(0xFFA855F7)
    "RARO" -> Color(0xFF38BDF8)
    else -> Color(0xFF64748B)
}

private fun armoryCategoryAccent(category: String): Color = when (category) {
    "Fuzil de Assalto" -> Color(0xFF38BDF8)
    "Submetralhadora" -> Color(0xFF22C55E)
    "Rifle de Precisão" -> Color(0xFFF59E0B)
    "Sniper" -> Color(0xFFFACC15)
    "Escopeta" -> Color(0xFFF97316)
    "Metralhadora Leve" -> Color(0xFF84CC16)
    "Corpo a Corpo" -> Color(0xFFEF4444)
    else -> Color(0xFF64748B)
}

private fun armoryHex(hex: String): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(ArmoryCyan)

/**
 * Vault-style 3-pane Weapons Showcase screen:
 * [Left Vertical Category Rail] | [Middle ARMAS / SKINS Square Grid + Stats] | [Open Right 3D Armory Stage]
 * Starting weapons remain match loot; player equips SKINS per weapon only.
 */
@Composable
fun WeaponsScreen(
    profile: UserProfile,
    weaponSkins: Map<String, String>,
    lobbyWeaponId: String = "",
    onPreviewWeapon: (weaponId: String, skinId: String) -> Unit,
    onEquipWeaponSkin: (weaponId: String, skinId: String) -> Unit,
    onToggleLobbyWeapon: (weaponId: String) -> Unit = {},
    onResetRotation: () -> Unit,
    onGoShop: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val rm = LocalResponsiveMetrics.current
    val isLandscape = !rm.isPortrait

    val allWeapons = remember { GameCatalog.weapons.filter { it.id != "melee_fists" } }
    val allSkins = remember { VaultCatalog.itemsFor(VaultCategory.ARMAS) }

    var activeCategory by remember { mutableStateOf(ArmoryCategory.TODAS) }
    var gridTab by remember { mutableStateOf(ArmoryGridTab.ARMAS) }

    val filteredWeapons = remember(activeCategory, allWeapons) {
        if (activeCategory == ArmoryCategory.TODAS) allWeapons
        else allWeapons.filter { it.category.equals(activeCategory.matchKey, ignoreCase = true) }
    }

    var selectedWeaponId by remember {
        mutableStateOf(allWeapons.firstOrNull()?.id ?: "ar_valkyrie")
    }
    val selectedWeapon = remember(selectedWeaponId, filteredWeapons, allWeapons) {
        filteredWeapons.firstOrNull { it.id == selectedWeaponId }
            ?: filteredWeapons.firstOrNull()
            ?: allWeapons.first()
    }

    val equippedSkinForWeapon = weaponSkins[selectedWeapon.id] ?: "skin_default"
    var previewSkinId by remember(selectedWeapon.id, equippedSkinForWeapon) {
        mutableStateOf(equippedSkinForWeapon)
    }

    LaunchedEffect(selectedWeapon.id, previewSkinId) {
        onPreviewWeapon(selectedWeapon.id, previewSkinId)
    }

    val skinsForWeapon = remember(selectedWeapon.id, allSkins) {
        allSkins.filter { item ->
            val sid = item.targetSkinId ?: "skin_default"
            when {
                sid.startsWith("skin_ak47_") -> selectedWeapon.id == "ar_ak47"
                sid.startsWith("skin_xm8_") -> selectedWeapon.id == "ar_xm8"
                sid.startsWith("skin_p90_") -> selectedWeapon.id == "smg_p90"
                sid.startsWith("skin_scar_") -> selectedWeapon.id == "ar_scar"
                else -> true
            }
        }
    }

    val selectedSkinDef = remember(previewSkinId, skinsForWeapon, allSkins) {
        skinsForWeapon.firstOrNull { (it.targetSkinId ?: "skin_default") == previewSkinId }
            ?: allSkins.firstOrNull { (it.targetSkinId ?: "skin_default") == previewSkinId }
            ?: skinsForWeapon.firstOrNull()
            ?: allSkins.first()
    }
    val isSelectedSkinOwned = remember(selectedSkinDef, profile) {
        VaultCatalog.isOwned(selectedSkinDef, profile)
    }
    val isSelectedSkinEquipped = previewSkinId == equippedSkinForWeapon
    val unlockedSkinCount = remember(skinsForWeapon, profile.ownedSkinIds) {
        skinsForWeapon.count { VaultCatalog.isOwned(it, profile) }
    }
    val activeCharDef = remember(profile.selectedCharacterId) {
        GameCatalog.characterById(profile.selectedCharacterId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (isLandscape) {
                    Brush.horizontalGradient(
                        0.0f to ArmoryBgDeep.copy(alpha = 0.94f),
                        (if (rm.isCompactWidth) 0.44f else 0.39f) to ArmoryBgDeep.copy(alpha = 0.78f),
                        (if (rm.isCompactWidth) 0.56f else 0.50f) to Color.Transparent,
                        1.0f to Color.Transparent
                    )
                } else {
                    Brush.verticalGradient(
                        0.0f to ArmoryBgDeep.copy(alpha = 0.65f),
                        0.38f to Color.Transparent,
                        0.55f to ArmoryBgDeep.copy(alpha = 0.88f),
                        1.0f to ArmoryBgDeep.copy(alpha = 0.96f)
                    )
                }
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("weapons_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // TOP BAR (exact mirror of VaultScreen.kt)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xE60B0F1A))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF1F2937), Color(0xFF0F172A))))
                            .border(1.dp, ArmoryYellow.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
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
                                    primary = armoryHex(activeCharDef.accentHex),
                                    secondary = armoryHex(activeCharDef.primaryHex),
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
                                    color = ArmoryYellow,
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
                                    text = "${allWeapons.size} ARMAS • LOOT",
                                    color = ArmoryYellow,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.5.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    ArmoryBalancePill(Icons.Filled.MonetizationOn, ArmoryYellow, profile.coins.toString())
                    ArmoryBalancePill(Icons.Filled.Diamond, ArmoryCyan, profile.gems.toString())
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, ArmoryYellow.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { onGoShop() }
                            .testTag("weapons_open_shop")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Filled.ShoppingCart,
                                contentDescription = "Abrir Loja",
                                tint = ArmoryYellow,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                "LOJA",
                                color = ArmoryYellow,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Text(
                        text = "ARMAS",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("weapons_back_button")
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Fechar Armas",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // Thin subtle gold accent divider below top bar (matches Vault)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(ArmoryYellow.copy(alpha = 0.65f), Color(0x33FFFFFF), Color.Transparent)
                        )
                    )
            )

            if (isLandscape) {
                // 3-PANE HORIZONTAL LAYOUT matching VaultScreen.kt:
                // [Left Sidebar] | [Middle Grid + Stats] | [Wide Open Right 3D Armory Showcase Stage]
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // 1. LEFT VERTICAL CATEGORY SIDEBAR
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
                            items(ArmoryCategory.entries) { cat ->
                                val active = cat == activeCategory
                                val catCount = remember(cat, allWeapons) {
                                    if (cat == ArmoryCategory.TODAS) allWeapons.size
                                    else allWeapons.count { it.category.equals(cat.matchKey, ignoreCase = true) }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .padding(horizontal = if (active) 0.dp else 4.dp, vertical = 2.dp)
                                        .background(
                                            if (active) Brush.horizontalGradient(
                                                listOf(ArmoryYellow, Color(0xFFE58E12))
                                            ) else Brush.horizontalGradient(
                                                listOf(Color.Transparent, Color.Transparent)
                                            ),
                                            shape = RoundedCornerShape(if (active) 2.dp else 6.dp)
                                        )
                                        .clickable {
                                            activeCategory = cat
                                            val firstInCat = if (cat == ArmoryCategory.TODAS) allWeapons.firstOrNull()
                                            else allWeapons.firstOrNull { it.category.equals(cat.matchKey, ignoreCase = true) }
                                            if (firstInCat != null) {
                                                selectedWeaponId = firstInCat.id
                                                gridTab = ArmoryGridTab.ARMAS
                                            }
                                        }
                                        .padding(horizontal = 8.dp)
                                        .testTag("weapons_cat_${cat.shortLabel.lowercase()}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            cat.icon,
                                            contentDescription = cat.shortLabel,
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

                    // 2. MIDDLE INVENTORY GRID COLUMN (ARMAS | SKINS tabs + square tiles + compact stats)
                    Column(
                        modifier = Modifier
                            .weight(if (rm.isCompactWidth) 0.96f else 0.92f)
                            .fillMaxHeight()
                            .background(Color(0xA6090E18))
                            .border(0.8.dp, Color(0x28FFFFFF))
                            .padding(horizontal = 6.dp, vertical = 5.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ArmoryTabHeader(
                            gridTab = gridTab,
                            weaponCount = filteredWeapons.size,
                            skinOwnedCount = unlockedSkinCount,
                            skinTotalCount = skinsForWeapon.size,
                            onSelectTab = { gridTab = it }
                        )

                        val cols = if (rm.isCompactWidth) 2 else 3
                        if (gridTab == ArmoryGridTab.ARMAS) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(cols),
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                contentPadding = PaddingValues(bottom = 4.dp)
                            ) {
                                items(filteredWeapons, key = { it.id }) { weapon ->
                                    val eqSkin = weaponSkins[weapon.id] ?: "skin_default"
                                    val eqSkinDef = allSkins.firstOrNull { (it.targetSkinId ?: "") == eqSkin }
                                    ArmoryWeaponCard(
                                        weapon = weapon,
                                        equippedSkinId = eqSkin,
                                        equippedSkinSwatch = armoryHex(eqSkinDef?.swatchHex ?: "#475569"),
                                        equippedSkinSecondary = armoryHex(eqSkinDef?.secondaryHex ?: "#1E293B"),
                                        selected = weapon.id == selectedWeapon.id,
                                        isInLobby = weapon.id == lobbyWeaponId,
                                        onClick = { selectedWeaponId = weapon.id }
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(cols),
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                contentPadding = PaddingValues(bottom = 4.dp)
                            ) {
                                items(skinsForWeapon, key = { it.id }) { skinItem ->
                                    val sid = skinItem.targetSkinId ?: "skin_default"
                                    ArmorySkinCard(
                                        weaponId = selectedWeapon.id,
                                        item = skinItem,
                                        selected = sid == previewSkinId,
                                        owned = VaultCatalog.isOwned(skinItem, profile),
                                        equipped = sid == equippedSkinForWeapon,
                                        onClick = { previewSkinId = sid }
                                    )
                                }
                            }
                        }

                        // Compact weapon attribute bars right inside bottom of middle column
                        ArmoryCompactStats(weapon = selectedWeapon)
                    }

                    // 3. WIDE OPEN RIGHT 3D SHOWCASE VIEWPORT (drag-to-rotate passes straight through!)
                    ArmoryShowcaseStage(
                        weapon = selectedWeapon,
                        selectedSkinDef = selectedSkinDef,
                        gridTab = gridTab,
                        isSkinOwned = isSelectedSkinOwned,
                        isSkinEquipped = isSelectedSkinEquipped,
                        isInLobby = selectedWeapon.id == lobbyWeaponId,
                        onToggleLobbyWeapon = { onToggleLobbyWeapon(selectedWeapon.id) },
                        onResetRotation = onResetRotation,
                        onToggleSkinsTab = {
                            gridTab = if (gridTab == ArmoryGridTab.ARMAS) ArmoryGridTab.SKINS else ArmoryGridTab.ARMAS
                        },
                        onEquipSkin = { onEquipWeaponSkin(selectedWeapon.id, previewSkinId) },
                        onGoShop = onGoShop,
                        modifier = Modifier
                            .weight(if (rm.isCompactWidth) 1.12f else 1.38f)
                            .fillMaxHeight()
                    )
                }
            } else {
                // PORTRAIT FALLBACK: Top Open 3D Stage | Category Pills | Tabs + Grid + Stats
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ArmoryShowcaseStage(
                        weapon = selectedWeapon,
                        selectedSkinDef = selectedSkinDef,
                        gridTab = gridTab,
                        isSkinOwned = isSelectedSkinOwned,
                        isSkinEquipped = isSelectedSkinEquipped,
                        isInLobby = selectedWeapon.id == lobbyWeaponId,
                        onToggleLobbyWeapon = { onToggleLobbyWeapon(selectedWeapon.id) },
                        onResetRotation = onResetRotation,
                        onToggleSkinsTab = {
                            gridTab = if (gridTab == ArmoryGridTab.ARMAS) ArmoryGridTab.SKINS else ArmoryGridTab.ARMAS
                        },
                        onEquipSkin = { onEquipWeaponSkin(selectedWeapon.id, previewSkinId) },
                        onGoShop = onGoShop,
                        modifier = Modifier
                            .weight(0.88f)
                            .fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArmoryCategory.entries.forEach { cat ->
                            val active = cat == activeCategory
                            Surface(
                                color = if (active) ArmoryYellow else Color(0xD90A0E18),
                                shape = RoundedCornerShape(4.dp),
                                border = BorderStroke(1.dp, if (active) ArmoryYellow else Color(0x33FFFFFF)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clickable {
                                        activeCategory = cat
                                        val firstInCat = if (cat == ArmoryCategory.TODAS) allWeapons.firstOrNull()
                                        else allWeapons.firstOrNull { it.category.equals(cat.matchKey, ignoreCase = true) }
                                        if (firstInCat != null) {
                                            selectedWeaponId = firstInCat.id
                                            gridTab = ArmoryGridTab.ARMAS
                                        }
                                    }
                                    .testTag("weapons_cat_${cat.shortLabel.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        cat.icon,
                                        contentDescription = cat.shortLabel,
                                        tint = if (active) ArmoryBgDeep else Color(0xFFCBD5E1),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        cat.shortLabel,
                                        color = if (active) ArmoryBgDeep else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxWidth()
                            .background(Color(0xD0090E18), RoundedCornerShape(6.dp))
                            .border(0.8.dp, Color(0x28FFFFFF), RoundedCornerShape(6.dp))
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ArmoryTabHeader(
                            gridTab = gridTab,
                            weaponCount = filteredWeapons.size,
                            skinOwnedCount = unlockedSkinCount,
                            skinTotalCount = skinsForWeapon.size,
                            onSelectTab = { gridTab = it }
                        )

                        if (gridTab == ArmoryGridTab.ARMAS) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                items(filteredWeapons, key = { it.id }) { weapon ->
                                    val eqSkin = weaponSkins[weapon.id] ?: "skin_default"
                                    val eqSkinDef = allSkins.firstOrNull { (it.targetSkinId ?: "") == eqSkin }
                                    ArmoryWeaponCard(
                                        weapon = weapon,
                                        equippedSkinId = eqSkin,
                                        equippedSkinSwatch = armoryHex(eqSkinDef?.swatchHex ?: "#475569"),
                                        equippedSkinSecondary = armoryHex(eqSkinDef?.secondaryHex ?: "#1E293B"),
                                        selected = weapon.id == selectedWeapon.id,
                                        isInLobby = weapon.id == lobbyWeaponId,
                                        onClick = { selectedWeaponId = weapon.id }
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                items(skinsForWeapon, key = { it.id }) { skinItem ->
                                    val sid = skinItem.targetSkinId ?: "skin_default"
                                    ArmorySkinCard(
                                        weaponId = selectedWeapon.id,
                                        item = skinItem,
                                        selected = sid == previewSkinId,
                                        owned = VaultCatalog.isOwned(skinItem, profile),
                                        equipped = sid == equippedSkinForWeapon,
                                        onClick = { previewSkinId = sid }
                                    )
                                }
                            }
                        }

                        ArmoryCompactStats(weapon = selectedWeapon)
                    }
                }
            }
        }
    }
}

@Composable
private fun ArmoryBalancePill(
    icon: ImageVector,
    tint: Color,
    value: String
) {
    Surface(
        color = ArmoryGlass,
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
private fun ArmoryTabHeader(
    gridTab: ArmoryGridTab,
    weaponCount: Int,
    skinOwnedCount: Int,
    skinTotalCount: Int,
    onSelectTab: (ArmoryGridTab) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        ArmoryTabChip(
            label = "ARMAS ($weaponCount)",
            icon = Icons.Filled.GpsFixed,
            active = gridTab == ArmoryGridTab.ARMAS,
            onClick = { onSelectTab(ArmoryGridTab.ARMAS) },
            testTag = "weapons_tab_list",
            modifier = Modifier.weight(1f)
        )
        ArmoryTabChip(
            label = "SKINS ($skinOwnedCount/$skinTotalCount)",
            icon = Icons.Filled.Style,
            active = gridTab == ArmoryGridTab.SKINS,
            onClick = { onSelectTab(ArmoryGridTab.SKINS) },
            testTag = "weapons_tab_skins",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ArmoryTabChip(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (active) Color(0xFF1E293B) else Color(0xFF0F172A),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(if (active) 1.4.dp else 0.8.dp, if (active) ArmoryYellow else Color(0x44FFFFFF)),
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (active) ArmoryYellow else Color(0xFF94A3B8),
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                color = if (active) ArmoryYellow else Color(0xFFE2E8F0),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ArmoryWeaponCard(
    weapon: WeaponDef,
    equippedSkinId: String,
    equippedSkinSwatch: Color,
    equippedSkinSecondary: Color,
    selected: Boolean,
    isInLobby: Boolean = false,
    onClick: () -> Unit
) {
    val accent = armoryCategoryAccent(weapon.category)
    val thumbKey = "wskin:${weapon.id}:$equippedSkinId"
    val realThumb = ShopThumbCache[thumbKey] ?: ShopThumbCache["wskin:${weapon.id}:skin_default"]
    val hasCustomSkin = equippedSkinId != "skin_default"
    val borderCol = when {
        selected -> ArmoryYellow
        hasCustomSkin -> ArmoryEmerald
        else -> accent.copy(alpha = 0.65f)
    }

    Surface(
        color = ArmoryCardBg,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderCol),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable(onClick = onClick)
            .testTag("weapon_card_${weapon.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF141B29), accent.copy(alpha = 0.24f))
                    )
                )
        ) {
            if (realThumb != null) {
                Image(
                    bitmap = realThumb,
                    contentDescription = weapon.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            } else {
                WeaponSkinThumb(
                    skinId = equippedSkinId,
                    primary = if (hasCustomSkin) equippedSkinSwatch else accent,
                    secondary = if (hasCustomSkin) equippedSkinSecondary else Color(0xFF1E293B),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color(0xCC060912))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = weapon.name,
                    color = if (selected) ArmoryYellow else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(if (selected) ArmoryYellow else accent)
            )

            if (hasCustomSkin) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(3.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xD9050A16))
                        .padding(horizontal = 3.dp, vertical = 2.dp)
                ) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "Skin personalizada",
                        tint = ArmoryYellow,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }

            if (isInLobby) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(3.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(ArmoryCyan)
                        .padding(horizontal = 3.dp, vertical = 2.dp)
                ) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = "Equipada no menu",
                        tint = ArmoryBgDeep,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 3.dp, bottom = 18.dp)
                        .size(15.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(ArmoryYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Selecionada",
                        tint = ArmoryBgDeep,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ArmorySkinCard(
    weaponId: String,
    item: VaultItemDef,
    selected: Boolean,
    owned: Boolean,
    equipped: Boolean,
    onClick: () -> Unit
) {
    val skinId = item.targetSkinId ?: "skin_default"
    val rarityCol = armoryRarityColor(item.rarity)
    val c1 = armoryHex(item.swatchHex)
    val c2 = armoryHex(item.secondaryHex)
    val realThumb = ShopThumbCache["wskin:$weaponId:$skinId"]
    val borderCol = when {
        selected -> ArmoryYellow
        equipped -> ArmoryEmerald
        owned -> rarityCol.copy(alpha = 0.72f)
        else -> Color(0xFF334155)
    }

    Surface(
        color = ArmoryCardBg,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderCol),
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable(onClick = onClick)
            .testTag("weapon_skin_$skinId")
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
            if (realThumb != null) {
                Image(
                    bitmap = realThumb,
                    contentDescription = item.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .alpha(if (owned) 1f else 0.45f)
                )
            } else {
                WeaponSkinThumb(
                    skinId = skinId,
                    primary = c1,
                    secondary = c2,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .alpha(if (owned) 1f else 0.45f)
                )
            }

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

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(if (owned) rarityCol else Color(0xFF475569))
            )

            if (equipped) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(3.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xD9050A16))
                        .padding(horizontal = 3.dp, vertical = 2.dp)
                ) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "Equipada",
                        tint = ArmoryYellow,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }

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
                        contentDescription = "Bloqueada",
                        tint = Color(0xFFFCA5A5),
                        modifier = Modifier.size(10.dp)
                    )
                }
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 3.dp, bottom = 18.dp)
                        .size(15.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(ArmoryYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Selecionada",
                        tint = ArmoryBgDeep,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ArmoryCompactStats(weapon: WeaponDef) {
    val accuracy = (1f - (weapon.spread.toFloat() / 0.08f)).coerceIn(0.15f, 1f)
    val fireRate = if (weapon.fireRateMs <= 0) 0.5f else (1f - ((weapon.fireRateMs - 60f) / 960f)).coerceIn(0.12f, 1f)
    val magText = if (weapon.magSize > 0) "${weapon.magSize}" else "∞"

    Surface(
        color = Color(0xCC0B111E),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(0.8.dp, Color(0x28FFFFFF)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArmoryMiniStat("DANO", (weapon.damage / 95f).coerceIn(0.12f, 1f), "${weapon.damage}", ArmoryOrange, Modifier.weight(1f))
                ArmoryMiniStat("CADÊNCIA", fireRate, if (weapon.fireRateMs > 0) "${weapon.fireRateMs}" else "-", ArmoryYellow, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArmoryMiniStat("PRECISÃO", accuracy, "${(accuracy * 100).toInt()}", ArmoryCyan, Modifier.weight(1f))
                ArmoryMiniStat("ALCANCE", (weapon.range / 292f).coerceIn(0.08f, 1f), "${weapon.range}m • $magText", ArmoryEmerald, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ArmoryMiniStat(
    label: String,
    progress: Float,
    valueText: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(1.5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = Color(0xFF94A3B8), fontSize = 7.5.sp, fontWeight = FontWeight.Bold)
            Text(valueText, color = color, fontSize = 7.5.sp, fontWeight = FontWeight.Black, maxLines = 1)
        }
        LinearProgressIndicator(
            progress = { progress },
            color = color,
            trackColor = Color(0x28FFFFFF),
            modifier = Modifier
                .fillMaxWidth()
                .height(3.5.dp)
                .clip(RoundedCornerShape(2.dp))
        )
    }
}

@Composable
private fun ArmoryShowcaseStage(
    weapon: WeaponDef,
    selectedSkinDef: VaultItemDef,
    gridTab: ArmoryGridTab,
    isSkinOwned: Boolean,
    isSkinEquipped: Boolean,
    isInLobby: Boolean = false,
    onToggleLobbyWeapon: () -> Unit = {},
    onResetRotation: () -> Unit,
    onToggleSkinsTab: () -> Unit,
    onEquipSkin: () -> Unit,
    onGoShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rarityCol = armoryRarityColor(selectedSkinDef.rarity)

    Box(modifier = modifier) {
        // Top-left subtle stage label (matches Vault)
        Surface(
            color = Color(0x880B111E),
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(0.8.dp, Color(0x33FFFFFF)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 6.dp, start = 4.dp)
        ) {
            Text(
                "ARMA 3D • GIRE 360°",
                color = Color(0xFFCBD5E1),
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
            )
        }

        // Top-right circular reset rotation button (48.dp touch target)
        Surface(
            color = Color(0x880B111E),
            shape = CircleShape,
            border = BorderStroke(1.dp, ArmoryCyan.copy(alpha = 0.45f)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 4.dp)
        ) {
            IconButton(
                onClick = onResetRotation,
                modifier = Modifier.testTag("weapons_reset_rotation")
            ) {
                Icon(
                    Icons.Filled.RotateLeft,
                    contentDescription = "Resetar rotação 3D",
                    tint = ArmoryCyan
                )
            }
        }

        // Bottom floating weapon + skin info strip + action buttons (keeps center wide open!)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 6.dp, start = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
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
                        text = "${weapon.category.uppercase()} • ${selectedSkinDef.name.uppercase()}",
                        color = rarityCol,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = weapon.name,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isInLobby) ArmoryCyan else Color(0xCC0B111E),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(
                        if (isInLobby) 1.4.dp else 1.dp,
                        if (isInLobby) ArmoryCyan else ArmoryCyan.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onToggleLobbyWeapon)
                        .testTag("weapons_lobby_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            if (isInLobby) Icons.Filled.CheckCircle else Icons.Filled.Person,
                            contentDescription = if (isInLobby) "Remover arma do menu" else "Segurar arma no menu",
                            tint = if (isInLobby) ArmoryBgDeep else ArmoryCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isInLobby) "NO MENU" else "SEGURAR",
                            color = if (isInLobby) ArmoryBgDeep else ArmoryCyan,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.5.sp,
                            maxLines = 1
                        )
                    }
                }

                if (gridTab == ArmoryGridTab.ARMAS) {
                    Button(
                        onClick = onToggleSkinsTab,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArmoryYellow,
                            contentColor = ArmoryBgDeep
                        ),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("weapons_open_skins_cta")
                    ) {
                        Icon(Icons.Filled.Style, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("SKINS", fontWeight = FontWeight.Black, fontSize = 11.5.sp)
                    }
                } else {
                    Button(
                        onClick = {
                            if (!isSkinOwned) {
                                onGoShop()
                            } else if (!isSkinEquipped) {
                                onEquipSkin()
                            }
                        },
                        enabled = !isSkinOwned || !isSkinEquipped,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSkinOwned) ArmoryYellow else ArmoryCyan,
                            contentColor = ArmoryBgDeep,
                            disabledContainerColor = Color(0xB3475569),
                            disabledContentColor = Color(0xFFE2E8F0)
                        ),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag(if (isSkinOwned) "weapons_equip_skin_button" else "weapons_go_shop_button")
                    ) {
                        Icon(
                            when {
                                isSkinEquipped -> Icons.Filled.CheckCircle
                                !isSkinOwned -> Icons.Filled.Lock
                                else -> Icons.Filled.Check
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            when {
                                isSkinEquipped -> "EQUIPADO"
                                !isSkinOwned -> "LOJA"
                                else -> "EQUIPAR"
                            },
                            fontWeight = FontWeight.Black,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }
    }
}
