package com.example.breathing

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContextTest {
    
    private lateinit var context: Context
    
    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }
    
    @Test
    fun applicationContextAvailable() {
        assertNotNull(context)
    }
    
    @Test
    fun contextPackageName() {
        assertEquals("com.example.breathing", context.packageName)
    }
    
    @Test
    fun notificationServiceAvailable() {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE)
        assertNotNull(notificationManager)
    }
    
    @Test
    fun vibrationServiceAvailable() {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE)
        assertNotNull(vibrator)
    }
    
    @Test
    fun sensorServiceAvailable() {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE)
        assertNotNull(sensorManager)
    }
    
    @Test
    fun dataStoreAccessible() {
        // DataStore should be accessible
        try {
            val sharedPreferences = context.getSharedPreferences("test_prefs", Context.MODE_PRIVATE)
            assertNotNull(sharedPreferences)
            
            sharedPreferences.edit().putString("test_key", "test_value").apply()
            val value = sharedPreferences.getString("test_key", null)
            
            assertEquals("test_value", value)
        } catch (e: Exception) {
            fail("DataStore access should not throw: ${e.message}")
        }
    }
    
    @Test
    fun contextResourcesAvailable() {
        val resources = context.resources
        assertNotNull(resources)
    }
    
    @Test
    fun applicationInfoAvailable() {
        val applicationInfo = context.applicationInfo
        assertNotNull(applicationInfo)
        assertEquals("com.example.breathing", applicationInfo.packageName)
    }
}
