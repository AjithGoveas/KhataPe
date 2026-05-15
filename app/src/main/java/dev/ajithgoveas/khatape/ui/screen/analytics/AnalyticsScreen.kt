package dev.ajithgoveas.khatape.ui.screen.analytics

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.ajithgoveas.khatape.ui.components.AnalyticsCard
import dev.ajithgoveas.khatape.ui.components.LoadingState
import dev.ajithgoveas.khatape.ui.components.charts.barChart.BarChart
import dev.ajithgoveas.khatape.ui.components.charts.barChart.model.BarParameters
import dev.ajithgoveas.khatape.ui.components.charts.baseComponents.model.LegendPosition
import dev.ajithgoveas.khatape.ui.theme.AppDarkBackground
import org.koin.androidx.compose.koinViewModel
import kotlin.math.abs

@Composable
fun AnalyticsScreen(
    modifier: Modifier = Modifier,
    viewModel: AnalyticsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Color.White
    ) { innerPadding ->
        Crossfade(targetState = uiState.isLoading) { isLoading ->
            if (isLoading) {
                LoadingState(modifier = Modifier.fillMaxSize())
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Dark header background
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.45f)
                            .background(AppDarkBackground)
                    )

                    AnalyticsContent(uiState, innerPadding)
                }
            }
        }
    }
}

@Composable
private fun AnalyticsContent(
    uiState: AnalyticsUiState,
    innerPadding: PaddingValues = PaddingValues(0.dp)
) {
    var selectedTimeframe by remember { mutableIntStateOf(1) } // 0: Week, 1: Month, etc.

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        // --- IMMERSIVE DARK HEADER ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 24.dp, end = 24.dp)
            ) {
                Text(
                    text = "Analytics",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(24.dp))

                // TIMEFRAME SELECTOR
                TimeframeSegmentedControl(
                    selectedIndex = selectedTimeframe,
                    onUpdate = { selectedTimeframe = it }
                )

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Total amount - Past Month",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF8888A0)
                )
                Text(
                    text = "₹${"%,.0f".format(abs(uiState.overview.netBalance))}",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1.5).sp
                    ),
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(24.dp))

                // MAIN BAR CHART
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    BarChart(
                        chartParameters = listOf(
                            BarParameters(
                                dataName = "Cashflow",
                                data = listOf(
                                    40.0,
                                    25.0,
                                    80.0,
                                    55.0,
                                    45.0,
                                    20.0
                                ), // Mock data matching
                                barColor = Color.White
                            )
                        ),
                        xAxisData = listOf("Oct", "Nov", "Dec", "Jan", "Feb", "Mar"),
                        isShowGrid = false,
                        showYAxis = false,
                        barWidth = 32.dp,
                        barCornerRadius = 8.dp,
                        legendPosition = LegendPosition.DISAPPEAR
                    )
                }
            }
        }

        // --- WHITE CONTENT SURFACE ---
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = Color.White
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    // INCOME/EXPENSE SUMMARY CARDS
                    AnalyticsCard(
                        theyPaidAmount = uiState.overview.totalPayable.toInt(),
                        youPaidAmount = uiState.overview.totalReceivable.toInt(),
                        modifier = Modifier.offset(y = (-40).dp) // Overlap effect
                    )

                    Text(
                        text = "Distribution",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E1E2D)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // FRIEND SETTLEMENT RISK/OPPORTUNITY
                    DistributionInsights(uiState)
                }
            }
        }
    }
}