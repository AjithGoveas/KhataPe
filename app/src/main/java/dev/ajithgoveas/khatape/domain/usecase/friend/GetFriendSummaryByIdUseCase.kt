package dev.ajithgoveas.khatape.domain.usecase.friend

import dev.ajithgoveas.khatape.data.repository.FriendSummaryRepository
import dev.ajithgoveas.khatape.domain.model.FriendSummary

import kotlinx.coroutines.flow.Flow

class GetFriendSummaryByIdUseCase (
    private val summaryRepository: FriendSummaryRepository
) {
    // ⚠️ Removed the 'suspend' keyword and correctly return a Flow.
    operator fun invoke(friendId: Long): Flow<FriendSummary?> {
        return summaryRepository.getFriendSummaryById(friendId)
    }
}
