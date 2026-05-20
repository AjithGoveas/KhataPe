package dev.ajithgoveas.khatape.data.repository

import dev.ajithgoveas.khatape.data.local.datastore.AuthDataStoreManager
import dev.ajithgoveas.khatape.domain.repository.AuthRepository
import dev.ajithgoveas.khatape.domain.repository.AuthState
import kotlinx.coroutines.flow.Flow

class AuthRepositoryImpl(
    private val dataStoreManager: AuthDataStoreManager
) : AuthRepository {

    override fun getAuthStatus(): Flow<AuthState> = dataStoreManager.authStateFlow

    override suspend fun register(
        name: String,
        email: String,
        mobile: String,
        passwordHash: String
    ): Result<Unit> {
        return try {
            dataStoreManager.saveAuthData(name, email, mobile, passwordHash)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun login(email: String, passwordHash: String): Result<Unit> {
        return try {
            val success = dataStoreManager.login(email, passwordHash)
            if (success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Invalid email or password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            dataStoreManager.clearAuthData()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
