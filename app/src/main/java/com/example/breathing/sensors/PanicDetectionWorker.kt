package com.example.breathing.sensors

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

class PanicDetectionWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val healthConnectManager = HealthConnectManager(applicationContext)
        val preferenceManager = PreferenceManager(applicationContext)
        
        if (healthConnectManager.hasAllPermissions()) {
            val now = Instant.now()
            val fiveMinutesAgo = now.minus(5, ChronoUnit.MINUTES)
            
            val heartRates = healthConnectManager.readHeartRate(fiveMinutesAgo, now)
            val steps = healthConnectManager.readSteps(fiveMinutesAgo, now)
            val watchIsStill = preferenceManager.isWatchStill.first()
            
            // Check for low motion (less than 10 steps in 5 minutes OR watch says still)
            val isMotionless = steps < 10 && watchIsStill
            
            if (heartRates.isNotEmpty() && isMotionless) {
                val latestHr = heartRates.last().samples.last().beatsPerMinute
                
                // Blueprint v6.0 Heuristic: 
                // Fetch Resting HR from Preference or fallback to Health Connect
                val restingBaselinePref = preferenceManager.restingHr.first().toDouble()
                val restingBaseline = if (restingBaselinePref > 40.0) restingBaselinePref 
                                     else (healthConnectManager.fetchRestingHeartRate() ?: 70.0)
                
                // Get Learned HR and weight it based on press count
                val learnedHr = preferenceManager.learnedPanicHr.first()
                val pressCount = preferenceManager.panicPressCount.first()
                
                // Calculate adaptive threshold
                // Learned weight is 10% per press, max 50%
                val weight = (pressCount * 0.1f).coerceAtMost(0.5f)
                val healthThreshold = (restingBaseline * 1.45)
                
                val finalThreshold = if (learnedHr > 40f) {
                    ((1.0f - weight) * healthThreshold) + (weight * learnedHr)
                } else {
                    healthThreshold
                }
                
                // Blueprint v6.0: Only trigger if likely motionless
                // (In a real app, we'd check Activity Recognition API or significant motion)
                Log.d("PanicDetectionWorker", "Evaluating Stress: HR=$latestHr, Baseline=$restingBaseline, Learned=$learnedHr, Weight=$weight, Threshold=$finalThreshold")
                
                if (latestHr > finalThreshold) {
                    Log.d("PanicDetectionWorker", "STRESS ANOMALY DETECTED! Triggering Suggestion.")
                    NotificationHelper.showPanicAlert(applicationContext)
                }
            }
        }
        
        return Result.success()
    }
}
