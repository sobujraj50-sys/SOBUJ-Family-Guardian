package com.sobuj.familyguardian.core.model

/** User-facing error categories. The UI maps each to a translated message. */
enum class AppError {
    NETWORK,
    INVALID_CREDENTIALS,
    EMAIL_IN_USE,
    WEAK_PASSWORD,
    TOO_MANY_REQUESTS,
    PERMISSION_DENIED,
    INVITE_NOT_FOUND,
    INVITE_EXPIRED,
    INVITE_USED,
    FIREBASE_NOT_CONFIGURED,
    UNKNOWN,
}

class AppException(val error: AppError, cause: Throwable? = null) : Exception(error.name, cause)

val Throwable.appError: AppError
    get() = (this as? AppException)?.error ?: AppError.UNKNOWN
