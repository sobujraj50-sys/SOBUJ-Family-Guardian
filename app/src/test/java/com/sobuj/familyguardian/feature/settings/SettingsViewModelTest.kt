package com.sobuj.familyguardian.feature.settings

import com.sobuj.familyguardian.core.model.ThemeMode
import com.sobuj.familyguardian.testing.FakeSettingsRepository
import com.sobuj.familyguardian.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun initialState_reflectsStoredTheme() = runTest {
        val viewModel = SettingsViewModel(FakeSettingsRepository(initial = ThemeMode.DARK))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.themeMode.collect {} }

        assertEquals(ThemeMode.DARK, viewModel.themeMode.value)
    }

    @Test
    fun selectingTheme_persistsAndUpdatesState() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.themeMode.collect {} }

        viewModel.onThemeSelected(ThemeMode.AMOLED)

        assertEquals(ThemeMode.AMOLED, repository.current)
        assertEquals(ThemeMode.AMOLED, viewModel.themeMode.value)
    }
}
