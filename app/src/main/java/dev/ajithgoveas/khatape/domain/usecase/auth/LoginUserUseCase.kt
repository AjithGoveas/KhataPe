package dev.ajithgoveas.khatape.domain.usecase.auth

import dev.ajithgoveas.khatape.domain.repository.AuthRepository

class LoginUserUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, passwordPlain: String): Result<Unit> {
        if (email.isBlank() || passwordPlain.isBlank()) {
            return Result.failure(Exception("Please enter email and password"))
        }
        
        return repository.login(email, passwordPlain)
    }
}
