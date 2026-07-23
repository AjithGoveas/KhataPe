package dev.ajithgoveas.khatape.ui.screen.dashboard

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.ajithgoveas.khatape.domain.model.FriendSummary
import dev.ajithgoveas.khatape.ui.components.AvatarIcon
import dev.ajithgoveas.khatape.ui.components.AvatarSize
import dev.ajithgoveas.khatape.ui.components.NotificationRationaleDialog
import dev.ajithgoveas.khatape.ui.components.ShimmerBlock
import dev.ajithgoveas.khatape.ui.components.charts.baseComponents.model.LegendPosition
import dev.ajithgoveas.khatape.ui.components.charts.barChart.BarChart
import dev.ajithgoveas.khatape.ui.components.charts.barChart.model.BarParameters
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.LineChart
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.model.LineParameters
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.model.LineType
import dev.ajithgoveas.khatape.ui.navigation.BottomNavigationBar
import dev.ajithgoveas.khatape.ui.theme.KhataSemanticColors
import dev.ajithgoveas.khatape.ui.theme.LocalKhataColors
import dev.ajithgoveas.khatape.ui.theme.LocalWindowSizeClass
import dev.ajithgoveas.khatape.ui.theme.WindowWidthSizeClass
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.compose.koinViewModel
import java.util.Calendar
import kotlin.math.abs

enum class MetricType {
    INCOME, EXPENSE
}

@Composable
fun DashboardScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = koinViewModel(),
    onCustomerClick: (Long) -> Unit = {},
    onRecentsClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val hasSeenRationale by viewModel.hasSeenNotificationRationale.collectAsStateWithLifecycle()

    var showRationale by remember(hasSeenRationale) { mutableStateOf(!hasSeenRationale) }
    var selectedMetricDetail by remember { mutableStateOf<MetricType?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            viewModel.onNotificationRationaleAction(granted)
        }
    )

    LaunchedEffect(Unit) {
        viewModel.sideEffect.collectLatest { effect ->
            when (effect) {
                is DashboardSideEffect.NavigateToFriend -> onCustomerClick(effect.friendId)
                is DashboardSideEffect.NavigateToFriendsList -> onRecentsClick()
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        if (uiState.isLoading) {
            DashboardLoadingSkeleton(innerPadding = innerPadding)
        } else {
            DashboardContent(
                state = uiState,
                innerPadding = innerPadding,
                onRefresh = viewModel::refresh,
                onFriendClick = viewModel::onNavigateToFriend,
                onViewAllClick = viewModel::onNavigateToFriendsList,
                onMetricClick = { metric -> selectedMetricDetail = metric }
            )
        }
    }

    // Interactive Line Graph Detail Bottom Sheet / Modal
    selectedMetricDetail?.let { metric ->
        ExpandedMetricGraphSheet(
            metricType = metric,
            state = uiState,
            onDismiss = { selectedMetricDetail = null }
        )
    }

    if (showRationale) {
        NotificationRationaleDialog(
            onEnable = {
                showRationale = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.onNotificationRationaleAction(true)
                }
            },
            onNotNow = {
                showRationale = false
                viewModel.onNotificationRationaleAction(false)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardContent(
    state: DashboardUiState,
    innerPadding: PaddingValues,
    onRefresh: () -> Unit,
    onFriendClick: (Long) -> Unit,
    onViewAllClick: () -> Unit,
    onMetricClick: (MetricType) -> Unit
) {
    val pullToRefreshState = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        state = pullToRefreshState,
        modifier = Modifier
            .fillMaxSize()
            .padding(top = innerPadding.calculateTopPadding())
    ) {
        DashboardBody(
            state = state,
            innerPadding = innerPadding,
            onFriendClick = onFriendClick,
            onViewAllClick = onViewAllClick,
            onMetricClick = onMetricClick
        )
    }
}

@Composable
private fun DashboardBody(
    state: DashboardUiState,
    innerPadding: PaddingValues,
    onFriendClick: (Long) -> Unit,
    onViewAllClick: () -> Unit,
    onMetricClick: (MetricType) -> Unit
) {
    val khataColors = LocalKhataColors.current
    val windowSize = LocalWindowSizeClass.current
    val widthClass = windowSize.widthSizeClass

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    val horizontalPadding = when (widthClass) {
        WindowWidthSizeClass.EXPANDED -> 48.dp
        WindowWidthSizeClass.MEDIUM -> 32.dp
        WindowWidthSizeClass.COMPACT -> 24.dp
    }

    val isCompact = widthClass == WindowWidthSizeClass.COMPACT

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding() + 40.dp)
    ) {
        // 1. Top Header Bar
        item {
            TopHeaderBar(
                greeting = greeting,
                userName = state.userName,
                horizontalPadding = horizontalPadding,
                khataColors = khataColors
            )
        }

        // 2. Large Tactile Hero Cards Carousel (300.dp x 195.dp)
        item {
            PastelHeroCarouselSection(
                userName = state.userName,
                netBalance = state.netBalance,
                totalReceivable = state.totalReceivable,
                totalPayable = state.totalPayable,
                horizontalPadding = horizontalPadding,
                khataColors = khataColors
            )
        }

        // 3. Large Interactive Line Graph Cards (Income & Expense)
        item {
            LargeInteractiveGraphCardsSection(
                totalReceivable = state.totalReceivable,
                totalPayable = state.totalPayable,
                horizontalPadding = horizontalPadding,
                khataColors = khataColors,
                onMetricClick = onMetricClick
            )
        }

        // 4. Quick Action Pills
        item {
            QuickActionBarSection(
                onAddFriendClick = onViewAllClick,
                horizontalPadding = horizontalPadding,
                khataColors = khataColors
            )
        }

        // 5. Weekly Flow Capsule Chart (Streamlined Weekly Focus)
        item {
            WeeklyFlowCapsuleSection(
                inbound = state.weeklyInbound,
                outbound = state.weeklyOutbound,
                labels = state.weeklyLabels,
                horizontalPadding = horizontalPadding,
                khataColors = khataColors
            )
        }

        // 6. Recent Ledgers Section Header
        item {
            SectionHeaderBar(
                title = "Recent Ledgers",
                actionText = "View All",
                onActionClick = onViewAllClick,
                horizontalPadding = horizontalPadding,
                khataColors = khataColors
            )
        }

        // 7. Recent Ledgers List Cards
        if (state.summaries.isEmpty()) {
            item {
                EmptyDashboardState(onAddClick = onViewAllClick, khataColors = khataColors)
            }
        } else if (isCompact) {
            items(state.summaries, key = { it.friendId }) { summary ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    FriendLedgerCardRow(
                        summary = summary,
                        onClick = { onFriendClick(summary.friendId) },
                        khataColors = khataColors,
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .padding(horizontal = horizontalPadding, vertical = 5.dp)
                    )
                }
            }
        } else {
            val chunks = state.summaries.chunked(2)
            items(chunks, key = { it.firstOrNull()?.friendId ?: 0 }) { chunk ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp)
                            .padding(horizontal = horizontalPadding, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        chunk.forEach { summary ->
                            FriendLedgerCardRow(
                                summary = summary,
                                onClick = { onFriendClick(summary.friendId) },
                                khataColors = khataColors,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (chunk.size < 2) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopHeaderBar(
    greeting: String,
    userName: String,
    horizontalPadding: Dp,
    khataColors: KhataSemanticColors,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
                .padding(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Menu Squircle Button
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = khataColors.carbonSurface,
                border = BorderStroke(1.dp, khataColors.borderSubtle),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = "Menu",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Center Title & Greeting
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (userName.isBlank()) "KhataPe" else userName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Right Avatar Squircle Frame
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = khataColors.carbonSurface,
                border = BorderStroke(1.dp, khataColors.borderSubtle),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AvatarIcon(
                        name = if (userName.isBlank()) "K" else userName,
                        size = AvatarSize.S,
                        containerColor = khataColors.carbonSurface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun PastelHeroCarouselSection(
    userName: String,
    netBalance: Double,
    totalReceivable: Double,
    totalPayable: Double,
    horizontalPadding: Dp,
    khataColors: KhataSemanticColors,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Card 1: Ice Sky (Net Position Hero Card - 300.dp x 195.dp)
                item {
                    LargePastelHeroCard(
                        title = "NET POSITION",
                        amount = netBalance,
                        subtitle = when {
                            netBalance > 0 -> "Owed to you in total"
                            netBalance < 0 -> "You owe in total"
                            else -> "All accounts settled"
                        },
                        holderName = if (userName.isBlank()) "Chaitanya V" else userName,
                        backgroundColor = khataColors.pastelIceSky,
                        accentColor = khataColors.pastelIceSkyText,
                        icon = Icons.Rounded.AccountBalanceWallet
                    )
                }

                // Card 2: Soft Lavender (Receivable Card - 300.dp x 195.dp)
                item {
                    LargePastelHeroCard(
                        title = "TO RECEIVE",
                        amount = totalReceivable,
                        subtitle = "Pending Inflow Accounts",
                        holderName = "Active Inflows",
                        backgroundColor = khataColors.pastelLavender,
                        accentColor = khataColors.pastelLavenderText,
                        icon = Icons.AutoMirrored.Rounded.TrendingUp
                    )
                }

                // Card 3: Blush Rose (Payable Card - 300.dp x 195.dp)
                item {
                    LargePastelHeroCard(
                        title = "TO PAY",
                        amount = totalPayable,
                        subtitle = "Pending Outflow Accounts",
                        holderName = "Active Outflows",
                        backgroundColor = khataColors.pastelBlushRose,
                        accentColor = khataColors.pastelBlushRoseText,
                        icon = Icons.AutoMirrored.Rounded.TrendingDown
                    )
                }
            }
        }
    }
}

@Composable
private fun LargePastelHeroCard(
    title: String,
    amount: Double,
    subtitle: String,
    holderName: String,
    backgroundColor: Color,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val prefix = when {
        amount > 0 -> "+"
        amount < 0 -> "-"
        else -> ""
    }

    Surface(
        modifier = modifier
            .width(310.dp)
            .height(220.dp),
        shape = RoundedCornerShape(28.dp),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Double Circle Brand Logo Badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0F172A).copy(alpha = 0.7f))
                    )
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .padding(start = 12.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0F172A).copy(alpha = 0.35f))
                    )
                }

                Surface(
                    color = accentColor.copy(alpha = 0.15f),
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Black,
                            color = accentColor,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Column {
                Text(
                    text = "${prefix}₹${"%,.0f".format(abs(amount))}",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = (-1.5).sp,
                        fontSize = 32.sp
                    ),
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF475569)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = holderName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "CARD NO: 1325 8473",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}

@Composable
private fun LargeInteractiveGraphCardsSection(
    totalReceivable: Double,
    totalPayable: Double,
    horizontalPadding: Dp,
    khataColors: KhataSemanticColors,
    onMetricClick: (MetricType) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
                .padding(horizontal = horizontalPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Large Interactive Expense Card (300.dp x 195.dp matching carousel)
            LargeLineGraphCard(
                title = "Total Expense Flow",
                amount = totalPayable,
                label = "Expense",
                color = khataColors.expense,
                khataColors = khataColors,
                onClick = { onMetricClick(MetricType.EXPENSE) }
            )

            // Large Interactive Income Card (300.dp x 195.dp matching carousel)
            LargeLineGraphCard(
                title = "Total Income Flow",
                amount = totalReceivable,
                label = "Income",
                color = khataColors.income,
                khataColors = khataColors,
                onClick = { onMetricClick(MetricType.INCOME) }
            )
        }
    }
}

@Composable
private fun LargeLineGraphCard(
    title: String,
    amount: Double,
    label: String,
    color: Color,
    khataColors: KhataSemanticColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp),
        shape = RoundedCornerShape(28.dp),
        color = khataColors.carbonSurface,
        border = BorderStroke(1.dp, khataColors.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.2.sp
                )

                Surface(
                    color = color.copy(alpha = 0.15f),
                    shape = CircleShape
                ) {
                    Text(
                        text = "Tap for Analytics",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = color,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // High-Definition Vector Line Curve Graph
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                val path = Path().apply {
                    moveTo(0f, size.height * 0.8f)
                    cubicTo(
                        size.width * 0.2f, size.height * 0.2f,
                        size.width * 0.4f, size.height * 0.9f,
                        size.width * 0.6f, size.height * 0.3f
                    )
                    cubicTo(
                        size.width * 0.75f, size.height * 0.7f,
                        size.width * 0.9f, size.height * 0.1f,
                        size.width, size.height * 0.4f
                    )
                }
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        pathEffect = PathEffect.cornerPathEffect(6.dp.toPx())
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "₹${"%,.0f".format(amount)}",
                    style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FontFamily.Monospace),
                    fontWeight = FontWeight.Black,
                    color = color
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpandedMetricGraphSheet(
    metricType: MetricType,
    state: DashboardUiState,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isIncome = metricType == MetricType.INCOME
    val title = if (isIncome) "Income Analytics" else "Expense Analytics"
    val amount = if (isIncome) state.totalReceivable else state.totalPayable
    val color = if (isIncome) Color(0xFF10B981) else Color(0xFFF43F5E)
    val weeklyData = if (isIncome) state.weeklyInbound else state.weeklyOutbound
    val labels = state.weeklyLabels.ifEmpty { listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF18191C),
        scrimColor = Color.Black.copy(alpha = 0.6f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = "Weekly Flow Breakdown",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8)
                    )
                }

                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = Color(0xFF222428),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF222428)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "TOTAL ${if (isIncome) "INFLOW" else "OUTFLOW"}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF94A3B8),
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "₹${"%,.0f".format(amount)}",
                        style = MaterialTheme.typography.displayMedium.copy(fontFamily = FontFamily.Monospace),
                        fontWeight = FontWeight.Black,
                        color = color
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "7-Day Trend Line",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Expanded High-Definition Interactive Line Chart
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF222428),
                border = BorderStroke(1.dp, Color(0xFF33363F))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    val lineParams = LineParameters(
                        label = title,
                        data = if (weeklyData.isEmpty()) List(7) { 0.0 } else weeklyData,
                        lineColor = color,
                        lineType = LineType.CURVED_LINE,
                        lineShadow = true
                    )

                    LineChart(
                        linesParameters = listOf(lineParams),
                        xAxisData = labels,
                        isGrid = false,
                        showYAxis = true,
                        showXAxis = true,
                        legendPosition = LegendPosition.DISAPPEAR,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun QuickActionBarSection(
    onAddFriendClick: () -> Unit,
    horizontalPadding: Dp,
    khataColors: KhataSemanticColors,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
                .padding(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Primary Add Entry Pill (Pure White)
            Surface(
                onClick = onAddFriendClick,
                modifier = Modifier.weight(1.2f),
                shape = CircleShape,
                color = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        tint = Color(0xFF0F172A),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Add Entry / Friend",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A)
                    )
                }
            }

            // Secondary Settle Up Pill (Carbon Dark)
            Surface(
                onClick = onAddFriendClick,
                modifier = Modifier.weight(1f),
                shape = CircleShape,
                color = khataColors.carbonSurface,
                border = BorderStroke(1.dp, khataColors.borderSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Settle Up",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyFlowCapsuleSection(
    inbound: List<Double>,
    outbound: List<Double>,
    labels: List<String>,
    horizontalPadding: Dp,
    khataColors: KhataSemanticColors,
    modifier: Modifier = Modifier
) {
    val totalInbound = inbound.sum()
    val totalOutbound = outbound.sum()
    val displayLabels = labels.ifEmpty { listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat") }

    // Find peak activity day index
    val peakDayIndex = remember(inbound, outbound) {
        val combined = inbound.zip(outbound) { i, o -> i + o }
        combined.indexOfMaxOrNull()
    }
    val peakDayName = if (peakDayIndex != null && peakDayIndex in displayLabels.indices) displayLabels[peakDayIndex] else null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
                .padding(horizontal = horizontalPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Weekly Analytics",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (peakDayName != null) {
                        Text(
                            text = "Peak activity on $peakDayName",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = khataColors.income
                        )
                    }
                }

                // Locked Weekly Focus Pill
                Surface(
                    shape = CircleShape,
                    color = Color.White
                ) {
                    Text(
                        text = "7-Day Flow",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = khataColors.carbonSurface,
                border = BorderStroke(1.dp, khataColors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Header Summary Row (Inbound & Outbound Pill Badges)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                color = khataColors.income.copy(alpha = 0.15f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "In: +₹${"%,.0f".format(totalInbound)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = khataColors.income,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                color = khataColors.expense.copy(alpha = 0.15f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "Out: -₹${"%,.0f".format(totalOutbound)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = khataColors.expense,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LegendDot(label = "Inbound", color = khataColors.income)
                            LegendDot(label = "Outbound", color = khataColors.expense)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (inbound.isEmpty() && outbound.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No transaction flow data for this week",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        val allValues = inbound + outbound
                        val maxVal = allValues.maxOrNull()?.let { if (it == 0.0) 1.0 else it } ?: 1.0
                        val yRange = (maxVal * 1.2).toInt().coerceAtLeast(1)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        ) {
                            BarChart(
                                chartParameters = listOf(
                                    BarParameters("To Get", inbound, khataColors.income),
                                    BarParameters("To Give", outbound, khataColors.expense)
                                ),
                                xAxisData = displayLabels,
                                isShowGrid = false,
                                showYAxis = false,
                                showXAxis = true,
                                animateChart = true,
                                legendPosition = LegendPosition.DISAPPEAR,
                                barCornerRadius = 10.dp,
                                yAxisRange = yRange
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun List<Double>.indexOfMaxOrNull(): Int? {
    if (isEmpty()) return null
    var maxIdx = 0
    var maxVal = this[0]
    for (i in 1 until size) {
        if (this[i] > maxVal) {
            maxVal = this[i]
            maxIdx = i
        }
    }
    return if (maxVal > 0.0) maxIdx else null
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SectionHeaderBar(
    title: String,
    actionText: String,
    onActionClick: () -> Unit,
    horizontalPadding: Dp,
    khataColors: KhataSemanticColors,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
                .padding(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                onClick = onActionClick,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = actionText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FriendLedgerCardRow(
    summary: FriendSummary,
    onClick: () -> Unit,
    khataColors: KhataSemanticColors,
    modifier: Modifier = Modifier
) {
    val netAmount = summary.totalCredit - summary.totalDebit
    val isPositive = netAmount > 0
    val isSettled = netAmount == 0.0

    val amountColor = when {
        isSettled -> MaterialTheme.colorScheme.onSurfaceVariant
        isPositive -> khataColors.income
        else -> khataColors.expense
    }

    val statusText = when {
        isPositive -> "Owes you"
        isSettled -> "Settled"
        else -> "You owe"
    }

    val statusBg = when {
        isSettled -> MaterialTheme.colorScheme.surfaceVariant
        isPositive -> khataColors.income.copy(alpha = 0.15f)
        else -> khataColors.expense.copy(alpha = 0.15f)
    }

    val statusTextColor = when {
        isSettled -> MaterialTheme.colorScheme.onSurfaceVariant
        isPositive -> khataColors.income
        else -> khataColors.expense
    }

    Surface(
        onClick = onClick,
        color = khataColors.carbonSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, khataColors.borderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarIcon(
                name = summary.name,
                size = AvatarSize.M,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = statusTextColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                val prefix = if (isPositive) "+" else if (isSettled) "" else "-"
                Text(
                    text = "${prefix}₹${"%,.0f".format(abs(netAmount))}",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace),
                    fontWeight = FontWeight.Black,
                    color = amountColor
                )
            }
        }
    }
}

@Composable
private fun EmptyDashboardState(
    onAddClick: () -> Unit,
    khataColors: KhataSemanticColors,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(khataColors.carbonSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.AccountBalanceWallet,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "No Active Ledgers",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Start tracking your peer-to-peer\nexpenses with friends",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))

        Surface(
            onClick = onAddClick,
            shape = CircleShape,
            color = Color.White
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Rounded.PersonAdd,
                    contentDescription = null,
                    tint = Color(0xFF0F172A),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Add Your First Friend",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0F172A)
                )
            }
        }
    }
}

@Composable
private fun DashboardLoadingSkeleton(innerPadding: PaddingValues) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding() + 40.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = innerPadding.calculateTopPadding() + 16.dp, bottom = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShimmerBlock(width = 48.dp, height = 48.dp, cornerRadius = 16.dp)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ShimmerBlock(width = 90.dp, height = 12.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        ShimmerBlock(width = 130.dp, height = 20.dp)
                    }
                    ShimmerBlock(width = 48.dp, height = 48.dp, cornerRadius = 16.dp)
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                ShimmerBlock(
                    width = 300.dp,
                    height = 195.dp,
                    modifier = Modifier.padding(horizontal = 24.dp),
                    cornerRadius = 28.dp
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ShimmerBlock(width = Dp.Unspecified, height = 48.dp, modifier = Modifier.weight(1.2f), cornerRadius = 50.dp)
                    ShimmerBlock(width = Dp.Unspecified, height = 48.dp, modifier = Modifier.weight(1f), cornerRadius = 50.dp)
                }
            }
        }

        repeat(3) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp)
                            .padding(horizontal = 24.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ShimmerBlock(width = 48.dp, height = 48.dp, cornerRadius = 16.dp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            ShimmerBlock(width = 120.dp, height = 16.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            ShimmerBlock(width = 70.dp, height = 12.dp)
                        }
                        ShimmerBlock(width = 80.dp, height = 18.dp)
                    }
                }
            }
        }
    }
}
