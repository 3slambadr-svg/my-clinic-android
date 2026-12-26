#!/usr/bin/env python3
"""Offline self-test for the gate driver's judgement.

No emulator, no device: feeds the driver synthetic accessibility trees and
logcat slices and checks the verdict it returns. Run it in CI before the
emulator so a broken driver fails in seconds instead of after a 6 minute boot.

    python3 gate/selftest.py
"""

import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import drive  # noqa: E402

FAILED = []
_LINES = []


def ok(name, cond, detail=""):
    line = "SELFTEST %s %s %s" % (name, "PASS" if cond else "FAIL", detail)
    _LINES.append(line)
    print(line)
    if not cond:
        FAILED.append(name)


PATIENTS = """<?xml version='1.0' encoding='UTF-8'?>
<hierarchy rotation="0">
 <node class="android.widget.FrameLayout" bounds="[0,0][1080,2340]" clickable="false">
  <node class="android.view.View" bounds="[0,0][1080,200]" clickable="false">
    <node class="android.widget.TextView" text="المرضى" bounds="[700,60][1000,140]" clickable="false"/>
  </node>
  <node class="android.view.View" bounds="[0,200][1080,600]" clickable="true">
    <node class="android.widget.TextView" text="أحمد محمود" bounds="[700,240][1000,300]" clickable="false"/>
    <node class="android.widget.TextView" text="01000000001" bounds="[700,310][1000,360]" clickable="false"/>
  </node>
  <node class="android.widget.TextView" text="ابحث عن مريض بالاسم" bounds="[100,700][900,780]" clickable="false"/>
  <node class="android.view.View" bounds="[0,2100][1080,2340]" clickable="true">
    <node class="android.widget.TextView" text="المرضى" bounds="[700,2200][1000,2280]" clickable="false"/>
  </node>
 </node>
</hierarchy>"""


def main():
    # 1. a label inside a clickable card resolves to the card's centre
    hits = drive.find(PATIENTS, "أحمد محمود")
    ok("find_clickable_ancestor", len(hits) == 1 and hits[0]["clickable"] and hits[0]["tap"] == (540, 400),
       str(hits[:1]))

    # 2. a label with no clickable ancestor is reported as such, never tapped blindly
    hits = drive.find(PATIENTS, "ابحث عن مريض بالاسم")
    ok("find_no_clickable_ancestor", len(hits) == 1 and not hits[0]["clickable"], str(hits[:1]))

    # 3. the same word twice: nav label vs page title, ordered by y
    hits = drive.find(PATIENTS, "المرضى")
    lowest = max(hits, key=lambda h: h["tap"][1])
    ok("find_ambiguous_picks_by_y", len(hits) == 2 and lowest["tap"][1] > 2000, str([h["tap"] for h in hits]))

    # 4. expectations: present, missing, alias, forbid
    e = {"all": ["أحمد محمود", "01000000001"]}
    ok("expect_all_present", drive.evaluate(PATIENTS, e)[0])
    e = {"all": ["النهاردة"]}
    ok("expect_missing", drive.evaluate(PATIENTS, e)[1] == ["النهاردة"])
    e = {"all": ["النهاردة"], "aliases": {"النهاردة": ["اليوم"]}}
    ok("expect_alias_reported", drive.evaluate(PATIENTS, e)[2] == {})
    e = {"all": ["المرضى"], "forbid": ["مش مسموح"]}
    ok("expect_forbid_clean", drive.evaluate(PATIENTS, e)[0])

    # 5. verdicts
    WANT = "المتابعات القادمة"   # a Home-only label; absent from every other screen

    def verdict(start, expect_ok, before, after, x450=None, separate=False, events=""):
        rec = {"_expect": {"all": [WANT]}, "pid": "", "separateActivity": separate}
        sl = {"main": start, "events": events}
        return drive.classify(rec, sl, expect_ok, [] if expect_ok else [WANT], {}, [],
                              before, x450 if x450 is not None else after, after)

    START = "12-23 22:00:00.100  1234  1300 I ActivityTaskManager: START u0 {cmp=com.drbadr.myclinic.demo/.MainActivity} from uid 10123"
    ok("verdict_opened", verdict(START, True, PATIENTS, PATIENTS) == "OPENED")
    ok("verdict_in_process_route", verdict("", True, PATIENTS, PATIENTS) == "IN_PROCESS_ROUTE")
    ok("verdict_refused_activity", verdict(START, False, PATIENTS, PATIENTS) == "REFUSED_ACTIVITY")
    ok("verdict_silent_click", verdict("", False, PATIENTS, PATIENTS) == "SILENT_CLICK")
    FLASH = PATIENTS.replace("</hierarchy>",
        '<node class="android.widget.TextView" text="المتابعات القادمة" bounds="[100,900][900,980]" clickable="false"/></hierarchy>')
    ok("verdict_self_closing", verdict(START, False, PATIENTS, PATIENTS, x450=FLASH) == "SELF_CLOSING")
    crash = "12-23 22:00:00.100  1234  1300 E AndroidRuntime: FATAL EXCEPTION: main"
    ok("verdict_crash", verdict(crash, True, PATIENTS, PATIENTS) == "CRASH")

    # the regression that shipped a false CRASH on a rendered screen: uiautomator's own
    # AndroidRuntime chatter is not a crash, and this app has one START per launch
    chatter = ("12-23 22:46:17.737  4026  4026 D AndroidRuntime: >>>>>> START com.android.internal.os.RuntimeInit uid 2000 <<<<<<\n"
               "12-23 22:46:17.747  4026  4026 I AndroidRuntime: Using default boot image\n"
               "12-23 22:46:18.093  4026  4026 D AndroidRuntime: Calling main entry com.android.commands.uiautomator.Launcher")
    ok("verdict_androidruntime_chatter_is_not_a_crash",
       verdict(chatter, True, PATIENTS, PATIENTS) == "IN_PROCESS_ROUTE")
    ok("verdict_am_crash_is_a_crash",
       verdict("", True, PATIENTS, PATIENTS, events="12-23 22:00:00.100  545  571 I am_crash: [1234,0,com.drbadr.myclinic.demo,1]") == "CRASH")

    # a verdict that disagrees with its own evidence is its own failure
    drive.CONTRADICTIONS.clear()
    bad = drive.contradiction("C08", "CRASH", PATIENTS, [], {}, [])
    ok("contradiction_caught", bad is not None and "C08" in bad)
    drive.CONTRADICTIONS.clear()
    ok("contradiction_silent_when_markers_missing",
       drive.contradiction("C08", "CRASH", PATIENTS, [WANT], {}, []) is None)
    other = "12-23 22:00:00.100  1234  1300 I ActivityTaskManager: START u0 {cmp=com.other.app/.Thing}"
    ok("verdict_wrong_target", verdict(other, False, PATIENTS, PATIENTS) == "WRONG_TARGET")

    # the nav band: spec tabs present and in order, extra labels forgiven
    spec = ["a", "b", "c", "d", "e"]
    ok("nav_exact", drive.nav_compare(["a", "b", "c", "d", "e"], spec) == ([], False, []))
    ok("nav_extra_label_forgiven",
       drive.nav_compare(["a", "b", "c", "d", "e", "x", "y"], spec) == ([], False, ["x", "y"]))
    m, ooo, _ = drive.nav_compare(["a", "b", "c", "d"], spec)
    ok("nav_missing_fails", m == ["e"] and not ooo)
    m, ooo, _ = drive.nav_compare(["b", "a", "c", "d", "e"], spec)
    ok("nav_out_of_order_fails", m == [] and ooo)

    # C26: the bar over the content. Two synthetic screens: one where the submit control has
    # nothing to scroll it clear, one where the covered row is inside a scrolling list.
    def _n(cls, b, txt="", click="false", scroll="false"):
        return ('<node class="%s" bounds="%s" text="%s" content-desc="" clickable="%s" '
                'scrollable="%s" resource-id=""/>' % (cls, b, txt, click, scroll))

    def _bar(top):
        out = ""
        for i, lab in enumerate(drive.CFG["bottomNavSpec"]):
            x1 = 712 - i * 131
            out += _n("android.view.View", "[%d,%d][%d,%d]" % (x1 - 131, top, x1, top + 96),
                      "", "true")
            out += _n("android.widget.TextView", "[%d,%d][%d,%d]" % (x1 - 92, top + 52,
                                                                     x1 - 34, top + 82), lab)
        return out

    stuck = ('<hierarchy>' + _n("android.widget.FrameLayout", "[0,0][768,1280]")
             + _n("android.widget.EditText", "[232,424][716,478]", "", "true")
             + _n("android.view.View", "[56,430][212,545]", "دخول", "true")
             + _bar(523) + '</hierarchy>')
    drive.REACH[:] = []
    drive._SCREEN_CACHE.update({"w": 768, "h": 1280})
    drive._DENS_CACHE["d"] = 2.0
    s = drive.reach_scan(stuck, "selftest lock")
    ok("reach_stuck_control_is_covered",
       bool(s) and s["bar"][1] < 545 and any(c["overlap"] > 0 for c in s["covered"]),
       str(s["bar"]) if s else "no bar read")

    # the row lives inside the scroll container: the ancestor walk needs the real nesting
    scrolling = ('<hierarchy>' + _n("android.widget.FrameLayout", "[0,0][768,1280]")
                 + '<node class="android.widget.FrameLayout" bounds="[0,300][768,1050]" text="" '
                   'content-desc="" clickable="false" scrollable="true" resource-id="">'
                 + _n("android.view.View", "[56,900][712,1120]", "row", "true")
                 + '</node>' + _bar(1050) + '</hierarchy>')
    s = drive.reach_scan(scrolling, "selftest list")
    ok("reach_scrollable_row_is_named_not_red",
       bool(s) and s["covered"] and all(c["scrollable"] for c in s["covered"]),
       str(s["covered"])[:120] if s else "no bar read")

    # the decision, with the one-swipe answer in hand: a covered control that one swipe cleared
    # is not a red, and one that stayed covered is, whatever the tree says about scrolling
    import tempfile
    drive.OUT = tempfile.mkdtemp()
    drive.RESULTS[:] = []
    drive.REACH[:] = [
        {"screen": "cleared", "ime": False, "bar": [0, 1000, 768, 1200], "controls": 3,
         "one_swipe": "clear",
         "covered": [{"control": "row", "bottom": 1020, "bar_top": 1000, "overlap": 20,
                      "scrollable": True}]},
        {"screen": "stuck", "ime": False, "bar": [0, 1000, 768, 1200], "controls": 2,
         "one_swipe": "still covered",
         "covered": [{"control": "دخول", "bottom": 1060, "bar_top": 1000, "overlap": 60,
                      "scrollable": True}]}]
    drive.check_reach()
    last = drive.RESULTS[-1]
    ok("reach_one_swipe_decides", last["status"] == "FAIL" and "دخول" in last["detail"]
       and "stuck" in last["detail"], last["status"] + ": " + last["detail"][:110])
    drive.REACH[:] = [
        {"screen": "cleared", "ime": False, "bar": [0, 1000, 768, 1200], "controls": 3,
         "one_swipe": "clear",
         "covered": [{"control": "row", "bottom": 1020, "bar_top": 1000, "overlap": 20,
                      "scrollable": True}]}]
    drive.RESULTS[:] = []
    drive.check_reach()
    last = drive.RESULTS[-1]
    # A swipe that clears the control does not turn it into a clean screen: it is SCROLL-COVERED
    # and it is named, because a tap on sight still lands on the bar.
    ok("reach_swipe_cleared_is_named_scroll_covered",
       last["status"] == "PASS" and "SCROLL-COVERED" in last["detail"],
       last["status"] + ": " + last["detail"][:120])

    # and the swipe answer must never rescue a control with nothing to scroll: that was the
    # defect this check exists for, and a probe that greens it is worse than no probe
    drive.REACH[:] = [
        {"screen": "login", "ime": True, "bar": [0, 1000, 768, 1200], "controls": 2,
         "one_swipe": "clear",
         "covered": [{"control": "دخول", "bottom": 1060, "bar_top": 1000, "overlap": 60,
                      "scrollable": False}]}]
    drive.RESULTS[:] = []
    drive.check_reach()
    ok("reach_swipe_never_rescues_an_unscrollable_control",
       drive.RESULTS[-1]["status"] == "FAIL", drive.RESULTS[-1]["status"])

    total = sum(1 for l in _LINES if l.startswith("SELFTEST"))
    print("::notice::selftest: %d checks, %d failed" % (total, len(FAILED)))
    return 0 if not FAILED else 1


if __name__ == "__main__":
    sys.exit(main())
