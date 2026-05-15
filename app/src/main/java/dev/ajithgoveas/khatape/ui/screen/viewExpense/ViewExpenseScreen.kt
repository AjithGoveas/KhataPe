package dev.ajithgoveas.khatape.ui.screen.viewExpense

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
import dev.ajithgoveas.khatape.ui.components.ErrorState
import dev.ajithgoveas.khatape.ui.components.KhataPeAppTopBar
import dev.ajithgoveas.khatape.ui.components.LoadingState
import dev.ajithgoveas.khatape.ui.navigation.Route
import dev.ajithgoveas.khatape.ui.theme.ExpenseRed
import dev.ajithgoveas.khatape.ui.theme.IncomeGreen
import org.koin.androidx.compose.koinViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewExpenseScreen(
    expenseId: Long,
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: ViewExpenseViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }
    var showSuccessOverlay by remember { mutableStateOf(false) }

    // Load the transaction details when the screen opens
    LaunchedEffect(expenseId) {
        viewModel.setExpenseId(expenseId)
    }

    // Handle side effects (Navigation, Snackbars, Overlays)
    LaunchedEffect(Unit) {
        viewModel.sideEffects.collect { effect ->
            when (effect) {
                is ViewExpenseSideEffect.NavigateBack -> navController.popBackStack()
                is ViewExpenseSideEffect.ShowError -> snackBarHostState.showSnackbar(effect.message)
                is ViewExpenseSideEffect.NavigateToEdit -> navController.navigate(Route.EditExpense(effect.expenseId))
                is ViewExpenseSideEffect.TransactionSettled -> showSuccessOverlay = true
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                KhataPeAppTopBar(
                    title = "Transaction Details",
                    onBackClick = { navController.popBackStack() },
                    actions = {
                        uiState.transaction?.let {
                            IconButton(onClick = { viewModel.onEvent(ViewExpenseEvent.EditClicked) }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.onBackground)
                            }
                            IconButton(onClick = { viewModel.onEvent(ViewExpenseEvent.DeleteClicked) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = ExpenseRed)
                            }
                        }
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackBarHostState) }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when {
                    uiState.isLoading -> LoadingState()
                    uiState.isError -> ErrorState(errorText = "Entry not found.")
                    uiState.transaction != null -> {
                        val txn = uiState.transaction!!
                        val isCredit = txn.direction == TransactionDirection.CREDIT
                        val accentColor = if (isCredit) IncomeGreen else MaterialTheme.colorScheme.onBackground

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Receipt Header Label
                            Surface(
                                shape = CircleShape,
                                color = accentColor.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = if (isCredit) "YOU PAID" else "THEY PAID",
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Black,
                                    color = accentColor,
                                    letterSpacing = 1.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Large Amount Display
                            Text(
                                text = "₹${txn.amount.toInt()}",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 64.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-2).sp
                                ),
                                color = accentColor
                            )

                            Spacer(modifier = Modifier.height(48.dp))

                            // Receipt Details Card
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    verticalArrangement = Arrangement.spacedBy(24.dp)
                                ) {
                                    DetailRow(
                                        label = "Date",
                                        value = Instant.ofEpochMilli(txn.timestamp)
                                            .atZone(ZoneId.systemDefault())
                                            .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"))
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                    DetailRow(
                                        label = "Description",
                                        value = txn.description.ifBlank { "No description provided" }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            // Action Buttons based on Settlement Status
                            if (!txn.isSettled) {
                                Button(
                                    onClick = { viewModel.onEvent(ViewExpenseEvent.SettleClicked) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        "MARK AS SETTLED",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    )
                                }
                            } else {
                                Surface(
                                    color = IncomeGreen.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = IncomeGreen)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            "TRANSACTION SETTLED",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Black,
                                            color = IncomeGreen,
                                            letterSpacing = 1.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Overlay that handles its own dismissal logic (From SettledSuccessOverlay.kt)
        if (showSuccessOverlay) {
            SettledSuccessOverlay(
                onDismiss = {
                    showSuccessOverlay = false
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Medium
        )
    }
}