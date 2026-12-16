package com.example.breathing.logic

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy

class CameraPPGAnalyzer(
    private val onRawValueUpdate: (Double) -> Unit = {},
    private val onBpmUpdate: (Int) -> Unit
) : ImageAnalysis.Analyzer {

    private val processor = PpgSignalProcessor()
    private var lastEstimateAt = 0L

    override fun analyze(image: ImageProxy) {
        try {
            // Plane 0 is luminance (Y); with a fingertip on the lens it tracks blood volume.
            val buffer = image.planes[0].buffer
            val data = ByteArray(buffer.remaining())
            buffer.get(data)
            if (data.isEmpty()) return

            var sum = 0L
            for (byte in data) sum += byte.toInt() and 0xFF
            val avg = sum.toDouble() / data.size

            onRawValueUpdate(avg)

            val now = System.currentTimeMillis()
            processor.add(now, avg)
            if (now - lastEstimateAt >= ESTIMATE_INTERVAL_MS) {
                lastEstimateAt = now
                processor.estimate()?.let { onBpmUpdate(it.bpm) }
            }
        } finally {
            image.close()
        }
    }

    private companion object {
        const val ESTIMATE_INTERVAL_MS = 500L
    }
}
