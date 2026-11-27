package com.sobuj.familyguardian.feature.auth

import com.sobuj.familyguardian.core.model.AppError
import com.sobuj.familyguardian.core.model.AppException
import com.sobuj.familyguardian.testing.FakeAuthRepository
import com.sobuj.familyguardian.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val auth = FakeAuthRepository()
    private val viewModel = AuthViewModel(auth)

    @Test
    fun invalidEmail_isRejectedWithoutCallingFirebase() {
        viewModel.onEmailChange("not-an-email")
        viewModel.onPasswordChange("secret123")
        viewModel.submit()

        assertTrue(viewModel.state.value.emailError)
        assertTrue(auth.calls.isEmpty())
    }

    @Test
    fun register_requiresNameAndEightCharacterPassword() {
        viewModel.setMode(AuthMode.REGISTER)
        viewModel.onEmailChange("rafi@example.com")
        viewModel.onPasswordChange("short")
        viewModel.submit()

        val state = viewModel.state.value
        assertEquals(PasswordError.TOO_SHORT, state.passwordError)
        assertTrue(state.nameError)
        assertTrue(auth.calls.isEmpty())
    }

    @Test
    fun register_success_trimsInputAndClearsPassword() {
        viewModel.setMode(AuthMode.REGISTER)
        viewModel.onDisplayNameChange("  Rafi ")
        viewModel.onEmailChange(" rafi@example.com ")
        viewModel.onPasswordChange("longenough")
        viewModel.submit()

        assertEquals(listOf("register:rafi@example.com:Rafi"), auth.calls)
        assertEquals("", viewModel.state.value.password)
        assertFalse(viewModel.state.value.isSubmitting)
    }

    @Test
    fun signIn_failure_showsMappedError() {
        auth.nextResult = Result.failure(AppException(AppError.INVALID_CREDENTIALS))
        viewModel.onEmailChange("rafi@example.com")
        viewModel.onPasswordChange("wrongpass")
        viewModel.submit()

        assertEquals(AppError.INVALID_CREDENTIALS, viewModel.state.value.error)
        assertFalse(viewModel.state.value.isSubmitting)
    }

    @Test
    fun reset_doesNotRevealWhetherAccountExists() {
        auth.nextResult = Result.failure(AppException(AppError.INVALID_CREDENTIALS))
        viewModel.setMode(AuthMode.RESET)
        viewModel.onEmailChange("nobody@example.com")
        viewModel.submit()

        assertTrue(viewModel.state.value.resetSent)
        assertNull(viewModel.state.value.error)
    }
}
