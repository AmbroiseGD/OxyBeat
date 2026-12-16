package com.example.breathing.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PresetDatabaseTest {
    
    private lateinit var database: AppDatabase
    private lateinit var presetDao: PresetDao
    
    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        presetDao = database.presetDao()
    }
    
    @After
    fun tearDown() {
        database.close()
    }
    
    @Test
    fun insertAndRetrievePreset() = runBlocking {
        val preset = PresetEntity(
            name = "Deep Breathing",
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            durationSeconds = 300
        )
        
        presetDao.insert(preset)
        val retrieved = presetDao.getPresetById(1L)
        
        assertNotNull(retrieved)
        assertEquals("Deep Breathing", retrieved?.name)
        assertEquals(4f, retrieved?.inhale ?: 0f, 0.001f)
    }
    
    @Test
    fun updatePreset() = runBlocking {
        val preset = PresetEntity(
            id = 1L,
            name = "Original Name",
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            durationSeconds = 300
        )
        
        presetDao.insert(preset)
        
        val updated = preset.copy(name = "Updated Name")
        presetDao.update(updated)
        
        val retrieved = presetDao.getPresetById(1L)
        assertEquals("Updated Name", retrieved?.name)
    }
    
    @Test
    fun deletePreset() = runBlocking {
        val preset = PresetEntity(
            name = "To Delete",
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            durationSeconds = 300
        )
        
        presetDao.insert(preset)
        presetDao.delete(preset.copy(id = 1L))
        
        val retrieved = presetDao.getPresetById(1L)
        assertNull(retrieved)
    }
    
    @Test
    fun getAllPresetsOrderedByName() = runBlocking {
        val preset1 = PresetEntity(
            name = "Zebra Breathing",
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            durationSeconds = 300
        )
        val preset2 = PresetEntity(
            name = "Apple Breathing",
            inhale = 5f,
            holdIn = 5f,
            exhale = 5f,
            holdOut = 5f,
            durationSeconds = 400
        )
        
        presetDao.insert(preset1)
        presetDao.insert(preset2)
        
        val allPresets = presetDao.getAllPresets()
        allPresets.collect { presets ->
            assertEquals(2, presets.size)
            assertEquals("Apple Breathing", presets[0].name)
            assertEquals("Zebra Breathing", presets[1].name)
        }
    }
    
    @Test
    fun multiplePresetsIntegration() = runBlocking {
        val presets = listOf(
            PresetEntity(name = "Box Breathing", inhale = 4f, holdIn = 4f, exhale = 4f, holdOut = 4f, durationSeconds = 300),
            PresetEntity(name = "Deep Breathing", inhale = 5f, holdIn = 5f, exhale = 5f, holdOut = 5f, durationSeconds = 400),
            PresetEntity(name = "Quick Breath", inhale = 2f, holdIn = 1f, exhale = 2f, holdOut = 1f, durationSeconds = 120)
        )
        
        for (preset in presets) {
            presetDao.insert(preset)
        }
        
        val allPresets = presetDao.getAllPresets()
        allPresets.collect { retrieved ->
            assertEquals(3, retrieved.size)
        }
    }
}
