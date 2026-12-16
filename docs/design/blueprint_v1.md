# Box Breathing App Specification
**Version 1.0 — Architecture Foundation**

## 1. System Hardware Matrix
* **Android Target:** Android Studio, Kotlin, Jetpack Compose.
* **iOS Target:** Xcode, Swift, SwiftUI.
* **Storage:** Local encrypted `SharedPreferences` / `UserDefaults` key-value store.

## 2. Dynamic Timing Loop
```kotlin
enum class BreathPhase(val index: Int, val label: String) {
    INHALE(0, "Inhale"), HOLD_IN(1, "Hold"), EXHALE(2, "Exhale"), HOLD_OUT(3, "Hold")
}

@Composable
fun PolymorphicBreathingCore(intervals: IntArray, onPhaseChange: (BreathPhase) -> Unit) {
    var phase by remember { mutableStateOf(BreathPhase.INHALE) }
    var ticksLeft by remember { mutableStateOf(intervals[0]) }

    LaunchedEffect(phase, ticksLeft) {
        delay(1000L)
        if (ticksLeft > 1) {
            ticksLeft -= 1
        } else {
            phase = when (phase) {
                BreathPhase.INHALE -> BreathPhase.HOLD_IN
                BreathPhase.HOLD_IN -> BreathPhase.EXHALE
                BreathPhase.EXHALE -> BreathPhase.HOLD_OUT
                BreathPhase.HOLD_OUT -> BreathPhase.INHALE
            }
            ticksLeft = intervals[phase.index]
            onPhaseChange(phase)
        }
    }
}
````

## 3. Basic Free vs Premium Gate
* **Free Tier:** Fixed 4-4-4-4 box breathing pattern, local tracking logs.
* **Premium Tier:** Custom asymmetric intervals (e.g., 4-7-8) unlocked via subscription.


