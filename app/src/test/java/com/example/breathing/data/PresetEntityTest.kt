package com.example.breathing.data

import org.junit.Assert.*
import org.junit.Test

class PresetEntityTest {
    
    @Test
    fun testPresetEntity_creation() {
        val preset = PresetEntity(
            id = 1L,
            name = "Deep Breathing",
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            durationSeconds = 300
        )
        
        assertEquals(1L, preset.id)
        assertEquals("Deep Breathing", preset.name)
        assertEquals(4f, preset.inhale, 0.001f)
        assertEquals(4f, preset.holdIn, 0.001f)
        assertEquals(4f, preset.exhale, 0.001f)
        assertEquals(4f, preset.holdOut, 0.001f)
        assertEquals(300, preset.durationSeconds)
    }
    
    @Test
    fun testPresetEntity_defaultId() {
        val preset = PresetEntity(
            name = "Box Breathing",
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            durationSeconds = 600
        )
        
        assertEquals(0L, preset.id)
        assertEquals("Box Breathing", preset.name)
    }
    
    @Test
    fun testPresetEntity_variableIntervals() {
        val preset = PresetEntity(
            id = 5L,
            name = "Slow Breathing",
            inhale = 6f,
            holdIn = 3f,
            exhale = 6f,
            holdOut = 3f,
            durationSeconds = 900
        )
        
        assertEquals(6f, preset.inhale, 0.001f)
        assertEquals(3f, preset.holdIn, 0.001f)
        assertEquals(6f, preset.exhale, 0.001f)
        assertEquals(3f, preset.holdOut, 0.001f)
    }
    
    @Test
    fun testPresetEntity_shortDuration() {
        val preset = PresetEntity(
            id = 2L,
            name = "Quick Breath",
            inhale = 2f,
            holdIn = 1f,
            exhale = 2f,
            holdOut = 1f,
            durationSeconds = 60
        )
        
        assertEquals(60, preset.durationSeconds)
    }
    
    @Test
    fun testPresetEntity_longDuration() {
        val preset = PresetEntity(
            id = 3L,
            name = "Extended Session",
            inhale = 5f,
            holdIn = 5f,
            exhale = 5f,
            holdOut = 5f,
            durationSeconds = 3600
        )
        
        assertEquals(3600, preset.durationSeconds)
    }
    
    @Test
    fun testPresetEntity_floatPrecision() {
        val preset = PresetEntity(
            id = 4L,
            name = "Precise Breathing",
            inhale = 4.5f,
            holdIn = 2.5f,
            exhale = 5.5f,
            holdOut = 1.5f,
            durationSeconds = 500
        )
        
        assertEquals(4.5f, preset.inhale, 0.001f)
        assertEquals(2.5f, preset.holdIn, 0.001f)
        assertEquals(5.5f, preset.exhale, 0.001f)
        assertEquals(1.5f, preset.holdOut, 0.001f)
    }
    
    @Test
    fun testPresetEntity_equality() {
        val preset1 = PresetEntity(
            id = 1L,
            name = "Deep Breathing",
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            durationSeconds = 300
        )
        
        val preset2 = PresetEntity(
            id = 1L,
            name = "Deep Breathing",
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            durationSeconds = 300
        )
        
        assertEquals(preset1, preset2)
    }
    
    @Test
    fun testPresetEntity_differentNames() {
        val preset1 = PresetEntity(
            id = 1L,
            name = "Preset A",
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            durationSeconds = 300
        )
        
        val preset2 = PresetEntity(
            id = 1L,
            name = "Preset B",
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            durationSeconds = 300
        )
        
        assertNotEquals(preset1, preset2)
    }
    
    @Test
    fun testPresetEntity_calculateCycleTime() {
        val preset = PresetEntity(
            id = 1L,
            name = "Test Preset",
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            durationSeconds = 300
        )
        
        val cycleTime = preset.inhale + preset.holdIn + preset.exhale + preset.holdOut
        assertEquals(16f, cycleTime, 0.001f)
    }
    
    @Test
    fun testPresetEntity_validIntervals() {
        // Test various valid breathing intervals
        val intervals = listOf(
            Triple(3f, 0f, 3f),
            Triple(2f, 2f, 2f),
            Triple(5f, 5f, 5f),
            Triple(1f, 1f, 1f)
        )
        
        for ((inhale, hold, exhale) in intervals) {
            val preset = PresetEntity(
                name = "Test",
                inhale = inhale,
                holdIn = hold,
                exhale = exhale,
                holdOut = 0f,
                durationSeconds = 300
            )
            
            assertTrue(preset.inhale >= 0)
            assertTrue(preset.exhale >= 0)
        }
    }
}
