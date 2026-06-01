package dev.ajithgoveas.khatape.data.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dev.ajithgoveas.khatape.data.worker.ReminderWorker
import java.util.concurrent.TimeUnit

class NotificationActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_SNOOZE = "dev.ajithgoveas.khatape.ACTION_SNOOZE"
        const val ACTION_REMIND_1H = "dev.ajithgoveas.khatape.ACTION_REMIND_1H"
        const val ACTION_REMIND_TOMORROW = "dev.ajithgoveas.khatape.ACTION_REMIND_TOMORROW"

        const val EXTRA_FRIEND_ID = "friend_id"
        const val EXTRA_FRIEND_NAME = "friend_name"
        const val EXTRA_AMOUNT = "amount"
        const val EXTRA_TX_IDS = "selected_transaction_ids"
        const val EXTRA_SNOOZE_COUNT = "snooze_count"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val friendId = intent.getLongExtra(EXTRA_FRIEND_ID, -1L)
        if (friendId == -1L) return

        val friendName = intent.getStringExtra(EXTRA_FRIEND_NAME) ?: "Friend"
        val amount = intent.getDoubleExtra(EXTRA_AMOUNT, 0.0)
        val txIds = intent.getLongArrayExtra(EXTRA_TX_IDS)
        val snoozeCount = intent.getIntExtra(EXTRA_SNOOZE_COUNT, 0)

        // Dismiss the active notification
        val notificationManager = NotificationManagerCompat.from(context)
        notificationManager.cancel(friendId.toInt())

        val workManager = WorkManager.getInstance(context)

        var newSnoozeCount = snoozeCount
        val delayMillis = when (action) {
            ACTION_SNOOZE -> {
                if (snoozeCount >= 3) {
                    // Maximum of 3 snoozes reached. Default to Tomorrow (24 hours).
                    newSnoozeCount = 0
                    TimeUnit.DAYS.toMillis(1)
                } else {
                    newSnoozeCount = snoozeCount + 1
                    TimeUnit.MINUTES.toMillis(5)
                }
            }
            ACTION_REMIND_1H -> {
                newSnoozeCount = 0
                TimeUnit.HOURS.toMillis(1)
            }
            ACTION_REMIND_TOMORROW -> {
                newSnoozeCount = 0
                TimeUnit.DAYS.toMillis(1)
            }
            else -> return
        }

        val inputData = Data.Builder()
            .putLong(ReminderWorker.KEY_FRIEND_ID, friendId)
            .putString(ReminderWorker.KEY_FRIEND_NAME, friendName)
            .putDouble(ReminderWorker.KEY_AMOUNT, amount)
            .putInt(ReminderWorker.KEY_SNOOZE_COUNT, newSnoozeCount)

        if (txIds != null) {
            inputData.putLongArray(ReminderWorker.KEY_TX_IDS, txIds)
        }

        val reminderRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(inputData.build())
            .build()

        workManager.enqueue(reminderRequest)
    }
}
