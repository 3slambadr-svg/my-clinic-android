#!/usr/bin/env python3
"""Offline proof for the go_tab rewrite in gate/drive.py.

No emulator: a fake device that renders a uiautomator-shaped XML tree and maps a tap
point to whatever the *real* layout says is there. The only thing under test is the
decision logic that changed: does the driver prove the tab it asked for actually opened,
and does it recover when the first point is wrong.

    python3 gate/sim_tab.py
"""
import os
import sys

os.environ.setdefault("TRACE_OUT", "/tmp/sim-out")
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "gate"))
import drive  # noqa: E402

SPEC = ["الرئيسية", "الحجوزات", "المرضى", "التقارير", "المزيد"]
MARKERS = {
    "الرئيسية": ["طابور النهاردة"],
    "الحجوزات": ["اليوم التالي", "اليوم السابق"],
    "المرضى": ["ابحث باسم المريض", "مريض جديد"],
    "التقارير": ["فترة مخصصة"],
    "المزيد": ["الإعدادات", "مستلزمات العيادة", "المصروفات"],
}
W, H, DPI = 1080, 2340, 440
D = DPI / 160.0
APP_BOTTOM = 2208            # window bottom, above the system nav bar
PILL = min(W - 2 * 14 * D, 340 * D)
PILL_L = (W - PILL) / 2.0
PILL_BOTTOM = APP_BOTTOM - 8 * D
PILL_TOP = PILL_BOTTOM - 60 * D


class Device:
    """A screen with a floating pill bar. `expose` = the bar labels are in the tree."""

    def __init__(self, expose=True, degraded=False, active="الرئيسية", shift=0, front=None):
        self.front = front or drive.PKG
        self.expose = expose
        self.degraded = degraded
        self.active = active
        self.shift = shift          # px the whole bar is pushed sideways
        self.taps = []

    # ---- the real layout: where each tab's centre actually is
    def centres(self):
        n = len(SPEC)
        if not self.degraded:
            cell = PILL / n
            widths = [cell] * n
        else:
            active_w = min(PILL * 0.40, PILL * 0.40)
            rest = (PILL - active_w) / (n - 1)
            widths = [active_w if SPEC[i] == self.active else rest for i in range(n)]
        out, x = [], PILL_L + self.shift
        for wd in widths:               # LTR order left→right, then flip for RTL
            out.append(x + wd / 2.0)
            x += wd
        return list(reversed(out))      # RTL: spec[0] is the rightmost

    def tap(self, x, y):
        self.taps.append((x, y))
        if not (PILL_TOP <= y <= PILL_BOTTOM):
            return                          # hit the empty 104dp box: nothing happens
        cs = self.centres()
        best = min(range(len(cs)), key=lambda i: abs(cs[i] - x))
        if abs(cs[best] - x) <= (PILL / len(SPEC)) / 2.0:
            self.active = SPEC[best]

    # ---- what uiautomator would dump
    def xml(self):
        rows = ['<hierarchy rotation="0">',
                '<node bounds="[0,0][%d,%d]" class="android.widget.FrameLayout" package="%s" text="" clickable="false" selected="false" content-desc="" resource-id="">' % (W, APP_BOTTOM, self.front)]
        page = MARKERS[self.active][0] if self.front == drive.PKG else "Search apps, web, and more…"
        rows.append('<node bounds="[0,300][1080,1500]" package="%s" class="android.view.View" text="%s" clickable="false" selected="false" content-desc="" resource-id=""/>' % (self.front, page))
        if self.expose and self.front == drive.PKG:
            cs = self.centres()
            for i, lab in enumerate(SPEC):
                x = int(cs[i])
                sel = "true" if SPEC[i] == self.active else "false"
                rows.append('<node bounds="[%d,%d][%d,%d]" package="%s" class="android.view.View" text="%s" clickable="true" selected="%s" content-desc="" resource-id=""/>'
                            % (x - 40, int(PILL_TOP) + 20, x + 40, int(PILL_BOTTOM) - 20, self.front, lab, sel))
        rows.append("</node></hierarchy>")
        return "\n".join(rows)


def run(dev, label, want=None):
    """Patch the driver onto this device and call go_tab once."""
    drive.ui = lambda: dev.xml()
    drive.tap = lambda x, y, why="": dev.tap(x, y)
    drive.find = lambda xml, needle, field="any": [
        {"tap": (int((int(b.split("][")[0].split(",")[0]) + int(b.split("][")[1].split(",")[0])) / 2),
                 int((int(b.split("][")[0].split(",")[1]) + int(b.split("][")[1].split(",")[1])) / 2)),
         "text": t, "bounds": b, "clickable": "true", "label": t}
        for t, b in _nodes(xml) if needle in t]
    drive.screen_key = lambda: dev.active
    drive.wait_text = lambda needles, timeout=20.0: (True, 5, dev.xml())
    drive.ime_shown = lambda: False
    drive.close_ime = lambda: None
    drive.dismiss_system_dialogs = lambda: False
    drive.screen_width = lambda: W
    drive.screen_height = lambda: H
    drive._density_dpi = lambda: DPI
    drive.visible_rect = lambda: (0, 0, W, APP_BOTTOM)
    drive._LAST_ROOT.clear()
    drive._LAST_ROOT["bottom"] = APP_BOTTOM
    drive.top_activity = lambda: "topResumedActivity=ActivityRecord{1 u0 %s/.MainActivity t1}" % dev.front

    def _sh(*a, **k):
        if len(a) >= 2 and a[0] == "am" and a[1] == "start":
            dev.front = drive.PKG        # am start brings the app to the front
        return ""
    drive.sh = _sh
    drive.CFG["tabMarkers"] = MARKERS
    drive.CFG["bottomNavSpec"] = SPEC
    drive.CFG["navBand"] = [0.88, 0.97]
    return drive.go_tab(label, want=want)


def _nodes(xml):
    import re
    return [(m.group(1), m.group(2)) for m in
            re.finditer(r'text="([^"]*)"[^>]*?bounds="(\[\d+,\d+\]\[\d+,\d+\])"', xml)]


CASES = []


def case(name, dev, label, want=None, expect_ok=True, expect_tab=None, max_taps=None):
    ok, why = run(dev, label, want)
    good = (ok == expect_ok) and (expect_tab is None or dev.active == expect_tab)
    if max_taps is not None:
        good = good and len(dev.taps) <= max_taps
    CASES.append((name, good, ok, dev.active, len(dev.taps), why))
    print(("PASS " if good else "FAIL ") + name)
    print("      ok=%s tab=%s taps=%d  %s" % (ok, dev.active, len(dev.taps), why[:160]))


# ١) الشجرة فيها التسميات: الدوسة على العقدة نفسها، مرة واحدة
case("labels in tree → exact tap", Device(expose=True), "المرضى", want="أحمد محمود",
     expect_tab="المرضى", max_taps=1)

# ٢) الشجرة من غير تسميات (api29/30) + الشريط في وضعه العادي
case("labels hidden, normal bar", Device(expose=False), "المزيد",
     expect_tab="المزيد", max_taps=1)

# ٣) الشريط في الوضع المصغّر (التاب النشط أعرض) — المراكز بتتزح
case("labels hidden, degraded bar (active=الرئيسية)", Device(expose=False, degraded=True, active="الرئيسية"),
     "المزيد", expect_tab="المزيد")
case("labels hidden, degraded bar (active=المزيد)", Device(expose=False, degraded=True, active="المزيد"),
     "المرضى", expect_tab="المرضى")

# ٤) الشريط متزحزح ٩٠ بكسل — الدوسة الأولى بتقع على تاب تاني
case("labels hidden, bar shifted 90px", Device(expose=False, shift=90), "التقارير",
     expect_tab="التقارير")

# ٤ب) تطبيق تاني قدام الشاشة (جوجل) — لازم يرجّعه قبل أي دوسة
case("foreign app in front → restored", Device(expose=False, front="com.google.android.googlequicksearchbox"),
     "المرضى", expect_tab="المرضى", max_taps=2)

# ٥) الحالة اللي مبتتحلّش: الشريط مش في مكانه خالص — لازم تقول لأ، وباسم الشاشة اللي وقفت عليها
case("bar nowhere near → honest refusal", Device(expose=False, shift=-400), "المزيد",
     expect_ok=False)

bad = [c for c in CASES if not c[1]]
print("\n%d/%d cases pass" % (len(CASES) - len(bad), len(CASES)))
sys.exit(1 if bad else 0)
