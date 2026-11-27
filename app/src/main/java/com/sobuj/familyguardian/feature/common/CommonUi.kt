package com.sobuj.familyguardian.feature.common

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.common.openEmergencyDialer
import com.sobuj.familyguardian.core.designsystem.theme.GuardianTheme
import com.sobuj.familyguardian.core.model.AppError
import com.sobuj.familyguardian.core.model.UserRole

@StringRes
fun AppError.messageRes(): Int = when (this) {
    AppError.NETWORK -> R.string.error_network
    AppError.INVALID_CREDENTIALS -> R.string.error_invalid_credentials
    AppError.EMAIL_IN_USE -> R.string.error_email_in_use
    AppError.WEAK_PASSWORD -> R.string.error_weak_password
    AppError.TOO_MANY_REQUESTS -> R.string.error_too_many_requests
    AppError.PERMISSION_DENIED -> R.string.error_permission_denied
    AppError.INVITE_NOT_FOUND -> R.string.error_invite_not_found
    AppError.INVITE_EXPIRED -> R.string.error_invite_expired
    AppError.INVITE_USED -> R.string.error_invite_used
    AppError.FIREBASE_NOT_CONFIGURED -> R.string.error_firebase_not_configured
    AppError.UNKNOWN -> R.string.error_unknown
}

@StringRes
fun UserRole.labelRes(): Int = when (this) {
    UserRole.GUARDIAN -> R.string.role_guardian
    UserRole.FAMILY_MEMBER -> R.string.role_member
}

/** Emergency calling stays reachable on every screen, including before sign-in. */
@Composable
fun EmergencyCallButton(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val extended = GuardianTheme.extendedColors
    OutlinedButton(
        onClick = {
            if (!context.openEmergencyDialer()) {
                Toast.makeText(context, R.string.sos_no_dialer_body, Toast.LENGTH_LONG).show()
            }
        },
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = extended.emergency),
        border = BorderStroke(1.dp, extended.emergency),
    ) {
        Text(stringResource(R.string.emergency_call))
    }
}

@Composable
fun ErrorBanner(error: AppError, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val extended = GuardianTheme.extendedColors
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = extended.emergencyContainer,
            contentColor = extended.onEmergencyContainer,
        ),
    ) {
        Column(Modifier.padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 4.dp)) {
            Text(stringResource(error.messageRes()), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.ok), color = LocalContentColor.current)
            }
        }
    }
}

@Composable
fun ButtonProgress() {
    CircularProgressIndicator(
        modifier = Modifier.size(20.dp),
        strokeWidth = 2.dp,
        color = LocalContentColor.current,
    )
}

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator()
            Text(stringResource(R.string.loading), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
