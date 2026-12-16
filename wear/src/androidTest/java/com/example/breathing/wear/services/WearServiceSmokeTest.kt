package com.example.breathing.wear.services

import android.content.Intent
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.breathing.wear.WearHeartRateService
import com.example.breathing.wear.PassiveSleepService
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WearServiceSmokeTest {

    @Test
    fun startAndStopWearHeartRateService_shouldNotCrash() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(context, WearHeartRateService::class.java)
        try {
            context.startService(intent)
            // allow service to initialize
            Thread.sleep(800)
            context.stopService(intent)
        } catch (e: Exception) {
            fail("WearHeartRateService start/stop threw: ${e.message}")
        }
    }

    @Test
    fun startAndStopPassiveSleepService_shouldNotCrash() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(context, PassiveSleepService::class.java)
        try {
            context.startService(intent)
            Thread.sleep(500)
            context.stopService(intent)
        } catch (e: Exception) {
            fail("PassiveSleepService start/stop threw: ${e.message}")
        }
    }
}
