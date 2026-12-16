package com.example.breathing.logic

import com.example.breathing.data.SessionEntity
import java.util.Calendar

object MentorIntelligence {

    sealed class Recommendation(
        val title: String,
        val subtitle: String,
        val pattern: String?,
        val name: String,
        val reasoning: String
    ) {
        object Recovery : Recommendation(
            "Mentor's Choice: Recovery", 
            "Focus on unwinding.", 
            "4,7,8,0", 
            "Recovery Focus",
            "Your biometric trend shows increased nervous system strain."
        )
        object Growth : Recommendation(
            "Mentor's Choice: Growth", 
            "Perfect for CO2 training.", 
            null, 
            "Apnea Growth",
            "You're in peak flow today. High readiness for capacity training."
        )
        object Balance : Recommendation(
            "Mentor's Choice: Balance", 
            "Maintain your autonomic flow.", 
            "5.5,0,5.5,0", 
            "Autonomic Balance",
            "Biometrics are steady. Maintain consistency to build long-term resilience."
        )
        object Calibration : Recommendation(
            "Mentor's Choice: Calibration",
            "Establish your baseline.",
            "5.5,0,5.5,0",
            "Baseline Session",
            "We need more biometric data. Try a session with your Watch or BLE strap for personalized choice."
        )
    }

    /**
     * Calculates the daily OxyScore based on sessions from the last 24 hours.
     */
    fun calculateDailyOxyScore(sessions: List<SessionEntity>): Int {
        val last24h = System.currentTimeMillis() - (24 * 3600 * 1000L)
        val todaySessions = sessions.filter { it.timestamp >= last24h }
        
        if (todaySessions.isEmpty()) return 0
        
        // Weighted average by duration
        val totalDuration = todaySessions.sumOf { it.totalElapsed }.toFloat()
        if (totalDuration == 0f) return 0
        
        var weightedScore = 0f
        todaySessions.forEach {
            val s = it.oxyScore ?: it.grade ?: 50
            weightedScore += s * (it.totalElapsed / totalDuration)
        }
        
        return weightedScore.toInt().coerceIn(0, 100)
    }

    fun getDailyRecommendation(sessions: List<SessionEntity>): Recommendation {
        if (sessions.isEmpty()) return Recommendation.Calibration

        // 1. Calculate 7-day baseline
        val last7Days = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -7) }.timeInMillis
        val recentSessions = sessions.filter { it.timestamp >= last7Days }
        
        val biometricSessions = recentSessions.filter { it.vagalTone != null }
        
        if (biometricSessions.size < 2) {
            return Recommendation.Calibration
        }
        
        val baselineVagal = biometricSessions.map { it.vagalTone!! }.average()
        
        // 2. Get latest session data
        val latestVagal = sessions.firstOrNull { it.vagalTone != null }?.vagalTone ?: return Recommendation.Calibration

        // 3. Compare with baseline
        return when {
            latestVagal < (baselineVagal * 0.9) -> Recommendation.Recovery
            latestVagal > (baselineVagal * 1.1) -> Recommendation.Growth
            else -> Recommendation.Balance
        }
    }

    enum class ResilienceRank(val label: String, val minScore: Int) {
        NOVICE("Resilience Novice", 0),
        STEADY("Autonomic Anchor", 40),
        FLOW("Flow State Seeker", 65),
        MASTER("Zen Master", 85),
        ELITE("Autonomic Elite", 95)
    }

    fun getResilienceRank(sessions: List<SessionEntity>): ResilienceRank {
        val avgScore = sessions.mapNotNull { it.oxyScore }.average().takeIf { !it.isNaN() }?.toInt() ?: 0
        return ResilienceRank.entries.findLast { avgScore >= it.minScore } ?: ResilienceRank.NOVICE
    }
}
