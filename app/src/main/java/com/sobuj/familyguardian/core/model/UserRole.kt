package com.sobuj.familyguardian.core.model

/**
 * Role of a person inside a family. Assigned by server-validated enrollment:
 * the family creator becomes GUARDIAN; everyone else joins through an invite.
 *
 * [storageKey] is the value stored in the database and checked by security rules.
 */
enum class UserRole(val storageKey: String) {
    GUARDIAN("guardian"),
    FAMILY_MEMBER("member"),
    ;

    companion object {
        fun fromStorageKey(key: String?): UserRole? = entries.firstOrNull { it.storageKey == key }
    }
}
