# Lanes — testing one build on many devices at once

The gate (`docs/ACCEPTANCE.md`, `.github/workflows/acceptance.yml`) boots **one**
emulator and walks the whole app on it. That is still the ship decision, and it
takes about 30 minutes of wall clock: 2 minutes of build, 2 of boot, 13 of walk,
the rest of overhead.

Lanes exist so that a screen does not have to wait for that one emulator.
A **lane** is one device profile on one runner. Ten lanes are ten runners running
at the same time, each with its own emulator, each installing the same APK.

## What is in the catalogue

`gate/lanes.json` is the single source of truth. Both the workflow matrix and the
lane runner read it, so adding a device is a line there and nothing else.

| lane | Android | screen | locale | font | why it exists |
|---|---|---|---|---|---|
| `api34-pixel5` | 34 | 1080x2340 @440 | en-US | 1.0 | the control: the device the gate has always used |
| `api29-pixel2` | 29 | 1080x1920 @420 | en-US | 1.0 | oldest Android the clinic phones run |
| `api35-pixel7` | 35 | 1080x2400 @420 | en-US | 1.0 | newest Android: forced edge-to-edge, stricter background rules |
| `api34-small` | 34 | 768x1280 @320 | en-US | 1.0 | small screen: where Arabic rows and the five tabs overflow first |
| `api34-arabic` | 34 | 1080x2340 @440 | ar-EG | 1.0 | Arabic system locale: RTL dialogs, Arabic dates, print sheet |
| `api34-bigfont` | 34 | 1080x2340 @440 | en-US | 1.3 | the accessibility font size that clips Arabic labels |

Check groups split the walk by screen:

| group | checks | what it proves |
|---|---|---|
| `all` | everything | the whole gate, on one device |
| `home` | C08 C09 C10 C11 C17 | icon opens the app, queue row opens the file, booking, reports, the five tabs |
| `prescription` | C19 C19b | the prescription screen and its real A4 print |
| `money` | C20a-C20h | a payment is saved, moves the balance, shows in accounts, deletes back |
| `lock` | C12 C12b C12c C12d | the lock holds, refuses a wrong password, opens the tapped screen |
| `screens` | C08 C09 C10 C11 C22 C23 C24 C25 | every screen that is a screen: home, file, booking, reports, expenses, supplies, settings, booking row |
| `visits` | C21a-C21f | a visit with two services and a discount, and what every surface says about it |

`C26` runs on every lane that walks a screen and is not part of any group: it is the
reachability check. For every screen the walk lands on, it reads the floating bottom bar
out of the tree and measures the controls against it. A control drawn under the bar is a
control a thumb cannot reach, and the bar is drawn over the content on every screen.

- When a covered control is found, the sample is followed by **one swipe and a re-measure**,
  taken only after that screen's verdict is already recorded (a check that moves the screen
  and then judges it measures its own interference). A control the swipe clears is reachable
  and is named in the `PASS` detail. A control that is **still covered after one swipe**, or
  that has nothing scrollable above it, is a `FAIL`, because nothing a thumb can do brings it
  clear. This is the lock screen's «دخول» at font 1.3, where the right password leaves the app
  locked because the tap lands on the bar.
- The swipe answer wins wherever it exists. The static rule ("is there a scrollable above
  it") is only the fallback, and it is exactly the shape that hid this bug: the login card
  sits in a `verticalScroll`, so the static rule could name «دخول» and never redden it.

  That is the same line as "the reader could not see the whole screen" versus "the screen was
  the one next door": the check fails on what no action of the reader's can fix, and names
  what one swipe fixes. It is also the line the rest of this gate uses for the fold class,
  where a text judged after something scrolled reports content missing that is on screen.
- The sample is taken from the tree the screen's own verdict was built on, plus one extra
  sample on the lock screen with the keyboard up. Evidence: `results/C26/reach.json`, one
  record per screen with the bar box, the control's bottom and the overlap in pixels.

## How to ask for a run

**Way 1 — dispatch (this is the one to script).** From any agent with a token:

```bash
curl -s -X POST \
  -H "Authorization: Bearer $GITHUB_TOKEN" \
  -H "Accept: application/vnd.github+json" \
  https://api.github.com/repos/3slambadr-svg/my-clinic-android/actions/workflows/lanes.yml/dispatches \
  -d '{"ref":"<branch or sha>","inputs":{"lanes":"all","checks":"split"}}'
```

Inputs:

- `lanes` — `auto` (default), `all`, or a comma list of lane names
  (`api34-pixel5,api29-pixel2`). `auto` follows the policy in `gate/lanes.json`: **one lane on
  a branch, three on the head** (`fix/integration`). A lane is one runner for up to an hour, so
  the count is the whole budget; six lanes on every branch run is what put the screenshots
  forty minutes behind. A branch run is a smoke check on the small device; the head gets the
  control device, the small device, and the small device at font 1.3, which is the
  configuration that found the bar covering «دخول». An explicit list always wins, and a
  branch's `lanes-request.json` cannot shrink the head's run.
- `checks` — `all` (whole walk), `split` (one job per screen group), or a comma
  list of groups and check ids (`home`, `money`, `home,money`, `C19`).
- `probe_dual` — `true` also runs the two-emulators-on-one-runner measurement.

The number of jobs is `lanes x groups`. `auto x all` is 1 job on a branch and 3 on the head.
`all x split` is 24 jobs, which is more than the account runs at once (20), so it queues;
narrow the lane list instead of asking for that. Three lanes at once is the working ceiling:
more than that and every lane waits behind the others, which is how a screenshot arrives
forty minutes late.

**Way 2 — push.** Push any commit to a branch named `lanes/<anything>` and the
workflow runs itself with `lanes=all, checks=all`. Good for "test it everywhere";
bad for a specific question.

Read the result:

- **Run page** -> the `Collect every lane` job summary has the table
  (`https://github.com/3slambadr-svg/my-clinic-android/actions/runs/<id>`).
- **`results/lanes/latest.md`** on the branch the run was dispatched against —
  same table, committed, readable with no login.
- **One artifact per lane**, named `lane-<lane>-<group>-<run id>`, holding
  `summary.md` (the driver's own verdict table), `lane.json` (machine readable)
  and every screenshot the checks took. Download with
  `GET /repos/.../actions/artifacts/<id>/zip` or from the run page.

Each lane job is green only if every check **it ran** passed. A red lane is red
for the same reasons the gate is red; the check ids in `lane.json` say which.

## What a lane is not

- **A green lane is not a green gate.** A lane runs a subset (or a different
  device); the gate is still `acceptance.yml` on `main`, one device, everything.
  Every partial lane's `summary.md` says so in its header, on purpose.
- **No real phones.** Lanes are emulators. His vivo V19 and the assistant's phone
  can only be reached by sending them an APK, which is a separate job.
- **Biometrics are measurable, with one exception.** C29 and C29b do enrol a
  print on the emulator (PIN, the real Settings enrolment walk, `dumpsys
  fingerprint` count 1) and C29b gets the system prompt and unlocks the app with
  `adb emu finger touch`. What a lane still cannot give you is a *picture* of the
  prompt: the system biometric sheet blocks screenshots, so the frames come back
  as `.png.failed` and the evidence is the accessibility tree, not an image.
  And the lock screen only offers the print after that account has used its
  password once on the device (`BioArm`, SPEC 239/249) — C29 photographs the
  password-only state a fresh install has, C29b photographs the armed one.
- **No real push.** FCM delivery to a real device is not covered by any lane; the
  emulator has Google APIs but no account, so a notification is checked by the
  app's own code path, not by a notification arriving.
- **No Play Store path.** The app ships as an APK, so nothing here tests install
  from a store.
- **The locale lane reboots.** `persist.sys.locale` only takes effect on a fresh
  zygote, so `api34-arabic` reboots once (about a minute) and records what the
  device actually reports in `setup.json`. If the locale did not stick, the lane
  says so and must be read as a plain API 34 lane.

## What a green lane has to be able to say

A lane that reports `PASS` has to be able to say what it would have reported on a
tree *without* the thing it is testing. If the answer is also `PASS`, the check is
decoration: it is measuring the absence of a failure, not the presence of a fix.

- **Pass-by-absence is the failure mode to look for.** `CrossFrontEndTest` went
  green on a tree where both of its assertions had to fail, because that tree
  lacked the sweep that presses the button — nothing was pressed, so nothing
  disagreed. `BarGlassShotTest`'s night frame was byte-identical to its day frame
  apart from one pixel: the test did not switch the theme, so its green said
  nothing about the dark theme. The gate's own shard bug matched no checks and
  reported success. Same shape, three times in one day.
- **So a check states its own discriminator.** Either a positive control in the
  same run (C29b first proves a print is enrolled and the password opens the app,
  and only then judges the armed screen), or a detail that names the thing it saw
  (the exact label, the measured pixel band, the sensor's own count). "It did not
  fail" is never a detail.
- **A patch gets its slice, not a round.** A nine-lane whole-gate round is for a
  head before a ship decision. For a patch, ask for the slice that the patch
  touches on one lane, by name in `lanes-request.json`. Nine lanes re-proving 29
  green checks is nine of the twenty concurrent jobs this account has, spent to
  learn something a single lane would have said.
- **The proof-of-the-hour gets its own job.** `"proof": "<check ids>"` in
  `lanes-request.json` adds one lane job that runs only those checks, so a
  twenty-minute walk can never sit in front of the answer someone is waiting for.

## Adding a lane

Append to `gate/lanes.json`:

```json
{"name":"api31-tablet","api":31,"target":"google_apis","profile":"pixel_c",
 "cores":4,"ram":"2048M","locale":"en-US","font_scale":"1.0",
 "why":"tablet 2560x1800: the accounts table and the drawer at their widest"}
```

Nothing else. The workflow reads the catalogue when it plans the matrix, and
`gate/lane.py` reads it for the lane's own header.

## How it works underneath

- `gate/lanes_plan.py` turns the request into a matrix (prints GitHub-output lines).
- `gate/lane_setup.sh` applies the lane's locale and font scale and records what
  the device really is in `results/setup.json`.
- `gate/lane.py` is the driver, narrowed: it trims the path list and switches off
  the stages that were not asked for, then calls `drive.main()`. Install,
  identity, logcat, the crash scan, the evidence audit and `summary.md` are all
  still the driver's own code. No verdict is re-implemented in the harness.
- `gate/lanes_report.py` folds every `lane.json` into the table.
- `gate/dual_probe.sh` measures two emulators sharing one runner.
