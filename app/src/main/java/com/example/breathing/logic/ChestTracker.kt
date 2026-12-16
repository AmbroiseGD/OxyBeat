package com.example.breathing.logic

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs

class ChestTracker(
    context: Context,
    private val onPeakDetected: (Long) -> Unit,
    private val onContractionDetected: (() -> Unit)? = null,
    private val onHoldEnded: (() -> Unit)? = null,
    private val onRawSignalUpdate: ((Float) -> Unit)? = null
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var gravityEstimate = 0f
    private val alpha = 0.95f // IIR filter constant
    
    private var lastValue = 0f
    private var isRising = false
    private val peakThreshold = 0.05f 

    // Apnea Specifics
    private var isApneaMode = false
    private val gaspThreshold = 0.6f 
    private val contractionThreshold = 0.03f 

    // Diagnostic Specifics
    private var isDiagnosticMode = false
    private val xValues = mutableListOf<Float>()
    private val yValues = mutableListOf<Float>()
    private val zValues = mutableListOf<Float>()

    fun setApneaMode(enabled: Boolean) {
        isApneaMode = enabled
        isDiagnosticMode = false
    }

    fun setDiagnosticMode(enabled: Boolean) {
        isDiagnosticMode = enabled
        isApneaMode = false
        xValues.clear()
        yValues.clear()
        zValues.clear()
    }

    fun start() {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        
        val rawX = event.values[0]
        val rawY = event.values[1]
        val rawZ = event.values[2]
        
        if (isDiagnosticMode) {
            xValues.add(rawX)
            yValues.add(rawY)
            zValues.add(rawZ)
            if (xValues.size > 1000) { xValues.removeAt(0); yValues.removeAt(0); zValues.removeAt(0) }
        }

        gravityEstimate = (alpha * gravityEstimate) + ((1f - alpha) * rawZ)
        val cleanSignal = rawZ - gravityEstimate
        
        onRawSignalUpdate?.invoke(cleanSignal)
        
        if (isApneaMode) {
            handleApneaProcessing(cleanSignal)
        } else {
            handleNormalProcessing(cleanSignal)
        }
        
        lastValue = cleanSignal
    }

    private fun handleApneaProcessing(signal: Float) {
        if (abs(signal) > gaspThreshold) {
            onHoldEnded?.invoke()
            return
        }
        val delta = abs(signal - lastValue)
        if (delta > contractionThreshold && delta < gaspThreshold) {
            onContractionDetected?.invoke()
        }
    }

    private fun handleNormalProcessing(cleanSignal: Float) {
        if (cleanSignal > lastValue && !isRising) {
            isRising = true
        } else if (cleanSignal < lastValue && isRising) {
            if (abs(cleanSignal) > peakThreshold) {
                onPeakDetected(System.currentTimeMillis())
            }
            isRising = false
        }
    }

    /**
     * Detects if breathing is Chest-dominant (shallow) or Belly-dominant (deep).
     * Heuristic: Deep breathing has higher Z-axis variance and lower X/Y jitter.
     */
    fun detectBreathingType(): BreathingType {
        if (zValues.isEmpty()) return BreathingType.UNKNOWN
        
        val zVar = calculateVariance(zValues)
        val xyVar = calculateVariance(xValues) + calculateVariance(yValues)
        
        return when {
            zVar > 0.15f && xyVar < 0.05f -> BreathingType.DEEP_BELLY
            zVar < 0.08f -> BreathingType.SHALLOW_CHEST
            else -> BreathingType.MIXED
        }
    }

    private fun calculateVariance(values: List<Float>): Float {
        if (values.isEmpty()) return 0f
        val mean = values.average().toFloat()
        return values.map { (it - mean) * (it - mean) }.average().toFloat()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    enum class BreathingType(val label: String) {
        DEEP_BELLY("Diaphragmatic (Deep)"),
        SHALLOW_CHEST("Thoracic (Shallow)"),
        MIXED("Mixed Pattern"),
        UNKNOWN("Insufficient Data")
    }
}
