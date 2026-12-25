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
        lab = re.search(r'(?:text|content-desc)="([^"]*)"', t)
        out.append({"label": (lab.group(1) if lab else "").strip(),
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


def shot(name):
    data = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True).stdout or b""
    path = os.path.join(OUT, name)
    with open(path, "wb") as f:
        f.write(data)
    same = data == _LAST["data"] and len(data) > 1024
    _LAST["data"] = data
    print("%s %d bytes%s" % (path, len(data), "  (IDENTICAL to the previous shot)" if same else ""))


def foreground():
    out = adb("shell", "dumpsys", "window", "windows")
    for line in (out or "").splitlines():
        if "mCurrentFocus" in line:
            return line.strip()
    return ""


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
    sh("am", "start", "-n", "%s/%s" % (PKG, ACT))
    for _ in range(12):
        time.sleep(1.5)
        clear_anr()
        if PKG in foreground():
            return True
    # الباب التاني: زرار التشغيل من اللانشر، زي ما الدكتور بيعمل
    sh("monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    for _ in range(8):
        time.sleep(1.5)
        clear_anr()
        if PKG in foreground():
            return True
    return False


def main():
    os.makedirs(OUT, exist_ok=True)
    if not start_app():
        print("FATAL: the app never came to the foreground. Focus: %s" % foreground())
        print(adb("shell", "pm", "list", "packages").strip()[:400])
        return 2
    time.sleep(2)
    shot("01_home_light.png")

    # فيديو للحركة: تبديل تابات، فتح الدرج، والوضع الليلي — كله في نفس التسجيل
    rec = subprocess.Popen(
        ["adb", "shell", "screenrecord", "--bit-rate", "6000000",
         "--time-limit", "24", "/sdcard/glass.mp4"]
    )
    time.sleep(2)
    for label in ("الحجوزات", "المرضى", "التقارير", "الرئيسية"):
        tap_label(label)
        time.sleep(1.4)
    shot("02_home_light_after_tabs.png")
    tap_label("القائمة")
    time.sleep(1.6)
    shot("03_drawer_light.png")
    sh("input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.2)
    tap_label("🌙")
    time.sleep(1.8)
    shot("04_home_dark.png")
    tap_label("القائمة")
    time.sleep(1.6)
    shot("05_drawer_dark.png")
    sh("input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.0)
    tap_label("المرضى")
    time.sleep(1.6)
    shot("06_patients_dark.png")
    try:
        rec.wait(timeout=40)
    except Exception:
        rec.kill()
    adb("pull", "/sdcard/glass.mp4", os.path.join(OUT, "glass.mp4"))
    print("video", os.path.getsize(os.path.join(OUT, "glass.mp4")) if os.path.exists(os.path.join(OUT, "glass.mp4")) else 0)
    return 0


if __name__ == "__main__":
    sys.exit(main())
