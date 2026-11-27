package com.sobuj.familyguardian.feature.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sobuj.familyguardian.BuildConfig
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.designsystem.component.SectionHeader
import com.sobuj.familyguardian.core.model.AppError
import com.sobuj.familyguardian.core.model.ThemeMode
import com.sobuj.familyguardian.core.model.UserRole
import com.sobuj.familyguardian.feature.common.ErrorBanner
import com.sobuj.familyguardian.feature.common.labelRes

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val account by viewModel.account.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    SettingsContent(
        themeMode = themeMode,
        account = account,
        error = error,
        onThemeSelected = viewModel::onThemeSelected,
        onSignOut = viewModel::signOut,
        onLeaveFamily = viewModel::leaveFamily,
        onDismissError = viewModel::dismissError,
        modifier = modifier,
    )
}

@Composable
internal fun SettingsContent(
    themeMode: ThemeMode,
    account: AccountUiState,
    error: AppError?,
    onThemeSelected: (ThemeMode) -> Unit,
    onSignOut: () -> Unit,
    onLeaveFamily: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var confirmLeave by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineSmall,
        )

        error?.let { ErrorBanner(error = it, onDismiss = onDismissError) }

        SectionHeader(stringResource(R.string.settings_account))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.settings_signed_in_as, account.email),
                    style = MaterialTheme.typography.bodyMedium,
                )
                account.role?.let { role ->
                    Text(
                        text = stringResource(role.labelRes()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedButton(onClick = onSignOut) { Text(stringResource(R.string.settings_sign_out)) }
                if (account.role == UserRole.FAMILY_MEMBER) {
                    TextButton(onClick = { confirmLeave = true }) {
                        Text(
                            stringResource(R.string.settings_leave_family),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }

        SectionHeader(stringResource(R.string.settings_theme))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.selectableGroup()) {
                ThemeMode.entries.forEach { mode ->
                    val selected = mode == themeMode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = selected,
                                onClick = { onThemeSelected(mode) },
                                role = Role.RadioButton,
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(mode.labelRes()),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        }

        SectionHeader(stringResource(R.string.settings_language))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Text(
                        text = stringResource(R.string.settings_language_body_system),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(onClick = { openAppLanguageSettings(context) }) {
                        Text(stringResource(R.string.settings_language_open))
                    }
                } else {
                    Text(
                        text = stringResource(R.string.settings_language_body_device),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        SectionHeader(stringResource(R.string.settings_about))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.settings_version_format, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text(stringResource(R.string.leave_title)) },
            text = { Text(stringResource(R.string.leave_body)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmLeave = false
                    onLeaveFamily()
                }) { Text(stringResource(R.string.confirm_leave)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmLeave = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@StringRes
private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
    ThemeMode.AMOLED -> R.string.theme_amoled
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun openAppLanguageSettings(context: Context) {
    val packageUri = Uri.fromParts("package", context.packageName, null)
    try {
        context.startActivity(Intent(Settings.ACTION_APP_LOCALE_SETTINGS, packageUri))
    } catch (e: ActivityNotFoundException) {
        // Some OEM builds lack the per-app language screen; fall back to app details.
        runCatching {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri))
        }
    }
}
