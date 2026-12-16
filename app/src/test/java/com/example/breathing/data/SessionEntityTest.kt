package com.example.breathing.data

import org.junit.Assert.*
import org.junit.Test

class SessionEntityTest {
    
    @Test
    fun testSessionEntity_creation() {
        val session = SessionEntity(
            id = 1L,
            timestamp = 1609459200000L,
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false,
            grade = 85,
            hrDropDelta = 15,
            pacingMatch = 90
        )
        
        assertEquals(1L, session.id)
        assertEquals(1609459200000L, session.timestamp)
        assertEquals(4f, session.inhale, 0.001f)
        assertEquals(4f, session.holdIn, 0.001f)
        assertEquals(4f, session.exhale, 0.001f)
        assertEquals(4f, session.holdOut, 0.001f)
        assertEquals(300, session.totalElapsed)
        assertFalse(session.isPanic)
        assertEquals(85, session.grade)
        assertEquals(15, session.hrDropDelta)
        assertEquals(90, session.pacingMatch)
    }
    
    @Test
    fun testSessionEntity_defaultId() {
        val session = SessionEntity(
            timestamp = System.currentTimeMillis(),
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false
        )
        
        assertEquals(0L, session.id)
    }
    
    @Test
    fun testSessionEntity_defaultNullables() {
        val session = SessionEntity(
            id = 5L,
            timestamp = System.currentTimeMillis(),
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false
        )
        
        assertNull(session.grade)
        assertNull(session.hrDropDelta)
        assertNull(session.pacingMatch)
    }
    
    @Test
    fun testSessionEntity_panicSession() {
        val session = SessionEntity(
            id = 2L,
            timestamp = System.currentTimeMillis(),
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 120,
            isPanic = true,
            grade = 20
        )
        
        assertTrue(session.isPanic)
        assertEquals(20, session.grade)
    }
    
    @Test
    fun testSessionEntity_variableIntervals() {
        val session = SessionEntity(
            id = 3L,
            timestamp = System.currentTimeMillis(),
            inhale = 6f,
            holdIn = 3f,
            exhale = 6f,
            holdOut = 3f,
            totalElapsed = 600,
            isPanic = false,
            grade = 75
        )
        
        assertEquals(6f, session.inhale, 0.001f)
        assertEquals(3f, session.holdIn, 0.001f)
        assertEquals(6f, session.exhale, 0.001f)
        assertEquals(3f, session.holdOut, 0.001f)
    }
    
    @Test
    fun testSessionEntity_calculateCycleTime() {
        val session = SessionEntity(
            id = 1L,
            timestamp = System.currentTimeMillis(),
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false
        )
        
        val cycleTime = session.inhale + session.holdIn + session.exhale + session.holdOut
        assertEquals(16f, cycleTime, 0.001f)
    }
    
    @Test
    fun testSessionEntity_gradeValid() {
        for (grade in 0..100 step 10) {
            val session = SessionEntity(
                timestamp = System.currentTimeMillis(),
                inhale = 4f,
                holdIn = 4f,
                exhale = 4f,
                holdOut = 4f,
                totalElapsed = 300,
                isPanic = false,
                grade = grade
            )
            
            assertEquals(grade, session.grade)
        }
    }
    
    @Test
    fun testSessionEntity_totalElapsedVariations() {
        val durations = listOf(60, 300, 600, 1800, 3600)
        
        for (duration in durations) {
            val session = SessionEntity(
                timestamp = System.currentTimeMillis(),
                inhale = 4f,
                holdIn = 4f,
                exhale = 4f,
                holdOut = 4f,
                totalElapsed = duration,
                isPanic = false
            )
            
            assertEquals(duration, session.totalElapsed)
        }
    }
    
    @Test
    fun testSessionEntity_equality() {
        val session1 = SessionEntity(
            id = 1L,
            timestamp = 1609459200000L,
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false,
            grade = 85
        )
        
        val session2 = SessionEntity(
            id = 1L,
            timestamp = 1609459200000L,
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false,
            grade = 85
        )
        
        assertEquals(session1, session2)
    }
    
    @Test
    fun testSessionEntity_differentTimestamps() {
        val session1 = SessionEntity(
            id = 1L,
            timestamp = 1609459200000L,
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false
        )
        
        val session2 = SessionEntity(
            id = 1L,
            timestamp = 1609459300000L,
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false
        )
        
        assertNotEquals(session1, session2)
    }
    
    @Test
    fun testSessionEntity_nullGradeAndMetrics() {
        val session = SessionEntity(
            id = 1L,
            timestamp = System.currentTimeMillis(),
            inhale = 4f,
            holdIn = 4f,
            exhale = 4f,
            holdOut = 4f,
            totalElapsed = 300,
            isPanic = false,
            grade = null,
            hrDropDelta = null,
            pacingMatch = null
        )
        
        assertNull(session.grade)
        assertNull(session.hrDropDelta)
        assertNull(session.pacingMatch)
    }
}
