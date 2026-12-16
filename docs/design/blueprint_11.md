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

$$
ext{target\_bpm} = lpha \cdot ext{latest\_hr} + (1.0 - lpha) \cdot
ext{current\_playback\_bpm} \quad ( lpha = 0.15)
$$

---
## 3. Go-To-Market (GTM) & Positioning
OxyBeat Master Repository — Raw Markdown Version History Page 2 / 3
### Key Messaging Hooks:
1. *"OxyBeat — Breathe to your own soundtrack. The first biometric breathwork pacer that overlays
   directly on Spotify & Deezer."*
2. *"Music that breathes with you. Watch and feel the beat pacer slow down in real-time as your
   heart rate drops."*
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