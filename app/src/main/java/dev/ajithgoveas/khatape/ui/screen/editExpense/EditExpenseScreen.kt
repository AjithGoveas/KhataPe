package dev.ajithgoveas.khatape.ui.screen.editExpense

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
import dev.ajithgoveas.khatape.ui.components.LoadingState
import org.koin.androidx.compose.koinViewModel

@Composable
fun EditExpenseScreen(
    transactionId: Long, // Passed from navigation args
    navController: NavController,
    viewModel: EditExpenseViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }

    // Load the transaction details ONCE when screen opens
    LaunchedEffect(transactionId) {
        viewModel.loadTransaction(transactionId)
    }

    // Observe Side Effects
    LaunchedEffect(Unit) {
        viewModel.sideEffects.collect { effect ->
            when (effect) {
                is EditExpenseSideEffect.NavigateBack -> navController.popBackStack()
                is EditExpenseSideEffect.ShowToast -> {
                    snackBarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    // Wait until the viewmodel has parsed the transaction into the UI State
    if (uiState.isLoading || uiState.transactionId == null) {
        LoadingState(
            modifier = Modifier.fillMaxSize(),
            type = dev.ajithgoveas.khatape.ui.components.SkeletonType.FORM
        )
    } else {
        ExpenseForm(
            modifier = Modifier.fillMaxSize(),
            initialAmount = uiState.amount.toDoubleOrNull() ?: 0.0,
            initialIsYouPaid = uiState.isYouPaid,
            initialDescription = uiState.description,
            initialTag = uiState.tag,
            isEditMode = true,
            isLoading = uiState.isSaving,
            // Re-route the form actions directly into the MVI Intent stream
            onSave = { amount, isYouPaid, description, tag, timestamp ->
                viewModel.onEvent(EditExpenseEvent.AmountChanged(amount.toString()))
                viewModel.onEvent(EditExpenseEvent.DirectionChanged(isYouPaid))
                viewModel.onEvent(EditExpenseEvent.DescriptionChanged(description))
                viewModel.onEvent(EditExpenseEvent.TagChanged(tag))
                viewModel.onEvent(EditExpenseEvent.TimestampChanged(timestamp))

                // Trigger the save action
                viewModel.onEvent(EditExpenseEvent.SaveClicked)
            },
            onDelete = {
                viewModel.onEvent(EditExpenseEvent.DeleteClicked)
            },
            onClose = {
                viewModel.onEvent(EditExpenseEvent.CloseClicked)
            }
        )
    }
}