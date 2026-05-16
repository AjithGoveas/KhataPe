package dev.ajithgoveas.khatape.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import dev.ajithgoveas.khatape.data.worker.ReminderWorker
import dev.ajithgoveas.khatape.data.worker.SettleTransactionWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val txnId = intent.getLongExtra("transaction_id", -1L)
        if (txnId <= 0L) return

        when (action) {
            ACTION_SNOOZE -> {
                val snoozeMillis =
                    intent.getLongExtra(EXTRA_SNOOZE_MILLIS, TimeUnit.MINUTES.toMillis(15))
                // schedule new work with snoozeMillis
                scheduleWork(context, txnId, snoozeMillis)
                Log.d("NotificationActionReceiver", "Snooze txn=$txnId for $snoozeMillis ms")
            }

            ACTION_MARK_PAID -> {
                // Enqueue a Hilt worker to mark the transaction settled (so we don't rely on DI in receiver)
                CoroutineScope(Dispatchers.Default).launch {
                    scheduleSettleWorker(context, txnId)
                }
            }
        }
    }

    private fun scheduleWork(context: Context, txnId: Long, delayMillis: Long) {
        val data = Data.Builder().putLong(ReminderWorker.KEY_TRANSACTION_ID, txnId).build()
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("due_notification")
            .build()
        val uniqueName = "txn_reminder_$txnId"
        WorkManager.getInstance(context)
            .enqueueUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, request)
    }

    private fun scheduleSettleWorker(context: Context, txnId: Long) {
        val data = Data.Builder().putLong(SettleTransactionWorker.KEY_TRANSACTION_ID, txnId).build()
        val request = OneTimeWorkRequestBuilder<SettleTransactionWorker>()
            .setInputData(data)
            .addTag("settle_transaction")
            .build()
        val uniqueName = "settle_txn_$txnId"
        WorkManager.getInstance(context)
            .enqueueUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, request)

        // Also cancel the reminder work
        val reminderUnique = "txn_reminder_$txnId"
        WorkManager.getInstance(context).cancelUniqueWork(reminderUnique)
    }

    companion object {
        const val ACTION_SNOOZE = "dev.ajithgoveas.khatape.action.SNOOZE"
        const val ACTION_MARK_PAID = "dev.ajithgoveas.khatape.action.MARK_PAID"
        const val EXTRA_SNOOZE_MILLIS = "extra_snooze_millis"
    }
}
