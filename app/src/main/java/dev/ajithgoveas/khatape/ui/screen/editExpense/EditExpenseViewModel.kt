package dev.ajithgoveas.khatape.ui.screen.editExpense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
import dev.ajithgoveas.khatape.domain.usecase.transaction.DeleteTransactionUseCase
import dev.ajithgoveas.khatape.domain.usecase.transaction.GetTransactionByIdUseCase
import dev.ajithgoveas.khatape.domain.usecase.transaction.UpdateTransactionUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// --- MVI: State ---
data class EditExpenseUiState(
    val transactionId: Long? = null,
    val amount: String = "",
    val isYouPaid: Boolean = true,
    val description: String = "",
    val tag: String = "General",
    val timestamp: Long = System.currentTimeMillis(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false
)

// --- MVI: Intent ---
sealed class EditExpenseEvent {
    data class AmountChanged(val amount: String) : EditExpenseEvent()
    data class DirectionChanged(val isYouPaid: Boolean) : EditExpenseEvent()
    data class DescriptionChanged(val description: String) : EditExpenseEvent()
    data class TagChanged(val tag: String) : EditExpenseEvent()
    data class TimestampChanged(val timestamp: Long) : EditExpenseEvent()
    object SaveClicked : EditExpenseEvent()
    object DeleteClicked : EditExpenseEvent() // Assuming you have a delete usecase
    object CloseClicked : EditExpenseEvent()
}

// --- MVI: Side Effects ---
sealed class EditExpenseSideEffect {
    object NavigateBack : EditExpenseSideEffect()
    data class ShowToast(val message: String) : EditExpenseSideEffect()
}

class EditExpenseViewModel(
    private val getTransactionById: GetTransactionByIdUseCase,
    private val updateTransaction: UpdateTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditExpenseUiState())
    val uiState: StateFlow<EditExpenseUiState> = _uiState

    private val _sideEffects = Channel<EditExpenseSideEffect>(Channel.BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    // Supported Tags mapping
    private val knownTags =
        listOf("Food", "Commute", "Entertainment", "Groceries", "Beverage", "General")

    fun loadTransaction(id: Long) {
        viewModelScope.launch {
            val transaction = getTransactionById(id).firstOrNull()
            if (transaction != null) {

                // Unpack the Tag from the description string (e.g., "[Food] Pizza night")
                var parsedTag = "General"
                var cleanDesc = transaction.description

                val tagMatch = Regex("\\[(.*?)]\\s*(.*)").find(transaction.description)
                if (tagMatch != null) {
                    val potentialTag = tagMatch.groupValues[1]
                    if (knownTags.contains(potentialTag)) {
                        parsedTag = potentialTag
                        cleanDesc = tagMatch.groupValues[2]
                    }
                }

                val isYouPaid = transaction.direction == TransactionDirection.CREDIT

                val timestamp = transaction.timestamp

                _uiState.update {
                    it.copy(
                        transactionId = transaction.id,
                        amount = transaction.amount.toString(),
                        isYouPaid = isYouPaid,
                        description = cleanDesc,
                        tag = parsedTag,
                        timestamp = timestamp,
                        isLoading = false
                    )
                }
            } else {
                _sideEffects.send(EditExpenseSideEffect.ShowToast("Transaction not found"))
                _sideEffects.send(EditExpenseSideEffect.NavigateBack)
            }
        }
    }

    fun onEvent(event: EditExpenseEvent) {
        when (event) {
            is EditExpenseEvent.AmountChanged -> _uiState.update { it.copy(amount = event.amount) }
            is EditExpenseEvent.DirectionChanged -> _uiState.update { it.copy(isYouPaid = event.isYouPaid) }
            is EditExpenseEvent.DescriptionChanged -> _uiState.update { it.copy(description = event.description) }
            is EditExpenseEvent.TagChanged -> _uiState.update { it.copy(tag = event.tag) }
            is EditExpenseEvent.TimestampChanged -> _uiState.update { it.copy(timestamp = event.timestamp) }
            EditExpenseEvent.SaveClicked -> handleSave()
            EditExpenseEvent.DeleteClicked -> handleDelete()
            EditExpenseEvent.CloseClicked -> handleClose()
        }
    }

    private fun handleSave() {
        val state = _uiState.value
        val txnId = state.transactionId ?: return
        val amountValue = state.amount.toDoubleOrNull()

        if (amountValue == null || amountValue <= 0.0) {
            viewModelScope.launch { _sideEffects.send(EditExpenseSideEffect.ShowToast("Enter a valid amount")) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            try {
                val direction =
                    if (state.isYouPaid) TransactionDirection.CREDIT else TransactionDirection.DEBIT

                val finalDescription = if (state.description.isNotBlank()) {
                    "[${state.tag}] ${state.description}"
                } else {
                    "[${state.tag}]"
                }

                val timestamp = state.timestamp

                updateTransaction(
                    transactionId = txnId,
                    amount = amountValue,
                    direction = direction,
                    description = finalDescription,
                    dueDate = null,
                    timestamp = timestamp
                )

                _sideEffects.send(EditExpenseSideEffect.NavigateBack)
            } catch (e: Exception) {
                _sideEffects.send(EditExpenseSideEffect.ShowToast("Update failed: ${e.message}"))
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun handleDelete() {
        // Implement deleteTransaction usecase call here
        viewModelScope.launch {
            try {
                deleteTransactionUseCase(uiState.value.transactionId ?: return@launch)
                _sideEffects.send(EditExpenseSideEffect.NavigateBack)
            } catch (e: Exception) {
                _sideEffects.send(EditExpenseSideEffect.ShowToast("Delete failed: ${e.message}"))
            }
        }
    }

    private fun handleClose() {
        viewModelScope.launch { _sideEffects.send(EditExpenseSideEffect.NavigateBack) }
    }
}