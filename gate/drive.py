#!/usr/bin/env python3
"""Acceptance gate driver for my-clinic-android.

Deterministic. No language model. Nothing is taken from the app's own report of
itself. Every claim comes from outside the app: unfiltered logcat, the events
buffer, dumpsys, the accessibility tree, and a screenshot at the moment of the
touch.

Contract (matches .github/workflows/device-trace.yml):
  run from the repository root as `python3 gate/drive.py`
  reads TRACE_APK (absolute path to the demo APK) and TRACE_OUT (results dir)
  honours ANDROID_SERIAL
  writes $TRACE_OUT/summary.md, per-check evidence dirs, screenshots
  exits 0 only if every required check passed

Verdicts:
  OPENED            ActivityTaskManager START fired and the expected text is up
  IN_PROCESS_ROUTE  no START, expected text up (Compose navigation, one activity)
  REFUSED_ACTIVITY  START fired, expected text absent: the intent fired and the
                    activity refused or bounced
  SILENT_CLICK      no START and the tree is unchanged: the click path never
                    called startActivity
  WRONG_TARGET      a START fired for a component we did not ask for
  SELF_CLOSING      am_create then am_finish for the target inside 400 ms
  CRASH / ANR       FATAL EXCEPTION / am_crash / am_anr for our pid
  NO_CLICKABLE_ANCESTOR  the label we matched has no clickable ancestor
  LABEL_MISMATCH    the screen opened but shows a word other than the spec's
"""

import json
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
OUT = os.environ.get("TRACE_OUT") or os.path.join(ROOT, "results")
APK = os.environ.get("TRACE_APK") or ""
SERIAL = os.environ.get("ANDROID_SERIAL") or ""

# شرايح التشغيل: مجموعة أو أكتر من {paths, nav, rx, money, lock, round2}. فاضية = كل حاجة،
# زي الأول بالحرف. كل شريحة بتشتغل على جهاز لوحدها، والملخص بتاعها بيقول إنها شريحة.
ONLY = [x.strip() for x in (os.environ.get("TRACE_ONLY") or "").split(",") if x.strip()]


def want(group):
    return not ONLY or group in ONLY

CFG = json.load(open(os.path.join(HERE, "paths.json"), encoding="utf-8"))
# The demo build is what the lanes drive; the real build has its own package id, and the one
# lane that installs it says so through GATE_PKG. Hard-coding the demo id made that lane
# impossible to write.
PKG = os.environ.get("GATE_PKG") or CFG["applicationId"]

RESULTS = []
STEP = 0
LOGS = {}


# ---------------------------------------------------------------- plumbing

def adb(*a, timeout=180, data=None):
    cmd = ["adb"] + (["-s", SERIAL] if SERIAL else []) + [str(x) for x in a]
    r = subprocess.run(cmd, capture_output=True, input=data, timeout=timeout)
    return r.stdout.decode("utf-8", "replace")


def adb_bytes(*a, timeout=180):
    cmd = ["adb"] + (["-s", SERIAL] if SERIAL else []) + [str(x) for x in a]
    return subprocess.run(cmd, capture_output=True, timeout=timeout).stdout


def sh(*a, **kw):
    return adb("shell", *a, **kw)


def dev_sh(cmd, timeout=180):
    """Run one command string on the device.

    adb joins its arguments with spaces, so sh("sh", "-c", "find /sdcard -name '*.pdf'")
    reached the device as `sh -c find /sdcard -name *.pdf`: the quoting was gone, find ran
    against the working directory, its errors went to /dev/null, and the walk reported a PDF
    that was sitting in Downloads as missing for two hours. A single string keeps its quoting.
    """
    return adb("shell", cmd, timeout=timeout)


def host(cmd, timeout=120):
    """Run a command on the runner itself, not on the device."""
    r = subprocess.run(cmd, shell=True, capture_output=True, timeout=timeout)
    return (r.stdout + r.stderr).decode("utf-8", "replace")


def note(msg):
    print("::notice::%s" % msg, flush=True)


def start_logs():
    os.makedirs(OUT, exist_ok=True)
    for name, args in (("main", ["logcat", "-v", "threadtime"]),
                       ("events", ["logcat", "-b", "events", "-v", "threadtime"])):
        path = os.path.join(OUT, "logcat_%s.txt" % name)
        f = open(path, "wb")
        cmd = ["adb"] + (["-s", SERIAL] if SERIAL else []) + args
        p = subprocess.Popen(cmd, stdout=f, stderr=subprocess.STDOUT)
        LOGS[name] = (p, f, path)


def mark():
    m = {}
    for name, (p, f, path) in LOGS.items():
        f.flush()
        m[name] = os.path.getsize(path)
    return m


def since(m):
    out = {}
    for name, (p, f, path) in LOGS.items():
        f.flush()
        with open(path, "rb") as g:
            g.seek(m[name])
            out[name] = g.read().decode("utf-8", "replace")
    return out


def stop_logs():
    for name, (p, f, path) in LOGS.items():
        try:
            p.terminate()
        except Exception:
            pass
        try:
            f.close()
        except Exception:
            pass


# ---------------------------------------------------------------- the tree

_IN_UI = False


def _dump_xml(tries=3):
    """A dump that is known to be this screen's.

    `uiautomator dump` refuses to write when it cannot reach an idle state
    (`ERROR: could not get idle state`), and the file then still holds the *previous*
    screen. Reading it as the current screen is how C09 read "label المرضى not on screen"
    on a screen that had the bar drawn, and how C17 read `nav []` from a stale tree while
    the dump written at the verdict showed all five tabs (#198).
    """
    xml = ""
    for i in range(1, tries + 1):
        out = str(sh("uiautomator", "dump", "/sdcard/ui.xml"))
        xml = sh("cat", "/sdcard/ui.xml")
        bad = ("error" in out.lower() or "could not" in out.lower()
               or "couldn't" in out.lower() or len(xml) < 500
               or "<hierarchy" not in xml)
        if not bad:
            if i > 1:
                print("UI-DUMP ok after %d tries bytes=%d" % (i, len(xml)), flush=True)
            return xml
        last = (out.strip().splitlines() or ["no output"])[-1][:120]
        print("UI-DUMP retry=%d why=%s bytes=%d" % (i, last, len(xml)), flush=True)
        time.sleep(0.6)
    return xml


def ui():
    """The screen's own tree, with a system dialog cleared out of the way first.

    An ANR dialog («Pixel Launcher isn't responding / Close app / Wait») sits over the app and
    replaces the whole dump with three nodes — C17 then read `nav []` and failed a screen that
    was drawn correctly underneath. This has now cost three lanes in one night, so the dialog
    is cleared and the dump re-taken here, once, rather than being left to each caller.
    """
    global _IN_UI
    xml = _dump_xml()
    if not _IN_UI and any(w in xml for w in ("isn't responding", "is not responding",
                                             "Not responding", "لا يستجيب", "لا تستجيب")):
        _IN_UI = True
        try:
            dismiss_system_dialogs()
        finally:
            _IN_UI = False
        sh("uiautomator", "dump", "/sdcard/ui.xml")
        xml = sh("cat", "/sdcard/ui.xml")
    return xml


def parse(xml):
    """Return (nodes, parent): nodes in document order, parent maps index -> parent index.

    Indexes, not object ids: the C implementation of ElementTree hands back a fresh
    proxy on every access, so id() is not stable and a parent map keyed on it finds
    nothing.
    """
    try:
        root = ET.fromstring(xml)
    except Exception:
        return [], {}
    nodes, parent = [], {}

    def walk(e, pi):
        idx = len(nodes)
        # «selected» زيادة على الستة: الشاشة نفسها بتقول أي تاب مفعّل، بدل ما الفحص
        # يستنتجها من محتوى تاب تاني (وده اللي خلّى C21e يتهم تاب إنه مفتحش وهو مفتوح).
        d = {k: e.get(k, "") for k in
             ("text", "content-desc", "class", "bounds", "clickable", "resource-id", "package",
              # selected is the app's own statement about which tab is active. Without it a
              # check has to infer the active tab from content, and content that is drawn above
              # the tabs stays in the tree whichever tab is open — which is exactly how C21e
              # failed a tab that had switched.
              "selected")}
        d["_i"] = idx
        nodes.append(d)
        parent[idx] = pi
        for c in list(e):
            walk(c, idx)

    walk(root, None)

    # حد نافذة التطبيق السفلي، من الشجرة نفسها (أول node). ده الأخر اللي
    # التطبيق بيرسم فيه، وتحته شريط النطام أو فراغ مش من التطبيق. الدوسة
    # الأعمق في التاب لازم تقف جوّه، مش جوّه زرار Home.
    try:
        m0 = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", nodes[0]["bounds"] or "")
        if m0:
            _LAST_ROOT["bottom"] = int(m0.group(4))
    except Exception:
        pass

    # A label inside a Compose NavigationBarItem comes back from uiautomator with
    # bounds="[0,0][0,0]" on Android 11, while the bar itself is drawn and tappable on screen.
    # C17 read that as "the nav bar is missing" and failed a screen that was right in front of
    # it: the dump held «الرئيسية … المزيد», all five at zero size. So a zero-size node takes the
    # bounds of its nearest ancestor that has a real size and is narrow enough to be that item
    # and not the whole bar — a full-width ancestor would make every tab tap the middle one,
    # which is worse than failing.
    width = _screen_size()[0]
    for d in nodes:
        if d["bounds"] and d["bounds"] != "[0,0][0,0]":
            continue
        a = parent.get(d["_i"])
        hops = 0
        while a is not None and hops < 6:
            anc = nodes[a]
            b = anc["bounds"]
            m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", b or "")
            if m:
                w = int(m.group(3)) - int(m.group(1))
                h = int(m.group(4)) - int(m.group(2))
                if w > 0 and h > 0 and w < 0.30 * width:
                    d["bounds"] = b
                    d["_inherited"] = True
                    break
            a = parent.get(a)
            hops += 1

    # On Android 11 the whole NavigationBar comes back at zero size — the label, the clickable
    # item and the bar itself — while it is drawn and tappable on the screen (C17's own
    # screenshot shows all five tabs). Nothing in the tree can be tapped there, so the bar is
    # placed where it visibly is: the bottom band, split into one column per tab in the spec's
    # order, right to left because the app is RTL. The order is the spec's, not a guess, and
    # go_tab still requires the screen to change before it calls a tap a success.
    spec = CFG.get("bottomNavSpec") or []
    if spec:
        w, h = _screen_size()
        # الشريط مش دايماً ملزوق في الحافة: في نسخة الزجاج بقى حباية عايمة بحواف مدورة
        # ومسافة تحتها، فمكانه في paths.json بدل ما يكون رقم مكتوب هنا.
        band = CFG.get("navBand") or [0.87, 0.945]
        top, bottom = int(h * band[0]), int(h * band[1])
        for d in nodes:
            if d["bounds"] not in ("", "[0,0][0,0]"):
                continue
            lab = (d["text"] or d["content-desc"] or "").strip()
            if lab in spec:
                i = spec.index(lab)
                x2 = w - int(w * i / float(len(spec)))
                x1 = w - int(w * (i + 1) / float(len(spec)))
                d["bounds"] = "[%d,%d][%d,%d]" % (x1, top, x2, bottom)
                d["_synthetic_nav"] = True
    return nodes, parent


_VISIBLE = {}

# حد نافذة التطبيق من آخر dump. بيتستخدم عشان ماندوسش تحته.
_LAST_ROOT = {}


def _nav_inset_px():
    """ارتفاع شريط التنقل بتاع النطام، **مقروء من الجهاز** مش مفترض.

    24dp هو مقاس شريط الإيماء (gesture pill) على الأجهزة الحديثة. على جهاز
    **بزرار** (api29/api30 هنا) الشريط 48dp = 132px، فالأداة كانت بتحسب المساحة
    المتاحة أطول من الحقيقة بـ66px — وده الجزء اللي فيه زرار Home.

    اللي حصل في القبول 53091308377: سوايب C09 على api29 بدأ من y=2258،
    و`center()` بيبدأ من آخر المساحة المتاحة ناقص 16px (2274−16=2258)، ومركز زرار
    Home على الشاشة دي 2263. يعني الأداة **دوست على زرار Home**، والتطبيق راح
    للخلفية، والفحص قال «أحمد محمود مش على الشاشة» — على api34 (إيماء) عدّى
    لأنه فعلاً 24dp. الدليل: شاشة C09 على api29 هي اللانشر بفوكس البحث.

    المصدر `mStableInsets` من `dumpsys window` (نفس الرقم اللي النطام بيقوله
    للتطبيق). لو مش موجود، بنرجع لـ`systemNavDp` زي الأول — يعني الفحص مايخربش
    لو السطر اتغير في نسخة أندرويد تانية.
    """
    if "nav_px" in _VISIBLE:
        return _VISIBLE["nav_px"]
    dpi = _density_dpi()
    fallback = int(round(float(CFG.get("systemNavDp", 24)) * dpi / 160.0))
    px = fallback
    try:
        out = sh("dumpsys", "window") or ""
        m = re.search(r"mStableInsets=Rect\(\s*-?\d+,\s*-?\d+\s*-\s*-?\d+,\s*(\d+)\s*\)", out)
        if m:
            got = int(m.group(1))
            if got > 0:
                px = got
            _VISIBLE["nav_source"] = "mStableInsets bottom=%d" % got
        else:
            _VISIBLE["nav_source"] = "no mStableInsets in dumpsys window, fallback %d" % fallback
    except Exception as e:
        _VISIBLE["nav_source"] = "dumpsys failed (%s), fallback %d" % (e, fallback)
    _VISIBLE["nav_px"] = px
    return px


def _density_dpi():
    """كثافة الجهاز مرة واحدة: البار 104dp، وبالبكسل بيتحسب من الكثافة."""
    if "dpi" not in _VISIBLE:
        dpi = 0
        try:
            out = sh("wm", "density") or ""
            m = re.search(r"(\d+)", out)
            if m:
                dpi = int(m.group(1))
        except Exception:
            dpi = 0
        _VISIBLE["dpi"] = dpi or 320
    return _VISIBLE["dpi"]


def visible_rect():
    """المساحة اللي الدوسة بتوصلها وبتتشاف: الشاشة ناقص شريط النظام وناقص البار.

    البار بيترسم جوه نافذة التطبيق فوق المحتوى، فحدود العقدة بتمتد تحته وهو مش شايفها.
    الأرقام من نفس المصدر اللي الشاشة بتتقاس بيه، مش من نسبة مخمّنة.
    """
    if "rect" in _VISIBLE:
        return _VISIBLE["rect"]
    try:
        w, h = _screen_size()
    except Exception:
        return (0, 0, 10 ** 6, 10 ** 6)
    dpi = _density_dpi()
    nav_px = _nav_inset_px()
    bar_px = int(round(float(CFG.get("barHeightDp", 104)) * dpi / 160.0))
    # شريط التنقل بتاع التطبيق جزء من نافذة التطبيق، مش من شريط النظام. طرح ارتفاعه من
    # المساحة المتاحة كان بيقص الشاشة عند 1024 على جهاز طوله 1280، والبار مرسوم عند
    # 1108..1204 — فالأداة كانت ترمي البار نفسه وتقول «مش على الشاشة» (#210: C17 `nav []`،
    # C11 «التقارير مش على الشاشة» وهي في الشجرة، وC20a عمره ما وصل شاشة المريض).
    # المساحة بقت الطول ناقص شريط النظام بس، وحد البار بيتسجّل عشان `center()` تفرّقه عن
    # محتوى مخفي وراه.
    rect = (0, 0, w, max(0, h - nav_px))
    _VISIBLE["rect"] = rect
    _VISIBLE["bar_top"] = max(0, h - nav_px - bar_px)
    _VISIBLE["bar_px"] = bar_px
    print("VISIBLE rect=%s size=%dx%d dpi=%d bar_top=%d nav_px=%d (%s)"
          % (list(rect), w, h, dpi, _VISIBLE["bar_top"], nav_px,
             _VISIBLE.get("nav_source", "?")), flush=True)
    return rect


def center(b):
    """منتصف الجزء الظاهر من العقدة — مش منتصف مستطيلها الكامل.

    عقدة آخرها تحت البار منتصفها بيقع في الفراغ اللي بين المحتوى والبار: دوسة مالهاش
    أثر، وفحص بيقول «الصف ميت». لو مفيش جزء ظاهر أصلاً بنرجّع (None, None) و`tap()`
    بيطبع OUT-OF-REACH بدل ما يدوس في الفراغ.
    """
    m = re.findall(r"\[(\d+),(\d+)\]", b or "")
    if len(m) < 2:
        return None
    (x1, y1), (x2, y2) = [(int(a), int(c)) for a, c in m[:2]]
    vx1, vy1, vx2, vy2 = visible_rect()
    # العقدة اللي بتبدأ جوّه شريط التنقل بتاع التطبيق هي البار نفسه، مش محتوى مستخبّي وراه:
    # تتداس كاملة وبتتكتب TAP-IN-BAR. المحتوى اللي بيبدأ فوق البار ويمتد تحته بيتقطع عند
    # حد البار زي الأول — الحماية اللي كانت موجودة ما اتشالتش، البار بس بقى مرئي.
    bar_top = _VISIBLE.get("bar_top")
    # العقدة عقدة بار لو: (أ) بتبدأ عند حد البار أو تحته، و(ب) بتوصل لآخر نافذة التطبيق.
    # (ب) هي اللي بتفرّق البار عن محتوى مستخبّي وراه: صف بيبدأ عند 1030 ويخلص 1100 محتوى
    # تحت البار مش البار — وده مابيتداسش (بيرجع None زي الأول).
    _tol = int(round(8 * _density_dpi() / 160.0))
    _edge = int(round(24 * _density_dpi() / 160.0))
    # على Android 10/11 (api 29/30) عنصر التاب بيطلع من uiautomator بارتفاع سطره بس
    # (المزيد [90,2038][270,2072]) مش بارتفاع البار — فشرط «لازم يوصل لآخر النافذة»
    # كان بيرمي كل تاب، و`center()` كانت تقصّه عند `bar_top` فيرجع None، و`tap()` تطبع
    # OUT-OF-REACH وما تدوسش: C17 `nav []` وC19 «المزيد مش بيفتح» على api 29/30،
    # والتطبيق سليم. العنصر اللي بيبدأ جوّه باند البار وبيقع **كله** جوّه الباند
    # وارتفاعه أقل من نص البار = تاب. صف محتوى مستخبّي ورا البار أطول من كده ومابيقعش
    # كله جوّه الباند، فالحماية القديمة ما اتشالتش.
    bar_px = _VISIBLE.get("bar_px") or max(1, vy2 - (bar_top if bar_top is not None else vy2))
    inside_band = (bar_top is not None and y1 >= bar_top - _tol and y2 <= vy2
                   and (y2 - y1) <= bar_px // 2)
    if (bar_top is not None and y1 >= bar_top - _tol and (y2 >= vy2 - _edge or inside_band)):
        bx = (x1 + x2) // 2
        # الشجرة بتقصّ عنصر التاب عند حد النافذة على api 29/30: «المرضى» اتقرأ
        # [2038..2072] ومركزه 2055، والمحتوى الحقيقي في الصورة 2070..2140 — الدوسة كانت
        # تقع في الفراغ فوق الأيقونة والفحص يقول «silent click». الطول الحقيقي 48dp،
        # فالمركز من [y1 .. y1+48dp] مش من المستطيل المقطوع.
        _item = int(round(48 * _density_dpi() / 160.0))
        by = min((y1 + max(y2, y1 + _item)) // 2, vy2 - 1)
        RUN_STATE.setdefault("bar_taps", []).append(
            {"node": b, "tapped": [bx, by], "band": [bar_top, vy2]})
        print("TAP-IN-BAR node=%s at=(%d,%d) band=%d..%d" % (b, bx, by, bar_top, vy2), flush=True)
        return (bx, by)
    # المحتوى: الدوسة بتفضل فوق حد البار. الصف [24,982][744,1072] منتصفه 1027، ولو الدوسة
    # مشيت على آخر الشاشة (1232) كانت هتقع جوّه البار — دوسة على البار بدل الصف. السقف هنا
    # `bar_top`، والبار نفسه بس هو اللي بياخد المساحة الكاملة (الفرع اللي فوق).
    bottom = vy2 if bar_top is None else min(vy2, bar_top)
    cx1, cy1 = max(x1, vx1), max(y1, vy1)
    cx2, cy2 = min(x2, vx2), min(y2, bottom)
    if cx2 <= cx1 or cy2 <= cy1:
        # None، مش (None, None): `if not c` لازم تشتغل في كل مستهلك، ونوع رجوع واحد
        # أبسط من tuple ممكن يكون جوّاه None.
        RUN_STATE["out_of_reach"] = "node %s is outside the visible area %s" % (b, list(visible_rect()))
        return None
    cx, cy = (cx1 + cx2) // 2, (cy1 + cy2) // 2
    if (cx, cy) != ((x1 + x2) // 2, (y1 + y2) // 2):
        # الدوسة اتحركت عن المنتصف الهندسي: بيتكتب عشان اللي يقرا يعرف إن الصف كان مقطوع.
        RUN_STATE.setdefault("clipped_taps", []).append(
            {"node": b, "geometric": [(x1 + x2) // 2, (y1 + y2) // 2], "tapped": [cx, cy],
             "visible": list(visible_rect())})
    return (cx, cy)


def texts(xml):
    nodes, _ = parse(xml)
    out = []
    for n in nodes:
        for v in (n["text"], n["content-desc"]):
            v = (v or "").strip()
            if v and v not in out:
                out.append(v)
    return out


def edit_count(xml):
    nodes, _ = parse(xml)
    return len([n for n in nodes if "EditText" in n["class"]])


def digest(cid, **fields):
    """One line of decisive text into driver.log.

    Until the workflow publishes the whole results folder, driver.log is the only file that
    reaches the repo on every run. So the words that decide a verdict travel in it, and a
    reader never has to take the screenshot's word for it.
    """
    parts = []
    for k in sorted(fields):
        v = fields[k]
        if isinstance(v, (list, tuple)):
            v = " | ".join(str(x) for x in v[:20])
        parts.append("%s=%s" % (k, str(v)[:700]))
    print("EVIDENCE %s %s" % (cid, "  ".join(parts)), flush=True)


def button_labels(limit=40):
    """Every clickable label on the current screen.

    A failure that lists what it saw turns the next run into an answer instead of another guess.
    """
    nodes, _ = parse(ui())
    out = []
    for n in nodes:
        if n["clickable"] != "true":
            continue
        lab = (n["text"] or n["content-desc"] or "").strip()
        if lab and lab not in out:
            out.append(lab)
        if len(out) >= limit:
            break
    return out


def find(xml, needle, field="any"):
    """Every node whose text or content-desc contains the needle, with the nearest
    clickable ancestor's centre as the place a finger would land."""
    nodes, parent = parse(xml)
    hits = []
    for n in nodes:
        hay = (n["text"] or "") + " " + (n["content-desc"] or "")
        if needle not in hay:
            continue
        if field == "contentDesc" and needle not in (n["content-desc"] or ""):
            continue
        idx, hops = n["_i"], 0
        while idx is not None and nodes[idx]["clickable"] != "true":
            idx = parent.get(idx)
            hops += 1
            if hops > 12:
                break
        target = nodes[idx] if idx is not None else n
        c = center(target["bounds"])
        # (None, None) حقيقة في بايثون: `if not c` مابتمسكش عقدة مقطوعة، فالـtap بيطلع
        # (None, None) و`max(hits, key=lambda h: h["tap"][1])` بيرمي
        # "'>' not supported between instances of 'NoneType' and 'NoneType'" — اللي وقع
        # في 52191684129 (7 نجاح / 18 فشل على اللينتين).
        if not c:
            RUN_STATE.setdefault("unreachable_nodes", []).append(target["bounds"])
            continue
        hits.append({
            "label": hay.strip()[:80],
            "tap": c,
            "bounds": target["bounds"],
            "clickable": bool(target["clickable"] == "true"),
            "class": target["class"],
            "hops": hops,
            "synthetic": bool(target.get("_synthetic_nav")),
        })
    return hits


def swipe_up():
    """Scroll the content up, the way a thumb does to reach what is below the fold."""
    h = screen_height()
    x = screen_width() // 2   # 540 is the centre of one screen, not of every screen
    sh("input", "swipe", str(x), str(int(h * 0.72)), str(x), str(int(h * 0.32)), "300")
    time.sleep(0.8)


def swipe_down():
    """Scroll the content back down, the way a thumb does to return to the top."""
    h = screen_height()
    x = screen_width() // 2
    sh("input", "swipe", str(x), str(int(h * 0.32)), str(x), str(int(h * 0.72)), "300")
    time.sleep(0.8)


def _sliver(hit):
    """العقدة اللي اتلقطت مش ظاهرة خالص: أقل من ٤dp منها فوق حد البار.

    «موجودة في الشجرة» مش «بتتداس». على api29 (رن 52613349892) درج «الإعدادات» اتقرأ
    `[462,1626][619,1631]` — ٥px من صف كامل والباقي تحت البار، والدوسة على منتصفها
    وقعت على تاب «الرئيسية» فالتطبيق راح لقايمة المرضى، وC24 قال «الشاشة الغلط»
    والتطبيق سليم.

    **والحد صغير بقصد (٤dp).** أول نسخة من الفحص ده كانت «أقل من نص العقدة فوق البار»،
    وده كان غلط: تاب البار نفسه كله تحت `bar_top` بطبيعته، فكل تاب في الشريط اتقرا
    «شرطة» و`find_scroll` بقيت تسحب بدل ما تلاقيه — C11 وC20a وC21 وC19 وقعوا كلهم
    على api30 وapi35 في رن 52631123674 («التقارير مش على الشاشة»، «شاشة المرضى مش
    متوصّلة»). الشرطة اللي بتتقصد هنا هي اللي مالهاش ارتفاع خالص، مش اللي نصها مستخبي.
    """
    bar_top = _VISIBLE.get("bar_top")
    if bar_top is None:
        return False
    m = re.findall(r"\[(\d+),(\d+)\]", (hit.get("bounds") or ""))
    if len(m) < 2:
        return False
    (x1, y1), (x2, y2) = [(int(a), int(c)) for a, c in m[:2]]
    # **العقدة اللي بتبدأ عند حد البار أو تحته هي البار نفسه، مش محتوى مستخبي وراه.**
    # من غير السطر ده، `min(y2, bar_top) - y1` بيطلع **سالب** لكل تاب في الشريط
    # (y1 = 2238، bar_top = 2064 → ‎-174)، فكل تاب بيتقرا «شرطة»، و`find_scroll` تسحب
    # أربع مرات وتقول «مش على الشاشة». ده بالظبط اللي وقع في 52762184182: C11
    # «التقارير مش على الشاشة» وهي في الشجرة بحدود [332,2238][404,2286]، وC20a عمره ما
    # وصل شاشة المريض. و`bar_probe` أثبت إن نفس التاب بينقل لما يتداس في مركزه.
    _tol = max(2, int(round(8 * _density_dpi() / 160.0)))
    if y1 >= bar_top - _tol:
        return False
    seen = min(y2, bar_top) - y1
    floor_px = max(2, int(round(4 * _density_dpi() / 160.0)))
    return seen < floor_px


def find_scroll(needle, field="any", max_swipes=4):
    """Look for a label, and scroll the container before concluding it is absent.

    Compose only composes what is on screen. A control below the fold does not exist as
    far as the accessibility tree is concerned, so "not found" without a scroll is a claim
    the driver has not earned. Returns (hits, swipes_used).

    ولقاها مقطوعة تحت البار = مالقاهاش: بنسحب لحد ما تبقى ظاهرة، مش بندوس على الشرطة
    اللي فاضلة منها ([_sliver]).
    """
    hits = find(ui(), needle, field=field)
    if hits and not _sliver(hits[0]):
        return hits, 0
    for i in range(1, max_swipes + 1):
        swipe_up()
        hits = find(ui(), needle, field=field)
        if hits and not _sliver(hits[0]):
            return hits, i
    # a control can also be above where the walk already scrolled to: the prescription header
    # with «طباعة» sits inside the scrolling column and leaves the tree once you scroll down.
    for i in range(1, max_swipes + 1):
        swipe_down()
        hits = find(ui(), needle, field=field)
        if hits and not _sliver(hits[0]):
            return hits, i
    return [], max_swipes


# ---------------------------------------------------------------- reading below the fold
#
# Compose does not put what is off screen in the accessibility tree, so one dump can only ever
# judge the first viewport. Three checks read a lane where the content was on the page and
# below the fold - C20c counted payment rows 0 -> 0, C21e called the visit lines missing, C24
# called «بيانات العيادة» missing - and each of them read the same dump again and called it
# patience. These are the only two places a swipe for reading happens in this file, so there
# is one shape of reading-swipe and one place to fix it.

def walk_back(swipes):
    """Put the screen back where the walk started."""
    for _ in range(swipes):
        swipe_down()


def save_tree(path):
    """Dump the screen and save it beside the verdict, and return the dump.

    A verdict that says «missing» without leaving what it saw is an absence of evidence, not
    evidence of absence. On api29 C21 concluded the tab was not on the file and wrote no tree
    at all, so the next reader had only its word for it. Every stage that can conclude
    «absent» now saves the tree it concluded from.
    """
    xml = ui()
    with open(path, "w", encoding="utf-8") as f:
        f.write(xml)
    return xml


def read_below_fold(complete, max_swipes=3, restore=True):
    """Walk a scrolling screen until `complete()` is satisfied, or the walk is spent.

    `complete()` re-reads the screen and returns (ok, detail). Returns (ok, swipes, detail).
    A True with swipes > 0 means the content was on the page and the instrument had not
    looked. A False means it was not on the page after the walk either. Those two are
    different answers about the app, so every caller records the swipes and says which one it
    got instead of letting them read the same in a verdict.
    """
    swipes = 0
    while True:
        ok, detail = complete()
        if ok or swipes >= max_swipes:
            break
        swipe_up()
        swipes += 1
    if restore:
        walk_back(swipes)
    return ok, swipes, detail


def rows_below_fold(match, max_swipes=3):
    """Every distinct row on a scrolling list that `match` accepts, over the whole list.

    A count taken from one viewport is not a count: the row a payment has just added can land
    below the fold. The union over the walk is the count, and the swipes come back with it so
    the verdict can say the number came from a walk. Returns (rows, swipes).
    """
    seen, swipes = [], 0
    prev = None
    for i in range(max_swipes + 1):
        now = texts(ui())
        for x in now:
            if match(x) and x not in seen:
                seen.append(x)
        # a swipe that changes nothing on the screen means the list has no more below it:
        # spending the rest of the budget there buys no rows, only a longer run
        if prev is not None and now == prev:
            break
        prev = now
        if i == max_swipes:
            break
        swipe_up()
        swipes += 1
    walk_back(swipes)
    return seen, swipes


TAP_ERRORS = []

# كل ضغطة السواق بيبعتها بتتسجل هنا بالرقم اللي اتبعت فعلاً.
# السبب: SILENT_CLICK كان بيسجل «اللي لقيته» مش «اللي ضغطته»، فالسؤال الوحيد المهم
# (ضغطت فين؟) كان محتاج إعادة تشغيل وصورة وتحليل. أي حكم دلوقتي بيطلع مع
# tap_trace.json جانب verdict.json، وفيه حالة الشاشة والقفل في أول التشغيل.
TAP_TRACE = []
RUN_STATE = {}


def note_tap(x, y, why=""):
    TAP_TRACE.append({"x": int(x), "y": int(y), "why": why, "at": round(time.monotonic(), 2)})


def _norm_label(s):
    """A label with the invisible characters the spooler sprinkles in removed.

    «حفظ بتنسيق PDF» came back from one dump with a non-breaking space and from another with a
    plain one. `exclude` compared with `==`, so the destination control was excluded on one
    screen and tapped again on the next: the ar-EG lane re-opened the menu and then reported
    "no PDF file appeared" (51978894758). A label is compared the way a person reads it.
    """
    s = (s or "").replace("\u00a0", " ").replace("\u200f", "").replace("\u200e", "")
    s = s.replace("\u200b", "").replace("\u202f", " ")
    return " ".join(s.split())


def _is_excluded(label, exclude=None, exclude_any=None):
    lab = _norm_label(label)
    if exclude and _norm_label(exclude) == lab:
        return True
    for x in exclude_any or []:
        x = _norm_label(x)
        if x and x in lab:
            return True
    return False


def tap_center(b, why=""):
    """دوسة على منتصف الجزء الظاهر من العقدة — أو `OUT-OF-REACH` ومفيش دوسة.

    `tap_center(b)` كانت بتفكّ tuple؛ لما `center` بقت ترجّع None، التفكيك بيرمي
    TypeError وبيوقف المسار كله. الدالة دي المدخل الوحيد للدوسة على عقدة.
    """
    c = center(b)
    if c is None:
        print("OUT-OF-REACH tap skipped%s: node %s is outside the visible area %s"
              % ((" for " + why) if why else "", b, list(visible_rect())), flush=True)
        note_tap(-1, -1, "OUT-OF-REACH " + (why or ""))
        return False
    tap(c[0], c[1], why)
    return True


def tap(x, y, why=""):
    """ضغطة، وفشلها مش صامت.

    `input tap` بيرجع سطر خطأ لو الحقن نفسه فشل (الجهاز تحت حمل، أو طابور الإدخال واقف).
    الكود ده كان بيرمي الخرج ويعدّي، فالسواق يفتكر إنه ضغط والشاشة ما اتغيرتش — ويقول
    "التاب مش شغال" وهو أصلاً مش واصل. الضغطة الفاشلة بتتعاد مرة، وبتتسجل.
    """
    if x is None or y is None:
        # مفيش جزء من العقدة ظاهر: مفيش دوسة. دوسة في الفراغ بتخلّي الفحص يقول «ميت»
        # وهو مااتلمسش أصلاً.
        print("OUT-OF-REACH tap skipped%s: %s"
              % ((" for " + why) if why else "", RUN_STATE.get("out_of_reach", "outside the visible area")))
        note_tap(-1, -1, "OUT-OF-REACH " + (why or ""))
        return
    note_tap(x, y, why)
    out = sh("input", "tap", str(x), str(y)) or ""
    if "Error" in out or "Exception" in out:
        time.sleep(0.6)
        out2 = sh("input", "tap", str(x), str(y)) or ""
        TAP_ERRORS.append({"x": x, "y": y, "first": out.strip()[:140],
                           "second": out2.strip()[:140]})
        return not ("Error" in out2 or "Exception" in out2)
    return True


def shot(path):
    """Capture a screenshot. A capture that returns nothing is not a screenshot: retry it,
    and leave no empty file behind for a later check to count as evidence."""
    data = b""
    for _ in range(3):
        try:
            data = adb_bytes("exec-out", "screencap", "-p") or b""
        except Exception:
            data = b""
        if len(data) > 1024:
            break
        time.sleep(0.6)
    if len(data) <= 1024:
        try:
            os.remove(path)
        except OSError:
            pass
        with open(path + ".failed", "w", encoding="utf-8") as f:
            f.write("screencap returned %d bytes after 3 attempts\n" % len(data))
        return False
    with open(path, "wb") as f:
        f.write(data)
    return True


def top_activity():
    d = sh("dumpsys", "activity", "activities")
    for line in d.splitlines():
        if "topResumedActivity" in line or "mResumedActivity" in line:
            return line.strip()
    return ""


def front_package():
    """اللي قدام الشاشة فعلًا: dumpsys + الشجرة. الشجرة هي اللي بتستقبل الدوسة."""
    act = top_activity()
    m = re.search(r"([A-Za-z][A-Za-z0-9_]*(?:\.[A-Za-z0-9_]+)+)/[A-Za-z0-9_.$]+", act or "")
    resumed = m.group(1) if m else ""
    nodes, _ = parse(ui())
    tree = (nodes[0].get("package") or "") if nodes else ""
    return resumed, tree


def launcher_component():
    out = sh("cmd", "package", "resolve-activity", "--brief", "-a",
             "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", PKG)
    comp = [l.strip() for l in out.splitlines() if "/" in l]
    return comp[-1] if comp else (PKG + "/com.drbadr.myclinic.MainActivity")


def ensure_app_foreground(why=""):
    """التطبيق لازم يكون قدام قبل أي دوسة — ونتأكد، مش نفترض.

    اللي حصل فعلًا على api29/api30 (تقرير 2d85a0d، أرتيفاكت api29-paths): الشجرة اللي
    الفحص بيدوس عليها كانت `com.google.android.googlequicksearchbox` — تطبيق جوجل، مش
    تطبيقنا — والصور بتورّي شاشة بحث جوجل والكيبورد مفتوح. السواق كمّل يدوس ويقول
    «العنصر مش على الشاشة اللي وصلناها»، والفحص كان بيحسبها عيب في التطبيق. قبل كل
    فحص وقبل كل تاب: نتأكد مين قدام، ونرجّع التطبيق بـ`am start`، ونتأكد تاني.
    """
    resumed, tree = front_package()
    if resumed == PKG and (not tree or tree == PKG):
        return True, "in front"
    first = resumed or tree or "unknown"
    note("the app is not in front (%s) %s — bringing it back" % (first, why))
    for attempt in range(3):
        sh("am", "start", "-n", launcher_component())
        time.sleep(2.5)
        resumed, tree = front_package()
        if resumed == PKG and (not tree or tree == PKG):
            print("FRONT restored=%s try=%d was=%s" % (PKG, attempt + 1, first), flush=True)
            return True, "brought back to the front (was %s)" % first
    return False, ("the app is not in the foreground and did not come back: dumpsys says %s, "
                   "the tree says %s — %s" % (resumed or "?", tree or "?", why))


PID_RE = re.compile(r"^\d\d-\d\d\s+\d\d:\d\d:\d\d\.\d+\s+(\d+)\s+\d+")


def app_lines(text, pid):
    if not pid:
        return []
    return [l for l in text.splitlines()
            if (lambda m: m and m.group(1) == pid)(PID_RE.match(l))]


def wait_text(needles, timeout=20.0):
    """Poll the tree until every needle is present. Returns (ok, ms, last_xml)."""
    t0 = time.time()
    xml = ui()
    while time.time() - t0 < timeout:
        t = texts(xml)
        if all(any(nd in x for x in t) for nd in needles):
            return True, int((time.time() - t0) * 1000), xml
        time.sleep(0.5)
        xml = ui()
    return False, int((time.time() - t0) * 1000), xml


def poll_until(read, needles, timeout=6.0, gap=0.5):
    """Poll a reader until every needle is in the texts it returns.

    read() -> list[str]. Returns (ok, ms, texts). This exists because a single read is a
    real bug: an ack row is written asynchronously and a snackbar is transient, so one
    frame either catches the word or reports a working app as broken. The ms is reported
    with the verdict so a PASS that needed 3 s and one that landed on the first frame are
    told apart.
    """
    t0 = time.time()
    t = read()
    while True:
        if all(any(nd in x for x in t) for nd in needles):
            return True, int((time.time() - t0) * 1000), t
        if (time.time() - t0) >= timeout:
            return False, int((time.time() - t0) * 1000), t
        time.sleep(gap)
        t = read()


def wait_text_any(needles, timeout=8.0):
    t0 = time.time()
    xml = ui()
    while time.time() - t0 < timeout:
        t = texts(xml)
        if any(any(nd in x for x in t) for nd in needles):
            return True, int((time.time() - t0) * 1000), xml
        time.sleep(0.5)
        xml = ui()
    return False, int((time.time() - t0) * 1000), xml


# ---------------------------------------------------------------- expectations

def _norm_ws(x):
    """Collapse runs of whitespace so a label that wrapped still matches.

    A tab or a card title that wraps onto two lines comes back from the tree as two lines:
    «طابور النهاردة» was read as «طابور\nالنهاردة» on the font-1.3 lane and C08 called it
    missing while it was on the screen (52986411040). The check asks whether the label is
    there, not how the line broke.
    """
    return re.sub(r"\s+", " ", x or "").strip()


def evaluate(xml, expect):
    t = texts(xml)
    missing, alias = [], {}
    for want in expect.get("all", []):
        if any(_norm_ws(want) in _norm_ws(x) for x in t):
            continue
        alts = expect.get("aliases", {}).get(want, [])
        got = [a for a in alts if any(a in x for x in t)]
        if got:
            alias[want] = got[0]
        else:
            missing.append(want)
    forb = [f for f in expect.get("forbid", []) if any(f in x for x in t)]
    edits = edit_count(xml)
    ok = (not missing) and (not forb) and edits >= expect.get("minEditText", 0)
    return ok, missing, alias, forb, edits


def evaluate_seen(seen, expect):
    """Judge an expectation against every text seen along a walk, not one viewport.

    `seen` is the set of texts collected while the page was walked. The question a check asks
    is whether the label is on the page, and the page is the whole walk: a card the walk
    scrolled past is still on it.
    """
    missing, alias = [], {}
    for want in expect.get("all", []):
        if any(_norm_ws(want) in _norm_ws(x) for x in seen):
            continue
        alts = expect.get("aliases", {}).get(want, [])
        got = [a for a in alts if any(a in x for x in seen)]
        if got:
            alias[want] = got[0]
        else:
            missing.append(want)
    forb = [f for f in expect.get("forbid", []) if any(f in x for x in seen)]
    return (not missing) and (not forb), missing, alias, forb


LAST_EXPECT = {"swipes": 0, "missing_before_walk": [], "missing_after_walk": []}


def wait_expect(expect, timeout=20.0, max_swipes=0):
    """Poll until the expected labels are on screen, accepting a documented alias so a
    wording difference costs one poll instead of the whole timeout.

    With max_swipes the poll also walks the page once the timeout is spent on a miss: a long
    settings page has its third card below the fold and the dump stops at the viewport, so a
    label that is on the page read as missing. The walk is read_below_fold - the same walker
    C20c and C21e use - and the screen is left where the labels were found, so the shot and
    the texts describe the same screen. LAST_EXPECT keeps what the walk found: a label missing
    before the walk and one missing after it are different answers about the app.
    """
    t0 = time.time()
    xml = ui()
    while True:
        ok, missing, alias, forb, edits = evaluate(xml, expect)
        if not missing or (time.time() - t0) * 1000 > timeout:
            break
        time.sleep(0.5)
        xml = ui()
    LAST_EXPECT.update({"swipes": 0, "missing_before_walk": list(missing),
                        "missing_after_walk": []})
    if missing and max_swipes:
        seen = set()

        def _complete():
            x = ui()
            seen.update(texts(x))
            return (not evaluate_seen(seen, expect)[1]), x

        _, swipes, xml = read_below_fold(_complete, max_swipes=max_swipes, restore=False)
        ok, missing, alias, forb = evaluate_seen(seen, expect)
        edits = evaluate(xml, expect)[4]
        LAST_EXPECT["swipes"] = swipes
        LAST_EXPECT["missing_after_walk"] = list(missing)
    return ok, int((time.time() - t0) * 1000), xml, missing, alias, forb, edits


def classify(rec, sl, ok, missing, alias, forb, xml_before, xml_450, xml_after):
    starts = [l for l in sl["main"].splitlines()
              if "ActivityTaskManager" in l and "START u" in l]
    # A crash is a crash record, a fatal exception, or the process dying. Nothing else.
    # This app is one activity, so there is exactly one START per launch and never one per
    # screen: a missing START line is an in-process route, never a crash. Matching the bare
    # word "AndroidRuntime" matched the uiautomator process itself and called a rendered
    # home screen a crash.
    # Only our own process, and only when the screen did not arrive. Both halves were missing:
    # an unfiltered FATAL EXCEPTION from the print spooler or uiautomator counted as this path's
    # crash, and a crash record was enough to return CRASH even when the expected screen was on
    # screen — C08 said CRASH on api29 while its own screenshot showed the home screen, and C18
    # caught it. C14 still owns "did anything of ours crash in this run" across the whole walk.
    crashes = [l for l in sl["main"].splitlines() if "FATAL EXCEPTION" in l and PKG in l]
    crashes += [l for l in sl["events"].splitlines() if "am_crash" in l and PKG in l]
    died = [l for l in sl["events"].splitlines() if "am_proc_died" in l and PKG in l]
    anrs = [l for l in sl["events"].splitlines() if "am_anr" in l]
    rec["start_lines"] = [l.strip()[:190] for l in starts[:6]]
    rec["crash_lines"] = [l.strip()[:190] for l in (crashes + died)[:6]]
    rec["anr_lines"] = [l.strip()[:190] for l in anrs[:4]]
    rec["app_log"] = app_lines(sl["main"], rec.get("pid", ""))[:40]

    # A process that died is only this path's crash when the path did not land: on API 29 the
    # driver's own force-stop from an earlier step sits in the window, and C08 was called a CRASH
    # while its own screenshot showed the home screen. C14 still owns "did anything crash in this
    # run" across the whole walk, so nothing is lost by letting a landed screen win here.
    if (crashes or died) and not ok:
        return "CRASH"
    if anrs:
        return "ANR"
    if forb:
        return "REFUSAL_TEXT"
    if ok and not alias:
        if starts:
            return "OPENED"
        return "IN_PROCESS_ROUTE"
    if ok and alias:
        return "LABEL_MISMATCH"
    # the expected text is missing
    ok450, _, _, _, _ = evaluate(xml_450, rec["_expect"])
    if ok450 and rec["_expect"].get("all"):
        # the screen was there at +450 ms and gone by settle: it opened and closed itself
        return "SELF_CLOSING"
    if starts:
        pkg_hit = any(PKG in l for l in starts)
        if not pkg_hit:
            return "WRONG_TARGET"
        return "REFUSED_ACTIVITY"
    if texts(xml_before) == texts(xml_after):
        return "SILENT_CLICK"
    return "WRONG_SCREEN"


CONTRADICTIONS = []
_LAST_MARK = None  # wall clock of the previous GATE line, for the TIME trace


def contradiction(cid, verdict, xml_after, missing, alias, forb):
    """A verdict and its own evidence must agree. When the tree shows the screen the check
    expected and the verdict still says the tap failed, the verdict is the broken thing, and
    the run has to say so instead of publishing a confident wrong answer."""
    if verdict not in ("CRASH", "ANR", "REFUSAL_TEXT", "SILENT_CLICK", "WRONG_SCREEN",
                       "REFUSED_ACTIVITY", "SELF_CLOSING"):
        return None
    if missing:
        return None
    if forb:
        return None
    t = texts(xml_after)
    CONTRADICTIONS.append("%s: verdict %s, but the expected screen is on screen (%s)"
                          % (cid, verdict, " | ".join(t[:5])))
    return CONTRADICTIONS[-1]


# **فحوصات اتقاعدت** — بتقيس حالة مش موجودة، فبتتسجّل هنا بدل ما تطلع «سقطت» أو «عدّت».
# الشريط اللي كان تحت شاشة القفل اتشال بأمر الدكتور (٢٦/١٢)، وصف «اقفل الآن» خرج من
# شاشة «المزيد» (٣١/١٢ ٣:٣٥)، فالقفل بقى في الدرج وفي الإعدادات ← الأمان.
RETIRED = {
    "C12b": "biometric_prompt — بيفترض تاب تحت شاشة القفل، والشريط اتشال بقرار الدكتور ٢٦/١٢",
    "C12e": "lock_button_tap_unlocks_at_font_13 — بيدوّر على «اقفل الآن» على الشاشة نفسها، "
            "والقفل بقى في الدرج/الإعدادات (٣١/١٢ ٣:٣٥)",
}


def check(cid, name, status, detail, evdir, synthetic=False, env=False):
    """Record one verdict. Also print how long the work since the previous verdict took,
    so a slow walk names the step that ate the minutes instead of being guessed at.

    env=True means the instrument could not raise the condition at all (the emulator has no
    fingerprint that can enrol). It stays NOT-TESTED and it is named in the summary, but it does
    not redden the run — see the tally in main()."""
    global _LAST_MARK
    if cid in RETIRED:
        print("RETIRED %s %s — %s" % (cid, name, RETIRED[cid]), flush=True)
        return
    now = time.monotonic()
    secs = 0.0 if _LAST_MARK is None else now - _LAST_MARK
    _LAST_MARK = now
    RESULTS.append({"id": cid, "name": name, "status": status,
                    "detail": detail, "evidence": evdir, "synthetic": synthetic,
                    "env": bool(env), "secs": round(secs, 1)})
    # Evidence convention, closed in one place. Every new check broke C15 on every lane because
    # it wrote verdicts but not the three canonical shots — that is the fourth time. A verdict
    # that is not NOT-TESTED now leaves what C15 reads, whether or not its author remembered.
    if evdir and os.path.isdir(evdir):
        try:
            with open(os.path.join(evdir, "tap_trace.json"), "w", encoding="utf-8") as f:
                json.dump({"run_state": RUN_STATE, "taps": TAP_TRACE[-40:]}, f,
                          ensure_ascii=False, indent=1)
        except Exception:
            pass
    if evdir and status in ("PASS", "FAIL") and os.path.isdir(evdir):
        try:
            vj = os.path.join(evdir, "verdict.json")
            if not os.path.exists(vj):
                with open(vj, "w", encoding="utf-8") as f:
                    json.dump({"check": cid, "name": name, "verdict": status, "detail": detail},
                              f, ensure_ascii=False, indent=1)
            for n in ("shot_before.png", "shot_450ms.png", "shot_after.png"):
                path = os.path.join(evdir, n)
                if not os.path.exists(path) or os.path.getsize(path) < 1024:
                    shot(path)
        except Exception as e:
            print("EVIDENCE could not be completed for %s: %s" % (cid, e), flush=True)
    # فحص بيقول إنه بيصور لحظة الحكم ومافيش صورة: مفيش حكم. FAIL من غير صورة بيوصف الأداة،
    # والرسالة كانت بتتقرا كأنها عن الشاشة.
    if evdir and status in ("PASS", "FAIL") and os.path.isdir(evdir):
        frames = []
        for f in os.listdir(evdir):
            if f.endswith(".png"):
                try:
                    # **أي صورة = صورة.** شاشة القفل سودا، والـPNG بتاعتها بتتضغط لحد
                    # ٧٠٠ بايت، فالشرط القديم (١٠٢٤ بايت) كان بيقول «مافيش صورة» ويحوّل
                    # حكم C29 الصحيح إلى NOT-TESTED. الحجم بيتكتب في الرد عشان صورة
                    # صغيرة جدًا تبان إنها صغيرة، مش تتحسب كأنها صورة كاملة.
                    size_b = os.path.getsize(os.path.join(evdir, f))
                    if size_b > 0:
                        frames.append((f, size_b))
                except OSError:
                    pass
        if frames:
            tiny = [f for f, sz in frames if sz < 1024]
            if tiny:
                print("FRAME-TINY %s %s — %s" % (cid, name, ", ".join(
                    "%s=%dB" % (f, sz) for f, sz in frames if sz < 1024)[:200]), flush=True)
        refused = [f for f in os.listdir(evdir) if f.endswith(".png.failed")] if os.path.isdir(evdir) else []
        if not frames and refused:
            # **شاشة القفل بترفض التصوير**: نافذة آمنة، فـ`screencap` بيرجع فاضي والملف
            # بيتكتب `.png.failed`. ده مش «الفحص ماصوّرش» — ده النظام رفض. الحكم بيفضل
            # زي ما هو، والسبب بيتكتب في التفصيل، ومفيش صورة بتدّعي إنها موجودة.
            why = ""
            try:
                with open(os.path.join(evdir, refused[0]), encoding="utf-8") as f:
                    why = f.read().strip()[:120]
            except Exception:
                pass
            detail = ("%s (no frame: the window refused screencap — %s; %d refused capture(s))"
                      % (detail, why or "secure window", len(refused)))
            RESULTS[-1]["detail"] = detail
        elif not frames:
            detail = ("NO-FRAME-AT-VERDICT: the check reached %s but not one frame was "
                      "captured, so there is no picture of the verdict (%s)" % (status, detail))
            status = "NOT-TESTED"
            RESULTS[-1]["status"] = status
            RESULTS[-1]["detail"] = detail
            RESULTS[-1]["no_frame"] = True
            try:
                with open(os.path.join(evdir, "verdict.json"), "w", encoding="utf-8") as f:
                    json.dump({"check": cid, "name": name, "verdict": status, "detail": detail},
                              f, ensure_ascii=False, indent=1)
            except Exception:
                pass
    print("GATE %s %s %s  %s  evidence %s" % (cid, name, status, detail, evdir), flush=True)
    print("TIME %s %.1fs" % (cid, secs), flush=True)


# ---------------------------------------------------------------- pre steps

ANR_WORDS = ("isn't responding", "is not responding", "Not responding", "لا يستجيب", "لا تستجيب")
ANR_BUTTONS = ("Wait", "Close app", "انتظار", "إغلاق التطبيق")


def screen_key():
    """What is on the screen, as one comparable value. Two identical keys mean the tap did
    nothing — the only way to tell a silent click from a screen change without a spec anchor."""
    import hashlib
    return hashlib.md5("\n".join(texts(ui())).encode("utf-8")).hexdigest()


def dismiss_system_dialogs():
    """A system ANR dialog belongs to the device, not to the app.

    Six cold emulators boot with the launcher still warming up, and «Pixel Launcher isn't
    responding» sits over the app: every tap then lands on the dialog and the driver reads an
    empty screen as a missing nav bar. That is an instrument lying about the app, so the dialog
    is pressed away, the log says it happened, and the walk carries on.
    """
    for _ in range(3):
        t = texts(ui())
        if not any(any(w in x for w in ANR_WORDS) for x in t):
            return False
        note("a system dialog was covering the screen: %s" % " | ".join(t[:3]))
        pressed = False
        for lab in ANR_BUTTONS:
            got, _ = press([lab])
            if got:
                pressed = True
                break
        if not pressed:
            sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(2.5)
    return True


TAB_INSET_FRAC = 0.0729   # الشريط القديم الممتد: 56px من 768 = 28dp
# ---- هندسة الحباية الحقيقية (Shell.kt:869-905) --------------------------------
# الشريط عندنا مش ممتد على الشاشة: **حباية عايمة** عرضها `min(عرض الشاشة − ٢٨dp, ٣٤٠dp)`
# ومتمركزة، ارتفاعها ٦٠dp، جوه صندوق ١٠٤dp في آخر النافذة، وتحتها ٨dp هامش. الحساب
# القديم كان بيفترض شريط بعرض الشاشة كله، فمراكز التابات بتطلع بره الحباية على أي
# شاشة أوسع من ~٣٩٠dp — والدوسة بتقع في المحتوى.
PILL_SIDE_DP = 14.0
PILL_MAX_DP = 340.0
PILL_HEIGHT_DP = 60.0
PILL_BOTTOM_DP = 8.0


def _tab_cells(label):
    """(مراكز التابات بالبكسل من اليمين لليسار، ومركز الحباية رأسياً) — أو None لو مش تاب."""
    spec = CFG.get("bottomNavSpec") or []
    if label not in spec:
        return None
    w = screen_width()
    d = _density_dpi() / 160.0
    pill = min(w - 2 * PILL_SIDE_DP * d, PILL_MAX_DP * d)
    left = (w - pill) / 2.0
    cell = pill / float(len(spec))
    xs = [int(round(w - left - cell * (i + 0.5))) for i in range(len(spec))]
    app_bottom = _LAST_ROOT.get("bottom") or visible_rect()[3]
    cy = int(round(app_bottom - PILL_BOTTOM_DP * d - (PILL_HEIGHT_DP * d) / 2.0))
    return xs, cy


def tab_geometry(label):
    """Where a bottom-nav tab sits, from the pill's own layout.

    الشجرة مش دايمًا بتعرض الشريط (أربع dumps ورا بعض رجعوا من غير التسميات، والـdump
    اللي اتكتب بعدهم بثانية كان فيه الخمسة) — فالمكان بيتحسب من هندسة الحباية، **مش من
    عرض الشاشة**. الرقم القديم (`TAB_INSET_FRAC` من 768px) كان صح على شريط ممتد، وده مش
    اللي التطبيق بيرسمه.
    """
    cells = _tab_cells(label)
    if not cells:
        return None
    xs, cy = cells
    spec = CFG.get("bottomNavSpec")
    return (xs[spec.index(label)], cy)


def tab_geometry_old(label):
    """الحساب القديم (شريط بعرض الشاشة) — بيفضل كاحتمال أخير، مش كأساس."""
    spec = CFG.get("bottomNavSpec") or []
    if label not in spec:
        return None
    i, n = spec.index(label), len(spec)
    w, hh = screen_width(), screen_height()
    inset = int(w * TAB_INSET_FRAC)
    cell = (w - 2 * inset) / float(n)
    cx = int(w - inset - cell * (i + 0.5))
    band = CFG.get("navBand") or [0.88, 0.97]
    cy = int(hh * (band[0] + band[1]) / 2.0)
    return (cx, cy)


def tab_landed(label, want=None, xml=None):
    """هل الضغطة فتحت التاب المطلوب فعلًا؟

    ده قلب الإصلاح: `go_tab` القديمة كانت بتقول «التاب اتفتح» بمجرد إن الشاشة اتغيّرت
    (`screen_key() != before`). دوسة وقعت على تاب تاني — أو على المحتوى — بتغيّر الشاشة
    برضه، فالخطوة «بتنجح»، والفحص اللي بعدها بيدوّر على عنصره في شاشة غلط ويقول «مش
    موجودة». على api34 الشريط ظاهر في الشجرة فالدوسة بتقع صح، وعلى api29/api30 لأ — وده
    اللي خلّى **كل فحص بيبدأ بـ`pre: tab:`** أحمر هناك وكل اللي من غيرها أخضر.

    الإثبات من الشاشة نفسها، مش من إن «حاجة اتغيّرت»:
      ١. `selected="true"` على عقدة التاب — التطبيق نفسه بيقول أي تاب مفعّل (parse
         بيقراها من الشجرة).
      ٢. علامة الصفحة (`tabMarkers` في paths.json) — نص موجود في الصفحة دي بس.
      ٣. العنصر اللي الفحص نفسه جاي يدوس عليه (`want`).
    """
    xml = xml if xml is not None else ui()
    nodes, _ = parse(xml)
    for n in nodes:
        if n.get("selected") == "true" and label in ((n.get("text") or "") + " " + (n.get("content-desc") or "")):
            return True, "التطبيق معلّم على «%s» selected=true" % label
    t = texts(xml)

    def has(s):
        return any(s in x for x in t)

    for mk in ((CFG.get("tabMarkers") or {}).get(label) or []):
        if has(mk):
            return True, "علامة الصفحة «%s» موجودة" % mk
    spec = CFG.get("bottomNavSpec") or []
    if want and want not in spec and has(want):
        return True, "«%s» اللي الفحص جاي يدوس عليه موجود" % want
    return False, " | ".join(t[:12])[:240]


def landed_tab(xml=None):
    """أي تاب إحنا واقفين عليه فعلًا؟ من علامة الصفحة اللي على الشاشة."""
    xml = xml if xml is not None else ui()
    t = texts(xml)
    for lab in (CFG.get("bottomNavSpec") or []):
        for mk in ((CFG.get("tabMarkers") or {}).get(lab) or []):
            if any(mk in x for x in t):
                return lab
    return None


def go_tab(label, timeout=12.0, want=None):
    """Tap a bottom-nav tab, and prove the tap opened **that** tab.

    القديمة كانت بتوقف عند أول دوسة بتغيّر الشاشة وخلاص. على api29/api30 الشريط مش
    ظاهر في الشجرة، فالدوسة بتتحسب بالحساب — ولما تقع على تاب تاني (أو على المحتوى)
    الشاشة بتتغيّر و«التاب اتفتح» بتطلع كذبة، وكل فحص بيبدأ بـ`pre: tab:` بيفشل على
    شاشة هو مش قاصدها. هنا كل نقطة بتتجرّب لازم تثبت نفسها (`tab_landed`)، ولو ما
    أثبتتش بنكمّل على النقطة اللي بعدها، والرسالة الأخيرة بتقول كل نقطة اتضربت
    والشاشة اللي كنا واقفين عليها.

    `want` = العنصر اللي الفحص جاي يدوس عليه؛ وجوده على الشاشة دليل إن التاب صح.
    """
    spec = CFG.get("bottomNavSpec") or []
    if label not in spec:
        return False, "«%s» مش من تابات المواصفة (%s)" % (label, " · ".join(spec))

    front, why_front = ensure_app_foreground("before tab «%s»" % label)
    if not front:
        return False, why_front

    hits = []
    for attempt in range(5):
        hits = tappable(find(ui(), label))
        if hits:
            break
        if attempt == 0:
            dismiss_system_dialogs()
        print("TAB-RETRY label=%s try=%d hits=%d" % (label, attempt + 1, len(hits)), flush=True)
        time.sleep(0.8)

    ime_before = ime_shown()
    if ime_before:
        close_ime()
        time.sleep(0.6)
    before = screen_key()
    d = _density_dpi() / 160.0
    step = int(round(12 * d))

    candidates = []
    if hits:
        h = max(hits, key=lambda x: x["tap"][1])
        candidates.append((h["tap"][0], h["tap"][1], "label-node"))
    cells = _tab_cells(label)
    if cells:
        xs, cy = cells
        i = spec.index(label)
        for dy in (0, -step, step, -2 * step, 2 * step):
            candidates.append((xs[i], cy + dy, "pill"))
        cell = int(round((xs[1] - xs[0]) if len(xs) > 1 else 0))
        # الوضع المصغّر بيوسّع عمود التاب النشط، فمركز الخانة بيتزح — الجيران بيتجرّبوا
        for dx in (-cell, cell, -cell // 2, cell // 2):
            candidates.append((xs[i] + dx, cy, "pill-neighbour"))
    old = tab_geometry_old(label)
    if old:
        for dy in (0, -step, step):
            candidates.append((old[0], old[1] + dy, "old-geometry"))

    tried, seen = [], set()
    # `while` مش `for`: الدوسة الغلط بتضيف نقطة مصحَّحة على الطاير (learned-shift)،
    # و`for` على نسخة مقطوعة كان بيقفل الباب على أي تصحيح بعد أول لفة.
    qi = 0
    while qi < len(candidates) and len(tried) < 14:
        x, y, why = candidates[qi]
        qi += 1
        if (x, y) in seen:
            continue
        seen.add((x, y))
        tried.append((x, y, why))
        tap(x, y)
        _ok, ms, _xml = wait_text([label], min(timeout, 6.0))
        time.sleep(0.7)
        landed, evidence = tab_landed(label, want)
        print("TAB-AT label=%s at=(%d,%d) by=%s landed=%s evidence=%s"
              % (label, x, y, why, landed, evidence), flush=True)
        if landed:
            return True, ("tab %s opened at (%d,%d) by %s in %d ms — %s"
                          % (label, x, y, why, ms, evidence))
        # وقعنا على تاب تاني؟ الشاشة بتقول أي تاب، فنعرف اتجاه الغلط ونصحّحه بنقلة واحدة
        # بدل ما نجرّب نقاط على العميان (الشريط في الوضع المصغّر بيوسّع العمود النشط).
        got = landed_tab()
        if got and got in spec and cells:
            want_i, got_i = spec.index(label), spec.index(got)
            cell_px = int(round((xs[1] - xs[0]) if len(xs) > 1 else 0))
            dx = (got_i - want_i) * cell_px
            if dx:
                candidates.append((x + dx, y, "learned-shift from %s" % got))
        # دوسة في المحتوى ممكن تفتح شاشة تانية (ملف مريض، حجز) والشريط يختفي:
        # رجوع واحد زي الإصبع، وبعدها نكمّل من نقطة تانية.
        if not find(ui(), label):
            sh("input", "keyevent", "KEYCODE_BACK")
            time.sleep(0.8)
    return False, ("tapping «%s» never opened it: %d point(s) tried (%s); the screen after the "
                   "last one had: %s (keyboard up before the tap: %s, bar labels in the tree: %s)"
                   % (label, len(tried),
                      ", ".join("(%d,%d)/%s" % t for t in tried[:6]),
                      " | ".join(texts(ui())[:10])[:240],
                      "yes" if ime_before else "no",
                      "yes" if hits else "no"))

def open_app_from_launcher(label, tries=3):
    """Real tap on the app icon: home, then the app drawer, then the icon.

    Right after a fresh install the launcher has not always picked the new package up yet, and
    a drawer that has not been redrawn does not list it. Looking once, in two places, and then
    calling the icon missing is a claim the driver has not earned, so it asks three times and
    says how many tries it took.
    """
    xml = ""
    for t in range(tries):
        sh("input", "keyevent", "KEYCODE_HOME")
        time.sleep(2)
        for attempt, opener in enumerate(("drawer", "workspace", "drawer_scrolled", "all_apps")):
            if opener == "all_apps":
                # على api29 (pixel_2) السحبة من تحت مابتفتحش الدرج دايمًا، والمفتاح بيرجّعه
                # على طول. نفس الشيء اللي بيعمله الإصبع، بمفتاح النظام بدل السحبة.
                sh("input", "keyevent", "KEYCODE_ALL_APPS")
                time.sleep(2)
            elif opener == "drawer":
                sh("input", "swipe", str(screen_width() // 2), str(int(screen_height() * 0.81)), str(screen_width() // 2), str(int(screen_height() * 0.21)), "250")
                time.sleep(2)
            elif opener == "drawer_scrolled":
                sh("input", "swipe", str(screen_width() // 2), str(int(screen_height() * 0.68)), str(screen_width() // 2), str(int(screen_height() * 0.30)), "250")
                time.sleep(1.5)
            xml = ui()
            hits = find(xml, label)
            if hits:
                tap(*hits[0]["tap"])
                return (True, "icon tapped (%s, try %d attempt %d)" % (opener, t + 1, attempt + 1),
                        xml)
        time.sleep(3)
    return (False, "the icon labelled %s was not on the home screen or in the drawer after %d tries"
            % (label, tries), xml)


# ---------------------------------------------------------------- one path

SIGNIN_MARKERS = ("كلمة السر", "البريد الإلكتروني", "استرجاع كلمة السر", "اعمل حساب",
                  "تسجيل الدخول", "Sign in")
DEMO_PASSWORD = "test1234"


def sign_in_if_needed():
    """The demo build can open on its password screen; the driver assumed it opened on the queue.

    On 76923c6f sixteen checks went red with `pre-step failed: label المرضى not on screen` while
    the app sat on sign-in: no crash, no exception, just a tool that never got past the door.
    The password is the demo one from app/build.gradle.kts (DEMO_PASSWORD), documented in
    docs/ACCEPTANCE.md; the demo flavour carries no cloud keys, so it cannot reach the real
    project.
    """
    t = texts(ui())
    if not any(any(m in x for m in SIGNIN_MARKERS) for x in t):
        return False
    if not any("دخول" in x for x in t):
        return False
    note("SIGN-IN screen: %s" % " | ".join(t[:5]))
    nodes, _ = parse(ui())
    edits = [n for n in nodes if "EditText" in n["class"]]
    if not edits:
        note("SIGN-IN: the screen asks for a password but has no field to type in")
        return False
    # الباسورد هو الخانة التانية لو فيه اتنين (بريد + كلمة سر)؛ لو واحدة، هي هي.
    field = edits[-1]
    c = center(field["bounds"])
    if not c or c[0] is None:
        note("SIGN-IN: the password field has no point to tap (%s)" % (field["bounds"],))
        return False
    tap(*c)
    time.sleep(0.8)
    sh("input", "text", DEMO_PASSWORD)
    time.sleep(0.6)
    sh("input", "keyevent", "KEYCODE_ENTER")
    time.sleep(1.2)
    hits, _ = find_scroll("دخول", max_swipes=1)
    hits = tappable(hits)
    if hits:
        tap(*hits[0]["tap"])
        time.sleep(2.0)
    anchor = CFG.get("homeAnchor") or CFG["paths"][0]["expect"]["all"][0]
    ok, _, _ = wait_text([anchor], 15.0)
    note("SIGN-IN %s" % ("reached «%s»" % anchor if ok else "still not on «%s»" % anchor))
    return ok


NOTIF_PERMISSION = "android.permission.POST_NOTIFICATIONS"


def grant_runtime_permissions():
    """Grant the notification permission after install, before the first screen.

    #198 opened the app in 2.8 s (`OPEN waited=2824ms firstScreen=home`) and the very next
    check read `pre-step failed: label المرضى not on screen`: the system dialog «Allow My clinic
    to send you notifications?» was on top. Tapping through a system dialog is a race — the
    label search can land on the dialog's title instead of its button — so the permission is
    granted here instead, where there is nothing to race.
    """
    sdk = 0
    try:
        raw = sh("getprop", "ro.build.version.sdk")
        digits = "".join(c for c in str(raw) if c.isdigit())
        sdk = int(digits) if digits else 0
    except Exception:
        sdk = 0
    # لينة الكارت: الإذن بيتساب مرفوض بالقصد، عشان كارت «فعّل الإشعارات» يبقى واقف على
    # الشاشة والرن يوضّح إن التنقّل عدّى بعد ما اتشال. من غير السطر ده مفيش لينة بتقيس الكارت،
    # و«الإصلاح شغّال» بتبقى كلمة من غير قياس.
    if str(os.environ.get("LANE_NOTIF", "")).strip().lower() == "card":
        print("PERM not granted on purpose: LANE_NOTIF=card keeps the notifications card up "
              "for the dismissal check", flush=True)
        return False
    if sdk and sdk < 33:
        print("PERM not requested: sdk=%d has no %s" % (sdk, NOTIF_PERMISSION), flush=True)
        return False
    try:
        out = str(sh("pm", "grant", PKG, NOTIF_PERMISSION)).strip()
    except Exception as e:
        print("PERM-GRANT-FAILED %s: %s" % (NOTIF_PERMISSION, e), flush=True)
        return False
    bad = ("exception" in out.lower() or "error" in out.lower() or "unknown" in out.lower())
    print("PERM pm grant %s sdk=%s ok=%s result=%s"
          % (NOTIF_PERMISSION, sdk, not bad, (out[:120] or "no output")), flush=True)
    return not bad


def tappable(hits):
    """Every hit that has a real point to tap.

    `center()` returns None when a node has no visible part, and `(None, None)` is truthy in
    Python — so `if not c` never caught it and `max(hits, key=lambda h: h["tap"][1])` compared
    None with None. One node with no visible area turned all 18 navigation checks on all 8 lanes
    into "driver exception" (#182). A hit without a point is not a tap, so it is dropped here.
    """
    out = []
    for h in hits or []:
        t = h.get("tap")
        if isinstance(t, (list, tuple)) and len(t) == 2 and t[0] is not None and t[1] is not None:
            out.append(h)
    return out


def no_tappable(label, hits):
    """A named failure instead of a TypeError: which label, how many hits, and where they are."""
    return RuntimeError(
        "NO-TAPPABLE-HIT «%s»: %d hit(s) on screen, none has a point to tap (%s)"
        % (label, len(hits or []),
           ", ".join("%s@%s" % (h.get("label"), h.get("bounds")) for h in (hits or [])[:4])))


PERMISSION_CARD_WORDS = ("اسمح بالإشعارات", "السماح بالإشعارات", "فعّل الإشعارات",
                        "Allow notifications", "Allow")
PERMISSION_ALLOW_LABELS = ("اسمح بالإشعارات", "السماح بالإشعارات", "Allow notifications",
                           "Allow", "السماح")


def dismiss_permission_card():
    """The notifications permission card sits on the first screen of a fresh device.

    #182: C28 stopped at `no control labelled «اقفل الآن»` while the screen was
    «فعّل الإشعارات على الجهاز ده | اسمح بالإشعارات». Every path that navigates by a label on
    the content behind it reads the card instead, so the card is cleared here, once, for every
    check — not inside one check that happened to hit it.
    """
    seen = False
    for attempt in (1, 2, 3):
        t = texts(ui())
        up = any(any(w in x for w in PERMISSION_CARD_WORDS) for x in t)
        # سطر واحد بيقول الحقيقة قبل أي تنقّل: الكارت كان واقف ولا لأ، وإيه اللي على الشاشة.
        # من غيره الرن بيمر ومحدش يعرف إذا كان الإصلاح اتجرب ولا لأ.
        print("CARD-PROBE attempt=%d up=%s texts=%s"
              % (attempt, "yes" if up else "no", " | ".join(t[:4])), flush=True)
        if not up:
            break
        seen = True
        note("the notifications permission card was covering the screen: %s" % " | ".join(t[:3]))
        pressed = False
        for label in PERMISSION_ALLOW_LABELS:
            hits, _ = find_scroll(label, max_swipes=1)
            hits = tappable(hits)
            if hits:
                print("CARD-TAP attempt=%d label=%s at=%s"
                      % (attempt, label, hits[0]["tap"]), flush=True)
                tap(*hits[0]["tap"])
                pressed = True
                break
        if not pressed:
            print("CARD-TAP attempt=%d none: pressing BACK" % attempt, flush=True)
            sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.3)
    left = texts(ui())
    still = any(any(w in x for w in PERMISSION_CARD_WORDS) for x in left)
    print("CARD-CLEARED seen=%s still_up=%s texts=%s"
          % ("yes" if seen else "no", "yes" if still else "no",
             " | ".join(left[:4])), flush=True)
    if seen and still:
        note("PERMISSION-CARD-STILL-UP after 3 attempts: %s" % " | ".join(left[:4]))
    return seen


FIXTURE_DAY = {}


def device_date():
    """تاريخ الجهاز اللي الشاشة بتقراه — نفس الساعة اللي التطبيق بيقرا منها."""
    out = sh("date", "+%Y-%m-%d") or ""
    for line in out.splitlines():
        line = line.strip()
        if len(line) == 10 and line[4] == "-" and line[7] == "-":
            return line
    return ""


def restart_app():
    """اقفل التطبيق وافتحه: الفيكستشر بيتعاد بناؤه على اليوم الحالي."""
    sh("am", "force-stop", PKG)
    time.sleep(1.5)
    out = sh("cmd", "package", "resolve-activity", "--brief", "-a",
             "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", PKG)
    comp = [l.strip() for l in out.splitlines() if "/" in l]
    if comp:
        sh("am", "start", "-n", comp[-1])
        time.sleep(3)
    return bool(comp)


def ensure_fixture_day():
    """الفيكستشر بيتبني بـ`LocalDate.now()` وقت تشغيل التطبيق. رن بيلفّ نص الليل بيقارن
    شاشة اليوم الجديد بريبو فيه بيانات اليوم القديم، وكل فحص فيه «النهاردة» بيطلع أحمر على
    كود سليم. لما التاريخ يتحرك: restart، وسطر واحد صريح في اللوج."""
    d = device_date()
    if not d:
        return
    if not FIXTURE_DAY.get("date"):
        FIXTURE_DAY["date"] = d
        RUN_STATE["fixture_date"] = d
        print("TODAY %s — the fixture day this lane measures" % d, flush=True)
        return
    if d != FIXTURE_DAY["date"]:
        print("TODAY-ROLLED from=%s to=%s — restarting the app so the demo fixture rebuilds "
              "on the new day (a check that reads «today» would otherwise compare the new day "
              "against the old day's rows)" % (FIXTURE_DAY["date"], d), flush=True)
        FIXTURE_DAY["date"] = d
        RUN_STATE["fixture_date"] = d
        RUN_STATE.setdefault("today_rolls", []).append(d)
        restart_app()




def ensure_home():

    _open_t0 = time.time()
    """Come back to a known screen before the next path runs.

    A dialog left open by the previous path is not the next path's failure: without this,
    one open dialog turned C11, C17 and C12 into confident-looking failures that had nothing
    to do with the app.
    """
    # **كل فحص بيقرا الشجرة بيعدّي من هنا** (C12, C17, C19, C20, C21, C31...). الحارس
    # في نقطة واحدة أوفر من ما يتكتب في كل فحص، ويمنع إن شجرة تطبيق تاني تتقري كأنها
    # التطبيق — ده اللي عمل `nav []` في C17 و«العنصر مش على الشاشة» في ستة مسارات.
    ensure_app_foreground("before a check that reads the tree")
    dismiss_permission_card()
    sign_in_if_needed()
    ensure_fixture_day()
    anchor = CFG.get("homeAnchor") or CFG["paths"][0]["expect"]["all"][0]
    dismiss_system_dialogs()
    for _ in range(4):
        t = texts(ui())
        if any(anchor in x for x in t):
            print("OPEN waited=%dms firstScreen=home early=yes anchor=%s"
                  % (int((time.time() - _open_t0) * 1000), anchor), flush=True)
            return True
        if not any(CFG["bottomNavSpec"][0] in x for x in t):
            sh("input", "keyevent", "KEYCODE_BACK")   # a dialog is on top
            time.sleep(1.0)
            continue
        raw = find(ui(), CFG["bottomNavSpec"][0]) or []
        hits = tappable(raw)
        if hits:
            tap(*max(hits, key=lambda h: h["tap"][1])["tap"])
            time.sleep(1.2)
            continue
        if raw:
            # عُقد على الشاشة بس مفيش ولا واحدة ليها نقطة تتداس: السبب يتقال بالاسم.
            raise no_tappable(CFG["bottomNavSpec"][0], raw)
        break
    sh("am", "force-stop", PKG)
    time.sleep(1.5)
    out = sh("cmd", "package", "resolve-activity", "--brief", "-a",
             "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", PKG)
    comp = [l.strip() for l in out.splitlines() if "/" in l]
    if comp:
        sh("am", "start", "-n", comp[-1])
        time.sleep(3)
    ok, _, _ = wait_text([anchor], 45.0)
    if not ok:
        dismiss_system_dialogs()
        ok, _, _ = wait_text([anchor], 15.0)
    waited = int((time.time() - _open_t0) * 1000)
    seen = texts(ui())
    if ok:
        first = "home"
    elif any(any(m in x for m in SIGNIN_MARKERS) for x in seen) and any("دخول" in x for x in seen):
        first = "signin"
    else:
        first = "other"
    print("OPEN waited=%dms firstScreen=%s anchor=%s texts=%s"
          % (waited, first, anchor, " | ".join(seen[:12])), flush=True)
    if first == "signin":
        # الصورة قبل أي محاولة دخول: اللي بيتشاف هو اللي كان على الشاشة.
        try:
            shot(os.path.join(OUT, "open-signin.png"))
            print("OPEN-SIGNIN waited=%dms shot=%s" % (waited, os.path.join(OUT, "open-signin.png")),
                  flush=True)
        except Exception as e:
            print("OPEN-SIGNIN-SHOT-FAILED %s" % e, flush=True)
        try:
            signed = sign_in_if_needed()
            print("OPEN-SIGNIN attempt=%s" % signed, flush=True)
            ok2, _, _ = wait_text([anchor], 20.0)
            print("OPEN-SIGNIN after ok=%s waited=%dms" % (ok2, int((time.time() - _open_t0) * 1000)),
                  flush=True)
            ok = ok or ok2
        except Exception as e:
            print("OPEN-SIGNIN-FAILED %s" % e, flush=True)
    return ok


def run_path(cfg, phase, round_no):
    global STEP
    STEP += 1
    cid = cfg["id"] if round_no == 1 else cfg["id"] + "r2"
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    rec = {"id": cid, "phase": phase, "path": cfg["name"], "round": round_no,
           "expect": cfg.get("expect"), "_expect": cfg.get("expect") or {}}

    if cfg.get("kind") != "launcher_icon":
        ensure_home()

    def finish():
        """Leave the evidence C15 reads, whatever way this path ended.

        C15 reads the folder, not the verdict, so a path that stopped at its pre-step or never
        found its label was reported as an incomplete-evidence failure on top of its real one —
        a second red that says nothing about the app.
        """
        for n in ("shot_before.png", "shot_450ms.png", "shot_after.png"):
            path = os.path.join(d, n)
            if not os.path.exists(path) or os.path.getsize(path) < 1024:
                shot(path)
        try:
            with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
                json.dump(rec, f, ensure_ascii=False, indent=1)
        except Exception:
            pass

    front, why_front = ensure_app_foreground("before %s" % cid)
    if not front:
        shot(os.path.join(d, "shot_not_in_front.png"))
        finish()
        check(cid, cfg["name"], "FAIL", why_front, d)
        return

    for pre in cfg.get("pre", []):
        if pre.startswith("tab:"):
            ok, why = go_tab(pre[4:], want=cfg.get("tap"))
            if not ok:
                finish()
                check(cid, cfg["name"], "FAIL", "pre-step failed: %s" % why, d)
                return

    xml_before = ui()
    with open(os.path.join(d, "ui_before.xml"), "w", encoding="utf-8") as f:
        f.write(xml_before)
    rec["texts_before"] = texts(xml_before)[:40]
    rec["top_before"] = top_activity()
    pid = sh("pidof", PKG).strip()
    rec["pid"] = pid
    shot(os.path.join(d, "shot_before.png"))
    m = mark()

    if cfg.get("kind") == "launcher_icon":
        ok, why, _ = open_app_from_launcher(cfg.get("launcherLabel") or CFG["launcherLabel"])
        rec["tap"] = why
        if not ok:
            check(cid, cfg["name"], "FAIL", why, d)
            finish()
            return
    else:
        hits, swipes = find_scroll(cfg["tap"])
        rec["scroll_swipes"] = swipes
        if swipes:
            # the tree we tap from is the one after scrolling, not the one we arrived at
            xml_before = ui()
            rec["texts_before"] = texts(xml_before)[:40]
            with open(os.path.join(d, "ui_before.xml"), "w", encoding="utf-8") as f:
                f.write(xml_before)
            shot(os.path.join(d, "shot_before.png"))
        if not hits:
            # **التاب وقع على تاب تاني**: على api29 «الحجوزات» نزلت على «المزيد» و«المزيد»
            # على «الرئيسية»، فالفحص قال «مش على الشاشة» والتطبيق سليم (52986411040،
            # C22 وC25). هندسة الشريط المحسوبة (tab_geometry) هي اللي بتتضرب لما الشجرة
            # مبتعرضش الشريط، فبتتجرّب هنا كإصلاح مسار — التوقّع مااتغيّرش.
            retried = []
            for pre in cfg.get("pre", []):
                if not pre.startswith("tab:"):
                    continue
                tab_label = pre[4:]
                g = tab_geometry(tab_label)
                if not g:
                    continue
                tap(*g)
                time.sleep(1.2)
                retried.append({"tab": tab_label, "at": list(g)})
                hits, more = find_scroll(cfg["tap"])
                swipes += more
                if hits:
                    break
            if retried:
                rec["pre_retry"] = retried
                xml_before = ui()
                with open(os.path.join(d, "ui_before.xml"), "w", encoding="utf-8") as f:
                    f.write(xml_before)
                rec["texts_before"] = texts(xml_before)[:40]
                shot(os.path.join(d, "shot_before.png"))
        if not hits:
            shot(os.path.join(d, "shot_no_label.png"))
            check(cid, cfg["name"], "FAIL",
                  "«%s» is not on the screen we arrived at, and not after %d swipe(s) of the "
                  "container it lives in, tap not attempted" % (cfg["tap"], swipes), d)
            finish()
            return
        hits = tappable(hits)
        if not hits:
            shot(os.path.join(d, "shot_no_tappable.png"))
            check(cid, cfg["name"], "FAIL", str(no_tappable(cfg["tap"], hits)), d)
            finish()
            return
        h = hits[0]
        if cfg.get("pick") == "lowest":
            h = max(hits, key=lambda x: x["tap"][1])
        elif cfg.get("pick") == "highest":
            h = min(hits, key=lambda x: x["tap"][1])
        rec["label"] = h["label"]
        rec["tap"] = list(h["tap"])
        rec["target_bounds"] = h["bounds"]
        rec["clickable"] = h["clickable"]
        if not h["clickable"]:
            shot(os.path.join(d, "shot_no_clickable.png"))
            check(cid, cfg["name"], "FAIL",
                  "NO_CLICKABLE_ANCESTOR: «%s» at %s has no clickable ancestor" % (h["label"], h["bounds"]), d)
            finish()
            return
        tap(*h["tap"])

    time.sleep(0.45)
    xml_450 = ui()
    with open(os.path.join(d, "ui_at_450ms.xml"), "w", encoding="utf-8") as f:
        f.write(xml_450)
    shot(os.path.join(d, "shot_450ms.png"))

    # الشاشة الأولى بقت أطول من الشاشة: الطابور تحت الأرقام والاختصارات زي التطبيق القديم،
    # فمش لازم يكون في أول شاشة. الفحص بيقيس إن المحتوى موجود على الشاشة اللي بيوصلها
    # الدكتور، فبيتسحب لها. السحب بقى في read_below_fold، وعدد السحبات بيتكتب في الـverdict
    # مع الفرق بين «مش موجود قبل السحب» و«مش موجود بعده» — الاتنين مش نفس الحاجة عن التطبيق.
    # **الصفحة اللي بتفتح على إزاحة محفوظة**: ملف المريض بيرجع لل مكان اللي سابه آخر مرة
    # (ScrollMemory)، وعنوانه وزر «مسح الملف بالكامل» فوق الطية. الفحص بيقرا من غير ما
    # يرجع لفوق، فقال «ناقص: مسح الملف بالكامل» على ٩ مسارات والتطبيق سليم (52986411040).
    # الإعداد scrollToTop بيرجّع الصفحة لفوق قبل الحكم — التوقّع نفسه مااتغيّرش.
    tops = int(cfg.get("scrollToTop") or 0)
    if tops:
        for _ in range(tops):
            swipe_down()
        xml_top = ui()
        with open(os.path.join(d, "ui_after_top.xml"), "w", encoding="utf-8") as f:
            f.write(xml_top)
        shot(os.path.join(d, "shot_after_top.png"))
        rec["scrolled_to_top"] = tops
        rec["texts_after_top"] = texts(xml_top)[:40]

    walk = int(cfg.get("scrollToExpect", cfg.get("scrollToFind", 0)) or 0)
    ok, ms, xml_after, missing, alias, forb, edits = wait_expect(
        cfg["expect"], cfg.get("timeoutMs", 20000), max_swipes=walk)
    scrolled = LAST_EXPECT["swipes"]
    if scrolled:
        # الشجرة اللي الحكم اتبنى عليها محفوظة، مش بس آخر شاشة
        with open(os.path.join(d, "ui_before_walk.xml"), "w", encoding="utf-8") as f:
            f.write(xml_450)
    rec["expect_swipes"] = LAST_EXPECT["swipes"]
    rec["missing_before_walk"] = LAST_EXPECT["missing_before_walk"]
    rec["missing_after_walk"] = LAST_EXPECT["missing_after_walk"]
    with open(os.path.join(d, "ui_after.xml"), "w", encoding="utf-8") as f:
        f.write(xml_after)
    shot(os.path.join(d, "shot_after.png"))
    rec["ms_to_screen"] = ms
    rec["texts_450"] = texts(xml_450)[:40]
    rec["texts_after"] = texts(xml_after)[:40]
    rec["top_after"] = top_activity()

    sl = since(m)
    with open(os.path.join(d, "logcat_window.txt"), "w", encoding="utf-8") as f:
        f.write(sl["main"])
    with open(os.path.join(d, "events_window.txt"), "w", encoding="utf-8") as f:
        f.write(sl["events"])
    with open(os.path.join(d, "dumpsys_after.txt"), "w", encoding="utf-8") as f:
        f.write(rec["top_after"])

    ok2 = ok
    rec["missing"] = missing
    rec["alias"] = alias
    rec["forbid_hit"] = forb
    rec["edit_fields"] = edits

    # الدوسة اللي مابتوصلش: هل التطبيق مابيفتحش، ولا الإيميل ضاع في أنيميشن؟
    # محاولة تانية على نفس النقطة، والفرق بين الشجرتين هو الجواب. الحكم زي ما هو.
    if not ok and rec.get("tap") and rec.get("label"):
        try:
            before_retry = texts(xml_after)
            tap(*rec["tap"])
            time.sleep(1.6)
            xml_retry = ui()
            after_retry = texts(xml_retry)
            ok_retry, missing_retry = evaluate(xml_retry, cfg["expect"])[:2]
            with open(os.path.join(d, "ui_retry.xml"), "w", encoding="utf-8") as f:
                f.write(xml_retry)
            shot(os.path.join(d, "shot_retry.png"))
            rec["retry_tap"] = list(rec["tap"])
            rec["retry_changed"] = before_retry != after_retry
            rec["retry_landed"] = bool(ok_retry)
            rec["retry_missing"] = list(missing_retry)
            rec["retry_texts"] = after_retry[:40]
        except Exception as exc:
            rec["retry_error"] = "PATH-EXCEPTION %s" % exc

    verdict = classify(rec, sl, ok2, missing, alias, forb, xml_before, xml_450, xml_after)
    rec["verdict"] = verdict
    bad = contradiction(cid, verdict, xml_after, missing, alias, forb)
    if bad:
        rec["contradiction"] = bad

    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump({k: v for k, v in rec.items() if not k.startswith("_")}, f,
                  ensure_ascii=False, indent=1)

    passed = verdict in ("OPENED", "IN_PROCESS_ROUTE")
    if verdict == "IN_PROCESS_ROUTE" and cfg.get("separateActivity"):
        passed = False
        verdict = "IN_PROCESS_ROUTE_BUT_ACTIVITY_EXPECTED"
    detail = "%s in %d ms" % (verdict, ms)
    if scrolled:
        detail += "; scrolled %d" % scrolled
    if missing:
        detail += "; missing: %s" % ", ".join(missing)
    if alias:
        detail += "; spec says %s, screen says %s" % (
            ", ".join(alias.keys()), ", ".join(alias.values()))
    if forb:
        detail += "; refusal text on screen: %s" % ", ".join(forb)
    if rec.get("start_lines"):
        detail += "; START lines: %d" % len(rec["start_lines"])
    check(cid, cfg["name"] + ("" if round_no == 1 else " (round 2)"),
          "PASS" if passed else "FAIL", detail, d)


# ---------------------------------------------------------------- nav bar vs spec

_SCREEN_CACHE = {}


def _screen_size():
    """(width, height) read once: parse() needs it on every dump and `wm size` is a shell call.

    **الـOverride قبل الـPhysical** — نفس سبب [wm_size]: الشاشة اللي التطبيق شغال عليها
    هي اللي العقد بتتقاس بيها، مش مقاس الجهاز الأصلي.
    """
    if not _SCREEN_CACHE:
        size = wm_size()
        if size:
            _SCREEN_CACHE["w"], _SCREEN_CACHE["h"] = size
        else:
            _SCREEN_CACHE["w"], _SCREEN_CACHE["h"] = 1080, 2400
    return _SCREEN_CACHE["w"], _SCREEN_CACHE["h"]


def wm_size():
    """حجم الشاشة اللي التطبيق شغال عليه فعلاً.

    **الـOverride قبل الـPhysical**: على api29 الشاشة معرّفة 1080×1920 والمحاكي شغال
    768×1280، فـ`wm size` بيرجّع سطرين. أول رقم كان بيتاخد (1920)، والتابات بتتضرب
    على y=1776 — بره الشاشة المرئية — فالدوسة مابتوصّلش حاجة والفحص يقول «مش على
    الشاشة» والتطبيق سليم (52996956608: C10 وC25 وC11 على api29 والشاشتين الصغيرة).
    """
    out = sh("wm", "size") or ""
    m = re.search(r"Override size:\s*(\d+)x(\d+)", out)
    if not m:
        m = re.search(r"(\d+)x(\d+)", out)
    return (int(m.group(1)), int(m.group(2))) if m else None


def screen_height():
    size = wm_size()
    return size[1] if size else 2400


def screen_width():
    """عرض الشاشة الحقيقي — عشان السحبات والأحجام ماتكونش مكتوبة على مقاس جهاز واحد."""
    size = wm_size()
    out = "%dx%d" % size if size else ""
    m = re.search(r"(\d+)x(\d+)", out)
    return int(m.group(1)) if m else 1080


def nav_compare(order, spec):
    """The spec's tabs must all be present, in the spec's order. A label that is not one of
    the spec's tabs, found in the same band, is not a failure: the home screen's own grid
    can sit low enough to land in the band the nav bar occupies."""
    missing = [t for t in spec if t not in order]
    seen = [t for t in order if t in spec]
    expected = [t for t in spec if t in order]
    extra = [t for t in order if t not in spec]
    return missing, seen != expected, extra


def check_nav():
    d = os.path.join(OUT, "C17")
    os.makedirs(d, exist_ok=True)
    ensure_home()
    # **قبل قراءة الشجرة، مش بعدها.** C17 بيقرا الشريط من الشجرة مباشرة، ولما التطبيق
    # ميكونش قدام الشجرة بتبقى شجرة تطبيق تاني (أو لانشر) والفحص يقول `nav []`
    # ويحسبها «الشريط مش موجود». نفس الحارس اللي المسارات بتستخدمه.
    front, why_front = ensure_app_foreground("before C17 reads the tree")
    if not front:
        shot(os.path.join(d, "shot_not_in_front.png"))
        check("C17", "bottom_nav_matches_spec", "FAIL", why_front, d)
        return
    xml = ui()
    with open(os.path.join(d, "ui_before.xml"), "w", encoding="utf-8") as f:
        f.write(xml)
    for name in ("ui_at_450ms.xml", "ui_after.xml"):
        with open(os.path.join(d, name), "w", encoding="utf-8") as f:
            f.write(xml)
    for name in ("shot_before.png", "shot_450ms.png", "shot_after.png"):
        shot(os.path.join(d, name))
    h = screen_height()
    nodes, _ = parse(xml)
    lowest = {}
    for n in nodes:
        label = (n["text"] or n["content-desc"] or "").strip()
        if not label:
            continue
        c = center(n["bounds"])
        if not c or c[1] < h * 0.86:
            continue
        # the same word can sit in the home grid and in the nav bar: the nav bar's copy is
        # the lower one, and that is the one whose position means anything
        if label not in lowest or c[1] > lowest[label][1]:
            lowest[label] = (c[0], c[1])
    order = [k for k, _ in sorted(lowest.items(), key=lambda kv: -kv[1][0])]  # RTL: first item on the right
    spec = CFG["bottomNavSpec"]
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump({"found": order, "spec": spec,
                   "positions": {k: list(v) for k, v in lowest.items()}},
                  f, ensure_ascii=False, indent=1)
    missing, out_of_order, extra = nav_compare(order, spec)
    seen = [t for t in order if t in spec]
    expected = [t for t in spec if t in order]
    detail = "nav %s" % order
    if missing:
        detail += "; missing from the spec's %d tabs: %s" % (len(spec), missing)
    if out_of_order:
        detail += "; out of spec order: %s should come as %s" % (seen, expected)
        if seen == list(reversed(expected)):
            detail += ("; the bar is mirrored: it renders left to right, so the spec's first tab is "
                       "the leftmost. The app is taking its layout direction from the device locale "
                       "(en-US on this runner) instead of forcing RTL as SPEC 1 requires")
    if extra:
        detail += "; also in the bottom band, not a tab: %s" % extra
    if missing or out_of_order:
        check("C17", "bottom_nav_matches_spec", "FAIL", detail, d)
    else:
        check("C17", "bottom_nav_matches_spec", "PASS",
              "all %d spec tabs present and in order%s"
              % (len(spec), ("; extra labels ignored: %s" % extra) if extra else ""), d)


# ---------------------------------------------------------------- the lock

def find_lock_control(cfg):
    """Find «اقفل الآن» and say which way reached it.

    The row left the More screen (doctor's order, 31/12 3:35: «شيل قفل وخروج اللي فوق دي من
    هنا بس»). The control still exists twice: in the drawer footer (Shell.kt) and in
    Settings → Security (SettingsPage.kt, SecurityCard). The old chain tapped «المزيد» and
    gave up, so all nine lanes read «the lock control is not in this build» while both
    controls were on the phone (52986411040). This walks the routes that exist:
    on screen → the drawer («القائمة») → «المزيد» → «الإعدادات».

    Returns (hits, swipes, route). hits is empty when none of the routes showed it.
    """
    total = 0
    hits, s = find_scroll(cfg["lockButton"], field=cfg.get("lockButtonVia", "any"))
    total += s
    if hits:
        return hits, total, "on screen"

    menu = cfg.get("drawerMenuButton")
    if menu:
        opener, os_ = find_scroll(menu)
        total += os_
        if opener:
            tap(*opener[0]["tap"])
            time.sleep(1.5)
            hits, s = find_scroll(cfg["lockButton"], field=cfg.get("lockButtonVia", "any"))
            total += s
            if hits:
                return hits, total, "in the drawer, after «%s»" % menu

    ensure_home()
    more = cfg.get("drawerOpener")
    settings_row = cfg.get("settingsRow") or "الإعدادات"
    if more:
        tab, ts = find_scroll(more)
        total += ts
        if tab:
            tap(*tab[0]["tap"])
            time.sleep(1.5)
            row, rs = find_scroll(settings_row)
            total += rs
            if row:
                tap(*row[0]["tap"])
                time.sleep(1.8)
                hits, s = find_scroll(cfg["lockButton"], field=cfg.get("lockButtonVia", "any"))
                total += s
                if hits:
                    return hits, total, "in Settings, after «%s» → «%s»" % (more, settings_row)
    return [], total, "not on screen, not in the drawer after «%s», not in Settings" % (menu or "—")


def lock_app(cfg):
    """Bring the app into its locked state from a real control.

    SPEC 2.6 puts the lock action in the drawer footer next to the sign-out, and the same
    action sits in Settings → Security, so [find_lock_control] walks both routes.
    Returns (True|False|None, why): None means the control is not in this build yet,
    which is a missing button, not a broken lock.
    """
    hits, swipes, route = find_lock_control(cfg)
    if not hits:
        return None, ("no control labelled «%s»: %s, and not after %d swipes of the "
                      "container it lives in" % (cfg["lockButton"], route, swipes))
    tap(*hits[0]["tap"])
    ok, ms, _ = wait_text([cfg["lockedText"]], 8.0)
    if ok:
        return True, "locked in %d ms from «%s»%s" % (
            ms, cfg["lockButton"],
            (" after %d swipe(s) to reach it" % swipes) if swipes else " without scrolling")
    # The locked screen has three faces and waiting for the app's own text alone sees one of
    # them: with a print armed the system prompt comes up over «التطبيق مقفول» the instant the
    # app locks, so the text a check is waiting for can be behind the sheet that proves the lock
    # worked. 51970646705 read «did not lock» that way while the prompt was on screen. The same
    # fix went into C29b first and was not carried across — that is how one blind spot survived
    # two hours and one repair.
    control = [cfg.get("openWithBiometric", "")] + list(cfg.get("openWithBiometricAliases") or [])
    control = [c for c in control if c]
    prompts = list(cfg.get("promptTexts") or [])
    for _ in range(10):
        t = texts(ui())
        hit = next((c for c in control if any(c in x for x in t)), None)
        if hit:
            return True, ("locked from «%s»%s and the screen offers «%s»"
                          % (cfg["lockButton"],
                             (" after %d swipe(s)" % swipes) if swipes else "", hit))
        hit = next((p for p in prompts if any(p in x for x in t)), None)
        if hit:
            return True, ("locked from «%s»%s and the system prompt «%s» is up"
                          % (cfg["lockButton"],
                             (" after %d swipe(s)" % swipes) if swipes else "", hit))
        if any(cfg["lockedText"] in x for x in t):
            return True, ("locked from «%s»%s (the lock text arrived late)"
                          % (cfg["lockButton"],
                             (" after %d swipe(s)" % swipes) if swipes else ""))
        time.sleep(0.5)
    return False, "tapping «%s» showed none of the three locked states: no «%s», no biometric " \
                  "control and no system prompt" % (cfg["lockButton"], cfg["lockedText"])


LOCK_SCREEN_TEXTS = ("افتح My clinic", "بصمة أو وش", "بالباسورد")


def lock_screen_shown(t, cfg=None):
    """هل الشاشة شاشة القفل؟ بنص التطبيق المتوقّع، أو بأي نص من شاشة القفل الحقيقية.

    #211: بعد القفل الشاشة كانت `افتح My clinic | بصمة أو وش | بالباسورد`
    (`C28/c28_02_after_lock.xml`)، والفحص كان مستني «التطبيق مقفول» بس — نص التطبيق عمره
    ما كتبه. النتيجة FAIL على شاشة قفل شغالة. الشرط ما اتليّنش: لسه لازم الشاشة تقول إنها
    مقفولة، بس بالنص اللي بتقوله بيه فعلًا. وكل مرة بتتكتب في اللوج عشان التغيير الجاي يبان.
    """
    want = (cfg or CFG).get("lockedText") or ""
    hit = [x for x in t if want and want in x]
    extra = [x for x in t if any(w in x for w in LOCK_SCREEN_TEXTS)]
    if hit or extra:
        print("LOCK-TEXT expected=«%s» read=%s source=%s"
              % (want, " | ".join((hit + extra)[:3]),
                 "lockedText" if hit else "lock-screen"), flush=True)
        return True
    print("LOCK-TEXT expected=«%s» read=none on screen: %s"
          % (want, " | ".join(t[:6])), flush=True)
    return False


def is_locked(cfg):
    return lock_screen_shown(texts(ui()), cfg)


def tap_first(labels, wait=2.0, swipes=3, exclude=None, exclude_any=None):
    """Tap the first control whose label is one of these.

    Settings' own wording drifts, so the caller supplies the variants instead of the driver
    guessing one. `exclude` keeps a submit tap from landing on the control that opened the
    form: «دخول» is a substring of «دخول بالباسورد», and tapping the route twice submits
    nothing.
    """
    for lab in labels:
        hits, _ = find_scroll(lab, max_swipes=swipes)
        hits = [h for h in hits if not _is_excluded(h["label"], exclude, exclude_any)]
        if hits:
            exact = [h for h in hits if h["label"].strip() == lab]
            tap(*(exact[0] if exact else hits[0])["tap"], why="tap_first «%s»" % lab)
            time.sleep(wait)
            return lab
    return None


def labels_now(n=14):
    return [x for x in texts(ui())][:n]


def type_text(v):
    sh("input", "text", v)
    time.sleep(0.4)


KEYGUARD_HINTS = ("Enter your device PIN", "Re-enter your PIN", "Enter PIN",
                   "Enter your PIN", "أدخل رقم PIN", "أعد إدخال")


def dismiss_keyguard(pin="1234"):
    """Setting a PIN immediately raises the keyguard, and everything behind it is
    unreachable: the enrolment walk's own log shows every later step stuck on
    "Re-enter your PIN". Clear it before every step instead of once at the top."""
    for _ in range(3):
        t = texts(ui())
        if not any(any(k in x for x in t) for k in KEYGUARD_HINTS):
            return True
        edits = [n for n in parse(ui())[0] if "EditText" in n["class"]]
        if edits:
            tap_center(edits[0]["bounds"])
            time.sleep(0.3)
        sh("input", "text", pin)
        time.sleep(0.4)
        sh("input", "keyevent", "KEYCODE_ENTER")
        time.sleep(1.5)
    t = texts(ui())
    return not any(any(k in x for x in t) for k in KEYGUARD_HINTS)


def enroll_fingerprint(d):
    """Enrol a print on the emulator, by the shortest route that can be verified.

    This flow is a state machine, not a script. Android 14's Settings raises the device keyguard
    the moment the PIN is set, then shows «Set up Pixel Imprint» with its agree button hidden
    behind a «MORE», then asks for the PIN again to confirm it, and only then reaches the sensor.
    Driving it as a fixed sequence failed twice: first because the PIN is asked for twice, then
    because the intro's agree button is behind «MORE». So: look at the screen, do the one thing it
    is asking for, repeat, and touch the sensor only when the sensor screen is actually up.

    The only proof accepted is the sensor's own count from `dumpsys fingerprint`.
    """
    ev = os.path.join(d, "enroll")
    os.makedirs(ev, exist_ok=True)
    log = []
    deadline = time.time() + 150.0
    sh("svc", "power", "stayon", "true")

    def enrolled_count():
        dump = sh("dumpsys", "fingerprint")
        m = re.search(r'"count"\s*:\s*(\d+)', dump)
        return int(m.group(1)) if m else 0

    def on_sensor():
        here = " | ".join(labels_now(16))
        return any(k in here for k in ("Touch the sensor", "Touch the fingerprint",
                                       "Move your finger", "Lift your finger",
                                       "Keep your finger on the sensor"))

    def snap(tag):
        shot(os.path.join(ev, "%s.png" % tag))
        log.append("%s -> on screen: %s" % (tag, " | ".join(labels_now(14))[:300]))

    def left():
        return deadline - time.time()

    for cmd in (("cmd", "lock_settings", "set-pin", "1234"),
                ("locksettings", "set-pin", "1234")):
        out = sh(*cmd)
        log.append("%s -> %s" % (" ".join(cmd), (out or "no output").strip()[:120]))
    time.sleep(1)
    dismiss_keyguard()
    time.sleep(1)

    sh("am", "start", "-a", "android.settings.FINGERPRINT_ENROLL")
    time.sleep(3)
    snap("00_enroll_intent")
    if not on_sensor() and "Pixel Imprint" not in " | ".join(labels_now(16)):
        sh("am", "start", "-n",
           "com.android.settings/.biometrics.fingerprint.FingerprintEnrollIntroduction")
        time.sleep(3)
        snap("01_enroll_component")

    # أزرار المعالج بلغة الجهاز. اللين العربي شغّال ar-EG، فالزرار اللي بيظهر هو
    # «المزيد» و«أوافق» — والقايمة كانت إنجليزي + «متابعة»/«أوافق» بس، فالمعالج وقف
    # على شاشة فيها «المزيد» ومفيش زرار من اللي بيدوّر عليه.
    agree = ("MORE", "More", "I AGREE", "I agree", "NEXT", "Next", "CONTINUE", "Continue",
             "Get started", "Add fingerprint", "ADD FINGERPRINT",
             "متابعة", "أوافق", "المزيد", "التالي", "إضافة بصمة", "ابدأ", "موافق",
             "أوافق على", "تمام")
    for step in range(1, 12):
        if on_sensor() or left() < 12:
            break
        edits = [n for n in parse(ui())[0] if "EditText" in n["class"]]
        if edits:
            tap_center(edits[0]["bounds"])
            time.sleep(0.4)
            type_text("1234")
            time.sleep(0.6)
            sh("input", "keyevent", "KEYCODE_ENTER")
            time.sleep(1.2)
            log.append("step %d -> typed the PIN, on sensor now: %s" % (step, on_sensor()))
            snap("02_pin_%d" % step)
            continue
        got = None
        for lab in agree:
            # سحبتين مش سحبة: «أوافق» تحت «المزيد» في شاشة عربية على 1080 عرض.
            hits, _ = find_scroll(lab, max_swipes=2)
            if hits:
                tap(*hits[0]["tap"])
                got = lab
                break
        time.sleep(2.0)
        # «nothing» مش تشخيص. اللي كان على الشاشة هو التشخيص.
        log.append("step %d -> tapped %s, on sensor now: %s, on screen: %s"
                   % (step, got or "nothing: no agree button found", on_sensor(),
                      " | ".join(labels_now(12))[:240]))
        snap("03_step_%d" % step)
        if not got:
            break

    if not on_sensor():
        log.append("the sensor screen never came up; on screen: %s"
                   % " | ".join(labels_now(12))[:300])
        sh("input", "keyevent", "KEYCODE_HOME")
        return False, log
    snap("04_sensor")
    # the sensor screen wants the same finger several times to build a template, so touch, check,
    # and touch again until the sensor itself says it has a print.
    for _ in range(24):
        if enrolled_count() > 0 or left() < 4:
            break
        adb("emu", "finger", "touch", "1")
        time.sleep(0.8)
    tap_first(["Done", "DONE", "Finish", "NEXT", "Next"], wait=1.5, swipes=1)
    snap("05_done")
    count = enrolled_count()
    log.append("enrolled prints: %d" % count)
    sh("input", "keyevent", "KEYCODE_HOME")
    time.sleep(1.5)
    return count > 0, log


def _edit_text():
    """What the first input field on the screen holds, masked characters included."""
    for n in parse(ui())[0]:
        if "EditText" in n["class"]:
            return (n["text"] or "").strip()
    return None


def password_route(cfg, password, d, tag):
    """Type a password and submit it. Returns (still_locked, new_texts, note).

    The form may already be open: after a wrong password it is, and that is exactly where a
    person is when they try again. So the open field is used as it stands, and the control
    that opened it is only tapped when there is no field on screen.
    """
    before = set(texts(ui()))
    edits = [n for n in parse(ui())[0] if "EditText" in n["class"]]
    if not edits:
        hits, _ = find_scroll(cfg["passwordRoute"])
        if not hits:
            return None, [], ("no «%s» control on the lock screen and no open password field"
                              % cfg["passwordRoute"])
        tap(*hits[0]["tap"])
        time.sleep(1.5)
        edits = [n for n in parse(ui())[0] if "EditText" in n["class"]]
        if not edits:
            return None, [], "the password route opened with no field to type in"
    # a field that already holds the previous attempt must be emptied first
    tap_center(edits[0]["bounds"])
    time.sleep(0.4)
    sh("input", "keyevent", "KEYCODE_MOVE_END")
    dev_sh("for i in $(seq 1 24); do input keyevent 67; done")
    time.sleep(0.4)
    left = _edit_text()
    if left:
        return None, [], ("the password field still holds %d characters after clearing it, so "
                          "typing would append to a stale attempt" % len(left))
    sh("input", "text", password)
    time.sleep(1.5)
    typed = _edit_text()
    # advisory, not a gate: a password field may report its content masked or empty, and the
    # verdict here belongs to whether the app unlocked, not to what the tree says the field holds
    typed_note = ("the field read %d characters after typing %d"
                  % (len(typed or ""), len(password)))
    shot(os.path.join(d, "shot_%s_filled.png" % tag))
    open(os.path.join(d, "ui_%s_typed.xml" % tag), "w", encoding="utf-8").write(ui())
    submitted = tap_first(cfg["submitLabels"], wait=2.5, swipes=2, exclude=cfg["passwordRoute"])
    how = "button" if submitted else None
    if not submitted:
        # the keyboard can still be animating when the tree is first read: one quiet re-read
        # before any fallback, so a button that IS on screen is not reported as missing
        time.sleep(2.0)
        if tap_first(cfg["submitLabels"], wait=1.5, swipes=1, exclude=cfg["passwordRoute"]):
            submitted, how = True, "button after the keyboard settled"
    if not submitted:
        # 1. on a 384x640 screen the button is not composed at all while the keyboard is up, so
        #    the IME's own action key is the next thing a person would press
        for label in ("Done", "Enter", "تم", "إنهاء", "تمّ"):
            hits = find(ui(), label, field="contentDesc")
            if hits:
                tap(*hits[0]["tap"])
                time.sleep(1.5)
                how = "ime-action «%s»" % label
                break
    if how is None:
        # 2. ENTER, repeated: the first one commits the composing text and does not reach onDone
        for _ in range(3):
            sh("input", "keyevent", "KEYCODE_ENTER")
            time.sleep(1.2)
            if not any(cfg["lockedText"] in x for x in texts(ui())):
                break
        how = "enter x3"
    if any(cfg["lockedText"] in x for x in texts(ui())):
        # 3. BACK with the IME up closes the keyboard, not the app (the drawer is what BACK
        #    finishes, and it is not open here), and the button is visible once it is gone
        sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.0)
        if tap_first(cfg["submitLabels"], wait=2.0, swipes=1, exclude=cfg["passwordRoute"]):
            how = "button after the keyboard was dismissed"
    rec_submit = how or "nothing to press"
    open(os.path.join(d, "submit_%s.txt" % tag), "w", encoding="utf-8").write(rec_submit)
    time.sleep(1.5)
    after = texts(ui())
    new = [x for x in after if x not in before]
    shot(os.path.join(d, "shot_%s_after.png" % tag))
    return (any(cfg["lockedText"] in x for x in after), new,
            "typed and submitted via %s; %s" % (rec_submit, typed_note))


def run_lock():
    cfg = CFG["lock"]
    d = os.path.join(OUT, cfg["id"])
    os.makedirs(d, exist_ok=True)
    rec = {}

    enrolled, elog = enroll_fingerprint(d)
    rec["enrolment"] = elog
    ensure_home()

    # الشجرة لحظة القفل: الصورة السودا لوحدها مابتقولش إذا الدوسة راحت على «اقفل الآن»
    # ولا على حاجة تانية، ولا إذا كان التطبيق بيرسم نص أسود على أسود. التلات لقطات دي
    # بتتاخد قبل أي حكم، وبتتكتب في المجلد نفسه.
    rec["c28_after_lock"] = []
    ok, why = lock_app(cfg)
    # `why` هو الدليل اللي lock_app حكم بيه إن التطبيق اتقفل. لما الشاشة تبقى سودا ومفيش
    # «التطبيق مقفول» في الشجرة، السطر ده هو اللي بيقول: التطبيق قال مقفول منين، ولا
    # الفحص شاف حاجة تانية وسمّاها قفل.
    rec["lock_evidence"] = {"locked": ok, "why": why}
    print("C28-EVIDENCE locked=%s why=%s" % (ok, why))
    if ok is None:
        for cid, nm in ((cfg["id"], "lock_holds_without_password"),
                        (cfg["id"] + "b", "biometric_prompt"),
                        (cfg["id"] + "c", "wrong_password_stays_locked"),
                        (cfg["id"] + "d", "right_password_opens_tapped_screen")):
            check(cid, nm, "NOT-TESTED", "the lock control is not in this build yet: %s" % why, d)
        return
    if not ok:
        check(cfg["id"], "lock_holds_without_password", "FAIL", why, d)
        return
    rec["lock"] = why
    shot(os.path.join(d, "shot_locked.png"))
    shot(os.path.join(d, "shot_before.png"))

    # 1. the lock holds: a tab tap under it must not open anything and must not refuse
    xml = ui()
    with open(os.path.join(d, "ui_locked.xml"), "w", encoding="utf-8") as f:
        f.write(xml)
    hits = find(xml, cfg["tabToTapUnderLock"])
    if not hits and any(cfg["lockedText"] in x for x in texts(xml)):
        # The bar came off the lock screen by the doctor's decision on 26/12, so there is no tab
        # to tap and C12's premise is gone. Retiring the check outright would give up the thing
        # it exists to prove — that a tap on a locked app opens nothing — so the tap moves to the
        # middle of the screen, which is where a person's thumb lands, and the verdict is the
        # app's own answer.
        shot(os.path.join(d, "shot_no_tab_under_lock.png"))
        w, h = _screen_size()
        tap(w // 2, h // 2)
        time.sleep(1.5)
        after_tap = texts(ui())
        still = any(cfg["lockedText"] in x for x in after_tap)
        opened = [x for x in after_tap if x not in texts(xml)]
        if still:
            check(cfg["id"], "lock_holds_without_password", "PASS",
                  "the bar is not on the lock screen (it came off by the doctor's decision on "
                  "26/12), so the tap went to the middle of the screen: the app stayed locked and "
                  "opened nothing", d)
        else:
            check(cfg["id"], "lock_holds_without_password", "FAIL",
                  "a tap in the middle of the locked screen left the locked state; the screen "
                  "now says: %s" % " | ".join(after_tap[:12]), d)
        # **مقرر من الدكتور ١/١: البار مش على شاشة القفل والتطبيق شغال بلا عليه.**
        # فالفحص مش مقاس — ومش بيحمرّ الرن، وبيظهر بالاسم في التقرير.
        # البار مش على شاشة القفل، فالفرضية اللي C12b/C12c/C12d بيقيسوا عليها (تاب تحت
        # القفل، ودوسة عليه، وباسورد صح بيفتح الشاشة اللي اتلمست) مش موجودة في البناء ده.
        # الحلين الوحيدين: نضيف بار على شاشة القفل من دماغنا (قرار تصميم مش بتاعنا)،
        # أو نشيل الفحص (بنسيب الفحص ونقول إنه مش مقاس). عشان كده `env=True`: بيظهر
        # بالاسم في التقرير، ومابيمنعش التسليم، والسطر بيقول السؤال بالحرف.
        for cid2, nm in ((cfg["id"] + "b", "biometric_prompt"),
                         (cfg["id"] + "c", "wrong_password_stays_locked"),
                         (cfg["id"] + "d", "right_password_opens_tapped_screen")):
            check(cid2, nm, "NOT-TESTED",
                  "the bar is not on the lock screen, so the tapped-screen premise does not "
                  "exist in this build. DECIDED BY THE DOCTOR 1/1: the bar is not on the lock "
                  "screen, and the app is meant to work without it. This check is not measured "
                  "on purpose — it is not a pass and it is not a failure", d, env=True)
        return
    if not hits:
        # تاب تحت القفل مش في الشجرة = مفيش دوسة. بعدها C12 بينجح لأنه «مادوسش حاجة
        # فمفتحش حاجة» — نجاح فاضي — وC12d بيفتح على الرئيسية لأن مفيش مسار اتسجل.
        # الصمت في الخطوة اللي الاتنين بيعتمدوا عليها هو اللي بيصنع أخضر كاذب.
        # ui_locked.xml اتكتب فوق بالفعل، فالشجرة اللي الحكم ده بيشاور عليها موجودة.
        shot(os.path.join(d, "shot_no_tab_under_lock.png"))
        bar = texts(xml)[:20]
        check(cfg["id"], "lock_holds_without_password", "FAIL",
              "the tab under the lock «%s» is not in the accessibility tree, so nothing was tapped "
              "and neither the lock hold nor the tapped-screen check can say anything about the app. "
              "Labels on the bar: %s"
              % (cfg["tabToTapUnderLock"], " | ".join(bar) or "none"), d)
        for cid, nm in ((cfg["id"] + "b", "biometric_prompt"),
                        (cfg["id"] + "c", "wrong_password_stays_locked"),
                        (cfg["id"] + "d", "right_password_opens_tapped_screen")):
            check(cid, nm, "NOT-TESTED",
                  "stopped at lock_holds_without_password: «%s» is not in the tree while locked"
                  % cfg["tabToTapUnderLock"], d)
        return
    tap(*hits[0]["tap"])
    time.sleep(1.5)
    shot(os.path.join(d, "shot_450ms.png"))
    t = texts(ui())
    refusal = [f for f in cfg["forbid"] if any(f in x for x in t)]
    still = any(cfg["lockedText"] in x for x in t)
    rec["after_tab_texts"] = t[:30]
    if refusal:
        check(cfg["id"], "lock_holds_without_password", "FAIL",
              "a permission refusal appeared while the app was locked: %s" % ", ".join(refusal), d)
    elif not still:
        check(cfg["id"], "lock_holds_without_password", "FAIL",
              "tapping a tab under the lock dismissed the lock instead of asking for it", d)
    else:
        check(cfg["id"], "lock_holds_without_password", "PASS",
              "a tab tap under the lock opened nothing and refused nothing", d)

    # 2. the real biometric prompt, if the emulator has a print
    unlocked_by = None
    bio_labels = [cfg["openWithBiometric"]] + list(cfg.get("openWithBiometricAliases") or [])
    no_bio_labels = [cfg["noBiometricText"]] + list(cfg.get("noBiometricTextAliases") or [])
    hits, _ = ([], 0)
    for lb in bio_labels:
        hits, sw = find_scroll(lb)
        if hits:
            break
    if hits:
        tap(*hits[0]["tap"])
        prompt_up, _, _ = wait_text_any(cfg["promptTexts"], 5.0)
        shot(os.path.join(d, "shot_prompt.png"))
        rec["prompt_up"] = prompt_up
        if prompt_up:
            adb("emu", "finger", "touch", "1")
            t0 = time.time()
            while time.time() - t0 < 10.0:
                if not is_locked(cfg):
                    unlocked_by = "fingerprint"
                    break
                time.sleep(0.5)
            check(cfg["id"] + "b", "biometric_prompt", "PASS" if unlocked_by else "FAIL",
                  ("the system prompt was up and one simulated fingerprint unlocked it in %d ms"
                   % int((time.time() - t0) * 1000)) if unlocked_by
                  else "the prompt was up but the simulated fingerprint did not unlock the app in 10 s", d)
        else:
            no_bio, _, _ = wait_text_any(no_bio_labels, 2.0)
            # the summary line stays readable: the last two steps, and the folder with the rest
            tail = " || ".join(x[:180] for x in elog[-3:]) or "no enrolment steps recorded"
            check(cfg["id"] + "b", "biometric_prompt", "NOT-TESTED",
                  ("ENV_FAIL: enrolment did not complete, so the system prompt never appeared and the app "
                   "showed its documented no-fingerprint message. Last steps: %s. Screens and the full "
                   "log: results/%s/enroll/" % (tail, cfg["id"]))
                  if no_bio else
                  ("ENV_FAIL: tapping the biometric control produced neither a prompt nor the "
                   "no-fingerprint message, and the emulator's fingerprint sensor reports %s enrolled "
                   "print(s) after enrolment was attempted, so a system prompt cannot be raised here. "
                   "The biometric prompt has to be verified on his phone. Last steps: %s. Screens and "
                   "the full log: results/%s/enroll/"
                   % ("no" if not enrolled else "some", tail, cfg["id"])), d, env=True)
    else:
        check(cfg["id"] + "b", "biometric_prompt", "NOT-TESTED",
              "no «%s» control on the lock screen" % " / ".join(bio_labels), d)

    # 3. a wrong password must keep the lock and say so
    if unlocked_by is None:
        still, new, note = password_route(cfg, cfg["wrongPassword"], d, "wrong")
        if still is None:
            check(cfg["id"] + "c", "wrong_password_stays_locked", "NOT-TESTED",
                  "the password route is not in this build yet: %s" % note, d)
            check(cfg["id"] + "d", "right_password_opens_tapped_screen", "NOT-TESTED",
                  "the password route is not in this build yet: %s" % note, d)
        else:
            rec["wrong_password"] = {"still_locked": still, "new_texts": new[:10]}
            # the typed dots and the field's own label are not the app saying anything: the
            # rejection word is what a person reads, and the path config already names it.
            word = cfg.get("wrongPasswordText") or "غلط"
            said = [x for x in new if word in x]
            rec["wrong_password"]["rejection"] = said[:4]
            if still and said:
                check(cfg["id"] + "c", "wrong_password_stays_locked", "PASS",
                      "a wrong password kept the lock and said: %s" % " | ".join(said[:4]), d)
            elif still:
                check(cfg["id"] + "c", "wrong_password_stays_locked", "FAIL",
                      "a wrong password kept the lock but said no reason: no «%s» on screen. "
                      "new texts: %s" % (word, " | ".join(new[:4])), d)
            else:
                check(cfg["id"] + "c", "wrong_password_stays_locked", "FAIL",
                      "a wrong password unlocked the app: anyone holding the phone is inside", d)

            # 4. the right password opens the screen that was tapped under the lock
            still, new, note = password_route(cfg, cfg["testPassword"], d, "right")
            t = texts(ui())
            # the lock step opens the drawer to reach «اقفل الآن», and the app brings that
            # drawer back after unlocking, on top of the screen this check is about
            drawer_note = ""
            marker = cfg.get("drawerMarker") or ""
            if marker and any(marker in x for x in t):
                # BACK is not the tool for this drawer: it does not consume the key, so it
                # reaches the activity and finishes the app - measured on all three lanes as a
                # phone sitting on its launcher. The app-bar menu button toggles the drawer
                # and closes nothing else.
                menu = cfg.get("drawerMenuButton") or "القائمة"
                hits, _ = find_scroll(menu)
                if hits:
                    tap(*hits[0]["tap"])
                    time.sleep(1.2)
                    t = texts(ui())
                    drawer_note = " (the drawer the lock step left open was closed with «%s»)" % menu
                    rec["drawer_closed_before_read"] = True
                else:
                    drawer_note = (" (the drawer was open and «%s» was not on the screen to "
                                   "close it)" % menu)
                    rec["drawer_closed_before_read"] = False
            # مساواة، مش احتواء: «ابحث عن مريض بالاسم» كانت جزء من «ابحث عن مريض بالاسم
            # أو الرقم»، فاختبار جزئي بيفضل أخضر بعد ما الشاشة تتغير، وأول ما حد يشدّده
            # لمساواة بيحمرّ على تغيير في النص مش في المسار. القايمة بتقبل الاسم الحالي
            # والقديم، والحكم بيطبع اللي لاقاه عشان اللي يقرا يعرف الشاشة اللي وصلها.
            wanted = [cfg["expectedScreenText"]] + list(cfg.get("expectedScreenTextAliases") or [])
            on_target = any(x.strip() in wanted for x in t)
            rec["right_password"] = {"still_locked": still, "on_target": on_target, "texts": t[:12]}
            shot(os.path.join(d, "shot_after_unlock.png"))
            if still is None:
                check(cfg["id"] + "d", "right_password_opens_tapped_screen", "NOT-TESTED", note, d)
            elif still:
                check(cfg["id"] + "d", "right_password_opens_tapped_screen", "FAIL",
                      "the right password did not unlock the app. texts: %s" % " | ".join(t[:6]), d)
            elif on_target:
                check(cfg["id"] + "d", "right_password_opens_tapped_screen", "PASS",
                      "the right password opened «%s», the screen tapped under the lock%s"
                      % (cfg["tabToTapUnderLock"], drawer_note), d)
            else:
                check(cfg["id"] + "d", "right_password_opens_tapped_screen", "FAIL",
                      "the right password unlocked the app but not onto «%s»%s. texts: %s"
                      % (cfg["tabToTapUnderLock"], drawer_note, " | ".join(t[:6])), d)
    else:
        t = texts(ui())
        on_target = any(cfg["expectedScreenText"] in x for x in t)
        rec["after_biometric"] = t[:12]
        shot(os.path.join(d, "shot_after_unlock.png"))
        check(cfg["id"] + "c", "wrong_password_stays_locked", "NOT-TESTED",
              "the app was already unlocked by the fingerprint, so the password stage did not run", d)
        check(cfg["id"] + "d", "right_password_opens_tapped_screen", "NOT-TESTED",
              "the app was already unlocked by the fingerprint, so the password stage did not run", d)

    shot(os.path.join(d, "shot_after.png"))
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump(rec, f, ensure_ascii=False, indent=1)


def run_lock_button():
    """«دخول» على شاشة القفل عند خط 1.3: الزرار على الشاشة، والدوسة توصل، والباسورد الصح يفتح.

    C12d كان بيسأل سؤال تاني: «الشاشة اللي اتلمست **تحت القفل** رجعت بعد الباسورد؟» — والسؤال
    ده محتاج تاب تحت القفل. الشريط خرج من شاشة القفل بقرار الدكتور (٢٦/١٢)، فـC12d اتقاعد
    (LANES.md بيقول ليه). اللي الدكتور قابله فعلاً حاجة تانية: عند خط 1.3 على ٧٦٨×١٢٨٠ كتب
    الباسورد الصح ومكانش فيه حاجة يدوس عليها، لأن «دخول» كان تحت شريط النظام أو ورا الكيبورد.

    الحكم سلوكي بقصد: الدوسة بتروح على المركز اللي شجرة الوصول بتقوله، والكيبورد لسه مفتوح.
    لو الزرار تحت شريط النظام أو ورا الكيبورد، الدوسة تروح للنظام مش للتطبيق، والتطبيق يفضل
    مقفول — وده بالظبط العيب. مفيش حساب insets، فمفيش فرصة لفحص مستحيل يفشل.
    """
    cfg = CFG["lock"]
    cid = cfg["id"] + "e"
    name = "lock_button_tap_unlocks_at_font_13"
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    before_font = (dev_sh("settings get system font_scale").strip() or "1.0")
    try:
        sh("settings", "put", "system", "font_scale", "1.3")
        time.sleep(1.5)
        # ensure_home بيعمل force-stop ويفتح التطبيق تاني، فمقياس الخط بيتطبّق فعلاً على العملية
        # الجديدة. من غير الخطوة دي الفحص بيقيس خط 1.0 وينجح وهو مابيقيسش اللي اتطلب.
        if not ensure_home():
            check(cid, name, "NOT-TESTED",
                  "the app did not come back to its home screen after the font scale was set to 1.3", d)
            return
        applied = (dev_sh("settings get system font_scale").strip() or "?")
        ok, why = lock_app(cfg)
        if not ok:
            check(cid, name, "NOT-TESTED",
                  "could not reach the locked state at font %s: %s" % (applied, why), d)
            return
        shot(os.path.join(d, "shot_locked_font13.png"))
        hits, _ = find_scroll(cfg["passwordRoute"])
        if not hits:
            check(cid, name, "NOT-TESTED",
                  "no «%s» control on the lock screen at font %s" % (cfg["passwordRoute"], applied), d)
            return
        tap(*hits[0]["tap"])
        time.sleep(1.5)
        edits = [n for n in parse(ui())[0] if "EditText" in n["class"]]
        if not edits:
            check(cid, name, "NOT-TESTED",
                  "the password route opened with no field to type in at font %s" % applied, d)
            return
        tap_center(edits[0]["bounds"])
        time.sleep(0.4)
        sh("input", "text", cfg["testPassword"])
        time.sleep(0.6)
        shot(os.path.join(d, "shot_filled_font13.png"))
        xml = ui()
        with open(os.path.join(d, "ui_filled_font13.xml"), "w", encoding="utf-8") as f:
            f.write(xml)
        submit = cfg["submitLabels"][0]
        subs = find(xml, submit)
        h = screen_height()
        w = screen_width()
        if not subs:
            check(cid, name, "FAIL",
                  "at font %s with the keyboard up there is no «%s» control in the tree at all: "
                  "the doctor types the right password and has nothing to press. screen %dx%d. "
                  "texts: %s"
                  % (applied, submit, w, h, " | ".join(texts(xml)[:14])), d)
            return
        b = subs[0]["bounds"]
        m = re.findall(r"\[(\d+),(\d+)\]", b or "")
        bottom = int(m[1][1]) if len(m) >= 2 else -1
        tap(*subs[0]["tap"])
        time.sleep(2.5)
        after = texts(ui())
        still = any(cfg["lockedText"] in x for x in after)
        shot(os.path.join(d, "shot_after_tap_font13.png"))
        detail = ("font %s, «%s» at %s (bottom %d of %d px), tapped with the keyboard up: "
                  % (applied, submit, b, bottom, h))
        if still:
            check(cid, name, "FAIL",
                  detail + "the app stayed locked, so the tap never reached the control - the button "
                  "is under the system navigation bar or behind the keyboard. texts: %s"
                  % " | ".join(after[:10]), d)
        else:
            check(cid, name, "PASS", detail + "the right password opened the app", d)
    finally:
        sh("settings", "put", "system", "font_scale", before_font)
        time.sleep(1.2)


# ---------------------------------------------------------------- the prescription

def newest_pdf(cfg):
    """The newest real PDF anywhere under /sdcard.

    Three fixed folders were too narrow: a run reported "no PDF landed" while the print spooler
    may have written into a folder nobody guessed. A directory is still tested as a file before
    it is returned, because one of them once crashed the walk as an IsADirectoryError.
    """
    cands = []
    for dd in cfg.get("pdfDirs", []):
        out = dev_sh("ls -t " + dd + "/*.pdf 2>/dev/null").strip()
        cands += [x.strip() for x in out.splitlines() if x.strip().endswith(".pdf")]
    out = dev_sh("find /sdcard /storage/emulated/0 -type f -name '*.pdf' 2>/dev/null "
                 "| head -40").strip()
    for cand in out.splitlines():
        cand = cand.strip()
        if not cand.endswith(".pdf"):
            continue
        mt = dev_sh("stat -c %Y '" + cand + "' 2>/dev/null").strip()
        cands.append((mt or "0", cand))
    ordered = [(c if isinstance(c, tuple) else ("0", c)) for c in cands]
    ordered.sort(key=lambda x: x[0], reverse=True)
    for _, cand in ordered:
        if dev_sh("test -f '" + cand + "' && echo yes").strip() == "yes":
            return cand
    return None


def expand_print_sheet(d, tag):
    """The spooler's sheet opens COLLAPSED, and a collapsed sheet has no confirm control.

    Under ar-EG the sheet came up showing only «اختر طابعة», «النسخ: 1», «حجم الورق: ISO A4» and
    the page preview. Every label the driver knew — Save to PDF, SAVE, Save, حفظ, PDF, حفظ في
    التنزيلات, Downloads — was genuinely absent, because the bar that holds them was not on the
    screen at all. A tenth label would have found nothing either. The handle the dump calls
    «مقبض التوسيع» is the chevron at the top; tapping it opens the sheet and the action bar
    appears. Returns (changed, why).
    """
    before = screen_key()
    for lab in ("مقبض التوسيع", "Expand", "توسيع", "توسيع الورقة"):
        hits, _ = find_scroll(lab, max_swipes=0)
        if hits:
            tap(*hits[0]["tap"])
            time.sleep(1.6)
            shot(os.path.join(d, "shot_%s_expanded.png" % tag))
            return (screen_key() != before), "tapped «%s»" % lab
    return False, "no expand handle on the sheet (it may already be expanded)"


def run_prescription():
    """One walk, two verdicts. If the screen stage raises, C19 says what broke and C19b says
    NOT-TESTED with that reason: an exception is not a verdict, and a check that never ran
    must not vanish from the report."""
    cfg = CFG.get("prescription") or {}
    cid = cfg.get("id", "C19")
    d = os.path.join(OUT, cid)
    try:
        os.makedirs(d, exist_ok=True)
        _prescription_walk()
    except Exception as e:
        import traceback
        traceback.print_exc()
        with open(os.path.join(d, "exception.txt"), "w", encoding="utf-8") as f:
            f.write(traceback.format_exc())
        # the evidence folder still has to be complete: C15 reads verdict.json from it
        with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
            json.dump({"check": cid, "verdict": "DRIVER_EXCEPTION", "error": str(e),
                       "traceback": traceback.format_exc()}, f, ensure_ascii=False, indent=1)
        if not any(r["id"] == cid for r in RESULTS):
            check(cid, "prescription_screen", "FAIL",
                  "the prescription walk broke before it could judge the screen: %s: %s"
                  % (type(e).__name__, e), d)
        if not any(r["id"] == cid + "b" for r in RESULTS):
            check(cid + "b", "prescription_prints_to_pdf", "NOT-TESTED",
                  "the screen stage raised (%s), so printing never started" % type(e).__name__, d)


def _prescription_walk():
    """Open a prescription, screenshot the letterhead page, then print it to a PDF through
    the system print sheet.

    Leaving the app for the print spooler is the correct path for save-as-PDF, so it is
    never scored as a wrong target. The proof is the file: a PDF on the device, pulled into
    the evidence folder, with a page count.
    """
    cfg = CFG.get("prescription") or {}
    cid = cfg.get("id", "C19")
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    ensure_home()

    # نفس باب التنقل اللي مسار الفلوس بيستخدمه: على API 30 عناصر شريط التنقل بترجع
    # بحجم صفر، والضغطة اللي بتتحسب بالنظر بتهبط على محتوى الرئيسية. ساعتها الدرج مش
    # بيتفتح، و«الروشتات» مش موجودة — والفحص يقول "مش على الشاشة بعد السحب" وهو بيقيس
    # ضغطة ضايعة. open_nav بيطلب إن الشاشة تتغير فعلاً قبل ما يصدّق الخطوة.
    if not open_nav(cfg.get("navPath", []), d, cid):
        check(cid, "prescription_screen", "NOT-TESTED",
              "could not reach the prescription list through %s: a step did not change the screen"
              % " → ".join(cfg.get("navPath", [])), d)
        check(cid + "b", "prescription_prints_to_pdf", "NOT-TESTED",
              "the prescription screen was not reached, so printing could not start", d)
        return

    shot(os.path.join(d, "shot_list.png"))
    hits, _ = find_scroll(cfg.get("openRow", "فتح"), max_swipes=3)
    if not hits:
        check(cid, "prescription_screen", "NOT-TESTED",
              "the prescription list has no «%s» action, so there is no record to open"
              % cfg.get("openRow", "فتح"), d)
        check(cid + "b", "prescription_prints_to_pdf", "NOT-TESTED",
              "no prescription record could be opened", d)
        return
    tap(*hits[0]["tap"])
    time.sleep(2.5)
    shot(os.path.join(d, "shot_before.png"))
    shot(os.path.join(d, "shot_450ms.png"))
    shot(os.path.join(d, "shot_after.png"))

    xml = ui()
    with open(os.path.join(d, "ui_after.xml"), "w", encoding="utf-8") as f:
        f.write(xml)
    t = texts(xml)
    nodes_pre, parents_pre = parse(xml)
    print_xy = None
    # «طباعة» sits at the top of this screen, inside the scrolling column, so it is recorded
    # here, on the untouched screen, and pressed from that point later. Hunting for it after a
    # scroll is how it went missing twice.
    print_xy = None
    for n in nodes_pre:
        if cfg.get("printLabel", "طباعة") in ((n["text"] or "") + " " + (n["content-desc"] or "")):
            if n["clickable"] == "true":
                print_xy = center(n["bounds"])
                break
            up, hops = n["_i"], 0
            while up is not None and nodes_pre[up]["clickable"] != "true" and hops < 3:
                up = parents_pre.get(up)
                hops += 1
            if up is not None:
                print_xy = center(nodes_pre[up]["bounds"])
                break
    # the paper is a Bitmap drawn with Image(): its own words never reach the tree, so the
    # check looks for the image and its size, plus the words he actually reads around it.
    nodes = nodes_pre
    paper = None
    for n in nodes:
        if "ورقة الروشتة" in (n["content-desc"] or n["text"] or ""):
            c = center(n["bounds"])
            m = re.findall(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", n["bounds"] or "")
            if c and m:
                # bounds come back as [left,top][right,bottom]: four numbers in one match
                x1, y1, x2, y2 = (int(v) for v in m[0])
                paper = {"w": x2 - x1, "h": y2 - y1, "class": n["class"]}
    missing = [x for x in cfg.get("screenTexts", []) if not any(x in y for y in t)]
    scrolled = False
    if missing:
        # the نسخ/إغلاق row sits under a full-page paper, and Compose never composes it until
        # the screen is scrolled. Ask again before calling the words absent.
        sh("input", "swipe", str(screen_width() // 2), str(int(screen_height() * 0.81)), str(screen_width() // 2), str(int(screen_height() * 0.38)), "300")
        time.sleep(1.2)
        scrolled = True
        shot(os.path.join(d, "shot_scrolled.png"))
        xml2 = ui()
        with open(os.path.join(d, "ui_after_scroll.xml"), "w", encoding="utf-8") as f:
            f.write(xml2)
        t2 = texts(xml2)
        missing = [x for x in missing if not any(x in y for y in t2)]
        t = t + [x for x in t2 if x not in t]
    nav = nav_bar_top()
    where = []
    nodes_now, _ = parse(ui())
    for want in ("نسخ", "إغلاق", "طباعة"):
        found = None
        for n in nodes_now:
            if want in ((n["text"] or "") + " " + (n["content-desc"] or "")):
                found = center(n["bounds"])
                break
        if not found:
            where.append("%s: not in the tree" % want)
        elif nav is None:
            where.append("%s: at y=%d, nav bar not found" % (want, found[1]))
        else:
            where.append("%s: at y=%d, nav bar starts y=%d, %s"
                         % (want, found[1], nav,
                            "above it" if found[1] < nav else "BEHIND the nav bar"))
    digest(cid, paper=("%dx%d px" % (paper["w"], paper["h"])) if paper else "none",
           scrolled="yes" if scrolled else "no",
           missing=missing, texts=t[:20], controls=where, buttons=button_labels(12))
    rec = {"screen_texts": t[:30], "missing": missing, "paper": paper, "scrolled": scrolled}
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump(rec, f, ensure_ascii=False, indent=1)
    if not paper:
        check(cid, "prescription_screen", "NOT-TESTED",
              "no image node carries «ورقة الروشتة», so the paper itself cannot be observed on this "
              "screen. texts: %s" % " | ".join(t[:8]), d)
    elif paper["w"] < 300 or paper["h"] < 300:
        check(cid, "prescription_screen", "FAIL",
              "the paper renders at %dx%d px, which is not a page" % (paper["w"], paper["h"]), d)
    elif missing:
        check(cid, "prescription_screen", "FAIL",
              "the paper is %dx%d px but the screen is missing: %s%s. texts: %s"
              % (paper["w"], paper["h"], ", ".join(missing),
                 " (after one scroll)" if scrolled else "", " | ".join(t[:8])), d)
    else:
        check(cid, "prescription_screen", "PASS",
              "the paper renders %dx%d px with %s around it"
              % (paper["w"], paper["h"], ", ".join(cfg.get("screenTexts", []))), d)

    # the print stage continues on the screen C19 just judged. It confirms that screen first:
    # the paper node and the print control together. Scrolling down for the bottom row takes the
    # header off screen, so a walk that scrolls back to the top before asking is the honest one.
    def on_paper_screen():
        nodes_here, _ = parse(ui())
        paper_here = any("ورقة الروشتة" in ((n["content-desc"] or "") + (n["text"] or ""))
                         for n in nodes_here)
        return paper_here, find(ui(), cfg.get("printLabel", "طباعة"))

    before_pdf = newest_pdf(cfg)
    paper_here, hits = on_paper_screen()
    if not (paper_here and hits):
        for _ in range(2):
            swipe_down()
            paper_here, hits = on_paper_screen()
            if paper_here and hits:
                break
    if not (paper_here and hits):
        check(cid + "b", "prescription_prints_to_pdf", "NOT-TESTED",
              "the print stage could not confirm it was still on the screen C19 judged: the paper "
              "node is %s and «%s» is %s in the dump. %s On screen now: %s. top activity: %s"
              % ("present" if paper_here else "gone",
                 cfg.get("printLabel", "طباعة"), "present" if hits else "missing",
                 ("The paper is on screen, so the screen is right and the dump is missing a "
                  "control the screenshot shows at the top of it: that is a dump gap, not an "
                  "absence, and it is not scored as one.") if paper_here else "",
                 " | ".join(texts(ui())[:10]) or "nothing", top_activity()[:80]), d)
        return
    # The app can write the PDF itself now: «حفظ PDF» calls RxFile.savePdf and the screen says
    # where the file went (PrescriptionView.kt:150, RxFile.kt:31-45, on 14f16c1). When that
    # control is on the screen it is the honest path — the app owns the write, so the check reads
    # the app's own answer and the file it named, instead of walking a system print sheet whose
    # labels change with the locale. That walk is where api34-arabic spent 245 s and then
    # reported "no PDF file appeared" (51978894758) while the preview sat there with its menu
    # open: the save had never run.
    save_labels = cfg.get("pdfSaveLabels", ["حفظ PDF"])
    if any(find(ui(), lab) for lab in save_labels):
        got, save_why = press(save_labels, max_swipes=1)
        digest(cid + "b", stage="app save", pressed=got or "none", detail=save_why,
               buttons=button_labels(12))
        pdf = None
        for _ in range(12):
            pdf = newest_pdf(cfg)
            if pdf and pdf != before_pdf:
                break
            pdf = None
            time.sleep(1.0)
        shot(os.path.join(d, "shot_app_save.png"))
        said = [x for x in texts(ui()) if "حفظ" in x or "ماحصلش" in x or "PDF" in x][:5]
        if not pdf:
            check(cid + "b", "prescription_prints_to_pdf", "FAIL",
                  "the app's own «%s» was pressed and no new PDF appeared under /sdcard in 12 s. "
                  "The screen says: %s. top activity: %s"
                  % (got or save_labels[0], " | ".join(said) or "none", top_activity()[:90]), d)
            return
        local = os.path.join(d, "prescription.pdf")
        adb("pull", pdf, local)
        if not os.path.isfile(local):
            check(cid + "b", "prescription_prints_to_pdf", "FAIL",
                  "«%s» wrote %s on the device but the file could not be pulled into the evidence "
                  "folder" % (got or save_labels[0], pdf), d)
            return
        body = open(local, "rb").read()
        info = host("pdfinfo '%s' 2>&1" % local)
        m = re.search(r"Pages:\s+(\d+)", info)
        pages = int(m.group(1)) if m else len(re.findall(rb"/Type\s*/Page(?![s])", body))
        with open(os.path.join(d, "pdfinfo.txt"), "w", encoding="utf-8") as f:
            f.write("saved by the app: %s\n%s" % (pdf, info[:1800]))
        if not pages:
            check(cid + "b", "prescription_prints_to_pdf", "FAIL",
                  "«%s» wrote %s (%d bytes) but it does not read as a PDF: pdfinfo said %s"
                  % (got or save_labels[0], pdf, len(body), info.strip()[:200] or "nothing"), d)
            return
        check(cid + "b", "prescription_prints_to_pdf", "PASS",
              "«%s» wrote %s on the device and it reads as %d page(s); the app writes the file "
              "itself, so no print sheet was involved" % (got or save_labels[0], pdf, pages), d)
        return
    # the control was on the untouched screen; press exactly there, without hunting
    if print_xy:
        tap(*print_xy)
        print_hit, print_why = cfg.get("printLabel", "طباعة"), "pressed at the point recorded on the untouched screen (%d,%d)" % print_xy
    else:
        print_hit, print_why = press([cfg.get("printLabel", "طباعة")], max_swipes=1)
    if not print_hit:
        check(cid + "b", "prescription_prints_to_pdf", "NOT-TESTED",
              "the print control could not be pressed: %s" % print_why, d)
        return
    sheet, ms, _ = wait_text_any(cfg.get("sheetTexts", []), 20.0)
    shot(os.path.join(d, "shot_print_sheet.png"))
    top = top_activity()
    with open(os.path.join(d, "print_sheet.txt"), "w", encoding="utf-8") as f:
        f.write("top: %s\nwaited %d ms\n%s" % (top, ms, "\n".join(texts(ui())[:40])))
    digest(cid + "b", stage="print sheet", top=top[:80], waited_ms=ms,
           sheet_texts=texts(ui())[:20], buttons=button_labels(20))
    app_log = [l.strip() for l in sh("logcat", "-d", "-t", "600").splitlines()
               if "RxPrint" in l or "pdf" in l.lower() and "Print" in l]
    digest(cid + "b", app_log=app_log[-6:] or ["no RxPrint line in the last 600 log lines"])
    if not sheet and "printspooler" not in top.lower():
        check(cid + "b", "prescription_prints_to_pdf", "FAIL",
              "tapping «%s» opened no print sheet within 20 s. top activity: %s"
              % (cfg.get("printLabel", "طباعة"), top[:90]), d)
        return
    # A collapsed sheet has no confirm control on it, in any language, so it is opened first.
    opened, open_why = expand_print_sheet(d, "sheet")
    digest(cid + "b", stage="expand", changed=opened, detail=open_why,
           buttons=button_labels(12))

    # the spooler opens on «Select a printer» when the device has none. The destination that
    # writes a file is «Save as PDF», and it has to be chosen before there is a confirm at all.
    sel, sel_why = press(cfg.get("printerLabels", ["Select a printer", "اختار الطابعة"]),
                         max_swipes=1)
    if sel:
        # On ar-EG the printer control opens a DROPDOWN that carries «حفظ بتنسيق PDF» inside it,
        # and a fixed 1.5 s was not enough: the destination press ran before the menu was there,
        # then the save presses hit nothing and the sheet sat open with the menu still showing.
        # So the menu is waited for, and its absence is reported with the sheet's own words.
        dests = cfg.get("pdfDestinationLabels", ["Save as PDF", "حفظ كـ PDF"])
        # القائمة بتفتح متأخرة، والضغط قبل ما السطر يبقى في الشجرة بيقع على لا حاجة —
        # وبعدها السكربت بيقول «مفيش PDF» ويبلع السبب الحقيقي. فبنستنى السطر، بنضغط،
        # وبنشوف القائمة قفلت ولا لأ قبل ما نعتبر الوجهة اتاختارت.
        dest, dest_why, appeared, waited = None, "", False, 0
        for _attempt in range(3):
            appeared, waited, _ = wait_text_any(dests, 20.0 if _attempt == 0 else 6.0)
            if appeared:
                dest, dest_why = press(dests, max_swipes=1)
                if dest:
                    time.sleep(1.2)
                    if not any(find(ui(), lab) for lab in dests):
                        break
                    dest_why = ("the row «%s» was pressed but the menu is still open after "
                                "the tap, so no destination was chosen" % dest)
                    dest = None
                else:
                    # `press` رفض السطر (الـclickable أعلى من مستويين) — بنضغط مركز
                    # العقدة نفسها بإحداثياتها، وبعدها بنشوف القائمة قفلت.
                    _hits, _ = find_scroll(dests[0] if dests else "", max_swipes=1)
                    _hit = None
                    for _lab in dests:
                        _hits, _ = find_scroll(_lab, max_swipes=1)
                        if _hits:
                            _hit = _hits[0]
                            break
                    if _hit:
                        tap(*_hit["tap"])
                        time.sleep(1.5)
                        if not any(find(ui(), lab) for lab in dests):
                            dest = _hit["label"]
                            dest_why = ("tapped the row's own centre at %s after press() refused "
                                        "it" % (_hit["tap"],))
                            break
                    dest_why = dest_why or "the row is in the tree but the press was refused"
            if _attempt < 2:
                time.sleep(1.5)
        shot(os.path.join(d, "shot_printer_list.png"))
        if not appeared:
            note("print: no destination (%s) appeared %d ms after «%s» — the sheet says: %s"
                 % (" | ".join(dests), waited, sel, " | ".join(texts(ui())[:12])[:240]))
        if not dest:
            note("print: no destination chosen — %s" % (dest_why or "the row never became pressable"))

        still_open = []
        if dest:
            time.sleep(2.5)
            digest(cid + "b", stage="after destination", buttons=button_labels(20))
            # «حفظ بتنسيق PDF» بيقفل المنيو وبيوريك زرار الحفظ. منيو بيفضل مفتوح معناه إن
            # الضغطة مامشيتش، والكود كان بيكمّل على زرار الحفظ ويدوس في الهوا، وبعدها يقول
            # «مفيش PDF ظهر» — وده بيقرا كأن التطبيق فشل يكتب الملف. في 51978894758 على
            # ar-EG المنيو فضل مفتوح في اللقطتين (shot_pdf_destination و shot_save_picker)
            # والملف مااتكتبش. السؤال بقى: المنيو قفل ولا لأ؟
            still_open = [lab for lab in dests if any(_norm_label(lab) in _norm_label(x)
                                                      for x in texts(ui()))]
            if still_open:
                again, again_why = press(dests, max_swipes=0)
                time.sleep(2.0)
                still_open = [lab for lab in dests if any(_norm_label(lab) in _norm_label(x)
                                                          for x in texts(ui()))]
                digest(cid + "b", stage="destination retry", got=again or "none",
                       still_open=still_open, detail=again_why)
            if still_open:
                with open(os.path.join(d, "destination_open.txt"), "w", encoding="utf-8") as f:
                    f.write("destination still open: %s\nbuttons:\n%s\ntexts:\n%s\n"
                            % (" | ".join(still_open), "\n".join(button_labels(20)),
                               "\n".join(texts(ui())[:30])))
                shot(os.path.join(d, "shot_destination_still_open.png"))
                check(cid + "b", "prescription_prints_to_pdf", "FAIL",
                      "the print sheet opened and «%s» was pressed, but the destination menu is "
                      "still on screen (%s), so the step that writes the file was never reached. "
                      "The sheet says: %s. top activity: %s"
                      % (dest, " | ".join(still_open), " | ".join(texts(ui())[:14])[:300],
                         top_activity()[:90]), d)
                return
        digest(cid + "b", stage="destination", selected=dest or "none",
               detail=(dest_why if not dest else sel_why))
        time.sleep(2.0)
        shot(os.path.join(d, "shot_pdf_destination.png"))
    elif not any(find(ui(), lab) for lab in cfg.get("saveLabels", ["Save"])):
        # Neither a printer control nor a confirm control matched. Before this branch existed the
        # walk fell through to the confirm step and reported «no confirm control matched», which
        # blames the confirm button for a miss that happened one screen earlier: the ar-EG lane
        # said exactly that while the spooler was still sitting on «اختر طابعة». Name the screen
        # it is actually on, and fail there.
        labels = button_labels(20)
        texts_here = texts(ui())[:20]
        with open(os.path.join(d, "spooler_buttons.txt"), "w", encoding="utf-8") as f:
            f.write("printer miss: %s\nbuttons:\n%s\ntexts:\n%s\n"
                    % (sel_why, "\n".join(labels), "\n".join(texts_here)))
        shot(os.path.join(d, "shot_printer_miss.png"))
        check(cid + "b", "prescription_prints_to_pdf", "FAIL",
              "the print sheet opened, but no printer control matched %s and no confirm control "
              "matched %s either, so the walk never reached the step that writes the file. "
              "Buttons: %s. Texts: %s. top activity: %s"
              % (cfg.get("printerLabels", ["Select a printer"]),
                 cfg.get("saveLabels", ["Save"]),
                 " | ".join(labels[:20]) or "none", " | ".join(texts_here) or "none",
                 top_activity()[:90]), d)
        return
    # save as PDF, then to Downloads. The spooler's confirm control is not labelled «Save» on
    # Android 14, so a miss now prints every button the sheet actually had.
    # «حفظ» is in saveLabels AND inside the destination «حفظ بتنسيق PDF», so the confirm pass
    # matched the destination item again and re-opened the menu instead of saving: the ar-EG lane
    # sat on the sheet with the menu open twelve seconds later and no file. Exclude the control
    # that was already pressed.
    first = tap_first(cfg.get("saveLabels", ["Save"]), wait=3.0, swipes=2,
                      exclude=dest, exclude_any=list(dests) + ["PDF"])
    digest(cid + "b", stage="first tap", got=first or "none", top=top_activity()[:70],
           buttons=button_labels(12))
    shot(os.path.join(d, "shot_save_picker.png"))
    second = tap_first(cfg.get("saveLabels", ["Save"]), wait=3.0, swipes=2,
                       exclude=dest, exclude_any=list(dests) + ["PDF"])
    digest(cid + "b", stage="second tap", got=second or "none", top=top_activity()[:70],
           buttons=button_labels(12))
    time.sleep(3.0)
    shot(os.path.join(d, "shot_after_save.png"))
    if not first or not second:
        labels = button_labels()
        with open(os.path.join(d, "sheet_buttons.txt"), "w", encoding="utf-8") as f:
            f.write("first tap: %s\nsecond tap: %s\nbuttons:\n%s\ntexts on the sheet:\n%s\n"
                    % (first, second, "\n".join(labels), "\n".join(texts(ui())[:40])))
        check(cid + "b", "prescription_prints_to_pdf", "FAIL",
              "the print sheet opened, but no confirm control matched %s. The buttons on the sheet "
              "were: %s. The sheet itself said: %s. top activity: %s"
              % (cfg.get("saveLabels", ["Save"]), " | ".join(labels[:20]) or "none",
                 " | ".join(texts(ui())[:14])[:300], top_activity()[:90]), d)
        return

    pdf = None
    for _ in range(8):
        pdf = newest_pdf(cfg)
        if pdf and pdf.endswith(".pdf") and pdf != before_pdf:
            break
        pdf = None
        time.sleep(1.5)
    if not pdf:
        check(cid + "b", "prescription_prints_to_pdf", "FAIL",
              "the print sheet was completed but no PDF file appeared anywhere under /sdcard "
              "in the 12 s after the save"
              + ((" — the destination step is where it broke: %s" % dest_why) if dest_why else ""), d)
        return
    # a fixed local name: the device's own name once produced a path that was a directory
    local = os.path.join(d, "prescription.pdf")
    adb("pull", pdf, local)
    if not os.path.isfile(local):
        check(cid + "b", "prescription_prints_to_pdf", "FAIL",
              "the PDF at %s could not be pulled into the evidence folder" % pdf, d)
        return
    body = open(local, "rb").read()
    # the print service re-encodes the app's pages into its own PDF, and in a re-encoded file
    # the page objects can live inside compressed object streams where a byte scan cannot see
    # them. pdfinfo reads the page tree itself.
    info = host("pdfinfo '%s' 2>&1" % local)
    m = re.search(r"Pages:\s+(\d+)", info)
    pages = int(m.group(1)) if m else 0
    pw = ph = 0.0
    m = re.search(r"Page size:\s+([\d.]+)\s+x\s+([\d.]+)\s+pts", info)
    if m:
        pw, ph = float(m.group(1)), float(m.group(2))
    if not pages:
        # no poppler, or a file it cannot read: fall back to the byte scan, and say which was used
        pages = len(re.findall(rb"/Type\s*/Page(?![s])", body))
        box = re.search(rb"/MediaBox\s*\[\s*([\d.]+)\s+([\d.]+)\s+([\d.]+)\s+([\d.]+)", body)
        if box and not pw:
            x1, y1, x2, y2 = [float(x) for x in box.groups()]
            pw, ph = x2 - x1, y2 - y1
    with open(os.path.join(d, "pdfinfo.txt"), "w", encoding="utf-8") as f:
        f.write(info[:2000])
    # render page 1 with poppler so a human can look at the page as it will print; if poppler is
    # not there, fall back to the page image embedded in the file
    page1 = os.path.join(d, "page1.jpg")
    rendered = host("pdftoppm -jpeg -r 72 -f 1 -l 1 '%s' '%s' 2>&1"
                    % (local, os.path.join(d, "page1")))
    if not os.path.exists(page1):
        for cand in (os.path.join(d, "page1-1.jpg"), os.path.join(d, "page1-01.jpg"),
                     os.path.join(d, "page1-001.jpg")):
            if os.path.exists(cand):
                os.replace(cand, page1)
                break
    if not os.path.exists(page1):
        streams = []
        for mm in re.finditer(rb"stream\r?\n", body):
            head = body[max(0, mm.start() - 300):mm.start()]
            if b"DCTDecode" not in head:
                continue
            e = body.find(b"endstream", mm.end())
            if e > mm.end():
                streams.append(body[mm.end():e])
        if streams:
            with open(page1, "wb") as f:
                f.write(streams[0])
    page1_size = os.path.getsize(page1) if os.path.exists(page1) else 0
    # the print sheet is 2480x3508 = 0.7069 and A4 is 0.7071; the on-screen letterhead canvas
    # (1409x2047 = 0.688) is the WhatsApp picture and is never printed, so it is not the yardstick
    want = 2480 / 3508.0
    got = (pw / ph) if ph else 0.0
    problems = []
    if not body.startswith(b"%PDF"):
        problems.append("the file does not start with %PDF")
    if pages < 1:
        problems.append("no pages")
    if not page1_size:
        problems.append("page 1 could not be rendered to an image")
    elif page1_size < 5000:
        problems.append("page 1 renders to %d bytes, which is a blank page" % page1_size)
    if not pw or not ph:
        problems.append("the page size could not be read")
    elif abs(got - want) / want > 0.015:
        size_name = ""
        if abs(pw - 612) < 3 and abs(ph - 792) < 3:
            size_name = " (US Letter)"
        elif abs(pw - 595) < 3 and abs(ph - 842) < 3:
            size_name = " (A4)"
        problems.append("the page is %.0fx%.0f pt%s, aspect %.4f, while the print sheet is "
                        "2480x3508, aspect %.4f: the page is not the sheet's proportions"
                        % (pw, ph, size_name, got, want))
    with open(os.path.join(d, "pdf.json"), "w", encoding="utf-8") as f:
        json.dump({"device_path": pdf, "bytes": len(body), "pages": pages,
                   "page_size_pt": [pw, ph], "page1_bytes": page1_size,
                   "wanted_aspect": want, "got_aspect": got, "problems": problems},
                  f, ensure_ascii=False, indent=1)
    if problems:
        check(cid + "b", "prescription_prints_to_pdf", "FAIL",
              "%s: %d page(s), %d bytes: %s"
              % (pdf, pages, len(body), "; ".join(problems)), d)
    else:
        check(cid + "b", "prescription_prints_to_pdf", "PASS",
              "found: %s, %d page(s), %.2fx%.2f pt (A4 is 595.28x841.89), page 1 rendered to a "
              "%d byte image with ink on it; saved as page1.jpg"
              % (pdf, pages, pw, ph, page1_size), d)


# ---------------------------------------------------------------- money

def open_nav(path, d, tag):
    """Follow a navigation path and prove each step moved the screen.

    On API 30 the nav bar is drawn but its items come back at zero size, and a tap placed by
    eye landed on the Home content instead: the money lane then read «no line on the screen
    carries رصيد» while its own screenshot showed Home. A step that changes nothing is a
    refusal here, with the screen's own text, not a silent success.
    """
    for label in path:
        hits, _ = find_scroll(label)
        if not hits:
            shot(os.path.join(d, "shot_%s_missing_%s.png" % (tag, label[:6])))
            return False
        before = screen_key()
        tapped = False
        hits = tappable(hits)
        if not hits:
            shot(os.path.join(d, "shot_%s_no_tappable.png" % tag))
            return False
        h = max(hits, key=lambda h: h["tap"][1])
        # A synthetic nav item is placed by arithmetic, not by the tree, so its exact y is an
        # estimate: on API 30 the tap at the estimated centre landed on the Home content and
        # nothing happened. It tries a small vertical sweep around the estimate — still
        # requiring the screen to change before it believes the tab opened.
        hh = screen_height()
        offsets = ((0, -int(hh * 0.02), int(hh * 0.02), -int(hh * 0.04), int(hh * 0.04))
                   if h.get("_synthetic_nav") else (0,))
        # الكيبورد المفتوح بيغطي الشريط: الضغطة بتروح على الكيبورد والشاشة مبتتغيرش.
        # press() بيقفل الكيبورد قبل أي ضغطة، والتاب لازم يعمل زيه.
        ime_before = ime_shown()
        if ime_before:
            close_ime()
            time.sleep(0.6)
        for attempt in range(1, 2 + len(offsets)):
            dy = offsets[(attempt - 1) % len(offsets)]
            tap(h["tap"][0], h["tap"][1] + dy)
            time.sleep(2.0)
            if screen_key() != before:
                tapped = True
                break
            if ime_shown():
                close_ime()
            hits, _ = find_scroll(label)
            if not hits:
                break
        if not tapped:
            shot(os.path.join(d, "shot_%s_stuck_%s.png" % (tag, label[:6])))
            # المكان اللي اتضرب فيه مكتوب: المرة الجاية نقدر نحطه على الاسكرين شوت
            # ونشوف هو وقع فوق الشريط ولا تحته، بدل ما نخمّن تاني.
            note("nav: tapping «%s» at (%d,%d) changed nothing (keyboard was up before the tap: %s) — on screen: %s"
                 % (label, h["tap"][0], h["tap"][1], "yes" if ime_before else "no",
                    " | ".join(texts(ui())[:8])[:200]))
            return False
    return True


def field_text(tag):
    """What a field tagged with this resource id actually contains now."""
    nodes, _ = parse(ui())
    for n in nodes:
        if (n["resource-id"] or "").endswith(tag):
            return (n["text"] or "").strip()
    return None


LAST_PRESS = {"swipes": 0}


def press(labels, max_swipes=1, above=None, exclude=None, exclude_any=None):
    """Press a control, or refuse and say what was there.

    A press may never become a text input. The node has to be a pressable control: its own
    clickable attribute, or a clickable ancestor at most two hops up that is not an input
    field, and its centre has to be clear of the keyboard panel. Anything else is a refusal
    with the node's own attributes, because a press that quietly types corrupts the state the
    next check reads.
    """
    # The keyboard goes first, before the tree is read. A save row sits above the keyboard while
    # it is up and drops back down when it closes, so a coordinate read before the dismissal
    # lands on whatever was under the button — the visit form's save tap ended up back in the
    # discount field exactly that way. Read after, tap after.
    if ime_shown():
        close_ime()
    before_key = screen_key()
    seen = []
    LAST_PRESS["swipes"] = 0
    # شجرة فاضية مش «مفيش زرار»: C21d قال «what was there: nothing» والشجرة المحفوظة في
    # verdict.json نفسه فيها «حفظ» — يعني القراءة نفسها كانت فاضية في اللحظة دي. بنعيد
    # القراءة قبل ما نسمّي غياب الزرار، وبنكتب إن ده حصل.
    for _try in range(3):
        # `ui()` بترجّع نص الـXML مش شجرة — أول نسخة من السطر ده كتبت `.findall` عليه،
        # فكل `press()` انفجرت بـ`'str' object has no attribute 'findall'` وسقّطت C19b وC20
        # وC21 كـ«driver exception» في رن #212. العدّ من النص مباشرة.
        _xml = ui()
        _n = _xml.count("<node") if isinstance(_xml, str) else len(_xml.findall(".//node"))
        if _n > 1:
            break
        print("UI-EMPTY-RETRY press(%s) try=%d nodes=%d" % (labels, _try + 1, _n), flush=True)
        time.sleep(1.2)
    for lab in labels:
        hits, used = find_scroll(lab, max_swipes=max_swipes)
        LAST_PRESS["swipes"] = max(LAST_PRESS["swipes"], used)
        for h in hits:
            if _is_excluded(h["label"], exclude, exclude_any):
                continue
            cls = h.get("class") or "?"
            seen.append("«%s»<%s> hops=%s" % (h["label"], cls, h.get("hops")))
            if "edittext" in cls.lower() or "textfield" in cls.lower():
                continue
            hops = h.get("hops") or 0
            if hops > 2:
                # a list row's label sits several levels under the container that handles the
                # touch. That is still a press if the container is a row rather than the page:
                # its area is what separates "this row" from "everything".
                m = re.search(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", h["bounds"] or "")
                if not m:
                    continue
                bw = int(m.group(3)) - int(m.group(1))
                bh = int(m.group(4)) - int(m.group(2))
                full = screen_width() * screen_height()
                if bw * bh > 0.35 * full:
                    continue
            cy = (h["tap"] or (0, 0))[1]
            if above is not None and cy >= above:
                continue
            # a keyboard that the dump cannot see still eats the tap: clear it, then re-read
            if ime_shown():
                close_ime()
            tap(*h["tap"], why="press «%s»" % lab)
            time.sleep(0.6)
            # What the tap did, not just where it went: without this a check cannot tell "the
            # app refused" from "the press never landed", which is exactly the question C20g
            # left open.
            moved = screen_key() != before_key
            return lab, ("«%s»<%s> hops=%s at (%d,%d) keyboard_up=%s screen_changed=%s"
                         % (h["label"], cls, h.get("hops"), h["tap"][0], h["tap"][1],
                            ime_shown(), "yes" if moved else "no"))
    return None, "no pressable control among %s; what was there: %s" % (
        labels, " | ".join(seen[:6]) or "nothing")


def foreground_package():
    """Which package owns the window on top. «Is the app still there» has to be asked of the
    window manager, not guessed from the app's own labels: after a BACK on the root screen the
    launcher is on screen and every app label is simply absent, which reads exactly like a
    screen the app failed to reach.
    """
    out = sh("dumpsys", "window")
    m = re.search(r"mCurrentFocus=Window\{[^}]*?\s([\w\.]+)/", out)
    if not m:
        m = re.search(r"mFocusedApp=.*?\s([\w\.]+)/", out)
    return m.group(1) if m else ""


def app_is_on_screen(fg, tree, cfg):
    """هل التطبيق على الشاشة؟ بترجّع (bool, الدليل).

    `foreground_package` بتقرا `mCurrentFocus` من مدير النوافذ، والقراية دي بتغلط في
    لحظة واحدة معروفة: بعد ما شاشة القفل تتفتح. على api34-pixel5 (رن 52613349892)
    فتح التطبيق فعلًا — الكادر بيوري درج التطبيق فوق «المرضى» — و`dumpsys window`
    رجّع اللانشر، لأن حوار البصمة («Tap to cancel authentication») لسه بيقفل وبياخد
    التركيز في اللحظة دي. C28 و C29b الاتنين وقعوا في نفس الفخ في نفس الرن.

    الشجرة أقوى من `mCurrentFocus` هنا: دي نصوص التطبيق اللي هو بيرسمها دلوقتي.
    تاب البار (٣ على الأقل) أو درج التطبيق على الشاشة = التطبيق على الشاشة.
    """
    if fg and PKG in fg:
        return True, "the window manager"
    spec = CFG.get("bottomNavSpec") or []
    bar = [x.strip() for x in tree if x.strip() in spec]
    if len(bar) >= 3:
        return True, "the bottom bar on screen (%s)" % ", ".join(bar[:5])
    marks = [m for m in (cfg.get("drawerMarker"), cfg.get("lockButton")) if m]
    for m in marks:
        if any(m in x for x in tree):
            return True, "the app's own «%s» on screen" % m
    return False, ""


def ime_top():
    """The y where the keyboard panel starts, or None when no panel is up.

    uiautomator lists a button that is underneath the keyboard, so "found in the tree" is not
    the same as "tappable": a tap at its centre lands on Gboard. That is what pressed «احفظ»
    once while the clipboard panel was covering the dialog.
    """
    nodes, _ = parse(ui())
    tops = []
    for n in nodes:
        rid = (n["resource-id"] or "").lower()
        cls = (n["class"] or "").lower()
        if "inputmethod" in rid or "keyboard" in rid or "keyboard" in cls:
            m = re.search(r"\[\d+,(\d+)\]", n["bounds"] or "")
            if m:
                tops.append(int(m.group(1)))
    return min(tops) if tops else None


def ime_shown():
    """Is a keyboard up? Asked of the input-method service, not of the UI dump.

    uiautomator dumps the app's window, and the keyboard is a separate window, so on Android 11
    and later the panel is usually not in the tree at all — `ime_top()` returned None while the
    emoji keyboard covered «احفظ» on the pixel5 screenshot, and the driver then skipped its own
    dismissal. The input-method service knows: mInputShown is true whenever a panel is up.
    """
    out = sh("dumpsys", "input_method")
    m = re.search(r"mInputShown\s*=\s*(true|false)", out)
    if m:
        return m.group(1) == "true"
    # an older dumpsys prints "mInputShown: true" or a window line; fall back to the tree
    return ime_top() is not None


def close_ime():
    """Put the keyboard away, and say whether it actually went.

    uiautomator still lists controls that sit underneath the keyboard, so a press aimed at one
    of them types a letter instead. Two devices typed two different letters into the same amount
    field — «50o» on API 29, «50k» on the small screen — which is a keyboard at that coordinate,
    not the app refusing a number. Returns True when no panel is left.
    """
    if not ime_shown():
        return True
    sh("input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.2)
    if not ime_shown():
        return True
    # one back press can be eaten by the emoji panel's own layer; a second one closes it
    sh("input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.0)
    return not ime_shown()


def nav_bar_top():
    """The y where the system navigation bar starts, so a control can be called visible or
    hidden behind it instead of guessed at."""
    nodes, _ = parse(ui())
    for n in nodes:
        if "navigationbar" in ((n["resource-id"] or "") + (n["content-desc"] or "")).lower():
            m = re.search(r"\[\d+,(\d+)\]", n["bounds"] or "")
            if m:
                return int(m.group(1))
    return None


def field_by_id(tag):
    """The input the app itself named. Present only once the screen carries a test tag
    exposed as a resource id, which is the stable way to find a field."""
    if not tag:
        return None
    nodes, _ = parse(ui())
    for n in nodes:
        if n["resource-id"] and n["resource-id"].endswith(tag):
            c = center(n["bounds"])
            if c:
                return c
    return None


def field_below(label):
    """The input a label belongs to: the EditText closest below it."""
    nodes, _ = parse(ui())
    lab = [n for n in nodes if label in ((n["text"] or "") + (n["content-desc"] or ""))]
    edits = [n for n in nodes if "EditText" in n["class"]]
    if not lab or not edits:
        return None
    ly = center(lab[0]["bounds"])
    if not ly:
        return None
    below = [e for e in edits if (center(e["bounds"]) or (0, -10 ** 6))[1] >= ly[1] - 40]
    pick = min(below, key=lambda e: abs((center(e["bounds"]) or (0, 0))[1] - ly[1])) if below else edits[0]
    return center(pick["bounds"])


AR_DIGITS = str.maketrans("٠١٢٣٤٥٦٧٨٩۰۱۲۳۴۵۶۷۸۹", "01234567890123456789")


def patient_balance(name, d, tag):
    """Open the patient file and read the balance the screen shows. Returns a float or None.

    The screen prints the balance the way the old app does — «الرصيد: عليه ٢٠٠ ج.م» when he
    owes, «الرصيد: له ٢٠٠ ج.م» when he is in credit — and it prints Arabic-Indic digits. A
    reader that only took a bare ASCII number after the colon went quiet on every money check
    instead of saying it could not read the line, which is worse than a failure: ten NOT-TESTED
    rows look like the app was never measured. So this accepts the two words and both digit
    sets, and the caller now fails loudly when it comes back with nothing.
    """
    ensure_home()
    if not open_nav([CFG["bottomNavSpec"][2]], d, tag):   # المرضى
        return None
    hits, _ = find_scroll(name)
    if not hits:
        return None
    tap(*hits[0]["tap"])
    # **مش نوم ثابت**: الملف بيفتح بعد الدوسة، والقراية من شاشة الليستة بترجّع None.
    # على api34-small وapi34-small-card رجعت None مرتين في نفس الرن، وفي محاولة تانية على
    # نفس الجهاز قرأت «200 ج.م» — يعني الأداة سألت قبل ما الشاشة تفتح (52986411040).
    # فبنسأل: «ملف المريض» ظهر؟ ولو ما ظهرش، دوسة تانية واحدة بعد مهلة.
    arrived, waited, _ = wait_text(["ملف المريض"], 6.0)
    if not arrived:
        print("BALANCE-ARRIVE missing after %dms — tapping «%s» once more" % (waited, name),
              flush=True)
        again, _s2 = find_scroll(name)
        if again:
            tap(*again[0]["tap"])
            arrived, waited, _ = wait_text(["ملف المريض"], 6.0)
    print("BALANCE-ARRIVE ok=%s waited=%dms" % (arrived, waited), flush=True)
    time.sleep(0.8)
    shot(os.path.join(d, "shot_balance_%s.png" % tag))

    def _parse(lines):
        for line in lines:
            norm = line.translate(AR_DIGITS)
            m = re.search(r"الرصيد\s*:?\s*(عليه|له)?\s*([\d,]+(?:\.\d+)?)", norm)
            if m:
                val = float(m.group(2).replace(",", ""))
                print("BALANCE-LABEL read=«%s» value=%s" % (line.strip()[:60], m.group(2)),
                      flush=True)
                return -val if m.group(1) == "له" else val
        # الملف بعد إعادة الشكل بيعرض الرصيد في مربع «المتبقي عليه» / «رصيد له» / «مسدد»،
        # والقيمة سطر لوحدها تحته — مش سطر «الرصيد: عليه ٢٠٠ ج.م» زي الأول.
        for i, line in enumerate(lines):
            norm = line.translate(AR_DIGITS)
            # التطبيق بيكتب الرصيد في كارت «إجمالي المبلغ على المريض» والقيمة سطر تحته —
            # مش «الرصيد: عليه ٢٠٠ ج.م» زي النسخة القديمة. القارئ فضل يدوّر على القديم،
            # فـC20a قال «الرصيد مش مقروء» والرقم 200 ج.م على الشاشة (#211).
            if "إجمالي المبلغ على المريض" in norm or "اجمالي المبلغ على المريض" in norm:
                for nxt in lines[i:i + 4]:
                    m2 = re.search(r"([\d,]+(?:\.\d+)?)\s*ج", nxt.translate(AR_DIGITS))
                    if m2:
                        print("BALANCE-LABEL read=«%s» value=%s line=«%s»"
                              % (line.strip()[:60], m2.group(1), nxt.strip()[:40]), flush=True)
                        return float(m2.group(1).replace(",", ""))
            if "مسدد" == norm.strip() and "القديم كله متسدد" not in norm:
                print("BALANCE-LABEL read=«%s» value=0 (settled)" % line.strip()[:60], flush=True)
                return 0.0
            if "المتبقي عليه" in norm or "رصيد له" in norm:
                sign = -1.0 if "رصيد له" else 1.0
                for nxt in lines[i:i + 4]:
                    m2 = re.search(r"([\d,]+(?:\.\d+)?)\s*ج", nxt.translate(AR_DIGITS))
                    if m2:
                        print("BALANCE-LABEL read=«%s» value=%s line=«%s»"
                              % (line.strip()[:60], m2.group(1), nxt.strip()[:40]), flush=True)
                        return sign * float(m2.group(1).replace(",", ""))
        return None

    lines = texts(ui())
    val = _parse(lines)
    if val is not None:
        return val

    # مربع الرصيد بيقعد تحت الطية على ٣٨٤×٦٤٠: ملف المريض فيه هيدر واسم ومربعات فلوس
    # وكشف حساب، والقراءة كانت من أول شاشة بس، فالفحص قال «مش قادر أقرا الرصيد» على
    # api34-small والتطبيق سليم. فحص مش قادر يقرا مش دليل على عيب. نفس اللي اتعمل في
    # C24 وC21e: نمشي الصفحة قبل ما نحكم، وعدد السحبات يتكتب في السجل.
    seen = list(lines)
    for i in range(1, 4):
        swipe_up()
        seen.extend(texts(ui()))
        val = _parse(seen)
        if val is not None:
            print("BALANCE read on «%s» after %d swipe(s)" % (name, i), flush=True)
            shot(os.path.join(d, "shot_balance_%s_scrolled.png" % tag))
            return val

    near = [l for l in seen if "رصيد" in l][:3]
    print("BALANCE unreadable on «%s» after 3 swipe(s): %s"
          % (name, " | ".join(near) if near else "no line on the screen carries «رصيد»"), flush=True)
    return None


def method_rows(cfg, max_swipes=3):
    """Rows on the payments list that carry the chosen method. Never called while a dialog
    is open: a chip inside the dialog reads exactly like a row and once did.

    The count walks the list. Counting one viewport read 0 -> 0 on the small lane while the
    verdict's own texts showed the payment on the screen: the row had been added below the
    fold, and check f forty lines below already swiped for exactly that reason. Returns
    (rows, swipes).
    """
    return rows_below_fold(lambda x: cfg["method"] in x, max_swipes)


def fill_payment_dialog(cfg, name, amount, d, tag):
    """Open the dialog and fill it. Returns (submit_label_pressed or None, note).

    Every write is read back before the next step, and the submit is a press that can refuse:
    the run before this one pressed something that turned out to be the amount field, and every
    money verdict downstream inherited that.
    """
    hits, _ = find_scroll(cfg["newPayment"])
    if not hits:
        return None, "no «%s» control on the payments screen" % cfg["newPayment"]
    tap(*hits[0]["tap"])
    time.sleep(2.0)
    shot(os.path.join(d, "shot_%s_dialog.png" % tag))

    # the patient: focus the field and take the row the app offers. adb cannot type Arabic, so
    # the name is never typed into a field that would then hold nothing.
    patient_tag = cfg.get("patientTag", "payment_patient")
    patient_state = "no patient field in the dialog"
    pf = field_by_id(patient_tag)
    if pf:
        tap(*pf)
        time.sleep(1.5)
        shot(os.path.join(d, "shot_%s_patient.png" % tag))
        row, why = press([name], max_swipes=2)
        if not row and cfg.get("patientPhone"):
            # The dialog is a search box now: nothing is listed until something is typed, and
            # adb cannot type Arabic. The phone is digits, so it is typed and the row the search
            # returns is pressed by the patient's name.
            sh("input", "text", cfg["patientPhone"])
            time.sleep(1.8)
            shot(os.path.join(d, "shot_%s_patient_search.png" % tag))
            row, why = press([name], max_swipes=2)
        if not row:
            # الاقتراح في الشجرة و`press` رفضه: الـclickable أعلى من مستويين. بنضغط
            # مركز العقدة نفسها — نفس اللي بيحصل لما حد بيلمس الشجرة بإصبعه.
            hits, _ = find_scroll(name, max_swipes=1)
            if hits:
                tap(*hits[0]["tap"])
                time.sleep(1.5)
                row = name
                why = "tapped the row's own centre at %s after press() refused it" % (
                    hits[0]["tap"],)
        if row:
            patient_state = "patient «%s» picked from the list the field offers (%s)" % (name, why)
        else:
            patient_state = ("patient NOT picked: focusing the patient field offered no «%s» "
                             "(%s); adb cannot type Arabic, so nothing was typed"
                             % (name, why))

    # the amount: typed into the field the app tagged, then read back
    amount_tag = cfg.get("amountTag", "payment_amount")
    at = field_by_id(amount_tag)
    if not at:
        return None, "no field tagged %s in the dialog, so the amount could not be entered" % amount_tag
    tap(*at)
    time.sleep(0.4)
    sh("input", "text", str(amount))
    time.sleep(0.6)
    got = field_text(amount_tag)
    digits = "".join(ch for ch in (got or "") if ch.isdigit() or ch == ".")
    try:
        same = abs(float(digits or "nan") - float(amount)) < 0.001
    except ValueError:
        same = False
    if not same:
        return None, ("the amount field reads «%s» after typing «%s», so the form was not filled"
                      % (got, amount))
    amount_note = "amount field «%s» read back from %s" % (got, amount_tag)

    # The keyboard goes away before the next press. A tap meant for a chip that sits under the
    # keyboard types a letter into whatever field still has focus, and the app then refuses a
    # payment of zero for a reason that looks like the app's.
    close_ime()

    # the method chip
    method_hit, method_why = press([cfg["method"]], max_swipes=2)
    method_note = ("method «%s» pressed (%s)" % (cfg["method"], method_why) if method_hit
                   else "method «%s» NOT pressed: %s" % (cfg["method"], method_why))
    shot(os.path.join(d, "shot_%s_filled.png" % tag))

    # the amount is read once more after that press: a keystroke that reached it is named here,
    # instead of surfacing later as a save that never closed the dialog
    again = field_text(amount_tag)
    digits_of = lambda v: "".join(ch for ch in (v or "") if ch.isdigit() or ch == ".")
    if again is not None and digits_of(again) != digits_of(got):
        return None, ("the amount field read «%s» after typing and «%s» after the method press, "
                      "so a keystroke landed in it and the form was not filled" % (got, again))

    # the keyboard panel covers the save button while the tree still lists it, so it goes away
    # first and the button is only pressed if its centre is above whatever is left
    close_ime()
    panel = ime_top()
    if panel is not None:
        sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.0)
        panel = ime_top()
    ime_note = ("no keyboard panel up" if panel is None
                else "a keyboard panel is STILL up from y=%d" % panel)
    shot(os.path.join(d, "shot_%s_nopanel.png" % tag))

    pressed, why = press(cfg.get("submitLabels", [cfg["submit"]]), max_swipes=1, above=panel)
    time.sleep(4.0)
    if not pressed:
        return None, "the save was not pressed: %s; %s; %s; %s" % (why, amount_note,
                                                                  patient_state, ime_note)
    return pressed, "%s; %s; %s; %s; %s" % (why, amount_note, patient_state, method_note, ime_note)


def run_money():
    """Record a non-cash payment, but only judge what it can see.

    The chain is explicit: the save control was pressed, the dialog closed, the row count
    went up by exactly one. Nothing downstream runs on a state that was not verified, which
    is how a dialog chip once passed as a row and a balance that never moved passed as
    restored.
    """
    cfg = CFG.get("money") or {}
    cid = cfg.get("id", "C20")
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    name, method, amount = cfg.get("patient"), cfg.get("method"), float(cfg.get("amount", "0"))
    ids = {k: cid + k for k in "abcdefgh"}
    names = {"a": "save_tap_pressed", "b": "dialog_closed", "c": "row_added_once",
             "d": "balance_moved_by_amount", "e": "row_reads_acked",
             "f": "shows_in_accounts_today", "g": "delete_restores_balance",
             "h": "zero_amount_refused"}

    def stop_at(k, detail):
        check(ids[k], names[k], "FAIL", detail, d)
        for later in "abcdefgh"[("abcdefgh".index(k) + 1):]:
            check(ids[later], names[later], "NOT-TESTED",
                  "stopped at %s: %s" % (names[k], detail), d)

    before = patient_balance(name, d, "before")
    if before is None:
        # Loud on purpose: an instrument that cannot read the number has not measured the money
        # path, and saying NOT-TESTED eight times reads like the app was never the problem.
        check(ids["a"], names["a"], "FAIL",
              "the balance line on «%s» could not be read, so the money path cannot be measured"
              % name, d)
        for k in "bcdefgh":
            check(ids[k], names[k], "NOT-TESTED",
                  "stopped at %s: the balance line could not be read" % names["a"], d)
        return

    ensure_home()
    if not open_nav(cfg["navPayments"], d, "payments"):
        for k in "abcdefgh":
            check(ids[k], names[k], "NOT-TESTED", "the payments screen could not be reached", d)
        return
    save_tree(os.path.join(d, "ui_rows_before.xml"))
    rows_before_walk, before_swipes = method_rows(cfg)
    before_rows = len(rows_before_walk)
    shot(os.path.join(d, "shot_before.png"))
    # the record exists from the first moment the chain has anything to say, so a stop at a
    # precondition still leaves a verdict.json behind instead of a folder C15 calls incomplete
    def rec(extra=None):
        payload = {"patient": name, "method": method, "amount": amount,
                   "before_balance": before, "rows_before": before_rows,
                   "texts": texts(ui())[:40]}
        if extra:
            payload.update(extra)
        with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
            json.dump(payload, f, ensure_ascii=False, indent=1)

    rec()

    pressed, note = fill_payment_dialog(cfg, name, cfg["amount"], d, "record")
    shot(os.path.join(d, "shot_450ms.png"))
    if not pressed:
        stop_at("a", "no save control was found among %s" % cfg.get("submitLabels"))
        return
    if "patient NOT picked" in note:
        # الدفعة مابيتسجّلش من غير مريض. قبل كده الفحص كان PASS على الضغطة، والتطبيق
        # كان بيرفض يحفظ، وC20b هو اللي بياخد الأحمر — يعني شرط مسبق مكسور متغطي
        # بأخضر. بقى FAIL بسبب مكتوب، والباقي NOT-TESTED.
        stop_at("a", "«%s» was pressed but no patient was picked, so no payment could be "
                     "recorded: %s" % (pressed, note))
        return
    check(ids["a"], names["a"], "PASS", "pressed «%s»; %s" % (pressed, note), d)

    # the dialog's signature is its own amount field, not the word on the button: a receipt
    # screen that keeps a chip with «احفظ» is not an open dialog.
    if field_by_id(cfg.get("amountTag")) is not None:
        shot(os.path.join(d, "shot_after.png"))
        with open(os.path.join(d, "ui_after_save.xml"), "w", encoding="utf-8") as f:
            f.write(ui())
        says = " | ".join(texts(ui())[:12])[:400]
        stop_at("b", "the dialog's amount field is still on screen after «%s», so the dialog never "
                     "closed and nothing can be said about the save. The dialog says: %s"
                     % (pressed, says or "nothing"))
        return
    check(ids["b"], names["b"], "PASS", "the dialog closed after «%s»" % pressed, d)

    save_tree(os.path.join(d, "ui_rows_after.xml"))
    rows_after_walk, after_swipes = method_rows(cfg)
    after_rows = len(rows_after_walk)
    shot(os.path.join(d, "shot_after.png"))
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump({"before_balance": before, "amount": amount, "submit": pressed,
                   "rows_before": before_rows, "rows_after": after_rows,
                   "row_count_swipes_before": before_swipes,
                   "row_count_swipes_after": after_swipes,
                   "rows_absent_after_walk": after_rows != before_rows + 1,
                   "texts": texts(ui())[:40]}, f, ensure_ascii=False, indent=1)
    walked = before_swipes or after_swipes
    if after_rows != before_rows + 1:
        stop_at("c", "rows carrying «%s» went %d -> %d, counted over the whole list (%d swipe(s)): "
                     "the row is not on the page after the walk either"
                % (method, before_rows, after_rows, walked))
        return
    check(ids["c"], names["c"], "PASS",
          "rows carrying «%s» went %d -> %d%s"
          % (method, before_rows, after_rows,
             (" after walking the list (%d swipe(s))" % walked) if walked else " on the first screen"), d)

    mid = patient_balance(name, d, "after")
    # The balance is signed the way the app prints it: «عليه 200» is -200, «له 200» is +200. A
    # payment always moves the printed number toward credit, so the move is mid - before. The
    # old `before - mid` expected the opposite sign and called a correct 200 -> 150 a red on all
    # nine lanes (51972735253): frames show «المتبقي عليه 200» before and «150» after.
    moved = None if mid is None else round(mid - before, 2)
    # patient_balance بيرجّع الرقم اللي على المريض موجبًا («إجمالي المبلغ على المريض: 200»
    # و«عليه 200» الاتنين +200). الدفعة بتخفّضه، فالحركة المتوقّعة -amount. الإشارة مكتوبة
    # صريحة عشان دفعة حرّكت الرصيد في الاتجاه الغلط (فوق، أو مامشيتش) تفضل حمرا.
    expected = -amount
    if mid is None:
        check(ids["d"], names["d"], "FAIL", "the balance could not be read after the save", d)
    else:
        check(ids["d"], names["d"],
              "PASS" if abs(moved - expected) < 0.01 else "FAIL",
              "balance %s -> %s, moved %s, expected %s (a payment against a debt lowers it), "
              "recorded %s" % (before, mid, moved, expected, amount), d)

    # The snackbar is transient: it was on screen at the save (shot_after.png on
    # api34-small-bigfont reads «اتحفظ على الجهاز — مستني يتبعت للسحابة») and gone by the time the
    # driver navigated back to the payments screen, which is how C20e read «no row reads اتحفظ»
    # on two lanes. Read the ack where it is said, and keep the later screen as a fallback.
    # The read is polled, not taken once: the row is written asynchronously, so a single frame
    # after the tap says nothing about whether it will appear. How long the wait took is in the
    # detail, because «found on the first frame» and «found after 3 s» are different evidence.
    acked, ms, t = poll_until(lambda: texts(ui()), [cfg["ackedWord"]], timeout=6.0)
    where = "at the save, after %d ms" % ms
    if not acked:
        ensure_home()
        open_nav(cfg["navPayments"], d, "payments_ack")
        acked, ms, t = poll_until(lambda: texts(ui()), [cfg["ackedWord"]], timeout=6.0)
        where = "on the payments screen, after %d ms" % ms
    check(ids["e"], names["e"],
          "PASS" if acked else "FAIL",
          ("the row reads «%s» (%s)" % (cfg["ackedWord"], where)) if acked
          else "no row reads «%s» in 6 s at the save or on the payments screen; state words on screen: %s"
               % (cfg["ackedWord"], " | ".join([x for x in t if "حفظ" in x or "تبعت" in x][:4]) or "none"), d)

    # «مدفوعات النهاردة» في الصفحة وضع من أوضاع الحسابات، مش كارت في الشاشة الافتراضية —
    # فالسؤال بقى على شاشة المدفوعات: الدفعة اللي اتسجلت بتظهر في فلوس النهاردة هناك؟
    # الفحص بيدوّر على سطر واحد فيه الاسم والطريقة والمبلغ، مش على المبلغ في أي مكان في
    # الشاشة: «50» موجودة جوّه «500» في إجمالي الشهر، والمطابقة الجزئية كانت هتنجح غلط.
    def payment_row(t):
        """الصف بيتقرا من عقده كلها حوالين الاسم، مش بعقدة واحدة فيها التلاتة.

        الصف في التطبيق: الاسم على اليمين، المبلغ على الشمال كعقدتين («50» و«ج.م»)،
        والوسيلة في سطر نص طويل — وترتيبهم في الشجرة مش ترتيب القراءة. النافذة ست عقد
        بترتيب الشجرة كانت بتفوّت المبلغ، فـC20f قال «مفيش صف» والصف مرسوم (الصورة).
        الرقم بيتطابق بحدود رقمية: «50» مش جوّه «500» في إجمالي الشهر.
        """
        amt = str(cfg["amount"]).strip()
        if amt.endswith(".0"):
            amt = amt[:-2]
        amount_re = re.compile(r"(?<![\d.,])" + re.escape(amt) + r"(?![\d.,])")
        for i, x in enumerate(t):
            if name not in x:
                continue
            window = t[max(0, i - 8):i + 9]
            joined = " | ".join(window)
            if cfg["method"] in joined and amount_re.search(joined):
                return True, window
        return False, []

    ensure_home()
    if not open_nav(cfg["navPayments"], d, "payments_today"):
        check(ids["f"], names["f"], "FAIL", "the payments screen could not be reached", d)
        return
    pays = texts(ui())
    shot(os.path.join(d, "shot_payments_today.png"))
    found, row = payment_row(pays)
    if not found:
        # السطر ممكن يكون تحت الشاشة، وCompose مابيرسمش غير اللي على الشاشة
        swipe_up()
        time.sleep(1.0)
        pays = texts(ui())
        shot(os.path.join(d, "shot_payments_today_scrolled.png"))
        found, row = payment_row(pays)
    check(ids["f"], names["f"], "PASS" if found else "FAIL",
          ("the payments screen lists a row with %s, %s and %s" % (name, cfg["method"], cfg["amount"]))
          if found
          else "no row on the payments screen carries %s with %s and %s; the screen says: %s"
               % (name, cfg["method"], cfg["amount"], " | ".join(pays[:20]) or "nothing"), d)

    ensure_home()
    open_nav(cfg["navPayments"], d, "payments_delete")
    rows_now_walk, _ = method_rows(cfg)
    rows_now = len(rows_now_walk)
    hits, _ = find_scroll(cfg["deleteRow"])
    if not hits:
        # the row only draws its delete control when the signed-in identity carries the
        # permission (PaymentsScreen.kt:161), so its absence is a fact about the identity
        shot(os.path.join(d, "shot_no_delete_control.png"))
        check(ids["g"], names["g"], "NOT-TESTED",
              "no «%s» control on the payment row: the app only draws it when the signed-in "
              "identity carries the delete permission, so the delete path cannot be measured "
              "with this identity. On screen: %s"
              % (cfg["deleteRow"], " | ".join(texts(ui())[:10]) or "nothing"), d)
        ensure_home()
        open_nav(cfg["navPayments"], d, "payments_zero")
        zero_before = len(method_rows(cfg))
        pressed, note = fill_payment_dialog(cfg, name, "0", d, "zero")
        if not pressed:
            check(ids["h"], names["h"], "NOT-TESTED",
                  "no save control was found for the zero pass: %s" % note, d)
            return
        zero_texts = texts(ui())
        said = any(k in " ".join(zero_texts) for k in ("أكبر من صفر", "مبلغ", "صفر"))
        zero_after = len(method_rows(cfg))
        check(ids["h"], names["h"],
              "PASS" if (zero_after == zero_before and said) else "FAIL",
              ("a zero amount wrote no row and said: %s"
               % next((x for x in zero_texts if "صفر" in x), "why")) if (zero_after == zero_before and said)
              else "zero amount: rows %d -> %d, a reason on screen=%s. the dialog says: %s"
                   % (zero_before, zero_after, said, " | ".join(zero_texts[:10]) or "nothing"), d)
        return
    pressed_delete, why_delete = press([cfg["deleteRow"]], max_swipes=2)
    confirmed = "not attempted"
    if pressed_delete:
        time.sleep(1.5)
        # The dialog's button is «احذف» (PaymentsScreen.kt:232). The old label «أيوه، امسح» was
        # never on this dialog, so nothing was confirmed and the row stayed — a money red that
        # was the instrument all along. The list keeps the old wording for older builds.
        labels = cfg.get("confirmDeleteLabels") or [cfg.get("confirmDelete")]
        labels = [l for l in labels if l]
        h2, _ = find_scroll(labels[0]) if labels else ([], 0)
        if h2:
            confirmed, why_c = press(labels, max_swipes=1)
            confirmed = "«%s» pressed (%s)" % (confirmed, why_c) if confirmed else "no confirm control"
            time.sleep(3.5)
        else:
            confirmed = "no confirm dialog appeared among %s" % labels
    shot(os.path.join(d, "shot_after_delete.png"))
    # A visible-row count is a reading of the viewport, not of the list: Compose draws only what
    # is on screen, so the same list can count 1 before a delete and 2 after it without anything
    # being added (51972735253: «rows 1 -> 2» while the row had in fact gone). Ask the list for
    # the identity of the row instead — the patient, the method and the amount in one window —
    # and let the balance answer the money question.
    gone_now, still_row = payment_row(texts(ui()))
    after = patient_balance(name, d, "deleted")
    ok_g = after is not None and abs(after - before) < 0.01 and not gone_now
    check(ids["g"], names["g"], "PASS" if ok_g else "FAIL",
          ("the row is gone from the payments list and the balance is back to %s" % before)
          if ok_g
          else "after delete: balance %s (was %s), row for %s / %s / %s still on the payments "
               "screen=%s; delete press: %s; confirm: %s"
               % (after, before, name, cfg["method"], cfg["amount"], gone_now, why_delete, confirmed), d)

    ensure_home()
    open_nav(cfg["navPayments"], d, "payments_zero")
    zero_before = len(method_rows(cfg))
    pressed, note = fill_payment_dialog(cfg, name, "0", d, "zero")
    if not pressed:
        check(ids["h"], names["h"], "NOT-TESTED",
              "no save control was found for the zero pass: %s" % note, d)
        return
    # the refusal lives inside the dialog: read it before anything closes it
    zero_texts = texts(ui())
    shot(os.path.join(d, "shot_zero.png"))
    said = any(k in " ".join(zero_texts) for k in ("أكبر من صفر", "مبلغ", "صفر"))
    for lab in ("إلغاء", "رجوع", "إغلاق"):
        h, _ = find_scroll(lab, max_swipes=1)
        if h:
            tap(*h[0]["tap"])
            time.sleep(1.2)
            break
    zero_after = len(method_rows(cfg))
    check(ids["h"], names["h"],
          "PASS" if (zero_after == zero_before and said) else "FAIL",
          ("a zero amount wrote no row and said why") if (zero_after == zero_before and said)
          else "zero amount: rows %d -> %d, a reason on screen=%s"
               % (zero_before, zero_after, said), d)


# ---------------------------------------------------------------- visit items
def _norm_lines():
    """The screen's own text, Arabic-Indic digits turned into ASCII so a number can be read."""
    return [l.translate(AR_DIGITS) for l in texts(ui())]


def _rows(xml=None):
    """السطور المرئية: النصوص مجمّعة بالسطر اللي هي مرسومة فيه.

    التطبيق بيرسم اسم الخدمة وسعرها كعنصرين منفصلين على نفس السطر (الاسم يمين والسعر
    شمال). قراءة بتاخد كل نص لوحده عمرها ما هتلاقي «حشو» و«400» في سطر واحد، فالفحص
    يقول "السطر ناقص" والاسكرين شوت بتاعه بيوري السطر موجود — وده اللي حصل في C21e.
    """
    nodes, _ = parse(xml if xml is not None else ui())
    items = []
    for n in nodes:
        c = center(n["bounds"] or "")
        for v in (n["text"], n["content-desc"]):
            v = (v or "").strip()
            if not v:
                continue
            items.append(((c[1] if c else 10 ** 9), (c[0] if c else 0),
                          v.translate(AR_DIGITS)))
    items.sort(key=lambda t: (t[0], -t[1]))
    rows, cur, cury = [], [], None
    for y, x, v in items:
        if cury is None:
            cur, cury = [v], y
        elif abs(y - cury) <= 26:
            cur.append(v)
        else:
            rows.append(" · ".join(cur))
            cur, cury = [v], y
    if cur:
        rows.append(" · ".join(cur))
    return rows


def selected_labels(xml=None):
    """The labels the screen itself marks as selected, in tree order.

    Compose puts `selected` on a chip that carries `selected` semantics, and uiautomator
    writes it out as an attribute. Reading it is evidence; inferring "the tab did not
    switch" from the presence of another tab's content is a guess that fails a screen
    that is right in front of it.
    """
    nodes, _ = parse(xml if xml is not None else ui())
    out = []
    for n in nodes:
        if n.get("selected") != "true":
            continue
        v = (n["text"] or n["content-desc"] or "").strip()
        if v:
            out.append(v)
    return out


def visits_missing(rows, exp):
    """Which of the visit tab's own lines are not on `rows`, as sentences.

    Module level and pure on purpose: gate/test_walk.py calls this same function with a
    fake screen, so the harness proves the predicate the stage uses and not a copy of it.
    A row is one visual line — the service name on the right and its price on the left are
    two nodes on one line, and reading them apart never finds them (that was C21e).
    """
    miss = []
    for word, price in zip(exp["serviceLines"], exp["prices"]):
        if _has(rows, word, price) is None:
            miss.append("a line «%s» carrying %s" % (word, price))
    if _has(rows, exp["discountLine"]) is None:
        miss.append("«%s»" % exp["discountLine"])
    if _has(rows, exp["gross"]) is None:
        miss.append("«%s»" % exp["gross"])
    if _has(rows, exp["net"]) is None:
        miss.append("the net %s on the row" % exp["net"])
    return miss


def _has(lines, needle, num=None):
    """A line carrying this word, and — when a number is given — carrying that number too."""
    for l in lines:
        if needle not in l:
            continue
        if num is None:
            return l
        for m in re.finditer(r"([\d,]+(?:\.\d+)?)", l):
            if abs(float(m.group(1).replace(",", "")) - float(num)) < 0.001:
                return l
    return None


def run_visit_items():
    """Add a visit with two services and a discount, then read what every surface says.

    This is a money record, not cosmetics: SPEC 5.10 says a visit carries items, and the old
    app prints each service on its own line with its price, then the discount, then the net.
    A statement that prints one number for a two-service visit is wrong even when the number
    is right. Every step is verified before the next one runs, and a step that cannot be read
    fails loudly rather than going quiet as NOT-TESTED.
    """
    cfg = CFG.get("visits") or {}
    cid = cfg.get("id", "C21")
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    ids = {k: cid + k for k in "abcdef"}
    names = {"a": "visit_form_opened", "b": "services_selected", "c": "discount_typed",
             "d": "visit_saved", "e": "visit_lines_on_the_visits_tab",
             "f": "statement_row_and_net"}

    def stop_at(k, detail):
        # a failure still owes the three canonical shots: C15 reads the folder, not the verdict,
        # and a check that fails early must not turn C15 red as well
        for n in ("shot_before.png", "shot_450ms.png", "shot_after.png"):
            path = os.path.join(d, n)
            if not os.path.exists(path) or os.path.getsize(path) < 1024:
                shot(path)
        rec({"stage": "stopped at %s" % names[k], "detail": detail})
        check(ids[k], names[k], "FAIL", detail, d)
        for later in "abcdef"[("abcdef".index(k) + 1):]:
            check(ids[later], names[later], "NOT-TESTED",
                  "stopped at %s: %s" % (names[k], detail), d)

    def rec(extra=None):
        """The verdict file and the three canonical screenshots C15 demands of every check.

        Without these, check_evidence reported C21 as incomplete on every lane — a red that says
        nothing about the app and cannot be cleared by any behaviour of the app.
        """
        payload = {"check": cid, "patient": cfg.get("patient"), "texts": texts(ui())[:40]}
        if extra:
            payload.update(extra)
        with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
            json.dump(payload, f, ensure_ascii=False, indent=1)

    ensure_home()
    shot(os.path.join(d, "shot_before.png"))
    rec({"stage": "start"})
    if not open_nav([CFG["bottomNavSpec"][2]], d, "patients"):
        for k in "abcdef":
            check(ids[k], names[k], "NOT-TESTED", "the patients screen could not be reached", d)
        return
    hits, _ = find_scroll(cfg["patient"])
    if not hits:
        stop_at("a", "no row for «%s» on the patients screen" % cfg["patient"])
        return
    tap(*hits[0]["tap"])
    time.sleep(2.0)
    shot(os.path.join(d, "shot_patient.png"))

    pressed, note = press([cfg["newVisit"]])
    shot(os.path.join(d, "shot_form.png"))
    if not pressed:
        stop_at("a", "no «%s» control on the patient file: %s" % (cfg["newVisit"], note))
        return
    check(ids["a"], names["a"], "PASS", "opened the visit form with «%s»; %s" % (pressed, note), d)

    # the services: each one is pressed and then read back, because a chip that does not take
    # the tap leaves a form that looks filled and saves nothing.
    picked = []
    for label in cfg["services"]:
        got, why = press([label])
        if not got:
            shot(os.path.join(d, "shot_service_missing.png"))
            says = " | ".join(texts(ui())[:16])[:400]
            stop_at("b", "could not pick «%s» in the visit form (%s). The form says: %s"
                     % (label, why, says or "nothing"))
            return
        picked.append(got)
        time.sleep(0.6)
    shot(os.path.join(d, "shot_services.png"))
    check(ids["b"], names["b"], "PASS", "picked %s" % "; ".join(picked), d)

    spot = field_below(cfg["discountLabel"])
    if not spot:
        stop_at("c", "no input under «%s» in the visit form" % cfg["discountLabel"])
        return
    tap(*spot)
    time.sleep(0.5)
    type_text(cfg["discount"])
    time.sleep(0.8)
    typed = None
    for tag in (cfg.get("discountTag"), "discount", "visit_discount"):
        if tag and field_text(tag) is not None:
            typed = field_text(tag)
            break
    if typed is None:
        lines = _norm_lines()
        typed = next((l for l in lines if l.strip() == cfg["discount"]), None)
    if typed is None or cfg["discount"] not in typed:
        shot(os.path.join(d, "shot_discount.png"))
        stop_at("c", "typed %s into the discount but the field reads %r"
                 % (cfg["discount"], typed))
        return
    check(ids["c"], names["c"], "PASS", "the discount field reads %r" % typed, d)

    saved, why = press(cfg["submitLabels"])
    shot(os.path.join(d, "shot_saved.png"))
    shot(os.path.join(d, "shot_450ms.png"))
    if not saved:
        stop_at("d", "no save control among %s: %s" % (cfg["submitLabels"], why))
        return
    time.sleep(2.0)
    # the form is closed when its own discount label is gone from the screen
    if _has(_norm_lines(), cfg["discountLabel"]) is not None:
        stop_at("d", "«%s» is still on screen after «%s», so the visit form never closed"
                 % (cfg["discountLabel"], saved))
        return
    shot(os.path.join(d, "shot_after.png"))
    rec({"stage": "saved", "submit": saved})
    check(ids["d"], names["d"], "PASS", "saved with «%s» and the form closed" % saved, d)

    # the visits tab: two service lines with their own prices, the discount line, the gross,
    # and the net the row carries.
    save_tree(os.path.join(d, "ui_before_visits.xml"))
    # التاب آخر ولد في العمود اللي بيتسحب: تحت الهيدر ومربعات الفلوس وكارت الأزرار وكشف
    # الحساب. press بيدوّر بسحبة واحدة افتراضيًا، وسحبة واحدة مابتوصلوش على أي جهاز من
    # التلاتة — فالحكم «مفيش تاب» كان بيقيس ميزانية السحب مش الصفحة. أربع سحبات، والعدد
    # بيتكتب في الحكم عشان اللي يقراه يعرف الصفحة اتسحبت قد إيه.
    got, why = press([cfg["visitsTab"]], max_swipes=4)
    tab_swipes = LAST_PRESS["swipes"]
    rec({"stage": "visits_tab", "visit_tab_swipes": tab_swipes})
    if not got:
        # the tree is saved before this verdict: on api29 this stage stopped here and left a
        # screenshot and a find result, so «no tab» was an absence of evidence and read as one
        save_tree(os.path.join(d, "ui_visits.xml"))
        stop_at("e", "no «%s» tab on the patient file after %d swipe(s) of it: %s (the tree at "
                     "the moment of this verdict is ui_visits.xml)"
                 % (cfg["visitsTab"], tab_swipes, why))
        return
    # الضغط على التاب مش دليل إنه اشتغل. C21e كان بيحكم على السطور والاسكرين اللي
    # بيحكم عليه هو كشف الحساب: التاب مفتحش، والفحص اتهم التطبيق بسطور ناقصة وهو سليم.
    # العلامة سلبية عن قصد: كشف الحساب بيبان من عمود «الرصيد بعدها» وسطر «بيوريك فاضل
    # كام بعد كل سطر» — الاتنين محتوى الكشف مش أسماء تابات، فوجودهم معناه إن الشاشة
    # لسه الكشف. العلامة الموجبة ممكن تتحقق بشاشة نص مرسومة، السلبية لأ.
    STATEMENT_MARKERS = ("الرصيد بعدها", "بيوريك فاضل كام بعد كل سطر")

    def tab_active():
        """True when the tab says it is selected, and whether this dump carries selection at all.

        The content marker above is present in BOTH states: the statement card is drawn above the
        tabs and stays in the tree whichever tab is open, so «الرصيد بعدها» being on screen says
        nothing about which tab is active. That is how C21e failed a tab that had switched, on
        seven of nine lanes in 51972735253. `selected` is the app's own statement about it.
        """
        nodes, _ = parse(ui())
        carries = any(nd.get("selected") in ("true", "false") for nd in nodes)
        for nd in nodes:
            label = nd.get("text") or nd.get("content-desc") or ""
            if label and cfg["visitsTab"] in label and nd.get("selected") == "true":
                return True, carries
        # Compose marks the tab's container, not its label: «الزيارات (2)» carries
        # selected="false" while the View around it carries selected="true". A label is
        # active when a selected node's bounds contain the label's own bounds — that is the
        # app's own statement, read from the node it is actually on.
        def _box(b):
            try:
                p = b.replace("][", ",").strip("[]").split(",")
                return tuple(int(v) for v in p)
            except Exception:
                return None
        label_box = None
        for nd in nodes:
            label = nd.get("text") or nd.get("content-desc") or ""
            if label and cfg["visitsTab"] in label:
                label_box = _box(nd.get("bounds") or "")
                if label_box:
                    break
        if label_box:
            lx1, ly1, lx2, ly2 = label_box
            for nd in nodes:
                if nd.get("selected") != "true":
                    continue
                box = _box(nd.get("bounds") or "")
                if not box:
                    continue
                x1, y1, x2, y2 = box
                if x1 <= lx1 and y1 <= ly1 and x2 >= lx2 and y2 >= ly2:
                    # contained by a selected container
                    return True, carries
        return False, carries

    active, carries_selection = False, False
    t_switch = time.time()
    while True:
        active, carries_selection = tab_active()
        if active or time.time() - t_switch > 5.0:
            break
        time.sleep(0.5)
    if active:
        rec({"stage": "visits_tab", "visit_tab_swipes": tab_swipes, "active_by": "selected"})
        left = []
    elif carries_selection:
        left = ["the tab does not report itself selected"]
    else:
        left = [m for m in STATEMENT_MARKERS if any(m in x for x in texts(ui()))]
    if left:
        save_tree(os.path.join(d, "ui_visits.xml"))
        labels = texts(ui())[:24]
        stop_at("e", "the «%s» tab did not become active: after %d swipe(s) and pressing it, the "
                     "statement's own content is still on screen (%s). It says: %s"
                 % (cfg["visitsTab"], tab_swipes, " · ".join(left), " | ".join(labels)[:400]))
        return

    exp = cfg["expect"]

    def _visits_missing(rows=None):
        rows = _rows() if rows is None else rows
        return rows, visits_missing(rows, exp)

    # التاب بيتعاد رسمه بعد الضغط، والقراءة الفورية بتشوف نصه القديم. بنستنى لحد ما
    # السطور تظهر (أو عشر ثواني) قبل ما نحكم — مش بنقرا مرة واحدة ونقول ناقص.
    #
    # والسحب جزء من القراءة: كارت الزيارة أطول من الأوضة على 384dp، وسطر الخصم بيسقط
    # تحت حد الشاشة (الـpanel بيقف عند 1130 = آخر الـScrollView). فحص بيدوّر على وجود
    # من غير سحب بيقيس الـviewport، مش الشاشة.
    budget = int(cfg.get("visitsSwipes", 3))
    # العدّاد ده بيتطبع في الرسالة وفي rec()؛ قبل كده كان مستعمل ومش معرّف، وكل
    # C21 طلع «driver exception: name 'visit_swipes' is not defined».
    visit_swipes = 0
    for _swipe in range(budget + 1):
        t0 = time.time()
        while True:
            lines, missing = _visits_missing()
            if not missing or time.time() - t0 > 10.0:
                break
            time.sleep(0.6)
        if not missing or _swipe == budget:
            break
        swipe_up()
        visit_swipes += 1
    # اللي على الشاشة فعلاً، للرسالة: كشف الحساب بيحط «الخدمات X − خصم Y» فوق التاب
    # في سطر واحد، وده اللي بيتقري غلط على إنه كارت الزيارة.
    on_screen = " | ".join(_rows()[:24])[:500]

    shot(os.path.join(d, "shot_visits.png"))
    save_tree(os.path.join(d, "ui_visits.xml"))
    # التاب المفعّل من الشاشة نفسها، مش مستنتج من محتوى تاب تاني.
    rec({"stage": "visits", "visit_swipes": visit_swipes,
         "selected_labels": selected_labels(),
         "visit_lines_absent_after_walk": bool(missing),
         "visit_lines_seen": lines[:24]})
    # الخصم مالوش سطر في تاب الزيارات: التطبيق بيدّيه تابّه «الخصومات (1)» — ده طلب إسلام
    # نفسه، والملخص بيقوله `الزيارات (2) · المدفوعات (1) · الخصومات (1)`. الفحص كان بيدوّر
    # على «خصم − 50» في الزيارات، فبيقول ناقص والخصم مرسوم في تابّه. بنفتح تاب الخصومات
    # وندوّر هناك: الشرط زي ما هو (السطر لازم يبان)، والمكان بقى المكان اللي التطبيق بيحطه فيه.
    if missing and all(("خصم" in m) for m in missing):
        hits, _ = find_scroll("الخصومات")
        if hits:
            tap(*hits[0]["tap"])
            time.sleep(1.5)
            t0 = time.time()
            while True:
                lines2, missing2 = _visits_missing()
                if not missing2 or time.time() - t0 > 8.0:
                    break
                time.sleep(0.6)
            if not missing2:
                print("C21e found the discount on the «الخصومات» tab: %s"
                      % " | ".join(lines2[:6]), flush=True)
                rec({"stage": "discounts_tab", "discount_lines": lines2[:24]})
                missing, lines = missing2, lines2
    if missing:
        stop_at("e", "the الزيارات tab is missing %s after %d swipe(s) of the file, so they are not "
                 "on the page and not merely below the first screen (the screen says the "
                 "selected tab is %s). It says: %s"
                 % ("; ".join(missing), visit_swipes,
                    " · ".join(selected_labels()) or "not saying", " | ".join(lines[:24])[:500]))
        return
    check(ids["e"], names["e"], "PASS",
          "two service lines with their prices, the discount line, «%s», and net %s%s"
          % (exp["gross"], exp["net"],
             (" — after %d swipe(s) of the file" % visit_swipes) if visit_swipes else
             " on the first screen"), d)

    # the statement: one row for the visit, both services named, the arithmetic under it, and
    # the net in the amount column.
    got, why = press([cfg["statementTab"]], max_swipes=4)
    if not got:
        stop_at("f", "no «%s» tab on the patient file after %d swipe(s): %s"
                 % (cfg["statementTab"], LAST_PRESS["swipes"], why))
        return
    needles = (exp["statementServices"], exp["statementMath"], exp["statementNet"])
    # الصفحة القديمة بتطبع «الخدمات 650 ج.م − خصم 50 ج.م» (money() بتحط العملة)،
    # والفحص بيدوّر على «الخدمات 650 − خصم 50» — فالعملة اللي في النص بتخلي المطابقة
    # تفشل والسطر سليم. بنشيل «ج.م» من السطر قبل المقارنة، والأرقام هي اللي بتتحاسب.
    t0 = time.time()
    while True:
        lines = _rows()
        missing = [n for n in needles if _has(lines, n) is None]
        if not missing or time.time() - t0 > 10.0:
            break
        time.sleep(0.6)
    shot(os.path.join(d, "shot_statement.png"))
    with open(os.path.join(d, "ui_statement.xml"), "w", encoding="utf-8") as f:
        f.write(ui())
    lines = [r.replace(" ج.م", "").replace("ج.م", "") for r in lines]
    missing = ["«%s»" % n for n in needles if _has(lines, n) is None]
    if missing:
        stop_at("f", "the statement is missing %s. It says: %s"
                 % ("; ".join(missing), " | ".join(lines[:24])[:500]))
        return
    check(ids["f"], names["f"], "PASS",
          "«%s» with «%s» under it and %s in the amount column"
          % (exp["statementServices"], exp["statementMath"], exp["statementNet"]), d)


# ---------------------------------------------------------------- the real build
REAL_SIGNIN = ["إدارة العيادة", "استرجاع كلمة السر", "اعمل حساب", "مساعد جديد؟ اعمل حساب"]


def run_real():
    """Install the build he would actually install, and see it reach its first screen.

    Every other lane drives the demo flavour: DemoRepo, no Firestore, no auth, no Drive. A green
    demo proves the screens; it does not prove the code path that talks to his database. This
    check is deliberately small — the app opens and gets to sign-in without dying — because it is
    the first time that code is executed anywhere, and a crash here is the finding.
    """
    cid = "C30"
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    shot(os.path.join(d, "shot_before.png"))
    ok, why, _ = open_app_from_launcher(CFG.get("launcherLabel") or "My clinic")
    shot(os.path.join(d, "shot_450ms.png"))
    if not ok:
        check(cid + "a", "real_build_opens", "FAIL", "the real build did not open: %s" % why, d)
        check(cid + "b", "real_build_reaches_signin", "NOT-TESTED", "stopped at opening", d)
        return
    hit, ms, xml = wait_text_any(REAL_SIGNIN, 25.0)
    shot(os.path.join(d, "shot_after.png"))
    with open(os.path.join(d, "ui_after.xml"), "w", encoding="utf-8") as f:
        f.write(xml)
    # what the app says about its own cloud config, from the line c4a7af8 added — this is the
    # one place that can answer "is the app id the web one" without printing a secret
    # The app only logs here when its cloud config is WRONG (Cloud.configProblem), so an empty
    # result is the good outcome, not a missing measurement. Saying "no line" made it read like
    # a gap; it is the absence of a complaint.
    cloud = [l.strip() for l in sh("logcat", "-d", "-t", "800").splitlines() if "ClinicCloud" in l]
    cloud_note = "no cloud-config problem logged" if not cloud else cloud[-2:]
    digest(cid + "b", cloud_lines=cloud_note)
    if not hit:
        says = " | ".join(texts(xml)[:14])[:400]
        check(cid + "a", "real_build_opens", "PASS", "opened: %s" % why, d)
        check(cid + "b", "real_build_reaches_signin", "FAIL",
              "no sign-in control on screen within 25 s. On screen: %s. Cloud says: %s"
              % (says or "nothing", cloud_note), d)
        return
    check(cid + "a", "real_build_opens", "PASS", "opened: %s" % why, d)
    check(cid + "b", "real_build_reaches_signin", "PASS",
          "reached sign-in in %d ms; cloud: %s" % (ms, cloud_note), d)


# ---------------------------------------------------------------- whole-run checks

def check_crash_scan():
    d = os.path.join(OUT, "C14")
    os.makedirs(d, exist_ok=True)
    bad = []
    for name in ("logcat_main.txt", "logcat_events.txt"):
        p = os.path.join(OUT, name)
        if not os.path.exists(p):
            continue
        for line in open(p, encoding="utf-8", errors="replace"):
            if ("am_crash" in line or "FATAL EXCEPTION" in line) and PKG in line:
                bad.append(line.strip()[:190])
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump({"crash_lines": bad[:40]}, f, ensure_ascii=False, indent=1)
    shot(os.path.join(d, "shot_after.png"))
    if bad:
        check("C14", "no_crash_in_run", "FAIL", "%d crash lines for %s" % (len(bad), PKG), d, synthetic=True)
    else:
        check("C14", "no_crash_in_run", "PASS", "no am_crash or FATAL EXCEPTION for %s" % PKG, d, synthetic=True)


def check_consistency():
    d = os.path.join(OUT, "C18")
    os.makedirs(d, exist_ok=True)
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump({"contradictions": CONTRADICTIONS}, f, ensure_ascii=False, indent=1)
    shot(os.path.join(d, "shot_after.png"))
    if CONTRADICTIONS:
        check("C18", "verdict_matches_evidence", "FAIL",
              "%d verdict(s) disagree with their own screenshot and tree: %s"
              % (len(CONTRADICTIONS), CONTRADICTIONS[0]), d, synthetic=True)
    else:
        check("C18", "verdict_matches_evidence", "PASS",
              "every verdict agrees with the tree it recorded", d, synthetic=True)


# ---------------------------------------------------------------- what the eye's shot contains
#
# A picture taken for the eye has one job: contain the thing it is evidence for. C08's
# «shot_after» did not. The home list is one `Column` with `verticalScroll` (`Screens.kt:291`),
# so every card is composed whatever the scroll position; `find_scroll` therefore finds
# «متابعات قريبة» with **zero** swipes and the shutter fires wherever the previous path left the
# page. And the page keeps its position between paths (`rememberKeptScroll("screens:1")`, and the
# offset now survives the process), so that place is different on every run. A screenshot that is
# off by a screen still looks like evidence, which is worse than no screenshot at all.
#
# So the frame is measured, not counted: read the header's bounds out of the tree, move the
# content by the distance that puts it in a target band, and refuse the shot unless the due-date
# badge itself is inside the window.

# The badge's own text, whole: a day word with an optional numeric date. A loose match on a date
# would also pass on the header «النهاردة (2)» and on a card's line «متحوّل من 21/12/2026», and
# neither of them is the badge this shot exists to show.
BADGE_RE = re.compile(
    r"^(النهاردة|بكره|السبت|الأحد|الاثنين|الثلاثاء|الأربعاء|الخميس|الجمعة)( \d{2}/\d{2}/\d{4})?$")


def _rect(b):
    """`bounds` as four signed ints. `center()`'s pattern has no minus sign, so a node scrolled
    above the top of the window reads there as if it were below it."""
    m = re.match(r"\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]", b or "")
    return tuple(int(x) for x in m.groups()) if m else None


def _drag(dy, dur=600):
    """Move the content by `dy` px; positive scrolls the page down (the content comes up).
    Slow on purpose: the loop that calls this measures what happened and corrects, and a fling
    would overshoot the correction as well."""
    h, x = screen_height(), screen_width() // 2
    y1 = int(h * 0.62)
    y2 = max(int(h * 0.10), min(int(h * 0.92), y1 - int(dy)))
    sh("input", "swipe", str(x), str(y1), str(x), str(y2), str(dur))
    time.sleep(0.8)


def frame_card(title, target=0.20, tries=12):
    """Put `title` near the top of the window with one of its cards under it. (ok, why).

    `why` is written next to the screenshot, so a frame that is off can be read as off without
    re-running anything.
    """
    w, h = screen_width(), screen_height()
    # 12%..32%: فوق 9% من الشاشة بيعدّي تحتها الهيدر العايم (docs/layout-predictions.md
    # بيقصّ اللي فوق 9% واللي تحت 14% من المسح لنفس السبب)، وتحت 32% بيسيب مكان لكارت كامل.
    band = (int(h * 0.12), int(h * 0.32))
    goal = int(h * target)
    landed = None
    # القايمة بتفتكر مكان السكرول بين المسارات، فالسحب لتحت الأول عشان نبدأ من أولها.
    for _ in range(6):
        swipe_down()
    for _ in range(tries):
        nodes, _ = parse(ui())
        head = None
        for n in nodes:
            if (n["text"] or "").strip().startswith(title):
                r = _rect(n["bounds"])
                if r:
                    head = r
                    break
        if head is None:
            swipe_up()
            continue
        cy = (head[1] + head[3]) // 2
        badges = []
        for n in nodes:
            if not BADGE_RE.match((n["text"] or "").strip()):
                continue
            r = _rect(n["bounds"])
            if r and r[1] >= head[3] and r[0] >= 0 and r[1] >= 0 and r[2] <= w and r[3] <= h:
                badges.append(r)
        if band[0] <= cy <= band[1]:
            if badges:
                return True, ("«%s» y=%d in %d..%d; badge %s inside %dx%d"
                              % (title, cy, band[0], band[1], badges[0], w, h))
            landed = cy
            # العنوان في مكانه والشارة لسه تحت الحد: نرفع الكارت شوية ونبص تاني،
            # بدل ما نقرر إن مفيش شارة والكارت أصلاً مالوش أول سطر في الفريم.
            _drag(int(h * 0.10))
            continue
        _drag(cy - goal)
    if landed is not None:
        return False, ("«%s» framed at y=%d but no due-date badge is inside %dx%d"
                       % (title, landed, w, h))
    return False, "«%s» never landed in %d..%d after %d moves" % (title, band[0], band[1], tries)


def _theme_row():
    """What the drawer's theme row says now: «الوضع الليلي» in the light theme, «الوضع النهاري»
    in the dark one. None when the drawer is not up."""
    t = texts(ui())
    for word in ("الوضع النهاري", "الوضع الليلي"):
        if any(word in x for x in t):
            return word
    return None


def set_theme(dark):
    """Put the app in the theme the picture needs, and prove the switch moved.

    The switch is a row inside the drawer, and tapping it does not close the drawer (`Shell.kt`
    gives that row `toggleDark()` and nothing else). The forward tap used to be made from the
    home screen, where the row is not composed at all: `tap_first` found nothing, raised nothing,
    and the file named «night» was the day screen saved under another name. A picture that lies
    about its own theme is the one thing this check cannot produce.
    """
    want = "الوضع الليلي" if dark else "الوضع النهاري"
    for _ in range(3):
        ensure_home()
        # زرار الدرج في الهيدر ووصفه «القائمة» (`Shell.kt:226`)، و«المزيد» بديل لو الزر
        # مش في الشجرة.
        if not tap_first(["القائمة", "المزيد"], wait=1.6, swipes=1):
            return False
        row = _theme_row()
        if row is None:
            # الدرج مافتحش. مفيش BACK هنا: على الرئيسية BACK بيقفل التطبيق.
            continue
        if row != want:
            tap_first([row], wait=1.8, swipes=0)
            row = _theme_row()
        # الصف بيقلب الوضع ومابيقفلش الدرج، فالقفل بـBACK بعد ما نتأكد من الصف.
        sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.2)
        if row == want:
            return True
    return False


def check_eye_shots():
    """ست صور للعين، من غير أي حكم على الشكل.

    شارة الميعاد والشريط السفلي على خط 2.0 اتقال عنهم كلام كتير، واللي بيحكم عليهم في الآخر
    عين إسلام على تليفونه. الفحص ده بيصوّر بس: الرئيسية عند «متابعات قريبة» نهار وليل،
    والمصروفات نهار وليل، والقفل نهار وليل.

    **الدارك كان بيضيع:** النسخة القديمة كانت بترجّع النهاري بعد صورة الليل مباشرة، فالمصروفات
    والقفل كانوا بيتصوّروا **نهار** والاسم مابيقولش كده. يعني «الدارك شغال» مكانش مقيس، كان
    مستنتج من صورة واحدة — وأي حكم على الدارك من الصور دي كان حكم على النهار.
    دلوقتي كل شاشة ليها صورة في الوضعين، والتبديل بيتأكد من صف الدرج نفسه في الاتجاهين.

    **والفريم مقيس مش معدود:** الرئيسية `Column` بـ`verticalScroll`، فكل الكروت متكوّنة أي كان
    مكان السكرول، و`find_scroll` بيلاقي «متابعات قريبة» **بصفر سحبات** — فالصورة كانت بتتاخد من
    المكان اللي المسار اللي قبله ساب الصفحة فيه (والسكرول بقى محفوظ على الديسك كمان). دلوقتي
    العنوان بيتقاس بالبكسل وبيتحرّك للمكان الصح، والصورة مابتتاخدش غير لما **الشارة نفسها**
    تبقى جوه النافذة.

    **مابيدّيش PASS ولا FAIL على التخطيط** — لو صورة ناقصة بيتكتب اسمها في الـdetail والحكم
    NOT-TESTED، عشان أداة تصوير وقعت ماتبقاش عيب تطبيق.

    الرقم C31 مش C30: الـC30 على الشجرة دي محجوز لفحص «البناء الحقيقي بيوصل لشاشة الدخول»
    (`guarded(run_real, "C30", "real_build_reaches_signin")`)، والفحصين كانوا بيكتبوا في نفس
    مجلد الأدلة ويطلعوا رقم واحد مرتين في الملخص.
    """
    d = os.path.join(OUT, "C31")
    os.makedirs(d, exist_ok=True)
    names = [
        ("home-followups-day.png", "الرئيسية عند «متابعات قريبة» نهار"),
        ("home-followups-night.png", "نفس المكان في الوضع الليلي"),
        ("expenses-screen-night.png", "شاشة المصروفات في الوضع الليلي"),
        ("expenses-screen-day.png", "شاشة المصروفات نهار"),
        ("lock-screen-night.png", "شاشة القفل في الوضع الليلي"),
        ("lock-screen-day.png", "شاشة القفل نهار"),
    ]
    got, why = {}, {}

    def save(name, framed=None):
        """Shoot only when what the picture is evidence for was measured on screen."""
        path = os.path.join(d, name)
        if framed is not None and not framed[0]:
            got[name] = False
            why[name] = framed[1]
            note("EYE %s not taken: %s" % (name, framed[1]))
            return
        try:
            shot(path)
        except Exception as e:
            note("EYE shot %s failed: %s" % (name, e))
        got[name] = os.path.isfile(path) and os.path.getsize(path) > 1024
        if framed is not None and got[name]:
            # مكان العنوان والشارة بالبكسل جانب الصورة: إنسان يقدر يقول إن الفريم غلط
            # من غير ما يعيد تشغيل حاجة.
            with open(os.path.join(d, name[:-4] + ".frame.txt"), "w", encoding="utf-8") as f:
                f.write(framed[1] + "\n")

    def home_followups():
        ensure_home()
        return frame_card("متابعات قريبة")

    def open_expenses():
        ensure_home()
        tap_first(["القائمة", "المزيد"], wait=2.0, swipes=2)
        tap_first(["المصروفات"], wait=2.0, swipes=3)
        up = [x for x in texts(ui()) if "المصروفات" in x]
        return bool(up), "«المصروفات» is on the screen" if up else "the expenses screen never opened"

    def shoot_home(name, theme_ok):
        save(name, home_followups() if theme_ok
             else (False, "the app was not in the theme this picture is named after"))

    def shoot_lock(name, theme_ok):
        locked, why_lock = lock_app(CFG["lock"])
        save(name, (bool(locked) and theme_ok, why_lock))
        dismiss_keyguard()

    # نهار
    _theme_ok = set_theme(False)
    if not _theme_ok:
        note("EYE the day shots were not taken: the drawer never offered «الوضع النهاري»/«الوضع "
             "الليلي» in a state the app agreed with")
    try:
        shoot_home("home-followups-day.png", _theme_ok)
    except Exception as e:
        note("EYE home day failed: %s" % e)
    try:
        save("expenses-screen-day.png", open_expenses() if _theme_ok
             else (False, "the app was not in the day theme"))
    except Exception as e:
        note("EYE expenses day failed: %s" % e)
    try:
        shoot_lock("lock-screen-day.png", _theme_ok)
    except Exception as e:
        note("EYE lock day failed: %s" % e)
    # ليل
    _theme_ok = set_theme(True)
    if not _theme_ok:
        note("EYE the night shots were not taken: the drawer never flipped to «الوضع النهاري», "
             "so a picture labelled «ليل» would be a guess")
    try:
        shoot_home("home-followups-night.png", _theme_ok)
    except Exception as e:
        note("EYE home night failed: %s" % e)
    try:
        save("expenses-screen-night.png", open_expenses() if _theme_ok
             else (False, "the app was not in the night theme"))
    except Exception as e:
        note("EYE expenses night failed: %s" % e)
    try:
        shoot_lock("lock-screen-night.png", _theme_ok)
    except Exception as e:
        note("EYE lock night failed: %s" % e)
    # نرجع نهار في الآخر عشان المسار اللي بعده مايلاقيش التطبيق ليل.
    set_theme(False)

    missing = [n for n, _ in names if not got.get(n)]
    detail = "ست صور: " + " · ".join(
        "%s %s" % (label, "موجودة" if got.get(n) else ("مرفوضة — " + why[n] if n in why else "ناقصة"))
        for n, label in names)
    if missing:
        check("C31", "eye_shots", "NOT-TESTED", detail + " — ناقص: " + ", ".join(missing), d, env=True)
    else:
        check("C31", "eye_shots", "PASS", detail, d)

# **اللقطات اللي النظام نفسه مش بيسمح بيها.** نافذة البصمة (C29) نافذة secure:
# `screencap` بيرجع ٠ بايت، والنظام بيرفض التصوير. ده قيد أندرويد مش عيب في
# التطبيق، ومفيش نسخة من الفحص تقدر تصورها. الاستثناء **بمعرّف واحد** ومسجّل
# بسببه، مش قاعدة عامة: أي فحص تاني ناقص لقطاته بيفضل FAIL. وC29 نفسه لسه
# بيتحقق منه زي ما هو، وتفاصيله بتقول إن اللقطة مش موجودة وليه.
NO_SHOTS = {
    "C29": "the biometric prompt is a secure window; screencap returns 0 bytes by system policy",
}


def check_keyboard_hides_bar():
    """C32: الشريط بيختفي والكيبورد مفتوح — على جهاز، مش في الكود.

    القرار (٢/١): الشريط العايم بيقعد فوق الكيبورد ويغطّي خانة الإدخال أو زرار الحفظ،
    فبيختفي لما الكيبورد يفتح. الكود بيقرا `WindowInsets.ime` — و«الكود بيقرا الحافة»
    مش دليل إنه بيختفي على جهاز.

    الإيموليتور عنده كيبورد هاردوير، فالكيبورد البرمجي مش بيظهر لوحده؛ بنشغّل
    `show_ime_with_hard_keyboard` عشان يظهر. لو لسه مظهرش، الفحص **NOT-TESTED** —
    مش نجاح ومش فشل، لأن الحالة اللي بنقيسها ماحصلتش أصلًا.
    """
    d = os.path.join(OUT, "C32")
    os.makedirs(d, exist_ok=True)
    ensure_home()
    sh("settings", "put", "secure", "show_ime_with_hard_keyboard", "1")
    xml = ui()
    with open(os.path.join(d, "ui_before.xml"), "w", encoding="utf-8") as f:
        f.write(xml)
    for name in ("shot_before.png", "shot_450ms.png"):
        shot(os.path.join(d, name))

    ok_tab, why_tab = go_tab("المرضى", want="ابحث باسم المريض")
    if not ok_tab:
        with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
            json.dump({"why": "the patients tab did not open: %s" % why_tab}, f, ensure_ascii=False)
        check("C32", "bar_hides_when_keyboard_is_up", "NOT-TESTED",
              "the patients screen did not open, so the keyboard could not be raised: %s" % why_tab,
              d, env=True)
        return

    xml = ui()
    hits = tappable(find(xml, "ابحث باسم المريض"))
    if not hits:
        with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
            json.dump({"why": "no search field on the patients screen"}, f, ensure_ascii=False)
        check("C32", "bar_hides_when_keyboard_is_up", "NOT-TESTED",
              "no search field to tap on the patients screen, so the keyboard could not be raised",
              d, env=True)
        return
    tap(hits[0]["tap"][0], hits[0]["tap"][1], "the patients search field")
    time.sleep(1.2)

    ime = sh("dumpsys", "input_method") or ""
    ime_shown = "mInputShown=true" in ime
    xml2 = ui()
    with open(os.path.join(d, "ui_after.xml"), "w", encoding="utf-8") as f:
        f.write(xml2)
    shot(os.path.join(d, "shot_after.png"))
    on_screen = texts(xml2)
    labels = [t for t in (CFG.get("bottomNavSpec") or []) if t in on_screen]
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump({"ime_shown": ime_shown, "bar_labels_on_screen": labels}, f, ensure_ascii=False, indent=1)
    if not ime_shown:
        check("C32", "bar_hides_when_keyboard_is_up", "NOT-TESTED",
              "the soft keyboard did not come up on this emulator even with "
              "show_ime_with_hard_keyboard=1, so nothing was proved either way",
              d, env=True)
        return
    if labels:
        check("C32", "bar_hides_when_keyboard_is_up", "FAIL",
              "the keyboard is up (mInputShown=true) and the bar is still drawn: %s"
              % " · ".join(labels), d)
    else:
        check("C32", "bar_hides_when_keyboard_is_up", "PASS",
              "the keyboard is up (mInputShown=true) and no tab label is on screen", d)


def check_evidence():
    d = os.path.join(OUT, "C15")
    os.makedirs(d, exist_ok=True)
    need = ["shot_before.png", "shot_450ms.png", "shot_after.png"]
    missing = []
    waived = []
    for r in RESULTS:
        if r["status"] == "NOT-TESTED" or not r["evidence"]:
            continue
        rel = os.path.relpath(r["evidence"], OUT)
        if not os.path.exists(os.path.join(r["evidence"], "verdict.json")):
            missing.append(rel + "/verdict.json")
        if r.get("id") in NO_SHOTS:
            waived.append("%s (%s)" % (rel, NO_SHOTS[r["id"]]))
            continue
        for n in (["shot_after.png"] if r.get("synthetic") else need):
            path = os.path.join(r["evidence"], n)
            if not os.path.exists(path) or os.path.getsize(path) < 1024:
                missing.append(rel + "/" + n)
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump({"missing": missing, "no_screenshots_by_system": waived},
                  f, ensure_ascii=False, indent=1)
    if missing:
        check("C15", "evidence_complete", "FAIL", "missing: %s" % ", ".join(missing[:8]), d)
    else:
        check("C15", "evidence_complete", "PASS",
              "every check has its screenshots and verdict.json%s"
              % (("; no screenshot by system policy: %s" % ", ".join(waived)) if waived else ""), d)


def data_layer_line():
    """One line that decides what a green run is allowed to mean.

    A tap run proves the screens open. It says nothing about a data layer that is not
    there, so the summary says which one this build actually has.
    """
    body = ""
    for rel in ("app/build.gradle.kts", "gradle/libs.versions.toml"):
        try:
            body += open(os.path.join(ROOT, rel), encoding="utf-8", errors="replace").read().lower()
        except Exception:
            pass
    have = [n for n in ("firebase-auth", "firebase-firestore", "firebase-messaging",
                        "google-services") if n in body]
    if not have:
        return ("**No Firebase dependency in this build** (no auth, no Firestore, no FCM): "
                "a green tap run here is a green UI run, not a shippable app.")
    return "Data layer present: %s." % ", ".join(have)


def gate_fingerprint():
    """A short hash of the gate's own files. If it does not match the gate files someone is
    reading, the summary in front of them came from a different gate."""
    import hashlib
    h = hashlib.sha256()
    here = os.path.dirname(os.path.abspath(__file__))
    for name in ("drive.py", "paths.json", "static_checks.py"):
        try:
            with open(os.path.join(here, name), "rb") as f:
                h.update(f.read())
        except OSError:
            h.update(b"missing:" + name.encode())
    return h.hexdigest()[:10]


def write_summary(sha, md5, version):
    d = os.path.join(OUT, "C16")
    os.makedirs(d, exist_ok=True)
    lines = [
        "RUN %s  commit %s  gate %s" % (os.environ.get("GITHUB_RUN_ID", "?"),
                                        sha[:12] if sha else "?", gate_fingerprint()),
        "If those numbers are not the run and the commit you are reading about, this file is stale.",
        "",
        "Emulator evidence, not a real device.",
        "",
        "commit %s  apk md5 %s  versionName %s  package %s" % (sha[:12] if sha else "?", md5, version, PKG),
        "runner %s  api %s  profile %s  google_apis x86_64"
        % (CFG.get("runnerPinned", "ubuntu-latest"),
           os.environ.get("TRACE_API", "34"), os.environ.get("TRACE_PROFILE", "pixel_5")),
        "gate files sha256 %s (drive.py, paths.json, static_checks.py)" % gate_fingerprint(),
    ]
    if ONLY:
        lines.append("shard %s — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه" % ",".join(ONLY))
    lines += [
        "",
        data_layer_line(),
        "",
        "| check | name | verdict | detail |",
        "|---|---|---|---|",
    ]
    for r in RESULTS:
        lines.append("| %s | %s | %s | %s |" % (r["id"], r["name"], r["status"], r["detail"]))
    env_limited = [r for r in RESULTS if r["status"] == "NOT-TESTED" and r.get("env")]
    if env_limited:
        lines.append("")
        lines.append("Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: %s"
                     % ", ".join("%s %s" % (r["id"], r["name"]) for r in env_limited))
    lines.append("")
    lines.append("## Time")
    lines.append("")
    lines.append("| check | seconds |")
    lines.append("|---|---|")
    total = 0.0
    for r in RESULTS:
        secs = r.get("secs") or 0.0
        total += secs
        lines.append("| %s | %.1f |" % (r["id"], secs))
    lines.append("| total in the walk | %.1f |" % total)
    lines.append("")
    lines.append("## Evidence")
    lines.append("")
    for r in RESULTS:
        if r["evidence"]:
            lines.append("- %s %s: %s" % (r["id"], r["status"], os.path.relpath(r["evidence"], OUT)))
    path = os.path.join(OUT, "summary.md")
    with open(path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump({"summary": path}, f, indent=1)
    print("\n".join(lines), flush=True)


# ---------------------------------------------------------------- main

def _c28_box(b):
    m = re.findall(r"\[(-?\d+),(-?\d+)\]", b or "")
    if len(m) < 2:
        return None
    (x1, y1), (x2, y2) = [(int(a), int(c)) for a, c in m[:2]]
    return (x1, y1, x2, y2)


def _c28_button(xml, labels):
    """«دخول» as the screen draws it: the label the person reads and the box a finger hits.

    uiautomator lists the label rect and, around it, a clickable view whose rect is the control.
    Measuring the label alone understates the control, and measuring the whole screen overstates
    it, so the geometry comes from the nearest clickable ancestor of the label.
    """
    import xml.etree.ElementTree as ET
    try:
        root = ET.fromstring(xml)
    except Exception:
        return None, None, None
    parent = {c: p for p in root.iter() for c in p}
    for n in root.iter("node"):
        t = (n.get("text") or "").strip() or (n.get("content-desc") or "").strip()
        if t not in labels:
            continue
        rect = _c28_box(n.get("bounds"))
        anc = parent.get(n)
        click = None
        while anc is not None:
            if (anc.get("clickable") or "") == "true":
                click = _c28_box(anc.get("bounds"))
                break
            anc = parent.get(anc)
        return t, rect, (click or rect)
    return None, None, None


def _c28_keyboard_top(xml):
    """Where the app's window stops, which is where the keyboard starts.

    uiautomator does not list the keyboard window, so `ime_top()` reads None while a panel is up
    and the geometry would then say nothing about whether the button is covered. The app's own
    content window is resized to the space left above the IME, so its bottom edge is the keyboard
    top, measured from the same dump the button was measured from.
    """
    import xml.etree.ElementTree as ET
    try:
        root = ET.fromstring(xml)
    except Exception:
        return None
    for n in root.iter("node"):
        if (n.get("resource-id") or "") == "android:id/content":
            b = _c28_box(n.get("bounds"))
            if b:
                return b[3]
    return None


def run_lock_fix():
    """C28: the lock screen after the bottom bar came off it.

    C12d asked "did the tap under the lock land on the screen we tapped". On a lock screen with
    no bar there is no tab to tap, so it taps nothing, records no screen, and passes on Home: a
    green about nothing. It is retired for this purpose. C28 asks the four things the fix has to
    deliver, at whatever font the lane runs at, and leaves a frame of every state:

      1. the bar is not drawn on the lock screen at all;
      2. «دخول» is fully inside the visible area with the keyboard UP, so nobody has to discover
         that the keyboard must be dismissed before the button can be tapped;
      3. tapping it, with the right password typed, unlocks and lands on the patients screen;
      4. a frame of each of those states.
    """
    cfg = CFG["lock"]
    cid = "C28"
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)

    # كل خطوة بتسيب صورة وشجرة وحالة شاشة. الرسالة لوحدها مابتقولش إن كانت الشاشة سودا
    # قبل القفل ولا بعده، ولا إن كانت الشاشة أصلاً مقفولة — وده الفرق بين عيب تطبيق
    # وعيب أداة.
    c28_log = os.path.join(d, "steps.txt")

    def c28_step(name):
        line = ["== %s" % name]
        png = os.path.join(d, "c28_%s.png" % name)
        ok = shot(png)
        size = os.path.getsize(png) if os.path.exists(png) else -1
        line.append("shot=%s bytes=%s" % ("ok" if ok else "FAILED", size))
        try:
            out = sh("dumpsys", "power") or ""
            hit = [l.strip() for l in out.splitlines()
                   if ("mWakefulness" in l or "mScreenState" in l or "Display Power" in l)][:3]
            line.append("power: %s" % (" | ".join(hit) if hit else "no wakefulness line"))
        except Exception as exc:
            line.append("power: PATH-EXCEPTION %s" % exc)
        try:
            xml = ui()
            with open(os.path.join(d, "c28_%s.xml" % name), "w", encoding="utf-8") as f:
                f.write(xml)
            seen = texts(xml)
            line.append("texts(%d): %s" % (len(seen), " | ".join(seen[:14])))
        except Exception as exc:
            line.append("ui: PATH-EXCEPTION %s" % exc)
        with open(c28_log, "a", encoding="utf-8") as f:
            f.write("\n".join(line) + "\n")
        return "\n".join(line)

    ensure_home()
    c28_step("00_home")
    # The lock control «اقفل الآن» lives in the drawer, so whatever screen is open when it is
    # tapped is the screen the app has to come back to. Locking from home made the check demand
    # «المرضى» of a screen that was never on display: it went red on 51954543781 while the app
    # behaved correctly. So stand on the patients screen first, and say which screen that was.
    tab, _ = find_scroll(cfg["tabToTapUnderLock"])
    if not tab and cfg.get("drawerOpener"):
        # at a big font the bar may keep the label only on the tab that is active, so the way to
        # the patients screen can be the drawer instead of the bar. Same screen either way.
        opener, _ = find_scroll(cfg["drawerOpener"])
        if opener:
            tap(*opener[0]["tap"])
            time.sleep(1.5)
            tab, _ = find_scroll(cfg["tabToTapUnderLock"])
    if not tab:
        check(cid, "lock_screen_usable", "NOT-TESTED",
              "no «%s» control to stand on before locking, so the landing could not be judged"
              % cfg["tabToTapUnderLock"], d)
        return
    tap(*tab[0]["tap"])
    time.sleep(1.5)
    c28_step("01_after_tab")
    under = texts(ui())
    want_screen = [cfg["expectedScreenText"]] + list(cfg.get("expectedScreenTextAliases") or [])
    if not any(any(w in x for w in want_screen) for x in under):
        check(cid, "lock_screen_usable", "NOT-TESTED",
              "could not reach «%s» before locking, so the landing could not be judged; on "
              "screen: %s" % (cfg["expectedTitleAfterUnlock"], " | ".join(under[:12])), d)
        return
    ok, why = lock_app(cfg)
    if ok is None:
        check(cid, "lock_screen_usable", "NOT-TESTED",
              "the lock control is not in this build: %s" % why, d)
        return
    if not ok:
        # شجرة الشاشة بعد القفل، على ثلاث وقفات: لو فيها «التطبيق مقفول» فالعيب إن التطبيق
        # بيرسم نص أسود على خلفية سودا؛ ولو فاضية أو فيها شاشة الخروج فالدوسة راحت غلط.
        for _i, _wait in enumerate((1.0, 2.0, 5.0)):
            time.sleep(_wait)
            try:
                _t = texts(ui())
            except Exception as _e:
                _t = ["<ui() failed: %s>" % _e]
            rec["c28_after_lock"].append({"after_s": round(_wait, 1), "texts": _t[:20]})
            shot(os.path.join(d, "shot_after_lock_%d.png" % (_i + 1)))
        # فحص بيفشل من غير صورة بيخلي الأحمر بلا دليل، وC15 بعد كده بيقول «ناقص» ويبان
        # عطل تاني وهو نتيجة. التلات صور بتتاخد قبل الحكم.
        for _n in ("shot_before.png", "shot_450ms.png", "shot_after.png"):
            shot(os.path.join(d, _n))
        check(cid, "lock_screen_usable", "FAIL", "the app did not lock: %s" % why, d)
        return

    def stop(detail):
        # الشجرة عند الحكم: الرسالة بتقول «مفيش نص القفل»، والشجرة بتقول إيه اللي كان
        # على الشاشة بدله.
        c28_step("99_at_fail")
        shot(os.path.join(d, "shot_after.png"))
        check(cid, "lock_screen_usable", "FAIL", detail, d)

    shot(os.path.join(d, "lock_01_locked.png"))
    c28_step("02_after_lock")
    t0 = texts(ui())
    if not lock_screen_shown(t0, cfg):
        return stop("the app is not showing «%s» nor any lock-screen text (%s), so the lock "
                    "screen was never reached"
                    % (cfg["lockedText"], " / ".join(LOCK_SCREEN_TEXTS)))
    spec = CFG.get("bottomNavSpec") or []
    drawn = sorted({x.strip() for x in t0 if x.strip() in spec})
    if len(drawn) >= 3:
        return stop("the bottom bar is still drawn on the lock screen: %s" % ", ".join(drawn))

    # **برومبت البصمة بيغطي شاشة القفل.** لما يكون فيه بصمة متسجلة، التطبيق بيفتح برومبت
    # النظام لوحده، ودوسة «بالباسورد» بتاعته هي أول حاجة المستخدم بيشوفها — وزرار
    # التطبيق نفسه («دخول بالباسورد») مستخبي ورا البرومبت. الفحص كان بيدوّر على زرار
    # التطبيق في الشاشة اللي فوق، فقال «مفيش زرار» على شاشة شغالة (api29-pixel2،
    # ٣١/١٢ ٩:١٥ م: الشاشة كانت `افتح My clinic | بصمة أو وش | بالباسورد`).
    # بنقفل البرومبت بدوسة «بالباسورد» بتاعته، وبعدها بنكمل زي الأول — الشرط ما اتليّنش:
    # لسه لازم خانة باسورد وكيبورد وزرار دخول.
    hits, _ = find_scroll(cfg["passwordRoute"])
    if not hits and any("بصمة أو وش" in x or "Touch the fingerprint sensor" in x for x in t0):
        neg = tap_first(["بالباسورد"], wait=1.8, swipes=0,
                        exclude_any=[cfg["passwordRoute"]])
        if neg:
            print("C28 prompt-dismissed with «بالباسورد»", flush=True)
            hits, _ = find_scroll(cfg["passwordRoute"])
    if not hits:
        return stop("no «%s» control on the lock screen, so the password route could not open"
                    % cfg["passwordRoute"])
    tap(*hits[0]["tap"])
    time.sleep(1.3)
    edits = [n for n in parse(ui())[0] if "EditText" in n["class"]]
    if not edits:
        return stop("the password route opened with no field to type in")
    tap_center(edits[0]["bounds"])
    time.sleep(1.2)
    if not ime_shown():
        return stop("the keyboard did not come up after tapping the password field, so the state "
                    "a person is actually in was never reached")
    xml = ui()
    with open(os.path.join(d, "ui_keyboard_open.xml"), "w", encoding="utf-8") as f:
        f.write(xml)
    shot(os.path.join(d, "lock_02_keyboard_open.png"))
    nodes, _ = parse(xml)
    sub = [n for n in nodes
           if ((n["text"] or "").strip() in cfg["submitLabels"]
               or (n["content-desc"] or "").strip() in cfg["submitLabels"])]
    if not sub:
        return stop("with the keyboard up there is no «%s» control on the screen at all"
                    % "/".join(cfg["submitLabels"]))
    label, lrect, box = _c28_button(xml, cfg["submitLabels"])
    itop = ime_top()
    cbot = _c28_keyboard_top(xml)
    kb = cbot if cbot is not None else itop
    ksrc = ("the app window ends at y=%d, where the keyboard starts" % cbot
            if cbot is not None else
            ("the keyboard window starts at y=%d" % itop if itop is not None else
             "no keyboard edge in the dump"))
    # `sh` is the shell helper. Naming the screen size `sw, sh` shadowed it and the typing step
    # died with «'int' object is not callable»: the check measured its four things and then
    # crashed on the one that types the password.
    scr_w, scr_h = _screen_size()
    rec = {"submit_label": label or (sub[0]["text"] or sub[0]["content-desc"] or "").strip(),
           "label_bounds": sub[0]["bounds"],
           "control_bounds": ("[%d,%d][%d,%d]" % box) if box else None,
           "ime_top": itop, "app_window_bottom": cbot, "keyboard_top": kb,
           "keyboard_top_source": ksrc, "screen": [scr_w, scr_h]}
    with open(os.path.join(d, "geometry.json"), "w", encoding="utf-8") as f:
        json.dump(rec, f, ensure_ascii=False, indent=1)
    if not box:
        return stop("the «%s» control reports no size, so it cannot be tapped where it is drawn"
                    % rec["submit_label"])
    if kb is not None and box[3] > kb:
        return stop("«%s» ends at y=%d but the keyboard starts at y=%d (%s): %d px of the control "
                    "are under the keyboard, so the keyboard has to be dismissed to tap it"
                    % (rec["submit_label"], box[3], kb, ksrc, box[3] - kb))
    if box[0] < 0 or box[2] > scr_w or box[1] < 0 or box[3] > scr_h:
        return stop("«%s» is not inside the screen: the control is [%d,%d][%d,%d] on a %dx%d "
                    "screen" % (rec["submit_label"], box[0], box[1], box[2], box[3],
                                scr_w, scr_h))
    rec["fully_above_keyboard"] = (kb is not None and box[3] <= kb)

    sh("input", "text", cfg["testPassword"])
    time.sleep(0.6)
    shot(os.path.join(d, "lock_03_typed.png"))
    tap((box[0] + box[2]) // 2, (box[1] + box[3]) // 2)
    time.sleep(2.0)
    after = texts(ui())
    shot(os.path.join(d, "lock_04_after_tap.png"))
    rec["after_texts"] = after[:25]
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump(rec, f, ensure_ascii=False, indent=1)
    if any(cfg["lockedText"] in x for x in after):
        return stop("the tap on «%s» at its own centre did not unlock the app; the screen still "
                    "says «%s»" % (rec["submit_label"], cfg["lockedText"]))
    rec["unlocked"] = True
    # No BACK here. On the root screen BACK exits the app — normal Android, and on run
    # 51956412057 it put the launcher on screen after a successful unlock, which the check then
    # reported as «did not come back to المرضى». What has to be true after an unlock is that the
    # app is still there and still on the screen it was locked on, so ask those two questions.
    fg = foreground_package()
    rec["foreground_after_unlock"] = fg
    rec["after_texts"] = after[:25]
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump(rec, f, ensure_ascii=False, indent=1)
    if fg and PKG not in fg:
        # **القراية دي بتغلط بعد فتح القفل.** على api34-pixel5 (رن 52613349892) الدوسة
        # فتحت التطبيق فعلًا — الكادر `c28_99_at_fail.png` بيوري درج التطبيق مفتوح فوق
        # «المرضى» والتاب الدهبي شغال — و`dumpsys window` رجّع اللانشر. سبب معقول: حوار
        # البصمة («Tap to cancel authentication» في `c28_02_after_lock.xml`) بياخد
        # التركيز لحظة وهو بيقفل، والقراية بتقع في اللحظة دي.
        #
        # فمش بنحكم من قراية واحدة: بنعيد القراية بعد ثانية، ولو لسه بتقول اللانشر
        # بنسأل الشجرة نفسها — تاب البار أو درج التطبيق على الشاشة دليل أقوى من
        # `mCurrentFocus`، لأنه نصوص التطبيق اللي هو بيرسمها.
        time.sleep(1.0)
        fg2 = foreground_package()
        rec["foreground_after_unlock_retry"] = fg2
        if fg2 and PKG in fg2:
            fg = fg2
        else:
            tree = texts(ui())
            bar = [x.strip() for x in tree if x.strip() in (CFG.get("bottomNavSpec") or [])]
            mine = any(cfg["drawerMarker"] in x or cfg["lockButton"] in x for x in tree)
            if len(bar) >= 3 or mine:
                rec["foreground_read_disagreed_with_the_screen"] = [fg, fg2]
                rec["screen_after_unlock"] = tree[:25]
            else:
                return stop("the app was not on screen after unlocking: the foreground was «%s» "
                            "(then «%s»), and the screen carries neither the bottom bar nor the "
                            "app's own drawer: %s" % (fg, fg2, " | ".join(tree[:12])))
    back_to_where_it_was = any(cfg["drawerMarker"] in x or cfg["lockButton"] in x for x in after)
    want_screen = [cfg["expectedScreenText"]] + list(cfg.get("expectedScreenTextAliases") or [])
    on_patients = any(any(w in x for w in want_screen) for x in after)
    rec["came_back_to_the_locked_state"] = back_to_where_it_was
    rec["patients_screen_after_unlock"] = on_patients
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump(rec, f, ensure_ascii=False, indent=1)
    if not (back_to_where_it_was or on_patients):
        return stop("the app is on screen after unlocking but not on the screen it was locked on: "
                    "%s" % " | ".join(after[:12]))
    if kb is None:
        kdetail = ("the keyboard edge could not be read from the dump, so what proves nothing was "
                   "covering it is that the tap at its centre unlocked the app")
    else:
        kdetail = ("the control ends at y=%d, above the keyboard at y=%d (%s)"
                   % (box[3], kb, ksrc))
    check(cid, "lock_screen_usable", "PASS",
          "locked while «%s» was on screen, and no bar drawn on the lock screen; «%s» is "
          "[%d,%d][%d,%d], %s; a tap at its centre with the right password unlocked, the app "
          "stayed in front (%s) and came back to the state it was locked in%s"
          % (cfg["expectedTitleAfterUnlock"], rec["submit_label"],
             box[0], box[1], box[2], box[3], kdetail, fg,
             (", with «%s» on screen" % cfg["expectedTitleAfterUnlock"])
             if on_patients else
             " (the drawer open over the screen it locked on, as it was; the bar shows «%s» "
             "active in it)" % cfg["expectedTitleAfterUnlock"])
          + ("" if not rec.get("foreground_read_disagreed_with_the_screen") else
             " — the window manager read «%s» first and the screen said otherwise; the screen "
             "was believed, and it says the app is there"
             % rec["foreground_read_disagreed_with_the_screen"][0]), d)


def run_biometric_lock():
    """C29: the lock screen with a fingerprint enrolled — is the print offered before the password?

    The doctor was shown a lock screen that asked for a password and asked whether it should
    offer his fingerprint first. That question can only be answered on a device that HAS a print:
    with none enrolled the app correctly falls back to the password route, and a green there
    would say nothing about the screen he will see. So the check enrols first, proves the
    enrolment from the sensor's own count, and only then locks the app and reads the lock screen.
    """
    cfg = CFG["lock"]
    cid = "C29"
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    enrolled, elog = enroll_fingerprint(d)
    rec = {"enrolment": elog, "enrolled": enrolled}
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump(rec, f, ensure_ascii=False, indent=1)
    if not enrolled:
        check(cid, "biometric_prompt_before_password", "NOT-TESTED",
              "ENV: no fingerprint could be enrolled on this device, so the lock screen cannot be "
              "judged on whether it offers one. Last steps: %s"
              % " || ".join(elog[-4:])[:400], d)
        return

    ensure_home()
    ok, why = lock_app(cfg)
    if ok is None:
        check(cid, "biometric_prompt_before_password", "NOT-TESTED",
              "a print is enrolled but the app has no lock control in this build: %s" % why, d)
        return
    if not ok:
        check(cid, "biometric_prompt_before_password", "NOT-TESTED",
              "a print is enrolled but the app did not lock: %s" % why, d)
        return
    time.sleep(2.0)
    shot(os.path.join(d, "lock_with_print.png"))
    t = texts(ui())
    prompt = [x for x in t if any(p in x for p in cfg["promptTexts"])]
    password_route = [x for x in t if cfg["passwordRoute"] in x]
    system_prompt = [x for x in t if any(k in x for k in
                                         ("Touch the sensor", "Fingerprint", "بصمة"))]
    rec.update({"lock_texts": t[:30], "prompt": prompt,
                "password_route": password_route, "system_prompt": system_prompt})
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump(rec, f, ensure_ascii=False, indent=1)
    if prompt or system_prompt:
        check(cid, "biometric_prompt_before_password", "PASS",
              "a print is enrolled (the sensor reports it) and the lock screen offers it before the "
              "password: %s" % " | ".join((prompt or system_prompt)[:4]), d)
    else:
        check(cid, "biometric_prompt_before_password", "FAIL",
              "a print is enrolled and the lock screen does not offer it: the screen says %s"
              % " | ".join(t[:14]), d)


def _fingerprint_count():
    """How many prints the sensor itself says it has. The only proof of enrolment accepted."""
    dump = sh("dumpsys", "fingerprint")
    m = re.search(r'"count"\s*:\s*(\d+)', dump)
    return int(m.group(1)) if m else 0


def run_biometric_armed():
    """C29b: lock, open once with the password, lock again, and photograph what the lock screen
    offers now.

    C29 photographs a fresh install: password only. That is not a missing feature — `bioMode` is
    null until `BioArm.armedFor(ctx, session.uid)` is true (App.kt:278), and the flag is written by
    the first successful password sign-in (Lock.kt:69, SignInScreen.kt:141, BioArm.kt). So the only
    honest way to answer «does the lock screen offer his fingerprint» is to walk the real path: type
    the password on the lock screen, which is the app arming the print itself, lock again, and look.

    Nothing is faked here. An earlier version wrote the arm flag into the app's prefs through
    run-as; it came back NOT-TESTED on 51969707103 because the demo build never writes the uid it
    would have named, and a flag the lane writes would not have been the doctor's path anyway. The
    password is the demo build's own, documented in docs/ACCEPTANCE.md.

    The two halves are judged separately in the detail: the screen offering the print, and the
    sensor actually unlocking the app.
    """
    cfg = CFG["lock"]
    cid = "C29b"
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    rec = {}

    def save():
        with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
            json.dump(rec, f, ensure_ascii=False, indent=1)

    if _fingerprint_count() < 1:
        enrolled, elog = enroll_fingerprint(d)
        rec["enrolment"] = elog
        rec["enrolled"] = enrolled
        save()
        if not enrolled:
            check(cid, "biometric_offered_once_armed", "NOT-TESTED",
                  "ENV: no print could be enrolled on this device, so the armed lock screen "
                  "cannot be judged. Last steps: %s" % " || ".join(elog[-4:])[:400], d)
            return
    rec["enrolled"] = True
    rec["prints"] = _fingerprint_count()

    ensure_home()
    ok, why = lock_app(cfg)
    if not ok:
        save()
        check(cid, "biometric_offered_once_armed", "NOT-TESTED",
              "the app did not reach its locked state, so the print could not be armed: %s" % why, d)
        return

    # 1. the doctor's own first step: the password, once. The app arms the print itself here.
    still, new, note = password_route(cfg, cfg["testPassword"], d, "first_login")
    rec["first_login"] = {"still_locked": still, "new": new[:10], "note": note}
    save()
    if still is None or still:
        check(cid, "biometric_offered_once_armed", "NOT-TESTED",
              "the password route did not open the app, so the print was never armed: %s; screen "
              "said %s" % (note, " | ".join((new or [])[:8]) or "nothing new"), d)
        return
    time.sleep(1.2)
    shot(os.path.join(d, "01_unlocked_by_password.png"))

    # 2. lock again and read what the screen offers now that the account has used its password.
    #
    # This does not go through lock_app(): lock_app waits for the app's own «التطبيق مقفول» text,
    # and with a print armed the system prompt can come up over that screen the instant the app
    # locks — 51970646705 read «did not lock» while the app may have locked perfectly well and put
    # the prompt on top of the very text the wait was looking for. So the evidence here is any of
    # the three states that mean the app is not open: its lock text, its own biometric control, or
    # the system prompt.
    hits, _lock_swipes, _lock_route = find_lock_control(cfg)
    if not hits:
        save()
        check(cid, "biometric_offered_once_armed", "NOT-TESTED",
              "after the password opened the app there was no «%s» control to lock it again, so the "
              "armed screen could not be reached" % cfg["lockButton"], d)
        return
    tap(*hits[0]["tap"])
    time.sleep(2.5)
    shot(os.path.join(d, "02_lock_after_password.png"))
    xml2 = ui()
    with open(os.path.join(d, "ui_lock_after_password.xml"), "w", encoding="utf-8") as f:
        f.write(xml2)
    t = texts(xml2)
    locked_now = any(cfg["lockedText"] in x for x in t)
    control = [x for x in t if any(a in x for a in
                                   [cfg["openWithBiometric"]] + cfg.get("openWithBiometricAliases", []))]
    prompt = [x for x in t if any(p in x for p in cfg["promptTexts"])]
    rec["second_lock"] = {"locked_text": locked_now, "control": control, "prompt": prompt}
    rec["lock_texts"] = t[:30]
    save()
    if not locked_now and not control and not prompt:
        check(cid, "biometric_offered_once_armed", "NOT-TESTED",
              "tapping «%s» left a screen that is none of the three locked states: %s"
              % (cfg["lockButton"], " | ".join(t[:14])), d)
        return

    if not prompt:
        # the app's own control: tap it and the system prompt follows
        hits2, _ = find_scroll(cfg["openWithBiometric"], max_swipes=1)
        if hits2:
            tap(*hits2[0]["tap"])
            time.sleep(2.5)
        shot(os.path.join(d, "03_prompt.png"))
        prompt = [x for x in texts(ui()) if any(p in x for p in cfg["promptTexts"])]
        rec["prompt_after_tap"] = prompt
        save()
    else:
        shot(os.path.join(d, "03_prompt.png"))

    # 3. the sensor, twice: the prompt takes the print in stages
    adb("emu", "finger", "touch", "1")
    time.sleep(2.5)
    adb("emu", "finger", "touch", "1")
    time.sleep(2.5)
    shot(os.path.join(d, "04_after_sensor.png"))
    fg = foreground_package()
    still_locked = is_locked(cfg)
    now = texts(ui())
    rec["foreground_after_sensor"] = fg
    rec["still_locked"] = still_locked
    rec["texts_after_sensor"] = now[:24]
    save()
    offered = (control or prompt or ["بصمة"])[0]
    on_screen, how = app_is_on_screen(fg, now, cfg)
    rec["app_on_screen_after_sensor"] = [on_screen, how]
    save()
    if on_screen and not still_locked:
        check(cid, "biometric_offered_once_armed", "PASS",
              "after one password login the lock screen offers «%s» (%s) and touching the sensor "
              "unlocked the app onto: %s%s"
              % (offered, "the system prompt was already up" if rec["second_lock"]["prompt"]
                 else "the app drew its own control", " | ".join(now[:4]),
                 "" if how == "the window manager" else
                 " (the window manager still named «%s»; the screen is what was believed, and it "
                 "shows the app)" % (fg or "?"))
              , d)
    else:
        check(cid, "biometric_offered_once_armed", "FAIL",
              "the lock screen offered the print («%s») but touching the sensor did not unlock it: "
              "foreground=%s still_locked=%s screen=%s"
              % (offered, fg or "?", still_locked, " | ".join(now[:8])), d)


def main():
    os.makedirs(OUT, exist_ok=True)
    if not APK or not os.path.exists(APK):
        check("C01b", "apk_present", "FAIL",
              "TRACE_APK is %r and does not exist, so nothing could be installed" % APK, "")
        write_summary(os.environ.get("GITHUB_SHA", ""), "none", "none")
        return 1
    sha = os.environ.get("GITHUB_SHA", "")
    import hashlib
    md5 = hashlib.md5(open(APK, "rb").read()).hexdigest()

    # حالة الشاشة والقفل في أول التشغيل، في كل حكم. الضغطة الصامتة والشاشة نايمة
    # أو الكيجارد فوقها بيدّوا نفس البصمة بالحرف: صفر تغيير وصور متطابقة. السطرين
    # دول بيخلوا الشك ينحل من الملف بدل ما يحتاج إعادة تشغيل.
    RUN_STATE["wakefulness"] = (sh("dumpsys", "power") or "").split("mWakefulness=")[-1][:40].strip()
    RUN_STATE["keyguard"] = next(
        (l.strip() for l in (sh("dumpsys", "window") or "").splitlines()
         if "mDreamingLockscreen" in l or "KeyguardShowing" in l or "showing=" in l), "")
    RUN_STATE["screen_size"] = "%sx%s" % _screen_size()

    boot = sh("getprop", "sys.boot_completed").strip()
    check("C05", "emulator_booted", "PASS" if boot == "1" else "FAIL",
          "sys.boot_completed=%s" % (boot or "empty"), "")
    if boot != "1":
        write_summary(os.environ.get("GITHUB_SHA", ""), md5, "unknown")
        return 1

    start_logs()
    sh("am", "force-stop", PKG)
    adb("uninstall", PKG)
    inst = adb("install", "-r", "-t", APK)
    ok = "Success" in inst
    if ok:
        grant_runtime_permissions()
    ver = ""
    if ok:
        dump = sh("dumpsys", "package", PKG)
        m = re.search(r"versionName=(\S+)", dump)
        ver = m.group(1) if m else ""
    # بصمة الملف اللي كنا ناويين نثبته مش دليل على اللي اتحط على الجهاز فعلاً.
    # بنقرا مسار الحزمة المثبتة ونعمل هاش لملفها هي.
    inst_md5 = ""
    if ok:
        path = sh("pm", "path", PKG).strip()
        m2 = re.search(r"package:(\S+\.apk)", path)
        if m2:
            out = sh("md5sum", m2.group(1)).strip()
            if out:
                inst_md5 = out.split()[0]
    same = (not inst_md5) or inst_md5 == md5
    check("C06", "install_and_identity", "PASS" if ok and same else "FAIL",
          ("installed %s versionName=%s md5=%s installed_md5=%s"
           % (PKG, ver, md5, inst_md5 or "unreadable"))
          if ok and same else
          (("the installed package does not match the APK: file md5 %s, installed md5 %s"
            % (md5, inst_md5)) if ok else inst.strip()[:200]), "")
    if not ok:
        write_summary(os.environ.get("GITHUB_SHA", ""), md5, "unknown")
        return 1

    sh("input", "keyevent", "KEYCODE_WAKEUP")
    sh("wm", "dismiss-keyguard")
    sh("settings", "put", "system", "screen_off_timeout", "1800000")
    sh("settings", "put", "global", "window_animation_scale", "1")

    def guarded(fn, cid, name):
        """One broken step must not cost the other verdicts: record it and carry on."""
        try:
            fn()
        except Exception as e:
            import traceback
            traceback.print_exc()
            d = os.path.join(OUT, cid)
            os.makedirs(d, exist_ok=True)
            with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
                json.dump({"check": cid, "verdict": "DRIVER_EXCEPTION", "error": str(e)},
                          f, ensure_ascii=False, indent=1)
            check(cid, name, "FAIL", "driver exception: %s" % e, d)

    # round 1: every path, from a cold install
    if want("paths"):
        for cfg in CFG["paths"]:
            guarded(lambda c=cfg: run_path(c, "round1", 1), cfg["id"], cfg["name"])

    if want("nav"):
        guarded(check_nav, "C17", "bottom_nav_matches_spec")
    if want("rx"):
        guarded(run_prescription, CFG.get("prescription", {}).get("id", "C19"), "prescription_screen")
    if want("money"):
        guarded(run_money, CFG.get("money", {}).get("id", "C20"), "payment_flow")
        guarded(run_visit_items, CFG.get("visits", {}).get("id", "C21"), "visit_items")
    if want("lock"):
        guarded(run_lock, CFG["lock"]["id"], "lock_holds_without_password")
        # شاشة القفل بقت من غير شريط، فـC12d (الشاشة اللي اتلمست تحت القفل) اتقاعد —
        # والحكم الجديد على العيب اللي الدكتور قابله: «دخول» على الشاشة والدوسة توصل.
        guarded(run_lock_button, CFG["lock"]["id"] + "e", "lock_button_tap_unlocks_at_font_13")
    if want("lockfix"):
        guarded(run_lock_fix, "C28", "lock_screen_usable")
    if want("keyboard"):
        guarded(check_keyboard_hides_bar, "C32", "bar_hides_when_keyboard_is_up")
    if want("bio"):
        guarded(run_biometric_lock, "C29", "biometric_prompt_before_password")
        guarded(run_biometric_armed, "C29b", "biometric_offered_once_armed")
    # C30 asks whether the build he would install reaches its first screen. On the demo package
    # there is no sign-in to reach, so running it there is a red that says nothing about the app
    # — and a red that always burns teaches everyone to ignore red.
    if want("real") and PKG != CFG["applicationId"]:
        guarded(run_real, "C30", "real_build_reaches_signin")
    elif want("real"):
        note("C30 skipped: package %s is the demo build, which has no sign-in screen" % PKG)

    # round 2: the same taps after force-stop and reopen, his own sequence
    if want("round2"):
        sh("am", "force-stop", PKG)
        time.sleep(2)
        for cfg in CFG["paths"]:
            guarded(lambda c=cfg: run_path(c, "round2", 2), cfg["id"] + "r2", cfg["name"] + " (round 2)")

    check_crash_scan()
    check_consistency()
    check_eye_shots()
    check_evidence()
    write_summary(sha, md5, ver)
    stop_logs()

    red = [r for r in RESULTS if r["status"].startswith("FAIL")]
    untested = [r for r in RESULTS if r["status"] == "NOT-TESTED"]
    # A check the emulator cannot raise is not the app failing: it is an instrument that cannot
    # disagree with anything. Those stay NOT-TESTED, they are named here and in the summary, and
    # they do not redden the run — a red job whose own tally says "0 failed" teaches everyone to
    # ignore red. Every other NOT-TESTED is a gap in the build and still fails the run.
    env_limited = [r for r in untested if r.get("env")]
    gaps = [r for r in untested if not r.get("env")]
    # Instrument rule: a lane that ends with no PASS at all did not measure anything. The real
    # lane once reported success while its own artifact said "nothing could be installed" — a
    # green job that measured nothing is worse than a red one, because someone relies on it.
    passed = [r for r in RESULTS if r["status"] == "PASS"]
    if not passed:
        note("gate: this lane produced no PASS verdict at all — it measured nothing, so it fails "
             "whatever its exit code was going to be")
        write_summary(sha, md5, ver)
        stop_logs()
        return 1
    if TAP_ERRORS:
        # ضغطة مش واصلة تفسّر فحص أحمر كاذب، فلازم تبان في اللوج مش في راس حد.
        note("gate: %d tap(s) failed to inject and were retried — first: (%d,%d) %s"
             % (len(TAP_ERRORS), TAP_ERRORS[0]["x"], TAP_ERRORS[0]["y"],
                TAP_ERRORS[0]["second"] or TAP_ERRORS[0]["first"]))
    note("gate: %d checks, %d failed, %d not tested (%d of them unmeasurable here: %s), %d gaps"
         % (len(RESULTS), len(red), len(untested), len(env_limited),
            ", ".join(r["id"] for r in env_limited) or "none", len(gaps)))
    return 0 if not red and not gaps else 1


if __name__ == "__main__":
    try:
        sys.exit(main())
    except Exception as e:
        import traceback
        traceback.print_exc()
        try:
            stop_logs()
        except Exception:
            pass
        # a run that died still owes a report: silence is what made the last failure unreadable
        try:
            check("C00", "driver_completed", "FAIL", "the driver aborted: %s" % e, "")
            write_summary(os.environ.get("GITHUB_SHA", ""), "unknown", "unknown")
        except Exception:
            pass
        print("::error::gate aborted: %s" % e, flush=True)
        sys.exit(1)


