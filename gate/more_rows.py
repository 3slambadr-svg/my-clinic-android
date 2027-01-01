#!/usr/bin/env python3
"""Open «المزيد» and tap every drawer row on its own, three times, and keep the logcat.

Reproduction for the doctor's 1/1 23:45 report: any row in «المزيد» makes the app hang
and sometimes close. This does not judge the app — it taps, waits, and records what the
device did, so the stack trace comes from the device and not from a guess.

    TRACE_APK=/path/app-clinic.apk python3 gate/more_rows.py

Writes results/more-rows/summary.md, one folder per row with the dump and screenshot
before/after the tap, and results/more-rows/crash.log (the whole crash buffer).
Nothing is changed in the app or the repo.
"""
import json
import os
import re
import sys
import time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import drive  # noqa: E402

ROWS = ["الحسابات", "حسابات النهاردة", "المدفوعات", "المصروفات", "مستلزمات العيادة",
        "الروشتات", "الإشعارات", "سجل الأخطاء", "الإعدادات"]
MORE = "المزيد"
ROUNDS = int(os.environ.get("MORE_ROUNDS") or 3)
OUT = os.path.join(drive.OUT, "more-rows")


def shot(path):
    try:
        drive.shot(path)
    except Exception as e:
        print("shot failed %s: %s" % (path, e), flush=True)


def crash_lines():
    """The app's own crash entries since the last clear, from the crash buffer."""
    try:
        out = drive.sh("logcat", "-b", "crash", "-d", "-v", "brief")
    except Exception as e:
        return "", "logcat failed: %s" % e
    keep, take = [], False
    for line in out.splitlines():
        if "FATAL EXCEPTION" in line or drive.PKG in line:
            take = True
        if take:
            keep.append(line)
    return out, "\n".join(keep)


def open_drawer():
    """«المزيد» from the bottom bar. Returns (ok, why)."""
    hits = drive.tappable(drive.find(drive.ui(), MORE))
    if not hits:
        return False, "«%s» مش على الشاشة" % MORE
    drive.tap(*max(hits, key=lambda h: h["tap"][1])["tap"])
    time.sleep(1.5)
    return True, "opened"


def back_home():
    """Leave whatever opened, without assuming it opened."""
    for _ in range(3):
        if drive.PKG in (drive.top_activity() or ""):
            t = drive.texts(drive.ui())
            if any("طابور النهاردة" in x for x in t):
                return
        drive.sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.0)


def main():
    os.makedirs(OUT, exist_ok=True)
    drive.sh("logcat", "-c")
    drive.sh("logcat", "-G", "16M")
    rows = []
    for rnd in range(1, ROUNDS + 1):
        for label in ROWS:
            back_home()
            ok, why = open_drawer()
            d = os.path.join(OUT, "r%d-%s" % (rnd, label))
            os.makedirs(d, exist_ok=True)
            rec = {"round": rnd, "row": label, "drawer": why}
            if not ok:
                rec["result"] = "DRAWER-NOT-OPEN"
                rows.append(rec)
                continue
            shot(os.path.join(d, "before.png"))
            with open(os.path.join(d, "before.xml"), "w", encoding="utf-8") as f:
                f.write(drive.ui())
            hits = drive.tappable(drive.find(drive.ui(), label))
            rec["hits"] = len(hits or [])
            if not hits:
                rec["result"] = "ROW-NOT-FOUND"
                rows.append(rec)
                continue
            h = max(hits, key=lambda x: x["tap"][1])
            rec["tap"] = list(h["tap"])
            pid_before = drive.sh("pidof", drive.PKG).strip()
            t0 = time.time()
            drive.tap(*h["tap"])
            # ٦ ثواني: «بيعلّق» مش «بيقفل» — الوقفة نفسها نتيجة، مش بس الكراش
            time.sleep(6.0)
            rec["ms"] = int((time.time() - t0) * 1000)
            pid_after = drive.sh("pidof", drive.PKG).strip()
            top = drive.top_activity()
            rec["pid_before"], rec["pid_after"], rec["top"] = pid_before, pid_after, top
            shot(os.path.join(d, "after.png"))
            xml = drive.ui()
            with open(os.path.join(d, "after.xml"), "w", encoding="utf-8") as f:
                f.write(xml)
            rec["texts_after"] = drive.texts(xml)[:12]
            whole, crash = crash_lines()
            if "FATAL EXCEPTION" in whole:
                rec["result"] = "CRASH"
                with open(os.path.join(d, "stack.txt"), "w", encoding="utf-8") as f:
                    f.write(whole)
            elif not pid_after or (pid_before and pid_after and pid_before != pid_after):
                rec["result"] = "PROCESS-DIED (no stack in buffer)"
            elif drive.PKG not in (top or ""):
                rec["result"] = "APP-NOT-IN-FRONT after the tap"
            elif drive.screen_key() == getattr(open_drawer, "_last_key", None):
                rec["result"] = "NO-CHANGE"
            else:
                rec["result"] = "OPENED"
            rows.append(rec)
            print("%s round %d: %s %s" % (label, rnd, rec["result"], rec.get("top", "")), flush=True)

    whole, _ = crash_lines()
    with open(os.path.join(OUT, "crash.log"), "w", encoding="utf-8") as f:
        f.write(whole or "the crash buffer is empty\n")
    with open(os.path.join(OUT, "rows.json"), "w", encoding="utf-8") as f:
        json.dump(rows, f, ensure_ascii=False, indent=1)

    lines = ["# المزيد — صف × نتيجة", "",
             "commit %s · versionCode %s · %s" % (os.environ.get("GITHUB_SHA", "?"),
                                                  os.environ.get("MORE_VCODE", "?"),
                                                  drive.sh("getprop", "ro.build.version.sdk").strip()),
             "", "| صف | جولة | النتيجة | topResumedActivity |", "|---|---|---|---|"]
    for r in rows:
        lines.append("| %s | %d | %s | %s |" % (r["row"], r["round"], r["result"],
                                                (r.get("top") or "")[:60]))
    with open(os.path.join(OUT, "summary.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")
    print("\n".join(lines))
    return 0


if __name__ == "__main__":
    sys.exit(main())
