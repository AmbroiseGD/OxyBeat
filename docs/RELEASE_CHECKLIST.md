# Release Checklist (what's left to do)

Detailed guides: [DEVICE_TEST_CHECKLIST.md](DEVICE_TEST_CHECKLIST.md) (what to test and expect),
[PUBLISHING.md](PUBLISHING.md) (git, signing, GitHub, Google Play), [AUDIO.md](AUDIO.md) (audio licenses).

Everything in the code that could be done without your accounts, devices or decisions is done
(see "Already done" at the bottom). This is the remaining work, in order.

## 1. Decide your identity (30 min)

- [ ] **GitHub username / repo name.** Links currently assume `github.com/AmbroiseGD/OxyBeat`.
      Fix them if different in: `app/src/main/java/com/example/breathing/ui/SupportLinks.kt`,
      `README.md`, `PRIVACY.md`.
- [ ] **Tip link.** `SupportLinks.TIP_URL` points to GitHub Sponsors. Enable
      [GitHub Sponsors](https://github.com/sponsors) or swap in Ko-fi / Liberapay / Open Collective.
- [ ] **Application ID.** `oxybeat.applicationId` in `gradle.properties` is
      `io.github.ambroisegd.oxybeat`. Pick the final one now: **it can never change after the first
      Google Play upload.** The phone and watch apps must keep the same ID.
- [ ] **Contact email** for the Play listing and `PRIVACY.md` (the file uses the issue tracker).

## 2. Repository hygiene (30 min)

- [ ] Your working tree has many uncommitted changes. Review `git status`, then commit.
- [ ] Stop tracking files that are now git-ignored:
      `git rm -r --cached .artifacts .idea build.log`
- [ ] Decide what to do with `docs/design/` (old blueprints, some mention monetization plans).
      Keep as history, or delete the folder.
- [ ] Search history for secrets before pushing: `git log -p | findstr /i "password secret api_key"`
      (I found none in the current tree).
- [ ] Create the GitHub repo, push, add topics (`android`, `breathing`, `hrv`, `wear-os`,
      `biofeedback`), a short description and a screenshot or two in the README.
- [ ] Add issue templates (bug report with device + Android version; feature request).

## 3. Audio licensing (DONE in code, two manual steps left)

- Pixabay MP3s are removed from the working tree and replaced by synthesized loops
  (`tools/generate_ambience.py`, GPL). Originals are backed up **outside** the repo in
  `C:\Users\Kopyleft\OxyBeat-original-audio\`. Do not put them back.
- Clair de Lune: attribution corrected (recording by Laurens Goedhart, CC BY 3.0; composition public domain).
- [ ] **Listen** to the five synthesized loops (I could only verify them numerically). Swap any you dislike
      using [AUDIO.md](AUDIO.md).
- [ ] **Publish a clean git history**: the old Pixabay files are still inside commit `598308b`. See
      [PUBLISHING.md](PUBLISHING.md) Part 1.

## 4. Test on real devices (the biggest unknown)

I could compile and unit-test, but not run the app on hardware.

- [ ] **Release build smoke test.** R8 is now enabled. Install `app-release` and exercise every
      screen, both widgets, the floating pacer, reminders, panic detection, Assistant shortcuts,
      PDF/CSV export and share cards. If anything crashes only in release, add keep rules to
      `app/proguard-rules.pro`.
- [ ] **WorkManager.** I removed the default WorkManager initializer from the manifest (lint
      flagged that the app uses on-demand initialization with Hilt). Confirm reminders and
      panic detection still fire.
- [ ] **Camera PPG.** I replaced the algorithm (detrending, smoothing, peak detection with a
      refractory period, regularity check, 8 s minimum window; unit-tested on synthetic signals).
      Compare against a chest strap or smartwatch on at least 3 phones, with the flash on. If it
      still disagrees by more than about 5 bpm, keep the "experimental" label or hide it.
- [ ] **Wear OS pairing.** The watch app previously had a different application ID from the phone,
      which prevents Data Layer messages from being delivered. They now share one ID. Test
      phone to watch pattern sync, session mirroring and the standalone sync on a real watch or
      emulator pair. Both builds must be signed with the same key.
- [ ] BLE heart-rate strap (Polar/Garmin/Wahoo), Health Connect read/write, Do Not Disturb.
- [ ] Run the instrumented tests: `./gradlew :app:connectedDebugAndroidTest`.
- [ ] Run `./gradlew :app:lintRelease`. `:app:detekt` currently fails with about 470 legacy style
      issues (mostly wildcard imports and line length). Either fix them, generate a baseline
      (`./gradlew :app:detektBaseline`) so only new issues fail, or relax `config/detekt/detekt.yml`.

## 5. Signing

```powershell
keytool -genkeypair -v -keystore oxybeat-release.jks -alias oxybeat -keyalg RSA -keysize 4096 -validity 10000
```

Create `keystore.properties` in the repo root (git-ignored):

```properties
storeFile=oxybeat-release.jks
storePassword=...
keyAlias=oxybeat
keyPassword=...
```

- [ ] Back up the `.jks` and passwords somewhere safe. Losing them means you can't update the app.
- [ ] Build: `./gradlew :app:assembleRelease` (APK) or `:app:bundleRelease` (Play AAB).
- [ ] Wear module has no signing/minify config yet; add the same signing block before shipping it.

## 6. Distribution

**GitHub Releases (easiest, do first):** tag `v0.3.0`, attach the signed APK and SHA-256.

**F-Droid:** requires fully free dependencies. The app uses Google Play Services
(`play-services-wearable`, `play-services-location`), which F-Droid flags as a non-free
dependency. Either accept the anti-feature label or make those optional.

**Google Play:**

- [ ] Developer account (one-time US$25). New personal accounts may need a closed test with a
      minimum number of testers for a set number of days before production. Check the current
      rule in Play Console.
- [ ] **Tips.** Play only allows external tip links in narrow cases (no digital benefit, 100% to the
      creator), so build the Play version with `-Poxybeat.externalTipLinks=false` to hide the tip button
      (the source-code link stays) and put the sponsor link in the README and store website instead.
      Details: PUBLISHING.md 6.6.
- [ ] **Data safety form:** no data collected or shared (no INTERNET permission; verified in
      the merged manifest).
- [ ] **Permission declarations** you will have to justify: `FOREGROUND_SERVICE_HEALTH`,
      `FOREGROUND_SERVICE_SPECIAL_USE` (floating pacer), `SYSTEM_ALERT_WINDOW`,
      `BODY_SENSORS_BACKGROUND`, Health Connect, Bluetooth. Remove any you don't truly need
      (I already removed the unused `BLUETOOTH_ADVERTISE`).
- [ ] Health apps declaration, content rating, privacy-policy URL (host `PRIVACY.md` via GitHub
      Pages or the raw GitHub URL), target audience (not for children).
- [ ] Store listing: icon, feature graphic, 4+ phone screenshots, short and long description
      that include the "not a medical device" disclaimer.
- [ ] Wear OS: upload the watch AAB to the same listing's Wear OS form factor.

## 7. After launch

- [ ] Announce: r/breathwork, r/HRV, r/freediving, r/WearOS, r/androidapps, r/opensource, XDA.
- [ ] Triage issues weekly; label `good first issue`.
- [ ] Consider adding crash-free reporting only if it can stay opt-in and offline (e.g. a
      "share crash log" button); don't compromise the "no tracking" promise.
- [ ] Revisit open TODOs in `IMPLEMENTATION_STATUS.md` (friend sync, live sharing).

## Known leftovers (not blocking)

- Unused string resources for the old Pro/ads dialogs remain in all `values-*/strings.xml`
  (`dashboard_upgrade_*`, `dashboard_ads_*`, `settings_pro_*`, ...). Remove with
  Android Studio: Refactor, Remove Unused Resources.
- The Kotlin namespace is still `com.example.breathing` (only the application ID changed).
  Renaming the package is purely cosmetic; do it in Android Studio if you want.
- `scripts/pre_deploy_check.py` and `baselineprofile/` were not reviewed or run.
- Many UI strings are hard-coded English rather than translated resources.

## Already done in code

- Removed the fake ad/market monetization, the Pro gating, the debug "unlock Pro" buttons and the
  watch Pro sync; all features are unlocked.
- Replaced the fake "tip" buttons (which showed prices and did nothing) with real links.
- Rewrote camera pulse detection (`PpgSignalProcessor`) with unit tests; labelled it experimental.
- Release builds: R8 + resource shrinking, signing via `keystore.properties`, ProGuard rules.
- Application ID is configurable and shared with the watch app; FileProvider authority and
  Assistant shortcuts follow it.
- Fixed WorkManager initialization (Hilt on-demand), a stale unit test, and moved the design docs
  out of the APK.
- Replaced the Pixabay ambient sounds with synthesized loops (`tools/generate_ambience.py`), fixed the
  Clair de Lune attribution, added `docs/AUDIO.md`. APK size 77 MB to 20 MB.
- Added `LICENSE` (GPL-3.0), `README.md`, `PRIVACY.md`, `CONTRIBUTING.md`.
