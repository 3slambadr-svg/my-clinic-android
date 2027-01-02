#!/usr/bin/env python3
"""Static acceptance checks: the requirements that cannot be seen on screen.

Runs in seconds, no emulator. Every check prints one line:

    GATE S01 single_refusal_path PASS  0 direct Refusal( constructions outside Identity.kt

Exit code 0 only when every check passed. NOT-TESTED is not green.

Usage:
    python3 gate/static_checks.py [--root .] [--apk path/to/app-demo.apk]
"""

import hashlib
import os
import re
import struct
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
    # الـAPK اللي بيتسلّم، لما يبقى مختلف عن الـAPK اللي بيتفحص للعزل.
    # S11 بتسأل «هل نسخة العرض معزولة عن الإنتاج؟» فبتقرا الـdemo.
    # S28 بتسأل «مين وقّع النسخة اللي هتتركب؟» فبتقرا الـclinic.
    # قبل كده كانوا الاتنين بياخدوا نفس الملف، فأي واحد فيهم يبقى غلط.
    signing_apk = ""
    args = sys.argv[1:]
    for i, a in enumerate(args):
        if a == "--root" and i + 1 < len(args):
            root = args[i + 1]
        if a == "--apk" and i + 1 < len(args):
            apk = args[i + 1]
        if a == "--signing-apk" and i + 1 < len(args):
            signing_apk = args[i + 1]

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

    # S12 the notification text is now allowed to carry the same detail the app already
    # keeps behind the lock — the patient's name, the amount, the service, who recorded it —
    # because the doctor asked for it by name on 28/12 23:34: «كل الاشعارات عوزها تتعرف».
    # He was standing on the lock screen when he said it, so the lock screen is in scope.
    # What is still forbidden: a phone number in the text, and any payload key other than
    # `kind` and `by` (the payload is not the place the details come from — EventDetails is).
    # Two things are checked, both on code with comments stripped:
    #   what the payload is allowed to contribute (kind, by), and
    #   what the builder is allowed to interpolate into the visible text.
    # Audit.kt بيبني نص إشعار المسح من غير ما يلمس NotificationCompat، فكان خارج
    # الفحص وهو بيبعت نص عام — بقى داخل.
    # **كل ملف بيبني نص إشعار**، مش اللي بيلامس NotificationCompat بس: النص بيتولد
    # في EventDetails/NotifyText/EventPoster/RolloverNotify، وكانوا كلهم بره الفحص.
    TEXT_BUILDERS = ("EventDetails.kt", "NotifyText.kt", "EventPoster.kt",
                     "RolloverNotify.kt", "Audit.kt", "PushPayload.kt",
                     # نصوص التنبيه اللي بتسافر للسيرفر الجديد (`/alert` → FCM):
                     # بتعدّي على جوجل وبتتعرض على شاشة القفل، فليها نفس الشرط.
                     "PushAlert.kt")
    notif = [p for p in src
             if ("FirebaseMessagingService" in read(p)) or ("NotificationCompat" in read(p))
             or os.path.basename(p) in TEXT_BUILDERS]
    if not notif:
        check("S12", "notification_text_has_no_patient_data", "NOT-APPLICABLE",
              "no FirebaseMessagingService and no NotificationCompat in this build, so there is "
              "no notification path to scan")
    else:
        # `title` و`body` اتضافوا بقراره 28/12 23:34: الـpush من السيرفر بيبعت النص
        # التفصيلي جاهز بدل «افتح التطبيق للتفاصيل». لسه ممنوع: أي مفتاح تاني،
        # وأي رقم موبايل في النص.
        # `uid` و`eventId` اتضافوا 29/12: [Notify] بقى يرفض push اتبعت لحساب تاني
        # وبيرفض الحدث المكرر — والاتنين معرّفات مش بيانات مريض، فالقايمة البيضا
        # اتسعت ليهم بس. لسه ممنوع: أي مفتاح تاني (اسم، مبلغ، تليفون، خدمة).
        # `id` (٢/١): الـWorker المنشور بيسمّي معرّف الحدث `id` في `data`، ومفيش
        # `uid` ولا `eventId` في رسالته. و`ver` لسه مش موجود في الرسالة — التطبيق
        # بيقراه لو جه، وغيابه مش سبب شيل.
        # `versionCode` و`url` (٢/١): تنبيه «فيه تحديث» من الـWorker — رقم نسخة
        # ورابط تحميل، مش بيانات مريض. `probeId` بتاع اختبار الإشعار كمان معرّف.
        # `probeId` اتضاف ٢/١/٢٠٢٧: اختبار التوصيل (PushProbe) بيسأل السيرفر يبعت
        # إشعار بمعرّف عشوائي، والجهاز بيكتب «وصل» على مستنده. المعرّف ده عشوائي
        # بالكامل — مش اسم ولا مبلغ ولا رقم — والقايمة البيضا اتسعت له وحده.
        allowed_keys = {"kind", "by", "title", "body", "uid", "eventId", "id", "ver",
                        "versionCode", "url", "probeId"}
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

        # المسار نفسه، مش أسماء المتغيرات: EventDetails ← NotifyText ← NotificationCenter.
        by_name = {os.path.basename(p): strip_comments(read(p)) for p in src}
        notify_text = by_name.get("NotifyText.kt", "")
        event_details = by_name.get("EventDetails.kt", "")
        event_poster = by_name.get("EventPoster.kt", "")
        notification_center = by_name.get("NotificationCenter.kt", "")
        if not all((notify_text, event_details, event_poster, notification_center)):
            bad.append("the EventDetails -> NotifyText -> NotificationCenter path is incomplete")
        else:
            compact_notify = re.sub(r"\s+", " ", notify_text)
            compact_center = re.sub(r"\s+", " ", notification_center)
            compact_poster = re.sub(r"\s+", " ", event_poster)
            if not re.search(
                    r"fun\s+forKind\s*\([^)]*details\s*:\s*Pair\s*<\s*String\s*,\s*String\s*>\s*\?",
                    compact_notify):
                bad.append("NotifyText.forKind does not accept EventDetails output")
            if not re.search(
                    r'details\?\.takeIf\s*\{\s*it\.first\.isNotBlank\(\)\s*&&\s*'
                    r'it\.second\.isNotBlank\(\)\s*&&\s*it\.second\s*!=\s*"افتح التطبيق للتفاصيل"',
                    compact_notify):
                bad.append("NotifyText does not reject empty or generic-only detail text")
            if not re.search(r'val\s+safeBody\s*=\s*body\.ifBlank\s*\{\s*"[^"]+"\s*\}', compact_notify):
                bad.append("NotifyText has no non-empty fallback body")
            if 'NotifyText.forKind(kind, by, log)' not in compact_center:
                bad.append("NotificationCenter.event bypasses NotifyText for EventDetails input")
            if not re.search(r"EventDetails\.booking\s*\(", event_poster) or \
                    not re.search(r"EventDetails\.payment\s*\(", event_poster):
                bad.append("booking/payment details are not built by EventDetails")
            for kind in ("BOOKING", "PAYMENT"):
                if not re.search(
                        r"NotificationCenter\.event\([^)]*NotifyText\.KIND_" + kind +
                        r"[^)]*\bdetails\b", compact_poster):
                    bad.append("%s detail output does not reach NotificationCenter.event" % kind.lower())
            for label, code in (("EventDetails", event_details), ("NotifyText", notify_text)):
                for m in re.finditer(r"\$\{?([A-Za-z_][A-Za-z0-9_]*)", code):
                    if re.search(r"(phone|mobile)", m.group(1), re.I):
                        bad.append("%s interpolates phone data into notification text" % label)
        # **النص العام ممنوع** (قراره 28/12 23:34: كل إشعار يعرّف نفسه). الفحص
        # القديم كان بيبص على أسماء المتغيرات بس، فمسار النص العام كان بيعدّي.
        # `NotifyText` مستثنى: عنده الجملة كمقارنة بيرفضها بيها، مش كنص بيتبعت.
        for p in notif:
            rel = os.path.relpath(p, root)
            if os.path.basename(p) == "NotifyText.kt":
                continue
            code = strip_comments(read(p))
            # **رقم الموبايل ممنوع بأي طريقة**: `$name` أو `+ name` أو جمع نصي —
            # الفحص القديم كان بيمسك الـ`$` بس، فـ`"ت: " + phone` كان بيعدّي.
            for m in re.finditer(r"[A-Za-z_][A-Za-z0-9_]*", code):
                if re.search(r"(phone|mobile)", m.group(0), re.I):
                    bad.append("%s uses %r in notification code" % (rel, m.group(0)))
                    break
            for lit in ("افتح التطبيق للتفاصيل", "افتح التنبيهات للتفاصيل"):
                if lit in code:
                    bad.append("%s still sends the generic line %r" % (rel, lit))
            for m in re.finditer(r'\$\{?([A-Za-z_][A-Za-z0-9_]*)', code):
                tok = m.group(1)
                # الأرقام والأسماء مسموحة بقراره؛ **رقم الموبايل لأ** — ده اللي بيتسرّب
                # لما حد يشوف شاشة مقفولة، وهو اللي لسه الفحص بيمنعه.
                if re.search(r"(phone|mobile)", tok, re.I):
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


    # ---- dark mode -------------------------------------------------------------------
    #
    # Everything below answers one question the other checks do not: **does every screen
    # take the dark palette, or does some part of it stay the colour it was in the light?**
    # The theme can only reach a colour that is read from it. A literal is a decision the
    # theme cannot change: the light choice stays on screen in dark mode, and the dark one
    # stays in the light. That is how a screen "has dark mode" everywhere except one bar.
    UI_DIR = "app/src/main/java/com/drbadr/myclinic/ui"
    # **البالِتات نفسها**: `Tokens.kt` و`Theme.kt` وأي ملف في `ui/skins/` (الثيمات
    # الجديدة كلها بالِتات: ألوان نهار وبالِت ليل في نفس الملف، فالسطر الخام فيها هو
    # التعريف نفسه مش لون مثبّت بيكسر الوضع الليلي). الفحص بيفضل شغال على كل شاشة.
    PALETTE_FILES = {"Tokens.kt", "Theme.kt"}
    PALETTE_DIRS = ("ui/skins",)

    def ui_files():
        out = []
        for base, dirs, files in os.walk(os.path.join(root, UI_DIR)):
            for f in files:
                if f.endswith(".kt"):
                    out.append(os.path.join(base, f))
        return sorted(out)

    def span_of(text, i):
        """The innermost call that contains this offset, plus the chain hung off it.

        A colour is judged with the expression that uses it, not with its own line: the
        gate for darkness usually sits in the `.copy(alpha = if (dark) …)` after the
        literal, and judging the literal alone would call that a fixed colour.
        """
        depth, j = 0, i - 1
        while j >= 0:
            c = text[j]
            if c == ")":
                depth += 1
            elif c == "(":
                if depth == 0:
                    break
                depth -= 1
            j -= 1
        start = j
        if start < 0:
            a = text.rfind("\n", 0, i) + 1
            b = text.find("\n", i)
            return text[a: b if b >= 0 else len(text)]
        depth, k = 0, start
        while k < len(text):
            if text[k] == "(":
                depth += 1
            elif text[k] == ")":
                depth -= 1
                if depth == 0:
                    break
            k += 1
        end = k + 1
        while True:
            m = re.match(r"\s*\.\s*\w+\s*\(", text[end:])
            if not m:
                break
            depth, q = 0, end + m.end() - 1
            while q < len(text):
                if text[q] == "(":
                    depth += 1
                elif text[q] == ")":
                    depth -= 1
                    if depth == 0:
                        break
                q += 1
            end = q + 1
        a = start
        while a > 0 and (text[a - 1].isalnum() or text[a - 1] in "_."):
            a -= 1
        return text[a:end]

    def function_body(text, signature):
        i = text.find(signature)
        if i < 0:
            return None
        ob = text.find("{", i)
        if ob < 0:
            return None
        depth = 0
        for k in range(ob, len(text)):
            if text[k] == "{":
                depth += 1
            elif text[k] == "}":
                depth -= 1
                if depth == 0:
                    return text[ob:k + 1]
        return None

    # S21 no screen paints a colour the dark palette cannot reach
    #
    # Two exemptions, both narrow and both printed in the detail:
    #   * anything under half opaque is a highlight or a shade, and the house glass is built
    #     from those in both modes (FrostedPanel's white hairline, the capsule's shadow). A
    #     30% white edge reads as glass on either background; a 55% one reads as a white ring
    #     on the dark one, which is why the search chip's border had to move.
    #   * the home hero is a fixed dark-teal card in both modes on purpose and by
    #     measurement: the brand teal turns bright in dark mode, and white ink on it would
    #     drop under 3:1. Its four colours are pinned by count, so a *new* fixed colour in
    #     that file still fails this check instead of hiding behind the old exemption.
    LIT = re.compile(r"Color\(\s*0x([0-9A-Fa-f]{8})\s*\)"
                     r"|Color\.(White|Black|Gray|LightGray|DarkGray)\b")
    # ١/١: الألوان الأربعة دي **اتنقلت من `Screens.kt` لموديل الثيم** (`SkinHero` في
    # `ui/skins/Skin.kt`، والافتراضي هو نفس الأرقام بالحرف). يعني الشاشة مابقالهاش لون
    # ثابت خالص، والقايمة بقت فاضية عن قصد — مش استثناء اتشال عشان الفحص يبقى أخضر:
    # أي لون ثابت جديد في `Screens.kt` هيفشل، وده اللي إحنا عايزينه.
    HERO = {"Screens.kt": (set(), 0)}
    files = ui_files()
    fixed, hero_seen = [], {}
    for path in files:
        base = os.path.basename(path)
        if base in PALETTE_FILES:
            continue
        rel_dir = os.path.relpath(os.path.dirname(path), root).replace(os.sep, "/")
        if any(rel_dir.endswith(d) or ("/" + d) in ("/" + rel_dir) for d in PALETTE_DIRS):
            continue
        text = strip_comments(read(path))
        rel = os.path.relpath(path, root)
        for m in LIT.finditer(text):
            val = ("0x" + m.group(1).upper()) if m.group(1) else m.group(2)
            ctx = span_of(text, m.start())
            if re.search(r"\b(dark|darkNow|isDark)\b|luminance|isSystemInDarkTheme", ctx):
                continue
            if "shadow(" in ctx:
                continue  # a shadow carries no content: it is a shade, not an ink
            alpha = int(m.group(1)[:2], 16) / 255.0 if m.group(1) else 1.0
            # the literal's own alpha, not the first one in the call: two whites in one
            # listOf() are two different colours
            am = re.match(r"\s*\)*\s*\.\s*copy\s*\(\s*alpha\s*=\s*([0-9.]+)f", text[m.end():m.end() + 60])
            if am:
                alpha = float(am.group(1))
            if alpha < 0.5:
                continue
            allowed = HERO.get(base)
            if allowed and val in allowed[0]:
                hero_seen.setdefault(base, []).append(val)
                continue
            fixed.append("%s:%d %s" % (rel, text[:m.start()].count("\n") + 1, val))
    for base, (vals, want) in HERO.items():
        got = len(hero_seen.get(base, []))
        if got != want:
            fixed.append("%s: %d reviewed fixed colour(s) left, expected %d — a new fixed colour "
                         "has to be gated by darkness, or measured and added to HERO" % (base, got, want))
    check("S21", "no_fixed_colour_ignores_the_dark_palette", "PASS" if not fixed else "FAIL",
          ("every surface and ink in %d ui file(s) is read from the palette or gated by darkness "
           "(translucent highlights and the reviewed hero aside)" % len(files))
          if not fixed else
          "these keep their light-mode colour in the dark theme: %s" % "; ".join(fixed[:6]))

    # S22 the dark palette is legible where the app actually uses it
    #
    # "Gold stays clear in the dark" is a number, not an opinion. Every pair below is a pair
    # the screens really paint (the palette's own roles), so this fails the day a dark colour
    # is nudged for looks and drops under the line. 4.5:1 is the text floor, 3:1 the floor
    # for an icon or a graphic. The capsule the open tab sits on is `glassVeil`, and that is
    # the pair the gold has to survive.
    def palette_of(name):
        body = strip_comments(read(os.path.join(root, UI_DIR, "Tokens.kt")))
        m = re.search(r"val %s = Palette\((.*?)\n\)" % name, body, re.S)
        if not m:
            return None
        out = {}
        for mm in re.finditer(r"(\w+)\s*=\s*Color\(0xFF([0-9A-Fa-f]{6})\)", m.group(1)):
            out[mm.group(1)] = mm.group(2)
        return out or None

    def rel_lum(h):
        def ch(c):
            c = c / 255.0
            return c / 12.92 if c <= 0.03928 else ((c + 0.055) / 1.055) ** 2.4
        r, g, b = (int(h[i:i + 2], 16) for i in (0, 2, 4))
        return 0.2126 * ch(r) + 0.7152 * ch(g) + 0.0722 * ch(b)

    def ratio(a, b):
        la, lb = rel_lum(a), rel_lum(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)

    pairs = [
        ("text", "bg", 4.5, "page text on the page"),
        ("text", "surface", 4.5, "card text on a card"),
        ("text", "surface2", 4.5, "row text on a chip"),
        ("muted", "surface", 4.5, "secondary text on a card"),
        ("muted", "bg", 4.5, "secondary text on the page"),
        ("primaryDark", "primaryWeak", 4.5, "the open drawer row's label"),
        ("accent", "surface", 4.5, "gold heading ink on a card"),
        ("accent", "accentWeak", 4.5, "gold ink on the gold chip"),
        ("onFill", "primary", 4.5, "the label inside a filled button"),
        ("onFill", "accent", 4.5, "the label inside a gold button"),
        ("danger", "dangerWeak", 4.5, "an error line on its chip"),
        ("warn", "warnWeak", 4.5, "a warning line on its chip"),
        ("ok", "okWeak", 4.5, "a paid line on its chip"),
        ("info", "infoWeak", 4.5, "an info line on its chip"),
        ("iconInk", "glassVeil", 3.0, "a closed tab's icon on the capsule"),
        ("text", "glassVeil", 4.5, "a closed tab's label on the capsule"),
        ("accent", "glassVeil", 4.5, "the open tab's gold on the capsule"),
        # the three frames he judges by — patient file, day queue, «خلص الحساب» — plus the
        # error log. Each pair is a colour those screens really draw on that fill.
        ("text", "accentWeak", 4.5, "a row's text on the gold chip (notifications off, debts)"),
        ("muted", "accentWeak", 4.5, "the second line on the gold chip"),
        ("text", "warnWeak", 4.5, "a waiting row's text on its chip"),
        ("text", "okWeak", 4.5, "a paid line on its chip"),
        ("text", "dangerWeak", 4.5, "an overdue line on its chip"),
        ("text", "infoWeak", 4.5, "an info line on its chip"),
        ("text", "primaryWeak", 4.5, "the read-only banner's text"),
        ("primaryDark", "surface", 4.5, "a queue time / a link on a card"),
        ("primaryDark", "surface2", 4.5, "the same on a chip"),
        ("primary", "surface", 4.5, "the brand teal as ink on a card"),
        ("ok", "surface", 4.5, "an amount paid on a card"),
        ("danger", "surface", 4.5, "an amount owed on a card"),
        ("ok", "surface2", 4.5, "the same on a chip"),
        ("danger", "surface2", 4.5, "the same on a chip"),
        ("warn", "surface2", 4.5, "a warning on a chip"),
        ("muted", "surface2", 4.5, "a caption on a chip"),
        ("accent", "bg", 4.5, "gold ink on the page itself"),
    ]
    dark_p = palette_of("DarkPalette")
    if not dark_p:
        check("S22", "dark_palette_is_legible", "NOT-TESTED",
              "DarkPalette could not be read out of Tokens.kt, so nothing was measured")
    else:
        weak = []
        gold = 0.0
        for fg, bg, floor, why in pairs:
            if fg not in dark_p or bg not in dark_p:
                weak.append("palette has no %s or no %s" % (fg, bg))
                continue
            r = ratio(dark_p[fg], dark_p[bg])
            if fg == "accent" and bg == "glassVeil":
                gold = r
            if r < floor:
                weak.append("%s on %s = %.2f:1, floor %.1f (%s)" % (fg, bg, r, floor, why))
        check("S22", "dark_palette_is_legible", "PASS" if not weak else "FAIL",
              ("%d ink/fill pairs used by the screens; the gold accent on the dark capsule is "
               "%.2f:1, and the darkest ink on it is %.2f:1"
               % (len(pairs), gold,
                  min(ratio(dark_p[a], dark_p[b]) for a, b, _, _ in pairs
                      if a in dark_p and b in dark_p)))
              if not weak else "; ".join(weak[:6]))

    # S23 the open tab's ink in dark mode is the palette's gold
    #
    # The bar's gold was measured against the *white* capsule and written down as a fixed
    # pair (A67F26 icon, 7F6119 label). On the dark capsule the label lands at 2.97:1 — an
    # 11sp word that cannot be read — which is the one place the doctor looks every time he
    # opens the app. The palette already has a gold for the dark surface; this is what makes
    # the bar use it, and it fails the gate if someone puts the fixed pair back.
    bar = function_body(strip_comments(read(os.path.join(root, UI_DIR, "Shell.kt"))), "fun ClinicBottomBar(")
    if bar is None:
        check("S23", "dark_tab_ink_is_the_palette_gold", "NOT-TESTED",
              "ClinicBottomBar could not be found in Shell.kt")
    else:
        uses = bar.count("p.accent")
        ungated = []
        for m in re.finditer(r"Color\(\s*0x(?:A67F26|7F6119)\s*\)", bar):
            if not re.search(r"\b(dark|darkNow)\b", span_of(bar, m.start())):
                ungated.append(bar[:m.start()].count("\n") + 1)
        ok = uses >= 2 and not ungated
        check("S23", "dark_tab_ink_is_the_palette_gold", "PASS" if ok else "FAIL",
              "the open tab's icon and label both read the palette's gold in dark mode (%d use(s))"
              % uses if ok else
              "the open tab keeps its light-mode gold in the dark: %s"
              % ("fixed gold at line(s) %s of ClinicBottomBar" % ", ".join(str(n) for n in ungated)
                 if ungated else "the palette's gold is not used for the tab ink"))

    # S24 a screen composed outside the glass shell paints its own background
    #
    # `android:windowBackground` is #0B0B0B in both modes (the old app's status bar), and
    # `MaterialTheme` paints nothing. The sign-in screen is composed before the glass
    # backdrop exists, so it showed the window: in the light theme its clinic name and its
    # two hint lines were dark ink on near-black — the 2.70:1 that was on the list. A screen
    # that paints no background has no dark mode to be part of.
    outside = {
        "auth/SignInScreen.kt": (r"\.background\(\s*p\.bg\s*\)", "p.bg"),
        "Lock.kt": (r"color\s*=\s*MaterialTheme\.colorScheme\.background", "colorScheme.background"),
    }
    bare = []
    for rel, (rx, want) in outside.items():
        body = strip_comments(read(os.path.join(root, UI_DIR, rel)))
        if not re.search(rx, body):
            bare.append("%s paints no %s behind itself, so the #0B0B0B window shows through "
                        "and the palette's ink lands on it" % (rel, want))
    check("S24", "screen_outside_the_shell_paints_its_background", "PASS" if not bare else "FAIL",
          "the sign-in screen and the lock screen paint the palette's own background"
          if not bare else "; ".join(bare))

    # S25 nothing the doctor reads shows a 24-hour clock
    #
    # `patch1-time-assertion-a9057ea4` searched the tree for the *absence* of a 24-hour time
    # with a pattern that also accepted «16:30», so it went green on a tree that printed
    # «2026-12-27 18:42» in the Drive restore list — the one screen that asks "which backup
    # do I restore?". A check that cannot fail is not a check. This one is three things:
    #   (a) a scan of app/src/main for a clock built anywhere but core/Fmt.kt,
    #   (b) an explicit allowance list, one reason each, for the two places that must build a
    #       24-hour string and are never read as a clock (the shared `time` field, file names),
    #   (c) a self-test: the same scan is run over a known-bad fixture and must catch it, and
    #       over an allowed one and must not. If (c) fails the check reports FAIL, not PASS.
    CLOCK = [
        (re.compile(r'%02d:%02d'), "a clock built with String.format"),
        (re.compile(r'SimpleDateFormat\s*\('), "SimpleDateFormat follows the device language"),
        (re.compile(r'ofPattern\s*\(\s*"[^"]*[Hh][^"]*[mM]'), "a DateTimeFormatter pattern that prints an hour"),
        (re.compile(r'replace\s*\(\s*"T"\s*,\s*"\s*"\s*\)'), "an ISO timestamp cut down for display"),
        # only on a timestamp-shaped receiver: DeviceRegistry hashes an id with substring(0, 16)
        (re.compile(r'(?:Time|At)\s*\.\s*(?:take|substring)\s*\(\s*(?:0\s*,\s*)?16\s*\)'),
         "an ISO timestamp cut down to a clock"),
    ]
    ALLOWED_24H = [
        ("FirestoreRepo.kt", "%02d:%02d",
         "the shared `time` field, written as HH:mm because the web page reads it with \\d"),
        ("BackupWorker.kt", "yyyy-MM-dd-HHmm",
         "the Drive backup file name, never shown as a clock"),
        ("BackupPage.kt", "yyyyMMddHH",
         "the Drive backup file name, never shown as a clock"),
        ("BackupContract.kt", "yyyyMMdd-HHmmss",
         "the verified backup file name (UTC), never read back and never shown as a clock"),
    ]

    def scan_clock(text, filename):
        """Every 24-hour clock in `text` that is not on the allowance list for this file."""
        hits = []
        for n, line in enumerate(text.splitlines(), 1):
            for rx, why in CLOCK:
                if not rx.search(line):
                    continue
                if any(filename == f and tok in line for f, tok, _ in ALLOWED_24H):
                    continue
                hits.append((n, why, line.strip()[:90]))
                break  # one report per line, not one per pattern
        return hits

    # (c) the self-test first: the scan has to catch what it exists to catch, and to leave
    # the two allowed name/field builders alone. A scan that flags everything is as useless
    # as one that flags nothing.
    fixtures = [
        ("BackupPage.kt", 'val s = String.format(Locale.US, "%02d:%02d", h, m)', True),
        ("BackupPage.kt", 'CardHint(f.modifiedTime.take(16).replace("T", " "))', True),
        ("SomeScreen.kt", 'val t = now.format(DateTimeFormatter.ofPattern("HH:mm"))', True),
        ("BackupPage.kt", 'val stamp = now.format(DateTimeFormatter.ofPattern("yyyyMMddHH"))', False),
        ("FirestoreRepo.kt", 'return String.format(java.util.Locale.US, "%02d:%02d", t.hour, t.minute)', False),
    ]
    blind = []
    for fname, line, want in fixtures:
        caught = bool(scan_clock(line, fname))
        if want and not caught:
            blind.append("the scan does not see «%s»" % line)
        if not want and caught:
            blind.append("the scan flags «%s», which is allowed" % line)
    if blind:
        check("S25", "no_twenty_four_hour_clock_in_the_ui", "FAIL",
              "the scan cannot tell a 24-hour clock from a 12-hour one, so a green S25 would "
              "prove nothing: " + "; ".join(blind))
    else:
        ui = [p for p in src if "/app/src/main/" in p.replace("\\", "/")
              and not p.endswith("core/Fmt.kt")]
        found = []
        for p in ui:
            for n, why, line in scan_clock(strip_comments(read(p)), os.path.basename(p)):
                found.append("%s:%d %s («%s»)" % (os.path.relpath(p, root), n, why, line))
        # and the one formatter itself must still print ص/م with the non-breaking space
        fmt = read(os.path.join(root, "app/src/main/java/com/drbadr/myclinic/core/Fmt.kt"))
        suffix_bad = []
        if '"ص"' not in fmt or '"م"' not in fmt:
            suffix_bad.append("core/Fmt.kt no longer appends ص/م")
        if "\\u00A0" not in fmt:
            suffix_bad.append("core/Fmt.kt lost the non-breaking space before ص/م (SPEC 107)")
        bad = found + suffix_bad
        check("S25", "no_twenty_four_hour_clock_in_the_ui", "PASS" if not bad else "FAIL",
              ("%d UI file(s): every clock is built in Fmt.kt, and Fmt.kt still prints ص/م"
               % len(ui)) if not bad else "; ".join(bad[:6]))


    # S27 every dialog opens onto a themed surface, and the error log is drawn from the palette
    #
    # The sign-in screen's bug was a screen that painted nothing and showed the window; a
    # `Dialog` has the same door. Compose gives a dialog its own window, and a body that does
    # not open a `Surface` draws on whatever that window is — which is not the palette. Every
    # `Surface` takes `colorScheme.surface` unless it is given a colour, and a given colour
    # cannot be a fixed one (S21). So the rule is small and complete: a custom `Dialog` must
    # open onto a `Surface`, and the error log must read the palette like every other screen.
    bare, dialogs = [], 0
    for path in files:
        text = strip_comments(read(path))
        rel = os.path.relpath(path, root)
        # `Dialog(` and `window.Dialog(` both count; `AlertDialog(` and `PaymentDialog(` are
        # other things, and the letter before the D is what tells them apart.
        for m in re.finditer(r"(?<![A-Za-z0-9_])Dialog\(", text):
            dialogs += 1
            body = text[m.end():m.end() + 400]
            if "Surface(" not in body:
                bare.append("%s:%d opens a Dialog that paints no Surface"
                            % (rel, text[:m.start()].count("\n") + 1))
    diag = strip_comments(read(os.path.join(root, UI_DIR, "settings/DiagnosticsPage.kt")))
    if "LocalPalette" not in diag and "MaterialTheme.colorScheme" not in diag:
        bare.append("settings/DiagnosticsPage.kt: the error log reads no palette, so it "
                    "cannot take the dark theme")
    check("S27", "dialogs_and_error_log_take_the_palette", "PASS" if not bare else "FAIL",
          ("%d custom dialog(s) open onto a Surface, and the error log reads the palette"
           % dialogs) if not bare else "; ".join(bare[:6]))

    # S29 the glass is real frost, not a translucent box
    #
    # The doctor rejected "liquid glass" twice, and the third attempt shipped a panel whose
    # fill was 0.46 alpha with no blur at all: the patient names and prices of the list behind
    # it read straight through the menu items. `Modifier.blur` cannot fix that - it blurs the
    # element, not what is behind it - so this check pins the mechanism that can: a capture of
    # the window drawn by hand (never PixelCopy, which would pick up another app's window), at
    # quarter scale, one box pass, painted inside the panel under the tint, with a shadow, a
    # sheen and a solid fallback when animators are off.
    glass_p, frost_p = os.path.join(root, UI_DIR, "Glass.kt"), os.path.join(root, UI_DIR, "Frost.kt")
    g_bad = []
    if not os.path.exists(frost_p):
        g_bad.append("ui/Frost.kt is missing, so nothing captures the layer behind the panel")
        frost = ""
    else:
        frost = strip_comments(read(frost_p))
        for need, why in (
            ("Bitmap.createBitmap", "the window is never drawn into a bitmap"),
            ("view.draw(", "the capture does not draw our own view tree"),
            ("FLAG_SECURE", "a window marked secure could still be captured"),
        ):
            if need not in frost:
                g_bad.append("ui/Frost.kt: %s" % why)
        for bad_call, why in (
            ("PixelCopy", "PixelCopy grabs whatever is on screen, including another app's window"),
            ("compress(", "the capture is written out as an image file"),
            ("FileOutputStream", "the capture is written to disk"),
        ):
            if bad_call in frost:
                g_bad.append("ui/Frost.kt: %s" % why)
        if "fun blur(" not in frost:
            g_bad.append("ui/Frost.kt: no box blur, so the capture is painted sharp")
    glass = strip_comments(read(glass_p))
    panel = function_body(glass, "fun FrostedPanel(") or ""
    spec = function_body(glass, "object GlassSpec") or ""
    if not panel:
        g_bad.append("ui/Glass.kt: FrostedPanel is gone")
    else:
        if "drawImage(" not in panel or "srcOffset" not in panel:
            g_bad.append("FrostedPanel paints no capture of the layer behind it")
        if "drawRect(" not in panel or "veil" not in panel:
            g_bad.append("FrostedPanel paints no tint over the capture")
        if ".blur(" in panel or "Modifier.blur" in panel:
            g_bad.append("FrostedPanel blurs itself again, which is the bug this check exists for")
        if "drawOutline(" not in panel:
            g_bad.append("FrostedPanel has no hairline border")
        if "shadow(" not in panel:
            g_bad.append("FrostedPanel has no shadow, so nothing lifts it off the list")

    def spec_num(name, default=None):
        m = re.search(r"const val %s\s*=\s*([0-9.]+)f?" % name, spec)
        return float(m.group(1)) if m else default

    if not spec:
        g_bad.append("ui/Glass.kt: GlassSpec is gone, so the glass numbers have no single home")
    else:
        scale = spec_num("CAPTURE_SCALE")
        if scale != 0.25:
            g_bad.append("the capture is not at quarter scale (%s)" % scale)
        if (spec_num("BLUR_RADIUS", 0) or 0) < 4:
            g_bad.append("the blur radius is too small to hide the text behind the panel")
        for name in ("VEIL_DARK", "VEIL_LIGHT"):
            v = spec_num(name)
            if v is None or not (0.72 <= v <= 0.80):
                g_bad.append("%s is %s, outside the 0.72-0.80 the panel has to sit in" % (name, v))
        sh = spec_num("SHADOW_DP")
        if sh is None or not (20 <= sh <= 24):
            g_bad.append("the shadow is %sdp, not 20-24dp" % sh)
        al = spec_num("SHADOW_ALPHA")
        if al is None or abs(al - 0.28) > 0.02:
            g_bad.append("the shadow is %s black, not about 28%%" % al)
        ms = spec_num("SHEEN_MS")
        if ms is None or not (150 <= ms <= 200):
            g_bad.append("the sheen is %sms, not 150-200ms" % ms)
        if "frost = false" not in spec or "sheenMs = 0" not in spec:
            g_bad.append("reduce motion does not fall back to a solid panel")
        if "frost = true" not in spec:
            g_bad.append("the normal opening never asks for a capture")
    check("S29", "glass_is_real_frost", "PASS" if not g_bad else "FAIL",
          ("the panel paints a quarter-scale box-blurred capture of our own window under the "
           "tint, with a 22dp shadow, a 180ms sheen and a solid fallback")
          if not g_bad else "; ".join(g_bad[:6]))

    # S28 the pin on the shipping branch actually guards the APK
    #
    # `.github/signing-pin.txt` was written on main and nothing read it, so it guarded nothing:
    # a build signed with another key would have passed every check. The pin is the certificate
    # the doctor's Drive client is registered against, so a silent key change breaks Drive for
    # him and then looks like an app bug. This reads the certificate out of the APK's v2
    # signature block and compares it with the pin: a missing pin fails, a different
    # certificate fails, and with no APK there is nothing to compare.
    def cert_sha256_from_apk(path):
        """SHA-256 of the DER of the first certificate in the APK Signature Scheme v2 block."""
        with open(path, "rb") as f:
            data = f.read()
        with zipfile.ZipFile(path) as z:
            cd = z.start_dir
        if data[cd - 16:cd] != b"APK Sig Block 42":
            raise ValueError("no APK Signing Block before the central directory, so the APK is not v2-signed")
        size = struct.unpack("<Q", data[cd - 24:cd - 16])[0]
        pos, end, v2 = cd - 8 - size + 8, cd - 24, None
        while pos + 12 <= end:
            ln = struct.unpack("<Q", data[pos:pos + 8])[0]
            if struct.unpack("<I", data[pos + 8:pos + 12])[0] == 0x7109871a:
                v2 = data[pos + 12:pos + 8 + ln]
                break
            pos += 8 + ln
        if v2 is None:
            raise ValueError("the APK carries no v2 signature block")

        def lp(buf, off):
            n = struct.unpack("<I", buf[off:off + 4])[0]
            return buf[off + 4:off + 4 + n], off + 4 + n

        signers, _ = lp(v2, 0)
        signer, _ = lp(signers, 0)
        signed, off = lp(signer, 0)
        _, off = lp(signed, 0)          # digests
        certs, _ = lp(signed, off)
        cert, _ = lp(certs, 0)
        return hashlib.sha256(cert).hexdigest()

    def pin_problem(pin_text, cert_sha):
        """None when the pin names the certificate that signed the APK, else why it does not."""
        m = re.search(r"^\s*SHA256:\s*([0-9A-Fa-f:]+)\s*$", pin_text, re.M)
        if not m:
            return "the pin file has no SHA256: line, so nothing can be compared against it"
        want = m.group(1).replace(":", "").lower()
        if want != cert_sha:
            return "the APK is signed by %s, and the pin says %s" % (cert_sha, want)
        return None

    # (c) the comparison first: one that cannot tell a different certificate from the pinned
    # one would print a green S28 over a silent key change.
    pinned = "5885dbc0939070fff998d2ffca6ffb380c130d58fe765cba91d6996c8fb45f16"
    blind = []
    if pin_problem("SHA256: %s\n" % pinned, pinned) is not None:
        blind.append("it rejects the pinned certificate")
    if pin_problem("SHA256: 5885dbc0939070fff998d2ffca6ffb380c130d58fe765cba91d6996c8fb45f17\n", pinned) is None:
        blind.append("it accepts a certificate one digit off")
    if pin_problem("SHA1: f6b3d76e0cfdf59d39a9fba7c1b4ba4ebc80f0c4\n", pinned) is None:
        blind.append("it accepts a pin with no SHA256 line")
    if pin_problem("SHA256: 58:85:DB:C0:93:90:70:FF:F9:98:D2:FF:CA:6F:FB:38:0C:13:0D:58:FE:76:5C:BA:91:D6:99:6C:8F:B4:5F:16\n", pinned) is not None:
        blind.append("it cannot read a colon-separated fingerprint")
    pin_path = os.path.join(root, ".github/signing-pin.txt")
    if blind:
        check("S28", "signing_pin_guards_the_apk", "FAIL",
              "the comparison cannot tell the pinned certificate from another, so a green S28 "
              "would prove nothing: " + "; ".join(blind))
    elif not os.path.exists(pin_path):
        check("S28", "signing_pin_guards_the_apk", "FAIL",
              ".github/signing-pin.txt is not on this branch, so nothing checks which key signs "
              "the build, and a silent key change would reach the doctor's phone")
    elif not ((signing_apk or apk) and os.path.exists(signing_apk or apk)):
        check("S28", "signing_pin_guards_the_apk", "NOT-APPLICABLE",
              "no --apk given, so the signing certificate was not read")
    else:
        try:
            got = cert_sha256_from_apk(signing_apk or apk)
        except Exception as e:
            check("S28", "signing_pin_guards_the_apk", "FAIL",
                  "could not read the signing certificate: %s" % e)
        else:
            why = pin_problem(read(pin_path), got)
            check("S28", "signing_pin_guards_the_apk", "PASS" if why is None else "FAIL",
                  ("the APK is signed by the pinned certificate (%s…)" % got[:16])
                  if why is None else why)

    # S30 the instant poll is reachable, and it never runs on the caller's thread
    #
    # The first version of this feature put `InstantPoll.ping(...)` on the line AFTER
    # `return write(...)` in eight save functions. Kotlin compiles that with a warning and
    # the call never happens: the save works, the notification is one minute late, and
    # nothing anywhere says why. The harness caught it (a payment wrote and no call left),
    # this check keeps it caught.
    poll_bad = []
    poll_sites = 0
    for p in src:
        if not p.endswith(".kt"):
            continue
        body = strip_comments(read(p))
        lines = body.splitlines()
        for n, line in enumerate(lines):
            if "InstantPoll.ping(" not in line:
                continue
            poll_sites += 1
            # The statement before the ping can be a multi-line call (`return write(`
            # on its own line, `))` four lines later). Walking back one line only reads
            # `))` and passes the bug — so walk back to where the statement starts:
            # keep going while the parens are still open.
            prev = ""
            back = n - 1
            while back >= 0 and not lines[back].strip():
                back -= 1
            depth = 0
            while back >= 0:
                depth += lines[back].count(")") - lines[back].count("(")
                if depth <= 0:
                    prev = lines[back].strip()
                    break
                back -= 1
            if prev.startswith("return "):
                poll_bad.append("%s:%d the ping sits after a return" % (os.path.relpath(p, root), n + 1))
    core_poll = os.path.join(root, "app/src/main/java/com/drbadr/myclinic/core/InstantPoll.kt")
    if not os.path.exists(core_poll):
        poll_bad.append("core/InstantPoll.kt is gone, but save functions still call it")
    else:
        body = strip_comments(read(core_poll))
        if re.search(r"fun ping\(", body) is None:
            poll_bad.append("InstantPoll has no ping()")
        else:
            ping_body = body.split("fun ping(", 1)[1]
            ping_body = ping_body[:ping_body.find("\n    }")]
            for forbidden in ("openConnection", "HttpURLConnection", "latch.await", ".get()"):
                if forbidden in ping_body:
                    poll_bad.append("ping() itself does %r — that would run on the caller's thread"
                                    % forbidden)
            if "scope.launch" not in ping_body:
                poll_bad.append("ping() does not hand the work to the IO scope")
    check("S30", "instant_poll_is_reachable_and_off_the_caller_thread",
          "PASS" if not poll_bad else "FAIL",
          ("%d ping site(s), each one reachable, and ping() only launches" % poll_sites)
          if not poll_bad else "; ".join(poll_bad[:6]))

    # S31 سجل النشاط بينادي السكريبت برضه
    #
    # الصفحة بتنادي السكريبت بعد كل كتابة، فتنبيهاتها بتوصل في نفس الثانية. التطبيق كان
    # بيكتب مستند السجل (`audit`) وماينداش، فحدث المساعد كان بيوصل مع مؤقت الدقيقة:
    # السجل ٢٣:٥٨ والرسالة ٠٠:٠٢:٣١. النداء مربوط بمستمع النجاح — قبل النجاح المستند
    # لسه مش في السحابة، والنداء كان هيعدّي على حاجة مش موجودة.
    audit_path = os.path.join(root, "app/src/main/java/com/drbadr/myclinic/core/Audit.kt")
    audit_why = []
    if not os.path.exists(audit_path):
        audit_why.append("core/Audit.kt is gone")
    else:
        body = strip_comments(read(audit_path))
        at = body.find("private fun put(")
        if at < 0:
            audit_why.append("Audit.put() is gone")
        else:
            end = body.find("\n    }", at)
            put_body = body[at:] if end < 0 else body[at:end]
            if "addOnSuccessListener" not in put_body:
                audit_why.append("Audit.put() has no success listener")
            elif "InstantPoll.ping(" not in put_body:
                audit_why.append("Audit.put() never pings: the activity alert waits for the timer")
            else:
                ok_at = put_body.find("addOnSuccessListener")
                ping_at = put_body.find("InstantPoll.ping(")
                if ping_at < ok_at:
                    audit_why.append("the ping is not inside the success listener")
    check("S31", "audit_write_pings_the_script_on_success",
          "PASS" if not audit_why else "FAIL",
          "Audit.put() calls InstantPoll.ping() after the document is written"
          if not audit_why else "; ".join(audit_why))

    # S32 كل ملف SharedPreferences في التطبيق متصنّف: بيتنضّف مع الحساب ولا بتاع التليفون
    #
    # العيب اللي الفحص ده بيحرسه (مراجعة أمان ١/١): الخروج كان بيسيب توكن درايف وكاش
    # هوية وأسماء مرضى ومبالغ على القرص، لأن التنضيف كان بيعرف ملفين تلاتة وكل ملف جديد
    # كان بيتضاف من غير ما حد يسأل «ده بيتنضّف ولا لأ؟». القرار دلوقتي في
    # `core/SessionWipe.kt` (ACCOUNT_PREFS)، والفحص بيمنع ملف جديد يعدّي من غير قرار:
    # يا في قايمة الحساب، يا في قايمة «بتاع التليفون» بسبب مكتوب هنا.
    DEVICE_PREFS = {
        "clinic": "الثيم والقفل بعد كام دقيقة؛ إزاحة الشاشة وآخر مسار بيتشالوا منهم بس",
        "clinic_live": "مفتاح خدمة التنبيهات على الجهاز",
        "clinic_bio": "البصمة مسلّحة ولا لأ (بتتقفل مع الخروج في AppState.signOut)",
        "clinic_secrets": "خزنة Keystore لتوكن درايف؛ التوكن بيتشال من SessionWipe/DriveAuth",
        "clinic_account": "آخر uid فتح على الجهاز — علامة صغيرة بتخلّي «حساب تاني» يتعرف",
        "clinic_settings": "قرار المزامنة لكل حساب بيفضل، والباقي بيتشال (forgetAccountPrefs)",
        "outbox": "دفعات اتاخدت ومش وصلت السحابة — مسحها = فلوس ضاعت، ومشفّرة عند الراحة",
        # ٢/١/٢٠٢٧: شاشة «أول مرة» — «ظهرت» و«الخطوة دي اتخطّت» للجهاز ده. مفيش فيها
        # ولا اسم ولا مبلغ، وبتتعلق بإعداد التليفون نفسه، فمسحها مع الخروج كان
        # هيرجّع الشاشة كل ما حد يخرج ويدخل على نفس الموبايل.
        "clinic_first_run": "إعداد أول مرة على الجهاز: ظهرت، ومين اتخطى — مفيش بيانات مرضى",
        # **جهاز مش حساب** (قرار الأب ٢/١): «التليفون ده ابلّغ عن النسخة كذا» حقيقة
        # عن الجهاز. مسحها مع الخروج بيرجّع نفس تنبيه التحديث كل مرة يدخل.
        "clinic_update_notice": "آخر نسخة اتُبلّغ عنها على الجهاز ده — رقم نسخة، مفيش بيانات مرضى",
        "clinic_pwd_v2": "علامة «عمل باسورد جديد» — بولين done_<uid>، مافيهاش بيانات مرضى، "
                         "ومسحها بيرجّع «غيّر الباسورد» للمساعد بعد كل خروج (قرار الأب ١/١)",
        # جسر الحزمة الجديدة (`MigrationBridge`): رقم نسخة البانر اللي اتقفل عليه بس.
        # مافيهوش أي بيانات عيادة، ومسحه أسوأ حاجة تحصل = البانر يرجع مرة واحدة.
        # **مش** بيتشال مع الحساب: النقل للحزمة الجديدة حاجة بتاعة الجهاز، مش الحساب.
        "migration_bridge": "رقم نسخة البانر اللي اتقفل عليه (جسر الحزمة الجديدة) — جهاز مش حساب",
        "backup_contract": "معرّف الجهاز وآخر نسخة متحققة (أعداد وبصمة، مش بيانات مرضى) — "
                           "بيفضل بعد الخروج عشان «آخر نسخة إمتى» يفضل صح على الجهاز ده",
        "restore_progress": "عدّاد السجلات اللي اتكتبت في استرجاع جاي في النص — رقم واحد، "
                            "مافيهوش اسم ولا مبلغ ولا أي بيانات مريض",
        "clinic_handoff": "علامة «اتنقل» — بتاعة التطبيق على التليفون ده مش الحساب: "
                          "بعد ما تتحط، القديم مابيكتبش تاني. مسحها مع الخروج كان هيرجّع "
                          "الكتابة على جهاز اتقفل (قاعدة المفتاح الواحد)",
    }
    wipe_path = os.path.join(root, "app/src/main/java/com/drbadr/myclinic/core/SessionWipe.kt")
    if not os.path.exists(wipe_path):
        check("S32", "every_prefs_file_is_classified", "FAIL",
              "core/SessionWipe.kt is gone, so nothing says which files hold account data")
    else:
        wipe_body = strip_comments(read(wipe_path))
        block = wipe_body.split("ACCOUNT_PREFS", 1)[1] if "ACCOUNT_PREFS" in wipe_body else ""
        account = set(re.findall(r'"([a-z0-9_\-]+)"', block.split(")", 1)[0]))
        found = set()
        for p in src:
            body = strip_comments(read(p))
            for m in re.finditer(r'getSharedPreferences\(\s*"([^"]+)"', body):
                found.add(m.group(1))
            for m in re.finditer(r'const val (?:PREFS|PREFS_CLOUD)\w*\s*=\s*"([^"]+)"', body):
                found.add(m.group(1))
        unclassified = sorted(found - account - set(DEVICE_PREFS))
        stale = sorted(account - found)
        why = []
        if unclassified:
            why.append("no decision for: %s" % ", ".join(unclassified))
        if stale:
            why.append("SessionWipe clears files that do not exist: %s" % ", ".join(stale))
        check("S32", "every_prefs_file_is_classified", "PASS" if not why else "FAIL",
              ("%d prefs file(s): %d cleared with the account, %d device-only with a stated reason"
               % (len(found), len(account & found), len(set(DEVICE_PREFS) & found)))
              if not why else "; ".join(why))

    # S33 سجل الأحداث: مقروء على جهاز المدير بس، وكل سطر ليه صاحبه
    #
    # القواعد في السحابة (clinic-app/firestore.rules) بقت `read: if isAdmin(cid)`،
    # والكتابة باسم صاحبها (`byUid == request.auth.uid`) وبلا تعديل ولا مسح. الفحص ده
    # بيحرس نصف التطبيق من نفس القاعدة، عشان التطبيق مايبقاش بيعرض السجل على مساعد
    # حتى لو القاعدة اتغيّرت يوم، ومايبقاش بيكتب سطر من غير صاحبه.
    audit_why = []
    if not os.path.exists(audit_path):
        audit_why.append("core/Audit.kt is gone")
    else:
        body = strip_comments(read(audit_path))
        if "if (who == null) return null" not in body:
            audit_why.append("Audit.write() accepts a missing actor, so a row can have no owner")
        if re.search(r'"byUid"\s+to\s+uid', body) is None:
            audit_why.append("the audit document no longer carries byUid, so the rule cannot name the writer")
        feed = body.split("object AuditFeed", 1)[1] if "object AuditFeed" in body else ""
        if "NotifyGate.isManager(ctx)" not in feed:
            audit_why.append("AuditFeed no longer asks whether this is the manager's device")
    check("S33", "audit_is_owned_and_manager_only", "PASS" if not audit_why else "FAIL",
          "every audit row names its writer, and the feed only runs on the manager's device"
          if not audit_why else "; ".join(audit_why))

    # S34 مُرسل الإشعارات: مسار فايرستور الصح، والفشل مايسكتش
    #
    # ١/١/٢٠٢٧: صفر إشعارات من التطبيق لأسابيع. السبب كان سطر واحد في `queryNew`:
    # `firestore()` بتحط `…/documents/` قبل المسار، والمسار كان بيبدأ بـ
    # `projects/<id>/databases/(default)/documents/` كمان — فبقى مكرر، وفايرستور رد
    # 400، والدالة رجعت []، والجولة عدّت كأن مفيش جديد. الاختبار اللي كان ناقص:
    # مفيش حاجة بتقيس المُرسل، لأنه ملف Apps Script بره بناء أندرويد.
    sender_path = os.path.join(root, "sender", "fcm-sender.gs")
    sender_why = []
    if not os.path.exists(sender_path):
        sender_why.append("sender/fcm-sender.gs is gone")
    else:
        body = read(sender_path)
        # أي نداء لـ`firestore()` بمسار بيبدأ بـprojects/ = الأساس بيتحط مرتين.
        if re.search(r"firestore\(\s*'(?:GET|POST|DELETE|PATCH|PUT)'\s*,\s*'projects/", body):
            sender_why.append("a firestore() call passes a path that already starts with projects/, so the base is doubled")
        if ":runQuery'" not in body:
            sender_why.append("no runQuery call at all")
        # الشكل اللي وقع: المسار متبني من `parent` الكامل (فيه projects/…/documents/)
        # و`firestore()` بتحط الأساس فوقه. ده بالظبط الـ400 اللي وقّف كل الإشعارات.
        if re.search(r"firestore\(\s*'POST'\s*,\s*parent\b", body):
            sender_why.append("the runQuery path is built from the full parent, so firestore() doubles projects/…/documents/")
        if "parent:" not in body:
            sender_why.append("runQuery carries no parent, so the collection cannot be resolved")
        if "runQuery ' + collection + ' failed" not in body:
            sender_why.append("a failed query is silent again: nothing is logged when the read fails")
        if "seedCursors(props)" not in body:
            sender_why.append("no first-run cursor seeding: a fresh install would push every old booking")
        if "(row.createdAt || row.updatedAt)" not in body:
            sender_why.append("eventId no longer matches EventLog.key (createdAt), so a booking is announced twice")
    check("S34", "push_sender_reads_the_right_path", "PASS" if not sender_why else "FAIL",
          "runQuery posts to clinics/main2:runQuery with a parent, and a failed read is logged"
          if not sender_why else "; ".join(sender_why))

    # S35 الفحص التقاطعي: الأخطاء اللي بتكسر البناء بعد ١٥ دقيقة في الطابور
    #
    # الكومبايلر بيلقطهم، بس بعد رَن كامل. الفحص ده بيلقطهم في ثواني:
    #   A  private على المستوى الأعلى بيتنادى من ملف تاني
    #   B  internal بيكشف نوع private في توقيعه
    #   C  پاراميتر كونستراكتور من غير val بيتقرا جوه دالة
    # D (استيراد مش مستخدم) وE (إكستنشن من غير مستقبِل) تحذيرات، مش أخطاء.
    # **نقاطه العمياء:** المستقبِل الضمني من لامدا (`Row { }` · `drawBehind { }`)،
    # والمستقبِل من `interface`، وأي حاجة محتاجة استنتاج أنواع. مش بديل عن البناء.
    cross_script = os.path.join(root, "gate/static_cross_check.py")
    cross_why = []
    cross_note = ""
    if not os.path.exists(cross_script):
        cross_why.append("gate/static_cross_check.py is gone")
    else:
        import subprocess
        try:
            out = subprocess.run(
                [sys.executable, cross_script, os.path.join(root, "app/src/main/java")],
                capture_output=True, text=True, timeout=120
            ).stdout
            counts = dict(re.findall(r"^== ([A-E]): (\d+)$", out, re.M))
            if not counts:
                cross_why.append("the cross check printed no summary")
            else:
                for cid, what in (("A", "a private declaration called from another file"),
                                  ("B", "an internal declaration exposing a private type"),
                                  ("C", "a constructor parameter without val read inside a method")):
                    if int(counts.get(cid, "0")) > 0:
                        cross_why.append("%d %s" % (int(counts[cid]), what))
                cross_note = ("A/B/C are zero (D %s unused imports, E %s extension receivers, "
                              "both warnings)" % (counts.get("D", "?"), counts.get("E", "?")))
        except Exception as e:
            cross_why.append("the cross check did not run: %s" % e)
    check("S35", "cross_file_visibility_is_sound", "PASS" if not cross_why else "FAIL",
          cross_note if not cross_why else "; ".join(cross_why))

    # S36 مقاس النص: الكثافة بتتضرب مرة واحدة، مش مرتين
    #
    # العنوان في شاشة المرضى كان مكتوب `(v * density.density / density.fontScale).sp`.
    # الرقم ده بيتضرب في الكثافة بإيده، وبعدها `sp` بيتحول لبكسل بالكثافة تاني وقت
    # الرسم — فالنص بيطلع density² بدل density. على جهاز كثافته ٢٫٥: عنوان 19sp
    # اتّرسم ١١٩px بدل ٤٧px، والدكتور شاف الشاشة «مش متناسقة مع باقي التطبيق».
    # كل شاشة تانية بتستخدم `dp.toSp()`، والفحص ده بيمنع رجوع الصيغة القديمة في أي ملف.
    sp_bad = []
    for f in sorted(_pl.Path(root, "app", "src").rglob("*.kt")):
        if not f.is_file():
            continue
        try:
            lines = strip_comments(f.read_text(encoding="utf-8", errors="replace")).splitlines()
        except Exception:
            continue
        for i, line in enumerate(lines, 1):
            if ".sp" in line and "density.density" in line:
                sp_bad.append("%s:%d" % (f, i))
            elif ".sp" in line and re.search(r"\bdensity\s*\*", line):
                sp_bad.append("%s:%d" % (f, i))
    check("S36", "text_size_multiplies_density_once", "PASS" if not sp_bad else "FAIL",
          "every text size goes through dp.toSp(), so density is applied once"
          if not sp_bad else "a text size multiplies density itself and then converts to sp: %s"
          % ", ".join(sp_bad[:6]))

    # S37 الشفافية بتتضرب، مش بتستبدل
    #
    # عيب الزجاجي: `p.surface` في الوضع الغامق أبيض بشفافية ٩٪، والكود كان بيعمل
    # `p.surface.copy(alpha = 1f)` — و`copy(alpha=)` **بيستبدل** الشفافية، فالسطح
    # الأبيض ٩٪ بقى أبيض صريح، والنص فضل أبيض → الشاشة مش مقروءة (صورتين من الدكتور:
    # الإعدادات والقايمة). الصح `alpha = p.surface.alpha * cardFillAlpha`.
    # الفحص بيمسك الشكلين اللي عملوا العيب: رقم ثابت في `alpha`، أو `cardFillAlpha`
    # من غير ضرب في `surface.alpha`.
    alpha_bad = []
    for f in sorted(_pl.Path(root, "app", "src").rglob("*.kt")):
        if not f.is_file():
            continue
        try:
            lines = strip_comments(f.read_text(encoding="utf-8", errors="replace")).splitlines()
        except Exception:
            continue
        for i, line in enumerate(lines, 1):
            m = re.search(r"surface\.copy\(alpha\s*=\s*([^)]*)", line)
            if not m:
                continue
            expr = m.group(1)
            if ".alpha *" in expr or ".alpha*" in expr:
                continue
            if re.match(r"^[0-9.]+f?$", expr.strip()):
                alpha_bad.append("%s:%d (%s)" % (f, i, expr.strip()))
            elif "cardFillAlpha" in expr:
                alpha_bad.append("%s:%d (cardFillAlpha without surface.alpha)" % (f, i))
    check("S37", "surface_alpha_multiplies_not_replaces", "PASS" if not alpha_bad else "FAIL",
          "every translucent surface multiplies its own alpha instead of replacing it"
          if not alpha_bad else "a surface copy replaces alpha instead of multiplying it: %s"
          % ", ".join(alpha_bad[:6]))

    # S38 التصميم يتبع الكتالوج: مفيش لون أو مقاس مكتوب بالإيد بره حزمة الثيم
    #
    # القاعدة اللي اتفقنا عليها: التصميم يتبع الكتالوج، والاختبار يتبع التصميم. يعني
    # اللون والمقاس بيتقرأوا من الثيم، مش بيتكتبوا رقم في الشاشة. الشجرة الحالية فيها
    # أرقام قديمة كتير، فالبوابة مش بتدّعي إنها نضيفة: فيه خط أساس مسجّل في
    # `gate/design-literals.json` بعدد الأرقام في كل ملف وقت ما اتفقنا على القاعدة.
    # الملف اللي عدد أرقامه يزيد عن الخط الأساسي = FAIL. النقص مسموح (تنضيف).
    design_bad = []
    design_note = ""
    try:
        import json as _json
        baseline = _json.loads(_pl.Path(root, "gate", "design-literals.json").read_text(encoding="utf-8"))
    except Exception as e:
        baseline = None
        design_note = "the baseline could not be read: %s" % e
    if baseline is not None:
        d_color = re.compile(r"Color\(0x[0-9A-Fa-f]{6,8}")
        d_dp = re.compile(r"\b\d+(?:\.\d+)?\.dp\b")
        d_sp = re.compile(r"\b\d+(?:\.\d+)?\.sp\b")
        seen = {}
        for f in sorted(_pl.Path(root, "app", "src", "main").rglob("*.kt")):
            if not f.is_file():
                continue
            rel = str(f)
            if "/ui/skins/" in rel or "/ui/theme/" in rel or rel.endswith("ui/Tokens.kt"):
                continue
            try:
                txt = strip_comments(f.read_text(encoding="utf-8", errors="replace"))
            except Exception:
                continue
            n = len(d_color.findall(txt)) + len(d_dp.findall(txt)) + len(d_sp.findall(txt))
            seen[rel] = n
            was = baseline.get(rel, 0)
            if n > was:
                design_bad.append("%s +%d (was %d, now %d)" % (rel, n - was, was, n))
        grew = sum(1 for k in seen if seen[k] > baseline.get(k, 0))
        design_note = ("baseline %d files / %d literals, none grew"
                       % (len(baseline), sum(baseline.values())) if not design_bad else
                       "%d file(s) added hand-written colours or sizes" % grew)
    check("S38", "design_reads_from_the_catalogue", "PASS" if not design_bad else "FAIL",
          design_note if not design_bad else "; ".join(design_bad[:6]))

    # S39 الكتالوج هو اللي الدكتور قرره (٢ يناير ٢٠٢٧): ست تابات في الشريط السفلي،
    # والتقارير تاب فيها مش جوه «المزيد»، والمالية قبلها.
    #
    # C17 بيقيس الشريط اللي على الجهاز مقابل `bottomNavSpec`، و`_tab_cells` بيقسم
    # الحباية على عدد المواصفة — فالمواصفة الخمسة القديمة كانت بتخلي C17 أخضر على
    # شريط مش هو اللي بيوصفه، وكل دوسة محسوبة مايلة خانة. الفحص ده بيمسك المواصفة
    # نفسها قبل أي جهاز.
    nav_spec_want = ["الرئيسية", "الحجوزات", "المرضى", "المالية", "التقارير", "المزيد"]
    try:
        import json as _json2
        nav_spec = (_json2.loads(_pl.Path(root, "gate", "paths.json").read_text(encoding="utf-8"))
                    .get("bottomNavSpec") or [])
    except Exception as e:
        nav_spec = None
        nav_note = "the catalogue could not be read: %s" % e
    if nav_spec is not None:
        nav_note = ("the bottom bar is the six tabs the doctor chose: %s" % " · ".join(nav_spec)
                    if nav_spec == nav_spec_want else
                    "bottomNavSpec is %s, not the six the doctor chose (%s)"
                    % (nav_spec, nav_spec_want))
    check("S39", "catalogue_nav_is_the_six_tabs", "PASS" if nav_spec == nav_spec_want else "FAIL",
          nav_note)

    # S40 الاستثناء الوحيد في اكتمال اللقطات هو C29، ومسجّل بسببه
    #
    # نافذة البصمة نافذة secure والنظام بيرفض تصويرها، فـC15 كان بيحمرّ على حاجة
    # مستحيلة. الاستثناء لازم يفضل **معرّف واحد**: لو حد وسّعه لقامة أو شاله خالص،
    # الفحص ده بيمسكها. الملف اللي فيه الاستثناء هو gate/drive.py.
    waived_ids = []
    try:
        drive_src = _pl.Path(root, "gate", "drive.py").read_text(encoding="utf-8")
        m = re.search(r"NO_SHOTS = \{(.*?)\}", drive_src, re.S)
        if m:
            waived_ids = re.findall(r'"(C[0-9]+[a-z]?)"\s*:', m.group(1))
        else:
            waived_ids = ["<no NO_SHOTS block>"]
    except Exception as e:
        waived_ids = ["<could not read drive.py: %s>" % e]
    check("S40", "only_the_uncapturable_screen_is_waived",
          "PASS" if waived_ids == ["C29"] else "FAIL",
          "C29 is the only check whose screenshots are waived (secure window)"
          if waived_ids == ["C29"] else
          "the screenshot waiver is %s — it must be exactly C29" % (waived_ids,))

    # S41 مستند الجهاز على السحابة بيشيل أربع حقول بس
    #
    # القواعد على `clinics/main2/devices` بترفض أي حقل زيادة، والرفض بيمسح الكتابة
    # كلها: التوكن مايتسجلش، والتنبيهات تقف من غير سبب ظاهر على الجهاز. المستند كان
    # بيشيل تسعة حقول (`uid`, `role`, `appVersion`, `lastSeen`, `accounts`…) قبل ما
    # القواعد تتقفل. وكمان: `merge` كان بيخلّي الحقول القديمة عايشة في المستند،
    # و`request.resource.data` بعد الدمج لسه فيها — يعني الرفض بيفضل حتى بعد التنضيف.
    dev_path = os.path.join(root, "app/src/main/java/com/drbadr/myclinic/core/DeviceRegistry.kt")
    dev_bad = []
    want_fields = {"token", "platform", "active", "updatedAt"}
    if not os.path.exists(dev_path):
        dev_bad.append("core/DeviceRegistry.kt is gone")
    else:
        code = strip_comments(read(dev_path))
        m = re.search(r"fun deviceDoc\([^)]*\)", code)
        if not m:
            dev_bad.append("DeviceRegistry has no deviceDoc(): the doc shape is not in one place")
        else:
            # الجسم تعبير (`= mapOf(`) مش بلوك، فبنقرا من إعلان الدالة لحد أول `)` في
            # أول السطر اللي بيقفل الـmapOf.
            body = code[m.end():m.end() + 600]
            keys = set(re.findall(r'"([A-Za-z]+)"\s+to\s', body))
            if keys != want_fields:
                dev_bad.append("the device doc carries %s; the rules accept only %s"
                               % (sorted(keys), sorted(want_fields)))
        at = code.find('collection("devices")')
        if at < 0:
            dev_bad.append("DeviceRegistry no longer writes the devices collection")
        else:
            block = code[at:at + 400]
            if "deviceDoc(" not in block:
                dev_bad.append("the devices write does not use deviceDoc()")
            if "merge" in block:
                dev_bad.append("the devices write merges: the old extra fields survive the write "
                               "and the rules reject the merged document")
    check("S41", "device_doc_carries_only_the_four_allowed_fields",
          "PASS" if not dev_bad else "FAIL",
          "the device doc is exactly token/platform/active/updatedAt, written by one function"
          if not dev_bad else "; ".join(dev_bad[:4]))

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
