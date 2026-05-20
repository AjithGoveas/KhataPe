package dev.ajithgoveas.khatape.ui.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import dev.ajithgoveas.khatape.domain.model.FriendSummary
import dev.ajithgoveas.khatape.domain.usecase.friend.GetFriendSummariesUseCase
import dev.ajithgoveas.khatape.domain.usecase.auth.CheckAuthStatusUseCase
import dev.ajithgoveas.khatape.domain.repository.AuthState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class DashboardViewModel(
    getFriendSummariesUseCase: GetFriendSummariesUseCase,
    checkAuthStatusUseCase: CheckAuthStatusUseCase
) : ViewModel() {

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
}
