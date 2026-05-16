package dev.ajithgoveas.khatape.domain.usecase.analytics

import androidx.compose.ui.graphics.Color
import dev.ajithgoveas.khatape.data.repository.TransactionRepository
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.model.LineParameters
import dev.ajithgoveas.khatape.ui.components.charts.lineChart.model.LineType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

import kotlin.math.absoluteValue

class GetNetWorthTrendUseCase(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(timeframeIndex: Int): Flow<TrendResult> {
        val since = calculateSinceTimestamp(timeframeIndex)

        return transactionRepository.getAllTransactionsSince(since).map { transactions ->
            if (transactions.isEmpty()) return@map TrendResult.Empty

            val sorted = transactions.sortedBy { it.timestamp }
            var runningBalance = 0.0

            val allPoints = sorted.map { trans ->
                if (trans.direction == TransactionDirection.CREDIT) {
                    runningBalance += trans.amount
                } else {
                    runningBalance -= trans.amount
                }

                val dateLabel = SimpleDateFormat("dd MMM", Locale.getDefault())
                    .format(Date(trans.timestamp))

                ChartPoint(value = runningBalance, label = dateLabel)
            }

            // For trend, we show more points if timeframe is larger
            val pointsToTake = when (timeframeIndex) {
                0 -> 7
                1 -> 15
                2 -> 30
                3 -> 50
                else -> 10
            }

            val recentPoints = allPoints.takeLast(pointsToTake)

            TrendResult.Success(
                lineParameters = LineParameters(
                    label = "Net Balance",
                    data = recentPoints.map { it.value.absoluteValue },
                    lineColor = Color(0xFF6C3428),
                    lineType = LineType.CURVED_LINE,
                    lineShadow = true
                ),
                labels = recentPoints.map { it.label }
            )
        }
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

// Data models to keep the UI and UseCase in sync
data class ChartPoint(val value: Double, val label: String)

sealed class TrendResult {
    object Empty : TrendResult()
    data class Success(
        val lineParameters: LineParameters,
        val labels: List<String>
    ) : TrendResult()
}
