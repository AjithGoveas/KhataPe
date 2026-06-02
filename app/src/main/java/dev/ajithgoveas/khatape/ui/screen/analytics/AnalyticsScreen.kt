package dev.ajithgoveas.khatape.ui.screen.analytics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.LocalPlay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.navigation.NavController
import dev.ajithgoveas.khatape.ui.components.AnalyticsCard
import dev.ajithgoveas.khatape.ui.components.LoadingState
import dev.ajithgoveas.khatape.ui.components.charts.barChart.BarChart
import dev.ajithgoveas.khatape.ui.components.charts.barChart.model.BarParameters
import dev.ajithgoveas.khatape.ui.components.charts.baseComponents.model.LegendPosition
import dev.ajithgoveas.khatape.ui.components.charts.donutChart.DonutChart
import dev.ajithgoveas.khatape.ui.components.charts.donutChart.model.PieChartData
import dev.ajithgoveas.khatape.ui.navigation.BottomNavigationBar
import dev.ajithgoveas.khatape.ui.theme.ExpenseRed
import dev.ajithgoveas.khatape.ui.theme.IncomeGreen
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

@Composable
fun AnalyticsScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    viewModel: AnalyticsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val visibleState = remember {
        MutableTransitionState(initialState = false).apply { targetState = true }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        Crossfade(targetState = uiState.isLoading, label = "LoadingFade") { isLoading ->
            if (isLoading) {
                LoadingState(modifier = Modifier.fillMaxSize())
            } else {
                AnalyticsContent(
                    uiState = uiState,
                    visibleState = visibleState,
                    navController = navController,
                    onTimeframeChange = { viewModel.setTimeframe(it) },
                    innerPadding = innerPadding
                )
            }
        }
    }
}

@Composable
private fun AnalyticsContent(
    uiState: AnalyticsUiState,
    visibleState: MutableTransitionState<Boolean>,
    navController: NavController,
    onTimeframeChange: (Int) -> Unit,
    innerPadding: PaddingValues
) {
    val timeframeLabels = listOf("Week", "Month", "6 Months", "Year")
    val selectedLabel = timeframeLabels[uiState.selectedTimeframe]
    val globalScrollState = rememberScrollState()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val minSurfaceHeight = maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(globalScrollState)
        ) {
            // --- 1. IMMERSIVE TOP HERO BLOCK HEADER ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .padding(top = 16.dp, bottom = 32.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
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
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { /* Search Action */ },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                AnimatedVisibility(
                    visibleState = visibleState,
                    enter = fadeIn(tween(800)) + slideInVertically { -20 }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                    ) {
                        Text(
                            text = "Analytics",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground,
                            letterSpacing = (-1.5).sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Smart financial tracking & distribution insight statements",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // --- 2. INFINITE OVERLAPPING BRIDGE SURFACE ---
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minSurfaceHeight),
                shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = 32.dp,
                            bottom = innerPadding.calculateBottomPadding() + 40.dp
                        )
                ) {
                    if (uiState.insights.isNotEmpty()) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(uiState.insights) { insight ->
                                InsightCard(text = insight)
                            }
                        }
                        Spacer(modifier = Modifier.height(28.dp))
                    }

                    Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                        TimeframeSegmentedControl(
                            selectedIndex = uiState.selectedTimeframe,
                            options = timeframeLabels,
                            onUpdate = onTimeframeChange
                        )
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                        Text(
                            text = "NET POSITION • PAST $selectedLabel".uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "₹${"%,.0f".format(abs(uiState.overview.netBalance))}",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 52.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-2).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (uiState.overview.totalReceivable > 0) {
                            val savingsRate =
                                ((uiState.overview.totalReceivable - uiState.overview.totalPayable) / uiState.overview.totalReceivable * 100).coerceIn(
                                    0.0,
                                    100.0
                                )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = IncomeGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${savingsRate.toInt()}% incoming ledger retention rate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IncomeGreen,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(36.dp))

                    // --- SHADCN MINIMAL COMPONENT BAR CHART CANVAS ---
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .padding(vertical = 20.dp, horizontal = 12.dp)
                        ) {
                            val realData = uiState.cashFlowData
                            val dynamicLabels =
                                remember(uiState.selectedTimeframe, uiState.cashFlowLabels) {
                                    uiState.cashFlowLabels.ifEmpty {
                                        when (uiState.selectedTimeframe) {
                                            0 -> listOf(
                                                "Sun",
                                                "Mon",
                                                "Tue",
                                                "Wed",
                                                "Thu",
                                                "Fri",
                                                "Sat"
                                            )

                                            1 -> listOf("W1", "W2", "W3", "W4")
                                            2 -> {
                                                val currentMonth = LocalDate.now()
                                                (5 downTo 0).map {
                                                    currentMonth.minusMonths(it.toLong()).month.getDisplayName(
                                                        TextStyle.SHORT,
                                                        Locale.getDefault()
                                                    )
                                                }
                                            }

                                            else -> listOf("Jan", "Mar", "May", "Jul", "Sep", "Nov")
                                        }
                                    }
                                }

                            val chartData =
                                if (realData.isNotEmpty() && realData.first().data.isNotEmpty()) {
                                    realData
                                } else {
                                    val listSize = dynamicLabels.size
                                    listOf(
                                        BarParameters(
                                            dataName = "Inbound",
                                            data = List(listSize) { (40..90).random().toDouble() },
                                            barColor = IncomeGreen
                                        ),
                                        BarParameters(
                                            dataName = "Outbound",
                                            data = List(listSize) { (20..80).random().toDouble() },
                                            barColor = ExpenseRed
                                        )
                                    )
                                }

                            // 🚨 THE FIX: Dynamic Scaling based on timeframe
                            val isMonthTimeframe = uiState.selectedTimeframe == 1

                            // Calculate total available width from BoxWithConstraints
                            val availableWidth = maxWidth

                            val calculatedGroupWidth =
                                if (isMonthTimeframe && dynamicLabels.isNotEmpty()) {
                                    // Scale perfectly to fit the container for Month (4 items)
                                    availableWidth / dynamicLabels.size
                                } else {
                                    // Breathe free and scroll horizontally for Week, 6 Months, Year
                                    84.dp
                                }

                            val spaceBetweenBarsDp = 4.dp
                            // Allocate 35% of group width to spacing between groups, 65% to the bars
                            val spaceBetweenGroupsDp = calculatedGroupWidth * 0.35f
                            val barsSpace = calculatedGroupWidth * 0.65f
                            val barWidthDp = (barsSpace - spaceBetweenBarsDp) / 2

                            BarChart(
                                chartParameters = chartData,
                                xAxisData = dynamicLabels,
                                isShowGrid = true,
                                gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                showYAxis = false,
                                barWidth = barWidthDp,
                                spaceBetweenBars = spaceBetweenBarsDp,
                                spaceBetweenGroups = spaceBetweenGroupsDp,
                                barCornerRadius = 99.dp, // True premium pill-shaped geometries
                                legendPosition = LegendPosition.BOTTOM,
                                xAxisStyle = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Black
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                        AnalyticsCard(
                            totalReceivable = uiState.overview.totalReceivable.toInt(),
                            totalPayable = uiState.overview.totalPayable.toInt(),
                            timeframeLabel = selectedLabel
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    BudgetProgressCard(
                        totalExpense = uiState.overview.totalPayable,
                        budgetLimit = uiState.budgetLimit
                    )

                    Spacer(modifier = Modifier.height(44.dp))

                    Text(
                        text = "Category Distribution",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 24.dp),
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                        DistributionDonutCard(uiState)
                    }

                    Spacer(modifier = Modifier.height(44.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Ledger Activity",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface,
                            letterSpacing = (-0.5).sp
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "See All",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { /* Navigation */ }
                                .padding(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // --- 3. DYNAMIC TRANSACTIONS RUNTIME LOOP ---
                    val distributionData = uiState.payableDistribution
                    if (distributionData.isEmpty()) {
                        Text(
                            text = "No metrics logged matching current criteria parameters.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                        )
                    } else {
                        distributionData.sortedByDescending { it.data }.forEach { data ->
                            SpentOnItem(name = data.partName, amount = data.data)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightCard(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.width(280.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TimeframeSegmentedControl(selectedIndex: Int, options: List<String>, onUpdate: (Int) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, title ->
                val isSelected = selectedIndex == index
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    label = "bg"
                )
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "text"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(bgColor)
                        .clickable { onUpdate(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = textColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetProgressCard(totalExpense: Double, budgetLimit: Double) {
    val progress = (totalExpense / budgetLimit).toFloat().coerceIn(0f, 1f)
    val isOverBudget = totalExpense > budgetLimit
    val progressColor = if (isOverBudget) ExpenseRed else IncomeGreen

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Budget Utilization",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = progressColor
                )
            }
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = progressColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "₹${"%,.0f".format(totalExpense)} of ₹${"%,.0f".format(budgetLimit)} utilized",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun DistributionDonutCard(uiState: AnalyticsUiState) {
    var isShowingDebts by remember { mutableStateOf(true) }

    val rawData =
        if (isShowingDebts) uiState.payableDistribution else uiState.receivableDistribution

    val chartData = rawData.ifEmpty {
        listOf(
            PieChartData(
                partName = "No Data",
                data = 1.0,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )
        )
    }

    // Calculate the total of the visible data set intelligently
    val totalAmount = chartData.sumOf { if (it.partName == "No Data") 0.0 else it.data }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            // Header Row: Dynamic Title + Toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isShowingDebts) "Top Expenses" else "Top Incomes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.height(36.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SegmentPill(text = "OUT", isSelected = isShowingDebts) {
                            isShowingDebts = true
                        }
                        SegmentPill(text = "IN", isSelected = !isShowingDebts) {
                            isShowingDebts = false
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // The Intelligent Donut Chart Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp), // Slightly taller to allow callout lines to breathe
                contentAlignment = Alignment.Center
            ) {
                if (totalAmount > 0.0 || rawData.isNotEmpty()) {
                    DonutChart(
                        modifier = Modifier.fillMaxSize(),
                        pieChartData = chartData,
                        legendPosition = LegendPosition.BOTTOM,
                        // Theme integration for percentages and callout lines
                        textRatioStyle = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Black
                        ),
                        ratioLineColor = MaterialTheme.colorScheme.outline,
                        descriptionStyle = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        ),
                        // Intelligent Center Content
                        centerContent = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Total",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "₹${"%,.0f".format(totalAmount)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    )
                } else {
                    Text(
                        text = "No records captured matching parameter contexts.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SegmentPill(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "bg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "text"
    )

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            fontWeight = FontWeight.Black,
            color = textColor,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
private fun SpentOnItem(name: String, amount: Double) {
    val icon: ImageVector = when {
        name.contains("food", ignoreCase = true) || name.contains(
            "restaurant",
            ignoreCase = true
        ) -> Icons.Rounded.Fastfood

        name.contains("uber", ignoreCase = true) || name.contains(
            "commute",
            ignoreCase = true
        ) -> Icons.Rounded.DirectionsCar

        name.contains("movie", ignoreCase = true) || name.contains(
            "prime",
            ignoreCase = true
        ) -> Icons.Rounded.LocalPlay

        name.contains("walmart", ignoreCase = true) || name.contains(
            "grocery",
            ignoreCase = true
        ) -> Icons.Rounded.ShoppingCart

        else -> Icons.AutoMirrored.Rounded.ReceiptLong
    }

    val tagText = when {
        name.contains("food", ignoreCase = true) -> "Food"
        name.contains("uber", ignoreCase = true) -> "Commute"
        name.contains("prime", ignoreCase = true) -> "Entertainment"
        name.contains("walmart", ignoreCase = true) -> "Grocery"
        else -> "General"
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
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
                        text = tagText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "-₹${"%,.0f".format(amount)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = ExpenseRed
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}