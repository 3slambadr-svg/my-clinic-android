#!/usr/bin/env python3
"""One lane of the acceptance gate: one device profile, a chosen part of the walk.

The gate (gate/drive.py) is the whole walk on one emulator, and that is what a
ship decision needs. This file runs the same driver narrower: it trims the paths
list and switches off the stages nobody asked for, then calls drive.main(), so
boot, install and identity, logcat, the crash scan, the evidence audit and
summary.md are still the driver's own code. No verdict is re-implemented here.

Environment:
  TRACE_APK   absolute path to the demo APK                     (required)
  TRACE_OUT   results directory                                 (required)
  TRACE_ONLY  comma list of check ids or group names from gate/lanes.json.
              Empty or "all" runs the whole walk.
  LANE_NAME   lane name from gate/lanes.json (for the header and lane.json)
  LANE_API, LANE_PROFILE, LANE_LOCALE, LANE_FONT   what this lane is

Exit code is the driver's own: 0 only if every check this lane ran passed.
"""
import glob
import json
import os
import subprocess
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import drive  # noqa: E402  the driver is the only thing that judges a check

CAT = json.load(open(os.path.join(HERE, "lanes.json"), encoding="utf-8"))
GROUPS = CAT["groups"]

# Stages main() runs outside the paths list. A requested id that starts with one
# of these switches that stage on (C19b -> C19, C20f -> C20, C12c -> C12).
STAGES = ("C17", "C19", "C20", "C21", "C12", "C09c")

GATE_CHECK_COUNT = 29   # every check a full walk reports, for the honesty line


def resolve(spec):
    """'money,lock' or 'C19,C20a' -> list of ids. None means the whole walk."""
    spec = (spec or "").strip()
    if not spec or spec == "all":
        return None
    ids = []
    for part in (p.strip() for p in spec.split(",")):
        if not part:
            continue
        if part == "all":
            return None
        if part in GROUPS:
            if not GROUPS[part]:
                return None
            ids.extend(GROUPS[part])
        else:
            ids.append(part)
    return sorted(set(ids))


def stage_on(stage, ids):
    return any(i == stage or i.startswith(stage) for i in ids)


def lane_meta():
    name = os.environ.get("LANE_NAME", "")
    for l in CAT["lanes"]:
        if l["name"] == name:
            return l
    return {}


def out_dir():
    return os.environ.get("TRACE_OUT") or os.path.join(os.path.dirname(HERE), "results")


def read_setup(out):
    p = os.path.join(out, "setup.json")
    try:
        return json.load(open(p, encoding="utf-8"))
    except Exception:
        return {}


def annotate(out, lane, ran, ids):
    """Put the lane on the top of the driver's summary, so no reader mistakes a
    partial lane for the whole gate, and no reader believes the driver's
    hard-coded 'api 34 profile pixel_5' line on a lane that was neither."""
    sm = os.path.join(out, "summary.md")
    if not os.path.exists(sm):
        return
    lane_line = "lane %s  api %s  profile %s  locale %s  font_scale %s" % (
        lane.get("name") or os.environ.get("LANE_NAME") or "?",
        lane.get("api", os.environ.get("LANE_API", "?")),
        lane.get("profile", os.environ.get("LANE_PROFILE", "?")),
        lane.get("locale", os.environ.get("LANE_LOCALE", "?")),
        lane.get("font_scale", os.environ.get("LANE_FONT", "?")))
    if ids is None:
        honesty = ("FULL LANE: the whole walk (%d checks) on this device." % GATE_CHECK_COUNT)
    else:
        honesty = ("PARTIAL LANE: %d check(s) of the gate's %d ran here (%s). "
                   "A green lane is not a green gate." % (len(ran), GATE_CHECK_COUNT, ",".join(ran)))
    setup = read_setup(out)
    band = getattr(drive, "CFG", {}).get("navBand")
    # setup.json is written before the app is launched, so its focus line names the launcher:
    # true, and about the wrong moment. Read the focus again now, at the end of the walk, and
    # label which is which so nobody reads "launcher" as "the app never came up".
    try:
        end_focus = drive.sh("dumpsys", "window").split("mCurrentFocus=")[-1].splitlines()[0].strip()
    except Exception:
        end_focus = "unreadable"
    device_line = "device %s · focus before the app starts: %s · focus at the end: %s · navBand %s" % (
        (setup.get("wakefulness") or "wakefulness unknown").strip(),
        (setup.get("keyguard") or "keyguard unknown").strip(),
        end_focus or "unknown",
        ("%s (paths.json)" % band) if band else "absent — the driver falls back to 0.87-0.945")
    lines = open(sm, encoding="utf-8").read().splitlines()
    kept, placed = [], False
    for ln in lines:
        if ln.startswith("runner "):
            kept.append(lane_line)
            kept.append(device_line)
            continue
        kept.append(ln)
        if ln.startswith("Emulator evidence") and not placed:
            kept.append("")
            kept.append(honesty)
            placed = True
    open(sm, "w", encoding="utf-8").write("\n".join(kept) + "\n")



def not_measured(out, setup):
    """Why this lane has no verdict, or None when it does.

    The rule: a run that cannot show it installed the app must not be able to
    publish a test verdict. A lane where the APK never reached the device, or
    where not one screen was captured, gets NOT-MEASURED instead of PASS or FAIL.
    A green from a walk that never happened and a red from one are the same lie -
    tonight produced both, and `total_count: 0` published next to a red is the
    version of it that is hardest to notice.
    """
    pkg = (setup.get("package") or setup.get("pkg") or os.environ.get("LANE_PKG")
           or "com.drbadr.myclinic.demo")
    why = []
    try:
        r = subprocess.run(["adb", "shell", "pm", "path", pkg],
                           capture_output=True, text=True, timeout=90)
        if "package:" not in (r.stdout or ""):
            why.append("the app is not installed on this device (pm path %s)" % pkg)
    except Exception as e:  # a device we cannot ask is not a device that measured
        why.append("could not ask the device whether the app is installed: %s" % e)
    if not glob.glob(os.path.join(out, "**", "*.xml"), recursive=True):
        why.append("no screen was captured in this lane")
    if not drive.RESULTS:
        why.append("the driver reported no checks at all")
    return why or None


def write_lane_json(out, lane, ids, ran, rc, secs, setup):
    counts = {}
    for r in drive.RESULTS:
        s = str(r.get("status", "?"))
        counts[s] = counts.get(s, 0) + 1
    blocked = not_measured(out, setup)
    verdict = "NOT-MEASURED" if blocked else ("PASS" if rc == 0 else "FAIL")
    data = {
        "lane": lane.get("name") or os.environ.get("LANE_NAME") or "?",
        "group": os.environ.get("LANE_GROUP", ""),
        "api": lane.get("api", os.environ.get("LANE_API", "")),
        "profile": lane.get("profile", os.environ.get("LANE_PROFILE", "")),
        "locale": lane.get("locale", os.environ.get("LANE_LOCALE", "")),
        "font_scale": lane.get("font_scale", os.environ.get("LANE_FONT", "")),
        "checks_requested": os.environ.get("TRACE_ONLY", "") or "all",
        "partial": ids is not None,
        "checks_run": [r.get("id") for r in drive.RESULTS],
        "counts": counts,
        "failed": [r.get("id") for r in drive.RESULTS
                   if str(r.get("status", "")).startswith("FAIL")],
        "not_tested": [r.get("id") for r in drive.RESULTS
                       if str(r.get("status", "")) == "NOT-TESTED"],
        "seconds": round(secs, 1),
        "rc": rc,
        "verdict": verdict,
        "commit": os.environ.get("GITHUB_SHA", ""),
        "run_id": os.environ.get("GITHUB_RUN_ID", ""),
        "setup": setup,
    }
    if blocked:
        # What stopped it, in words, next to the verdict - never only the verdict.
        data["not_measured"] = blocked
    path = os.environ.get("LANE_JSON") or os.path.join(out, "lane.json")
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=1)
    return data


def harvest_crash(out):
    """Crash and ANR lines for this app from the lane's own logcat, plus its process state.

    The walk already fails a check when the app dies in front of it, but a lane that finishes
    green can still have had a crash the driver stepped over (a background service, a worker).
    Counting them per lane is what makes two builds comparable by number instead of by memory.
    """
    fatal, anr, lines = 0, 0, []
    for buf in ("crash", "main"):
        try:
            raw = drive.dev_sh("logcat -d -b %s" % buf, timeout=180) or ""
        except Exception as e:
            lines.append("logcat -b %s could not be read: %s" % (buf, e))
            continue
        for ln in raw.splitlines():
            if "FATAL EXCEPTION" in ln or "am_crash" in ln:
                fatal += 1
                lines.append("[FATAL] " + ln.strip()[:300])
            elif "ANR in " in ln or "am_anr" in ln:
                anr += 1
                lines.append("[ANR] " + ln.strip()[:300])
    try:
        procs = drive.dev_sh("dumpsys activity processes | grep -i %s | head -3"
                             % drive.PKG.split(".")[-1], timeout=90) or ""
    except Exception as e:
        procs = "process state unreadable: %s" % e
    with open(os.path.join(out, "crashlog.txt"), "w", encoding="utf-8") as f:
        f.write("fatal=%d anr=%d\n" % (fatal, anr))
        f.write("\n".join(lines) if lines else "no FATAL EXCEPTION and no ANR in this lane's logcat\n")
        f.write("\n--- process after the walk ---\n" + procs)
    return {"fatal": fatal, "anr": anr, "lines": len(lines)}


def force_stop_probe(out):
    """Kill the app while it is on a screen, reopen it, and record what a person would see.

    He works with a phone in his hand and the app can be killed at any moment: by the system,
    by a swipe, by a battery saver. This records the screen before the kill, the screen after
    the relaunch, whether the app came back where it was, and whether it says anything at all.
    It never judges the app: it reports what is on the glass, and names the step if it cannot
    get to a screen.
    """
    d = os.path.join(out, "forcestop")
    os.makedirs(d, exist_ok=True)
    rec = {"steps": []}

    def snap(tag):
        try:
            drive.shot(os.path.join(d, "shot_%s.png" % tag))
        except Exception:
            pass
        t = drive.texts(drive.ui())
        rec["steps"].append({"tag": tag, "texts": t[:20]})
        return t

    before = snap("before")
    rec["screen_before"] = before[:12]
    try:
        drive.sh("am", "force-stop", drive.PKG)
    except Exception as e:
        rec["error"] = "force-stop failed: %s" % e
        return rec
    time.sleep(1.0)
    try:
        drive.sh("monkey", "-p", drive.PKG, "-c", "android.intent.category.LAUNCHER", "1")
    except Exception:
        pass
    time.sleep(4.0)
    after = snap("after")
    rec["screen_after"] = after[:12]
    rec["came_back_to_the_same_screen"] = bool(before and after and before[0] == after[0])
    rec["lost_everything"] = not any(x.strip() for x in after)
    said = [x for x in after if any(k in x for k in ("خطأ", "مشكلة", "مفيش", "حصل"))]
    rec["says_something"] = said[:3]
    with open(os.path.join(d, "forcestop.md"), "w", encoding="utf-8") as f:
        f.write("# force-stop mid-action\n\n")
        f.write("before: %s\n\nafter: %s\n\n"
                % (" | ".join(before[:10]) or "(nothing)",
                   " | ".join(after[:10]) or "(nothing)"))
        f.write("same screen: %s\nsays something: %s\n"
                % (rec["came_back_to_the_same_screen"], rec["says_something"] or "nothing"))
    return rec



def coldstart(out_dir):
    """وقت فتح التطبيق من `am start -W` — رقم من النظام، مش من بحث الأداة.

    `C08` بيقيس من دوسة الأيقونة لحد ما الأداة تلاقي الـanchor، وده بيدخل فيه كارت
    الإذن ودورة البحث: ٣٢ ثانية على pixel7 مش معناها إن التطبيق بياخد ٣٢ ثانية يفتح.
    الرقم اللي بيوصف الفتح هو اللي `am start -W` بيقوله: `TotalTime` و`WaitTime`.

    تلات مرات بارد (force-stop قبل كل واحدة) وتلاتة دافي، و`Displayed` من لوج النظام.
    """
    import re as _re
    pkg = drive.PKG
    try:
        out = drive.sh("cmd", "package", "resolve-activity", "--brief", "-a",
                       "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", pkg)
        comps = [l.strip() for l in out.splitlines() if "/" in l]
        comp = comps[-1] if comps else ""
    except Exception as e:
        print("COLDSTART-FAILED resolve: %s" % e, flush=True)
        return
    if not comp:
        print("COLDSTART-FAILED no launcher activity for %s" % pkg, flush=True)
        return
    lines = []
    for kind in ("cold", "warm"):
        for i in range(1, 4):
            if kind == "cold":
                drive.sh("am", "force-stop", pkg)
                time.sleep(1.2)
            t0 = time.time()
            try:
                res = drive.sh("am", "start", "-W", "-n", comp)
            except Exception as e:
                print("COLDSTART-FAILED %s %d: %s" % (kind, i, e), flush=True)
                continue
            wall = int((time.time() - t0) * 1000)
            total = _re.search(r"TotalTime:\s*(\d+)", res)
            wait = _re.search(r"WaitTime:\s*(\d+)", res)
            line = ("COLDSTART run=%d type=%s comp=%s TotalTime=%sms WaitTime=%sms wall=%dms"
                    % (i, kind, comp,
                       total.group(1) if total else "none", wait.group(1) if wait else "none", wall))
            print(line, flush=True)
            lines.append(line)
            time.sleep(2.0)
    try:
        disp = drive.sh("logcat", "-b", "all", "-d")
        hits = [l for l in disp.splitlines() if "Displayed" in l or "Fully drawn" in l]
        path = os.path.join(out_dir, "coldstart-displayed.txt")
        with open(path, "w", encoding="utf-8") as f:
            f.write("\n".join(hits[-40:]))
        print("COLDSTART displayed-lines=%d file=%s" % (len(hits), path), flush=True)
        for h in hits[-6:]:
            print("COLDSTART displayed %s" % h.strip(), flush=True)
    except Exception as e:
        print("COLDSTART-FAILED logcat: %s" % e, flush=True)


def main():
    out = out_dir()
    os.makedirs(out, exist_ok=True)
    lane = lane_meta()
    ids = resolve(os.environ.get("TRACE_ONLY", ""))

    if ids is not None:
        selected = [p["id"] for p in drive.CFG["paths"] if p["id"] in ids]
        if not selected and not any(stage_on(s, ids) for s in STAGES):
            print("lane: nothing selected. TRACE_ONLY=%r matches no path id and no stage (%s)"
                  % (os.environ.get("TRACE_ONLY"), ", ".join(STAGES)), flush=True)
            return 2
        drive.CFG["paths"] = [p for p in drive.CFG["paths"] if p["id"] in ids]
        # drive.main() decides what to run from TRACE_ONLY, which it reads as stage
        # names ("paths","nav","rx","money","lock","round2"). A lane is asked for
        # check ids, so before this line every stage stayed off and the lane came
        # back PASS having run three bookkeeping checks and nothing else. Turn on
        # exactly the stages whose checks were asked for.
        groups = []
        if any(p["id"] in ids for p in drive.CFG["paths"]):
            groups.append("paths")
        for stage, group in (("C17", "nav"), ("C19", "rx"), ("C20", "money"),
                             ("C21", "money"), ("C12", "lock"),
                             ("C09c", "patientswitch")):
            if stage_on(stage, ids) and group not in groups:
                groups.append(group)
        drive.ONLY = groups
        if not stage_on("C09c", ids):
            drive.run_patient_switch = lambda: None
        if not stage_on("C17", ids):
            drive.check_nav = lambda: None
        if not stage_on("C19", ids):
            drive.run_prescription = lambda: None
        if not stage_on("C20", ids):
            drive.run_money = lambda: None
        if not stage_on("C21", ids) and hasattr(drive, "run_visit_items"):
            drive.run_visit_items = lambda: None
        if not stage_on("C12", ids):
            drive.run_lock = lambda: None
    else:
        selected = [p["id"] for p in drive.CFG["paths"]] + list(STAGES)

    print("lane: %s  api %s  profile %s  locale %s  font %s  checks %s"
          % (lane.get("name") or "?", lane.get("api", "?"), lane.get("profile", "?"),
             lane.get("locale", "?"), lane.get("font_scale", "?"),
             ",".join(selected) if ids is not None else "all"), flush=True)

    # 26/12: he had the bottom bar removed from the lock screen. C12 (a tab press under the
    # lock), C12c and C12d (the screen that press names) assert a behaviour that no longer exists
    # by his own decision. They are retired here, with the reason printed and recorded, instead of
    # going red forever and being blamed on the app.
    retired = {
        "C12": "the bar is not drawn under the lock - his decision 26/12",
        "C12c": "needs a tab press under the lock",
        "C12d": "needs a tab press under the lock",
    }
    _orig_check = getattr(drive, "check", None)
    if _orig_check is not None:
        def _retiring_check(cid, name, status, detail, *a, **kw):
            if cid in retired:
                print("RETIRED %s %s — %s" % (cid, name, retired[cid]), flush=True)
                return
            return _orig_check(cid, name, status, detail, *a, **kw)
        drive.check = _retiring_check

    t0 = time.time()
    rc = drive.main()
    secs = time.time() - t0

    # after the walk: the crash/ANR count for this lane, and the kill-and-restart probe. Both are
    # evidence about the app, neither changes a verdict the driver already reached.
    try:
        crash_counts = harvest_crash(out)
    except Exception as e:  # a probe that failed is not a crash
        crash_counts = {"error": str(e)}
    try:
        force = force_stop_probe(out)
    except Exception as e:
        force = {"error": str(e)}

    # الشريط الفاتح تحت البار: قياس بالبكسل على شاشة البداية. قياس، مش إصلاح: السؤال
    # كان «الشريط ده من النظام ولا من التطبيق؟»، والإجابة بتيجي من الأرقام على الجهاز.
    try:
        import strip_probe
        strip = strip_probe.measure(out, lane.get("name") if isinstance(lane, dict) else str(lane),
                                    ensure=drive.ensure_home)
    except Exception as e:
        strip = {"error": str(e)}
        print("STRIP-FAILED %s" % e, flush=True)

    try:
        coldstart(out)
    except Exception as e:
        print("COLDSTART-FAILED %s" % e, flush=True)

    ran = [r.get("id") for r in drive.RESULTS]
    annotate(out, lane, ran, ids)
    setup = read_setup(out)
    data = write_lane_json(out, lane, ids, ran, rc, secs, setup)
    data["crash"] = crash_counts
    data["force_stop"] = force
    data["strip"] = strip
    try:
        with open(os.path.join(out, "lane.json"), "w", encoding="utf-8") as f:
            json.dump(data, f, ensure_ascii=False, indent=1)
    except Exception:
        pass
    print("lane: %s after %.1f s, %s" % (data["lane"], secs, data["verdict"]), flush=True)
    if data.get("not_measured"):
        print("NOT-MEASURED %s: %s" % (data["lane"], "; ".join(data["not_measured"])), flush=True)
    return rc


if __name__ == "__main__":
    sys.exit(main())
