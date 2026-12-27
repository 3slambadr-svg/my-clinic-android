#!/usr/bin/env python3
"""Lane entry point on the probe branch.

The harness calls this file on every lane. On this branch it runs the supplies +
expenses probe instead of the gate walk: same device, same APK, different question.
The gate itself is untouched: gate/drive.py and gate/paths.json are the branch's own
copies, and main's acceptance run is what decides a ship.

It writes lane.json in the gate's own schema, because a lane that ran 27 checks with 26
passes and one red, then exited 1 without a lane.json, is indistinguishable in the report
from a lane that never started: 51941695327 reported seven NO VERDICT rows for seven lanes
that had each measured something. The probe's own stdout is the source of the numbers, and
it is also kept as results/driver.log, per lane, written here and nowhere else.
"""
import json
import os
import re
import subprocess
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
OUT = os.environ.get("TRACE_OUT") or os.path.join(ROOT, "results")
PROBE = os.path.join(HERE, "probe_se.py")
LINE = re.compile(r"^PROBE (\S+) (\S+) (PASS|FAIL|NOT-TESTED|SKIP)\b\s*(.*)$")


def catalogue():
    try:
        return json.load(open(os.path.join(HERE, "lanes.json"), encoding="utf-8"))
    except Exception:
        return {}


def lane_meta(cat):
    name = os.environ.get("LANE_NAME", "")
    for l in cat.get("lanes") or []:
        if l.get("name") == name:
            return l
    return {}


def setup():
    try:
        return json.load(open(os.path.join(OUT, "setup.json"), encoding="utf-8"))
    except Exception:
        return {}


def main():
    os.makedirs(OUT, exist_ok=True)
    cat = catalogue()
    lane = lane_meta(cat)
    t0 = time.time()
    rows = []
    log_path = os.path.join(OUT, "driver.log")
    with open(log_path, "w", encoding="utf-8") as log:
        p = subprocess.Popen([sys.executable, PROBE], stdout=subprocess.PIPE,
                             stderr=subprocess.STDOUT, text=True, bufsize=1)
        for line in p.stdout:
            sys.stdout.write(line)
            sys.stdout.flush()
            log.write(line)
            m = LINE.match(line.rstrip("\n"))
            if m:
                rows.append({"id": m.group(1), "name": m.group(2),
                             "status": m.group(3), "detail": m.group(4).strip()})
        rc = p.wait()
    secs = time.time() - t0
    counts = {}
    for r in rows:
        counts[r["status"]] = counts.get(r["status"], 0) + 1
    failed = [r["id"] for r in rows if r["status"] == "FAIL"]
    # A red that begins with ENV: is the device, not the app: the probe could not measure
    # anything after it. On 51958096214 the pixel5 emulator's launcher ANR'd and P00 gave up
    # after 240 s, and the lane came back as a suite result with 2 failed — the same shape as
    # an app red. A lane that never became usable says so and is not counted against the app.
    env_blocked = [r for r in rows if r["status"] == "FAIL" and r["detail"].startswith("ENV:")]
    # lane_setup.sh writes device.json when the device never answered adb at all, which is
    # before any probe row exists. Same conclusion, earlier evidence.
    try:
        dev = json.load(open(os.path.join(OUT, "device.json"), encoding="utf-8"))
    except Exception:
        dev = {}
    if dev.get("device_never_usable") and not env_blocked:
        env_blocked = [{"id": "P0a", "detail": "ENV: the device never became usable (%s)"
                        % dev.get("why", "no reason recorded")}]
    app_failed = [r["id"] for r in failed if r not in [e["id"] for e in env_blocked]]
    # A probe that printed nothing is not a pass, whatever it exited with.
    if env_blocked and not app_failed:
        verdict = "NOT-TESTED"
    else:
        verdict = "PASS" if rc == 0 and rows and not failed else "FAIL"
    data = {
        "lane": lane.get("name") or os.environ.get("LANE_NAME") or "?",
        "group": os.environ.get("LANE_GROUP", ""),
        "api": lane.get("api", os.environ.get("LANE_API", "")),
        "profile": lane.get("profile", os.environ.get("LANE_PROFILE", "")),
        "locale": lane.get("locale", os.environ.get("LANE_LOCALE", "")),
        "font_scale": lane.get("font_scale", os.environ.get("LANE_FONT", "")),
        "checks_requested": os.environ.get("TRACE_ONLY", "") or "probe",
        "partial": False,
        "driver": "probe_se",
        "checks_run": [r["id"] for r in rows],
        "counts": counts,
        "failed": app_failed,
        "device_never_usable": bool(env_blocked),
        "env_blocked": [{"id": r["id"], "detail": r["detail"]} for r in env_blocked],
        "not_tested": [r["id"] for r in rows if r["status"] in ("NOT-TESTED", "SKIP")],
        "reds": {r["id"]: r["detail"] for r in rows if r["status"] == "FAIL"},
        "seconds": round(secs, 1),
        "rc": rc,
        "verdict": verdict,
        "commit": os.environ.get("GITHUB_SHA", ""),
        "run_id": os.environ.get("GITHUB_RUN_ID", ""),
        "setup": setup(),
    }
    with open(os.path.join(OUT, "lane.json"), "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=1)
    print("lane: %s after %.1f s, %s (%d checks, %d failed)"
          % (data["lane"], secs, verdict, len(rows), len(failed)), flush=True)
    if env_blocked:
        print("::warning::lane %s: the device never became usable — %s"
              % (data["lane"], env_blocked[0]["detail"]), flush=True)
        # red, because a lane that measured nothing must be seen, and named as the device's
        # fault in lane.json so the report does not charge it to the app.
        return 1
    return 0 if verdict == "PASS" else 1


if __name__ == "__main__":
    sys.exit(main())
