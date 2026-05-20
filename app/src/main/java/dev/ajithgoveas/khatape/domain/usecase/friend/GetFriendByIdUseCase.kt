package dev.ajithgoveas.khatape.domain.usecase.friend

import dev.ajithgoveas.khatape.data.local.entity.FriendEntity
import dev.ajithgoveas.khatape.data.repository.FriendRepository

import kotlinx.coroutines.flow.Flow

/**
 * Use case to fetch a friend by their ID.
 * Returns a domain-level Friend object.
 */
class GetFriendByIdUseCase (
    private val friendRepository: FriendRepository
) {
    operator fun invoke(friendId: Long): Flow<FriendEntity?> =
        friendRepository.getFriendById(friendId)
}
