# Box Breathing App Specification
**Version 7.0 — Advanced Apnea & Respiratory Capacity Module**

This document details the expansion of the platform into advanced apnea training (breath-holding). It leverages the existing biometric infrastructure (Chest Tracking & Camera PPG) to provide a data-driven training environment for CO2 tolerance and O2 efficiency.

---

## 1. Static & Dynamic Apnea Logic

Unlike the standard continuous loop, Apnea training operates in **Sets** and **Rounds**.

### 1.1 CO2 Tolerance Tables (Hypercapnia Training)
*   **Goal:** Increase the body's ability to handle high CO2 levels.
*   **Structure:** Fixed Breath-hold duration, **decreasing** recovery (Inhale/Exhale) intervals.
*   **Algorithm:** 
    *   Round 1: 2:00 Hold / 2:00 Rest
    *   Round 2: 2:00 Hold / 1:45 Rest
    *   ... (Rest decreases by a fixed interval, e.g., 15s per round).

### 1.2 O2 Efficiency Tables (Hypoxia Training)
*   **Goal:** Increase the body's efficiency with low oxygen levels.
*   **Structure:** Fixed recovery intervals, **increasing** breath-hold duration.
*   **Algorithm:**
    *   Round 1: 1:00 Hold / 2:00 Rest
    *   Round 2: 1:15 Hold / 2:00 Rest
    *   ... (Hold increases by a fixed interval, e.g., 15s per round).

---

## 2. Safety Interlock & Liability Shield

Due to the risk of shallow water blackout or lightheadedness, the module implements a mandatory software interlock.

### 2.1 Environmental Verification
```kotlin
fun showApneaSafetyWarning(onAgreed: () -> Unit) {
    // UI Dialog with specific triggers:
    // 1. "I am in a dry, safe environment (not in water)."
    // 2. "I am seated or lying down."
    // 3. "I understand the risks of breath-holding."
}
```

---

## 3. Biometric Feedback during Holds

### 3.1 Bradycardia Detection (Mammalian Dive Reflex)
The **Camera PPG** analyzer tracks the physiological drop in heart rate during a hold.
*   **Indicator:** Display "Heart Rate Drop: -15%" during the hold phase.
*   **Grading:** Successful bradycardia detection adds a +15% bonus to the session capacity score.

### 3.2 Involuntary Contraction Tracking
Uses the **Kinematic Chest Tracker** (Accelerometer) to detect diaphragm contractions (the "urge to breathe").
*   **Metric:** Time to first contraction vs. Total hold time.
*   **Feedback:** Provides a "Physical Tolerance" score based on how long the user held after contractions began.

---

## 4. Performance Analytics & History

The system persists apnea-specific metrics:
*   **Max Hold:** The longest hold achieved in a session.
*   **Set Completion:** Percentage of rounds completed in a table.
*   **Total Hypoxic Time:** Cumulative time spent holding breath per week.

---

## 5. Commercial Tiering

| Feature | Tier | Note |
| :--- | :--- | :--- |
| **Intro to Apnea** | Free | 1-round "Max Hold" test. |
| **CO2 / O2 Tables** | Premium | Full custom table generation and progression tracking. |
| **Biometric Contraction Analysis** | Premium | Detailed DSP analysis of accelerometer data during holds. |
