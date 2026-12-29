package com.neatroots.coffee_app.domain.repository

import com.neatroots.coffee_app.domain.model.AuthResult
import com.neatroots.coffee_app.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

/**
 * Contract for authentication. Backed by [com.neatroots.coffee_app.data.repository.LocalAuthRepository]
 * during local development; can be swapped with Firebase Auth or a FastAPI JWT implementation later.
 */
interface AuthRepository {
    fun observeCurrentUser(): Flow<AuthUser?>
    suspend fun login(email: String, password: String): AuthResult
    suspend fun register(fullName: String, email: String, phone: String, password: String): AuthResult
    suspend fun sendPasswordReset(email: String): AuthResult
    suspend fun updateProfile(fullName: String, phone: String): AuthResult
    suspend fun logout()
}
