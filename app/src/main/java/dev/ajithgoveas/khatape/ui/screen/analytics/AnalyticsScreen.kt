package dev.ajithgoveas.khatape.ui.screen.analytics

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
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
import dev.ajithgoveas.khatape.ui.components.charts.donutChart.PieChart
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        Crossfade(targetState = uiState.isLoading, label = "LoadingFade") { isLoading ->
            if (isLoading) {
                LoadingState(modifier = Modifier.fillMaxSize())
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.35f)
                            .background(MaterialTheme.colorScheme.background)
                    )

                    AnalyticsContent(
                        uiState = uiState,
                        navController = navController,
                        onTimeframeChange = { viewModel.setTimeframe(it) },
                        innerPadding = innerPadding
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsContent(
    uiState: AnalyticsUiState,
    navController: NavController,
    onTimeframeChange: (Int) -> Unit,
    innerPadding: PaddingValues
) {
    val timeframeLabels = listOf("Week", "Month", "6 Months", "Year")
    val selectedLabel = timeframeLabels[uiState.selectedTimeframe]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            bottom = innerPadding.calculateBottomPadding() + 40.dp
        )
    ) {
        // --- 1. DARK HEADER ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = innerPadding.calculateTopPadding() + 24.dp,
                        start = 24.dp,
                        end = 24.dp,
                        bottom = 16.dp
                    )
            ) {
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
                            .clickable { navController.popBackStack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.ChevronLeft,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable { /* Search Action */ },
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "Analytics",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Share",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .clickable { /* Share Action */ }
                    )
                }
            }
        }

        // --- 2. THE BRIDGE OVERLAP ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(MaterialTheme.colorScheme.background)
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 80.dp),
                    shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Spacer(modifier = Modifier.height(50.dp))
                }

                Column(modifier = Modifier.padding(top = 100.dp)) {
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
                            text = "Total amount - Past $selectedLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "₹${"%,.0f".format(abs(uiState.overview.netBalance))}",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = (-2).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // --- BAR CHART WITH CONTEXTUAL X-AXIS LABELS ---
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .padding(horizontal = 16.dp)
                    ) {
                        val realData = uiState.cashFlowData

                        // FIX: Contextual baseline fallback parameters if DB state returns empty array configurations
                        val dynamicLabels =
                            remember(uiState.selectedTimeframe, uiState.cashFlowLabels) {
                                uiState.cashFlowLabels.ifEmpty {
                                    when (uiState.selectedTimeframe) {
                                        0 -> listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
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
                                // Dummy visual mock sizes matching the timeframe size count metrics explicitly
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

                        BarChart(
                            chartParameters = chartData,
                            xAxisData = dynamicLabels,
                            isShowGrid = true,
                            gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
                            showYAxis = false,
                            barWidth = if (uiState.selectedTimeframe > 1) 12.dp else 24.dp,
                            spaceBetweenBars = 6.dp, // Inner padding between paired bars
                            spaceBetweenGroups = if (uiState.selectedTimeframe > 1) 24.dp else 40.dp, // Spacious padding between intervals
                            barCornerRadius = 2.dp,
                            legendPosition = LegendPosition.BOTTOM,
                            xAxisStyle = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                fontWeight = FontWeight.Black
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                        AnalyticsCard(
                            totalReceivable = uiState.overview.totalReceivable.toInt(),
                            totalPayable = uiState.overview.totalPayable.toInt(),
                            timeframeLabel = selectedLabel
                        )
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    BudgetProgressCard(
                        totalExpense = uiState.overview.totalPayable,
                        budgetLimit = uiState.budgetLimit
                    )

                    Spacer(modifier = Modifier.height(48.dp))

                    Text(
                        text = "Category Breakdown",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                        DistributionDonutCard(uiState)
                    }

                    Spacer(modifier = Modifier.height(48.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent expenses",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "See All",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clickable { /* See All */ }
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        val distributionData = uiState.payableDistribution

        if (distributionData.isEmpty()) {
            item {
                Text(
                    text = "No expenses recorded yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        } else {
            items(distributionData.sortedByDescending { it.data }) { data ->
                SpentOnItem(name = data.partName, amount = data.data)
            }
        }
    }
}

@Composable
fun TimeframeSegmentedControl(selectedIndex: Int, options: List<String>, onUpdate: (Int) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, title ->
                val isSelected = selectedIndex == index
                val bgColor by animateColorAsState(
                    if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                    label = "bg"
                )
                val textColor by animateColorAsState(
                    if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant,
                    label = "text"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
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
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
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
            Spacer(Modifier.height(16.dp))
            Text(
                text = "₹${"%,.0f".format(totalExpense)} of ₹${"%,.0f".format(budgetLimit)} used",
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
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
        )
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.height(36.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SegmentPill(
                            text = "EXPENSES",
                            isSelected = isShowingDebts
                        ) { isShowingDebts = true }
                        SegmentPill(
                            text = "INCOME",
                            isSelected = !isShowingDebts
                        ) { isShowingDebts = false }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                contentAlignment = Alignment.Center
            ) {
                if (chartData.sumOf { it.data } > 0.0) {
                    // The actual chart
                    PieChart(
                        modifier = Modifier.fillMaxSize(),
                        pieChartData = chartData,
                        legendPosition = LegendPosition.BOTTOM,
                        descriptionStyle = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    )
                } else {
                    Text(
                        text = "No amounts recorded",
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
        if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
        label = "bg"
    )
    val textColor by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "text"
    )

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            fontWeight = FontWeight.Black,
            color = textColor,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
private fun SpentOnItem(name: String, amount: Double) {
    // Dynamic icon based on name parsing (mocked logic for UI presentation)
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
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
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

            Spacer(Modifier.width(16.dp))

            // Center Column: Name and Tag
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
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
                        text = tagText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // Right Column: Amount and Mock Date
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "-₹${"%,.0f".format(amount)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = ExpenseRed
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "Today", // Mock date for presentation
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}