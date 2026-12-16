# OxyBeat: Master Blueprint v11.1
**Respiratory & Biometric Engine Architecture**

> [!NOTE]
> Blueprint v11.1 formally adopts **OxyBeat** as the official product name and integrates the "First Audio Overlay Pacer" positioning across all specifications.

## 1. System Architecture & Audio Passthrough Engine

| Engineering Layer | Android / Wear OS Stack | Apple iOS / watchOS Stack |
| :--- | :--- | :--- |
| **Core Frameworks** | Kotlin, Jetpack Compose, Compose for Wear OS | Swift, SwiftUI layout engines, watchOS architecture kit |
| **Sensor Interception** | `Sensor.TYPE_ACCELEROMETER`, Health Connect Client | `CMAccelerometerData`, HealthKit Store Kernels |
| **Audio Passthrough** | `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` | `AVAudioSessionCategoryAmbient` / `mixWithOthers` |

### 1.1 External Music Passthrough Engine & Heart Rate Smoothing
OxyBeat operates as an audio overlay over Spotify/Deezer/YouTube Music while applying Exponential Moving Average (EMA) smoothing to optical HR samples:

#### iOS Passthrough Configuration (Swift)
```swift
try session.setCategory(.ambient, options: [.mixWithOthers])
```

#### Biofeedback HR Exponential Filter
$$ \text{target\_bpm} = (\alpha \times \text{latest\_hr}) + ((1.0 - \alpha) \times \text{current\_playback\_bpm}) $$
*(Default $\alpha = 0.15$ for optimal stability)*

---

## 2. Go-To-Market (GTM) Strategy & Brand Assets

### 2.1 Verified Unique Value Propositions & Positioning
- **Hook 1 (The Audio Overlay Hook):** "OxyBeat — Breathe to your own soundtrack. The first biometric breathwork pacer that overlays directly on Spotify & Deezer."
- **Hook 2 (Biometric Biofeedback):** "Music that breathes with you. Watch and feel the beat pacer slow down in real-time as your heart rate drops."
- **Hook 3 (Screen-Free Blind Mode):** "Close your eyes. Fully customizable per-phase haptics guide your inhale, hold, and exhale without eye strain."

### 2.2 App Store Screenshot Copy & Visual Blueprint

| Screenshot | Main Headline | Visual Layout Concept |
| :--- | :--- | :--- |
| **Slide 1 (Hero USP)** | Breathe to Any Soundtrack | Device running active OxyBeat Session with floating Spotify overlay badge and pacer volume card. |
| **Slide 2 (Biometrics)** | Heart Rate Biofeedback | Live HR drop graph (78 BPM → 62 BPM) synced to dynamic OxyBeat follower pulse. |
| **Slide 3 (Blind Mode)** | Eyes-Closed Tactile Guidance | Dark-mode interface illustrating custom haptic wave patterns for Inhale/Hold/Exhale. |
| **Slide 4 (Chest Sensor)** | Kinematic Diaphragm Tracking | Phone resting flat on chest with real-time IIR respiratory signal curve visualization. |
| **Slide 5 (Performance)** | Master CO2 Tolerance | Apnea table results with personal best retention metrics and streak analytics. |

### 2.3 Short-Form Video Ad Script (TikTok / Instagram Reels - 15s)
- **[00:00 - 00:03] HOOK:** (Text on screen) "Stop using boring meditation apps that force you to listen to rainforest sounds."
- **[00:03 - 00:07] ACTION:** Show user hitting play on Spotify (Lo-fi beat), then launching OxyBeat.
- **[00:07 - 00:11] DEMO:** Phone screen pulsing gently as soft woodblock pacer plays directly OVER Spotify. Apple Watch shows heart rate dropping.
- **[00:11 - 00:15] CTA:** "Breathe to YOUR music. Download OxyBeat free on iOS and Android."

---

## 3. Feature Matrix & Monetization Gating

| Module / Feature | Free Tier | OxyBeat Pro (Ultimate) |
| :--- | :--- | :--- |
| **Classic Timers & Audio Overlay** | Yes | Yes |
| **Adaptive Biofeedback Follower** | No | Yes |
| **Custom Haptic Profile ("Blind Mode")** | No | Yes |
| **Kinematic Chest Tracking** | No | Yes |
| **Apnea Tables & Standalone Watch Apps** | No | Yes |
