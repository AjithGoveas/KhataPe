package dev.ajithgoveas.khatape.ui.screen.friendDetail

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalPlay
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.ajithgoveas.khatape.domain.model.Transaction
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
import dev.ajithgoveas.khatape.ui.components.LoadingState
import dev.ajithgoveas.khatape.ui.navigation.Route
import dev.ajithgoveas.khatape.ui.theme.ExpenseRed
import dev.ajithgoveas.khatape.ui.theme.IncomeGreen
import org.koin.androidx.compose.koinViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit
import kotlin.math.abs

@Composable
fun FriendDetailScreen(
    friendId: Long,
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: FriendDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }

    var showReminderDialog by remember { mutableStateOf(false) }

    // Intercept hardware back button when in selection mode
    BackHandler(enabled = uiState.isSelectionMode) {
        viewModel.onEvent(FriendDetailEvent.ClearSelection)
    }

    LaunchedEffect(friendId) {
        viewModel.loadFriend(friendId)
    }

    LaunchedEffect(Unit) {
        viewModel.sideEffects.collect { effect ->
            when (effect) {
                is FriendDetailSideEffect.NavigateBack -> navController.popBackStack()
                is FriendDetailSideEffect.NavigateToAddExpense -> {
                    navController.navigate(Route.AddExpense(effect.friendId))
                }

                is FriendDetailSideEffect.NavigateToEditExpense -> {
                    navController.navigate(Route.EditExpense(effect.transactionId))
                }

                is FriendDetailSideEffect.NavigateToViewExpense -> {
                    navController.navigate(Route.ViewExpense(effect.transactionId))
                }

                is FriendDetailSideEffect.ShowToast -> {
                    snackBarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface, // Base defaults to white
        snackbarHost = { SnackbarHost(snackBarHostState) },
        floatingActionButton = {
            // Dynamic FAB depending on mode
            AnimatedContent(
                targetState = uiState.isSelectionMode,
                label = "fab_anim"
            ) { isSelection ->
                if (isSelection) {
                    ExtendedFloatingActionButton(
                        onClick = { viewModel.onEvent(FriendDetailEvent.SettleSelectedClicked) },
                        containerColor = IncomeGreen, // Action color for settling
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = RoundedCornerShape(20.dp),
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.DoneAll,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "SETTLE ${uiState.selectedTransactionIds.size} ITEMS",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black
                        )
                    }
                } else {
                    ExtendedFloatingActionButton(
                        onClick = { viewModel.onEvent(FriendDetailEvent.AddRecordClicked) },
                        containerColor = MaterialTheme.colorScheme.primary, // Premium Indigo/Purple
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = RoundedCornerShape(20.dp),
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "ADD RECORD",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Crossfade(targetState = uiState.isLoading, label = "loading_fade") { isLoading ->
            if (isLoading) {
                LoadingState(modifier = Modifier.fillMaxSize())
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Extend dark background deep enough so the white surface overlaps it perfectly
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.4f)
                            .background(MaterialTheme.colorScheme.background)
                    )

                    FriendDetailContent(uiState, viewModel, innerPadding) {
                        showReminderDialog = true
                    }
                }
            }
        }
    }

    if (showReminderDialog) {
        ReminderScheduleDialog(
            onDismiss = {
                showReminderDialog = false
            },
            onSchedule = { delayMillis ->
                showReminderDialog = false
                viewModel.onEvent(FriendDetailEvent.ScheduleReminder(delayMillis))
            }
        )
    }
}

@Composable
private fun FriendDetailContent(
    uiState: FriendDetailUiState,
    viewModel: FriendDetailViewModel,
    innerPadding: PaddingValues,
    onOpenReminderDialog: () -> Unit
) {
    val summary = uiState.summary
    val netBalance = if (summary != null) summary.totalCredit - summary.totalDebit else 0.0
    val friendName = summary?.name ?: "Loading..."

    var showMenu by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = innerPadding.calculateTopPadding(),
            bottom = 120.dp
        )
    ) {
        // --- 1. IMMERSIVE DARK HEADER ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = 24.dp,
                        start = 24.dp,
                        end = 24.dp,
                        bottom = 16.dp
                    ) // Tighter bottom padding
            ) {
                Crossfade(targetState = uiState.isSelectionMode, label = "top_bar") { isSelection ->
                    if (isSelection) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable { viewModel.onEvent(FriendDetailEvent.ClearSelection) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Cancel",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(Modifier.width(16.dp))
                                Text(
                                    text = "${uiState.selectedTransactionIds.size} Selected",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }

                            // Set Reminder Button
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable { onOpenReminderDialog() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Alarm,
                                    contentDescription = "Set Reminder",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable { viewModel.onEvent(FriendDetailEvent.BackClicked) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.ChevronLeft,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // 3-Dot Dropdown Menu
                            Box {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surface)
                                        .clickable { showMenu = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.MoreVert,
                                        contentDescription = "Options",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                    offset = DpOffset(0.dp, 8.dp),
                                    modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "Delete Friend",
                                                color = ExpenseRed,
                                                fontWeight = FontWeight.Bold
                                            )
                                        },
                                        onClick = {
                                            showMenu = false
                                            viewModel.onEvent(FriendDetailEvent.DeleteFriendClicked)
                                        },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = null,
                                                tint = ExpenseRed
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = friendName,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Active Ledger",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // --- 2. THE BRIDGE OVERLAP ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface) // Baseline color layer
            ) {
                // Top dark backdrop cap
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(MaterialTheme.colorScheme.background)
                )

                // The main white content surface sheet
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 110.dp), // Pushes surface halfway down the card
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Spacer(modifier = Modifier.height(90.dp + 16.dp))
                }

                // The Premium Status Card floating smoothly on top of both layers
                LedgerStatusCard(
                    netBalance = netBalance,
                    onSettleAllClick = { viewModel.onEvent(FriendDetailEvent.SettleAllClicked) },
                    onRemindClick = onOpenReminderDialog,
                    modifier = Modifier
                        .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 24.dp)
                )
            }
        }

        // --- 3. TRANSACTIONS HEADER ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Transaction History",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // --- 4. THE TRANSACTION LIST ---
        if (uiState.transactions.isEmpty()) {
            item {
                Text(
                    text = "No transactions yet. Add a record to get started.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        } else {
            items(uiState.transactions, key = { it.id }) { transaction ->
                val isSelected = uiState.selectedTransactionIds.contains(transaction.id)

                TransactionReceiptItem(
                    transaction = transaction,
                    isSelectionMode = uiState.isSelectionMode,
                    isSelected = isSelected,
                    onClick = {
                        if (uiState.isSelectionMode) {
                            viewModel.onEvent(
                                FriendDetailEvent.ToggleTransactionSelection(
                                    transaction.id
                                )
                            )
                        } else {
                            viewModel.onEvent(FriendDetailEvent.ViewRecordClicked(transaction.id))
                        }
                    },
                    onLongClick = {
                        if (!uiState.isSelectionMode) {
                            viewModel.onEvent(
                                FriendDetailEvent.ToggleTransactionSelection(
                                    transaction.id
                                )
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun LedgerStatusCard(
    netBalance: Double,
    onSettleAllClick: () -> Unit,
    onRemindClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOwedToYou = netBalance > 0
    val isSettled = netBalance == 0.0

    val statusText = when {
        isSettled -> "ALL SETTLED UP"
        isOwedToYou -> "YOU ARE OWED"
        else -> "YOU OWE"
    }

    val accentColor = when {
        isSettled -> MaterialTheme.colorScheme.onSurfaceVariant
        isOwedToYou -> IncomeGreen
        else -> ExpenseRed
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .zIndex(1f), // Explicit layer override to prevent overlap clipping
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 14.dp, // High elevation for a soft, premium diffused glow
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "₹${"%,.0f".format(abs(netBalance))}",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 52.sp,
                    letterSpacing = (-2).sp
                ),
                color = accentColor
            )

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!isSettled) {
                    Button(
                        onClick = onRemindClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Remind",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = onSettleAllClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        Icons.Rounded.Handshake,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isSettled) "Send Money" else "Settle Up",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionReceiptItem(
    transaction: Transaction,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    var tagName = "General"
    var cleanDescription = transaction.description

    val tagMatch = Regex("\\[(.*?)]\\s*(.*)").find(transaction.description)
    if (tagMatch != null) {
        tagName = tagMatch.groupValues[1]
        cleanDescription = tagMatch.groupValues[2].takeIf { it.isNotBlank() } ?: "Record"
    }

    val icon: ImageVector = when {
        tagName.contains("food", ignoreCase = true) -> Icons.Rounded.Fastfood
        tagName.contains("commute", ignoreCase = true) -> Icons.Rounded.DirectionsCar
        tagName.contains("entertainment", ignoreCase = true) -> Icons.Rounded.LocalPlay
        tagName.contains("groceries", ignoreCase = true) -> Icons.Rounded.ShoppingCart
        tagName.contains("beverage", ignoreCase = true) -> Icons.Rounded.LocalCafe
        else -> Icons.AutoMirrored.Rounded.ReceiptLong
    }

    val isCredit = transaction.direction == TransactionDirection.CREDIT
    val amountColor = if (isCredit) IncomeGreen else ExpenseRed
    val directionText = if (isCredit) "You Paid" else "They Paid"

    val dateStr = Instant.ofEpochMilli(transaction.timestamp)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("dd MMM yyyy"))

    // SMOOTH ANIMATION 1: Spring fade for the background
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "bg_color"
    )

    Surface(
        color = backgroundColor,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // SMOOTH ANIMATION 2: Fixed width prevents the text from jumping when the icon changes size.
            Box(
                modifier = Modifier.width(52.dp),
                contentAlignment = Alignment.Center
            ) {
                // SMOOTH ANIMATION 3: Crossfade/Scale between the Category Icon and the Checkbox
                AnimatedContent(
                    targetState = isSelectionMode,
                    label = "icon_swap_anim"
                ) { selectionModeActive ->
                    if (selectionModeActive) {

                        // SMOOTH ANIMATION 4: The checkbox bounces and fades colors when tapped
                        val checkScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.2f else 1.0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            ),
                            label = "check_scale"
                        )
                        val checkTint by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(
                                alpha = 0.5f
                            ),
                            animationSpec = spring(stiffness = Spring.StiffnessLow),
                            label = "check_tint"
                        )

                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = checkTint,
                            modifier = Modifier
                                .size(28.dp)
                                .scale(checkScale)
                        )
                    } else {
                        // Original Circular Icon
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.width(16.dp))

            // --- Center: Description and Tags ---
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cleanDescription,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = tagName,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = directionText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // --- Right: Amount and Date ---
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isCredit) "+" else "-"}₹${"%,.0f".format(transaction.amount)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = amountColor
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ReminderScheduleDialog(
    onDismiss: () -> Unit,
    onSchedule: (delayMillis: Long) -> Unit
) {
    var selectedOption by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // In 1 minute
                ReminderOptionButton(
                    label = "In 1 minute",
                    isSelected = selectedOption == "1min",
                    onClick = { selectedOption = "1min" }
                )
                // In 1 hour
                ReminderOptionButton(
                    label = "In 1 hour",
                    isSelected = selectedOption == "1h",
                    onClick = { selectedOption = "1h" }
                )
                // Tomorrow
                ReminderOptionButton(
                    label = "Tomorrow",
                    isSelected = selectedOption == "tomorrow",
                    onClick = { selectedOption = "tomorrow" }
                )
                // In 3 days
                ReminderOptionButton(
                    label = "In 3 days",
                    isSelected = selectedOption == "3days",
                    onClick = { selectedOption = "3days" }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val delayMillis = when (selectedOption) {
                        "1min" -> TimeUnit.MINUTES.toMillis(1)
                        "1h" -> TimeUnit.HOURS.toMillis(1)
                        "tomorrow" -> TimeUnit.DAYS.toMillis(1)
                        "3days" -> TimeUnit.DAYS.toMillis(3)
                        else -> TimeUnit.HOURS.toMillis(1) // default
                    }
                    onSchedule(delayMillis)
                },
                enabled = selectedOption != null
            ) {
                Text("Schedule")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ReminderOptionButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}
