package com.example.data

import java.text.Normalizer

sealed interface NicknameValidationResult {
    data class Valid(val clean: String) : NicknameValidationResult
    data class Invalid(val message: String) : NicknameValidationResult
}

/**
 * Shared nickname rules, +18 / profanity filter, and rename economy constants
 * used identically for Guest profiles, new Google accounts, and paid renames.
 */
object NicknameValidator {
    const val MIN_NICKNAME_LENGTH = 3
    const val MAX_NICKNAME_LENGTH = 15
    const val NICKNAME_CHANGE_COST_GEMS = 500L

    // Compact markers stored inside ownedSkinIds (already permitted by Firestore rules)
    const val MARKER_NICK_CONFIRMED = "meta_nick_confirmed_v1"
    const val EVENT_CARD_WELCOME_ID = "evt_nick_card_welcome_s1"
    const val EVENT_CARD_WELCOME_USED = "evt_nick_card_welcome_s1_used"
    const val EVENT_CARD_COMBAT_ID = "evt_nick_card_combat_s1"
    const val EVENT_CARD_COMBAT_USED = "evt_nick_card_combat_s1_used"

    val ALLOWED_REGEX = Regex("^[A-Za-zÀ-ÖØ-öø-ÿ0-9._-]+$")

    private val EXPLICIT_18_REGEX = Regex("""(\+18|18\+|r-?18|n\.?s\.?f\.?w|x\.?x\.?x|only\s*fans)""", RegexOption.IGNORE_CASE)

    // Unmistakable offensive, sexual, +18, hate, or drug terms checked on normalized compact text
    private val BANNED_SUBSTRINGS = listOf(
        // PT-BR profanity & sexual/+18
        "puta", "puto", "putaria", "putinh", "porra", "caralho", "kralho", "krlh",
        "buceta", "buseta", "boceta", "bct", "piroca", "pirok", "piroc",
        "xereca", "xereka", "xoxota", "xota", "boquete", "bokete", "punheta",
        "punhet", "siririca", "foda", "foder", "fuder", "fodido", "fudido",
        "fodase", "fdp", "pqp", "vsf", "tnc", "vtnc", "arrombado", "arrombada",
        "merda", "bosta", "viado", "veado", "bixa", "boiola", "sapat",
        "vagabunda", "vagabundo", "piranha", "rapariga", "vadia", "prostitut",
        "corno", "desgraca", "desgracado", "cacete", "cuz", "cuzao", "cuzin",
        "sexo", "sexual", "transar", "trepar", "orgasmo", "gozar", "gozada",
        "ejacul", "erecao", "penis", "vagina", "clitoris", "anais", "boobs",
        "peitao", "bundao", "rabao", "safada", "safado", "tesao", "tesuda",
        "tesudo", "pelada", "pelado", "nude", "nudes", "nudez", "strip",
        "hentai", "porn", "xvideos", "pornhub", "redtube", "xnxx", "brazzers",
        "erotic", "erotica", "erotico", "camgirl", "onlyfans", "chupa", "mamada",
        "bumbum", "rolao", "macaco", "pretofedido",
        "estupro", "estupr", "pedofil", "pedof", "incest", "zoofil",
        "suicid", "semete", "cocaina", "crackudo", "maconha", "heroina",
        "nazist", "nazi", "hitler", "holocaust", "kkk",
        // EN profanity & sexual/+18
        "fuck", "fuk", "fck", "motherf", "shit", "bitch", "bastard", "asshole",
        "dick", "cock", "pussy", "whore", "slut", "cunt", "blowjob", "handjob",
        "jerkoff", "masturb", "orgasm", "dildo", "vibrator", "fetish", "bdsm",
        "nsfw", "milf", "incel", "nigg", "faggot", "retard", "rapist",
        "loli", "shota", "rule34"
    ).filter { it.length >= 4 }

    // Short / ambiguous terms checked ONLY as full tokens so Lucas, Paulo, Scud, Controla, etc. pass safely
    private val BANNED_EXACT_TOKENS = setOf(
        "cu", "cuz", "pau", "sex", "xxx", "18", "r18", "ass", "cum", "tit", "tits",
        "fag", "gay", "fdp", "pqp", "vsf", "tnc", "vtnc", "bct", "krl", "cp", "fap",
        "dp", "bo", "nu", "nua", "fud", "fod", "pica", "pika", "rola", "xota", "raba",
        "bunda", "peito", "nude", "porn", "pinto", "rape", "gore"
    )

    data class EventCardDef(
        val id: String,
        val usedMarker: String,
        val title: String,
        val badge: String,
        val description: String,
        val goalKills: Int = 0
    )

    val CARD_EVENTS = listOf(
        EventCardDef(
            id = EVENT_CARD_WELCOME_ID,
            usedMarker = EVENT_CARD_WELCOME_USED,
            title = "Kit Identidade Tática",
            badge = "RECOMPENSA • EVENTO INICIAL",
            description = "Resgate 1 Cartão Troca Nick grátis da Temporada 1 para alterar seu nick sem gastar 500 diamantes.",
            goalKills = 0
        ),
        EventCardDef(
            id = EVENT_CARD_COMBAT_ID,
            usedMarker = EVENT_CARD_COMBAT_USED,
            title = "Mestre da Ilha Solaris",
            badge = "DESAFIO • CARTÃO TROCA NICK",
            description = "Consiga 3 eliminações em partidas na Ilha Solaris e ganhe mais 1 Cartão Troca Nick.",
            goalKills = 3
        )
    )

    fun isNicknameConfirmed(profile: UserProfile, localConfirmed: Boolean = false): Boolean =
        localConfirmed || (MARKER_NICK_CONFIRMED in profile.ownedSkinIds)

    fun availableCardCount(profile: UserProfile, localBonusCards: Int = 0): Int {
        var cloudCards = 0
        for (ev in CARD_EVENTS) {
            if (ev.id in profile.ownedSkinIds && ev.usedMarker !in profile.ownedSkinIds) {
                cloudCards += 1
            }
        }
        return (cloudCards + localBonusCards).coerceAtLeast(0)
    }

    fun nextConsumableCardEvent(profile: UserProfile): EventCardDef? =
        CARD_EVENTS.firstOrNull { it.id in profile.ownedSkinIds && it.usedMarker !in profile.ownedSkinIds }

    fun validate(raw: String): NicknameValidationResult {
        val clean = raw.trim()
        if (clean.isEmpty()) {
            return NicknameValidationResult.Invalid("Digite um nick para continuar.")
        }
        if (clean.length < MIN_NICKNAME_LENGTH) {
            return NicknameValidationResult.Invalid("O nick deve ter pelo menos $MIN_NICKNAME_LENGTH caracteres.")
        }
        if (clean.length > MAX_NICKNAME_LENGTH) {
            return NicknameValidationResult.Invalid("O nick pode ter no máximo $MAX_NICKNAME_LENGTH caracteres.")
        }
        if (clean.any { it.isWhitespace() }) {
            return NicknameValidationResult.Invalid("Não use espaços. Use apenas letras, números, . _ ou -.")
        }
        if (!ALLOWED_REGEX.matches(clean)) {
            return NicknameValidationResult.Invalid("Caractere não permitido. Use letras, números, . _ ou -.")
        }
        if (clean.count { it.isLetterOrDigit() } < 2) {
            return NicknameValidationResult.Invalid("O nick precisa ter pelo menos 2 letras ou números.")
        }
        if (EXPLICIT_18_REGEX.containsMatchIn(clean)) {
            return NicknameValidationResult.Invalid("Nomes +18 ou impróprios não são permitidos.")
        }

        val normalized = normalizeForFilter(clean)
        val tokens = normalized.split(Regex("[^a-z0-9]+")).filter { it.isNotBlank() }
        val compact = normalized.replace(Regex("[^a-z0-9]"), "")
        val collapsed = collapseRepeats(compact)

        for (tok in tokens) {
            val tokCollapsed = collapseRepeats(tok)
            if (tok in BANNED_EXACT_TOKENS || tokCollapsed in BANNED_EXACT_TOKENS) {
                return NicknameValidationResult.Invalid("Esse nick contém termo proibido ou +18.")
            }
        }
        // Check exact 18+ style numbers combined with suggestive words
        if (compact.contains("plus18") || compact.contains("mais18") || compact.contains("maior18") || compact.contains("adulto18")) {
            return NicknameValidationResult.Invalid("Nomes +18 ou impróprios não são permitidos.")
        }

        for (bad in BANNED_SUBSTRINGS) {
            val badCollapsed = collapseRepeats(bad)
            if (compact.contains(bad) || collapsed.contains(badCollapsed)) {
                return NicknameValidationResult.Invalid("Esse nick contém palavra ofensiva ou +18.")
            }
        }

        val uniqueKey = toUniqueKey(clean)
        if (uniqueKey in RESERVED_SYSTEM_KEYS) {
            return NicknameValidationResult.Invalid("Esse nick é reservado pelo jogo. Escolha outro.")
        }

        return NicknameValidationResult.Valid(clean)
    }

    private val RESERVED_SYSTEM_KEYS = setOf(
        "admin", "administrador", "moderator", "moderador", "suporte", "support",
        "oficial", "official", "sistema", "system", "convidado", "guest",
        "operador", "operator", "laststand", "staff", "owner", "dev", "developer",
        "gm", "bot", "null", "undefined"
    )

    /**
     * Canonical uniqueness key: lowercased, accent-stripped, punctuation-stripped.
     * Treats "Ghost_BR", "ghost.br", and "GHOSTBR" as identical so players can never impersonate each other.
     */
    fun toUniqueKey(raw: String): String {
        val noAccents = Normalizer.normalize(raw.trim().lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return noAccents.replace(Regex("[^a-z0-9]"), "").take(MAX_NICKNAME_LENGTH)
    }

    fun isReservedKey(uniqueKey: String): Boolean = uniqueKey in RESERVED_SYSTEM_KEYS

    /**
     * Generates up to 3 valid, unique-key-safe nickname alternatives when a nick is taken or empty.
     */
    fun suggestAlternatives(raw: String, takenKeys: Set<String> = emptySet()): List<String> {
        val cleaned = raw.trim().replace(Regex("[^A-Za-z0-9._-]"), "")
        val base = cleaned.take(10).ifBlank {
            listOf("LoboBR", "FenixX", "KobraBR", "Vortex").random()
        }
        val candidates = listOf(
            "${base}_${(11..99).random()}",
            "${base}BR${(1..9).random()}",
            "${base}X${(10..89).random()}",
            "LBR_${base.take(8)}${(1..9).random()}",
            "SombraBR${(10..99).random()}",
            "FalcaoX${(10..99).random()}"
        )
        val picked = mutableListOf<String>()
        val usedKeys = takenKeys.toMutableSet()
        for (c in candidates) {
            val truncated = c.take(MAX_NICKNAME_LENGTH)
            val key = toUniqueKey(truncated)
            if (key.length >= 2 && key !in usedKeys && validate(truncated) is NicknameValidationResult.Valid) {
                usedKeys.add(key)
                picked.add(truncated)
                if (picked.size >= 3) break
            }
        }
        return picked
    }

    private fun normalizeForFilter(input: String): String {
        val noAccents = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        val sb = StringBuilder(noAccents.length)
        for (ch in noAccents) {
            sb.append(
                when (ch) {
                    '0' -> 'o'
                    '1', '!' -> 'i'
                    '3' -> 'e'
                    '4', '@' -> 'a'
                    '5', '$' -> 's'
                    '7' -> 't'
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    private fun collapseRepeats(s: String): String {
        if (s.isEmpty()) return s
        val sb = StringBuilder(s.length)
        var prev = '\u0000'
        for (ch in s) {
            if (ch != prev) {
                sb.append(ch)
                prev = ch
            }
        }
        return sb.toString()
    }
}
