package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameCatalog
import com.example.data.GameModeOption
import com.example.data.GlooSkinCatalog
import com.example.data.HudPreferencesStore
import com.example.data.LocalGuestStore
import com.example.data.VaultCatalog
import com.example.data.VaultCategory
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassPanel
import com.example.ui.theme.HudDarkGlass
import com.example.ui.theme.HudStartYellow
import com.example.ui.theme.HudStrokeBlue
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SunsetGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * Full playable game experience for users playing without Google Sign-In.
 * Persists coins, XP, level, skins, characters, stats, and settings locally via LocalGuestStore.
 * Never calls signInAnonymously() or touches Firestore; encourages optional Google Sign-In only
 * to protect the account or join real online multiplayer rooms/friends.
 */
@Composable
fun GuestGameHostScreen(
    localStore: LocalGuestStore,
    onGoogleLinked: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    val profile by localStore.profile.collectAsStateWithLifecycle()
    val lastDailyClaim by localStore.lastDailyClaimDay.collectAsStateWithLifecycle()
    val canClaimDaily = lastDailyClaim != LocalGuestStore.todayUtcKey()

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

    var screen by remember { mutableStateOf(AppScreen.LOBBY) }
    var selectedMode by remember { mutableStateOf(GameModeOption.TRAINING) }
    var rankedTeamMode by remember { mutableStateOf("SOLO") }
    var isRankedMode by remember { mutableStateOf(false) }
    var muted by remember { mutableStateOf(false) }
    var hud by remember { mutableStateOf(HudState()) }
    var toast by remember { mutableStateOf<String?>(null) }
    var showOnlinePrompt by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var profileLikes by remember { mutableStateOf(localStore.getProfileLikes("guest")) }
    var profileLikedBySelf by remember { mutableStateOf(localStore.isProfileLikedBySelf("guest")) }

    fun triggerGoogleSignIn() {
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = onGoogleLinked,
            onAuthError = { msg -> toast = msg },
            onAuthCancelled = {}
        )
    }

    fun startLocalMatch(overrideTeamMode: String? = null) {
        val resolvedTeamMode = overrideTeamMode ?: when (selectedMode) {
            GameModeOption.DUO -> "DUO"
            GameModeOption.SQUAD -> "SQUAD"
            else -> "SOLO"
        }
        hud = HudState(magSize = 0, ammo = 0, phase = "PLANE", aliveTargets = 50)
        showOnlinePrompt = false
        screen = AppScreen.MATCH_3D
        engineController.enterMatch(
            uid = "guest_local",
            training = true,
            charId = profile.selectedCharacterId,
            weaponId = "melee_fists",
            skinId = profile.selectedWeaponSkinId,
            planeAngleDeg = 28.0,
            zoneCenterX = 0.0,
            zoneCenterZ = 0.0,
            zoneRadius = 245.0,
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

    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2600L)
            toast = null
        }
    }

    BackHandler(enabled = screen != AppScreen.LOBBY || showOnlinePrompt) {
        when {
            showOnlinePrompt -> showOnlinePrompt = false
            screen == AppScreen.MATCH_3D -> {
                screen = AppScreen.LOBBY
                engineController.enterLobby()
            }
            screen == AppScreen.HUD_EDITOR -> screen = AppScreen.SETTINGS
            else -> screen = AppScreen.LOBBY
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ThreeGameWebView(
            controller = engineController,
            onHudUpdate = { hud = it },
            onLocalTransform = { _, _, _, _, _, _, _, _, _ -> },
            onRemoteHit = { _, _ -> },
            onMatchEnded = { won, kills ->
                localStore.recordMatchResult(won, kills)
                toast = if (won) "Vitória! +220 ouro e XP salvos!" else "Partida concluída! +80 ouro ganhos!"
            },
            modifier = Modifier.fillMaxSize()
        )

        if (
            screen != AppScreen.MATCH_3D &&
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
                openRoomsCount = 0,
                onlinePlayersCount = 1,
                muted = muted,
                isGuest = true,
                equippedEmotes = vaultLoadout.equippedEmotes,
                onPlayEmote = { emoteId ->
                    engineController.playUiClick()
                    engineController.playEmote(emoteId)
                },
                onLinkGoogle = { triggerGoogleSignIn() },
                onEditNickname = {
                    engineController.playUiClick()
                    showRenameDialog = true
                },
                onNavigate = {
                    engineController.playUiClick()
                    screen = it
                },
                onToggleMute = {
                    muted = !muted
                    engineController.setAudio(profile.masterVolume.toFloat(), muted)
                },
                onSignOut = { triggerGoogleSignIn() },
                onStartPlay = {
                    engineController.playUiClick()
                    if (selectedMode.trainingOnly) {
                        startLocalMatch()
                    } else {
                        showOnlinePrompt = true
                    }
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
                            toast = "Skin de gelo equipada: ${GlooSkinCatalog.byId(it.targetId).name}"
                        }
                        it.kind == "CAR_SKIN" && (it.targetId == "car_default" || it.targetId in profile.ownedSkinIds) -> {
                            hudPrefs.setCarSkin(it.targetId)
                            engineController.setCarSkin(it.targetId)
                            toast = "Skin do carro equipada: ${it.name}"
                        }
                        it.kind == "PET_SKIN" && (it.targetId == "pet_chicken_default" || it.targetId in profile.ownedSkinIds) -> {
                            hudPrefs.setPetSkin(it.targetId)
                            engineController.setPetSkin(it.targetId)
                            toast = "Pet equipado: ${it.name}"
                        }
                        it.kind == "BACKPACK_SKIN" && it.targetId in profile.ownedSkinIds -> {
                            val next = vaultLoadout.copy(backpackId = it.targetId)
                            hudPrefs.saveVaultLoadout(next)
                            engineController.applyVaultLoadout(VaultCatalog.buildFashionStyleJson(next).toString())
                            toast = "Mochila equipada: ${it.name}"
                        }
                        else -> {
                            val (ok, msg) = localStore.purchaseShopItem(it)
                            if (ok) {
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
                            toast = msg
                        }
                    }
                },
                onBack = { screen = AppScreen.LOBBY }
            )
            AppScreen.CHARACTERS -> CharactersPanel(
                profile = profile,
                onEquip = {
                    engineController.playUiClick()
                    localStore.equipCharacter(it)
                    toast = "Operador equipado: ${GameCatalog.characterById(it).name}"
                },
                onGoShop = { screen = AppScreen.SHOP },
                onClose = { screen = AppScreen.LOBBY }
            )
            AppScreen.ARSENAL -> WeaponsScreen(
                profile = profile,
                weaponSkins = weaponSkins,
                lobbyWeaponId = lobbyWeaponId,
                onPreviewWeapon = { wId, sId -> engineController.previewShowcaseWeapon(wId, sId) },
                onEquipWeaponSkin = { wId, sId ->
                    engineController.playUiClick()
                    hudPrefs.setWeaponSkin(wId, sId)
                    engineController.setWeaponSkins(hudPrefs.weaponSkinsJson())
                    val wName = GameCatalog.weaponById(wId).name
                    toast = "Skin equipada na $wName!"
                },
                onToggleLobbyWeapon = { wId ->
                    engineController.playUiClick()
                    val next = if (lobbyWeaponId == wId) "" else wId
                    hudPrefs.setLobbyWeapon(next)
                    engineController.setLobbyWeapon(next)
                    val wName = GameCatalog.weaponById(wId).name
                    toast = if (next.isNotEmpty()) "$wName equipada no menu!" else "Arma guardada no menu"
                },
                onResetRotation = { engineController.resetPreviewRotation() },
                onGoShop = { screen = AppScreen.SHOP },
                onBack = { screen = AppScreen.LOBBY }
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
                        toast = "Item bloqueado! Desbloqueie na Loja."
                    } else {
                        engineController.playUiClick()
                        when (item.category) {
                            VaultCategory.ROUPAS -> {
                                val target = item.targetCharId ?: "defiers_anthem"
                                localStore.equipCharacter(target)
                                if (item.outfitOverrideJson != null) {
                                    engineController.applyVaultLoadout(item.outfitOverrideJson)
                                } else {
                                    engineController.applyVaultLoadout(VaultCatalog.buildFashionStyleJson(vaultLoadout).toString())
                                }
                            }
                            VaultCategory.ARMAS -> {
                                item.targetSkinId?.let { localStore.equipSkin(it) }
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
                                toast = msg
                            }
                        }
                        if (item.category != VaultCategory.EMOTES) {
                            toast = "Equipado: ${item.name}"
                        }
                    }
                },
                onGoShop = { screen = AppScreen.SHOP },
                onBack = { screen = AppScreen.LOBBY }
            )
            AppScreen.FRIENDS -> FriendsPanel(
                friends = emptyList(),
                discoverablePlayers = emptyList(),
                isGuest = true,
                onLinkGoogle = { triggerGoogleSignIn() },
                onAddFriend = {},
                onRemoveFriend = {},
                onClose = { screen = AppScreen.LOBBY }
            )
            AppScreen.EVENTS -> EventsPanel(
                profile = profile,
                onClaimCardEvent = { cardEvent ->
                    engineController.playUiClick()
                    val (_, msg) = localStore.claimRenameCardEvent(cardEvent)
                    toast = msg
                },
                onOpenModeSelect = { screen = AppScreen.MODE_SELECT },
                onOpenRanked = { screen = AppScreen.RANKED },
                onOpenShop = { screen = AppScreen.SHOP },
                onStartTraining = { startLocalMatch() },
                onClose = { screen = AppScreen.LOBBY }
            )
            AppScreen.MISSIONS -> {
                val dailyCountdown = rememberUtcDailyCountdown()
                MissionsPanel(
                    profile = profile,
                    countdownText = dailyCountdown,
                    canClaimDaily = canClaimDaily,
                    onClaimDaily = {
                        if (localStore.claimGuestDailyReward()) {
                            engineController.playUiClick()
                            toast = "Recompensa diária: +300 ouro e +250 XP!"
                        }
                    },
                    onStartTraining = { startLocalMatch() },
                    onClose = { screen = AppScreen.LOBBY }
                )
            }
            AppScreen.ELITE_PASS -> ElitePassScreen(
                profile = profile,
                onUnlockElite = {
                    engineController.playUiClick()
                    val (_, msg) = localStore.unlockElitePass()
                    toast = msg
                },
                onClaimTier = { tier, isElite ->
                    engineController.playUiClick()
                    val (_, msg) = localStore.claimElitePassTier(tier, isElite)
                    toast = msg
                },
                onBack = { screen = AppScreen.LOBBY }
            )
            AppScreen.RANKED -> RankedScreen(
                profile = profile,
                selectedTeamMode = rankedTeamMode,
                onSelectTeamMode = { mode ->
                    engineController.playUiClick()
                    rankedTeamMode = mode
                    selectedMode = GameModeOption.fromId(mode)
                },
                onPlayRanked = {
                    engineController.playUiClick()
                    isRankedMode = true
                    selectedMode = GameModeOption.fromId(rankedTeamMode)
                    startLocalMatch(rankedTeamMode)
                },
                onBack = { screen = AppScreen.LOBBY }
            )
            AppScreen.PROFILE -> PlayerProfileScreen(
                profile = profile,
                vaultLoadout = vaultLoadout,
                selectedGlooSkinId = selectedGlooSkinId,
                profileLikes = profileLikes,
                likedBySelf = profileLikedBySelf,
                onLikeProfile = {
                    engineController.playUiClick()
                    val (nextLikes, nextLiked) = localStore.toggleProfileLike("guest")
                    profileLikes = nextLikes
                    profileLikedBySelf = nextLiked
                    toast = if (nextLiked) "Você curtiu este perfil!" else "Curtida removida"
                },
                onEditNickname = {
                    engineController.playUiClick()
                    showRenameDialog = true
                },
                onOpenRanked = {
                    engineController.playUiClick()
                    screen = AppScreen.RANKED
                },
                onOpenElitePass = {
                    engineController.playUiClick()
                    screen = AppScreen.ELITE_PASS
                },
                onOpenVault = {
                    engineController.playUiClick()
                    screen = AppScreen.INVENTORY
                },
                onResetRotation = {
                    engineController.playUiClick()
                    engineController.resetPreviewRotation()
                },
                onShowToast = { toast = it },
                onBack = { screen = AppScreen.LOBBY }
            )
            AppScreen.MAIL -> MailPanel(
                isGuest = true,
                onLinkGoogle = { triggerGoogleSignIn() },
                onClose = { screen = AppScreen.LOBBY }
            )
            AppScreen.SETTINGS -> SettingsPanel(
                profile = profile,
                isGuest = true,
                onLinkGoogle = { triggerGoogleSignIn() },
                onOpenHudEditor = {
                    engineController.playUiClick()
                    screen = AppScreen.HUD_EDITOR
                },
                onOpenRename = {
                    engineController.playUiClick()
                    showRenameDialog = true
                },
                onSaveName = {
                    val res = localStore.setInitialNickname(it)
                    toast = when (res) {
                        is com.example.data.NicknameValidationResult.Valid -> "Nick salvo!"
                        is com.example.data.NicknameValidationResult.Invalid -> res.message
                    }
                },
                onSaveSettings = { g, v, s, a ->
                    localStore.updateSettings(g, v, s, a)
                    engineController.setGraphicsQuality(g)
                    engineController.setAudio(v, muted)
                    toast = "Configurações salvas!"
                },
                onClose = { screen = AppScreen.LOBBY },
                crosshairConfig = crosshairConfig,
                onCrosshairChanged = { hudPrefs.saveCrosshairConfig(it) }
            )
            AppScreen.HUD_EDITOR -> HudEditorScreen(
                initialConfig = hudLayout,
                onSave = { updated ->
                    hudPrefs.saveHudLayout(updated)
                    engineController.playUiClick()
                    toast = "Controles HUD salvos!"
                    screen = AppScreen.SETTINGS
                },
                onBack = { screen = AppScreen.SETTINGS }
            )
            AppScreen.MODE_SELECT -> ModeSelectPanel(
                selected = selectedMode,
                isRankedSelected = isRankedMode,
                onSelect = {
                    engineController.playUiClick()
                    selectedMode = it
                    screen = AppScreen.LOBBY
                    toast = "Modo selecionado: ${it.label}"
                },
                onSelectWithRanked = { mode, ranked ->
                    engineController.playUiClick()
                    isRankedMode = ranked
                    if (mode in listOf(GameModeOption.SOLO, GameModeOption.DUO, GameModeOption.SQUAD)) {
                        rankedTeamMode = mode.id
                    }
                    selectedMode = mode
                    screen = AppScreen.LOBBY
                    toast = if (ranked) "BR Ranqueada • ${mode.id}" else "Modo selecionado: ${mode.label}"
                },
                onOpenRankedScreen = {
                    engineController.playUiClick()
                    isRankedMode = true
                    screen = AppScreen.RANKED
                },
                onClose = { screen = AppScreen.LOBBY }
            )
            AppScreen.MATCH_3D -> MatchHudOverlay(
                hud = hud,
                weaponName = GameCatalog.weaponById(profile.selectedWeaponId).name,
                isTraining = true,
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
                    screen = AppScreen.LOBBY
                    engineController.enterLobby()
                },
                hudLayout = hudLayout,
                equippedEmotes = vaultLoadout.equippedEmotes,
                onPlayEmote = { emoteId ->
                    engineController.playUiClick()
                    engineController.playMatchEmote(emoteId)
                },
                playerName = profile.displayName,
                playerNumericId = computeNumericPlayerId("guest_local", profile.callsign),
                modeLabel = "${selectedMode.label} • Ilha Solaris",
                crosshairConfig = crosshairConfig
            )
            AppScreen.WAITING_ROOM, AppScreen.LOBBY -> Unit
        }

        // Gentle optional dialog when guest selects an online multiplayer mode
        if (showOnlinePrompt) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = HudDarkGlass,
                    border = BorderStroke(1.5.dp, HudStrokeBlue),
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth(0.90f)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "MODO ONLINE",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SunsetGold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Para jogar ${selectedMode.label} contra outros jogadores reais e salvar sua conta na nuvem, entre com Google. Ou entre direto na Ilha Solaris solo!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    showOnlinePrompt = false
                                    triggerGoogleSignIn()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = HudStartYellow, contentColor = ObsidianDeep),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("ENTRAR GOOGLE", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black))
                            }
                            Button(
                                onClick = { startLocalMatch() },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = TextPrimary),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("JOGAR COM BOTS", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = { showOnlinePrompt = false },
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("CANCELAR", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        if (showRenameDialog) {
            RenameNicknameDialog(
                profile = profile,
                onRename = { newName, useCard ->
                    val res = localStore.renameNickname(newName, useCard)
                    if (res.first) {
                        engineController.playUiClick()
                        toast = res.second
                    }
                    res
                },
                onCheckTaken = { candidate -> localStore.isNicknameTakenLocally(candidate, excludeCurrent = true) },
                onGoEvents = { screen = AppScreen.EVENTS },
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
                border = BorderStroke(1.dp, SunsetGold)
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
