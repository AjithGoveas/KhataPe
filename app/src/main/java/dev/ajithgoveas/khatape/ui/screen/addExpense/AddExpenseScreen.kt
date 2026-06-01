package dev.ajithgoveas.khatape.ui.screen.addExpense

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.ajithgoveas.khatape.ui.components.ExpenseForm
import org.koin.androidx.compose.koinViewModel

@Composable
fun AddExpenseScreen(
    friendId: Long,
    navController: NavController,
    viewModel: AddExpenseViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(friendId) {
        viewModel.setFriendId(friendId)
    }

    LaunchedEffect(Unit) {
        viewModel.sideEffects.collect { effect ->
            when (effect) {
                is AddExpenseSideEffect.NavigateBack -> navController.popBackStack()
                is AddExpenseSideEffect.ShowToast -> {
                    snackBarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    ExpenseForm(
        modifier = Modifier.fillMaxSize(),
        initialAmount = 0.0,
        initialIsYouPaid = true,
        initialDescription = "",
        initialTag = "General",
        isEditMode = false,
        isLoading = uiState.isSaving,
        onSave = { amount, isYouPaid, description, tag, timestamp ->
            viewModel.onEvent(AddExpenseEvent.AmountChanged(amount.toString()))
            viewModel.onEvent(AddExpenseEvent.DirectionChanged(isYouPaid))
            viewModel.onEvent(AddExpenseEvent.DescriptionChanged(description))
            viewModel.onEvent(AddExpenseEvent.TagChanged(tag))
            viewModel.onEvent(AddExpenseEvent.TimestampChanged(timestamp))
            viewModel.onEvent(AddExpenseEvent.SaveClicked)
        },
        onDelete = null,
        onClose = {
            viewModel.onEvent(AddExpenseEvent.CloseClicked)
        }
    )
}