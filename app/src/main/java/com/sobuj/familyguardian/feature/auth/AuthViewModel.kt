package com.sobuj.familyguardian.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sobuj.familyguardian.core.data.AuthRepository
import com.sobuj.familyguardian.core.model.AppError
import com.sobuj.familyguardian.core.model.Validation
import com.sobuj.familyguardian.core.model.appError
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode { SIGN_IN, REGISTER, RESET }

enum class PasswordError { REQUIRED, TOO_SHORT }

data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
    val emailError: Boolean = false,
    val passwordError: PasswordError? = null,
    val nameError: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: AppError? = null,
    val resetSent: Boolean = false,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun setMode(mode: AuthMode) = _state.update { AuthUiState(mode = mode, email = it.email) }

    fun onEmailChange(value: String) = _state.update {
        it.copy(email = value, emailError = false, error = null, resetSent = false)
    }

    fun onPasswordChange(value: String) = _state.update {
        it.copy(password = value, passwordError = null, error = null)
    }

    fun onDisplayNameChange(value: String) = _state.update {
        it.copy(displayName = value.take(Validation.MAX_NAME_LENGTH), nameError = false, error = null)
    }

    fun submit() {
        val current = _state.value
        if (current.isSubmitting) return

        val email = current.email.trim()
        val emailOk = Validation.isValidEmail(email)
        val passwordError = when (current.mode) {
            AuthMode.RESET -> null
            AuthMode.SIGN_IN -> if (current.password.isEmpty()) PasswordError.REQUIRED else null
            AuthMode.REGISTER ->
                if (current.password.length < Validation.MIN_PASSWORD_LENGTH) PasswordError.TOO_SHORT else null
        }
        val nameOk = current.mode != AuthMode.REGISTER || Validation.isValidName(current.displayName)

        if (!emailOk || passwordError != null || !nameOk) {
            _state.update {
                it.copy(emailError = !emailOk, passwordError = passwordError, nameError = !nameOk)
            }
            return
        }

        _state.update { it.copy(isSubmitting = true, error = null, resetSent = false) }
        viewModelScope.launch {
            val result = when (current.mode) {
                AuthMode.SIGN_IN -> authRepository.signIn(email, current.password)
                AuthMode.REGISTER ->
                    authRepository.register(email, current.password, current.displayName.trim())
                AuthMode.RESET -> authRepository.sendPasswordReset(email)
            }
            _state.update { state ->
                val error = result.exceptionOrNull()?.appError
                when {
                    error == null -> state.copy(
                        isSubmitting = false,
                        password = "",
                        resetSent = current.mode == AuthMode.RESET,
                    )
                    // Do not reveal whether an account exists for this email.
                    current.mode == AuthMode.RESET && error == AppError.INVALID_CREDENTIALS ->
                        state.copy(isSubmitting = false, resetSent = true)
                    else -> state.copy(isSubmitting = false, error = error)
                }
            }
        }
    }
}
