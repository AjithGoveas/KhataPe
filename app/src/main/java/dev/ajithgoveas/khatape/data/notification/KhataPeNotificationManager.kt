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
import android.util.LruCache
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import dev.ajithgoveas.khatape.MainActivity
import dev.ajithgoveas.khatape.R
import dev.ajithgoveas.khatape.data.local.dao.TransactionDao
import dev.ajithgoveas.khatape.domain.model.TransactionDirection
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Handles all notification-related logic for KhataPe, including channel creation,
 * custom RemoteViews population, and action handling.
 */
class KhataPeNotificationManager(
    private val context: Context,
    private val transactionDao: TransactionDao
) {

    companion object {
        private const val CHANNEL_ID = "ledger_reminders"
        private const val CHANNEL_NAME = "Ledger Reminders"
        private const val CHANNEL_DESCRIPTION = "Notifications for settlement reminders"
        
        private const val MAX_AVATAR_CACHE_SIZE = 20
        private const val MAX_TRANSACTION_ROWS = 3
        private const val AVATAR_SIZE_PX = 120
    }

    // Performance Caches
    private val avatarCache = LruCache<String, Bitmap>(MAX_AVATAR_CACHE_SIZE)
    private val dateFormatter = SimpleDateFormat("dd MMM", Locale.getDefault())
    private val tagRegex = "\\[(.*?)]".toRegex()
    private val whitespaceRegex = "\\s+".toRegex()

    // Semantic Colors
    private val colorIncome by lazy { ContextCompat.getColor(context, R.color.income_green) }
    private val colorExpense by lazy { ContextCompat.getColor(context, R.color.expense_red) }
    private val colorMuted by lazy { ContextCompat.getColor(context, R.color.text_muted_light) }
    private val colorPurple by lazy { ContextCompat.getColor(context, R.color.modern_purple_accent) }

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

    /**
     * Builds and displays a high-fidelity reminder notification.
     */
    suspend fun showReminderNotification(
        title: String,
        message: String,
        friendId: Long? = null,
        friendName: String? = null,
        expenseId: Long? = null,
        txIds: LongArray? = null,
        snoozeCount: Int = 0,
        amount: Double = 0.0
    ) {
        val notificationId = friendId?.toInt() ?: System.currentTimeMillis().toInt()
        
        // 1. Content Intent
        val contentIntent = createMainPendingIntent(friendId, expenseId)
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, System.currentTimeMillis().toInt(), contentIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // 2. Prepare View Content
        val formattedMessage = formatHtmlMessage(message)
        val collapsedView = RemoteViews(context.packageName, R.layout.notification_reminder_collapsed)
        val expandedView = RemoteViews(context.packageName, R.layout.notification_reminder_expanded)

        setupBasicViews(collapsedView, expandedView, title, formattedMessage, friendName, amount)

        // 3. Dynamic Transaction List (Expanded Only)
        if (friendId != null) {
            populateTransactions(expandedView, friendId, txIds)
            setupActionButtons(expandedView, notificationId, friendId, friendName, amount, txIds, snoozeCount)
        } else {
            hideActionButtons(expandedView)
        }

        // 4. Build Notification
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setCustomContentView(collapsedView)
            .setCustomBigContentView(expandedView)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setColor(colorPurple)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        sendNotification(notificationId, builder.build())
    }

    private fun createMainPendingIntent(friendId: Long?, expenseId: Long?): Intent {
        return Intent(context, MainActivity::class.java).apply {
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
    }

    private fun formatHtmlMessage(message: String): CharSequence {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Html.fromHtml(message, Html.FROM_HTML_MODE_LEGACY)
        } else {
            @Suppress("DEPRECATION")
            Html.fromHtml(message)
        }
    }

    private fun setupBasicViews(
        collapsed: RemoteViews,
        expanded: RemoteViews,
        title: String,
        message: CharSequence,
        friendName: String?,
        amount: Double
    ) {
        val avatar = friendName?.let { getAvatarBitmap(it) }
        val amtText = if (amount > 0.0) "₹${"%,.0f".format(amount)}" else null

        listOf(collapsed, expanded).forEach { view ->
            view.setTextViewText(R.id.notification_title, title)
            view.setTextViewText(R.id.notification_message, message)

            avatar?.let { view.setImageViewBitmap(R.id.notification_avatar, it) }

            if (amtText != null) {
                view.setTextViewText(R.id.notification_amount_badge, amtText)
                view.setInt(R.id.notification_amount_badge, "setBackgroundResource", R.drawable.bg_pill_purple)
                view.setViewVisibility(R.id.notification_amount_badge, View.VISIBLE)
            } else {
                view.setViewVisibility(R.id.notification_amount_badge, View.GONE)
            }
        }
    }

    private suspend fun populateTransactions(expandedView: RemoteViews, friendId: Long, txIds: LongArray?) {
        val containerId = R.id.notification_transactions_container
        val separatorId = R.id.notification_separator

        expandedView.setViewVisibility(separatorId, View.GONE)
        expandedView.setViewVisibility(containerId, View.GONE)
        expandedView.removeAllViews(containerId)

        val selectedTxs = try {
            val allTransactions = transactionDao.getByFriend(friendId).first()
            if (txIds != null && txIds.isNotEmpty()) {
                allTransactions.filter { it.id in txIds }
            } else {
                allTransactions.filter { !it.isSettled }
            }
        } catch (_: Exception) {
            emptyList()
        }

        if (selectedTxs.isNotEmpty()) {
            expandedView.setViewVisibility(separatorId, View.VISIBLE)
            expandedView.setViewVisibility(containerId, View.VISIBLE)

            val displayCount = if (selectedTxs.size > MAX_TRANSACTION_ROWS) 2 else selectedTxs.size
            for (i in 0 until displayCount) {
                val tx = selectedTxs[i]
                val item = RemoteViews(context.packageName, R.layout.notification_transaction_item)

                val dateStr = dateFormatter.format(Date(tx.timestamp))
                item.setTextViewText(R.id.item_date, dateStr)

                val cleanDesc = tx.description.replace(tagRegex, "").replace(whitespaceRegex, " ").trim()
                item.setTextViewText(R.id.item_desc, cleanDesc)

                val isCredit = tx.direction == TransactionDirection.CREDIT
                val amtText = "${if (isCredit) "+" else "-"}₹${"%,.0f".format(tx.amount)}"
                
                item.setTextViewText(R.id.item_amount, amtText)
                item.setTextColor(R.id.item_amount, if (isCredit) colorIncome else colorExpense)

                expandedView.addView(containerId, item)
            }

            if (selectedTxs.size > MAX_TRANSACTION_ROWS) {
                val remaining = selectedTxs.size - 2
                val moreItem = RemoteViews(context.packageName, R.layout.notification_transaction_item)
                moreItem.setTextViewText(R.id.item_date, "")
                moreItem.setTextViewText(R.id.item_desc, "+$remaining more transaction${if (remaining > 1) "s" else ""}...")
                moreItem.setTextViewText(R.id.item_amount, "")
                moreItem.setTextColor(R.id.item_desc, colorMuted)
                expandedView.addView(containerId, moreItem)
            }
        }
    }

    private fun setupActionButtons(
        expanded: RemoteViews,
        notificationId: Int,
        friendId: Long,
        friendName: String?,
        amount: Double,
        txIds: LongArray?,
        snoozeCount: Int
    ) {
        val name = friendName ?: "Friend"

        // 1. Snooze Action
        if (snoozeCount < 3) {
            val intent = createActionIntent(NotificationActionReceiver.ACTION_SNOOZE, friendId, name, amount, txIds, snoozeCount)
            val pendingIntent = getBroadcastPendingIntent(notificationId * 10 + 1, intent)
            expanded.setOnClickPendingIntent(R.id.btn_snooze, pendingIntent)
            expanded.setViewVisibility(R.id.btn_snooze, View.VISIBLE)
        } else {
            expanded.setViewVisibility(R.id.btn_snooze, View.GONE)
        }

        // 2. In 1 Hour Action
        val remind1hIntent = createActionIntent(NotificationActionReceiver.ACTION_REMIND_1H, friendId, name, amount, txIds)
        expanded.setOnClickPendingIntent(R.id.btn_1h, getBroadcastPendingIntent(notificationId * 10 + 2, remind1hIntent))
        expanded.setViewVisibility(R.id.btn_1h, View.VISIBLE)

        // 3. Tomorrow Action
        val remindTomorrowIntent = createActionIntent(NotificationActionReceiver.ACTION_REMIND_TOMORROW, friendId, name, amount, txIds)
        expanded.setOnClickPendingIntent(R.id.btn_tomorrow, getBroadcastPendingIntent(notificationId * 10 + 3, remindTomorrowIntent))
        expanded.setViewVisibility(R.id.btn_tomorrow, View.VISIBLE)
    }

    private fun hideActionButtons(expanded: RemoteViews) {
        expanded.setViewVisibility(R.id.btn_snooze, View.GONE)
        expanded.setViewVisibility(R.id.btn_1h, View.GONE)
        expanded.setViewVisibility(R.id.btn_tomorrow, View.GONE)
    }

    private fun createActionIntent(
        action: String,
        friendId: Long,
        name: String,
        amount: Double,
        txIds: LongArray?,
        snoozeCount: Int = 0
    ): Intent {
        return Intent(context, NotificationActionReceiver::class.java).apply {
            this.action = action
            putExtra(NotificationActionReceiver.EXTRA_FRIEND_ID, friendId)
            putExtra(NotificationActionReceiver.EXTRA_FRIEND_NAME, name)
            putExtra(NotificationActionReceiver.EXTRA_AMOUNT, amount)
            putExtra(NotificationActionReceiver.EXTRA_TX_IDS, txIds)
            putExtra(NotificationActionReceiver.EXTRA_SNOOZE_COUNT, snoozeCount)
        }
    }

    private fun getBroadcastPendingIntent(requestCode: Int, intent: Intent): PendingIntent {
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun sendNotification(id: Int, notification: android.app.Notification) {
        with(NotificationManagerCompat.from(context)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) 
                    != PackageManager.PERMISSION_GRANTED) return
            }
            notify(id, notification)
        }
    }

    private fun getAvatarBitmap(name: String): Bitmap {
        val initial = if (name.isNotEmpty()) name.take(1).uppercase() else "?"
        return avatarCache.get(initial) ?: createAvatarBitmap(initial).also {
            avatarCache.put(initial, it)
        }
    }

    private fun createAvatarBitmap(initial: String): Bitmap {
        val bitmap = createBitmap(AVATAR_SIZE_PX, AVATAR_SIZE_PX)
        val canvas = Canvas(bitmap)
        val center = AVATAR_SIZE_PX / 2f

        // Circle Background
        val paintBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorPurple
            style = Paint.Style.FILL
        }
        canvas.drawCircle(center, center, center, paintBg)

        // Inner Ring
        val paintRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawCircle(center, center, center - 4f, paintRing)

        // Initials Text
        val paintText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val textBounds = android.graphics.Rect()
        paintText.getTextBounds(initial, 0, initial.length, textBounds)
        val textHeight = textBounds.height()
        canvas.drawText(initial, center, center + (textHeight / 2f), paintText)

        return bitmap
    }
}
