package com.sobuj.familyguardian.testing

import com.sobuj.familyguardian.core.data.AuthRepository
import com.sobuj.familyguardian.core.data.FamilyRepository
import com.sobuj.familyguardian.core.model.AppError
import com.sobuj.familyguardian.core.model.AppException
import com.sobuj.familyguardian.core.model.AuthUser
import com.sobuj.familyguardian.core.model.Family
import com.sobuj.familyguardian.core.model.FamilyMember
import com.sobuj.familyguardian.core.model.Invite
import com.sobuj.familyguardian.core.model.Membership
import com.sobuj.familyguardian.core.model.UserRole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher

// In-memory test doubles. Test code only — never shipped in the app.

class FakeAuthRepository(initial: AuthUser? = null) : AuthRepository {
    val user = MutableStateFlow(initial)
    override val currentUser: Flow<AuthUser?> = user

    var nextResult: Result<Unit> = Result.success(Unit)
    val calls = mutableListOf<String>()

    override suspend fun signIn(email: String, password: String): Result<Unit> {
        calls += "signIn:$email"
        return nextResult.onSuccess { user.value = AuthUser("uid-1", email, null) }
    }

    override suspend fun register(email: String, password: String, displayName: String): Result<Unit> {
        calls += "register:$email:$displayName"
        return nextResult.onSuccess { user.value = AuthUser("uid-1", email, displayName) }
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        calls += "reset:$email"
        return nextResult
    }

    override fun signOut() {
        calls += "signOut"
        user.value = null
    }
}

class FakeFamilyRepository : FamilyRepository {
    val memberships = MutableStateFlow<Map<String, Membership>>(emptyMap())
    var lookupResult: Result<Invite> = Result.failure(AppException(AppError.INVITE_NOT_FOUND))
    var redeemResult: Result<Unit> = Result.success(Unit)
    val lookedUp = mutableListOf<String>()
    val redeemed = mutableListOf<Pair<String, String>>()
    val createdFamilies = mutableListOf<String>()
    val left = mutableListOf<String>()

    override fun observeMembership(uid: String): Flow<Membership> =
        memberships.map { it[uid] ?: Membership.NotLinked }

    override fun observeFamily(familyId: String): Flow<Family?> = flowOf(null)

    override fun observeMembers(familyId: String): Flow<List<FamilyMember>> = flowOf(emptyList())

    override suspend fun createFamily(uid: String, familyName: String, displayName: String): Result<String> {
        createdFamilies += familyName
        memberships.update { it + (uid to Membership.Linked("fam-1", UserRole.GUARDIAN)) }
        return Result.success("fam-1")
    }

    override suspend fun createInvite(
        familyId: String,
        familyName: String,
        role: UserRole,
        createdBy: String,
        createdByName: String,
    ): Result<Invite> = Result.success(invite(familyId = familyId, role = role))

    override suspend fun lookupInvite(code: String): Result<Invite> {
        lookedUp += code
        return lookupResult
    }

    override suspend fun redeemInvite(invite: Invite, uid: String, displayName: String): Result<Unit> =
        redeemResult.onSuccess {
            redeemed += uid to displayName
            memberships.update { it + (uid to Membership.Linked(invite.familyId, invite.role)) }
        }

    override suspend fun removeMember(familyId: String, memberUid: String): Result<Unit> = Result.success(Unit)

    override suspend fun leaveFamily(familyId: String, uid: String): Result<Unit> {
        left += uid
        memberships.update { it - uid }
        return Result.success(Unit)
    }

    companion object {
        fun invite(
            code: String = "ABCD2345",
            familyId: String = "fam-1",
            role: UserRole = UserRole.FAMILY_MEMBER,
        ) = Invite(
            code = code,
            familyId = familyId,
            familyName = "Sobuj",
            role = role,
            createdByName = "Abba",
            expiresAt = Long.MAX_VALUE,
            usedBy = null,
        )
    }
}

/** A scope that runs eagerly and is cancelled with the test. */
@OptIn(ExperimentalCoroutinesApi::class)
fun TestScope.eagerScope(): CoroutineScope =
    CoroutineScope(backgroundScope.coroutineContext + UnconfinedTestDispatcher(testScheduler))
