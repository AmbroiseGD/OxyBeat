# OxyBeat — Master Blueprint v1.0 (Initial Architectural Spec)
## 1. System Overview & Core Philosophy
OxyBeat is a biometric breathwork pacing application designed to operate as a non-intrusive audio
overlay on third-party media players (Spotify, Apple Music, YouTube Music). By pairing real-time
photoplethysmography (PPG) / electrocardiogram (ECG) telemetry from wearable devices with
responsive audio-visual pacer loops, OxyBeat guides users through respiratory regulation exercises
without disrupting their active media consumption.
### Key Value Propositions:
* **Audio Overlay Passthrough:** Operates silently in the background, modulating pacer cues over
  existing music or podcasts.
* **Biometric Synchronization:** Adjusts target pacing frequency dynamically based on rolling
  average Heart Rate (HR) and Heart Rate Variability (HRV).
* **Blind Pacing:** Full tactile/haptic guidance allowing exercises to be performed with zero
  screen contact or eye strain.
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
2. **Signal Smoothing:** Applies a low-pass exponential filter to prevent abrupt pacing changes
   due to ectopic beats or movement artifacts.
3. **Pacing Target Calculation:** Maps current HR against target respiratory frequency (e.g., 0.1
   Hz resonance frequency breathing = 6 breaths per minute).
---
## 3. Core Feature Set & Functional Breakdown
### 3.1 Audio Passthrough Engine
* **iOS Implementation:** Configures `AVAudioSessionCategoryAmbient` with `.mixWithOthers` option
  to ensure background playback from third-party apps is unhindered.
* **Android Implementation:** Requests transient audio focus via
  `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` to smoothly lower background audio during instructional cues.
  OxyBeat Master Repository — Raw Markdown Version History Page 1 / 3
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