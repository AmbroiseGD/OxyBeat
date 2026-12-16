package com.example.breathing.logic

enum class ApneaType(val label: String) {
    CO2_TOLERANCE("CO2 Tolerance"),
    O2_EFFICIENCY("O2 Efficiency"),
    MAX_HOLD("Max Hold Test")
}

data class ApneaRound(
    val holdSeconds: Int,
    val restSeconds: Int
)

object ApneaTableGenerator {
    fun generateTable(
        type: ApneaType,
        rounds: Int,
        baseHold: Int,
        baseRest: Int,
        step: Int
    ): List<ApneaRound> {
        return List(rounds) { i ->
            when (type) {
                ApneaType.CO2_TOLERANCE -> {
                    // Fixed hold, decreasing rest
                    ApneaRound(
                        holdSeconds = baseHold,
                        restSeconds = (baseRest - (i * step)).coerceAtLeast(15)
                    )
                }
                ApneaType.O2_EFFICIENCY -> {
                    // Increasing hold, fixed rest
                    ApneaRound(
                        holdSeconds = baseHold + (i * step),
                        restSeconds = baseRest
                    )
                }
                ApneaType.MAX_HOLD -> {
                    ApneaRound(holdSeconds = baseHold, restSeconds = 0)
                }
            }
        }
    }
}
