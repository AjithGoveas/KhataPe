package dev.ajithgoveas.khatape.data.repository

import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dev.ajithgoveas.khatape.domain.repository.ReminderRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import android.content.Context
class ReminderRepositoryImpl (
    private val context: Context,
    private val workManager: WorkManager
) : ReminderRepository {

    override suspend fun scheduleReminder(transactionId: Long, dueDateMillis: Long?) {
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val delay = when {
                dueDateMillis == null -> 0L
                dueDateMillis <= now -> 0L
                else -> dueDateMillis - now
            }

            val data = Data.Builder().putLong(dev.ajithgoveas.khatape.data.worker.ReminderWorker.KEY_TRANSACTION_ID, transactionId).build()

            val request = OneTimeWorkRequestBuilder<dev.ajithgoveas.khatape.data.worker.ReminderWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag("due_notification")
                .build()

            val uniqueName = "txn_reminder_$transactionId"
            workManager.enqueueUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, request)
        }
    }

    override suspend fun cancelReminder(transactionId: Long) {
        withContext(Dispatchers.IO) {
            val uniqueName = "txn_reminder_$transactionId"
            workManager.cancelUniqueWork(uniqueName)
        }
    }
}
