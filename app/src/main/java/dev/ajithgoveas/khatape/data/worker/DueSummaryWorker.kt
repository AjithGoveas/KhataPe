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


import dev.ajithgoveas.khatape.MainActivity
import dev.ajithgoveas.khatape.data.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first


class DueSummaryWorker (
    appContext: Context,
    params: WorkerParameters,
    private val transactionRepository: TransactionRepository
) : CoroutineWorker(appContext, params) {

    companion object {
        const val SUMMARY_CHANNEL = "due_summary_channel"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // Get upcoming transactions for next 1 day
            val flow = transactionRepository.getUpcomingTransactionsWithFriend(daysAhead = 1)
            val list = flow.first()
            val pending = list.filter { !it.isSettled }
            if (pending.isEmpty()) return@withContext Result.success()

            val totalDues = pending.size
            val uniqueFriends = pending.map { it.friendId }.distinct().size

            // Permission check
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return@withContext Result.success()
            }

            val title = "You have $totalDues pending dues"
            val body = "From $uniqueFriends friend${if (uniqueFriends > 1) "s" else ""} due within 24 hours"

            val tapIntent = Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                (PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            else PendingIntent.FLAG_UPDATE_CURRENT

            val contentPendingIntent = PendingIntent.getActivity(
                applicationContext,
                0,
                tapIntent,
                flags
            )

            val builder = NotificationCompat.Builder(applicationContext, SUMMARY_CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(contentPendingIntent)

            NotificationManagerCompat.from(applicationContext).notify(9001, builder.build())

            Result.success()
        } catch (e: Exception) {
            // log and retry
            android.util.Log.w("DueSummaryWorker", "failed to build summary: ${e.message}")
            Result.retry()
        }
    }
}

