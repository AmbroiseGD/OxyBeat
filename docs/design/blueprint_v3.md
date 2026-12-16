# Box Breathing App Specification
**Version 3.0 — Advanced Sensors & Paywall Logic**

## 1. Multi-Sensor Systems
* **Camera PPG:** Measures micro-fluctuations in fingertip blood density using camera brightness matrices to calculate pulse rate natively.
* **Dynamic Audio Pitch Warping:** Uses `AVAudioEngine` (iOS) / `AudioTrack` (Android) to subtly bend ambient audio frequencies upward during Inhale phases.

## 2. Commercial Partition Strategy
* **Free Layer:** 4-4-4-4 timer, "Panic Reset" instant override widget, offline private logs.
* **Premium Upgrade ($0.99/mo or $19.99 Lifetime):** Asymmetric timer customization, phone-on-chest IIR filtering, camera PPG, audio pitch modulation.
* **Trigger:** Paywall displays on the 3rd completed session of any rolling calendar week via RevenueCat SDK.