package com.example.breathing.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.breathing.logic.WeeklySummaryManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.*

@HiltWorker
class WeeklySummaryWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters,
    private val manager: WeeklySummaryManager
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val cal = Calendar.getInstance()
        // Run check: Only proceed if it's Monday
        if (cal.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            return Result.success()
        }

        try {
            manager.generateWeeklyReportIfNecessary()
            NotificationHelper.showWeeklyInsight(context, "Your biometric summary is ready!")
        } catch (e: Exception) {
            return Result.retry()
        }

        return Result.success()
    }
}
