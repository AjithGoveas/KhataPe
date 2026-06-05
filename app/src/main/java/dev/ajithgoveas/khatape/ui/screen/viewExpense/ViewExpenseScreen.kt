package dev.ajithgoveas.khatape.ui.screen.viewExpense

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
import dev.ajithgoveas.khatape.ui.components.ErrorState
import dev.ajithgoveas.khatape.ui.components.LoadingState
import dev.ajithgoveas.khatape.ui.navigation.Route
import dev.ajithgoveas.khatape.ui.theme.LocalKhataColors
import kotlinx.coroutines.delay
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
    val khataColors = LocalKhataColors.current

    LaunchedEffect(expenseId) {
        viewModel.onEvent(ViewExpenseEvent.LoadExpense(expenseId))
    }

    LaunchedEffect(Unit) {
        viewModel.sideEffects.collect { effect ->
            when (effect) {
                is ViewExpenseSideEffect.NavigateBack -> navController.popBackStack()
                is ViewExpenseSideEffect.ShowToast -> snackBarHostState.showSnackbar(effect.message)
                is ViewExpenseSideEffect.NavigateToEdit -> navController.navigate(
                    Route.EditExpense(effect.expenseId)
                )

                is ViewExpenseSideEffect.TransactionSettled -> showSuccessOverlay = true
            }
        }
    }

    // --- Premium staggered animation schedule ---
    var showHero by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }
    var showCta by remember { mutableStateOf(false) }

    val isTxnReady = uiState.transaction != null && !uiState.isLoading && !uiState.isError

    LaunchedEffect(isTxnReady) {
        if (isTxnReady) {
            showHero = true
            delay(150)
            showDetails = true
            delay(150)
            showCta = true
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackBarHostState) },
        bottomBar = {
            if (isTxnReady) {
                val txn = uiState.transaction!!
                AnimatedVisibility(
                    visible = showCta,
                    enter = fadeIn(tween(400)) + slideInVertically(
                        initialOffsetY = { it / 3 },
                        animationSpec = tween(400)
                    ),
                    exit = fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        AnimatedContent(
                            targetState = txn.isSettled,
                            transitionSpec = {
                                fadeIn(tween(300)) togetherWith fadeOut(tween(300))
                            },
                            label = "cta_settle"
                        ) { isSettled ->
                            if (!isSettled) {
                                Button(
                                    onClick = { viewModel.onEvent(ViewExpenseEvent.SettleClicked) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "MARK AS SETTLED",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            } else {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    color = khataColors.income.copy(alpha = 0.1f),
                                    border = BorderStroke(1.dp, khataColors.income.copy(alpha = 0.2f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = khataColors.income,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "TRANSACTION CLEARED",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Black,
                                            color = khataColors.income,
                                            letterSpacing = 0.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            uiState.isLoading -> LoadingState(
                modifier = Modifier.fillMaxSize(),
                type = dev.ajithgoveas.khatape.ui.components.SkeletonType.VIEW_EXPENSE
            )
            uiState.isError || uiState.transaction == null -> ErrorState(
                errorText = uiState.errorMessage ?: "Entry not found.",
                modifier = Modifier.fillMaxSize()
            )

            else -> {
                val txn = uiState.transaction!!
                val friend = uiState.friend
                val isCredit = txn.direction == TransactionDirection.CREDIT
                val accentColor = if (isCredit) khataColors.income else khataColors.expense

                // --- Parsing tags out of description ---
                var categoryName = "General"
                var cleanDescription = txn.description
                val tagMatch = Regex("\\[(.*?)]\\s*(.*)").find(txn.description)
                if (tagMatch != null) {
                    categoryName = tagMatch.groupValues[1]
                    cleanDescription =
                        tagMatch.groupValues[2].takeIf { it.isNotBlank() } ?: "No additional notes"
                } else if (cleanDescription.isBlank()) {
                    cleanDescription = "No description provided."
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

                // --- Animated amount entry effect ---
                val animatedAmount by animateFloatAsState(
                    targetValue = if (showHero) txn.amount.toFloat() else 0f,
                    animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
                    label = "amount_roll"
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    // ─────────────────────────────────────────────────────────────
                    // 1. IMMERSIVE HERO AREA (Matching background color tokens)
                    // ─────────────────────────────────────────────────────────────
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(khataColors.headerSurface)
                            .padding(top = innerPadding.calculateTopPadding() + 8.dp)
                    ) {
                        // ── Top Navigation Row ──
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(khataColors.onHeaderSurface.copy(alpha = 0.12f))
                                    .clickable { navController.popBackStack() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronLeft,
                                    contentDescription = "Back",
                                    tint = khataColors.onHeaderSurface,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(khataColors.onHeaderSurface.copy(alpha = 0.12f))
                                        .clickable { viewModel.onEvent(ViewExpenseEvent.EditClicked) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit",
                                        tint = khataColors.onHeaderSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(khataColors.expense.copy(alpha = 0.15f))
                                        .clickable { viewModel.onEvent(ViewExpenseEvent.DeleteClicked) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = khataColors.expense,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        AnimatedVisibility(
                            visible = showHero,
                            enter = fadeIn(tween(500)) + slideInVertically(
                                initialOffsetY = { -it / 3 },
                                animationSpec = tween(500)
                            )
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // ── Ledger Transaction Pill ──
                                Row(
                                    modifier = Modifier.padding(horizontal = 24.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50.dp),
                                        color = accentColor.copy(alpha = 0.15f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 6.dp
                                            ),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isCredit) Icons.AutoMirrored.Rounded.TrendingUp
                                                else Icons.AutoMirrored.Rounded.TrendingDown,
                                                contentDescription = null,
                                                tint = accentColor,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (isCredit) "YOU PAID" else "THEY PAID",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Black,
                                                color = accentColor,
                                                letterSpacing = 0.8.sp
                                            )
                                        }
                                    }

                                    if (txn.isSettled) {
                                        Surface(
                                            shape = RoundedCornerShape(50.dp),
                                            color = khataColors.income.copy(alpha = 0.15f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(
                                                    horizontal = 12.dp,
                                                    vertical = 6.dp
                                                ),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = khataColors.income,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "CLEARED",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Black,
                                                    color = khataColors.income,
                                                    letterSpacing = 0.8.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // ── Big Animated Amount ──
                                Text(
                                    text = "₹${"%,.2f".format(animatedAmount)}",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 56.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = (-2.5).sp
                                    ),
                                    color = khataColors.onHeaderSurface,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // ── Context Subtitle (Friend Name + Date) ──
                                val shortDate = Instant.ofEpochMilli(txn.timestamp)
                                    .atZone(ZoneId.systemDefault())
                                    .format(DateTimeFormatter.ofPattern("d MMMM yyyy"))

                                Row(
                                    modifier = Modifier.padding(horizontal = 24.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                khataColors.onHeaderSurface.copy(
                                                    alpha = 0.15f
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = (friend?.name ?: "U").first().toString()
                                                .uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp
                                            ),
                                            fontWeight = FontWeight.Black,
                                            color = khataColors.onHeaderSurface
                                        )
                                    }
                                    Text(
                                        text = "With ${friend?.name ?: "Unknown friend"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = khataColors.onHeaderSurface.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        text = "·",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = khataColors.onHeaderSurface.copy(alpha = 0.4f)
                                    )
                                    Text(
                                        text = shortDate,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = khataColors.onHeaderSurface.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(36.dp))
                    }

                    // ─────────────────────────────────────────────────────────────
                    // 2. OVERLAPPING TRANSITION BRIDGE
                    // ─────────────────────────────────────────────────────────────
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(khataColors.headerSurface)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }

                    // ─────────────────────────────────────────────────────────────
                    // 3. INFORMATION BODY (Staggered Details Card)
                    // ─────────────────────────────────────────────────────────────
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AnimatedVisibility(
                            visible = showDetails,
                            enter = fadeIn(tween(500)) + slideInVertically(
                                initialOffsetY = { it / 6 },
                                animationSpec = tween(500)
                            )
                        ) {
                            val formattedFullDate = Instant.ofEpochMilli(txn.timestamp)
                                .atZone(ZoneId.systemDefault())
                                .format(DateTimeFormatter.ofPattern("dd MMM yyyy  ·  hh:mm a"))

                            DetailsCard(
                                categoryIcon = categoryIcon,
                                categoryName = categoryName,
                                formattedDate = formattedFullDate,
                                note = cleanDescription
                            )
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

// ─────────────────────────────────────────────────────────────────────────────
// Private Helper UI Composable
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DetailsCard(
    categoryIcon: ImageVector,
    categoryName: String,
    formattedDate: String,
    note: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Category Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "CATEGORY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = categoryName,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            )

            // Date & Time Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "DATE & TIME",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (note.isNotBlank() && note != "No description provided.") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                )

                // Notes Block
                Column {
                    Text(
                        text = "NOTES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(24.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(MaterialTheme.colorScheme.secondary)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}