package com.sobuj.familyguardian.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sobuj.familyguardian.core.model.UserRole
import com.sobuj.familyguardian.core.session.AppState
import com.sobuj.familyguardian.core.session.SessionManager
import com.sobuj.familyguardian.feature.auth.AuthScreen
import com.sobuj.familyguardian.feature.common.FirebaseSetupRequiredScreen
import com.sobuj.familyguardian.feature.common.LoadingScreen
import com.sobuj.familyguardian.feature.family.FamilySetupScreen
import com.sobuj.familyguardian.feature.member.MemberShell
import com.sobuj.familyguardian.feature.parent.ParentShell
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class AppViewModel @Inject constructor(sessionManager: SessionManager) : ViewModel() {
    val state: StateFlow<AppState> = sessionManager.state
}

/**
 * App root. The role comes only from server-validated family membership:
 * signed out → sign in; no family → create or join; member of a family → that role's screens.
 */
@Composable
fun GuardianRoot(viewModel: AppViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (val current = state) {
            AppState.FirebaseMissing -> FirebaseSetupRequiredScreen()
            AppState.Loading -> LoadingScreen()
            AppState.SignedOut -> AuthScreen()
            is AppState.NeedsFamily -> FamilySetupScreen()
            is AppState.Ready -> when (current.role) {
                UserRole.GUARDIAN -> ParentShell()
                UserRole.FAMILY_MEMBER -> MemberShell()
            }
        }
    }
}
