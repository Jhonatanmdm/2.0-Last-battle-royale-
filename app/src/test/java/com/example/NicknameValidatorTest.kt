package com.example

import com.example.data.NicknameValidationResult
import com.example.data.NicknameValidator
import com.example.data.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NicknameValidatorTest {

    @Test
    fun acceptsValidGamerNicknames() {
        val validNames = listOf(
            "Lucas_BR",
            "Paulo77",
            "Ghost.Pro",
            "Sniper-01",
            "ShadowX",
            "Controla",
            "Terapeuta",
            "Scud_99",
            "Pedro1234567890" // exactly 15 chars
        )
        for (name in validNames) {
            val res = NicknameValidator.validate(name)
            assertTrue("Expected valid for '$name' but got $res", res is NicknameValidationResult.Valid)
        }
    }

    @Test
    fun rejectsTooShortAndTooLong() {
        assertTrue(NicknameValidator.validate("ab") is NicknameValidationResult.Invalid)
        assertTrue(NicknameValidator.validate("") is NicknameValidationResult.Invalid)
        assertTrue(NicknameValidator.validate("   ") is NicknameValidationResult.Invalid)
        assertTrue(NicknameValidator.validate("1234567890123456") is NicknameValidationResult.Invalid) // 16 chars
    }

    @Test
    fun rejectsSpacesAndInvalidSymbols() {
        assertTrue(NicknameValidator.validate("Pro Player") is NicknameValidationResult.Invalid)
        assertTrue(NicknameValidator.validate("Ghost@BR") is NicknameValidationResult.Invalid)
        assertTrue(NicknameValidator.validate("___") is NicknameValidationResult.Invalid)
    }

    @Test
    fun rejectsProfanityAndPlus18IncludingLeetspeak() {
        val blocked = listOf(
            "+18Gamer",
            "Player18+",
            "NSFW_Pro",
            "SexoBR",
            "p.u.t.a",
            "p0rn0",
            "xvideos",
            "caralho1",
            "f0d4se",
            "b0quete",
            "hentai99",
            "puuuutaaa",
            "fuck_you",
            "bitchBR",
            "nazi_x",
            "cu",
            "xxx_br"
        )
        for (name in blocked) {
            val res = NicknameValidator.validate(name)
            assertTrue("Expected blocked for '$name' but got $res", res is NicknameValidationResult.Invalid)
        }
    }

    @Test
    fun tracksEventCardsAndConsumptionProperly() {
        val empty = UserProfile(userId = "u1", ownedSkinIds = listOf("skin_default"))
        assertEquals(0, NicknameValidator.availableCardCount(empty))
        assertFalse(NicknameValidator.isNicknameConfirmed(empty))

        val claimed = empty.copy(
            ownedSkinIds = listOf(
                "skin_default",
                NicknameValidator.MARKER_NICK_CONFIRMED,
                NicknameValidator.EVENT_CARD_WELCOME_ID
            )
        )
        assertTrue(NicknameValidator.isNicknameConfirmed(claimed))
        assertEquals(1, NicknameValidator.availableCardCount(claimed))

        val spent = claimed.copy(
            ownedSkinIds = claimed.ownedSkinIds + NicknameValidator.EVENT_CARD_WELCOME_USED
        )
        assertEquals(0, NicknameValidator.availableCardCount(spent))
        assertEquals(null, NicknameValidator.nextConsumableCardEvent(spent))
    }
}
