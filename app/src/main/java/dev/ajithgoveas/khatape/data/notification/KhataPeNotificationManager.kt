package dev.ajithgoveas.khatape.data.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.text.Html
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import dev.ajithgoveas.khatape.MainActivity
import dev.ajithgoveas.khatape.R

class KhataPeNotificationManager(private val context: Context) {

    companion object {
        private const val CHANNEL_ID = "ledger_reminders"
        private const val CHANNEL_NAME = "Ledger Reminders"
        private const val CHANNEL_DESCRIPTION = "Notifications for settlement reminders"
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESCRIPTION
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showReminderNotification(
        title: String,
        message: String,
        friendId: Long? = null,
        friendName: String? = null,
        expenseId: Long? = null,
        txIds: LongArray? = null,
        snoozeCount: Int = 0,
        amount: Double = 0.0
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            if (friendId != null) {
                putExtra("navigate_to_friend_detail", true)
                putExtra("friend_id", friendId)
            }
            if (expenseId != null) {
                putExtra("navigate_to_view_expense", true)
                putExtra("expense_id", expenseId)
            }
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, System.currentTimeMillis().toInt(), intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val formattedMessage = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Html.fromHtml(message, Html.FROM_HTML_MODE_LEGACY)
        } else {
            @Suppress("DEPRECATION")
            Html.fromHtml(message)
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(formattedMessage)
            .setSubText("KhataPe Reminder")
            .setStyle(NotificationCompat.BigTextStyle().bigText(formattedMessage))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setColor(ContextCompat.getColor(context, R.color.khatape_purple))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        if (friendName != null) {
            builder.setLargeIcon(createAvatarBitmap(friendName))
        }

        val notificationId = friendId?.toInt() ?: System.currentTimeMillis().toInt()

        if (friendId != null) {
            val name = friendName ?: "Friend"

            // 1. Snooze Action (only if snoozeCount < 3)
            if (snoozeCount < 3) {
                val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                    action = NotificationActionReceiver.ACTION_SNOOZE
                    putExtra(NotificationActionReceiver.EXTRA_FRIEND_ID, friendId)
                    putExtra(NotificationActionReceiver.EXTRA_FRIEND_NAME, name)
                    putExtra(NotificationActionReceiver.EXTRA_AMOUNT, amount)
                    putExtra(NotificationActionReceiver.EXTRA_TX_IDS, txIds)
                    putExtra(NotificationActionReceiver.EXTRA_SNOOZE_COUNT, snoozeCount)
                }
                val snoozePendingIntent = PendingIntent.getBroadcast(
                    context,
                    notificationId * 10 + 1,
                    snoozeIntent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                builder.addAction(
                    android.R.drawable.ic_lock_idle_alarm,
                    "Snooze",
                    snoozePendingIntent
                )
            }

            // 2. In 1 Hour Action
            val remind1hIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = NotificationActionReceiver.ACTION_REMIND_1H
                putExtra(NotificationActionReceiver.EXTRA_FRIEND_ID, friendId)
                putExtra(NotificationActionReceiver.EXTRA_FRIEND_NAME, name)
                putExtra(NotificationActionReceiver.EXTRA_AMOUNT, amount)
                putExtra(NotificationActionReceiver.EXTRA_TX_IDS, txIds)
            }
            val remind1hPendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId * 10 + 2,
                remind1hIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            builder.addAction(
                android.R.drawable.ic_menu_recent_history,
                "In 1 Hour",
                remind1hPendingIntent
            )

            // 3. Tomorrow Action
            val remindTomorrowIntent =
                Intent(context, NotificationActionReceiver::class.java).apply {
                    action = NotificationActionReceiver.ACTION_REMIND_TOMORROW
                    putExtra(NotificationActionReceiver.EXTRA_FRIEND_ID, friendId)
                    putExtra(NotificationActionReceiver.EXTRA_FRIEND_NAME, name)
                    putExtra(NotificationActionReceiver.EXTRA_AMOUNT, amount)
                    putExtra(NotificationActionReceiver.EXTRA_TX_IDS, txIds)
                }
            val remindTomorrowPendingIntent = PendingIntent.getBroadcast(
                context,
                notificationId * 10 + 3,
                remindTomorrowIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            builder.addAction(
                android.R.drawable.ic_menu_today,
                "Tomorrow",
                remindTomorrowPendingIntent
            )
        }

        with(NotificationManagerCompat.from(context)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) return
            }
            notify(notificationId, builder.build())
        }
    }

    private fun createAvatarBitmap(name: String): Bitmap {
        val size = 120 // pixels
        val bitmap = createBitmap(size, size)
        val canvas = Canvas(bitmap)

        // Circle Background Color
        val paintBg = Paint().apply {
            color = "#6B58F5".toColorInt() // KhataPe Purple Accent
            isAntiAlias = true
            style = Paint.Style.FILL
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paintBg)

        // Initials Text
        val initial = if (name.isNotEmpty()) name.take(1).uppercase() else "?"
        val paintText = Paint().apply {
            color = Color.WHITE
            textSize = 52f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        // Center text vertically
        val textBounds = android.graphics.Rect()
        paintText.getTextBounds(initial, 0, initial.length, textBounds)
        val textHeight = textBounds.height()
        canvas.drawText(initial, size / 2f, (size / 2f) + (textHeight / 2f), paintText)

        return bitmap
    }
}
