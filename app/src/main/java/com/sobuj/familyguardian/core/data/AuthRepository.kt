package com.sobuj.familyguardian.core.data

import com.sobuj.familyguardian.core.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    /** Emits the signed-in user, or null when signed out. */
    val currentUser: Flow<AuthUser?>

    suspend fun signIn(email: String, password: String): Result<Unit>

    suspend fun register(email: String, password: String, displayName: String): Result<Unit>

    suspend fun sendPasswordReset(email: String): Result<Unit>

    fun signOut()
}
