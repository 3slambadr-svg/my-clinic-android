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
    ap.add_argument("--rx", action="store_true",
                    help="بدل الشريط: افتح روشتة من «المزيد → الروشتات → فتح» وقيس صف الأزرار")
    args = ap.parse_args()
    os.makedirs(args.out, exist_ok=True)

    if args.rx:
        return rx_phase(args)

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




def tap_label(ns, label, settle):
    """يدوس على نصّ بالمركز بتاع أقرب أب قابل للضغط (النص في Compose مش قابل للضغط)."""
    b = find_tab(ns, label)
    if not b:
        return False
    adb("shell", "input", "tap", str((b[0] + b[2]) // 2), str((b[1] + b[3]) // 2))
    time.sleep(settle)
    return True


def rx_phase(args):
    """الشاشة اللي الدكتور شافها: صف «واتساب · انسخ الروشتة · إغلاق» فوق البار ولا مدفون.

    بيتحرك بالمسارات الحقيقية: المزيد → الروشتات → أول صف (وصفه «فتح»)، ويسجّل لكل عنصر
    حدوده، وحد البار (أعلى تاب في الشريط)، وهل العنصر تحت البار ولا فوقه.
    """
    out = args.out
    os.makedirs(out, exist_ok=True)
    log = []
    if not tap_label(nodes(dump(os.path.join(out, "rx_00_home.xml")) or ET.Element("x")), "المزيد", args.settle):
        print("RXPROBE FAIL «المزيد» مش موجود على الشاشة اللي بدأنا منها", flush=True)
        return 1
    if not tap_label(nodes(dump(os.path.join(out, "rx_01_more.xml")) or ET.Element("x")), "الروشتات", args.settle):
        print("RXPROBE FAIL «الروشتات» مش موجود في «المزيد»", flush=True)
        return 1
    ns = nodes(dump(os.path.join(out, "rx_02_list.xml")) or ET.Element("x"))
    opened = False
    # الصف بوصفه «فتح» في الكود (`PrescriptionRow.kt:109`)، بس **مش في الشجرة** على
    # api30/api29 — الـ`semantics` بتاع الصف مابيوصلش لـuiautomator. فبندوّر على سطر
    # الروشتة نفسه («… أدوية · …») وندوس على أقرب أب قابل للضغط.
    targets = [n for n in ns if n["desc"] == "فتح" and n["clickable"]]
    if not targets:
        # **«أدوية» الأول.** أول محاولة طلبت «أدوية» أو «روشتة» فطابت على زرار «+ روشتة»
        # وفتحت حوار اختيار المريض بدل الروشتة — والسطر الحقيقي هو اللي فيه «· N أدوية ·».
        ordered = [n for n in ns if "أدوية" in n["text"]] or \
                  [n for n in ns if "روشتة" in n["text"] and not n["text"].startswith("+")]
        for n in ordered:
            if True:
                b = find_tab(ns, n["text"]) if n["text"] else None
                if b:
                    targets = [{"bounds": b, "desc": "", "text": n["text"], "clickable": True}]
                    print("RXPROBE row-by-text «%s» bounds=%s" % (n["text"][:40], b), flush=True)
                    break
    for n in targets:
        adb("shell", "input", "tap", str((n["bounds"][0] + n["bounds"][2]) // 2),
            str((n["bounds"][1] + n["bounds"][3]) // 2))
        time.sleep(args.settle + 0.8)
        opened = True
        break
    shot(os.path.join(out, "rx_03_view.png"))
    root = dump(os.path.join(out, "rx_03_view.xml"))
    ns = nodes(root) if root is not None else []
    if not opened:
        print("RXPROBE FAIL مفيش صف بوصفه «فتح» — مش عارفين نفتح روشتة", flush=True)
        return 1

    seen_texts = {n["text"] for n in ns}
    if not ({"حفظ PDF", "إغلاق", "انسخ الروشتة"} & seen_texts):
        print("RXPROBE FAIL مش على شاشة الروشتة — اللي على الشاشة: %s"
              % sorted(seen_texts)[:12], flush=True)
    bar_top = min((n["bounds"][1] for n in ns if n["text"] in TABS), default=None)
    wanted = ["واتساب", "انسخ الروشتة", "إغلاق", "حفظ PDF", "طباعة", "المريض ملوش رقم مسجّل", "ضيف رقم"]
    for w in wanted:
        hit = next((n for n in ns if n["text"] == w), None)
        if hit is None:
            log.append({"text": w, "present": False})
            print("RXPROBE %-22s present=NO" % w, flush=True)
            continue
        buried = bar_top is not None and hit["bounds"][3] > bar_top
        log.append({"text": w, "present": True, "bounds": hit["bounds"], "buried": buried})
        print("RXPROBE %-22s bounds=%s buried_under_bar=%s" % (w, hit["bounds"], buried), flush=True)

    row = {"bar_top": bar_top, "items": log,
           "all_three_visible": all(any(i.get("text") == w and i.get("present") and not i.get("buried")
                                        for i in log)
                                    for w in ("انسخ الروشتة", "إغلاق"))}
    with open(os.path.join(out, "rx-probe.json"), "w", encoding="utf-8") as f:
        json.dump(row, f, ensure_ascii=False, indent=1)
    print("RXPROBE all_three_visible=%s bar_top=%s" % (row["all_three_visible"], bar_top), flush=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
