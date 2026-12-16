package com.example.breathing.logic

import com.example.breathing.data.SessionEntity
import org.junit.Assert.*
import org.junit.Test

class MentorIntelligenceTest {

    @Test
    fun testGetDailyRecommendation_emptySessions() {
        val recommendation = MentorIntelligence.getDailyRecommendation(emptyList())
        assertEquals(MentorIntelligence.Recommendation.Calibration, recommendation)
    }

    @Test
    fun testGetDailyRecommendation_noVagalTone() {
        val sessions = listOf(
            SessionEntity(
                timestamp = System.currentTimeMillis(),
                inhale = 4f, holdIn = 0f, exhale = 4f, holdOut = 0f,
                totalElapsed = 60, isPanic = false
            )
        )
        val recommendation = MentorIntelligence.getDailyRecommendation(sessions)
        assertEquals(MentorIntelligence.Recommendation.Calibration, recommendation)
    }

    @Test
    fun testGetDailyRecommendation_recovery() {
        val now = System.currentTimeMillis()
        val sessions = mutableListOf<SessionEntity>()
        
        // Baseline: last 7 days average around 4.0
        for (i in 1..7) {
            sessions.add(SessionEntity(
                timestamp = now - (i * 24 * 3600 * 1000L),
                inhale = 4f, holdIn = 0f, exhale = 4f, holdOut = 0f,
                totalElapsed = 60, isPanic = false,
                vagalTone = 4.0f
            ))
        }
        
        // Latest: 3.5 (Lower than 4.0 * 0.9 = 3.6)
        sessions.add(0, SessionEntity(
            timestamp = now,
            inhale = 4f, holdIn = 0f, exhale = 4f, holdOut = 0f,
            totalElapsed = 60, isPanic = false,
            vagalTone = 3.5f
        ))
        
        val recommendation = MentorIntelligence.getDailyRecommendation(sessions)
        assertEquals(MentorIntelligence.Recommendation.Recovery, recommendation)
    }

    @Test
    fun testGetDailyRecommendation_growth() {
        val now = System.currentTimeMillis()
        val sessions = mutableListOf<SessionEntity>()
        
        // Baseline: last 7 days average around 4.0
        for (i in 1..7) {
            sessions.add(SessionEntity(
                timestamp = now - (i * 24 * 3600 * 1000L),
                inhale = 4f, holdIn = 0f, exhale = 4f, holdOut = 0f,
                totalElapsed = 60, isPanic = false,
                vagalTone = 4.0f
            ))
        }
        
        // Latest: 4.5 (Higher than 4.0 * 1.1 = 4.4)
        sessions.add(0, SessionEntity(
            timestamp = now,
            inhale = 4f, holdIn = 0f, exhale = 4f, holdOut = 0f,
            totalElapsed = 60, isPanic = false,
            vagalTone = 4.5f
        ))
        
        val recommendation = MentorIntelligence.getDailyRecommendation(sessions)
        assertEquals(MentorIntelligence.Recommendation.Growth, recommendation)
    }

    @Test
    fun testCalculateDailyOxyScore() {
        val now = System.currentTimeMillis()
        val sessions = listOf(
            SessionEntity(
                timestamp = now - 1000,
                inhale = 4f, holdIn = 0f, exhale = 4f, holdOut = 0f,
                totalElapsed = 600, isPanic = false,
                oxyScore = 100
            ),
            SessionEntity(
                timestamp = now - 2000,
                inhale = 4f, holdIn = 0f, exhale = 4f, holdOut = 0f,
                totalElapsed = 600, isPanic = false,
                oxyScore = 80
            )
        )
        val dailyScore = MentorIntelligence.calculateDailyOxyScore(sessions)
        assertEquals(90, dailyScore)
    }
}
