package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.UserProfile
import com.example.data.VaultCatalog
import com.example.data.VaultCategory
import com.example.data.VaultItemDef
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ripple
import com.example.ui.theme.BarlowCondensedFont
import com.example.data.WeaponDef

private val WpnBgNavy = Color(0xFF050A16)
private val WpnGlass = Color(0xCC071124)
private val WpnCardBg = Color(0xD90A1732)
private val WpnYellow = Color(0xFFFACC15)
private val WpnCyan = Color(0xFF22D3EE)
private val WpnOrange = Color(0xFFF97316)
private val WpnEmerald = Color(0xFF10B981)

private val WEAPON_CATEGORIES = listOf(
    "TODAS" to "TODAS",
    "Fuzil de Assalto" to "FUZIS",
    "Submetralhadora" to "SMG",
    "Rifle de Precisão" to "DMR",
    "Sniper" to "SNIPER",
    "Escopeta" to "ESCOPETA",
    "Metralhadora Leve" to "LMG",
    "Corpo a Corpo" to "CORPO",
    "Pistola" to "PISTOLA"
)

private fun wpnRarityColor(rarity: String): Color = when (rarity.uppercase()) {
    "LENDÁRIO" -> WpnYellow
    "ÉPICO" -> Color(0xFF38BDF8)
    "RARO" -> WpnCyan
    else -> Color(0xFF94A3B8)
}

private fun wpnHex(hex: String): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(WpnCyan)

/**
 * Free Fire-style Weapons Showcase screen.
 * Player inspects live 3D weapons and equips SKINS per weapon only —
 * starting weapons cannot be equipped from the lobby (all weapons spawn as loot inside the match).
 */
@Composable
fun WeaponsScreen(
    profile: UserProfile,
    weaponSkins: Map<String, String>,
    onPreviewWeapon: (weaponId: String, skinId: String) -> Unit,
    onEquipWeaponSkin: (weaponId: String, skinId: String) -> Unit,
    onResetRotation: () -> Unit,
    onGoShop: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val rm = LocalResponsiveMetrics.current
    val isLandscape = !rm.isPortrait

    val allWeapons = remember { GameCatalog.weapons.filter { it.id != "melee_fists" } }
    val allSkins = remember { VaultCatalog.itemsFor(VaultCategory.ARMAS) }

    var selectedCategory by remember { mutableStateOf("TODAS") }
    val filteredWeapons = remember(selectedCategory, allWeapons) {
        if (selectedCategory == "TODAS") allWeapons
        else allWeapons.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    var selectedWeaponId by remember { mutableStateOf(allWeapons.firstOrNull()?.id ?: "ar_valkyrie") }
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

    val selectedSkinDef = remember(previewSkinId, allSkins) {
        allSkins.firstOrNull { (it.targetSkinId ?: "skin_default") == previewSkinId } ?: allSkins.first()
    }
    val isSelectedSkinOwned = remember(selectedSkinDef, profile) {
        VaultCatalog.isOwned(selectedSkinDef, profile)
    }
    val isSelectedSkinEquipped = previewSkinId == equippedSkinForWeapon

    // Transparent gradient shell around the live 3D rotating weapon viewport
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xBB040814),
                        0.26f to Color(0x18040814),
                        0.58f to Color(0x28040814),
                        1.0f to Color(0xDD040814)
                    )
                )
            )
            .testTag("weapons_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = if (rm.isCompactWidth) 8.dp else 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Compact Top Header
            WeaponsTopHeader(
                profile = profile,
                weaponCount = allWeapons.size,
                onResetRotation = onResetRotation,
                onBack = onBack
            )

            // Horizontal Category Filter Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WEAPON_CATEGORIES.forEach { (key, label) ->
                    val active = selectedCategory == key
                    Surface(
                        color = if (active) WpnYellow else Color(0xCC09152B),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (active) WpnYellow else WpnCyan.copy(alpha = 0.28f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(34.dp)
                            .clickable {
                                selectedCategory = key
                                val firstInCat = if (key == "TODAS") allWeapons.firstOrNull()
                                else allWeapons.firstOrNull { it.category.equals(key, ignoreCase = true) }
                                if (firstInCat != null) selectedWeaponId = firstInCat.id
                            }
                            .testTag("weapons_cat_${label.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Text(
                                text = label,
                                color = if (active) WpnBgNavy else Color(0xFFE2E8F0),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (isLandscape) {
                // LANDSCAPE: Left Weapon List | Center Live 3D Stage | Right Stats & Skin Equip
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Left: Scrollable Weapon Cards
                    Surface(
                        color = Color(0x99061022),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, WpnCyan.copy(alpha = 0.22f)),
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight()
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(filteredWeapons, key = { it.id }) { w ->
                                val equippedSkin = weaponSkins[w.id] ?: "skin_default"
                                val skinDef = allSkins.firstOrNull { it.targetSkinId == equippedSkin }
                                WeaponListCard(
                                    weapon = w,
                                    selected = w.id == selectedWeapon.id,
                                    hasCustomSkin = equippedSkin != "skin_default",
                                    skinSwatch = wpnHex(skinDef?.swatchHex ?: "#475569"),
                                    onClick = { selectedWeaponId = w.id }
                                )
                            }
                        }
                    }

                    // Center: Transparent Window showing live 3D weapon rotation!
                    Box(
                        modifier = Modifier
                            .weight(1.35f)
                            .fillMaxHeight()
                    ) {
                        Surface(
                            color = Color(0x99050B18),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, WpnCyan.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.GpsFixed, null, tint = WpnCyan, modifier = Modifier.size(12.dp))
                                Text(
                                    "LOOT NA PARTIDA • ARRASTE PARA GIRAR 3D",
                                    color = WpnCyan,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                            }
                        }
                        Surface(
                            color = Color(0xB8060E20),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, WpnYellow.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    selectedWeapon.name,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    maxLines = 1
                                )
                                Text(
                                    "${selectedWeapon.category.uppercase()} • SKIN: ${selectedSkinDef.name.uppercase()}",
                                    color = WpnYellow,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Right: Stats & Skins-Only Equip Panel
                    WeaponStatsAndSkinsPanel(
                        weapon = selectedWeapon,
                        skins = allSkins,
                        profile = profile,
                        equippedSkinId = equippedSkinForWeapon,
                        previewSkinId = previewSkinId,
                        selectedSkinDef = selectedSkinDef,
                        isSelectedSkinOwned = isSelectedSkinOwned,
                        isSelectedSkinEquipped = isSelectedSkinEquipped,
                        compact = rm.isCompactHeight,
                        onSelectSkin = { skinId -> previewSkinId = skinId },
                        onEquipSkin = { onEquipWeaponSkin(selectedWeapon.id, previewSkinId) },
                        onGoShop = onGoShop,
                        modifier = Modifier
                            .weight(1.18f)
                            .fillMaxHeight()
                    )
                }
            } else {
                // PORTRAIT: Top Live 3D Stage | Middle Horizontal Weapon Strip | Bottom Stats & Skins
                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .fillMaxWidth()
                ) {
                    Surface(
                        color = Color(0xAA050B18),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, WpnCyan.copy(alpha = 0.4f)),
                        modifier = Modifier.align(Alignment.TopCenter)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.GpsFixed, null, tint = WpnCyan, modifier = Modifier.size(12.dp))
                            Text(
                                "LOOT NA PARTIDA • ARRASTE PARA GIRAR 3D",
                                color = WpnCyan,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1
                            )
                        }
                    }
                    Surface(
                        color = Color(0xCC050B18),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, WpnYellow.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                            Text(
                                selectedWeapon.name,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                maxLines = 1
                            )
                            Text(
                                selectedWeapon.category.uppercase(),
                                color = WpnCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Horizontal Weapon Picker
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredWeapons, key = { it.id }) { w ->
                        val equippedSkin = weaponSkins[w.id] ?: "skin_default"
                        val skinDef = allSkins.firstOrNull { it.targetSkinId == equippedSkin }
                        WeaponListCard(
                            weapon = w,
                            selected = w.id == selectedWeapon.id,
                            hasCustomSkin = equippedSkin != "skin_default",
                            skinSwatch = wpnHex(skinDef?.swatchHex ?: "#475569"),
                            compactWidth = true,
                            onClick = { selectedWeaponId = w.id }
                        )
                    }
                }

                // Bottom Stats + Skin Equip Panel
                WeaponStatsAndSkinsPanel(
                    weapon = selectedWeapon,
                    skins = allSkins,
                    profile = profile,
                    equippedSkinId = equippedSkinForWeapon,
                    previewSkinId = previewSkinId,
                    selectedSkinDef = selectedSkinDef,
                    isSelectedSkinOwned = isSelectedSkinOwned,
                    isSelectedSkinEquipped = isSelectedSkinEquipped,
                    compact = true,
                    onSelectSkin = { skinId -> previewSkinId = skinId },
                    onEquipSkin = { onEquipWeaponSkin(selectedWeapon.id, previewSkinId) },
                    onGoShop = onGoShop,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun WeaponsTopHeader(
    profile: UserProfile,
    weaponCount: Int,
    onResetRotation: () -> Unit,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xD8050B18), RoundedCornerShape(10.dp))
            .border(1.dp, WpnCyan.copy(alpha = 0.28f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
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
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, WpnCyan.copy(alpha = 0.55f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(38.dp)
                    .clickable(onClick = onBack)
                    .testTag("weapons_back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar ao Lobby", tint = Color.White, modifier = Modifier.size(19.dp))
                }
            }
            Column {
                Text(
                    "ARMAS ($weaponCount)",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 14.sp,
                    maxLines = 1
                )
                Text(
                    "EQUIPAR APENAS SKINS • TODAS NO MAPA",
                    color = WpnYellow,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = Color(0xFF0C1936),
                shape = CircleShape,
                border = BorderStroke(1.dp, WpnCyan.copy(alpha = 0.5f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(32.dp)
                    .clickable(onClick = onResetRotation)
                    .testTag("weapons_reset_rotation")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.RotateLeft, "Resetar rotação 3D", tint = WpnCyan, modifier = Modifier.size(16.dp))
                }
            }
            Surface(
                color = Color(0xFF0A152E),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, WpnYellow.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.MonetizationOn, null, tint = WpnYellow, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("${profile.coins}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 10.5.sp)
                }
            }
            Surface(
                color = Color(0xFF0A152E),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, WpnCyan.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Diamond, null, tint = WpnCyan, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("${profile.gems}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 10.5.sp)
                }
            }
        }
    }
}

@Composable
private fun WeaponListCard(
    weapon: WeaponDef,
    selected: Boolean,
    hasCustomSkin: Boolean,
    skinSwatch: Color,
    compactWidth: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) Color(0xEB10264F) else WpnCardBg,
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(
            width = if (selected) 1.7.dp else 1.dp,
            color = if (selected) WpnYellow else WpnCyan.copy(alpha = 0.22f)
        ),
        modifier = Modifier
            .then(if (compactWidth) Modifier.width(136.dp) else Modifier.fillMaxWidth())
            .clickable(onClick = onClick)
            .testTag("weapon_card_${weapon.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(skinSwatch.copy(alpha = if (hasCustomSkin) 0.45f else 0.22f))
                    .border(1.dp, if (selected) WpnYellow else skinSwatch, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.GpsFixed,
                    contentDescription = null,
                    tint = if (selected) WpnYellow else Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    weapon.name,
                    color = if (selected) WpnYellow else Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        weapon.category.uppercase(),
                        color = WpnCyan.copy(alpha = 0.85f),
                        fontSize = 7.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (hasCustomSkin) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(WpnEmerald)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeaponStatsAndSkinsPanel(
    weapon: WeaponDef,
    skins: List<VaultItemDef>,
    profile: UserProfile,
    equippedSkinId: String,
    previewSkinId: String,
    selectedSkinDef: VaultItemDef,
    isSelectedSkinOwned: Boolean,
    isSelectedSkinEquipped: Boolean,
    compact: Boolean,
    onSelectSkin: (String) -> Unit,
    onEquipSkin: () -> Unit,
    onGoShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accuracy = (1f - (weapon.spread.toFloat() / 0.08f)).coerceIn(0.15f, 1f)
    val fireRate = if (weapon.fireRateMs <= 0) 0.5f else (1f - ((weapon.fireRateMs - 60f) / 960f)).coerceIn(0.12f, 1f)
    val reloadScore = if (weapon.reloadMs <= 0) 1f else (1f - ((weapon.reloadMs - 900f) / 1500f)).coerceIn(0.18f, 1f)
    val magScore = if (weapon.magSize <= 0) 1f else (weapon.magSize / 60f).coerceIn(0.10f, 1f)

    Surface(
        color = WpnGlass,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.2.dp, WpnCyan.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(if (compact) 8.dp else 10.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "ATRIBUTOS",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
                Surface(
                    color = Color(0x3322D3EE),
                    shape = RoundedCornerShape(5.dp),
                    border = BorderStroke(0.8.dp, WpnCyan.copy(alpha = 0.6f))
                ) {
                    Text(
                        "ENCONTRADA NA PARTIDA",
                        color = WpnCyan,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Crisp Free Fire-style dual-column stat bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    WeaponStatBar("DANO", (weapon.damage / 95f).coerceIn(0.12f, 1f), "${weapon.damage}", WpnOrange)
                    WeaponStatBar("ALCANCE", (weapon.range / 292f).coerceIn(0.08f, 1f), "${weapon.range}m", WpnCyan)
                    WeaponStatBar("PRECISÃO", accuracy, "${(accuracy * 100).toInt()}", WpnYellow)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    WeaponStatBar("CADÊNCIA", fireRate, if (weapon.fireRateMs > 0) "${weapon.fireRateMs}" else "-", WpnOrange)
                    WeaponStatBar("PENTE", magScore, if (weapon.magSize > 0) "${weapon.magSize}" else "∞", WpnEmerald)
                    WeaponStatBar("RECARGA", reloadScore, if (weapon.reloadMs > 0) "${weapon.reloadMs}" else "-", Color(0xFF38BDF8))
                }
            }

            // Skins-only section header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Style, null, tint = WpnYellow, modifier = Modifier.size(14.dp))
                    Text(
                        "SKINS PARA ${weapon.name}",
                        color = WpnYellow,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    selectedSkinDef.rarity,
                    color = wpnRarityColor(selectedSkinDef.rarity),
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // Horizontal Skin Selector
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(skins, key = { it.id }) { sk ->
                    val targetSkin = sk.targetSkinId ?: "skin_default"
                    val owned = VaultCatalog.isOwned(sk, profile)
                    val isEq = targetSkin == equippedSkinId
                    val isSel = targetSkin == previewSkinId
                    val swatch = wpnHex(sk.swatchHex)
                    val rCol = wpnRarityColor(sk.rarity)
                    Surface(
                        color = if (isSel) swatch.copy(alpha = 0.28f) else Color(0xCC060E20),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            width = if (isSel) 1.8.dp else 1.dp,
                            color = when {
                                isSel -> WpnYellow
                                isEq -> WpnEmerald
                                owned -> rCol.copy(alpha = 0.6f)
                                else -> Color(0x33FFFFFF)
                            }
                        ),
                        modifier = Modifier
                            .width(78.dp)
                            .clickable { onSelectSkin(targetSkin) }
                            .testTag("weapon_skin_${targetSkin}")
                    ) {
                        Column(
                            modifier = Modifier.padding(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        Brush.horizontalGradient(listOf(swatch, wpnHex(sk.secondaryHex)))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isEq -> Icon(Icons.Filled.CheckCircle, "Equipada", tint = Color.White, modifier = Modifier.size(14.dp))
                                    !owned -> Icon(Icons.Filled.Lock, "Bloqueada", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(13.dp))
                                }
                            }
                            Text(
                                sk.name,
                                color = if (owned) Color.White else Color(0xFF94A3B8),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // ONLY Skin Equip CTA (no starting-weapon equip!)
            if (isSelectedSkinOwned) {
                val enabled = !isSelectedSkinEquipped
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(TacticalChamferSm)
                        .clickable(
                            enabled = enabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = TacticalGoldInk),
                            onClick = onEquipSkin
                        )
                        .testTag("weapons_equip_skin_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawChamferPlate(
                            cutPx = 8f,
                            topColor = if (enabled) TacticalGoldBright else Color(0xCC0D4F3B),
                            bottomColor = if (enabled) TacticalGoldMid else Color(0xE0073327),
                            borderColor = if (enabled) TacticalGoldDeep else WpnEmerald,
                            strokePx = 1.8f,
                            topHighlight = if (enabled) Color(0xDDFFFBEB) else Color(0x33FFFFFF)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isSelectedSkinEquipped) Icons.Filled.CheckCircle else Icons.Filled.Style,
                            contentDescription = null,
                            tint = if (enabled) TacticalGoldInk else Color(0xFF6EE7B7),
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isSelectedSkinEquipped) "SKIN EQUIPADA NESTA ARMA" else "EQUIPAR SKIN",
                            color = if (enabled) TacticalGoldInk else Color(0xFF6EE7B7),
                            fontFamily = BarlowCondensedFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 0.7.sp,
                            fontSize = 14.5.sp,
                            maxLines = 1
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(TacticalChamferSm)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = TacticalGoldInk),
                            onClick = onGoShop
                        )
                        .testTag("weapons_go_shop_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawChamferPlate(
                            cutPx = 8f,
                            topColor = Color(0xFF38E8FF),
                            bottomColor = Color(0xFF0891B2),
                            borderColor = Color(0xFF0E7490),
                            strokePx = 1.8f,
                            topHighlight = Color(0xDDFFFFFF)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = TacticalGoldInk, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "OBTER SKIN NA LOJA",
                            color = TacticalGoldInk,
                            fontFamily = BarlowCondensedFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 0.7.sp,
                            fontSize = 14.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeaponStatBar(
    label: String,
    progress: Float,
    valueText: String,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = Color(0xFFCBD5E1), fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Text(valueText, color = color, fontSize = 8.sp, fontWeight = FontWeight.Black)
        }
        LinearProgressIndicator(
            progress = { progress },
            color = color,
            trackColor = Color(0x33FFFFFF),
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}
