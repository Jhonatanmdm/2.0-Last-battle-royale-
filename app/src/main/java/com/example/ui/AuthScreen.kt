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
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import com.example.ui.theme.BarlowCondensedFont
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.JetBrainsMonoFont
import com.example.ui.theme.MoltenOrange
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.RajdhaniFont
import com.example.ui.theme.SunsetGold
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
    val shimmerX by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "entry_cta_shimmer"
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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianDeep)
            .clipToBounds()
    ) {
        val isPortrait = maxHeight > maxWidth
        val artAlignment = if (isPortrait) BiasAlignment(0.46f, -0.05f) else Alignment.CenterEnd

        // Full-bleed Battle Royale key art with gentle breathing motion (unobstructed!)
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

        // Subtle left-edge Navy vignette blends the sky cleanly on wide displays
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0x99040A18),
                            0.32f to Color(0x33040A18),
                            0.55f to Color.Transparent,
                            1.0f to Color(0x44040A18)
                        )
                    )
                )
        )

        // Clean top & bottom cinematic gradient scrim leaving the heroes vivid across the center
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0x7A050A14),
                            0.24f to Color.Transparent,
                            0.55f to Color(0x22050A14),
                            0.80f to Color(0xBF050A14),
                            1.0f to Color(0xEC040812)
                        )
                    )
                )
        )

        // Subtle animated embers floating over the sunset island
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = if (rm.isCompactWidth) 14.dp else 24.dp, vertical = if (rm.isCompactHeight) 10.dp else 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Season badge (left) & Online server status pill (right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.clip(TacticalChamferSm)) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawChamferPlate(
                            cutPx = 7f,
                            topColor = TacticalCarbonTop,
                            bottomColor = TacticalCarbonBottom,
                            borderColor = TacticalGoldMid.copy(alpha = 0.78f),
                            strokePx = 1.6f,
                            cornerAccent = TacticalGoldBright
                        )
                    }
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_lbr_logo),
                            contentDescription = "Emblema Last Stand Battle Royale",
                            modifier = Modifier
                                .size(24.dp)
                                .clip(TacticalChamferSm)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "ILHA SOLARIS  •  TEMPORADA 1",
                            fontFamily = BarlowCondensedFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                            color = TacticalGoldBright
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    InfoPill("SERVIDOR ONLINE", EmeraldReady)
                    InfoPill("v1.0", CyberCyan)
                }
            }

            // Left-anchored (landscape) or bottom-center (portrait) official emblem + sleek CTA strip
            Column(
                modifier = Modifier
                    .fillMaxWidth(if (isPortrait) 1f else 0.49f)
                    .align(if (isPortrait) Alignment.CenterHorizontally else Alignment.Start),
                horizontalAlignment = if (isPortrait) Alignment.CenterHorizontally else Alignment.Start
            ) {
                if (!isPortrait) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(2.dp, SunsetGold.copy(alpha = 0.92f)),
                            shadowElevation = 10.dp,
                            color = Color(0xFF052A77)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_lbr_logo),
                                contentDescription = "Logotipo oficial Last Stand Battle Royale",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(if (rm.isCompactHeight) 110.dp else 136.dp)
                            )
                        }
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "BATTLE\nROYALE",
                                maxLines = 2,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = (22f * rm.fontScale).coerceIn(16f, 26f).sp,
                                    lineHeight = (22f * rm.fontScale).coerceIn(16f, 26f).sp,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    letterSpacing = 1.2.sp,
                                    brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFFE590), SunsetGold))
                                )
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Salte na Ilha Solaris, equipe suas armas e sobreviva até o final.",
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = rm.sp(11f),
                                    lineHeight = rm.sp(14f),
                                    letterSpacing = 0.25.sp
                                ),
                                color = Color(0xFFE2E8F0)
                            )
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (rm.isCompactWidth) 10.dp else 14.dp),
                        modifier = Modifier.widthIn(max = 640.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, SunsetGold.copy(alpha = 0.9f)),
                            shadowElevation = 6.dp,
                            color = Color(0xFF052A77)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_lbr_logo),
                                contentDescription = "Logotipo oficial Last Stand Battle Royale",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(rm.entryLogoSize)
                            )
                        }
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "LAST STAND BATTLE ROYALE",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = (26f * rm.fontScale).coerceIn(17f, 30f).sp,
                                    lineHeight = (29f * rm.fontScale).coerceIn(19f, 34f).sp,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    letterSpacing = if (rm.isCompactWidth) 0.7.sp else 1.4.sp,
                                    brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFFFE590), SunsetGold))
                                )
                            )
                            Text(
                                text = "Salte na Ilha Solaris, equipe suas armas e sobreviva até o final.",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = rm.sp(11f),
                                    lineHeight = rm.sp(13.5f),
                                    letterSpacing = 0.35.sp
                                ),
                                color = TextSecondary
                            )
                        }
                    }
                }
                Spacer(Modifier.height(if (rm.isCompactHeight) 10.dp else 14.dp))

                Row(
                    modifier = if (isPortrait) Modifier.widthIn(max = 510.dp).fillMaxWidth(0.92f) else Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (rm.isCompactWidth) 8.dp else 12.dp, if (isPortrait) Alignment.CenterHorizontally else Alignment.Start),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Primary forged gold slanted Google Sign-In button
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .height(50.dp)
                            .clickable(enabled = !isLoading) {
                                errorMessage = null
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
                            }
                            .testTag("google_sign_in_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val slant = h * 0.28f
                            val topH = h - 3f
                            val basePath = Path().apply {
                                moveTo(slant + 2f, 3f)
                                lineTo(w, 3f)
                                lineTo(w - slant * 0.6f, h)
                                lineTo(2f, h)
                                close()
                            }
                            drawPath(basePath, color = Color(0xE6080C14))
                            val path = Path().apply {
                                moveTo(slant, 0f)
                                lineTo(w - 2f, 0f)
                                lineTo(w - 2f - slant * 0.6f, topH)
                                lineTo(0f, topH)
                                close()
                            }
                            drawPath(
                                path = path,
                                brush = Brush.verticalGradient(listOf(TacticalGoldBright, TacticalGoldMid))
                            )
                            clipPath(path) {
                                for (i in 0 until 2) {
                                    val xOff = 10f + i * 11f
                                    drawPath(
                                        Path().apply {
                                            moveTo(xOff + slant * 0.5f, 0f)
                                            lineTo(xOff + slant * 0.5f + 5f, 0f)
                                            lineTo(xOff + 5f, topH)
                                            lineTo(xOff, topH)
                                            close()
                                        },
                                        color = Color(0xD8101318)
                                    )
                                }
                                val sx = w * shimmerX
                                drawPath(
                                    Path().apply {
                                        moveTo(sx + 14f, 0f)
                                        lineTo(sx + 30f, 0f)
                                        lineTo(sx + 8f, topH)
                                        lineTo(sx - 8f, topH)
                                        close()
                                    },
                                    color = Color(0x46FFFDF0)
                                )
                            }
                            drawLine(Color(0xF0FFFBEB), Offset(slant + 2f, 1.8f), Offset(w - 4f, 1.8f), strokeWidth = 2f)
                            drawLine(TacticalGoldDeep, Offset(1f, topH - 1.8f), Offset(w - 3f - slant * 0.6f, topH - 1.8f), strokeWidth = 3f)
                            drawPath(path, color = Color(0xFF704200), style = Stroke(width = 1.6f))
                        }
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = TacticalGoldInk,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 16.dp, bottom = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Login,
                                    contentDescription = null,
                                    tint = TacticalGoldInk,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = "ENTRAR COM GOOGLE",
                                    fontFamily = BarlowCondensedFont,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontStyle = FontStyle.Italic,
                                    letterSpacing = 0.8.sp,
                                    color = TacticalGoldInk
                                )
                            }
                        }
                    }

                    // Secondary chamfered dark-carbon Guest button
                    Box(
                        modifier = Modifier
                            .weight(1.0f)
                            .height(50.dp)
                            .clip(TacticalChamferSm)
                            .clickable(enabled = !isLoading, onClick = onContinueWithoutGoogle)
                            .testTag("continue_without_google_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawChamferPlate(
                                cutPx = 10f,
                                topColor = TacticalCarbonTop,
                                bottomColor = TacticalCarbonBottom,
                                borderColor = TacticalSteelBorder,
                                strokePx = 1.8f,
                                cornerAccent = CyberCyan
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "JOGAR SEM GOOGLE",
                                fontFamily = BarlowCondensedFont,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontStyle = FontStyle.Italic,
                                letterSpacing = 0.6.sp,
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xCC2A0A0A),
                        border = BorderStroke(1.dp, MoltenOrange.copy(alpha = 0.8f))
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = MoltenOrange,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Entre com Google para salvar skins e jogar online • ou jogue agora contra bots.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color(0xB3CBD5E1)
                    )
                }
            }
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

