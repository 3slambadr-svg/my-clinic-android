#!/usr/bin/env python3
"""Re-judge a finished gate run from the evidence it already committed.

No emulator, no device. Every path directory in the results tree holds the tree before
the tap, the tree at +450 ms, the tree after settle, and the logcat window around the
touch. That is everything the classifier needs, so a fixed classifier can be checked
against a real run without spending one more emulator minute.

    python3 gate/replay.py results

Prints one line per path: the verdict that was published, the verdict now, and why they
differ. Exits non-zero if any published verdict disagrees with the evidence, which is the
same contradiction the run itself now fails on.
"""

import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import drive  # noqa: E402


def read(p):
    try:
        return open(p, encoding="utf-8", errors="replace").read()
    except Exception:
        return ""


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else "results"
    if not os.path.isdir(root):
        print("no results directory at %r" % root)
        return 1
    changed, rows = 0, 0
    for name in sorted(os.listdir(root)):
        d = os.path.join(root, name)
        vj = os.path.join(d, "verdict.json")
        if not os.path.isfile(vj):
            continue
        v = json.loads(read(vj))
        expect = v.get("expect")
        if not expect or not os.path.isfile(os.path.join(d, "logcat_window.txt")):
            continue
        sl = {"main": read(os.path.join(d, "logcat_window.txt")),
              "events": read(os.path.join(d, "events_window.txt"))}
        before = read(os.path.join(d, "ui_before.xml"))
        mid = read(os.path.join(d, "ui_at_450ms.xml"))
        after = read(os.path.join(d, "ui_after.xml"))
        ok, missing, alias, forb, edits = drive.evaluate(after, expect)
        rec = {"_expect": expect, "pid": v.get("pid", "")}
        now = drive.classify(rec, sl, ok, missing, alias, forb, before, mid, after)
        was = v.get("verdict", "?")
        rows += 1
        flag = "" if now == was else "   <-- CHANGED"
        if now != was:
            changed += 1
        detail = ""
        if missing:
            detail = "  missing: %s" % ", ".join(missing)
        elif alias:
            detail = "  spec %s vs screen %s" % (", ".join(alias), ", ".join(alias.values()))
        print("REPLAY %-7s published %-18s now %-18s ms=%s%s%s"
              % (name, was, now, v.get("ms_to_screen", "?"), detail, flag))
    print("::notice::replay: %d paths, %d verdicts changed" % (rows, changed))
    return 0 if changed == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
