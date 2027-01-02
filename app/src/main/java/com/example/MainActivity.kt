package com.example

import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GameCatalog
import com.example.data.GameModeOption
import com.example.data.GameRepository
import com.example.data.GlooSkinCatalog
import com.example.data.HudPreferencesStore
import com.example.data.LocalGuestStore
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VaultCatalog
import com.example.data.VaultCategory
import com.example.ui.AppScreen
import com.example.ui.WeaponsScreen
import com.example.ui.AuthScreen
import com.example.ui.CharactersPanel
import com.example.ui.ElitePassScreen
import com.example.ui.EventsPanel
import com.example.ui.FriendsPanel
import com.example.ui.GameEngineController
import com.example.ui.GameViewModel
import com.example.ui.GuestGameHostScreen
import com.example.ui.HudEditorScreen
import com.example.ui.LoadingEntryScreen
import com.example.ui.LobbyChromeOverlay
import com.example.ui.VaultScreen
import com.example.ui.MailPanel
import com.example.ui.MatchHudOverlay
import com.example.ui.MissionsPanel
import com.example.ui.ModeSelectPanel
import com.example.ui.NicknameSetupScreen
import com.example.ui.PlayerProfileScreen
import com.example.ui.RankedScreen
import com.example.ui.RenameNicknameDialog
import com.example.ui.SettingsPanel
import com.example.ui.ShopScreen
import com.example.ui.ThreeGameWebView
import com.example.ui.WaitingRoomOverlay
import com.example.ui.computeNumericPlayerId
import com.example.ui.rememberUtcDailyCountdown
import com.example.ui.safeFirebaseAuth
import com.example.ui.signOutUser
import com.example.ui.theme.AmberGold
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.LastBattleRoyaleTheme
import com.example.ui.theme.TextPrimary
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        hideSystemBars()

        setContent {
            LastBattleRoyaleTheme {
                com.example.ui.ProvideResponsiveMetrics {
                    AppRoot()
                }
            }
        }
        window.decorView.post { hideSystemBars() }
    }

    override fun onStart() {
        super.onStart()
        hideSystemBars()
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    @Suppress("DEPRECATION")
    private fun hideSystemBars() {
        try {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                window.attributes = window.attributes.apply {
                    layoutInDisplayCutoutMode =
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                        } else {
                            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                        }
                }
            }
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
                val flags = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
                window.decorView.systemUiVisibility = flags
                window.decorView.setOnSystemUiVisibilityChangeListener { visibility ->
                    if ((visibility and View.SYSTEM_UI_FLAG_FULLSCREEN) == 0 ||
                        (visibility and View.SYSTEM_UI_FLAG_HIDE_NAVIGATION) == 0
                    ) {
                        window.decorView.postDelayed({
                            window.decorView.systemUiVisibility = flags
                        }, 1800L)
                    }
                }
            }
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } catch (_: Throwable) {
            // Avoid failing startup on unusual OEM ROM window configurations
        }
    }
}

@Composable
private fun AppRoot() {
    val context = LocalContext.current
    val localStore = remember { LocalGuestStore(context) }
    val auth = remember(context) { safeFirebaseAuth(context) }

    var splashFinished by remember { mutableStateOf(false) }
    var currentUser by remember(auth) { mutableStateOf(auth?.currentUser) }
    var playAsGuest by remember { mutableStateOf(false) }
    val nicknameConfirmed by localStore.nicknameConfirmed.collectAsStateWithLifecycle()
    val localProfile by localStore.profile.collectAsStateWithLifecycle()

    DisposableEffect(auth) {
        if (auth == null) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                currentUser = firebaseAuth.currentUser
            }
            auth.addAuthStateListener(listener)
            onDispose { auth.removeAuthStateListener(listener) }
        }
    }

    if (!splashFinished) {
        LoadingEntryScreen(onFinished = { splashFinished = true })
        return
    }

    // Mandatory nickname creation BEFORE account creation/login (applies to Guests too)
    if (!nicknameConfirmed) {
        val claimedKeys by localStore.claimedNickKeys.collectAsStateWithLifecycle()
        val suggested = localProfile.displayName.takeIf {
            it != "Convidado" && it != "Operador"
        }.orEmpty()
        NicknameSetupScreen(
            initialValue = suggested,
            takenKeys = claimedKeys,
            onConfirm = { chosen ->
                localStore.setInitialNickname(chosen)
            }
        )
        return
    }

    val user = currentUser
    if (user != null) {
        key(user.uid) {
            GameHostScreen(currentUserId = user.uid, localStore = localStore)
        }
    } else if (playAsGuest) {
        GuestGameHostScreen(
            localStore = localStore,
            onGoogleLinked = {
                currentUser = auth?.currentUser
                playAsGuest = false
            }
        )
    } else {
        AuthScreen(
            onAuthSuccess = {
                currentUser = auth?.currentUser
                playAsGuest = false
            },
            onContinueWithoutGoogle = {
                playAsGuest = true
            }
        )
    }
}

@Composable
private fun GameHostScreen(
    currentUserId: String,
    localStore: LocalGuestStore
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    val vm: GameViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                val preferred = localStore.profile.value.displayName
                    .takeIf { localStore.nicknameConfirmed.value && it.isNotBlank() }
                GameViewModel(GameRepository(db), currentUserId, preferred)
            }
        }
    )

    val engineController = remember { GameEngineController() }
    val hudPrefs = remember { HudPreferencesStore(context) }
    val hudLayout by hudPrefs.hudLayout.collectAsStateWithLifecycle()
    val selectedGlooSkinId by hudPrefs.selectedGlooSkinId.collectAsStateWithLifecycle()
    val selectedCarSkinId by hudPrefs.selectedCarSkinId.collectAsStateWithLifecycle()
    val selectedPetId by hudPrefs.selectedPetId.collectAsStateWithLifecycle()
    val vaultLoadout by hudPrefs.vaultLoadout.collectAsStateWithLifecycle()
    val weaponSkins by hudPrefs.weaponSkins.collectAsStateWithLifecycle()
    val lobbyWeaponId by hudPrefs.lobbyWeaponId.collectAsStateWithLifecycle()
    val crosshairConfig by hudPrefs.crosshairConfig.collectAsStateWithLifecycle()
    var rankedTeamMode by remember { mutableStateOf("SOLO") }
    var isRankedMode by remember { mutableStateOf(false) }

    val screen by vm.screen.collectAsStateWithLifecycle()
    val selectedMode by vm.selectedMode.collectAsStateWithLifecycle()
    val profileUi by vm.profileState.collectAsStateWithLifecycle()
    val friendsUi by vm.friendsState.collectAsStateWithLifecycle()
    val publicPlayersUi by vm.publicPlayersState.collectAsStateWithLifecycle()
    val publicRoomsUi by vm.publicRoomsState.collectAsStateWithLifecycle()
    val activeRoom by vm.activeRoomState.collectAsStateWithLifecycle()
    val roomPlayers by vm.roomPlayersState.collectAsStateWithLifecycle()
    val countdownSec by vm.countdownRemainingSec.collectAsStateWithLifecycle()
    val hud by vm.hudState.collectAsStateWithLifecycle()
    val isTraining by vm.isTrainingSession.collectAsStateWithLifecycle()
    val toast by vm.toastMessage.collectAsStateWithLifecycle()

    var muted by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    val profileAccountKey = currentUserId.ifBlank { "google" }
    var canClaimDaily by remember(currentUserId) {
        mutableStateOf(localStore.canClaimDailyToday(currentUserId))
    }
    var profileLikes by remember(profileAccountKey) {
        mutableStateOf(localStore.getProfileLikes(profileAccountKey))
    }
    var profileLikedBySelf by remember(profileAccountKey) {
        mutableStateOf(localStore.isProfileLikedBySelf(profileAccountKey))
    }

    val profile = (profileUi as? UiState.Success)?.data ?: UserProfile(userId = currentUserId)
    val friends = (friendsUi as? UiState.Success)?.data ?: emptyList()
    val publicPlayers = (publicPlayersUi as? UiState.Success)?.data ?: emptyList()
    val openRooms = (publicRoomsUi as? UiState.Success)?.data ?: emptyList()

    LaunchedEffect(
        screen,
        profile.selectedCharacterId,
        profile.selectedWeaponId,
        profile.selectedWeaponSkinId,
        profile.masterVolume,
        profile.sensitivity,
        muted
    ) {
        if (screen != AppScreen.MATCH_3D) {
            val subMode = when (screen) {
                AppScreen.ARSENAL -> "ARSENAL"
                AppScreen.CHARACTERS -> "CHARACTERS"
                AppScreen.SHOP -> "SHOP"
                AppScreen.INVENTORY -> "INVENTORY"
                AppScreen.PROFILE -> "PROFILE"
                else -> "LOBBY"
            }
            engineController.setLobbyState(
                charId = profile.selectedCharacterId,
                weaponId = profile.selectedWeaponId,
                skinId = profile.selectedWeaponSkinId,
                subMode = subMode,
                volume = profile.masterVolume.toFloat(),
                muted = muted,
                sensitivity = profile.sensitivity.toFloat(),
                graphicsQuality = profile.graphicsQuality
            )
        }
    }

    LaunchedEffect(screen, isTraining, activeRoom?.id) {
        if (screen == AppScreen.MATCH_3D) {
            val room = activeRoom
            val resolvedTeamMode = when (selectedMode) {
                GameModeOption.DUO -> "DUO"
                GameModeOption.SQUAD -> "SQUAD"
                else -> "SOLO"
            }
            engineController.enterMatch(
                uid = currentUserId,
                training = isTraining,
                charId = profile.selectedCharacterId,
                weaponId = "melee_fists",
                skinId = profile.selectedWeaponSkinId,
                planeAngleDeg = room?.planeAngleDeg ?: 28.0,
                zoneCenterX = room?.zoneCenterX ?: 0.0,
                zoneCenterZ = room?.zoneCenterZ ?: 0.0,
                zoneRadius = room?.zoneRadius ?: 245.0,
                sensitivity = profile.sensitivity.toFloat(),
                glooSkinId = selectedGlooSkinId,
                teamMode = resolvedTeamMode,
                targetPlayers = 50,
                weaponSkinsJson = hudPrefs.weaponSkinsJson(weaponSkins),
                carSkinId = selectedCarSkinId,
                vaultLoadoutJson = VaultCatalog.buildFashionStyleJson(vaultLoadout).toString(),
                graphicsQuality = profile.graphicsQuality
            )
        }
    }

    LaunchedEffect(selectedGlooSkinId) {
        engineController.setGlooSkin(selectedGlooSkinId)
    }

    LaunchedEffect(selectedCarSkinId) {
        engineController.setCarSkin(selectedCarSkinId)
    }

    LaunchedEffect(selectedPetId) {
        engineController.setPetSkin(selectedPetId)
    }

    LaunchedEffect(vaultLoadout) {
        engineController.applyVaultLoadout(VaultCatalog.buildFashionStyleJson(vaultLoadout).toString())
    }

    LaunchedEffect(weaponSkins) {
        engineController.setWeaponSkins(hudPrefs.weaponSkinsJson(weaponSkins))
    }

    LaunchedEffect(lobbyWeaponId, screen) {
        if (screen != AppScreen.MATCH_3D) {
            engineController.setLobbyWeapon(lobbyWeaponId)
        }
    }

    LaunchedEffect(screen, roomPlayers, isTraining) {
        if (screen == AppScreen.MATCH_3D && !isTraining) {
            engineController.syncRemotePlayers(roomPlayers)
        }
    }

    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2600L)
            vm.clearToast()
        }
    }

    BackHandler(enabled = screen != AppScreen.LOBBY) {
        when (screen) {
            AppScreen.WAITING_ROOM, AppScreen.MATCH_3D -> {
                vm.leaveWaitingOrMatch()
                engineController.enterLobby()
            }
            AppScreen.HUD_EDITOR -> vm.navigate(AppScreen.SETTINGS)
            else -> vm.navigate(AppScreen.LOBBY)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ThreeGameWebView(
            controller = engineController,
            onHudUpdate = { vm.updateHudFromWeb(it) },
            onLocalTransform = { phase, x, y, z, yaw, hp, ammo, kills, fired ->
                vm.syncTransformToFirestore(phase, x, y, z, yaw, hp, ammo, kills, fired)
            },
            onRemoteHit = { targetUid, damage ->
                vm.reportHitOnRemotePlayer(targetUid, damage)
            },
            onMatchEnded = { won, kills ->
                vm.recordTrainingOrMatchEnd(won, kills)
            },
            modifier = Modifier.fillMaxSize()
        )

        if (
            screen != AppScreen.MATCH_3D &&
            screen != AppScreen.WAITING_ROOM &&
            screen != AppScreen.SHOP &&
            screen != AppScreen.INVENTORY &&
            screen != AppScreen.ELITE_PASS &&
            screen != AppScreen.RANKED &&
            screen != AppScreen.PROFILE &&
            screen != AppScreen.HUD_EDITOR &&
            screen != AppScreen.SETTINGS &&
            screen != AppScreen.MODE_SELECT
        ) {
            LobbyChromeOverlay(
                profile = profile,
                currentScreen = screen,
                selectedMode = selectedMode,
                isRankedMode = isRankedMode,
                openRoomsCount = openRooms.size,
                onlinePlayersCount = publicPlayers.size + 1,
                muted = muted,
                equippedEmotes = vaultLoadout.equippedEmotes,
                onPlayEmote = { emoteId ->
                    engineController.playUiClick()
                    engineController.playEmote(emoteId)
                },
                onEditNickname = {
                    engineController.playUiClick()
                    showRenameDialog = true
                },
                onNavigate = {
                    engineController.playUiClick()
                    vm.navigate(it)
                },
                onToggleMute = {
                    muted = !muted
                    engineController.setAudio(profile.masterVolume.toFloat(), muted)
                },
                onSignOut = {
                    signOutUser(credentialManager, scope)
                },
                onStartPlay = {
                    engineController.playUiClick()
                    vm.startPlayFlow()
                }
            )
        }

        when (screen) {
            AppScreen.SHOP -> ShopScreen(
                profile = profile,
                selectedGlooSkinId = selectedGlooSkinId,
                selectedCarSkinId = selectedCarSkinId,
                selectedPetId = selectedPetId,
                selectedBackpackId = vaultLoadout.backpackId,
                onPreviewItem = { json -> engineController.previewShopItem(json) },
                onResetRotation = { engineController.resetPreviewRotation() },
                onBuy = {
                    engineController.playUiClick()
                    when {
                        it.kind == "GLOO_SKIN" && (it.targetId == "gloo_default" || it.targetId in profile.ownedSkinIds) -> {
                            hudPrefs.setGlooSkin(it.targetId)
                            engineController.setGlooSkin(it.targetId)
                            vm.showToast("Skin de gelo equipada: ${GlooSkinCatalog.byId(it.targetId).name}")
                        }
                        it.kind == "CAR_SKIN" && (it.targetId == "car_default" || it.targetId in profile.ownedSkinIds) -> {
                            hudPrefs.setCarSkin(it.targetId)
                            engineController.setCarSkin(it.targetId)
                            vm.showToast("Skin do carro equipada: ${it.name}")
                        }
                        it.kind == "PET_SKIN" && (it.targetId == "pet_chicken_default" || it.targetId in profile.ownedSkinIds) -> {
                            hudPrefs.setPetSkin(it.targetId)
                            engineController.setPetSkin(it.targetId)
                            vm.showToast("Pet equipado: ${it.name}")
                        }
                        it.kind == "BACKPACK_SKIN" && it.targetId in profile.ownedSkinIds -> {
                            val next = vaultLoadout.copy(backpackId = it.targetId)
                            hudPrefs.saveVaultLoadout(next)
                            engineController.applyVaultLoadout(VaultCatalog.buildFashionStyleJson(next).toString())
                            vm.showToast("Mochila equipada: ${it.name}")
                        }
                        else -> {
                            val affordable = profile.coins >= it.priceCoins && profile.gems >= it.priceGems
                            vm.purchaseShopItem(it)
                            if (affordable) {
                                when (it.kind) {
                                    "GLOO_SKIN" -> {
                                        hudPrefs.setGlooSkin(it.targetId)
                                        engineController.setGlooSkin(it.targetId)
                                    }
                                    "CAR_SKIN" -> {
                                        hudPrefs.setCarSkin(it.targetId)
                                        engineController.setCarSkin(it.targetId)
                                    }
                                    "PET_SKIN" -> {
                                        hudPrefs.setPetSkin(it.targetId)
                                        engineController.setPetSkin(it.targetId)
                                    }
                                    "BACKPACK_SKIN" -> {
                                        val next = vaultLoadout.copy(backpackId = it.targetId)
                                        hudPrefs.saveVaultLoadout(next)
                                        engineController.applyVaultLoadout(VaultCatalog.buildFashionStyleJson(next).toString())
                                    }
                                }
                            }
                        }
                    }
                },
                onBack = { vm.navigate(AppScreen.LOBBY) }
            )
            AppScreen.CHARACTERS -> CharactersPanel(
                profile = profile,
                onEquip = {
                    engineController.playUiClick()
                    vm.equipCharacter(it)
                },
                onGoShop = { vm.navigate(AppScreen.SHOP) },
                onClose = { vm.navigate(AppScreen.LOBBY) }
            )
            AppScreen.ARSENAL -> WeaponsScreen(
                profile = profile,
                weaponSkins = weaponSkins,
                lobbyWeaponId = lobbyWeaponId,
                onToggleLobbyWeapon = { wId ->
                    engineController.playUiClick()
                    val next = if (lobbyWeaponId == wId) "" else wId
                    hudPrefs.setLobbyWeapon(next)
                    engineController.setLobbyWeapon(next)
                    if (next.isEmpty()) {
                        vm.showToast("Arma removida do menu!")
                    } else {
                        vm.showToast("${GameCatalog.weaponById(next).name} equipada no menu!")
                    }
                },
                onPreviewWeapon = { wId, sId -> engineController.previewShowcaseWeapon(wId, sId) },
                onEquipWeaponSkin = { wId, sId ->
                    engineController.playUiClick()
                    hudPrefs.setWeaponSkin(wId, sId)
                    engineController.setWeaponSkins(hudPrefs.weaponSkinsJson())
                    val wName = GameCatalog.weaponById(wId).name
                    vm.showToast("Skin equipada na $wName!")
                },
                onResetRotation = { engineController.resetPreviewRotation() },
                onGoShop = { vm.navigate(AppScreen.SHOP) },
                onBack = { vm.navigate(AppScreen.LOBBY) }
            )
            AppScreen.INVENTORY -> VaultScreen(
                profile = profile,
                loadout = vaultLoadout,
                selectedGlooSkinId = selectedGlooSkinId,
                onPreviewItem = { json -> engineController.previewVaultItem(json) },
                onPlayEmote = { emoteId ->
                    engineController.playUiClick()
                    engineController.playEmote(emoteId)
                },
                onResetRotation = { engineController.resetPreviewRotation() },
                onEquipItem = { item ->
                    if (!VaultCatalog.isOwned(item, profile)) {
                        vm.showToast("Item bloqueado! Desbloqueie na Loja.")
                    } else {
                        engineController.playUiClick()
                        when (item.category) {
                            VaultCategory.ROUPAS -> {
                                val target = item.targetCharId ?: "defiers_anthem"
                                vm.equipCharacter(target)
                                if (item.outfitOverrideJson != null) {
                                    engineController.applyVaultLoadout(item.outfitOverrideJson)
                                } else {
                                    engineController.applyVaultLoadout(VaultCatalog.buildFashionStyleJson(vaultLoadout).toString())
                                }
                            }
                            VaultCategory.ARMAS -> {
                                item.targetSkinId?.let { vm.equipSkin(it) }
                            }
                            VaultCategory.GELOS -> {
                                val gId = item.targetGlooId ?: "gloo_default"
                                hudPrefs.setGlooSkin(gId)
                                engineController.setGlooSkin(gId)
                            }
                            VaultCategory.CABELO -> hudPrefs.saveVaultLoadout(vaultLoadout.copy(hairId = item.id))
                            VaultCategory.CAMISAS -> hudPrefs.saveVaultLoadout(vaultLoadout.copy(shirtId = item.id))
                            VaultCategory.CALCAS -> hudPrefs.saveVaultLoadout(vaultLoadout.copy(pantsId = item.id))
                            VaultCategory.SAPATOS -> hudPrefs.saveVaultLoadout(vaultLoadout.copy(shoesId = item.id))
                            VaultCategory.MOCHILAS -> hudPrefs.saveVaultLoadout(vaultLoadout.copy(backpackId = item.id))
                            VaultCategory.CAPACETES -> hudPrefs.saveVaultLoadout(vaultLoadout.copy(helmetId = item.id))
                            VaultCategory.MASCARAS -> hudPrefs.saveVaultLoadout(vaultLoadout.copy(maskId = item.id))
                            VaultCategory.PARAQUEDAS -> hudPrefs.saveVaultLoadout(vaultLoadout.copy(parachuteId = item.id))
                            VaultCategory.EMOTES -> {
                                val targetEmoteId = item.emoteId ?: item.id
                                val (nextLoadout, msg) = vaultLoadout.toggleEquippedEmote(targetEmoteId)
                                hudPrefs.saveVaultLoadout(nextLoadout)
                                engineController.playEmote(targetEmoteId)
                                vm.showToast(msg)
                            }
                        }
                        if (item.category != VaultCategory.EMOTES) {
                            vm.showToast("Equipado: ${item.name}")
                        }
                    }
                },
                onGoShop = { vm.navigate(AppScreen.SHOP) },
                onBack = { vm.navigate(AppScreen.LOBBY) }
            )
            AppScreen.FRIENDS -> FriendsPanel(
                friends = friends,
                discoverablePlayers = publicPlayers,
                onAddFriend = { vm.addFriend(it) },
                onRemoveFriend = { vm.removeFriend(it) },
                onClose = { vm.navigate(AppScreen.LOBBY) }
            )
            AppScreen.EVENTS -> EventsPanel(
                profile = profile,
                onClaimCardEvent = { cardEvent ->
                    engineController.playUiClick()
                    vm.claimRenameCardEvent(cardEvent)
                },
                onOpenModeSelect = { vm.navigate(AppScreen.MODE_SELECT) },
                onOpenRanked = { vm.navigate(AppScreen.RANKED) },
                onOpenShop = { vm.navigate(AppScreen.SHOP) },
                onStartTraining = {
                    vm.selectMode(GameModeOption.TRAINING)
                    vm.startPlayFlow()
                },
                onClose = { vm.navigate(AppScreen.LOBBY) }
            )
            AppScreen.MISSIONS -> {
                val dailyCountdown = rememberUtcDailyCountdown()
                MissionsPanel(
                    profile = profile,
                    countdownText = dailyCountdown,
                    canClaimDaily = canClaimDaily,
                    onClaimDaily = {
                        if (canClaimDaily) {
                            vm.claimDailyReward {
                                localStore.markDailyClaimedToday(currentUserId)
                                canClaimDaily = false
                                engineController.playUiClick()
                            }
                        }
                    },
                    onStartTraining = {
                        vm.selectMode(GameModeOption.TRAINING)
                        vm.startPlayFlow()
                    },
                    onClose = { vm.navigate(AppScreen.LOBBY) }
                )
            }
            AppScreen.ELITE_PASS -> ElitePassScreen(
                profile = profile,
                onUnlockElite = {
                    engineController.playUiClick()
                    vm.unlockElitePass()
                },
                onClaimTier = { tier, isElite ->
                    engineController.playUiClick()
                    vm.claimElitePassTier(tier, isElite)
                },
                onBack = { vm.navigate(AppScreen.LOBBY) }
            )
            AppScreen.RANKED -> RankedScreen(
                profile = profile,
                selectedTeamMode = rankedTeamMode,
                onSelectTeamMode = { mode ->
                    engineController.playUiClick()
                    rankedTeamMode = mode
                    vm.selectMode(GameModeOption.fromId(mode))
                },
                friends = friends,
                globalPlayers = publicPlayers,
                onPlayRanked = {
                    engineController.playUiClick()
                    isRankedMode = true
                    vm.selectMode(GameModeOption.fromId(rankedTeamMode))
                    vm.startPlayFlow()
                },
                onBack = { vm.navigate(AppScreen.LOBBY) }
            )
            AppScreen.PROFILE -> PlayerProfileScreen(
                profile = profile,
                vaultLoadout = vaultLoadout,
                selectedGlooSkinId = selectedGlooSkinId,
                profileLikes = profileLikes,
                likedBySelf = profileLikedBySelf,
                onLikeProfile = {
                    engineController.playUiClick()
                    val (nextLikes, nextLiked) = localStore.toggleProfileLike(profileAccountKey)
                    profileLikes = nextLikes
                    profileLikedBySelf = nextLiked
                    vm.showToast(if (nextLiked) "Você curtiu este perfil!" else "Curtida removida")
                },
                onEditNickname = {
                    engineController.playUiClick()
                    showRenameDialog = true
                },
                onOpenRanked = {
                    engineController.playUiClick()
                    vm.navigate(AppScreen.RANKED)
                },
                onOpenElitePass = {
                    engineController.playUiClick()
                    vm.navigate(AppScreen.ELITE_PASS)
                },
                onOpenVault = {
                    engineController.playUiClick()
                    vm.navigate(AppScreen.INVENTORY)
                },
                onResetRotation = {
                    engineController.playUiClick()
                    engineController.resetPreviewRotation()
                },
                onShowToast = { vm.showToast(it) },
                onBack = { vm.navigate(AppScreen.LOBBY) }
            )
            AppScreen.MAIL -> MailPanel(
                onClose = { vm.navigate(AppScreen.LOBBY) }
            )
            AppScreen.SETTINGS -> SettingsPanel(
                profile = profile,
                onOpenHudEditor = {
                    engineController.playUiClick()
                    vm.navigate(AppScreen.HUD_EDITOR)
                },
                onOpenRename = {
                    engineController.playUiClick()
                    showRenameDialog = true
                },
                onSaveName = { vm.updateDisplayName(it) },
                onSaveSettings = { g, v, s, a ->
                    vm.updateSettings(g, v, s, a)
                    engineController.setGraphicsQuality(g)
                    engineController.setAudio(v, muted)
                },
                onClose = { vm.navigate(AppScreen.LOBBY) },
                crosshairConfig = crosshairConfig,
                onCrosshairChanged = { hudPrefs.saveCrosshairConfig(it) }
            )
            AppScreen.HUD_EDITOR -> HudEditorScreen(
                initialConfig = hudLayout,
                onSave = { updated ->
                    hudPrefs.saveHudLayout(updated)
                    engineController.playUiClick()
                    vm.showToast("Controles HUD salvos!")
                    vm.navigate(AppScreen.SETTINGS)
                },
                onBack = { vm.navigate(AppScreen.SETTINGS) }
            )
            AppScreen.MODE_SELECT -> ModeSelectPanel(
                selected = selectedMode,
                isRankedSelected = isRankedMode,
                onSelect = {
                    engineController.playUiClick()
                    vm.selectMode(it)
                },
                onSelectWithRanked = { mode, ranked ->
                    engineController.playUiClick()
                    isRankedMode = ranked
                    if (mode in listOf(GameModeOption.SOLO, GameModeOption.DUO, GameModeOption.SQUAD)) {
                        rankedTeamMode = mode.id
                    }
                    vm.selectMode(mode)
                    vm.showToast(
                        if (ranked) "BR Ranqueada • ${mode.id}" else "Modo selecionado: ${mode.label}"
                    )
                },
                onOpenRankedScreen = {
                    engineController.playUiClick()
                    isRankedMode = true
                    vm.navigate(AppScreen.RANKED)
                },
                onClose = { vm.navigate(AppScreen.LOBBY) }
            )
            AppScreen.WAITING_ROOM -> WaitingRoomOverlay(
                room = activeRoom,
                players = roomPlayers,
                openRooms = openRooms,
                currentUserId = currentUserId,
                countdownSec = countdownSec,
                onToggleReady = { vm.toggleReady(it) },
                onStartCountdown = { vm.startRoomCountdown() },
                onJoinRoom = { vm.joinExistingRoom(it) },
                onSwitchTraining = {
                    vm.leaveWaitingOrMatch()
                    vm.selectMode(GameModeOption.TRAINING)
                    vm.startPlayFlow()
                },
                onLeave = {
                    vm.leaveWaitingOrMatch()
                    engineController.enterLobby()
                }
            )
            AppScreen.MATCH_3D -> MatchHudOverlay(
                hud = hud,
                weaponName = GameCatalog.weaponById(profile.selectedWeaponId).name,
                isTraining = isTraining,
                muted = muted,
                onJoystick = { jx, jy -> engineController.setJoystick(jx, jy) },
                onFireChanged = { active -> engineController.setFiring(active) },
                onToggleAim = { engineController.toggleAim() },
                onToggleCrouch = { engineController.toggleCrouch() },
                onToggleProne = { engineController.toggleProne() },
                onToggleSprint = { active -> engineController.setSprintLock(active) },
                onSwitchWeapon = { wId -> engineController.switchWeapon(wId) },
                onJump = { engineController.jump() },
                onReload = { engineController.reload() },
                onThrowGrenade = { engineController.throwGrenade() },
                onDeployGloo = { engineController.deployGlooWall() },
                onUseMedkit = { engineController.useMedkit() },
                onInteract = { engineController.interact() },
                onPickupLoot = { id -> engineController.pickupLoot(id) },
                onEject = { engineController.eject() },
                onToggleMute = {
                    muted = !muted
                    engineController.setAudio(profile.masterVolume.toFloat(), muted)
                },
                onLeave = {
                    vm.leaveWaitingOrMatch()
                    engineController.enterLobby()
                },
                hudLayout = hudLayout,
                equippedEmotes = vaultLoadout.equippedEmotes,
                onPlayEmote = { emoteId ->
                    engineController.playUiClick()
                    engineController.playMatchEmote(emoteId)
                },
                playerName = profile.displayName,
                playerNumericId = computeNumericPlayerId(currentUserId, profile.callsign),
                modeLabel = if (isTraining) "Treino • Ilha Solaris" else "${selectedMode.label} • Ilha Solaris",
                crosshairConfig = crosshairConfig
            )
            AppScreen.LOBBY -> Unit
        }

        if (showRenameDialog) {
            RenameNicknameDialog(
                profile = profile,
                onRename = { newName, useCard ->
                    val res = vm.renameWithCost(newName, useCard)
                    if (res.first) {
                        engineController.playUiClick()
                    }
                    res
                },
                onCheckTaken = { candidate -> vm.checkNicknameTakenOnline(candidate) },
                onGoEvents = { vm.navigate(AppScreen.EVENTS) },
                onDismiss = { showRenameDialog = false }
            )
        }

        AnimatedVisibility(
            visible = toast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = GlassPanel,
                border = BorderStroke(1.dp, AmberGold)
            ) {
                Text(
                    text = toast.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                )
            }
        }
    }
}
