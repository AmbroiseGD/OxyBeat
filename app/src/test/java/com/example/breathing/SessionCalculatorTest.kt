package com.example.breathing

import org.junit.Assert.*
import org.junit.Test

class SessionCalculatorTest {

    @Test
    fun testCalculateOptions_withValidIntervals() {
        val intervals = floatArrayOf(4f, 4f, 4f) // 12 second cycle
        val targetSeconds = 60
        
        val options = SessionCalculator.calculateOptions(targetSeconds, intervals)
        
        assertNotNull(options)
        assertFalse(options.isEmpty())
    }

    @Test
    fun testCalculateOptions_exactOption() {
        val intervals = floatArrayOf(4f, 4f, 4f) // 12 second cycle
        val targetSeconds = 60
        
        val options = SessionCalculator.calculateOptions(targetSeconds, intervals)
        val exactOption = options.find { it.type == SessionType.EXACT }
        
        assertNotNull(exactOption)
        assertEquals(targetSeconds, exactOption?.totalSeconds)
        assertEquals("Exact: 1:00", exactOption?.description)
    }

    @Test
    fun testCalculateOptions_closestShortOption() {
        val intervals = floatArrayOf(4f, 4f, 4f) // 12 second cycle
        val targetSeconds = 65 // Use 65 instead so short (60) != exact (65)
        
        val options = SessionCalculator.calculateOptions(targetSeconds, intervals)
        val shortOption = options.find { it.type == SessionType.CLOSEST_SHORT }
        
        assertNotNull(shortOption)
        assertEquals(SessionType.CLOSEST_SHORT, shortOption?.type)
        // 65 / 12 = 5 full cycles, so shortTime should be 5 * 12 = 60
        assertEquals(60, shortOption?.totalSeconds)
    }

    @Test
    fun testCalculateOptions_closestLongOption() {
        val intervals = floatArrayOf(4f, 4f, 4f) // 12 second cycle
        val targetSeconds = 60
        
        val options = SessionCalculator.calculateOptions(targetSeconds, intervals)
        val longOption = options.find { it.type == SessionType.CLOSEST_LONG }
        
        assertNotNull(longOption)
        assertEquals(SessionType.CLOSEST_LONG, longOption?.type)
        // 6 full cycles = 6 * 12 = 72 seconds
        assertEquals(72, longOption?.totalSeconds)
    }

    @Test
    fun testCalculateOptions_withZeroCycleTime() {
        val intervals = floatArrayOf(0f, 0f, 0f)
        val targetSeconds = 60
        
        val options = SessionCalculator.calculateOptions(targetSeconds, intervals)
        
        assertTrue(options.isEmpty())
    }

    @Test
    fun testCalculateOptions_withNegativeCycleTime() {
        val intervals = floatArrayOf(-4f, -4f, -4f)
        val targetSeconds = 60
        
        val options = SessionCalculator.calculateOptions(targetSeconds, intervals)
        
        assertTrue(options.isEmpty())
    }

    @Test
    fun testCalculateOptions_withSmallTarget() {
        val intervals = floatArrayOf(4f, 4f, 4f) // 12 second cycle
        val targetSeconds = 5 // Less than one cycle
        
        val options = SessionCalculator.calculateOptions(targetSeconds, intervals)
        
        assertNotNull(options)
        // Should have exact and long option
        assertTrue(options.size >= 2)
    }

    @Test
    fun testCalculateOptions_sortedByDuration() {
        val intervals = floatArrayOf(4f, 4f, 4f) // 12 second cycle
        val targetSeconds = 60
        
        val options = SessionCalculator.calculateOptions(targetSeconds, intervals)
        
        // Options should be sorted by totalSeconds
        for (i in 0 until options.size - 1) {
            assertTrue(options[i].totalSeconds <= options[i + 1].totalSeconds)
        }
    }

    @Test
    fun testCalculateOptions_noDuplicates() {
        val intervals = floatArrayOf(4f, 4f, 4f) // 12 second cycle
        val targetSeconds = 60
        
        val options = SessionCalculator.calculateOptions(targetSeconds, intervals)
        
        // All options should have distinct totalSeconds
        val uniqueSizes = options.map { it.totalSeconds }.toSet()
        assertEquals(options.size, uniqueSizes.size)
    }

    @Test
    fun testCalculateOptions_largeTarget() {
        val intervals = floatArrayOf(4f, 4f, 4f) // 12 second cycle
        val targetSeconds = 3600 // 1 hour
        
        val options = SessionCalculator.calculateOptions(targetSeconds, intervals)
        
        assertNotNull(options)
        assertTrue(options.isNotEmpty())
    }

    @Test
    fun testCalculateOptions_singleInterval() {
        val intervals = floatArrayOf(5f)
        val targetSeconds = 60
        
        val options = SessionCalculator.calculateOptions(targetSeconds, intervals)
        
        assertNotNull(options)
        assertTrue(options.isNotEmpty())
    }

    @Test
    fun testCalculateOptions_manyIntervals() {
        val intervals = floatArrayOf(1f, 2f, 3f, 4f, 5f)
        val targetSeconds = 100
        
        val options = SessionCalculator.calculateOptions(targetSeconds, intervals)
        
        assertNotNull(options)
        assertTrue(options.isNotEmpty())
    }
}
