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

// UI State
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

    // Timeframe filter state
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

            // --- INSIGHT 1: Budget Warnings ---
            val budgetUsedPct = if (budgetLimit > 0) (overview.totalPayable / budgetLimit) else 0.0
            when {
                budgetUsedPct >= 1.0 -> generatedInsights.add("🛑 You have exceeded your budget!")
                budgetUsedPct >= 0.8 -> generatedInsights.add("⚠️ Nearing budget limit (${(budgetUsedPct * 100).toInt()}% used)")
                budgetUsedPct > 0.0 -> generatedInsights.add("👍 Budget looks healthy (${(budgetUsedPct * 100).toInt()}% used)")
            }

            // --- INSIGHT 2: Debt & Credit Concentration ---
            val topDebt = distributionResult.payableDistribution.maxByOrNull { it.data }
            if (topDebt != null && overview.totalPayable > 0) {
                val debtPct = (topDebt.data / overview.totalPayable) * 100
                if (debtPct > 50) {
                    generatedInsights.add("💳 Heavy reliance on ${topDebt.partName} (${debtPct.toInt()}% of debt)")
                } else {
                    generatedInsights.add("🔥 Highest expense: ${topDebt.partName}")
                }
            }

            // --- INSIGHT 3: Trend Momentum ---
            val (trendLine, trendLabels) = when (trendResult) {
                is TrendResult.Success -> {
                    val data = trendResult.lineParameters.data
                    if (data.size >= 2) {
                        val first = data.first()
                        val last = data.last()
                        if (first > 0) {
                            val growth = ((last - first) / first) * 100
                            if (growth > 5) generatedInsights.add("🚀 Cash flow grew by ${growth.toInt()}%")
                            else if (growth < -5) generatedInsights.add(
                                "📉 Cash flow dropped by ${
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

            // --- INSIGHT 4: Net Balance Status ---
            if (overview.netBalance > 0) {
                generatedInsights.add("🟢 You are in profit overall")
            } else if (overview.netBalance < 0) {
                generatedInsights.add("🔴 You owe more than you are owed")
            }

            AnalyticsUiState(
                overview = overview,
                budgetLimit = budgetLimit,
                netWorthTrend = trendLine,
                netWorthLabels = trendLabels,
                cashFlowData = cashFlowResult.barParameters,
                cashFlowLabels = cashFlowResult.labels,
                payableDistribution = distributionResult.payableDistribution,
                receivableDistribution = distributionResult.receivableDistribution,
                insights = generatedInsights.shuffled(),
                selectedTimeframe = timeframe,
                isLoading = false
            )
        }
    }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AnalyticsUiState()
        )

    fun setTimeframe(index: Int) {
        _timeframe.value = index
    }
}