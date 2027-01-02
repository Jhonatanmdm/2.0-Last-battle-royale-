package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NicknameValidationResult
import com.example.data.NicknameValidator
import com.example.data.UserProfile
import com.example.ui.theme.BarlowCondensedFont
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.RajdhaniFont
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Mandatory first-time nickname creation screen shown AFTER the splash screen
 * and BEFORE account creation/login (applies to both Google accounts and Guests).
 * Styled with the handcrafted Last Stand tactical chamfered carbon & forged gold design.
 */
@Composable
fun NicknameSetupScreen(
    initialValue: String = "",
    takenKeys: Set<String> = emptySet(),
    onConfirm: (String) -> NicknameValidationResult
) {
    val rm = LocalResponsiveMetrics.current
    val density = LocalDensity.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    var input by remember { mutableStateOf(initialValue.take(NicknameValidator.MAX_NICKNAME_LENGTH)) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var suggestionSeed by remember { mutableIntStateOf(0) }

    val liveValidation = remember(input) {
        if (input.isBlank()) null else NicknameValidator.validate(input)
    }
    val inputKey = remember(input) { NicknameValidator.toUniqueKey(input) }
    val isLocallyTaken = remember(inputKey, takenKeys) {
        inputKey.length >= 2 && inputKey in takenKeys
    }
    val suggestions = remember(suggestionSeed, inputKey, takenKeys) {
        val base = if (liveValidation is NicknameValidationResult.Valid) input else ""
        NicknameValidator.suggestAlternatives(base, takenKeys + setOfNotNull(inputKey.takeIf { it.isNotEmpty() }))
    }
    val canSubmit = liveValidation is NicknameValidationResult.Valid && !isLocallyTaken

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianDeep)
            .clipToBounds()
    ) {
        val isPortrait = maxHeight > maxWidth
        val artAlignment = if (isPortrait) BiasAlignment(0.46f, -0.05f) else Alignment.CenterEnd

        Image(
            painter = painterResource(id = R.drawable.img_entry_keyart),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = artAlignment,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xCC040814),
                        0.55f to Color(0x8A050A16),
                        1.0f to Color(0xBB040814)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0xA6040814),
                        0.5f to Color(0x88050A16),
                        1f to Color(0xEC030712)
                    )
                )
        )

        val compactForIme = isImeVisible && !isPortrait
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                )
                .windowInsetsPadding(
                    WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom)
                )
                .padding(
                    horizontal = if (rm.isCompactWidth) 12.dp else 22.dp,
                    vertical = if (compactForIme) 4.dp else 8.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .clip(TacticalChamferLg)
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawChamferPlate(
                        cutPx = 16f,
                        topColor = Color(0xEE101829),
                        bottomColor = Color(0xF5070B14),
                        borderColor = TacticalGoldMid.copy(alpha = 0.8f),
                        strokePx = 2f,
                        cornerAccent = TacticalGoldBright
                    )
                }

                Column(
                    modifier = Modifier
                        .verticalScroll(scrollState)
                        .padding(
                            horizontal = if (rm.isCompactWidth) 14.dp else 20.dp,
                            vertical = if (compactForIme) 8.dp else if (rm.isCompactHeight) 10.dp else 14.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header row: Tactical badge icon + title + Live Callsign Tag preview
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
                                    .size(40.dp)
                                    .clip(TacticalChamferSm),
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
                                Icon(
                                    imageVector = Icons.Filled.Badge,
                                    contentDescription = "Identidade tática",
                                    tint = TacticalGoldInk,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "IDENTIDADE DO OPERADOR",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = if (compactForIme) 16.sp else if (rm.isCompactHeight) 19.sp else 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontStyle = FontStyle.Italic,
                                    letterSpacing = 0.8.sp,
                                    color = TacticalGoldBright,
                                    maxLines = 1
                                )
                                if (!compactForIme) {
                                    Text(
                                        text = "Nick exclusivo • Ninguém pode usar o mesmo nome",
                                        fontFamily = RajdhaniFont,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CyberCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (!rm.isCompactWidth && !compactForIme) {
                            Spacer(Modifier.width(10.dp))
                            LiveNickPreviewTag(nick = input.ifBlank { "SEU_NICK" })
                        }
                    }

                    if (rm.isCompactWidth && !compactForIme) {
                        Spacer(Modifier.height(8.dp))
                        LiveNickPreviewTag(nick = input.ifBlank { "SEU_NICK" })
                    }

                    Spacer(Modifier.height(if (compactForIme) 4.dp else if (rm.isCompactHeight) 8.dp else 12.dp))

                    // Tactical Input Field
                    OutlinedTextField(
                        value = input,
                        onValueChange = { next ->
                            if (next.length <= NicknameValidator.MAX_NICKNAME_LENGTH && next.none { it == '\n' || it == '\r' }) {
                                input = next
                                errorMsg = null
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            autoCorrectEnabled = false,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                keyboardController?.hide()
                                if (input.isNotBlank() && !isLocallyTaken) {
                                    when (val res = onConfirm(input)) {
                                        is NicknameValidationResult.Valid -> errorMsg = null
                                        is NicknameValidationResult.Invalid -> errorMsg = res.message
                                    }
                                }
                            }
                        ),
                        textStyle = TextStyle(
                            fontFamily = BarlowCondensedFont,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = TextPrimary
                        ),
                        label = {
                            Text(
                                "SEU NICK EXCLUSIVO (3 A 15)",
                                fontFamily = BarlowCondensedFont,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        },
                        placeholder = {
                            Text(
                                "Ex: GhostBR_07",
                                fontFamily = RajdhaniFont,
                                color = Color(0xFF64748B)
                            )
                        },
                        trailingIcon = {
                            if (input.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        input = ""
                                        errorMsg = null
                                    }
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "Limpar nick",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        supportingText = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sem espaços, +18 ou nicks repetidos",
                                    fontFamily = RajdhaniFont,
                                    color = TextSecondary,
                                    fontSize = 10.5.sp
                                )
                                Text(
                                    text = "${input.length}/${NicknameValidator.MAX_NICKNAME_LENGTH}",
                                    fontFamily = JetBrainsMonoFont,
                                    color = if (input.length == NicknameValidator.MAX_NICKNAME_LENGTH) TacticalGoldBright else CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                )
                            }
                        },
                        isError = errorMsg != null || liveValidation is NicknameValidationResult.Invalid || isLocallyTaken,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TacticalGoldBright,
                            unfocusedBorderColor = TacticalSteelBorder,
                            focusedLabelColor = TacticalGoldBright,
                            unfocusedLabelColor = TextSecondary,
                            cursorColor = TacticalGoldBright,
                            focusedContainerColor = Color(0xCC060B15),
                            unfocusedContainerColor = Color(0xB3060B15),
                            errorContainerColor = Color(0xB317080B),
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            errorBorderColor = CrimsonAlert,
                            errorLabelColor = CrimsonAlert
                        ),
                        shape = TacticalChamferSm,
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringIntoViewRequester)
                            .onFocusEvent { state ->
                                if (state.isFocused) {
                                    coroutineScope.launch {
                                        delay(220L)
                                        bringIntoViewRequester.bringIntoView()
                                    }
                                }
                            }
                            .testTag("nickname_setup_input")
                    )

                    // Live status feedback chip
                    val activeError = errorMsg
                        ?: (liveValidation as? NicknameValidationResult.Invalid)?.message
                        ?: if (isLocallyTaken) "Esse nick já está em uso. Escolha outro!" else null

                    Spacer(Modifier.height(4.dp))
                    if (activeError != null) {
                        NickStatusBanner(
                            text = activeError,
                            accent = CrimsonAlert,
                            isError = true
                        )
                    } else if (canSubmit) {
                        NickStatusBanner(
                            text = "Nick disponível, único e aprovado!",
                            accent = EmeraldReady,
                            isError = false
                        )
                    }

                    // Quick unique nickname suggestions row
                    Spacer(Modifier.height(if (rm.isCompactHeight) 6.dp else 10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "SUGESTÕES:",
                            fontFamily = BarlowCondensedFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 0.5.sp
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            suggestions.forEachIndexed { idx, sug ->
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(32.dp)
                                        .clip(TacticalChamferSm)
                                        .clickable {
                                            input = sug
                                            errorMsg = null
                                        }
                                        .testTag("nick_suggestion_$idx"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.matchParentSize()) {
                                        drawChamferPlate(
                                            cutPx = 5f,
                                            topColor = Color(0xE013213B),
                                            bottomColor = Color(0xE80A1120),
                                            borderColor = CyberCyan.copy(alpha = 0.55f),
                                            strokePx = 1.3f
                                        )
                                    }
                                    Text(
                                        text = sug,
                                        color = Color(0xFFE2E8F0),
                                        fontFamily = JetBrainsMonoFont,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 9.dp)
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = { suggestionSeed += 1 },
                            modifier = Modifier.testTag("nick_refresh_suggestions_btn")
                        ) {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = "Gerar novas sugestões",
                                tint = TacticalGoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Trocas futuras custam 500 diamantes ou 1 Cartão Troca Nick (Eventos). Contas Google também validam unicidade global na nuvem.",
                        fontFamily = RajdhaniFont,
                        fontSize = 10.5.sp,
                        lineHeight = 13.sp,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(if (rm.isCompactHeight) 10.dp else 14.dp))

                    // Forged gold tactical confirm CTA
                    TacticalActionButton(
                        label = "CONFIRMAR NICK E CONTINUAR",
                        icon = Icons.Filled.Shield,
                        enabled = input.isNotBlank() && !isLocallyTaken,
                        accentTop = TacticalGoldBright,
                        accentBottom = TacticalGoldMid,
                        accentBorder = TacticalGoldDeep,
                        tag = "nickname_setup_confirm_btn",
                        onClick = {
                            keyboardController?.hide()
                            when (val res = onConfirm(input)) {
                                is NicknameValidationResult.Valid -> errorMsg = null
                                is NicknameValidationResult.Invalid -> errorMsg = res.message
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveNickPreviewTag(nick: String) {
    Box(modifier = Modifier.clip(TacticalChamferSm)) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawChamferPlate(
                cutPx = 7f,
                topColor = Color(0xEE172238),
                bottomColor = Color(0xF50A101C),
                borderColor = TacticalGoldMid.copy(alpha = 0.72f),
                strokePx = 1.5f,
                cornerAccent = TacticalGoldBright
            )
        }
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_lbr_logo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(26.dp)
                    .clip(TacticalChamferSm)
                    .background(Color(0xFF052A77))
                    .border(1.dp, TacticalGoldMid, TacticalChamferSm)
            )
            Column {
                Text(
                    text = nick.uppercase(),
                    color = Color.White,
                    fontFamily = BarlowCondensedFont,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "NV.1 • PRÉVIA",
                    color = TacticalGoldBright,
                    fontFamily = JetBrainsMonoFont,
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun NickStatusBanner(
    text: String,
    accent: Color,
    isError: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TacticalChamferSm)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawChamferPlate(
                cutPx = 6f,
                topColor = accent.copy(alpha = 0.16f),
                bottomColor = accent.copy(alpha = 0.08f),
                borderColor = accent.copy(alpha = 0.65f),
                strokePx = 1.3f
            )
        }
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isError) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = text,
                fontFamily = RajdhaniFont,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (isError) Color(0xFFFFD6D6) else accent,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun TacticalActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    accentTop: Color,
    accentBottom: Color,
    accentBorder: Color,
    tag: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    onClick: () -> Unit
) {
    val ink = if (enabled) TacticalGoldInk else Color(0xFF94A3B8)
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(TacticalChamferSm)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = if (enabled) TacticalGoldInk else Color.Transparent),
                onClick = onClick
            )
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawChamferPlate(
                cutPx = 9f,
                topColor = if (enabled) accentTop else Color(0xE01A2230),
                bottomColor = if (enabled) accentBottom else Color(0xE8101621),
                borderColor = if (enabled) accentBorder else TacticalSteelBorder,
                strokePx = 1.8f,
                topHighlight = if (enabled) Color(0xDDFFFBEB) else Color(0x28FFFFFF)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                color = ink,
                fontFamily = BarlowCondensedFont,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                letterSpacing = 0.7.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * Handcrafted tactical dialog for changing nickname AFTER initial setup.
 * Costs either 1 Cartão Troca Nick (earned in Events) or 500 Diamantes.
 * Supports live uniqueness checking (cloud or local) so no two players share a nick.
 */
@Composable
fun RenameNicknameDialog(
    profile: UserProfile,
    onRename: (newName: String, useCard: Boolean) -> Pair<Boolean, String>,
    onCheckTaken: (suspend (String) -> Boolean)? = null,
    onGoEvents: () -> Unit,
    onDismiss: () -> Unit
) {
    val density = LocalDensity.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    var input by remember(profile.displayName) {
        mutableStateOf(profile.displayName.take(NicknameValidator.MAX_NICKNAME_LENGTH))
    }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var checkingUnique by remember { mutableStateOf(false) }
    var remoteTaken by remember { mutableStateOf(false) }

    val availableCards = remember(profile.ownedSkinIds) {
        NicknameValidator.availableCardCount(profile)
    }
    val hasGems = profile.gems >= NicknameValidator.NICKNAME_CHANGE_COST_GEMS
    val hasCard = availableCards > 0
    val liveValidation = remember(input) {
        if (input.isBlank()) null else NicknameValidator.validate(input)
    }
    val isSameName = NicknameValidator.toUniqueKey(input) == NicknameValidator.toUniqueKey(profile.displayName)

    // Debounced live uniqueness check when connected to Firestore
    LaunchedEffect(input, onCheckTaken) {
        remoteTaken = false
        if (onCheckTaken == null || liveValidation !is NicknameValidationResult.Valid || isSameName) {
            checkingUnique = false
            return@LaunchedEffect
        }
        checkingUnique = true
        delay(360L)
        remoteTaken = runCatching { onCheckTaken(input) }.getOrDefault(false)
        checkingUnique = false
    }

    val validNewName = liveValidation is NicknameValidationResult.Valid && !isSameName && !remoteTaken && !checkingUnique

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8030712))
            .clickable(onClick = {
                keyboardController?.hide()
                onDismiss()
            })
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
            )
            .windowInsetsPadding(
                WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom)
            )
            .padding(horizontal = 12.dp, vertical = if (isImeVisible) 4.dp else 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .clip(TacticalChamferLg)
                .clickable(enabled = false) {}
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawChamferPlate(
                    cutPx = 14f,
                    topColor = Color(0xF5101829),
                    bottomColor = Color(0xFA070B14),
                    borderColor = TacticalGoldMid.copy(alpha = 0.82f),
                    strokePx = 2f,
                    cornerAccent = TacticalGoldBright
                )
            }

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(if (isImeVisible) 10.dp else 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TROCAR NICK",
                            fontFamily = BarlowCondensedFont,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = 0.8.sp,
                            color = TacticalGoldBright
                        )
                        Text(
                            text = "Atual: ${profile.displayName}  •  Nome único obrigatório",
                            fontFamily = RajdhaniFont,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("rename_dialog_close_btn")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Fechar", tint = TextPrimary)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Current balances: Cartão Troca Nick & Diamantes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f).clip(TacticalChamferSm)) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawChamferPlate(
                                cutPx = 6f,
                                topColor = if (hasCard) EmeraldReady.copy(alpha = 0.16f) else Color(0xCC121A2B),
                                bottomColor = Color(0xE0080D17),
                                borderColor = if (hasCard) EmeraldReady else TacticalSteelBorder,
                                strokePx = 1.4f
                            )
                        }
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.ConfirmationNumber,
                                contentDescription = "Cartões Troca Nick",
                                tint = if (hasCard) EmeraldReady else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text("CARTÕES", fontFamily = BarlowCondensedFont, fontSize = 9.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text(
                                    "$availableCards disponíveis",
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 10.5.sp,
                                    color = if (hasCard) EmeraldReady else TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).clip(TacticalChamferSm)) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawChamferPlate(
                                cutPx = 6f,
                                topColor = if (hasGems) CyberCyan.copy(alpha = 0.16f) else Color(0xCC121A2B),
                                bottomColor = Color(0xE0080D17),
                                borderColor = if (hasGems) CyberCyan else TacticalSteelBorder,
                                strokePx = 1.4f
                            )
                        }
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Diamond,
                                contentDescription = "Diamantes",
                                tint = if (hasGems) CyberCyan else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text("DIAMANTES", fontFamily = BarlowCondensedFont, fontSize = 9.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text(
                                    "${profile.gems} / 500",
                                    fontFamily = JetBrainsMonoFont,
                                    fontSize = 10.5.sp,
                                    color = if (hasGems) CyberCyan else TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = input,
                    onValueChange = { next ->
                        if (next.length <= NicknameValidator.MAX_NICKNAME_LENGTH && next.none { it == '\n' || it == '\r' }) {
                            input = next
                            feedback = null
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.None,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { keyboardController?.hide() }
                    ),
                    textStyle = TextStyle(
                        fontFamily = BarlowCondensedFont,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    ),
                    label = { Text("Novo nick único (máx. 15)", fontFamily = BarlowCondensedFont, fontWeight = FontWeight.Bold) },
                    trailingIcon = {
                        when {
                            checkingUnique -> CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = CyberCyan
                            )
                            validNewName -> Icon(
                                Icons.Filled.VerifiedUser,
                                contentDescription = "Disponível",
                                tint = EmeraldReady,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    supportingText = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sem espaços, +18 ou duplicados", fontFamily = RajdhaniFont, fontSize = 10.5.sp, color = TextSecondary)
                            Text(
                                "${input.length}/${NicknameValidator.MAX_NICKNAME_LENGTH}",
                                fontFamily = JetBrainsMonoFont,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TacticalGoldBright
                            )
                        }
                    },
                    isError = liveValidation is NicknameValidationResult.Invalid || remoteTaken,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TacticalGoldBright,
                        unfocusedBorderColor = TacticalSteelBorder,
                        focusedLabelColor = TacticalGoldBright,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = TacticalGoldBright,
                        focusedContainerColor = Color(0xCC060B15),
                        unfocusedContainerColor = Color(0xB3060B15),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        errorBorderColor = CrimsonAlert
                    ),
                    shape = TacticalChamferSm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .bringIntoViewRequester(bringIntoViewRequester)
                        .onFocusEvent { state ->
                            if (state.isFocused) {
                                coroutineScope.launch {
                                    delay(220L)
                                    bringIntoViewRequester.bringIntoView()
                                }
                            }
                        }
                        .testTag("rename_dialog_input")
                )

                val errorText = feedback?.takeIf { !it.first }?.second
                    ?: (liveValidation as? NicknameValidationResult.Invalid)?.message
                    ?: if (remoteTaken) "Esse nick já está em uso por outro jogador!" else null
                    ?: if (isSameName && input.isNotBlank()) "Digite um nick diferente do atual." else null

                if (errorText != null) {
                    Spacer(Modifier.height(4.dp))
                    NickStatusBanner(text = errorText, accent = CrimsonAlert, isError = true)
                } else if (checkingUnique) {
                    Spacer(Modifier.height(4.dp))
                    NickStatusBanner(text = "Verificando disponibilidade...", accent = CyberCyan, isError = false)
                } else if (validNewName) {
                    Spacer(Modifier.height(4.dp))
                    NickStatusBanner(text = "Nick único disponível!", accent = EmeraldReady, isError = false)
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TacticalActionButton(
                        label = "USAR CARTÃO",
                        icon = Icons.Filled.ConfirmationNumber,
                        enabled = validNewName && hasCard,
                        accentTop = Color(0xFF34D399),
                        accentBottom = Color(0xFF059669),
                        accentBorder = Color(0xFF065F46),
                        tag = "rename_use_card_btn",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val res = onRename(input, true)
                            feedback = res
                            if (res.first) onDismiss()
                        }
                    )

                    TacticalActionButton(
                        label = "500 DIAMANTES",
                        icon = Icons.Filled.Diamond,
                        enabled = validNewName && hasGems,
                        accentTop = TacticalGoldBright,
                        accentBottom = TacticalGoldMid,
                        accentBorder = TacticalGoldDeep,
                        tag = "rename_use_gems_btn",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val res = onRename(input, false)
                            feedback = res
                            if (res.first) onDismiss()
                        }
                    )
                }

                if (!hasCard && !hasGems) {
                    Spacer(Modifier.height(10.dp))
                    TacticalActionButton(
                        label = "PEGAR CARTÃO NOS EVENTOS",
                        icon = Icons.Filled.ConfirmationNumber,
                        enabled = true,
                        accentTop = Color(0xFF38E8FF),
                        accentBottom = Color(0xFF0891B2),
                        accentBorder = Color(0xFF0E7490),
                        tag = "rename_go_events_btn",
                        onClick = {
                            onDismiss()
                            onGoEvents()
                        }
                    )
                }
            }
        }
    }
}
