package com.example.breathing

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.breathing.data.PresetEntity
import com.example.breathing.data.AppDatabase
import com.example.breathing.data.SessionEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppIntegrationTest {
    
    private lateinit var database: AppDatabase
    
    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
    }
    
    @After
    fun tearDown() {
        database.close()
    }
    
    @Test
    fun testFullPresetWorkflow() = runBlocking {
        val presetDao = database.presetDao()
        
        // Create a preset
        val preset = PresetEntity(
            name = "Test Workflow",
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            durationSeconds = 300
        )
        
        presetDao.insert(preset)
        
        // Retrieve and verify
        val retrieved = presetDao.getPresetById(1L)
        assertNotNull(retrieved)
        assertEquals("Test Workflow", retrieved?.name)
        
        // Update the preset
        val updated = retrieved!!.copy(name = "Updated Workflow")
        presetDao.update(updated)
        
        // Verify update
        val verifyUpdate = presetDao.getPresetById(1L)
        assertEquals("Updated Workflow", verifyUpdate?.name)
    }
    
    @Test
    fun testFullSessionWorkflow() = runBlocking {
        val sessionDao = database.sessionDao()
        
        // Create a session
        val session = SessionEntity(
            timestamp = System.currentTimeMillis(),
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false,
            grade = 80
        )
        
        sessionDao.insert(session)
        
        // Retrieve and verify
        val retrieved = sessionDao.getSessionById(1L)
        assertNotNull(retrieved)
        assertEquals(300, retrieved?.totalElapsed)
    }
    
    @Test
    fun testMultiplePresetsAndSessions() = runBlocking {
        val presetDao = database.presetDao()
        val sessionDao = database.sessionDao()
        
        // Create multiple presets
        val presets = listOf(
            PresetEntity(name = "Preset 1", inhale = 4f, holdIn = 4f, exhale = 4f, holdOut = 4f, durationSeconds = 300),
            PresetEntity(name = "Preset 2", inhale = 5f, holdIn = 5f, exhale = 5f, holdOut = 5f, durationSeconds = 400)
        )
        
        for (preset in presets) {
            presetDao.insert(preset)
        }
        
        // Create multiple sessions
        val sessions = listOf(
            SessionEntity(timestamp = System.currentTimeMillis(), inhale = 4f, holdIn = 4f, exhale = 4f, holdOut = 4f, totalElapsed = 300, isPanic = false, grade = 85),
            SessionEntity(timestamp = System.currentTimeMillis() + 1000, inhale = 5f, holdIn = 5f, exhale = 5f, holdOut = 5f, totalElapsed = 400, isPanic = false, grade = 90)
        )
        
        for (session in sessions) {
            sessionDao.insert(session)
        }
        
        // Verify both exist
        val allPresets = presetDao.getAllPresets()
        val allSessions = sessionDao.getAllSessions()
        
        var presetCount = 0
        allPresets.collect { presets ->
            presetCount = presets.size
        }
        
        var sessionCount = 0
        allSessions.collect { sessions ->
            sessionCount = sessions.size
        }
        
        assertEquals(2, presetCount)
        assertEquals(2, sessionCount)
    }
    
    @Test
    fun testSessionCalculatorWithDatabaseData() = runBlocking {
        val presetDao = database.presetDao()
        
        // Create a preset
        val preset = PresetEntity(
            name = "Calculator Test",
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            durationSeconds = 300
        )
        
        presetDao.insert(preset)
        
        // Retrieve preset
        val retrieved = presetDao.getPresetById(1L)!!
        
        // Use it with SessionCalculator
        val intervals = floatArrayOf(retrieved.inhale, retrieved.holdIn, retrieved.exhale, retrieved.holdOut)
        val options = SessionCalculator.calculateOptions(retrieved.durationSeconds, intervals)
        
        assertNotNull(options)
        assertTrue(options.isNotEmpty())
    }
    
    @Test
    fun testBreathingCycleCalculation() {
        val intervals = floatArrayOf(4f, 4f, 4f, 4f)
        val cycleTime = intervals.sum()
        
        assertEquals(16f, cycleTime, 0.001f)
        
        val options = SessionCalculator.calculateOptions(300, intervals)
        assertTrue(options.isNotEmpty())
    }
}
