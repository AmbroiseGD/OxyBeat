# Box Breathing App Specification
**Version 4.0 — Unified Wearable Integration**

## 1. System Integration Strategy
Instead of writing custom Bluetooth code for every hardware vendor, the app syncs with native OS health engines (**Apple HealthKit** & **Google Health Connect**).

## 2. Live Streams vs. Asynchronous Deltas
* **Live Streaming Mode (Apple Watch / Galaxy Watch):** Continuous real-time pulse updates during sessions.
* **Delta Sync Mode (Garmin / Fitbit / Oura Ring):** Reads pulse parameters over the session timestamp window 30s after completion to calculate the heart rate drop delta.
* **Biometric Grading Modifier:** Confirmed pulse drops add a +10% bonus modifier to the adherence score.

```swift
import HealthKit

class LiveHeartRateTracker {
    private let healthStore = HKHealthStore()
    
    func startLiveHeartRateQuery(onSampleReceived: @escaping (Double) -> Void) {
        guard let quantityType = HKQuantityType.quantityType(forIdentifier: .heartRate) else { return }
        let query = HKAnchoredObjectQuery(type: quantityType, predicate: nil, anchor: nil, limit: HKObjectQueryNoLimit) { _, _, _, _, _ in }
        
        query.updateHandler = { _, samples, _, _, _ in
            guard let quantitySamples = samples as? [HKQuantitySample], let recent = quantitySamples.last else { return }
            let bpm = recent.quantity.doubleValue(for: HKUnit(from: "count/min"))
            DispatchQueue.main.async { onSampleReceived(bpm) }
        }
        healthStore.execute(query)
    }
}
````
