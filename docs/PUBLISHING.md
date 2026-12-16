# Signing and Publishing OxyBeat

Follow the parts in order. Parts 1-4 are needed whatever store you use. Everything here was checked
against Google's current documentation in December 2026, except where marked **(verify)**.

Placeholders: `<id>` is your application ID (`oxybeat.applicationId` in `gradle.properties`, default
`io.github.ambroisegd.oxybeat`).

---

## Part 1: Publish a clean repository (do this BEFORE the first push)

Your first commit (`598308b`, "OxyBeat V0.1") contains the Pixabay MP3s, and `.git` is about 195 MB
because of them. Pushing that history would still redistribute the files. You have no remote and
only 3 commits, so the simplest fix is to publish a fresh single-commit history.

```powershell
cd C:\Users\Kopyleft\AndroidStudioProjects\Breathing

# 1. Commit your current work on master and keep it as a local backup branch (never push this one)
git add -A
git commit -m "Open-source release prep"
git branch backup-full-history

# 2. Create a history-free branch. The index still contains the old files, so empty it first.
git checkout --orphan public-main
git rm -r --cached . -q
git add -A                              # honours .gitignore (.idea, .artifacts, build.log, keystores)
git status --short | Select -First 20   # sanity-check what will be committed
git commit -m "OxyBeat 0.3.0"

# 3. Make it the main branch
git branch -M public-main main
```

Verify the history is clean before you add the remote:

```powershell
git log --oneline                                       # exactly 1 commit
git ls-files | Select-String "mp3|Pixabay|keystore|\.jks|local.properties"   # must print nothing
git rev-list --objects --all | Select-String "mp3"       # prints only if the backup branch still exists
```

Then create the GitHub repository (empty, no README/licence: you already have them) and push **only main**:

```powershell
git remote add origin https://github.com/<your-user>/OxyBeat.git
git push -u origin main
```

Keep `backup-full-history` local. Once you are happy, delete it so the old files really go away:
`git branch -D backup-full-history; git reflog expire --expire=now --all; git gc --prune=now`.
Never push `--all` or `--mirror`.

**Secrets check.** `local.properties` and `keystore.properties` are git-ignored. Run
`git ls-files | Select-String "properties"`: only `gradle.properties` (no secrets) and
`gradle-wrapper.properties` should appear.

### GitHub settings

- Description, website, topics: `android`, `kotlin`, `jetpack-compose`, `wear-os`, `breathing`, `hrv`, `biofeedback`.
- Settings → General → Features: enable Issues; disable Wiki if unused.
- **Sponsors:** profile → Sponsors → set up (needs a Stripe or bank account; takes a few days to approve).
  Until it is approved, the in-app tip link goes to a 404. Alternatives: Ko-fi, Liberapay, Buy Me a Coffee,
  Open Collective. Change `TIP_URL` in `SupportLinks.kt` and the README.
- Add a screenshot or two to the README. Make a `v0.3.0` tag and release (Part 5).

---

## Part 2: Create the release signing key (once, ever)

Android only installs an update when it is signed by the same key as the installed app.
**If you lose this key or its password you can never update the app.**

```powershell
& "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v `
  -keystore C:\Users\Kopyleft\oxybeat-release.jks -alias oxybeat `
  -keyalg RSA -keysize 4096 -validity 10000
```

- Store the `.jks` **outside** the repo (as above) and **back it up in two places** (for example an
  encrypted USB stick and a password manager attachment). Write down the store and key passwords.
- Answer the prompts honestly (name, country); they are visible in the certificate.

Create `keystore.properties` in the repo root. It is git-ignored; never commit it:

```properties
storeFile=C:/Users/Kopyleft/oxybeat-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=oxybeat
keyPassword=YOUR_KEY_PASSWORD
```

`storeFile` may be an absolute path (use forward slashes) or relative to the repo root. Both the
phone and the watch module read this file, so they are signed with the same key. That matters:
the Wear Data Layer only delivers messages between apps with the **same package name and same
signing certificate**.

### Which key will Play use?

When you create the app in Play Console you enrol in **Play App Signing** (mandatory for new apps):

| Option | What it means |
| :--- | :--- |
| **Default (recommended):** Google generates and holds the app signing key; the key you made above is your **upload key** | If you lose the upload key you can request a reset. Downside: the APK you publish on GitHub is signed with *your* key, Play users get Google's key, so a user **cannot update between GitHub and Play builds** (they must uninstall first). |
| Upload your existing key as the app signing key (export with Google's PEPK tool at first upload) | Same signature everywhere (GitHub, Play, sideload). Downside: Google holds a copy of your key forever and the choice cannot be undone. |

Pick one before the first upload. If you only plan one main channel, the default is fine; just tell
GitHub users "choose Play *or* GitHub, don't mix".

---

## Part 3: Final pre-flight

- [ ] Application ID final (cannot change after the first Play upload) and `SupportLinks.kt` URLs correct.
- [ ] `versionCode` / `versionName` bumped in `app/build.gradle.kts` and `wear/build.gradle.kts`
      (`versionCode` must grow with every upload; `versionName` is the human version, for example `0.3.0`).
- [ ] The whole [DEVICE_TEST_CHECKLIST.md](DEVICE_TEST_CHECKLIST.md) passed on the **release** build.
- [ ] `./gradlew :app:testDebugUnitTest :app:lintRelease` is green.
- [ ] Audio credits are correct ([AUDIO.md](AUDIO.md)); the generated loops sound acceptable to you.

---

## Part 4: Build the signed artifacts

```powershell
cd C:\Users\Kopyleft\AndroidStudioProjects\Breathing
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"

# Direct-download APKs (GitHub, sideload)
.\gradlew.bat :app:assembleRelease :wear:assembleRelease
#   app\build\outputs\apk\release\app-release.apk
#   wear\build\outputs\apk\release\wear-release.apk

# Google Play bundles (use the no-external-tip flag; see Part 6)
.\gradlew.bat :app:bundleRelease :wear:bundleRelease "-Poxybeat.externalTipLinks=false"
#   app\build\outputs\bundle\release\app-release.aab
#   wear\build\outputs\bundle\release\wear-release.aab
```

If the output is named `...-release-unsigned.apk`, `keystore.properties` was not found.

Verify the signature and fingerprint (same value for both modules):

```powershell
$bt = "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0"
& "$bt\apksigner.bat" verify --print-certs app\build\outputs\apk\release\app-release.apk
& "$bt\apksigner.bat" verify --print-certs wear\build\outputs\apk\release\wear-release.apk
```

Install and smoke-test the signed APK on a real phone: `adb install -r app\build\outputs\apk\release\app-release.apk`.

Note: the watch release APK is about 55 MB because R8 is off for `wear` (`material-icons-extended` is
not stripped). Enabling `isMinifyEnabled = true` there will shrink it a lot, but test the watch app
carefully afterwards and add keep rules if needed.

---

## Part 5: GitHub Release (easiest channel; do this first)

```powershell
git tag -a v0.3.0 -m "OxyBeat 0.3.0"
git push origin v0.3.0
Get-FileHash app\build\outputs\apk\release\app-release.apk -Algorithm SHA256
Get-FileHash wear\build\outputs\apk\release\wear-release.apk -Algorithm SHA256
```

On GitHub: Releases → Draft a new release → choose tag `v0.3.0` → rename the files to something
clear (`OxyBeat-0.3.0.apk`, `OxyBeat-Wear-0.3.0.apk`) → attach them → paste the SHA-256 hashes and the
signing certificate fingerprint into the notes → write short release notes → Publish.

Put a "not a medical device" line and install instructions in the notes (users must allow installs from
their browser or file manager).

### Android developer verification (new in 2026)

Google now requires apps installed on **certified Android devices** to come from a **verified developer**,
including sideloaded APKs from GitHub. Enforcement started 30 September 2026 in Brazil, Indonesia,
Singapore and Thailand and expands worldwide in 2027. Unverified apps can still be sideloaded, but
through an extra "advanced flow" with warnings.

- If you publish on Google Play you are registered automatically through Play Console.
- If you only distribute outside Play: sign up at the Android Developer Console and either
  - choose **limited distribution** (hobbyists; up to 50 devices; no ID required), or
  - **full distribution** (identity verification) so anyone can install without extra friction.
- Both paths ask you to register your package name together with an APK signed by your release key.

Check the current details at <https://developer.android.com/developer-verification/guides> **(verify)**.

---

## Part 6: Google Play

### 6.1 Account

1. <https://play.google.com/console> → create a developer account (one-time US$25 fee **(verify)**), verify your identity.
2. **Personal vs organization.** A personal account created after 13 Nov 2023 must run a **closed test with at
   least 12 testers opted in continuously for 14 days** and then apply for production access (review takes up
   to about 7 days). An organization account (needs a D-U-N-S number) is exempt.

### 6.2 Create the app

Play Console → Create app: name `OxyBeat`, default language, **App** (not game), **Free**.
Because it is free and open source, there is no ads declaration to make: answer "No, my app does not
contain ads".

### 6.3 Store listing

Required assets: 512x512 icon, 1024x500 feature graphic, 2-8 phone screenshots (add Wear OS screenshots
for the watch). Draft text (edit freely):

> **Short description (80 chars):** Free, open-source breathing pacer with heart-rate biofeedback.
>
> **Full description:** OxyBeat guides your breathing with a visual, audio and haptic pacer. Box breathing,
> cardiac coherence, custom patterns with 0.1 s precision, saved presets, ambient sounds, voice guidance and
> per-phase haptics. Optionally connect a Bluetooth heart-rate strap or a Wear OS watch (or try the
> experimental camera pulse reader) to see how closely you follow the pace, track vagal tone and recovery,
> and find your resonance frequency. Includes streaks and quests, a panic-reset widget, a floating pacer,
> a bedside mode, apnea training tables, Health Connect export and PDF/CSV reports.
> No ads. No accounts. No tracking. Everything stays on your device. Free and open source (GPL-3.0).
>
> OxyBeat is a wellness tool, not a medical device. It does not diagnose or treat any condition. Never
> practise breath-holds in or near water or while driving.

Add your contact email, website (the GitHub repo) and the **privacy policy URL**: use
`https://github.com/<your-user>/OxyBeat/blob/main/PRIVACY.md` (or GitHub Pages).

### 6.4 App content (Policy → App content): every item must be completed

| Item | Answer for OxyBeat |
| :--- | :--- |
| Privacy policy | URL above |
| Ads | No |
| App access | All functionality available without login |
| Content rating | Fill the questionnaire (no violence/etc.): expect "Everyone" or "Teen" |
| Target audience | 18+ or 13+ (not for children; avoid "kids" so no Families policy applies) |
| Data safety | Collects/shares **no** data (nothing leaves the device; there is no INTERNET permission). Read the form carefully: on-device-only processing is not "collection" |
| Health apps declaration | Fitness/wellbeing app; not a medical device; no clinical claims |
| Government / financial / news | No |

### 6.5 Permission and foreground-service declarations

Play will ask you to justify these. Short answers that match the code:

| Permission / service | Justification |
| :--- | :--- |
| `FOREGROUND_SERVICE_MEDIA_PLAYBACK` (`BreathingService`) | Plays breathing pacer audio during a session with the screen off |
| `FOREGROUND_SERVICE_SPECIAL_USE` (`FloatingPacerService`) | Displays a user-started floating breathing pacer over other apps; subtype text required in Console |
| `FOREGROUND_SERVICE_HEALTH` | Session heart-rate monitoring. Remove it if no service actually declares the `health` type (the manifest currently declares only `mediaPlayback` and `specialUse`) **(check before submitting)** |
| `SYSTEM_ALERT_WINDOW` | Floating pacer overlay, user-enabled |
| `BODY_SENSORS` / `BODY_SENSORS_BACKGROUND` | Heart rate for panic detection and sessions. Background sensor access is a sensitive permission; if you cannot justify it, remove it and the background feature |
| `ACTIVITY_RECOGNITION` | Sleep detection / motion |
| `ACCESS_NOTIFICATION_POLICY` | Optional Do Not Disturb during sessions |
| Health Connect (`WRITE_MINDFULNESS`, read HR) | Save sessions as mindfulness records, read resting heart rate. Health Connect requires a published privacy policy and the rationale activity (already included) |
| `BLUETOOTH_SCAN` / `CONNECT` | Pair a heart-rate strap |
| `CAMERA` | Optional fingertip pulse measurement |

Some of these require a short screen recording demonstrating the feature. Record them from the release build.
Also confirm the app and its libraries are compatible with 16 KB memory pages (Play Console shows a warning
if not **(verify)**) and that `targetSdk` meets Play's current minimum (you target 36).

### 6.6 About the tip link on Google Play

Play's payments policy treats an in-app link to external payments carefully. Genuine tips can be allowed
when 100% goes to the creator and the payer gets **no digital benefit**; tax-exempt charity donations are
also exempt. Fees taken by a sponsorship platform make the "100%" test ambiguous, so the safe route is:

- The Play build hides the tip button: build it with `-Poxybeat.externalTipLinks=false` (done in Part 4).
- Put the sponsor link in the **GitHub README and release notes** and in the store listing's website,
  not inside the Play app.

GitHub/F-Droid builds keep the in-app tip button.

### 6.7 Upload and test

1. Testing → **Closed testing** → create track → add testers (email list or a Google Group) → create release →
   upload `app-release.aab` → release notes → roll out.
2. For Wear OS: Setup → Advanced settings → Form factors → add **Wear OS** and upload `wear-release.aab` there
   **(verify the exact menu name; Google moves it)**. If Play complains about a duplicate version code, give the
   watch build a different `versionCode`.
3. Recruit 12+ testers fast: friends, r/AndroidClosedTesting, r/breathwork, tester-swap communities. Ask them to
   install from the opt-in link, **stay opted in for 14 days** and open the app a few times. Testers who leave
   restart the count.
4. After 14 days: Dashboard → **Apply for production access**. Answer the questions (how you tested, what you
   changed from feedback).
5. When approved: Production → create release → upload the same or a newer AAB → roll out (start with 20%
   if you want a safety margin).

After the first upload, check **Pre-launch report** and **Android vitals** in Play Console for crashes on devices
you do not own.

---

## Part 7: Other channels (optional)

- **IzzyOnDroid:** a popular F-Droid-compatible repository that pulls signed APKs from your GitHub releases and
  accepts apps that use Google Play Services (flagged with an anti-feature). Needs a short metadata request.
  See <https://apt.izzysoft.de/fdroid/> **(verify requirements)**. Lowest effort after GitHub.
- **F-Droid (official):** builds from source and signs with its own key. The app depends on
  `play-services-wearable` and `play-services-location`, which F-Droid labels "NonFreeDep". You can accept the label
  or make those features optional via a build flavor. Considerably more work.
- **Amazon Appstore, Samsung Galaxy Store, Huawei:** not needed at the start.

---

## Part 8: Every later release

1. Fix/merge; update `CHANGELOG`/release notes.
2. Bump `versionCode` and `versionName` in **both** `app/build.gradle.kts` and `wear/build.gradle.kts`.
3. Run the unit tests and the device checklist (at least sections 0-3 and anything you touched).
4. Build (Part 4), verify signatures, tag, push the tag, publish the GitHub release.
5. Upload the AAB(s) to Play: closed/internal first if the change is risky, then production.
6. Watch GitHub issues and Android vitals for a few days.

## If something goes wrong

| Problem | Fix |
| :--- | :--- |
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` on a phone | The installed copy has a different signature (debug vs release, or Play vs GitHub). Uninstall first. |
| Crash only in the release build | R8 removed something. Read `adb logcat`, add a `-keep` rule in `app/proguard-rules.pro`. |
| Watch and phone do not talk | Different package name or signing key, or the phone service is not running. Check the fingerprints from Part 4. |
| Play rejects the upload: "version code already used" | Increase `versionCode`. |
| Play rejects a permission | Complete the declaration form (6.5) or remove the permission and its feature. |
| Lost the keystore | If you use Play App Signing, request an upload-key reset in Play Console. For GitHub/sideload builds you cannot update existing installs. |
