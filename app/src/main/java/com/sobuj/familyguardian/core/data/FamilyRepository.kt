package com.sobuj.familyguardian.core.data

import com.sobuj.familyguardian.core.model.Family
import com.sobuj.familyguardian.core.model.FamilyMember
import com.sobuj.familyguardian.core.model.Invite
import com.sobuj.familyguardian.core.model.Membership
import com.sobuj.familyguardian.core.model.UserRole
import kotlinx.coroutines.flow.Flow

/**
 * Family groups, membership and invites.
 * Every write here is re-checked by firebase/database.rules.json; the client is never trusted.
 */
interface FamilyRepository {
    fun observeMembership(uid: String): Flow<Membership>

    fun observeFamily(familyId: String): Flow<Family?>

    fun observeMembers(familyId: String): Flow<List<FamilyMember>>

    /** Creates a family with [uid] as its guardian. Returns the new family id. */
    suspend fun createFamily(uid: String, familyName: String, displayName: String): Result<String>

    suspend fun createInvite(
        familyId: String,
        familyName: String,
        role: UserRole,
        createdBy: String,
        createdByName: String,
    ): Result<Invite>

    /** Fails with INVITE_NOT_FOUND, INVITE_EXPIRED or INVITE_USED when the code cannot be used. */
    suspend fun lookupInvite(code: String): Result<Invite>

    /** Joins the invite's family. Records consent for family members. */
    suspend fun redeemInvite(invite: Invite, uid: String, displayName: String): Result<Unit>

    suspend fun removeMember(familyId: String, memberUid: String): Result<Unit>

    suspend fun leaveFamily(familyId: String, uid: String): Result<Unit>
}
