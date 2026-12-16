package com.example.breathing

import android.app.NotificationManager
import android.content.Context

object DndManager {
    fun setSessionFocusState(context: Context, activate: Boolean) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.isNotificationPolicyAccessGranted) {
            val targetFilter = if (activate) {
                // Blueprint v7.2: Use ALARMS filter instead of NONE to allow app cues to bypass
                NotificationManager.INTERRUPTION_FILTER_ALARMS
            } else {
                NotificationManager.INTERRUPTION_FILTER_ALL
            }
            manager.setInterruptionFilter(targetFilter)
        }
    }

    fun hasPolicyAccess(context: Context): Boolean {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return manager.isNotificationPolicyAccessGranted
    }
}
