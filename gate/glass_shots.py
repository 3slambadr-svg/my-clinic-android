"""صور المعاينة للزجاج: شاشات حقيقية من الإيميوليتور، نهارًا وليلًا، والدرج مقفول ومفتوح.

مش بيقيس حاجة — بيسجّل. الفحص بيفضل gate/drive.py، والملف ده بياخد صور وفيديو
عشان الدكتور يشوف الشكل قبل أي دمج.
"""
import os
import re
import subprocess
import sys
import time

PKG = os.environ.get("GLASS_PKG", "com.drbadr.myclinic.demo")
# النشاط باسم الحزمة الأصلي مش الـ applicationId: الـ manifest بيعرّف «.MainActivity»
# نسبةً لـ namespace (com.drbadr.myclinic)، والـ demo بيزود ‎.demo‎ على الحزمة بس.
ACT = os.environ.get("GLASS_ACT", "com.drbadr.myclinic.MainActivity")
OUT = os.environ.get("GLASS_OUT", "glass")


def adb(*a, timeout=120):
    r = subprocess.run(["adb"] + list(a), capture_output=True, timeout=timeout)
    return (r.stdout or b"").decode("utf-8", "replace")


def sh(*a):
    return adb("shell", *a)


def ui():
    """شجرة الواجهة. `dump` على ملف + `cat` رجّعت فاضي على API 34، فكل ضغطة كانت
    بتدور على تسمية مش موجودة وتضيع («MISS») والصورة تطلع صورة اللانشر. الطريق
    اللي بيشتغل على النسخ الجديدة: `exec-out uiautomator dump /dev/tty`."""
    out = adb("exec-out", "uiautomator", "dump", "/dev/tty")
    if "<hierarchy" in (out or ""):
        return out[out.index("<?xml"):] if "<?xml" in out else out
    adb("shell", "uiautomator", "dump", "/sdcard/glass_ui.xml")
    return adb("exec-out", "cat", "/sdcard/glass_ui.xml")


def nodes(xml):
    out = []
    for m in re.finditer(r"<node[^>]*>", xml or ""):
        t = m.group(0)
        b = re.search(r'bounds="\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]"', t)
        if not b:
            continue
        x1, y1, x2, y2 = (int(v) for v in b.groups())
        if x2 <= x1 or y2 <= y1:
            continue
        # text و content-desc حاجتين مختلفتين: الـ regex القديم كان بياخد أول واحدة
        # في السطر، وCompose بيسيب text فاضي ويحط التسمية في content-desc — فكل
        # التسميات كانت "مش موجودة" والضغطات بتضيع على لا شيء.
        tx = re.search(r'text="([^"]*)"', t)
        cd = re.search(r'content-desc="([^"]*)"', t)
        label = (tx.group(1) if tx else "").strip() or (cd.group(1) if cd else "").strip()
        out.append({"label": label,
                    "desc": (cd.group(1) if cd else "").strip(),
                    "cx": (x1 + x2) // 2, "cy": (y1 + y2) // 2,
                    "area": (x2 - x1) * (y2 - y1)})
    return out


def find(label, field=None):
    hits = [n for n in nodes(ui()) if n["label"] == label]
    if not hits:
        hits = [n for n in nodes(ui()) if label in n["label"]]
    return hits


def tap_label(label):
    hits = find(label)
    if not hits:
        print("MISS %s" % label)
        return False
    h = min(hits, key=lambda n: n["area"])
    sh("input", "tap", str(h["cx"]), str(h["cy"]))
    return True


_LAST = {"data": b""}


def frame():
    return subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True).stdout or b""


def size():
    out = sh("wm", "size")
    m = re.search(r"(\d+)x(\d+)", out or "")
    return (int(m.group(1)), int(m.group(2))) if m else (1080, 2340)


def open_drawer():
    """يفتح الدرج ويتأكد إنه اتفتح.

    زر القائمة أحياناً مش بيوصل في شجرة الواجهة، والضغطة اللي بتضيع كانت بتخلّي
    «رجوع» بعدها يقفل التطبيق نفسه — فالصور اللي بعدها تطلع صورة اللانشر. هنا
    بنجرّب الاسم، ولو مش موجود بنضرب مكان الزرار، وبعدها بنقارن الشاشة قبل/بعد.
    """
    before = frame()
    if not tap_label("القائمة"):
        w, h = size()
        sh("input", "tap", str(int(w * 0.96)), str(int(h * 0.10)))
    time.sleep(1.6)
    return frame() != before


def shot(name):
    data = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True).stdout or b""
    path = os.path.join(OUT, name)
    with open(path, "wb") as f:
        f.write(data)
    same = data == _LAST["data"] and len(data) > 1024
    _LAST["data"] = data
    print("%s %d bytes%s" % (path, len(data), "  (IDENTICAL to the previous shot)" if same else ""))


def foreground():
    """مين اللي في المقدمة. `dumpsys window windows` رجّع فاضي على API 34، والفحص
    قال "التطبيق مطلعش" وهو يمكن طالع — فبنقرا من activity activities كمان، وبنشوف
    الشاشة نفسها: وجود «الرئيسية» في شجرة الواجهة دليل إن التطبيق قدامنا."""
    out = adb("shell", "dumpsys", "activity", "activities")
    for line in (out or "").splitlines():
        if "mResumedActivity" in line or "topResumedActivity" in line:
            return line.strip()
    return ""


def app_visible():
    labs = [n["label"] for n in nodes(ui())]
    return any(("الرئيسية" == l) or ("أهلاً" in l) for l in labs)


def clear_anr():
    """«التطبيق مش بيستجيب» بيقف فوق الشاشة وبيخلي كل صورة صورة اللانشر."""
    hits = [n for n in nodes(ui()) if n["label"] in ("Wait", "انتظر", "Close app", "إغلاق التطبيق")]
    if hits:
        sh("input", "tap", str(hits[0]["cx"]), str(hits[0]["cy"]))
        time.sleep(1.5)
        return True
    return False


def start_app():
    sh("input", "keyevent", "KEYCODE_WAKEUP")
    sh("input", "keyevent", "KEYCODE_MENU")
    sh("am", "force-stop", PKG)
    time.sleep(1)
    out = sh("am", "start", "-W", "-n", "%s/%s" % (PKG, ACT))
    print("am start:", " ".join((out or "").split())[:220])
    for _ in range(10):
        time.sleep(1.5)
        clear_anr()
        if PKG in foreground() or app_visible():
            return True
    # الباب التاني: زرار التشغيل من اللانشر، زي ما الدكتور بيعمل
    print("monkey:", " ".join((sh("monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1") or "").split())[:220])
    for _ in range(8):
        time.sleep(1.5)
        clear_anr()
        if PKG in foreground() or app_visible():
            return True
    return False


def main():
    os.makedirs(OUT, exist_ok=True)
    if not start_app():
        print("FATAL: the app never came to the foreground. Focus: %s" % foreground())
        print(adb("shell", "pm", "list", "packages").strip()[:400])
        return 2
    time.sleep(2)
    # دليل إن الشجرة اتقرت: عدد العناصر مكتوب في اللوج قبل أي صورة
    print("nodes on screen: %d" % len(nodes(ui())))
    shot("01_home_light.png")

    # فيديو للحركة: فتح الدرج، الوضع الليلي، وتبديل تاب — كله في نفس التسجيل
    rec = subprocess.Popen(
        ["adb", "shell", "screenrecord", "--bit-rate", "6000000",
         "--time-limit", "24", "/sdcard/glass.mp4"]
    )
    time.sleep(2)
    if open_drawer():
        shot("03_drawer_light.png")
        # الوضع الليلي بقى صف في الدرج مش قمر في البار
        if not tap_label("الوضع الليلي"):
            print("MISS الوضع الليلي")
        time.sleep(1.6)
        sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.4)
        shot("04_home_dark.png")
    else:
        print("the drawer did not open in light mode")
        shot("04_home_dark.png")
    if open_drawer():
        shot("05_drawer_dark.png")
        sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.2)
    else:
        print("the drawer did not open in dark mode")
        shot("05_drawer_dark.png")
    for label in ("الحجوزات", "المرضى"):
        tap_label(label)
        time.sleep(1.4)
    shot("06_patients_dark.png")
    # كل شاشة في التطبيق: صورة لوحدها، باسم يقول هي إيه.
    # بنرجع للرئيسية بين كل شاشة، والشاشات اللي في الدرج بنفتحها من الدرج.
    screens = [
        ("02_bookings", ["الحجوزات"]),
        ("03_patients", ["المرضى"]),
        ("04_patient_file", ["المرضى", "أحمد محمود"]),
        ("05_booking_open", ["الحجوزات", "أحمد محمود"]),
        ("06_accounts", ["الحسابات"]),
        ("07_expenses", ["المصروفات"]),
        ("08_supplies", ["مستلزمات العيادة"]),
        ("09_prescriptions", ["الروشتات"]),
        ("10_reports", ["التقارير"]),
        ("11_notifications", ["الإشعارات"]),
        ("12_settings", ["الإعدادات"]),
        ("13_diagnostics", ["سجل الأخطاء"]),
    ]
    for name, path in screens:
        # لو التطبيق خرج (ضغطة ضايعة أو رجوع) بنرجّعه قبل ما نصوّر — الصورة اللي
        # بتطلع فيها اللانشر مش صورة الشاشة، والفحص لازم يقول كده مش يبعتها.
        if PKG not in foreground():
            print("%s: the app was not in front, restarting it" % name)
            if not start_app():
                print("%s: could not bring the app back" % name)
                continue
            time.sleep(1.5)
        tap_label("الرئيسية")
        time.sleep(1.2)
        ok = True
        for label in path:
            if not tap_label(label):
                if open_drawer():
                    if not tap_label(label):
                        ok = False
                        break
                    time.sleep(1.4)
                else:
                    ok = False
                    break
            else:
                time.sleep(1.4)
        if not ok:
            print("could not reach %s (%s)" % (name, " > ".join(path)))
        time.sleep(1.0)
        if PKG not in foreground() and not app_visible():
            print("%s: the app left the screen before the shot — skipped" % name)
            continue
        shot("%s.png" % name)
    tap_label("الرئيسية")
    time.sleep(1.0)
    if open_drawer():
        shot("14_drawer.png")
    else:
        print("the drawer did not open for the last shot")

    try:
        rec.wait(timeout=40)
    except Exception:
        rec.kill()
    # اللوج كامل مع الصور: الصورة بتقول "الشاشة اتغيرت"، واللوج بيقول ليه.
    logs = adb("logcat", "-d", "-v", "threadtime") or ""
    with open(os.path.join(OUT, "logcat.txt"), "w", encoding="utf-8") as f:
        f.write(logs)
    bad = [l for l in logs.splitlines()
           if ("FATAL EXCEPTION" in l) or ("am_crash" in l) or (PKG in l and "ANR" in l)]
    if bad:
        print("CRASH/ANR lines in this run: %d" % len(bad))
        for l in bad[:6]:
            print("  " + l.strip()[:200])
    adb("pull", "/sdcard/glass.mp4", os.path.join(OUT, "glass.mp4"))
    print("video", os.path.getsize(os.path.join(OUT, "glass.mp4")) if os.path.exists(os.path.join(OUT, "glass.mp4")) else 0)
    return 0


if __name__ == "__main__":
    sys.exit(main())
