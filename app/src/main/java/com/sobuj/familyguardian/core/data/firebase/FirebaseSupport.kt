package com.sobuj.familyguardian.core.data.firebase

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener
import com.sobuj.familyguardian.BuildConfig
import com.sobuj.familyguardian.core.model.AppError
import com.sobuj.familyguardian.core.model.AppException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withTimeout

/** True when the build contains a google-services.json and Firebase initialized. */
data class FirebaseAvailability(val isConfigured: Boolean)

/** Android emulator address of the host machine, used with the Firebase Emulator Suite. */
internal const val EMULATOR_HOST = "10.0.2.2"

/**
 * Single owner of the FirebaseDatabase instance, so persistence and emulator settings are
 * applied exactly once, before any other database call.
 */
@Singleton
class GuardianDatabase @Inject constructor(availability: FirebaseAvailability) {
    val db: FirebaseDatabase? by lazy {
        if (!availability.isConfigured) {
            null
        } else {
            FirebaseDatabase.getInstance().apply {
                if (BuildConfig.USE_FIREBASE_EMULATOR) useEmulator(EMULATOR_HOST, 9000)
                setPersistenceEnabled(true)
            }
        }
    }

    fun require(): FirebaseDatabase = db ?: throw AppException(AppError.FIREBASE_NOT_CONFIGURED)
}

/** Runs a Firebase call with a timeout and converts failures to [AppException]. */
internal suspend fun <T> firebaseCall(
    timeoutMillis: Long = 20_000,
    block: suspend () -> T,
): Result<T> = try {
    Result.success(withTimeout(timeoutMillis) { block() })
} catch (e: TimeoutCancellationException) {
    Result.failure(AppException(AppError.NETWORK, e))
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(if (e is AppException) e else AppException(e.toAppError(), e))
}

internal fun Throwable.toAppError(): AppError = when (this) {
    is AppException -> error
    is FirebaseNetworkException -> AppError.NETWORK
    is FirebaseTooManyRequestsException -> AppError.TOO_MANY_REQUESTS
    is FirebaseAuthWeakPasswordException -> AppError.WEAK_PASSWORD
    is FirebaseAuthUserCollisionException -> AppError.EMAIL_IN_USE
    is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException ->
        AppError.INVALID_CREDENTIALS
    else -> if (message.orEmpty().contains("permission", ignoreCase = true)) {
        AppError.PERMISSION_DENIED
    } else {
        AppError.UNKNOWN
    }
}

/** Live value of a database location. Closes with PERMISSION_DENIED if the rules refuse the read. */
internal fun Query.valueFlow(): Flow<DataSnapshot> = callbackFlow {
    val listener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            trySend(snapshot)
        }

        override fun onCancelled(error: DatabaseError) {
            close(AppException(AppError.PERMISSION_DENIED, error.toException()))
        }
    }
    addValueEventListener(listener)
    awaitClose { removeEventListener(listener) }
}
