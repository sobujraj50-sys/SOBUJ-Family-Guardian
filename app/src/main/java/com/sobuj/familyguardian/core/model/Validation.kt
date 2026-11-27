package com.sobuj.familyguardian.core.model

/** Client-side checks. The same limits are enforced by the database security rules. */
object Validation {
    const val MIN_PASSWORD_LENGTH = 8
    const val MAX_NAME_LENGTH = 40
    const val MAX_FAMILY_NAME_LENGTH = 60

    private val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun isValidEmail(email: String): Boolean = EMAIL.matches(email.trim())

    fun isValidName(name: String): Boolean = name.trim().length in 1..MAX_NAME_LENGTH

    fun isValidFamilyName(name: String): Boolean = name.trim().length in 1..MAX_FAMILY_NAME_LENGTH
}
