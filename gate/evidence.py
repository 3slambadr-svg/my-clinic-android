#!/usr/bin/env python3
"""Evidence shots for three claims that were built but never seen on a device.

  A. the notification's large icon draws the black plate and the gold tooth
  B. the bell badge prints the real number instead of «9+»
  C. the app reads the network state instead of claiming it is connected

Everything here is taken from the device: the screenshot at the moment of the
claim, the accessibility tree beside it, and the app's own stored state where it
can be read. The frames and the texts go to results/evidence; the reader looks
at them.

Two rules learned on run 52399683515, where a starving emulator ate the whole
job: every phase runs under one deadline and a watchdog writes what it has
before the job is killed, and a control is located once and then pressed at its
own coordinates instead of dumping the tree for every press.

Exit code 0 only if all three produced a frame. A frame that does not show the
thing is not a pass — that is the reader's call, not this script's.
"""
import json
import os
import re
import sys
import threading
import time

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import drive  # noqa: E402  one driver for the whole repo

OUT = os.environ.get("EVIDENCE_OUT") or os.path.join(drive.ROOT, "results", "evidence")
os.makedirs(OUT, exist_ok=True)

PKG = os.environ.get("GATE_PKG") or drive.PKG
BUDGET = int(os.environ.get("EVIDENCE_BUDGET_SECONDS") or 1500)
T0 = time.time()
LOG = []
FAILED = []
FACTS = {}


def say(s):
    print("EVIDENCE|%s" % s, flush=True)
    LOG.append(s)


def left():
    return BUDGET - (time.time() - T0)


def write_out(final=False):
    try:
        with open(os.path.join(OUT, "report.md"), "w", encoding="utf-8") as f:
            f.write("# Evidence — three claims on the device\n\n")
            f.write("- device API %s, package %s\n" % (FACTS.get("api", "?"), PKG))
            f.write("- finished: %s\n" % ("yes" if final else "NO — the watchdog wrote this"))
            f.write("\n" + "\n".join("- %s" % x for x in LOG) + "\n")
            pngs = sorted(f for f in os.listdir(OUT) if f.endswith(".png"))
            f.write("\n## Frames\n\n" + "\n".join("- %s" % p for p in pngs) + "\n")
            if FAILED:
                f.write("\n## Frames that failed to capture\n\n" +
                        "\n".join("- %s" % p for p in FAILED) + "\n")
        with open(os.path.join(OUT, "facts.json"), "w", encoding="utf-8") as f:
            json.dump(dict(FACTS, log=LOG, failed=FAILED), f, ensure_ascii=False, indent=1)
    except Exception as e:
        print("EVIDENCE|could not write the report: %s" % e, flush=True)


def watchdog():
    def stop():
        say("WATCHDOG: %.0fs budget spent — writing what exists and stopping" % BUDGET)
        write_out(final=False)
        os._exit(9)
    t = threading.Timer(BUDGET, stop)
    t.daemon = True
    t.start()
    return t


def snap(name):
    p = os.path.join(OUT, name)
    ok = drive.shot(p)
    size = os.path.getsize(p) if os.path.exists(p) else 0
    say("shot %s %s bytes=%d (t=%.0fs)" % (name, "ok" if ok else "FAILED", size, time.time() - T0))
    if not ok:
        FAILED.append(name)
        return None
    return p


def texts():
    return drive.texts(drive.ui())


def dump(name):
    t = texts()
    say("%s texts: %s" % (name, " | ".join(t)[:400]))
    try:
        with open(os.path.join(OUT, name + "-texts.txt"), "w", encoding="utf-8") as f:
            f.write("\n".join(t))
    except OSError:
        pass
    return t


def clear_anr():
    """A launcher ANR dialog is the device, not the app. Press «Wait» and go on."""
    for _ in range(3):
        t = texts()
        if not any(any(w in x for w in drive.ANR_WORDS) for x in t):
            return True
        say("ANR dialog: %s" % " | ".join(t[:3]))
        hits = drive.tappable(drive.find(drive.ui(), "Wait")) or \
            drive.tappable(drive.find(drive.ui(), "انتظار"))
        if hits:
            drive.tap_center(hits[0]["bounds"], "Wait")
        else:
            drive.sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(2.0)
    return False


def open_app(anchor):
    """Straight to the app, with a short budget — ensure_home has no deadline and
    on a starving emulator it waited 26 minutes for a launcher that never came up."""
    drive.sh("input", "keyevent", "KEYCODE_WAKEUP")
    drive.dev_sh("wm dismiss-keyguard")
    out = drive.sh("cmd", "package", "resolve-activity", "--brief", "-a",
                   "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", PKG)
    comp = [l.strip() for l in (out or "").splitlines() if "/" in l]
    drive.sh("am", "force-stop", PKG)
    time.sleep(1.0)
    if comp:
        drive.sh("am", "start", "-n", comp[-1])
    else:
        drive.sh("monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    end = time.time() + 120
    while time.time() < end:
        t = texts()
        if any(anchor in x for x in t):
            return True
        if any(any(m in x for m in drive.SIGNIN_MARKERS) for x in t):
            say("sign-in screen — typing the demo password")
            try:
                drive.sign_in_if_needed()
            except Exception as e:
                say("sign-in failed: %s" % e)
        clear_anr()
        time.sleep(2.0)
    return False


def tap_once(label, field="any", scroll=False, exact=False):
    """Find a control once and press it. Returns the point it was pressed at.

    exact=True keeps only the node whose own label IS this label. «جرّب إشعار»
    also appears inside a hint sentence (««جرّب إشعار» بيطلع إشعار…»), and run
    52397120315's successor pressed that sentence twelve times: the button never
    moved and the log said posted=12 with alerts=0.
    """
    if scroll:
        hits, swipes = drive.find_scroll(label, field=field, max_swipes=3)
        say("find_scroll «%s» swipes=%d hits=%d" % (label, swipes, len(hits)))
    else:
        hits = drive.find(drive.ui(), label, field=field)
    hits = drive.tappable(hits)
    if exact:
        want = drive._norm_label(label)
        same = [h for h in hits if drive._norm_label(h.get("label", "")) == want]
        say("exact «%s»: %d of %d hits match exactly" % (label, len(same), len(hits)))
        if same:
            hits = same
    if not hits:
        say("MISS «%s» on screen: %s" % (label, " | ".join(texts())[:300]))
        return None
    c = hits[0]["tap"]
    drive.tap_center(hits[0]["bounds"], label)
    time.sleep(1.2)
    return tuple(c)


def press_at(pt, times=1, gap=0.45, why=""):
    for _ in range(times):
        drive.tap(pt[0], pt[1], why)
        time.sleep(gap)


def button_point(label, min_gap=140, max_swipes=4):
    """The button's own centre, only once it sits clear of the bottom bar band.

    `center()` in the driver deliberately taps the bar when a node starts inside the
    bar's band — that is the C17 fix, and it is right for a nav item. This button is
    not a nav item: on run 52420086546 the status card had scrolled it to y=2034,
    inside the band 1988..2274, so every press landed on the nav bar instead of the
    button (posted=2, alerts=1, and the second press left the app). So the card is
    scrolled until the control is clear of the band, and then the point is pressed
    directly.
    """
    drive.visible_rect()   # fills _VISIBLE with the real window and the bar band
    bar_top = drive._VISIBLE.get("bar_top")
    want = drive._norm_label(label)
    for i in range(max_swipes + 1):
        nodes, _ = drive.parse(drive.ui())
        for n in nodes:
            if drive._norm_label(n["text"] or "") != want:
                continue
            nums = re.findall(r"-?\d+", n["bounds"] or "")
            if len(nums) != 4:
                continue
            x1, y1, x2, y2 = (int(v) for v in nums)
            gx, gy = (x1 + x2) // 2, (y1 + y2) // 2
            if bar_top is None or gy < bar_top - min_gap:
                return (gx, gy), n["bounds"], i
            say("«%s» sits at y=%d inside the bar band (%s..) — scrolling it clear"
                % (label, gy, bar_top))
        drive.swipe_up()
        time.sleep(0.9)
    return None, None, max_swipes


def start_live_service():
    """Start the live service the way the app would, and see what its line says.

    The demo build never starts it itself: `ClinicLiveService.start()` returns early
    when `BuildConfig.DEMO_MODE` (ClinicLiveService.kt). The component is therefore
    started as the app's own uid through `run-as`, which runs the real
    `onStartCommand` → `build()` → `line(this)` path. Who starts it is the
    instrument; what the bar says is the app's own reading of the network.
    """
    comp = "%s/com.drbadr.myclinic.core.ClinicLiveService" % PKG
    drive.sh("logcat", "-c")
    for verb in ("start-foreground-service", "startservice"):
        out = drive.dev_sh("run-as %s am %s -n %s" % (PKG, verb, comp)) or ""
        out = " ".join(out.split())[:180]
        say("run-as %s -> %s" % (verb, out or "(no output)"))
        time.sleep(2.5)
        n = drive.dev_sh("dumpsys notification --noredact | grep -c 'pkg=%s'" % PKG) or "0"
        say("after run-as %s: %s app notification line(s)" % (verb, n.strip()))
        if n.strip() not in ("", "0"):
            return "run-as " + verb
    # as the shell uid: this is expected to be refused (the service is not exported),
    # and the refusal is worth having in the log as the reason the trick above exists
    out = drive.dev_sh("am start-foreground-service -n %s" % comp) or ""
    say("shell start-foreground-service -> %s" % " ".join(out.split())[:200])
    log = drive.dev_sh("logcat -d | grep -iE 'ClinicLiveService|ForegroundService|SecurityException|FATAL EXCEPTION|AndroidRuntime' | tail -12") or ""
    for line in log.splitlines():
        say("logcat: %s" % line.strip()[:200])
    return None


def shade_line():
    """What the shade says, read from the accessibility tree (SystemUI is in it)."""
    drive.sh("cmd", "statusbar", "expand-notifications")
    time.sleep(2.5)
    t = texts()
    say("shade texts: %s" % " | ".join(t)[:400])
    return t


def _grab():
    """One raw frame from the device, header stripped. No PIL on a runner: the
    pixels are compared as bytes."""
    data = drive.adb_bytes("exec-out", "screencap")
    if len(data) < 16:
        return None
    w = int.from_bytes(data[0:4], "little")
    h = int.from_bytes(data[4:8], "little")
    if w <= 0 or h <= 0 or len(data) < 12 + w * h * 4:
        return None
    return (w, h, data[12:])


def _band_diff(ref, cur, y0, y1, step=12):
    """How much of a horizontal band changed, 0..1. The money tiles and the queue
    count live in this band; while the app is still starting it is blank."""
    if not ref or not cur:
        return 1.0
    w, h, a = ref
    w2, h2, b = cur
    if (w, h) != (w2, h2):
        return 1.0
    y1 = min(y1, h)
    same = 0
    total = 0
    for y in range(y0, y1, step):
        row = y * w * 4
        for x in range(0, w, step):
            i = row + x * 4
            total += 1
            if (abs(a[i] - b[i]) <= 12 and abs(a[i + 1] - b[i + 1]) <= 12
                    and abs(a[i + 2] - b[i + 2]) <= 12):
                same += 1
    return 1.0 - (same / float(total or 1))


def _save_ppm(frame, path, step=4):
    """A small P6 copy of one raw frame, so the start-up sequence can be looked at
    afterwards instead of only being compared against a reference. No PNG encoder on
    a bare runner; a PPM is three lines and PIL reads it."""
    w, h, px = frame
    ow, oh = w // step, h // step
    buf = bytearray(b"P6\n%d %d\n255\n" % (ow, oh))
    for y in range(0, oh * step, step):
        row = y * w * 4
        for x in range(0, ow * step, step):
            i = row + x * 4
            buf += bytes((px[i], px[i + 1], px[i + 2]))
    with open(path, "wb") as f:
        f.write(bytes(buf))


def unread_from_prefs():
    raw = drive.dev_sh("run-as %s cat shared_prefs/clinic_alerts.xml" % PKG) or ""
    try:
        with open(os.path.join(OUT, "clinic_alerts.xml"), "w", encoding="utf-8") as f:
            f.write(raw)
    except OSError:
        pass
    return len(re.findall(r"&quot;id&quot;", raw)), len(re.findall(r"&quot;read&quot;:false", raw))


def digit_nodes():
    xml = drive.ui()
    nodes, _ = drive.parse(xml)
    bell = [n for n in nodes if "الإشعارات" in (n["content-desc"] or "")]
    bell_bounds = bell[0]["bounds"] if bell else None
    nums = [{"text": (n["text"] or "").strip(), "bounds": n["bounds"]}
            for n in nodes if re.fullmatch(r"\d+", (n["text"] or "").strip())]
    say("bell=%s numbers=%s" % (bell_bounds, json.dumps(nums, ensure_ascii=False)))
    return bell_bounds, nums


def active_network():
    d = drive.dev_sh(
        "dumpsys connectivity | grep -E 'Active default network|NetworkAgentInfo' | head -3") or ""
    say("connectivity: %s" % " / ".join(x.strip() for x in d.splitlines() if x.strip())[:300])
    return d


def banner_present(t=None):
    t = t if t is not None else texts()
    return [x for x in t if "مفيش نت" in x]


def main():
    watchdog()
    FACTS["api"] = drive.dev_sh("getprop ro.build.version.sdk").strip()
    say("device=%s pkg=%s budget=%ds" % (FACTS["api"], PKG, BUDGET))
    drive.grant_runtime_permissions()
    clear_anr()
    home = open_app("حجوزات النهاردة")
    FACTS["home"] = home
    say("home reached=%s after %.0fs" % (home, time.time() - T0))
    dump("00-home")
    snap("00-home.png")

    # ---------------------------------------------------------------- A + B
    say("--- A/B: notifications (t=%.0fs left=%.0fs)" % (time.time() - T0, left()))
    tap_once("الإشعارات", field="contentDesc")     # the bell in the header
    time.sleep(1.0)
    dump("01-notifications-page")
    snap("01-notifications-page.png")

    # the status card is folded away behind a toggle; «جرّب إشعار» lives inside it
    for label in ("حالة الإشعارات والإعدادات", "إخفاء حالة الإشعارات"):
        hits = drive.tappable(drive.find(drive.ui(), label))
        hits = [h for h in hits if "‹" in h.get("label", "")] or hits
        if hits:
            drive.tap_center(hits[0]["bounds"], label)
            say("opened the status card with «%s»" % label)
            time.sleep(1.2)
            break
    dump("01b-status-card")
    snap("01b-status-card.png")

    before_total, before_unread = unread_from_prefs()
    say("before: alerts=%d unread=%d" % (before_total, before_unread))
    def press_until(target=12, max_presses=40):
        """Press «جرّب إشعار» until the app's own count passes nine.

        Each press is checked against the count the app itself stored, and the button
        is located again every time: the first press adds a note line that shifts the
        row, and the card can scroll the button into the bottom bar band, where a tap
        lands on the nav bar instead (run 52420086546).
        """
        presses = 0
        misses = 0
        while presses < max_presses:
            _, unread0 = unread_from_prefs()
            if unread0 >= target:
                return presses, unread0
            clear_anr()
            drive.dismiss_permission_card()
            pt, bounds, swipes = button_point("جرّب إشعار")
            if not pt:
                misses += 1
                say("press %d: «جرّب إشعار» not clear after %d swipes; screen: %s"
                    % (presses + 1, swipes, " | ".join(texts())[:200]))
                if misses >= 3:
                    return presses, unread0
                drive.sh("input", "keyevent", "KEYCODE_BACK")
                time.sleep(1.0)
                continue
            drive.tap(pt[0], pt[1], "جرّب إشعار")
            presses += 1
            moved = False
            for _ in range(5):
                time.sleep(0.8)
                _, unread1 = unread_from_prefs()
                if unread1 > unread0:
                    moved = True
                    break
            if not moved:
                say("press %d moved nothing (button at %s, bar_top=%s)"
                    % (presses, bounds, drive._VISIBLE.get("bar_top")))
        return presses, unread_from_prefs()[1]

    # one notification on its own first: a single card shows the large icon, while a
    # group of twelve shows a count chip and only the small icon (run 52509834486)
    posted1, _ = press_until(1, 3)
    if posted1:
        drive.sh("cmd", "statusbar", "expand-notifications")
        time.sleep(2.5)
        snap("04a-single-notification.png")
        drive.sh("cmd", "statusbar", "collapse")
        time.sleep(1.0)
    posted, unread = press_until(12, 40)
    FACTS["posted"] = posted
    time.sleep(1.0)
    total, unread = unread_from_prefs()
    FACTS.update({"alerts": total, "unread": unread, "posted": posted})
    say("posted=%d alerts=%d unread=%d" % (posted, total, unread))
    dump("02-notifications-after-posting")
    snap("02-notifications-after-posting.png")

    # back to the header, where the bell and its number are
    # **the shade first, before the restart.** `am force-stop` (inside open_app) cancels
    # the app's notifications, so a shade taken after the restart is empty — run
    # 52422273734 proved the badge with twelve alerts and had zero rows in the bar.
    drive.sh("cmd", "statusbar", "expand-notifications")
    time.sleep(2.5)
    appnots = drive.dev_sh(
        "dumpsys notification --noredact | grep -c 'pkg=com.drbadr.myclinic.demo'") or ""
    FACTS["app_notifications_in_shade"] = appnots.strip()
    say("app notifications in the shade=%s" % appnots.strip()[:40])
    snap("04-shade-large-icon.png")
    drive.sh("cmd", "statusbar", "collapse")
    time.sleep(1.0)

    open_app("حجوزات النهاردة")
    time.sleep(1.5)
    dump("03-home-with-badge")
    snap("03-home-with-badge.png")
    bell_bounds, nums = digit_nodes()
    FACTS.update({"bell_bounds": bell_bounds, "numbers": nums})


    # ---------------------------------------------------------------- F
    # «متصل» in the interface, with the network on: the live-service line.
    say("--- F: the live line (t=%.0fs left=%.0fs)" % (time.time() - T0, left()))
    started = start_live_service()
    FACTS["live_service_started_via"] = started
    t_shade = shade_line()
    FACTS["shade_online"] = [x for x in t_shade if "متصل" in x or "آخر مزامنة" in x]
    say("live line with the network on: %s" % (FACTS["shade_online"] or "not on screen"))
    snap("04b-live-line-online.png")
    drive.sh("cmd", "statusbar", "collapse")
    time.sleep(1.0)

    # ---------------------------------------------------------------- C
    # The claim is that the app asks the system instead of asserting it is connected.
    # The screen that carries that state on this build is the thin banner under the
    # header, driven by NetWatch through AppState.offline.
    #
    # Three frames, and the off one is made deterministic by restarting the app while
    # the radios are down: the first attempt caught the live listener flipping (run
    # 52397120311) and the second did not (run 52406908780), which is a race in the
    # instrument, not in the app. A restart asks the question again from the top.
    say("--- C: network state (t=%.0fs left=%.0fs)" % (time.time() - T0, left()))
    snap("05-network-on-before.png")
    FACTS["banner_on_before"] = banner_present()
    say("banner with the network on: %s" % (FACTS["banner_on_before"] or "none"))

    drive.dev_sh("svc wifi disable")
    drive.dev_sh("svc data disable")
    time.sleep(6)
    FACTS["connectivity_off"] = active_network()
    # the live line with the network off, read before the restart that stops the service
    if FACTS.get("live_service_started_via"):
        t_shade_off = shade_line()
        FACTS["shade_offline"] = [x for x in t_shade_off if "مفيش نت" in x or "آخر مزامنة" in x]
        say("live line with the network off: %s" % (FACTS["shade_offline"] or "not on screen"))
        snap("06c-live-line-offline.png")
        drive.sh("cmd", "statusbar", "collapse")
        time.sleep(1.0)

    open_app("حجوزات النهاردة")
    t_off = dump("06-network-off")
    snap("06-network-off.png")
    FACTS["banner_off"] = banner_present(t_off)
    say("banner with the network off: %s" % (FACTS["banner_off"] or "none"))
    if not FACTS["banner_off"]:
        say("no banner after radios off — trying airplane mode")
        drive.dev_sh("cmd connectivity airplane-mode enable")
        time.sleep(6)
        FACTS["connectivity_off"] = active_network()
        open_app("حجوزات النهاردة")
        t_off2 = dump("06b-network-off-airplane")
        snap("06b-network-off-airplane.png")
        FACTS["banner_off"] = banner_present(t_off2)
        say("banner with airplane mode: %s" % (FACTS["banner_off"] or "none"))

    drive.dev_sh("cmd connectivity airplane-mode disable")
    drive.dev_sh("svc wifi enable")
    drive.dev_sh("svc data enable")
    time.sleep(6)
    FACTS["connectivity_on"] = active_network()
    back = False
    for _ in range(10):
        if not banner_present(texts()):
            back = True
            break
        time.sleep(3)
    FACTS["banner_gone_live"] = back
    say("banner gone after the network returned (live, no restart): %s" % back)
    if not back:
        # the listener did not reach the screen in time; ask the same question the
        # restart asks, so the "on" frame is the app's own reading either way
        open_app("حجوزات النهاردة")
    dump("07-network-back-on")
    snap("07-network-back-on.png")


    # ---------------------------------------------------------------- D
    # A cold start of an app that has been used before, with the network ON:
    # how long until the numbers are actually on screen. Measured per trial.
    #
    # What this can and cannot say on this build: the demo variant is not signed
    # in and its data is DemoRepo's in-memory fixtures (App.kt:1059), so this is
    # the app's own start-up and draw cost — not the cloud read. The real build
    # reads FirestoreRepo behind a signed-in session, and that cannot be built in
    # CI without the Firebase secrets and an account.
    say("--- D: cold start with the network on (t=%.0fs left=%.0fs)" % (time.time() - T0, left()))
    out = drive.sh("cmd", "package", "resolve-activity", "--brief", "-a",
                   "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", PKG)
    comp = [l.strip() for l in (out or "").splitlines() if "/" in l]
    comp = comp[-1] if comp else ""
    FACTS["component"] = comp
    say("component=%s" % comp)

    # use it once first: open a patient from the list, come back, then kill it.
    use_once = tap_once("المرضى")
    if use_once:
        time.sleep(1.2)
        tap_once("أحمد محمود")
        time.sleep(1.2)
        drive.sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(0.8)
        drive.sh("input", "keyevent", "KEYCODE_BACK")
        time.sleep(0.8)
    dump("08-used-before")
    snap("08-used-before.png")

    # the reference: the home screen with its numbers, as it looks when the app is up
    if not any("حجوزات النهاردة" in x for x in texts()):
        open_app("حجوزات النهاردة")
        time.sleep(1.5)
    drive.visible_rect()
    band = (int(drive.screen_height() * 0.28), int(drive.screen_height() * 0.52))
    ref_frame = _grab()
    FACTS["reference_frame"] = bool(ref_frame)
    FACTS["band"] = band
    say("reference frame for the stopwatch: %s, band=%s" % ("captured" if ref_frame else "MISSING", band))

    trials = []
    for i in range(3):
        drive.sh("logcat", "-c")
        drive.sh("am", "force-stop", PKG)
        time.sleep(2.0)
        t0 = time.time()
        am = drive.sh("am", "start", "-W", "-n", comp) or ""
        total = re.search(r"TotalTime:\s*(\d+)", am)
        # this build does not keep a session: a cold start lands on the password
        # screen, so the two numbers that matter are "first frame" and "from the
        # moment the door opens to the dashboard with its numbers".
        at_signin = False
        for _ in range(8):
            tt = texts()
            if any(any(m in x for m in drive.SIGNIN_MARKERS) for x in tt) and any("دخول" in x for x in tt):
                at_signin = True
                break
            time.sleep(0.6)
        t_door = (time.time() - t0) * 1000.0
        say("trial %d: first frame %s ms · password screen at %.0f ms (at_signin=%s)"
            % (i + 1, total.group(1) if total else "?", t_door, at_signin))
        snaps = 0
        numbers_ms = None
        door_t = time.time()
        if at_signin:
            # type it the way the gate does, then start the stopwatch on Enter
            nodes, _ = drive.parse(drive.ui())
            edits = [n for n in nodes if "EditText" in n["class"]]
            if edits:
                c = drive.center(edits[-1]["bounds"])
                if c:
                    drive.tap(c[0], c[1], "password field")
                    time.sleep(0.6)
                    drive.sh("input", "text", drive.DEMO_PASSWORD)
                    time.sleep(0.4)
                    door_t = time.time()
                    drive.sh("input", "keyevent", "KEYCODE_ENTER")
            last_without = None
            grabs = 0
            while (time.time() - door_t) < 25.0:
                cur = _grab()
                grabs += 1
                now = (time.time() - door_t) * 1000.0
                if cur is not None and i == 0 and snaps < 8:
                    snaps += 1
                    _save_ppm(cur, os.path.join(OUT, "startup-t%d-%d-%dms.ppm" % (i + 1, snaps, int(now))))
                if cur is not None and ref_frame is not None:
                    d = _band_diff(ref_frame, cur, band[0], band[1])
                    if d < 0.02:
                        tt = texts()   # confirm with the tree, not the picture alone
                        if any("حجوزات النهاردة" in x for x in tt) and any("ج.م" in x for x in tt):
                            numbers_ms = now
                            break
                last_without = now
        disp = drive.dev_sh("logcat -d -s ActivityTaskManager:I") or ""
        shown = [l for l in disp.splitlines() if "Displayed" in l]
        trials.append({
            "trial": i + 1,
            "first_frame_ms": int(total.group(1)) if total else None,
            "password_screen_ms": int(t_door) if at_signin else None,
            "door_to_numbers_ms": int(numbers_ms) if numbers_ms else None,
            "displayed_log": (shown[-1].split("]", 1)[-1].strip()[:110] if shown else ""),
        })
        say("trial %d: first frame=%s ms · password screen=%s ms · dashboard with numbers %s ms after Enter"
            % (i + 1, trials[-1]["first_frame_ms"], trials[-1]["password_screen_ms"],
               trials[-1]["door_to_numbers_ms"]))
        snap("09-cold-start-%d.png" % (i + 1))
        dump("09-cold-start-%d" % (i + 1))
    FACTS["startup_trials"] = trials

    # ---------------------------------------------------------------- E
    # What the UI actually says about the connection on this build, with the
    # network on: the sync pill in Settings, and the header with no banner.
    say("--- E: the connection words on screen (t=%.0fs left=%.0fs)" % (time.time() - T0, left()))
    FACTS["banner_with_network_on"] = banner_present()
    snap("10-network-on-header.png")
    more = tap_once("المزيد")
    if more:
        time.sleep(1.2)
        if not tap_once("الإعدادات"):
            drive.find_scroll("الإعدادات", max_swipes=2)
            tap_once("الإعدادات")
        time.sleep(1.5)
    t_set = dump("11-settings")
    snap("11-settings.png")
    FACTS["settings_texts"] = [x for x in t_set if any(k in x for k in ("متصل", "متزامن", "محلي", "المزامنة"))]

    write_out(final=True)
    say("done failed_frames=%s total=%.0fs" % (FAILED or "none", time.time() - T0))
    return 1 if FAILED else 0


if __name__ == "__main__":
    sys.exit(main())
