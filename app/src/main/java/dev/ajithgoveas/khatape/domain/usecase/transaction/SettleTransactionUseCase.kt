package dev.ajithgoveas.khatape.domain.usecase.transaction

import dev.ajithgoveas.khatape.data.repository.TransactionRepository


class SettleTransactionUseCase (
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(transactionId: Long): Int {
        return transactionRepository.settleTransaction(transactionId = transactionId)
    }
}
