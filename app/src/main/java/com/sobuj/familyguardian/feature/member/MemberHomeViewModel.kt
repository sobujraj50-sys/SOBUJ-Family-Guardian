package com.sobuj.familyguardian.feature.member

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sobuj.familyguardian.core.data.FamilyRepository
import com.sobuj.familyguardian.core.model.UserRole
import com.sobuj.familyguardian.core.session.AppState
import com.sobuj.familyguardian.core.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class MemberHomeUiState(
    val familyName: String = "",
    val guardianNames: List<String> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MemberHomeViewModel @Inject constructor(
    session: SessionManager,
    families: FamilyRepository,
) : ViewModel() {

    val uiState: StateFlow<MemberHomeUiState> = session.state
        .filterIsInstance<AppState.Ready>()
        .distinctUntilChanged { old, new -> old.familyId == new.familyId }
        .flatMapLatest { ready ->
            combine(
                families.observeFamily(ready.familyId),
                families.observeMembers(ready.familyId),
            ) { family, members ->
                MemberHomeUiState(
                    familyName = family?.name.orEmpty(),
                    guardianNames = members.filter { it.role == UserRole.GUARDIAN }.map { it.displayName },
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MemberHomeUiState())
}
