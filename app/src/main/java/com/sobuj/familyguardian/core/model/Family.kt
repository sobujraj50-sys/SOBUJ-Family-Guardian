package com.sobuj.familyguardian.core.model

/** Version of the consent text shown before a family member joins. Bump when the text changes. */
const val CONSENT_VERSION = 1

/** How long a new invite code stays valid. Security rules allow at most 24 hours. */
const val INVITE_VALIDITY_MILLIS = 12L * 60 * 60 * 1000

data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String?,
)

data class Family(
    val id: String,
    val name: String,
    val ownerUid: String,
)

data class FamilyMember(
    val uid: String,
    val displayName: String,
    val role: UserRole,
    val joinedAt: Long,
)

data class Invite(
    val code: String,
    val familyId: String,
    val familyName: String,
    val role: UserRole,
    val createdByName: String,
    val expiresAt: Long,
    val usedBy: String?,
) {
    fun isExpired(nowMillis: Long): Boolean = nowMillis >= expiresAt
}

/** Whether the signed-in user belongs to a family, and with which role. */
sealed interface Membership {
    data object NotLinked : Membership
    data class Linked(val familyId: String, val role: UserRole) : Membership
}
