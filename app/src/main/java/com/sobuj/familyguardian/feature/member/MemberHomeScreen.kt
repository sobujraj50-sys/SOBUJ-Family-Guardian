package com.sobuj.familyguardian.feature.member

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.designsystem.component.ScreenHeader
import com.sobuj.familyguardian.core.designsystem.component.StatusCard
import com.sobuj.familyguardian.core.designsystem.component.StatusTone
import com.sobuj.familyguardian.core.designsystem.theme.GuardianTheme

@Composable
fun MemberHomeScreen(
    onOpenSos: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MemberHomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val extended = GuardianTheme.extendedColors

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.member_home_title),
            subtitle = stringResource(R.string.app_tagline),
        )
        // Transparency first: the family member always sees what is shared and with whom.
        StatusCard(
            title = stringResource(R.string.member_linked_title, state.familyName),
            body = stringResource(R.string.member_shared_body),
            tone = StatusTone.SUCCESS,
        )
        if (state.guardianNames.isNotEmpty()) {
            StatusCard(
                title = stringResource(R.string.member_guardians),
                body = state.guardianNames.joinToString(", "),
                tone = StatusTone.INFO,
            )
        }
        Button(
            onClick = onOpenSos,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = extended.emergency,
                contentColor = extended.onEmergency,
            ),
        ) {
            Text(stringResource(R.string.member_open_sos))
        }
    }
}
