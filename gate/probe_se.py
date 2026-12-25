#!/usr/bin/env python3
"""Probe: the supplies and expenses screens, on a real emulator.

Not a gate check and not a verdict on the app. It opens the two screens, does the
things the doctor does on them, and records what happened with a screenshot at
every step. It answers four questions the gate does not ask:

  1. does the screen open, and does it show its own content;
  2. does adding / editing / deleting actually change the screen;
  3. does the WhatsApp order button leave a message instead of nothing;
  4. is anything at the bottom of the screen trapped under the floating bar.

It borrows drive.py's primitives (tree, taps, screenshots) so a tap is judged the
same way the gate judges one. Writes $TRACE_OUT/probe/*.png and summary.md.
"""
import os
import re
import sys
import time
import traceback

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import drive  # noqa: E402

OUT = drive.OUT
D = os.path.join(OUT, "probe")
ROWS = []

# الاسم اللي البروب بيضيفه بنفسه، عشان يمسح صنفه هو.
SUPPLY_NAME = "Probe gloves"   # نفس الاسم اللي البروب بيضيفه في supplies_add


def rec(cid, name, ok, detail=""):
    ROWS.append((cid, name, "PASS" if ok else "FAIL", detail))
    print("PROBE %s %s %s  %s" % (cid, name, "PASS" if ok else "FAIL", detail), flush=True)
    return ok


def shot(name):
    try:
        drive.shot(os.path.join(D, name))
    except Exception as e:
        print("probe: shot %s failed: %s" % (name, e), flush=True)


def labels():
    try:
        return drive.texts(drive.ui())
    except Exception:
        return []


def has(*needles):
    ls = labels()
    return all(any(n in l for l in ls) for n in needles), ls


def label_point(label, exact=False):
    """Where a label is, from the tree: the smallest node carrying it, because a card's
    text sits inside a big clickable row and the row is not what we mean."""
    try:
        nodes, _ = drive.parse(drive.ui())
    except Exception:
        return None
    cands = []
    for n in nodes:
        for v in (n["text"], n["content-desc"]):
            v = (v or "").strip()
            if not v:
                continue
            if (exact and v == label) or (not exact and label in v):
                c = drive.center(n["bounds"])
                if c:
                    cands.append((c, n["bounds"]))
                break
    if not cands:
        return None
    return min(cands, key=lambda t: _area(t[1]))[0]


def tap_label(label, exact=False):
    p = label_point(label, exact)
    if not p:
        return False
    drive.tap(p[0], p[1])
    time.sleep(1.4)
    return True


def dump_tree(name):
    """The tree as it was, so a tap that misses can be explained instead of guessed."""
    try:
        with open(os.path.join(D, name), "w", encoding="utf-8") as f:
            f.write(drive.ui() or "")
    except Exception as e:
        print("probe: could not write %s: %s" % (name, e), flush=True)


def _area(b):
    m = re.findall(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", b or "")
    if not m:
        return 10 ** 12
    x1, y1, x2, y2 = (int(v) for v in m[0])
    return (x2 - x1) * (y2 - y1)


def type_into(field_label, value):
    if not tap_label(field_label):
        return False
    time.sleep(0.5)
    drive.type_text(value)
    return True


def wait_any(needles, timeout=8.0):
    end = time.time() + timeout
    while time.time() < end:
        ok, ls = has(*needles)
        if ok:
            return True
        time.sleep(0.5)
    return False


def bar_band():
    """Where the floating bar is, from the tree. Returns (top, bottom) or None."""
    spec = drive.CFG.get("bottomNavSpec") or []
    band = drive.CFG.get("navBand") or [0.88, 0.97]
    h = drive.screen_height()
    top, bottom = int(h * band[0]), int(h * band[1])
    try:
        nodes, _ = drive.parse(drive.ui())
    except Exception:
        return (top, bottom)
    ys = []
    for n in nodes:
        lab = (n["text"] or n["content-desc"] or "").strip()
        if lab in spec:
            m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", n["bounds"] or "")
            if m:
                ys.append((int(m.group(2)), int(m.group(4))))
    if ys:
        return (min(a for a, _ in ys), max(b for _, b in ys))
    return (top, bottom)


def occlusion(tag):
    """Anything of the screen's own content sitting inside the bar's band.

    Scrolls to the end first: the bottom of a list is where a floating bar does its
    damage, and a screen that is short enough to fit says nothing.
    """
    for _ in range(6):
        before = drive.screen_key()
        drive.swipe_up()
        time.sleep(0.8)
        if drive.screen_key() == before:
            break
    shot("occlusion_%s_bottom.png" % tag)
    top, bottom = bar_band()
    spec = drive.CFG.get("bottomNavSpec") or []
    try:
        nodes, _ = drive.parse(drive.ui())
    except Exception:
        return rec("P2x", "bottom_bar_%s" % tag, False, "could not read the tree")
    trapped = []
    for n in nodes:
        lab = (n["text"] or n["content-desc"] or "").strip()
        if not lab or lab in spec:
            continue
        m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", n["bounds"] or "")
        if not m:
            continue
        x1, y1, x2, y2 = (int(v) for v in m.groups())
        cy = (y1 + y2) // 2
        if y1 < bottom and y2 > top and cy > top - 4:
            # نص المحتوى اللي تحت الشريط: ممكن يكون خلفه (مش مقروء/مش متوصل)
            trapped.append("%s@y%d-%d" % (lab[:22], y1, y2))
    return rec(
        "P2x", "bottom_bar_%s" % tag, not trapped,
        "bar band y%d-%d, nothing of the screen inside it" % (top, bottom)
        if not trapped else
        "bar band y%d-%d, content inside it: %s" % (top, bottom, " | ".join(trapped[:6]))
    )


def login_if_needed():
    if tap_label("دخول بالباسورد", exact=True):
        time.sleep(1.0)
        type_into("الباسورد", "test1234")
        tap_label("دخول", exact=True)
        time.sleep(2.5)


def install():
    """The harness does not install anything: lane.py used to do it inside drive.main().
    This branch runs its own driver, so it installs the APK itself — and says so."""
    if not drive.APK or not os.path.exists(drive.APK):
        return rec("P0a", "apk_present", False, "TRACE_APK is %r" % drive.APK)
    boot = (drive.sh("getprop", "sys.boot_completed") or "").strip()
    for _ in range(10):
        if boot == "1":
            break
        time.sleep(3)
        boot = (drive.sh("getprop", "sys.boot_completed") or "").strip()
    rec("P0a", "emulator_booted", boot == "1", "sys.boot_completed=%s" % (boot or "empty"))
    drive.sh("am", "force-stop", drive.PKG)
    drive.adb("uninstall", drive.PKG)
    out = drive.adb("install", "-r", "-t", drive.APK) or ""
    ok = "Success" in out
    rec("P0b", "apk_installed", ok, " ".join(out.split())[:180] or "no output from adb install")
    time.sleep(3)
    return ok


def goto(target, expect, tag, tries=3):
    """Open the drawer, tap the row, and require the destination to be on screen.

    The first probe trusted drive.open_nav(): it taps, sees *a* change and calls the step
    done, so a tap that landed one row off looked like success and the next check read
    Home. Here the row is matched exactly, the drawer's own labels are logged, and the
    screen is only "reached" when the text that screen owns is up.
    """
    for attempt in range(1, tries + 1):
        ls = labels()
        if any(e in l for l in ls for e in expect):
            return True
        # الطريق اللي بيشتغل: تاب «المزيد» في الشريط السفلي بيعرض قايمة الشاشات كلها.
        # الدرج نفسه مابيوصلش لحاجة على نسخة الزجاج (صفوفه بتقفل الدرج بس)، فبنجرّبه
        # تاني كملاحظة، مش كطريق.
        if tap_label("المزيد", exact=True):
            time.sleep(1.6)
            shot("nav_%s_more_%d.png" % (tag, attempt))
            if tap_label(target, exact=True):
                time.sleep(2.0)
                shot("nav_%s_more_after_%d.png" % (tag, attempt))
                if any(e in l for l in labels() for e in expect):
                    return True
            drive.ensure_home()
        if not tap_label("القائمة", exact=True):
            shot("nav_%s_no_menu_%d.png" % (tag, attempt))
            drive.ensure_home()
            continue
        time.sleep(2.2)
        shot("nav_%s_drawer_%d.png" % (tag, attempt))
        print("probe: drawer labels: %s" % " | ".join(labels()[:20])[:400], flush=True)
        dump_tree("drawer_%s_%d.xml" % (tag, attempt))
        point = None
        for _ in range(4):
            point = label_point(target, exact=True)
            if point:
                break
            drive.swipe_up()
            time.sleep(1.0)
        if not point:
            shot("nav_%s_no_row_%d.png" % (tag, attempt))
            drive.sh("input", "keyevent", "KEYCODE_BACK")
            time.sleep(1.2)
            continue
        # الصف بيتحرك مع أنيميشن الدرج، والشجرة ممكن تكون من لحظة قبله: بنضرب النقطة
        # وبعدها نقط صغيرة فوقها وتحتها، وبنقبل أول ضربة توصل للشاشة المطلوبة.
        h = drive.screen_height()
        for dy in (0, -int(h * 0.02), int(h * 0.02), -int(h * 0.05), int(h * 0.05)):
            drive.tap(point[0], point[1] + dy)
            time.sleep(2.0)
            ls = labels()
            if any(e in l for l in ls for e in expect):
                break
            still_drawer = any(x in " ".join(ls) for x in ("سجل الأخطاء", "الوضع الليلي"))
            if not still_drawer:
                break
        shot("nav_%s_after_%d.png" % (tag, attempt))
        ls = labels()
        if any(e in l for l in ls for e in expect):
            return True
        print("probe: after tapping «%s» the screen shows: %s"
              % (target, " | ".join(ls[:14])[:300]), flush=True)
        drive.ensure_home()
    return False


def start():
    drive.dismiss_system_dialogs()
    if drive.ensure_home():
        return True
    login_if_needed()
    drive.dismiss_system_dialogs()
    return drive.ensure_home()


def drawer_rows_navigate():
    """هل صفوف الدرج بتوصل؟ بيتقاس مرة واحدة: الرئيسية → الدرج → «المصروفات»."""
    drive.ensure_home()
    before = " ".join(labels()[:6])
    if not tap_label("القائمة", exact=True):
        return rec("P30", "drawer_row_navigates", False, "the drawer button «القائمة» was not on screen")
    time.sleep(2.2)
    shot("30_drawer_open.png")
    if not tap_label("المصروفات", exact=True):
        return rec("P30", "drawer_row_navigates", False, "«المصروفات» was not a row in the drawer")
    time.sleep(2.2)
    shot("31_after_drawer_expenses.png")
    got, ls = has("إجمالي الشهر", "أنواع المصروفات")
    rec("P30", "drawer_row_navigates", got,
        "the drawer row opened المصروفات" if got else
        "the drawer row closed the drawer and left the screen at: %s (before: %s)"
        % (" | ".join(ls[:8])[:200], before[:120]))
    return got


def expenses_screen():
    ok = rec("P01", "expenses_opens",
             goto("المصروفات", ["إجمالي الشهر", "أنواع المصروفات"], "expenses"),
             "drawer → المصروفات, and the screen shows its own cards")
    shot("01_expenses.png")
    got, ls = has("إجمالي الشهر", "أنواع المصروفات", "آخر المصروفات")
    rec("P02", "expenses_content", got,
        "إجمالي الشهر / أنواع المصروفات / آخر المصروفات" if got else
        "missing on screen: %s" % " | ".join(ls[:12])[:300])
    occlusion("expenses")
    return ok


def expenses_add_and_delete():
    if not tap_label("+ مصروف جديد"):
        return rec("P03", "expense_dialog_opens", False, "«+ مصروف جديد» not on the screen")
    shot("02_expense_dialog.png")
    opened, _ = has("مصروف جديد")
    rec("P03", "expense_dialog_opens", opened, "dialog title «مصروف جديد»")
    if not opened:
        return False
    tap_label("رواتب", exact=True)
    if not type_into("المبلغ", "250"):
        return rec("P04", "expense_amount_typed", False, "the amount field was not found")
    shot("03_expense_filled.png")
    tap_label("حفظ", exact=True)
    saved = wait_any(["المصروف اتسجل"], 8.0)
    shot("04_expense_saved.png")
    rec("P04", "expense_saved", saved,
        "«المصروف اتسجل»" if saved else "no confirmation after «حفظ»: %s" % " | ".join(labels()[:12])[:240])
    if not saved:
        return False
    # الحذف: السلة على السطر اللي إحنا لسه كاتبينه، مش «أول سطر» وخلاص.
    # «أول سطر» آمن على بيانات مصنوعة وبس: على أي بيانات حقيقية هو بيمسح مصروف
    # الدكتور. فبنلاقي السلة اللي فوق، وبنطلب إن سطرها هو اللي فيه المبلغ اللي
    # كتبناه (250)، وإلا مانمسحش حاجة ونقول إننا مامسحناش.
    row = None
    try:
        nodes, _ = drive.parse(drive.ui())
        bins = [n for n in nodes
                if "مسح المصروف" in ((n.get("content-desc") or "") + (n.get("text") or ""))]
        if bins:
            top = min(bins, key=lambda n: (drive.center(n["bounds"]) or (0, 0))[1])
            ty = (drive.center(top["bounds"]) or (0, 0))[1]
            ours = [n for n in nodes
                    if "250" in ((n.get("text") or "") + (n.get("content-desc") or ""))
                    and abs(((drive.center(n["bounds"]) or (0, 0))[1]) - ty) < 260]
            if ours:
                row = drive.center(top["bounds"])
            else:
                print("probe: top row is not the one we created - not deleting", flush=True)
    except Exception as e:
        print("probe: could not check the row before deleting: %s" % e, flush=True)
    if not row:
        shot("05_expense_confirm.png")
        return rec("P05", "expense_delete", False,
                   "the row we created (250) was not the one under the delete icon, so nothing was deleted")
    drive.tap(row[0], row[1])
    time.sleep(1.2)
    shot("05_expense_confirm.png")
    tap_label("امسح", exact=True)
    deleted = wait_any(["المصروف اتمسح"], 8.0)
    shot("06_expense_deleted.png")
    return rec("P05", "expense_delete", deleted,
               "«المصروف اتمسح»" if deleted else "no confirmation after delete")


def supplies_screen():
    ok = rec("P10", "supplies_opens",
             goto("مستلزمات العيادة", ["مطلوب طلبه", "الاستورات"], "supplies"),
             "drawer → مستلزمات العيادة, and the screen shows its own cards")
    shot("10_supplies.png")
    got, ls = has("مطلوب طلبه", "الاستورات (")
    rec("P11", "supplies_content", got,
        "مطلوب طلبه / الاستورات" if got else "missing on screen: %s" % " | ".join(ls[:12])[:300])
    money, _ = has("كان عليا")
    rec("P12", "store_money_visible_for_the_doctor", money,
        "«كان عليا» on the store card" if money else
        "no «كان عليا» — either no store, or the money is hidden from this account")
    occlusion("supplies")
    return ok


def supplies_item_cycle():
    if not tap_label("+ نقص جديد"):
        return rec("P13", "supply_dialog_opens", False, "«+ نقص جديد» not on the screen")
    shot("11_supply_dialog.png")
    opened, _ = has("نقص جديد")
    rec("P13", "supply_dialog_opens", opened, "dialog title «نقص جديد»")
    if not opened:
        return False
    type_into("اسم الصنف", "Probe gloves")
    type_into("الكمية", "3")
    shot("12_supply_filled.png")
    tap_label("حفظ", exact=True)
    added = wait_any(["اتضاف للنواقص"], 8.0)
    shot("13_supply_added.png")
    rec("P14", "supply_added", added,
        "«اتضاف للنواقص»" if added else "no confirmation: %s" % " | ".join(labels()[:12])[:240])
    if not added:
        return False
    if not tap_label("تعديل الصنف"):
        return rec("P15", "supply_edited", False, "the edit icon was not on the screen")
    type_into("الكمية", "5")
    tap_label("حفظ", exact=True)
    edited = wait_any(["الصنف اتعدّل"], 8.0)
    shot("14_supply_edited.png")
    rec("P15", "supply_edited", edited, "«الصنف اتعدّل»" if edited else "no confirmation after edit")
    return True


def supplies_order_button():
    """«ابعت الطلب»: on an emulator with no WhatsApp this must SAY so, not go quiet."""
    if not tap_label("ابعت الطلب"):
        return rec("P16", "order_button_answers", False, "«ابعت الطلب» not on the screen")
    time.sleep(2.0)
    drive.dismiss_system_dialogs()
    time.sleep(1.0)
    shot("15_order_pressed.png")
    said, ls = has("مفيش واتساب", "لو الرسالة اتبعتت", "مفيش رقم واتساب")
    rec("P16", "order_button_answers", said,
        "the screen said what happened" if said else
        "nothing on screen after the order tap: %s" % " | ".join(ls[:12])[:260])
    # «تم الإرسال» بيسأل وبيعلّم — الضغطة لازم تفتح حوار
    if tap_label("تم الإرسال"):
        shot("16_order_sent_confirm.png")
        asked, _ = has("اتطلب")
        tap_label("إلغاء", exact=True)
        return rec("P17", "order_sent_asks", asked, "the confirm dialog appeared")
    return rec("P17", "order_sent_asks", False, "«تم الإرسال» was not on the screen")


def supplies_delete():
    # نفس قاعدة المصروفات: بنمسح الصنف اللي إحنا ضيفناه، مش أول صنف في الليستة.
    # «أول صنف» آمن على بيانات مصنوعة وبس؛ على مخزون حقيقي هو بيمسح صنف من العيادة.
    row = None
    try:
        nodes, _ = drive.parse(drive.ui())
        bins = [n for n in nodes
                if "حذف الصنف" in ((n.get("content-desc") or "") + (n.get("text") or ""))]
        if bins:
            top = min(bins, key=lambda n: (drive.center(n["bounds"]) or (0, 0))[1])
            ty = (drive.center(top["bounds"]) or (0, 0))[1]
            ours = [n for n in nodes
                    if SUPPLY_NAME in ((n.get("text") or "") + (n.get("content-desc") or ""))
                    and abs(((drive.center(n["bounds"]) or (0, 0))[1]) - ty) < 260]
            if ours:
                row = drive.center(top["bounds"])
            else:
                print("probe: top supply row is not the one we added - not deleting", flush=True)
    except Exception as e:
        print("probe: could not check the supply row before deleting: %s" % e, flush=True)
    if not row:
        shot("17_supply_delete_confirm.png")
        return rec("P18", "supply_deleted", False,
                   "the supply we added was not the row under the delete icon, so nothing was deleted")
    drive.tap(row[0], row[1])
    time.sleep(1.2)
    shot("17_supply_delete_confirm.png")
    tap_label("امسح", exact=True)
    gone = wait_any(["الصنف اتشال"], 8.0)
    shot("18_supply_deleted.png")
    return rec("P18", "supply_deleted", gone,
               "«الصنف اتشال»" if gone else "no confirmation after delete")


def write_summary():
    path = os.path.join(OUT, "summary.md")
    red = [r for r in ROWS if r[2] == "FAIL"]
    with open(path, "w", encoding="utf-8") as f:
        f.write("# supplies + expenses probe — %s · %s\n\n" % (
            os.environ.get("LANE_NAME", "?"), os.environ.get("GITHUB_SHA", "")[:12]))
        f.write("Device: api %s · %s · locale %s · font %s\n\n" % (
            os.environ.get("LANE_API", "?"), os.environ.get("LANE_PROFILE", "?"),
            os.environ.get("LANE_LOCALE", "?"), os.environ.get("LANE_FONT", "?")))
        f.write("| id | what | verdict | detail |\n|---|---|---|---|\n")
        for cid, name, verdict, detail in ROWS:
            f.write("| %s | %s | %s | %s |\n" % (cid, name, verdict, detail.replace("|", "/")))
        f.write("\n%d checks, %d failed. Screenshots: probe/*.png\n" % (len(ROWS), len(red)))
    print("probe: wrote %s (%d checks, %d failed)" % (path, len(ROWS), len(red)), flush=True)
    return len(red)


def main():
    os.makedirs(D, exist_ok=True)
    try:
        install()
        home = start()
        rec("P00", "app_reaches_home", home,
            "home anchor «حجوزات النهاردة»" if home else
            "screen shows: %s" % " | ".join(labels()[:14])[:300])
        drawer_rows_navigate()
        expenses_screen()
        expenses_add_and_delete()
        supplies_screen()
        supplies_item_cycle()
        supplies_order_button()
        supplies_delete()
    except Exception:
        traceback.print_exc()
        rec("P99", "probe_completed", False, "the probe aborted: see the log")
    failed = write_summary()
    return 0 if failed == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
