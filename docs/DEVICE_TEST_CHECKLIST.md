# Real-Device Test Checklist

Tick every box on **the signed release build**, not the debug build: R8 is enabled for release,
and that is where "works in debug, crashes in release" bugs hide.

**How to run it.** Install a release APK: `./gradlew :app:assembleRelease` (set up `keystore.properties`
first, see [PUBLISHING.md](PUBLISHING.md)), then `adb install -r app/build/outputs/apk/release/app-release.apk`.
Keep `adb logcat *:E` open in a terminal; any `FATAL EXCEPTION` or `ClassNotFoundException` /
`NoSuchMethodException` is a missing R8 keep rule (add it to `app/proguard-rules.pro`).

**Minimum device matrix** (one phone each is fine):

| Slot | Why |
| :--- | :--- |
| Android 8-9 (API 26-28) | `minSdk` is 26; old-API crashes, desugaring, notification channels |
| Android 12-13 (API 31-33) | Bluetooth runtime permissions, notification permission |
| Android 14-16 (API 34+) | Foreground-service types, Health Connect built in |
| Wear OS watch (API 30+) or emulator pair | Watch app and sync |
| Optional: BLE heart-rate strap (Polar/Garmin/Wahoo) | Strap pairing |
| Optional: low-end phone, small screen, tablet | Layout and performance |

Legend: **Expect** is the pass condition. Write the device and result next to anything that fails.

---

## 0. Install and first launch

- [ ] Fresh install (uninstall first). App opens without crash; splash then onboarding. **Expect:** no crash, no "keeps stopping" dialog.
- [ ] Onboarding completes; permission prompts appear only when a feature needs them (not all at once).
- [ ] Kill the app and reopen. **Expect:** onboarding does not repeat; settings persist.
- [ ] Upgrade test: install the previous build, then install over it with `adb install -r`. **Expect:** data (sessions, presets) survives. (Room migrations: if the database version changed, this is the test that matters.)
- [ ] App size and name/icon look right in the launcher; adaptive icon not clipped.

## 1. Core pacer

- [ ] Home → pick Box Breathing → start. **Expect:** pacer animates smoothly; phase labels (inhale/hold/exhale/hold) change on time (check against a stopwatch over 60 s; drift under ~1 s).
- [ ] Pause / resume / stop. **Expect:** timer freezes on pause and continues from the same phase; stop ends the session and opens the summary.
- [ ] Session lengths (1, 5, 10 min). **Expect:** session ends automatically and shows a summary.
- [ ] Settings → Pattern: change box size with the 0.1 s slider; asymmetric mode with individual phases and typing values (0-15). **Expect:** the pacer uses the new timings; invalid text (`abc`, `99`) is ignored without crashing.
- [ ] Presets: create, rename, long-press edit, delete, start from Home. **Expect:** persists after app restart.
- [ ] Cardiac Coherence (5.5/5.5) and the Panic button (4-4-4-4). **Expect:** panic starts immediately with a big countdown; "hide countdown in panic mode" setting works.
- [ ] Start delay (Settings) counts down before the first phase.
- [ ] Rotate the phone mid-session. **Expect:** session continues, no restart, no duplicate sound.

## 2. Screen off, background, interruptions

- [ ] Start a session, press power. **Expect:** audio/haptics keep running; notification "OxyBeat Service" visible; session continues for the full length.
- [ ] Switch to another app for 2 min and come back. **Expect:** session state is correct.
- [ ] Swipe the app out of recents during a session. **Expect:** defined behaviour (service stops or keeps running per design) and no crash or stuck notification afterwards.
- [ ] Incoming call / alarm / other app takes audio focus. **Expect:** pacer audio ducks or pauses and recovers; no crash.
- [ ] Battery saver and "optimize battery" on. **Expect:** session still runs while the screen is off (note any kill).
- [ ] Android 13+: deny the notification permission. **Expect:** the app still works; reminders simply don't show.

## 3. Audio

- [ ] Audio cues on/off; pacer style (Woodblock / Soft Synth / Ocean Wave); pacer volume. **Expect:** each audibly different, volume slider works.
- [ ] Background sound: None, White Noise, Ocean, Rain, Birds, Fire, Clair de Lune. **Expect:** each plays; long-press preview works; ambience swells on inhale and fades on exhale.
- [ ] **Loop seam:** let each ambient loop run past 30 s (listen at the 30 s, 60 s marks with headphones). **Expect:** no click, gap or jump. (The five synthesized loops are mathematically periodic, but the player still needs confirming. Clair de Lune loops after about 5 min.)
- [ ] **Judge the synthesized sounds by ear.** I could only verify them numerically (levels, spectrum, seamless length), never listen. Birds and fire are the most artificial. If you dislike one, swap it using [AUDIO.md](AUDIO.md).
- [ ] **Phone speaker:** play ocean and fire on the loudspeaker. **Expect:** audible and not thin or boomy.
- [ ] Voice guidance (TTS): phase announcements are spoken in the app language. Test one non-English language and one without a TTS voice installed (**Expect:** silent fallback, no crash).
- [ ] Music passthrough: start Spotify, then a session. **Expect:** music keeps playing with the pacer on top; ducking lowers it around cues; it recovers.
- [ ] Bluetooth headphones connect/disconnect mid-session. **Expect:** no crash; audio re-routes.
- [ ] Audio Engine screen and Beat Follower toggle open and work.

## 4. Haptics

- [ ] Vibration cues on; Haptic Profile editor: change inhale/hold/exhale styles and intensity; the Sample buttons vibrate differently. **Expect:** patterns differ per phase during a real session.
- [ ] Device with no vibrator (tablet/emulator): **Expect:** no crash.

## 5. Heart rate and sensors

**Camera PPG (experimental): the riskiest feature.**
- [ ] Settings → Heart rate → Camera PPG → grant the permission → "Test PPG". Cover the **rear camera and flash** with a fingertip, light pressure.
- [ ] **Expect:** BPM appears after about 8-12 s, no value before that. Compare with a chest strap or smartwatch over 5 readings. **Pass:** within about +/-5 bpm. If worse on a device, keep the "experimental" label.
- [ ] Take your finger off / press too hard / wiggle. **Expect:** the value disappears instead of showing nonsense.
- [ ] Phones **without** a flash or with a back camera under the glass. **Expect:** no crash; no reading.
- [ ] Deny the camera permission. **Expect:** a clear explanation, no crash.

**Chest tracking**
- [ ] Settings → Breathing → Phone on Chest; lie down with the phone on your chest and breathe slowly. **Expect:** the movement signal follows your breathing; adherence/grade is plausible, not random.
- [ ] Device without an accelerometer (rare): **Expect:** no crash.

**BLE strap**
- [ ] Settings → External BLE Strap → grant Bluetooth permissions (API 31+: Nearby devices; API 30-: location). **Expect:** scan list shows the strap; pairing connects; live HR (1 Hz) appears in the session.
- [ ] Turn the strap off mid-session. **Expect:** auto-reconnect attempts, no crash, HR shows stale/no data rather than a frozen number.
- [ ] Deny Bluetooth permission. **Expect:** a clear message.

**Health Connect**
- [ ] First use: the permission screen appears; the rationale screen (`HealthRationaleActivity`) opens from the Health Connect settings.
- [ ] Complete a session. **Expect:** a Mindfulness record appears in the Health Connect app; the HR delta in the summary uses real data.
- [ ] Settings → Recalibrate resting HR. **Expect:** updates the baseline, or a "no data" message.
- [ ] Device without Health Connect (API 26-33 without the app): **Expect:** graceful message, no crash.

## 6. Session summary, analytics, gamification

- [ ] After a session: summary shows duration, adherence, HR drop, vagal tone (RMSSD) and OxyScore only when sensors were active. **Expect:** no NaN/Infinity/"null" text; with sensors off the app says so.
- [ ] History: sessions listed, trends render, CSV and PDF export. **Expect:** files open in another app; PDF has the disclaimer line; works with 0, 1 and 100+ sessions.
- [ ] Share card: creates an image and opens the share sheet (tests FileProvider with the new application ID).
- [ ] Quests/streaks: complete a session and check progress, a milestone notification and the Trophy Room. Streak freeze button. Change the device date by +1 day to test streak rollover, then reset it.
- [ ] Weekly report screen opens; the weekly notification channel exists.
- [ ] Respiratory Audit (diagnostic) and its report complete.
- [ ] RF Scanner runs through and saves a resonance frequency.

## 7. Apnea (safety critical)

- [ ] Home → CO2 Tolerance. **Expect:** the safety dialog appears **every time** and **I AGREE & START** stays disabled until all three boxes are ticked; Cancel returns safely.
- [ ] Run a short table (reduce rounds/hold). **Expect:** hold/rest phases correct, contraction counting works, the blackout guard siren triggers, Stop is always reachable.
- [ ] Screen off during a hold. **Expect:** the session continues and the siren/cue is audible.

## 8. Widgets, shortcuts, overlays

- [ ] Add both widgets (OxyBeat Mini, OxyBeat Panic) to the home screen. **Expect:** they render; tapping starts the right action; they survive a reboot and app update.
- [ ] Long-press the app icon: the shortcuts work (Box Breathing, history, settings).
- [ ] Deep links: `adb shell am start -a android.intent.action.VIEW -d "oxybeat://panic"`, then `oxybeat://breathe?pattern=4,4,4,4&name=Test`, `oxybeat://history`, `oxybeat://settings`, `oxybeat://weekly_report`, `oxybeat://stop`.
- [ ] Google Assistant "start box breathing" (App Actions): works or fails gracefully. **Expect:** the shortcut package follows the application ID (generated resource).
- [ ] Floating pacer: Settings → enable overlay → grant "Display over other apps" → the bubble appears over other apps, is draggable, stops cleanly, and the notification disappears. Test with the overlay permission denied.
- [ ] Zen Lamp (bedside mode): landscape, red shift, screen stays on, exit works.
- [ ] Sleep Rescue: starts, auto-fades audio and stops (sleep detection needs Activity Recognition permission; deny it and confirm no crash).

## 9. Reminders and background work (the WorkManager change)

I removed the default WorkManager initializer because the app uses Hilt's on-demand initialization. Verify it:

- [ ] Add a reminder a few minutes ahead. **Expect:** the notification arrives on time (with the screen off, too).
- [ ] `adb shell dumpsys jobscheduler | findstr oxybeat` (or `adb shell dumpsys activity service WorkManager`) shows scheduled jobs for reminders/panic/stress/weekly.
- [ ] Panic detection on: needs notification permission; the worker runs about every 15 min (`adb shell cmd jobscheduler run -f <package> <jobId>` to force one).
- [ ] Reboot the phone. **Expect:** reminders still fire without opening the app first.
- [ ] Do Not Disturb: grant policy access; a session turns DND on and restores it afterwards (including when the session is stopped abnormally).

## 10. Wear OS

Both apps must have the **same package name and the same signing key** (debug builds share the debug key automatically; for release use the same keystore).

- [ ] Install the watch app, grant sensor permissions. **Expect:** HR is displayed on the watch.
- [ ] Phone session starts. **Expect:** the watch mirrors phase and countdown; pattern changes on the phone appear on the watch; pause/stop on the watch controls the phone session.
- [ ] Watch HR streams to the phone during a session (live HR source = Wearable).
- [ ] Watch "Wrist" standalone session works without the phone, is saved, and **syncs to the phone's history** once reconnected (within about 60 s).
- [ ] Phone out of range / Bluetooth off. **Expect:** the watch still runs standalone, no crash.
- [ ] Watch passive sleep detection triggers Sleep Rescue on the phone (if enabled).
- [ ] Remember: the phone only receives watch messages while its service is running.

## 11. Localization and accessibility

- [ ] Switch the system language to each of: Arabic (RTL), Japanese, Hindi, German. Run the main flows. **Expect:** no clipped text, RTL layout mirrors, no raw string keys. Hard-coded English strings are a known gap.
- [ ] Per-app language selector (Android 13+) works.
- [ ] Font scale 200% and display size large: **Expect:** no overlapping or unreachable buttons.
- [ ] TalkBack: the main buttons have labels; the pacer announces phase changes (nice to have).
- [ ] Dark and light themes; edge-to-edge on API 35+ (status/navigation bars not overlapping content).

## 12. Release hygiene

- [ ] `adb logcat` over a full run: no `FATAL EXCEPTION`, no repeated exceptions.
- [ ] Settings → Credits & Legal shows the correct attributions (Laurens Goedhart, CC BY 3.0, GPL notices) and the medical disclaimer; the Support card shows the source link (and a tip link only on non-Play builds).
- [ ] The tip and source links open the right pages; with no browser installed, a Toast appears instead of a crash.
- [ ] Permissions: Settings → Apps → OxyBeat → Permissions lists only what's used; no **Internet** permission (`adb shell dumpsys package <id> | findstr permission`).
- [ ] Cold-start time under about 3 s on your slowest phone; no ANR in `adb shell dumpsys activity exit-info <package>`.
- [ ] 30-minute session on the oldest device: no memory growth or overheating (`adb shell dumpsys meminfo <package>` at the start and end).
- [ ] Uninstall and reinstall: a clean state, no leftovers.

## Automated tests to run first

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest   # needs a connected device or emulator
./gradlew :app:lintRelease
```

Some instrumented tests may need updating after the Pro-gating removal; fix or delete stale ones.
