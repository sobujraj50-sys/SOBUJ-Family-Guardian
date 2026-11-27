package com.sobuj.familyguardian.core.session

import com.sobuj.familyguardian.core.data.firebase.FirebaseAvailability
import com.sobuj.familyguardian.core.model.AuthUser
import com.sobuj.familyguardian.core.model.Membership
import com.sobuj.familyguardian.core.model.UserRole
import com.sobuj.familyguardian.testing.FakeAuthRepository
import com.sobuj.familyguardian.testing.FakeFamilyRepository
import com.sobuj.familyguardian.testing.eagerScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionManagerTest {

    private val user = AuthUser("uid-1", "a@b.co", "Rafi")
    private val auth = FakeAuthRepository()
    private val families = FakeFamilyRepository()

    @Test
    fun withoutFirebase_reportsFirebaseMissing() = runTest {
        val session = SessionManager(FirebaseAvailability(false), auth, families, eagerScope())
        assertEquals(AppState.FirebaseMissing, session.state.value)
    }

    @Test
    fun noUser_isSignedOut() = runTest {
        val session = SessionManager(FirebaseAvailability(true), auth, families, eagerScope())
        assertEquals(AppState.SignedOut, session.state.value)
    }

    @Test
    fun signedInWithoutFamily_needsFamily() = runTest {
        val session = SessionManager(FirebaseAvailability(true), auth, families, eagerScope())
        auth.user.value = user
        assertEquals(AppState.NeedsFamily(user), session.state.value)
    }

    @Test
    fun membershipDrivesRole_andRemovalReturnsToSetup() = runTest {
        val session = SessionManager(FirebaseAvailability(true), auth, families, eagerScope())
        auth.user.value = user

        families.memberships.value = mapOf("uid-1" to Membership.Linked("fam-1", UserRole.FAMILY_MEMBER))
        assertEquals(AppState.Ready(user, "fam-1", UserRole.FAMILY_MEMBER), session.state.value)

        families.memberships.value = emptyMap()
        assertEquals(AppState.NeedsFamily(user), session.state.value)

        auth.signOut()
        assertEquals(AppState.SignedOut, session.state.value)
    }
}
