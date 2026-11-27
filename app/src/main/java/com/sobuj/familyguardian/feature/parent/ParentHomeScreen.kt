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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.designsystem.component.PlannedTile
import com.sobuj.familyguardian.core.designsystem.component.ScreenHeader
import com.sobuj.familyguardian.core.designsystem.component.SectionHeader
import com.sobuj.familyguardian.core.model.FamilyMember
import com.sobuj.familyguardian.core.model.UserRole
import com.sobuj.familyguardian.feature.common.ErrorBanner
import com.sobuj.familyguardian.feature.family.InviteDialog
import com.sobuj.familyguardian.feature.family.MemberCard

private const val TILES_PER_ROW = 3

@Composable
fun ParentHomeScreen(
    modifier: Modifier = Modifier,
    viewModel: ParentHomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val invite by viewModel.invite.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    var pendingRemoval by remember { mutableStateOf<FamilyMember?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeader(
                title = state.familyName.ifBlank { stringResource(R.string.app_name) },
                subtitle = stringResource(R.string.parent_home_subtitle),
            )
        }
        error?.let { e -> item { ErrorBanner(error = e, onDismiss = viewModel::dismissError) } }

        item { SectionHeader(stringResource(R.string.family_members)) }
        items(state.members, key = { it.uid }) { member ->
            MemberCard(
                member = member,
                isCurrentUser = member.uid == state.currentUid,
                onRemove = if (member.role == UserRole.FAMILY_MEMBER) {
                    { pendingRemoval = member }
                } else {
                    null
                },
            )
        }
        item {
            Button(
                onClick = viewModel::createInvite,
                enabled = state.isLoaded,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            ) {
                Text(stringResource(R.string.invite_button))
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            SectionHeader(stringResource(R.string.section_command_center))
        }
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

    InviteDialog(state = invite, onDismiss = viewModel::dismissInvite)

    pendingRemoval?.let { member ->
        AlertDialog(
            onDismissRequest = { pendingRemoval = null },
            title = { Text(stringResource(R.string.remove_title, member.displayName)) },
            text = { Text(stringResource(R.string.remove_body)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeMember(member.uid)
                    pendingRemoval = null
                }) { Text(stringResource(R.string.confirm_remove)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingRemoval = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}
