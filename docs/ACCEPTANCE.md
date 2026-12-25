# Acceptance gate for `my-clinic-android`, design v1

Status: design, not code. Owner: gate agent. Repo owner: build lead. Nothing here is committed yet.

First line of anything this gate publishes, always: **emulator evidence, not a real device.**

## 0. What this is

One workflow, `.github/workflows/acceptance.yml`, that builds the app, runs its tests, then boots an Android emulator, installs the APK, and drives five paths with real taps. It fails the build when any path does not open on the first tap, and it names the cause: no `startActivity` fired, or the activity refused.

It also answers the only question that matters before a build reaches Eslam: **did a finger on the glass open the screen, and is there a screenshot plus an ActivityTaskManager line that says so.**

A green unit suite is not a pass. A log line the app wrote about itself is not evidence. The gate reads everything from outside the app: logcat (unfiltered), the events buffer, `dumpsys activity`, the accessibility tree, and a screenshot taken at the touch.

## 1. Hard rules the gate enforces

1. No `|| true` on anything under test. A step under test that exits non-zero fails the job.
2. Every claim in `results/summary.md` carries three things: the commit sha, the check id, and the evidence path. A claim without all three is deleted, not softened.
3. Anything the gate could not drive is written as `NOT-TESTED`, and `NOT-TESTED` is not green.
4. Two failure classes, never mixed:
   - `APP_FAIL`: the app did the wrong thing.
   - `ENV_FAIL`: the runner, emulator, emulator backend, or seed did the wrong thing.
   The lead needs this split to know whether to fix code or harness. Both classes make the job red.
5. The test APK must never be able to reach the production Firebase project `clinic-app-8a117`. Checked on the built bytes, not on intent (C4).
6. Public repo: free runner minutes, and **no secret may ever be committed**. There is nothing for the gate to hold as a secret. The demo project id, the test email and the test password are literals in the repo and are worthless on purpose. If a workflow ever needs a token, it uses `GITHUB_TOKEN` with `permissions:` scoped per job, never a stored secret, and never a real credential.
7. The driver is deterministic. No language model anywhere in the run.

## 2. CI shape

Single workflow, two jobs.

**Job `build`** (no emulator, ~4 min)
- `runs-on: ubuntu-latest` (pinned as asked; record `lsb_release -ds` and the image version into the summary, since the alias moves)
- `actions/checkout@v4`
- `actions/setup-java@v5`, temurin **21**, for Gradle (AGP needs 17/21; 25 is not a Gradle target)
- `gradle/actions/setup-gradle@v4` for the cache
- steps C0 to C4, then upload the gate APK as an artifact

**Job `device`** (`needs: build`, ~12 min, `timeout-minutes: 75`)
- same runner, plus `actions/setup-java@v5` with `id: jdk25`, temurin **25**, used only by `firebase emulators` (the handoff found older JDKs refuse; Gradle stays on 21 through `JAVA_HOME`)
- `actions/setup-node@v4` node 22, then `npm i -g firebase-tools`
- KVM enable (udev rule from the handoff), disk reclaim (`/usr/share/dotnet`, the NDK, ghc, boost, CodeQL) before anything else
- `reactivecircus/android-emulator-runner@v2` with: `api-level: 34`, `target: google_apis`, `arch: x86_64`, `profile: pixel_5`, `ram-size: 2048M`, `emulator-boot-timeout: 900`, `disable-animations: false`, options `-no-window -gpu swiftshader_indirect -noaudio -no-boot-anim -no-snapshot -wipe-data -no-metrics -partition-size 2048 -camera-back none -camera-front none`
- inside its `script:`, in this order: start Firebase emulators (auth 9199, firestore 8181, project `demo-clinic`, `singleProjectMode`) and poll for `All emulators ready`; seed; install; then the driver
- publish steps run `if: always()`: commit `results/` into the repo and upload `gate-out/` as an artifact

`pixel_5` is not cosmetic. The default 320x640 profile produced false RTL results on the last harness.

Two runs writing `results/` at once fight over the push. The workflow uses `concurrency: group: acceptance-${{ github.ref }}, cancel-in-progress: true`.

## 3. Checks and the PASS/FAIL line

Every check prints exactly one line, in this shape, so the job log is readable through a browser:

```
GATE C08 patient_row_to_file PASS  opened on first tap in 640 ms  evidence gate-out/C08/
GATE C11 reports_tab FAIL  silent click: no ActivityTaskManager START, tree unchanged  evidence gate-out/C11/
```

| id | check | where | required |
|---|---|---|---|
| C0 | repo hygiene: no secret-shaped files, no `google-services.json` for the real project, no keystore committed | build | yes |
| C1 | compile: `./gradlew :app:assembleGateDebug` produces an APK | build | yes |
| C2 | unit tests: `:app:testGateDebugUnitTest`, one PASS/FAIL line per test class plus a total | build | yes |
| C3 | static harness suite (source scans, §3.1) | build | yes |
| C4 | test-build isolation: gate APK does not contain `clinic-app-8a117`, does contain `demo-clinic` | build | yes |
| C5 | emulator booted (`sys.boot_completed=1`, `/dev/kvm` present) | device | yes |
| C6 | install, and the installed APK md5 equals the artifact md5 from `build` | device | yes |
| C7 | sign-in to the emulator backend reaches the app shell | device | yes |
| C8 | launcher icon to first screen | device | yes |
| C9 | patient row to patient file | device | yes |
| C10 | حجز جديد opens the booking form | device | yes |
| C11 | التقارير opens reports | device | yes |
| C12 | biometric lock: tap under the lock requests biometrics, then opens the requested screen with no second tap | device | yes |
| C13 | C8 to C12 again after force-stop and relaunch (round 2) | device | yes |
| C14 | no `am_crash` and no `am_anr` for our package anywhere in the run | device | yes |
| C15 | evidence completeness: every required check has a `verdict.json` and its screenshots on disk | device | yes |
| C16 | summary written with commit, md5, runner image, emulator profile | device | yes |

C13 exists because the failure Eslam actually hit was "works once, dead on the second tap". One round is not enough to catch it.

### 3.1 The static harness suite (C3)

Source scans, no emulator, seconds. Each is its own PASS/FAIL line. These carry the requirements that cannot be seen on screen:

- `refuse()` is the only refusal path: any `return` inside a permission handler without `refuse(` fails (REQUIREMENTS 4).
- no non-constant `static` field in the identity or permission files (REQUIREMENTS 7).
- notification text is not built from any patient field: the strings used for `bookings` / `payments` channels contain no interpolation of name, amount, or phone (REQUIREMENTS 10, SPEC 12).
- `useEmulator(` appears only in the gate source set (never in `main`), so a shipped APK cannot talk to a local backend.
- `targetSdk` equals the pinned value in `gradle/libs.versions.toml`; one version per library.
- no raw `Thread`, no hand-written scheduler, no plain `SharedPreferences` holding a token (SPEC 13).
- every `Activity` declared in the manifest is reachable from a declared path or a nav graph node, and every nav graph destination exists (SPEC rule 8: no button to a screen that does not exist).

A scan that finds nothing prints PASS with the count of files scanned, so "0 findings" is never confused with "did not run".

## 4. The paths are data, not code

`gate/paths.json` declares what to tap and what must appear. The driver (`gate/drive.py`) knows how to tap, not what a clinic screen is. The lead adds a path without touching the driver; I add a path without touching the app.

```json
{
  "applicationId": "UNSET",
  "launcherLabel": "My clinic",
  "launcherActivity": null,
  "signIn": {"email": "test@clinic.test", "password": "test1234"},
  "paths": [
    {
      "id": "C08", "name": "icon_to_first_screen", "kind": "launcher_icon",
      "expect": {"all": ["الرئيسية"], "forbid": ["مش مسموح", "مفيش صلاحية"]},
      "separateActivity": false, "timeoutMs": 20000
    },
    {
      "id": "C09", "name": "patient_row_to_file", "kind": "tap",
      "pre": ["tab:المرضى"], "tap": "أحمد تجريبي", "pick": "first",
      "expect": {"all": ["01000000001"], "forbid": ["مش مسموح", "مفيش صلاحية"]},
      "separateActivity": false, "timeoutMs": 20000
    },
    {
      "id": "C10", "name": "new_booking", "kind": "tap",
      "pre": ["tab:الرئيسية"], "tap": "حجز جديد", "pick": "highest",
      "expect": {"all": ["اسم المريض"], "minEditText": 2, "forbid": ["مش مسموح"]},
      "separateActivity": false, "timeoutMs": 20000
    },
    {
      "id": "C11", "name": "reports_tab", "kind": "tap",
      "pre": [], "tap": "التقارير", "pick": "lowest",
      "expect": {"all": ["النهاردة", "الأسبوع", "الشهر"]},
      "separateActivity": false, "timeoutMs": 20000
    }
  ]
}
```

Rules the driver follows, all learned from the last harness:

- **Locate by visible Arabic text** in the accessibility tree (`text` + `content-desc`), never by view id. Compose view ids are not stable and the spec does not define them. Substring match, so a merged semantics node still matches.
- **Tap the nearest clickable ancestor.** If the matched text node has no clickable ancestor, that is `NO_CLICKABLE_ANCESTOR`, a fail with the dump attached. A label a finger cannot act on is a real defect, not a harness problem.
- **Disambiguate by y.** `pick: lowest` / `highest` for labels that appear twice (bottom nav label vs page title). This is why C10 uses `highest` for حجز جديد: the home quick-action button, not a nav item.
- **Discriminate with a string only the target screen has.** The patient file is proven by the phone number, because the patient's name is also on the row we just tapped. Booking is proven by the field label plus at least two `EditText` nodes. Reports is proven by the three period chips, not by the word التقارير, which is also the tab we tapped.
- **Forbid refusal text.** A path that opens a screen reading "الحساب ده مش مسموح له بالشاشة دي" has not passed. `forbid` catches that even when `all` is satisfied.
- **Every wait polls with a deadline.** No fixed sleep is used for an assertion. Fixed offsets are used only to place evidence: dump and screenshot at +450 ms (a toast lives about 2 s), and again after settle.
- **One retry, recorded.** A step may retry once, and only when the failure is a stale `uiautomator` dump (the dump returns the previous file while the screen is in motion). The retry is written into `verdict.json` as `retry: true`, and the summary prints `PASS(retry)`. A retry-passed step is never reported as a clean pass. Two retries never happen.

## 5. How one tap is judged

Per tap the driver records: the matched label and the exact pixel touched, the tap-target bounds and `clickable` attribute, `topResumedActivity` before and after, the full visible text at +450 ms and after settle, and a byte-offset slice of both logcat streams for the window `[tap-100 ms, +2500 ms]`.

From that slice and the tree, one verdict:

| verdict | condition | result | what it means for the fix |
|---|---|---|---|
| `OPENED` | `ActivityTaskManager: START u0` for our package in the window, and the expected text present | PASS | nothing |
| `REFUSED_ACTIVITY` | `START u0` present, expected text absent, no crash | FAIL | the intent fired and the activity refused or bounced. Read the tree at +450 ms: a toast or bottom sheet's own words are there |
| `SILENT_CLICK` | no `START u0`, and the tree is unchanged from before the tap | FAIL | **the click path never called `startActivity`**. The handler is not wired, the node is not clickable, or the nav route does not exist |
| `IN_PROCESS_ROUTE` | no `START u0`, expected text present | PASS, labeled | Compose navigation inside one activity. Legitimate, but never counted as an activity start |
| `WRONG_TARGET` | `START u0` for a component other than the expected one | FAIL | a button that opens the wrong screen is worse than one that opens nothing |
| `CRASH` | `FATAL EXCEPTION` or `am_crash` for our pid in the window | FAIL | attach the stack |
| `ANR` | `am_anr` in the window | FAIL | attach the trace |
| `NO_CLICKABLE_ANCESTOR` | matched text has no clickable ancestor | FAIL | accessibility defect |
| `SELF_CLOSING` | `am_create_activity` then `am_finish_activity` for the target within 400 ms | FAIL | SPEC rule 3: no button closes the screen it opens |
| `SEED_MISMATCH` | the list the path starts from is empty while the seed wrote records | ENV_FAIL | the app reads a document shape the seed did not write, or the emulator link is broken. Not the app's bug until proven otherwise |

`SELF_CLOSING` and `WRONG_TARGET` both need the events buffer, which is why it is captured alongside the main logcat. `START` alone is not enough.

When the target is a separate activity, `separateActivity: true` makes `IN_PROCESS_ROUTE` a FAIL instead of a PASS. That flag is the only place the gate is allowed to assume a navigation mechanism, and it stays `false` until the lead says otherwise.

## 6. The biometric-lock path (C12)

This is the one path a runner gets wrong most easily, so it is specified here rather than left to the driver.

Setup, once per run, before the phase:

1. `adb shell locksettings set-pin 1234`
2. Enroll a fingerprint through the system Settings UI with the same dump-and-tap method (system Settings is in English on the AVD, so the labels are stable: Security, Fingerprint, Add fingerprint). Script it in `gate/enroll_biometric.sh`.
3. **Self-test before the phase:** `adb shell dumpsys fingerprint` must list an enrolled fingerprint, and `adb -e emu finger touch 1` must return OK. If the self-test fails, the phase is `ENV_FAIL: fingerprint not enrolled`, and the gate is red with the harness named as the cause. It is never silently skipped.

The path itself:

1. Reach the app signed in, then put it in the locked state. Preferred: a manual lock action (see gap G3). Fallback: background it for longer than the documented timeout.
2. Tap a bottom-nav tab (`الحسابات`) **once**.
3. Assert within 3 s: a biometric prompt is up (tree contains the prompt text, or `dumpsys` shows a `BiometricPrompt`), **and** the tree contains no permission-refusal wording. A refusal here is the exact failure REQUIREMENTS 6 exists to stop, so it is a hard FAIL even though a prompt also appeared.
4. `adb -e emu finger touch 1` (no tap).
5. Assert within 8 s: the target screen's own text is present, the tap counter is still 1, and no permission wording appeared. Two taps means the app asked the user to tap again, which SPEC rule 4 forbids.
6. Screenshot at the prompt, after the scan, and after settle.

If step 1 cannot be reached deterministically, the phase is `NOT-TESTED` with the reason, and the gate stays red. That is the honest outcome and it is what forces gap G3 to be closed.

## 7. Evidence contract

Every check owns one directory, `gate-out/<id>/`, and inside it:

```
ui_before.xml  ui_at_450ms.xml  ui_after.xml
dumpsys_before.txt  dumpsys_after.txt
shot_before.png  shot_450ms.png  shot_after.png
logcat_window.txt  events_window.txt
verdict.json
```

`verdict.json` is the machine record: check id, target label, tap pixel, target bounds, clickable, verdict, `appeared`, `ms_to_screen`, `retry`, `top_before`, `top_after`, the matched `START` lines, create/finish/crash lines, the visible texts, and the evidence file names. The summary is generated from these files, never from memory.

`results/summary.md`, first lines:

```
Emulator evidence, not a real device.
commit 4e5be11  apk md5 <md5>  versionName <v>  runner ubuntu-24.04  jdk 21/25  api 34 pixel_5 google_apis
```

Then the table of check id, name, verdict, ms, one line of detail. Then one section per check with its evidence files listed. A check with no screenshot is `NOT-TESTED`, not PASS.

Two screenshots that are byte-identical while the verdict claims a screen change is a FAIL (`screenshot did not change`). It is a weak check and it is still worth having: it is the only thing that catches a screenshot taken of the wrong moment.

## 8. Backend and seed

`gate/seed.py`, adapted from the handoff `seed_firestore.py`. Invented data only, written to `127.0.0.1` only. Same collection layout as SPEC 6: `clinics/main2/{users,services,patients,bookings,visits,payments,followups,expenses,supplies,prescriptions,settings}`.

Two changes to the old seed, both load-bearing:

1. **`ownerUid` on `clinics/main2`.** The old seed did not write it, and SPEC 3.1 makes the doctor `uid == ownerUid`. Without it the seeded account is not the doctor and every permission check runs as a stranger. The seed writes `ownerUid = <the uid it just created>`.
2. **Resolve the uid from the auth emulator, not from a scraped log line.** Scraping cost the last harness a whole run.

The patient the gate taps is read from the seed's own patient list, not typed twice, so a renamed fixture cannot silently break C9.

The app reaches the emulators through `10.0.2.2:8181` and `10.0.2.2:9199`. Cleartext must be allowed for the gate flavor only. `android:debuggable="true"` on the gate flavor is what allows `run-as` reads of the app's own error log, which is how a silent gate gets named instead of guessed.

## 9. Real-cloud guard (C4)

The worst thing this gate could do is write test data into the clinic's real database. So it is checked on the artifact, twice:

1. Scan every entry of the gate APK for the byte string `clinic-app-8a117`. Present means FAIL, full stop.
2. Scan for `demo-clinic`. Absent means FAIL, because the build did not take the gate config and is pointing somewhere unknown.

A third check runs on the device: after sign-in, one `dumpsys` of the app's open sockets must not show a connection to a `googleapis.com` Firestore host. Anything reaching out to the real cloud during the run kills the job and the artifact is not published.

This is why the gate flavor exists at all, and why C3 forbids `useEmulator(` in `main`.

## 10. What the gate does not prove

Written into every summary, because a green gate is easy to over-read:

- It is emulator evidence. No real device, no real fingerprint sensor, no real notification delivery.
- It proves the five paths open on the first tap, and that the lock does not turn into a permission refusal. It does not prove the payment arithmetic, the prescription layout, the Drive backup, the offline outbox, or FCM delivery while locked.
- Pixel-level claims (gold tooth icon in the status bar, Cairo font, dark mode contrast) are captured as screenshots for a human eye and marked `visual, not machine-verified`.

Extension points already designed for, not built now: `paths.json` grows a path per screen as the lead ships them; a locked-device push phase reusing the notification check from SPEC 12; a money-path phase driving a payment and reading the resulting document back out of the emulator Firestore.

## 11. Gaps the lead must close before the gate can be written against the app

These block the driver. None of them can be guessed without making the gate test something other than the app.

**G1. No application id, no launcher activity.** SPEC 13 fixes the stack and `minSdk 26` but never names `applicationId`. `paths.json` has `"applicationId": "UNSET"` and the driver refuses to start until it is filled. Proposed: `com.drbadr.myclinic`, added to SPEC 13 by the lead. The launcher activity is read from the manifest at runtime (`cmd package resolve-activity`), so it does not need to be in the spec.

**G2. Screen anchors are not literal in the spec.** The gate drives by visible Arabic text, so the exact labels are part of the contract. SPEC 4.4 and 4.3 describe the patient file and the booking form but never fix their titles. Minimum needed, and it should go into SPEC as a table: the patient file shows the phone number as plain text; the booking screen shows the label `اسم المريض`; reports shows `النهاردة`, `الأسبوع`, `الشهر` as three visible chips. If the lead prefers different wording, the gate follows the spec, not this document.

**G3. There is no deterministic way to reach the locked state.** SPEC 3.3 says the lock closes "after a period in the background" but names no period and no manual lock. The biometric path cannot be driven without one of: a `اقفل الآن` action in Settings, الأمان (preferred, one tap, testable, also useful to Eslam), or a fixed timeout written into the spec. This is the single biggest blocker on C12.

**G4. No documented emulator switch.** SPEC 13 picks the Firebase Auth SDK and the Firestore SDK, which do not read the `10.0.2.2` endpoints unless the app calls `useEmulator`. The lead needs to define the gate flavor mechanism (a `BuildConfig` flag, gate source set only) in `docs/ENGINEERING.md`. C3 enforces that it never leaks into `main`.

**G5. Seed document shape is not fixed.** SPEC 6 lists collection names, not field names. The seed and the app model must agree or C9 fails with an empty list. Proposal: the lead publishes the field names for `patients`, `bookings` and `users` in `docs/ENGINEERING.md`, and `gate/seed.py` follows them. Until then a mismatch is reported as `SEED_MISMATCH` (ENV_FAIL), not blamed on the app.

**G6. `docs/ACCEPTANCE.md` is referenced by SPEC 11 and README but does not exist.** This document is that file. The lead commits it, in Arabic if the repo wants consistency; the content is what matters. I do not push to the repo.

## 12. What I do next

1. Hand this design to main for the lead. No repo, no push.
2. The moment the Gradle skeleton exists, write `gate/paths.json`, `gate/drive.py`, `gate/seed.py`, `gate/enroll_biometric.sh`, `gate/static_checks.py` and `.github/workflows/acceptance.yml` against G1 to G5.
3. Run it on the lead's first build. Report per check, with screenshots attached, and with `ENV_FAIL` separated from `APP_FAIL` so the lead knows what to fix.
4. Re-run after every fix until the five paths open on the first tap in both rounds and C12 passes. Nothing reaches Eslam before that.
