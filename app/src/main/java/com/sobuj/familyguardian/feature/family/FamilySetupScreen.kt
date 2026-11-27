package com.sobuj.familyguardian.feature.family

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.designsystem.component.ScreenHeader
import com.sobuj.familyguardian.core.designsystem.component.StatusCard
import com.sobuj.familyguardian.core.designsystem.component.StatusTone
import com.sobuj.familyguardian.core.model.Invite
import com.sobuj.familyguardian.core.model.InviteCode
import com.sobuj.familyguardian.core.model.UserRole
import com.sobuj.familyguardian.feature.common.ButtonProgress
import com.sobuj.familyguardian.feature.common.EmergencyCallButton
import com.sobuj.familyguardian.feature.common.ErrorBanner

@Composable
fun FamilySetupScreen(viewModel: FamilySetupViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = state.step != SetupStep.CHOOSE) { viewModel.back() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.setup_title),
            subtitle = stringResource(R.string.app_name),
        )

        state.error?.let { ErrorBanner(error = it, onDismiss = viewModel::dismissError) }

        when (state.step) {
            SetupStep.CHOOSE -> ChooseStep(
                onCreate = { viewModel.choose(SetupStep.CREATE) },
                onJoin = { viewModel.choose(SetupStep.JOIN) },
            )
            SetupStep.CREATE -> CreateStep(
                state = state,
                onFamilyNameChange = viewModel::onFamilyNameChange,
                onDisplayNameChange = viewModel::onDisplayNameChange,
                onCreate = viewModel::createFamily,
            )
            SetupStep.JOIN -> JoinStep(
                state = state,
                onCodeChange = viewModel::onCodeChange,
                onScan = {
                    startQrScan(
                        context = context,
                        onResult = viewModel::onScanResult,
                        onUnavailable = viewModel::onScanUnavailable,
                    )
                },
                onContinue = viewModel::lookupInvite,
            )
            SetupStep.CONSENT -> state.invite?.let { invite ->
                ConsentStep(
                    state = state,
                    invite = invite,
                    onDisplayNameChange = viewModel::onDisplayNameChange,
                    onConsentChange = viewModel::onConsentChange,
                    onJoin = viewModel::joinFamily,
                )
            }
        }

        if (state.step == SetupStep.CHOOSE) {
            TextButton(onClick = viewModel::signOut) { Text(stringResource(R.string.setup_sign_out)) }
        } else {
            TextButton(onClick = viewModel::back, enabled = !state.isWorking) {
                Text(stringResource(R.string.setup_back))
            }
        }

        Spacer(Modifier.height(8.dp))
        EmergencyCallButton()
    }
}

@Composable
private fun ChooseStep(onCreate: () -> Unit, onJoin: () -> Unit) {
    ChoiceCard(
        title = stringResource(R.string.setup_create_title),
        body = stringResource(R.string.setup_create_desc),
        onClick = onCreate,
    )
    ChoiceCard(
        title = stringResource(R.string.setup_join_title),
        body = stringResource(R.string.setup_join_desc),
        onClick = onJoin,
    )
}

@Composable
private fun ChoiceCard(title: String, body: String, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NameField(
    value: String,
    isError: Boolean,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(R.string.auth_display_name)) },
        isError = isError,
        supportingText = if (isError) {
            @Composable { Text(stringResource(R.string.error_name_required)) }
        } else {
            null
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun CreateStep(
    state: FamilySetupUiState,
    onFamilyNameChange: (String) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onCreate: () -> Unit,
) {
    Text(stringResource(R.string.setup_create_title), style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(
        value = state.familyName,
        onValueChange = onFamilyNameChange,
        label = { Text(stringResource(R.string.setup_family_name)) },
        isError = state.familyNameError,
        supportingText = if (state.familyNameError) {
            @Composable { Text(stringResource(R.string.error_family_name_required)) }
        } else {
            null
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth(),
    )
    NameField(state.displayName, state.displayNameError, onDisplayNameChange)
    Button(
        onClick = onCreate,
        enabled = !state.isWorking,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
    ) {
        if (state.isWorking) ButtonProgress() else Text(stringResource(R.string.setup_create_button))
    }
}

@Composable
private fun JoinStep(
    state: FamilySetupUiState,
    onCodeChange: (String) -> Unit,
    onScan: () -> Unit,
    onContinue: () -> Unit,
) {
    Text(stringResource(R.string.setup_join_title), style = MaterialTheme.typography.titleLarge)
    OutlinedButton(onClick = onScan, enabled = !state.isWorking, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.setup_scan))
    }
    if (state.scanUnavailable) {
        Text(
            stringResource(R.string.error_scan_failed),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
    }
    OutlinedTextField(
        value = state.code,
        onValueChange = onCodeChange,
        label = { Text(stringResource(R.string.setup_code)) },
        isError = state.codeError,
        supportingText = if (state.codeError) {
            @Composable { Text(stringResource(R.string.error_code_invalid)) }
        } else {
            null
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            imeAction = ImeAction.Done,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
    Button(
        onClick = onContinue,
        enabled = !state.isWorking,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
    ) {
        if (state.isWorking) ButtonProgress() else Text(stringResource(R.string.setup_continue))
    }
}

/** Plain-language consent shown on the family member device before joining. */
@Composable
private fun ConsentStep(
    state: FamilySetupUiState,
    invite: Invite,
    onDisplayNameChange: (String) -> Unit,
    onConsentChange: (Boolean) -> Unit,
    onJoin: () -> Unit,
) {
    Text(stringResource(R.string.consent_title), style = MaterialTheme.typography.titleLarge)
    Text(
        stringResource(
            R.string.consent_invited_by,
            invite.createdByName.ifBlank { stringResource(R.string.role_guardian) },
            invite.familyName,
        ),
        style = MaterialTheme.typography.bodyLarge,
    )
    Text(
        stringResource(R.string.consent_code_label, InviteCode.format(invite.code)),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    if (invite.role == UserRole.FAMILY_MEMBER) {
        StatusCard(
            title = stringResource(R.string.consent_shared_title),
            body = stringResource(R.string.consent_shared_body),
            tone = StatusTone.INFO,
        )
        StatusCard(
            title = stringResource(R.string.consent_not_shared_title),
            body = stringResource(R.string.consent_not_shared_body),
            tone = StatusTone.SUCCESS,
        )
        OutlinedCard(Modifier.fillMaxWidth()) {
            Text(
                stringResource(R.string.consent_later_body),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
            )
        }
    }

    NameField(state.displayName, state.displayNameError, onDisplayNameChange)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = state.consentAccepted,
                onValueChange = onConsentChange,
                role = Role.Checkbox,
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = state.consentAccepted, onCheckedChange = null)
        Spacer(Modifier.width(12.dp))
        Text(stringResource(R.string.consent_checkbox), style = MaterialTheme.typography.bodyMedium)
    }

    Button(
        onClick = onJoin,
        enabled = state.consentAccepted && !state.isWorking,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
    ) {
        if (state.isWorking) ButtonProgress() else Text(stringResource(R.string.consent_join))
    }
}
