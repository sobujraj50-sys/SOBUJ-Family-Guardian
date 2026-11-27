package com.sobuj.familyguardian.core.model

import java.util.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InviteCodeTest {

    @Test
    fun generate_producesValidCodes() {
        val random = Random(42)
        repeat(500) {
            val code = InviteCode.generate(random)
            assertEquals(InviteCode.LENGTH, code.length)
            assertTrue(code, InviteCode.isValid(code))
        }
    }

    @Test
    fun alphabet_hasNoLookAlikes_andMatchesRulesRegex() {
        listOf('0', 'O', '1', 'I').forEach { assertFalse(it in InviteCode.ALPHABET) }
        assertEquals(32, InviteCode.ALPHABET.toSet().size)
        // Same character class as firebase/database.rules.json
        val rules = Regex("^[A-HJ-NP-Z2-9]{8}$")
        assertTrue(rules.matches(InviteCode.ALPHABET.take(8)))
        assertTrue(InviteCode.ALPHABET.all { rules.matches(it.toString().repeat(8)) })
    }

    @Test
    fun normalize_acceptsTypedVariants() {
        assertEquals("ABCD2345", InviteCode.normalize("abcd-2345"))
        assertEquals("ABCD2345", InviteCode.normalize(" ab cd 23 45 "))
    }

    @Test
    fun isValid_rejectsWrongLengthOrCharacters() {
        assertFalse(InviteCode.isValid("ABCD234"))
        assertFalse(InviteCode.isValid("ABCD23450"))
        assertFalse(InviteCode.isValid("ABCD234O"))
    }

    @Test
    fun fromScannedText_readsOurQrPayloadOrBareCode() {
        assertEquals("ABCD2345", InviteCode.fromScannedText(InviteCode.toQrPayload("ABCD2345")))
        assertEquals("ABCD2345", InviteCode.fromScannedText("sfg1:abcd2345"))
        assertEquals("ABCD2345", InviteCode.fromScannedText("ABCD-2345"))
        assertNull(InviteCode.fromScannedText("https://example.com"))
    }

    @Test
    fun format_groupsInFours() {
        assertEquals("ABCD-2345", InviteCode.format("ABCD2345"))
    }
}
