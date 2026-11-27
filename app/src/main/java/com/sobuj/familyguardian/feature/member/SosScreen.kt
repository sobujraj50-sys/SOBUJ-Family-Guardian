package com.sobuj.familyguardian.feature.member

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.common.EMERGENCY_NUMBER_BD
import com.sobuj.familyguardian.core.common.openEmergencyDialer
import com.sobuj.familyguardian.core.designsystem.component.StatusCard
import com.sobuj.familyguardian.core.designsystem.component.StatusTone
import com.sobuj.familyguardian.core.designsystem.theme.GuardianTheme

/**
 * Phase 01 emergency screen. The 999 button is real (opens the system dialer).
 * Guardian SOS alerts are clearly labeled as planned for Phase 07.
 */
@Composable
fun SosScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val extended = GuardianTheme.extendedColors
    var dialerUnavailable by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.sos_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = { dialerUnavailable = !context.openEmergencyDialer(EMERGENCY_NUMBER_BD) },
            modifier = Modifier.size(200.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = extended.emergency,
                contentColor = extended.onEmergency,
            ),
        ) {
            Text(
                text = stringResource(R.string.sos_call_999),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = stringResource(R.string.sos_body),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        if (dialerUnavailable) {
            StatusCard(
                title = stringResource(R.string.sos_no_dialer_title),
                body = stringResource(R.string.sos_no_dialer_body),
                tone = StatusTone.EMERGENCY,
            )
        }
        StatusCard(
            title = stringResource(R.string.planned_label),
            body = stringResource(R.string.sos_guardian_planned),
            tone = StatusTone.INFO,
        )
    }
}
