# Box Breathing App Specification
**Version 2.0 — Kinematic Sensing & AI Grading Integration**

## 1. Digital Signal Processing (Kinematic Chest Tracking)
Extracts $0.1\text{ Hz} - 0.4\text{ Hz}$ respiratory oscillations from the Z-axis accelerometer by filtering static gravity:

$$
\text{gravity\_z} = (\alpha \times \text{gravity\_z}) + ((1.0 - \alpha) \times \text{raw\_z})
$$

$$
\text{clean\_respiratory\_signal} = \text{raw\_z} - \text{gravity\_z}
$$

````kotlin
class ChestRespiratoryTracker(private val onCyclePeak: (Float) -> Unit) : SensorEventListener {
    private var gravityEstimate = 0f
    private val alpha = 0.95f

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val rawZ = event.values[2]
        gravityEstimate = (alpha * gravityEstimate) + ((1f - alpha) * rawZ)
        val chestDisplacement = rawZ - gravityEstimate
        onCyclePeak(chestDisplacement)
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
````
## 2. AI Grading Framework & Graduation Rules

* **Adherence Formula:** 
  * $$\text{Score} = \left(1.0 - \frac{\vert{}\text{TargetTime} - \text{ObservedTime}\vert{}}{\text{TargetTime}}\right) \times 100
* **Auto-Graduation:**
  * Maintaining a score  >90% over 3 consecutive days triggers a UI recommendation to increase timing intervals by +1 second.

