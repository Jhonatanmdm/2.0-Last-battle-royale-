package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.random.Random

/**
 * Local on-device profile storage for players playing without Google Sign-In.
 * Keeps progression, unlocked skins/characters, stats, and settings intact across restarts
 * without calling Firebase Auth or Firestore.
 */
class LocalGuestStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _profile = MutableStateFlow(loadProfile())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    private val _lastDailyClaimDay = MutableStateFlow(prefs.getString(KEY_DAILY_CLAIM_DAY, "") ?: "")
    val lastDailyClaimDay: StateFlow<String> = _lastDailyClaimDay.asStateFlow()

    private val _nicknameConfirmed = MutableStateFlow(prefs.getBoolean(KEY_NICK_CONFIRMED, false))
    val nicknameConfirmed: StateFlow<Boolean> = _nicknameConfirmed.asStateFlow()

    private val _claimedNickKeys = MutableStateFlow(
        prefs.getStringSet(KEY_CLAIMED_NICK_KEYS, emptySet())?.toSet() ?: emptySet()
    )
    val claimedNickKeys: StateFlow<Set<String>> = _claimedNickKeys.asStateFlow()

    fun isNicknameTakenLocally(raw: String, excludeCurrent: Boolean = false): Boolean {
        val key = NicknameValidator.toUniqueKey(raw)
        if (key.isEmpty()) return false
        val currentKey = NicknameValidator.toUniqueKey(_profile.value.displayName)
        if (excludeCurrent && key == currentKey) return false
        return key in _claimedNickKeys.value
    }

    private fun updateClaimedKeys(addKey: String, removeKey: String? = null) {
        val next = _claimedNickKeys.value.toMutableSet()
        if (!removeKey.isNullOrEmpty() && removeKey != addKey) {
            next.remove(removeKey)
        }
        if (addKey.isNotEmpty()) {
            next.add(addKey)
        }
        prefs.edit().putStringSet(KEY_CLAIMED_NICK_KEYS, next).apply()
        _claimedNickKeys.value = next
    }

    private fun loadProfile(): UserProfile {
        val defaultCallsign = prefs.getString(KEY_CALLSIGN, null) ?: run {
            val code = "CV${Random.nextInt(100, 999)}"
            prefs.edit().putString(KEY_CALLSIGN, code).apply()
            code
        }
        val validChars = listOf("defiers_anthem", "bonebruiser", "chisel_dream", "chisel_dream_beta", "futuristic_soldier", "splatterella")
        val savedChar = prefs.getString(KEY_SEL_CHAR, "defiers_anthem") ?: "defiers_anthem"
        val normalizedChar = when {
            savedChar in validChars -> savedChar
            savedChar == "chimpanski" -> "chisel_dream"
            else -> "defiers_anthem"
        }
        val skins = prefs.getStringSet(KEY_OWNED_SKINS, null)?.toList()?.ifEmpty { listOf("skin_default") }
            ?: listOf("skin_default")

        return UserProfile(
            userId = "guest_local",
            displayName = prefs.getString(KEY_NAME, "Convidado") ?: "Convidado",
            callsign = defaultCallsign,
            level = prefs.getLong(KEY_LEVEL, 1L),
            xp = prefs.getLong(KEY_XP, 120L),
            coins = prefs.getLong(KEY_COINS, 2500L),
            gems = prefs.getLong(KEY_GEMS, 150L),
            wins = prefs.getLong(KEY_WINS, 0L),
            matchesPlayed = prefs.getLong(KEY_MATCHES, 0L),
            eliminations = prefs.getLong(KEY_ELIMS, 0L),
            selectedCharacterId = normalizedChar,
            selectedWeaponId = prefs.getString(KEY_SEL_WEAPON, "ar_valkyrie") ?: "ar_valkyrie",
            selectedWeaponSkinId = prefs.getString(KEY_SEL_SKIN, "skin_default") ?: "skin_default",
            ownedCharacterIds = validChars,
            ownedSkinIds = skins,
            graphicsQuality = prefs.getString(KEY_GRAPHICS, "HIGH") ?: "HIGH",
            masterVolume = prefs.getFloat(KEY_VOLUME, 0.85f).toDouble(),
            sensitivity = prefs.getFloat(KEY_SENS, 1.0f).toDouble(),
            autoAimEnabled = prefs.getBoolean(KEY_AUTO_AIM, true)
        )
    }

    private fun save(next: UserProfile) {
        prefs.edit()
            .putString(KEY_NAME, next.displayName)
            .putString(KEY_CALLSIGN, next.callsign)
            .putLong(KEY_LEVEL, next.level)
            .putLong(KEY_XP, next.xp)
            .putLong(KEY_COINS, next.coins)
            .putLong(KEY_GEMS, next.gems)
            .putLong(KEY_WINS, next.wins)
            .putLong(KEY_MATCHES, next.matchesPlayed)
            .putLong(KEY_ELIMS, next.eliminations)
            .putString(KEY_SEL_CHAR, next.selectedCharacterId)
            .putString(KEY_SEL_WEAPON, next.selectedWeaponId)
            .putString(KEY_SEL_SKIN, next.selectedWeaponSkinId)
            .putStringSet(KEY_OWNED_CHARS, next.ownedCharacterIds.toSet())
            .putStringSet(KEY_OWNED_SKINS, next.ownedSkinIds.toSet())
            .putString(KEY_GRAPHICS, next.graphicsQuality)
            .putFloat(KEY_VOLUME, next.masterVolume.toFloat())
            .putFloat(KEY_SENS, next.sensitivity.toFloat())
            .putBoolean(KEY_AUTO_AIM, next.autoAimEnabled)
            .apply()
        _profile.value = next
    }

    fun updateDisplayName(name: String) {
        save(_profile.value.copy(displayName = name.trim().take(NicknameValidator.MAX_NICKNAME_LENGTH)))
    }

    fun setInitialNickname(raw: String): NicknameValidationResult {
        val result = NicknameValidator.validate(raw)
        if (result is NicknameValidationResult.Valid) {
            val newKey = NicknameValidator.toUniqueKey(result.clean)
            if (isNicknameTakenLocally(result.clean, excludeCurrent = true)) {
                return NicknameValidationResult.Invalid("Esse nick já está em uso. Escolha outro!")
            }
            val cur = _profile.value
            val oldKey = NicknameValidator.toUniqueKey(cur.displayName)
            val nextOwned = (cur.ownedSkinIds + NicknameValidator.MARKER_NICK_CONFIRMED).distinct()
            save(cur.copy(displayName = result.clean, ownedSkinIds = nextOwned))
            updateClaimedKeys(addKey = newKey, removeKey = if (_nicknameConfirmed.value) oldKey else null)
            prefs.edit().putBoolean(KEY_NICK_CONFIRMED, true).apply()
            _nicknameConfirmed.value = true
        }
        return result
    }

    fun renameNickname(raw: String, useCard: Boolean): Pair<Boolean, String> {
        val validation = NicknameValidator.validate(raw)
        if (validation is NicknameValidationResult.Invalid) {
            return false to validation.message
        }
        val clean = (validation as NicknameValidationResult.Valid).clean
        val cur = _profile.value
        val oldKey = NicknameValidator.toUniqueKey(cur.displayName)
        val newKey = NicknameValidator.toUniqueKey(clean)
        if (clean.equals(cur.displayName, ignoreCase = false) || newKey == oldKey) {
            return false to "Digite um nick diferente do atual."
        }
        if (isNicknameTakenLocally(clean, excludeCurrent = true)) {
            return false to "Esse nick já está em uso por outro jogador!"
        }
        return if (useCard) {
            val cardEvent = NicknameValidator.nextConsumableCardEvent(cur)
                ?: return false to "Você não possui Cartão Troca Nick. Resgate nos Eventos!"
            val nextOwned = (cur.ownedSkinIds + cardEvent.usedMarker + NicknameValidator.MARKER_NICK_CONFIRMED).distinct()
            save(cur.copy(displayName = clean, ownedSkinIds = nextOwned))
            updateClaimedKeys(addKey = newKey, removeKey = oldKey)
            prefs.edit().putBoolean(KEY_NICK_CONFIRMED, true).apply()
            _nicknameConfirmed.value = true
            true to "Nick alterado para $clean usando 1 Cartão Troca Nick!"
        } else {
            if (cur.gems < NicknameValidator.NICKNAME_CHANGE_COST_GEMS) {
                return false to "Você precisa de ${NicknameValidator.NICKNAME_CHANGE_COST_GEMS} diamantes ou 1 Cartão Troca Nick (nos Eventos)."
            }
            val nextOwned = (cur.ownedSkinIds + NicknameValidator.MARKER_NICK_CONFIRMED).distinct()
            save(
                cur.copy(
                    displayName = clean,
                    gems = (cur.gems - NicknameValidator.NICKNAME_CHANGE_COST_GEMS).coerceAtLeast(0L),
                    ownedSkinIds = nextOwned
                )
            )
            updateClaimedKeys(addKey = newKey, removeKey = oldKey)
            prefs.edit().putBoolean(KEY_NICK_CONFIRMED, true).apply()
            _nicknameConfirmed.value = true
            true to "Nick alterado para $clean (-${NicknameValidator.NICKNAME_CHANGE_COST_GEMS} diamantes)!"
        }
    }

    fun claimRenameCardEvent(event: NicknameValidator.EventCardDef): Pair<Boolean, String> {
        val cur = _profile.value
        if (event.id in cur.ownedSkinIds) {
            return false to "Cartão já resgatado neste evento!"
        }
        if (cur.eliminations < event.goalKills) {
            return false to "Alcance ${event.goalKills} eliminações para resgatar este cartão."
        }
        val nextOwned = (cur.ownedSkinIds + event.id).distinct()
        save(cur.copy(ownedSkinIds = nextOwned))
        return true to "Você ganhou +1 Cartão Troca Nick!"
    }

    fun equipCharacter(charId: String) {
        val validChars = listOf("defiers_anthem", "bonebruiser", "chisel_dream", "chisel_dream_beta", "futuristic_soldier", "splatterella")
        val valid = when {
            charId in validChars -> charId
            charId == "chimpanski" -> "chisel_dream"
            else -> "defiers_anthem"
        }
        save(_profile.value.copy(selectedCharacterId = valid, ownedCharacterIds = validChars))
    }

    fun equipWeapon(weaponId: String) {
        save(_profile.value.copy(selectedWeaponId = weaponId))
    }

    fun equipSkin(skinId: String) {
        val cur = _profile.value
        if (skinId in cur.ownedSkinIds) {
            save(cur.copy(selectedWeaponSkinId = skinId))
        }
    }

    fun purchaseShopItem(item: ShopItemDef): Pair<Boolean, String> {
        val cur = _profile.value
        if (item.missingModelFile != null) {
            return false to "Modelo 3D ausente: ${item.missingModelFile}"
        }
        if (item.kind == "CHARACTER" && item.targetId in cur.ownedCharacterIds) {
            equipCharacter(item.targetId)
            return true to "${item.name} equipado!"
        }
        if (item.kind != "CHARACTER" && item.targetId in cur.ownedSkinIds) {
            if (item.kind == "SKIN") equipSkin(item.targetId)
            return true to "${item.name} já está no inventário!"
        }
        if (item.priceGems > 0 && cur.gems < item.priceGems) {
            return false to "Diamantes insuficientes (${item.priceGems} necessários)"
        }
        if (item.priceCoins > 0 && cur.coins < item.priceCoins) {
            return false to "Ouro insuficiente (${item.priceCoins} necessário)"
        }
        val coinsLeft = (cur.coins - item.priceCoins).coerceAtLeast(0L)
        val gemsLeft = (cur.gems - item.priceGems).coerceAtLeast(0L)
        val updated = if (item.kind == "CHARACTER") {
            cur.copy(
                coins = coinsLeft,
                gems = gemsLeft,
                ownedCharacterIds = (cur.ownedCharacterIds + item.targetId).distinct(),
                selectedCharacterId = item.targetId
            )
        } else {
            cur.copy(
                coins = coinsLeft,
                gems = gemsLeft,
                ownedSkinIds = (cur.ownedSkinIds + item.targetId).distinct(),
                selectedWeaponSkinId = if (item.kind == "SKIN") item.targetId else cur.selectedWeaponSkinId
            )
        }
        save(updated)
        return true to "${item.name} adquirido e adicionado ao inventário!"
    }

    fun updateSettings(graphics: String, volume: Float, sensitivity: Float, autoAim: Boolean) {
        save(
            _profile.value.copy(
                graphicsQuality = graphics,
                masterVolume = volume.toDouble().coerceIn(0.0, 1.0),
                sensitivity = sensitivity.toDouble().coerceIn(0.2, 2.5),
                autoAimEnabled = autoAim
            )
        )
    }

    fun recordMatchResult(won: Boolean, kills: Int) {
        val cur = _profile.value
        val earnedCoins = if (won) 220L else 80L
        val earnedXp = (if (won) 260L else 120L) + kills * 35L
        val totalXp = cur.xp + earnedXp
        val levelGain = totalXp / 1000L
        val newXp = totalXp % 1000L
        save(
            cur.copy(
                matchesPlayed = cur.matchesPlayed + 1L,
                wins = cur.wins + if (won) 1L else 0L,
                eliminations = cur.eliminations + kills.coerceAtLeast(0),
                coins = cur.coins + earnedCoins,
                level = cur.level + levelGain,
                xp = newXp
            )
        )
    }

    fun canClaimDailyToday(accountKey: String = "guest"): Boolean {
        val key = "${KEY_DAILY_CLAIM_DAY}_$accountKey"
        val saved = prefs.getString(key, "") ?: ""
        return saved != todayUtcKey()
    }

    fun markDailyClaimedToday(accountKey: String = "guest") {
        val today = todayUtcKey()
        prefs.edit().putString("${KEY_DAILY_CLAIM_DAY}_$accountKey", today).apply()
        if (accountKey == "guest") _lastDailyClaimDay.value = today
    }

    fun claimGuestDailyReward(): Boolean {
        if (!canClaimDailyToday("guest")) return false
        val cur = _profile.value
        val totalXp = cur.xp + 250L
        save(
            cur.copy(
                coins = cur.coins + 300L,
                level = cur.level + (totalXp / 1000L),
                xp = totalXp % 1000L
            )
        )
        markDailyClaimedToday("guest")
        return true
    }

    fun unlockElitePass(): Pair<Boolean, String> {
        val cur = _profile.value
        if (ElitePassCatalog.UNLOCK_KEY in cur.ownedSkinIds) {
            return true to "Passe de Elite já está ativo!"
        }
        if (cur.gems < ElitePassCatalog.UNLOCK_COST_GEMS) {
            return false to "Diamantes insuficientes (${ElitePassCatalog.UNLOCK_COST_GEMS} necessários)"
        }
        save(
            cur.copy(
                gems = cur.gems - ElitePassCatalog.UNLOCK_COST_GEMS,
                ownedSkinIds = (cur.ownedSkinIds + ElitePassCatalog.UNLOCK_KEY).distinct()
            )
        )
        return true to "Passe de Elite Temporada 1 ativado!"
    }

    fun claimElitePassTier(tier: ElitePassTierDef, isElite: Boolean): Pair<Boolean, String> {
        val cur = _profile.value
        val badges = ElitePassCatalog.badgesFor(cur)
        if (badges < tier.requiredBadges) {
            return false to "Alcance ${tier.requiredBadges} emblemas para resgatar"
        }
        if (isElite && !ElitePassCatalog.isEliteUnlocked(cur)) {
            return false to "Ative o Passe de Elite para resgatar"
        }
        val key = if (isElite) tier.eliteClaimKey else tier.freeClaimKey
        if (key in cur.ownedSkinIds) {
            return true to "Recompensa já resgatada!"
        }
        val reward = if (isElite) tier.eliteReward else tier.freeReward
        val nextOwned = buildList {
            addAll(cur.ownedSkinIds)
            add(key)
            if (reward.grantItemId != null) add(reward.grantItemId)
        }.distinct()
        save(
            cur.copy(
                coins = cur.coins + reward.coins,
                gems = cur.gems + reward.gems,
                ownedSkinIds = nextOwned
            )
        )
        return true to "Resgatado: ${reward.title}!"
    }

    fun getProfileLikes(accountKey: String = "guest"): Int =
        prefs.getInt("${KEY_PROFILE_LIKES}_$accountKey", 0)

    fun isProfileLikedBySelf(accountKey: String = "guest"): Boolean =
        prefs.getBoolean("${KEY_PROFILE_LIKED_SELF}_$accountKey", false)

    fun toggleProfileLike(accountKey: String = "guest"): Pair<Int, Boolean> {
        val currentLiked = isProfileLikedBySelf(accountKey)
        val currentLikes = getProfileLikes(accountKey)
        val nextLiked = !currentLiked
        val nextLikes = if (nextLiked) currentLikes + 1 else (currentLikes - 1).coerceAtLeast(0)
        prefs.edit()
            .putBoolean("${KEY_PROFILE_LIKED_SELF}_$accountKey", nextLiked)
            .putInt("${KEY_PROFILE_LIKES}_$accountKey", nextLikes)
            .apply()
        return nextLikes to nextLiked
    }

    companion object {
        private const val PREFS_NAME = "lbr_local_guest_prefs"
        private const val KEY_NAME = "display_name"
        private const val KEY_CALLSIGN = "callsign"
        private const val KEY_LEVEL = "level"
        private const val KEY_XP = "xp"
        private const val KEY_COINS = "coins"
        private const val KEY_GEMS = "gems"
        private const val KEY_WINS = "wins"
        private const val KEY_MATCHES = "matches"
        private const val KEY_ELIMS = "elims"
        private const val KEY_SEL_CHAR = "sel_char"
        private const val KEY_SEL_WEAPON = "sel_weapon"
        private const val KEY_SEL_SKIN = "sel_skin"
        private const val KEY_OWNED_CHARS = "owned_chars"
        private const val KEY_OWNED_SKINS = "owned_skins"
        private const val KEY_GRAPHICS = "graphics"
        private const val KEY_VOLUME = "volume"
        private const val KEY_SENS = "sens"
        private const val KEY_AUTO_AIM = "auto_aim"
        private const val KEY_DAILY_CLAIM_DAY = "daily_claim_day"
        private const val KEY_NICK_CONFIRMED = "nick_confirmed_v1"
        private const val KEY_CLAIMED_NICK_KEYS = "claimed_nick_keys_v1"
        private const val KEY_PROFILE_LIKES = "profile_likes_v1"
        private const val KEY_PROFILE_LIKED_SELF = "profile_liked_self_v1"

        fun todayUtcKey(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            return sdf.format(Date())
        }
    }
}
