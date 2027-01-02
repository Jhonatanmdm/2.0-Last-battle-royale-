package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Gamepad
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CrosshairConfig
import com.example.data.NicknameValidator
import com.example.data.UserProfile
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BarlowCondensedFont
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.RajdhaniFont
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class SettingsTab(
    val id: String,
    val label: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector
) {
    BASIC("basic", "BÁSICO", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle),
    SENSITIVITY("sensitivity", "SENSIBILIDADE", Icons.Filled.MyLocation, Icons.Outlined.MyLocation),
    CONTROLS("controls", "CONTROLES", Icons.Filled.Gamepad, Icons.Outlined.Gamepad),
    GRAPHICS("graphics", "GRÁFICOS", Icons.Filled.HighQuality, Icons.Outlined.HighQuality),
    AUDIO("audio", "ÁUDIO", Icons.AutoMirrored.Filled.VolumeUp, Icons.AutoMirrored.Filled.VolumeUp)
}

@Composable
fun SettingsPanel(
    profile: UserProfile,
    isGuest: Boolean = false,
    onLinkGoogle: () -> Unit = {},
    onOpenHudEditor: () -> Unit = {},
    onOpenRename: () -> Unit = {},
    onSaveName: (String) -> Unit,
    onSaveSettings: (String, Float, Float, Boolean) -> Unit,
    onClose: () -> Unit,
    crosshairConfig: CrosshairConfig = CrosshairConfig(),
    onCrosshairChanged: (CrosshairConfig) -> Unit = {}
) {
    BackHandler { onClose() }

    val rm = LocalResponsiveMetrics.current
    var activeTab by remember { mutableStateOf(SettingsTab.BASIC) }
    var graphics by remember(profile.graphicsQuality) { mutableStateOf(profile.graphicsQuality) }
    var volume by remember(profile.masterVolume) { mutableFloatStateOf(profile.masterVolume.toFloat()) }
    var sens by remember(profile.sensitivity) { mutableFloatStateOf(profile.sensitivity.toFloat()) }
    var autoAim by remember(profile.autoAimEnabled) { mutableStateOf(profile.autoAimEnabled) }
    var savedFlash by remember { mutableStateOf(false) }

    val hasChanges = graphics != profile.graphicsQuality ||
        kotlin.math.abs(volume - profile.masterVolume.toFloat()) > 0.01f ||
        kotlin.math.abs(sens - profile.sensitivity.toFloat()) > 0.01f ||
        autoAim != profile.autoAimEnabled

    val renameCards = remember(profile.ownedSkinIds) {
        NicknameValidator.availableCardCount(profile)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060B15))
            .testTag("settings_screen_root")
    ) {
        // Subtle atmospheric backdrop matching Free Fire settings dark slate aesthetic
        Image(
            painter = painterResource(id = R.drawable.img_loading_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.16f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xF5070D1A),
                        0.45f to Color(0xEA081122),
                        1.0f to Color(0xF5050914)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // === TOP BAR (Free Fire Style) ===
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (rm.isCompactHeight) 50.dp else 58.dp)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xF20C172B), Color(0xDC081020)))
                    )
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar ao lobby",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = TacticalGoldBright,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "CONFIGURAÇÕES",
                            fontFamily = BarlowCondensedFont,
                            fontSize = if (rm.isCompactHeight) 20.sp else 23.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 1.sp,
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = if (hasChanges) "Alterações pendentes" else "Última sincronização ok",
                            fontFamily = RajdhaniFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (hasChanges) TacticalGoldBright else EmeraldReady
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Quick HUD Editor pill
                    if (!rm.isCompactWidth) {
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(TacticalChamferSm)
                                .clickable { onOpenHudEditor() }
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .height(40.dp)
                                    .clip(TacticalChamferSm)
                                    .background(Color(0xFF0E223B))
                                    .border(1.2.dp, CyberCyan.copy(alpha = 0.7f), TacticalChamferSm)
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Gamepad,
                                        contentDescription = null,
                                        tint = CyberCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "HUD PERSONALIZADO",
                                        fontFamily = BarlowCondensedFont,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = CyberCyan,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            }
                        }
                    }

                    // Primary Save CTA
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(TacticalChamferSm)
                            .clickable {
                                onSaveSettings(graphics, volume, sens, autoAim)
                                savedFlash = true
                            }
                            .testTag("save_settings_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(TacticalChamferSm)
                                .background(
                                    Brush.verticalGradient(
                                        if (hasChanges || savedFlash)
                                            listOf(TacticalGoldBright, TacticalGoldMid)
                                        else
                                            listOf(Color(0xFF334155), Color(0xFF1E293B))
                                    )
                                )
                                .border(
                                    1.5.dp,
                                    if (hasChanges || savedFlash) TacticalGoldDeep else TacticalSteelBorder,
                                    TacticalChamferSm
                                )
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (!hasChanges && savedFlash) Icons.Filled.Check else Icons.Filled.Save,
                                    contentDescription = null,
                                    tint = if (hasChanges || savedFlash) TacticalGoldInk else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (!hasChanges && savedFlash) "SALVO" else "SALVAR",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    color = if (hasChanges || savedFlash) TacticalGoldInk else Color.White,
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }
                    }
                }
            }

            // Gold accent hairline
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(TacticalGoldBright, TacticalGoldMid.copy(alpha = 0.45f), Color.Transparent)
                        )
                    )
            )

            // === BODY: LEFT SIDEBAR + RIGHT CONTENT ===
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Left Vertical Category Rail (Free Fire classic layout)
                Column(
                    modifier = Modifier
                        .width(if (rm.isCompactWidth) 128.dp else 172.dp)
                        .fillMaxHeight()
                        .background(Color(0xE0070E1C))
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SettingsTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clickable { activeTab = tab }
                                .testTag("settings_tab_${tab.id}")
                        ) {
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(TacticalGoldMid.copy(alpha = 0.34f), Color.Transparent)
                                            )
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .width(4.dp)
                                        .fillMaxHeight(0.76f)
                                        .background(TacticalGoldBright)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                                    contentDescription = tab.label,
                                    tint = if (selected) TacticalGoldBright else TextSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = tab.label,
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = if (rm.isCompactWidth) 13.sp else 15.sp,
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                                    color = if (selected) Color.White else TextSecondary,
                                    letterSpacing = 0.6.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    // Bottom Account Mode chip in sidebar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .clip(TacticalChamferSm)
                            .background(Color(0xFF0E182B))
                            .border(1.dp, TacticalSteelBorder, TacticalChamferSm)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Column {
                            Text(
                                text = if (isGuest) "CONVIDADO" else "CONTA GOOGLE",
                                fontFamily = BarlowCondensedFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isGuest) AmberGold else EmeraldReady
                            )
                            Text(
                                text = "ID • ${profile.callsign}",
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 10.sp,
                                color = TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Vertical divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(TacticalSteelBorder.copy(alpha = 0.5f))
                )

                // Right Content Panel with smooth transitions
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) { tab ->
                    LazyColumn(
                        contentPadding = PaddingValues(
                            horizontal = if (rm.isCompactWidth) 12.dp else 20.dp,
                            vertical = 12.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        when (tab) {
                            SettingsTab.BASIC -> {
                                item {
                                    SettingsSectionHeader("CONTA E IDENTIDADE", "Perfil do operador e vinculação")
                                }
                                item {
                                    SettingsCard(accent = TacticalGoldBright) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "NICK DO OPERADOR",
                                                    fontFamily = BarlowCondensedFont,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextSecondary,
                                                    letterSpacing = 0.7.sp
                                                )
                                                Text(
                                                    text = profile.displayName,
                                                    fontFamily = BarlowCondensedFont,
                                                    fontSize = 24.sp,
                                                    fontWeight = FontWeight.Black,
                                                    fontStyle = FontStyle.Italic,
                                                    color = TacticalGoldBright
                                                )
                                                Text(
                                                    text = "Cartões disponíveis: $renameCards  •  Ou 500 diamantes",
                                                    fontFamily = RajdhaniFont,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = TextSecondary
                                                )
                                            }
                                            Button(
                                                onClick = onOpenRename,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = TacticalGoldBright,
                                                    contentColor = TacticalGoldInk
                                                ),
                                                shape = TacticalChamferSm,
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("settings_open_rename_btn")
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    "TROCAR NICK",
                                                    fontFamily = BarlowCondensedFont,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        }
                                    }
                                }
                                if (isGuest) {
                                    item {
                                        SettingsCard(accent = AmberGold, bgColor = Color(0xCC241805)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        "SALVE SEU PROGRESSO",
                                                        fontFamily = BarlowCondensedFont,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = AmberGold
                                                    )
                                                    Text(
                                                        "Vincule sua conta Google para proteger suas skins, nível e moedas.",
                                                        fontFamily = RajdhaniFont,
                                                        fontSize = 12.sp,
                                                        color = TextSecondary
                                                    )
                                                }
                                                Spacer(Modifier.width(12.dp))
                                                Button(
                                                    onClick = onLinkGoogle,
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = AmberGold,
                                                        contentColor = ObsidianDeep
                                                    ),
                                                    shape = TacticalChamferSm,
                                                    modifier = Modifier.height(48.dp)
                                                ) {
                                                    Text(
                                                        "VINCULAR",
                                                        fontFamily = BarlowCondensedFont,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Black
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        SettingsInfoTile("REGIÃO", "BR / LATAM", CyberCyan, Modifier.weight(1f))
                                        SettingsInfoTile("NÍVEL", "NV. ${profile.level}", TacticalGoldBright, Modifier.weight(1f))
                                        SettingsInfoTile("SEGURANÇA", if (isGuest) "LOCAL" else "NUVEM", if (isGuest) AmberGold else EmeraldReady, Modifier.weight(1f))
                                    }
                                }
                            }

                            SettingsTab.SENSITIVITY -> {
                                item {
                                    SettingsSectionHeader("SENSIBILIDADE DA MIRA", "Ajuste a velocidade da câmera e mira em combate")
                                }
                                item {
                                    SettingsCard(accent = CyberCyan) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    "GERAL / CÂMERA 360°",
                                                    fontFamily = BarlowCondensedFont,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(CyberCyan.copy(alpha = 0.16f))
                                                        .border(1.dp, CyberCyan.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "${"%.2f".format(sens)}x",
                                                        fontFamily = JetBrainsMonoFont,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = CyberCyan
                                                    )
                                                }
                                            }
                                            Slider(
                                                value = sens,
                                                onValueChange = { sens = it; savedFlash = false },
                                                valueRange = 0.4f..2.2f,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = CyberCyan,
                                                    activeTrackColor = CyberCyan,
                                                    inactiveTrackColor = Color(0xFF1E293B)
                                                )
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                listOf(
                                                    "BAIXA" to 0.70f,
                                                    "PADRÃO" to 1.00f,
                                                    "ALTA" to 1.45f,
                                                    "PRO" to 1.85f
                                                ).forEach { (label, valF) ->
                                                    val active = kotlin.math.abs(sens - valF) < 0.08f
                                                    PresetChip(
                                                        label = label,
                                                        active = active,
                                                        accent = CyberCyan,
                                                        modifier = Modifier.weight(1f),
                                                        onClick = { sens = valF; savedFlash = false }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    SettingsCard(accent = TacticalGoldBright) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    "ASSISTÊNCIA DE MIRA",
                                                    fontFamily = BarlowCondensedFont,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White
                                                )
                                                Text(
                                                    "Ajuda suave ao alinhar a mira no alvo inimigo em movimento.",
                                                    fontFamily = RajdhaniFont,
                                                    fontSize = 12.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Switch(
                                                checked = autoAim,
                                                onCheckedChange = { autoAim = it; savedFlash = false },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = TacticalGoldInk,
                                                    checkedTrackColor = TacticalGoldBright,
                                                    uncheckedTrackColor = Color(0xFF1E293B)
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            SettingsTab.CONTROLS -> {
                                item {
                                    SettingsSectionHeader("CONTROLES & MIRA", "Configure o HUD de batalha e o estilo da mira")
                                }
                                item {
                                    SettingsCard(accent = CyberCyan) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(46.dp)
                                                        .clip(TacticalChamferSm)
                                                        .background(CyberCyan.copy(alpha = 0.16f))
                                                        .border(1.2.dp, CyberCyan, TacticalChamferSm),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        Icons.Filled.Tune,
                                                        contentDescription = null,
                                                        tint = CyberCyan,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                                Spacer(Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        "HUD PERSONALIZADO",
                                                        fontFamily = BarlowCondensedFont,
                                                        fontSize = 17.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = Color.White
                                                    )
                                                    Text(
                                                        "Arraste, redimensione e ajuste opacidade dos botões na tela.",
                                                        fontFamily = RajdhaniFont,
                                                        fontSize = 12.sp,
                                                        color = TextSecondary
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Button(
                                                onClick = onOpenHudEditor,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = CyberCyan,
                                                    contentColor = ObsidianDeep
                                                ),
                                                shape = TacticalChamferSm,
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("open_hud_editor_button")
                                            ) {
                                                Text(
                                                    "ABRIR EDITOR",
                                                    fontFamily = BarlowCondensedFont,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        }
                                    }
                                }
                                item {
                                    CrosshairSettingsSection(
                                        config = crosshairConfig,
                                        onConfigChanged = onCrosshairChanged
                                    )
                                }
                            }

                            SettingsTab.GRAPHICS -> {
                                item {
                                    SettingsSectionHeader("GRÁFICOS & DESEMPENHO", "Equilibre qualidade visual e taxa de quadros")
                                }
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        GraphicsTierCard(
                                            id = "LOW",
                                            title = "SUAVE",
                                            badge = "MAIS FPS",
                                            desc = "Ideal para aparelhos leves e bateria.",
                                            icon = Icons.Filled.Speed,
                                            accent = EmeraldReady,
                                            selected = graphics == "LOW",
                                            testTag = "graphics_low_button",
                                            modifier = Modifier.weight(1f),
                                            onClick = { graphics = "LOW"; savedFlash = false }
                                        )
                                        GraphicsTierCard(
                                            id = "MEDIUM",
                                            title = "PADRÃO",
                                            badge = "EQUILÍBRIO",
                                            desc = "Sombras suaves e boa nitidez 3D.",
                                            icon = Icons.Filled.Bolt,
                                            accent = CyberCyan,
                                            selected = graphics == "MEDIUM",
                                            testTag = "graphics_medium_button",
                                            modifier = Modifier.weight(1f),
                                            onClick = { graphics = "MEDIUM"; savedFlash = false }
                                        )
                                        GraphicsTierCard(
                                            id = "HIGH",
                                            title = "ULTRA",
                                            badge = "MÁXIMO",
                                            desc = "Texturas nítidas e iluminação total.",
                                            icon = Icons.Filled.VerifiedUser,
                                            accent = TacticalGoldBright,
                                            selected = graphics == "HIGH",
                                            testTag = "graphics_high_button",
                                            modifier = Modifier.weight(1f),
                                            onClick = { graphics = "HIGH"; savedFlash = false }
                                        )
                                    }
                                }
                            }

                            SettingsTab.AUDIO -> {
                                item {
                                    SettingsSectionHeader("ÁUDIO DO JOGO", "Volume principal dos tiros, passos e interface")
                                }
                                item {
                                    SettingsCard(accent = TacticalGoldBright) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = if (volume <= 0.01f) Icons.AutoMirrored.Filled.VolumeOff else Icons.Filled.GraphicEq,
                                                        contentDescription = null,
                                                        tint = TacticalGoldBright,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        "VOLUME GERAL",
                                                        fontFamily = BarlowCondensedFont,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(TacticalGoldBright.copy(alpha = 0.16f))
                                                        .border(1.dp, TacticalGoldMid, RoundedCornerShape(6.dp))
                                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "${(volume * 100).toInt()}%",
                                                        fontFamily = JetBrainsMonoFont,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = TacticalGoldBright
                                                    )
                                                }
                                            }
                                            Slider(
                                                value = volume,
                                                onValueChange = { volume = it; savedFlash = false },
                                                colors = SliderDefaults.colors(
                                                    thumbColor = TacticalGoldBright,
                                                    activeTrackColor = TacticalGoldBright,
                                                    inactiveTrackColor = Color(0xFF1E293B)
                                                )
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                listOf(
                                                    "MUDO" to 0f,
                                                    "25%" to 0.25f,
                                                    "50%" to 0.50f,
                                                    "75%" to 0.75f,
                                                    "100%" to 1f
                                                ).forEach { (label, valF) ->
                                                    val active = kotlin.math.abs(volume - valF) < 0.04f
                                                    PresetChip(
                                                        label = label,
                                                        active = active,
                                                        accent = TacticalGoldBright,
                                                        modifier = Modifier.weight(1f),
                                                        onClick = { volume = valF; savedFlash = false }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(28.dp)
                .background(TacticalGoldBright)
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                fontFamily = BarlowCondensedFont,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = 0.8.sp,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontFamily = RajdhaniFont,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun SettingsCard(
    accent: Color,
    bgColor: Color = Color(0xDC0C1526),
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TacticalChamferSm)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawChamferPlate(
                cutPx = 9f,
                topColor = bgColor,
                bottomColor = bgColor.copy(alpha = 0.94f),
                borderColor = accent.copy(alpha = 0.55f),
                strokePx = 1.6f
            )
        }
        Box(modifier = Modifier.padding(14.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingsInfoTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = TacticalChamferSm,
        color = Color(0xD80A1324),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                fontFamily = BarlowCondensedFont,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 0.6.sp
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFont,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(TacticalChamferSm)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(TacticalChamferSm)
                .background(if (active) accent.copy(alpha = 0.24f) else Color(0xFF0E1A2E))
                .border(1.2.dp, if (active) accent else TacticalSteelBorder, TacticalChamferSm),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = BarlowCondensedFont,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (active) accent else TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GraphicsTierCard(
    id: String,
    title: String,
    badge: String,
    desc: String,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(TacticalChamferLg)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawChamferPlate(
                cutPx = 12f,
                topColor = if (selected) accent.copy(alpha = 0.22f) else Color(0xDD0B1424),
                bottomColor = Color(0xEE060C18),
                borderColor = if (selected) accent else TacticalSteelBorder,
                strokePx = if (selected) 2.4f else 1.4f,
                cornerAccent = if (selected) accent else null
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (selected) 0.26f else 0.12f))
                    .border(1.4.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Text(
                text = title,
                fontFamily = BarlowCondensedFont,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                color = if (selected) accent else Color.White
            )
            Surface(
                color = accent.copy(alpha = 0.18f),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = badge,
                    fontFamily = JetBrainsMonoFont,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Text(
                text = desc,
                fontFamily = RajdhaniFont,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary,
                maxLines = 2
            )
            if (selected) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "ATIVO",
                        fontFamily = BarlowCondensedFont,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Black,
                        color = accent
                    )
                }
            }
        }
    }
}
