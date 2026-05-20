package dev.ajithgoveas.khatape.domain.usecase.auth

import dev.ajithgoveas.khatape.domain.repository.AuthRepository
import dev.ajithgoveas.khatape.domain.repository.AuthState
import kotlinx.coroutines.flow.Flow

class CheckAuthStatusUseCase(private val repository: AuthRepository) {
    operator fun invoke(): Flow<AuthState> {
        return repository.getAuthStatus()
    }
}
