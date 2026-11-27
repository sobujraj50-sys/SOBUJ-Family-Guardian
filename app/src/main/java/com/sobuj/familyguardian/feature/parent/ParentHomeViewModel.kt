package com.sobuj.familyguardian.feature.parent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sobuj.familyguardian.core.data.FamilyRepository
import com.sobuj.familyguardian.core.model.AppError
import com.sobuj.familyguardian.core.model.FamilyMember
import com.sobuj.familyguardian.core.model.Invite
import com.sobuj.familyguardian.core.model.UserRole
import com.sobuj.familyguardian.core.model.appError
import com.sobuj.familyguardian.core.session.AppState
import com.sobuj.familyguardian.core.session.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ParentHomeUiState(
    val familyName: String = "",
    val members: List<FamilyMember> = emptyList(),
    val currentUid: String = "",
    val isLoaded: Boolean = false,
)

sealed interface InviteUiState {
    data object Hidden : InviteUiState
    data object Creating : InviteUiState
    data class Shown(val invite: Invite) : InviteUiState
    data class Failed(val error: AppError) : InviteUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ParentHomeViewModel @Inject constructor(
    private val session: SessionManager,
    private val families: FamilyRepository,
) : ViewModel() {

    val uiState: StateFlow<ParentHomeUiState> = session.state
        .filterIsInstance<AppState.Ready>()
        .distinctUntilChanged { old, new -> old.familyId == new.familyId && old.user.uid == new.user.uid }
        .flatMapLatest { ready ->
            combine(
                families.observeFamily(ready.familyId),
                families.observeMembers(ready.familyId),
            ) { family, members ->
                ParentHomeUiState(
                    familyName = family?.name.orEmpty(),
                    members = members.sortedWith(
                        compareBy<FamilyMember>({ it.role != UserRole.GUARDIAN }, { it.displayName.lowercase() }),
                    ),
                    currentUid = ready.user.uid,
                    isLoaded = true,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ParentHomeUiState())

    private val _invite = MutableStateFlow<InviteUiState>(InviteUiState.Hidden)
    val invite: StateFlow<InviteUiState> = _invite.asStateFlow()

    private val _error = MutableStateFlow<AppError?>(null)
    val error: StateFlow<AppError?> = _error.asStateFlow()

    fun createInvite() {
        val ready = session.state.value as? AppState.Ready ?: return
        if (_invite.value == InviteUiState.Creating) return
        val ui = uiState.value
        val myName = ui.members.firstOrNull { it.uid == ready.user.uid }?.displayName.orEmpty()
        _invite.value = InviteUiState.Creating
        viewModelScope.launch {
            _invite.value = families.createInvite(
                familyId = ready.familyId,
                familyName = ui.familyName,
                role = UserRole.FAMILY_MEMBER,
                createdBy = ready.user.uid,
                createdByName = myName,
            ).fold(
                onSuccess = { InviteUiState.Shown(it) },
                onFailure = { InviteUiState.Failed(it.appError) },
            )
        }
    }

    fun dismissInvite() {
        _invite.value = InviteUiState.Hidden
    }

    fun removeMember(memberUid: String) {
        val ready = session.state.value as? AppState.Ready ?: return
        viewModelScope.launch {
            families.removeMember(ready.familyId, memberUid).onFailure { _error.value = it.appError }
        }
    }

    fun dismissError() {
        _error.value = null
    }
}
