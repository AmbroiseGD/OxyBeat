package com.example.breathing.logic

import org.junit.Assert.*
import org.junit.Test

class BreathingGraderTest {

    @Test
    fun testGradeSession_perfectBreathing() {
        val targetIntervals = floatArrayOf(4f, 4f, 4f) // 12 second cycle = 12000 ms
        val cycleTime = 12000L
        
        // Create perfectly timed peaks
        val detectedPeaks = listOf(0L, cycleTime, 2 * cycleTime, 3 * cycleTime)
        
        val score = BreathingGrader.gradeSession(targetIntervals, detectedPeaks)
        
        // Perfect breathing should give a high score
        assertTrue(score > 80)
        assertTrue(score <= 100)
    }

    @Test
    fun testGradeSession_poorBreathing() {
        val targetIntervals = floatArrayOf(4f, 4f, 4f) // 12 second cycle = 12000 ms
        
        // Create poorly timed peaks (way off)
        val detectedPeaks = listOf(0L, 5000L, 25000L, 40000L)
        
        val score = BreathingGrader.gradeSession(targetIntervals, detectedPeaks)
        
        // Poor breathing should give a low score
        assertTrue(score < 60)
        assertTrue(score >= 0)
    }

    @Test
    fun testGradeSession_insufficientPeaks() {
        val targetIntervals = floatArrayOf(4f, 4f, 4f)
        val detectedPeaks = listOf(0L)
        
        val score = BreathingGrader.gradeSession(targetIntervals, detectedPeaks)
        
        // With less than 2 peaks, score should be 0
        assertEquals(0, score)
    }

    @Test
    fun testGradeSession_noPeaks() {
        val targetIntervals = floatArrayOf(4f, 4f, 4f)
        val detectedPeaks = emptyList<Long>()
        
        val score = BreathingGrader.gradeSession(targetIntervals, detectedPeaks)
        
        // With no peaks, score should be 0
        assertEquals(0, score)
    }

    @Test
    fun testGradeSession_zeroIntervals() {
        val targetIntervals = floatArrayOf(0f, 0f, 0f)
        val detectedPeaks = listOf(0L, 1000L, 2000L)
        
        val score = BreathingGrader.gradeSession(targetIntervals, detectedPeaks)
        
        // Zero cycle time should return 100
        assertEquals(100, score)
    }

    @Test
    fun testGradeSession_scoreInRange() {
        val targetIntervals = floatArrayOf(4f, 4f, 4f) // 12000 ms cycle
        
        // Create moderately accurate peaks
        val detectedPeaks = listOf(0L, 11000L, 23000L, 35000L)
        
        val score = BreathingGrader.gradeSession(targetIntervals, detectedPeaks)
        
        // Score should always be between 0 and 100
        assertTrue(score >= 0)
        assertTrue(score <= 100)
    }

    @Test
    fun testGradeSession_twoPeaksOnly() {
        val targetIntervals = floatArrayOf(4f, 4f, 4f) // 12000 ms cycle
        val cycleTime = 12000L
        
        val detectedPeaks = listOf(0L, cycleTime)
        
        val score = BreathingGrader.gradeSession(targetIntervals, detectedPeaks)
        
        // Should still grade with 2 peaks
        assertTrue(score >= 0)
        assertTrue(score <= 100)
    }

    @Test
    fun testGradeSession_variableIntervals() {
        val targetIntervals = floatArrayOf(4f, 8f, 4f) // 16 second cycle = 16000 ms
        val cycleTime = 16000L
        
        val detectedPeaks = listOf(0L, cycleTime, 2 * cycleTime, 3 * cycleTime)
        
        val score = BreathingGrader.gradeSession(targetIntervals, detectedPeaks)
        
        assertTrue(score >= 0)
        assertTrue(score <= 100)
    }

    @Test
    fun testGradeSession_multipleIntervals() {
        val targetIntervals = floatArrayOf(1f, 2f, 3f, 1f, 2f, 3f) // 12 second cycle
        val cycleTime = 12000L
        
        val detectedPeaks = listOf(0L, cycleTime, 2 * cycleTime, 3 * cycleTime)
        
        val score = BreathingGrader.gradeSession(targetIntervals, detectedPeaks)
        
        assertTrue(score >= 0)
        assertTrue(score <= 100)
    }

    @Test
    fun testGradeSession_almostPerfect() {
        val targetIntervals = floatArrayOf(4f, 4f, 4f) // 12000 ms cycle
        val cycleTime = 12000L
        
        // Very slight deviations
        val detectedPeaks = listOf(0L, cycleTime + 50, 2 * cycleTime - 30, 3 * cycleTime + 20)
        
        val score = BreathingGrader.gradeSession(targetIntervals, detectedPeaks)
        
        // Should be high score but maybe not perfect
        assertTrue(score > 90)
        assertTrue(score <= 100)
    }

    @Test
    fun testCalculateOxyScore_noDataAtAll() {
        val result = BreathingGrader.calculateAdaptiveOxyScore(null, null, null)
        assertEquals(0, result.finalScore)
        assertTrue(result.sources.isEmpty())
    }

    @Test
    fun testCalculateOxyScore_hrOnly() {
        // HR Drop 15 (100 pts)
        val result = BreathingGrader.calculateAdaptiveOxyScore(null, 15, null)
        assertEquals(100, result.finalScore)
        assertEquals(setOf(BreathingGrader.DataSource.HEART_RATE), result.sources)
    }

    @Test
    fun testCalculateOxyScore_adherenceOnly() {
        val result = BreathingGrader.calculateAdaptiveOxyScore(80, null, null)
        assertEquals(80, result.finalScore)
        assertTrue(result.sources.contains(BreathingGrader.DataSource.PACING))
        assertEquals(1, result.sources.size)
    }

    @Test
    fun testCalculateOxyScore_pacingAndHr() {
        // Adherence 100 (60% weight -> 60 pts)
        // HR Drop 15 (100% of 40% weight -> 40 pts)
        val result = BreathingGrader.calculateAdaptiveOxyScore(100, 15, null)
        assertEquals(100, result.finalScore)
        assertTrue(result.sources.contains(BreathingGrader.DataSource.PACING))
        assertTrue(result.sources.contains(BreathingGrader.DataSource.HEART_RATE))
    }

    @Test
    fun testCalculateOxyScore_fullData() {
        // Adherence 100 (40 pts)
        // HR Drop 15 (30 pts)
        // HRV 80 (30 pts)
        val result = BreathingGrader.calculateAdaptiveOxyScore(100, 15, 80f)
        assertEquals(100, result.finalScore)
    }

    @Test
    fun testCalculateVagalTone() {
        assertEquals(null, BreathingGrader.calculateVagalTone(null))
        assertEquals(null, BreathingGrader.calculateVagalTone(0f))
        
        val tone = BreathingGrader.calculateVagalTone(80f)
        assertNotNull(tone)
        assertEquals(4.38f, tone!!, 0.01f)
    }

    @Test
    fun testCalculateRecoveryIndex() {
        val score = BreathingGrader.calculateRecoveryIndex(100f, 20)
        assertEquals(100, score)
    }
}
