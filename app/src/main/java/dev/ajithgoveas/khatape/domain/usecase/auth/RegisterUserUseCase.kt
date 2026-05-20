package dev.ajithgoveas.khatape.domain.usecase.auth

import dev.ajithgoveas.khatape.domain.repository.AuthRepository

class RegisterUserUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(
        name: String,
        email: String,
        mobile: String,
        passwordPlain: String
    ): Result<Unit> {
        if (name.isBlank() || email.isBlank() || mobile.isBlank() || passwordPlain.isBlank()) {
            return Result.failure(Exception("All fields must be filled"))
        }
        if (passwordPlain.length < 6) {
            return Result.failure(Exception("Password must be at least 6 characters"))
        }

        // For this offline MVP, we are storing the password as plain text (or simple hash if implemented).
        return repository.register(name, email, mobile, passwordPlain)
    }
}

// TODO: Future Extension - Add KYC & Bank Details UseCases in this package.
