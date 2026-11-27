package com.sobuj.familyguardian.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sobuj.familyguardian.core.model.UserRole
import com.sobuj.familyguardian.feature.member.MemberShell
import com.sobuj.familyguardian.feature.onboarding.RolePreviewScreen
import com.sobuj.familyguardian.feature.parent.ParentShell

/**
 * App root. In Phase 01 the role is a development preview held in memory only.
 * Phase 02 replaces this with authenticated, server-validated family enrollment.
 */
@Composable
fun GuardianRoot() {
    var previewRole by rememberSaveable { mutableStateOf<UserRole?>(null) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (previewRole) {
            null -> RolePreviewScreen(onRoleSelected = { previewRole = it })
            UserRole.GUARDIAN -> ParentShell(onExitPreview = { previewRole = null })
            UserRole.FAMILY_MEMBER -> MemberShell(onExitPreview = { previewRole = null })
        }
    }
}
