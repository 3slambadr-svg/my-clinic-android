#!/usr/bin/env python3
"""Static acceptance checks: the requirements that cannot be seen on screen.

Runs in seconds, no emulator. Every check prints one line:

    GATE S01 single_refusal_path PASS  0 direct Refusal( constructions outside Identity.kt

Exit code 0 only when every check passed. NOT-TESTED is not green.

Usage:
    python3 gate/static_checks.py [--root .] [--apk path/to/app-demo.apk]
"""

import os
import re
import sys
import zipfile

RESULTS = []


def check(cid, name, status, detail):
    RESULTS.append((cid, name, status))
    print("GATE %s %s %s  %s" % (cid, name, status, detail), flush=True)


def walk(root, exts=(".kt", ".kts", ".xml", ".toml", ".yml", ".yaml")):
    for base, dirs, files in os.walk(root):
        dirs[:] = [d for d in dirs if d not in (".git", "build", ".gradle", "results", "gate")]
        for f in files:
            if f.endswith(exts):
                yield os.path.join(base, f)


def strip_comments(text):
    """Drop Kotlin line and block comments, keeping string literals.

    A check that a value is set must not be satisfiable by prose. Tonight produced three
    instruments that reported on the whole from looking in one place; a comment mentioning
    RTL is the fourth waiting to happen.
    """
    out, i, n = [], 0, len(text)
    in_str = in_line = in_block = False
    while i < n:
        c = text[i]
        nxt = text[i + 1] if i + 1 < n else ""
        if in_line:
            if c == "\n":
                in_line = False
                out.append(c)
            i += 1
            continue
        if in_block:
            if c == "*" and nxt == "/":
                in_block = False
                i += 2
                continue
            if c == "\n":
                out.append(c)
            i += 1
            continue
        if in_str:
            out.append(c)
            if c == "\\":
                out.append(nxt)
                i += 2
                continue
            if c == '"':
                in_str = False
            i += 1
            continue
        if c == "/" and nxt == "/":
            in_line = True
            i += 2
            continue
        if c == "/" and nxt == "*":
            in_block = True
            i += 2
            continue
        if c == '"':
            in_str = True
        out.append(c)
        i += 1
    return "".join(out)


def read(p):
    try:
        return open(p, encoding="utf-8", errors="replace").read()
    except Exception:
        return ""


def main():
    root = "."
    apk = ""
    args = sys.argv[1:]
    for i, a in enumerate(args):
        if a == "--root" and i + 1 < len(args):
            root = args[i + 1]
        if a == "--apk" and i + 1 < len(args):
            apk = args[i + 1]

    src = [p for p in walk(root) if "/app/src/" in p.replace("\\", "/")]
    scanned = len(src)

    # S01 one refusal path
    bad = []
    for p in src:
        if p.endswith("Identity.kt"):
            continue
        for n, line in enumerate(read(p).splitlines(), 1):
            if re.search(r"\bRefusal\(", line) and "fun refuse" not in line and "data class Refusal" not in line:
                bad.append("%s:%d" % (os.path.relpath(p, root), n))
    check("S01", "single_refusal_path", "PASS" if not bad else "FAIL",
          ("0 direct Refusal( constructions outside Identity.kt, %d files scanned" % scanned)
          if not bad else "Refusal( built outside refuse(), so it is never logged: %s" % ", ".join(bad[:6]))

    # S02 no mutable global identity state
    bad = []
    for p in src:
        if not re.search(r"(Identity|Session|Auth|Perm)", os.path.basename(p)):
            continue
        for n, line in enumerate(read(p).splitlines(), 1):
            if re.search(r"^\s*(companion object|object)\b", line) and "var " in line:
                bad.append("%s:%d" % (os.path.relpath(p, root), n))
    check("S02", "no_mutable_global_identity", "PASS" if not bad else "FAIL",
          "no mutable var on an object in identity files" if not bad else "mutable global: %s" % ", ".join(bad[:6]))

    # S03 no raw threads or hand-written schedulers
    bad = []
    for p in src:
        for n, line in enumerate(read(p).splitlines(), 1):
            if re.search(r"\b(Thread\(|Timer\(|ScheduledExecutorService|Handler\(\))", line):
                bad.append("%s:%d" % (os.path.relpath(p, root), n))
    check("S03", "no_raw_threads_or_schedulers", "PASS" if not bad else "FAIL",
          "none found" if not bad else "found: %s" % ", ".join(bad[:6]))

    # S04 versions come from the catalog, not from the module file
    app = read(os.path.join(root, "app/build.gradle.kts"))
    cat = read(os.path.join(root, "gradle/libs.versions.toml"))
    hard = [l.strip() for l in app.splitlines()
            if re.search(r"^\s*(implementation|api|testImplementation)\(", l) and "libs." not in l]
    check("S04", "dependencies_from_catalog", "PASS" if not hard else "FAIL",
          "every dependency comes from gradle/libs.versions.toml" if not hard
          else "hardcoded coordinates: %s" % hard[:4])

    # S05 targetSdk pinned in the spec's range, minSdk 26
    m = re.search(r"targetSdk\s*=\s*(\d+)", app)
    mn = re.search(r"minSdk\s*=\s*(\d+)", app)
    ok = bool(m) and bool(mn) and mn.group(1) == "26" and int(m.group(1)) >= 35
    check("S05", "sdk_levels", "PASS" if ok else "FAIL",
          "targetSdk=%s minSdk=%s" % (m.group(1) if m else "?", mn.group(1) if mn else "?"))

    # S06 app name on the device is the spec's, not the doctor's
    strings = read(os.path.join(root, "app/src/main/res/values/strings.xml"))
    name = re.search(r'name="app_name"[^>]*>([^<]+)<', strings)
    ok = bool(name) and name.group(1).strip() == "My clinic"
    check("S06", "app_name_my_clinic", "PASS" if ok else "FAIL",
          'app_name is "%s", spec says "My clinic"' % (name.group(1).strip() if name else "missing"))

    # S07 RTL support declared
    man = read(os.path.join(root, "app/src/main/AndroidManifest.xml"))
    check("S07", "supports_rtl", "PASS" if 'android:supportsRtl="true"' in man else "FAIL",
          "android:supportsRtl=true" if 'android:supportsRtl="true"' in man else "supportsRtl is not true")

    # S08 every declared route is reachable from a real control
    appkt = read(os.path.join(root, "app/src/main/java/com/drbadr/myclinic/ui/App.kt"))
    allsrc = "\n".join(read(p) for p in src)
    routes = re.findall(r"data object (\w+) : Route", appkt)
    unreachable = []
    for r in routes:
        # a route counts as reachable when a control opens it, or when it sits in a nav list
        if ("open(Route.%s)" % r) in allsrc or ("Route.%s," % r) in allsrc or ("Route.%s)" % r) in allsrc:
            continue
        unreachable.append(r)
    if "data class PatientFile" in appkt and "open(Route.PatientFile(" not in allsrc:
        unreachable.append("PatientFile")
    check("S08", "every_route_reachable", "PASS" if not unreachable else "FAIL",
          "%d routes, all reachable from a control" % len(routes) if not unreachable
          else "declared but nothing opens them: %s" % ", ".join(unreachable))

    # S09 no secrets, no production Firebase config in the repo
    hits = []
    for p in walk(root, (".kt", ".kts", ".xml", ".toml", ".yml", ".yaml", ".json", ".properties")):
        body = read(p)
        if re.search(r"AIza[0-9A-Za-z_\-]{30,}", body):
            hits.append(os.path.relpath(p, root) + " (API key)")
        if "BEGIN PRIVATE KEY" in body or "BEGIN RSA PRIVATE KEY" in body:
            hits.append(os.path.relpath(p, root) + " (private key)")
        if "clinic-app-8a117" in body and "/app/src/" in p.replace("\\", "/"):
            hits.append(os.path.relpath(p, root) + " (production project id in app source)")
    for f in ("app/google-services.json", "keystore.jks", "release.jks"):
        if os.path.exists(os.path.join(root, f)):
            hits.append(f)
    check("S09", "no_secrets_in_repo", "PASS" if not hits else "FAIL",
          "no key, no keystore, no production config" if not hits else "; ".join(hits[:6]))

    # S10 no swallowing of a failing command in the workflows under test
    bad = []
    for p in walk(os.path.join(root, ".github"), (".yml", ".yaml")):
        for n, line in enumerate(read(p).splitlines(), 1):
            if "|| true" in line or "|| echo" in line:
                if re.search(r"(gradle|trace\.py|drive\.py|static_checks)", line):
                    bad.append("%s:%d" % (os.path.relpath(p, root), n))
    check("S10", "no_swallowed_failures", "PASS" if not bad else "FAIL",
          "no `|| true` on a build or a driver" if not bad else "swallowed: %s" % ", ".join(bad[:6]))

    # S11 the built APK cannot reach the production project
    if apk and os.path.exists(apk):
        found = []
        try:
            with zipfile.ZipFile(apk) as z:
                for info in z.infolist():
                    if info.file_size > 40 * 1024 * 1024:
                        continue
                    data = z.read(info.filename)
                    if b"clinic-app-8a117" in data:
                        found.append(info.filename)
        except Exception as e:
            check("S11", "test_apk_isolated", "FAIL", "could not read the APK: %s" % e)
            found = None
        if found is not None:
            check("S11", "test_apk_isolated", "PASS" if not found else "FAIL",
                  "clinic-app-8a117 is not in any entry of the APK" if not found
                  else "production project id found in: %s" % ", ".join(found[:5]))
    else:
            check("S11", "test_apk_isolated", "NOT-APPLICABLE", "no --apk given, so the APK bytes were not scanned")

    # S13 the app is RTL because it is Arabic, not because the phone is
    code = "\n".join(strip_comments(read(p)) for p in src)
    provided = re.search(r"LocalLayoutDirection\s+provides\s+LayoutDirection\.Rtl", code) or \
        re.search(r"layoutDirection\s*=\s*LayoutDirection\.Rtl", code)
    mentions = ("LocalLayoutDirection" in code) or ("layoutDirection" in code)
    if provided:
        check("S13", "rtl_not_from_device_locale", "PASS",
              "LocalLayoutDirection is provided with LayoutDirection.Rtl, so an English device still "
              "lays out Arabic right to left")
    elif mentions:
        check("S13", "rtl_not_from_device_locale", "FAIL",
              "the provider is there but the value is not LayoutDirection.Rtl, so the app still follows "
              "the device locale. Comments are stripped before this check, so a comment cannot pass it")
    else:
        check("S13", "rtl_not_from_device_locale", "FAIL",
              "no LocalLayoutDirection provider at all: Compose takes the layout direction from the "
              "device locale, so on an English device every row, the bottom bar and the drawer mirror. "
              "SPEC 1 says Arabic and RTL from the first screen to the last")

    # S12 a lock screen is a public place: the notification text may carry no patient name
    # and no amount. Two things are checked, both on code with comments stripped:
    #   what the payload is allowed to contribute (kind, by), and
    #   what the builder is allowed to interpolate into the visible text.
    notif = [p for p in src
             if ("FirebaseMessagingService" in read(p)) or ("NotificationCompat" in read(p))]
    if not notif:
        check("S12", "notification_text_has_no_patient_data", "NOT-APPLICABLE",
              "no FirebaseMessagingService and no NotificationCompat in this build, so there is "
              "no notification path to scan")
    else:
        allowed_keys = {"kind", "by"}
        bad = []
        for p in notif:
            rel = os.path.relpath(p, root)
            code = strip_comments(read(p))
            for m in re.finditer(r'data\[\s*"([^"]+)"\s*\]', code):
                if m.group(1) not in allowed_keys:
                    bad.append("%s reads payload key %r" % (rel, m.group(1)))
            for m in re.finditer(r'setContent(?:Title|Text)\(([^)]*)\)', code):
                arg = m.group(1).strip()
                if arg not in ("title", "body"):
                    bad.append("%s puts %r into the notification text instead of the builder's output"
                               % (rel, arg))
            for m in re.finditer(r'\$\{?([A-Za-z_][A-Za-z0-9_]*)', code):
                tok = m.group(1)
                if re.search(r"(patient|amount|phone|mobile|money|balance|total|price|debt)", tok, re.I):
                    bad.append("%s interpolates %r into a notification string" % (rel, tok))
        if bad:
            check("S12", "notification_text_has_no_patient_data", "FAIL", "; ".join(bad[:6]))
        else:
            check("S12", "notification_text_has_no_patient_data", "PASS",
                  "%d notification file(s): the payload contributes only %s, and the visible text "
                  "comes only from the builder" % (len(notif), " and ".join(sorted(allowed_keys))))

    # S14 no java.time call that only exists on API 34 and above
    #
    # This is not a style rule, it is the crash that got through every green run: the reports
    # tab called LocalDate.ofInstant, which arrived in API 34. On Android 10 the method does not
    # exist, so the tab died with NoSuchMethodError the moment it filtered a range — and every
    # lane on API 34 passed. An assistant's phone is exactly the old one, so a call like this
    # has to be caught by the build, not by a device nobody runs.
    api34_only = [
        (r"\bLocalDate\s*\.\s*ofInstant\s*\(", "LocalDate.ofInstant (API 34) — use at.atZone(zone).toLocalDate()"),
        (r"\bLocalTime\s*\.\s*ofInstant\s*\(", "LocalTime.ofInstant (API 34) — use at.atZone(zone).toLocalTime()"),
        (r"\bLocalDate\s*\.\s*datesUntil\s*\(", "LocalDate.datesUntil (API 34)"),
        (r"\b(?:Duration|Period)\s*\.\s*of\s*\([^)]*\)\s*\.\s*to(?:Days|Hours|Minutes|Seconds|Millis|Nanos)Part\s*\(",
         "Duration.to…Part (API 34)"),
    ]
    bad = []
    floor = "unknown"
    for p in src:
        text = strip_comments(read(p))
        for rx, why in api34_only:
            for m in re.finditer(rx, text):
                line = text[:m.start()].count("\n") + 1
                bad.append("%s:%d %s" % (os.path.relpath(p, root), line, why))
    for cand in ("app/build.gradle.kts", "app/build.gradle"):
        f = os.path.join(root, cand)
        if os.path.exists(f):
            m = re.search(r"minSdk\s*=?\s*(\d+)", read(f))
            if m:
                floor = m.group(1)
                break
    check("S14", "no_api34_only_time_calls", "PASS" if not bad else "FAIL",
          ("no java.time call that needs API 34; the app's floor is minSdk %s" % floor)
          if not bad else
          "these throw NoSuchMethodError below API 34: %s" % "; ".join(bad[:6]))

    # S15 no digit or locale trap left in a parse or a format
    #
    # java.util.Formatter, NumberFormat, SimpleDateFormat and toLowerCase() all follow the
    # device language, and his device is ar-EG. That wrote «٠٢:٣٠» into the `time` field of every
    # booking — a field the web page shares and reads back with \d — and it made typed amounts
    # like «٥٠» parse to null. This runs the audit that found those, and it fails on any new one.
    try:
        sys.path.insert(0, os.path.join(root, "gate"))
        import locale_audit
        findings = locale_audit.scan(root)
    except Exception as e:
        findings = None
        check("S15", "no_locale_or_digit_traps", "NOT-TESTED",
              "the locale audit could not run: %s" % e)
    if findings is not None:
        detail = "; ".join("%s:%d %s" % (f[0], f[1], f[4]) for f in findings[:6])
        check("S15", "no_locale_or_digit_traps", "PASS" if not findings else "FAIL",
              ("no digit or locale trap in %d files" % scanned) if not findings
              else "%d trap(s) that break on an ar-EG phone: %s" % (len(findings), detail))

    # S16 the first clinic read waits for identity
    #
    # The hole that survived the whole matrix, and then came back twice more through other
    # doors: a Firebase session was treated as a membership. `MainActivity` built a repo and
    # loaded it, `DeviceRegistry` started the bookings/payments listener and the reminders
    # for any signed-in user, and the reminder worker loaded the whole clinic. A deactivated
    # assistant's phone kept pulling patients and payments, and kept uploading the clinic to
    # Drive, with no app open.
    #
    # Two halves, because one boundary is not enough on its own:
    #   (a) the places that must NOT start anything: the Activity and the device registry.
    #   (b) every door that does start a clinic read or a listener must call the one gate.
    # The next door someone adds has to call `MembershipGate.active`, and (b) names it.
    starters = ["MainActivity.kt", "DeviceRegistry.kt"]
    forbidden = (r"FirestoreRepo\(|\.loadAll\b|EventFeed\.start|SyncSchedule\.ensure"
                 r"|ReminderSchedule\.ensure|BackupSchedule\.ensure")
    doors = ["EventFeed.kt", "SyncWorker.kt", "BackupWorker.kt", "ReminderWorker.kt"]

    def find(names):
        found = {}
        for p in src:
            base = os.path.basename(p)
            if base in names:
                found.setdefault(base, []).append(p)
        return found

    bad = []
    for base, paths in find(starters).items():
        for p in paths:
            for n, line in enumerate(strip_comments(read(p)).splitlines(), 1):
                if re.search(forbidden, line):
                    bad.append("%s:%d" % (base, n))
    ungated = []
    for base, paths in find(doors).items():
        for p in paths:
            if "MembershipGate.active" not in strip_comments(read(p)):
                ungated.append(base)
    check("S16", "first_read_waits_for_identity", "PASS" if not bad and not ungated else "FAIL",
          "no clinic read or listener starts from a session alone, and every door calls the gate"
          if not bad and not ungated else
          " ".join(x for x in [
              ("the Activity or the device registry starts a read or a listener itself: %s"
               " — the Ready decision belongs to AppState." % ", ".join(bad[:6])) if bad else "",
              ("these doors start a read or a listener without MembershipGate.active: %s."
               % ", ".join(ungated)) if ungated else "",
          ] if x))

    # S17 an assistant's reach is closed where the data is, not only in the menu
    #
    # Three doors the matrix does not walk: the patient file opens from the booking sheet and
    # from a notification without asking for the `patients` key; and two settings cards that
    # change shared clinic data (restore/export the whole clinic, edit the medicine list) are
    # composed for every account because the settings tab itself is meant to open for everyone.
    reach = []

    def lines_of(rel):
        p = os.path.join(root, rel)
        return list(enumerate(strip_comments(read(p)).splitlines(), 1)) if os.path.exists(p) else []

    patient_screen = "app/src/main/java/com/drbadr/myclinic/ui/patients/PatientScreen.kt"
    if os.path.exists(os.path.join(root, patient_screen)):
        if 'can("patients")' not in strip_comments(read(os.path.join(root, patient_screen))):
            reach.append("PatientScreen.kt: opens a patient file without can(\"patients\")")
    settings = "app/src/main/java/com/drbadr/myclinic/ui/settings/SettingsPage.kt"
    for n, line in lines_of(settings):
        if "BackupCard(" in line and "fun " not in line:
            if "isAdmin" not in line and "canSettings" not in line:
                reach.append("SettingsPage.kt:%d BackupCard is composed for every account" % n)
        if "MedicinesCard(" in line and "fun " not in line:
            if "isAdmin" not in line and "canPrices" not in line:
                reach.append("SettingsPage.kt:%d MedicinesCard is composed for every account" % n)
    # the backup card is the doctor's, like the worker that does the same job
    backup = "app/src/main/java/com/drbadr/myclinic/ui/settings/BackupPage.kt"
    if os.path.exists(os.path.join(root, backup)):
        body = strip_comments(read(os.path.join(root, backup)))
        head = body[:body.find("val ctx = LocalContext.current")] if "val ctx = LocalContext.current" in body else body
        if "Role.ADMIN" not in head:
            reach.append("BackupPage.kt: the backup card is not limited to the admin, unlike BackupWorker")
    # the patient file is reachable from the booking sheet as well as from the list
    bookings = "app/src/main/java/com/drbadr/myclinic/ui/bookings/BookingsScreen.kt"
    rows = lines_of(bookings)
    for i, (n, line) in enumerate(rows):
        if "فتح ملف المريض" in line:
            window = " ".join(l for _, l in rows[i:i + 4])
            if 'can("patients")' not in window:
                reach.append("BookingsScreen.kt:%d the booking sheet opens a patient file without can(\"patients\")" % n)
    check("S17", "assistant_reach_is_gated", "PASS" if not reach else "FAIL",
          "the patient file and the shared-data settings cards ask for a permission"
          if not reach else "; ".join(reach[:6]))

    # S18 every Kotlin file's braces and parens balance. This is the check that would have
    # caught the extra brace a conflict resolution left in StorePay.kt before a lane did:
    # the file printed `net braces: -5`, nobody acted on it, and the merge failed to compile.
    import importlib.util as _ilu
    import pathlib as _pl
    _spec = _ilu.spec_from_file_location(
        "balance", os.path.join(os.path.dirname(os.path.abspath(__file__)), "balance.py"))
    _bal = _ilu.module_from_spec(_spec)
    _spec.loader.exec_module(_bal)
    _kt = sorted(f for f in _pl.Path(os.path.join(root, "app", "src")).rglob("*.kt") if f.is_file())
    _bad = [m for m in (_bal.check(f) for f in _kt) if m]
    if not _kt:
        check("S18", "braces_balanced", "NOT-TESTED", "no kotlin files under app/src")
    else:
        check("S18", "braces_balanced", "PASS" if not _bad else "FAIL",
              ("%d kotlin file(s), every brace and paren closes" % len(_kt))
              if not _bad else "; ".join(_bad[:4]))

    # S19 the appearance can follow the phone, and the header search is the app's one matcher
    #
    # Both of these are wiring, not behaviour, and a string check is the right size for wiring:
    # PatientSearch already had a passing unit test while nothing called it, and the theme had
    # a boolean that could not say "follow the phone". The behaviour itself is measured on a
    # device (HeaderSearchTest, ThemeModeTest); this is what fails the gate the day someone
    # reconnects the old code and the unit tests stay green.
    app_kt = strip_comments(read(os.path.join(root, "app/src/main/java/com/drbadr/myclinic/ui/App.kt")))
    settings_kt = strip_comments(read(os.path.join(
        root, "app/src/main/java/com/drbadr/myclinic/ui/settings/SettingsPage.kt")))
    theme_bad = []
    if "isSystemInDarkTheme()" not in app_kt:
        theme_bad.append("App.kt: the root never reads isSystemInDarkTheme(), so no mode can follow the phone")
    if "darkFor(systemDark)" not in app_kt:
        theme_bad.append("App.kt: the theme is not resolved through darkFor(systemDark)")
    if "ThemeMode.SYSTEM" not in settings_kt:
        theme_bad.append("SettingsPage.kt: the appearance card offers no follow-the-system choice")
    check("S19", "dark_mode_can_follow_the_phone", "PASS" if not theme_bad else "FAIL",
          "the root reads the phone's night setting, and Settings offers it as a third choice"
          if not theme_bad else "; ".join(theme_bad))

    shell_kt = strip_comments(read(os.path.join(root, "app/src/main/java/com/drbadr/myclinic/ui/Shell.kt")))
    search_bad = []
    if "PatientSearch.patients(" not in shell_kt:
        search_bad.append("Shell.kt: the header search does not call PatientSearch.patients()")
    if "it.name.contains(" in shell_kt:
        search_bad.append("Shell.kt: a raw name contains() is back in the header search")
    check("S20", "header_search_uses_the_patient_matcher", "PASS" if not search_bad else "FAIL",
          "the header search is the app's one folded patient matcher, not a raw contains()"
          if not search_bad else "; ".join(search_bad))

    # Three outcomes, and they mean different things:
    #   FAIL            the code is wrong, the build is red
    #   NOT-TESTED      the check should have run and did not, the build is red
    #   NOT-APPLICABLE  the thing it checks does not exist in this build yet. Printed and
    #                   listed every run, never counted as a pass, and it does not fail the
    #                   build: a feature that is not built yet is a scope statement, and a
    #                   permanently red build job would hide the regressions that matter.
    red = [r for r in RESULTS if r[2] in ("FAIL", "NOT-TESTED")]
    na = [r for r in RESULTS if r[2] == "NOT-APPLICABLE"]
    print("::notice::static checks: %d, failed: %d, not applicable yet: %d"
          % (len(RESULTS), len(red), len(na)), flush=True)
    if na:
        print("::notice::not applicable yet: %s" % ", ".join("%s (%s)" % (r[0], r[1]) for r in na), flush=True)
    return 0 if not red else 1


if __name__ == "__main__":
    sys.exit(main())
