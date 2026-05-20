package dev.ajithgoveas.khatape.domain.repository

import kotlinx.coroutines.flow.Flow

sealed class AuthState {
    data class Authenticated(
        val name: String,
        val email: String,
        val mobile: String,
        val password: String
    ) : AuthState()
    
    object Unauthenticated : AuthState()
}

interface AuthRepository {
    fun getAuthStatus(): Flow<AuthState>
    
    suspend fun register(name: String, email: String, mobile: String, passwordHash: String): Result<Unit>
    
    suspend fun login(email: String, passwordHash: String): Result<Unit>
    
    suspend fun logout(): Result<Unit>
}
