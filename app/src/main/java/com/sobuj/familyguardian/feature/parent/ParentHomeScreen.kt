package com.sobuj.familyguardian.feature.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.designsystem.component.EmptyStateCard
import com.sobuj.familyguardian.core.designsystem.component.PlannedTile
import com.sobuj.familyguardian.core.designsystem.component.PreviewModeBanner
import com.sobuj.familyguardian.core.designsystem.component.ScreenHeader
import com.sobuj.familyguardian.core.designsystem.component.SectionHeader
import com.sobuj.familyguardian.core.designsystem.theme.FamilyGuardianTheme

private const val TILES_PER_ROW = 3

@Composable
fun ParentHomeScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenHeader(
                title = stringResource(R.string.app_name),
                subtitle = stringResource(R.string.parent_home_subtitle),
            )
        }
        item { PreviewModeBanner() }
        item { SectionHeader(stringResource(R.string.section_family_overview)) }
        item {
            // No fabricated family members: real members appear after Phase 02 enrollment.
            EmptyStateCard(
                title = stringResource(R.string.family_empty_title),
                body = stringResource(R.string.family_empty_body),
            )
        }
        item { SectionHeader(stringResource(R.string.section_command_center)) }
        items(CommandCenterCatalog.items.chunked(TILES_PER_ROW)) { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { feature ->
                    PlannedTile(
                        titleRes = feature.titleRes,
                        phase = feature.phase,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                repeat(TILES_PER_ROW - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Preview
@Composable
private fun ParentHomeScreenPreview() {
    FamilyGuardianTheme { ParentHomeScreen() }
}
