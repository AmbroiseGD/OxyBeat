package com.example.breathing.wear

object WearUtils {
    /**
     * Compute the pulse animation duration in milliseconds for a given heart rate in BPM.
     * Returns 60000 / bpm when bpm > 0, otherwise returns a default of 1000ms.
     */
    fun computePulseDuration(bpm: Int): Int {
        return if (bpm > 0) (60000 / bpm) else 1000
    }
}
