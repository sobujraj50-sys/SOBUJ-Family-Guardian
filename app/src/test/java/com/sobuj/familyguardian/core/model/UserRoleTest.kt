package com.sobuj.familyguardian.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UserRoleTest {

    @Test
    fun storageKeys_matchSecurityRules() {
        // firebase/database.rules.json only accepts 'guardian' and 'member'.
        assertEquals("guardian", UserRole.GUARDIAN.storageKey)
        assertEquals("member", UserRole.FAMILY_MEMBER.storageKey)
    }

    @Test
    fun fromStorageKey_roundTripsAndRejectsUnknown() {
        UserRole.entries.forEach { assertEquals(it, UserRole.fromStorageKey(it.storageKey)) }
        assertNull(UserRole.fromStorageKey("admin"))
        assertNull(UserRole.fromStorageKey(null))
    }
}
