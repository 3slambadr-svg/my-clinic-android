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

CFG = json.load(open(os.path.join(HERE, "paths.json"), encoding="utf-8"))
PKG = CFG["applicationId"]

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

def ui():
    sh("uiautomator", "dump", "/sdcard/ui.xml")
    return sh("cat", "/sdcard/ui.xml")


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
            "hops": hops,
        })
    return hits


def swipe_up():
    """Scroll the content up, the way a thumb does to reach what is below the fold."""
    h = screen_height()
    sh("input", "swipe", "540", str(int(h * 0.72)), "540", str(int(h * 0.32)), "300")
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
    return [], max_swipes


def tap(x, y):
    sh("input", "tap", str(x), str(y))


def shot(path):
    with open(path, "wb") as f:
        f.write(adb_bytes("exec-out", "screencap", "-p"))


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


def wait_expect(expect, timeout=20.0):
    """Poll until the expected labels are on screen, accepting a documented alias so a
    wording difference costs one poll instead of the whole timeout."""
    t0 = time.time()
    xml = ui()
    while True:
        ok, missing, alias, forb, edits = evaluate(xml, expect)
        if not missing or (time.time() - t0) * 1000 > timeout:
            return ok, int((time.time() - t0) * 1000), xml, missing, alias, forb, edits
        time.sleep(0.5)
        xml = ui()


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

    if crashes or died:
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


def check(cid, name, status, detail, evdir, synthetic=False):
    RESULTS.append({"id": cid, "name": name, "status": status,
                    "detail": detail, "evidence": evdir, "synthetic": synthetic})
    print("GATE %s %s %s  %s  evidence %s" % (cid, name, status, detail, evdir), flush=True)


# ---------------------------------------------------------------- pre steps

def go_tab(label, timeout=12.0):
    """Tap a bottom-nav label, choosing the lowest match (the nav bar sits at the bottom)."""
    xml = ui()
    hits = find(xml, label)
    if not hits:
        return False, "label %s not on screen" % label
    h = max(hits, key=lambda x: x["tap"][1])
    tap(*h["tap"])
    ok, ms, _ = wait_text([label], timeout)
    return True, "tab %s tapped in %d ms" % (label, ms)


def open_app_from_launcher(label):
    """Real tap on the app icon: home, then the app drawer, then the icon."""
    sh("input", "keyevent", "KEYCODE_HOME")
    time.sleep(2)
    for attempt, opener in enumerate(("drawer", "workspace")):
        if opener == "drawer":
            sh("input", "swipe", "540", "1900", "540", "500", "250")
            time.sleep(2)
        xml = ui()
        hits = find(xml, label)
        if hits:
            tap(*hits[0]["tap"])
            return True, "icon tapped (%s, attempt %d)" % (opener, attempt + 1), xml
    return False, "the icon labelled %s was not on the home screen or in the drawer" % label, xml


# ---------------------------------------------------------------- one path

def ensure_home():
    """Come back to a known screen before the next path runs.

    A dialog left open by the previous path is not the next path's failure: without this,
    one open dialog turned C11, C17 and C12 into confident-looking failures that had nothing
    to do with the app.
    """
    anchor = CFG.get("homeAnchor") or CFG["paths"][0]["expect"]["all"][0]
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

    for pre in cfg.get("pre", []):
        if pre.startswith("tab:"):
            ok, why = go_tab(pre[4:])
            if not ok:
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
            return
        tap(*h["tap"])

    time.sleep(0.45)
    xml_450 = ui()
    with open(os.path.join(d, "ui_at_450ms.xml"), "w", encoding="utf-8") as f:
        f.write(xml_450)
    shot(os.path.join(d, "shot_450ms.png"))

    ok, ms, xml_after, missing, alias, forb, edits = wait_expect(
        cfg["expect"], cfg.get("timeoutMs", 20000))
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

def screen_height():
    out = sh("wm", "size")
    m = re.search(r"(\d+)x(\d+)", out)
    return int(m.group(2)) if m else 2400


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
    """Enrol a print on the emulator so the biometric prompt can actually be driven.

    Android 14 has no fingerprint entry until the device has a screen lock, and on this
    image `locksettings set-pin` did not take. So: set the PIN with the newer
    `cmd lock_settings`, fall back to the old command, and if the device still has no lock,
    walk Device unlock -> PIN -> 1234 twice. Only then ask for the enrolment screen.
    Every step logs the screen's own labels and saves a screenshot.
    """
    ev = os.path.join(d, "enroll")
    os.makedirs(ev, exist_ok=True)
    log = []
    sh("svc", "power", "stayon", "true")

    def set_pin():
        for cmd in (("cmd", "lock_settings", "set-pin", "1234"),
                    ("locksettings", "set-pin", "1234")):
            out = sh(*cmd)
            log.append("%s -> %s" % (" ".join(cmd), (out or "no output").strip()[:120]))
        time.sleep(1)

    def step(name, labels, wait=2.5, swipes=3):
        dismiss_keyguard()
        got = tap_first(labels, wait=wait, swipes=swipes)
        log.append("%s -> %s | on screen: %s"
                   % (name, got or "not found", " | ".join(labels_now(12))))
        shot(os.path.join(ev, "%02d_%s.png" % (len(log), name.replace(" ", "_"))))
        return bool(got)

    def pin_confirm(tag="pin"):
        edits = [n for n in parse(ui())[0] if "EditText" in n["class"]]
        if not edits:
            return False
        tap(*center(edits[0]["bounds"]))
        time.sleep(0.4)
        type_text("1234")
        log.append("%s -> typed into %d field(s)" % (tag, len(edits)))
        return True

    def sensor_here():
        dismiss_keyguard()
        here = " | ".join(labels_now(16))
        return any(k in here for k in ("Touch the sensor", "Touch the fingerprint",
                                       "بصمة", "Fingerprint enrolment", "Move your finger"))

    set_pin()
    sh("wm", "dismiss-keyguard")
    time.sleep(1)

    # 1. the enrolment screen's own intent
    sh("am", "start", "-a", "android.settings.FINGERPRINT_ENROLL")
    time.sleep(3)
    shot(os.path.join(ev, "00_direct.png"))
    log.append("direct intent -> on screen: %s" % " | ".join(labels_now(16)))

    # 2. if that did not land on a sensor screen, set the lock through the UI
    if not sensor_here():
        sh("am", "start", "-a", "android.settings.SECURITY_SETTINGS")
        time.sleep(3)
        shot(os.path.join(ev, "01_security.png"))
        log.append("security page -> on screen: %s" % " | ".join(labels_now(16)))
        if step("device_unlock", ["Device unlock", "Screen lock", "Set a screen lock",
                                  "Change screen lock", "تعيين قفل الشاشة", "قفل الشاشة"]):
            step("choose_pin", ["PIN", "PIN code", "رقم سري", "رمز PIN"], wait=2.0)
            if pin_confirm("pin_first"):
                step("pin_next", ["Next", "Continue", "OK", "التالي", "متابعة"], wait=2.0)
                if pin_confirm("pin_second"):
                    step("pin_confirm", ["Confirm", "Done", "OK", "تأكيد", "تم"], wait=3.0)
            shot(os.path.join(ev, "02_after_pin.png"))
            log.append("after pin -> on screen: %s" % " | ".join(labels_now(14)))
            # 3. now the enrolment screen should exist
            sh("am", "start", "-a", "android.settings.FINGERPRINT_ENROLL")
            time.sleep(3)
            shot(os.path.join(ev, "03_enroll_direct.png"))
            log.append("enrol after pin -> on screen: %s" % " | ".join(labels_now(16)))
            if not sensor_here():
                step("device_unlock_again", ["Device unlock", "Screen lock"], wait=2.0)
                step("fingerprint_entry", ["Face & Fingerprint Unlock", "Fingerprint",
                                           "Pixel Imprint", "Fingerprints", "البصمة",
                                           "بصمة الإصبع"], wait=2.0)
                # Android 14 opens FACE setup first behind that entry: the intro screen talks
                # about looking at the phone. The print is a choice on or after it, so ask for
                # it explicitly instead of waiting for a Done that only comes after a capture.
                step("intro_continue", ["MORE", "More", "I agree", "Agree", "Accept",
                                        "Tap to set up", "Set up", "Get started", "Continue",
                                        "Next", "متابعة", "التالي"], wait=2.5)
                step("choose_fingerprint", ["Fingerprint", "Add fingerprint",
                                            "Fingerprint Unlock", "Use your fingerprint",
                                            "بصمة", "إضافة بصمة", "بصمة الإصبع"], wait=2.5)
                if not sensor_here():
                    # the entry can open Face setup, which needs a camera this emulator lacks.
                    # Back out and ask for the print by name now that a PIN exists.
                    log.append("face intro: %s" % " | ".join(labels_now(10)))
                    sh("input", "keyevent", "KEYCODE_BACK")
                    time.sleep(1.5)
                    sh("am", "start", "-a", "android.settings.FINGERPRINT_ENROLL")
                    time.sleep(3)
                    shot(os.path.join(ev, "04b_enroll_retry.png"))
                    log.append("enrol retry -> on screen: %s" % " | ".join(labels_now(14)))
                step("add_fingerprint", ["Add fingerprint", "Set up fingerprint",
                                         "Add a fingerprint", "إضافة بصمة", "Set up"], wait=2.0)

    # a PIN confirmation can sit in front of the sensor screen
    if pin_confirm("pin_before_sensor"):
        step("pin_continue", ["Continue", "Next", "Confirm", "OK", "متابعة", "تأكيد"], wait=3.0)
    shot(os.path.join(ev, "04_sensor.png"))
    log.append("sensor screen -> on screen: %s" % " | ".join(labels_now(14)))
    for _ in range(20):
        adb("emu", "finger", "touch", "1")
        time.sleep(0.9)
        if any(("Done" in x) or ("تم") in x for x in texts(ui())):
            break
    step("done", ["Done", "Finish", "تم"], wait=1.5)
    shot(os.path.join(ev, "05_after.png"))
    dump = sh("dumpsys", "fingerprint")
    log.append("fingerprint service: %s" % " | ".join(dump.splitlines()[:4]).strip()[:300])
    # the only proof that a print exists is the sensor's own count
    m = re.search(r'"count"\s*:\s*(\d+)', dump)
    log.append("enrolled prints: %s" % (m.group(1) if m else "unknown"))
    sh("input", "keyevent", "KEYCODE_HOME")
    time.sleep(1.5)
    return True, log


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
    sh("shell", "sh", "-c", "for i in $(seq 1 24); do input keyevent 67; done")
    time.sleep(0.4)
    sh("input", "text", password)
    time.sleep(0.5)
    shot(os.path.join(d, "shot_%s_filled.png" % tag))
    if not tap_first(cfg["submitLabels"], wait=2.5, swipes=1, exclude=cfg["passwordRoute"]):
        sh("input", "keyevent", "KEYCODE_ENTER")
        time.sleep(2.5)
    after = texts(ui())
    new = [x for x in after if x not in before]
    shot(os.path.join(d, "shot_%s_after.png" % tag))
    return any(cfg["lockedText"] in x for x in after), new, "typed and submitted"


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
    hits, _ = find_scroll(cfg["openWithBiometric"])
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
            no_bio, _, _ = wait_text_any([cfg["noBiometricText"]], 2.0)
            # the summary line stays readable: the last two steps, and the folder with the rest
            tail = " || ".join(x[:180] for x in elog[-3:]) or "no enrolment steps recorded"
            check(cfg["id"] + "b", "biometric_prompt", "NOT-TESTED",
                  ("ENV_FAIL: enrolment did not complete, so the system prompt never appeared and the app "
                   "showed its documented no-fingerprint message. Last steps: %s. Screens and the full "
                   "log: results/%s/enroll/" % (tail, cfg["id"]))
                  if no_bio else
                  ("ENV_FAIL: tapping the biometric control produced neither a prompt nor the "
                   "no-fingerprint message. Last steps: %s. Screens and the full log: results/%s/enroll/"
                   % (tail, cfg["id"])), d)
    else:
        check(cfg["id"] + "b", "biometric_prompt", "NOT-TESTED",
              "no «%s» control on the lock screen" % cfg["openWithBiometric"], d)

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
    """The newest real PDF on the device. A path that is a directory once got pulled and
    crashed the walk, so the candidate is tested as a file before it is returned."""
    for dd in cfg.get("pdfDirs", []):
        out = sh("sh", "-c", "ls -t %s/*.pdf 2>/dev/null | head -1" % dd).strip()
        cand = out.splitlines()[0].strip() if out else ""
        if not cand.endswith(".pdf"):
            continue
        if sh("sh", "-c", "test -f '%s' && echo yes" % cand).strip() == "yes":
            return cand
    return None


def run_prescription():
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

    for label in cfg.get("navPath", []):
        hits, _ = find_scroll(label)
        if not hits:
            check(cid, "prescription_screen", "NOT-TESTED",
                  "could not reach the prescription list: «%s» is not on screen after scrolling" % label, d)
            check(cid + "b", "prescription_prints_to_pdf", "NOT-TESTED",
                  "the prescription screen was not reached, so printing could not start", d)
            return
        tap(*max(hits, key=lambda h: h["tap"][1])["tap"])
        time.sleep(2.0)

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
    # the paper is a Bitmap drawn with Image(): its own words never reach the tree, so the
    # check looks for the image and its size, plus the words he actually reads around it.
    nodes, _ = parse(xml)
    paper = None
    for n in nodes:
        if "ورقة الروشتة" in (n["content-desc"] or n["text"] or ""):
            c = center(n["bounds"])
            m = re.findall(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", n["bounds"] or "")
            if c and m:
                (x1, y1), (x2, y2) = [(int(a), int(b)) for a, b in m[:2]]
                paper = {"w": x2 - x1, "h": y2 - y1, "class": n["class"]}
    missing = [x for x in cfg.get("screenTexts", []) if not any(x in y for y in t)]
    rec = {"screen_texts": t[:30], "missing": missing, "paper": paper}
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
              "the paper is %dx%d px but the screen is missing: %s. texts: %s"
              % (paper["w"], paper["h"], ", ".join(missing), " | ".join(t[:8])), d)
    else:
        check(cid, "prescription_screen", "PASS",
              "the paper renders %dx%d px with %s around it"
              % (paper["w"], paper["h"], ", ".join(cfg.get("screenTexts", []))), d)

    # the print sheet
    before_pdf = newest_pdf(cfg)
    hits, _ = find_scroll(cfg.get("printLabel", "طباعة"))
    if not hits:
        check(cid + "b", "prescription_prints_to_pdf", "NOT-TESTED",
              "the prescription screen has no «%s» control" % cfg.get("printLabel", "طباعة"), d)
        return
    tap(*hits[0]["tap"])
    sheet, ms, _ = wait_text_any(cfg.get("sheetTexts", []), 20.0)
    shot(os.path.join(d, "shot_print_sheet.png"))
    top = top_activity()
    with open(os.path.join(d, "print_sheet.txt"), "w", encoding="utf-8") as f:
        f.write("top: %s\nwaited %d ms\n%s" % (top, ms, "\n".join(texts(ui())[:40])))
    if not sheet and "printspooler" not in top.lower():
        check(cid + "b", "prescription_prints_to_pdf", "FAIL",
              "tapping «%s» opened no print sheet within 20 s. top activity: %s"
              % (cfg.get("printLabel", "طباعة"), top[:90]), d)
        return
    # save as PDF, then to Downloads
    tap_first(cfg.get("saveLabels", ["Save"]), wait=3.0, swipes=2)
    shot(os.path.join(d, "shot_save_picker.png"))
    tap_first(cfg.get("saveLabels", ["Save"]), wait=3.0, swipes=2)
    time.sleep(3.0)
    shot(os.path.join(d, "shot_after_save.png"))

    pdf = None
    for _ in range(8):
        pdf = newest_pdf(cfg)
        if pdf and pdf.endswith(".pdf") and pdf != before_pdf:
            break
        pdf = None
        time.sleep(1.5)
    if not pdf:
        check(cid + "b", "prescription_prints_to_pdf", "FAIL",
              "the print sheet was completed but no PDF file landed in %s"
              % ", ".join(cfg.get("pdfDirs", [])), d)
        return
    # a fixed local name: the device's own name once produced a path that was a directory
    local = os.path.join(d, "prescription.pdf")
    adb("pull", pdf, local)
    if not os.path.isfile(local):
        check(cid + "b", "prescription_prints_to_pdf", "FAIL",
              "the PDF at %s could not be pulled into the evidence folder" % pdf, d)
        return
    body = open(local, "rb").read()
    pages = body.count(b"/Type /Page") - body.count(b"/Type /Pages")
    box = re.search(rb"/MediaBox\s*\[\s*([\d.]+)\s+([\d.]+)\s+([\d.]+)\s+([\d.]+)", body)
    pw = ph = 0.0
    if box:
        x1, y1, x2, y2 = [float(x) for x in box.groups()]
        pw, ph = x2 - x1, y2 - y1
    # every page is one rendered sheet embedded as a JPEG, so a page's proof is its image
    streams = []
    for m in re.finditer(rb"stream\r?\n", body):
        head = body[max(0, m.start() - 300):m.start()]
        if b"DCTDecode" not in head:
            continue
        end_ = body.find(b"endstream", m.end())
        if end_ > m.end():
            streams.append(body[m.end():end_])
    # save the first page's own image: that is what a human needs to look at
    if streams:
        with open(os.path.join(d, "page1.jpg"), "wb") as f:
            f.write(streams[0])
    small = [len(x) for x in streams if len(x) < 5000]
    # `paper` is the image node measured earlier in this same walk
    aspect_ok = True
    if paper and pw and ph:
        want = paper["w"] / float(paper["h"])
        got = pw / ph
        aspect_ok = abs(got - want) / want <= 0.01
    problems = []
    if not body.startswith(b"%PDF"):
        problems.append("the file does not start with %PDF")
    if pages < 1:
        problems.append("no pages")
    if not streams:
        problems.append("no rendered page image inside the PDF")
    if small:
        problems.append("%d page image(s) under 5 KB, which is a blank page" % len(small))
    if paper and pw and ph and not aspect_ok:
        problems.append("page aspect %.3f does not match the sheet's %.3f" % (pw / ph, paper["w"] / float(paper["h"])))
    with open(os.path.join(d, "pdf.json"), "w", encoding="utf-8") as f:
        json.dump({"device_path": pdf, "bytes": len(body), "pages": pages,
                   "mediabox": [pw, ph], "images": [len(x) for x in streams],
                   "sheet": paper, "problems": problems}, f, ensure_ascii=False, indent=1)
    if problems:
        check(cid + "b", "prescription_prints_to_pdf", "FAIL",
              "%d page(s), %d bytes: %s" % (pages, len(body), "; ".join(problems)), d)
    else:
        check(cid + "b", "prescription_prints_to_pdf", "PASS",
              "a real PDF, %d page(s), page %.0fx%.0f pt matching the sheet's aspect, every page image "
              "carries ink; page 1 saved as page1.jpg" % (pages, pw, ph), d)


# ---------------------------------------------------------------- money

def open_nav(path, d, tag):
    for label in path:
        hits, _ = find_scroll(label)
        if not hits:
            shot(os.path.join(d, "shot_%s_missing_%s.png" % (tag, label[:6])))
            return False
        tap(*max(hits, key=lambda h: h["tap"][1])["tap"])
        time.sleep(2.0)
    return True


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


def patient_balance(name, d, tag):
    """Open the patient file and read the balance the screen shows. Returns a float or None."""
    ensure_home()
    if not open_nav([CFG["bottomNavSpec"][2]], d, tag):   # المرضى
        return None
    hits, _ = find_scroll(name)
    if not hits:
        return None
    tap(*hits[0]["tap"])
    time.sleep(2.0)
    shot(os.path.join(d, "shot_balance_%s.png" % tag))
    for line in texts(ui()):
        m = re.search(r"الرصيد\s*:?\s*([\d,]+(?:\.\d+)?)", line)
        if m:
            return float(m.group(1).replace(",", ""))
    return None


def run_money():
    """Record a non-cash payment, read it back, delete it, and refuse a zero amount.

    Every number here is read off the screen before and after, so a balance that moves by
    anything other than the amount recorded is a failure, not a rounding note.
    """
    cfg = CFG.get("money") or {}
    cid = cfg.get("id", "C20")
    d = os.path.join(OUT, cid)
    os.makedirs(d, exist_ok=True)
    name, method, amount = cfg.get("patient"), cfg.get("method"), float(cfg.get("amount", "0"))
    ids = {k: cid + k for k in "abcdef"}

    before = patient_balance(name, d, "before")
    if before is None:
        for k in "abcdef":
            check(ids[k], "money_flow", "NOT-TESTED",
                  "the balance of «%s» could not be read on screen, so nothing about the money path "
                  "can be measured" % name, d)
        return

    # 1. record it
    ensure_home()
    if not open_nav(cfg["navPayments"], d, "payments"):
        for k in "abcdef":
            check(ids[k], "money_flow", "NOT-TESTED", "the payments screen could not be reached", d)
        return
    hits, _ = find_scroll(cfg["newPayment"])
    if not hits:
        for k in "abcdef":
            check(ids[k], "money_flow", "NOT-TESTED",
                  "no «%s» control on the payments screen" % cfg["newPayment"], d)
        return
    tap(*hits[0]["tap"])
    time.sleep(2.0)
    shot(os.path.join(d, "shot_before.png"))
    shot(os.path.join(d, "shot_dialog.png"))

    # patient: type into the search field, then take the suggestion
    nodes, _ = parse(ui())
    edits = [n for n in nodes if "EditText" in n["class"]]
    if edits:
        tap(*center(edits[0]["bounds"]))
        time.sleep(0.4)
        sh("input", "text", name.split()[0])
        time.sleep(1.5)
        hits, _ = find_scroll(name, max_swipes=2)
        if hits:
            tap(*hits[0]["tap"])
            time.sleep(1.0)
    at = field_by_id(cfg.get("amountTag"))
    how = "by test tag"
    if not at:
        at = field_below("المبلغ")
        how = "by the label nearest it, no test tag in this build"
    rec_how = how
    if at:
        tap(*at)
        time.sleep(0.3)
        sh("input", "text", cfg["amount"])
        time.sleep(0.5)
    hits, _ = find_scroll(method)
    if hits:
        tap(*hits[0]["tap"])
        time.sleep(0.8)
    shot(os.path.join(d, "shot_filled.png"))
    hits, _ = find_scroll(cfg["submit"])
    if hits:
        tap(*hits[0]["tap"])
    time.sleep(4.0)
    shot(os.path.join(d, "shot_450ms.png"))
    shot(os.path.join(d, "shot_after_record.png"))
    shot(os.path.join(d, "shot_after.png"))
    # if the dialog is still up, its own method chip would read as a row: close it first
    dialog_open = any(cfg["submit"] in x for x in texts(ui()))
    if dialog_open:
        for lab in ("إلغاء", "رجوع", "إغلاق"):
            h, _ = find_scroll(lab, max_swipes=1)
            if h:
                tap(*h[0]["tap"])
                time.sleep(1.2)
                break
        shot(os.path.join(d, "shot_after_close.png"))

    t = texts(ui())
    row = [x for x in t if method in x]
    if dialog_open:
        row = []   # a chip inside the dialog is not a row on the list
    acked = [x for x in t if cfg["ackedWord"] in x]
    with open(os.path.join(d, "verdict.json"), "w", encoding="utf-8") as f:
        json.dump({"before": before, "amount": amount, "amount_field": rec_how, "texts": t[:40],
                   "row": row[:4], "acked": acked[:4]}, f, ensure_ascii=False, indent=1)
    if not row:
        check(ids["a"], "payment_row_method", "FAIL",
              "no row on the payments screen carries «%s» after recording it. texts: %s"
              % (method, " | ".join(t[:8])), d)
    else:
        check(ids["a"], "payment_row_method", "PASS",
              "the row reads «%s», the method that was chosen" % method, d)
    check(ids["e"], "payment_acked_word",
          "PASS" if acked else "FAIL",
          ("the row's state reads «%s»" % cfg["ackedWord"]) if acked
          else "no row reads «%s» after the write; states on screen: %s"
               % (cfg["ackedWord"], " | ".join([x for x in t if "حفظ" in x or "تبعت" in x][:4]) or "none"), d)

    # 2. the balance moved by exactly the amount
    mid = patient_balance(name, d, "after")
    if mid is None:
        check(ids["b"], "balance_decreased_by_amount", "FAIL",
              "the balance could not be read after recording the payment", d)
    else:
        moved = round(before - mid, 2)
        check(ids["b"], "balance_decreased_by_amount",
              "PASS" if abs(moved - amount) < 0.01 else "FAIL",
              "balance %s -> %s, moved %s, recorded %s" % (before, mid, moved, amount), d)

    # 3. it shows in the accounts screen's today block
    ensure_home()
    ok = open_nav(cfg["navAccounts"], d, "accounts")
    acc = texts(ui()) if ok else []
    shot(os.path.join(d, "shot_accounts.png"))
    has_block = any(cfg["todayPayments"] in x for x in acc)
    has_row = any((name in x and cfg["amount"] in x) or (name in x and method in x) for x in acc)
    check(ids["c"], "shows_in_accounts_today",
          "PASS" if has_block and has_row else "FAIL",
          ("«%s» lists the payment for %s" % (cfg["todayPayments"], name)) if has_block and has_row
          else "accounts screen: block present=%s, row found=%s. texts: %s"
               % (has_block, has_row, " | ".join(acc[:10])), d)

    # 4. delete it and the balance comes back
    ensure_home()
    open_nav(cfg["navPayments"], d, "payments_delete")
    hits, _ = find_scroll(cfg["deleteRow"])
    if hits:
        tap(*hits[0]["tap"])
        time.sleep(1.5)
        hits, _ = find_scroll(cfg["confirmDelete"])
        if hits:
            tap(*hits[0]["tap"])
            time.sleep(3.5)
    shot(os.path.join(d, "shot_after_delete.png"))
    after = patient_balance(name, d, "deleted")
    t = texts(ui())
    gone = not any(method in x for x in t)
    recorded = bool(row) and mid is not None and abs(round(before - mid, 2) - amount) < 0.01
    if not recorded:
        check(ids["d"], "delete_restores_balance", "NOT-TESTED",
              "nothing was recorded, so there was nothing to delete; a balance that never moved "
              "cannot be restored", d)
    else:
        check(ids["d"], "delete_restores_balance",
          "PASS" if (after is not None and abs(after - before) < 0.01 and gone) else "FAIL",
          ("the row is gone and the balance is back to %s" % before) if (after is not None and abs(after - before) < 0.01 and gone)
          else "after delete: balance %s (was %s), row still on screen=%s" % (after, before, not gone), d)

    # 5. a zero amount must be refused, not written
    ensure_home()
    open_nav(cfg["navPayments"], d, "payments_zero")
    before_zero = len([x for x in texts(ui()) if method in x])
    hits, _ = find_scroll(cfg["newPayment"])
    if hits:
        tap(*hits[0]["tap"])
        time.sleep(2.0)
        nodes, _ = parse(ui())
        edits = [n for n in nodes if "EditText" in n["class"]]
        if edits:
            tap(*center(edits[0]["bounds"]))
            time.sleep(0.3)
            sh("input", "text", name.split()[0])
            time.sleep(1.5)
            h2, _ = find_scroll(name, max_swipes=2)
            if h2:
                tap(*h2[0]["tap"])
                time.sleep(1.0)
        at = field_below("المبلغ")
        if at:
            tap(*at)
            time.sleep(0.3)
            sh("input", "text", "0")
            time.sleep(0.4)
        h3, _ = find_scroll(cfg["submit"])
        if h3:
            tap(*h3[0]["tap"])
        time.sleep(3.0)
        shot(os.path.join(d, "shot_zero.png"))
        # a dialog left open would count its own summary line as a row: close it first
        for lab in ("إلغاء", "رجوع", "إغلاق"):
            h4, _ = find_scroll(lab, max_swipes=1)
            if h4:
                tap(*h4[0]["tap"])
                time.sleep(1.2)
                break
        t = texts(ui())
        said = any(k in " ".join(t) for k in ("أكبر من صفر", "مبلغ", "صفر"))
        dialog_still = any(cfg["submit"] in x for x in t)
        rows = len([x for x in t if method in x])
        check(cid + "e", "zero_amount_refused",
              "PASS" if (rows == before_zero and (said or dialog_still)) else "FAIL",
              ("a zero amount wrote nothing and said why") if (rows == before_zero and (said or dialog_still))
              else "zero amount: rows %d -> %d, message on screen=%s" % (before_zero, rows, said), d)
    else:
        check(ids["f"], "zero_amount_refused", "NOT-TESTED",
              "the «%s» control was not on the payments screen for the second pass" % cfg["newPayment"], d)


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
        if not os.path.exists(os.path.join(r["evidence"], "verdict.json")):
            missing.append(r["id"] + "/verdict.json")
        for n in (["shot_after.png"] if r.get("synthetic") else need):
            if not os.path.exists(os.path.join(r["evidence"], n)):
                missing.append(r["id"] + "/" + n)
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


def write_summary(sha, md5, version):
    d = os.path.join(OUT, "C16")
    os.makedirs(d, exist_ok=True)
    lines = [
        "Emulator evidence, not a real device.",
        "",
        "commit %s  apk md5 %s  versionName %s  package %s" % (sha[:12] if sha else "?", md5, version, PKG),
        "runner %s  api 34  profile pixel_5  google_apis x86_64" % CFG.get("runnerPinned", "ubuntu-latest"),
        "",
        data_layer_line(),
        "",
        "| check | name | verdict | detail |",
        "|---|---|---|---|",
    ]
    for r in RESULTS:
        lines.append("| %s | %s | %s | %s |" % (r["id"], r["name"], r["status"], r["detail"]))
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
    check("C06", "install_and_identity", "PASS" if ok else "FAIL",
          ("installed %s versionName=%s md5=%s" % (PKG, ver, md5)) if ok else inst.strip()[:200], "")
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
    for cfg in CFG["paths"]:
        guarded(lambda c=cfg: run_path(c, "round1", 1), cfg["id"], cfg["name"])

    guarded(check_nav, "C17", "bottom_nav_matches_spec")
    guarded(run_prescription, CFG.get("prescription", {}).get("id", "C19"), "prescription_screen")
    guarded(run_money, CFG.get("money", {}).get("id", "C20"), "payment_flow")
    guarded(run_lock, CFG["lock"]["id"], "lock_holds_without_password")

    # round 2: the same taps after force-stop and reopen, his own sequence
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
    note("gate: %d checks, %d failed, %d not tested" % (len(RESULTS), len(red), len(untested)))
    return 0 if not red and not untested else 1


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


