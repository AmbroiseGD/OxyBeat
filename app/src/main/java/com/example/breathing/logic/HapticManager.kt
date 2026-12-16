package com.example.breathing.logic

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import com.example.breathing.BreathPhase

class HapticManager(context: Context) {
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    fun playPhaseCue(phase: BreathPhase, style: Int = 0, intensity: Float = 1.0f) {
        if (!vibrator.hasVibrator()) return
        
        val amp = (intensity * 255).toInt().coerceIn(0, 255)
        
        val effect = when (style) {
            1 -> { // Crescendo: Stronger as phase progresses (Targeting Inhale)
                VibrationEffect.createWaveform(
                    longArrayOf(0, 100, 100, 100, 100, 100, 100),
                    intArrayOf(0, (amp*0.1).toInt(), (amp*0.2).toInt(), (amp*0.4).toInt(), (amp*0.6).toInt(), (amp*0.8).toInt(), amp),
                    -1
                )
            }
            2 -> { // Wave: Fading in and out (Targeting Exhale)
                VibrationEffect.createWaveform(
                    longArrayOf(0, 150, 150, 150, 150, 150, 150),
                    intArrayOf(0, (amp*0.2).toInt(), (amp*0.6).toInt(), amp, (amp*0.6).toInt(), (amp*0.2).toInt(), 0),
                    -1
                )
            }
            3 -> { // Discrete Ticks: Sharp double-pulse (Targeting Hold)
                VibrationEffect.createWaveform(
                    longArrayOf(0, 40, 60, 40),
                    intArrayOf(0, amp, 0, amp),
                    -1
                )
            }
            else -> { // Default: Double buzz for Inhale, long buzz for Exhale, short for Hold
                when (phase) {
                    BreathPhase.INHALE -> VibrationEffect.createWaveform(longArrayOf(0, 80, 80, 80), intArrayOf(0, amp, 0, amp), -1)
                    BreathPhase.EXHALE -> VibrationEffect.createOneShot(300, amp)
                    else -> VibrationEffect.createOneShot(50, amp)
                }
            }
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val attrs = VibrationAttributes.Builder()
                .setUsage(VibrationAttributes.USAGE_ALARM)
                .build()
            vibrator.vibrate(effect, attrs)
        } else {
            vibrator.vibrate(effect)
        }
    }
}
