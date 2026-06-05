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
import dev.ajithgoveas.khatape.ui.theme.LocalKhataColors
import org.koin.androidx.compose.koinViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.LocalDate
import java.time.LocalTime
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.ui.window.DialogProperties

@Composable
fun FriendDetailScreen(
    friendId: Long,
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: FriendDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackBarHostState = remember { SnackbarHostState() }
    val khataColors = LocalKhataColors.current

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
                        containerColor = khataColors.income, // Action color for settling
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = CircleShape,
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
                LoadingState(
                    modifier = Modifier.fillMaxSize(),
                    type = dev.ajithgoveas.khatape.ui.components.SkeletonType.FRIEND_DETAIL
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Extend dark background deep enough so the white surface overlaps it perfectly
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.4f)
                            .background(khataColors.headerSurface)
                    )

                    FriendDetailContent(uiState, viewModel, innerPadding) {
                        showReminderDialog = true
                    }
                }
            }
        }
    }

    if (showReminderDialog) {
        TasksReminderBottomSheet(
            uiState = uiState,
            onDismiss = {
                showReminderDialog = false
            },
            onSchedule = { timestamp ->
                showReminderDialog = false
                viewModel.onEvent(
                    FriendDetailEvent.ScheduleReminder(
                        timestamp = timestamp,
                        selectedTransactionIds = uiState.selectedTransactionIds.toList()
                    )
                )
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
    val khataColors = LocalKhataColors.current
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
                                        .background(khataColors.onHeaderSurface.copy(alpha = 0.12f))
                                        .clickable { viewModel.onEvent(FriendDetailEvent.ClearSelection) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Cancel",
                                        tint = khataColors.onHeaderSurface
                                    )
                                }
                                Spacer(Modifier.width(16.dp))
                                Text(
                                    text = "${uiState.selectedTransactionIds.size} Selected",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = khataColors.onHeaderSurface
                                )
                            }

                            // Set Reminder Button
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(khataColors.onHeaderSurface.copy(alpha = 0.12f))
                                    .clickable { onOpenReminderDialog() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Alarm,
                                    contentDescription = "Set Reminder",
                                    tint = khataColors.onHeaderSurface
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
                                    .background(khataColors.onHeaderSurface.copy(alpha = 0.12f))
                                    .clickable { viewModel.onEvent(FriendDetailEvent.BackClicked) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.ChevronLeft,
                                    contentDescription = "Back",
                                    tint = khataColors.onHeaderSurface
                                )
                            }

                            // 3-Dot Dropdown Menu
                            Box {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(khataColors.onHeaderSurface.copy(alpha = 0.12f))
                                        .clickable { showMenu = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.MoreVert,
                                        contentDescription = "Options",
                                        tint = khataColors.onHeaderSurface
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
                                                color = khataColors.expense,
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
                                                tint = khataColors.expense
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
                    color = khataColors.onHeaderSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Active Ledger",
                    style = MaterialTheme.typography.labelMedium,
                    color = khataColors.onHeaderSurface.copy(alpha = 0.6f)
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
                        .background(khataColors.headerSurface)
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
                    },
                    modifier = Modifier.animateItem()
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
    val khataColors = LocalKhataColors.current
    val isOwedToYou = netBalance > 0
    val isSettled = netBalance == 0.0

    val statusText = when {
        isSettled -> "ALL SETTLED UP"
        isOwedToYou -> "YOU ARE OWED"
        else -> "YOU OWE"
    }

    val accentColor = when {
        isSettled -> MaterialTheme.colorScheme.onSurfaceVariant
        isOwedToYou -> khataColors.income
        else -> khataColors.expense
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .zIndex(1f), // Explicit layer override to prevent overlap clipping
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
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

    val khataColors = LocalKhataColors.current
    val isCredit = transaction.direction == TransactionDirection.CREDIT
    val amountColor = if (isCredit) khataColors.income else khataColors.expense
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
        modifier = modifier.fillMaxWidth()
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TasksReminderBottomSheet(
    uiState: FriendDetailUiState,
    onDismiss: () -> Unit,
    onSchedule: (timestamp: Long) -> Unit
) {
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedTime by remember { mutableStateOf(LocalTime.now().plusHours(1).withMinute(0)) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val summary = uiState.summary
    val friendName = summary?.name ?: "Friend"
    
    // Calculate display amount based on selection or net balance
    val selectedIds = uiState.selectedTransactionIds
    val displayAmount = if (selectedIds.isNotEmpty()) {
        val selectedTx = uiState.transactions.filter { it.id in selectedIds }
        val net = selectedTx.sumOf { tx ->
            if (tx.direction == TransactionDirection.CREDIT) tx.amount else -tx.amount
        }
        abs(net)
    } else {
        val netBalance = (summary?.totalCredit ?: 0.0) - (summary?.totalDebit ?: 0.0)
        abs(netBalance)
    }

    val subtitleText = if (selectedIds.isNotEmpty()) {
        "Reminder for $friendName • ₹${"%,.0f".format(displayAmount)} (${selectedIds.size} selected item${if (selectedIds.size > 1) "s" else ""})"
    } else {
        "Reminder for $friendName • ₹${"%,.0f".format(displayAmount)} (total balance)"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 48.dp, start = 24.dp, end = 24.dp, top = 8.dp)
        ) {
            // Header Info
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Schedule Reminder",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Date & Time pickers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Date Chip
                val dateStr = if (selectedDate == LocalDate.now()) {
                    "Today"
                } else if (selectedDate == LocalDate.now().plusDays(1)) {
                    "Tomorrow"
                } else {
                    selectedDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                }

                Surface(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = "Date Picker",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Time Chip
                val timeStr = selectedTime.format(DateTimeFormatter.ofPattern("hh:mm a"))
                Surface(
                    onClick = { showTimePicker = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = "Time Picker",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = timeStr,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text(
                        text = "Cancel",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                }

                Button(
                    onClick = {
                        val scheduledDateTime = LocalDateTime.of(selectedDate, selectedTime)
                        val timestamp = scheduledDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                        onSchedule(timestamp)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "Schedule",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }
    }

    // Date Picker Dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli(),
            selectableDates = remember {
                object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                        val date = Instant.ofEpochMilli(utcTimeMillis)
                            .atZone(ZoneId.of("UTC"))
                            .toLocalDate()
                        val today = LocalDate.now()
                        val maxDate = today.plusMonths(3)
                        return !date.isBefore(today) && !date.isAfter(maxDate)
                    }

                    override fun isSelectableYear(year: Int): Boolean {
                        val currentYear = LocalDate.now().year
                        return year >= currentYear && year <= currentYear + 1
                    }
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        selectedDate = Instant.ofEpochMilli(it)
                            .atZone(ZoneId.of("UTC"))
                            .toLocalDate()
                    }
                    showDatePicker = false
                }) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Time Picker Dialog
    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = selectedTime.hour,
            initialMinute = selectedTime.minute,
            is24Hour = false
        )

        TimePickerDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    selectedTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            TimePicker(state = timePickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit = {},
    content: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                content()
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    )
}
