package com.sobuj.familyguardian.feature.settings

import com.sobuj.familyguardian.core.data.firebase.FirebaseAvailability
import com.sobuj.familyguardian.core.model.AuthUser
import com.sobuj.familyguardian.core.model.Membership
import com.sobuj.familyguardian.core.model.ThemeMode
import com.sobuj.familyguardian.core.model.UserRole
import com.sobuj.familyguardian.core.session.SessionManager
import com.sobuj.familyguardian.testing.FakeAuthRepository
import com.sobuj.familyguardian.testing.FakeFamilyRepository
import com.sobuj.familyguardian.testing.FakeSettingsRepository
import com.sobuj.familyguardian.testing.MainDispatcherRule
import com.sobuj.familyguardian.testing.eagerScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val user = AuthUser("uid-1", "rafi@example.com", "Rafi")
    private val auth = FakeAuthRepository(initial = user)
    private val families = FakeFamilyRepository()

    private fun TestScope.viewModel(settings: FakeSettingsRepository = FakeSettingsRepository()): SettingsViewModel {
        val session = SessionManager(FirebaseAvailability(true), auth, families, eagerScope())
        val vm = SettingsViewModel(settings, session, auth, families)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.themeMode.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.account.collect {} }
        return vm
    }

    @Test
    fun initialState_reflectsStoredTheme() = runTest {
        val vm = viewModel(FakeSettingsRepository(initial = ThemeMode.DARK))
        assertEquals(ThemeMode.DARK, vm.themeMode.value)
    }

    @Test
    fun selectingTheme_persistsAndUpdatesState() = runTest {
        val settings = FakeSettingsRepository()
        val vm = viewModel(settings)

        vm.onThemeSelected(ThemeMode.AMOLED)

        assertEquals(ThemeMode.AMOLED, settings.current)
        assertEquals(ThemeMode.AMOLED, vm.themeMode.value)
    }

    @Test
    fun memberCanLeaveFamily() = runTest {
        families.memberships.value = mapOf("uid-1" to Membership.Linked("fam-1", UserRole.FAMILY_MEMBER))
        val vm = viewModel()
        assertEquals(UserRole.FAMILY_MEMBER, vm.account.value.role)

        vm.leaveFamily()

        assertEquals(listOf("uid-1"), families.left)
    }

    @Test
    fun guardianCannotLeaveOwnFamily() = runTest {
        families.memberships.value = mapOf("uid-1" to Membership.Linked("fam-1", UserRole.GUARDIAN))
        val vm = viewModel()

        vm.leaveFamily()

        assertTrue(families.left.isEmpty())
    }
}
