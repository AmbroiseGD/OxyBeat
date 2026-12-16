package com.example.breathing.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Random
import kotlin.math.PI
import kotlin.math.sin

class PpgSignalProcessorTest {

    private fun feed(
        processor: PpgSignalProcessor,
        seconds: Int,
        fps: Int = 30,
        signal: (Double) -> Double
    ) {
        for (i in 0 until seconds * fps) {
            val tSec = i.toDouble() / fps
            processor.add((tSec * 1000).toLong(), signal(tSec))
        }
    }

    @Test
    fun cleanPulseWithDriftIsMeasuredAccurately() {
        val processor = PpgSignalProcessor()
        val noise = Random(1)
        feed(processor, seconds = 15) { t ->
            120.0 + 3.0 * t + 1.5 * sin(2 * PI * 1.2 * t) + noise.nextGaussian() * 0.1
        }
        val estimate = processor.estimate()
        assertNotNull(estimate)
        assertEquals(72.0, estimate!!.bpm.toDouble(), 3.0)
    }

    @Test
    fun noiseOnlyIsRejected() {
        val processor = PpgSignalProcessor()
        val noise = Random(7)
        feed(processor, seconds = 15) { 120.0 + noise.nextGaussian() * 0.02 }
        assertNull(processor.estimate())
    }

    @Test
    fun tooShortRecordingIsRejected() {
        val processor = PpgSignalProcessor()
        feed(processor, seconds = 4) { t -> 120.0 + 1.5 * sin(2 * PI * 1.2 * t) }
        assertNull(processor.estimate())
    }
}
