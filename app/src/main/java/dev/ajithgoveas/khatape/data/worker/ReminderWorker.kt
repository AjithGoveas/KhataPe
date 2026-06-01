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
        const val KEY_TX_IDS = "selected_transaction_ids"
        const val KEY_SNOOZE_COUNT = "snooze_count"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val friendId = inputData.getLong(KEY_FRIEND_ID, -1L)
        val friendName = inputData.getString(KEY_FRIEND_NAME) ?: "Friend"
        val amount = inputData.getDouble(KEY_AMOUNT, 0.0)
        val txIds = inputData.getLongArray(KEY_TX_IDS)
        val snoozeCount = inputData.getInt(KEY_SNOOZE_COUNT, 0)

        val title = "Settlement Reminder"
        val message = if (txIds != null && txIds.isNotEmpty()) {
            "Don't forget to settle <b>₹${"%,.0f".format(amount)}</b> for <b>${txIds.size} transaction${if (txIds.size > 1) "s" else ""}</b> with <b>$friendName</b>."
        } else {
            "Don't forget to settle <b>₹${"%,.0f".format(amount)}</b> with <b>$friendName</b>."
        }

        notificationManager.showReminderNotification(
            title = title,
            message = message,
            friendId = if (friendId > 0) friendId else null,
            friendName = friendName,
            txIds = txIds,
            snoozeCount = snoozeCount,
            amount = amount
        )
        Result.success()
    }
}
