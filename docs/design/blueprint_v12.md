# Version Name: OxyBeat Master Blueprint v1.0 (Initial Spec)
# OxyBeat — Master Blueprint v1.0 (Initial Architectural Spec)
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
[ Wearable HR/HRV Sensors ]
 │
 ▼ (BLE / HealthKit / Health Connect)
[ Telemetry Ingestion Engine ]
 │
 ▼ (Exponential Moving Average Filter α=0.15)
[ Adaptive Pacing Logic Core ]
 │
 ┌─────┴────────────────────────────────┐
 ▼ ▼
[ Audio Focus Modulator ] [ Haptic Engine Engine ]
(Duck / Mix Audio Tracks) (Per-Phase Vibration Profiles)
```
### Data Pipeline Specifications:
1. **Sensor Ingestion:** Captures raw heart rate data at 1 Hz intervals via native health APIs.
2. **Signal Smoothing:** Applies a low-pass exponential filter to prevent abrupt pacing changes due
   to ectopic beats or movement artifacts.
3. **Pacing Target Calculation:** Maps current HR against target respiratory frequency (e.g., 0.1 Hz
   resonance frequency breathing = 6 breaths per minute).
---
## 3. Core Feature Set & Functional Breakdown
### 3.1 Audio Passthrough Engine
* **iOS Implementation:** Configures `AVAudioSessionCategoryAmbient` with `.mixWithOthers` option to
  ensure background playback from third-party apps is unhindered.
* **Android Implementation:** Requests transient audio focus via `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`
  to smoothly lower background audio during instructional cues.
  OxyBeat Master Repository — Raw Markdown Version History Page 1 / 4
### 3.2 Respiratory Patterns Library
* **Box Breathing (4-4-4-4):** Equal duration inhale, hold, exhale, hold.
* **4-7-8 Relaxing Breath:** Inhale 4s, hold 7s, exhale 8s for parasympathetic activation.
* **Resonance Frequency (5.5-5.5):** Optimal vagal nerve stimulation at ~5.5 breaths/min.
---
## 4. Monetization & Tiering Strategy
| Feature | Free Tier | Pro Subscription ($4.99/mo) |
| :--- | :--- | :--- |
| Standard Breath Timers | Yes | Yes |
| Background Music Overlay | Yes | Yes |
| Adaptive HR Beat Follower | No | Yes |
| Custom Haptic Profile Editor | No | Yes |
| Detailed Session Analytics | Basic | Advanced HRV Analysis |
# Version Name: OxyBeat Master Blueprint v11.2 (Brand & Technical Spec)
# OxyBeat — Master Blueprint v11.2 (Brand & Technical Spec)
## 1. Brand Visual Identity & Logo System
### 1.1 Brand Concept: "The Resonant Pulse"
The OxyBeat identity combines **Oxygen (Respiratory Flow)** and **Beat (Biometric & Musical
Pulse)**.
* **The Outer Ring:** Represents the continuous, cyclical loop of box breathing (Inhale, Hold,
  Exhale, Hold).
* **The Inner Waveform:** Represents real-time cardiac rhythm and audio synchronization.
* **The Biometric Node:** Represents $O_2$ saturation and focal calm.
### 1.2 Color Palette Matrix
* **Deep Slate (`#0f172a`):** Primary canvas for dark mode UI and App Icon background.
* **Oxygen Cyan (`#38bdf8`):** Inhale phase state, active audio passthrough indicator.
* **Bio Violet (`#818cf8`):** Hold / Retention phase state, secondary UI accents.
* **Pulse Emerald (`#34d399`):** Exhale phase state, live heart rate lock indicator.
* **Solar Amber (`#f59e0b`):** CO2 tolerance limit indicator, high HR warning.
### 1.3 Typography Rules
* **Brand Wordmark:** **Oxy** in Bold (700, `#38bdf8`), **BEAT** in Light (300, `#ffffff`).
* **UI Typography:** Inter / SF Pro Display for high legibility on dark AMOLED displays.
---
## 2. Technical Engine Specifications
### 2.1 Audio Overlay Mechanics
* **iOS Category:** `try session.setCategory(.ambient, options: [.mixWithOthers])`
* **Android Audio Focus:** `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`
### 2.2 Biometric Smoothing Engine
Smoothes telemetry noise before updating pacing tempo:
$$ ext{target\_bpm} = lpha \cdot ext{latest\_hr} + (1.0 - lpha) \cdot
ext{current\_playback\_bpm} \quad ( lpha = 0.15)$$
---
## 3. Go-To-Market (GTM) & Positioning
OxyBeat Master Repository — Raw Markdown Version History Page 2 / 4
### Key Messaging Hooks:
1. *"OxyBeat — Breathe to your own soundtrack. The first biometric breathwork pacer that overlays
   directly on Spotify & Deezer."*
2. *"Music that breathes with you. Watch and feel the beat pacer slow down in real-time as your heart
   rate drops."*
3. *"Close your eyes. Fully customizable per-phase haptics guide your inhale, hold, and exhale
   without eye strain."*
---
## 4. Complete Feature Matrix & Monetization Gating
| Module / Feature | Free Tier | OxyBeat Pro |
| :--- | :--- | :--- |
| Classic Timers & External Music Passthrough | **Yes** | **Yes** |
| **Adaptive Biofeedback Beat Follower Engine** | No | **Yes** |
| **Custom Per-Phase Haptic Profile Editor ("Blind Mode")** | No | **Yes** |
| Kinematic Chest Accelerometer Tracking | No | **Yes** |
# Version Name: OxyBeat Master Blueprint v12.0 (Wearable API Architecture)
# OxyBeat — Master Blueprint v12.0 (Wearable Integration & Telemetry Spec)
## 1. Wearable Ingestion & API Layer Architecture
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
```
---
## 2. Platform-Specific Integration Implementations
### 2.1 iOS (Apple HealthKit & watchOS)
* **API Component:** `HKWorkoutSession` & `HKLiveWorkoutBuilder`
* **Sampling Target:** 1 Hz continuous HR stream (`HKQuantityTypeIdentifierHeartRate`).
* **Requirement:** Must launch an active watchOS workout session to bypass background rate-limiting
  and stream live metrics to the audio engine.
### 2.2 Android (Google Health Connect & Wear OS)
* **API Component:** Android `Health Services API` (`ExerciseClient`) / `Health Connect`
* **Sampling Target:** Real-time callback listeners for `DataType.HEART_RATE_BPM`.
* **Requirement:** foreground service declaration with `FOREGROUND_SERVICE_TYPE_HEALTH` to maintain
  low latency when the screen turns off.
### 2.3 Hardware Fallback (Standard BLE GATT)
* **Service UUID:** `0x180D` (Heart Rate Service)
* **Characteristic UUID:** `0x2A37` (Heart Rate Measurement)
* **Target Devices:** Polar H10, Garmin HRM-Pro, Polar Verity Sense.
* **Function:** Direct CoreBluetooth / Android BLE connection ensuring universal chest strap support
  OxyBeat Master Repository — Raw Markdown Version History Page 3 / 4
  without smartwatch overhead.
---
## 3. Asynchronous Sync Integrations (Baseline & HRV Context)
| Platform / Vendor | Protocol / API | Ingestion Model | Use Case |
| :--- | :--- | :--- | :--- |
| **Oura Ring** | Oura API v2 (REST / OAuth2) | Async Polling / Webhook | Pull resting HRV &
Readiness score pre-session |
| **WHOOP** | WHOOP Developer API | Async REST API | Adjust baseline pacing target based on Strain/
Recovery |
| **Garmin** | Connect IQ SDK (Monkey C) | Live BLE Companion Messaging | Stream metrics via custom
watch widget |
---
## 4. Complete Updated Master Feature Matrix
| Module / Feature | Free Tier | OxyBeat Pro |
| :--- | :--- | :--- |
| Classic Timers & External Music Passthrough | **Yes** | **Yes** |
| Standard BLE Chest Strap Support (`0x180D`) | **Yes** | **Yes** |
| **Live Smartwatch Sync (HealthKit / Health Connect)** | No | **Yes** |
| **Adaptive Biofeedback Beat Follower Engine** | No | **Yes** |
| **Custom Per-Phase Haptic Profile Editor ("Blind Mode")** | No | **Yes** |
| **Async Recovery Sync (Oura / WHOOP Baseline Integration)** | No | **Yes** |
