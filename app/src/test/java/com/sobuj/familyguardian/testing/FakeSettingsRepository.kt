package com.sobuj.familyguardian.testing

import com.sobuj.familyguardian.core.data.SettingsRepository
import com.sobuj.familyguardian.core.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** In-memory test double. Test code only — never used in the app. */
class FakeSettingsRepository(initial: ThemeMode = ThemeMode.SYSTEM) : SettingsRepository {
    private val state = MutableStateFlow(initial)

    override val themeMode: StateFlow<ThemeMode> = state

    val current: ThemeMode get() = state.value

    override suspend fun setThemeMode(mode: ThemeMode) {
        state.value = mode
    }
}
