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
import json
import os
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import drive  # noqa: E402  the driver is the only thing that judges a check

CAT = json.load(open(os.path.join(HERE, "lanes.json"), encoding="utf-8"))
GROUPS = CAT["groups"]

# Stages main() runs outside the paths list. A requested id that starts with one
# of these switches that stage on (C19b -> C19, C20f -> C20, C12c -> C12).
STAGES = ("C17", "C19", "C20", "C21", "C12", "C28", "C29", "C29b")

# No total is asserted here. A hard number went stale the moment C29 joined STAGES: this branch
# said 29 while a full walk reported 30, and a lane's own honesty line is the last place a wrong
# count belongs. The walk says what it walked; the count comes from the rows.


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
        honesty = "FULL LANE: the whole walk on this device."
    else:
        honesty = ("PARTIAL LANE: %d check(s) of the gate's walk ran here (%s). "
                   "A green lane is not a green gate." % (len(ran), ",".join(ran)))
    lines = open(sm, encoding="utf-8").read().splitlines()
    kept, placed = [], False
    for ln in lines:
        if ln.startswith("runner "):
            kept.append(lane_line)
            continue
        kept.append(ln)
        if ln.startswith("Emulator evidence") and not placed:
            kept.append("")
            kept.append(honesty)
            placed = True
    open(sm, "w", encoding="utf-8").write("\n".join(kept) + "\n")


def did_measure(out):
    """(did_measure, why). False when the app never landed on the device or no check wrote evidence.

    Two separate ways a lane can look busy and measure nothing: the APK was never installed (the
    emulator action ran a script that died before `adb install`), or the checks ran but every one
    of them stopped before writing a verdict. Both are facts about the lane, not about the app,
    and neither may publish a verdict.
    """
    try:
        pkgs = drive.sh("pm", "list", "packages", drive.PKG) or ""
    except Exception as e:
        return False, "could not ask the device what is installed: %s" % e
    if drive.PKG not in pkgs:
        return False, ("the app was never installed on this device: `pm list packages` has no %s"
                       % drive.PKG)
    dirs = []
    if os.path.isdir(out):
        dirs = [x for x in os.listdir(out) if os.path.isdir(os.path.join(out, x))]
    with_verdict = [x for x in dirs if os.path.exists(os.path.join(out, x, "verdict.json"))]
    if not with_verdict:
        return False, ("the app was installed but no check wrote a verdict.json, so nothing was "
                       "measured")
    return True, "installed, and %d check(s) wrote evidence" % len(with_verdict)


def write_lane_json(out, lane, ids, ran, rc, secs, setup):
    counts = {}
    for r in drive.RESULTS:
        s = str(r.get("status", "?"))
        counts[s] = counts.get(s, 0) + 1
    # A lane that measured nothing it could judge is not a red against the app. On 51967211549
    # C29 was the only non-PASS and its own detail was «no fingerprint could be enrolled on this
    # device»: rc was non-zero, no row said FAIL, and the lane still printed FAIL. Keep the lane
    # job's own failure visible in rc, and name the lane by what it could judge.
    # A device that never answered adb measured nothing about the app. lane_setup.sh writes
    # device.json when the liveness gate fails, and that is a verdict about the runner.
    dev = {}
    try:
        dev = json.load(open(os.path.join(out, "device.json"), encoding="utf-8"))
    except Exception:
        dev = {}
    # Did this lane measure the app at all? A lane that never installed the APK still produced a
    # verdict tonight — the run page said «no files found at results/queued» and reported it as a
    # test failure, which reads as the app failing when the lane never started. Same rule as
    # NOT-COMPILED: name the state, and name it before the verdict rather than after it.
    measured, measured_why = did_measure(out)
    if dev.get("device_never_usable"):
        verdict = "NOT-TESTED"
    elif not measured:
        verdict = "NOT-MEASURED"
    elif rc == 0:
        verdict = "PASS"
    elif not [r for r in drive.RESULTS if str(r.get("status", "")).startswith("FAIL")] \
            and any(str(r.get("status", "")) == "NOT-TESTED" for r in drive.RESULTS):
        verdict = "NOT-TESTED"
    else:
        verdict = "FAIL"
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
        "device_never_usable": bool(dev.get("device_never_usable")),
        "measured": measured,
        "not_measured_why": None if measured else measured_why,
    }
    path = os.environ.get("LANE_JSON") or os.path.join(out, "lane.json")
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=1)
    return data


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
        # The driver's own slices, not the group name. A lane asked for "home" used to arrive at
        # the driver as TRACE_ONLY=home, which matched no slice, so it ran C05/C06 and the three
        # housekeeping checks and reported SUCCESS with none of the requested screens measured.
        # That is the shard bug: a green job that measured nothing. The group is resolved to ids
        # above, and the ids choose the slices here.
        slices = set()
        if selected:
            slices.add("paths")
        if stage_on("C17", ids):
            slices.add("nav")
        if stage_on("C19", ids):
            slices.add("rx")
        if stage_on("C20", ids) or stage_on("C21", ids):
            slices.add("money")
        if stage_on("C12", ids):
            slices.add("lock")
        if stage_on("C28", ids):
            slices.add("lockfix")
        if stage_on("C29", ids):
            slices.add("bio")
        if "C30" in ids:
            slices.add("real")
        drive.ONLY[:] = sorted(slices)
        if not stage_on("C17", ids):
            drive.check_nav = lambda: None
        if not stage_on("C19", ids):
            drive.run_prescription = lambda: None
        if not stage_on("C20", ids):
            drive.run_money = lambda: None
        if not stage_on("C21", ids):
            drive.run_visit_items = lambda: None
        if not stage_on("C12", ids):
            drive.run_lock = lambda: None
        if not stage_on("C28", ids):
            drive.run_lock_fix = lambda: None
        if not stage_on("C29", ids):
            drive.run_biometric_lock = lambda: None
        if not stage_on("C29b", ids):
            drive.run_biometric_armed = lambda: None
        # stage_on matches by prefix, so asking for C29b also switches C29 on. The proof lane
        # wants the armed screen only; it enrols for itself, and C29's password-only frame is
        # not a second finding worth paying 90 seconds for in a job that exists to be fast.
        if any(i == "C29b" for i in ids) and not any(i == "C29" for i in ids):
            drive.run_biometric_lock = lambda: None
    else:
        drive.ONLY[:] = []
        selected = [p["id"] for p in drive.CFG["paths"]] + list(STAGES)

    print("lane: %s  api %s  profile %s  locale %s  font %s  checks %s"
          % (lane.get("name") or "?", lane.get("api", "?"), lane.get("profile", "?"),
             lane.get("locale", "?"), lane.get("font_scale", "?"),
             ",".join(selected) if ids is not None else "all"), flush=True)

    t0 = time.time()
    rc = drive.main()
    secs = time.time() - t0

    ran = [r.get("id") for r in drive.RESULTS]
    annotate(out, lane, ran, ids)
    setup = read_setup(out)
    data = write_lane_json(out, lane, ids, ran, rc, secs, setup)
    print("lane: %s after %.1f s, %s" % (data["lane"], secs, data["verdict"]), flush=True)
    return rc


if __name__ == "__main__":
    sys.exit(main())
