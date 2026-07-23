package dev.ajithgoveas.khatape.ui.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.ajithgoveas.khatape.data.repository.SettingsRepository
import dev.ajithgoveas.khatape.domain.model.FriendSummary
import dev.ajithgoveas.khatape.domain.repository.AuthState
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetNetWorthTrendUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetWeeklyFlowUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.TrendResult
import dev.ajithgoveas.khatape.domain.usecase.auth.CheckAuthStatusUseCase
import dev.ajithgoveas.khatape.domain.usecase.friend.GetFriendSummariesUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val userName: String = "",
    val summaries: List<FriendSummary> = emptyList(),
    val totalReceivable: Double = 0.0,
    val totalPayable: Double = 0.0,
    val netBalance: Double = 0.0,
    val weeklyInbound: List<Double> = emptyList(),
    val weeklyOutbound: List<Double> = emptyList(),
    val weeklyLabels: List<String> = emptyList(),
    val netWorthTrend: TrendResult = TrendResult.Empty,
    val friendCount: Int = 0,
    val pendingLedgerCount: Int = 0,
    val settledLedgerCount: Int = 0,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false
)

sealed interface DashboardSideEffect {
    data class NavigateToFriend(val friendId: Long) : DashboardSideEffect
    object NavigateToFriendsList : DashboardSideEffect
}

class DashboardViewModel(
    getFriendSummariesUseCase: GetFriendSummariesUseCase,
    checkAuthStatusUseCase: CheckAuthStatusUseCase,
    getNetWorthTrendUseCase: GetNetWorthTrendUseCase,
    getWeeklyFlowUseCase: GetWeeklyFlowUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _sideEffect = MutableSharedFlow<DashboardSideEffect>()
    val sideEffect: SharedFlow<DashboardSideEffect> = _sideEffect.asSharedFlow()

    private val refreshTrigger = MutableStateFlow(0L)
    private val _isRefreshing = MutableStateFlow(false)

    private val refreshState = combine(
        refreshTrigger, _isRefreshing
    ) { _, refreshing -> refreshing }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val uiState: StateFlow<DashboardUiState> = combine(
        refreshState,
        checkAuthStatusUseCase(),
        getFriendSummariesUseCase(),
        getNetWorthTrendUseCase(timeframeIndex = 0),
        getWeeklyFlowUseCase()
    ) { refreshing, authState, summaries, trend, weeklyFlow ->
        val name = when (authState) {
            is AuthState.Authenticated -> authState.name
            else -> "User"
        }

        val receivable = summaries
            .filter { it.totalCredit > it.totalDebit }
            .sumOf { it.totalCredit - it.totalDebit }
        val payable = summaries
            .filter { it.totalDebit > it.totalCredit }
            .sumOf { it.totalDebit - it.totalCredit }

        val inbound = weeklyFlow.barParameters.firstOrNull()?.data ?: emptyList()
        val outbound = weeklyFlow.barParameters.getOrNull(1)?.data ?: emptyList()

        val pendingCount = summaries.count { summary ->
            (summary.totalCredit - summary.totalDebit) != 0.0
        }
        val settledCount = summaries.count { summary ->
            (summary.totalCredit - summary.totalDebit) == 0.0
        }

        DashboardUiState(
            userName = name,
            summaries = summaries,
            totalReceivable = receivable,
            totalPayable = payable,
            netBalance = receivable - payable,
            weeklyInbound = inbound,
            weeklyOutbound = outbound,
            weeklyLabels = weeklyFlow.labels,
            netWorthTrend = trend,
            friendCount = summaries.size,
            pendingLedgerCount = pendingCount,
            settledLedgerCount = settledCount,
            isLoading = false,
            isRefreshing = refreshing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    private val _hasSeenRationale = MutableStateFlow(true)
    val hasSeenNotificationRationale: StateFlow<Boolean> = _hasSeenRationale.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.getHasSeenNotificationRationale().collect { seen ->
                _hasSeenRationale.value = seen
            }
        }
    }

    fun refresh() {
        if (_isRefreshing.value) return
        _isRefreshing.value = true
        refreshTrigger.value = System.currentTimeMillis()
        viewModelScope.launch {
            delay(600)
            _isRefreshing.value = false
        }
    }

    fun onNavigateToFriend(friendId: Long) {
        viewModelScope.launch {
            _sideEffect.emit(DashboardSideEffect.NavigateToFriend(friendId))
        }
    }

    fun onNavigateToFriendsList() {
        viewModelScope.launch {
            _sideEffect.emit(DashboardSideEffect.NavigateToFriendsList)
        }
    }

    fun onNotificationRationaleAction(isEnabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHasSeenNotificationRationale(true)
            settingsRepository.setNotificationsEnabled(isEnabled)
        }
    }
}
