package dev.ajithgoveas.khatape.domain.usecase.notification

import dev.ajithgoveas.khatape.domain.repository.ReminderRepository


class ScheduleReminderUseCase (
    private val reminderRepository: ReminderRepository
) {
    suspend operator fun invoke(transactionId: Long, dueDateMillis: Long?) {
        reminderRepository.scheduleReminder(transactionId, dueDateMillis)
    }
}

