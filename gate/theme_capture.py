#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""صور كل ثيم + فيديو الحركة، من **الـAPK المثبَّت** على إيميوليتور api30.

مش بيبني حاجة ومش بيلمس كود التطبيق: بياخد APK موجود، يركّبه، يمشي على الواجهة
بضغطات حقيقية زي المستخدم، ويسجّل اللي بيحصل.

المخرجات في THEME_OUT:
  skin-<id>-home-<mode>.png     الرئيسية
  skin-<id>-settings-<mode>.png الإعدادات وكارت الثيم باين والاختيار عليه
  skin-<id>-motion.mp4          تبديل تابات + فتح شاشة + رجوع (الوضع الأول بس)
  theme-switch.mp4              دايرة تبديل الثيم نفسها (الحركة)
  manifest.json                 كل ملف وحجمه وبصمته
  verdict.txt                   PASS/FAIL + السبب
  logcat.txt                    لوج الجهاز من أول لآخر

المتغيرات:
  THEME_OUT              مجلد المخرجات (افتراضي /tmp/theme-shots)
  THEME_MODE             dark | light | both (افتراضي dark)
  THEME_VIDEO_SECONDS    طول فيديو الثيم (افتراضي 14)
  THEME_APK              مسار APK لتركيبه (لو فاضي بيفترض إنه متثبَّت خلاص)
  THEME_SKIP_INSTALL     1 = ماتركّبش
"""
import hashlib
import json
import os
import re
import subprocess
import sys
import time

OUT = os.environ.get("THEME_OUT", "/tmp/theme-shots")
def _mode():
    """الوضع من الـenv، وإلا من `.github/shots-mode.txt` في المستودع (ديال سريع
    لتغيير الوضع من غير ما ألمس الوركفلو)، وإلا dark."""
    env = (os.environ.get("THEME_MODE") or "").strip().lower()
    if env:
        return env
    for base in (".", ".."):
        f = os.path.join(base, ".github", "shots-mode.txt")
        if os.path.exists(f):
            try:
                return open(f, encoding="utf-8").read().strip().lower() or "dark"
            except Exception:
                pass
    return "dark"


MODE = _mode()
VIDEO_S = int(os.environ.get("THEME_VIDEO_SECONDS") or "14")
APK = (os.environ.get("THEME_APK") or "").strip()
SKIP_INSTALL = os.environ.get("THEME_SKIP_INSTALL", "") == "1"

# اسم الـactivity بالحزمة الأصلية (namespace) — الـmanifest بيعرّفه «.MainActivity»
# نسبةً لـ`com.drbadr.myclinic`، والـdemo/.clinic بيزوّدوا على الـapplicationId بس.
ACT = "com.drbadr.myclinic.MainActivity"

# احتياطي بس: القايمة الحقيقية بتتقرا من `ui/skins/*.kt` في الكوميت اللي بنشتغل
# عليه. الثيمات اتغيّرت مرة (ستة اتشالوا وسبعة جداد جم)، وقايمة مكتوبة هنا بتخلّي
# السكربت بيصور ثيمات مش موجودة ويقول PASS.
SKINS_FALLBACK = [
    ("default", "أساسي"),
]


def discover_skins():
    """الثيمات من مصدر التطبيق: `Skins.ALL` وملفات `ui/skins/*.kt`.

    الكارت في الإعدادات بيتبني من `Skins.ALL`، فالمصدر ده هو الحقيقة — مش قايمة
    في السكربت. بيرجع [(id, label)] بترتيب العرض في الإعدادات.
    """
    import glob
    files = glob.glob("app/src/main/java/com/drbadr/myclinic/ui/skins/*.kt")
    if not files:
        files = glob.glob("**/ui/skins/*.kt", recursive=True)
    by_val = {}
    for f in files:
        try:
            txt = open(f, encoding="utf-8").read()
        except Exception:
            continue
        for m in re.finditer(r"val\s+(\w+)\s*=\s*Skin\(", txt):
            block = txt[m.end():m.end() + 1400]
            sid = re.search(r'id\s*=\s*"([^"]+)"', block)
            lab = re.search(r'label\s*=\s*"([^"]+)"', block)
            if not lab:
                continue
            by_val[m.group(1)] = (sid.group(1) if sid else "default", lab.group(1))
    order = []
    for f in files:
        if not f.endswith("Skin.kt"):
            continue
        try:
            txt = open(f, encoding="utf-8").read()
        except Exception:
            continue
        m = re.search(r"val\s+ALL[^=]*=\s*listOf\(([^)]*)\)", txt, re.S)
        if m:
            for name in re.findall(r"(\w+)", m.group(1)):
                if name in by_val and by_val[name] not in order:
                    order.append(by_val[name])
    for v in by_val.values():
        if v not in order:
            order.append(v)
    return order or list(SKINS_FALLBACK)


SKINS = discover_skins()

LOG = []
STATE = {"pkg": "", "mode": "", "files": {}, "hashes": {}, "fail": [], "video": True,
         "mode_failed": False, "icons": {}}


def log(msg):
    line = "%s %s" % (time.strftime("%H:%M:%S", time.gmtime()), msg)
    print(line, flush=True)
    LOG.append(line)
    try:
        with open(os.path.join(OUT, "run.log"), "a", encoding="utf-8") as f:
            f.write(line + "\n")
    except Exception:
        pass


def adb(*a, timeout=240, binary=False):
    try:
        r = subprocess.run(["adb"] + list(a), capture_output=True, timeout=timeout)
    except subprocess.TimeoutExpired:
        log("adb timeout: %s" % " ".join(a))
        return b"" if binary else ""
    if binary:
        return r.stdout or b""
    return (r.stdout or b"").decode("utf-8", "replace")


def sh(*a, **kw):
    return adb("shell", *a, **kw)


# ---------------------------------------------------------------- الجهاز


def wait_boot(limit=300):
    adb("wait-for-device", timeout=limit)
    t0 = time.time()
    while time.time() - t0 < limit:
        if "1" in (sh("getprop", "sys.boot_completed") or "").strip():
            sh("input", "keyevent", "KEYCODE_WAKEUP")
            sh("wm", "dismiss-keyguard")
            sh("settings", "put", "global", "stay_on_while_plugged_in", "3")
            log("boot completed in %ds" % int(time.time() - t0))
            return True
        time.sleep(3)
    log("FATAL: the device never finished booting")
    return False


def find_pkg():
    out = sh("pm", "list", "packages") or ""
    cands = re.findall(r"package:(com\.drbadr\.myclinic[\w.]*)", out)
    if not cands:
        return ""
    for pref in (".demo", ".clinic", ".readonly"):
        for c in cands:
            if c.endswith(pref):
                return c
    return cands[0]


def install(path):
    if not path:
        log("no APK to install")
        return False
    log("installing %s" % path)
    out = adb("install", "-r", "-d", path, timeout=600)
    log("install: %s" % " ".join((out or "").split())[-300:])
    return "Success" in (out or "")


def foreground():
    out = sh("dumpsys", "activity", "activities") or ""
    for line in out.splitlines():
        if "mResumedActivity" in line or "topResumedActivity" in line:
            return line.strip()
    return ""


def app_in_front():
    return STATE["pkg"] in foreground()


def start_app(limit=40):
    sh("input", "keyevent", "KEYCODE_WAKEUP")
    out = sh("am", "start", "-W", "-n", "%s/%s" % (STATE["pkg"], ACT))
    log("am start: %s" % " ".join((out or "").split())[:200])
    t0 = time.time()
    while time.time() - t0 < limit:
        clear_anr()
        if app_in_front() or home_ready():
            return True
        time.sleep(1.5)
    out = sh("monkey", "-p", STATE["pkg"], "-c", "android.intent.category.LAUNCHER", "1")
    log("monkey: %s" % " ".join((out or "").split())[:200])
    t0 = time.time()
    while time.time() - t0 < 25:
        clear_anr()
        if app_in_front() or home_ready():
            return True
        time.sleep(1.5)
    return False


def clear_update():
    """حوار «فيه نسخة جديدة من التطبيق» بيقف على أول شاشة في نسخة الديمو.

    نسخة الديمو versionCode = 1 والمنشور 1839، فالحوار بيطلع كل مرة، وأي ضغطة
    بعده بتضيع على الحوار مش على الشاشة. (اتشاف في التشغيل ٤: «MISS tap: القائمة».)
    """
    for label in ("بعدين", "لاحقًا", "لاحقا", "تخطي"):
        n = find_node(label)
        if n:
            sh("input", "tap", str(n["cx"]), str(n["cy"]))
            time.sleep(1.4)
            log("dismissed the update dialog (%s)" % label)
            return True
    return False


def ensure_app():
    if app_in_front():
        clear_update()
        return True
    return start_app()


def clear_anr():
    hits = [n for n in nodes(ui()) if n["label"] in ("Wait", "انتظر", "Close app", "إغلاق التطبيق")]
    if hits:
        sh("input", "tap", str(hits[0]["cx"]), str(hits[0]["cy"]))
        time.sleep(1.5)
        return True
    return False


# ---------------------------------------------------------------- الواجهة


_UI = {"how": "", "last": ""}


def ui():
    """شجرة الواجهة — بتلات طرق، وبتقول أي واحدة اشتغلت.

    `dump /dev/tty` مش مضمون على كل نسخة، و`dump` لملف + `cat` بيرجع فاضي
    أحيانًا. من غير الشجرة كل ضغطة بتضيع على لا شيء، والرن بيفشل بسبب مش واضح.
    """
    for _ in range(2):
        out = adb("exec-out", "uiautomator", "dump", "/dev/tty", timeout=90)
        if "<hierarchy" in (out or ""):
            _UI["how"] = "tty"
            return out[out.index("<?xml"):] if "<?xml" in out else out
        _UI["last"] = " ".join((out or "").split())[:160]

    adb("shell", "uiautomator", "dump", "/sdcard/theme_ui.xml", timeout=90)
    out = adb("exec-out", "cat", "/sdcard/theme_ui.xml", timeout=60)
    if "<hierarchy" in (out or ""):
        _UI["how"] = "file+exec-out"
        return out
    out = sh("cat", "/sdcard/theme_ui.xml", timeout=60)
    if "<hierarchy" in (out or ""):
        _UI["how"] = "file+shell"
        return out
    _UI["how"] = "FAILED"
    log("UI dump failed. last adb output: %s" % (_UI["last"] or "(empty)"))
    return ""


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
        tx = re.search(r'text="([^"]*)"', t)
        cd = re.search(r'content-desc="([^"]*)"', t)
        # Compose بيسيب `text` فاضي ويحط التسمية في content-desc — الاتنين لازم يتقروا.
        label = (tx.group(1) if tx else "").strip() or (cd.group(1) if cd else "").strip()
        out.append({
            "label": label,
            "desc": (cd.group(1) if cd else "").strip(),
            "cx": (x1 + x2) // 2,
            "cy": (y1 + y2) // 2,
            "x1": x1, "y1": y1, "x2": x2, "y2": y2,
            "area": (x2 - x1) * (y2 - y1),
        })
    return out


def size():
    out = sh("wm", "size") or ""
    m = re.search(r"(\d+)x(\d+)", out)
    return (int(m.group(1)), int(m.group(2))) if m else (1080, 2280)


def on_screen(n, w, h):
    return n["cy"] > 0 and n["cy"] < h and n["x2"] > 0 and n["x1"] < w


def find_node(label, exact=True, visible=True):
    w, h = size()
    ns = nodes(ui())
    hits = [n for n in ns if (n["label"] == label if exact else label in n["label"])]
    if visible:
        vis = [n for n in hits if on_screen(n, w, h)]
        if vis:
            hits = vis
        elif hits:
            return None
    if not hits:
        return None
    return min(hits, key=lambda n: n["area"])


def labels_now():
    return [n["label"] for n in nodes(ui())]


def tap_label(label, exact=True, tries=2):
    for _ in range(tries):
        settled()
        n = find_node(label, exact=exact)
        if n:
            sh("input", "tap", str(n["cx"]), str(n["cy"]))
            return True
        time.sleep(0.6)
    log("MISS tap: %s" % label)
    return False


def tap_xy(x, y):
    sh("input", "tap", str(int(x)), str(int(y)))


def diag(tag):
    """بصمة الحالة: إيه اللي في المقدمة، والشجرة اشتغلت ولا لأ، وأول التسميات.

    ده اللي بيخلّي فشل زي «مش قادر أفتح الإعدادات» يتشخّص من غير ما أشوف الجهاز.
    """
    fg = foreground()
    xml = ui()
    ns = nodes(xml)
    labs = []
    for n in ns:
        if n["label"] and n["label"] not in labs:
            labs.append(n["label"])
    log("DIAG[%s] how=%s xml=%d nodes=%d fg=%s" %
        (tag, _UI["how"], len(xml or ""), len(ns), " ".join((fg or "").split())[:120]))
    log("DIAG[%s] labels: %s" % (tag, " | ".join(labs[:18])))
    return ns


def home_ready():
    labs = labels_now()
    return any(("الرئيسية" == l) or ("أهلاً" in l) for l in labs)


def login_screen():
    labs = labels_now()
    marks = ("تسجيل الدخول", "البريد الإلكتروني", "كلمة السر", "دخول", "Sign in")
    return any(any(m in l for m in marks) for l in labs) and not home_ready()


def frame():
    return adb("exec-out", "screencap", "-p", timeout=90, binary=True)


_LAST = {"data": b""}


def settled(limit=5.0):
    t0 = time.time()
    last = frame()
    while time.time() - t0 < limit:
        time.sleep(0.35)
        cur = frame()
        if cur == last and len(cur) > 2048:
            return True
        last = cur
    return False


def animations_off():
    for k in ("window_animation_scale", "transition_animation_scale", "animator_duration_scale"):
        sh("settings", "put", "global", k, "0")


def animations_on():
    for k in ("window_animation_scale", "transition_animation_scale", "animator_duration_scale"):
        sh("settings", "put", "global", k, "1")


def shot(name, why=""):
    """الصورة مش بتتحفظ غير والتطبيق في المقدمة — صورة اللانشر باسم شاشة أسوأ من صورة ناقصة."""
    if not app_in_front() and not home_ready():
        log("SKIP %s: the app is not in front" % name)
        STATE["fail"].append("%s: app not in front %s" % (name, why))
        return False
    data = frame()
    if len(data) < 2048:
        log("SKIP %s: empty frame" % name)
        STATE["fail"].append("%s: empty frame" % name)
        return False
    path = os.path.join(OUT, name)
    with open(path, "wb") as f:
        f.write(data)
    same = data == _LAST["data"]
    _LAST["data"] = data
    STATE["files"][name] = len(data)
    STATE["hashes"][name] = hashlib.sha256(data).hexdigest()
    log("%s %d bytes%s" % (name, len(data), "  (IDENTICAL to the previous shot)" if same else ""))
    return True


# ---------------------------------------------------------------- الدرج والوضع


DRAWER_MARKS = ("مستلزمات العيادة", "الروشتات", "رمز التحميل")


def drawer_is_open():
    labs = labels_now()
    return any(any(m == l for m in DRAWER_MARKS) for l in labs)


def open_drawer():
    if drawer_is_open():
        settled()
        return True
    if not tap_label("القائمة"):
        w, h = size()
        tap_xy(w * 0.96, h * 0.10)
    t0 = time.time()
    while time.time() - t0 < 8:
        time.sleep(0.4)
        if drawer_is_open():
            settled()
            return True
    return False


def close_drawer():
    if not drawer_is_open():
        return True
    w, h = size()
    for _ in range(2):
        # ضغطة بره الدرج، مش «رجوع»: «رجوع» على درج مقفول بيقفل النشاط نفسه.
        tap_xy(w * 0.06, h * 0.5)
        t0 = time.time()
        while time.time() - t0 < 3:
            time.sleep(0.3)
            if not drawer_is_open():
                settled()
                return True
    for _ in range(2):
        sh("input", "keyevent", "KEYCODE_BACK")
        t0 = time.time()
        while time.time() - t0 < 3:
            time.sleep(0.3)
            if not drawer_is_open():
                settled()
                return True
    return False


def screen_luma():
    """متوسط سطوع الشاشة من سكرين شوت خام — دليل إن الوضع اتغيّر فعلًا."""
    data = adb("exec-out", "screencap", timeout=90, binary=True)
    if len(data) < 16:
        return None
    w = int.from_bytes(data[0:4], "little")
    h = int.from_bytes(data[4:8], "little")
    for hdr in (12, 16):
        if len(data) >= hdr + w * h * 4:
            px = data[hdr:hdr + w * h * 4]
            total = 0
            n = 0
            for y in range(0, h, 24):
                row = y * w * 4
                for x in range(0, w, 24):
                    i = row + x * 4
                    total += (px[i] * 299 + px[i + 1] * 587 + px[i + 2] * 114) // 1000
                    n += 1
            return (total / n) if n else None
    return None


def set_mode(dark):
    """نهار/ليل من شيبس «المظهر» جوه الإعدادات.

    **مش من صف الدرج**: صف الدرج والقمر اللي في البار الاتنين بيتسموا «الوضع
    الليلي»، فالسكربت كان بيضغط القمر ويحسب إنه فتح الدرج. (التشغيل ٦:
    «WARN: could not switch to dark mode» وبعدها «MISS tap: القائمة».)
    """
    want = "ليلي" if dark else "فاتح"
    for _ in range(3):
        best = None
        for n in nodes(ui()):
            lab = n["label"]
            if want in lab and len(lab) <= 14:   # «الوضع الليلي» في البار أطول من كده
                if best is None or n["area"] < best["area"]:
                    best = n
        if best:
            sh("input", "tap", str(best["cx"]), str(best["cy"]))
            time.sleep(1.6)
            luma = screen_luma()
            log("mode=%s after tap: luma=%s" % (want, "?" if luma is None else int(luma)))
            if luma is None or (dark and luma < 120) or ((not dark) and luma > 140):
                return True
        else:
            log("MISS mode chip: %s" % want)
        time.sleep(1.0)
    return False


# ---------------------------------------------------------------- الإعدادات والثيم


def open_settings():
    clear_update()
    if not open_drawer():
        return False
    if not tap_label("الإعدادات"):
        return False
    time.sleep(1.6)
    return True


def swipe_up(frac_from=0.78, frac_to=0.28, ms=420):
    w, h = size()
    sh("input", "swipe", str(w // 2), str(int(h * frac_from)), str(w // 2), str(int(h * frac_to)), str(ms))
    time.sleep(0.7)


def chips_visible():
    return find_node(SKINS[0][1]) is not None or find_node(SKINS[-1][1]) is not None


def scroll_to_theme(max_swipes=18):
    """كارت الثيم آخر الإعدادات قبل «منطقة خطر» — لازم ننزل له.

    العنوان لوحده مش كفاية: الشيبس تحته ممكن تكون تحت حد الشاشة، والضغط على
    تسمية مش باينة بيروح على حاجة تانية. فبنقف لما الشيبس نفسها تبان.
    """
    for _ in range(max_swipes):
        if chips_visible():
            return True
        if find_node("الثيم"):
            swipe_up(0.58, 0.46, 260)
            if chips_visible():
                return True
            continue
        swipe_up()
    return chips_visible()


def skin_pref(pkg):
    """يقرا الاختيار المحفوظ من الجهاز نفسه — دليل إن الضغطة وصلت، مش تخمين."""
    out = adb("exec-out", "run-as", pkg, "cat", "shared_prefs/clinic.xml")
    m = re.search(r'name="theme_skin">([^<]*)<', out or "")
    return m.group(1) if m else ""


def position_theme_card():
    """يظبّط التمرير عشان كارت الثيم كله يبان في صورة واحدة."""
    last = SKINS[-1][1]
    for _ in range(4):
        if find_node(last) and find_node("الثيم"):
            return True
        if find_node(last):
            swipe_up(0.44, 0.58, 280)      # لفوق شوية عشان العنوان يرجع
        else:
            swipe_up(0.70, 0.50, 280)      # لتحت شوية عشان آخر شيب
    return bool(find_node(last))


TABS = [
    ("الرئيسية", "home"),
    ("الحجوزات", "bookings"),
    ("المرضى", "patients"),
    ("التقارير", "reports"),
    ("المزيد", "more"),
]


def icon_boxes():
    """صندوق كل أيقونة تاب، مشتق **بنفس الطريقة لكل الثيمات**.

    النسخة الأولى كانت بتاخد صندوق عقدة الأيقونة لو موجودة، وإلا تشتق من النص —
    فكل ثيم اتقص بإطار مختلف، والمقارنة طلعت 0.478 على أيقونات هي هي. (اتشاف في
    التشغيل ١٣: "mostly ink for royal_gold/bookings (72%)".)
    فالتعريف بقى واحد: مربع فوق المكتوب، متمركز على مركزه، ضلعه ٣ أضعاف ارتفاع
    النص — الأيقونة مرسومة فوق التسمية في كل الثيمات.
    """
    w, h = size()
    ns = [n for n in nodes(ui()) if on_screen(n, w, h)]
    out = {}
    for label, key in TABS:
        cands = [n for n in ns if n["label"] == label]
        if not cands:
            continue
        # أوسع عقدة = النص (المكتوب عريض)، والأيقونة أضيق منه.
        t = max(cands, key=lambda n: n["x2"] - n["x1"])
        th = max(8, t["y2"] - t["y1"])
        side = int(3.0 * th)
        cx = t["cx"]
        bottom = t["y1"] - int(0.3 * th)
        out[key] = (cx - side // 2, bottom - side, cx + side // 2, bottom)
    return out


def capture_icons(skin_id):
    """يقص أيقونات التابات من صورة الرئيسية نفسها ويحفظها."""
    src = os.path.join(OUT, "skin-%s-home-%s.png" % (skin_id, STATE["mode"]))
    if not os.path.exists(src):
        log("icons: no home frame for %s" % skin_id)
        return
    boxes = icon_boxes()
    if not boxes:
        log("icons: no tab icons found for %s" % skin_id)
        return
    try:
        from PIL import Image
    except Exception as e:
        log("icons: PIL is missing (%s)" % e)
        return
    im = Image.open(src).convert("RGB")
    saved = {}
    for key, (x1, y1, x2, y2) in boxes.items():
        box = (max(0, x1), max(0, y1), min(im.width, x2), min(im.height, y2))
        if box[2] - box[0] < 12 or box[3] - box[1] < 12:
            continue
        name = "icon-%s-%s.png" % (skin_id, key)
        im.crop(box).save(os.path.join(OUT, name))
        saved[key] = name
    STATE["icons"][skin_id] = saved
    log("icons[%s]: %d crops %s" % (skin_id, len(saved), ",".join(sorted(saved))))


def _mask(path, n=48):
    """بصمة الشكل: حبر مقابل خلفية، بعد تكبير لمقاس واحد (اللون والمقاس بيتشالوا).

    الارتباط على الرمادي اتجرب الأول وفشل: الخلفية الساكنة هي أكبر جزء من الصورة،
    فبتغرق الشكل (نفس الشكل بمقاسين طلع 0.58). الحبر الثنائي بيدّي 1.00 لنفس الشكل.
    """
    from PIL import Image
    im = Image.open(path).convert("L").resize((n, n), Image.LANCZOS)
    px = list(im.getdata())
    med = sorted(px)[len(px) // 2]
    m = [1 if abs(v - med) > 26 else 0 for v in px]
    return m, n, (sum(m) / float(n * n))


def _dilate(m, n):
    out = [0] * (n * n)
    for y in range(n):
        for x in range(n):
            if m[y * n + x]:
                for dy in (-1, 0, 1):
                    for dx in (-1, 0, 1):
                        yy, xx = y + dy, x + dx
                        if 0 <= yy < n and 0 <= xx < n:
                            out[yy * n + xx] = 1
    return out


def _match(a, b, n):
    """قد إيه الشكلين متطابقين — بتسامح بكسل، عشان المقاس والسُمك بيتغيروا بين الثيمات."""
    da, db = _dilate(a, n), _dilate(b, n)
    na, nb = sum(a), sum(b)
    if not na or not nb:
        return 0.0
    ca = sum(1 for i in range(n * n) if a[i] and db[i]) / na
    cb = sum(1 for i in range(n * n) if b[i] and da[i]) / nb
    return min(ca, cb)


def compare_icons():
    """هل الثيمات بترسم نفس شكل الأيقونة؟ ده اللي بيتقاس، مش بالعين."""
    res = {"measured": False, "per_tab": {}, "icons_identical": None, "reason": ""}
    skins = [k for k, v in STATE["icons"].items() if v]
    if len(skins) < 2:
        res["reason"] = "less than two themes produced icon crops"
        return res
    for _, key in TABS:
        masks = {}
        for skin in skins:
            name = STATE["icons"][skin].get(key)
            if not name:
                continue
            path = os.path.join(OUT, name)
            if not os.path.exists(path):
                continue
            m, n, ink = _mask(path)
            if ink < 0.02:
                res["reason"] = "the %s/%s crop has no icon in it (%.0f%% ink)" % (skin, key, ink * 100)
                return res
            if ink > 0.60:
                res["reason"] = "the %s/%s crop is mostly ink (%.0f%%) — the box is too tight" % (skin, key, ink * 100)
                return res
            masks[skin] = (m, n)
        if len(masks) < 2:
            continue
        worst = 1.0
        names = sorted(masks)
        for i in range(len(names)):
            for j in range(i + 1, len(names)):
                a, n = masks[names[i]]
                b, _ = masks[names[j]]
                worst = min(worst, _match(a, b, n))
        res["per_tab"][key] = round(worst, 3)
    if not res["per_tab"]:
        res["reason"] = "no tab icon could be compared"
        return res
    res["measured"] = True
    # 0.85 مش رقم مزاج: على صور مصطنعة نفس الشكل بمقاس وسُمك مختلف طلع 0.957،
    # ونفس الشكل مزحزح بكسلات 0.929، ومفرّغ مقابل مليان 0.629 و0.742. العتبة بينهم.
    res["icons_identical"] = all(v >= 0.85 for v in res["per_tab"].values())
    return res


def pick_skin(label, skin_id):
    """يختار الثيم ويشوف المحفوظ على الجهاز — دليل مش تخمين."""
    for i in range(8):
        n = find_node(label)
        if n:
            sh("input", "tap", str(n["cx"]), str(n["cy"]))
            time.sleep(1.6)
            got = skin_pref(STATE["pkg"])
            if got and got != skin_id:
                log("WARN skin pref is %r, wanted %r — trying again" % (got, skin_id))
                time.sleep(1.0)
                continue
            return True
        # مش باينة: مرة لفوق ومرة لتحت — التمرير في اتجاه واحد بس بيعدّي الكارت.
        if i % 2 == 0:
            swipe_up(0.70, 0.48, 320)
        else:
            swipe_up(0.40, 0.62, 320)
    return False


# ---------------------------------------------------------------- الفيديو


def record(name, actions, seconds):
    """تسجيل شاشة حقيقي للحركة. الحركة لازم تكون شغالة — السكربت بيطفيها للصور."""
    animations_on()
    sh("rm", "-f", "/sdcard/%s.mp4" % name)
    rec = subprocess.Popen(
        ["adb", "shell", "screenrecord", "--bit-rate", "6000000",
         "--time-limit", str(max(4, seconds)), "/sdcard/%s.mp4" % name],
        stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL,
    )
    time.sleep(1.6)
    try:
        actions()
    except Exception as e:
        log("video %s: actions failed: %s" % (name, e))
    try:
        rec.wait(timeout=seconds + 25)
    except Exception:
        rec.kill()
    time.sleep(0.8)
    path = os.path.join(OUT, "%s.mp4" % name)
    adb("pull", "/sdcard/%s.mp4" % name, path, timeout=180)
    ok = os.path.exists(path) and os.path.getsize(path) > 60000
    log("%s %s bytes" % (name, os.path.getsize(path) if os.path.exists(path) else 0))
    if ok:
        STATE["files"]["%s.mp4" % name] = os.path.getsize(path)
    else:
        STATE["fail"].append("%s: video missing or too small" % name)
    animations_off()
    return ok


def motion_tour():
    """تبديل تابات، فتح شاشة، رجوع — زي ما الدكتور بيستخدم التطبيق."""
    for tab in ("الحجوزات", "المرضى", "التقارير", "الرئيسية"):
        tap_label(tab)
        time.sleep(1.4)
    if open_drawer():
        time.sleep(1.0)
        tap_label("الإعدادات")
        time.sleep(1.8)
        sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.4)
    close_drawer()
    tap_label("الرئيسية")
    time.sleep(0.6)


# ---------------------------------------------------------------- التشغيل


def main():
    os.makedirs(OUT, exist_ok=True)
    animations_off()

    if not wait_boot():
        return finish(False, "the device never booted")

    if APK and not SKIP_INSTALL:
        if not install(APK):
            return finish(False, "the APK did not install")

    STATE["pkg"] = find_pkg()
    if not STATE["pkg"]:
        return finish(False, "no com.drbadr.myclinic package on the device")
    log("package: %s" % STATE["pkg"])

    if not start_app():
        log("focus: %s" % foreground())
        if login_screen():
            return finish(False, "NEEDS_LOGIN: %s stops at the sign-in screen — "
                                 "this APK has no session on a fresh emulator" % STATE["pkg"])
        return finish(False, "the app never came to the foreground")

    time.sleep(2.0)
    clear_update()
    diag("after-launch")
    if login_screen():
        return finish(False, "NEEDS_LOGIN: %s stops at the sign-in screen" % STATE["pkg"])

    if MODE == "diag":
        # تشغيل سريع للتشخيص بس: يشوف الشجرة ويقول إيه اللي على الشاشة، ويخلص.
        if not tap_label("القائمة"):
            log("DIAG: the menu button was not found")
        else:
            time.sleep(1.2)
            diag("drawer-open")
        return finish(None, "")

    modes = ["dark"] if MODE == "dark" else ["light"] if MODE == "light" else ["dark", "light"]

    for mi, mode in enumerate(modes):
        dark = mode == "dark"
        if not open_settings():
            return finish(False, "could not open Settings")
        if not set_mode(dark):
            log("WARN: could not switch to %s mode" % mode)
            STATE["fail"].append("mode %s not confirmed" % mode)
            STATE["mode_failed"] = True
        if not scroll_to_theme():
            return finish(False, "the theme card never appeared in Settings")
        # صورة واحدة فيها كل الثيمات — الدكتور يشوفهم كلهم مع بعض.
        position_theme_card()
        shot("00-theme-picker-%s.png" % mode)

        for skin_id, label in SKINS:
            STATE["mode"] = mode
            log("--- %s / %s" % (mode, skin_id))
            if not pick_skin(label, skin_id):
                log("WARN: could not select %s (%s)" % (skin_id, label))
                STATE["fail"].append("%s: skin not selected" % skin_id)
                continue

            # الإعدادات أولًا: كارت الثيم باين والاختيار عليه.
            shot("skin-%s-settings-%s.png" % (skin_id, mode))

            if not tap_label("الرئيسية"):
                ensure_app()
            time.sleep(1.4)
            settled()
            shot("skin-%s-home-%s.png" % (skin_id, mode))
            capture_icons(skin_id)

            if mi == 0 and STATE["video"]:
                record("skin-%s-motion" % skin_id, motion_tour, VIDEO_S)

            if not open_settings():
                ensure_app()
                STATE["fail"].append("%s: could not reopen Settings" % skin_id)
                break
            if not scroll_to_theme():
                STATE["fail"].append("%s: theme card lost after reopening" % skin_id)
                break

    # دايرة تبديل الثيم نفسها: الحركة اللي الدكتور بيحكم بيها على الثيم.
    try:
        sh("settings", "put", "global", "theme_reveal_ms", "2600")
        if open_settings() and scroll_to_theme():
            def reveal():
                for label in ("ذهبي ملكي", "أزرق سريري", "ليكويد جلاس", "أساسي"):
                    tap_label(label)
                    time.sleep(3.0)
            record("theme-switch", reveal, 14)
        sh("settings", "delete", "global", "theme_reveal_ms")
    except Exception as e:
        log("theme-switch clip skipped: %s" % e)

    try:
        logs = adb("logcat", "-d", "-v", "threadtime", timeout=120) or ""
        with open(os.path.join(OUT, "logcat.txt"), "w", encoding="utf-8") as f:
            f.write(logs)
        bad = [l for l in logs.splitlines()
               if ("FATAL EXCEPTION" in l) or ("am_crash" in l) or (STATE["pkg"] in l and "ANR" in l)]
        if bad:
            log("CRASH/ANR lines: %d" % len(bad))
            for l in bad[:5]:
                log("  " + l.strip()[:200])
    except Exception as e:
        log("logcat skipped: %s" % e)

    return finish(None, "")


def finish(ok, why):
    animations_off()
    if MODE == "diag":
        # تشغيل تشخيصي: مفيش صور مطلوبة، الحكم إن الشجرة اتقرت والتطبيق في المقدمة.
        good = _UI["how"] != "FAILED" and bool(STATE["pkg"])
        return _write(bool(good), why if not good else "", diag=good)
    # كل ثيم لازم يكون له صورة رئيسية وإعدادات، وكل صورة غير اللي قبلها.
    want = []
    modes = ["dark"] if MODE == "dark" else ["light"] if MODE == "light" else ["dark", "light"]
    for mode in modes:
        for skin_id, _ in SKINS:
            want.append("skin-%s-home-%s.png" % (skin_id, mode))
            want.append("skin-%s-settings-%s.png" % (skin_id, mode))
    missing = [n for n in want if n not in STATE["files"]]
    too_small = [n for n in want if STATE["files"].get(n, 0) < 20000]

    key = "home-%s" % (modes[0])
    homes = [STATE["hashes"].get("skin-%s-%s.png" % (s, key)) for s, _ in SKINS]
    seen = [h for h in homes if h]
    identical = len(set(seen)) < len(seen)

    icons = compare_icons()
    STATE["icons_result"] = icons
    if not icons["measured"]:
        ok = False
        why = why or "the tab icons could not be measured: %s" % icons["reason"]
    elif icons["icons_identical"]:
        ok = False
        why = why or ("every theme draws the same icon shape — worst per-tab match %s "
                      "(طلب ١/١: الشكل لازم يختلف، وده فشل مش تحذير)" % icons["per_tab"])
    if STATE["mode_failed"]:
        ok = False
        why = why or "the %s mode was never confirmed — the frames may be in the other mode" % MODE
    if STATE["fail"]:
        ok = False
        why = why or "recorded failures: %s" % "|".join(STATE["fail"])[:300]
    if ok is None:
        ok = not missing and not too_small and not identical
    if identical and ok:
        ok = False
        why = why or "the home frames are byte-identical across themes — the theme never changed"

    return _write(ok, why)


def _write(ok, why, diag=None):
    missing = STATE.get("_missing", [])
    too_small = STATE.get("_small", [])
    identical = STATE.get("_identical", False)
    STATE["_missing"], STATE["_small"], STATE["_identical"] = missing, too_small, identical
    manifest = {
        "diag": diag,
        "package": STATE["pkg"],
        "mode": MODE,
        "skins": [s for s, _ in SKINS],
        "files": STATE["files"],
        "missing": missing,
        "too_small": too_small,
        "identical_homes": identical,
        "icons": STATE.get("icons_result", {}),
        "failures": STATE["fail"],
        "pass": bool(ok),
        "why": why,
        "at": time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime()),
    }
    with open(os.path.join(OUT, "manifest.json"), "w", encoding="utf-8") as f:
        json.dump(manifest, f, ensure_ascii=False, indent=2)
    with open(os.path.join(OUT, "verdict.txt"), "w", encoding="utf-8") as f:
        if ok:
            f.write("PASS package=%s mode=%s files=%d\n" % (STATE["pkg"], MODE, len(STATE["files"])))
        else:
            f.write("FAIL package=%s mode=%s why=%s missing=%s too_small=%s identical=%s failures=%s\n"
                    % (STATE["pkg"], MODE, why, ",".join(missing), ",".join(too_small),
                       identical, "|".join(STATE["fail"])[:400]))
    log(open(os.path.join(OUT, "verdict.txt"), encoding="utf-8").read().strip())
    for name in sorted(STATE["files"]):
        h = hashlib.sha256(open(os.path.join(OUT, name), "rb").read()).hexdigest()[:16]
        log("  %-38s %9d  %s" % (name, STATE["files"][name], h))
    return 0 if ok else 1


if __name__ == "__main__":
    try:
        sys.exit(main())
    except Exception as exc:  # noqa: BLE001 — أي انهيار لازم يوصل كـFAIL مش كـ«مفيش مخرجات»
        import traceback
        traceback.print_exc()
        sys.exit(finish(False, "script crashed: %s" % exc))
