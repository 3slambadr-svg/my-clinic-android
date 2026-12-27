#!/usr/bin/env python3
"""يكتب `results/summary.md` في آخر كل تشغيل، وفيه الـsha والـrun id والأرقام اللي اتقرت فعلاً.

السبب: صفحة التقدّم كانت بتقرا `results/summary.md` لِـ`542c91a` و`results/build.md` لِـ`2423bc7`
من 25/12، والملف نفسه بيفتح بسطر بيقول إنه قديم لو الـsha مش مطابق. يعني ملف الدليل موجود
ومربوط، وبس مش بيتكتب. اللي مش مكتوب بيبقى ذاكرة، واللي مكتوب بيبقى قياس.

العدّ مابيتكتبش هنا من جديد: `gate/read-junit.py` هو اللي بيقرا الـXML (نفس السبب اللي اتكتب
عشانه: `regex` على `<testcase>` بيلخبط نتيجة عنصر بنتيجة اللي بعده). السكربت ده بينده عليه
ويجمع أرقامه.

    python3 gate/run_summary.py --sha <sha> --run-id <id> [--out results/summary.md]
"""

import argparse
import glob
import os
import re
import shutil
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
JUNIT = os.path.join(HERE, "read-junit.py")


def count_with_read_junit(pattern):
    """(tests, pass, fail, skip, files, failures) من مجموع ما يقوله `read-junit.py`."""
    files = sorted(glob.glob(pattern, recursive=True))
    total = {"tests": 0, "pass": 0, "fail": 0, "skip": 0}
    failures = []
    for path in files:
        try:
            out = subprocess.run([sys.executable, JUNIT, path], capture_output=True, text=True, timeout=120).stdout
        except Exception as e:
            failures.append("%s — read-junit could not run: %s" % (path, e))
            continue
        m = re.search(r"tests=(\d+) pass=(\d+) fail=(\d+) skip=(\d+)", out)
        if not m:
            failures.append("%s — read-junit printed no counts" % path)
            continue
        total["tests"] += int(m.group(1))
        total["pass"] += int(m.group(2))
        total["fail"] += int(m.group(3))
        total["skip"] += int(m.group(4))
        for line in out.splitlines():
            if line.startswith("FAIL "):
                failures.append(line[5:].strip())
    return total, files, failures


def read_static(path):
    """(pass, fail, na, red_lines) من سطور `GATE Sxx … STATUS` اللي كتبها `static_checks.py`."""
    if not os.path.exists(path):
        return None
    passed = failed = na = 0
    red = []
    for line in open(path, encoding="utf-8", errors="replace"):
        m = re.match(r"GATE (S\d+\S*) (\S+) (PASS|FAIL|NOT-APPLICABLE|NOT-TESTED)\s*(.*)", line.strip())
        if not m:
            continue
        status = m.group(3)
        if status == "PASS":
            passed += 1
        elif status == "FAIL":
            failed += 1
            red.append("%s %s — %s" % (m.group(1), m.group(2), m.group(4).strip()[:300]))
        else:
            na += 1
    return {"pass": passed, "fail": failed, "na": na, "red": red}


def line(label, value):
    return "- %s: %s" % (label, value)


def main(argv):
    ap = argparse.ArgumentParser()
    ap.add_argument("--sha", required=True)
    ap.add_argument("--run-id", required=True)
    ap.add_argument("--unit", default="app/build/test-results")
    ap.add_argument("--device", default="app/build/outputs/androidTest-results")
    ap.add_argument("--static", default="results/static.md")
    ap.add_argument("--out", default="results/summary.md")
    args = ap.parse_args(argv)

    os.makedirs(os.path.dirname(args.out) or ".", exist_ok=True)
    # الملف اللي قبله بيتحفظ باسم الـsha بتاعه — مش بيتمسح، بس مابيفضلش هو اللي بيتقري.
    if os.path.exists(args.out):
        first = open(args.out, encoding="utf-8", errors="replace").readline().strip()
        m = re.search(r"([0-9a-f]{7,40})", first)
        old = m.group(1)[:12] if m else "unknown"
        if old != args.sha[:12]:
            keep = os.path.join(os.path.dirname(args.out), "summary-%s.md" % old)
            shutil.copyfile(args.out, keep)

    unit, unit_files, unit_fail = count_with_read_junit(os.path.join(args.unit, "**", "TEST-*.xml"))
    device, device_files, device_fail = count_with_read_junit(
        os.path.join(args.device, "**", "*.xml"))
    static = read_static(args.static)

    out = []
    out.append("# gate — %s" % args.sha)
    out.append("")
    out.append("RUN %s  commit %s  written %s" % (args.run_id, args.sha[:12],
                                                  __import__("datetime").datetime.utcnow().strftime("%Y-%m-%dT%H:%M:%SZ")))
    out.append("If those numbers are not the run and the commit you are reading about, this file is stale.")
    out.append("")
    out.append("## what this run measured")
    out.append("")
    if unit_files:
        out.append(line("unit tests", "%d tests, %d failed, %d skipped, %d result files"
                        % (unit["tests"], unit["fail"], unit["skip"], len(unit_files))))
    else:
        out.append(line("unit tests", "not measured — no result file in this run"))
    if device_files:
        out.append(line("device tests", "%d tests, %d failed, %d skipped, %d result files"
                        % (device["tests"], device["fail"], device["skip"], len(device_files))))
    else:
        out.append(line("device tests", "not measured — no device lane ran in this run"))
    if static is None:
        out.append(line("static gates", "not measured — results/static.md is absent"))
    else:
        out.append(line("static gates", "%d PASS, %d FAIL, %d not applicable"
                        % (static["pass"], static["fail"], static["na"])))
    out.append("")

    red = list(static["red"]) if static else []
    red += ["unit %s" % f for f in unit_fail]
    red += ["device %s" % f for f in device_fail]
    if red:
        out.append("## red")
        out.append("")
        for r in red[:40]:
            out.append("- " + r)
        out.append("")
    else:
        out.append("## red")
        out.append("")
        out.append("- none")
        out.append("")

    text = "\n".join(out)
    with open(args.out, "w", encoding="utf-8") as f:
        f.write(text)
    # ملف لكل sha (دليل دايم، مابيتكتبش عليه) + `latest.md` للواجهة.
    # ملف واحد بيتكتب بالقوة = آخر تشغيل خلص هو اللي بيتقري، مش أحدث شجرة — والقارئ
    # مايقدرش يسأل عن sha معيّن. الملفين بيفصلوا السؤالين.
    d = os.path.dirname(args.out) or "."
    with open(os.path.join(d, "summary-%s.md" % args.sha), "w", encoding="utf-8") as f:
        f.write(text)
    with open(os.path.join(d, "latest.md"), "w", encoding="utf-8") as f:
        f.write(text)
    print(text)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
