package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import com.example.R
import com.example.ui.theme.BarlowCondensedFont
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun resolveWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId == 0) return null
    return try {
        context.getString(resId).takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

fun safeFirebaseAuth(context: Context): FirebaseAuth? = try {
    if (FirebaseApp.getApps(context).isNotEmpty()) Firebase.auth else null
} catch (_: Throwable) {
    null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onFinished: () -> Unit
) {
    val auth = safeFirebaseAuth(context) ?: run { onFinished(); return }
    if (auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val cm = credentialManager ?: run { onFinished(); return }
    val activity = context.findActivity() ?: run { onFinished(); return }
    val clientId = resolveWebClientId(context) ?: run { onFinished(); return }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
    scope.launch {
        try {
            val cred = cm.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onFinished()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onFinished()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit
) {
    val auth = safeFirebaseAuth(context) ?: run {
        onAuthError("Login Google indisponível neste build (Firebase não configurado). Use Jogar sem Google."); return
    }
    val cm = credentialManager ?: run {
        onAuthError("Serviço de login Google indisponível neste aparelho. Use Jogar sem Google."); return
    }
    val activity = context.findActivity() ?: run {
        onAuthError("Contexto de Activity indisponível para login Google."); return
    }
    val clientId = resolveWebClientId(context) ?: run {
        onAuthError("Login Google indisponível neste build (google-services.json ausente). Use Jogar sem Google."); return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
    scope.launch {
        try {
            val cred = cm.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Tipo de credencial inesperado.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Falha no login Google.")
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                try {
                    Firebase.auth.signOut()
                } catch (_: Throwable) {
                }
                onComplete()
            }
        }
    }
}

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onContinueWithoutGoogle: () -> Unit = {}
) {
    val rm = LocalResponsiveMetrics.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var termsAccepted by remember { mutableStateOf(true) }
    var ageConfirmed by remember { mutableStateOf(true) }
    var showMoreDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "entry_fx")
    val heroScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.055f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "entry_ken_burns"
    )
    val emberPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "entry_embers"
    )

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = onAuthSuccess,
            onFinished = {}
        )
    }

    val requireAgreements: () -> Boolean = {
        if (!termsAccepted || !ageConfirmed) {
            errorMessage = "Aceite os Termos de Serviço e confirme sua idade para continuar."
            false
        } else {
            errorMessage = null
            true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianDeep)
            .clipToBounds()
    ) {
        val isPortrait = maxHeight > maxWidth
        val artAlignment = if (isPortrait) BiasAlignment(0.46f, -0.05f) else Alignment.Center

        // Full-bleed Battle Royale key art (preserved as requested!)
        Image(
            painter = painterResource(id = R.drawable.img_entry_keyart),
            contentDescription = "Cenário oficial Last Stand Battle Royale",
            contentScale = ContentScale.Crop,
            alignment = artAlignment,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = heroScale
                    scaleY = heroScale
                }
        )

        // Subtle atmospheric gradient scrim keeping the game background vivid and legible
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0x66050A14),
                            0.30f to Color(0x28050A14),
                            0.62f to Color(0x4D050A14),
                            0.85f to Color(0xB8050A14),
                            1.0f to Color(0xE0040812)
                        )
                    )
                )
        )

        // Subtle animated embers floating over the island
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0 until 20) {
                val seedX = ((i * 67 + 13) % 100) / 100f
                val seedY = ((i * 37 + 11) % 100) / 100f
                val px = ((seedX + emberPhase * 0.06f * (if (i % 2 == 0) 1f else -0.7f)) + 1f) % 1f * w
                val py = ((seedY - emberPhase * (0.4f + (i % 3) * 0.16f)) + 1f) % 1f * h
                val r = 1.5f + (i % 3) * 1.1f
                drawCircle(
                    color = if (i % 3 == 0) Color(0xBBFEE032) else Color(0x99F97316),
                    radius = r,
                    center = Offset(px, py)
                )
            }
        }

        // Main UI layer inside safeDrawing insets
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(
                    horizontal = if (rm.isCompactWidth) 14.dp else 22.dp,
                    vertical = if (rm.isCompactHeight) 8.dp else 12.dp
                )
        ) {
            // Subtle top-right status badges
            Row(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoPill("ONLINE", EmeraldReady)
                InfoPill("v1.0", CyberCyan)
            }

            // Centered Last Stand wordmark + Google / Guest / Mais buttons
            val controlsMaxW = if (isPortrait) 310.dp else 300.dp
            val logoMaxW = when {
                isPortrait -> 340.dp
                rm.isCompactHeight -> 300.dp
                else -> 390.dp
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(bottom = if (isPortrait) 28.dp else 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Soft dark radial halo keeps white/purple distressed wordmark crisp over the bright sky
                Box(
                    modifier = Modifier
                        .widthIn(max = logoMaxW)
                        .fillMaxWidth(if (isPortrait) 0.88f else 0.50f)
                        .background(
                            Brush.radialGradient(
                                colorStops = arrayOf(
                                    0.0f to Color(0x880B0418),
                                    0.58f to Color(0x400B0418),
                                    1.0f to Color.Transparent
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_last_stand_logo),
                        contentDescription = "Logotipo Last Stand Battle Royale",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1024f / 449f)
                    )
                }

                Spacer(Modifier.height(if (rm.isCompactHeight) 8.dp else 14.dp))

                // Primary button: Entrar com Google
                Button(
                    onClick = {
                        if (!requireAgreements()) return@Button
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            scope = scope,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1A73E8),
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xAA1A73E8),
                        disabledContentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .widthIn(max = controlsMaxW)
                        .fillMaxWidth(if (isPortrait) 0.86f else 0.56f)
                        .height(48.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.4.dp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "G",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = Color(0xFF1A73E8)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Entrar com Google",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.height(if (rm.isCompactHeight) 6.dp else 8.dp))

                // Divider "ou"
                Row(
                    modifier = Modifier
                        .widthIn(max = controlsMaxW)
                        .fillMaxWidth(if (isPortrait) 0.86f else 0.56f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        thickness = 1.dp,
                        color = Color(0x99E2E8F0)
                    )
                    Text(
                        text = "ou",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF1F5F9)
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        thickness = 1.dp,
                        color = Color(0x99E2E8F0)
                    )
                }

                Spacer(Modifier.height(if (rm.isCompactHeight) 6.dp else 8.dp))

                // Secondary row: Convidado | Mais
                Row(
                    modifier = Modifier
                        .widthIn(max = controlsMaxW)
                        .fillMaxWidth(if (isPortrait) 0.86f else 0.56f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xFFF1F5F9),
                        shape = RoundedCornerShape(4.dp),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable(enabled = !isLoading) {
                                if (!requireAgreements()) return@clickable
                                onContinueWithoutGoogle()
                            }
                            .testTag("continue_without_google_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Entrar como Convidado",
                                tint = Color(0xFF0F172A),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Convidado",
                                color = Color(0xFF0F172A),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        color = Color(0xFFCBD5E1),
                        shape = RoundedCornerShape(4.dp),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable(enabled = !isLoading) { showMoreDialog = true }
                            .testTag("auth_more_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MoreHoriz,
                                contentDescription = "Mais opções",
                                tint = Color(0xFF1E293B),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Mais",
                                color = Color(0xFF1E293B),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xE62A0A0A),
                        border = BorderStroke(1.dp, MoltenOrange.copy(alpha = 0.85f)),
                        modifier = Modifier.widthIn(max = 380.dp)
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = Color(0xFFFED7AA),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Bottom-left compact Terms of Service & Age confirmation checkboxes
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .widthIn(max = if (isPortrait) 340.dp else 440.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            termsAccepted = !termsAccepted
                            if (termsAccepted && ageConfirmed) errorMessage = null
                        }
                        .testTag("auth_terms_checkbox")
                ) {
                    AuthSquareCheckbox(checked = termsAccepted)
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color(0xFFE2E8F0))) {
                                append("Eu li e aceito os ")
                            }
                            withStyle(
                                SpanStyle(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                append("Termos de Serviço")
                            }
                        },
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        modifier = Modifier.clickable { showTermsDialog = true }
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            ageConfirmed = !ageConfirmed
                            if (termsAccepted && ageConfirmed) errorMessage = null
                        }
                        .testTag("auth_age_checkbox")
                ) {
                    AuthSquareCheckbox(checked = ageConfirmed)
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "Confirmo que as minhas informações de idade são verdadeiras e válidas.",
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        color = Color(0xFFE2E8F0),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Modal: "Mais" login info sheet
        if (showMoreDialog) {
            AuthInfoModal(
                title = "OPÇÕES DE ACESSO",
                onDismiss = { showMoreDialog = false }
            ) {
                AuthOptionInfoRow(
                    icon = Icons.Filled.CloudDone,
                    tint = Color(0xFF60A5FA),
                    title = "Conta Google",
                    desc = "Salva suas skins, moedas, patente e progresso do Passe de Elite na nuvem."
                )
                Spacer(Modifier.height(10.dp))
                AuthOptionInfoRow(
                    icon = Icons.Filled.SportsEsports,
                    tint = EmeraldReady,
                    title = "Modo Convidado",
                    desc = "Jogue imediatamente na Ilha Solaris contra bots sem precisar criar conta."
                )
            }
        }

        // Modal: Terms of Service summary
        if (showTermsDialog) {
            AuthInfoModal(
                title = "TERMOS DE SERVIÇO",
                onDismiss = { showTermsDialog = false }
            ) {
                Text(
                    text = "Ao acessar Last Stand Battle Royale, você concorda em respeitar outros jogadores, não utilizar modificações indevidas e manter uma conta compatível com a classificação etária do aplicativo.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        termsAccepted = true
                        showTermsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TacticalGoldBright, contentColor = TacticalGoldInk),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("ACEITAR E FECHAR", fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                }
            }
        }
    }
}

@Composable
private fun AuthSquareCheckbox(checked: Boolean) {
    Box(
        modifier = Modifier
            .size(16.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (checked) Color(0xCC1E1038) else Color(0x880B1220))
            .border(
                width = 1.4.dp,
                color = if (checked) Color(0xFFE879F9) else Color(0xCCCBD5E1),
                shape = RoundedCornerShape(3.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Color(0xFFF5D0FE),
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
private fun AuthInfoModal(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8040812))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = Color(0xF50B1426),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.4.dp, TacticalGoldMid.copy(alpha = 0.8f)),
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth(0.90f)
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
                    Text(
                        text = title,
                        fontFamily = BarlowCondensedFont,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TacticalGoldBright
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Fechar", tint = TextPrimary)
                    }
                }
                Spacer(Modifier.height(6.dp))
                content()
            }
        }
    }
}

@Composable
private fun AuthOptionInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x9913213B))
            .border(1.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(desc, color = TextSecondary, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun InfoPill(text: String, accent: Color) {
    Box(modifier = Modifier.clip(TacticalChamferSm)) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawChamferPlate(
                cutPx = 6f,
                topColor = TacticalCarbonTop,
                bottomColor = TacticalCarbonBottom,
                borderColor = accent.copy(alpha = 0.65f),
                strokePx = 1.4f
            )
        }
        Text(
            text = text,
            fontFamily = JetBrainsMonoFont,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

