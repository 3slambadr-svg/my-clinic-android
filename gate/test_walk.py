#!/usr/bin/env python3
"""Prove the reading-walk in gate/drive.py without a device.

The device lab runs the lanes; this runs the driver's own reading logic against a fake
screen whose content sits on page 2 of a scroll. It answers three questions the patch has
to get right, and it answers them the same way on any machine:

  1. C20c's row count now finds a row that is below the fold (and the old one-liner did not).
  2. A walk that finds nothing says so with the swipe count spent, and leaves the screen
     where it started.
  3. A label found only after the walk is recorded as "missing before the walk, present
     after", so the verdict cannot make those two read the same.

Run: python3 gate/test_walk.py   (needs only the stdlib)
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import drive  # noqa: E402

PAGES = []


def node(text, y):
    return ('<node text="%s" content-desc="" class="android.widget.TextView" '
            'clickable="false" resource-id="" bounds="[40,%d][700,%d]" />'
            % (text, y, y + 40))


def page(*texts):
    body = "".join(node(t, 100 + 60 * i) for i, t in enumerate(texts))
    return '<hierarchy rotation="0">%s</hierarchy>' % body


def fake_adb(*a, **kw):
    a = [str(x) for x in a]
    if a[:2] == ["shell", "wm"]:
        return "Physical size: 768x1280\n"
    if a[:2] == ["shell", "cat"]:
        return PAGES[STATE["page"]]
    if a[:2] == ["shell", "uiautomator"]:
        return ""
    return ""


STATE = {"page": 0, "up": 0, "down": 0}


def swipe_up():
    STATE["up"] += 1
    STATE["page"] = min(STATE["page"] + 1, len(PAGES) - 1)


def swipe_down():
    STATE["down"] += 1
    STATE["page"] = max(STATE["page"] - 1, 0)


drive.adb = fake_adb
drive.swipe_up = swipe_up
drive.swipe_down = swipe_down

FAILS = []


def ok(name, cond, detail=""):
    print(("PASS  " if cond else "FAIL  ") + name + (("  " + detail) if detail else ""))
    if not cond:
        FAILS.append(name)


# ---- 1. C20c: the payment row is on page 2 ------------------------------------------------
PAGES[:] = [
    page("المدفوعات", "تحصيل النهاردة 50 ج.م", "3 دفعات مسجلة"),
    page("المدفوعات", "دفعة · فودافون كاش", "دفعة · كاش"),
]
STATE.update(page=0, up=0, down=0)
cfg = {"method": "فودافون كاش"}

old = [x for x in drive.texts(drive.ui()) if cfg["method"] in x]   # the line before the patch
rows, swipes = drive.method_rows(cfg)
ok("old one-viewport count misses the row (the defect)", len(old) == 0, "old=%d" % len(old))
ok("method_rows finds it after the walk", len(rows) == 1, "rows=%r swipes=%d" % (rows, swipes))
ok("the count reports the swipes it spent", swipes >= 1, "swipes=%d" % swipes)
ok("and stops at the end of the list instead of spending the budget", swipes < 3,
   "swipes=%d" % swipes)
ok("the count leaves the list where it started", STATE["page"] == 0, "page=%d" % STATE["page"])

# ---- 2. a walk that finds nothing is honest about it --------------------------------------
PAGES[:] = [page("المدفوعات", "مفيش حاجة")]
STATE.update(page=0, up=0, down=0)
found, swipes, _ = drive.read_below_fold(lambda: (False, "nothing here"), max_swipes=3)
ok("a missing row stays missing", found is False)
ok("it spent every swipe before saying so", swipes == 3, "swipes=%d" % swipes)
ok("it put the screen back", STATE["page"] == 0 and STATE["down"] == 3,
   "page=%d down=%d" % (STATE["page"], STATE["down"]))

# ---- 3. found-after-the-walk is recorded apart from absent-after-the-walk -----------------
PAGES[:] = [
    page("الإعدادات", "حسابي", "المزامنة السحابية"),
    page("الإعدادات", "بيانات العيادة", "المظهر"),
]
expect = {"all": ["حسابي", "المزامنة السحابية", "بيانات العيادة"]}

STATE.update(page=0, up=0, down=0)
res = drive.wait_expect(expect, timeout=600, max_swipes=0)
ok("without a walk the third card reads missing (the defect)", res[0] is False,
   "missing=%r" % (res[3],))
ok("and it is recorded as missing before any walk",
   drive.LAST_EXPECT["swipes"] == 0 and drive.LAST_EXPECT["missing_before_walk"] == ["بيانات العيادة"],
   str(drive.LAST_EXPECT))

STATE.update(page=0, up=0, down=0)
res = drive.wait_expect(expect, timeout=600, max_swipes=2)
ok("with a walk the screen is judged whole", res[0] is True, "missing=%r" % (res[3],))
ok("the verdict says it took a swipe", drive.LAST_EXPECT["swipes"] == 1, str(drive.LAST_EXPECT))
ok("the verdict separates before from after",
   drive.LAST_EXPECT["missing_before_walk"] == ["بيانات العيادة"]
   and drive.LAST_EXPECT["missing_after_walk"] == [], str(drive.LAST_EXPECT))

# ---- 4. a label that is nowhere is still nowhere after the walk ---------------------------
STATE.update(page=0, up=0, down=0)
res = drive.wait_expect({"all": ["حسابي", "بيانات العيادة", "حاجة مش موجودة خالص"]},
                        timeout=600, max_swipes=2)
ok("absent after the walk stays a failure", res[0] is False, "missing=%r" % (res[3],))
ok("and the verdict says it survived the walk",
   drive.LAST_EXPECT["missing_after_walk"] == ["حاجة مش موجودة خالص"], str(drive.LAST_EXPECT))


# ---- 5. C21e: the lines of one visit do not have to share a viewport -----------------------
PAGES[:] = [
    page("الزيارات", "حشو", "400"),
    page("تنظيف جير", "250", "خصم 50"),
    page("تنظيف جير", "250", "خصم 50"),
]
STATE.update(page=0, up=0, down=0)
needs = ["حشو", "تنظيف جير", "خصم"]
seen_rows = []


def _walk_complete():
    seen_rows.extend(drive.texts(drive.ui()))
    return (not [n for n in needs if not any(n in r for r in seen_rows)]), None


found, swipes, _ = drive.read_below_fold(_walk_complete, max_swipes=3, restore=False)
last_viewport = drive.texts(drive.ui())
ok("the visit lines are judged across the whole page", found is True, "swipes=%d" % swipes)
ok("a judgement on the last viewport alone would have failed it",
   any(n not in " ".join(last_viewport) for n in needs), "last=%r" % (last_viewport,))


# ---- 6. C21e: the stage's own predicate, on a patient file whose visits are below the fold -
def line(y, *texts):
    """One visual line: the name on the right and its price on the left, same y."""
    parts, x = [], 40
    for t in texts:
        parts.append('<node text="%s" content-desc="" class="android.widget.TextView" '
                     'clickable="false" resource-id="" selected="false" '
                     'bounds="[%d,%d][%d,%d]" />' % (t, x, y, x + 300, y + 40))
        x += 320
    return "".join(parts)


def chip(text, y, selected=False):
    return ('<node text="%s" content-desc="" class="android.widget.Button" clickable="true" '
            'resource-id="" selected="%s" bounds="[40,%d][360,%d]" />'
            % (text, "true" if selected else "false", y, y + 60))


def screen(*chunks):
    return '<hierarchy rotation="0">%s</hierarchy>' % "".join(chunks)


def c21_expect():
    """The real expectations the lane uses, read from paths.json — not retyped here."""
    import json
    doc = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                      "paths.json"), encoding="utf-8"))

    def find(x):
        if isinstance(x, dict):
            if x.get("id") == "C21":
                return x
            for v in x.values():
                r = find(v)
                if r:
                    return r
        elif isinstance(x, list):
            for v in x:
                r = find(v)
                if r:
                    return r
        return None

    return find(doc)["expect"]


exp21 = c21_expect()

# The screen the lane actually recorded when it said «the lines are missing»: the patient
# file at the top — header, money tiles, the action card and the statement — with the tabs
# and the visit row below the fold.
top = screen(
    line(100, "القائمة", "د. محمود"),
    line(160, "تحديث", "التنبيهات"),
    line(220, "المديونيات", "1"),
    line(280, "+ زيارة / خدمة", "+ دفعة", "+ خصم"),
    line(340, "كشف الحساب", "عليه 800 ج.م"),
    line(400, "بيوريك فاضل كام بعد كل سطر"),
    line(460, "التاريخ", "البيان", "المبلغ", "الرصيد بعدها"),
    line(520, "22/12/2026", "حشو", "+400"),
)
visits = screen(
    chip("الزيارات (1)", 100, selected=True),
    chip("المدفوعات (0)", 180),
    chip("الخصومات (0)", 260),
    line(360, "600 ج.م", "22/12/2026"),
    line(420, "حشو", "400 ج.م"),
    line(480, "تنظيف جير", "250 ج.م"),
    line(540, "الخدمات 650 ج.م"),
    line(600, "خصم − 50 ج.م"),
)

PAGES[:] = [top, visits]
STATE.update(page=0, up=0, down=0)

# (a) the read that produced the recorded FAIL: one screen, no scroll.
miss_first = drive.visits_missing(drive._rows(drive.ui()), exp21)
ok("C21e: the first screen alone calls the visit lines missing (the recorded FAIL)",
   len(miss_first) >= 3, "missing=%r" % (miss_first,))
ok("C21e: and the statement row on that screen is not mistaken for the visit's line",
   any("تنظيف جير" in m for m in miss_first), "missing=%r" % (miss_first,))

# (b) the walk the stage does now.
seen = list(drive._rows(drive.ui()))


def complete():
    seen.extend(drive._rows(drive.ui()))
    return (not drive.visits_missing(seen, exp21)), None


found, swipes, _ = drive.read_below_fold(complete, max_swipes=3, restore=False)
ok("C21e: after the walk the same predicate passes", found is True, "swipes=%d" % swipes)
ok("C21e: and the verdict can say it took a swipe", swipes >= 1, "swipes=%d" % swipes)
ok("C21e: every expected line is on a row of its own",
   drive.visits_missing(seen, exp21) == [], "missing=%r" % (drive.visits_missing(seen, exp21),))

# (c) the screen says which tab is selected, so the verdict stops inferring it.
ok("C21e: the active tab is read from the screen, not guessed",
   drive.selected_labels(visits) == ["الزيارات (1)"], str(drive.selected_labels(visits)))

# (d) the predicate can still fail: a line that is not there stays missing after the walk.
PAGES[:] = [top, screen(
    chip("الزيارات (1)", 100, selected=True),
    line(360, "600 ج.م", "22/12/2026"),
    line(420, "حشو", "400 ج.م"),
    line(540, "الخدمات 650 ج.م"),
    line(600, "خصم − 50 ج.م"),
)]
STATE.update(page=0, up=0, down=0)
seen2 = list(drive._rows(drive.ui()))


def complete2():
    seen2.extend(drive._rows(drive.ui()))
    return (not drive.visits_missing(seen2, exp21)), None


found2, swipes2, _ = drive.read_below_fold(complete2, max_swipes=3, restore=False)
ok("C21e: a line that is really absent still fails after the walk", found2 is False,
   "missing=%r" % (drive.visits_missing(seen2, exp21),))
ok("C21e: and it spent the whole walk before saying so", swipes2 == 3, "swipes=%d" % swipes2)

print()
print("%d failed" % len(FAILS) if FAILS else "all checks passed")
sys.exit(1 if FAILS else 0)
