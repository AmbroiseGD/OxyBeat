package com.example.breathing.logic

import kotlin.math.abs

object BreathingGrader {
    
    data class ScoreResult(
        val finalScore: Int,
        val sources: Set<DataSource>
    )

    enum class DataSource {
        PACING, HEART_RATE, HRV
    }

    data class DiagnosticReport(
        val baselineOxyScore: Int,
        val breathingType: ChestTracker.BreathingType,
        val respiratoryAge: Int,
        val coherenceScore: Int,
        val recoveryIndex: Int,
        val trainingFocus: String
    )

    /**
     * Grades a breathing session based on timing adherence.
     */
    fun gradeSession(targetIntervals: FloatArray, detectedPeaks: List<Long>): Int {
        if (detectedPeaks.size < 2) return 0
        
        val cycleTime = targetIntervals.sum() * 1000f
        if (cycleTime <= 0) return 100

        var totalError = 0f
        var count = 0
        
        for (i in 1 until detectedPeaks.size) {
            val observedCycle = (detectedPeaks[i] - detectedPeaks[i-1]).toFloat()
            val error = abs(observedCycle - cycleTime) / cycleTime
            totalError += error
            count++
        }
        
        val averageError = totalError / count
        val score = ((1.0f - averageError) * 100f).toInt()
        
        return score.coerceIn(0, 100)
    }

    /**
     * Calculates an Adaptive OxyScore based on available data sources.
     * If no data is available, returns a null score.
     */
    fun calculateAdaptiveOxyScore(adherence: Int?, hrDrop: Int?, hrvRmssd: Float?): ScoreResult {
        val sources = mutableSetOf<DataSource>()
        
        if (adherence != null) sources.add(DataSource.PACING)
        if (hrDrop != null) sources.add(DataSource.HEART_RATE)
        if (hrvRmssd != null) sources.add(DataSource.HRV)

        // Case 0: No Data At All
        if (sources.isEmpty()) {
            return ScoreResult(0, emptySet()) 
        }

        // Case 1: Pacing Only
        if (hrDrop == null && hrvRmssd == null) {
            return ScoreResult(adherence ?: 0, sources)
        }

        // Case 2: Pacing + HR (No HRV)
        if (hrvRmssd == null) {
            val a = adherence ?: 0
            val dropFactor = (hrDrop!! / 15f).coerceIn(0f, 1f)
            val score = if (adherence != null) (a * 0.6f) + (dropFactor * 40f) else (dropFactor * 100f)
            return ScoreResult(score.toInt().coerceIn(0, 100), sources)
        }

        // Case 3: Pacing + HRV (No HR Drop)
        if (hrDrop == null) {
            val a = adherence ?: 0
            val hrvFactor = (hrvRmssd / 80f).coerceIn(0f, 1f)
            val score = if (adherence != null) (a * 0.6f) + (hrvFactor * 40f) else (hrvFactor * 100f)
            return ScoreResult(score.toInt().coerceIn(0, 100), sources)
        }

        // Case 4: Full Biometric Fusion
        val a = adherence ?: 0
        val dropFactor = (hrDrop / 15f).coerceIn(0f, 1f)
        val hrvFactor = (hrvRmssd / 80f).coerceIn(0f, 1f)
        
        val score = if (adherence != null) {
            (a * 0.4f) + (dropFactor * 30f) + (hrvFactor * 30f)
        } else {
            (dropFactor * 50f) + (hrvFactor * 50f)
        }
        
        return ScoreResult(score.toInt().coerceIn(0, 100), sources)
    }

    /**
     * Calculates the Vagal Tone based on ln(RMSSD).
     */
    fun calculateVagalTone(hrvRmssd: Float?): Float? {
        if (hrvRmssd == null || hrvRmssd <= 0) return null
        return kotlin.math.ln(hrvRmssd.toDouble()).toFloat()
    }

    /**
     * Calculates a session-specific Recovery Index (1-100).
     */
    fun calculateRecoveryIndex(hrvRmssd: Float?, hrDrop: Int?): Int {
        if (hrvRmssd == null && hrDrop == null) return 50
        
        var score = 0f
        var weights = 0f
        
        if (hrvRmssd != null) {
            val vagal = calculateVagalTone(hrvRmssd) ?: 0f
            val factor = (vagal / 4.5f).coerceIn(0f, 1f)
            score += factor * 60f
            weights += 60f
        }
        
        if (hrDrop != null) {
            val factor = (hrDrop / 20f).coerceIn(0f, 1f)
            score += factor * 40f
            weights += 40f
        }
        
        return if (weights > 0) ((score / weights) * 100f).toInt() else 50
    }

    /**
     * Heuristic for Respiratory Age based on HRV responsiveness.
     * Compares user's ln(RMSSD) to standard age-indexed ranges.
     */
    fun calculateRespiratoryAge(hrvRmssd: Float, userActualAge: Int): Int {
        val vagal = calculateVagalTone(hrvRmssd) ?: return userActualAge
        
        // Simplified heuristic table
        // 4.5+ -> 20s
        // 4.0 -> 30s
        // 3.5 -> 40s
        // 3.0 -> 50s
        // <2.5 -> 60s
        val ageMapping = when {
            vagal > 4.5f -> 20
            vagal > 4.0f -> 30
            vagal > 3.5f -> 40
            vagal > 3.0f -> 50
            else -> 65
        }
        
        // Return average of actual age and biometric age for stability
        return ((userActualAge + ageMapping) / 2)
    }
}
