# Box Breathing: Master Blueprint v11.0
**Ultimate Master Specification & GTM Strategy**

## 1. System Toolchain & Multi-Tier Deployment Architecture

| Engineering Layer | Android / Wear OS Stack | Apple iOS / watchOS Stack |
| :--- | :--- | :--- |
| **Development Host** | Android Studio Bundle | Xcode Target Engine |
| **Core Frameworks** | Kotlin, Jetpack Compose, Compose for Wear OS | Swift, SwiftUI layout engines, watchOS architecture kit |
| **Background Subsystems** | `WorkManager` Daemon Loops & Notification Managers | `BGTaskScheduler` & ActivityKit Engine Threads |
| **Sensor Interception** | `Sensor.TYPE_ACCELEROMETER`, Health Connect Client | `CMAccelerometerData`, HealthKit Store Kernels |
| **Audio Passthrough** | `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` | `AVAudioSessionCategoryAmbient` / `mixWithOthers` |

---

## 2. Audio Subsystem & Biofeedback Engine

### 2.1 External Music Passthrough Engine & Heart Rate Smoothing
Operates as a non-intrusive audio overlay over Spotify/Deezer/YouTube Music while applying an Exponential Moving Average (EMA) to optical HR samples:

#### iOS Passthrough Configuration (Swift)
```swift
try session.setCategory(.ambient, options: [.mixWithOthers])
```

#### Heart Rate Exponential Filter
$$ \text{target\_bpm} = (\alpha \times \text{latest\_hr}) + ((1.0 - \alpha) \times \text{current\_playback\_bpm}) $$
*(Default $\alpha = 0.15$)*

---

## 3. Go-To-Market (GTM) & Marketing Assets Strategy

### 3.1 Core Value Proposition & Market Positioning Hooks
- **Hook 1 (Universal Audio Overlay):** "Breathe to your own soundtrack. Overlay a biofeedback beat pacer seamlessly on top of Spotify, Deezer, or YouTube."
- **Hook 2 (Biometric Biofeedback):** "Music that breathes with you. Watch and feel the beat pacer slow down in real-time as your heart rate drops."
- **Hook 3 (Screen-Free Blind Mode):** "Close your eyes. Fully customizable per-phase haptics guide your inhale, hold, and exhale without eye strain."

### 3.2 App Store Screenshot Copy & Visual Blueprint

| Screenshot | Main Headline | Visual Layout Concept |
| :--- | :--- | :--- |
| **Slide 1 (Hero USP)** | Breathe to Any Soundtrack | Device running active Box Session with floating Spotify overlay badge and pacer volume card. |
| **Slide 2 (Biometrics)** | Heart Rate Biofeedback | Live HR drop graph (78 BPM → 62 BPM) synced to dynamic beat-follower pulse. |
| **Slide 3 (Blind Mode)** | Eyes-Closed Tactile Guidance | Dark-mode interface illustrating custom haptic wave patterns for Inhale/Hold/Exhale. |
| **Slide 4 (Chest Sensor)** | Kinematic Diaphragm Tracking | Phone resting flat on chest with real-time IIR respiratory signal curve visualization. |
| **Slide 5 (Performance)** | Master CO2 Tolerance | Apnea table results with personal best retention metrics and streak analytics. |

### 3.3 Short-Form Video Ad Script (TikTok / Instagram Reels - 15s)
- **[00:00 - 00:03] HOOK:** (On screen text) "Stop using boring meditation apps that make you listen to rainforest sounds."
- **[00:03 - 00:07] ACTION:** Show user hitting play on Spotify (Lo-fi beat), then opening BoxEngine.
- **[00:07 - 00:11] DEMO:** Close-up of phone glowing gently as soft woodblock pacer plays directly OVER Spotify. Show heart rate dropping on Apple Watch.
- **[00:11 - 00:15] CTA:** "Breathe to YOUR music. Download BoxEngine free on iOS and Android."

---

## 4. Monetization Matrix & Feature Gating

| Module / Feature | Free Tier | Premium Tier (Ultimate) |
| :--- | :--- | :--- |
| **Classic Timers** | Yes | Yes |
| **Audio Passthrough** | Yes | Yes |
| **Adaptive HR Follower** | No | Yes |
| **Custom Haptic Profile** | No | Yes |
| **Chest Tracking** | No | Yes |
| **Apnea Tables** | No | Yes |
| **Watch Apps** | No | Yes |
