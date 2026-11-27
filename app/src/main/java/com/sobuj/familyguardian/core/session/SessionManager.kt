package com.sobuj.familyguardian.core.session

import com.sobuj.familyguardian.core.data.AuthRepository
import com.sobuj.familyguardian.core.data.FamilyRepository
import com.sobuj.familyguardian.core.data.firebase.FirebaseAvailability
import com.sobuj.familyguardian.core.model.AuthUser
import com.sobuj.familyguardian.core.model.Membership
import com.sobuj.familyguardian.core.model.UserRole
import com.sobuj.familyguardian.di.ApplicationScope
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

/** Where the app is in the sign-in and enrollment journey. Drives top-level navigation. */
sealed interface AppState {
    data object FirebaseMissing : AppState
    data object Loading : AppState
    data object SignedOut : AppState
    data class NeedsFamily(val user: AuthUser) : AppState
    data class Ready(val user: AuthUser, val familyId: String, val role: UserRole) : AppState
}

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class SessionManager @Inject constructor(
    availability: FirebaseAvailability,
    authRepository: AuthRepository,
    familyRepository: FamilyRepository,
    @ApplicationScope scope: CoroutineScope,
) {
    val state: StateFlow<AppState> =
        if (!availability.isConfigured) {
            MutableStateFlow<AppState>(AppState.FirebaseMissing).asStateFlow()
        } else {
            authRepository.currentUser
                .flatMapLatest { user -> stateFor(user, familyRepository) }
                .stateIn(scope, SharingStarted.Eagerly, AppState.Loading)
        }

    private fun stateFor(user: AuthUser?, families: FamilyRepository) =
        if (user == null) {
            flowOf<AppState>(AppState.SignedOut)
        } else {
            families.observeMembership(user.uid)
                .map<Membership, AppState> { membership ->
                    when (membership) {
                        Membership.NotLinked -> AppState.NeedsFamily(user)
                        is Membership.Linked -> AppState.Ready(user, membership.familyId, membership.role)
                    }
                }
                .onStart { emit(AppState.Loading) }
        }
}
