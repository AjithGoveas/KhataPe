package dev.ajithgoveas.khatape.ui.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.ajithgoveas.khatape.data.repository.SettingsRepository
import dev.ajithgoveas.khatape.domain.model.FriendSummary
import dev.ajithgoveas.khatape.domain.usecase.friend.GetFriendSummariesUseCase
import dev.ajithgoveas.khatape.domain.usecase.auth.CheckAuthStatusUseCase
import dev.ajithgoveas.khatape.domain.repository.AuthState
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetNetWorthTrendUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.TrendResult
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardViewModel(
    getFriendSummariesUseCase: GetFriendSummariesUseCase,
    checkAuthStatusUseCase: CheckAuthStatusUseCase,
    getNetWorthTrendUseCase: GetNetWorthTrendUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val netWorthTrend: StateFlow<TrendResult> = getNetWorthTrendUseCase(timeframeIndex = 0)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TrendResult.Empty
        )

    val summaries: StateFlow<List<FriendSummary>> = getFriendSummariesUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val userName: StateFlow<String> = checkAuthStatusUseCase()
        .map { state ->
            if (state is AuthState.Authenticated) state.name else "User"
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = "User"
        )

    val hasSeenNotificationRationale: StateFlow<Boolean> = settingsRepository.getHasSeenNotificationRationale()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = true // Default to true to avoid flashing
        )

    fun onNotificationRationaleAction(isEnabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHasSeenNotificationRationale(true)
            settingsRepository.setNotificationsEnabled(isEnabled)
        }
    }
}
