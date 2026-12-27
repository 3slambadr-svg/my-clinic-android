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

# ---- 7. C21e: the read is scoped to the visit card, not to the whole screen ----------------
def hcard(y1, y2, *chunks, x1=28, x2=740):
    """A card the way the tree really has it: a container with bounds and children inside."""
    return ('<node text="" content-desc="" class="android.view.View" clickable="false" '
            'resource-id="" bounds="[%d,%d][%d,%d]">%s</node>'
            % (x1, y1, x2, y2, "".join(chunks)))


def strip(y, labels, selected=0):
    """The tab strip: the chips side by side on one line, the way the file draws them."""
    parts, x = [], 40
    for i, lab in enumerate(labels):
        parts.append('<node text="%s" content-desc="" class="android.widget.Button" '
                     'clickable="true" resource-id="" selected="%s" '
                     'bounds="[%d,%d][%d,%d]" />'
                     % (lab, "true" if i == selected else "false", x, y, x + 200, y + 60))
        x += 210
    return "".join(parts)


statement_card = hcard(
    400, 820,
    line(460, "التاريخ", "البيان", "المبلغ"),
    line(500, "الرصيد بعدها"),
    line(540, "بيوريك فاضل كام بعد كل سطر"),
    line(580, "22/12/2026", "حشو + تنظيف جير", "+400"),
)
visits_card = hcard(
    860, 1260,
    strip(880, ["الزيارات (1)", "المدفوعات (0)", "الخصومات (0)"]),
    line(980, "600 ج.م", "22/12/2026"),
    line(1040, "حشو", "400 ج.م"),
    line(1100, "تنظيف جير", "250 ج.م"),
    line(1160, "الخدمات 650 ج.م"),
    line(1220, "خصم − 50 ج.م"),
)
whole = screen(statement_card, visits_card)

panel, strip_box, how = drive.tab_panel(whole, "الزيارات")
ok("C21e: the panel is found from the strip that names the tab", panel is not None, str(panel))
ok("C21e: and it is the card, not the whole screen",
   how == "card" and panel[1] >= 860 and panel[3] <= 1260, "how=%s panel=%r" % (how, panel))
ok("C21e: the card's own lines are read inside it",
   drive.visits_missing(drive._rows(whole, within=panel), exp21) == [],
   "missing=%r" % (drive.visits_missing(drive._rows(whole, within=panel), exp21),))
ok("C21e: and the statement's row is not part of that read",
   not any("حشو + تنظيف جير" in r for r in drive._rows(whole, within=panel)),
   "%r" % (drive._rows(whole, within=panel),))

# ---- 8. C21e: the recorded screen — the statement answered for a card that was not there ---
# `top` is the screen the lane recorded when it said the visit lines were missing: the patient
# file's top, statement card and all, with no visit card on it at all.
no_panel, _, no_how = drive.tab_panel(top, "الزيارات")
ok("C21e: on the recorded screen there is no visit card to read", no_panel is None, str(no_how))
ok("C21e: and the whole-screen read lets the statement's «حشو» answer for it (the defect)",
   drive.visits_missing(drive._rows(top), exp21) == []
   or not any("حشو" in m for m in drive.visits_missing(drive._rows(top), exp21)),
   "missing=%r" % (drive.visits_missing(drive._rows(top), exp21),))

# ---- 9. C21e: the statement's arithmetic line cannot stand in for the card's gross line -----
lost_gross = hcard(
    860, 1260,
    strip(880, ["الزيارات (1)", "المدفوعات (0)", "الخصومات (0)"]),
    line(980, "600 ج.م", "22/12/2026"),
    line(1040, "حشو", "400 ج.م"),
    line(1100, "تنظيف جير", "250 ج.م"),
    line(1220, "خصم − 50 ج.م"),
)
with_math = screen(
    hcard(400, 820, line(520, "22/12/2026", "حشو + تنظيف جير", "+400"),
          line(580, "الخدمات 650 ج.م − خصم 50 ج.م")),
    lost_gross,
)
panel3, _, _ = drive.tab_panel(with_math, "الزيارات")
whole_miss = drive.visits_missing(drive._rows(with_math), exp21)
scoped_miss = drive.visits_missing(drive._rows(with_math, within=panel3), exp21)
ok("C21e: the statement's «الخدمات 650 … − خصم 50» line passes the gross needle screen-wide",
   not any("الخدمات 650" in m for m in whole_miss), "missing=%r" % (whole_miss,))
ok("C21e: scoped to the card, the missing gross line is reported",
   any("الخدمات 650" in m for m in scoped_miss), "missing=%r" % (scoped_miss,))

# ---- 10. C21e: the walk drags inside the panel, not wherever the screen is 72% down --------
SWIPES = []
_real_sh = drive.sh


def recording_sh(*a, **kw):
    a = [str(x) for x in a]
    if a[:1] == ["input"]:
        SWIPES.append(a)
        return ""
    return _real_sh(*a, **kw)


drive.sh = recording_sh
try:
    drive.swipe_in(panel)
finally:
    drive.sh = _real_sh
ok("C21e: the walk swipes inside the card", len(SWIPES) == 1, "%r" % (SWIPES,))
if SWIPES:
    sw = SWIPES[0]
    x, y1, y2 = int(sw[2]), int(sw[3]), int(sw[5])
    ok("C21e: the drag starts and ends inside the card's own box",
       panel[1] <= y1 <= panel[3] and panel[1] <= y2 <= panel[3] and panel[0] <= x <= panel[2],
       "swipe=%r panel=%r" % (sw, panel))
    ok("C21e: and it moves the page up, the way a thumb reaches what is below",
       y2 < y1, "y1=%d y2=%d" % (y1, y2))

# ---- 11. C21e: a tree with no card node still cannot read the statement -------------------
# Compose gives a plain Surface no node unless it carries semantics, so the fallback has to be
# the strip and what is under it — full width, because the strip is only one chip wide.
flat_panel, flat_strip, flat_how = drive.tab_panel(visits, "الزيارات")
ok("C21e: with no card node the panel falls back to the strip and what is under it",
   flat_how == "below_strip", "how=%s panel=%r" % (flat_how, flat_panel))
ok("C21e: the fallback still reads the card's own lines",
   drive.visits_missing(drive._rows(visits, within=flat_panel), exp21) == [],
   "missing=%r" % (drive.visits_missing(drive._rows(visits, within=flat_panel), exp21),))
above = screen(
    hcard(100, 400, line(160, "كشف الحساب", "عليه 800 ج.م"),
          line(220, "22/12/2026", "حشو + تنظيف جير", "+400")),
    hcard(860, 1260, strip(880, ["الزيارات (1)", "المدفوعات (0)"]),
          line(1040, "حشو", "400 ج.م")),
)
ap, _, ahow = drive.tab_panel(above, "الزيارات")
ok("C21e: a card above the strip is outside the panel",
   ap is not None and all(r.find("حشو + تنظيف جير") < 0
                          for r in drive._rows(above, within=ap)),
   "how=%s panel=%r rows=%r" % (ahow, ap, drive._rows(above, within=ap)))

# ---- 12. C21e: the verdicts say which card they read ---------------------------------------
# The sentence that failed C21e said "the lines are missing" while the statement's row was on
# the screen. Both verdicts are built by module-level functions so they can be read here.
pass_line = drive.visits_pass_line(exp21, 0, panel, "card")
fail_line = drive.visits_fail_line(
    ["a line «تنظيف جير» carrying 250"], 3, panel, "card",
    drive.statement_on_screen(top, drive.STATEMENT_MARKERS),
    drive._rows(top, within=panel) if panel else drive._rows(top))
ok("C21e: a passing verdict names the card it read",
   "[28,860][740,1260]" in pass_line and "card" in pass_line, pass_line[:160])
ok("C21e: a failing verdict names the card and what else is on screen",
   "كشف الحساب" in fail_line and "[28,860][740,1260]" in fail_line, fail_line[:200])
ok("C21e: the statement clause carries a box even when the tree has no card node",
   " at [" in drive.statement_on_screen(top, drive.STATEMENT_MARKERS),
   drive.statement_on_screen(top, drive.STATEMENT_MARKERS))
ok("C21e: and it names the statement card itself when the tree has one",
   "[28,400][740,820]" in drive.statement_on_screen(whole, drive.STATEMENT_MARKERS),
   drive.statement_on_screen(whole, drive.STATEMENT_MARKERS))
ok("C21e: and it says nothing when the statement is not on the screen",
   drive.statement_on_screen(visits, drive.STATEMENT_MARKERS) == "",
   drive.statement_on_screen(visits, drive.STATEMENT_MARKERS))

print()
print("%d failed" % len(FAILS) if FAILS else "all checks passed")
sys.exit(1 if FAILS else 0)
