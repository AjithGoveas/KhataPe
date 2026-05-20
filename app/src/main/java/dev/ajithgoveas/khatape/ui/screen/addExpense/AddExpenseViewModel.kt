package dev.ajithgoveas.khatape.ui.screen.addExpense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
import dev.ajithgoveas.khatape.domain.usecase.transaction.AddTransactionUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// --- MVI: Single Source of Truth State ---
data class AddExpenseUiState(
    val friendId: Long? = null,
    val amount: String = "",
    val isYouPaid: Boolean = true,
    val description: String = "",
    val tag: String = "General",
    val timestamp: Long = System.currentTimeMillis(),
    val isSaving: Boolean = false
)

// --- MVI: Intent (Events) ---
sealed class AddExpenseEvent {
    data class AmountChanged(val amount: String) : AddExpenseEvent()
    data class DirectionChanged(val isYouPaid: Boolean) : AddExpenseEvent()
    data class DescriptionChanged(val description: String) : AddExpenseEvent()
    data class TagChanged(val tag: String) : AddExpenseEvent()
    data class TimestampChanged(val timestamp: Long) : AddExpenseEvent()
    object SaveClicked : AddExpenseEvent()
    object CloseClicked : AddExpenseEvent()
}

// --- MVI: Side Effects ---
sealed class AddExpenseSideEffect {
    object NavigateBack : AddExpenseSideEffect()
    data class ShowToast(val message: String) : AddExpenseSideEffect()
}

class AddExpenseViewModel(
    private val addTransaction: AddTransactionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddExpenseUiState())
    val uiState: StateFlow<AddExpenseUiState> = _uiState

    private val _sideEffects = Channel<AddExpenseSideEffect>(Channel.BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    fun setFriendId(id: Long) {
        _uiState.update { it.copy(friendId = id) }
    }

    fun onEvent(event: AddExpenseEvent) {
        when (event) {
            is AddExpenseEvent.AmountChanged -> _uiState.update { it.copy(amount = event.amount) }
            is AddExpenseEvent.DirectionChanged -> _uiState.update { it.copy(isYouPaid = event.isYouPaid) }
            is AddExpenseEvent.DescriptionChanged -> _uiState.update { it.copy(description = event.description) }
            is AddExpenseEvent.TagChanged -> _uiState.update { it.copy(tag = event.tag) }
            is AddExpenseEvent.TimestampChanged -> _uiState.update { it.copy(timestamp = event.timestamp) }
            AddExpenseEvent.SaveClicked -> handleSave()
            AddExpenseEvent.CloseClicked -> handleClose()
        }
    }

    private fun handleSave() {
        val state = _uiState.value
        val friendId = state.friendId ?: return
        val amountValue = state.amount.toDoubleOrNull()

        if (amountValue == null || amountValue <= 0.0) {
            viewModelScope.launch { _sideEffects.send(AddExpenseSideEffect.ShowToast("Enter a valid amount")) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            try {
                // Determine credit vs debit based on who paid
                val direction =
                    if (state.isYouPaid) TransactionDirection.CREDIT else TransactionDirection.DEBIT

                // Pack the tag into the description so it can be extracted later if DB doesn't have a Tag column
                val finalDescription = if (state.description.isNotBlank()) {
                    "[${state.tag}] ${state.description}"
                } else {
                    "[${state.tag}]"
                }

                val timestamp = state.timestamp.takeIf { it > 0 } ?: System.currentTimeMillis()

                addTransaction(
                    friendId = friendId,
                    amount = amountValue,
                    direction = direction,
                    description = finalDescription,
                    dueDate = null,
                    timeStamp = timestamp
                )

                _sideEffects.send(AddExpenseSideEffect.NavigateBack)
            } catch (e: Exception) {
                _sideEffects.send(AddExpenseSideEffect.ShowToast("Failed: ${e.message}"))
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun handleClose() {
        viewModelScope.launch { _sideEffects.send(AddExpenseSideEffect.NavigateBack) }
    }
}