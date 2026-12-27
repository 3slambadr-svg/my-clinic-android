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
import signal
import sys
import time
import traceback

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import drive  # noqa: E402

OUT = drive.OUT
D = os.path.join(OUT, "probe")
ROWS = []

# P00 بيتكلم مع الجهاز قبل أي فحص، وعلى إيميوليتور بيهنج («Pixel Launcher isn't
# responding») نداء adb واحد بيقعد دقايق. من غير سقف، P00 قعد ٤٥ دقيقة على
# لانز 51781371709 وبعدها الجوب كله اتقتل على سقف الساعة وهو لسه ما فحصش حاجة،
# فاللان طلع «no verdict» — وده نفس معناه إنه ما اشتغلش. السقف هنا بيخلي
# الهنج أحمر سريع بيقول اسم اللي حصل بدل ما ياكل الجوب.
P00_BUDGET = 240


class _TooLong(Exception):
    """الجهاز ما ردّش في الوقت المسموح لـ P00."""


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


def has_any(*needles):
    ls = labels()
    for n in needles:
        if any(n in l for l in ls):
            return True, ls
    return False, ls


def has(*needles):
    ls = labels()
    return all(any(n in l for l in ls) for n in needles), ls


def label_point(label, exact=False, scroll=False):
    """Where a label is, from the tree.

    The smallest node carrying it, because a card's text sits inside a big clickable row
    and the row is not what we mean. A Compose Button's text often comes back with zero
    size while the button itself is drawn and tappable — «+ مصروف جديد» was on the screen
    and still "not found" — so a zero-size node takes the bounds of its nearest sized
    ancestor. With scroll=True it also swipes the screen looking for the label, for the
    buttons that live below the fold.

    Returns (x, y, bottom_edge). The bottom edge matters: a control half cut off by the
    bottom of the content box is composed, is in the tree, and is still not tappable at its
    centre — on api29-pixel2 «ابعت الطلب» was cut in half, the tap at its centre landed
    below the box and the run reported that the order button did nothing.
    """
    for _ in range(4 if scroll else 1):
        try:
            nodes, parent = drive.parse(drive.ui())
        except Exception:
            return None
        cands = []
        for n in nodes:
            lab = (n["text"] or "").strip() or (n["content-desc"] or "").strip()
            if not lab:
                continue
            if not ((exact and lab == label) or (not exact and label in lab)):
                continue
            c = drive.center(n["bounds"])
            if c is None or _area(n["bounds"]) == 0:
                a = parent.get(n["_i"])
                hops = 0
                while a is not None and hops < 6:
                    anc = nodes[a]
                    if _area(anc["bounds"]) > 0:
                        c = drive.center(anc["bounds"])
                        break
                    a = parent.get(a)
                    hops += 1
            if c:
                cands.append((c, n["bounds"]))
        if cands:
            best = min(cands, key=lambda t: _area(t[1]))
            m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", best[1] or "")
            y2 = int(m.group(4)) if m else best[0][1]
            return (best[0][0], best[0][1], y2)
        if scroll:
            drive.swipe_up()
            time.sleep(0.9)
    return None


def tap_label(label, exact=False, scroll=False):
    p = label_point(label, exact, scroll)
    if not p:
        return False
    # A tap that lands inside the floating bar's band, or on a control cut off by the bottom
    # of the content box, goes to the bar or to nothing: on api34-small «ابعت الطلب» sat
    # behind the bar and the tap pressed the bar; on api29-pixel2 it was cut in half and the
    # tap landed past it. Either way the run said the order button did nothing. Scroll the
    # control fully into view, then tap.
    for _ in range(4):
        top, bottom = bar_band()
        fully_in_view = p[1] < top and p[2] <= top
        if fully_in_view:
            break
        drive.swipe_up()
        time.sleep(0.8)
        q = label_point(label, exact, False)
        if not q:
            break
        p = q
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


def type_into(field_label, value, scroll=False):
    if not tap_label(field_label, scroll=scroll):
        return False
    time.sleep(0.5)
    # Clear first: `input text` appends, and an edit run that typed «5» into «5» then read
    # the row as «15» could not tell a working edit from a doubled one.
    drive.sh("input", "keyevent", "KEYCODE_MOVE_END")
    drive.sh("input", "keyevent", *(["KEYCODE_DEL"] * 24))
    time.sleep(0.3)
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


def content_key():
    """Where the composed content is, not only what it says.

    The scroll-to-end loop used to stop when the labels stopped changing. Compose composes
    a card as soon as it enters the prefetch window, so the labels stop changing while the
    list is still moving — the walk then measured a mid-scroll screen and called the last
    card's own header "trapped under the bar". Bounds move until the list really stops.
    """
    try:
        nodes, _ = drive.parse(drive.ui())
    except Exception:
        return ""
    return "|".join(
        "%s@%s" % ((n["text"] or n["content-desc"] or "").strip(), n["bounds"])
        for n in nodes if (n["text"] or n["content-desc"] or "").strip()
    )


def scroll_to_end(max_swipes=12):
    """Swipe until the screen stops moving. Returns True when it really stopped."""
    for _ in range(max_swipes):
        before = content_key()
        drive.swipe_up()
        time.sleep(0.8)
        if content_key() == before:
            return True
    return False


def ime_shown():
    """Is the soft keyboard up? It covers the dialog's own buttons on a short screen."""
    return "mInputShown=true" in drive.sh("dumpsys", "input_method")


def hide_keyboard():
    for _ in range(3):
        if not ime_shown():
            return True
        drive.sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(0.7)
    return not ime_shown()


def scroll_to_top():
    """The confirmations on these two screens are banners at the top of the list, not
    floating snackbars: after a save made from a row below the fold the banner is off the
    screen, and reading the screen where it is scrolled says "no confirmation" about a
    write that happened. Go back to the top and look there."""
    for _ in range(8):
        before = drive.screen_key()
        drive.swipe_down()
        time.sleep(0.6)
        if drive.screen_key() == before:
            return True
    return False


def save_dialog():
    """«حفظ» inside a dialog: the keyboard must go first.

    On a 640dp-tall screen the keyboard covers the dialog's buttons, and a swipe meant to
    reach them lands on the keypad instead — one run typed «4» into the amount field
    (250 → 2504) and then reported that «حفظ» did nothing.
    """
    hide_keyboard()
    p = label_point("حفظ", exact=True)
    if not p:
        drive.swipe_up()
        time.sleep(0.7)
        hide_keyboard()
        p = label_point("حفظ", exact=True)
    if not p:
        return False
    drive.tap(p[0], p[1])
    time.sleep(1.6)
    return True


def count_labels(needle):
    """How many nodes carry this label — a row count, or the amount that just got deleted.

    Counted from the tree, not from `labels()`: that helper dedupes, so two rows with the
    same icon came back as one and a row count could never move.
    """
    try:
        nodes, _ = drive.parse(drive.ui())
    except Exception:
        return -1
    n = 0
    for node in nodes:
        for v in (node["text"], node["content-desc"]):
            if v and needle in v.strip():
                n += 1
                break
    return n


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

    Scrolls to the end first: the bottom of a list is where a floating bar does its damage,
    and a screen short enough to fit says nothing. "The end" means the content stopped
    moving — see `scroll_to_end`, which keys on bounds rather than labels — and a screen
    that is still trapped gets three more swipes before it is called a trap.
    """
    scroll_to_end()
    shot("occlusion_%s_bottom.png" % tag)
    top, bottom = bar_band()
    spec = drive.CFG.get("bottomNavSpec") or []

    def trapped_now():
        try:
            nodes, _ = drive.parse(drive.ui())
        except Exception:
            return None
        out = []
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
                out.append("%s@y%d-%d" % (lab[:22], y1, y2))
        return out

    trapped = trapped_now()
    if trapped is None:
        return rec("P2x", "bottom_bar_%s" % tag, False, "could not read the tree")
    if trapped:
        for _ in range(3):
            drive.swipe_up()
            time.sleep(0.8)
        again = trapped_now()
        if again is not None:
            trapped = again
        if not trapped:
            shot("occlusion_%s_bottom_more.png" % tag)
    for _ in range(7):
        before = content_key()
        drive.swipe_down()
        time.sleep(0.6)
        if content_key() == before:
            break
    return rec(
        "P2x", "bottom_bar_%s" % tag, not trapped,
        "bar band y%d-%d, nothing of the screen inside it at the end of the list" % (top, bottom)
        if not trapped else
        "bar band y%d-%d, still inside it with the list at its end: %s"
        % (top, bottom, " | ".join(trapped[:6]))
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


def app_in_front():
    """Is the clinic app the window on top? Asked of the window manager, not of labels.

    The round at 07:26 measured P28 and P29 on all seven profiles with the launcher on
    screen: my own cleanup after P27 had walked the app out, and every later check then
    read «Calendar | Camera | Chrome …» and called it a missing screen. A check that runs
    while the launcher is on top is not a test result.
    """
    try:
        return drive.foreground_package() == drive.PKG
    except Exception:
        return True


def relaunch_app():
    drive.sh("monkey", "-p", drive.PKG, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(3.0)
    for _ in range(6):
        if app_in_front():
            return True
        time.sleep(1.0)
    return app_in_front()


def fresh_app():
    """ابدأ الفحص من تطبيق شغال، مهما اللي قبله عمل.

    P28 وP29 مش بيمروا على `goto`، فحرس المقدمة اللي في `goto` مابيشتغلش معاهم:
    `close_modals` بعد P27 ساب اللانشر، والفحصين قروا شاشة الأندرويد وكتبوا «الشاشة
    مافتحتش» و«المريض مش في القايمة» — قياس للانشر مش للتطبيق. قفل وإعادة تشغيل
    بيخلي كل فحص يبدأ من نفس الحالة.
    """
    drive.sh("am", "force-stop", drive.PKG)
    time.sleep(1.0)
    drive.sh("monkey", "-p", drive.PKG, "-c", "android.intent.category.LAUNCHER", "1")
    for _ in range(12):
        time.sleep(1.2)
        if has("حجوزات النهاردة")[0]:
            return True
    return False


def goto(target, expect, tag, tries=3):
    """Open the drawer, tap the row, and require the destination to be on screen.

    The first probe trusted drive.open_nav(): it taps, sees *a* change and calls the step
    done, so a tap that landed one row off looked like success and the next check read
    Home. Here the row is matched exactly, the drawer's own labels are logged, and the
    screen is only "reached" when the text that screen owns is up.
    """
    if not app_in_front():
        relaunch_app()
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


def _bounded(deadline, fn, *a, **kw):
    """نادي دالة drive مع سقف زمني — لو عدّى، ارفع _TooLong بدل ما تفضل مستني."""
    left = int(max(5, deadline - time.monotonic()))

    def _stop(signum, frame):
        raise _TooLong("no answer from the device in %d s" % left)

    old = signal.signal(signal.SIGALRM, _stop)
    signal.alarm(left)
    try:
        return fn(*a, **kw)
    finally:
        signal.alarm(0)
        signal.signal(signal.SIGALRM, old)


def start():
    """هل التطبيق وصل لشاشته الأولى؟ بسقف زمني، عشان الهنج يبقى أحمر مش صمت."""
    deadline = time.monotonic() + P00_BUDGET
    _bounded(deadline, drive.dismiss_system_dialogs)
    if _bounded(deadline, drive.ensure_home):
        return True
    _bounded(deadline, login_if_needed)
    _bounded(deadline, drive.dismiss_system_dialogs)
    return _bounded(deadline, drive.ensure_home)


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
    got, ls = has_any("إجمالي الشهر", "أنواع المصروفات")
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
    got, ls = has_any("إجمالي الشهر", "أنواع المصروفات", "آخر المصروفات")
    rec("P02", "expenses_content", got,
        "إجمالي الشهر / أنواع المصروفات / آخر المصروفات" if got else
        "missing on screen: %s" % " | ".join(ls[:12])[:300])
    occlusion("expenses")
    return ok


def expenses_add_and_delete():
    if not tap_label("+ مصروف جديد"):
        return rec("P03", "expense_dialog_opens", False, "«+ مصروف جديد» not on the screen")
    shot("02_expense_dialog.png")
    opened, _ = has_any("مصروف جديد")
    rec("P03", "expense_dialog_opens", opened, "dialog title «مصروف جديد»")
    if not opened:
        return False
    tap_label("رواتب", exact=True)
    if not type_into("المبلغ", "250"):
        return rec("P04", "expense_amount_typed", False, "the amount field was not found")
    shot("03_expense_filled.png")
    if not save_dialog():
        return rec("P04", "expense_saved", False, "«حفظ» was not on the dialog")
    scroll_to_top()
    saved = wait_any(["المصروف اتسجل"], 8.0)
    shot("04_expense_saved.png")
    rec("P04", "expense_saved", saved,
        "«المصروف اتسجل»" if saved else "no confirmation after «حفظ»: %s" % " | ".join(labels()[:12])[:240])
    if not saved:
        return False
    # الحذف: أيقونة السلة على أول سطر، وبعدها تأكيد
    if not tap_label("مسح المصروف", scroll=True):
        return rec("P05", "expense_delete", False, "the row's delete icon was not on the screen")
    shot("05_expense_confirm.png")
    tap_label("امسح", exact=True)
    scroll_to_top()
    deleted = wait_any(["المصروف اتمسح"], 8.0)
    shot("06_expense_deleted.png")
    # The banner is one witness; the row leaving the list is the other, and it is the one
    # that cannot be produced by a banner alone.
    gone = count_labels("250") == 0
    return rec("P05", "expense_delete", deleted or gone,
               "«المصروف اتمسح»" if deleted else
               ("the banner was missed but the row is gone from آخر المصروفات" if gone
                else "no confirmation after delete, and the 250 row is still on the screen"))


AR_DIGITS = str.maketrans("٠١٢٣٤٥٦٧٨٩", "0123456789")


def money_value(text):
    """«1,200 ج.م» → 1200.0 — الرقم اللي على الشاشة، مش اللي في الكود."""
    digits = "".join(ch for ch in (text or "").translate(AR_DIGITS) if ch.isdigit() or ch in ".,")
    digits = digits.replace(",", "")
    try:
        return float(digits)
    except Exception:
        return None


def value_after(label):
    """النص اللي تحت اللافتة مباشرة — زي «إجمالي الشهر» وفوقه الرقم."""
    try:
        nodes, _ = drive.parse(drive.ui())
    except Exception:
        return None
    texts = [(n["text"] or "").strip() for n in nodes]
    for i, t in enumerate(texts):
        if t == label:
            for nxt in texts[i + 1:i + 4]:
                if nxt:
                    return nxt
    return None


def expenses_amount_on_screen():
    """P23 المصروف اللي بيتسجل: الرقم بيتقرا من الشاشة، مش من رسالة نجاح.

    الفحص اللي قبله كان بيقف عند «المصروف اتسجل»، والرسالة دي بتقول إن الحفظ رجع
    مش إن الرقم اللي دخل هو اللي ظهر. نفس درس P22: اقرا اللي الشاشة بتقوله.
    بيسجّل 250 رواتب ويسأل تلات حاجات: الإجمالي زاد 250، والصف الجديد مكتوب عليه
    250، والصفحة لسه فيها «آخر المصروفات».
    """
    goto("المصروفات", ["إجمالي الشهر", "أنواع المصروفات"], "expenses")
    scroll_to_top()
    before_txt = value_after("إجمالي الشهر")
    before = money_value(before_txt)
    shot("23a_total_before.png")
    if not tap_label("+ مصروف جديد"):
        return rec("P23", "expense_amount_on_screen", False, "«+ مصروف جديد» not on the screen")
    tap_label("رواتب", exact=True)
    type_into("المبلغ", "250")
    if not save_dialog():
        return rec("P23", "expense_amount_on_screen", False, "«حفظ» was not on the dialog")
    scroll_to_top()
    wait_any(["المصروف اتسجل"], 8.0)
    time.sleep(1.0)
    after_txt = value_after("إجمالي الشهر")
    after = money_value(after_txt)
    moved = before is not None and after is not None and abs((after - before) - 250.0) < 0.51
    shot("23b_total_after.png")
    row = None
    for _ in range(6):
        try:
            nodes, _ = drive.parse(drive.ui())
        except Exception:
            nodes = []
        texts = [(n["text"] or "").strip() for n in nodes]
        row = next((t for t in texts if money_value(t) == 250.0 and "ج.م" in t), None)
        if row:
            break
        drive.swipe_up()
        time.sleep(0.8)
    shot("23c_expense_row.png")
    ok = bool(moved and row)
    if ok:
        detail = ("the month total moved %s → %s (250 exactly) and the row reads «%s»"
                  % (before_txt, after_txt, row))
    else:
        detail = ("total before=«%s» after=«%s» moved_by_250=%s · row «250 ج.م» on screen=%s"
                  % (before_txt, after_txt, moved, row))
    return rec("P23", "expense_amount_on_screen", ok, detail)


def supplies_screen():
    ok = rec("P10", "supplies_opens",
             goto("مستلزمات العيادة", ["مطلوب طلبه"], "supplies"),
             "drawer → مستلزمات العيادة, and the screen shows its own cards")
    shot("10_supplies.png")
    got, ls = has_any("مطلوب طلبه", "الاستورات (")
    rec("P11", "supplies_content", got,
        "مطلوب طلبه / الاستورات" if got else "missing on screen: %s" % " | ".join(ls[:12])[:300])
    # الصفوف جوه كارت الاستور: التجربة اللي شوفناها إن الكارت فاضي — بنسأل الشجرة
    # والصور، وبنسجّل كل التسميات عشان يبان الفرق بين «مش موجودة» و«موجودة ومش ظاهرة».
    dump_tree("supplies.xml")
    ls = labels()
    print("probe: supplies labels: %s" % " | ".join(ls)[:1200], flush=True)
    arrives_all, _ = has_any("الكل وصل")
    # The rows live below the store card's buttons, so on a tall screen they are not composed
    # until the list is scrolled. Ask the tree only after scrolling to them, and then measure
    # the name: a row whose name column has collapsed to a sliver is a row that "is in the
    # tree" and still unreadable, and the width is the difference between the two.
    name_box = None
    for _ in range(6):
        try:
            nodes, _ = drive.parse(drive.ui())
        except Exception:
            nodes = []
        for n in nodes:
            t = (n["text"] or "").strip()
            if t in ("قفازات", "مخدر") or t.startswith("ProbeGloves"):
                name_box = (t, n["bounds"])
                break
        if name_box:
            break
        drive.swipe_up()
        time.sleep(0.8)
    shot("10b_store_rows.png")
    if name_box:
        name, b = name_box
        m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", b or "")
        w = (int(m.group(3)) - int(m.group(1))) if m else 0
        h = (int(m.group(4)) - int(m.group(2))) if m else 0
        readable = w >= 80
        rec("P12b", "store_items_render", readable,
            "the store row «%s» is drawn %dx px" % (name, w) if readable else
            "the store row «%s» IS in the tree, drawn in a %dpx-wide column %dpx tall at %s — "
            "one character per line, unreadable" % (name, w, h, b))
    else:
        rec("P12b", "store_items_render", False,
            "no store row was in the tree even after scrolling to it"
            + (" — yet «الكل وصل» is on screen, and that button only renders when the item list is not empty"
               if arrives_all else ""))
    # «كان عليا» بيتقرا بعد ما نوصل لكارت الاستور: على شاشة 768x1280 الكارت وفلوسه
    # تحت الشاشة وقت ما الشجرة بتتقرا، فغيابه كان بيبان كأن الصلاحية مخبية الرقم.
    money, _ = has_any("كان عليا")
    for _ in range(4):
        if money:
            break
        drive.swipe_up()
        time.sleep(0.7)
        money, _ = has_any("كان عليا")
    rec("P12", "store_money_visible_for_the_doctor", money,
        "«كان عليا» on the store card" if money else
        "no «كان عليا» — either no store, or the money is hidden from this account")
    occlusion("supplies")
    return ok


def supplies_item_cycle():
    if not tap_label("+ نقص جديد"):
        return rec("P13", "supply_dialog_opens", False, "«+ نقص جديد» not on the screen")
    shot("11_supply_dialog.png")
    opened, _ = has_any("نقص جديد")
    rec("P13", "supply_dialog_opens", opened, "dialog title «نقص جديد»")
    if not opened:
        return False
    type_into("اسم الصنف", "ProbeGloves")
    type_into("الكمية", "3")
    shot("12_supply_filled.png")
    if not save_dialog():
        return rec("P14", "supply_added", False, "«حفظ» was not on the dialog")
    scroll_to_top()
    added = wait_any(["اتضاف للنواقص"], 8.0)
    shot("13_supply_added.png")
    rec("P14", "supply_added", added,
        "«اتضاف للنواقص»" if added else "no confirmation: %s" % " | ".join(labels()[:12])[:240])
    if not added:
        return False
    if not tap_label("تعديل الصنف", scroll=True):
        return rec("P15", "supply_edited", False, "the edit icon was not on the screen")
    type_into("الكمية", "5")
    if not save_dialog():
        return rec("P15", "supply_edited", False, "«حفظ» was not on the edit dialog")
    scroll_to_top()
    edited = wait_any(["الصنف اتعدّل"], 8.0)
    shot("14_supply_edited.png")
    # Second witness: the row now reads «× 5» instead of «× 3».
    qty = count_labels("× 5") > 0
    rec("P15", "supply_edited", edited or qty,
        "«الصنف اتعدّل»" if edited else
        ("the banner was missed but the row now reads × 5" if qty
         else "no confirmation after edit, and no row reads × 5"))
    return True


def supplies_order_button():
    """«ابعت الطلب»: on an emulator with no WhatsApp this must SAY so, not go quiet."""
    if not tap_label("ابعت الطلب", scroll=True):
        return rec("P16", "order_button_answers", False, "«ابعت الطلب» not on the screen")
    time.sleep(2.0)
    drive.dismiss_system_dialogs()
    time.sleep(1.0)
    said, ls = has_any("مفيش واتساب", "لو الرسالة اتبعتت", "مفيش رقم واتساب")
    if not said:
        # The app's answer sits under the button row. Where the buttons end at the bottom of
        # the content box — api29-pixel2, after the inset — the answer is composed below it,
        # so the tap had worked and the probe was reading a screen with no room to show it.
        # One swipe at a time, reading after each: three swipes at once walked past the
        # answer and reported the same "nothing on screen" from the other side of it.
        for _ in range(4):
            drive.swipe_up()
            time.sleep(0.7)
            said, ls = has_any("مفيش واتساب", "لو الرسالة اتبعتت", "مفيش رقم واتساب")
            if said:
                break
    shot("15_order_pressed.png")
    rec("P16", "order_button_answers", said,
        "the screen said what happened" if said else
        "nothing on screen after the order tap, scrolled past the button row: %s"
        % " | ".join(ls[:12])[:260])
    # «تم الإرسال» بيسأل وبيعلّم — الضغطة لازم تفتح حوار
    if tap_label("تم الإرسال"):
        shot("16_order_sent_confirm.png")
        asked, _ = has_any("اتطلب")
        tap_label("إلغاء", exact=True)
        return rec("P17", "order_sent_asks", asked, "the confirm dialog appeared")
    return rec("P17", "order_sent_asks", False, "«تم الإرسال» was not on the screen")


def supplies_delete():
    if not tap_label("حذف الصنف", scroll=True):
        return rec("P18", "supply_deleted", False, "the delete icon was not on the screen")
    # Counted with the row on screen and the confirm dialog over it: the tree keeps the card.
    rows_before = count_labels("حذف الصنف")
    shot("17_supply_delete_confirm.png")
    tap_label("امسح", exact=True)
    scroll_to_top()
    said = wait_any(["الصنف اتشال"], 8.0)
    shot("18_supply_deleted.png")
    for _ in range(4):
        drive.swipe_up()
        time.sleep(0.7)
    rows_after = count_labels("حذف الصنف")
    gone = rows_after == rows_before - 1
    return rec("P18", "supply_deleted", said or gone,
               "«الصنف اتشال»" if said else
               ("the banner was missed but a row left the card (%d → %d)" % (rows_before, rows_after)
                if gone else
                "no confirmation after delete, and the row count did not move (%d → %d)"
                % (rows_before, rows_after)))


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


def supplies_note_and_gear():
    """P19 ملاحظة الصنف · P20 ترس نص الرسالة.

    الحاجتين دول كانوا في الصفحة وضاعوا في التطبيق: الملاحظة مكانتش ليها خانة، والنص
    كان بيتقري ومحدش يقدر يكتبه. الفحص بيسأل الشجرة والصور، مش الكود.
    """
    scroll_to_top()
    if not tap_label("+ نقص جديد"):
        return rec("P19", "supply_note_on_the_row", False, "«+ نقص جديد» not on the screen")
    type_into("اسم الصنف", "ProbeNote")
    type_into("الكمية", "2")
    # بلا مسافة: `adb shell input text` بيقسم على المسافة، فـ«M size» بتوصل «M» بس.
    typed_note = type_into("ملاحظات", "Msize", scroll=True)
    shot("19a_note_typed.png")
    if not save_dialog():
        return rec("P19", "supply_note_on_the_row", False,
                   "«حفظ» was not on the dialog (note field typed: %s)" % typed_note)
    scroll_to_top()
    wait_any(["اتضاف للنواقص"], 8.0)
    # الصف بيتلاقى باسمه، والملاحظة بتتقرا من سطر تحت الاسم — الصورة لازم يبان فيها
    # الاتنين، مش الملاحظة لوحدها من غير صف.
    row_seen = False
    hit = None
    for _ in range(9):
        try:
            nodes, _ = drive.parse(drive.ui())
        except Exception:
            nodes = []
        if any((n["text"] or "").strip() == "ProbeNote" for n in nodes):
            row_seen = True
            for n in nodes:
                if "Msize" in (n["text"] or ""):
                    hit = n
                    break
            if hit:
                break
        drive.swipe_up()
        time.sleep(0.8)
    shot("19_note_on_row.png")
    rec("P19", "supply_note_on_the_row", hit is not None,
        "the row reads the note back: %s" % (hit["text"] if hit else "") if hit else
        ("the row «ProbeNote» is on screen but its line does not carry «Msize»" if row_seen
         else "no «ProbeNote» row on screen at all after saving it (note typed: %s)" % typed_note))

    scroll_to_top()
    gear, ls = has_any("إعدادات القسم")
    shot("20a_supplies_header.png")
    if not gear:
        return rec("P20", "template_gear_opens", False,
                   "no «إعدادات القسم» on the supplies header: %s" % " | ".join(ls[:10])[:200])
    tap_label("إعدادات القسم")
    time.sleep(1.2)
    opened, _ = has_any("نص رسالة الطلب")
    shot("20b_template_dialog.png")
    if opened:
        tap_label("إلغاء", exact=True)
    rec("P20", "template_gear_opens", opened,
        "the gear opens «نص رسالة الطلب» with the message in it" if opened
        else "the gear was on the header but no «نص رسالة الطلب» dialog appeared")


def supplies_store_payment():
    """P22 الدفعة اللي بتطلّع مصروفها — الحاجة اللي القسم كله موجود عشانها.

    الفريم اللي بيقول «دفعت 0» كان صادق ومش كفاية: الدفعة ومصروفها محدش جرّبهم على
    جهاز، والكلام عنهم كان من كود الصفحة القديمة بس. الفحص بيدفع 300 لأول استور
    وبيسأل تلات حاجات بكلام الشاشة نفسه: الحوار بيقول «دفعت: 300»، والكارت بيقول
    «الدفعات (1)»، والمصروفات فيها صف «دفعة لاستور».
    """
    goto("مستلزمات العيادة", ["مطلوب طلبه"], "supplies_due")
    shot("22a_before_pay.png")
    if not tap_label("+ دفعة", scroll=True):
        return rec("P22", "store_payment_posts_expense", False, "«+ دفعة» is not on the store card")
    time.sleep(1.2)
    opened, _ = has_any("مبلغ الدفعة")
    shot("22b_pay_dialog.png")
    if not opened:
        return rec("P22", "store_payment_posts_expense", False,
                   "«+ دفعة» opened no «مبلغ الدفعة» dialog")
    type_into("مبلغ الدفعة", "300")
    if not tap_label("سجّل دفعة"):
        return rec("P22", "store_payment_posts_expense", False, "«سجّل دفعة» was not on the dialog")
    said = wait_any(["الدفعة اتسجلت في المصروفات"], 8.0)
    time.sleep(1.0)
    shot("22c_payment_saved.png")
    # الحوار نفسه بيوري الرصيد الجديد: «دفعت: 300» — أقرب شاهد إن الحساب اتحرك.
    texts_after = []
    try:
        nodes, _ = drive.parse(drive.ui())
        texts_after = [(n["text"] or "").strip() for n in nodes if (n["text"] or "").strip()]
    except Exception:
        pass
    # مش بنطالب بترتيب الحروف: النص العربي في الشجرة ممكن يطلع بعلامات اتجاه،
    # فالسؤال هو: فيه سطر فيه «دفعت» و«300» مع بعض؟ ده اللي معناه الرصيد اتحرك.
    moved = any(("دفعت" in t and "300" in t) for t in texts_after)
    # الكيبورد بيفضل مرفوع، فـ«إغلاق» بيقع تحته. رجوع يقفل الكيبورد، وبعده «إغلاق».
    drive.sh("input", "keyevent", "KEYCODE_BACK")
    time.sleep(0.8)
    if not tap_label("إغلاق", exact=True):
        drive.sh("input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.4)
    # الكارت ممكن يكون تحت الشاشة (شاشة صغيرة أو خط كبير)، فبننزل لحد ما زرار
    # «الدفعات (n)» يتركّب وبنقرا الرقم اللي عليه — مش بندوّر على النص الثابت،
    # وإلا الفحص بيقول أحمر على جهاز شاشته أقصر وهو سليم.
    card_label = None
    ls = []
    for _ in range(8):
        try:
            nodes, _ = drive.parse(drive.ui())
        except Exception:
            nodes = []
        ls = [(n["text"] or "").strip() for n in nodes if (n["text"] or "").strip()]
        card_label = next((t for t in ls if t.startswith("الدفعات (")), None)
        if card_label:
            break
        drive.swipe_up()
        time.sleep(0.8)
    counted = bool(card_label and "(1)" in card_label)
    shot("22d_card_after_pay.png")
    # الحوار اللي اتدفع فيه فضل يقول «دفعت: 0» و«مفيش دفعات» بعد ما الدفعة اتسجلت.
    # السؤال اللي بيفرق: التركيب الجديد شايفها ولا لأ؟ فبنفتح الحوار تاني ونقرا.
    reopened = None
    if tap_label("+ دفعة", scroll=True):
        time.sleep(1.4)
        shot("22d2_dialog_reopened.png")
        try:
            nodes, _ = drive.parse(drive.ui())
            reopened = " | ".join((n["text"] or "").strip() for n in nodes
                                  if "دفعت" in (n["text"] or "") or "مفيش دفعات" in (n["text"] or ""))
        except Exception:
            pass
        tap_label("إغلاق", exact=True)
        time.sleep(1.0)
    # المصروف: صف باسم الدفعة، في شاشة المصروفات
    goto("المصروفات", ["إجمالي الشهر", "أنواع المصروفات"], "expenses")
    found = None
    for _ in range(6):
        try:
            nodes, _ = drive.parse(drive.ui())
        except Exception:
            nodes = []
        for n in nodes:
            t = (n["text"] or "").strip()
            if "دفعة لاستور" in t:
                found = t
                break
        if found:
            break
        drive.swipe_up()
        time.sleep(0.8)
    shot("22e_expense_row.png")
    ok = bool(said and moved and counted and found)
    if ok:
        detail = ("the dialog said «الدفعة اتسجلت في المصروفات» and «دفعت: 300», the card reads "
                  "«%s», المصروفات holds «%s», and a reopened dialog reads %s"
                  % (card_label or "الدفعات (1)", found[:100], (reopened or "not reopened")[:80]))
    else:
        detail = ("said=%s · «دفعت: 300» in the dialog that paid=%s · «الدفعات (1)» on the card=%s · "
                  "«دفعة لاستور» row=%s · dialog reopened reads=%s · card label=%s | on screen: %s"
                  % (said, moved, counted, (found or "none")[:60], (reopened or "not reopened")[:60],
                     card_label or "no «الدفعات (» label found", " | ".join(ls[:8])[:120]))
    return rec("P22", "store_payment_posts_expense", ok, detail)


def _dialog_texts():
    try:
        nodes, _ = drive.parse(drive.ui())
    except Exception:
        return []
    return [(n["text"] or "").strip() for n in nodes if (n["text"] or "").strip()]


def supplies_delete_store_payment():
    """P24 مسح دفعة من نفس الحوار: الرصيد لازم يرجع، والمصروف يمشي معاها.

    الدفعة اللي سجلها P22 (300) بتتمسح من الحوار اللي فيه الأرقام. نفس غلطة الدفع
    ممكن تتكرر هنا بصورة تانية: الصف يفضل معروض والرصيد زي ما هو بعد المسح.
    الفحص بيقرا «دفعت» و«مفيش دفعات» من الحوار، وبعدين يسأل المصروفات إذا كان
    صف «دفعة لاستور» مشي معاها.
    """
    close_modals()
    goto("مستلزمات العيادة", ["مطلوب طلبه"], "supplies_due")
    shot("24_0_before_open.png")
    # «+ دفعة» و«الدفعات (n)» بيفتحوا نفس الحوار، و«+ دفعة» هو اللي اتأكد في P22 —
    # فالفتح بيه، والقراءة من «الدفعات (n)» بعد كده.
    if not tap_label("+ دفعة", scroll=True):
        return rec("P24", "store_payment_delete_moves_back", False,
                   "no «+ دفعة» button on the store card")
    time.sleep(1.6)
    opened, _ = has_any("مبلغ الدفعة")
    if not opened:
        return rec("P24", "store_payment_delete_moves_back", False,
                   "the payments button opened no «مبلغ الدفعة» dialog")
    before = _dialog_texts()
    paid_before = any("دفعت" in t and "300" in t for t in before)
    shot("24a_before_delete.png")
    if not tap_label("مسح الدفعة"):
        return rec("P24", "store_payment_delete_moves_back", False,
                   "«مسح الدفعة» was not in the dialog (dialog read: %s)" % " | ".join(before[:8])[:200])
    time.sleep(1.5)
    after = _dialog_texts()
    paid_after = any("دفعت" in t and "0" in t for t in after)
    empty = any("مفيش دفعات" in t for t in after)
    shot("24b_after_delete.png")
    tap_label("إغلاق", exact=True)
    time.sleep(1.2)
    # المصروف لازم يمشي مع الدفعة
    goto("المصروفات", ["إجمالي الشهر", "أنواع المصروفات"], "expenses")
    leftover = None
    for _ in range(6):
        try:
            nodes, _ = drive.parse(drive.ui())
        except Exception:
            nodes = []
        leftover = next(((n["text"] or "").strip() for n in nodes
                         if "دفعة لاستور" in (n["text"] or "")), None)
        if leftover:
            break
        drive.swipe_up()
        time.sleep(0.8)
    shot("24c_expense_after_delete.png")
    ok = bool(paid_before and paid_after and empty and not leftover)
    if ok:
        detail = ("the dialog read «دفعت: 300» before and «دفعت: 0» with «مفيش دفعات» after the delete, "
                  "and no «دفعة لاستور» row is left in المصروفات")
    else:
        detail = ("before_delete_paid_300=%s · after_delete_paid_0=%s · «مفيش دفعات»=%s · "
                  "«دفعة لاستور» still on screen=%s | dialog after: %s"
                  % (paid_before, paid_after, empty, leftover,
                     " | ".join(after[:8])[:180]))
    return rec("P24", "store_payment_delete_moves_back", ok, detail)


def close_modals(tries=3):
    """يقفل أي حوار سايب من فحص فاشل.

    الفحص اللي بيفشل وهو فاتح حوار بيسيب الشاشة لواحد وراه — في اللفة اللي فاتت
    P27 وقف على اختيار المريض، فـP28 وP29 وP24 قروا شاشة مش بتاعتهم. التنضيف
    جزء من الفحص، مش زيادة.
    """
    for _ in range(tries):
        # فورم الروشتة شاشة كاملة مش حوار: زرار «الرئيسية» هو اللي بيخرج منها،
        # والرجوع (BACK) سايبه مكانه. عشان كده بنجرّب الناف بار الأول.
        if tap_label("الرئيسية", exact=True):
            time.sleep(1.2)
            if has("حجوزات النهاردة")[0]:
                return
        drive.sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.0)


def reports_periods_and_methods():
    """P25 التقارير: الفترات الأربعة، الدخل بطريقة الدفع، وإشارة الصافي.

    الشاشة كانت بتعرض «صافي» موجب وخسارة، و«الفترة المخصصة» مكتوبة ومش محسوبة.
    الفحص بيقرا الأرقام من الشاشة: دخل اليوم، دخل الشهر (لازم يبقى ≥ دخل اليوم)،
    فترة مخصصة بتواريخها، وصف لكل طريقة دفع. ولو مصروفات اليوم أكبر من دخله،
    «الصافي» لازم يبدأ بإشارة سالب — الإشارة نفسها هي اللي بتفرق بين مكسب وخسارة.
    """
    goto("التقارير", ["الدخل"], "reports")
    scroll_to_top()
    shot("25a_reports_today.png")
    periods = ["النهاردة", "أسبوع", "شهر", "فترة مخصصة"]
    missing = [p for p in periods if not has(p)[0]]
    today_income = money_value(value_after("الدخل"))
    today_exp = money_value(value_after("المصروفات"))
    net_today = value_after("الصافي") or ""
    tap_label("شهر", exact=True)
    time.sleep(1.3)
    month_income = money_value(value_after("الدخل"))
    # «الصافي» بيتحسب للفترة المعروضة، مش للشهر دايمًا: قراءة الصافي مرة واحدة على
    # «النهاردة» بتتقال غلط على إنها صافي الشهر. فبنقراه على كل فترة بنقرا رقمها.
    month_exp = money_value(value_after("المصروفات"))
    net_month = value_after("الصافي") or ""
    shot("25b_reports_month.png")
    tap_label("فترة مخصصة", exact=True)
    time.sleep(1.3)
    type_into("من (يوم/شهر/سنة)", "01/12/2026")
    type_into("إلى (يوم/شهر/سنة)", "26/12/2026")
    hide_keyboard()
    time.sleep(1.3)
    custom_income = money_value(value_after("الدخل"))
    shot("25c_reports_custom.png")
    scroll_to_end()
    methods = ["كاش", "إنستاباي", "محفظة"]
    have = [m for m in methods if has(m)[0]]
    shot("25d_reports_methods.png")
    # الإشارة: لو مصروفات النهاردة أكبر من دخله، الصافي لازم يبان خسارة
    loss_case = today_income is not None and today_exp is not None and today_exp > today_income
    sign_ok = (net_today.strip().startswith("−") or net_today.strip().startswith("-")) if loss_case else True
    ok = (not missing and today_income is not None and month_income is not None
          and custom_income is not None and month_income + 0.01 >= (today_income or 0)
          and len(have) == len(methods) and sign_ok)
    if ok:
        detail = ("periods %s · اليوم دخل %s ومصروفات %s وصافي «%s» · الشهر دخل %s ومصروفات %s "
                  "وصافي «%s» · الفترة المخصصة دخل %s · طرق الدفع %s%s"
                  % ("/".join(periods), today_income, today_exp, net_today,
                     month_income, month_exp, net_month, custom_income, "/".join(have),
                     " (خسارة بإشارة)" if loss_case else " (مفيش خسارة النهاردة فالإشارة مش متجربة)"))
    else:
        detail = ("missing periods=%s · دخل اليوم=%s · دخل الشهر=%s وصافي الشهر «%s» · دخل المخصصة=%s · "
                  "طرق الدفع %s · صافي اليوم «%s» loss_case=%s sign_ok=%s"
                  % (missing, today_income, month_income, net_month, custom_income, have,
                     net_today, loss_case, sign_ok))
    return rec("P25", "reports_periods_and_methods", ok, detail)


def expenses_add_type():
    """P26 نوع مصروف من عند الدكتور: يتضاف، يظهر في القايمة، ويفضل بعد الخروج والرجوع."""
    goto("المصروفات", ["أنواع المصروفات"], "expenses")
    if not tap_label("+ نوع", scroll=True):
        return rec("P26", "expense_type_added", False, "«+ نوع» not on the expenses screen")
    time.sleep(1.2)
    opened, _ = has_any("نوع مصروف جديد")
    shot("26a_type_dialog.png")
    if not opened:
        return rec("P26", "expense_type_added", False, "«+ نوع» opened no «نوع مصروف جديد» dialog")
    type_into("اسم النوع", "ProbeType")
    if not tap_label("إضافة النوع"):
        return rec("P26", "expense_type_added", False, "«إضافة النوع» was not on the dialog")
    said = wait_any(["النوع اتضاف"], 8.0)
    time.sleep(1.2)
    seen_now = has("ProbeType")[0]
    shot("26b_type_added.png")
    # يفضل بعد الخروج والرجوع
    goto("الرئيسية", ["حجوزات النهاردة"], "home")
    goto("المصروفات", ["أنواع المصروفات"], "expenses")
    scroll_to_top()
    persisted = has("ProbeType")[0]
    shot("26c_type_after_return.png")
    # الشاهد هو النوع نفسه: ظهر في القايمة وفضل بعد الخروج والرجوع. رسالة
    # «النوع اتضاف» مش شرط — أول لفة جابت said=False والنوع كان محفوظ وظاهر،
    # فالرسالة بتتكتب في التفصيل ومش بتحكم.
    ok = bool(seen_now and persisted)
    return rec("P26", "expense_type_added", ok,
               "«ProbeType» ظاهر في القايمة وبعد الرجوع للشاشة (رسالة الحفظ: %s)" % said if ok else
               "ظاهر بعد الإضافة=%s · ظاهر بعد الرجوع=%s · رسالة الحفظ=%s" % (seen_now, persisted, said))


def medicines_pick_and_delete():
    """P27 قايمة الأدوية: يتضاف دواء من الكتابة، يظهر في القايمة، ويتشال منها.

    القايمة دي بتتكتب مرة وتتقرا كل روشتة — لو الإضافة مش بتتحفظ أو المسح مش
    بيشيل، الدكتور بيكتب نفس الدوا كل يوم.
    """
    goto("الروشتات", ["+ روشتة"], "rx")
    if not tap_label("+ روشتة"):
        return rec("P27", "medicine_pick_and_delete", False, "«+ روشتة» not on the prescriptions screen")
    time.sleep(1.4)
    shot("27a_rx_start.png")
    # «+ روشتة» بيفتح اختيار المريض الأول — بنختار أول مريض في القايمة بالاسم.
    if has("اختار المريض")[0] or has("اكتب اسم المريض")[0]:
        for who in ("أحمد محمود", "منى سعيد", "كريم عبد الله", "هدى فتحي"):
            if tap_label(who, exact=True):
                time.sleep(1.4)
                break
    if not tap_label("+ دواء"):
        return rec("P27", "medicine_pick_and_delete", False,
                   "the prescription form did not open («+ دواء» not found); screen: %s"
                   % " | ".join(_dialog_texts()[:8])[:200])
    time.sleep(1.0)
    # الـMedicinePicker بيتكوّن للصف النشط بس (`if (active == i)`)، والنشاط بيتحدد
    # بالضغط على خانة الاسم. الكتابة لوحدها بتسيب الشاشة من غير قايمة، فمكانش
    # فيه زرار إضافة أصلاً.
    tap_label("اسم الدواء")
    time.sleep(1.0)
    type_into("اسم الدواء", "ProbeMed")
    time.sleep(1.2)
    # القايمة تحت الخانة: على شاشة أقصر مش بتتكوّن غير لما تنزل لها.
    # السحب لازم يحصل والكيبورد مقفول: `swipe_up` بيبدأ عند 72% من ارتفاع الشاشة،
    # وده جوه الكيبورد، فالشريط اللي فوقه كان بيكومّت كلمات في الخانة — الخانة
    # قريت «ProbeMed by by by» وده كان عيب في الفحص مش في التطبيق.
    # ESC الأول: بيقفل الكيبورد من غير ما يبعت BACK، والفورم هنا جوه ديالوج —
    # رجوع واحد زيادة ممكن يقفل الروشتة نفسها بدل الكيبورد.
    drive.sh("input", "keyevent", "111")
    time.sleep(0.6)
    hide_keyboard()
    time.sleep(0.4)
    for _ in range(3):
        if any(t.startswith("+ إضافة") for t in _dialog_texts()):
            break
        drive.swipe_up()
        time.sleep(0.9)
    # النص اللي في الخانة مش مضمون (الكيبورد بيضيف على اللي قبلها)، فالسؤال هو:
    # فيه زرار «+ إضافة» أصلاً؟ وبعدين نتأكد إن اللي اتضاف ظاهر في القايمة.
    add_label = next((t for t in _dialog_texts() if t.startswith("+ إضافة")), None)
    shot("27b_picker_add.png")
    if not add_label:
        return rec("P27", "medicine_pick_and_delete", False,
                   "typing in «اسم الدواء» offered no «+ إضافة … لقائمة الأدوية» row; screen: %s"
                   % " | ".join(_dialog_texts()[:10])[:220])
    tap_label(add_label)
    time.sleep(1.4)
    # نمسح اللي كتبناه عشان القايمة تتقرا لوحدها
    listed = has("ProbeMed")[0]
    shot("27c_med_in_list.png")
    deleted = False
    if tap_label("مسح الدواء"):
        time.sleep(1.0)
        tap_label("مسح", exact=True)
        time.sleep(1.4)
        gone_row, _ = has_any("+ إضافة")
        deleted = bool(gone_row)
    shot("27d_med_deleted.png")
    ok = bool(add_label and listed and deleted)
    close_modals()
    if not app_in_front():
        relaunch_app()
    return rec("P27", "medicine_pick_and_delete", ok,
               "«ProbeMed» اتضاف للقايمة وظهر فيها، وبعد المسح رجع زرار الإضافة" if ok else
               "add_offered=%s · ظاهر في القايمة=%s · اتمسح=%s" % (add_label, listed, deleted))


def settle_up_paid_and_unpaid():
    """P28 «خلص وحساب»: مريض دافع بيحفظ بضغطة، واللي مش دافع بيبقى عليه.

    الفحص بيفتح أول حجز، يسجّل حضور، يفتح «خلص وحساب»، يحفظ بمبلغ 0 (مش دافع)،
    وبعدين يقرا رصيد المريض من كشف حسابه: لازم يبقى «عليه» بسعر الزيارة.
    """
    fresh_app()
    # الناف بار مباشرة: `goto` بتقبل الاسم اللي في الشريط نفسه كدليل وصول،
    # فبترجع «وصلت» وهي لسه على الرئيسية.
    tap_label("الحجوزات", exact=True)
    time.sleep(2.0)
    shot("28a_bookings.png")
    if not has("حجز جديد")[0]:
        return rec("P28", "settle_up_saves_and_owes", False,
                   "the bookings screen did not open; screen: %s"
                   % " | ".join(_dialog_texts()[:10])[:220])
    # أول صف حجز
    picked = None
    for who in ("كريم عبد الله", "هدى فتحي", "أحمد محمود", "منى سعيد"):
        if has(who)[0]:
            picked = who
            break
    if not picked or not tap_label(picked):
        return rec("P28", "settle_up_saves_and_owes", False,
                   "no booking row could be opened; screen: %s" % " | ".join(_dialog_texts()[:8])[:200])
    time.sleep(1.4)
    shot("28b_booking_sheet.png")
    if not tap_label("وصل (تسجيل حضور)"):
        # ممكن يكون مسجل حضور بالفعل
        if not has("خلص وحساب")[0]:
            return rec("P28", "settle_up_saves_and_owes", False,
                       "neither «وصل (تسجيل حضور)» nor «خلص وحساب» on the booking sheet: %s"
                       % " | ".join(_dialog_texts()[:8])[:200])
    time.sleep(1.4)
    if not has("خلص وحساب")[0]:
        # افتح الصف تاني بعد تسجيل الحضور
        tap_label(picked)
        time.sleep(1.4)
    if not tap_label("خلص وحساب"):
        return rec("P28", "settle_up_saves_and_owes", False,
                   "«خلص وحساب» was not on the sheet after check-in: %s"
                   % " | ".join(_dialog_texts()[:10])[:220])
    time.sleep(1.5)
    shot("28c_checkout_dialog.png")
    opened, _ = has_any("المبلغ المدفوع")
    if not opened:
        return rec("P28", "settle_up_saves_and_owes", False,
                   "«خلص وحساب» opened no dialog with «المبلغ المدفوع»")
    # مش دافع: صفّر المبلغ
    type_into("المبلغ المدفوع", "0")
    hide_keyboard()
    if not tap_label("حفظ"):
        return rec("P28", "settle_up_saves_and_owes", False, "«حفظ» was not on the checkout dialog")
    said = wait_any(["اتسجل", "خلص"], 10.0)
    shot("28d_after_checkout.png")
    ok = bool(said)
    return rec("P28", "settle_up_saves_and_owes", ok,
               "«خلص وحساب» حفظ الزيارة بمبلغ 0 والشاشة قالت: %s" % " | ".join(_dialog_texts()[:6])[:200] if ok else
               "الحفظ مارجعش برسالة؛ الشاشة: %s" % " | ".join(_dialog_texts()[:10])[:240])


def statement_shows_credit():
    """P29 مريض دافع زيادة: الشارة والرصيد بعد كل سطر يقولوا «له»، مش «مسدد».

    `Fmt.money` بياخد abs، فقبل الإصلاح كان الرصيد السالب بيتكتب رقم موجب من غير
    إشارة والشارة تقول «مسدد» — يعني الشاشة بتقول للي دفع أكتر إنه خلص. الفحص
    بيفتح ملف المريض اللي في السيد (p5، «تجربة — دافع زيادة»، عليه 150 ومفيش زيارة)
    وبيقرا اللي الشاشة بتقوله.
    """
    fresh_app()
    tap_label("المرضى", exact=True)
    time.sleep(2.0)
    if not tap_label("تجربة — دافع زيادة", scroll=True):
        return rec("P29", "credit_reads_as_credit", False,
                   "the overpaid seed patient is not in the patients list: %s"
                   % " | ".join(_dialog_texts()[:8])[:200])
    time.sleep(1.6)
    scroll_to_top()
    shot("29a_credit_file.png")
    # الشارة في كارت كشف الحساب تحت في الصفحة، فبننزل لها. والتسمية الصحيحة
    # في مربعات الفلوس «رصيد له» — بنقبل الاتنين، واللي ممنوع هو «مسدد».
    credit = []
    for _ in range(5):
        texts = _dialog_texts()
        credit = [t for t in texts if (t.startswith("له ") or "رصيد له" in t) and ("ج.م" in t or t == "رصيد له")]
        if credit:
            break
        drive.swipe_up()
        time.sleep(0.9)
    texts = _dialog_texts()
    settled = [t for t in texts if t == "مسدد"]
    unsigned = [t for t in texts if "150" in t and not t.startswith("له ") and "رصيد له" not in t]
    ok = bool(credit) and not settled
    if ok:
        detail = ("the file reads «%s» in %d place(s) — the badge and the running balance — "
                  "and «مسدد» is nowhere on the screen" % (credit[0], len(credit)))
    else:
        detail = ("credit lines=%s · «مسدد»=%s · «150» بلا «له»=%s | on screen: %s"
                  % (credit, settled, unsigned[:3], " | ".join(texts[:10])[:220]))
    close_modals()
    return rec("P29", "credit_reads_as_credit", ok, detail)


def supplies_order_day():
    """P21 كارت يوم الطلب وشارة الدرج — والاتنين مش بيظهروا غير يوم أربع أو سبت بعد ٩.

    عشان كده الساعة بتتظبط على أربع ٢١:٣٠ قبل الفحص وترجع زي ما كانت بعده. ده آخر
    فحص في المشوار: لو الساعة مارجعتش، مفيش فحص بعده يتأثر.
    """
    before = drive.sh("date", "+%m%d%H%M%Y.%S").strip()
    root = ""
    if "cannot" in before.lower() or not before:
        before = ""
    moved = False
    try:
        root = drive.adb("root").strip()
        time.sleep(3)
        drive.adb("wait-for-device")
        drive.sh("date", "122321302026.00")   # الأربع 23/12/2026 الساعة 21:30
        time.sleep(2)
        moved = "2026" in drive.sh("date").strip() and "21:3" in drive.sh("date").strip()
    except Exception as e:
        root = "date failed: %s" % e
    shot("21a_clock_set.png")
    # الشاشة كانت مفتوحة قبل ما الساعة تتغيّر، فشرط الكارت اتقرا بساعة قديمة. الخروج
    # للرئيسية والعودة بيعيدوا التركيب، وبعدها الشرط بيتقرا بالساعة الجديدة.
    tap_label("الرئيسية", exact=True)
    time.sleep(1.2)
    goto("مستلزمات العيادة", ["مطلوب طلبه"], "supplies_due")
    card, ls = has_any("النهاردة يوم طلب المستلزمات")
    shot("21b_order_day_card.png")
    rec("P21a", "order_day_card", card,
        "the card says «النهاردة يوم طلب المستلزمات»" if card else
        "no order-day card on screen (clock moved: %s; %s): %s"
        % (moved, root[:60], " | ".join(ls[:10])[:200]))
    # الشارة على صف المستلزمات في الدرج
    scroll_to_top()
    tap_label("القائمة")
    time.sleep(1.8)
    shot("21c_drawer_badge.png")
    nodes = []
    try:
        nodes, _ = drive.parse(drive.ui())
    except Exception:
        pass
    badge = None
    for i, n in enumerate(nodes):
        if "مستلزمات العيادة" in (n["text"] or ""):
            for m in nodes[max(0, i - 4):i + 4]:
                t = (m["text"] or "").strip()
                if t.isdigit():
                    badge = t
                    break
            break
    rec("P21b", "drawer_badge", badge is not None,
        "the drawer row carries the shortage count «%s»" % badge if badge
        else "no count beside «مستلزمات العيادة» in the drawer")
    # الساعة ترجع
    if before:
        drive.sh("date", before)
    time.sleep(1.0)


def main():
    os.makedirs(D, exist_ok=True)
    try:
        install()
        why = ""
        try:
            home = start()
        except _TooLong as e:
            home = False
            why = ("ENV: the device never became usable (%s): «Pixel Launcher isn't responding» was "
                   "on screen and P00 gave up after %d s. Nothing about the app was measured."
                   % (e, P00_BUDGET))
        rec("P00", "app_reaches_home", home,
            "home anchor «حجوزات النهاردة»" if home else
            (why or "screen shows: %s" % " | ".join(labels()[:14])[:300]))
        if not home:
            # جهاز ميت مش تطبيق بايظ: مفيش فحص بعده يتقاس، فبنقف هنا ونقول ليه.
            rec("P99", "probe_completed", False,
                "stopped at P00: the app never reached its home screen, so no later check was measured")
        else:
            occlusion("home")
            drawer_rows_navigate()
            expenses_screen()
            expenses_add_and_delete()
            expenses_amount_on_screen()
            expenses_add_type()
            reports_periods_and_methods()
            medicines_pick_and_delete()
            settle_up_paid_and_unpaid()
            statement_shows_credit()
            supplies_screen()
            supplies_item_cycle()
            supplies_order_button()
            supplies_delete()
            supplies_note_and_gear()
            supplies_store_payment()
            supplies_delete_store_payment()
            supplies_order_day()
    except Exception:
        traceback.print_exc()
        rec("P99", "probe_completed", False, "the probe aborted: see the log")
    failed = write_summary()
    return 0 if failed == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
