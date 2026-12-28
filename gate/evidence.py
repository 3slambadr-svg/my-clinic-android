#!/usr/bin/env python3
"""Evidence shots for three claims that were built but never seen on a device.

  A. the notification's large icon draws the black plate and the gold tooth
  B. the bell badge prints the real number instead of «9+»
  C. the app reads the network state instead of claiming it is connected

Everything here is taken from the device: the screenshot at the moment of the
claim, the accessibility tree beside it, and the app's own stored state where it
can be read. Nothing is asserted that a picture does not show; the pictures and
the texts are written to results/evidence and the reader looks at them.

Exit code 0 only if all three produced a frame. A frame that does not show the
thing is not a pass — that is the reader's call, not this script's.
"""
import json
import os
import re
import sys
import time

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import drive  # noqa: E402  one driver for the whole repo

OUT = os.environ.get("EVIDENCE_OUT") or os.path.join(drive.ROOT, "results", "evidence")
os.makedirs(OUT, exist_ok=True)

PKG = os.environ.get("GATE_PKG") or drive.PKG
LOG = []
FAILED = []


def say(s):
    print("EVIDENCE|%s" % s, flush=True)
    LOG.append(s)


def snap(name):
    p = os.path.join(OUT, name)
    ok = drive.shot(p)
    size = os.path.getsize(p) if os.path.exists(p) else 0
    say("shot %s %s bytes=%d" % (name, "ok" if ok else "FAILED", size))
    if not ok:
        FAILED.append(name)
        return None
    return p


def texts():
    return drive.texts(drive.ui())


def dump(name):
    t = texts()
    say("%s texts: %s" % (name, " | ".join(t)[:500]))
    try:
        with open(os.path.join(OUT, name + "-texts.txt"), "w", encoding="utf-8") as f:
            f.write("\n".join(t))
    except OSError:
        pass
    return t


def tap_label(label, field="any", why=""):
    hits = drive.tappable(drive.find(drive.ui(), label, field))
    if not hits:
        say("MISS label «%s» on screen: %s" % (label, " | ".join(texts())[:300]))
        return False
    drive.tap_center(hits[0]["bounds"], why or label)
    time.sleep(1.0)
    return True


def unread_from_prefs():
    """The bell's number comes from AlertLog (prefs clinic_alerts, key list).

    Read straight off the device so the badge on the screenshot can be compared
    with the number the app itself stored, instead of trusting the picture alone.
    """
    raw = drive.dev_sh("run-as %s cat shared_prefs/clinic_alerts.xml" % PKG) or ""
    try:
        with open(os.path.join(OUT, "clinic_alerts.xml"), "w", encoding="utf-8") as f:
            f.write(raw)
    except OSError:
        pass
    total = len(re.findall(r"&quot;id&quot;", raw))
    unread = len(re.findall(r"&quot;read&quot;:false", raw))
    return total, unread


def digit_nodes():
    """Every number on the screen with where it sits, plus where the bell sits.

    The badge is a number drawn inside the bell button. This does not decide
    which number is the badge — it prints the candidates and their positions so
    the screenshot and the tree can be read together.
    """
    xml = drive.ui()
    nodes, _ = drive.parse(xml)
    bell = [n for n in nodes if "الإشعارات" in (n["content-desc"] or "")]
    bell_bounds = bell[0]["bounds"] if bell else None
    nums = []
    for n in nodes:
        t = (n["text"] or "").strip()
        if t and re.fullmatch(r"\d+", t):
            nums.append({"text": t, "bounds": n["bounds"]})
    say("badge candidates bell=%s numbers=%s" % (bell_bounds, json.dumps(nums, ensure_ascii=False)))
    return bell_bounds, nums


def notification_dumpsys():
    d = drive.dev_sh("dumpsys notification --noredact | grep -c 'NotificationRecord'") or ""
    say("dumpsys notification records=%s" % d.strip()[:80])
    return d


def active_network():
    d = drive.dev_sh(
        "dumpsys connectivity | grep -E 'Active default network|NetworkAgentInfo' | head -4") or ""
    say("connectivity: %s" % " / ".join(x.strip() for x in d.splitlines() if x.strip())[:400])
    return d


def banner_present(t=None):
    t = t if t is not None else texts()
    hit = [x for x in t if "مفيش نت" in x]
    return hit


def main():
    say("device=%s pkg=%s" % (drive.dev_sh("getprop ro.build.version.sdk").strip(), PKG))
    drive.dismiss_system_dialogs()
    drive.grant_runtime_permissions()
    home = drive.ensure_home()
    say("home reached=%s" % home)
    dump("00-home")
    snap("00-home.png")

    # ---------------------------------------------------------------- A + B
    # «جرّب إشعار» on the notifications page posts through the real builder
    # (AlertLog.postTest -> NotificationCompat with NotificationCenter.largeIconBitmap),
    # and each one lands in AlertLog, which is the bell's only source.
    say("--- A/B: notifications")
    opened = tap_label("الإشعارات", field="contentDesc", why="bell in the header")
    if not opened:
        # the drawer row says the same word
        tap_label("القائمة", why="drawer")
        opened = tap_label("الإشعارات")
    time.sleep(1.5)
    dump("01-notifications-page")
    snap("01-notifications-page.png")

    before_total, before_unread = unread_from_prefs()
    say("before: alerts=%d unread=%d" % (before_total, before_unread))

    # «جرّب إشعار» sits inside the status card, which is folded away by default:
    # the page shows a toggle «حالة الإشعارات والإعدادات ‹» and the card only
    # exists once it is pressed.
    for label in ("حالة الإشعارات والإعدادات", "إخفاء حالة الإشعارات"):
        hits = drive.tappable(drive.find(drive.ui(), label))
        # the toggle carries «‹»; the card's own section title does not — tap the toggle
        hits = [h for h in hits if "‹" in h.get("label", "")] or hits
        if hits:
            drive.tap_center(hits[0]["bounds"], label)
            say("tapped «%s» to open the status card" % label)
            time.sleep(1.2)
            break
    dump("01b-status-card")
    snap("01b-status-card.png")

    def post_one():
        """«جرّب إشعار» can sit below the fold — scroll to it, then tap it."""
        hits, swipes = drive.find_scroll("جرّب إشعار", max_swipes=4)
        hits = drive.tappable(hits)
        if not hits:
            say("MISS «جرّب إشعار» after %d swipes: %s" % (swipes, " | ".join(texts())[:300]))
            return False
        drive.tap_center(hits[0]["bounds"], "جرّب إشعار")
        time.sleep(0.6)
        return True

    posted = 0
    for i in range(15):
        if not post_one():
            break
        posted += 1
        time.sleep(0.4)
    time.sleep(1.0)
    total, unread = unread_from_prefs()
    say("posted=%d alerts=%d unread=%d" % (posted, total, unread))
    dump("02-notifications-after-posting")
    snap("02-notifications-after-posting.png")

    # back to the header, where the bell and its number are
    try:
        drive.go_tab("الرئيسية")
    except Exception as e:
        say("go_tab failed (%s), falling back to BACK" % e)
        drive.sh("input", "keyevent", "KEYCODE_BACK")
    time.sleep(1.5)
    if not any("حجوزات النهاردة" in x for x in texts()):
        drive.sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(1.5)
    t = dump("03-home-with-badge")
    snap("03-home-with-badge.png")
    bell_bounds, nums = digit_nodes()
    snap("03b-header-closeup.png")

    # the shade: the large icon is what the notification card shows on its right
    drive.sh("cmd", "statusbar", "expand-notifications")
    time.sleep(2.5)
    notification_dumpsys()
    appnots = drive.dev_sh(
        "dumpsys notification --noredact | grep -c 'pkg=com.drbadr.myclinic.demo'") or ""
    say("app notifications in the shade=%s" % appnots.strip()[:40])
    snap("04-shade-large-icon.png")
    drive.sh("cmd", "statusbar", "collapse")
    time.sleep(1.0)

    # ---------------------------------------------------------------- C
    # The claim is that the app reads the network instead of asserting it is
    # connected. The screen that carries that state on this build is the thin
    # banner under the header, driven by NetWatch through AppState.offline.
    say("--- C: network state")
    snap("05-network-on-before.png")
    on_before = banner_present()
    say("banner before disabling: %s" % (on_before or "none"))

    drive.dev_sh("svc wifi disable")
    drive.dev_sh("svc data disable")
    time.sleep(8)
    active_network()
    t_off = dump("06-network-off")
    snap("06-network-off.png")
    banner = banner_present(t_off)
    say("banner with network off: %s" % (banner or "none"))
    if not banner:
        say("no banner after radios off — trying airplane mode")
        drive.dev_sh("cmd connectivity airplane-mode enable")
        time.sleep(8)
        active_network()
        t_off2 = dump("06b-network-off-airplane")
        snap("06b-network-off-airplane.png")
        banner = banner_present(t_off2)
        say("banner with airplane mode: %s" % (banner or "none"))

    drive.dev_sh("cmd connectivity airplane-mode disable")
    drive.dev_sh("svc wifi enable")
    drive.dev_sh("svc data enable")
    back = False
    for i in range(12):
        time.sleep(3)
        t_on = texts()
        if not banner_present(t_on):
            back = True
            break
    active_network()
    dump("07-network-back-on")
    snap("07-network-back-on.png")
    say("banner gone after the network returned: %s" % back)

    # ---------------------------------------------------------------- report
    lines = ["# Evidence — three claims on the device", ""]
    lines += ["- %s" % x for x in LOG]
    lines += ["", "## Frames", ""]
    for f in sorted(os.listdir(OUT)):
        if f.endswith(".png"):
            lines.append("- %s" % f)
    if FAILED:
        lines += ["", "## Frames that failed to capture", ""]
        lines += ["- %s" % x for x in FAILED]
    with open(os.path.join(OUT, "report.md"), "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")
    with open(os.path.join(OUT, "facts.json"), "w", encoding="utf-8") as f:
        json.dump({"unread": unread, "alerts": total, "posted": posted,
                   "bell_bounds": bell_bounds, "numbers": nums,
                   "banner_off": banner, "banner_gone_after": back,
                   "log": LOG}, f, ensure_ascii=False, indent=1)
    say("done failed_frames=%s" % (FAILED or "none"))
    return 1 if FAILED else 0


if __name__ == "__main__":
    sys.exit(main())
