package dev.ajithgoveas.khatape.ui.screen.viewExpense

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.Subject
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalPlay
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
import dev.ajithgoveas.khatape.ui.components.ErrorState
import dev.ajithgoveas.khatape.ui.components.LoadingState
import dev.ajithgoveas.khatape.ui.navigation.Route
import dev.ajithgoveas.khatape.ui.theme.ExpenseRed
import dev.ajithgoveas.khatape.ui.theme.IncomeGreen
import org.koin.androidx.compose.koinViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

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

    LaunchedEffect(expenseId) {
        viewModel.onEvent(ViewExpenseEvent.LoadExpense(expenseId))
    }

    LaunchedEffect(Unit) {
        viewModel.sideEffects.collect { effect ->
            when (effect) {
                is ViewExpenseSideEffect.NavigateBack -> navController.popBackStack()
                is ViewExpenseSideEffect.ShowToast -> snackBarHostState.showSnackbar(effect.message)
                is ViewExpenseSideEffect.NavigateToEdit -> navController.navigate(
                    Route.EditExpense(
                        effect.expenseId
                    )
                )

                is ViewExpenseSideEffect.TransactionSettled -> showSuccessOverlay = true
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackBarHostState) }
    ) { innerPadding ->
        Crossfade(targetState = uiState.isLoading, label = "loading_fade") { isLoading ->
            if (isLoading) {
                LoadingState(modifier = Modifier.fillMaxSize())
            } else if (uiState.isError || uiState.transaction == null) {
                ErrorState(
                    errorText = uiState.errorMessage ?: "Entry not found.",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                val txn = uiState.transaction!!
                val isCredit = txn.direction == TransactionDirection.CREDIT
                val statusText = if (isCredit) "YOU PAID" else "THEY PAID"
                val accentAmountColor = if (isCredit) IncomeGreen else ExpenseRed
                val flowIcon =
                    if (isCredit) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown

                var categoryName = "General"
                var cleanDescription = txn.description

                val tagMatch = Regex("\\[(.*?)]\\s*(.*)").find(txn.description)
                if (tagMatch != null) {
                    categoryName = tagMatch.groupValues[1]
                    cleanDescription =
                        tagMatch.groupValues[2].takeIf { it.isNotBlank() } ?: "No additional notes"
                } else if (cleanDescription.isBlank()) {
                    cleanDescription = "No structural description provided."
                }

                val categoryIcon: ImageVector = when {
                    categoryName.contains("food", ignoreCase = true) -> Icons.Rounded.Fastfood
                    categoryName.contains(
                        "commute",
                        ignoreCase = true
                    ) -> Icons.Rounded.DirectionsCar

                    categoryName.contains(
                        "entertainment",
                        ignoreCase = true
                    ) -> Icons.Rounded.LocalPlay

                    categoryName.contains(
                        "groceries",
                        ignoreCase = true
                    ) -> Icons.Rounded.ShoppingCart

                    categoryName.contains("beverage", ignoreCase = true) -> Icons.Rounded.LocalCafe
                    categoryName != "General" -> Icons.Rounded.Category
                    else -> Icons.AutoMirrored.Rounded.ReceiptLong
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    // 1. Dynamic Header Backdrop
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.42f)
                            .background(MaterialTheme.colorScheme.background)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                        // 2. Header Actions
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = innerPadding.calculateTopPadding() + 16.dp)
                                .padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { navController.popBackStack() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.ChevronLeft,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { viewModel.onEvent(ViewExpenseEvent.EditClicked) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Edit,
                                        contentDescription = "Edit",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(ExpenseRed.copy(alpha = 0.1f))
                                        .clickable { viewModel.onEvent(ViewExpenseEvent.DeleteClicked) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = ExpenseRed
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // 3. Metric Display
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                        ) {
                            Surface(
                                color = accentAmountColor.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    color = accentAmountColor,
                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 6.dp
                                    ),
                                    letterSpacing = 1.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "₹${"%,.0f".format(txn.amount)}",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 56.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = (-2).sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        // 4. Bridge Backdrop
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                                    .background(MaterialTheme.colorScheme.background)
                            )
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 40.dp),
                                shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Spacer(modifier = Modifier.height(24.dp))
                            }
                        }

                        // 5. Digital Receipt Card
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 24.dp)
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(28.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    verticalArrangement = Arrangement.spacedBy(20.dp)
                                ) {
                                    IconDetailRow(
                                        icon = Icons.Rounded.CalendarMonth,
                                        label = "Timestamp",
                                        value = Instant.ofEpochMilli(txn.timestamp)
                                            .atZone(ZoneId.systemDefault())
                                            .format(DateTimeFormatter.ofPattern("dd MMM yyyy • hh:mm a")),
                                        iconTint = MaterialTheme.colorScheme.primary
                                    )

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outline.copy(
                                            alpha = 0.5f
                                        )
                                    )

                                    IconDetailRow(
                                        icon = categoryIcon,
                                        label = "Category",
                                        value = categoryName,
                                        iconTint = MaterialTheme.colorScheme.primary
                                    )

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outline.copy(
                                            alpha = 0.5f
                                        )
                                    )

                                    IconDetailRow(
                                        icon = Icons.AutoMirrored.Rounded.Subject,
                                        label = "Note / Description",
                                        value = cleanDescription,
                                        iconTint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outline.copy(
                                            alpha = 0.5f
                                        )
                                    )

                                    IconDetailRow(
                                        icon = flowIcon,
                                        label = "Flow Direction",
                                        value = if (isCredit) "Inbound Receivable" else "Outbound Payable",
                                        valueColor = accentAmountColor,
                                        iconTint = accentAmountColor
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            // 6. Action Settle States
                            if (!txn.isSettled) {
                                Button(
                                    onClick = { viewModel.onEvent(ViewExpenseEvent.SettleClicked) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .padding(bottom = 4.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "MARK AS SETTLED",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            } else {
                                Surface(
                                    color = IncomeGreen.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, IncomeGreen.copy(alpha = 0.2f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .padding(bottom = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = IncomeGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "TRANSACTION CLEARED",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Black,
                                            color = IncomeGreen,
                                            letterSpacing = 0.5.sp
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }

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
private fun IconDetailRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = valueColor,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}