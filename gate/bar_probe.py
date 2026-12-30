#!/usr/bin/env python3
"""فحص الشريط السفلي لوحده: هل الدوسة على التاب بتنقل التطبيق؟

ليه الفحص ده موجود: في رن اللينز `52762184182` (api35-pixel7) الشيك C11 قال «التقارير
مش على الشاشة» وهي **موجودة** في الشجرة، وC20a قال «الرصيد مش مقروء» وهو **عمره ما
وصل شاشة المريض** — الأربع صور بتوع الشيك كانوا نفس الملف بالبايت. الحاجة اللي منعت
الوصول هي إن تاب «المرضى» ماستجابش لثمان دوسات على مركزه.

فالفحص ده بيسأل سؤال واحد: **الدوسة على التاب بتنقل ولا لأ** — خمس تابات، وكل دوسة
بتتسجل لوحدها (نقل؟ الشاشة اللي وصلها؟ إيه اللي تحت نقطة الدوسة في الشجرة؟).

وبيسأل سؤال تاني: **لو دُست على حافة التاب** (فوق/تحت) بدل مركزه — الفرق بينهم بيقول
لو فيه حاجة من المحتوى بترسم فوق جزء من الشريط وبتاكل الدوسة.

التشغيل: على جهاز/إيميوليتور متوصل بـadb، والتطبيق مسطّب ومفتوح على الرئيسية:
    python3 gate/bar_probe.py --package com.drbadr.myclinic.demo --out /tmp/bar-probe
"""
import argparse
import json
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

TABS = ["الرئيسية", "الحجوزات", "المرضى", "التقارير", "المزيد"]


def adb(*args, timeout=60):
    return subprocess.run(["adb", *args], capture_output=True, text=True, timeout=timeout)


def dump(out_path):
    """لقطة شجرة الواجهة — `uiautomator dump` بيكتب على الجهاز ونسحبه."""
    adb("shell", "uiautomator", "dump", "/sdcard/bar-ui.xml")
    adb("pull", "/sdcard/bar-ui.xml", out_path)
    if not os.path.exists(out_path):
        return None
    try:
        return ET.parse(out_path).getroot()
    except ET.ParseError:
        return None


def nodes(root):
    out = []
    for n in root.iter("node"):
        b = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", n.get("bounds", ""))
        if not b:
            continue
        x1, y1, x2, y2 = map(int, b.groups())
        out.append({
            "text": n.get("text", ""),
            "desc": n.get("content-desc", ""),
            "cls": (n.get("class", "") or "").split(".")[-1],
            "clickable": n.get("clickable") == "true",
            "bounds": [x1, y1, x2, y2],
        })
    return out


def texts(ns):
    return sorted({n["text"] for n in ns if n["text"].strip()})


def covering(ns, x, y):
    """كل العقد اللي نطقة الدوسة جواها، بالترتيب اللي في الشجرة (الأخير = الأعلى)."""
    hit = [n for n in ns if n["bounds"][0] <= x <= n["bounds"][2] and n["bounds"][1] <= y <= n["bounds"][3]]
    return [{"cls": n["cls"], "clickable": n["clickable"], "text": n["text"][:40],
             "bounds": n["bounds"]} for n in hit]


def shot(path):
    with open(path, "wb") as f:
        subprocess.run(["adb", "exec-out", "screencap", "-p"], stdout=f, timeout=60)


def find_tab(ns, label):
    for n in ns:
        if n["text"] == label:
            x1, y1, x2, y2 = n["bounds"]
            # النص نفسه `clickable=false` في Compose (الأب هو اللي بيستقبل)، فبندوّر
            # على أقرب عقدة قابلة للضغط حواليه.
            best, bestd = None, 10 ** 9
            for c in ns:
                if not c["clickable"]:
                    continue
                cx1, cy1, cx2, cy2 = c["bounds"]
                if cy1 <= y1 and cy2 >= y2:
                    d = abs(cx1 - x1) + abs(cx2 - x2)
                    if d < bestd:
                        best, bestd = c, d
            return (best or n)["bounds"]
    return None


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--package", default="com.drbadr.myclinic.demo")
    ap.add_argument("--out", default="/tmp/bar-probe")
    ap.add_argument("--settle", type=float, default=1.6)
    args = ap.parse_args()
    os.makedirs(args.out, exist_ok=True)

    rows = []
    root = dump(os.path.join(args.out, "ui_start.xml"))
    if root is None:
        print("BARPROBE FAIL no ui dump — is the device connected and the app open?")
        return 1
    start_texts = texts(nodes(root))

    for label in TABS:
        root = dump(os.path.join(args.out, "ui_before_%s.xml" % TABS.index(label)))
        ns = nodes(root) if root is not None else []
        b = find_tab(ns, label)
        if b is None:
            rows.append({"tab": label, "found": False})
            print("BARPROBE tab=%s found=no" % label, flush=True)
            continue
        x1, y1, x2, y2 = b
        cx, cy = (x1 + x2) // 2, (y1 + y2) // 2
        under = covering(ns, cx, cy)
        before = set(texts(ns))
        adb("shell", "input", "tap", str(cx), str(cy))
        time.sleep(args.settle)
        after_root = dump(os.path.join(args.out, "ui_after_%s.xml" % TABS.index(label)))
        after = set(texts(nodes(after_root)) if after_root is not None else [])
        navigated = after != before
        tag = "%d-%s" % (TABS.index(label), label)
        shot(os.path.join(args.out, "shot_after_%s.png" % tag))
        row = {
            "tab": label, "found": True, "tap": [cx, cy], "tab_bounds": b,
            "navigated": navigated,
            "new_texts": sorted(after - before)[:12],
            "gone_texts": sorted(before - after)[:12],
            "under_the_tap": under,
            "shot": "shot_after_%s.png" % tag,
        }
        rows.append(row)
        print("BARPROBE tab=%s bounds=%s tap=%s navigated=%s new=%s under=%s"
              % (label, b, [cx, cy], "yes" if navigated else "no",
                 sorted(after - before)[:6],
                 [(u["cls"], u["clickable"], u["bounds"]) for u in under[-3:]]), flush=True)
        # رجّع التطبيق للرئيسية قبل التاب اللي بعده
        for n in nodes(dump(os.path.join(args.out, "ui_reset.xml")) or ET.Element("x")):
            pass
        home = find_tab(nodes(dump(os.path.join(args.out, "ui_home.xml")) or ET.Element("x")), "الرئيسية")
        if home:
            hx = (home[0] + home[2]) // 2
            hy = (home[1] + home[3]) // 2
            adb("shell", "input", "tap", str(hx), str(hy))
            time.sleep(args.settle)

    # حافة التاب العلوية والسفلية: لو العليا بتنقل والسفلية لأ، فيه حاجة بترسم فوق السفلي.
    edges = {}
    root = dump(os.path.join(args.out, "ui_edges.xml"))
    ns = nodes(root) if root is not None else []
    b = find_tab(ns, "المرضى")
    if b:
        x1, y1, x2, y2 = b
        cx = (x1 + x2) // 2
        for name, y in (("top", y1 + 6), ("bottom", y2 - 6)):
            before = set(texts(nodes(dump(os.path.join(args.out, "ui_edge_%s_before.xml" % name)) or ET.Element("x"))))
            adb("shell", "input", "tap", str(cx), str(y))
            time.sleep(args.settle)
            after_root = dump(os.path.join(args.out, "ui_edge_%s_after.xml" % name))
            after = set(texts(nodes(after_root)) if after_root is not None else [])
            edges[name] = {"tap": [cx, y], "navigated": after != before,
                           "under_the_tap": covering(ns, cx, y)}
            print("BARPROBE edge=%s y=%s navigated=%s" % (name, y, "yes" if edges[name]["navigated"] else "no"),
                  flush=True)
            home = find_tab(nodes(dump(os.path.join(args.out, "ui_home2.xml")) or ET.Element("x")), "الرئيسية")
            if home:
                adb("shell", "input", "tap", str((home[0] + home[2]) // 2), str((home[1] + home[3]) // 2))
                time.sleep(args.settle)

    report = {"start_texts": start_texts, "tabs": rows, "edges": edges}
    with open(os.path.join(args.out, "bar-probe.json"), "w", encoding="utf-8") as f:
        json.dump(report, f, ensure_ascii=False, indent=1)

    print("\n| التاب | دُس على | نقل؟ | الجديد على الشاشة |")
    print("|---|---|---|---|")
    for r in rows:
        if not r.get("found"):
            print("| %s | — | مش موجود في الشجرة | — |" % r["tab"])
            continue
        print("| %s | %s | %s | %s |" % (
            r["tab"], r["tap"], "أيوه" if r["navigated"] else "لأ",
            ", ".join(r["new_texts"][:4]) or "—"))
    for k, v in edges.items():
        print("| المرضى (%s) | %s | %s | — |" % (k, v["tap"], "أيوه" if v["navigated"] else "لأ"))
    return 0


if __name__ == "__main__":
    sys.exit(main())
