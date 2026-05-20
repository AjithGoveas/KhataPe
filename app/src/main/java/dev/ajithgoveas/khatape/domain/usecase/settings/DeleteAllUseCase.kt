package dev.ajithgoveas.khatape.domain.usecase.settings

import dev.ajithgoveas.khatape.data.repository.FriendRepository
import dev.ajithgoveas.khatape.data.repository.TransactionRepository


class DeleteAllUseCase (
    private val friendRepository: FriendRepository,
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke() {
//        transactionRepository.deleteAll()
        friendRepository.deleteAll()
    }
}
