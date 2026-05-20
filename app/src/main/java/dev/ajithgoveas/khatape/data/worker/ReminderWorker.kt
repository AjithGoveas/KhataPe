package dev.ajithgoveas.khatape.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dev.ajithgoveas.khatape.data.notification.KhataPeNotificationManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters,
    private val notificationManager: KhataPeNotificationManager
) : CoroutineWorker(appContext, params) {

    companion object {
        const val KEY_FRIEND_ID = "friend_id"
        const val KEY_FRIEND_NAME = "friend_name"
        const val KEY_AMOUNT = "amount"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val friendId = inputData.getLong(KEY_FRIEND_ID, -1L)
        val friendName = inputData.getString(KEY_FRIEND_NAME) ?: "Friend"
        val amount = inputData.getDouble(KEY_AMOUNT, 0.0)

        val title = "Settlement Reminder"
        val message = "Don't forget to settle ₹${"%,.0f".format(amount)} with $friendName."

        notificationManager.showReminderNotification(
            title = title,
            message = message,
            friendId = if (friendId > 0) friendId else null
        )
        Result.success()
    }
}
