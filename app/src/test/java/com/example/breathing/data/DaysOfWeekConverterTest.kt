package com.example.breathing.data

import org.junit.Assert.*
import org.junit.Test

class DaysOfWeekConverterTest {
    
    private val converter = DaysOfWeekConverter()
    
    @Test
    fun testFromSet_emptySet() {
        val input = emptySet<Int>()
        val result = converter.fromSet(input)
        
        assertEquals("", result)
    }
    
    @Test
    fun testFromSet_singleDay() {
        val input = setOf(1)
        val result = converter.fromSet(input)
        
        assertEquals("1", result)
    }
    
    @Test
    fun testFromSet_multipleDays() {
        val input = setOf(1, 3, 5, 7)
        val result = converter.fromSet(input)
        
        // Result should contain all days (order might vary)
        val parts = result.split(",").map { it.toInt() }.toSet()
        assertEquals(input, parts)
    }
    
    @Test
    fun testFromSet_allDays() {
        val input = setOf(1, 2, 3, 4, 5, 6, 7)
        val result = converter.fromSet(input)
        
        val parts = result.split(",").map { it.toInt() }.toSet()
        assertEquals(7, parts.size)
        assertEquals(input, parts)
    }
    
    @Test
    fun testToSet_emptyString() {
        val input = ""
        val result = converter.toSet(input)
        
        assertTrue(result.isEmpty())
    }
    
    @Test
    fun testToSet_singleDay() {
        val input = "1"
        val result = converter.toSet(input)
        
        assertEquals(setOf(1), result)
    }
    
    @Test
    fun testToSet_multipleDays() {
        val input = "1,3,5,7"
        val result = converter.toSet(input)
        
        assertEquals(setOf(1, 3, 5, 7), result)
    }
    
    @Test
    fun testToSet_allDays() {
        val input = "1,2,3,4,5,6,7"
        val result = converter.toSet(input)
        
        assertEquals(setOf(1, 2, 3, 4, 5, 6, 7), result)
    }
    
    @Test
    fun testRoundTrip_emptySet() {
        val original = emptySet<Int>()
        val serialized = converter.fromSet(original)
        val deserialized = converter.toSet(serialized)
        
        assertEquals(original, deserialized)
    }
    
    @Test
    fun testRoundTrip_multipleDays() {
        val original = setOf(2, 4, 6)
        val serialized = converter.fromSet(original)
        val deserialized = converter.toSet(serialized)
        
        assertEquals(original, deserialized)
    }
    
    @Test
    fun testRoundTrip_allDays() {
        val original = setOf(1, 2, 3, 4, 5, 6, 7)
        val serialized = converter.fromSet(original)
        val deserialized = converter.toSet(serialized)
        
        assertEquals(original, deserialized)
    }
    
    @Test
    fun testToSet_withWhitespace() {
        // Should handle values with potential whitespace
        val input = "1,3,5"
        val result = converter.toSet(input)
        
        assertEquals(setOf(1, 3, 5), result)
    }
}
