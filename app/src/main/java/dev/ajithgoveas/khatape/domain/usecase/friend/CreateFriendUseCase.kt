package dev.ajithgoveas.khatape.domain.usecase.friend

import dev.ajithgoveas.khatape.data.repository.FriendRepository


class CreateFriendUseCase (
    private val friendRepository: FriendRepository
) {
    suspend operator fun invoke(name: String): Long {
        return friendRepository.createFriend(name)
    }
}
