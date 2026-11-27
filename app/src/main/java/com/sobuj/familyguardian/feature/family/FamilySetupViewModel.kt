package com.sobuj.familyguardian.feature.family

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sobuj.familyguardian.core.data.AuthRepository
import com.sobuj.familyguardian.core.data.FamilyRepository
import com.sobuj.familyguardian.core.model.AppError
import com.sobuj.familyguardian.core.model.AuthUser
import com.sobuj.familyguardian.core.model.Invite
import com.sobuj.familyguardian.core.model.InviteCode
import com.sobuj.familyguardian.core.model.Validation
import com.sobuj.familyguardian.core.model.appError
import com.sobuj.familyguardian.core.session.AppState
import com.sobuj.familyguardian.core.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SetupStep { CHOOSE, CREATE, JOIN, CONSENT }

data class FamilySetupUiState(
    val step: SetupStep = SetupStep.CHOOSE,
    val familyName: String = "",
    val displayName: String = "",
    val code: String = "",
    val invite: Invite? = null,
    val consentAccepted: Boolean = false,
    val familyNameError: Boolean = false,
    val displayNameError: Boolean = false,
    val codeError: Boolean = false,
    val scanUnavailable: Boolean = false,
    val isWorking: Boolean = false,
    val error: AppError? = null,
)

@HiltViewModel
class FamilySetupViewModel @Inject constructor(
    private val session: SessionManager,
    private val families: FamilyRepository,
    private val auth: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(FamilySetupUiState())
    val state: StateFlow<FamilySetupUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val name = session.state.filterIsInstance<AppState.NeedsFamily>().first().user.displayName
            if (!name.isNullOrBlank()) {
                _state.update { if (it.displayName.isBlank()) it.copy(displayName = name) else it }
            }
        }
    }

    fun choose(step: SetupStep) = _state.update { it.copy(step = step, error = null) }

    fun back() = _state.update {
        val previous = when (it.step) {
            SetupStep.CONSENT -> SetupStep.JOIN
            else -> SetupStep.CHOOSE
        }
        it.copy(step = previous, error = null, invite = if (previous == SetupStep.JOIN) null else it.invite)
    }

    fun onFamilyNameChange(value: String) = _state.update {
        it.copy(familyName = value.take(Validation.MAX_FAMILY_NAME_LENGTH), familyNameError = false, error = null)
    }

    fun onDisplayNameChange(value: String) = _state.update {
        it.copy(displayName = value.take(Validation.MAX_NAME_LENGTH), displayNameError = false, error = null)
    }

    fun onCodeChange(value: String) = _state.update {
        it.copy(code = InviteCode.normalize(value).take(InviteCode.LENGTH), codeError = false, error = null)
    }

    fun onConsentChange(accepted: Boolean) = _state.update { it.copy(consentAccepted = accepted) }

    fun onScanResult(text: String?) {
        if (text == null) return
        val code = InviteCode.fromScannedText(text)
        if (code == null) {
            _state.update { it.copy(codeError = true) }
        } else {
            _state.update { it.copy(code = code, codeError = false, scanUnavailable = false) }
            lookupInvite()
        }
    }

    fun onScanUnavailable() = _state.update { it.copy(scanUnavailable = true) }

    fun dismissError() = _state.update { it.copy(error = null) }

    fun lookupInvite() {
        val current = _state.value
        if (current.isWorking) return
        if (!InviteCode.isValid(current.code)) {
            _state.update { it.copy(codeError = true) }
            return
        }
        _state.update { it.copy(isWorking = true, error = null) }
        viewModelScope.launch {
            val result = families.lookupInvite(current.code)
            _state.update { state ->
                result.fold(
                    onSuccess = { invite ->
                        state.copy(
                            isWorking = false,
                            step = SetupStep.CONSENT,
                            invite = invite,
                            consentAccepted = false,
                        )
                    },
                    onFailure = { e -> state.copy(isWorking = false, error = e.appError) },
                )
            }
        }
    }

    fun joinFamily() {
        val current = _state.value
        val invite = current.invite ?: return
        val user = currentUser() ?: return
        if (current.isWorking || !current.consentAccepted) return
        if (!Validation.isValidName(current.displayName)) {
            _state.update { it.copy(displayNameError = true) }
            return
        }
        _state.update { it.copy(isWorking = true, error = null) }
        viewModelScope.launch {
            val result = families.redeemInvite(invite, user.uid, current.displayName.trim())
            // On success the session switches to the family screens automatically.
            _state.update { it.copy(isWorking = false, error = result.exceptionOrNull()?.appError) }
        }
    }

    fun createFamily() {
        val current = _state.value
        val user = currentUser() ?: return
        if (current.isWorking) return
        val familyOk = Validation.isValidFamilyName(current.familyName)
        val nameOk = Validation.isValidName(current.displayName)
        if (!familyOk || !nameOk) {
            _state.update { it.copy(familyNameError = !familyOk, displayNameError = !nameOk) }
            return
        }
        _state.update { it.copy(isWorking = true, error = null) }
        viewModelScope.launch {
            val result = families.createFamily(user.uid, current.familyName.trim(), current.displayName.trim())
            _state.update { it.copy(isWorking = false, error = result.exceptionOrNull()?.appError) }
        }
    }

    fun signOut() = auth.signOut()

    private fun currentUser(): AuthUser? = (session.state.value as? AppState.NeedsFamily)?.user
}
