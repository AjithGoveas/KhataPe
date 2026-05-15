package dev.ajithgoveas.khatape.data.repository

import dev.ajithgoveas.khatape.data.local.dao.FriendSummaryDao
import dev.ajithgoveas.khatape.domain.model.FriendSummary

import kotlinx.coroutines.flow.Flow

class FriendSummaryRepository (
    private val friendSummaryDao: FriendSummaryDao
) {

    fun getFriendSummaries(): Flow<List<FriendSummary>> =
        friendSummaryDao.getFriendSummaries()

    fun getFriendSummaryById(friendId: Long): Flow<FriendSummary?> =
        friendSummaryDao.getFriendSummary(friendId)
}
