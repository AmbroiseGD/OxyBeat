# Contributing to OxyBeat

Thanks for helping! A few ground rules keep the project healthy.

## Getting started

1. Fork and clone the repository, then open it in Android Studio.
2. Run `./gradlew :app:testDebugUnitTest` before opening a pull request. Detekt currently reports
   many legacy style issues (wildcard imports, line length); just don't add new ones.
3. Keep pull requests focused: one feature or fix per PR, with unit tests for logic changes.

## Project principles

- **Free and local.** No ads, trackers, accounts, paywalls or network calls.
- **Safety first.** Anything touching apnea training, panic detection or health readings must keep
  the existing warnings and must not present estimates as medical facts.
- **Honest signals.** Sensor-derived values need a quality gate. Prefer showing nothing to showing
  a wrong number.

## Good first areas

- Camera PPG quality (`PpgSignalProcessor`) tested on real devices
- Translations (`app/src/main/res/values-*/strings.xml`)
- Accessibility and TalkBack support
- Unit tests for `logic/` classes

## Licensing

By contributing you agree that your contribution is licensed under GPL-3.0-or-later.
Do not add audio, images or fonts unless their license allows redistribution; include the license
text next to the asset.
