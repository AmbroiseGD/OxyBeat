package com.example.breathing.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.breathing.R
import java.util.Calendar

class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val daysString = inputData.getString("days") ?: ""
        val allowedDays = daysString.split(",").filter { it.isNotEmpty() }.map { it.toInt() }.toSet()
        
        val today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        
        if (allowedDays.isEmpty() || allowedDays.contains(today)) {
            showNotification()
        }
        
        return Result.success()
    }

    private fun showNotification() {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "reminders_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Daily Reminders", NotificationManager.IMPORTANCE_DEFAULT)
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle("Time to Breathe")
            .setContentText("Your scheduled breathing session is ready.")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setAutoCancel(true)
            .build()

        manager.notify(100, notification)
    }
}
