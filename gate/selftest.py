#!/usr/bin/env python3
"""Offline self-test for the gate driver's judgement.

No emulator, no device: feeds the driver synthetic accessibility trees and
logcat slices and checks the verdict it returns. Run it in CI before the
emulator so a broken driver fails in seconds instead of after a 6 minute boot.

    python3 gate/selftest.py
"""

import importlib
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
    crash = ("12-23 22:00:00.100  1234  1300 E AndroidRuntime: FATAL EXCEPTION: main, "
             "Process: com.drbadr.myclinic.demo, PID: 1234")
    ok("verdict_crash", verdict(crash, False, PATIENTS, PATIENTS) == "CRASH")
    # the api29 bug: a crash record for our process while the expected screen is on screen is
    # not this path's crash. C08 said CRASH on 51972735253 with the home screen in its own frame,
    # and C18 caught it.
    ok("verdict_crash_that_did_not_stop_the_path_is_not_a_crash",
       verdict(crash, True, PATIENTS, PATIENTS) != "CRASH")
    # and a crash record for somebody else's process is never ours
    ok("verdict_other_process_crash_is_not_ours",
       verdict("12-23 22:00:00.100  999  999 E AndroidRuntime: FATAL EXCEPTION: main", False,
               PATIENTS, PATIENTS) != "CRASH")

    # the regression that shipped a false CRASH on a rendered screen: uiautomator's own
    # AndroidRuntime chatter is not a crash, and this app has one START per launch
    chatter = ("12-23 22:46:17.737  4026  4026 D AndroidRuntime: >>>>>> START com.android.internal.os.RuntimeInit uid 2000 <<<<<<\n"
               "12-23 22:46:17.747  4026  4026 I AndroidRuntime: Using default boot image\n"
               "12-23 22:46:18.093  4026  4026 D AndroidRuntime: Calling main entry com.android.commands.uiautomator.Launcher")
    ok("verdict_androidruntime_chatter_is_not_a_crash",
       verdict(chatter, True, PATIENTS, PATIENTS) == "IN_PROCESS_ROUTE")
    ok("verdict_am_crash_is_a_crash",
       verdict("", False, PATIENTS, PATIENTS, events="12-23 22:00:00.100  545  571 I am_crash: [1234,0,com.drbadr.myclinic.demo,1]") == "CRASH")

    # a lane that never installed the app may not publish a verdict
    import tempfile
    lane = importlib.import_module("lane")
    real_sh = drive.sh
    try:
        drive.sh = lambda *a, **k: ""
        got, why = lane.did_measure(tempfile.mkdtemp())
        ok("not_measured_when_the_app_never_installed", got is False and "never installed" in why, why)
        drive.sh = lambda *a, **k: "package:com.drbadr.myclinic.demo"
        d = tempfile.mkdtemp()
        got, why = lane.did_measure(d)
        ok("not_measured_when_no_check_wrote_evidence", got is False and "no check wrote" in why, why)
        os.makedirs(os.path.join(d, "C05"))
        open(os.path.join(d, "C05", "verdict.json"), "w").write("{}")
        got, why = lane.did_measure(d)
        ok("measured_when_the_app_is_there_and_a_check_left_evidence", got is True, why)
    finally:
        drive.sh = real_sh

    # the pre-push rule: a harness-only commit must not start a lane round by accident
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "gate"))
    import prepush
    LANE = "refs/heads/lanes/anything"
    ok_pp = lambda files, msg, ref=LANE: prepush.verdict(files, msg, ref)[0]
    ok("prepush_harness_only_without_ci_is_refused",
       not ok_pp(["gate/drive.py"], "gate: fix a check"))
    ok("prepush_harness_only_with_ci_is_allowed",
       ok_pp(["gate/drive.py"], "ci: fix a check"))
    ok("prepush_app_change_is_allowed_without_ci",
       ok_pp(["app/src/main/java/A.kt"], "app: real change"))
    ok("prepush_other_branch_is_never_refused",
       ok_pp(["gate/drive.py"], "gate: fix", ref="refs/heads/harness/x"))
    ok("prepush_unreadable_commit_is_not_refused",
       ok_pp(None, "gate: fix"))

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

    # C28's geometry: the control is the clickable box, not the label inside it, and the
    # keyboard top is the bottom of the app's window. Both come from one dump, so a check
    # that reads them cannot say "no keyboard" while the keyboard covers the button.
    LOCK = """<?xml version='1.0' encoding='UTF-8'?>
<hierarchy rotation="0">
 <node class="android.widget.FrameLayout" bounds="[0,0][768,1280]" clickable="false">
  <node resource-id="android:id/content" class="android.widget.FrameLayout" bounds="[0,48][768,682]" clickable="false">
   <node class="android.view.View" bounds="[48,395][228,491]" clickable="true">
    <node class="android.widget.TextView" text="دخول" bounds="[96,417][180,469]" clickable="false"/>
   </node>
  </node>
 </node>
</hierarchy>"""
    label, lrect, box = drive._c28_button(LOCK, ["دخول"])
    ok("c28_control_is_the_clickable_box",
       label == "دخول" and lrect == (96, 417, 180, 469) and box == (48, 395, 228, 491),
       "label %s box %s" % (lrect, box))
    kb = drive._c28_keyboard_top(LOCK)
    ok("c28_keyboard_top_is_the_app_window_bottom", kb == 682, "kb=%s" % (kb,))
    ok("c28_control_clear_of_the_keyboard", box[3] <= kb, "control ends %d, keyboard %s" % (box[3], kb))
    COVERED = LOCK.replace("[48,395][228,491]", "[48,640][228,740]").replace(
        "[96,417][180,469]", "[96,662][180,714]")
    _l, _r, cbox = drive._c28_button(COVERED, ["دخول"])
    ok("c28_control_under_the_keyboard_fails",
       cbox is not None and drive._c28_keyboard_top(COVERED) is not None
       and cbox[3] > drive._c28_keyboard_top(COVERED),
       "control ends %s, keyboard %s" % (cbox[3] if cbox else None, drive._c28_keyboard_top(COVERED)))

    total = sum(1 for l in _LINES if l.startswith("SELFTEST"))
    print("::notice::selftest: %d checks, %d failed" % (total, len(FAILED)))
    return 0 if not FAILED else 1


if __name__ == "__main__":
    sys.exit(main())
