package com.example.breathing.logic

import kotlin.math.sqrt

/**
 * Estimates heart rate from a stream of (timestamp, mean luminance) samples captured
 * with a fingertip over the camera lens.
 *
 * Pipeline: sliding window -> detrend (centered moving average) -> smoothing ->
 * peak detection with a refractory period -> median inter-beat interval with a
 * regularity check. Returns null when the signal is too weak or irregular to trust.
 */
class PpgSignalProcessor(
    private val windowMs: Long = 12_000L,
    private val minSpanMs: Long = 8_000L,
    private val minAmplitude: Double = 0.1,
    private val minRegularity: Double = 0.6
) {
    data class Estimate(val bpm: Int, val regularity: Double)

    private val times = ArrayList<Long>()
    private val values = ArrayList<Double>()

    @Synchronized
    fun add(timestampMs: Long, value: Double) {
        times.add(timestampMs)
        values.add(value)
        val cutoff = timestampMs - windowMs
        var drop = 0
        while (drop < times.size && times[drop] < cutoff) drop++
        if (drop > 0) {
            times.subList(0, drop).clear()
            values.subList(0, drop).clear()
        }
    }

    @Synchronized
    fun reset() {
        times.clear()
        values.clear()
    }

    @Synchronized
    fun estimate(): Estimate? {
        val n = times.size
        if (n < MIN_SAMPLES || times.last() - times.first() < minSpanMs) return null

        val t = times.toLongArray()
        val detrended = movingAverageDiff(t, values.toDoubleArray(), TREND_HALF_WINDOW_MS)
        val smooth = movingAverage(t, detrended, SMOOTH_HALF_WINDOW_MS)

        val std = standardDeviation(smooth)
        if (std < minAmplitude) return null

        val peaks = findPeaks(t, smooth, threshold = 0.3 * std)
        if (peaks.size < 5) return null

        val intervals = (1 until peaks.size).map { (t[peaks[it]] - t[peaks[it - 1]]).toDouble() }
        val median = intervals.sorted().let { it[it.size / 2] }
        val regular = intervals.filter { it in median * 0.8..median * 1.2 }
        val regularity = regular.size.toDouble() / intervals.size
        if (regularity < minRegularity) return null

        val bpm = (60_000.0 / regular.average()).toInt()
        return if (bpm in MIN_BPM..MAX_BPM) Estimate(bpm, regularity) else null
    }

    private fun findPeaks(t: LongArray, x: DoubleArray, threshold: Double): List<Int> {
        val peaks = ArrayList<Int>()
        for (i in 1 until x.size - 1) {
            if (x[i] <= threshold || x[i] < x[i - 1] || x[i] <= x[i + 1]) continue
            val last = peaks.lastOrNull()
            if (last == null || t[i] - t[last] >= REFRACTORY_MS) {
                peaks.add(i)
            } else if (x[i] > x[last]) {
                peaks[peaks.size - 1] = i
            }
        }
        return peaks
    }

    private fun movingAverage(t: LongArray, x: DoubleArray, halfWindowMs: Long): DoubleArray {
        val out = DoubleArray(x.size)
        var lo = 0
        var hi = 0
        var sum = 0.0
        for (i in x.indices) {
            while (hi < x.size && t[hi] <= t[i] + halfWindowMs) sum += x[hi++]
            while (t[lo] < t[i] - halfWindowMs) sum -= x[lo++]
            out[i] = sum / (hi - lo)
        }
        return out
    }

    private fun movingAverageDiff(t: LongArray, x: DoubleArray, halfWindowMs: Long): DoubleArray {
        val trend = movingAverage(t, x, halfWindowMs)
        return DoubleArray(x.size) { x[it] - trend[it] }
    }

    private fun standardDeviation(x: DoubleArray): Double {
        val mean = x.average()
        return sqrt(x.sumOf { (it - mean) * (it - mean) } / x.size)
    }

    private companion object {
        const val MIN_SAMPLES = 60
        const val TREND_HALF_WINDOW_MS = 700L
        const val SMOOTH_HALF_WINDOW_MS = 60L
        const val REFRACTORY_MS = 300L
        const val MIN_BPM = 40
        const val MAX_BPM = 200
    }
}
