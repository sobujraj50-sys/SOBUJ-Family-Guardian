package com.sobuj.familyguardian.feature.family

import com.sobuj.familyguardian.core.data.firebase.FirebaseAvailability
import com.sobuj.familyguardian.core.model.AppError
import com.sobuj.familyguardian.core.model.AppException
import com.sobuj.familyguardian.core.model.AuthUser
import com.sobuj.familyguardian.core.model.UserRole
import com.sobuj.familyguardian.core.session.AppState
import com.sobuj.familyguardian.core.session.SessionManager
import com.sobuj.familyguardian.testing.FakeAuthRepository
import com.sobuj.familyguardian.testing.FakeFamilyRepository
import com.sobuj.familyguardian.testing.MainDispatcherRule
import com.sobuj.familyguardian.testing.eagerScope
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FamilySetupViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val user = AuthUser("uid-1", "rafi@example.com", "Rafi")
    private val auth = FakeAuthRepository(initial = user)
    private val families = FakeFamilyRepository()

    private fun TestScope.setup(): Pair<FamilySetupViewModel, SessionManager> {
        val session = SessionManager(FirebaseAvailability(true), auth, families, eagerScope())
        return FamilySetupViewModel(session, families, auth) to session
    }

    @Test
    fun prefillsDisplayNameFromAccount() = runTest {
        val (viewModel, _) = setup()
        assertEquals("Rafi", viewModel.state.value.displayName)
    }

    @Test
    fun invalidCode_isRejectedLocally() = runTest {
        val (viewModel, _) = setup()
        viewModel.choose(SetupStep.JOIN)
        viewModel.onCodeChange("abc")
        viewModel.lookupInvite()

        assertTrue(viewModel.state.value.codeError)
        assertTrue(families.lookedUp.isEmpty())
    }

    @Test
    fun expiredInvite_staysOnJoinWithError() = runTest {
        val (viewModel, _) = setup()
        families.lookupResult = Result.failure(AppException(AppError.INVITE_EXPIRED))
        viewModel.choose(SetupStep.JOIN)
        viewModel.onCodeChange("abcd-2345")
        viewModel.lookupInvite()

        assertEquals(listOf("ABCD2345"), families.lookedUp)
        assertEquals(SetupStep.JOIN, viewModel.state.value.step)
        assertEquals(AppError.INVITE_EXPIRED, viewModel.state.value.error)
    }

    @Test
    fun join_requiresConsent_thenLinksAsMember() = runTest {
        val (viewModel, session) = setup()
        families.lookupResult = Result.success(FakeFamilyRepository.invite())
        viewModel.choose(SetupStep.JOIN)
        viewModel.onCodeChange("ABCD2345")
        viewModel.lookupInvite()
        assertEquals(SetupStep.CONSENT, viewModel.state.value.step)

        viewModel.joinFamily()
        assertTrue("must not join before consent", families.redeemed.isEmpty())

        viewModel.onConsentChange(true)
        viewModel.joinFamily()

        assertEquals(listOf("uid-1" to "Rafi"), families.redeemed)
        assertEquals(AppState.Ready(user, "fam-1", UserRole.FAMILY_MEMBER), session.state.value)
    }

    @Test
    fun createFamily_validatesName_thenMakesGuardian() = runTest {
        val (viewModel, session) = setup()
        viewModel.choose(SetupStep.CREATE)
        viewModel.createFamily()
        assertTrue(viewModel.state.value.familyNameError)

        viewModel.onFamilyNameChange("Sobuj Family")
        viewModel.createFamily()

        assertEquals(listOf("Sobuj Family"), families.createdFamilies)
        assertEquals(AppState.Ready(user, "fam-1", UserRole.GUARDIAN), session.state.value)
    }

    @Test
    fun scannedQr_looksUpInvite() = runTest {
        val (viewModel, _) = setup()
        families.lookupResult = Result.success(FakeFamilyRepository.invite())
        viewModel.choose(SetupStep.JOIN)
        viewModel.onScanResult("SFG1:ABCD2345")

        assertEquals(listOf("ABCD2345"), families.lookedUp)
        assertEquals(SetupStep.CONSENT, viewModel.state.value.step)
    }
}
