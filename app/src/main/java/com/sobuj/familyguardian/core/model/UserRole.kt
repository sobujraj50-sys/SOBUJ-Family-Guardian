package com.sobuj.familyguardian.core.model

/**
 * Role of the person using this device.
 *
 * In Phase 01 the role is chosen on a clearly labeled preview screen.
 * From Phase 02 it is assigned by server-validated family enrollment.
 */
enum class UserRole {
    GUARDIAN,
    FAMILY_MEMBER,
}
