package com.example.breathing.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.breathing.R
import com.example.breathing.data.ReminderEntity
import com.example.breathing.sensors.PanicDetectionWorker
import java.util.Calendar
import java.util.concurrent.TimeUnit

object NotificationHelper {
    fun scheduleReminder(context: Context, reminder: ReminderEntity) {
        val workManager = WorkManager.getInstance(context)
        
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, reminder.hour)
            set(Calendar.MINUTE, reminder.minute)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        
        val delay = calendar.timeInMillis - System.currentTimeMillis()
        
        val data = androidx.work.Data.Builder()
            .putString("days", reminder.daysOfWeek.joinToString(","))
            .build()
            
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()
            
        workManager.enqueueUniquePeriodicWork(
            "reminder_${reminder.id}",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelReminder(context: Context, reminderId: Long) {
        WorkManager.getInstance(context).cancelUniqueWork("reminder_$reminderId")
    }

    fun schedulePanicDetection(context: Context) {
        val workManager = WorkManager.getInstance(context)
        val request = PeriodicWorkRequestBuilder<PanicDetectionWorker>(15, TimeUnit.MINUTES)
            .build()
        workManager.enqueueUniquePeriodicWork(
            "panic_detection",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelPanicDetection(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork("panic_detection")
    }

    fun showPanicAlert(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "panic_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Stress Alerts", NotificationManager.IMPORTANCE_HIGH)
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(Intent.ACTION_VIEW, "oxybeat://panic".toUri()).apply {
            setPackage(context.packageName)
        }
        val pendingIntent = PendingIntent.getActivity(context, 100, intent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle("Relaxation Suggestion")
            .setContentText("It seems you are stressed. Would you like to start a breathing session?")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(101, notification)
    }

    fun showProactiveAlert(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "panic_channel"

        val intent = Intent(Intent.ACTION_VIEW, "oxybeat://breathe?pattern=4,7,8,0&name=Recovery%20Reset".toUri()).apply {
            setPackage(context.packageName)
        }
        val pendingIntent = PendingIntent.getActivity(context, 200, intent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Mentor: Stress Rising")
            .setContentText("Your resilience index is dropping. 2 minutes of Recovery breathing could help.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(200, notification)
    }

    fun scheduleStressAI(context: Context) {
        val workManager = WorkManager.getInstance(context)
        val request = PeriodicWorkRequestBuilder<com.example.breathing.logic.StressPredictionWorker>(1, TimeUnit.HOURS)
            .build()
        workManager.enqueueUniquePeriodicWork(
            "stress_ai",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun cancelStressAI(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork("stress_ai")
    }

    fun scheduleWeeklyInsight(context: Context) {
        val workManager = WorkManager.getInstance(context)
        val request = PeriodicWorkRequestBuilder<WeeklySummaryWorker>(24, TimeUnit.HOURS)
            .build()
        workManager.enqueueUniquePeriodicWork(
            "weekly_insight",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun showWeeklyInsight(context: Context, improvement: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "insight_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Weekly Insights", NotificationManager.IMPORTANCE_DEFAULT)
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(Intent.ACTION_VIEW, "oxybeat://weekly_report".toUri()).apply {
            setPackage(context.packageName)
        }
        val pendingIntent = PendingIntent.getActivity(context, 400, intent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Weekly Health Insight")
            .setContentText(improvement)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(400, notification)
    }

    fun showQuestCompletion(context: Context, questTitle: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "quest_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Quest Achievements", NotificationManager.IMPORTANCE_DEFAULT)
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(Intent.ACTION_VIEW, "oxybeat://quests".toUri()).apply {
            setPackage(context.packageName)
        }
        val pendingIntent = PendingIntent.getActivity(context, 300, intent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Quest Completed! 🎉")
            .setContentText("Congratulations! You've finished: $questTitle")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(300, notification)
    }
}
