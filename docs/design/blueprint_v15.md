# Version Name: OxyBeat Master Blueprint v15.0 (Complete System, Monetization & Expansion Bible)
# OxyBeat — Master Blueprint v15.0
## 1. System Overview & Core Differentiators
OxyBeat is a biometric breathwork pacing ecosystem engineered to operate as a non-intrusive audiohaptic overlay on top of active third-party media players (Spotify, Apple Music, YouTube Music,
Podcasts). By combining real-time photoplethysmography (PPG) and electrocardiogram (ECG) telemetry
from consumer wearables with dynamic pacer algorithms, OxyBeat guides users into respiratory
resonance without disrupting their existing media habits.
### World-First Value Propositions:
* **Silent Passthrough Audio Overlay:** Operates smoothly in the background, modulating subtle
  haptic/audio pacer cues over Spotify/Apple Music without taking over the audio channel [cite: 5].
* **Universal 1 Hz Live Stream Architecture:** Ingests live telemetry across Apple Watch, Wear OS
  (Galaxy/Pixel Watch), Garmin, and standard Bluetooth Chest Straps (Polar H10) [cite: 5].
* **Blind Pacing Engine:** Tactile wrist/phone haptic profiles allow complete eyes-free execution
  [cite: 5].
* **Spatial Biofeedback (Side Quest):** Real-time HRV-responsive 360° visual atmospheres on Meta
  Quest 3/3S and Apple Vision Pro [cite: 5].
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
  BLE Heart Rate Service (`0x180D`) [cite: 5].
* **Async Baseline Data Sources:** Oura Ring, WHOOP, Fitbit API. (Used exclusively for morning
  recovery baselines via cloud API sync; not used for live 1 Hz pacing due to hardware battery-saving
  limits) [cite: 5].
---
OxyBeat Master Repository — Blueprint v15.0 Final Edition Page 1 / 3
## 3. Core Scientific Engine: 2-Minute Resonance Frequency (RF) Calibration
Standard breathwork apps force users into static timers. OxyBeat includes an automated **Resonance
Frequency (RF) Scanner** to discover the user's exact physiological resonance (typically between
$4.5$ and $6.5$ breaths per minute) [cite: 5]:
$$ ext{HRV}_{ ext{amplitude}} = \max\left( ext{HR}_{ ext{peak}} - ext{HR}_{
ext{trough}}
ight) \quad ext{for } f_{ ext{respiration}} \in [4.0, 7.0] ext{ bpm}$$
1. The app steps respiration pacing from $7.0$ bpm down to $4.0$ bpm in $0.5$ bpm increments every 20
   seconds [cite: 5].
2. The engine tracks real-time ECG/PPG R-R intervals to compute peak-to-trough Heart Rate amplitude
   [cite: 5].
3. The frequency that yields maximum cardiac coherence is saved as the user's personal **Resonance
   Profile** [cite: 5].
---
## 4. Multi-Tier Monetization & Support Engine
OxyBeat uses a flexible hybrid monetization framework that balances a clean codebase with user
choice:
### 4.1 Subscription & Voluntary Tip Jar
* **OxyBeat Pro ($4.99/mo):** Unlimited, uninterrupted live biofeedback synchronization and advanced
  breathing modes [cite: 3, 5].
* **Voluntary Tip Jar:** Non-consumable in-app purchases (*"Buy me a coffee"*, *"Founder Supporter"*)
  allowing users to back indie development directly without gating core features.
### 4.2 Dynamic Geo-Scaled Ad-Rewarded Access
For users who prefer not to pay cash, they can trade their time by watching rewarded video ads. To
prevent revenue imbalances across global ad markets (differing eCPM values), ad requirements scale
dynamically based on the user's location [cite: 5]:
* **Tier 1 Regions (US, UK, CA, AU, DE, FR):** ~2 rewarded ads unlock 24 hours of Pro features.
* **Tier 2/3 Regions (Lower eCPM markets):** ~5-6 rewarded ads unlock 24 hours of Pro features to
  match the flat economic value (~$0.16/day).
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
OxyBeat Master Repository — Blueprint v15.0 Final Edition Page 2 / 3
1. Scan for devices broadcasting Service UUID 0x180D.
2. Connect to BluetoothGatt and enable notifications for Characteristic 0x2A37.
3. Parse heart rate value (supporting 8-bit and 16-bit formats) and R-R interval data.
4. Expose updates as a StateFlow.
```
### 5.3 Prompt 3: Jetpack Glance Interactive Home Screen Widget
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
* **General Wellness Disclaimer:** Included in onboarding and settings [cite: 5]:
> *"OxyBeat is a general wellness tool designed for breathwork pacing, stress management, and
athletic recovery. It is not a medical device, does not measure medical-grade diagnostic parameters,
and is not intended to diagnose, treat, cure, or prevent any medical condition."*
* **iOS Background Audio Mode Declarations:** Targets must include `UIBackgroundModes` set to `audio`
  and `fetch` to keep CoreAudio and BLE active while the screen is locked [cite: 5].
---
## 7. Master Feature Matrix & Gating Strategy
| Module / Feature | Free Tier | Ad-Unlocked / Pro ($4.99/mo) |
| :--- | :--- | :--- |
| Static Breath Timers & Audio Passthrough Overlay [cite: 3, 5] | **Yes** | **Yes** |
| Standard BLE Chest Strap Support (`0x180D`) [cite: 3, 5] | **Yes** | **Yes** |
| **Live Smartwatch Sync (HealthKit / Health Connect)** [cite: 5] | Via Ad Rewards | **Yes
(Uninterrupted)** [cite: 3, 5] |
| **Dynamic Biofeedback & RF Calibration Engine** [cite: 5] | Via Ad Rewards | **Yes
(Uninterrupted)** [cite: 3, 5] |
| **Interactive Widgets & Deep Shortcuts (WidgetKit / Glance)** [cite: 5] | Basic | **Full
Interactive** [cite: 5] |
| **Spatial Side Quest (Meta Quest / Vision Pro apps)** [cite: 5] | No | **Yes** [cite: 5] |
| **Voluntary Tip Jar & Async Baseline Sync** [cite: 5] | Optional Tip | **Included** [cite: 3, 5] |