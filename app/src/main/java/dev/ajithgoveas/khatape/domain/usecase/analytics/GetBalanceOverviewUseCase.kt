package dev.ajithgoveas.khatape.domain.usecase.analytics

import dev.ajithgoveas.khatape.data.repository.TransactionRepository
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
import dev.ajithgoveas.khatape.ui.screen.analytics.BalanceOverview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar


class GetBalanceOverviewUseCase(
    private val repository: TransactionRepository
) {
    operator fun invoke(timeframeIndex: Int): Flow<BalanceOverview> {
        val since = calculateSinceTimestamp(timeframeIndex)

        return repository.getAllTransactionsSince(since).map { transactions ->
            // Single-pass calculation: O(n)
            val overview = transactions.fold(BalanceOverview(0.0, 0.0, 0.0)) { acc, trans ->
                when (trans.direction) {
                    TransactionDirection.CREDIT -> acc.copy(
                        totalReceivable = acc.totalReceivable + trans.amount,
                        netBalance = acc.netBalance + trans.amount
                    )

                    TransactionDirection.DEBIT -> acc.copy(
                        totalPayable = acc.totalPayable + trans.amount,
                        netBalance = acc.netBalance - trans.amount
                    )
                }
            }
            overview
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
