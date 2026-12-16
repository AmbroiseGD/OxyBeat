package com.example.breathing.wear

import android.util.Log
import androidx.health.services.client.PassiveListenerService
import androidx.health.services.client.data.UserActivityInfo
import androidx.health.services.client.data.UserActivityState
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class PassiveSleepService : PassiveListenerService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onUserActivityInfoReceived(info: UserActivityInfo) {
        Log.d("PassiveSleepService", "Activity info received: ${info.userActivityState}")
        
        if (info.userActivityState.name == "USER_ACTIVITY_STATE_ASLEEP" || info.userActivityState.toString().contains("ASLEEP")) {
            notifyPhoneSleepDetected()
        }
    }

    private fun notifyPhoneSleepDetected() {
        serviceScope.launch {
            try {
                val messageClient = Wearable.getMessageClient(this@PassiveSleepService)
                val nodeClient = Wearable.getNodeClient(this@PassiveSleepService)
                val nodes = nodeClient.connectedNodes.await()
                for (node in nodes) {
                    messageClient.sendMessage(node.id, "/sleep_detected", ByteArray(0))
                }
            } catch (e: Exception) {
                Log.e("PassiveSleepService", "Failed to send sleep message: ${e.message}")
            }
        }
    }
}
