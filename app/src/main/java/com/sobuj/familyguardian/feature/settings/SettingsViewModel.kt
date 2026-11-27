package com.sobuj.familyguardian.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sobuj.familyguardian.core.data.AuthRepository
import com.sobuj.familyguardian.core.data.FamilyRepository
import com.sobuj.familyguardian.core.data.SettingsRepository
import com.sobuj.familyguardian.core.model.AppError
import com.sobuj.familyguardian.core.model.ThemeMode
import com.sobuj.familyguardian.core.model.UserRole
import com.sobuj.familyguardian.core.model.appError
import com.sobuj.familyguardian.core.session.AppState
import com.sobuj.familyguardian.core.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AccountUiState(
    val email: String = "",
    val role: UserRole? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val session: SessionManager,
    private val authRepository: AuthRepository,
    private val families: FamilyRepository,
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = settingsRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.SYSTEM)

    val account: StateFlow<AccountUiState> = session.state
        .map { state ->
            (state as? AppState.Ready)?.let { AccountUiState(it.user.email.orEmpty(), it.role) } ?: AccountUiState()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountUiState())

    private val _error = MutableStateFlow<AppError?>(null)
    val error: StateFlow<AppError?> = _error.asStateFlow()

    fun onThemeSelected(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun signOut() = authRepository.signOut()

    /** Only family members can leave; the guardian owns the family. */
    fun leaveFamily() {
        val ready = session.state.value as? AppState.Ready ?: return
        if (ready.role != UserRole.FAMILY_MEMBER) return
        viewModelScope.launch {
            families.leaveFamily(ready.familyId, ready.user.uid).onFailure { _error.value = it.appError }
        }
    }

    fun dismissError() {
        _error.value = null
    }
}
