# Box Breathing App: Ultimate Master Specification
**Version 6.0 Golden Master Edition — For Cross-Platform System Engineers**

This document consolidates the production requirements for an advanced mobile and wearable breathwork utility engine. It handles custom polygonal pacing timers, localized signal filtration layers, bi-directional wearable sync architectures, context-aware notification heuristics, operating-system focus overrides, and behavioral monetization strategies.

---

## 1. System Toolchain & Multi-Tier Deployment Architecture

| Engineering Layer | Android / Wear OS Stack | Apple iOS / watchOS Stack |
| :--- | :--- | :--- |
| **Development Host** | Android Studio Bundle | Xcode Target Engine |
| **Core Frameworks** | Kotlin, Jetpack Compose, Compose for Wear OS | Swift, SwiftUI layout engines, watchOS architecture kit |
| **Background Subsystems** | `WorkManager` Daemon Loops & Notification Managers | `BGTaskScheduler` & ActivityKit Engine Threads |
| **Sensor Interception** | `Sensor.TYPE_ACCELEROMETER`, Health Connect Client | `CMAccelerometerData`, HealthKit Store Kernels |
| **Inter-Device Comms** | Wearable Data Layer Client API | `WatchConnectivity` (WCSession Message Channels) |

---

## 2. System Integration: Session Interruption Controls

To eliminate environmental distractions during exercises, the application programmatically configures the operating system's active notification profiles when the session loop begins, restoring them cleanly upon normal termination or exit events.

### 2.1 Android Kotlin Interruption Override (Do Not Disturb)

```kotlin
import android.app.NotificationManager
import android.content.Context

fun setSessionFocusState(context: Context, activate: Boolean) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (manager.isNotificationPolicyAccessGranted) {
        val targetFilter = if (activate) {
            NotificationManager.INTERRUPTION_FILTER_NONE
        } else {
            NotificationManager.INTERRUPTION_FILTER_ALL
        }
        manager.setInterruptionFilter(targetFilter)
    }
}
```

## 3. Localized Biometric Anomaly & Panic Detection Engine

The application runs a low-overhead localized background routine checking biometric changes to flag acute stress spikes. Because it maps physiological indicators without diagnostic labels, it operates fully offline outside complex regulatory boundaries.

### 3.1 High-Pulse/Low-Motion Anomaly Detection Algorithm

```python
# Python reference code for background worker heuristic processing
def evaluate_stress_anomaly(heart_rate_series, accelerometer_magnitude, base_resting_hr):
    # Detect flat physical activity profile over a 60-second window
    is_motionless = all(m < 0.15 for m in accelerometer_magnitude)
    
    # Calculate localized tachycardia event relative to normal resting averages
    recent_avg_hr = sum(heart_rate_series[-5:]) / 5.0
    is_pulse_spiked = recent_avg_hr > (base_resting_hr * 1.45)
    
    if is_motionless and is_pulse_spiked:
        return "TRIGGER_PANIC_ALERT_PROMPT"
    return "STATUS_QUO_BIOMETRIC_NORMAL"
```

## 4. Standalone Companion Wearable Orchestration

The system supports a fully independent operation profile directly on wearable platforms, enabling users to run complete exercises with localized haptics, standalone UI components, and automated data syncing back to parent device modules.

### 4.1 watchOS Swift Standalone Session & Tactile Driver

```swift
import WatchKit
import HealthKit

class StandaloneWatchEngine: NSObject, URLSessionDelegate {
private let device = WKInterfaceDevice.current()

    func executeTactileCue(for phase: String) {
        switch phase {
        case "Inhale":
            device.play(.directionUp)
        case "Exhale":
            device.play(.directionDown)
        case "Hold":
            device.play(.click)
        default:
            device.play(.retry)
        }
    }
}
```

## 5. Digital Signal Processing for Kinematic Chest Tracking

When the phone is placed on a supine user's chest, a single-pole infinite impulse response (IIR) tracking filter estimates the gravity constant vector dynamically, subtracting it to yield pure localized respiratory signals (0.1 Hz - 0.4 Hz):

$$
\text{gravity\_constant\_z} = (\alpha \times \text{gravity\_constant\_z}) + ((1.0 - \alpha) \times \text{raw\_z\_samples})
$$

$$
\text{clean\_respiratory\_delta} = \text{raw\_z\_samples} - \text{gravity\_constant\_z}
$$

## 6. Monetization & PayWall Delivery Framework

| Tier Classification                | Technical Architecture & Feature Sets | RevenueCat Payload & Behavior Trigger |
|------------------------------------| :--- | :--- |
| **Baseline Core (Free)**           | Standard symmetric 4-4-4-4 visual loop, instant-access "Panic Reset" safety override button panel, offline localized telemetry logs. | Unrestricted open distribution model. Optimizes acquisition funnels and organic platform index positioning. |
| **Ultimate Tier (Premium)**        | Asymmetric interval timing array customization, phone-on-chest digital IIR filtration tracking, automated Wearable OS database integration, native Watch companion interfaces with standalone haptic pacing, system focus override automation hooks, and automated panic detection heuristics. | Gated beneath RevenueCat API payload configuration ($0.99/mo or $19.99 flat lifetime pass). Paywall panel triggers automatically on the 3rd completed exercise routine of any single rolling calendar week. |