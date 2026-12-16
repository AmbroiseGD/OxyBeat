# Version Name: OxyBeat Master Blueprint v13.0 (Full Architecture, Widgets, Shortcuts & Gemini
Implementation)
# OxyBeat — Master Blueprint v13.0 (Complete System Spec)
## 1. System Overview & Core Philosophy
OxyBeat is a biometric breathwork pacing application designed to operate as a non-intrusive audio
overlay on third-party media players (Spotify, Apple Music, YouTube Music). By pairing real-time
photoplethysmography (PPG) / electrocardiogram (ECG) telemetry from wearable devices with responsive
audio-visual pacer loops, OxyBeat guides users through respiratory regulation exercises without
disrupting their active media consumption.
### Key Value Propositions:
* **Audio Overlay Passthrough:** Operates silently in the background, modulating pacer cues over
  existing music or podcasts.
* **Biometric Synchronization:** Adjusts target pacing frequency dynamically based on rolling average
  Heart Rate (HR) and Heart Rate Variability (HRV).
* **Blind Pacing:** Full tactile/haptic guidance allowing exercises to be performed with zero screen
  contact or eye strain.
---
## 2. Technical Architecture & Data Flow
```
 [ Wearable Sources ]
 │
 ┌────────────────────────────────┼────────────────────────────────┐
 ▼ ▼ ▼
[ Apple HealthKit ] [ Google Health Connect ] [ Standard BLE GATT ]
 (HKLiveWorkout) (Wear OS Health Services) (0x180D HR Service)
 │ │ │
 └────────────────────────────────┼────────────────────────────────┘
 ▼
 [ Native Telemetry Pipeline ]
 │
 ▼
 [ Biometric Smoothing & Pacer Engine ]
 │
 ┌───────────────────────┴───────────────────────┐
 ▼ ▼
 [ Audio Focus Modulator ] [ Haptic Engine Core ]
 (Duck / Mix Audio Tracks) (Per-Phase Vibration Profiles)
```
---
## 3. Platform-Specific Wearable Ingestion (DAQ)
### 3.1 iOS (Apple HealthKit & CoreBluetooth)
* **API Engine:** `HKWorkoutSession` + `HKLiveWorkoutBuilder` for Apple Watch.
* **BLE Engine:** `CoreBluetooth` scanning Heart Rate Service (`0x180D`) for Polar H10, Verity Sense,
  and Garmin HRM-Pro.
* **Garmin Watch SDK:** `ConnectIQ.framework` for custom Monkey C widget telemetry.
  OxyBeat Master Repository — Blueprint v13.0 Complete Spec Page 1 / 3
### 3.2 Android (Google Health Connect & Wear OS)
* **API Engine:** Android `Health Services API` (`ExerciseClient`) + `Health Connect` for Galaxy
  Watch & Pixel Watch.
* **BLE Engine:** `BluetoothGatt` / `BluetoothAdapter` subscribing to `0x180D` service / `0x2A37`
  characteristic.
* **Requirement:** Foreground service declaration with `FOREGROUND_SERVICE_TYPE_HEALTH` to avoid
  background rate-limiting.
---
## 4. Widgets, Action Controls & App Shortcuts Spec
### 4.1 iOS Ecosystem (WidgetKit & App Intents)
* **App Intents (`StartPacerSessionIntent`):** Integrates with Siri (*"Hey Siri, start Box Breathing
  in OxyBeat"*), Lock Screen Controls, and Action Button.
* **Interactive Widgets:**
* **System Small:** Displays live HRV baseline + Readiness Score.
* **System Medium:** Displays Readiness Score, HRV trend graph, and an interactive **"Quick
  Start"** button.
### 4.2 Android Ecosystem (Jetpack Glance & Shortcuts)
* **Launcher App Shortcuts (`shortcuts.xml`):** Long-press app icon to access 4-7-8 Pacer, HRV Spot
  Check, and BLE Sensor Pairing.
* **Home Screen Widget (`GlanceAppWidget`):** Built with Jetpack Glance, showing daily breathwork
  quota progress and a one-tap **"Pace Now"** trigger.
* **Wear OS Glance Tile:** Custom Wear OS tile providing one-tap session activation from Galaxy
  Watch / Pixel Watch.
---
## 5. Android Studio Gemini Implementation Prompt Engine
Copy and paste the exact prompts below directly into **Android Studio Gemini (Studio Bot)** to
execute the implementation step-by-step.
### 5.1 Prompt 1: Wear OS & Health Services API Ingestion
```text
Role: Senior Android Developer
Task: Write a Kotlin Foreground Service using Android Health Services API (ExerciseClient) to capture
real-time 1 Hz Heart Rate data from Wear OS / Samsung Galaxy Watch.
Requirements:
1. Declare foreground service type FOREGROUND_SERVICE_TYPE_HEALTH.
2. Register an ExerciseClient listener for DataType.HEART_RATE_BPM.
3. Emit heart rate updates via a Kotlin SharedFlow to the main Pacer Engine.
4. Include clean error handling for missing sensor permissions.
```
### 5.2 Prompt 2: Standard BLE GATT Heart Rate Ingestion (Polar / Garmin)
```text
Role: Senior Android Developer
Task: Implement a Kotlin BluetoothGatt manager that scans and connects to standard BLE Heart Rate
monitors (UUID 0x180D).
Requirements:
1. Scan for devices broadcasting Service UUID 0x180D.
2. Connect to BluetoothGatt and enable notifications for Characteristic 0x2A37.
3. Parse heart rate value (supporting 8-bit and 16-bit formats) and R-R interval data.
4. Expose updates as a StateFlow.
```
### 5.3 Prompt 3: Jetpack Glance Home Screen Widget
OxyBeat Master Repository — Blueprint v13.0 Complete Spec Page 2 / 3
```text
Role: Senior Android Developer
Task: Build an interactive Android Home Screen Widget using Jetpack Glance (Compose UI).
Requirements:
1. Display current Readiness Score (%) and daily breathwork minutes completed.
2. Add an interactive ActionButton labeled "Pace Now".
3. Tapping the button should launch the MainActivity directly into the live pacing view while warming
up the BLE receiver.
4. Ensure dark theme styling compatible with system settings.
```
---
## 6. Pre-Launch Landing Page & GTM Blueprint
### Headline: Train Your Nervous System in Real Time.
**Sub-headline:** OxyBeat connects directly to your favorite wearable to guide your breathing with
live, zero-latency Heart Rate Variability (HRV) feedback.
* **Hardware Compatibility Checker UI:** Allows users to select their Phone + Watch setup (iPhone +
  Apple Watch, Android + Galaxy Watch, or Polar/Garmin straps) to verify 1 Hz compatibility.
* **VIP Founders Beta:** Offers 3 Months Premium Free for early TestFlight / Google Play beta testing
  participants.
---
## 7. Master Feature Matrix & Gating Strategy
| Module / Feature | Free Tier | OxyBeat Pro ($4.99/mo) |
| :--- | :--- | :--- |
| Classic Breath Timers & External Audio Overlay | **Yes** | **Yes** |
| Standard BLE Chest Strap Support (`0x180D`) | **Yes** | **Yes** |
| **Live Smartwatch Sync (HealthKit / Health Connect)** | No | **Yes** |
| **Adaptive Biofeedback Pacer Engine** | No | **Yes** |
| **Interactive Widgets & Deep Shortcuts (WidgetKit / Glance)** | Basic | **Full Interactive** |
| **Async Baseline Recovery Sync (Oura / WHOOP API)** | No | **Yes** |
