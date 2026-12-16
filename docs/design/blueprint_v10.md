# Box Breathing: Master Blueprint v10.0
**UI/UX Architecture & Audio Overlay Specification**

## 1. System Toolchain & Multi-Tier Deployment Architecture

| Engineering Layer | Android / Wear OS Stack | Apple iOS / watchOS Stack |
| :--- | :--- | :--- |
| **Development Host** | Android Studio Bundle | Xcode Target Engine |
| **Core Frameworks** | Kotlin, Jetpack Compose, Compose for Wear OS | Swift, SwiftUI layout engines, watchOS architecture kit |
| **Background Subsystems** | `WorkManager` Daemon Loops & Notification Managers | `BGTaskScheduler` & ActivityKit Engine Threads |
| **Sensor Interception** | `Sensor.TYPE_ACCELEROMETER`, Health Connect Client | `CMAccelerometerData`, HealthKit Store Kernels |
| **Audio Passthrough** | `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` | `AVAudioSessionCategoryAmbient` / `mixWithOthers` |

---

## 2. Audio Subsystem & External Audio Passthrough Integration

### 2.1 External Music Passthrough Engine (Spotify, Deezer, YouTube Music)
The app operates as a non-intrusive audio overlay using OS-native ambient session flags. This allows the pacer cues and "Beat Follower" to play directly on top of third-party streaming apps without stopping the background music.

#### iOS AVAudioSession Configuration (Swift)
```swift
try session.setCategory(.ambient, options: [.mixWithOthers])
try session.setActive(true)
```

#### Android Audio Focus Configuration (Kotlin)
```kotlin
val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
    .setAudioAttributes(AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build())
    .build()
```

### 2.2 Biofeedback Heart Rate Smoothing Filter
To prevent audio playback speed jitter during HR-sync modes, we apply an exponential moving average (EMA) filter over the 5-second optical HR data:

$$ \text{target\_bpm} = (\alpha \times \text{latest\_hr}) + ((1.0 - \alpha) \times \text{current\_playback\_bpm}) $$
*(Default $\alpha = 0.1$ for maximum stability)*

---

## 3. UI/UX Scene Proposals (ASCII Mockups)

### Scene 1: Home Dashboard & Pattern Selection
```text
┌───────────────────────────────────────┐
│        [DND: Ready ] [ Settings]      │
│                                       │
│            WELCOME BACK, ALEX         │
│          Current Streak: 5 Days       │
│                                       │
│         SELECT PRACTICE PATTERN       │
│ ┌───────────────────────────────────┐ │
│ │       Box Breathing (4-4-4-4)     │ │
│ │         Calm & Focus · 5 min      │ │
│ └───────────────────────────────────┘ │
│ ┌───────────────────────────────────┐ │
│ │       Cardiac Coherence (5-5)     │ │
│ │      Autonomic Nervous Balance    │ │
│ └───────────────────────────────────┘ │
│ ┌───────────────────────────────────┐ │
│ │ CO2 Tolerance / Apnea Table       │ │
│ │ PB Record: 2m 15s [PRO]           │ │
│ └───────────────────────────────────┘ │
│                                       │
│         [ ▶ START SESSION ]           │
└───────────────────────────────────────┘
```

### Scene 2: Active Session (Focus / "Blind Mode")
```text
┌─────────────────────────────────────────┐
│ [DND Active ]                 [ ✖ Exit] │
│                                         │
│                  HOLD                   │
│                  00:04                  │
│                                         │
│                 . * . *                 │
│               * ┌──────────┐ *          │
│               . │ POLYGON  │ .          │
│               * └──────────┘ *          │
│                 . * . *                 │
│                                         │
│              64 BPM | 98% Adherence     │
│       ┌─────────────────────────┐       │
│       │    (||) Pause Session   │       │
│       └─────────────────────────┘       │
└─────────────────────────────────────────┘
```

### Scene 3: Audio & External Music Overlay Controls
```text
┌─────────────────────────────────────────┐
│ [ Back ]          AUDIO ENGINE          │
│                                         │
│        BACKGROUND MUSIC DETECTED        │
│    Playing: Spotify / Deezer / YouTube  │
│                                         │
│        PACER BEAT OVERLAY STYLE         │
│ (•) Woodblock  ( ) Soft Synth  ( ) Wave │
│                                         │
│          PACER OVERLAY VOLUME           │
│ Min ───────────────●─────── Max         │
│                                         │
│    BIOFEEDBACK HR BEAT FOLLOWER [PRO]   │
│              [ Switches ON ]            │
│  Automatically slows pacer beat as your │
│  heart rate drops.                      │
└─────────────────────────────────────────┘
```

### Scene 4: Custom Tactile Profile Editor (Haptics)
```text
┌─────────────────────────────────────────┐
│ [ Back ]         HAPTIC PROFILE         │
│                                         │
│ PRESETS                                 │
│ ( ) Soft Ticks  (•) Custom Blind Mode   │
│                                         │
│ PER-PHASE TACTILE SETTINGS              │
│ Inhale Phase                            │
│ [ Directional Up Crescendo ▼ ]          │
│ Intensity: 70% ────────●────            │
│                                         │
│ Hold Phase                              │
│ [ Discrete Tick every 5s ▼ ]            │
│ Intensity: 30% ──●──────────            │
│                                         │
│ Exhale Phase                            │
│ [ Long Continuous Wave ▼ ]              │
│ Intensity: 50% ─────●───────            │
└─────────────────────────────────────────┘
```
### Scene 5: Chest Accelerometer Tracking Setup
```text
┌─────────────────────────────────────────┐
│ [ Back ]     KINEMATIC CHEST SENSOR     │
│                                         │
│               PLACE PHONE               │
│           ON YOUR CHEST FLAT            │
│                                         │
│         IIR FILTER CALIBRATION          │
│        Gravity Vector Z: Stable         │
│     Respiratory Signal: Detected (0.22Hz)│
│                                         │
│     Diaphragm Contraction Threshold     │
│   Sensitive ──────────●────── Firm      │
│                                         │
│      [ START KINEMATIC SESSION ]        │
└─────────────────────────────────────────┘
```

### Scene 6: Post-Session Summary & Shareable Card
```text
┌─────────────────────────────────────────┐
│            SESSION COMPLETE             │
│                                         │
│ ┌───────────────────────────────────┐   │
│ │      BOX BREATHING · 5 MIN        │   │
│ │                                   │   │
│ │      HR Drop Delta: -14 BPM       │   │
│ │      Apnea Hold PB: 2m 15s        │   │
│ │      Pacing Match: 97%            │   │
│ │                                   │   │
│ │   [ Tracked locally with OxyBeat] │   │
│ └───────────────────────────────────┘   │
│                                         │
│    [ Share to Instagram / WhatsApp ]    │
│                 [ Done ]                │
└─────────────────────────────────────────┘
```

### Scene 7: High-Converting 3-Tier Paywall
```text
┌─────────────────────────────────────────┐
│          [ ✖ Continue Free ]            │
│                                         │
│    UNLOCK ULTIMATE BIOMETRIC UTILITY    │
│ • Custom Haptic Engine for Blind Mode   │
│ • Biofeedback HR Beat Follower Engine   │
│ • Chest Accelerometer Kinematic Sensor  │
│                                         │
│ ┌───────────────────────────────────┐   │
│ │          ANNUAL (BEST VALUE)      │   │
│ │    7 Days Free, then €19.99 / yr  │   │
│ └───────────────────────────────────┘   │
│ ┌───────────────────────────────────┐   │
│ │               MONTHLY             │   │
│ │            €3.99 / month          │   │
│ └───────────────────────────────────┘   │
│ ┌───────────────────────────────────┐   │
│ │           LIFETIME ACCESS         │   │
│ │      €29.99 One-Time Purchase     │   │
│ └───────────────────────────────────┘   │
│                                         │
│      Tip Jar: [ Offrir un café €1.99 ]  │
└─────────────────────────────────────────┘
```

---

## 4. Feature Differentiation Matrix

| Module / Feature | Free Tier | Premium Tier (OxyBeat Pro) |
| :--- | :--- | :--- |
| **Timers** | Symmetric (4-4-4-4) | Asymmetric & Custom Presets |
| **Audio** | Music Passthrough Overlay | Biofeedback HR Beat Follower |
| **Haptics** | Standard Patterns | Custom Profile Editor |
| **Sensors** | Basic Tracking | Kinematic Chest (IIR) & PPG |
| **Apnea** | - | CO2/O2 Tables & Retention logs |
| **Platforms** | Mobile Apps | Standalone Wear OS / watchOS |
| **Monetization** | Ad-Supported | Subscription / Lifetime / Tip Jar |
