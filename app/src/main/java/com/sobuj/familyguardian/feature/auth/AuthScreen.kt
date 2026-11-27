package com.sobuj.familyguardian.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.designsystem.component.ScreenHeader
import com.sobuj.familyguardian.core.designsystem.component.StatusCard
import com.sobuj.familyguardian.core.designsystem.component.StatusTone
import com.sobuj.familyguardian.core.designsystem.theme.FamilyGuardianTheme
import com.sobuj.familyguardian.feature.common.ButtonProgress
import com.sobuj.familyguardian.feature.common.EmergencyCallButton
import com.sobuj.familyguardian.feature.common.messageRes

@Composable
fun AuthScreen(viewModel: AuthViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AuthContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onDisplayNameChange = viewModel::onDisplayNameChange,
        onModeChange = viewModel::setMode,
        onSubmit = viewModel::submit,
    )
}

@Composable
internal fun AuthContent(
    state: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onModeChange: (AuthMode) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val titleRes = when (state.mode) {
        AuthMode.SIGN_IN -> R.string.auth_title_sign_in
        AuthMode.REGISTER -> R.string.auth_title_register
        AuthMode.RESET -> R.string.auth_title_reset
    }
    val submitRes = when (state.mode) {
        AuthMode.SIGN_IN -> R.string.auth_submit_sign_in
        AuthMode.REGISTER -> R.string.auth_submit_register
        AuthMode.RESET -> R.string.auth_submit_reset
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.app_name),
            subtitle = stringResource(R.string.app_tagline),
        )
        Spacer(Modifier.height(4.dp))
        Text(stringResource(titleRes), style = MaterialTheme.typography.titleLarge)

        if (state.mode == AuthMode.REGISTER) {
            OutlinedTextField(
                value = state.displayName,
                onValueChange = onDisplayNameChange,
                label = { Text(stringResource(R.string.auth_display_name)) },
                isError = state.nameError,
                supportingText = if (state.nameError) {
                    @Composable { Text(stringResource(R.string.error_name_required)) }
                } else {
                    null
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth().testTag("auth_name"),
            )
        }

        OutlinedTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = { Text(stringResource(R.string.auth_email)) },
            isError = state.emailError,
            supportingText = if (state.emailError) {
                @Composable { Text(stringResource(R.string.error_email_invalid)) }
            } else {
                null
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().testTag("auth_email"),
        )

        if (state.mode != AuthMode.RESET) {
            val passwordSupport = when (state.passwordError) {
                PasswordError.REQUIRED -> R.string.error_password_required
                PasswordError.TOO_SHORT -> R.string.error_password_short
                null -> if (state.mode == AuthMode.REGISTER) R.string.auth_password_hint else null
            }
            OutlinedTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = { Text(stringResource(R.string.auth_password)) },
                isError = state.passwordError != null,
                supportingText = passwordSupport?.let { res -> @Composable { Text(stringResource(res)) } },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth().testTag("auth_password"),
            )
        }

        state.error?.let { error ->
            Text(
                text = stringResource(error.messageRes()),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        if (state.mode == AuthMode.RESET && state.resetSent) {
            StatusCard(
                title = stringResource(R.string.auth_title_reset),
                body = stringResource(R.string.auth_reset_sent),
                tone = StatusTone.SUCCESS,
            )
        }

        Button(
            onClick = onSubmit,
            enabled = !state.isSubmitting,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("auth_submit"),
        ) {
            if (state.isSubmitting) ButtonProgress() else Text(stringResource(submitRes))
        }

        when (state.mode) {
            AuthMode.SIGN_IN -> {
                TextButton(onClick = { onModeChange(AuthMode.REGISTER) }) {
                    Text(stringResource(R.string.auth_to_register))
                }
                TextButton(onClick = { onModeChange(AuthMode.RESET) }) {
                    Text(stringResource(R.string.auth_to_reset))
                }
            }
            AuthMode.REGISTER, AuthMode.RESET -> {
                TextButton(onClick = { onModeChange(AuthMode.SIGN_IN) }) {
                    Text(stringResource(R.string.auth_to_sign_in))
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        EmergencyCallButton()
    }
}

@Preview
@Composable
private fun AuthContentPreview() {
    FamilyGuardianTheme {
        AuthContent(AuthUiState(mode = AuthMode.REGISTER), {}, {}, {}, {}, {})
    }
}
