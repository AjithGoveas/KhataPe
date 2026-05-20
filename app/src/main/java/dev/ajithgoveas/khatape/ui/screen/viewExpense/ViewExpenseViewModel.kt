package dev.ajithgoveas.khatape.ui.screen.viewExpense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.ajithgoveas.khatape.domain.mappers.toDomain
import dev.ajithgoveas.khatape.domain.model.Friend
import dev.ajithgoveas.khatape.domain.model.Transaction
import dev.ajithgoveas.khatape.domain.usecase.transaction.DeleteTransactionUseCase
import dev.ajithgoveas.khatape.domain.usecase.friend.GetFriendByIdUseCase
import dev.ajithgoveas.khatape.domain.usecase.transaction.GetTransactionByIdUseCase
import dev.ajithgoveas.khatape.domain.usecase.transaction.SettleTransactionUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// --- MVI: State ---
data class ViewExpenseUiState(
    val transaction: Transaction? = null,
    val friend: Friend? = null,
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val errorMessage: String? = null
)

// --- MVI: Intent (Events) ---
sealed class ViewExpenseEvent {
    data class LoadExpense(val id: Long) : ViewExpenseEvent()
    object DeleteClicked : ViewExpenseEvent()
    object EditClicked : ViewExpenseEvent()
    object SettleClicked : ViewExpenseEvent()
}

// --- MVI: Side Effects ---
sealed class ViewExpenseSideEffect {
    data class ShowToast(val message: String) : ViewExpenseSideEffect()
    object NavigateBack : ViewExpenseSideEffect()
    data class NavigateToEdit(val expenseId: Long) : ViewExpenseSideEffect()
    object TransactionSettled : ViewExpenseSideEffect()
}

@OptIn(ExperimentalCoroutinesApi::class)
class ViewExpenseViewModel(
    private val getTransactionByIdUseCase: GetTransactionByIdUseCase,
    private val getFriendByIdUseCase: GetFriendByIdUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val settleTransactionUseCase: SettleTransactionUseCase
) : ViewModel() {

    private val _expenseId = MutableStateFlow<Long?>(null)

    private val _sideEffects = Channel<ViewExpenseSideEffect>(Channel.BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    // Single Source of Truth: State reacts directly to DB changes
    val uiState: StateFlow<ViewExpenseUiState> = _expenseId
        .flatMapLatest { id ->
            if (id == null) {
                flowOf(
                    ViewExpenseUiState(
                        isLoading = false,
                        isError = true,
                        errorMessage = "Invalid ID"
                    )
                )
            } else {
                getTransactionByIdUseCase(id).flatMapLatest { transaction ->
                    if (transaction == null) {
                        flowOf(
                            ViewExpenseUiState(
                                isLoading = false,
                                isError = true,
                                errorMessage = "Transaction not found"
                            )
                        )
                    } else {
                        getFriendByIdUseCase(transaction.friendId).map { friend ->
                            ViewExpenseUiState(
                                transaction = transaction,
                                friend = friend?.toDomain(),
                                isLoading = false,
                                isError = false
                            )
                        }
                    }
                }
            }
        }
        .catch { e ->
            emit(
                ViewExpenseUiState(
                    isLoading = false,
                    isError = true,
                    errorMessage = e.message
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ViewExpenseUiState(isLoading = true)
        )

    fun onEvent(event: ViewExpenseEvent) {
        when (event) {
            is ViewExpenseEvent.LoadExpense -> _expenseId.value = event.id
            ViewExpenseEvent.DeleteClicked -> handleDelete()
            ViewExpenseEvent.EditClicked -> handleEdit()
            ViewExpenseEvent.SettleClicked -> handleSettle()
        }
    }

    private fun handleSettle() {
        val transaction = uiState.value.transaction ?: return
        if (transaction.isSettled) return

        viewModelScope.launch {
            try {
                val result = settleTransactionUseCase(transactionId = transaction.id)
                if (result > 0) {
                    _sideEffects.send(ViewExpenseSideEffect.TransactionSettled)
                } else {
                    _sideEffects.send(ViewExpenseSideEffect.ShowToast("Could not settle transaction."))
                }
            } catch (e: Exception) {
                _sideEffects.send(ViewExpenseSideEffect.ShowToast("Error: ${e.message}"))
            }
        }
    }

    private fun handleDelete() {
        val transaction = uiState.value.transaction ?: return
        viewModelScope.launch {
            try {
                deleteTransactionUseCase(transaction.id)
                _sideEffects.send(ViewExpenseSideEffect.NavigateBack)
            } catch (_: Exception) {
                _sideEffects.send(ViewExpenseSideEffect.ShowToast("Failed to delete transaction."))
            }
        }
    }

    private fun handleEdit() {
        uiState.value.transaction?.id?.let { id ->
            viewModelScope.launch {
                _sideEffects.send(ViewExpenseSideEffect.NavigateToEdit(id))
            }
        }
    }
}