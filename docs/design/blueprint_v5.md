# Box Breathing App Specification
**Version 5.0 — Native Wrist Haptics**

## 1. Tactile Guidance Architecture
Enables hands-free, eyes-closed breathing sessions by delegating phase triggers to hardware vibrating actuators on smartwatches.

## 2. Apple watchOS Implementation (Swift)
```swift
import WatchKit

class WatchHapticEngine {
    static func playPhaseCue(for phase: DynamicPhase) {
        let device = WKInterfaceDevice.current()
        switch phase {
        case .INHALE:   device.play(.directionUp)
        case .EXHALE:   device.play(.directionDown)
        case .HOLD_IN, .HOLD_OUT: device.play(.click)
        }
    }
}
````

## 3. Android Wear OS Implementation (Kotlin)

```kotlin
import android.content.Context
import android.os.Vibrator
import android.os.VibrationEffect

class WearOsHapticEngine(context: Context) {
private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    fun playPhaseCue(phase: DynamicPhase) {
        val effect = when (phase) {
            DynamicPhase.INHALE -> VibrationEffect.createWaveform(longArrayOf(0, 150, 50, 150), intArrayOf(0, 255, 0, 255), -1)
            DynamicPhase.EXHALE -> VibrationEffect.createOneShot(300, 128)
            else -> VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE)
        }
        vibrator.vibrate(effect)
    }
}
````

