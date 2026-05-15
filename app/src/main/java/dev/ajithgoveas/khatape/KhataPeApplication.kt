package dev.ajithgoveas.khatape

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dev.ajithgoveas.khatape.data.worker.DueSummaryWorker
import dev.ajithgoveas.khatape.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin
import java.util.concurrent.TimeUnit

class KhataPeApplication : Application(), Configuration.Provider {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@KhataPeApplication)
            workManagerFactory()
            modules(appModule)
        }

        createNotificationChannel()
        createSummaryChannel()
        scheduleDailySummaryWorker()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = "due_date_channel"
            val name = "Due Date Reminders"
            val descriptionText = "Notifications for upcoming due dates"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
                enableLights(true)
                enableVibration(true)
            }
            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createSummaryChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelId = DueSummaryWorker.SUMMARY_CHANNEL
            val name = "Due Summary"
            val descriptionText = "Daily summary of upcoming dues"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
                enableLights(true)
                enableVibration(false)
            }
            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun scheduleDailySummaryWorker() {
        val work = PeriodicWorkRequestBuilder<DueSummaryWorker>(1, TimeUnit.DAYS)
            .build()
        val uniqueName = "due_summary_daily"
        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork(uniqueName, ExistingPeriodicWorkPolicy.REPLACE, work)
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .build()
}
