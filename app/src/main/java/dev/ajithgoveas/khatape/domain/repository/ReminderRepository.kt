package dev.ajithgoveas.khatape.domain.repository

interface ReminderRepository {
    suspend fun scheduleReminder(transactionId: Long, dueDateMillis: Long?)
    suspend fun cancelReminder(transactionId: Long)
}

