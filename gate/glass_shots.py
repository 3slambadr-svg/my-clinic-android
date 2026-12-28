"""صور المعاينة للزجاج: شاشات حقيقية من الإيميوليتور، نهارًا وليلًا، والدرج مقفول ومفتوح.

مش بيقيس حاجة — بيسجّل. الفحص بيفضل gate/drive.py، والملف ده بياخد صور وفيديو
عشان الدكتور يشوف الشكل قبل أي دمج.
"""
import os
import re
import subprocess
import sys
import threading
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
    # الشجرة بتتقري **بعد** ما الحركة تسكن: الدرج بيتحرك بتحويل scale، والإحداثيات
    # المقروءة في نص الحركة بتوصل على صف تاني. ده اللي خلّى ضغطة «المصروفات» تفتح
    # الإشعارات مرة، وضغطة «الوضع الليلي» تضيع مرة.
    settled()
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


# بصمة الأداء: التطبيق ده عنده تاريخ «بيتقل» وعمره ما كان له رقم. الأرقام دي
# بتتاخد من نفس الشاشة اللي بتتصور — وإلا بتبقى بتوصف شاشة تانية.
# ملاحظة: إحداثيات السحب مفترضة 1080 عرض ووضع رأسي.
def perf_baseline(out_dir):
    import os
    # الباكدج هو PKG مش الاسم المجرّد: اللان بيشغّل flavour الديمو، والـ
    # applicationIdSuffix ".demo" معناه إن المثبَّت com.drbadr.myclinic.demo.
    # بالاسم المجرّد كان dumpsys بيرد "No process found" والملف بيتملى نص
    # أخطاء شكله أرقام.
    sh("dumpsys", "gfxinfo", PKG, "reset")
    w, h = size()
    for frac in (0.30, 0.62, 0.30):
        sh("input", "swipe", str(int(w * 0.5)), str(int(h * 0.75)),
           str(int(w * 0.5)), str(int(h * frac)), "260")
        time.sleep(0.5)
    summary = sh("dumpsys", "gfxinfo", PKG)
    frames = sh("dumpsys", "gfxinfo", PKG, "framestats")
    starts = []
    for _ in range(5):
        # force-stop قبل كل واحدة: من غيرها أول واحدة بس باردة والباقي
        # resume بعشرات المللي — رقم سريع شكله نجاح وهو مش cold start.
        sh("am", "force-stop", PKG)
        time.sleep(0.8)
        starts.append(sh("am", "start", "-W", "-n",
                         "%s/.MainActivity" % PKG).strip())
        time.sleep(0.4)
    path = os.path.join(out_dir, "gfxinfo.txt")
    with open(path, "w", encoding="utf-8") as f:
        f.write("package: %s\n" % PKG)
        f.write("\n=== dumpsys gfxinfo (summary) ===\n")
        f.write(summary or "")
        f.write("\n\n=== dumpsys gfxinfo framestats ===\n")
        f.write(frames or "")
        f.write("\n\n=== am start -W x5 (force-stopped each time) ===\n")
        f.write("\n".join(starts))
    print("%s %d bytes (package %s)" % (path, len(summary or ""), PKG))


# «سجل الأخطاء» موجود في الدرج بس — مش على الرئيسية. علامة بتقول إن الدرج مفتوح
# فعلاً، بدل ما نستنى ١.٦ ثانية ونتوكل على الحظ.
# علامة الدرج: كان «سجل الأخطاء» لوحده. في #103 الدرج كان مفتوح في الصورة
# تماماً (كل الصفوف باينة والتبديل تحت) والأداة قالت «الدرج مافتحش»، فمافيش
# وضع ليلي اتصوّر أصلاً و06_patients_dark اتخطّت. أكتر من علامة، ومحاولتين
# للـdump: الشجرة ساعات بترجع فاضية والحركة لسه شغالة.
DRAWER_MARKS = ("سجل الأخطاء", "الإعدادات", "الوضع الليلي")


def app_in_front():
    """التطبيق هو اللي في المقدمة؟ صورة اللانشر اتخدت مرة واتسمّت «الدرج في الوضع الليلي»."""
    out = sh("dumpsys", "window")
    for line in (out or "").splitlines():
        if "mCurrentFocus" in line or "mFocusedApp" in line:
            if PKG in line:
                return True
    return False


def _raw_screen():
    """شاشة خام RGBA — من غير PNG ومن غير أي مكتبة صور، عشان نقدر نقيس سطوع
    منطقة. سطر الرأس ١٢ أو ١٦ بايت حسب إصدار أندرويد، فبنجرّب الاتنين
    ونتأكد إن الطول مطابق."""
    data = subprocess.run(["adb", "exec-out", "screencap"], capture_output=True).stdout or b""
    if len(data) < 16:
        return None, 0, 0
    w = int.from_bytes(data[0:4], "little")
    h = int.from_bytes(data[4:8], "little")
    for hdr in (12, 16):
        if len(data) >= hdr + w * h * 4:
            return data[hdr:hdr + w * h * 4], w, h
    return None, 0, 0


def _mean_band(x0, x1, step=8):
    px, w, h = _raw_screen()
    if not px or w == 0:
        return None
    total = 0
    n = 0
    for y in range(0, h, step):
        row = y * w * 4
        for x in range(x0, min(x1, w), step):
            i = row + x * 4
            total += (px[i] * 299 + px[i + 1] * 587 + px[i + 2] * 114) // 1000
            n += 1
    return (total / n) if n else None


def drawer_is_open():
    for _ in range(2):
        labels = [n["label"] for n in nodes(ui())]
        if any(mark in label for label in labels for mark in DRAWER_MARKS):
            return True
        time.sleep(0.4)
    # الفحص بالشجرة فشل مرتين — في #103 و#113 الدرج كان مفتوح في الصورة
    # والأداة قالت مقفول، فالـdump مش شايف صفوف الدرج أصلاً. البكسل مابيكدبش:
    # الدرج في RTL بيفتح من اليمين، والحجاب بيغمّق اللي تحته. لو الشريط
    # الشمال بقي أغمق من اليمين بمقدار واضح، الدرج مفتوح.
    px, w, h = _raw_screen()
    if px and w:
        def band(x0, x1):
            total = 0
            n = 0
            for y in range(0, h, 8):
                row = y * w * 4
                for x in range(x0, min(x1, w), 8):
                    i = row + x * 4
                    total += (px[i] * 299 + px[i + 1] * 587 + px[i + 2] * 114) // 1000
                    n += 1
            return (total / n) if n else None
        left = band(0, w // 8)
        right = band(w * 7 // 8, w)
        if left is not None and right is not None and right > 1 and left < right * 0.92:
            return True
    return False


def settled(limit=4.0):
    """الحركة بتخلص قبل الصورة: بناخد فريمين ورا بعض لحد ما يتساووا."""
    t0 = time.time()
    last = frame()
    while time.time() - t0 < limit:
        time.sleep(0.35)
        cur = frame()
        if cur == last and len(cur) > 1024:
            return True
        last = cur
    return False


def animations_off():
    """الحركات بتتقفل على الإيميوليتور قبل أي صورة.

    الدرج بيتحرك بتحويل scale، و`settled()` بيقارن سكرين شوتس — واتنين متساويين
    وممكن الصف لسه بيتحرك. الضغطة بتتحسب على مكان والصف يكون اتحرك. بدل ما نقيس
    حوالين الحركة، بنشيلها من المعادلة.
    """
    for k in ("window_animation_scale", "transition_animation_scale", "animator_duration_scale"):
        sh("settings", "put", "global", k, "0")


def animations_on():
    """عكس [animations_off] — للفيديو اللي بيصوّر الحركة بس.

    تبديل الوضع بيفتح دايرة، والدايرة دي **بتحترم «تقليل الحركة»**: لو
    `animator_duration_scale` صفر، التطبيق بيبدّل فوري (وده الصح). السكربت ده بيطفي
    الحركة قبل كل الصور، فلازم ترجع قبل تصوير الحركة — وإلا الفيديو بيورّي تبديل
    فوري والحركة تبان مش موجودة وهي موجودة.
    """
    for k in ("window_animation_scale", "transition_animation_scale", "animator_duration_scale"):
        sh("settings", "put", "global", k, "1")


def theme_clip():
    """فيديو قصير للحركة لوحدها: القمر اللي في البار، وبعدين صف الوضع في الدرج.

    الدكتور بيحكم على الحركة من الفيديو، فلازم يبان إن الدايرة بتفتح **من الزرار
    اللي اتضغط** — مش لقطة قبل ولقطة بعد.
    """
    animations_on()
    # **الحركة بتتباطأ للتصوير بس.** `screenrecord` بيبعت فريم لما الشاشة تتغيّر،
    # فـ٤٣٠ مللي بتخلص بين فريمين والفيديو يبان تبديل فوري — ده اللي حصل ٢٩/١٢
    # والفيديو مابقاش دليل. الإعداد ده `adb` بس اللي بيكتبه، والتطبيق على جهاز
    # الدكتور مابيشوفوش (الافتراضي ٤٣٠ في الكود).
    sh("settings", "put", "global", "theme_reveal_ms", "3000")
    time.sleep(0.8)
    if not ensure_app():
        print("theme_clip: the app is not in front")
        return
    if theme_is_dark() and not set_theme(False):
        print("theme_clip: could not start from light")
        return
    tap_label("الرئيسية")
    time.sleep(1.2)
    rec = subprocess.Popen(
        ["adb", "shell", "screenrecord", "--bit-rate", "12000000",
         "--time-limit", "18", "/sdcard/theme_reveal.mp4"]
    )
    time.sleep(2.0)
    # (١) القمر اللي في البار: نهار ← ليل. الدايرة بتفتح من الزرار ده.
    if not tap_label("الوضع الليلي"):
        print("theme_clip: the moon in the bar was not found")
    time.sleep(3.5)
    # (٢) صف الوضع في الدرج: ليل ← نهار. الدايرة بتفتح من الصف.
    if open_drawer():
        if not tap_label("الوضع النهاري"):
            print("theme_clip: the drawer row was not found")
        time.sleep(3.0)
        close_drawer()
    else:
        print("theme_clip: the drawer did not open")
    try:
        rec.wait(timeout=30)
    except Exception:
        rec.kill()
    out = os.path.join(OUT, "theme_reveal.mp4")
    adb("pull", "/sdcard/theme_reveal.mp4", out)
    print("theme clip bytes", os.path.getsize(out) if os.path.exists(out) else 0)
    sh("settings", "delete", "global", "theme_reveal_ms")
    animations_off()


def size():
    out = sh("wm", "size")
    m = re.search(r"(\d+)x(\d+)", out or "")
    return (int(m.group(1)), int(m.group(2))) if m else (1080, 2340)


def open_drawer():
    """يفتح الدرج ويتأكد إنه اتفتح، ويستنى الحركة تخلص.

    الصورة اللي اتخدت قبل كده كانت في نص الحركة (التسميات لسه مرسومتش)، والتانية
    كانت صورة اللانشر. الاتنين سببهم واحد: الضغط والتصوير من غير تأكيد.
    """
    if drawer_is_open():
        settled()
        return True
    before = frame()
    if not tap_label("القائمة"):
        w, h = size()
        sh("input", "tap", str(int(w * 0.96)), str(int(h * 0.10)))
    t0 = time.time()
    while time.time() - t0 < 6.0:
        time.sleep(0.4)
        if drawer_is_open():
            settled()
            return True
    return False


def close_drawer():
    """يقفل الدرج ويتأكد إنه اتقفل — «رجوع» من غير تأكيد كان بيخرج من التطبيق."""
    if not drawer_is_open():
        return True
    # الأول: ضغطة برّه الدرج (على الاسكريم الشمال) — مش «رجوع»، لأن «رجوع» على درج
    # مقفول أصلاً بيقفل النشاط نفسه ويسيب الشاشة على اللانشر.
    w, h = size()
    for _ in range(2):
        sh("input", "tap", str(int(w * 0.06)), str(int(h * 0.5)))
        t0 = time.time()
        while time.time() - t0 < 2.5:
            time.sleep(0.3)
            if not drawer_is_open():
                settled()
                return True
    for _ in range(2):
        sh("input", "keyevent", "KEYCODE_BACK")
        t0 = time.time()
        while time.time() - t0 < 3.0:
            time.sleep(0.3)
            if not drawer_is_open():
                settled()
                return True
    return False


# آخر وضع اتأكدنا منه. الحقيقة بتتقري من الدرج (الصف بيقول العكس: في الليل بيعرض
# «الوضع النهاري»)، لكن الدرج مقفول معظم الوقت — فبنخزّن اللي اتأكدنا منه بدل ما
# نسأل شجرة الواجهة عن صف مش موجود وناخد «مش ليلي» كإجابة كدابة.
_THEME = {"dark": False}


def drawer_offers_day_mode():
    labels = {n["label"] for n in nodes(ui())}
    return "الوضع النهاري" in labels


def theme_is_dark():
    return _THEME["dark"]


def set_theme(dark):
    """يبدّل الوضع من الدرج ويتأكد إنه اتبدّل فعلاً — بمحاولات، مش ضغطة واحدة.

    الصورة اللي اسمها «نهار» وهي ليل أسوأ من صورة ناقصة: بتكدب على اللي بيبص.
    """
    for _ in range(3):
        if not open_drawer():
            ensure_app()
            continue
        if drawer_offers_day_mode() == dark:
            _THEME["dark"] = dark          # أصلاً على الوضع المطلوب
            close_drawer()
            return True
        # الصف بيعرض الوضع اللي هيروح له، مش الوضع الحالي: في النهار بيعرض
        # «الوضع الليلي». الكود القديم كان بيضغط العكس، فالوضع عمره ماتبدل.
        tap_label("الوضع الليلي" if dark else "الوضع النهاري")
        time.sleep(1.8)
        # الضغطة على الصف ممكن تقفل الدرج — بنتأكد من جوه الدرج تاني.
        if not drawer_is_open():
            open_drawer()
        if drawer_offers_day_mode() == dark:
            _THEME["dark"] = dark
            close_drawer()
            ensure_app()
            return True
    close_drawer()
    ensure_app()
    return False


def ensure_app():
    """التطبيق في المقدمة، ولو مش — يرجّعه. الكابتشر مابيسيبش صورة ناقصة بسبب ضغطة ضاعت."""
    if app_in_front():
        return True
    sh("am", "start", "-n", PKG + "/" + ACT)
    time.sleep(2.0)
    for _ in range(6):
        if app_in_front():
            settled()
            return True
        time.sleep(0.5)
    return False


def shot(name, require=None, why=""):
    # الصورة مش بتتحفظ إلا والتطبيق في المقدمة والشرط متحقق: صورة اللانشر اللي
    # اتسمّت «الدرج في الوضع الليلي» مكانت هتعدي من هنا.
    if not app_in_front():
        print("SKIP %s: التطبيق مش في المقدمة" % name)
        return False
    if require is not None and not require():
        print("SKIP %s: %s" % (name, why or "الشرط مش متحقق"))
        return False
    data = subprocess.run(["adb", "exec-out", "screencap", "-p"], capture_output=True).stdout or b""
    path = os.path.join(OUT, name)
    with open(path, "wb") as f:
        f.write(data)
    same = data == _LAST["data"] and len(data) > 1024
    _LAST["data"] = data
    print("%s %d bytes%s" % (path, len(data), "  (IDENTICAL to the previous shot)" if same else ""))
    return True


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
    animations_off()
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
        ["adb", "shell", "screenrecord", "--bit-rate", "8000000",
         "--time-limit", "20", "/sdcard/glass.mp4"]
    )
    # screenrecord بيبعت فريم لما الشاشة تتغير بس — على شاشة ساكنة بينزّل لحد ١.٧
    # فريم في الثانية، والفيديو يطلع سلايد شو. حركة صغيرة مستمرة بتحافظ على معدل
    # فريم حقيقي من غير ما تغيّر اللي بيتصوّر.
    def nudge():
        for _ in range(12):
            time.sleep(1.5)
            sh("input", "swipe", "360", "1200", "360", "1150", "120")
    threading.Thread(target=nudge, daemon=True).start()
    time.sleep(2)
    if open_drawer():
        shot("03_drawer_light.png", require=drawer_is_open, why="الدرج مش مفتوح في الصورة")
        # الوضع الليلي بقى صف في الدرج مش قمر في البار
        close_drawer()
        if not set_theme(True):
            print("الوضع الليلي ماتبدلش")
        # الرئيسية في الوضع الليلي لازم تكون من غير الدرج: القفل بيتأكد قبل التصوير.
        shot("04_home_dark.png",
             require=lambda: not drawer_is_open() and theme_is_dark(),
             why="الدرج لسه مفتوح أو الوضع مش ليلي")
    else:
        print("the drawer did not open in light mode")
        shot("04_home_dark.png", require=lambda: not drawer_is_open(), why="الدرج مفتوح")
    if open_drawer():
        shot("05_drawer_dark.png", require=drawer_is_open, why="الدرج مش مفتوح في الصورة")
        close_drawer()
    for label in ("الحجوزات", "المرضى"):
        tap_label(label)
        time.sleep(1.4)
    shot("06_patients_dark.png", require=theme_is_dark, why="الوضع مش ليلي")
    # رجوع للنهار: كل الصور اللي بعد كده اسمها نهار، ولازم تبقى نهار فعلاً.
    if not set_theme(False):
        print("الوضع النهاري مارجعش")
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
        # الصورة بتتحفظ بس لو الشاشة اللي اسمها عليها: «الإشعارات» طلعت الرئيسية
        # و«فورم الحجز» طلع الدرج — صورة باسم غلط أسوأ من صورة ناقصة.
        want = path[-1]
        shot("%s.png" % name,
             # مطابقة تامة مش «فيها الكلمة»: «الإشعارات» موجودة في نص البانر على
             # الرئيسية، فالمطابقة الجزئية عدّت صورة الرئيسية باسم الإشعارات.
             require=lambda: (not drawer_is_open()) and any(n["label"] == want for n in nodes(ui())),
             why="الشاشة مش اللي اسمها (%s)" % want)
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
    # الفيديو الطويل بيغطي أول ٢٠ ثانية بس، وتبديل الوضع بيحصل بعديها في الغالب.
    # الفيديو القصير ده بيصوّر الحركة لوحدها من الزرارين.
    try:
        theme_clip()
    except Exception as e:
        print("theme clip skipped: %s" % e)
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
    # آخر حاجة: بصمة الأداء على نفس الشاشة اللي اتصورت — مش على شاشة تانية.
    try:
        perf_baseline(OUT)
    except Exception as e:
        print("perf baseline skipped: %s" % e)
    return 0


if __name__ == "__main__":
    sys.exit(main())
