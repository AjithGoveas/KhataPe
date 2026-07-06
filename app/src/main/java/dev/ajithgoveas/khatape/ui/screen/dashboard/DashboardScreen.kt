package dev.ajithgoveas.khatape.ui.screen.dashboard

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import dev.ajithgoveas.khatape.domain.model.FriendSummary
import dev.ajithgoveas.khatape.domain.usecase.analytics.TrendResult
import dev.ajithgoveas.khatape.ui.components.AnalyticsCard
import dev.ajithgoveas.khatape.ui.components.AvatarIcon
import dev.ajithgoveas.khatape.ui.components.AvatarSize
import dev.ajithgoveas.khatape.ui.components.DynamicSearchBar
import dev.ajithgoveas.khatape.ui.components.NotificationRationaleDialog
import dev.ajithgoveas.khatape.ui.components.charts.baseComponents.model.LegendPosition
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.LineChart
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.model.LineParameters
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.model.LineType
import dev.ajithgoveas.khatape.ui.navigation.BottomNavigationBar
import dev.ajithgoveas.khatape.ui.navigation.AdaptiveNavigationRail
import dev.ajithgoveas.khatape.ui.theme.LocalKhataColors
import dev.ajithgoveas.khatape.ui.theme.LocalWindowSizeClass
import dev.ajithgoveas.khatape.ui.theme.WindowWidthSizeClass
import org.koin.androidx.compose.koinViewModel
import kotlin.math.abs

@Composable
fun DashboardScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = koinViewModel(),
    onCustomerClick: (Long) -> Unit = {},
    onRecentsClick: () -> Unit
) {
    val summaries by viewModel.summaries.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val hasSeenRationale by viewModel.hasSeenNotificationRationale.collectAsStateWithLifecycle()
    val netWorthTrendState by viewModel.netWorthTrend.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    var showRationale by remember(hasSeenRationale) { mutableStateOf(!hasSeenRationale) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            viewModel.onNotificationRationaleAction(granted)
        }
    )

    val visibleState = remember {
        MutableTransitionState(initialState = false).apply { targetState = true }
    }

    val balanceState by remember(summaries) {
        derivedStateOf {
            val receivable = summaries.filter { it.totalCredit > it.totalDebit }
                .sumOf { it.totalCredit - it.totalDebit }
            val payable = summaries.filter { it.totalDebit > it.totalCredit }
                .sumOf { it.totalDebit - it.totalCredit }
            Triple(receivable, payable, receivable - payable)
        }
    }
    val (totalReceivable, totalPayable, netBalance) = balanceState

    val filteredSummaries = remember(summaries, searchQuery) {
        if (searchQuery.isBlank()) summaries
        else summaries.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    val windowSize = LocalWindowSizeClass.current
    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.COMPACT

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            DashboardContent(
                userName = userName,
                summaries = filteredSummaries,
                netWorthTrendState = netWorthTrendState,
                totalReceivable = totalReceivable,
                totalPayable = totalPayable,
                netBalance = netBalance,
                visibleState = visibleState,
                innerPadding = innerPadding,
                onCustomerClick = onCustomerClick,
                onRecentsClick = onRecentsClick,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                isSearchActive = isSearchActive,
                onToggleSearch = {
                    isSearchActive = it
                    if (!it) searchQuery = ""
                }
            )
        }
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

@Composable
private fun DashboardContent(
    userName: String,
    summaries: List<FriendSummary>,
    netWorthTrendState: TrendResult,
    totalReceivable: Double,
    totalPayable: Double,
    netBalance: Double,
    visibleState: MutableTransitionState<Boolean>,
    innerPadding: PaddingValues,
    onCustomerClick: (Long) -> Unit,
    onRecentsClick: () -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isSearchActive: Boolean,
    onToggleSearch: (Boolean) -> Unit
) {
    val khataColors = LocalKhataColors.current
    val windowSize = LocalWindowSizeClass.current
    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.COMPACT

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding() + 40.dp)
    ) {
        item {
            DashboardHeader(
                userName = userName,
                netBalance = netBalance,
                netWorthTrendState = netWorthTrendState,
                visibleState = visibleState,
                innerPadding = innerPadding,
                searchQuery = searchQuery,
                onSearchQueryChange = onSearchQueryChange,
                isSearchActive = isSearchActive,
                onToggleSearch = onToggleSearch
            )
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(khataColors.headerSurface),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 65.dp),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Spacer(modifier = Modifier.height(80.dp))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .padding(horizontal = 24.dp)
                ) {
                    AnalyticsCard(
                        totalPayable = totalPayable.toInt(),
                        totalReceivable = totalReceivable.toInt(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.TopCenter
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSearchActive) "Search Results" else "Recent Ledgers",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!isSearchActive) {
                        Text(
                            text = "View All",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onRecentsClick() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        if (summaries.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 840.dp)) {
                        if (isSearchActive) {
                            EmptySearchState()
                        } else {
                            EmptyDashboardState(onAddClick = onRecentsClick)
                        }
                    }
                }
            }
        } else {
            if (isCompact) {
                items(summaries, key = { it.friendId }) { summary ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(modifier = Modifier.widthIn(max = 840.dp)) {
                            DesignTransactionItem(
                                summary = summary,
                                onClick = { onCustomerClick(summary.friendId) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            } else {
                val chunks = summaries.chunked(2)
                items(chunks) { chunk ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 840.dp)
                                .padding(horizontal = 24.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            for (summary in chunk) {
                                DesignTransactionItem(
                                    summary = summary,
                                    onClick = { onCustomerClick(summary.friendId) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .animateItem()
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
}

@Composable
private fun DashboardHeader(
    userName: String,
    netBalance: Double,
    netWorthTrendState: TrendResult,
    visibleState: MutableTransitionState<Boolean>,
    innerPadding: PaddingValues,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isSearchActive: Boolean,
    onToggleSearch: (Boolean) -> Unit
) {
    val khataColors = LocalKhataColors.current
    val windowSize = LocalWindowSizeClass.current
    val isCompact = windowSize.widthSizeClass == WindowWidthSizeClass.COMPACT

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(khataColors.headerSurface)
            .padding(top = innerPadding.calculateTopPadding() + 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 840.dp)
        ) {
            // Top Profile Section / Search Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(56.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = isSearchActive,
                    transitionSpec = {
                        fadeIn(tween(300)) togetherWith fadeOut(tween(300))
                    },
                    label = "HeaderSearchAnim"
                ) { active ->
                    if (active) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconButton(
                                onClick = { onToggleSearch(false) },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(khataColors.onHeaderSurface.copy(alpha = 0.12f))
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Close Search",
                                    tint = khataColors.onHeaderSurface
                                )
                            }
                            DynamicSearchBar(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                placeholder = "Search ledgers...",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AvatarIcon(
                                    name = userName,
                                    size = AvatarSize.M,
                                    containerColor = khataColors.onHeaderSurface.copy(alpha = 0.12f),
                                    contentColor = khataColors.onHeaderSurface
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Good Morning,",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = khataColors.onHeaderSurface.copy(alpha = 0.6f),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = userName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = khataColors.onHeaderSurface
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onToggleSearch(true) },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(khataColors.onHeaderSurface.copy(alpha = 0.12f))
                            ) {
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = "Search",
                                    tint = khataColors.onHeaderSurface
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (isCompact) {
                // Balance Section
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text(
                        text = "NET POSITION",
                        style = MaterialTheme.typography.labelSmall,
                        color = khataColors.onHeaderSurface.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "₹${"%,.0f".format(abs(netBalance))}",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1.5).sp
                        ),
                        color = khataColors.onHeaderSurface
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Line Chart
                AnimatedVisibility(
                    visibleState = visibleState,
                    enter = fadeIn(tween(1000, 200)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .padding(horizontal = 8.dp)
                ) {
                    val (lineParams, xAxisLabels) = remember(netWorthTrendState) {
                        processTrendData(netWorthTrendState, khataColors.onHeaderSurface)
                    }

                    LineChart(
                        linesParameters = listOf(lineParams),
                        xAxisData = xAxisLabels,
                        isGrid = false,
                        showYAxis = false,
                        showXAxis = true,
                        legendPosition = LegendPosition.DISAPPEAR,
                        xAxisStyle = MaterialTheme.typography.labelSmall.copy(
                            color = khataColors.onHeaderSurface.copy(alpha = 0.4f),
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp
                        )
                    )
                }
            } else {
                // Wide Screen Side-By-Side Layout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Balance Column
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NET POSITION",
                            style = MaterialTheme.typography.labelSmall,
                            color = khataColors.onHeaderSurface.copy(alpha = 0.6f),
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "₹${"%,.0f".format(abs(netBalance))}",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-1.5).sp
                            ),
                            color = khataColors.onHeaderSurface
                        )
                    }

                    // Chart Column
                    Box(modifier = Modifier.weight(1.2f)) {
                        androidx.compose.animation.AnimatedVisibility(
                            visibleState = visibleState,
                            enter = fadeIn(tween(1000, 200)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        ) {
                            val (lineParams, xAxisLabels) = remember(netWorthTrendState) {
                                processTrendData(netWorthTrendState, khataColors.onHeaderSurface)
                            }

                            LineChart(
                                linesParameters = listOf(lineParams),
                                xAxisData = xAxisLabels,
                                isGrid = false,
                                showYAxis = false,
                                showXAxis = true,
                                legendPosition = LegendPosition.DISAPPEAR,
                                xAxisStyle = MaterialTheme.typography.labelSmall.copy(
                                    color = khataColors.onHeaderSurface.copy(alpha = 0.4f),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = khataColors.onHeaderSurface.copy(alpha = 0.4f),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Account equity trend over last 7 days",
                    style = MaterialTheme.typography.labelSmall,
                    color = khataColors.onHeaderSurface.copy(alpha = 0.4f),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun processTrendData(
    trendState: TrendResult,
    color: androidx.compose.ui.graphics.Color
): Pair<LineParameters, List<String>> {
    val fallbackXLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    return when (trendState) {
        is TrendResult.Success -> {
            val sdf = java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault())
            val dayNameFormatter = java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault())

            val trendPoints = trendState.labels.zip(trendState.lineParameters.data)
                .mapNotNull { (lbl, valStr) ->
                    try {
                        sdf.parse(lbl)?.let {
                            val cal = java.util.Calendar.getInstance()
                            cal.time = it
                            cal.set(
                                java.util.Calendar.YEAR,
                                java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
                            )
                            cal.timeInMillis to valStr
                        }
                    } catch (_: Exception) {
                        null
                    }
                }.sortedBy { it.first }

            val consecutiveData = mutableListOf<Double>()
            val consecutiveLabels = mutableListOf<String>()
            val cal = java.util.Calendar.getInstance()
            cal.add(java.util.Calendar.DAY_OF_YEAR, -6)

            var lastBalance = 0.0
            for (i in 0..6) {
                val dayEnd = cal.run {
                    set(java.util.Calendar.HOUR_OF_DAY, 23); set(java.util.Calendar.MINUTE, 59)
                    timeInMillis
                }
                trendPoints.lastOrNull { it.first <= dayEnd }?.let { lastBalance = it.second }
                consecutiveData.add(lastBalance)
                consecutiveLabels.add(dayNameFormatter.format(cal.time))
                cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
            }

            trendState.lineParameters.copy(
                data = consecutiveData,
                lineColor = color
            ) to consecutiveLabels
        }

        else -> LineParameters(
            label = "Trend",
            data = List(7) { 0.0 },
            lineColor = color,
            lineType = LineType.CURVED_LINE,
            lineShadow = true
        ) to fallbackXLabels
    }
}

@Composable
private fun DesignTransactionItem(
    summary: FriendSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val khataColors = LocalKhataColors.current
    val netBalance = summary.totalCredit - summary.totalDebit
    val isPositive = netBalance > 0
    val isSettled = netBalance == 0.0

    val amountColor = when {
        isSettled -> MaterialTheme.colorScheme.onSurfaceVariant
        isPositive -> khataColors.income
        else -> khataColors.expense
    }

    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarIcon(
                name = summary.name,
                size = AvatarSize.M,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (isPositive) "Owes you money" else if (isSettled) "All settled" else "You owe money",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isPositive) "+" else if (isSettled) "" else "-"}₹${
                        "%,.0f".format(
                            abs(netBalance)
                        )
                    }",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = amountColor
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "LATEST ACTIVITY",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
private fun EmptyDashboardState(
    onAddClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Text("📊", fontSize = 28.sp)
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "No Active Ledgers",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Your recent transactions will appear here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Surface(
            onClick = onAddClick,
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Text(
                text = "Add Your First Friend",
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun EmptySearchState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Search,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "No Matches Found",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Try a different name or ledger title.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
