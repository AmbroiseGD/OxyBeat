package com.example.breathing

enum class BreathPhase(val index: Int, val label: String) {
    INHALE(0, "Inhale"),
    HOLD_IN(1, "Hold"),
    EXHALE(2, "Exhale"),
    HOLD_OUT(3, "Hold")
}
