package dev.ajithgoveas.khatape.domain.usecase.analytics

import dev.ajithgoveas.khatape.data.repository.TransactionRepository
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
import dev.ajithgoveas.khatape.ui.components.charts.barChart.model.BarParameters
import dev.ajithgoveas.khatape.ui.theme.ExpenseRed
import dev.ajithgoveas.khatape.ui.theme.IncomeGreen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

data class CashFlowResult(
    val barParameters: List<BarParameters>,
    val labels: List<String>
)

class GetCashFlowHistoryUseCase(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(timeframeIndex: Int): Flow<CashFlowResult> {
        val zoneId = ZoneId.systemDefault()
        return transactionRepository.getAllTransactions().map { transactions ->
            val today = LocalDate.now(zoneId)

            val (dates, _) = when (timeframeIndex) {
                0 -> { // Week: Daily for last 7 days
                    val lastSevenDays = (0..6).map { today.minusDays(it.toLong()) }.reversed()
                    lastSevenDays to { date: LocalDate -> date }
                }

                1 -> { // Month: Grouped by week (last 4 weeks)
                    val lastFourWeeks = (0..3).map { today.minusWeeks(it.toLong()) }.reversed()
                    lastFourWeeks to { date: LocalDate ->
                        // Find which of the 4 weeks this date belongs to
                        lastFourWeeks.findLast { it.isBefore(date) || it.isEqual(date) }
                            ?: lastFourWeeks.first()
                    }
                }

                else -> { // Year/6Months: Monthly aggregation
                    val monthsToTake = if (timeframeIndex == 2) 6 else 12
                    val lastMonths = (0 until monthsToTake).map {
                        today.minusMonths(it.toLong()).withDayOfMonth(1)
                    }.reversed()
                    lastMonths to { date: LocalDate -> date.withDayOfMonth(1) }
                }
            }

            val inboundDataMap = mutableMapOf<LocalDate, Double>()
            val outboundDataMap = mutableMapOf<LocalDate, Double>()

            // Initialize maps
            dates.forEach {
                inboundDataMap[it] = 0.0
                outboundDataMap[it] = 0.0
            }

            transactions.forEach { trans ->
                val transDate = Instant.ofEpochMilli(trans.timestamp).atZone(zoneId).toLocalDate()

                val key = when (timeframeIndex) {
                    0 -> transDate
                    1 -> dates.findLast { it.isBefore(transDate) || it.isEqual(transDate) }
                    else -> transDate.withDayOfMonth(1)
                }

                if (key != null && key in inboundDataMap) {
                    if (trans.direction == TransactionDirection.CREDIT) {
                        inboundDataMap[key] = inboundDataMap[key]!! + trans.amount
                    } else {
                        outboundDataMap[key] = outboundDataMap[key]!! + trans.amount
                    }
                }
            }

            val inboundList = dates.map { inboundDataMap[it] ?: 0.0 }
            val outboundList = dates.map { outboundDataMap[it] ?: 0.0 }

            CashFlowResult(
                barParameters = listOf(
                    BarParameters("Inbound", inboundList, IncomeGreen),
                    BarParameters("Outbound", outboundList, ExpenseRed)
                ),
                labels = dates.map { date ->
                    when (timeframeIndex) {
                        0 -> date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                        1 -> "W${((today.toEpochDay() - date.toEpochDay()) / 7).let { 4 - it }}"
                        else -> date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                    }
                }
            )
        }
    }
}
