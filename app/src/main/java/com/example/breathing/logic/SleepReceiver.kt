package com.example.breathing.logic

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.SleepClassifyEvent
import com.google.android.gms.location.SleepSegmentEvent

class SleepReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (SleepSegmentEvent.hasEvents(intent)) {
            val events = SleepSegmentEvent.extractEvents(intent)
            Log.d("SleepReceiver", "Sleep segment detected: ${events.size} events")
            // If any sleep segment is confirmed, notify the service
            context.sendBroadcast(Intent("com.example.breathing.SLEEP_DETECTED"))
        } else if (SleepClassifyEvent.hasEvents(intent)) {
            val events = SleepClassifyEvent.extractEvents(intent)
            // If confidence is high (> 80), signal sleep
            if (events.any { it.confidence > 80 }) {
                Log.d("SleepReceiver", "Sleep classify high confidence detected")
                context.sendBroadcast(Intent("com.example.breathing.SLEEP_DETECTED"))
            }
        }
    }
}
