package com.example.breathing.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.breathing.data.PreferenceManager
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PreferenceDataStoreTest {
    
    private lateinit var context: android.content.Context
    
    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }
    
    @Test
    fun sharedPreferencesAvailable() {
        val prefs = context.getSharedPreferences("test_preferences", android.content.Context.MODE_PRIVATE)
        assertNotNull(prefs)
    }
    
    @Test
    fun canWriteAndReadSharedPreferences() {
        val prefs = context.getSharedPreferences("test_prefs", android.content.Context.MODE_PRIVATE)
        
        prefs.edit().putString("test_key", "test_value").apply()
        val value = prefs.getString("test_key", "default")
        
        assertEquals("test_value", value)
    }
    
    @Test
    fun canStoreIntegersInPreferences() {
        val prefs = context.getSharedPreferences("test_prefs", android.content.Context.MODE_PRIVATE)
        
        prefs.edit().putInt("session_duration", 300).apply()
        val value = prefs.getInt("session_duration", 0)
        
        assertEquals(300, value)
    }
    
    @Test
    fun canStoreBooleanInPreferences() {
        val prefs = context.getSharedPreferences("test_prefs", android.content.Context.MODE_PRIVATE)
        
        prefs.edit().putBoolean("dnd_enabled", true).apply()
        val value = prefs.getBoolean("dnd_enabled", false)
        
        assertTrue(value)
    }
    
    @Test
    fun preferencesClearable() {
        val prefs = context.getSharedPreferences("test_prefs", android.content.Context.MODE_PRIVATE)
        
        prefs.edit().putString("key1", "value1").putString("key2", "value2").apply()
        prefs.edit().clear().apply()
        
        val value1 = prefs.getString("key1", "default")
        val value2 = prefs.getString("key2", "default")
        
        assertEquals("default", value1)
        assertEquals("default", value2)
    }
}
