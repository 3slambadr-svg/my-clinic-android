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


def ui():
    """The screen's own tree, with a system dialog cleared out of the way first.

    An ANR dialog («Pixel Launcher isn't responding / Close app / Wait») sits over the app and
    replaces the whole dump with three nodes — C17 then read `nav []` and failed a screen that
    was drawn correctly underneath. This has now cost three lanes in one night, so the dialog
    is cleared and the dump re-taken here, once, rather than being left to each caller.
    """
    global _IN_UI
    sh("uiautomator", "dump", "/sdcard/ui.xml")
    xml = sh("cat", "/sdcard/ui.xml")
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
        d = {k: e.get(k, "") for k in
             ("text", "content-desc", "class", "bounds", "clickable", "resource-id")}
        d["_i"] = idx
        nodes.append(d)
        parent[idx] = pi
        for c in list(e):
            walk(c, idx)

    walk(root, None)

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


def center(b):
    m = re.findall(r"\[(\d+),(\d+)\]", b or "")
    if len(m) < 2:
        return None
    (x1, y1), (x2, y2) = [(int(a), int(c)) for a, c in m[:2]]
    return ((x1 + x2) // 2, (y1 + y2) // 2)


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
        if not c:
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


def find_scroll(needle, field="any", max_swipes=4):
    """Look for a label, and scroll the container before concluding it is absent.

    Compose only composes what is on screen. A control below the fold does not exist as
    far as the accessibility tree is concerned, so "not found" without a scroll is a claim
    the driver has not earned. Returns (hits, swipes_used).
    """
    hits = find(ui(), needle, field=field)
    if hits:
        return hits, 0
    for i in range(1, max_swipes + 1):
        swipe_up()
        hits = find(ui(), needle, field=field)
        if hits:
            return hits, i
    # a control can also be above where the walk already scrolled to: the prescription header
    # with «طباعة» sits inside the scrolling column and leaves the tree once you scroll down.
    for i in range(1, max_swipes + 1):
        swipe_down()
        hits = find(ui(), needle, field=field)
        if hits:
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


def tap(x, y):
    """ضغطة، وفشلها مش صامت.

    `input tap` بيرجع سطر خطأ لو الحقن نفسه فشل (الجهاز تحت حمل، أو طابور الإدخال واقف).
    الكود ده كان بيرمي الخرج ويعدّي، فالسواق يفتكر إنه ضغط والشاشة ما اتغيرتش — ويقول
    "التاب مش شغال" وهو أصلاً مش واصل. الضغطة الفاشلة بتتعاد مرة، وبتتسجل.
    """
    note_tap(x, y)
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

def evaluate(xml, expect):
    t = texts(xml)
    missing, alias = [], {}
    for want in expect.get("all", []):
        if any(want in x for x in t):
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
        if any(want in x for x in seen):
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
    crashes = [l for l in sl["main"].splitlines() if "FATAL EXCEPTION" in l]
    crashes += [l for l in sl["events"].splitlines() if "am_crash" in l]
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
    if crashes or (died and not ok):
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


def check(cid, name, status, detail, evdir, synthetic=False, env=False):
    """Record one verdict. Also print how long the work since the previous verdict took,
    so a slow walk names the step that ate the minutes instead of being guessed at.

    env=True means the instrument could not raise the condition at all (the emulator has no
    fingerprint that can enrol). It stays NOT-TESTED and it is named in the summary, but it does
    not redden the run — see the tally in main()."""
    global _LAST_MARK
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


def go_tab(label, timeout=12.0):
    """Tap a bottom-nav label, choosing the lowest match (the nav bar sits at the bottom).

    The old version waited for the label to be on screen and called that success — but the label
    is the nav bar itself, so it was true before the tap and after it. A tab that never changed
    the screen came back as a clean pass and the next check failed on a screen it never reached.
    Now the screen has to actually change, and a tap that changes nothing is a refusal that says
    what was on screen.
    """
    if not find(ui(), label):
        dismiss_system_dialogs()
    hits = find(ui(), label)
    if not hits:
        return False, "label %s not on screen" % label
    before = screen_key()
    h0 = max(find(ui(), label) or hits, key=lambda x: x["tap"][1])
    # شريط التنقل على API 30 بيرجع بحجم صفر، فالمكان بيتحسب بالحساب. لو المكان غلط،
    # الضغطة بتروح على المحتوى والشاشة مبتتغيرش — والفحص كان بيقول "مش شغال" من غير
    # ما يقول ضرب فين. دلوقتي بنجرّب سلم راسي حوالين المكان، وبنكتب كل نقطة اتضربت.
    hh = screen_height()
    offsets = ((0, -int(hh * 0.02), int(hh * 0.02), -int(hh * 0.04), int(hh * 0.04))
               if h0.get("synthetic") else (0, 0))
    ime_before = ime_shown()
    if ime_before:
        close_ime()
        time.sleep(0.6)
    tried = []
    for dy in offsets:
        h = max(find(ui(), label) or hits, key=lambda x: x["tap"][1])
        x, y = h["tap"][0], h["tap"][1] + dy
        tried.append((x, y))
        tap(x, y)
        ok, ms, _ = wait_text([label], timeout)
        time.sleep(0.9)
        if screen_key() != before:
            return True, "tab %s tapped at (%d,%d) in %d ms" % (label, x, y, ms)
        dismiss_system_dialogs()
    return False, ("tapping «%s» changed nothing at %s (keyboard up before the tap: %s, placed by "
                   "arithmetic: %s) — a silent click, so the tab was never reached. On screen: %s"
                   % (label, ", ".join("(%d,%d)" % t for t in tried[:5]),
                      "yes" if ime_before else "no", "yes" if h0.get("synthetic") else "no",
                      " | ".join(texts(ui())[:10])[:300]))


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
        for attempt, opener in enumerate(("drawer", "workspace", "drawer_scrolled")):
            if opener == "drawer":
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

def ensure_home():
    """Come back to a known screen before the next path runs.

    A dialog left open by the previous path is not the next path's failure: without this,
    one open dialog turned C11, C17 and C12 into confident-looking failures that had nothing
    to do with the app.
    """
    anchor = CFG.get("homeAnchor") or CFG["paths"][0]["expect"]["all"][0]
    dismiss_system_dialogs()
    for _ in range(4):
        t = texts(ui())
        if any(anchor in x for x in t):
            return True
        if not any(CFG["bottomNavSpec"][0] in x for x in t):
            sh("input", "keyevent", "KEYCODE_BACK")   # a dialog is on top
            time.sleep(1.0)
            continue
        hits = find(ui(), CFG["bottomNavSpec"][0])
        if hits:
            tap(*max(hits, key=lambda h: h["tap"][1])["tap"])
            time.sleep(1.2)
            continue
        break
    sh("am", "force-stop", PKG)
    time.sleep(1.5)
    out = sh("cmd", "package", "resolve-activity", "--brief", "-a",
             "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", PKG)
    comp = [l.strip() for l in out.splitlines() if "/" in l]
    if comp:
        sh("am", "start", "-n", comp[-1])
        time.sleep(3)
    ok, _, _ = wait_text([anchor], 15.0)
    if not ok:
        dismiss_system_dialogs()
        ok, _, _ = wait_text([anchor], 15.0)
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

    for pre in cfg.get("pre", []):
        if pre.startswith("tab:"):
            ok, why = go_tab(pre[4:])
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
            shot(os.path.join(d, "shot_no_label.png"))
            check(cid, cfg["name"], "FAIL",
                  "«%s» is not on the screen we arrived at, and not after %d swipe(s) of the "
                  "container it lives in, tap not attempted" % (cfg["tap"], swipes), d)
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
    """(width, height) read once: parse() needs it on every dump and `wm size` is a shell call."""
    if not _SCREEN_CACHE:
        out = sh("wm", "size")
        m = re.search(r"(\d+)x(\d+)", out)
        if m:
            _SCREEN_CACHE["w"], _SCREEN_CACHE["h"] = int(m.group(1)), int(m.group(2))
        else:
            _SCREEN_CACHE["w"], _SCREEN_CACHE["h"] = 1080, 2400
    return _SCREEN_CACHE["w"], _SCREEN_CACHE["h"]


def screen_height():
    out = sh("wm", "size")
    m = re.search(r"(\d+)x(\d+)", out)
    return int(m.group(2)) if m else 2400


def screen_width():
    """عرض الشاشة الحقيقي — عشان السحبات والأحجام ماتكونش مكتوبة على مقاس جهاز واحد."""
    out = sh("wm", "size")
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

def lock_app(cfg):
    """Bring the app into its locked state from a real control.

    SPEC 2.6 puts the lock action in the drawer footer next to the sign-out, so the
    gate opens the drawer first when the control is not on the screen already.
    Returns (True|False|None, why): None means the control is not in this build yet,
    which is a missing button, not a broken lock.
    """
    hits, swipes = find_scroll(cfg["lockButton"], field=cfg.get("lockButtonVia", "any"))
    if not hits and cfg.get("drawerOpener"):
        opener, oswipes = find_scroll(cfg["drawerOpener"])
        if opener:
            tap(*opener[0]["tap"])
            time.sleep(1.5)
            hits, swipes = find_scroll(cfg["lockButton"], field=cfg.get("lockButtonVia", "any"))
            swipes += oswipes
    if not hits:
        return None, ("no control labelled «%s» on screen, and not after %d swipes of the "
                      "container it lives in" % (cfg["lockButton"], swipes))
    tap(*hits[0]["tap"])
    ok, ms, _ = wait_text([cfg["lockedText"]], 8.0)
    if ok:
        return True, "locked in %d ms from «%s»%s" % (
            ms, cfg["lockButton"],
            (" after %d swipe(s) to reach it" % swipes) if swipes else " without scrolling")
    return False, "tapping «%s» did not show «%s»" % (cfg["lockButton"], cfg["lockedText"])


def is_locked(cfg):
    return any(cfg["lockedText"] in x for x in texts(ui()))


def tap_first(labels, wait=2.0, swipes=3, exclude=None):
    """Tap the first control whose label is one of these.

    Settings' own wording drifts, so the caller supplies the variants instead of the driver
    guessing one. `exclude` keeps a submit tap from landing on the control that opened the
    form: «دخول» is a substring of «دخول بالباسورد», and tapping the route twice submits
    nothing.
    """
    for lab in labels:
        hits, _ = find_scroll(lab, max_swipes=swipes)
        hits = [h for h in hits if not (exclude and h["label"].strip() == exclude)]
        if hits:
            exact = [h for h in hits if h["label"].strip() == lab]
            tap(*(exact[0] if exact else hits[0])["tap"])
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
            tap(*center(edits[0]["bounds"]))
            time.sleep(0.3)
        sh("input", "text", pin)
        time.sleep(0.4)
        sh("input", "keyevent", "KEYCODE_ENTER")
        time.sleep(1.5)
    t = texts(ui())
    return not any(any(k in x for x in t) for k in KEYGUARD_HINTS)


def enroll_fingerprint(d):
    """Enrol a print on the emulator, by the shortest route that can be verified.

    Android 14's «Face & Fingerprint Unlock» entry opens FACE setup first on this image, and
    the face intro leads to a camera the emulator does not have, so that path was a dead end
    three runs in a row. The print is asked for by its own intent, then by its own component,
    the intro is agreed to, and the sensor is touched with the emulator's finger console
    command. The only proof accepted is the sensor's own count from dumpsys fingerprint.
    """
    ev = os.path.join(d, "enroll")
    os.makedirs(ev, exist_ok=True)
    log = []
    deadline = time.time() + 75.0
    sh("svc", "power", "stayon", "true")

    def enrolled_count():
        dump = sh("dumpsys", "fingerprint")
        m = re.search(r'"count"\s*:\s*(\d+)', dump)
        return int(m.group(1)) if m else 0

    def on_sensor():
        here = " | ".join(labels_now(16))
        return any(k in here for k in ("Touch the sensor", "Touch the fingerprint",
                                       "Move your finger", "بصمة", "Fingerprint enrolment"))

    def snap(tag):
        shot(os.path.join(ev, "%s.png" % tag))
        log.append("%s -> on screen: %s" % (tag, " | ".join(labels_now(14))[:300]))

    for cmd in (("cmd", "lock_settings", "set-pin", "1234"),
                ("locksettings", "set-pin", "1234")):
        out = sh(*cmd)
        log.append("%s -> %s" % (" ".join(cmd), (out or "no output").strip()[:120]))
    time.sleep(1)
    dismiss_keyguard()
    time.sleep(1)

    # 1. the enrolment screen by its own intent, then by its own component
    sh("am", "start", "-a", "android.settings.FINGERPRINT_ENROLL")
    time.sleep(3)
    snap("00_enroll_intent")
    if not on_sensor():
        sh("am", "start", "-n",
           "com.android.settings/.biometrics.fingerprint.FingerprintEnrollIntroduction")
        time.sleep(3)
        snap("01_enroll_component")

    def budget_left():
        return deadline - time.time()

    def tap_budget(labels, wait=2.0, swipes=1):
        """Tap one of these labels, but never spend the whole budget looking for it."""
        for lab in labels:
            if budget_left() < 6:
                log.append("no time left to look for «%s»" % lab)
                return None
            hits, _ = find_scroll(lab, max_swipes=swipes)
            if hits:
                tap(*hits[0]["tap"])
                time.sleep(wait)
                return lab
        return None

    # 2. agree to the intro until the sensor is on screen. Two labels and one swipe each: the
    # first version asked eleven labels with two swipes and burned two minutes not finding them.
    for i in range(2):
        if on_sensor():
            break
        if budget_left() < 8:
            log.append("enrolment stopped at its ceiling during the intro")
            sh("input", "keyevent", "KEYCODE_HOME")
            return False, log
        got = tap_budget(["I AGREE", "Add fingerprint"], wait=2.0, swipes=1)
        log.append("intro %d -> %s" % (i, got or "not found"))
        if not got:
            break

    # 3. the settings flow asks for the device PIN before it will talk to the sensor. Type it,
    # then submit, then prove the screen actually moved on: a filled field that nobody
    # submitted looks exactly like a failed enrolment.
    before_texts = set(texts(ui()))
    edits = [n for n in parse(ui())[0] if "EditText" in n["class"]]
    if not on_sensor() and edits:
        tap(*center(edits[0]["bounds"]))
        time.sleep(0.5)
        type_text("1234")
        time.sleep(0.8)
        sh("input", "keyevent", "KEYCODE_ENTER")
        time.sleep(1.0)
        got = tap_budget(["Continue", "Next", "OK", "Done"], wait=2.0, swipes=1)
        after_texts = set(texts(ui()))
        log.append("pin submit -> %s; screen changed: %s"
                   % (got or "no button matched", "yes" if after_texts != before_texts else "no"))
        snap("03_after_pin")
        if after_texts == before_texts:
            # the keyboard can cover the button; try the IME action, then look again
            sh("input", "keyevent", "KEYCODE_ENTER")
            time.sleep(1.5)
            log.append("pin enter -> screen changed: %s"
                       % ("yes" if set(texts(ui())) != before_texts else "no"))

    # 4. touch the sensor, but only when a sensor screen is actually up: fourteen blind touches
    # on the wrong screen cost twenty seconds and prove nothing.
    if budget_left() < 10:
        log.append("enrolment stopped at its ceiling before the sensor stage")
        sh("input", "keyevent", "KEYCODE_HOME")
        return False, log
    if not on_sensor():
        log.append("no sensor screen after the intro and the PIN step: not touching blind. "
                   "On screen: %s" % " | ".join(labels_now(10))[:200])
        snap("04_no_sensor")
        sh("input", "keyevent", "KEYCODE_HOME")
        return False, log
    snap("04_sensor")
    for _ in range(12):
        adb("emu", "finger", "touch", "1")
        time.sleep(0.7)
        if enrolled_count() > 0 or budget_left() < 4:
            break
    tap_budget(["Done", "Finish"], wait=1.5, swipes=1)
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
    tap(*center(edits[0]["bounds"]))
    time.sleep(0.4)
    sh("input", "keyevent", "KEYCODE_MOVE_END")
    dev_sh("for i in $(seq 1 24); do input keyevent 67; done")
    time.sleep(0.4)
    left = _edit_text()
    if left:
        return None, [], ("the password field still holds %d characters after clearing it, so "
                          "typing would append to a stale attempt" % len(left))
    sh("input", "text", password)
    time.sleep(0.5)
    typed = _edit_text()
    # advisory, not a gate: a password field may report its content masked or empty, and the
    # verdict here belongs to whether the app unlocked, not to what the tree says the field holds
    typed_note = ("the field read %d characters after typing %d"
                  % (len(typed or ""), len(password)))
    shot(os.path.join(d, "shot_%s_filled.png" % tag))
    if not tap_first(cfg["submitLabels"], wait=2.5, swipes=1, exclude=cfg["passwordRoute"]):
        sh("input", "keyevent", "KEYCODE_ENTER")
        time.sleep(2.5)
    after = texts(ui())
    new = [x for x in after if x not in before]
    shot(os.path.join(d, "shot_%s_after.png" % tag))
    return (any(cfg["lockedText"] in x for x in after), new,
            "typed and submitted; %s" % typed_note)


def run_lock():
    cfg = CFG["lock"]
    d = os.path.join(OUT, cfg["id"])
    os.makedirs(d, exist_ok=True)
    rec = {}

    enrolled, elog = enroll_fingerprint(d)
    rec["enrolment"] = elog
    ensure_home()

    ok, why = lock_app(cfg)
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
    if hits:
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
            if still and new:
                check(cfg["id"] + "c", "wrong_password_stays_locked", "PASS",
                      "a wrong password kept the lock and said: %s" % " | ".join(new[:4]), d)
            elif still:
                check(cfg["id"] + "c", "wrong_password_stays_locked", "FAIL",
                      "a wrong password kept the lock but said nothing: no reason on screen", d)
            else:
                check(cfg["id"] + "c", "wrong_password_stays_locked", "FAIL",
                      "a wrong password unlocked the app: anyone holding the phone is inside", d)

            # 4. the right password opens the screen that was tapped under the lock
            still, new, note = password_route(cfg, cfg["testPassword"], d, "right")
            t = texts(ui())
            on_target = any(cfg["expectedScreenText"] in x for x in t)
            rec["right_password"] = {"still_locked": still, "on_target": on_target, "texts": t[:12]}
            shot(os.path.join(d, "shot_after_unlock.png"))
            if still is None:
                check(cfg["id"] + "d", "right_password_opens_tapped_screen", "NOT-TESTED", note, d)
            elif still:
                check(cfg["id"] + "d", "right_password_opens_tapped_screen", "FAIL",
                      "the right password did not unlock the app. texts: %s" % " | ".join(t[:6]), d)
            elif on_target:
                check(cfg["id"] + "d", "right_password_opens_tapped_screen", "PASS",
                      "the right password opened «%s», the screen tapped under the lock"
                      % cfg["tabToTapUnderLock"], d)
            else:
                check(cfg["id"] + "d", "right_password_opens_tapped_screen", "FAIL",
                      "the right password unlocked the app but not onto «%s». texts: %s"
                      % (cfg["tabToTapUnderLock"], " | ".join(t[:6])), d)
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
        appeared, waited, _ = wait_text_any(dests, 8.0)
        shot(os.path.join(d, "shot_printer_list.png"))
        if not appeared:
            note("print: no destination (%s) appeared %d ms after «%s» — the sheet says: %s"
                 % (" | ".join(dests), waited, sel, " | ".join(texts(ui())[:12])[:240]))
        dest, dest_why = press(dests, max_swipes=2)
        if dest:
            time.sleep(2.5)
            digest(cid + "b", stage="after destination", buttons=button_labels(20))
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
    first = tap_first(cfg.get("saveLabels", ["Save"]), wait=3.0, swipes=2)
    digest(cid + "b", stage="first tap", got=first or "none", top=top_activity()[:70],
           buttons=button_labels(12))
    shot(os.path.join(d, "shot_save_picker.png"))
    second = tap_first(cfg.get("saveLabels", ["Save"]), wait=3.0, swipes=2)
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
              "in the 12 s after the save", d)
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


def press(labels, max_swipes=1, above=None, exclude=None):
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
    for lab in labels:
        hits, used = find_scroll(lab, max_swipes=max_swipes)
        LAST_PRESS["swipes"] = max(LAST_PRESS["swipes"], used)
        for h in hits:
            if exclude and h["label"].strip() == exclude:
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
            tap(*h["tap"])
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
    time.sleep(2.0)
    shot(os.path.join(d, "shot_balance_%s.png" % tag))
    lines = texts(ui())
    for line in lines:
        norm = line.translate(AR_DIGITS)
        m = re.search(r"الرصيد\s*:?\s*(عليه|له)?\s*([\d,]+(?:\.\d+)?)", norm)
        if m:
            val = float(m.group(2).replace(",", ""))
            return -val if m.group(1) == "له" else val
    # الملف بعد إعادة الشكل بيعرض الرصيد في مربع «المتبقي عليه» / «رصيد له» / «مسدد»،
    # والقيمة سطر لوحدها تحته — مش سطر «الرصيد: عليه ٢٠٠ ج.م» زي الأول.
    for i, line in enumerate(lines):
        norm = line.translate(AR_DIGITS)
        if "مسدد" == norm.strip() and "القديم كله متسدد" not in norm:
            return 0.0
        if "المتبقي عليه" in norm or "رصيد له" in norm:
            sign = -1.0 if "رصيد له" in norm else 1.0
            for nxt in lines[i:i + 4]:
                m2 = re.search(r"([\d,]+(?:\.\d+)?)\s*ج", nxt.translate(AR_DIGITS))
                if m2:
                    return sign * float(m2.group(1).replace(",", ""))
    near = [l for l in lines if "رصيد" in l][:3]
    print("BALANCE unreadable on «%s»: %s"
          % (name, " | ".join(near) if near else "no line on the screen carries «رصيد»"), flush=True)
    return None


# الصف اللي عليه «اتمسح» مش دفعة: التطبيق بيسيب الصف الممسوح معروض كأثر، والحذف نفسه
# لسه في الطابور («اتمسحت من الجهاز — والمسح مستني يتبعت»). عدّه كصف حي هو اللي خلّى
# C20g يقرا حذف صح على إنه صف زيادة: الباقي رجع 200 والفلوس صح، والعدّ هو اللي غلط.
DELETED_MARKS = ("اتمسح",)


def _is_tombstone(row_texts):
    joined = " ".join(row_texts)
    return any(m in joined for m in DELETED_MARKS)


# كارت الشهر على شاشة المدفوعات: الرقم وعدد الدفعات. لو الحذف نصّه نجح (المبلغ اتشال
# والعدّ لأ) الكارت بيتغيّر — فمقارنته قبل وبعد بتقيس اللي المستخدم بيشوفه، مش عدّ صفوف.
MONTH_CARD = "تحصيل الشهر"


def month_card():
    """«تحصيل الشهر | 450 ج.م | دفعتين» — النصوص التلاتة اللي بعد عنوان الكارت."""
    t = texts(ui())
    for i, line in enumerate(t):
        if MONTH_CARD in line:
            return " | ".join(t[i:i + 3])
    return None


def method_rows(cfg, max_swipes=3):
    """Rows on the payments list that carry the chosen method. Never called while a dialog
    is open: a chip inside the dialog reads exactly like a row and once did.

    The count walks the list. Counting one viewport read 0 -> 0 on the small lane while the
    verdict's own texts showed the payment on the screen: the row had been added below the
    fold, and check f forty lines below already swiped for exactly that reason. Returns
    (rows, swipes). A row carrying the deleted marker is not counted: it is a tombstone.
    """
    return rows_below_fold(lambda x: (not _is_tombstone(x)) and cfg["method"] in x, max_swipes)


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
    month_before = month_card()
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
    moved = None if mid is None else round(before - mid, 2)
    if mid is None:
        check(ids["d"], names["d"], "FAIL", "the balance could not be read after the save", d)
    else:
        check(ids["d"], names["d"],
              "PASS" if abs(moved - amount) < 0.01 else "FAIL",
              "balance %s -> %s, moved %s, recorded %s" % (before, mid, moved, amount), d)

    ensure_home()
    open_nav(cfg["navPayments"], d, "payments_ack")
    t = texts(ui())
    check(ids["e"], names["e"],
          "PASS" if any(cfg["ackedWord"] in x for x in t) else "FAIL",
          ("the row reads «%s»" % cfg["ackedWord"]) if any(cfg["ackedWord"] in x for x in t)
          else "no row reads «%s»; state words on screen: %s"
               % (cfg["ackedWord"], " | ".join([x for x in t if "حفظ" in x or "تبعت" in x][:4]) or "none"), d)

    # «مدفوعات النهاردة» في الصفحة وضع من أوضاع الحسابات، مش كارت في الشاشة الافتراضية —
    # فالسؤال بقى على شاشة المدفوعات: الدفعة اللي اتسجلت بتظهر في فلوس النهاردة هناك؟
    # الفحص بيدوّر على سطر واحد فيه الاسم والطريقة والمبلغ، مش على المبلغ في أي مكان في
    # الشاشة: «50» موجودة جوّه «500» في إجمالي الشهر، والمطابقة الجزئية كانت هتنجح غلط.
    def payment_row(t):
        for i, x in enumerate(t):
            if name in x:
                window = t[i:i + 6]
                if any(cfg["method"] in y for y in window) and any(y.strip() == cfg["amount"] for y in window):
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
    rows_after_delete = len(method_rows(cfg))
    after = patient_balance(name, d, "deleted")
    # الحذف مش «الصف اختفى»: التطبيق بيسيب الصف وعليه «اتمسح» لحد ما الحذف يتبعت، وده
    # نفس مبدأ «المسح مستني يتبعت» في الشاشة. اللي بيتقاس: الفلوس رجعت زي ما كانت،
    # والصف عليه علامة مسح. صف حي بدل الممسوح بيفضل أحمر، فالحكم ده مش أضعف من العدّ.
    tomb = any(m in t for t in texts(ui()) for m in DELETED_MARKS)
    money_back = after is not None and abs(after - before) < 0.01
    month_after = month_card()
    month_same = (month_before is not None and month_after == month_before)
    check(ids["g"], names["g"],
          "PASS" if (money_back and tomb and month_same) else "FAIL",
          ("the balance is back to %s, the row is marked deleted, and the month card is unchanged "
           "(%s) - a tombstone stays on screen until the delete is sent"
           % (before, month_before)) if (money_back and tomb and month_same)
          else "after delete: balance %s (was %s), rows %d -> %d, deleted marker on screen=%s, "
               "month card %r -> %r; delete press: %s; confirm: %s"
               % (after, before, rows_now, rows_after_delete, tomb, month_before, month_after,
                  why_delete, confirmed), d)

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
    exp = cfg["expect"]

    def _visits_missing(rows=None):
        rows = _rows() if rows is None else rows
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
        return rows, miss

    # التاب بيتعاد رسمه بعد الضغط، والقراءة الفورية بتشوف نصه القديم. بنستنى لحد ما
    # السطور تظهر (أو تلات ثواني) قبل ما نحكم — مش بنقرا مرة واحدة ونقول ناقص.
    t0 = time.time()
    while True:
        lines, missing = _visits_missing()
        if not missing or time.time() - t0 > 3.0:
            break
        time.sleep(0.6)

    # وبعدين بنمشي الصفحة. السطور بتفتح تحت الهيدر ومربعات الفلوس وكارت الأزرار وكشف
    # الحساب، وCompose مابيحطش اللي برّه الشاشة في الشجرة — فالحكم على أول شاشة كان
    # بيقول «السطور ناقصة» والصفحة لسه ماسحبتهاش. عشر ثواني استنى في نفس المكان مش سحب.
    # والحكم على الصفحة كلها مش على آخر شاشة: سطرين الخدمة والخصم والصافي ممكن مايجتمعوش
    # في شاشة واحدة على الخط الكبير، فاللي بيتراكم عبر السحب هو اللي بيتحاكم.
    visit_swipes = 0
    if missing:
        seen_rows = list(lines)

        def _walk_complete():
            seen_rows.extend(_rows())
            return (not _visits_missing(seen_rows)[1]), None

        _, visit_swipes, _ = read_below_fold(_walk_complete, max_swipes=3, restore=False)
        lines, missing = _visits_missing(seen_rows)
    shot(os.path.join(d, "shot_visits.png"))
    save_tree(os.path.join(d, "ui_visits.xml"))
    rec({"stage": "visits", "visit_swipes": visit_swipes,
         "visit_lines_absent_after_walk": bool(missing),
         "visit_lines_seen": lines[:24]})
    if missing:
        stop_at("e", "the الزيارات tab is missing %s after %d swipe(s) of the file, so they are not "
                 "on the page and not merely below the first screen. It says: %s"
                 % ("; ".join(missing), visit_swipes, " | ".join(lines[:24])[:500]))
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


# ---------------------------------------------------------------- bookings

def run_bookings():
    """The bookings screen: the queue, the action sheet, the status path, «خلص وحساب»,
    the cancel and delete dialogs, and a new booking with no service.

    Written to judge only what it can see: each step reads the screen back before the next
    one runs, and a miss stops the rest as NOT-TESTED with a screenshot instead of letting
    a verdict about the wrong screen travel down the chain.
    """
    B = CFG.get("bookings", {})
    cid = B.get("id", "C26")
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    ids = {k: cid + k for k in "abcdefghi"}
    names = {"a": "queue_renders", "b": "action_sheet_lists_actions",
             "c": "arrive_moves_the_row", "d": "chair_moves_the_row",
             "e": "checkout_opens_with_totals", "f": "partial_payment_recorded",
             "g": "no_show_keeps_the_row", "h": "delete_removes_the_row",
             "i": "new_booking_without_service"}
    order = "abcdefghi"

    def stop_at(k, detail):
        check(ids[k], names[k], "FAIL", detail, d)
        for later in order[order.index(k) + 1:]:
            check(ids[later], names[later], "NOT-TESTED",
                  "stopped at %s: %s" % (names[k], detail), d)

    def good(k, detail):
        check(ids[k], names[k], "PASS", detail, d)

    def on_queue(tag):
        ensure_home()
        go_tab(B["tab"])
        time.sleep(1.8)
        shot(os.path.join(d, "shot_%s.png" % tag))
        return texts(ui())

    def open_row(patient, tag):
        hits, _ = find_scroll(patient, max_swipes=3)
        if not hits:
            return None
        tap(*hits[0]["tap"])
        time.sleep(1.8)
        shot(os.path.join(d, "shot_%s.png" % tag))
        return texts(ui())

    def press_and_settle(label, tag, swipes=2):
        pressed, why = press([label], max_swipes=swipes)
        time.sleep(2.5)
        shot(os.path.join(d, "shot_%s.png" % tag))
        return pressed, why

    def press_exact(label, tag):
        """Press the node whose whole text is the label.

        «لم يحضر» is also inside the cancel dialog's hint sentence (««لم يحضر» = كان متوقع
        ومجاش…»), and a contains-match tapped the sentence: the dialog stayed open and the
        next step judged a screen that had never changed. Only an exact node counts here.
        """
        nodes, _ = parse(ui())
        for n in nodes:
            if (n["text"] or "").strip() == label:
                c = center(n["bounds"])
                if c is None:
                    continue
                tap(*c)
                time.sleep(2.5)
                shot(os.path.join(d, "shot_%s.png" % tag))
                return True, "exact node «%s» at (%d,%d)" % (label, c[0], c[1])
        shot(os.path.join(d, "shot_%s.png" % tag))
        return False, ("no node whose whole text is «%s»; on screen: %s"
                       % (label, " | ".join(texts(ui())[:14]) or "nothing"))


    def dismiss_banner():
        """Press «تمام» on the result banner.

        The banner repeats the words the row is judged on («الحجز اتحذف — هدى فتحي»,
        «اتسجل «لم يحضر»»), and three checks in this stage passed or failed on that echo.
        Dismissing it first means only the queue itself can satisfy the next assertion.
        """
        nodes, _ = parse(ui())
        for n in nodes:
            if (n["text"] or "").strip() == B["bannerOk"]:
                c = center(n["bounds"])
                if c is not None:
                    tap(*c)
                    time.sleep(1.6)
                    shot(os.path.join(d, "shot_banner_dismissed.png"))
                    return True
        return False

    def counter_sum():
        """How many bookings the day's counters say there are, added up.

        This is the app's own state, not a sentence it printed: a booking that was deleted
        lowers it by one, a booking that was saved raises it by one, and neither answer
        depends on the patient's name appearing anywhere.
        """
        total = 0
        for x in texts(ui()):
            m = re.match(r"^\s*(\d+)\s+(محجوز|في الانتظار|خلص|لم يحضر|ملغي)\s*$", x or "")
            if m:
                total += int(m.group(1))
        return total

    def no_show_counter():
        for x in texts(ui()):
            if re.match(r"^\s*\d+\s+لم يحضر\s*$", x or ""):
                return True
        return False

    def joined(t):
        return " | ".join(t)

    first, second = B["firstPatient"], B["secondPatient"]

    # a) the queue itself
    t = on_queue("queue")
    j = joined(t)
    want = [B["dayPrev"], B["searchLabel"], B["countBooked"], B["countWaiting"], B["countDone"]]
    missing = [w for w in want if w not in j]
    if missing:
        stop_at("a", "the bookings queue is missing %s. The screen says: %s"
                % (" | ".join(missing), j[:400] or "nothing"))
        return
    good("a", "the queue shows the day bar, the search field and the three counters")

    # b) the action sheet
    s = open_row(first, "sheet")
    if s is None:
        stop_at("b", "no row carrying «%s» on the queue, so the sheet could not be opened" % first)
        return
    sj = joined(s)
    want = [B["arrive"], B["edit"], B["openFile"], B["cancel"], B["delete"]]
    missing = [w for w in want if w not in sj]
    if missing:
        stop_at("b", "the sheet for «%s» is missing %s. The screen says: %s"
                % (first, " | ".join(missing), sj[:400]))
        return
    good("b", "the sheet carries «%s», «%s», «%s», «%s» and «%s»"
         % (B["arrive"], B["edit"], B["openFile"], B["cancel"], B["delete"]))

    # c) «وصل»
    pressed, why = press_and_settle(B["arrive"], "after_arrive")
    t = texts(ui())
    j = joined(t)
    if not pressed:
        stop_at("c", "«%s» was not pressed: %s" % (B["arrive"], why))
        return
    if B["arrived"] not in j:
        # a 768x1280 screen shows the banner and the cards and pushes the rows below the
        # fold: one swipe is what the doctor does, and the row's state is still judgeable
        swipe_up()
        time.sleep(1.2)
        shot(os.path.join(d, "shot_after_arrive_scrolled.png"))
        t = texts(ui())
        j = joined(t)
    if B["arrived"] not in j:
        stop_at("c", "after «%s» no row reads «%s». The screen says: %s"
                % (B["arrive"], B["arrived"], j[:400]))
        return
    good("c", "the row reads «%s» after «%s»" % (B["arrived"], B["arrive"]))

    # d) «دخل الكرسي»
    s = open_row(first, "sheet_chair")
    if s is None:
        stop_at("d", "the row for «%s» is gone after «وصل»" % first)
        return
    pressed, why = press_and_settle(B["chair"], "after_chair")
    t = texts(ui())
    j = joined(t)
    if not pressed:
        stop_at("d", "«%s» was not pressed: %s" % (B["chair"], why))
        return
    if B["inChair"] not in j:
        stop_at("d", "after «%s» no row reads «%s». The screen says: %s"
                % (B["chair"], B["inChair"], j[:400]))
        return
    good("d", "the row reads «%s» after «%s»" % (B["inChair"], B["chair"]))

    # e) «خلص وحساب» opens the checkout
    s = open_row(first, "sheet_checkout")
    if s is None:
        stop_at("e", "the row for «%s» is gone before the checkout" % first)
        return
    pressed, why = press_and_settle(B["checkout"], "checkout_dialog")
    t = texts(ui())
    j = joined(t)
    if not pressed:
        stop_at("e", "«%s» was not pressed: %s" % (B["checkout"], why))
        return
    missing = [w for w in (B["totalLabel"], B["paidLabel"], B["methodLabel"]) if w not in j]
    if missing:
        stop_at("e", "the checkout did not open: %s missing. The screen says: %s"
                % (" | ".join(missing), j[:400]))
        return
    good("e", "the checkout shows «%s», «%s» and «%s»"
         % (B["totalLabel"], B["paidLabel"], B["methodLabel"]))

    # f) a partial payment: clear the amount the dialog suggests, type 50, save
    field = field_by_id(B["paidTag"])
    if field is None:
        stop_at("f", "no field tagged %s in the checkout, so the amount could not be entered"
                % B["paidTag"])
        return
    tap(*field)
    time.sleep(0.5)
    sh("input", "keyevent", "KEYCODE_MOVE_END")
    for _ in range(4):
        sh("input", "keyevent", "KEYCODE_DEL")
    sh("input", "text", B["paidAmount"])
    time.sleep(0.6)
    got = field_text(B["paidTag"])
    shot(os.path.join(d, "shot_paid_filled.png"))
    digits = "".join(ch for ch in (got or "") if ch.isdigit() or ch == ".")
    if digits != B["paidAmount"]:
        stop_at("f", "the amount field reads «%s» after typing «%s»" % (got, B["paidAmount"]))
        return
    sh("input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.0)
    panel = ime_top()
    if panel is not None:
        sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.0)
    pressed, why = press_and_settle(B["save"], "after_checkout_save")
    t = texts(ui())
    j = joined(t)
    if not pressed:
        stop_at("f", "«%s» was not pressed: %s" % (B["save"], why))
        return
    if B["paidLabel"] in j:
        stop_at("f", "the checkout is still on screen after «%s», so nothing was saved. It says: %s"
                % (B["save"], j[:400]))
        return
    if B["done"] not in j:
        stop_at("f", "after saving the checkout no row reads «%s». The screen says: %s"
                % (B["done"], j[:400]))
        return
    ensure_home()
    go_tab(B["patientsTab"])
    time.sleep(1.5)
    hits, _ = find_scroll(first, max_swipes=3)
    if not hits:
        stop_at("f", "the row «%s» is gone from «%s»" % (first, B["patientsTab"]))
        return
    tap(*hits[0]["tap"])
    time.sleep(2.0)
    shot(os.path.join(d, "shot_patient_after_checkout.png"))
    pj = joined(texts(ui()))
    if B["paidAmount"] not in pj:
        stop_at("f", "the file of «%s» does not show «%s» anywhere after the payment: %s"
                % (first, B["paidAmount"], pj[:400]))
        return
    good("f", "the checkout closed the booking as «%s» and the %s payment is on «%s»'s file"
         % (B["done"], B["paidAmount"], first))

    # g) «لم يحضر» on the other booking
    t = on_queue("queue_before_noshow")
    s = open_row(second, "sheet_cancel")
    if s is None:
        stop_at("g", "no row carrying «%s» on the queue" % second)
        return
    pressed, why = press_and_settle(B["cancel"], "cancel_dialog")
    j = joined(texts(ui()))
    if not pressed:
        stop_at("g", "«%s» was not pressed: %s" % (B["cancel"], why))
        return
    if B["noShow"] not in j or B["cancelKind"] not in j:
        stop_at("g", "the cancel dialog does not offer «%s» and «%s». It says: %s"
                % (B["noShow"], B["cancelKind"], j[:400]))
        return
    pressed, why = press_exact(B["noShow"], "after_noshow")
    if not pressed:
        stop_at("g", "«%s» was not pressed: %s" % (B["noShow"], why))
        return
    dismissed = dismiss_banner()
    t = texts(ui())
    j = joined(t)
    if B["noShow"] not in j or not no_show_counter():
        stop_at("g", "after «%s» the day's list does not carry both a row reading «%s» and a "
                     "«لم يحضر» counter (banner dismissed=%s). The screen says: %s"
                % (B["noShow"], B["noShow"], dismissed, j[:400]))
        return
    good("g", "with the banner dismissed the day's list still carries «%s» and a «لم يحضر» counter"
         % B["noShow"])

    # h) delete it
    # the counters are read before the sheet opens: a dialog covers the queue, and a baseline
    # read through a dialog is 0 every time — that reported «0 -> 1, expected one fewer» on
    # a delete that had worked perfectly
    t = on_queue("queue_before_delete")
    before_delete = counter_sum()
    s = open_row(second, "sheet_delete")
    if s is None:
        stop_at("h", "the cancelled row for «%s» is gone before the delete" % second)
        return
    pressed, why = press_and_settle(B["delete"], "delete_dialog")
    j = joined(texts(ui()))
    if not pressed:
        stop_at("h", "«%s» was not pressed: %s" % (B["delete"], why))
        return
    if B["confirmDelete"] not in j:
        stop_at("h", "the delete dialog has no «%s». It says: %s" % (B["confirmDelete"], j[:400]))
        return
    pressed, why = press_and_settle(B["confirmDelete"], "after_delete")
    dismissed = dismiss_banner()
    t = texts(ui())
    j = joined(t)
    after_delete = counter_sum()
    still_listed = second in j
    if still_listed or after_delete != before_delete - 1:
        stop_at("h", "after «%s»: the day's counters went %d -> %d (expected one fewer) and the "
                     "name is %s on screen (banner dismissed=%s). The screen says: %s"
                % (B["confirmDelete"], before_delete, after_delete,
                   "still" if still_listed else "no longer", dismissed, j[:400]))
        return
    good("h", "the day's counters went %d -> %d and «%s» is gone from the list once the banner "
              "is dismissed" % (before_delete, after_delete, second))

    # i) a new booking with no service at all
    t = on_queue("queue_before_new")
    before_new = counter_sum()
    tag = field_by_id(B["newTag"])
    if tag is None:
        stop_at("i", "no control tagged %s on the bookings screen" % B["newTag"])
        return
    tap(*tag)
    time.sleep(2.0)
    shot(os.path.join(d, "shot_form.png"))
    j = joined(texts(ui()))
    if B["formMarker"] not in j:
        stop_at("i", "«%s» did not open: «%s» is not on screen. It says: %s"
                % (B["newTag"], B["formMarker"], j[:400]))
        return
    name_field = field_by_id(B["nameTag"])
    if name_field is None:
        stop_at("i", "the form has no field tagged %s" % B["nameTag"])
        return
    tap(*name_field)
    time.sleep(0.5)
    sh("input", "text", B["newName"])
    time.sleep(0.6)
    shot(os.path.join(d, "shot_form_filled.png"))
    sh("input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.0)
    panel = ime_top()
    if panel is not None:
        sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.0)
        panel = ime_top()
    pressed, why = press([B["saveBooking"]], max_swipes=2, above=panel)
    time.sleep(3.0)
    shot(os.path.join(d, "shot_after_new_booking.png"))
    if not pressed:
        stop_at("i", "«%s» was not pressed: %s. The screen says: %s"
                % (B["saveBooking"], why, " | ".join(texts(ui())[:14])))
        return
    dismissed = dismiss_banner()
    after_new = counter_sum()
    j = joined(texts(ui()))
    found = B["newNameText"] in j
    if not found:
        # a 768x1280 screen leaves no room for the list: one swipe is what the doctor does
        swipe_up()
        time.sleep(1.2)
        shot(os.path.join(d, "shot_after_new_booking_scrolled.png"))
        j = joined(texts(ui()))
        found = B["newNameText"] in j
    if after_new != before_new + 1:
        stop_at("i", "after «%s» the day's counters went %d -> %d (expected one more). The screen "
                     "says: %s" % (B["saveBooking"], before_new, after_new, j[:400]))
        return
    if not found:
        stop_at("i", "the counter says one more booking (%d -> %d) but «%s» is nowhere in the list, "
                     "even after a swipe (banner dismissed=%s). The screen says: %s"
                % (before_new, after_new, B["newNameText"], dismissed, j[:400]))
        return
    good("i", "the day's counters went %d -> %d and the new booking «%s» is on the list"
         % (before_new, after_new, B["newNameText"]))


# ---------------------------------------------------------------- bookings, part two
# C27 «ملغي» and C28 the permanent patient-file delete.
#
# Both stages create their own booking for a brand-new patient, so they do not depend on
# what C26 left behind: a stage that reads state another stage changed is a stage that
# reports the other stage's bugs.

def _bk_join(t):
    return " | ".join(t)


def _bk_counter_sum():
    """The day's counters added up — the app's own state, not a sentence it printed."""
    total = 0
    for x in texts(ui()):
        m = re.match(r"^\s*(\d+)\s+(محجوز|في الانتظار|خلص|لم يحضر|ملغي)\s*$", x or "")
        if m:
            total += int(m.group(1))
    return total


def _bk_counter(label):
    """One named counter's number, or None when the counter is not on screen at all."""
    for x in texts(ui()):
        m = re.match(r"^\s*(\d+)\s+" + label + r"\s*$", x or "")
        if m:
            return int(m.group(1))
    return None


def _bk_dismiss(B, d, tag):
    nodes, _ = parse(ui())
    for n in nodes:
        if (n["text"] or "").strip() == B["bannerOk"]:
            c = center(n["bounds"])
            if c is not None:
                tap(*c)
                time.sleep(1.6)
                shot(os.path.join(d, "shot_%s.png" % tag))
                return True
    return False


def _bk_on_queue(B, d, tag):
    ensure_home()
    go_tab(B["tab"])
    time.sleep(1.8)
    shot(os.path.join(d, "shot_%s.png" % tag))
    return texts(ui())


def _bk_open_row(name, d, tag):
    hits, _ = find_scroll(name, max_swipes=3)
    if not hits:
        return None
    tap(*hits[0]["tap"])
    time.sleep(1.8)
    shot(os.path.join(d, "shot_%s.png" % tag))
    return texts(ui())


def _bk_press_exact(label, d, tag, swipes=2):
    """Press the node whose whole text is the label.

    Contains-matching is what turned «لم يحضر» into a tap on the dialog's hint sentence
    and reported a screen that had never changed. Only an exact node counts.
    """
    for _ in range(swipes + 1):
        nodes, _ = parse(ui())
        for n in nodes:
            if (n["text"] or "").strip() == label:
                c = center(n["bounds"])
                if c is not None:
                    tap(*c)
                    time.sleep(2.5)
                    shot(os.path.join(d, "shot_%s.png" % tag))
                    return True, "exact node «%s»" % label
        swipe_up()
        time.sleep(1.0)
    shot(os.path.join(d, "shot_%s.png" % tag))
    return False, ("no node whose whole text is «%s»; on screen: %s"
                   % (label, _bk_join(texts(ui())[:14]) or "nothing"))


def _bk_new_booking(B, name, d, tag):
    """Save a booking for a brand-new patient with no service. Returns (ok, why)."""
    control = field_by_id(B["newTag"])
    if control is None:
        return False, "no control tagged %s on the bookings screen" % B["newTag"]
    tap(*control)
    time.sleep(2.0)
    shot(os.path.join(d, "shot_form_%s.png" % tag))
    if B["formMarker"] not in _bk_join(texts(ui())):
        return False, "«%s» did not open. The screen says: %s" % (
            B["formMarker"], _bk_join(texts(ui())[:14]))
    f = field_by_id(B["nameTag"])
    if f is None:
        return False, "the form has no field tagged %s" % B["nameTag"]
    tap(*f)
    time.sleep(0.5)
    sh("input", "text", name)
    time.sleep(0.6)
    shot(os.path.join(d, "shot_form_filled_%s.png" % tag))
    sh("input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.0)
    panel = ime_top()
    if panel is not None:
        sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.0)
        panel = ime_top()
    pressed, why = press([B["saveBooking"]], max_swipes=2, above=panel)
    time.sleep(3.0)
    shot(os.path.join(d, "shot_saved_%s.png" % tag))
    if not pressed:
        return False, "«%s» was not pressed: %s" % (B["saveBooking"], why)
    _bk_dismiss(B, d, "banner_%s" % tag)
    return True, "saved"


def run_cancel_kind():
    """«ملغي»: the cancel dialog's other branch.

    «لم يحضر» keeps its row and its counter. Whether «ملغي» does the same is a separate
    question about the same dialog, and the day's counters are the answer that matters —
    a cancelled booking that vanishes from the counters changes the day's money.
    """
    B = CFG.get("bookings", {})
    cid = "C27"
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    ids = {k: cid + k for k in "abcd"}
    names = {"a": "new_booking_lands", "b": "cancel_dialog_offers_both",
             "c": "cancelled_keeps_the_row", "d": "cancelled_has_its_own_counter"}
    order = "abcd"

    def stop_at(k, detail):
        check(ids[k], names[k], "FAIL", detail, d)
        for later in order[order.index(k) + 1:]:
            check(ids[later], names[later], "NOT-TESTED",
                  "stopped at %s: %s" % (names[k], detail), d)

    def good(k, detail):
        check(ids[k], names[k], "PASS", detail, d)

    name = B.get("cancelName", "ProbeCancel")

    # a) a booking of its own, so the counters start from something known
    _bk_on_queue(B, d, "queue_before")
    before = _bk_counter_sum()
    no_show_before = _bk_counter(B["noShow"]) or 0
    ok, why = _bk_new_booking(B, name, d, "new")
    if not ok:
        stop_at("a", "the new booking was not saved: %s" % why)
        return
    after_new = _bk_counter_sum()
    if after_new != before + 1:
        stop_at("a", "the day's counters went %d -> %d after saving «%s» (expected one more). "
                     "The screen says: %s"
                % (before, after_new, name, _bk_join(texts(ui())[:16])))
        return
    good("a", "the day's counters went %d -> %d when «%s» was saved" % (before, after_new, name))

    # b) the dialog offers both branches
    s = _bk_open_row(name, d, "sheet_cancel")
    if s is None:
        stop_at("b", "no row carrying «%s» on the queue" % name)
        return
    pressed, why = press([B["cancel"]], max_swipes=2)
    time.sleep(2.5)
    shot(os.path.join(d, "shot_cancel_dialog.png"))
    j = _bk_join(texts(ui()))
    if not pressed:
        stop_at("b", "«%s» was not pressed: %s" % (B["cancel"], why))
        return
    if B["noShow"] not in j or B["cancelKind"] not in j:
        stop_at("b", "the cancel dialog does not offer both «%s» and «%s». It says: %s"
                % (B["noShow"], B["cancelKind"], j[:400]))
        return
    good("b", "the cancel dialog offers «%s» and «%s»" % (B["noShow"], B["cancelKind"]))

    # c) «ملغي» itself: the row must stay, and so must its number in the counters
    pressed, why = _bk_press_exact(B["cancelKind"], d, "after_cancelled")
    if not pressed:
        stop_at("c", "«%s» was not pressed: %s" % (B["cancelKind"], why))
        return
    dismissed = _bk_dismiss(B, d, "banner_after_cancelled")
    t = texts(ui())
    j = _bk_join(t)
    after_cancel = _bk_counter_sum()
    if name not in j:
        swipe_up()
        time.sleep(1.2)
        shot(os.path.join(d, "shot_after_cancelled_scrolled.png"))
        j = _bk_join(texts(ui()))
    if name not in j or after_cancel != after_new:
        stop_at("c", "after «%s» the day's counters went %d -> %d (a cancelled booking that "
                     "keeps its row must keep its number) and «%s» is %s on the list "
                     "(banner dismissed=%s). The screen says: %s"
                % (B["cancelKind"], after_new, after_cancel,
                   "still" if name in j else "no longer", dismissed, j[:400]))
        return
    good("c", "with the banner dismissed the day's counters still read %d and «%s» is still "
              "on the list" % (after_cancel, name))

    # d) and it has its own counter, separate from «لم يحضر»
    cancelled_n = _bk_counter(B["cancelKind"])
    no_show_after = _bk_counter(B["noShow"]) or 0
    if not cancelled_n:
        stop_at("d", "there is no «%s» counter on the day even though a booking was cancelled "
                     "with it. The screen says: %s" % (B["cancelKind"], _bk_join(texts(ui())[:16])))
        return
    if no_show_after != no_show_before:
        stop_at("d", "the «%s» counter moved from %d to %d when a booking was cancelled as "
                     "«%s» — the two branches are counted together. The screen says: %s"
                % (B["noShow"], no_show_before, no_show_after, B["cancelKind"],
                   _bk_join(texts(ui())[:16])))
        return
    good("d", "the day carries a «%d %s» counter and the «%s» counter stayed at %d"
         % (cancelled_n, B["cancelKind"], B["noShow"], no_show_after))


def run_patient_file_delete():
    """Deleting the patient file from the queue: the file goes, and so must the booking.

    The old page's deletePatientFull removed the patient with their bookings; a file that
    disappears while its booking keeps a place in the day's queue is a queue entry with
    nobody behind it, and the counters would still count it.
    """
    B = CFG.get("bookings", {})
    cid = "C28"
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    ids = {k: cid + k for k in "abcde"}
    names = {"a": "new_booking_lands", "b": "file_opens_from_the_row",
             "c": "file_delete_dialog_offers_delete", "d": "patient_gone_from_the_list",
             "e": "booking_gone_from_the_queue"}
    order = "abcde"

    def stop_at(k, detail):
        check(ids[k], names[k], "FAIL", detail, d)
        for later in order[order.index(k) + 1:]:
            check(ids[later], names[later], "NOT-TESTED",
                  "stopped at %s: %s" % (names[k], detail), d)

    def good(k, detail):
        check(ids[k], names[k], "PASS", detail, d)

    name = B.get("filePatient", "ProbeFile")

    _bk_on_queue(B, d, "queue_before")
    before = _bk_counter_sum()
    ok, why = _bk_new_booking(B, name, d, "new")
    if not ok:
        stop_at("a", "the new booking was not saved: %s" % why)
        return
    after_new = _bk_counter_sum()
    if after_new != before + 1:
        stop_at("a", "the day's counters went %d -> %d after saving «%s» (expected one more). "
                     "The screen says: %s" % (before, after_new, name, _bk_join(texts(ui())[:16])))
        return
    good("a", "the day's counters went %d -> %d when «%s» was saved" % (before, after_new, name))

    # b) the row opens the patient's file
    s = _bk_open_row(name, d, "sheet_file")
    if s is None:
        stop_at("b", "no row carrying «%s» on the queue" % name)
        return
    pressed, why = press([B["openFile"]], max_swipes=2)
    time.sleep(2.5)
    shot(os.path.join(d, "shot_patient_file.png"))
    j = _bk_join(texts(ui()))
    if not pressed:
        stop_at("b", "«%s» was not pressed: %s" % (B["openFile"], why))
        return
    # the marker is the file's own header, not the tab strip: the tabs sit at the bottom of a
    # long file and are not composed until something scrolls to them. Judging "the file opened"
    # by a control below the fold reported five files that had opened perfectly.
    if B["fileMarker"] not in j or name not in j:
        stop_at("b", "the file of «%s» did not open: «%s» is not on screen. It says: %s"
                % (name, B["fileMarker"], j[:400]))
        return
    good("b", "the row opened the file of «%s» («%s» is on it)" % (name, B["fileMarker"]))

    # c) the delete control and its dialog
    pressed, why = _bk_press_exact(B["patientDelete"], d, "file_delete_dialog", swipes=2)
    if not pressed:
        stop_at("c", "the file carries no «%s» control: %s" % (B["patientDelete"], why))
        return
    j = _bk_join(texts(ui()))
    if B["patientDeleteConfirm"] not in j:
        stop_at("c", "the delete dialog has no «%s». It says: %s"
                % (B["patientDeleteConfirm"], j[:400]))
        return
    good("c", "«%s» opened a dialog carrying «%s»"
         % (B["patientDelete"], B["patientDeleteConfirm"]))

    # d) confirm: the file goes
    pressed, why = _bk_press_exact(B["patientDeleteConfirm"], d, "after_file_delete")
    if not pressed:
        stop_at("d", "«%s» was not pressed: %s" % (B["patientDeleteConfirm"], why))
        return
    time.sleep(2.0)
    j = _bk_join(texts(ui()))
    if name in j:
        stop_at("d", "after «%s» the name «%s» is still on screen. The screen says: %s"
                % (B["patientDeleteConfirm"], name, j[:400]))
        return
    good("d", "after «%s» the file of «%s» is gone from the patients list"
         % (B["patientDeleteConfirm"], name))

    # e) and the booking went with it
    _bk_on_queue(B, d, "queue_after")
    after = _bk_counter_sum()
    j = _bk_join(texts(ui()))
    if name in j:
        swipe_up()
        time.sleep(1.2)
        shot(os.path.join(d, "shot_queue_after_scrolled.png"))
        j = _bk_join(texts(ui()))
    if name in j or after != before:
        stop_at("e", "the file was deleted but the day's queue still carries «%s» and the "
                     "counters read %d (they were %d before the booking was made). The screen "
                     "says: %s" % (name, after, before, j[:400]))
        return
    good("e", "the day's counters went back to %d and «%s» is off the queue after the file "
              "was deleted" % (after, name))



def _bk_node_with(text_eq=None, contains=None):
    """The first node whose whole text equals, or contains, the string."""
    nodes, _ = parse(ui())
    for n in nodes:
        t = (n["text"] or "").strip()
        if text_eq is not None and t == text_eq:
            return n
        if contains is not None and contains in t:
            return n
    return None


def _bk_field_near(label):
    """The editable box for a labelled field that carries no test tag.

    The discount field in the booking form is the one control in this stage with no
    resource id, so it is found the way a person finds it: the box the label belongs to.
    Tried in order, and every attempt is reported, because "the field did not take the
    text" and "the driver typed into the wrong box" must not read the same in a verdict.
    """
    nodes, _ = parse(ui())
    lab = None
    for n in nodes:
        if (n["text"] or "").strip() == label:
            lab = n
            break
    if lab is None:
        return None, "no node labelled «%s» on the form" % label
    m = re.search(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", lab["bounds"] or "")
    if not m:
        return None, "the label «%s» has no bounds" % label
    lx1, ly1, lx2, ly2 = (int(m.group(i)) for i in (1, 2, 3, 4))
    best = None
    for n in nodes:
        cls = (n.get("class") or "").lower()
        if "edittext" not in cls and "textfield" not in cls:
            continue
        m2 = re.search(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", n["bounds"] or "")
        if not m2:
            continue
        x1, y1, x2, y2 = (int(m2.group(i)) for i in (1, 2, 3, 4))
        # the box sits on the label's row, or just under it
        if y2 < ly1 - 40 or y1 > ly2 + 80:
            continue
        if x2 < lx1 - 40 or x1 > lx2 + 40:
            continue
        c = center(n["bounds"])
        if c is None:
            continue
        if best is None or abs(c[1] - ly1) < abs(best[1] - ly1):
            best = c
    if best is None:
        return None, ("no editable box on the row of «%s»; on screen: %s"
                      % (label, _bk_join(texts(ui())[:14])))
    return best, "box beside «%s» at (%d,%d)" % (label, best[0], best[1])


def run_booking_discount():
    """A discount set inside the booking form, not at checkout.

    The old page lets the doctor put a service and a discount on the booking itself, and the
    checkout then opens on the discounted number. If the form's discount does not reach the
    booking, the doctor types 50 and the patient is charged the full price — the kind of
    wrong number nobody notices until the money does not add up.
    """
    B = CFG.get("bookings", {})
    cid = "C29"
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    ids = {k: cid + k for k in "abc"}
    names = {"a": "form_offers_service_and_discount",
             "b": "discount_moves_the_total",
             "c": "checkout_carries_the_discount"}
    order = "abc"

    def stop_at(k, detail):
        check(ids[k], names[k], "FAIL", detail, d)
        for later in order[order.index(k) + 1:]:
            check(ids[later], names[later], "NOT-TESTED",
                  "stopped at %s: %s" % (names[k], detail), d)

    def good(k, detail):
        check(ids[k], names[k], "PASS", detail, d)

    name = B.get("discountName", "ProbeDisc")
    gross = B.get("servicePick", "حشو · 400")
    discount = B.get("discountAmount", "50")
    net = B.get("netAfterDiscount", "350")

    _bk_on_queue(B, d, "queue_before")
    control = field_by_id(B["newTag"])
    if control is None:
        stop_at("a", "no control tagged %s on the bookings screen" % B["newTag"])
        return
    tap(*control)
    time.sleep(2.0)
    f = field_by_id(B["nameTag"])
    if f is None:
        stop_at("a", "the booking form did not open: no field tagged %s" % B["nameTag"])
        return
    tap(*f)
    time.sleep(0.5)
    sh("input", "text", name)
    time.sleep(0.6)
    sh("input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.0)

    # the service: the picker's own button carries the name and the price
    pressed, why = _bk_press_exact(B["addService"], d, "picker_open")
    if not pressed:
        stop_at("a", "«%s» was not pressed: %s" % (B["addService"], why))
        return
    j = _bk_join(texts(ui()))
    if gross not in j:
        stop_at("a", "the service picker does not carry «%s». It says: %s" % (gross, j[:400]))
        return
    pressed, why = _bk_press_exact(gross, d, "service_picked")
    if not pressed:
        stop_at("a", "«%s» was not pressed in the picker: %s" % (gross, why))
        return
    time.sleep(1.0)
    j = _bk_join(texts(ui()))
    missing = [w for w in ("خصم (اختياري)", "الإجمالي بعد الخصم") if w not in j]
    if missing:
        stop_at("a", "the form does not carry %s. It says: %s"
                % (" | ".join(missing), j[:400]))
        return
    good("a", "the form carries «%s» and «خصم (اختياري)» after picking «%s»"
         % ("الإجمالي بعد الخصم", gross))

    # the discount itself
    spot, why = _bk_field_near("خصم (اختياري)")
    if spot is None:
        stop_at("b", "the discount box could not be found: %s" % why)
        return
    tap(*spot)
    time.sleep(0.6)
    sh("input", "keyevent", "KEYCODE_MOVE_END")
    for _ in range(3):
        sh("input", "keyevent", "KEYCODE_DEL")
    sh("input", "text", discount)
    time.sleep(0.8)
    sh("input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.0)
    shot(os.path.join(d, "shot_discount_typed.png"))
    t = texts(ui())
    total_line = next((x for x in t if "الإجمالي بعد الخصم" in (x or "")), None)
    if total_line is None or net not in total_line:
        stop_at("b", "after typing %s in the discount the form's total reads «%s» (the net should "
                     "read %s). The form says: %s"
                % (discount, total_line or "no total line", net, _bk_join(t[:16])))
        return
    good("b", "typing %s in the discount moved the form's total to «%s»"
         % (discount, total_line.strip()))

    # the booking keeps it: the checkout opens on the discounted number
    panel = ime_top()
    if panel is not None:
        sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.0)
        panel = ime_top()
    pressed, why = press([B["saveBooking"]], max_swipes=2, above=panel)
    time.sleep(3.0)
    shot(os.path.join(d, "shot_saved.png"))
    if not pressed:
        stop_at("c", "«%s» was not pressed: %s" % (B["saveBooking"], why))
        return
    _bk_dismiss(B, d, "banner")
    s = _bk_open_row(name, d, "sheet_checkout")
    if s is None:
        stop_at("c", "the booking «%s» is not on the day's list after saving" % name)
        return
    pressed, why = press([B["checkout"]], max_swipes=2)
    time.sleep(2.5)
    shot(os.path.join(d, "shot_checkout.png"))
    if not pressed:
        stop_at("c", "«%s» was not pressed: %s" % (B["checkout"], why))
        return
    t = texts(ui())
    total_line = next((x for x in t if B["totalLabel"] in (x or "")), None)
    if total_line is None or net not in total_line:
        stop_at("c", "the checkout of «%s» reads «%s» (the discounted net should read %s). "
                     "It says: %s" % (name, total_line or "no total line", net, _bk_join(t[:16])))
        return
    good("c", "the checkout of «%s» carries the discounted net «%s»"
         % (name, total_line.strip()))


def run_visit_money():
    """Does the visits tab say what was paid and what is still owed on a visit?

    The old page prints, per visit, the price, «اتدفع» and «الباقي» (app.js:2250-2252). Without
    them the doctor sees what a visit cost and not what is left on it, which is the half of the
    row a man who runs the clinic's cash himself actually uses. This check fails on a build that
    prints the price and stops there, which is what the app did until now.
    """
    cfg = CFG.get("visits") or {}
    cid = "C31"
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    ids = {k: cid + k for k in "abcdef"}
    names = {"a": "visits_tab_reached", "b": "paid_amount_shown", "c": "remaining_amount_shown",
             "d": "visit_note_shown", "e": "delete_confirm_names_the_visit",
             "f": "deleted_visit_leaves_the_tab"}
    order = "abcdef"

    def stop_at(k, detail):
        check(ids[k], names[k], "FAIL", detail, d)
        for later in order[order.index(k) + 1:]:
            check(ids[later], names[later], "NOT-TESTED",
                  "stopped at %s: %s" % (names[k], detail), d)

    def good(k, detail):
        check(ids[k], names[k], "PASS", detail, d)

    def scroll_for(prefix, swipes=3):
        """The first node whose text starts with prefix, scrolling to look for it.

        The tab strip and its content sit at the bottom of a long patient file: on 768x1280
        they are not composed until something scrolls, and a check that reads once and says
        "not there" is measuring its own patience.
        """
        for i in range(swipes + 1):
            for x in texts(ui()):
                if (x or "").strip().startswith(prefix):
                    return x, i
            swipe_up()
            time.sleep(1.2)
        return None, swipes

    # a visit with one known service and no payment against it: net 400, paid nothing
    ensure_home()
    shot(os.path.join(d, "shot_before.png"))
    if not open_nav([CFG["bottomNavSpec"][2]], d, "patients"):
        for k in "abc":
            check(ids[k], names[k], "NOT-TESTED", "the patients screen could not be reached", d)
        return
    hits, _ = find_scroll(cfg["patient"])
    if not hits:
        stop_at("a", "no row for «%s» on the patients screen" % cfg["patient"])
        return
    tap(*hits[0]["tap"])
    time.sleep(2.0)
    pressed, why = press([cfg["newVisit"]])
    if not pressed:
        stop_at("a", "no «%s» control on the patient file: %s" % (cfg["newVisit"], why))
        return
    time.sleep(1.5)
    one = cfg["services"][0]
    # ملاحظة على الزيارة: عمود «ملاحظات» في جدول الصفحة
    note = cfg.get("noteText", "مراجعة حشو")
    # الحوار أطول من الشاشة: الملاحظات تحت السعر، فبتتكوّن بعد ما الحوار يتزحلق.
    # القراية مرة واحدة من غير سحب قال «مفيش خانة» على حوار فيه الخانة.
    # الحوار مش بيفتح `testTagsAsResourceId`، فالتاج مش بيوصل لـuiautomator أصلًا —
    # والخانة ظاهرة على الشاشة في صورة C31d. فبنلاقيها باللي مكتوب عليها، زي خانة
    # الخصم في C29، بدل ما نغيّر التطبيق عشان التاج يبان.
    note_label = cfg.get("noteLabel", "ملاحظات (اختياري)")
    note_field = field_by_id(cfg.get("noteTag", "visit_notes"))
    if note_field is None:
        note_field, why_note = _bk_field_near(note_label)
    note_typed = False
    note_why = ""
    if note_field is not None:
        tag = cfg.get("noteTag", "visit_notes")
        tap(*note_field)
        time.sleep(0.8)

        def _type(s):
            # %s هي المسافة في `adb shell input text`، والخانة بتتقرا بعد الكتابة
            # بدل ما نفترض إن الكلام وصل.
            sh("input", "text", s.replace(" ", "%s"))
            time.sleep(0.9)
            return (field_text(tag) or "").strip()

        got_note = _type(note)
        if note not in got_note:
            # `adb shell input text` مابيوصّلش حروف عربي: الكيبورد مفتوح والخانة فاضية
            # (shot_note_typed.png من تشغيل 51813791189). فبنكتب نص لاتيني وبنقول في
            # الحكم إن اللي اتكتب لاتيني، بدل ما نسيب السطر من غير قياس.
            for _ in range(len(got_note) + 6):
                sh("input", "keyevent", "KEYCODE_DEL")
            note = cfg.get("noteTextAscii", "note-2026")
            got_note = _type(note)
            note_why = ("; the box takes ASCII only: «%s» was read back, the Arabic text left it "
                        "empty because adb input text cannot carry it" % got_note)
        shot(os.path.join(d, "shot_note_typed.png"))
        note_typed = bool(got_note) and note in got_note
        if not note_typed:
            stop_at("d", "the notes box would not take the text: it reads «%s» after typing «%s»"
                    % (got_note, note))
            return
        sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(0.8)
    shot(os.path.join(d, "shot_form_note.png"))
    pressed, why = press([one])
    if not pressed:
        stop_at("a", "could not pick «%s» in the visit form: %s" % (one, why))
        return
    time.sleep(0.6)
    saved = None
    for lab in cfg.get("submitLabels", ["حفظ"]):
        pressed, why = press([lab], max_swipes=2)
        if pressed:
            saved = lab
            break
    if not saved:
        stop_at("a", "the visit form was not saved: %s" % why)
        return
    time.sleep(2.5)
    shot(os.path.join(d, "shot_visit_saved.png"))

    # the tab: it lives under the statement card, so it needs a scroll before it exists
    tab = cfg["visitsTab"]
    got, why = press([tab], max_swipes=3)
    if not got:
        stop_at("a", "no «%s» tab on the patient file after scrolling: %s" % (tab, why))
        return
    time.sleep(1.5)
    shot(os.path.join(d, "shot_visits.png"))
    good("a", "«%s» was pressed after scrolling the file to it; %s" % (tab, why))

    paid_line, swipes = scroll_for("اتدفع")
    shot(os.path.join(d, "shot_visits_paid.png"))
    if paid_line is None:
        stop_at("b", "the الزيارات tab carries no «اتدفع» line for any visit, even after %d "
                     "swipes. The tab says: %s" % (swipes, " | ".join(texts(ui())[:24])[:400]))
        return
    good("b", "the visits tab carries «%s»" % paid_line.strip())

    rest_line, swipes = scroll_for("الباقي")
    if rest_line is None:
        stop_at("c", "the visits tab shows what was paid but no «الباقي» line, so the doctor "
                     "cannot see what is still owed on the visit. The tab says: %s"
                % " | ".join(texts(ui())[:24])[:400])
        return
    digits = "".join(ch for ch in rest_line if ch.isdigit())
    if "400" not in digits:
        stop_at("c", "the «الباقي» line reads «%s» for a visit of 400 with nothing paid against "
                     "it. The tab says: %s" % (rest_line.strip(), " | ".join(texts(ui())[:24])[:400]))
        return
    good("c", "the visits tab says «%s» and «%s» for a visit of 400 with nothing paid"
         % (paid_line.strip(), rest_line.strip()))

    # d) the note that was typed in the visit form is on the row
    if note_typed:
        got_note, swipes = scroll_for(note)
        shot(os.path.join(d, "shot_visits_note.png"))
        if got_note is None:
            stop_at("d", "the visit was saved with the note «%s» but the الزيارات tab does not "
                         "show it, even after %d swipes. The tab says: %s"
                    % (note, swipes, " | ".join(texts(ui())[:24])[:400]))
            return
        seeded = cfg.get("noteSeedText", "مراجعة حشو بعد التخدير")
        seen_seed, swipes_seed = scroll_for(seeded)
        if seen_seed is None:
            stop_at("d", "the seeded Arabic note «%s» is not on the الزيارات tab after %d swipes, "
                         "so Arabic in the ملاحظات column is not shown. The tab says: %s"
                    % (seeded, swipes_seed, " | ".join(texts(ui())[:24])[:400]))
            return
        good("d", "the visit row carries the note «%s»%s; Arabic in the same column is shown by "
                  "the seeded note «%s» — Arabic rendering covered, Arabic input not covered by "
                  "any automated path" % (note, note_why, seen_seed.strip()))
    else:
        stop_at("d", "no field tagged %s in the visit form, so the note could not be typed"
                % cfg.get("noteTag", "visit_notes"))
        return

    # e) the delete control and the confirm that names what is about to go
    pressed, why = _bk_press_exact("مسح الزيارة", d, "delete_confirm", swipes=2)
    if not pressed:
        stop_at("e", "no «مسح الزيارة» control on the visit row: %s" % why)
        return
    j = _bk_join(texts(ui()))
    missing = [w for w in ("حذف الزيارة", cfg["patient"], "امسح الزيارة") if w not in j]
    if missing:
        stop_at("e", "the delete confirm does not carry %s. It says: %s"
                % (" | ".join(missing), j[:400]))
        return
    good("e", "the delete confirm is titled «حذف الزيارة», names «%s» and offers «امسح الزيارة»; "
              "this visit carries no payments, so it offered one choice — the two-choice branch "
              "(«امسح الزيارة والدفعات» / «امسح الزيارة واسيب الدفعات») is built and unmeasured, "
              "because nothing in this stage creates a paid visit to delete" % cfg["patient"])

    # f) and it actually goes
    pressed, why = _bk_press_exact("امسح الزيارة", d, "after_delete", swipes=1)
    if not pressed:
        stop_at("f", "«امسح الزيارة» was not pressed: %s" % why)
        return
    time.sleep(2.0)
    shot(os.path.join(d, "shot_after_delete.png"))
    # الزيارة المفروضة بتشيل سطرها من «كشف الحساب» كمان، مش من التاب بس. الصورة بعد
    # ثانيتين على الشاشة الصغيرة ورّت السطر لسه في الكشف ورصيده 600 تحت كارت مكتوب
    # فيه 200 — بينما على pixel5 الكشف كان متظبط. فبنستنى تاني ونقرا: لو السطر لسه
    # موجود بعد 4 ثواني يبقى الكشف مش بيقرا الحذف، مش إن الصورة غلبت الكومبوزر.
    time.sleep(4.0)
    shot(os.path.join(d, "shot_after_delete_settled.png"))
    today = __import__("datetime").datetime.now().strftime("%d/%m/%Y")
    j = _bk_join(texts(ui()))
    if today in j:
        stop_at("f", "the visit is off the الزيارات tab but its line is still in «كشف الحساب» "
                     "4 seconds after the delete: the statement still carries %s. The screen "
                     "says: %s" % (today, j[:400]))
        return
    # الملاحظة نص فريد على الزيارة اللي مسحناها: وجودها معناه الزيارة لسه مكانها
    if note in j:
        stop_at("f", "after «امسح الزيارة» the visit is still on the tab: its note «%s» is still "
                     "there. It says: %s" % (note, j[:400]))
        return
    good("f", "after «امسح الزيارة» the visit is off the tab: its note «%s» is gone and the "
              "remaining row is the other visit" % note)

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


def check_evidence():
    d = os.path.join(OUT, "C15")
    os.makedirs(d, exist_ok=True)
    need = ["shot_before.png", "shot_450ms.png", "shot_after.png"]
    missing = []
    for r in RESULTS:
        if r["status"] == "NOT-TESTED" or not r["evidence"]:
            continue
        rel = os.path.relpath(r["evidence"], OUT)
        if not os.path.exists(os.path.join(r["evidence"], "verdict.json")):
            missing.append(rel + "/verdict.json")
        for n in (["shot_after.png"] if r.get("synthetic") else need):
            path = os.path.join(r["evidence"], n)
            if not os.path.exists(path) or os.path.getsize(path) < 1024:
                missing.append(rel + "/" + n)
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump({"missing": missing}, f, ensure_ascii=False, indent=1)
    if missing:
        check("C15", "evidence_complete", "FAIL", "missing: %s" % ", ".join(missing[:8]), d)
    else:
        check("C15", "evidence_complete", "PASS", "every check has its screenshots and verdict.json", d)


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
    if want("bookings"):
        guarded(run_bookings, CFG.get("bookings", {}).get("id", "C26"), "bookings_flows")
        guarded(run_cancel_kind, "C27", "booking_cancelled_kind")
        guarded(run_patient_file_delete, "C28", "patient_file_delete")
        guarded(run_booking_discount, "C29", "booking_discount_in_form")
        guarded(run_visit_items, CFG.get("visits", {}).get("id", "C21"), "visit_items")
    if want("visits"):
        guarded(run_visit_money, "C31", "visits_tab_shows_paid_and_due")
    if want("lock"):
        guarded(run_lock, CFG["lock"]["id"], "lock_holds_without_password")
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


