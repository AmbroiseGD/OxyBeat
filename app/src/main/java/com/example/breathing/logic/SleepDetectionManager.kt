package com.example.breathing.logic

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.ActivityRecognition
import com.google.android.gms.location.SleepSegmentRequest

class SleepDetectionManager(private val context: Context) {
    private val activityClient = ActivityRecognition.getClient(context)

    fun subscribeToSleepUpdates() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
            Log.e("SleepDetection", "Permission ACTIVITY_RECOGNITION not granted")
            return
        }

        val intent = Intent(context, SleepReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )

        try {
            activityClient.requestSleepSegmentUpdates(
                pendingIntent,
                SleepSegmentRequest.getDefaultSleepSegmentRequest()
            ).addOnSuccessListener {
                Log.d("SleepDetection", "Successfully subscribed to sleep updates")
            }.addOnFailureListener { e: Exception ->
                Log.e("SleepDetection", "Failed to subscribe to sleep updates: ${e.message}")
            }
        } catch (e: SecurityException) {
            Log.e("SleepDetection", "SecurityException subscribing to sleep: ${e.message}")
        }
    }

    fun unsubscribeFromSleepUpdates() {
        val intent = Intent(context, SleepReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        activityClient.removeSleepSegmentUpdates(pendingIntent)
    }
}
