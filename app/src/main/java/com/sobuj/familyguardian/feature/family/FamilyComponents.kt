package com.sobuj.familyguardian.feature.family

import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sobuj.familyguardian.R
import com.sobuj.familyguardian.core.model.FamilyMember
import com.sobuj.familyguardian.core.model.Invite
import com.sobuj.familyguardian.core.model.InviteCode
import com.sobuj.familyguardian.feature.common.labelRes
import com.sobuj.familyguardian.feature.common.messageRes
import com.sobuj.familyguardian.feature.parent.InviteUiState
import java.util.Date

@Composable
fun MemberCard(
    member: FamilyMember,
    isCurrentUser: Boolean,
    onRemove: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(member.displayName, style = MaterialTheme.typography.titleMedium)
                    if (isCurrentUser) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ) {
                            Text(
                                stringResource(R.string.member_you),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    stringResource(member.role.labelRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (onRemove != null) {
                TextButton(onClick = onRemove) { Text(stringResource(R.string.member_remove)) }
            }
        }
    }
}

@Composable
fun InviteDialog(state: InviteUiState, onDismiss: () -> Unit) {
    if (state == InviteUiState.Hidden) return
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.invite_title)) },
        text = {
            when (state) {
                InviteUiState.Creating -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is InviteUiState.Failed -> Text(stringResource(state.error.messageRes()))
                is InviteUiState.Shown -> InviteDetails(state.invite)
                InviteUiState.Hidden -> Unit
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.invite_close)) }
        },
        dismissButton = if (state is InviteUiState.Shown) {
            @Composable {
                TextButton(onClick = { shareInvite(context, state.invite) }) {
                    Text(stringResource(R.string.invite_share))
                }
            }
        } else {
            null
        },
    )
}

@Composable
private fun InviteDetails(invite: Invite) {
    val context = LocalContext.current
    val qr = remember(invite.code) { generateQrBitmap(InviteCode.toQrPayload(invite.code)) }
    val expiry = remember(invite.expiresAt) { formatDateTime(context, invite.expiresAt) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Image(
            bitmap = qr,
            contentDescription = stringResource(R.string.invite_qr_desc),
            modifier = Modifier.size(220.dp),
        )
        Text(
            InviteCode.format(invite.code),
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = FontFamily.Monospace,
        )
        Text(
            stringResource(R.string.invite_expires, expiry),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            stringResource(R.string.invite_body),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

private fun formatDateTime(context: Context, millis: Long): String {
    val date = Date(millis)
    return "${DateFormat.getMediumDateFormat(context).format(date)} ${DateFormat.getTimeFormat(context).format(date)}"
}

private fun shareInvite(context: Context, invite: Invite) {
    val text = context.getString(R.string.invite_share_text, invite.familyName, InviteCode.format(invite.code))
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, null))
}
