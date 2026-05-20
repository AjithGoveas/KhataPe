package dev.ajithgoveas.khatape.domain.usecase.friend

import dev.ajithgoveas.khatape.data.repository.FriendSummaryRepository
import dev.ajithgoveas.khatape.domain.model.FriendSummary

import kotlinx.coroutines.flow.Flow

class GetFriendSummariesUseCase (
    private val summaryRepository: FriendSummaryRepository
) {
    operator fun invoke(): Flow<List<FriendSummary>> = summaryRepository.getFriendSummaries()
}
