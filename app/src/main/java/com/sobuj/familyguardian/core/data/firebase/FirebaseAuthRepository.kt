package com.sobuj.familyguardian.core.data.firebase

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.database.ServerValue
import com.sobuj.familyguardian.BuildConfig
import com.sobuj.familyguardian.core.data.AuthRepository
import com.sobuj.familyguardian.core.model.AppError
import com.sobuj.familyguardian.core.model.AppException
import com.sobuj.familyguardian.core.model.AuthUser
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val availability: FirebaseAvailability,
    private val database: GuardianDatabase,
) : AuthRepository {

    private val auth: FirebaseAuth? by lazy {
        if (!availability.isConfigured) {
            null
        } else {
            Firebase.auth.apply {
                if (BuildConfig.USE_FIREBASE_EMULATOR) useEmulator(EMULATOR_HOST, 9099)
            }
        }
    }

    private fun requireAuth(): FirebaseAuth =
        auth ?: throw AppException(AppError.FIREBASE_NOT_CONFIGURED)

    override val currentUser: Flow<AuthUser?> = callbackFlow {
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            trySend(null)
            awaitClose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { fa -> trySend(fa.currentUser?.toAuthUser()) }
            firebaseAuth.addAuthStateListener(listener)
            awaitClose { firebaseAuth.removeAuthStateListener(listener) }
        }
    }

    override suspend fun signIn(email: String, password: String): Result<Unit> = firebaseCall {
        requireAuth().signInWithEmailAndPassword(email.trim(), password).await()
        Unit
    }

    override suspend fun register(
        email: String,
        password: String,
        displayName: String,
    ): Result<Unit> = firebaseCall {
        val result = requireAuth().createUserWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: throw AppException(AppError.UNKNOWN)
        // The account exists at this point; profile details are best-effort and are retried
        // when the user creates or joins a family.
        runCatching {
            user.updateProfile(userProfileChangeRequest { this.displayName = displayName }).await()
        }
        runCatching {
            database.require().reference.child("users").child(user.uid).setValue(
                mapOf("displayName" to displayName, "createdAt" to ServerValue.TIMESTAMP),
            ).await()
        }
        Unit
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> = firebaseCall {
        requireAuth().sendPasswordResetEmail(email.trim()).await()
        Unit
    }

    override fun signOut() {
        auth?.signOut()
    }

    private fun FirebaseUser.toAuthUser() = AuthUser(uid = uid, email = email, displayName = displayName)
}
