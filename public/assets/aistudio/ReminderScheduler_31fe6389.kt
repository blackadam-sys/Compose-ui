package com.fabulouslife.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.fabulouslife.app.MainActivity
import com.fabulouslife.app.R
import android.app.PendingIntent
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    const val CHANNEL_ID = "fabulous_daily"
    private const val WORK_NAME = "fabulous_daily_reminder"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Daily rhythm", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Gentle reminders for the routines you choose"
            }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    fun schedule(context: Context, time: String, quietStart: String = "22:00", quietEnd: String = "06:00") {
        val parsed = runCatching { LocalTime.parse(time) }.getOrDefault(LocalTime.of(7, 0))
        val now = LocalDateTime.now()
        var target = now.toLocalDate().atTime(parsed)
        if (!target.isAfter(now)) target = target.plusDays(1)
        val delay = Duration.between(now, target).toMillis().coerceAtLeast(1_000)
        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
            .setInputData(androidx.work.workDataOf("quietStart" to quietStart, "quietEnd" to quietEnd))
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.REPLACE, request)
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}

class DailyReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        return try {
            val quietStart = runCatching { LocalTime.parse(inputData.getString("quietStart") ?: "22:00") }.getOrDefault(LocalTime.of(22, 0))
            val quietEnd = runCatching { LocalTime.parse(inputData.getString("quietEnd") ?: "06:00") }.getOrDefault(LocalTime.of(6, 0))
            val now = LocalTime.now()
            val quiet = if (quietStart <= quietEnd) now >= quietStart && now < quietEnd else now >= quietStart || now < quietEnd
            if (quiet) return Result.success()
            val openApp = PendingIntent.getActivity(
                applicationContext, 0, android.content.Intent(applicationContext, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(applicationContext, ReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_sunrise)
                .setContentTitle("A little moment for yourself")
                .setContentText("Your next small step is waiting. Begin gently.")
                .setContentIntent(openApp)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            NotificationManagerCompat.from(applicationContext).notify(204, notification)
            Result.success()
        } catch (_: SecurityException) {
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
