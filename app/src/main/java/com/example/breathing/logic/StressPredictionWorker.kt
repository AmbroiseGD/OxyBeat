package com.example.breathing.logic

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.breathing.data.HealthConnectManager
import com.example.breathing.data.PreferenceManager
import com.example.breathing.notifications.NotificationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import androidx.hilt.work.HiltWorker
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.temporal.ChronoUnit

class StressPredictionWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val healthConnectManager = HealthConnectManager(applicationContext)
        val preferenceManager = PreferenceManager(applicationContext)
        
        if (!healthConnectManager.hasAllPermissions()) return Result.success()
        
        // 1. Get 7-day baseline Vagal Tone (from sessions)
        // In a real app we'd query the database for the average. 
        // For now we'll check recent RMSSD from Health Connect.
        val now = Instant.now()
        val oneHourAgo = now.minus(1, ChronoUnit.HOURS)
        val oneWeekAgo = now.minus(7, ChronoUnit.DAYS)
        
        try {
            val baselineHrv = healthConnectManager.readHrvAverage(oneWeekAgo, oneHourAgo) ?: 50.0
            val recentHrv = healthConnectManager.readHrvAverage(oneHourAgo, now)
            
            if (recentHrv != null) {
                Log.d("StressAI", "Checking stress: Baseline=$baselineHrv, Recent=$recentHrv")
                
                // If HRV dropped more than 30% compared to baseline
                if (recentHrv < (baselineHrv * 0.7)) {
                    Log.w("StressAI", "Stress rising detected! (HRV drop > 30%)")
                    NotificationHelper.showProactiveAlert(applicationContext)
                }
            }
        } catch (e: Exception) {
            Log.e("StressAI", "Prediction error: ${e.message}")
        }
        
        return Result.success()
    }
}
