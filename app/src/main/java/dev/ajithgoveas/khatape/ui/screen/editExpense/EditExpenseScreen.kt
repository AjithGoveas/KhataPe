package dev.ajithgoveas.khatape.ui.screen.editExpense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
import dev.ajithgoveas.khatape.ui.components.DirectionToggleCard
import dev.ajithgoveas.khatape.ui.components.ErrorState
import dev.ajithgoveas.khatape.ui.components.KhataDatePicker
import dev.ajithgoveas.khatape.ui.components.KhataPeAppTopBar
import dev.ajithgoveas.khatape.ui.components.LoadingState
import dev.ajithgoveas.khatape.ui.screen.addExpense.AmountField
import dev.ajithgoveas.khatape.ui.theme.ExpenseRed
import dev.ajithgoveas.khatape.ui.theme.IncomeGreen
import dev.ajithgoveas.khatape.ui.theme.PrimaryBrand
import org.koin.androidx.compose.koinViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditExpenseScreen(
    expenseId: Long,
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: EditExpenseViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(expenseId) { viewModel.setTransactionId(expenseId) }

    LaunchedEffect(Unit) {
        viewModel.sideEffects.collect { effect ->
            when (effect) {
                is EditExpenseSideEffect.SaveSuccess -> navController.popBackStack()
                is EditExpenseSideEffect.Cancelled -> navController.popBackStack()
                is EditExpenseSideEffect.ShowError -> snackBarHostState.showSnackbar(effect.message)
            }
        }
    }

    LaunchedEffect(uiState.friend, uiState.amount) {
        if (uiState.friend != null && uiState.amount.isNotBlank()) {
            viewModel.preloadForm()
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            KhataPeAppTopBar(
                title = "Edit Entry",
                subtitle = {
                    Text(
                        uiState.friend?.let { "Updating ${it.name}'s ledger" }
                            ?: "Modify Transaction",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                emoji = "✏️",
                onBackClick = { viewModel.onEvent(ExpenseEvent.CancelClicked) },
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when {
                uiState.isLoading && uiState.friend == null -> LoadingState()
                uiState.isError -> ErrorState(
                    errorText = "Error loading details. Try again!",
                    onRetry = { viewModel.setTransactionId(expenseId) }
                )

                else -> {
                    EditExpenseContent(formState = formState, onEvent = viewModel::onEvent)
                }
            }
        }
    }
}

@Composable
private fun EditExpenseContent(
    formState: FormState,
    onEvent: (ExpenseEvent) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val isCredit = formState.direction == TransactionDirection.CREDIT
    val activeActionColor = if (isCredit) IncomeGreen else ExpenseRed

    if (showDatePicker) {
        KhataDatePicker(
            initialDateMillis = formState.timestamp,
            onConfirm = { schedule ->
                onEvent(ExpenseEvent.TimestampChanged(schedule.dateMillis))
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            DirectionToggleCard(
                selectedDirection = formState.direction,
                onDirectionChange = { onEvent(ExpenseEvent.DirectionChanged(it)) }
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline
                )
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "TRANSACTION DETAILS",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )

                    Spacer(Modifier.height(20.dp))

                    AmountField(
                        value = formState.amount,
                        onValueChange = { onEvent(ExpenseEvent.AmountChanged(it)) },
                        isError = formState.amountError != null,
                        activeColor = if (isCredit) IncomeGreen else MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(Modifier.height(24.dp))

                    OutlinedTextField(
                        value = formState.description,
                        onValueChange = { onEvent(ExpenseEvent.DescriptionChanged(it)) },
                        label = { Text("What was this for?") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = { Icon(Icons.Rounded.EditNote, null, tint = PrimaryBrand) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryBrand,
                            focusedLabelColor = PrimaryBrand,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                    )

                    Spacer(Modifier.height(16.dp))

                    Surface(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryBrand.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.CalendarToday,
                                    null,
                                    modifier = Modifier.size(20.dp),
                                    tint = PrimaryBrand
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(
                                    "Entry Date",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = Instant.ofEpochMilli(formState.timestamp)
                                        .atZone(ZoneId.systemDefault())
                                        .format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy")),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { onEvent(ExpenseEvent.SaveClicked) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(20.dp),
                    enabled = formState.amount.isNotBlank() && !formState.isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeActionColor,
                        contentColor = Color.White
                    )
                ) {
                    if (formState.isSaving) {
                        CircularProgressIndicator(Modifier.size(24.dp), color = Color.White)
                    } else {
                        Text(
                            "UPDATE TRANSACTION",
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                TextButton(
                    onClick = { onEvent(ExpenseEvent.CancelClicked) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        "DISCARD CHANGES",
                        color = ExpenseRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

