# OxyBeat

**A free, open-source breathing pacer with biometric feedback for Android and Wear OS.**

<p align="center">
  <img src="docs/screenshots/01-home.png" width="22%" alt="Home dashboard">
  <img src="docs/screenshots/02-practice.png" width="22%" alt="Breathing patterns">
  <img src="docs/screenshots/03-session.png" width="22%" alt="Live breathing session">
  <img src="docs/screenshots/04-settings.png" width="22%" alt="Settings">
</p>

OxyBeat guides your breathing with a visual, audio and haptic pacer, and can use your heart rate
and chest movement to show how well you are following it. Everything runs on your device.
There are no accounts, no ads, no tracking and no paywall: every feature is unlocked for everyone.

> OxyBeat is a wellness tool, **not a medical device**. It does not diagnose, treat or prevent any
> condition. Talk to a physician before starting intense breathwork. Never practise breath-holds
> (apnea training) in or near water, while driving, or alone in a situation where fainting could
> hurt you.

## Features

- Box, asymmetric and custom breathing patterns with 0.1 s precision, plus saved presets
- Visual pacer, audio cues, text-to-speech guidance, ambient sounds and per-phase haptic patterns
- Heart rate from a Bluetooth LE strap, a Wear OS watch, or the phone camera (experimental)
- Chest-movement tracking with the phone's accelerometer
- Resonance-frequency scanner, breathing grading and vagal-tone (RMSSD) trends
- Apnea training tables (CO2 / O2) with a safety interlock
- Panic reset widget, floating overlay pacer, bedside "Zen lamp" mode and sleep rescue
- Quests, streaks, badges, weekly report and PDF / CSV export
- Health Connect integration (mindfulness sessions, resting heart rate)
- Wear OS companion app for standalone wrist practice and phone-session mirroring
- 12 languages

## Support the project

OxyBeat is free forever. If it helps you, you can leave an optional tip from
**Settings → Support OxyBeat** or at <https://github.com/sponsors/AmbroiseGD>.
Tips fund development time and testing devices; they unlock nothing.

## Build from source

Requirements: Android Studio (current stable) or a JDK 17+, and the Android SDK.

```bash
git clone https://github.com/AmbroiseGD/OxyBeat.git
cd OxyBeat
./gradlew :app:assembleDebug          # phone app
./gradlew :wear:assembleDebug         # Wear OS app
./gradlew :app:testDebugUnitTest      # unit tests
./gradlew :app:detekt                 # static analysis (reports existing style issues, see checklist)
```

Release builds are minified with R8 and signed with a `keystore.properties` file that is **not**
committed. See [docs/RELEASE_CHECKLIST.md](docs/RELEASE_CHECKLIST.md).

The phone and Wear apps share one application ID (`oxybeat.applicationId` in `gradle.properties`),
which the Wear Data Layer requires.

## Project layout

| Path | Contents |
| :--- | :--- |
| `app/` | Phone app (Kotlin, Jetpack Compose, Hilt, Room, WorkManager, CameraX, Glance) |
| `wear/` | Wear OS companion app |
| `baselineprofile/` | Baseline-profile generator |
| `config/detekt/` | Static-analysis rules |
| `docs/` | Release checklist and historical design notes (`docs/design/`) |

## Privacy

OxyBeat declares no internet permission and sends nothing off your device.
See [PRIVACY.md](PRIVACY.md).

## Contributing

Issues and pull requests are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

The source code is licensed under the [GNU General Public License v3.0](LICENSE) or later.

Bundled audio is **not** all covered by the GPL (see [docs/AUDIO.md](docs/AUDIO.md)):

- Ambient loops (`white_noise`, `ocean_waves`, `gentle_rain`, `birds`, `fire_wind`) are synthesized
  by [`tools/generate_ambience.py`](tools/generate_ambience.py) and are GPL-3.0-or-later.
- *Clair de Lune*: composition by Debussy (public domain); the recording by Laurens Goedhart (2011)
  is licensed CC BY 3.0 via Wikimedia Commons and keeps that license.
