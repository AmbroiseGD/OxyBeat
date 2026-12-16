# Version Name: OxyBeat Master Blueprint v14.0 (The Complete Execution & Expansion Bible)
# OxyBeat — Master Blueprint v14.0
## 1. System Overview & Core Differentiators
OxyBeat is a biometric breathwork pacing ecosystem engineered to operate as a non-intrusive audiohaptic overlay on top of active third-party media players (Spotify, Apple Music, YouTube Music,
Podcasts). By combining real-time photoplethysmography (PPG) and electrocardiogram (ECG) telemetry
from consumer wearables with dynamic pacer algorithms, OxyBeat guides users into respiratory
resonance without disrupting their existing media habits.
### World-First Value Propositions:
* **Silent Passthrough Audio Overlay:** Operates smoothly in the background, modulating subtle
  haptic/audio pacer cues over Spotify/Apple Music without taking over the audio channel.
* **Universal 1 Hz Live Stream Architecture:** Ingests live telemetry across Apple Watch, Wear OS
  (Galaxy/Pixel Watch), Garmin, and standard Bluetooth Chest Straps (Polar H10).
* **Blind Pacing Engine:** Tactile wrist/phone haptic profiles allow complete eyes-free execution.
* **Spatial Biofeedback (Side Quest):** Real-time HRV-responsive 360° visual atmospheres on Meta
  Quest 3/3S and Apple Vision Pro.
---
## 2. Platform Tiering & Strategic Expansion Roadmap
```
 ┌──────────────────────────────┐
 │ OXYBEAT CORE ENGINE CORE │
 │ (Kotlin Engine / Swift Core)│
 └──────────────┬───────────────┘
 │
 ┌──────────────────────────────┼──────────────────────────────┐
 ▼ ▼ ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ PHASE 1 │ │ PHASE 2 │ │ PHASE 3 │
│ Mobile/Watch │ │ Desktop/OS │ │ "Side Quest" │
├──────────────┤ ├──────────────┤ ├──────────────┤
│ • iOS & Watch│ │ • macOS Menu │ │ • Meta Quest │
│ • Android & │ │ Bar Pacer │ │ (Horizon) │
│ Wear OS │ │ • iOS/Android│ │ • Vision Pro │
│ • BLE Straps │ │ Widgets & │ │ • Android TV │
│ (Polar/G) │ │ Shortcuts │ │ & tvOS │
└──────────────┘ └──────────────┘ └──────────────┘
```
### 2.1 Hardware Ingestion Realities
* **Live 1 Hz Streaming Devices:** Apple Watch, Wear OS (Health Services API), Garmin (ConnectIQ),
  BLE Heart Rate Service (`0x180D`).
* **Async Baseline Data Sources:** Oura Ring, WHOOP, Fitbit API. (Used exclusively for morning
  recovery baselines via cloud API sync; not used for live 1 Hz pacing due to hardware battery-saving
  limits).
---
OxyBeat Master Repository — Blueprint v14.0 Final Spec Page 1 / 3
## 3. Core Scientific Engine: 2-Minute Resonance Frequency (RF) Calibration
Standard breathwork apps force users into static timers ($4 ext{-}7 ext{-}8$ or $4 ext{-}4
ext{-}4 ext{-}4$). OxyBeat includes an automated **Resonance Frequency (RF) Scanner** to discover the
user's exact physiological resonance (typically between $4.5$ and $6.5$ breaths per minute):
$$ ext{HRV}_{ ext{amplitude}} = \max\left( ext{HR}_{ ext{peak}} - ext{HR}_{
ext{trough}}
ight) \quad ext{for } f_{ ext{respiration}} \in [4.0, 7.0] ext{ bpm}$$
1. The app steps respiration pacing from $7.0$ bpm down to $4.0$ bpm in $0.5$ bpm increments every 20
   seconds.
2. The engine tracks real-time ECG/PPG R-R intervals to compute peak-to-trough Heart Rate amplitude.
3. The frequency that yields maximum cardiac coherence is saved as the user's personal **Resonance
   Profile**.
---
## 4. Platform Architectural Specs & Shortcuts
### 4.1 iOS & macOS Ecosystem
* **Core Engine:** `HKWorkoutSession` + `CoreBluetooth` + `WidgetKit` + `AppIntents`.
* **Shortcuts (`StartPacerSessionIntent`):** Direct trigger via Siri (*"Hey Siri, start Box Breathing
  in OxyBeat"*), iPhone Action Button, Lock Screen Controls, and macOS Menu Bar.
### 4.2 Android Ecosystem (Mobile, Wear OS, TV, Quest)
* **Core Engine:** Kotlin `ForegroundService` (`FOREGROUND_SERVICE_TYPE_HEALTH`), `BluetoothGatt`,
  Jetpack Glance.
* **Meta Quest (Horizon OS):** Built directly on Android 14. Uses identical Kotlin BLE GATT scanner
  (`0x180D`) to connect Polar/Garmin straps and drive spatial passthrough visuals.
---
## 5. Android Studio Gemini Implementation Prompts
### 5.1 Prompt 1: Wear OS & Health Services Ingestion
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
### 5.2 Prompt 2: Standard BLE GATT Ingestion (Polar H10 / Garmin)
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
### 5.3 Prompt 3: Jetpack Glance Interactive Home Screen Widget
OxyBeat Master Repository — Blueprint v14.0 Final Spec Page 2 / 3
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
## 6. Regulatory, Legal & Compliance Safeguards
To ensure seamless approval on the Apple App Store, Google Play Store, and compliance with FDA/CE
guidelines:
* **General Wellness Disclaimer:** Included in onboarding and settings:
> *"OxyBeat is a general wellness tool designed for breathwork pacing, stress management, and
athletic recovery. It is not a medical device, does not measure medical-grade diagnostic parameters,
and is not intended to diagnose, treat, cure, or prevent any medical condition."*
* **iOS Audio Background Mode Declarations:** Targets must include `UIBackgroundModes` set to `audio`
  and `fetch` to keep CoreAudio and BLE active while the screen is locked.
---
## 7. Master Feature Matrix & Gating Strategy
| Module / Feature | Free Tier | OxyBeat Pro ($4.99/mo) |
| :--- | :--- | :--- |
| Static Breath Timers & Audio Passthrough Overlay | **Yes** | **Yes** |
| Standard BLE Chest Strap Support (`0x180D`) | **Yes** | **Yes** |
| **Live Smartwatch Sync (HealthKit / Health Connect)** | No | **Yes** |
| **Dynamic Biofeedback & RF Calibration Engine** | No | **Yes** |
| **Interactive Widgets & Deep Shortcuts (WidgetKit / Glance)** | Basic | **Full Interactive** |
| **Spatial Side Quest (Meta Quest / Vision Pro apps)** | No | **Yes** |
| **Async Baseline Sync (Oura / WHOOP API)** | No | **Yes** |