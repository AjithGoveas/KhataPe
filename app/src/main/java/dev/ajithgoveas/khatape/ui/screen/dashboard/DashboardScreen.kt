package dev.ajithgoveas.khatape.ui.screen.dashboard

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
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
import dev.ajithgoveas.khatape.ui.components.NotificationRationaleDialog
import dev.ajithgoveas.khatape.ui.components.charts.baseComponents.model.LegendPosition
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.LineChart
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.model.LineParameters
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.model.LineType
import dev.ajithgoveas.khatape.ui.navigation.BottomNavigationBar
import dev.ajithgoveas.khatape.ui.theme.ExpenseRed
import dev.ajithgoveas.khatape.ui.theme.IncomeGreen
import org.koin.androidx.compose.koinViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs

@Composable
fun DashboardScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = koinViewModel(),
    onCustomerClick: (Long) -> Unit = {}
) {
    val summaries by viewModel.summaries.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val hasSeenRationale by viewModel.hasSeenNotificationRationale.collectAsStateWithLifecycle()
    val netWorthTrendState by viewModel.netWorthTrend.collectAsStateWithLifecycle()

    var showRationale by remember(hasSeenRationale) { mutableStateOf(!hasSeenRationale) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            viewModel.onNotificationRationaleAction(granted)
        }
    )

    val fallbackXAxisLabels = remember {
        val formatter = java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault())
        val calendar = java.util.Calendar.getInstance()
        val list = mutableListOf<String>()
        calendar.add(java.util.Calendar.DAY_OF_YEAR, -6)
        for (i in 0..6) {
            list.add(formatter.format(calendar.time))
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
        list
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = {
            BottomNavigationBar(navController)
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
            contentPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding() + 24.dp)
        ) {
            // --- TOP HEADER SECTION ---
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(top = innerPadding.calculateTopPadding() + 24.dp)
                ) {
                    // Header Row & Balance (Grouped with standard padding)
                    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AvatarIcon(
                                    name = userName,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Hello, Good morning",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = userName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Text(
                            text = "Available balance",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "₹${"%,.0f".format(abs(netBalance))}",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-1.5).sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    val (lineParams, xAxisLabels) = remember(netWorthTrendState) {
                        when (val trend = netWorthTrendState) {
                            is TrendResult.Success -> {
                                val sdf = java.text.SimpleDateFormat(
                                    "dd MMM",
                                    java.util.Locale.getDefault()
                                )
                                val dayNameFormatter =
                                    java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault())

                                val trendPoints = trend.labels.zip(trend.lineParameters.data)
                                    .mapNotNull { (lbl, valStr) ->
                                        try {
                                            val parsedDate = sdf.parse(lbl)
                                            if (parsedDate != null) {
                                                val cal = java.util.Calendar.getInstance()
                                                cal.time = parsedDate
                                                val currentYear = java.util.Calendar.getInstance()
                                                    .get(java.util.Calendar.YEAR)
                                                cal.set(java.util.Calendar.YEAR, currentYear)
                                                cal.set(java.util.Calendar.HOUR_OF_DAY, 23)
                                                cal.set(java.util.Calendar.MINUTE, 59)
                                                cal.set(java.util.Calendar.SECOND, 59)
                                                cal.timeInMillis to valStr
                                            } else null
                                        } catch (e: Exception) {
                                            null
                                        }
                                    }.sortedBy { it.first }

                                val consecutiveData = mutableListOf<Double>()
                                val consecutiveLabels = mutableListOf<String>()

                                val cal = java.util.Calendar.getInstance()
                                cal.add(java.util.Calendar.DAY_OF_YEAR, -6)

                                var lastBalance = 0.0
                                val windowStartMillis = cal.run {
                                    set(java.util.Calendar.HOUR_OF_DAY, 0)
                                    set(java.util.Calendar.MINUTE, 0)
                                    set(java.util.Calendar.SECOND, 0)
                                    set(java.util.Calendar.MILLISECOND, 0)
                                    timeInMillis
                                }

                                val pointBeforeWindow =
                                    trendPoints.lastOrNull { it.first < windowStartMillis }
                                if (pointBeforeWindow != null) {
                                    lastBalance = pointBeforeWindow.second
                                }

                                for (i in 0..6) {
                                    val dayEnd = cal.run {
                                        set(java.util.Calendar.HOUR_OF_DAY, 23)
                                        set(java.util.Calendar.MINUTE, 59)
                                        set(java.util.Calendar.SECOND, 59)
                                        set(java.util.Calendar.MILLISECOND, 999)
                                        timeInMillis
                                    }

                                    val latestPointBeforeOrOnDay =
                                        trendPoints.lastOrNull { it.first <= dayEnd }
                                    if (latestPointBeforeOrOnDay != null) {
                                        lastBalance = latestPointBeforeOrOnDay.second
                                    }

                                    consecutiveData.add(lastBalance)
                                    consecutiveLabels.add(dayNameFormatter.format(cal.time))

                                    cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
                                }

                                val params = trend.lineParameters.copy(
                                    data = consecutiveData,
                                    lineColor = Color.White
                                )
                                params to consecutiveLabels
                            }

                            is TrendResult.Empty -> {
                                LineParameters(
                                    label = "Trend",
                                    data = listOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0),
                                    lineColor = Color.White,
                                    lineType = LineType.CURVED_LINE,
                                    lineShadow = true
                                ) to fallbackXAxisLabels
                            }
                        }
                    }

                    // --- IMMERSIVE LINE CHART (Stretches Wider) ---
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(800)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp) // Slightly taller for better visualization
                            .padding(horizontal = 8.dp) // Minimal horizontal padding for immersive effect
                    ) {
                        LineChart(
                            linesParameters = listOf(lineParams),
                            xAxisData = xAxisLabels,
                            isGrid = false,
                            showYAxis = false,
                            showXAxis = true,
                            legendPosition = LegendPosition.DISAPPEAR,
                            xAxisStyle = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                    }

                    // Chart Info Text (Back to standard padding)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Graph representing stats past one week",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }


            // --- BRIDGING SECTION ---
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 65.dp),
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Spacer(modifier = Modifier.height(65.dp + 8.dp))
                    }

                    AnalyticsCard(
                        totalPayable = totalPayable.toInt(),
                        totalReceivable = totalReceivable.toInt(),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }

            // --- RECENT TRANSACTIONS ---
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Transactions",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "see all",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { /* Handle click */ }
                    )
                }
            }

            if (summaries.isEmpty()) {
                item { EmptyDashboardState() }
            } else {
                items(summaries, key = { it.friendId }) { summary ->
                    DesignTransactionItem(
                        summary = summary,
                        onClick = { onCustomerClick(summary.friendId) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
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
private fun DesignTransactionItem(
    summary: FriendSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val netBalance = summary.totalCredit - summary.totalDebit
    val isPositive = netBalance > 0
    val isSettled = netBalance == 0.0

    val amountColor = when {
        isSettled -> MaterialTheme.colorScheme.onSurfaceVariant
        isPositive -> IncomeGreen
        else -> ExpenseRed
    }

    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = summary.name.first().toString().uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isPositive) "Received from ${summary.name}" else "Paid to ${summary.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Khata Ledger",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isPositive) "+" else if (isSettled) "" else "-"}₹${abs(netBalance).toInt()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = amountColor
                )
                Spacer(Modifier.height(6.dp))

                val dateStr = Instant.ofEpochMilli(System.currentTimeMillis())
                    .atZone(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("dd MMM yyyy")).lowercase()

                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun EmptyDashboardState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text("📝", fontSize = 24.sp)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "No Records Yet",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Your financial history will appear here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
