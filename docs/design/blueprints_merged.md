# OxyBeat / Box Breathing: Merged Master Blueprints
*Consolidated Version History (v1.0 - v15.0)*

---

## 1. Early Foundations (v1.0 - v5.0)

### 1.1 Architecture & Core Logic
- **Pacer Engine:** Polymorphic timing loop using Kotlin/Compose `LaunchedEffect` and Swift/SwiftUI `delay`.
- **Phase Definitions:** INHALE, HOLD_IN, EXHALE, HOLD_OUT.
- **Biometric DSP:** Accelerometer-based chest tracking using IIR filtration ($gravity\_z = (\alpha \times gravity\_z) + ((1.0 - \alpha) \times raw\_z)$).

### 1.2 Multi-Sensor Strategy
- **Camera PPG:** Micro-fluctuation analysis of fingertip blood density for native pulse detection.
- **Wearable Sync:** Dual-path integration with Apple HealthKit and Google Health Connect for live HR streaming and post-session delta analysis.

### 1.3 Tactile Pacing (Wrist Haptics)
- Hands-free guidance using distinct haptic patterns:
    - **Inhale:** Upward swipe / directionUp.
    - **Exhale:** Downward swipe / directionDown.
    - **Hold:** Click / short pulse.

---

## 2. Advanced Systems (v6.0 - v10.0)

### 2.1 Environmental Controls (DND)
- Automated "Focus Mode" triggers.
- Android: `NotificationManager.INTERRUPTION_FILTER_NONE`.
- iOS: `AVAudioSession` mix-with-others passthrough logic.

### 2.2 Panic & Stress Detection
- Background routine monitoring for high-pulse/low-motion anomalies.
- Heuristic: `recent_avg_hr > (base_resting_hr * 1.45)` while motionless.

### 2.3 Apnea & Respiratory Capacity
- **CO2 Tables:** Fixed holds, decreasing rest.
- **O2 Tables:** Increasing holds, fixed rest.
- **Safety Interlock:** Mandatory environmental verification (dry/seated) before high-risk sessions.

### 2.4 UI/UX Architecture & Scene Proposals
- **Home:** Pattern selection (Box, Coherence, Apnea) and streak tracking.
- **Session:** Central polygon pacer, live HR/Adherence display, and DND status.
- **Setup & Summary:** IIR filter calibration, gravity stability, and post-session HR drop delta/Apnea PB cards.
- **Audio & Haptic Profile Editors:** Background music detection (Spotify/YT) and per-phase tactile settings (Crescendo, Ticks, Waves).

---

## 3. The OxyBeat Era (v11.0 - v15.0)

### 3.1 Brand Identity: "The Resonant Pulse"
- **Visuals:** Outer Ring (Box), Inner Waveform (Cardiac), Biometric Node (O2).
- **Colors:** Deep Slate (#0f172a), Oxygen Cyan (#38bdf8), Bio Violet (#818cf8), Pulse Emerald (#34d399).

### 3.2 Resonance Frequency (RF) Scanner
- Automated 2-minute calibration to find the user's optimal breaths-per-minute (typically 4.5 - 6.5 bpm).
- **Mechanism:** Steps respiration from 7.0 to 4.0 bpm in 0.5 bpm increments every 20 seconds.
- Measures maximum cardiac coherence (peak-to-trough amplitude) across the sweep.

### 3.3 Audio & Biometric DSP
#### External Music Passthrough
- **iOS:** `try session.setCategory(.ambient, options: [.mixWithOthers])`
- **Android:** `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK` with sonification attributes.

#### HR Smoothing Filter
- Exponential moving average (EMA) to prevent pacer jitter:
  $$ \text{target\_bpm} = (\alpha \times \text{latest\_hr}) + ((1.0 - \alpha) \times \text{current\_playback\_bpm}) $$
- **Optimization:** Recommended $\alpha = 0.15$ for optimal stability during biofeedback loops.

### 3.5 Sleep Rescue & Recovery (v16.0)
- **Auto-Sleep Detection:** Integrated Google Play Sleep API and Wear OS Passive Monitoring.
- **Dynamic Fading:** Logarithmic audio fade-out once sleep confidence exceeds 80%.
- **Session Auto-Termination:** Automatic cleanup of foreground services to preserve battery post-sleep.

### 3.6 Pro Intelligence & Social Growth (v17.0+)
- **Biometric Mentor:** AI engine that analyzes 7-day Vagal Tone trends to provide personalized daily practice recommendations (Recovery vs. Growth).
- **OxyScore & Vagal Tone:** Proprietary resilience metric (1-100) combining adherence, HR drop, and $ln(RMSSD)$ (Heart Rate Variability).
- **Voice Mastery:**
  - **App Actions:** Direct "Hey Google" integration for hands-free session starts.
  - **Smart Ducking:** TTS phase announcements with automatic background music attenuation.
- **Dynamic Audio 2.0:** Immersive volume "swelling" where background ambience (Ocean/Rain) breathes in sync with the user's pacer phases.
- **Production Sync:**
  - **Health Connect:** Automated writing of `MindfulnessSessionRecord` for ecosystem-wide credit.
  - **Data Portability:** High-fidelity CSV export of biometric history for Pro users.
- **Social Identity:** Branded result cards for session sharing on Instagram/Social media.

### 3.7 Advanced Ecosystem Roadmap
- **Phase 1 (Mobile/Watch):** iOS, Android, Wear OS, BLE Straps.
- **Phase 2 (Desktop/OS):** macOS Menu Bar Pacer, Widgets & Shortcuts (Siri Intents / Jetpack Glance).
- **Phase 3 (Spatial Side Quest):** Real-time HRV-responsive 360° atmospheres for Meta Quest 3 and Apple Vision Pro.

### 3.8 Future Vision: The "Zen companion" (v18.0+)
- **Bedside Mode (The Zen Lamp):** A specialized landscape UI for nightstand use.
    - Features a giant, dimmable pulsing ring and a low-light clock.
    - Designed to guide the user to sleep with zero eye strain.
- **Resilience Quests (Multi-Day Programs):** Moving from one-off sessions to structured biometric journeys.
    - *Deep Sleep Quest:* 10 nights of progressive recovery.
    - *Athlete Capacity Quest:* 7 days of increasing CO2 tolerance.
- **The Trophy Room (Gamified Resilience):** A digital "awards shelf" to maintain long-term motivation.
    - Unlock badges like "Resilience Legend" (10 mins at 100% match) or "Lunar Cycle" (30-day streak).
    - Gamifies the difficult biological process of nervous system regulation.
- **Floating Pacer (The Overlay Companion):** A persistent, transparent circular pacer that floats over other apps.
    - Practise Box Breathing while reading news, checking emails, or working.
    - Lowers the "barrier to practice" by making it a background companion activity.
- **Follow My Breath** (Social Breathing):** A live-streaming feature where users can share their pacer with friends or the public.
    - Encourages social accountability and community engagement.
    - Users can join "Breath Circles" for group sessions, enhancing motivation and adherence.
- **Study my breathing:** A feature that allows users to analyze their breathing patterns and receive personalized insights.
- **How do I breathe?:** A diagnostic tool that provides feedback on breathing efficiency and technique, helping users improve their practice.
---

## 4. Marketing & Go-To-Market (GTM) Strategy

### 4.1 Market Positioning Hooks
- **Hook 1 (Audio Overlay):** "OxyBeat — Breathe to your own soundtrack. The first biometric breathwork pacer that overlays directly on Spotify & Deezer."
- **Hook 2 (Biofeedback):** "Music that breathes with you. Watch and feel the beat pacer slow down in real-time as your heart rate drops."
- **Hook 3 (Blind Mode):** "Close your eyes. Fully customizable per-phase haptics guide your inhale, hold, and exhale without eye strain."

### 4.2 Screenshot & Creative Assets
- **Hero USP:** Device running OxyBeat over Spotify with floating pacer controls.
- **Biometrics:** Live HR drop graph synced to dynamic follower pulse.
- **Kinematic Setup:** Phone on chest visualizing real-time respiratory signal curve.

### 4.3 Short-Form Video Strategy (TikTok/Reels)
- **Concept:** Contrasting boring "rainforest sound" apps with OxyBeat overlaying Lo-fi beats from Spotify.
- **Call to Action:** "Breathe to YOUR music. Download OxyBeat free on iOS and Android."

---

## 5. Final Monetization Matrix

| Module / Feature | Free Tier | Ad-Unlocked / OxyBeat Pro |
| :--- | :--- | :--- |
| **Pacing** | Symmetric Timers (1s steps) | Asymmetric / 0.1s Precision |
| **Audio** | Music Passthrough Overlay | Adaptive Bio-Beat Follower |
| **Haptics** | Standard Patterns | Custom Profile Editor |
| **Sensors** | Basic Logs | Chest Tracking / Camera PPG |
| **Wearables** | - | 1Hz Live Stream (Watch/Chest) |
| **Advanced** | Panic Reset Widget | RF Scanner / Sleep Rescue |
| **Monetization** | Ad-Supported (Pro Today Pass) | $4.99/mo or Tip Jar |

*Note: Ad requirements scale dynamically by region (eCPM) and **Seasonality** (Christmas peaks vs. Q1 dips) to ensure global economic parity.*

---
*End of Merged Specification*
