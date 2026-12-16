package com.example.breathing

import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DndManagerTest {
    
    private lateinit var context: Context
    
    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }
    
    @Test
    fun hasPolicyAccessReturnsBool() {
        val result = DndManager.hasPolicyAccess(context)
        assertNotNull(result)
        assertTrue(result is Boolean)
    }
    
    @Test
    fun setSessionFocusStateDoesNotThrow() {
        try {
            DndManager.setSessionFocusState(context, true)
            DndManager.setSessionFocusState(context, false)
        } catch (e: Exception) {
            fail("setSessionFocusState should not throw: ${e.message}")
        }
    }
    
    @Test
    fun notificationManagerAvailable() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        assertNotNull(manager)
    }
    
    @Test
    fun interruptionFilterConstantsValid() {
        // These are standard Android constants
        assertTrue(NotificationManager.INTERRUPTION_FILTER_NONE >= 0)
        assertTrue(NotificationManager.INTERRUPTION_FILTER_ALL >= 0)
        assertTrue(NotificationManager.INTERRUPTION_FILTER_PRIORITY >= 0)
    }
}
