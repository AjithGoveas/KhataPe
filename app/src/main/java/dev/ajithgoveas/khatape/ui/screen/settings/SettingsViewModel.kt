package dev.ajithgoveas.khatape.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.ajithgoveas.khatape.data.repository.SettingsRepository
import dev.ajithgoveas.khatape.domain.repository.AuthRepository
import dev.ajithgoveas.khatape.domain.repository.AuthState
import dev.ajithgoveas.khatape.domain.usecase.settings.DeleteAllUseCase
import dev.ajithgoveas.khatape.domain.usecase.auth.CheckAuthStatusUseCase
import dev.ajithgoveas.khatape.ui.theme.model.AppTheme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val deleteAllUseCase: DeleteAllUseCase,
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    checkAuthStatusUseCase: CheckAuthStatusUseCase
) : ViewModel() {

    val userProfile: StateFlow<AuthState.Authenticated?> = checkAuthStatusUseCase()
        .map { state ->
            if (state is AuthState.Authenticated) state else null
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val themeState: StateFlow<AppTheme> = settingsRepository.getTheme()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppTheme.SYSTEM
        )

    val budgetLimit: StateFlow<Double> = settingsRepository.getBudgetLimit()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 25000.0
        )

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch {
            settingsRepository.setTheme(theme)
        }
    }

    fun updateBudgetLimit(limit: Double) {
        viewModelScope.launch {
            settingsRepository.setBudgetLimit(limit)
        }
    }

    fun clearAllData(onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                deleteAllUseCase()
                onComplete(true)
            } catch (_: Exception) {
                onComplete(false)
            }
        }
    }

    fun logout(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            authRepository.logout()
            onComplete()
        }
    }
}
