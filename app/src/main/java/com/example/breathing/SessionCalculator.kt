package com.example.breathing

import kotlin.math.roundToInt

data class SessionOption(
    val totalSeconds: Int,
    val description: String,
    val type: SessionType
)

enum class SessionType {
    EXACT, CLOSEST_SHORT, CLOSEST_LONG
}

object SessionCalculator {
    fun calculateOptions(targetSeconds: Int, intervals: FloatArray): List<SessionOption> {
        val cycleTime = intervals.sum()
        if (cycleTime <= 0) return emptyList()

        val fullCycles = (targetSeconds / cycleTime).toInt()
        
        val options = mutableListOf<SessionOption>()
        
        // Exact Option
        options.add(
            SessionOption(
                totalSeconds = targetSeconds,
                description = "Exact: ${formatTime(targetSeconds)}",
                type = SessionType.EXACT
            )
        )
        
        // Closest Short (Full cycles completed before target)
        if (fullCycles > 0) {
            val shortTime = (fullCycles * cycleTime).roundToInt()
            options.add(
                SessionOption(
                    totalSeconds = shortTime,
                    description = "Full Cycles (Short): ${formatTime(shortTime)}",
                    type = SessionType.CLOSEST_SHORT
                )
            )
        }
        
        // Closest Long (Full cycles completed after target)
        val longTime = ((fullCycles + 1) * cycleTime).roundToInt()
        options.add(
            SessionOption(
                totalSeconds = longTime,
                description = "Full Cycles (Long): ${formatTime(longTime)}",
                type = SessionType.CLOSEST_LONG
            )
        )
        
        return options.distinctBy { it.totalSeconds }.sortedBy { it.totalSeconds }
    }

    private fun formatTime(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return "%d:%02d".format(m, s)
    }
}
