package dev.ajithgoveas.khatape.ui.screen.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetBalanceOverviewUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetCashFlowHistoryUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetDistributionUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetNetWorthTrendUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.GetUserBudgetUseCase
import dev.ajithgoveas.khatape.domain.usecase.analytics.TrendResult
import dev.ajithgoveas.khatape.ui.components.charts.barChart.model.BarParameters
import dev.ajithgoveas.khatape.ui.components.charts.donutChart.model.PieChartData
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.model.LineParameters
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlin.math.abs

// UI State remains clean and predictive
data class AnalyticsUiState(
    val overview: BalanceOverview = BalanceOverview(0.0, 0.0, 0.0),
    val budgetLimit: Double = 25000.0,
    val netWorthTrend: LineParameters? = null,
    val netWorthLabels: List<String> = emptyList(),
    val cashFlowData: List<BarParameters> = emptyList(),
    val cashFlowLabels: List<String> = emptyList(),
    val payableDistribution: List<PieChartData> = emptyList(),
    val receivableDistribution: List<PieChartData> = emptyList(),
    val insights: List<String> = emptyList(),
    val selectedTimeframe: Int = 1, // 0: Week, 1: Month, 2: 6 Months, 3: Year
    val isLoading: Boolean = true
)

data class BalanceOverview(
    val totalReceivable: Double,
    val totalPayable: Double,
    val netBalance: Double
)

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModel(
    private val getNetWorthTrendUseCase: GetNetWorthTrendUseCase,
    private val getBalanceOverviewUseCase: GetBalanceOverviewUseCase,
    private val getDistributionUseCase: GetDistributionUseCase,
    private val getUserBudgetUseCase: GetUserBudgetUseCase,
    private val getCashFlowHistoryUseCase: GetCashFlowHistoryUseCase
) : ViewModel() {

    private val _timeframe = MutableStateFlow(1)

    val uiState: StateFlow<AnalyticsUiState> = combine(
        _timeframe,
        getUserBudgetUseCase()
    ) { timeframe, budgetLimit ->
        timeframe to budgetLimit
    }.flatMapLatest { (timeframe, budgetLimit) ->
        combine(
            getBalanceOverviewUseCase(timeframe),
            getNetWorthTrendUseCase(timeframe),
            getDistributionUseCase(timeframe),
            getCashFlowHistoryUseCase(timeframe)
        ) { overview, trendResult, distributionResult, cashFlowResult ->

            val generatedInsights = mutableListOf<String>()

            // --- 1. BUDGET INSIGHTS ---
            val budgetUsedPct = if (budgetLimit > 0) (overview.totalPayable / budgetLimit) else 0.0
            when {
                budgetUsedPct >= 1.0 -> generatedInsights.add("🛑 Exceeded monthly budget limit!")
                budgetUsedPct >= 0.8 -> generatedInsights.add("⚠️ Nearing limit (${(budgetUsedPct * 100).toInt()}% used)")
                budgetUsedPct > 0.0 -> generatedInsights.add("👍 Budget tracking safe (${(budgetUsedPct * 100).toInt()}% used)")
            }

            // --- 2. EXPENSE / DEBT INSIGHTS ---
            val topDebt = distributionResult.payableDistribution.maxByOrNull { it.data }
            if (topDebt != null && overview.totalPayable > 0) {
                val debtPct = (topDebt.data / overview.totalPayable) * 100
                if (debtPct > 50) {
                    generatedInsights.add("💳 Heavy concentration with ${topDebt.partName} (${debtPct.toInt()}%)")
                } else {
                    generatedInsights.add("🔥 Top category: ${topDebt.partName}")
                }
            }

            // --- 3. CASH MOMENTUM TRENDS ---
            val (trendLine, trendLabels) = when (trendResult) {
                is TrendResult.Success -> {
                    val data = trendResult.lineParameters.data
                    if (data.size >= 2) {
                        val first = data.first()
                        val last = data.last()
                        if (first > 0) {
                            val growth = ((last - first) / first) * 100
                            if (growth > 5) generatedInsights.add("🚀 Cash flow expanded by ${growth.toInt()}%")
                            else if (growth < -5) generatedInsights.add(
                                "📉 Outbound metrics scaled up by ${
                                    abs(
                                        growth.toInt()
                                    )
                                }%"
                            )
                        }
                    }
                    trendResult.lineParameters to trendResult.labels
                }

                is TrendResult.Empty -> null to emptyList()
            }

            // --- 4. BALANCE CHECK ---
            if (overview.netBalance > 0) {
                generatedInsights.add("🟢 Overall net cash position is positive")
            } else if (overview.netBalance < 0) {
                generatedInsights.add("🔴 Total payable ledger is currently higher")
            }

            // --- 5. BARCHART SANITY SAFEGUARD ---
            // If the database returns completely empty list sets, we formulate an empty frame architecture
            // so the chart rendering class has matching dimensions for legends and labels safely.
            val safeBarParameters = cashFlowResult.barParameters.ifEmpty {
                emptyList()
            }

            AnalyticsUiState(
                overview = overview,
                budgetLimit = budgetLimit,
                netWorthTrend = trendLine,
                netWorthLabels = trendLabels,
                cashFlowData = safeBarParameters,
                cashFlowLabels = cashFlowResult.labels,
                payableDistribution = distributionResult.payableDistribution,
                receivableDistribution = distributionResult.receivableDistribution,
                insights = generatedInsights,
                selectedTimeframe = timeframe,
                isLoading = false
            )
        }
    }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AnalyticsUiState(isLoading = true)
        )

    fun setTimeframe(index: Int) {
        _timeframe.value = index
    }
}