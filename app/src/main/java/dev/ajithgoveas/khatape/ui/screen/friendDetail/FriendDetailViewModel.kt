package dev.ajithgoveas.khatape.ui.screen.friendDetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dev.ajithgoveas.khatape.data.worker.ReminderWorker
import dev.ajithgoveas.khatape.domain.mappers.toDomain
import dev.ajithgoveas.khatape.domain.model.Friend
import dev.ajithgoveas.khatape.domain.model.FriendSummary
import dev.ajithgoveas.khatape.domain.model.Transaction
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
import dev.ajithgoveas.khatape.domain.usecase.friend.DeleteFriendUseCase
import dev.ajithgoveas.khatape.domain.usecase.friend.GetFriendByIdUseCase
import dev.ajithgoveas.khatape.domain.usecase.friend.GetFriendSummaryByIdUseCase
import dev.ajithgoveas.khatape.domain.usecase.transaction.GetTransactionsForFriendUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import kotlin.math.abs

// --- MVI: State ---
data class FriendDetailUiState(
    val friend: Friend? = null,
    val summary: FriendSummary? = null,
    val transactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = true,
    val isError: Boolean = false,

    // NEW: Selection Mode State
    val isSelectionMode: Boolean = false,
    val selectedTransactionIds: Set<Long> = emptySet()
)

// --- MVI: Intent (Events) ---
sealed class FriendDetailEvent {
    object DeleteFriendClicked : FriendDetailEvent()
    object AddRecordClicked : FriendDetailEvent()
    data class EditRecordClicked(val transactionId: Long) : FriendDetailEvent()
    data class ViewRecordClicked(val transactionId: Long) : FriendDetailEvent()
    object BackClicked : FriendDetailEvent()

    // NEW: Selection & Settlement Events
    data class ToggleTransactionSelection(val transactionId: Long) : FriendDetailEvent()
    object SelectAllClicked : FriendDetailEvent()
    object ClearSelection : FriendDetailEvent()
    object SettleSelectedClicked : FriendDetailEvent()
    object SettleAllClicked : FriendDetailEvent()
    data class ScheduleReminder(val timestamp: Long, val selectedTransactionIds: List<Long>) : FriendDetailEvent()
}

// --- MVI: Side Effects ---
sealed class FriendDetailSideEffect {
    object NavigateBack : FriendDetailSideEffect()
    data class NavigateToAddExpense(val friendId: Long) : FriendDetailSideEffect()
    data class NavigateToEditExpense(val transactionId: Long) : FriendDetailSideEffect()
    data class NavigateToViewExpense(val transactionId: Long) : FriendDetailSideEffect()
    data class ShowToast(val message: String) : FriendDetailSideEffect()
}

class FriendDetailViewModel(
    private val getFriendByIdUseCase: GetFriendByIdUseCase,
    private val getFriendSummaryById: GetFriendSummaryByIdUseCase,
    private val getTransactionsForFriend: GetTransactionsForFriendUseCase,
    private val deleteFriendUseCase: DeleteFriendUseCase,
    private val workManager: WorkManager
) : ViewModel() {

    private val friendId = MutableStateFlow<Long?>(null)

    // Local state for UI interactions
    private val _isSelectionMode = MutableStateFlow(false)
    private val _selectedTransactionIds = MutableStateFlow<Set<Long>>(emptySet())

    private val _sideEffects = Channel<FriendDetailSideEffect>(Channel.BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<FriendDetailUiState> = combine(
        friendId.flatMapLatest { id ->
            if (id == null) {
                flowOf(Triple(null, null, emptyList()))
            } else {
                combine(
                    getFriendByIdUseCase(id),
                    getFriendSummaryById(id),
                    getTransactionsForFriend(id)
                ) { friend, summary, transactions ->
                    Triple(friend, summary, transactions)
                }
            }
        },
        _isSelectionMode,
        _selectedTransactionIds
    ) { dbData, isSelectionMode, selectedIds ->
        val (friend, summary, transactions) = dbData
        FriendDetailUiState(
            friend = friend?.toDomain(),
            summary = summary,
            transactions = transactions,
            isLoading = friend == null && friendId.value != null,
            isError = friend == null && friendId.value != null,
            isSelectionMode = isSelectionMode,
            selectedTransactionIds = selectedIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FriendDetailUiState(isLoading = true)
    )

    fun loadFriend(id: Long) {
        friendId.value = id
    }

    fun onEvent(event: FriendDetailEvent) {
        when (event) {
            FriendDetailEvent.DeleteFriendClicked -> handleDelete()
            FriendDetailEvent.AddRecordClicked -> {
                friendId.value?.let { id ->
                    viewModelScope.launch {
                        _sideEffects.send(
                            FriendDetailSideEffect.NavigateToAddExpense(
                                id
                            )
                        )
                    }
                }
            }

            is FriendDetailEvent.EditRecordClicked -> {
                viewModelScope.launch {
                    _sideEffects.send(
                        FriendDetailSideEffect.NavigateToEditExpense(
                            event.transactionId
                        )
                    )
                }
            }

            is FriendDetailEvent.ViewRecordClicked -> {
                viewModelScope.launch {
                    _sideEffects.send(
                        FriendDetailSideEffect.NavigateToViewExpense(
                            event.transactionId
                        )
                    )
                }
            }

            FriendDetailEvent.BackClicked -> {
                viewModelScope.launch { _sideEffects.send(FriendDetailSideEffect.NavigateBack) }
            }

            // Selection Logic
            is FriendDetailEvent.ToggleTransactionSelection -> handleToggleSelection(event.transactionId)
            FriendDetailEvent.SelectAllClicked -> handleSelectAll()
            FriendDetailEvent.ClearSelection -> handleClearSelection()
            FriendDetailEvent.SettleSelectedClicked -> handleSettleSelected()
            FriendDetailEvent.SettleAllClicked -> handleSettleAll()
            is FriendDetailEvent.ScheduleReminder -> handleScheduleReminder(event.timestamp, event.selectedTransactionIds)
        }
    }

    private fun handleScheduleReminder(timestamp: Long, selectedIds: List<Long>) {
        val summary = uiState.value.summary ?: return
        val amount = if (selectedIds.isNotEmpty()) {
            val selectedTx = uiState.value.transactions.filter { it.id in selectedIds }
            val net = selectedTx.sumOf { tx ->
                if (tx.direction == TransactionDirection.CREDIT) tx.amount else -tx.amount
            }
            abs(net)
        } else {
            val netBalance = summary.totalCredit - summary.totalDebit
            abs(netBalance)
        }
        if (amount == 0.0) return

        val delayMillis = timestamp - System.currentTimeMillis()
        if (delayMillis <= 0) {
            viewModelScope.launch {
                _sideEffects.send(FriendDetailSideEffect.ShowToast("Please select a future date and time"))
            }
            return
        }

        val inputData = Data.Builder()
            .putLong(ReminderWorker.KEY_FRIEND_ID, summary.friendId)
            .putString(ReminderWorker.KEY_FRIEND_NAME, summary.name)
            .putDouble(ReminderWorker.KEY_AMOUNT, amount)
            .putLongArray(ReminderWorker.KEY_TX_IDS, selectedIds.toLongArray())
            .putInt(ReminderWorker.KEY_SNOOZE_COUNT, 0)
            .build()

        val reminderRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .build()

        workManager.enqueue(reminderRequest)

        viewModelScope.launch {
            _sideEffects.send(FriendDetailSideEffect.ShowToast("Reminder scheduled!"))
            handleClearSelection()
        }
    }

    private fun handleToggleSelection(id: Long) {
        _selectedTransactionIds.update { currentSet ->
            val newSet = if (currentSet.contains(id)) currentSet - id else currentSet + id
            _isSelectionMode.value = newSet.isNotEmpty()
            newSet
        }
    }

    private fun handleSelectAll() {
        val allIds = uiState.value.transactions.map { it.id }.toSet()
        _selectedTransactionIds.value = allIds
        _isSelectionMode.value = allIds.isNotEmpty()
    }

    private fun handleClearSelection() {
        _selectedTransactionIds.value = emptySet()
        _isSelectionMode.value = false
    }

    private fun handleSettleSelected() {
        val count = _selectedTransactionIds.value.size
        // TODO: Call your SettleTransactionsUseCase(friendId, selectedTransactionIds) here

        viewModelScope.launch {
            _sideEffects.send(FriendDetailSideEffect.ShowToast("Settled $count individual transactions!\nWork Pending"))
            handleClearSelection()
        }
    }

    private fun handleSettleAll() {
        // TODO: Call your SettleAllTransactionsUseCase(friendId) here

        viewModelScope.launch {
            _sideEffects.send(FriendDetailSideEffect.ShowToast("Bulk settlement initiated!\nWork Pending"))
        }
    }

     private fun handleDelete() {
         val friend = uiState.value.friend ?: return
         viewModelScope.launch {
             try {
                 deleteFriendUseCase(friend)
                 _sideEffects.send(FriendDetailSideEffect.NavigateBack)
             } catch (e: Exception) {
                 _sideEffects.send(FriendDetailSideEffect.ShowToast("Failed to delete: ${e.message}"))
             }
         }
     }
}
