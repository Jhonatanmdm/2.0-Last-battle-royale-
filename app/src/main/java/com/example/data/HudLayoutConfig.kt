package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

data class HudControlSlot(
    val id: String,
    val label: String,
    /** Normalized center X (0f..1f of container width). */
    val xFrac: Float,
    /** Normalized center Y (0f..1f of container height). */
    val yFrac: Float,
    /** Multiplier relative to base dp size (0.65f..1.55f). */
    val scale: Float = 1f,
    /** Visual opacity (0.35f..1f). */
    val alpha: Float = 0.92f
)

data class HudLayoutConfig(
    val controls: Map<String, HudControlSlot> = defaultControls()
) {
    fun slot(id: String): HudControlSlot =
        controls[id] ?: defaultControls()[id] ?: HudControlSlot(id, id, 0.5f, 0.5f)

    fun withUpdated(
        id: String,
        xFrac: Float? = null,
        yFrac: Float? = null,
        scale: Float? = null,
        alpha: Float? = null
    ): HudLayoutConfig {
        val cur = slot(id)
        val next = cur.copy(
            xFrac = (xFrac ?: cur.xFrac).coerceIn(0.05f, 0.95f),
            yFrac = (yFrac ?: cur.yFrac).coerceIn(0.08f, 0.93f),
            scale = (scale ?: cur.scale).coerceIn(0.65f, 1.55f),
            alpha = (alpha ?: cur.alpha).coerceIn(0.35f, 1.0f)
        )
        return copy(controls = controls + (id to next))
    }

    fun toJsonString(): String {
        val root = JSONObject()
        controls.forEach { (id, s) ->
            root.put(
                id,
                JSONObject().apply {
                    put("x", s.xFrac.toDouble())
                    put("y", s.yFrac.toDouble())
                    put("s", s.scale.toDouble())
                    put("a", s.alpha.toDouble())
                }
            )
        }
        return root.toString()
    }

    companion object {
        const val ID_JOYSTICK = "joystick"
        const val ID_SPRINT = "sprint"
        const val ID_FIRE = "fire"
        const val ID_AIM = "aim"
        const val ID_JUMP = "jump"
        const val ID_CROUCH = "crouch"
        const val ID_PRONE = "prone"
        const val ID_RELOAD = "reload"
        const val ID_BACKPACK = "backpack"
        const val ID_MEDKIT = "medkit"
        const val ID_GRENADE = "grenade"
        const val ID_GLOO = "gloo"

        val orderedIds = listOf(
            ID_JOYSTICK, ID_SPRINT,
            ID_FIRE, ID_AIM, ID_JUMP, ID_CROUCH, ID_PRONE, ID_RELOAD,
            ID_BACKPACK, ID_MEDKIT, ID_GRENADE, ID_GLOO
        )

        fun defaultControls(): Map<String, HudControlSlot> = linkedMapOf(
            ID_JOYSTICK to HudControlSlot(ID_JOYSTICK, "Joystick", 0.14f, 0.77f, 1.0f, 0.95f),
            ID_SPRINT   to HudControlSlot(ID_SPRINT,   "Correr",   0.20f, 0.49f, 1.0f, 0.92f),
            ID_BACKPACK to HudControlSlot(ID_BACKPACK, "Mochila",  0.045f, 0.37f, 1.0f, 0.95f),
            ID_MEDKIT   to HudControlSlot(ID_MEDKIT,   "Kit Méd.", 0.045f, 0.51f, 1.0f, 0.92f),
            ID_GRENADE  to HudControlSlot(ID_GRENADE,  "Granada",  0.045f, 0.65f, 1.0f, 0.92f),
            ID_GLOO     to HudControlSlot(ID_GLOO,     "Gelo",     0.045f, 0.79f, 1.0f, 0.92f),
            ID_FIRE     to HudControlSlot(ID_FIRE,     "Atirar",   0.77f, 0.69f, 1.0f, 0.96f),
            ID_RELOAD   to HudControlSlot(ID_RELOAD,   "Recarr.",  0.76f, 0.45f, 1.0f, 0.92f),
            ID_AIM      to HudControlSlot(ID_AIM,      "Mirar",    0.93f, 0.45f, 1.0f, 0.92f),
            ID_JUMP     to HudControlSlot(ID_JUMP,     "Pular",    0.93f, 0.66f, 1.0f, 0.92f),
            ID_CROUCH   to HudControlSlot(ID_CROUCH,   "Agachar",  0.93f, 0.85f, 1.0f, 0.92f),
            ID_PRONE    to HudControlSlot(ID_PRONE,    "Deitar",   0.83f, 0.85f, 1.0f, 0.92f)
        )

        fun fromJsonString(raw: String?): HudLayoutConfig {
            val base = defaultControls().toMutableMap()
            if (raw.isNullOrBlank()) return HudLayoutConfig(base)
            return try {
                val root = JSONObject(raw)
                base.keys.toList().forEach { id ->
                    val o = root.optJSONObject(id) ?: return@forEach
                    val def = base[id] ?: return@forEach
                    base[id] = def.copy(
                        xFrac = o.optDouble("x", def.xFrac.toDouble()).toFloat().coerceIn(0.05f, 0.95f),
                        yFrac = o.optDouble("y", def.yFrac.toDouble()).toFloat().coerceIn(0.08f, 0.93f),
                        scale = o.optDouble("s", def.scale.toDouble()).toFloat().coerceIn(0.65f, 1.55f),
                        alpha = o.optDouble("a", def.alpha.toDouble()).toFloat().coerceIn(0.35f, 1.0f)
                    )
                }
                HudLayoutConfig(base)
            } catch (_: Exception) {
                HudLayoutConfig(defaultControls())
            }
        }
    }
}

data class VaultLoadout(
    val hairId: String = "vault_hair_silver",
    val shirtId: String = "vault_shirt_tactical",
    val pantsId: String = "vault_pants_default",
    val shoesId: String = "vault_shoes_default",
    val backpackId: String = "vault_pack_default",
    val helmetId: String = "vault_helmet_none",
    val maskId: String = "vault_mask_default",
    val parachuteId: String = "vault_chute_default",
    val emoteId: String = "emote_provocar",
    val equippedEmotes: List<String> = DEFAULT_EQUIPPED_EMOTES
) {
    fun toggleEquippedEmote(targetEmoteId: String): Pair<VaultLoadout, String> {
        val current = equippedEmotes.filter { it in VALID_EMOTE_IDS }.distinct().toMutableList()
        return if (targetEmoteId in current) {
            current.remove(targetEmoteId)
            val nextActive = current.firstOrNull() ?: ""
            copy(emoteId = nextActive, equippedEmotes = current) to "Removido dos slots (${current.size}/$MAX_EQUIPPED_EMOTES)"
        } else if (current.size >= MAX_EQUIPPED_EMOTES) {
            this to "Limite de $MAX_EQUIPPED_EMOTES emotes atingido! Remova um para equipar."
        } else {
            current.add(targetEmoteId)
            copy(emoteId = targetEmoteId, equippedEmotes = current) to "Equipado no slot ${current.size}/$MAX_EQUIPPED_EMOTES!"
        }
    }

    fun toJsonString(): String = JSONObject().apply {
        put("hairId", hairId)
        put("shirtId", shirtId)
        put("pantsId", pantsId)
        put("shoesId", shoesId)
        put("backpackId", backpackId)
        put("helmetId", helmetId)
        put("maskId", maskId)
        put("parachuteId", parachuteId)
        put("emoteId", emoteId)
        val arr = org.json.JSONArray()
        equippedEmotes.take(MAX_EQUIPPED_EMOTES).forEach { arr.put(it) }
        put("equippedEmotes", arr)
    }.toString()

    companion object {
        const val MAX_EQUIPPED_EMOTES = 5
        val DEFAULT_EQUIPPED_EMOTES = listOf(
            "emote_provocar",
            "emote_limpar_ombro",
            "emote_muay_thai",
            "emote_corte",
            "emote_nao_me_ve"
        )
        val VALID_EMOTE_IDS = DEFAULT_EQUIPPED_EMOTES.toSet()

        fun fromJsonString(raw: String?): VaultLoadout {
            if (raw.isNullOrBlank()) return VaultLoadout()
            return try {
                val o = JSONObject(raw)
                val parsedList = mutableListOf<String>()
                val arr = o.optJSONArray("equippedEmotes")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val id = arr.optString(i, "")
                        if (id in VALID_EMOTE_IDS && id !in parsedList && parsedList.size < MAX_EQUIPPED_EMOTES) {
                            parsedList.add(id)
                        }
                    }
                }
                val finalEmotes = if (arr != null && parsedList.isNotEmpty()) {
                    parsedList
                } else {
                    DEFAULT_EQUIPPED_EMOTES
                }
                val rawActive = o.optString("emoteId", "emote_provocar")
                val safeActive = if (rawActive in VALID_EMOTE_IDS) rawActive else (finalEmotes.firstOrNull() ?: "emote_provocar")
                VaultLoadout(
                    hairId = o.optString("hairId", "vault_hair_silver"),
                    shirtId = o.optString("shirtId", "vault_shirt_tactical"),
                    pantsId = o.optString("pantsId", "vault_pants_default"),
                    shoesId = o.optString("shoesId", "vault_shoes_default"),
                    backpackId = o.optString("backpackId", "vault_pack_default"),
                    helmetId = o.optString("helmetId", "vault_helmet_none"),
                    maskId = o.optString("maskId", "vault_mask_default"),
                    parachuteId = o.optString("parachuteId", "vault_chute_default"),
                    emoteId = safeActive,
                    equippedEmotes = finalEmotes
                )
            } catch (_: Exception) {
                VaultLoadout()
            }
        }
    }
}

/**
 * Device-local persistence for custom HUD layout, equipped Gloo Wall skin, and Vault loadout.
 * Works identically for both Guest and signed-in players without requiring Firestore rules changes.
 */
class HudPreferencesStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _hudLayout = MutableStateFlow(
        HudLayoutConfig.fromJsonString(prefs.getString(KEY_HUD_LAYOUT, null))
    )
    val hudLayout: StateFlow<HudLayoutConfig> = _hudLayout.asStateFlow()

    private val _selectedGlooSkinId = MutableStateFlow(
        prefs.getString(KEY_GLOO_SKIN, "gloo_default") ?: "gloo_default"
    )
    val selectedGlooSkinId: StateFlow<String> = _selectedGlooSkinId.asStateFlow()

    private val _selectedCarSkinId = MutableStateFlow("car_default")
    val selectedCarSkinId: StateFlow<String> = _selectedCarSkinId.asStateFlow()

    private val _selectedPetId = MutableStateFlow("pet_chicken_default")
    val selectedPetId: StateFlow<String> = _selectedPetId.asStateFlow()

    private val _vaultLoadout = MutableStateFlow(
        VaultLoadout.fromJsonString(prefs.getString(KEY_VAULT_LOADOUT, null))
    )
    val vaultLoadout: StateFlow<VaultLoadout> = _vaultLoadout.asStateFlow()

    private val _weaponSkins = MutableStateFlow(parseWeaponSkinsMap(prefs.getString(KEY_WEAPON_SKINS, null)))
    val weaponSkins: StateFlow<Map<String, String>> = _weaponSkins.asStateFlow()

    private val _lobbyWeaponId = MutableStateFlow(prefs.getString(KEY_LOBBY_WEAPON, "ar_valkyrie") ?: "ar_valkyrie")
    val lobbyWeaponId: StateFlow<String> = _lobbyWeaponId.asStateFlow()

    private val _crosshairConfig = MutableStateFlow(
        CrosshairConfig.fromJsonString(prefs.getString(KEY_CROSSHAIR_CONFIG, null))
    )
    val crosshairConfig: StateFlow<CrosshairConfig> = _crosshairConfig.asStateFlow()

    fun saveCrosshairConfig(config: CrosshairConfig) {
        val clean = config.copy(
            sizeScale = config.sizeScale.coerceIn(0.6f, 1.8f),
            alpha = config.alpha.coerceIn(0.3f, 1.0f)
        )
        prefs.edit().putString(KEY_CROSSHAIR_CONFIG, clean.toJsonString()).apply()
        _crosshairConfig.value = clean
    }

    fun saveHudLayout(config: HudLayoutConfig) {
        prefs.edit().putString(KEY_HUD_LAYOUT, config.toJsonString()).apply()
        _hudLayout.value = config
    }

    fun resetHudLayout() {
        val def = HudLayoutConfig()
        saveHudLayout(def)
    }

    fun setGlooSkin(skinId: String) {
        val clean = if (GlooSkinCatalog.skins.any { it.id == skinId }) skinId else "gloo_default"
        prefs.edit().putString(KEY_GLOO_SKIN, clean).apply()
        _selectedGlooSkinId.value = clean
    }

    fun setCarSkin(@Suppress("UNUSED_PARAMETER") skinId: String) {
        prefs.edit().putString(KEY_CAR_SKIN, "car_default").apply()
        _selectedCarSkinId.value = "car_default"
    }

    fun setPetSkin(skinId: String) {
        val clean = "pet_chicken_default"
        prefs.edit().putString(KEY_PET_SKIN, clean).apply()
        _selectedPetId.value = clean
    }

    fun saveVaultLoadout(loadout: VaultLoadout) {
        prefs.edit().putString(KEY_VAULT_LOADOUT, loadout.toJsonString()).apply()
        _vaultLoadout.value = loadout
    }

    fun setWeaponSkin(weaponId: String, skinId: String) {
        if (weaponId.isBlank()) return
        val cleanSkin = skinId.ifBlank { "skin_default" }
        val next = _weaponSkins.value.toMutableMap()
        if (cleanSkin == "skin_default") next.remove(weaponId) else next[weaponId] = cleanSkin
        val json = JSONObject().apply {
            next.forEach { (k, v) -> put(k, v) }
        }.toString()
        prefs.edit().putString(KEY_WEAPON_SKINS, json).apply()
        _weaponSkins.value = next
    }

    fun setLobbyWeapon(weaponId: String) {
        val clean = weaponId.trim()
        prefs.edit().putString(KEY_LOBBY_WEAPON, clean).apply()
        _lobbyWeaponId.value = clean
    }

    fun weaponSkinsJson(map: Map<String, String> = _weaponSkins.value): String =
        JSONObject().apply {
            map.forEach { (k, v) -> put(k, v) }
        }.toString()

    private fun parseWeaponSkinsMap(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key ->
                    val value = obj.optString(key)
                    if (key.isNotBlank() && value.isNotBlank()) put(key, value)
                }
            }
        }.getOrDefault(emptyMap())
    }

    companion object {
        private const val PREFS_NAME = "lbr_hud_and_cosmetic_prefs"
        private const val KEY_HUD_LAYOUT = "hud_layout_v1"
        private const val KEY_GLOO_SKIN = "selected_gloo_skin"
        private const val KEY_CAR_SKIN = "selected_car_skin"
        private const val KEY_PET_SKIN = "selected_pet_skin"
        private const val KEY_VAULT_LOADOUT = "vault_loadout_v1"
        private const val KEY_WEAPON_SKINS = "weapon_skins_map_v1"
        private const val KEY_LOBBY_WEAPON = "lobby_weapon_id_v1"
        private const val KEY_CROSSHAIR_CONFIG = "crosshair_config_v1"
    }
}

enum class CrosshairStyle(val id: String, val label: String) {
    STANDARD("STANDARD", "Padrão"),
    DOT("DOT", "Ponto"),
    CIRCLE("CIRCLE", "Círculo"),
    DYNAMIC("DYNAMIC", "Dinâmica");

    companion object {
        fun fromId(id: String?): CrosshairStyle = entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

enum class CrosshairColor(val id: String, val label: String, val argb: Long) {
    WHITE("WHITE", "Branco", 0xFFFFFFFFL),
    GREEN("GREEN", "Verde", 0xFF22C55EL),
    RED("RED", "Vermelho", 0xFFEF4444L),
    YELLOW("YELLOW", "Amarelo", 0xFFFACC15L),
    CYAN("CYAN", "Ciano", 0xFF22D3EEL);

    companion object {
        fun fromId(id: String?): CrosshairColor = entries.firstOrNull { it.id == id } ?: WHITE
    }
}

data class CrosshairConfig(
    val style: CrosshairStyle = CrosshairStyle.STANDARD,
    val color: CrosshairColor = CrosshairColor.WHITE,
    val sizeScale: Float = 1.0f,
    val alpha: Float = 0.92f
) {
    fun toJsonString(): String = JSONObject().apply {
        put("style", style.id)
        put("color", color.id)
        put("sizeScale", sizeScale.toDouble())
        put("alpha", alpha.toDouble())
    }.toString()

    companion object {
        fun fromJsonString(raw: String?): CrosshairConfig {
            if (raw.isNullOrBlank()) return CrosshairConfig()
            return try {
                val o = JSONObject(raw)
                CrosshairConfig(
                    style = CrosshairStyle.fromId(o.optString("style", CrosshairStyle.STANDARD.id)),
                    color = CrosshairColor.fromId(o.optString("color", CrosshairColor.WHITE.id)),
                    sizeScale = o.optDouble("sizeScale", 1.0).toFloat().coerceIn(0.6f, 1.8f),
                    alpha = o.optDouble("alpha", 0.92).toFloat().coerceIn(0.3f, 1.0f)
                )
            } catch (_: Exception) {
                CrosshairConfig()
            }
        }
    }
}
