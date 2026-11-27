package com.sobuj.familyguardian.core.data.firebase

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.ServerValue
import com.sobuj.familyguardian.core.data.FamilyRepository
import com.sobuj.familyguardian.core.model.AppError
import com.sobuj.familyguardian.core.model.AppException
import com.sobuj.familyguardian.core.model.CONSENT_VERSION
import com.sobuj.familyguardian.core.model.Family
import com.sobuj.familyguardian.core.model.FamilyMember
import com.sobuj.familyguardian.core.model.INVITE_VALIDITY_MILLIS
import com.sobuj.familyguardian.core.model.Invite
import com.sobuj.familyguardian.core.model.InviteCode
import com.sobuj.familyguardian.core.model.Membership
import com.sobuj.familyguardian.core.model.UserRole
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class FirebaseFamilyRepository @Inject constructor(
    private val database: GuardianDatabase,
) : FamilyRepository {

    override fun observeMembership(uid: String): Flow<Membership> {
        val db = database.db ?: return flowOf(Membership.NotLinked)
        return db.reference.child(USERS).child(uid).child("familyId").valueFlow()
            .map { it.getValue(String::class.java) }
            .catch { emit(null) }
            .distinctUntilChanged()
            .flatMapLatest { familyId ->
                if (familyId == null) {
                    flowOf(Membership.NotLinked)
                } else {
                    // If the user was removed, the rules deny this read and we report NotLinked.
                    db.reference.child(MEMBERS).child(familyId).child(uid).child("role").valueFlow()
                        .map { snapshot ->
                            val role = UserRole.fromStorageKey(snapshot.getValue(String::class.java))
                            if (role == null) Membership.NotLinked else Membership.Linked(familyId, role)
                        }
                        .catch { emit(Membership.NotLinked) }
                }
            }
    }

    override fun observeFamily(familyId: String): Flow<Family?> {
        val db = database.db ?: return flowOf(null)
        return db.reference.child(FAMILIES).child(familyId).valueFlow()
            .map { snapshot ->
                val name = snapshot.child("name").getValue(String::class.java)
                val owner = snapshot.child("ownerUid").getValue(String::class.java)
                if (name == null || owner == null) null else Family(familyId, name, owner)
            }
            .catch { emit(null) }
    }

    override fun observeMembers(familyId: String): Flow<List<FamilyMember>> {
        val db = database.db ?: return flowOf(emptyList())
        return db.reference.child(MEMBERS).child(familyId).valueFlow()
            .map { snapshot -> snapshot.children.mapNotNull { it.toMember() } }
            .catch { emit(emptyList()) }
    }

    override suspend fun createFamily(
        uid: String,
        familyName: String,
        displayName: String,
    ): Result<String> = firebaseCall {
        val root = database.require().reference
        ensureProfile(uid, displayName)
        val familyId = root.child(FAMILIES).push().key ?: throw AppException(AppError.UNKNOWN)
        val updates = mapOf<String, Any>(
            "$FAMILIES/$familyId" to mapOf(
                "name" to familyName,
                "ownerUid" to uid,
                "createdAt" to ServerValue.TIMESTAMP,
            ),
            "$MEMBERS/$familyId/$uid" to mapOf(
                "role" to UserRole.GUARDIAN.storageKey,
                "displayName" to displayName,
                "joinedAt" to ServerValue.TIMESTAMP,
            ),
            "$USERS/$uid/familyId" to familyId,
        )
        root.updateChildren(updates).await()
        familyId
    }

    override suspend fun createInvite(
        familyId: String,
        familyName: String,
        role: UserRole,
        createdBy: String,
        createdByName: String,
    ): Result<Invite> = firebaseCall {
        val invites = database.require().reference.child(INVITES)
        val expiresAt = System.currentTimeMillis() + INVITE_VALIDITY_MILLIS
        var lastError: Exception? = null
        // A code collision is rejected by the rules (the invite already exists); retry with a new code.
        repeat(MAX_CODE_ATTEMPTS) {
            val code = InviteCode.generate()
            try {
                invites.child(code).setValue(
                    mapOf(
                        "familyId" to familyId,
                        "familyName" to familyName,
                        "role" to role.storageKey,
                        "createdBy" to createdBy,
                        "createdByName" to createdByName,
                        "createdAt" to ServerValue.TIMESTAMP,
                        "expiresAt" to expiresAt,
                    ),
                ).await()
                return@firebaseCall Invite(
                    code = code,
                    familyId = familyId,
                    familyName = familyName,
                    role = role,
                    createdByName = createdByName,
                    expiresAt = expiresAt,
                    usedBy = null,
                )
            } catch (e: Exception) {
                lastError = e
                if (e.toAppError() != AppError.PERMISSION_DENIED) throw e
            }
        }
        throw lastError ?: AppException(AppError.UNKNOWN)
    }

    override suspend fun lookupInvite(code: String): Result<Invite> = firebaseCall {
        val snapshot = database.require().reference.child(INVITES).child(code).get().await()
        val invite = snapshot.toInvite() ?: throw AppException(AppError.INVITE_NOT_FOUND)
        when {
            invite.usedBy != null -> throw AppException(AppError.INVITE_USED)
            invite.isExpired(System.currentTimeMillis()) -> throw AppException(AppError.INVITE_EXPIRED)
            else -> invite
        }
    }

    override suspend fun redeemInvite(
        invite: Invite,
        uid: String,
        displayName: String,
    ): Result<Unit> = firebaseCall {
        val root = database.require().reference
        ensureProfile(uid, displayName)
        val member = buildMap<String, Any> {
            put("role", invite.role.storageKey)
            put("displayName", displayName)
            put("joinedAt", ServerValue.TIMESTAMP)
            put("inviteCode", invite.code)
            if (invite.role == UserRole.FAMILY_MEMBER) {
                put("consentVersion", CONSENT_VERSION)
                put("consentAcceptedAt", ServerValue.TIMESTAMP)
            }
        }
        val updates = mapOf<String, Any>(
            "$INVITES/${invite.code}/usedBy" to uid,
            "$INVITES/${invite.code}/usedAt" to ServerValue.TIMESTAMP,
            "$MEMBERS/${invite.familyId}/$uid" to member,
            "$USERS/$uid/familyId" to invite.familyId,
        )
        root.updateChildren(updates).await()
        Unit
    }

    override suspend fun removeMember(familyId: String, memberUid: String): Result<Unit> = firebaseCall {
        database.require().reference.child(MEMBERS).child(familyId).child(memberUid).removeValue().await()
        Unit
    }

    override suspend fun leaveFamily(familyId: String, uid: String): Result<Unit> = firebaseCall {
        val updates = hashMapOf<String, Any?>(
            "$MEMBERS/$familyId/$uid" to null,
            "$USERS/$uid/familyId" to null,
        )
        database.require().reference.updateChildren(updates).await()
        Unit
    }

    /** Creates users/{uid} if registration could not write it. */
    private suspend fun ensureProfile(uid: String, displayName: String) {
        val ref = database.require().reference.child(USERS).child(uid)
        val existing = ref.child("displayName").get().await()
        if (!existing.exists()) {
            ref.setValue(
                mapOf("displayName" to displayName, "createdAt" to ServerValue.TIMESTAMP),
            ).await()
        }
    }

    private fun DataSnapshot.toMember(): FamilyMember? {
        val uid = key ?: return null
        val role = UserRole.fromStorageKey(child("role").getValue(String::class.java)) ?: return null
        return FamilyMember(
            uid = uid,
            displayName = child("displayName").getValue(String::class.java).orEmpty(),
            role = role,
            joinedAt = child("joinedAt").getValue(Long::class.java) ?: 0L,
        )
    }

    private fun DataSnapshot.toInvite(): Invite? {
        val code = key ?: return null
        return Invite(
            code = code,
            familyId = child("familyId").getValue(String::class.java) ?: return null,
            familyName = child("familyName").getValue(String::class.java).orEmpty(),
            role = UserRole.fromStorageKey(child("role").getValue(String::class.java)) ?: return null,
            createdByName = child("createdByName").getValue(String::class.java).orEmpty(),
            expiresAt = child("expiresAt").getValue(Long::class.java) ?: return null,
            usedBy = child("usedBy").getValue(String::class.java),
        )
    }

    private companion object {
        const val USERS = "users"
        const val FAMILIES = "families"
        const val MEMBERS = "familyMembers"
        const val INVITES = "invites"
        const val MAX_CODE_ATTEMPTS = 3
    }
}
