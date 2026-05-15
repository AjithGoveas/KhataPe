package dev.ajithgoveas.khatape.data.worker

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.ExistingWorkPolicy


import dev.ajithgoveas.khatape.MainActivity
import dev.ajithgoveas.khatape.data.repository.TransactionRepository
import dev.ajithgoveas.khatape.receiver.NotificationActionReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit


class ReminderWorker (
    appContext: Context,
    params: WorkerParameters,
    private val transactionRepository: TransactionRepository
) : CoroutineWorker(appContext, params) {

    companion object {
        const val NOTIF_CHANNEL = "due_date_channel"
        const val KEY_TRANSACTION_ID = "transaction_id"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val txnId = inputData.getLong(KEY_TRANSACTION_ID, -1L)
        if (txnId <= 0L) return@withContext Result.failure()

        val txn = transactionRepository.getTransactionById(txnId).first()

        if (txn == null) return@withContext Result.failure()
        if (txn.isSettled) return@withContext Result.success()

        // Build notification
        val notifId = txnId.hashCode()
        val title = "Due with ${txn.friendId}"
        val body = "${txn.description} — Due: ${txn.dueDate ?: "Unknown"}"

        // Check notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return@withContext Result.success() // cannot post
        }

        // Content intent: open MainActivity and navigate to the expense detail
        val tapIntent = Intent(applicationContext, MainActivity::class.java).apply {
            putExtra("navigate_to_view_expense", true)
            putExtra("expense_id", txnId)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            (PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        else PendingIntent.FLAG_UPDATE_CURRENT
        val contentPendingIntent = PendingIntent.getActivity(
            applicationContext,
            txnId.hashCode(),
            tapIntent,
            contentPendingIntentFlags
        )

        // Snooze actions
        val snooze15 = Intent(applicationContext, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_SNOOZE
            putExtra("transaction_id", txnId)
            putExtra(NotificationActionReceiver.EXTRA_SNOOZE_MILLIS, TimeUnit.MINUTES.toMillis(15))
        }
        val snooze30 = Intent(applicationContext, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_SNOOZE
            putExtra("transaction_id", txnId)
            putExtra(NotificationActionReceiver.EXTRA_SNOOZE_MILLIS, TimeUnit.MINUTES.toMillis(30))
        }
        val snooze60 = Intent(applicationContext, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_SNOOZE
            putExtra("transaction_id", txnId)
            putExtra(NotificationActionReceiver.EXTRA_SNOOZE_MILLIS, TimeUnit.MINUTES.toMillis(60))
        }

        val broadcastFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            (PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        else PendingIntent.FLAG_UPDATE_CURRENT

        val snooze15Pending = PendingIntent.getBroadcast(applicationContext, (txnId + 15).hashCode(), snooze15, broadcastFlag)
        val snooze30Pending = PendingIntent.getBroadcast(applicationContext, (txnId + 30).hashCode(), snooze30, broadcastFlag)
        val snooze60Pending = PendingIntent.getBroadcast(applicationContext, (txnId + 60).hashCode(), snooze60, broadcastFlag)

        val markPaidIntent = Intent(applicationContext, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_MARK_PAID
            putExtra("transaction_id", txnId)
        }
        val markPaidPending = PendingIntent.getBroadcast(applicationContext, (txnId + 999).hashCode(), markPaidIntent, broadcastFlag)

        val builder = NotificationCompat.Builder(applicationContext, NOTIF_CHANNEL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(android.R.drawable.ic_media_pause, "Snooze 15m", snooze15Pending)
            .addAction(android.R.drawable.ic_media_pause, "Snooze 30m", snooze30Pending)
            .addAction(android.R.drawable.ic_media_pause, "Snooze 1h", snooze60Pending)
            .addAction(android.R.drawable.ic_input_add, "Mark as paid", markPaidPending)

        NotificationManagerCompat.from(applicationContext).notify(notifId, builder.build())

        // Schedule next occurrence based on due date
        val now = System.currentTimeMillis()
        val due = txn.dueDate
        if (due != null) {
            val threeDays = TimeUnit.DAYS.toMillis(3)
            val oneDay = TimeUnit.DAYS.toMillis(1)
            val nextDelay = when {
                now < (due - threeDays) -> (due - threeDays) - now
                now < (due - oneDay) -> (due - oneDay) - now
                now < due -> (due - now).coerceAtLeast(0L)
                now >= due -> TimeUnit.HOURS.toMillis(1) // every hour after due until settled
                else -> -1L
            }

            if (nextDelay >= 0L) {
                val data = androidx.work.Data.Builder().putLong(KEY_TRANSACTION_ID, txnId).build()
                val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                    .setInitialDelay(nextDelay, TimeUnit.MILLISECONDS)
                    .setInputData(data)
                    .addTag("due_notification")
                    .build()
                val uniqueName = "txn_reminder_$txnId"
                androidx.work.WorkManager.getInstance(applicationContext).enqueueUniqueWork(uniqueName, ExistingWorkPolicy.REPLACE, request)
            }
        }

        Result.success()
    }
}

