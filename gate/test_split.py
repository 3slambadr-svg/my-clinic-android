#!/usr/bin/env python3
"""Split the androidTest results into what the app did and what the instrument could not do.

A JUnit XML has two outcomes — pass and fail — and this project needs four, because most of the
red on the small lane is the harness, not the app: a `LazyColumn` row below the fold, a drawer
that stayed open, a form the driver never reached. Counting those as app failures makes a full
round red for no reason and sends a fix back to a worker that has nothing to fix.

Buckets, decided by the failure's own first message (never by the "Caused by" chain):
  timeout      the message is a Compose wait that expired, or the harness's own ceiling
               (`HarnessTimeout` — the stress base throws it carrying the screen it saw)
  prerequisite the message says something was not measured
  assertion    everything else — this is the only bucket that means the app is wrong

The exception's own class name is part of the message now. Without it a harness ceiling and a
Compose wait that expired are indistinguishable once the message stops being the framework's
wording, and the launch failure below looked exactly like an app assertion.

Usage: python3 gate/test_split.py [outfile]
"""
import glob
import os
import sys
import xml.etree.ElementTree as ET

TIMEOUT = ("Condition still not satisfied", "ComposeTimeoutException", "IdlingResourceTimeout",
           "HarnessTimeout")
NOT_MEASURED = ("prerequisite not met", "was not measured", "not measured", "could not be measured",
                "nothing was measured", "was never measured",
                # Compose's own words for "the host activity has no composition yet". Run
                # 52329306533 on api34-small failed `the_doctor_still_sees_everything` with
                # this, and counting it as an assertion is what moved the small lane from
                # assertions=4 to assertions=5 between three runs of one tree: the app was
                # never drawn, so nothing about the app was asserted. A real crash on launch
                # does not look like this - it kills the process and the test errors out.
                "No compose hierarchies found")


def first_line(node):
    text = (node.get("type") or "") + " " + (node.get("message") or "") + " " + (node.text or "")
    text = " ".join(text.split())
    return text.strip()


def classify(msg):
    # The primary message only. A real assertion can carry a ComposeTimeoutException in its
    # "Caused by" chain (the wait that expired while the screen stayed wrong) and that must stay
    # an assertion: LiveRefreshTest is exactly that case.
    head = msg.split("Caused by")[0]
    for m in TIMEOUT:
        if m in head:
            return "timeout"
    for m in NOT_MEASURED:
        if m in head:
            return "prerequisite"
    return "assertion"


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else None
    files = sorted(glob.glob("app/build/outputs/androidTest-results/**/*.xml", recursive=True))
    counts = {"assertion": 0, "prerequisite": 0, "timeout": 0}
    passed = skipped = 0
    rows = []
    for f in files:
        try:
            root = ET.parse(f).getroot()
        except Exception as e:                      # a broken report is the instrument, not the app
            rows.append(("report", "report-unreadable", f, str(e)[:120]))
            continue
        for tc in root.iter("testcase"):
            node = tc.find("failure")
            if node is None:
                node = tc.find("error")
            if node is None:
                if tc.find("skipped") is not None:
                    skipped += 1
                else:
                    passed += 1
                continue
            msg = first_line(node)
            bucket = classify(msg)
            counts[bucket] += 1
            name = (tc.get("classname", "").split(".")[-1] or "?") + "." + (tc.get("name") or "?")
            rows.append((bucket, name, f, msg[:300]))
    lines = []
    lines.append("TESTS assertions=%d prerequisite=%d timeout=%d skipped=%d passed=%d"
                 % (counts["assertion"], counts["prerequisite"], counts["timeout"], skipped, passed))
    for bucket, name, f, msg in rows:
        lines.append("TESTS-ROW|%s|%s|%s" % (bucket, name, msg))
    body = "\n".join(lines) + "\n"
    print(body)
    if out:
        os.makedirs(os.path.dirname(out) or ".", exist_ok=True)
        open(out, "w", encoding="utf-8").write(body)


if __name__ == "__main__":
    main()
