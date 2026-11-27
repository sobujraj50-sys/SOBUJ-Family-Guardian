package com.sobuj.familyguardian.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.designsystem.theme.FamilyGuardianTheme
import com.sobuj.familyguardian.core.designsystem.theme.GuardianTheme

enum class StatusTone { INFO, SUCCESS, WARNING, EMERGENCY }

@Composable
fun ScreenHeader(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    )
}

@Composable
fun StatusCard(
    title: String,
    body: String,
    tone: StatusTone,
    modifier: Modifier = Modifier,
) {
    val extended = GuardianTheme.extendedColors
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when (tone) {
        StatusTone.INFO -> scheme.secondaryContainer to scheme.onSecondaryContainer
        StatusTone.SUCCESS -> scheme.primaryContainer to scheme.onPrimaryContainer
        StatusTone.WARNING -> extended.warningContainer to extended.onWarningContainer
        StatusTone.EMERGENCY -> extended.emergencyContainer to extended.onEmergencyContainer
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun EmptyStateCard(title: String, body: String, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Always-visible marker that the app is in development preview with no real data. */
@Composable
fun PreviewModeBanner(modifier: Modifier = Modifier) {
    val extended = GuardianTheme.extendedColors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = extended.warningContainer,
        contentColor = extended.onWarningContainer,
    ) {
        Text(
            text = stringResource(R.string.preview_banner),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

@Composable
fun PhaseBadge(phase: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(
            text = stringResource(R.string.planned_phase_format, phase),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

/**
 * Non-interactive tile for a feature that is not built yet.
 * Deliberately not clickable: the app has no buttons that do nothing.
 */
@Composable
fun PlannedTile(@StringRes titleRes: Int, phase: Int, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            PhaseBadge(phase)
        }
    }
}

@Preview(name = "Components — preview data only")
@Composable
private fun ComponentsPreview() {
    FamilyGuardianTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PreviewModeBanner()
            StatusCard(title = "Preview title", body = "Preview body text", tone = StatusTone.INFO)
            StatusCard(title = "Preview warning", body = "Preview body text", tone = StatusTone.WARNING)
            PlannedTile(titleRes = R.string.feature_live_map, phase = 3)
        }
    }
}
