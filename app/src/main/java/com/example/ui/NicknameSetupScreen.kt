package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.NicknameValidationResult
import com.example.data.NicknameValidator
import com.example.data.UserProfile
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.HudDarkGlass
import com.example.ui.theme.HudStartYellow
import com.example.ui.theme.HudStrokeBlue
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Mandatory first-time nickname creation screen shown AFTER the splash screen
 * and BEFORE account creation/login (applies to both Google accounts and Guests).
 */
@Composable
fun NicknameSetupScreen(
    initialValue: String = "",
    onConfirm: (String) -> NicknameValidationResult
) {
    val rm = LocalResponsiveMetrics.current
    var input by remember { mutableStateOf(initialValue.take(NicknameValidator.MAX_NICKNAME_LENGTH)) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val liveValidation = remember(input) {
        if (input.isBlank()) null else NicknameValidator.validate(input)
    }
    val canSubmit = liveValidation is NicknameValidationResult.Valid

    BoxWithConstraints(modifier = Modifier.fillMaxSize().clipToBounds()) {
        val artAlignment = if (maxHeight > maxWidth) BiasAlignment(0.46f, -0.05f) else Alignment.CenterEnd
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
                    Brush.verticalGradient(
                        0f to Color(0xAA040814),
                        0.45f to Color(0xBB060D1E),
                        1f to Color(0xEC030712)
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = if (rm.isCompactWidth) 14.dp else 24.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = HudDarkGlass,
                border = BorderStroke(1.5.dp, SunsetGold.copy(alpha = 0.72f)),
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = if (rm.isCompactHeight) 14.dp else 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SunsetGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, SunsetGold.copy(alpha = 0.65f)),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Badge,
                                    contentDescription = "Criar nick",
                                    tint = SunsetGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "CRIE SEU NICK",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    letterSpacing = 1.sp
                                ),
                                color = SunsetGold
                            )
                            Text(
                                text = "Obrigatório para contas e convidados",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyan
                            )
                        }
                    }

                    Spacer(Modifier.height(if (rm.isCompactHeight) 8.dp else 12.dp))

                    Text(
                        text = "Escolha como você será conhecido na Ilha Solaris. Depois, trocar o nick custará 500 diamantes ou 1 Cartão Troca Nick (obtido nos Eventos).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(if (rm.isCompactHeight) 10.dp else 14.dp))

                    OutlinedTextField(
                        value = input,
                        onValueChange = { next ->
                            if (next.length <= NicknameValidator.MAX_NICKNAME_LENGTH && next.none { it == '\n' || it == '\r' }) {
                                input = next
                                errorMsg = null
                            }
                        },
                        singleLine = true,
                        label = { Text("Seu nick (máx. 15)") },
                        placeholder = { Text("Ex: GhostBR_07") },
                        supportingText = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Sem espaços, +18 ou palavras ofensivas",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "${input.length}/${NicknameValidator.MAX_NICKNAME_LENGTH}",
                                    color = if (input.length == NicknameValidator.MAX_NICKNAME_LENGTH) SunsetGold else CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        },
                        isError = errorMsg != null || liveValidation is NicknameValidationResult.Invalid,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SunsetGold,
                            unfocusedBorderColor = HudStrokeBlue,
                            focusedLabelColor = SunsetGold,
                            unfocusedLabelColor = TextSecondary,
                            cursorColor = SunsetGold,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            errorBorderColor = CrimsonAlert,
                            errorLabelColor = CrimsonAlert
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nickname_setup_input")
                    )

                    val activeError = errorMsg ?: (liveValidation as? NicknameValidationResult.Invalid)?.message
                    if (activeError != null) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CrimsonAlert.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = "Erro",
                                    tint = CrimsonAlert,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = activeError,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                    color = Color(0xFFFFD6D6)
                                )
                            }
                        }
                    } else if (canSubmit) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Nick válido",
                                tint = EmeraldReady,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Nick disponível e aprovado!",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldReady
                            )
                        }
                    }

                    Spacer(Modifier.height(if (rm.isCompactHeight) 10.dp else 14.dp))

                    Button(
                        onClick = {
                            when (val res = onConfirm(input)) {
                                is NicknameValidationResult.Valid -> errorMsg = null
                                is NicknameValidationResult.Invalid -> errorMsg = res.message
                            }
                        },
                        enabled = input.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HudStartYellow,
                            contentColor = ObsidianDeep,
                            disabledContainerColor = Color(0xFF334155),
                            disabledContentColor = Color(0xFF94A3B8)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("nickname_setup_confirm_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "CONFIRMAR NICK E CONTINUAR",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable dialog for changing nickname AFTER initial setup.
 * Costs either 1 Cartão Troca Nick (earned in Events) or 500 Diamantes.
 */
@Composable
fun RenameNicknameDialog(
    profile: UserProfile,
    onRename: (newName: String, useCard: Boolean) -> Pair<Boolean, String>,
    onGoEvents: () -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember(profile.displayName) {
        mutableStateOf(profile.displayName.take(NicknameValidator.MAX_NICKNAME_LENGTH))
    }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val availableCards = remember(profile.ownedSkinIds) {
        NicknameValidator.availableCardCount(profile)
    }
    val hasGems = profile.gems >= NicknameValidator.NICKNAME_CHANGE_COST_GEMS
    val hasCard = availableCards > 0
    val liveValidation = remember(input) {
        if (input.isBlank()) null else NicknameValidator.validate(input)
    }
    val isSameName = input.trim() == profile.displayName.trim()
    val validNewName = liveValidation is NicknameValidationResult.Valid && !isSameName

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA6030712))
            .clickable(onClick = onDismiss)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = HudDarkGlass,
            border = BorderStroke(1.4.dp, SunsetGold.copy(alpha = 0.78f)),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .clickable(enabled = false) {}
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TROCAR NICK",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            ),
                            color = SunsetGold
                        )
                        Text(
                            text = "Atual: ${profile.displayName}",
                            style = MaterialTheme.typography.labelSmall,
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
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (hasCard) EmeraldReady.copy(alpha = 0.14f) else Color(0xFF1E293B),
                        border = BorderStroke(1.dp, if (hasCard) EmeraldReady else BorderSubtle),
                        modifier = Modifier.weight(1f)
                    ) {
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
                                Text("CARTÕES", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text(
                                    "$availableCards disponíveis",
                                    fontSize = 11.5.sp,
                                    color = if (hasCard) EmeraldReady else TextPrimary,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (hasGems) CyberCyan.copy(alpha = 0.14f) else Color(0xFF1E293B),
                        border = BorderStroke(1.dp, if (hasGems) CyberCyan else BorderSubtle),
                        modifier = Modifier.weight(1f)
                    ) {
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
                                Text("DIAMANTES", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text(
                                    "${profile.gems} / 500",
                                    fontSize = 11.5.sp,
                                    color = if (hasGems) CyberCyan else TextPrimary,
                                    fontWeight = FontWeight.Black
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
                    label = { Text("Novo nick (máx. 15)") },
                    supportingText = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sem espaços, +18 ou ofensas", fontSize = 10.5.sp, color = TextSecondary)
                            Text(
                                "${input.length}/${NicknameValidator.MAX_NICKNAME_LENGTH}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = SunsetGold
                            )
                        }
                    },
                    isError = liveValidation is NicknameValidationResult.Invalid,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SunsetGold,
                        unfocusedBorderColor = HudStrokeBlue,
                        focusedLabelColor = SunsetGold,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = SunsetGold,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        errorBorderColor = CrimsonAlert
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rename_dialog_input")
                )

                val errorText = feedback?.takeIf { !it.first }?.second
                    ?: (liveValidation as? NicknameValidationResult.Invalid)?.message
                    ?: if (isSameName && input.isNotBlank()) "Digite um nick diferente do atual." else null

                if (errorText != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFB4B4)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val res = onRename(input, true)
                            feedback = res
                            if (res.first) onDismiss()
                        },
                        enabled = validNewName && hasCard,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldReady,
                            contentColor = ObsidianDeep,
                            disabledContainerColor = Color(0xFF263345),
                            disabledContentColor = Color(0xFF8395A7)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("rename_use_card_btn")
                    ) {
                        Icon(Icons.Filled.ConfirmationNumber, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            "USAR CARTÃO",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = {
                            val res = onRename(input, false)
                            feedback = res
                            if (res.first) onDismiss()
                        },
                        enabled = validNewName && hasGems,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HudStartYellow,
                            contentColor = ObsidianDeep,
                            disabledContainerColor = Color(0xFF263345),
                            disabledContentColor = Color(0xFF8395A7)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("rename_use_gems_btn")
                    ) {
                        Icon(Icons.Filled.Diamond, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            "500 DIAMANTES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1
                        )
                    }
                }

                if (!hasCard && !hasGems) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onGoEvents()
                        },
                        border = BorderStroke(1.dp, SunsetGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rename_go_events_btn")
                    ) {
                        Text(
                            "PEGAR CARTÃO GRÁTIS NOS EVENTOS",
                            color = SunsetGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}
