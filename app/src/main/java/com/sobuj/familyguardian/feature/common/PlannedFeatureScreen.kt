package com.sobuj.familyguardian.feature.common

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.designsystem.component.EmptyStateCard
import com.sobuj.familyguardian.core.designsystem.component.PhaseBadge

/** Honest placeholder for a destination whose engine is scheduled for a later phase. */
@Composable
fun PlannedFeatureScreen(
    @StringRes titleRes: Int,
    @StringRes bodyRes: Int,
    phase: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = stringResource(titleRes), style = MaterialTheme.typography.headlineSmall)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.planned_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            PhaseBadge(phase)
        }
        EmptyStateCard(
            title = stringResource(R.string.planned_not_available_title),
            body = stringResource(bodyRes),
        )
    }
}
