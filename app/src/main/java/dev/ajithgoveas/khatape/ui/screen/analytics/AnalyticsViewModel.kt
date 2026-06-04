package dev.ajithgoveas.khatape.ui.screen.analytics

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.ajithgoveas.khatape.data.repository.FriendRepository
import dev.ajithgoveas.khatape.data.repository.TransactionRepository
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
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
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Calendar
import kotlin.math.abs

// UI State is clean, predictive, and now includes true category breakdown lists
data class AnalyticsUiState(
    val overview: BalanceOverview = BalanceOverview(0.0, 0.0, 0.0),
    val budgetLimit: Double = 25000.0,
    val netWorthTrend: LineParameters? = null,
    val netWorthLabels: List<String> = emptyList(),
    val cashFlowData: List<BarParameters> = emptyList(),
    val cashFlowLabels: List<String> = emptyList(),
    val payableDistribution: List<PieChartData> = emptyList(),
    val receivableDistribution: List<PieChartData> = emptyList(),
    val payableCategories: List<PieChartData> = emptyList(),
    val receivableCategories: List<PieChartData> = emptyList(),
    val insights: List<String> = emptyList(),
    val selectedTimeframe: Int = 1, // 0: Week, 1: Month, 2: 6 Months, 3: Year
    val isLoading: Boolean = true
)

data class BalanceOverview(
    val totalReceivable: Double,
    val totalPayable: Double,
    val netBalance: Double
)

data class StatementData(
    val date: String,
    val friendName: String,
    val description: String,
    val isCredit: Boolean,
    val amount: Double,
    val isSettled: Boolean
)

sealed class AnalyticsEvent {
    data class SetTimeframe(val index: Int) : AnalyticsEvent()
    object ExportStatementClicked : AnalyticsEvent()
}

sealed class AnalyticsSideEffect {
    data class GeneratePdfFile(
        val fileName: String,
        val rangeLabel: String,
        val overview: BalanceOverview,
        val transactions: List<StatementData>
    ) : AnalyticsSideEffect()
    data class ShowToast(val message: String) : AnalyticsSideEffect()
}

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModel(
    private val getNetWorthTrendUseCase: GetNetWorthTrendUseCase,
    private val getBalanceOverviewUseCase: GetBalanceOverviewUseCase,
    private val getDistributionUseCase: GetDistributionUseCase,
    private val getUserBudgetUseCase: GetUserBudgetUseCase,
    private val getCashFlowHistoryUseCase: GetCashFlowHistoryUseCase,
    private val transactionRepository: TransactionRepository,
    private val friendRepository: FriendRepository
) : ViewModel() {

    private val _timeframe = MutableStateFlow(1)

    private val _sideEffects = Channel<AnalyticsSideEffect>(Channel.BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    // Flow of transactions within the selected timeframe
    private val _timeframeTransactions = _timeframe.flatMapLatest { timeframe ->
        val since = calculateSinceTimestamp(timeframe)
        transactionRepository.getAllTransactionsSince(since)
    }

    val uiState: StateFlow<AnalyticsUiState> = combine(
        _timeframe,
        getUserBudgetUseCase(),
        _timeframeTransactions
    ) { timeframe, budgetLimit, timeframeTxs ->
        Triple(timeframe, budgetLimit, timeframeTxs)
    }.flatMapLatest { (timeframe, budgetLimit, timeframeTxs) ->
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
                                "📉 Outbound metrics scaled up by ${abs(growth.toInt())}%"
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

            // --- 5. CATEGORY BREAKDOWN CALCULATION ---
            val tagColors = mapOf(
                "Food" to Color(0xFFF87171),         // Muted Coral
                "Commute" to Color(0xFF60A5FA),      // Muted Blue
                "Shopping" to Color(0xFFFBBF24),     // Muted Amber
                "Medical" to Color(0xFF34D399),      // Muted Emerald
                "Entertainment" to Color(0xFFC084FC),// Muted Purple
                "General" to Color(0xFFA1A1AA)       // Muted Zinc/Gray
            )

            val payablesByTag = timeframeTxs
                .filter { it.direction == TransactionDirection.DEBIT }
                .groupBy { getTagFromDescription(it.description) }
                .map { (tag, txs) ->
                    PieChartData(
                        data = txs.sumOf { it.amount },
                        color = tagColors[tag] ?: Color(0xFFA1A1AA),
                        partName = tag
                    )
                }.sortedByDescending { it.data }

            val receivablesByTag = timeframeTxs
                .filter { it.direction == TransactionDirection.CREDIT }
                .groupBy { getTagFromDescription(it.description) }
                .map { (tag, txs) ->
                    PieChartData(
                        data = txs.sumOf { it.amount },
                        color = tagColors[tag] ?: Color(0xFFA1A1AA),
                        partName = tag
                    )
                }.sortedByDescending { it.data }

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
                payableCategories = payablesByTag,
                receivableCategories = receivablesByTag,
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

    fun onEvent(event: AnalyticsEvent) {
        when (event) {
            is AnalyticsEvent.SetTimeframe -> {
                _timeframe.value = event.index
            }
            AnalyticsEvent.ExportStatementClicked -> {
                handleExportStatement()
            }
        }
    }

    // Helper to extract category tags embedded inside descriptions
    private fun getTagFromDescription(description: String): String {
        return if (description.startsWith("[")) {
            description.substringAfter("[").substringBefore("]")
        } else {
            "General"
        }
    }

    private fun getCleanDescription(description: String): String {
        return if (description.startsWith("[")) {
            val afterTag = description.substringAfter("]").trim()
            afterTag.ifEmpty { "General Transaction" }
        } else {
            description.ifEmpty { "Transaction" }
        }
    }

    private fun handleExportStatement() {
        viewModelScope.launch {
            try {
                val today = Calendar.getInstance()
                val dayOfMonth = today.get(Calendar.DAY_OF_MONTH)

                val target = today.clone() as Calendar
                val titleMonth: String
                val rangeLabel: String

                val sdfRange = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
                val (start, end) = getTargetMonthRange(today)

                if (dayOfMonth == 1) {
                    target.add(Calendar.MONTH, -1)
                    titleMonth = java.text.SimpleDateFormat("MMMM_yyyy", java.util.Locale.getDefault()).format(target.time)
                    rangeLabel = "Statement for " + java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.getDefault()).format(target.time)
                } else {
                    titleMonth = java.text.SimpleDateFormat("MMMM_yyyy", java.util.Locale.getDefault()).format(target.time)
                    rangeLabel = "${sdfRange.format(java.util.Date(start))} to ${sdfRange.format(java.util.Date(end))}"
                }

                // Fetch database records
                val transactions = transactionRepository.getAllTransactions().first()
                val friends = friendRepository.getAllFriends().first()

                val filtered = transactions.filter { it.timestamp in start..end }

                if (filtered.isEmpty()) {
                    _sideEffects.send(AnalyticsSideEffect.ShowToast("No transactions found for this statement period."))
                    return@launch
                }

                val friendMap = friends.associate { it.id to it.name }
                val sdf = java.text.SimpleDateFormat("dd MMM yyyy HH:mm", java.util.Locale.getDefault())

                val statementList = filtered.sortedBy { it.timestamp }.map { tx ->
                    StatementData(
                        date = sdf.format(java.util.Date(tx.timestamp)),
                        friendName = friendMap[tx.friendId] ?: "Unknown",
                        description = getCleanDescription(tx.description),
                        isCredit = tx.direction == TransactionDirection.CREDIT,
                        amount = tx.amount,
                        isSettled = tx.isSettled
                    )
                }

                val statementOverview = BalanceOverview(
                    totalReceivable = filtered.filter { it.direction == TransactionDirection.CREDIT }.sumOf { it.amount },
                    totalPayable = filtered.filter { it.direction == TransactionDirection.DEBIT }.sumOf { it.amount },
                    netBalance = filtered.sumOf { if (it.direction == TransactionDirection.CREDIT) it.amount else -it.amount }
                )

                val fileName = "KhataPe_Statement_$titleMonth.pdf"
                _sideEffects.send(AnalyticsSideEffect.GeneratePdfFile(
                    fileName = fileName,
                    rangeLabel = rangeLabel,
                    overview = statementOverview,
                    transactions = statementList
                ))
            } catch (e: Exception) {
                _sideEffects.send(AnalyticsSideEffect.ShowToast("Export failed: ${e.localizedMessage}"))
            }
        }
    }

    private fun getTargetMonthRange(today: Calendar): Pair<Long, Long> {
        val target = today.clone() as Calendar
        val dayOfMonth = target.get(Calendar.DAY_OF_MONTH)
        if (dayOfMonth == 1) {
            target.add(Calendar.MONTH, -1)
        }

        val start = target.clone() as Calendar
        start.set(Calendar.DAY_OF_MONTH, 1)
        start.set(Calendar.HOUR_OF_DAY, 0)
        start.set(Calendar.MINUTE, 0)
        start.set(Calendar.SECOND, 0)
        start.set(Calendar.MILLISECOND, 0)

        val end = target.clone() as Calendar
        if (dayOfMonth == 1) {
            end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH))
            end.set(Calendar.HOUR_OF_DAY, 23)
            end.set(Calendar.MINUTE, 59)
            end.set(Calendar.SECOND, 59)
            end.set(Calendar.MILLISECOND, 999)
        } else {
            end.timeInMillis = today.timeInMillis
        }
        return start.timeInMillis to end.timeInMillis
    }

    private fun calculateSinceTimestamp(index: Int): Long {
        val calendar = Calendar.getInstance()
        when (index) {
            0 -> calendar.add(Calendar.DAY_OF_YEAR, -7) // Week
            1 -> calendar.add(Calendar.MONTH, -1)      // Month
            2 -> calendar.add(Calendar.MONTH, -6)      // 6 Months
            3 -> calendar.add(Calendar.YEAR, -1)       // Year
            else -> return 0L // All time
        }
        return calendar.timeInMillis
    }
}