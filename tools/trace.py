#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""tools/trace.py - deterministic device driver for "My clinic" (com.drbadr.myclinic).

WHAT THIS IS
  A stdlib-only script that drives the real app on an emulator through `adb`,
  and proves each path from evidence that the app cannot fake:
    * the accessibility tree (uiautomator dump) before / at +200 ms / at +500 ms
      / settled, with the raw dump of every before and after kept in trees/,
    * a screenshot before, one at +500 ms (a toast lives about 2 s and does not
      always reach the tree) and one after,
    * the top activity before and after (dumpsys activity activities),
    * the ActivityTaskManager START line, the am_create_activity /
      am_finish_activity / am_crash events, and any FATAL EXCEPTION, from the
      logcat window around the touch,
    * the milliseconds from the touch to the first change and to the expected
      screen.

  Verdicts never come from the app's own report of itself. Only system-side
  evidence counts: the activity manager, the events buffer, the rendered tree,
  the framebuffer. A build cannot pass by claiming it works.

WHY IT MATTERS (SPEC.md 9.4, REQUIREMENTS 5)
  A tap that does nothing has causes that look identical on the screen and need
  completely different fixes, so every tap gets exactly one verdict:
    crashed             the app died in the window (am_crash)
    navigated           a different activity is in front
    navigated_in_place  START fired and the tree changed (in-app route)
    opened_and_closed   START fired, an activity was created and finished in the
                        same window, screen unchanged (SPEC rule 3)
    refused             START fired, nothing changed: the activity turned it down
    dialog_or_message   no START line, the tree changed and said something new
    changed_silently    the tree changed and nothing new was said
    silent              no START line, no tree change, nothing said: the click
                        handler never asked for anything
    blocked_by_lock     the tap landed on the fingerprint/keyguard prompt. The
                        lock is a state, not a verdict (SPEC rule 4): it is
                        neither a pass nor a failure, and the prompt is dismissed
                        without the driver ever trying to satisfy it.

RECONCILED WITH handoff-trace-2c886280.py (the previous attempt, 743 lines)
  Taken from it, because it is better: continuous logcat captured with byte
  offset marks instead of clearing the buffer before every tap (nothing is
  destroyed and the window is exact); the `-b events` buffer, which is the only
  place that says an activity was created and finished inside the same window;
  a screenshot inside the toast window; the raw UI dump kept per step; reading
  the app's own error log with run-as as a diagnostic; the installed
  versionName; `--record`. Not taken: its per-phase script (sign-in with a
  hard-coded password, sync toggles, iptables, budget prefs) because this
  driver's job is four paths and a sweep, not the old identity experiments; its
  reliance on the app's own log lines to decide anything; and its
  `sys.exit(0)` on abort, which is exactly the `|| true` REQUIREMENTS 2 forbids.

CHECKS (what a PASS means)
  1. session         the app opened past the login screen (this driver never
                     types a password, so it says so instead of failing five
                     checks for the wrong reason)
  2. app_icon        tapping the launcher icon reaches a first screen of the app
  3. patient_row     tapping a patient row opens a patient file
  4. new_booking     tapping "حجز جديد" opens the booking screen
  5. reports         tapping "التقارير" opens the reports screen
  6. sweep:<screen>  every visible control, tapped once: each tap must open a
                     screen, open a dialog, or show a message. A tap that
                     changes nothing (or changes the tree without saying
                     anything) is a FAIL with the control named.

  A failed label match prints the app's own words next to the label that was
  expected ("Labels that did not match"), so the first run against a new build
  is one constant to fix rather than a mystery.

SAFETY
  * Writes nothing to the app's data unless `--seed` is passed (and `--seed`
    also needs `--allow-writes`). Opening "حجز جديد" is not a write.
  * Never taps a control that commits something (حفظ / تسجيل / تأكيد / دفع ...)
    or that leaves the app (WhatsApp, dialer, mail). Both are listed in the
    summary as skipped, with the reason.
  * Never confirms a destructive dialog. When a tap opens one, the sweep
    records the dialog as the tap's visible effect and presses BACK.
  * Never satisfies the lock. If a tap brings up the fingerprint prompt, the
    prompt is dismissed with BACK (HOME as the second way out) and the tap is
    recorded as blocked_by_lock.

USAGE
  python3 tools/trace.py                          # all checks, $TRACE_APK/$TRACE_OUT
  python3 tools/trace.py --out results --apk app-debug.apk
  python3 tools/trace.py --out results --only app_icon,reports
  python3 tools/trace.py --out results --forbid "أحمد"     # leak probe
  python3 tools/trace.py --out results --seed --allow-writes
  python3 tools/trace.py --selftest               # no device needed

  Exit code: 0 only when every check PASSED; 1 for any FAIL or for a check that
  could not be verified (INCOMPLETE); 2 for a setup error (no adb, no device,
  the APK would not install). A non-zero exit must fail the workflow: no
  `|| true` on this step (REQUIREMENTS 2).

  ANDROID_SERIAL (or --serial) picks the device; with one emulator it is optional.

EVIDENCE LAYOUT (all under --out)
  summary.md              result per check, the commit, the build, the verdict
                          legend, what was not verified
  trace.json              every step: trees, timings, activity, START lines,
                          events, lock, app error-log lines
  shots/<step>-before.png, -toast.png, -after.png
  trees/<step>-before.xml, -after.xml     the raw accessibility dumps
  logs/<step>.logcat.txt, <step>.events.txt   the window for that tap
  logs/logcat-main.txt, logcat-events.txt     the whole session
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import time
import unicodedata
import xml.etree.ElementTree as ET
from datetime import datetime, timezone

# ---------------------------------------------------------------------------
# Constants
# ---------------------------------------------------------------------------

PKG = "com.drbadr.myclinic"
APP_LABEL = "My clinic"

# Tab bar order from SPEC.md section 2 (settings is last on purpose).
TAB_LABELS = [
    "الرئيسية", "الحجوزات", "المرضى", "الحسابات", "المدفوعات",
    "المصروفات", "النواقص", "الروشتات", "التقارير", "الإعدادات",
]

# Labels that are chrome, not content: never mistaken for a patient row.
CHROME_LABELS = set(TAB_LABELS) | {
    "حجز جديد", "تحصيل", "حفظ", "إلغاء", "رجوع", "بحث", "تنبيهات", "تحديث",
    "وضع الليل", "تسجيل الخروج", "خلص الحساب", "تعديل الفلوس",
    "مسح ملف المريض", "ضيف خدمة", "تأكيد", "موافق", "نعم", "لا", "+",
}

# Texts that prove a screen is what we think it is. Two of these on screen is
# enough; one is not, because a list header can carry a single word.
PATIENT_FILE_MARKERS = [
    "الرصيد", "تعديل الفلوس", "مسح ملف المريض", "آخر زيارة",
    "الزيارات", "المدفوعات", "الخصومات", "الروشتات", "المتابعات",
]
BOOKING_MARKERS = ["اسم المريض", "تليفون", "عنوان", "ملاحظات", "بحث"]
REPORTS_MARKERS = ["النهاردة", "الأسبوع", "الشهر", "فترة مخصصة", "صافي", "الدخل", "المصروفات"]

# A bottom-bar tab is on every screen, so a tab name can never prove which
# screen you are on: two tabs would satisfy a "two markers" test while the tap
# did nothing at all. Drop them from the marker lists.
PATIENT_FILE_MARKERS = [m for m in PATIENT_FILE_MARKERS if m not in TAB_LABELS]
REPORTS_MARKERS = [m for m in REPORTS_MARKERS if m not in TAB_LABELS]

# A dialog button that would commit something irreversible. The sweep dismisses
# these with BACK instead of tapping them.
DESTRUCTIVE_WORDS = ["مسح", "حذف", "حذف نهائي", "إلغاء الحجز", "تأكيد المسح"]

DEFAULT_SWEEP_SKIP = r"واتساب|whatsapp|اتصال|تليفون|tel:|mailto|تسجيل الخروج"

# The lock is a state, not a verdict (SPEC rule 4 / REQUIREMENTS 6): a tap that
# lands on the fingerprint prompt has not failed, it has hit the lock. These are
# the ways a biometric prompt announces itself.
LOCK_ACTIVITY_HINTS = ("biometric", "keyguard", "confirmdevicecredentials",
                       "fingerprint", "biometricprompt")
LOCK_TEXT = ["بصمة", "البصمه", "بصمه الايد", "دخول بالبصمة", "استخدم البصمة",
             "fingerprint", "touch the sensor", "use fingerprint",
             "بصمة الإصبع", "مفيش بصمة متسجلة", "مفيش بصمه متسجله"]

# Logcat tags we accept as evidence. Everything else is the app talking about
# itself and is kept only for humans, never used for a verdict.
EVIDENCE_TAGS = ("ActivityTaskManager", "ActivityManager", "WindowManager",
                 "ActivityTaskManagerService", "InputDispatcher")

START_CMP_RE = re.compile(r"cmp=([^\s}]+)")
EVENT_CREATE_RE = re.compile(r"am_create_activity[^\n]*?([A-Za-z0-9_.]+/[A-Za-z0-9_.$]+)")
EVENT_FINISH_RE = re.compile(r"am_finish_activity[^\n]*?([A-Za-z0-9_.]+/[A-Za-z0-9_.$]+)")
EVENT_CRASH_RE = re.compile(r"am_crash[^\n]*?([A-Za-z0-9_.]+)/")
START_ACT_RE = re.compile(r"act=([^\s}]+)")
BOUNDS_RE = re.compile(r"\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]")

_DIACRITICS = re.compile(r"[\u0610-\u061a\u064b-\u065f\u0670\u06d6-\u06ed]")


# ---------------------------------------------------------------------------
# Text helpers
# ---------------------------------------------------------------------------

def norm(text: str) -> str:
    """Normalise a label for comparison.

    Arabic in the wild arrives with tatweel, diacritics, alef variants, final
    ya and ta-marbuta spelled inconsistently, and with bidi marks that make two
    identical-looking strings differ byte for byte. The app and this script
    both have to survive that, so both sides go through here.
    """
    if not text:
        return ""
    s = unicodedata.normalize("NFKC", text)
    s = s.replace("\u200e", "").replace("\u200f", "").replace("\u061c", "")
    s = s.replace("\u0640", "")           # tatweel
    s = _DIACRITICS.sub("", s)
    s = re.sub(r"[أإآٱ]", "ا", s)
    s = s.replace("ى", "ي").replace("ة", "ه")
    s = re.sub(r"\s+", " ", s)
    return s.strip().lower()


def now_iso() -> str:
    return datetime.now(timezone.utc).astimezone().isoformat(timespec="milliseconds")


def sha1_bytes(data: bytes) -> str:
    return hashlib.sha1(data).hexdigest()


# ---------------------------------------------------------------------------
# adb
# ---------------------------------------------------------------------------

class AdbError(RuntimeError):
    pass


class Adb:
    """Thin, explicit wrapper. Every call returns (output, duration_ms)."""

    def __init__(self, serial=None, binary="adb", timeout=90):
        self.serial = serial
        self.binary = binary
        self.timeout = timeout

    def _base(self):
        cmd = [self.binary]
        if self.serial:
            cmd += ["-s", self.serial]
        return cmd

    def run(self, args, timeout=None, binary=False):
        cmd = self._base() + list(args)
        t0 = time.monotonic()
        try:
            proc = subprocess.run(
                cmd, stdout=subprocess.PIPE, stderr=subprocess.PIPE,
                timeout=timeout or self.timeout,
            )
        except FileNotFoundError:
            raise AdbError("adb is not on PATH: %r" % self.binary)
        except PermissionError:
            raise AdbError("adb is not executable: %r (resolved: %r)"
                           % (self.binary, shutil.which(self.binary)))
        except subprocess.TimeoutExpired:
            raise AdbError("adb timed out: %s" % " ".join(cmd))
        except OSError as exc:
            raise AdbError("cannot run adb: %s" % exc)
        dur = (time.monotonic() - t0) * 1000.0
        if proc.returncode != 0:
            err = proc.stderr.decode("utf-8", "replace").strip()
            raise AdbError("adb failed (%d): %s -> %s"
                           % (proc.returncode, " ".join(cmd), err[:400]))
        out = proc.stdout if binary else proc.stdout.decode("utf-8", "replace")
        return out, dur

    def sh(self, *args, **kwargs):
        return self.run(["shell"] + [str(a) for a in args], **kwargs)

    def exec_out(self, *args, **kwargs):
        return self.run(["exec-out"] + [str(a) for a in args], **kwargs)

    def open_log_stream(self, path, buffer_name="main"):
        cmd = self._base() + ["logcat", "-v", "threadtime"]
        if buffer_name != "main":
            cmd += ["-b", buffer_name]
        return LogStream(cmd, path)

    def install(self, apk_path):
        """(output, ms). `adb install -r` replaces the build on the device."""
        return self.run(["install", "-r", apk_path], timeout=420)

    def record_start(self, remote="/sdcard/trace_record.mp4"):
        cmd = self._base() + ["shell", "screenrecord", "--bit-rate", "4000000",
                              "--time-limit", "180", remote]
        self._recorder = subprocess.Popen(cmd, stdout=subprocess.DEVNULL,
                                          stderr=subprocess.STDOUT)
        self._record_remote = remote

    def record_stop(self, out_path):
        if getattr(self, "_recorder", None) is None:
            return None
        remote = getattr(self, "_record_remote", "/sdcard/trace_record.mp4")
        try:
            self.sh("pkill -INT screenrecord")
        except AdbError:
            pass
        try:
            self._recorder.wait(timeout=40)
        except subprocess.TimeoutExpired:
            self._recorder.kill()
        self._recorder = None
        self.sleep_hint(2.0)
        try:
            self.run(["pull", remote, out_path], timeout=120)
        except AdbError:
            return None
        return out_path if os.path.exists(out_path) else None

    @staticmethod
    def sleep_hint(seconds):
        time.sleep(seconds)


class LogStream:
    """A logcat buffer captured continuously and sliced by byte offset.

    This replaces `logcat -c` before every tap (the approach in the handoff's
    `mark`/`since`, kept because it is strictly better): clearing the buffer
    destroys the lines that explain a tap and the clear itself races with the
    tap. Here the stream runs for the whole session, each tap takes a mark, and
    the window is everything written since that mark. Nothing is lost.
    """

    def __init__(self, cmd, path):
        self.path = path
        self.handle = open(path, "wb")
        self.proc = subprocess.Popen(cmd, stdout=self.handle,
                                     stderr=subprocess.STDOUT)
        self.closed = False

    def mark(self):
        if self.closed:
            return 0
        self.handle.flush()
        try:
            return os.path.getsize(self.path)
        except OSError:
            return 0

    def since(self, mark):
        if self.closed:
            return ""
        self.handle.flush()
        try:
            with open(self.path, "rb") as handle:
                handle.seek(mark or 0)
                return handle.read().decode("utf-8", "replace")
        except OSError:
            return ""

    def stop(self):
        if self.closed:
            return
        self.closed = True
        try:
            self.proc.terminate()
        except OSError:
            pass
        try:
            self.proc.wait(timeout=5)
        except subprocess.TimeoutExpired:
            try:
                self.proc.kill()
            except OSError:
                pass
        try:
            self.handle.close()
        except OSError:
            pass


# ---------------------------------------------------------------------------
# Accessibility tree
# ---------------------------------------------------------------------------

class Node:
    """One node of the uiautomator dump, kept flat-friendly."""

    __slots__ = ("text", "desc", "cls", "rid", "clickable", "long_clickable",
                 "enabled", "focused", "checkable", "checked", "selected",
                 "scrollable", "package", "bounds", "depth", "children", "parent")

    def __init__(self, **kw):
        for slot in self.__slots__:
            setattr(self, slot, kw.get(slot))
        if self.children is None:
            self.children = []
        if self.bounds is None:
            self.bounds = (0, 0, 0, 0)

    # -- geometry ----------------------------------------------------------
    @property
    def left(self):
        return self.bounds[0]

    @property
    def top(self):
        return self.bounds[1]

    @property
    def right(self):
        return self.bounds[2]

    @property
    def bottom(self):
        return self.bounds[3]

    @property
    def width(self):
        return max(0, self.right - self.left)

    @property
    def height(self):
        return max(0, self.bottom - self.top)

    @property
    def center(self):
        return (self.left + self.width // 2, self.top + self.height // 2)

    @property
    def label(self):
        return (self.text or self.desc or "").strip()

    # -- traversal ---------------------------------------------------------
    def walk(self):
        yield self
        for child in self.children:
            for node in child.walk():
                yield node

    def subtree_labels(self):
        out = []
        for node in self.walk():
            lab = node.label
            if lab:
                out.append(lab)
        return out

    def contains_point(self, x, y):
        return self.left <= x <= self.right and self.top <= y <= self.bottom

    def ancestor_clickable(self):
        node = self
        while node is not None:
            if node.clickable:
                return node
            node = node.parent
        return None

    def canonical(self):
        """One line that changes whenever anything visible changes."""
        flags = "%d%d%d%d%d%s" % (
            1 if self.clickable else 0,
            1 if self.enabled else 0,
            1 if self.focused else 0,
            1 if self.selected else 0,
            1 if self.scrollable else 0,
            "" if self.checked is None else str(int(bool(self.checked))),
        )
        return "%d|%s|%s|%s|%s|%s|%s|%s" % (
            self.depth, self.cls or "", self.rid or "", self.text or "",
            self.desc or "", "%d,%d,%d,%d" % self.bounds, flags,
            "" if self.checkable is None else int(bool(self.checkable)),
        )


def _bool(value, default=False):
    if value is None:
        return default
    return str(value).strip().lower() in ("true", "1", "yes")


def _opt_bool(value):
    if value is None:
        return None
    return str(value).strip().lower() in ("true", "1", "yes")


def parse_bounds(value):
    m = BOUNDS_RE.search(value or "")
    if not m:
        return (0, 0, 0, 0)
    return tuple(int(g) for g in m.groups())


def parse_tree(xml_text: str):
    """Build a Node tree. Returns (root, error)."""
    if not xml_text or not xml_text.strip():
        return None, "empty dump"
    try:
        root_el = ET.fromstring(xml_text)
    except ET.ParseError as exc:
        return None, "unparseable dump: %s" % exc

    def build(el, depth, parent):
        attrs = el.attrib
        node = Node(
            text=attrs.get("text", ""),
            desc=attrs.get("content-desc", ""),
            cls=attrs.get("class", ""),
            rid=attrs.get("resource-id", ""),
            clickable=_bool(attrs.get("clickable")),
            long_clickable=_bool(attrs.get("long-clickable")),
            enabled=_bool(attrs.get("enabled"), True),
            focused=_bool(attrs.get("focused")),
            checkable=_opt_bool(attrs.get("checkable")),
            checked=_opt_bool(attrs.get("checked")),
            selected=_bool(attrs.get("selected")),
            scrollable=_bool(attrs.get("scrollable")),
            package=attrs.get("package", ""),
            bounds=parse_bounds(attrs.get("bounds")),
            depth=depth,
            children=[],
            parent=parent,
        )
        for child_el in list(el):
            node.children.append(build(child_el, depth + 1, node))
        return node

    return build(root_el, 0, None), None


def tree_hash(root: Node) -> str:
    if root is None:
        return "no-tree"
    blob = "\n".join(node.canonical() for node in root.walk())
    return sha1_bytes(blob.encode("utf-8"))[:16]


def screen_signature(root: Node):
    """Identity of the screen: its labels, order-insensitive.

    Used to answer "am I back where I started?" after a sweep tap. Bounds are
    deliberately excluded so a scroll offset or a shifting timestamp does not
    read as a different screen.
    """
    if root is None:
        return ("no-tree",)
    labels = sorted({norm(node.label) for node in root.walk() if node.label})
    return tuple(labels)


def tree_texts(root: Node):
    if root is None:
        return []
    return [node.label for node in root.walk() if node.label]


# ---------------------------------------------------------------------------
# Finding things in the tree
# ---------------------------------------------------------------------------

def find_all(root: Node, pred):
    if root is None:
        return []
    return [node for node in root.walk() if pred(node)]


def find_label(root: Node, *labels, exact=False, clickable_only=False, prefer=None):
    """First node whose text/content-desc matches one of `labels`.

    `prefer` settles the ambiguous case: a tab label also appears as the title
    of its own screen, so a tab is the bottom-most match and a header button is
    the top-most one. Picking the wrong one taps a title and proves nothing.
    """
    wanted = [norm(l) for l in labels if l]
    if not wanted:
        return None
    hits = []
    for node in (root.walk() if root else []):
        if clickable_only and not node.clickable:
            continue
        value = norm(node.label)
        if not value:
            continue
        for want in wanted:
            if value == want or (not exact and want in value):
                hits.append(node)
                break
    if not hits:
        return None
    if prefer == "bottom":
        return max(hits, key=lambda node: node.center[1])
    if prefer == "top":
        return min(hits, key=lambda node: node.center[1])
    return hits[0]


def find_regex(root: Node, pattern, clickable_only=False):
    rx = re.compile(pattern)
    for node in (root.walk() if root else []):
        if clickable_only and not node.clickable:
            continue
        if node.label and rx.search(node.label):
            return node
    return None


def tap_target(node: Node):
    """The node whose centre we tap: the nearest clickable ancestor.

    Compose puts the clickable semantics on the row and the text on a child, so
    the label you can see and the thing that handles the click are usually two
    different nodes.
    """
    if node is None:
        return None
    if node.clickable:
        return node
    return node.ancestor_clickable() or node


def visible_controls(root: Node, width, height):
    """Every control a finger can reach, in reading order (top to bottom).

    A control is a clickable node that is on screen, enabled, has an area, and
    carries a label either itself or in its own subtree (so a Compose row whose
    text lives in a child still counts, and an unlabelled container does not).
    """
    if root is None:
        return []
    seen = set()
    out = []
    for node in root.walk():
        if not node.clickable or not node.enabled:
            continue
        if node.width <= 0 or node.height <= 0:
            continue
        cx, cy = node.center
        if not (0 <= cx <= width and 0 <= cy <= height):
            continue
        label = node.label
        if not label:
            labels = node.subtree_labels()
            label = labels[0] if labels else ""
        if not label:
            continue
        key = (norm(label), node.bounds, node.cls)
        if key in seen:
            continue
        seen.add(key)
        out.append({
            "label": label,
            "norm": norm(label),
            "cls": node.cls,
            "rid": node.rid,
            "selected": bool(node.selected),
            "bounds": list(node.bounds),
            "center": list(node.center),
        })
    out.sort(key=lambda item: (item["bounds"][1], item["bounds"][0]))
    return out


def label_matches(label, patterns, regex=False):
    """Does a label match any of `patterns`?

    Word lists are matched literally (a "+" button is a plus, not a regex);
    skip lists are real regexes because they are user-supplied on the CLI.
    """
    value = norm(label)
    for pattern in patterns:
        needle = pattern if regex else re.escape(norm(pattern))
        try:
            if re.search(needle, value):
                return True
        except re.error:
            continue
    return False


# ---------------------------------------------------------------------------
# The tracer
# ---------------------------------------------------------------------------

class Trace:
    def __init__(self, adb, out_dir, package=PKG, label=APP_LABEL, fast=False,
                 settle_ms=1500, probes=(200, 500), log=print):
        self.adb = adb
        self.out = out_dir
        self.pkg = package
        self.app_label = label
        self.fast = fast
        self.settle_ms = settle_ms
        self.probes = tuple(probes)
        self.log = log
        self.steps = []
        self.checks = []
        self.notes = []
        self.device = {}
        self.width = 1080
        self.height = 2400
        self._dump_seq = 0
        self._first_screen = None
        self.shots = os.path.join(out_dir, "shots")
        self.logs = os.path.join(out_dir, "logs")
        self.trees = os.path.join(out_dir, "trees")
        self.error_log_path = None
        self.apk_sha256 = None

    # -- plumbing ----------------------------------------------------------
    def sleep(self, seconds):
        if self.fast:
            return
        time.sleep(seconds)

    def prepare(self):
        for path in (self.out, self.shots, self.logs, self.trees):
            os.makedirs(path, exist_ok=True)
        self.device = self.device_info()
        self.width = self.device.get("width", 1080)
        self.height = self.device.get("height", 2400)
        self.open_streams()
        self.device["version"] = self.installed_version()

    def device_info(self):
        info = {}
        try:
            out, _ = self.adb.sh("getprop ro.product.model")
            info["model"] = out.strip()
        except AdbError:
            info["model"] = ""
        try:
            out, _ = self.adb.sh("getprop ro.build.version.sdk")
            info["api"] = out.strip()
        except AdbError:
            info["api"] = ""
        try:
            out, _ = self.adb.sh("wm size")
            m = re.search(r"Override size:\s*(\d+)x(\d+)", out) or \
                re.search(r"Physical size:\s*(\d+)x(\d+)", out)
            if m:
                info["width"] = int(m.group(1))
                info["height"] = int(m.group(2))
            info["wm_size"] = out.strip().replace("\n", " / ")
        except AdbError:
            info["wm_size"] = ""
        try:
            out, _ = self.adb.sh("wm density")
            info["wm_density"] = out.strip().replace("\n", " / ")
        except AdbError:
            info["wm_density"] = ""
        return info

    def installed_version(self):
        try:
            out, _ = self.adb.sh("dumpsys package %s | grep -m1 versionName" % self.pkg)
        except AdbError:
            return ""
        match = re.search(r"versionName=(\S+)", out)
        return match.group(1) if match else ""

    # -- raw reads ---------------------------------------------------------
    def dump_tree(self):
        """(root, error, duration_ms). Retries: uiautomator gives up while the
        window is still animating, and a Compose screen is animating most of
        the time it is interesting."""
        self._dump_seq += 1
        remote = "/sdcard/trace_dump_%d.xml" % self._dump_seq
        last_error = ""
        total = 0.0
        for attempt in range(3):
            try:
                self.adb.sh("rm -f %s" % remote)
                out, dur = self.adb.sh("uiautomator dump %s" % remote)
                total += dur
                if "dumped" not in out.lower():
                    last_error = out.strip() or "no dump confirmation"
                    self.sleep(0.25)
                    continue
                raw, dur2 = self.adb.exec_out("cat %s" % remote)
                total += dur2
                root, error = parse_tree(raw)
                if root is not None:
                    self._last_raw = raw
                    return root, None, total
                last_error = error or "empty"
            except AdbError as exc:
                last_error = str(exc)
            self.sleep(0.25)
        return None, last_error or "dump failed", total

    def top_activity(self):
        """(component, duration_ms). System-side truth about what is in front."""
        patterns = [
            "dumpsys activity activities | grep -m1 -E 'topResumedActivity|mResumedActivity'",
            "dumpsys window | grep -m1 -E 'mCurrentFocus|mFocusedApp'",
        ]
        last = ""
        for cmd in patterns:
            try:
                out, dur = self.adb.sh(cmd)
            except AdbError as exc:
                last = str(exc)
                continue
            m = re.search(r"([A-Za-z0-9_.]+/\.?[A-Za-z0-9_.$]+)", out)
            if m:
                return m.group(1), dur
            m = re.search(r"([A-Za-z0-9_.]+)/([A-Za-z0-9_.$]+)", out)
            if m:
                return m.group(1) + "/" + m.group(2), dur
            last = out.strip()
        return "", 0.0

    def screenshot(self, name):
        path = os.path.join(self.shots, "%s.png" % name)
        try:
            data, dur = self.adb.exec_out("screencap -p", binary=True)
        except AdbError as exc:
            return {"path": None, "sha": None, "error": str(exc), "ms": 0}
        if isinstance(data, str):
            data = data.encode("utf-8", "replace")
        with open(path, "wb") as handle:
            handle.write(data)
        return {"path": path, "sha": sha1_bytes(data)[:16], "ms": round(dur, 1),
                "bytes": len(data)}

    def open_streams(self):
        """Continuous logcat for the whole run: the main buffer and the events
        buffer (am_create_activity / am_finish_activity / am_crash).

        Taken from the handoff's mark/since approach, which is better than
        clearing the buffer per tap: nothing is destroyed, and a tap's window
        is exact instead of best-effort.
        """
        self.stream_main = self.adb.open_log_stream(
            os.path.join(self.logs, "logcat-main.txt"), "main")
        self.stream_events = self.adb.open_log_stream(
            os.path.join(self.logs, "logcat-events.txt"), "events")

    def close(self):
        for name in ("stream_main", "stream_events"):
            stream = getattr(self, name, None)
            if stream is not None:
                stream.stop()
                setattr(self, name, None)

    @staticmethod
    def lock_prompt(observation):
        """Is the lock in front? Returns a reason string, or "".

        Two signals, either one enough: the system biometric/keyguard activity
        is on top, or the screen is asking for a fingerprint.
        """
        top = (observation.get("top_activity") or "").lower()
        for hint in LOCK_ACTIVITY_HINTS:
            if hint in top:
                return "the biometric prompt is in front (%s)" % observation["top_activity"]
        hits = []
        for text in observation.get("texts") or []:
            value = norm(text)
            if any(norm(marker) in value for marker in LOCK_TEXT):
                hits.append(text)
        if len(hits) >= 2:
            return "the lock is on screen: %s" % " / ".join(hits[:3])
        return ""

    def dismiss_lock(self):
        """Back out of the prompt. The driver never tries to satisfy it."""
        self.key("KEYCODE_BACK")
        self.sleep(0.4)
        observation, _ = self.observe("lock-dismissed", shot=False)
        if self.lock_prompt(observation):
            # some prompts swallow BACK; the home key is the second way out
            self.key("KEYCODE_HOME")
            self.sleep(0.4)
            observation, _ = self.observe("lock-dismissed-home", shot=False)
        return observation

    def app_error_log(self):
        """The app's own error log, read from outside with run-as (SPEC 9.6).

        Diagnostic only: it is how a gate that returns silently gets named. It
        is never allowed to decide a verdict, because the app wrote it.
        """
        if not getattr(self, "error_log_path", None):
            return []
        try:
            out, _ = self.adb.sh("run-as %s cat %s" % (self.pkg, self.error_log_path))
        except AdbError:
            return []
        if "No such file" in out or "<map" not in out:
            return []
        match = re.search(r'<string name="rows">(.*?)</string>', out, re.S)
        body = match.group(1) if match else out
        for a, b in (("&lt;", "<"), ("&gt;", ">"), ("&amp;", "&"), ("&quot;", '"')):
            body = body.replace(a, b)
        return [line.strip() for line in body.split("\n") if line.strip()]

    # -- observe -----------------------------------------------------------
    def observe(self, name, shot=True):
        component, act_ms = self.top_activity()
        root, error, dump_ms = self.dump_tree()
        editable = sum(1 for node in (root.walk() if root is not None else [])
                       if node.cls.endswith("EditText") and node.enabled)
        record = {
            "at": now_iso(),
            "top_activity": component,
            "activity_ms": round(act_ms, 1),
            "tree_hash": tree_hash(root),
            "dump_error": error,
            "dump_ms": round(dump_ms, 1),
            "node_count": sum(1 for _ in root.walk()) if root is not None else 0,
            "texts": tree_texts(root)[:200],
            "editable": editable,
            "screen": list(screen_signature(root))[:80],
        }
        if shot:
            record["shot"] = self.screenshot(name)
            if root is not None and getattr(self, "_last_raw", None):
                tree_path = os.path.join(self.trees, "%s.xml" % name)
                try:
                    with open(tree_path, "w", encoding="utf-8") as handle:
                        handle.write(self._last_raw)
                    record["tree_file"] = tree_path
                except OSError:
                    pass
        return record, root

    # -- input -------------------------------------------------------------
    def tap(self, x, y):
        _, dur = self.adb.sh("input tap %d %d" % (int(x), int(y)))
        return dur

    def key(self, code):
        _, dur = self.adb.sh("input keyevent %s" % code)
        return dur

    def swipe(self, x1, y1, x2, y2, ms=300):
        _, dur = self.adb.sh("input swipe %d %d %d %d %d" % (x1, y1, x2, y2, ms))
        return dur

    def force_stop(self):
        try:
            self.adb.sh("am force-stop %s" % self.pkg)
            return True
        except AdbError:
            return False

    def app_installed(self):
        try:
            out, _ = self.adb.sh("pm list packages %s" % self.pkg)
        except AdbError:
            return False
        return self.pkg in out

    # -- the one primitive every check uses --------------------------------
    def tap_and_observe(self, name, x, y, label, note="", expect=None,
                        expect_ms=5000):
        """Tap one point and record everything that proves what happened.

        Timing is measured from the moment the tap command is issued to the
        first observation that differs from `before`. Two signals are used and
        the faster one wins: the top activity (polled) and the tree (probed at
        --probes offsets). The achieved resolution is recorded with the result
        so nobody reads a 40 ms number as more precise than the device allows.
        """
        before, before_root = self.observe(name + "-before", shot=True)
        mark_main = self.stream_main.mark()
        mark_events = self.stream_events.mark()
        error_log_before = self.app_error_log()
        t0 = time.monotonic()
        tap_ms = self.tap(x, y)
        t_tap = time.monotonic()

        # 1. Fast activity poll: catches a real navigation quickly.
        first_change = None
        activity_after_tap = before["top_activity"]
        poll_rtts = []
        fast_deadline = t0 + 0.15
        while True:
            component, dur = self.top_activity()
            poll_rtts.append(round(dur, 1))
            if component != before["top_activity"]:
                first_change = {"signal": "activity", "ms": round((time.monotonic() - t0) * 1000, 1),
                                "value": component}
                activity_after_tap = component
                break
            if time.monotonic() >= fast_deadline:
                break
            self.sleep(0.02)

        # 2. Leak probes at the fixed offsets from the spec (+200 / +500 ms).
        probes = []
        for offset in self.probes:
            target = t0 + offset / 1000.0
            wait = target - time.monotonic()
            if wait > 0:
                self.sleep(wait)
            probe, probe_root = self.observe("%s-t%d" % (name, offset), shot=False)
            probe["offset_ms"] = round((time.monotonic() - t0) * 1000, 1)
            probe["changed"] = probe["tree_hash"] != before["tree_hash"]
            probes.append(probe)
            if probe["changed"] and first_change is None:
                first_change = {"signal": "tree", "ms": probe["offset_ms"],
                                "value": probe["tree_hash"]}

        # A screenshot at the last probe offset: a toast lives about 2 s and
        # does not always reach the accessibility tree, so the pixels are the
        # only place a toast shows up.
        toast_shot = self.screenshot("%s-toast" % name)

        # 3. Settle: wait until the screen stops changing, then read it.
        settle_start = time.monotonic()
        limit_ms = self.settle_ms if expect is None else max(self.settle_ms, expect_ms)
        previous = None
        after = None
        after_root = None
        settle_ms = 0.0
        expected_at = None
        while True:
            candidate, candidate_root = self.observe("%s-settle" % name, shot=False)
            now = time.monotonic()
            settle_ms = round((now - settle_start) * 1000, 1)
            if expect is not None and expected_at is None and expect(candidate):
                expected_at = round((now - t0) * 1000, 1)
            stable = (previous is not None and
                      candidate["tree_hash"] == previous["tree_hash"] and
                      candidate["top_activity"] == previous["top_activity"])
            if stable and (expect is None or expected_at is not None):
                after, after_root = candidate, candidate_root
                break
            previous = candidate
            if (now - settle_start) * 1000 > limit_ms:
                after, after_root = candidate, candidate_root
                break
            self.sleep(0.1)

        if first_change is None and after["tree_hash"] != before["tree_hash"]:
            first_change = {"signal": "settle", "ms": round(settle_ms, 1),
                            "value": after["tree_hash"]}
        after["shot"] = self.screenshot(name + "-after")
        if getattr(self, "_last_raw", None):
            tree_path = os.path.join(self.trees, "%s-after.xml" % name)
            try:
                with open(tree_path, "w", encoding="utf-8") as handle:
                    handle.write(self._last_raw)
                after["tree_file"] = tree_path
            except OSError:
                pass

        log_text = self.stream_main.since(mark_main)
        log_events = self.stream_events.since(mark_events)
        log_path = os.path.join(self.logs, "%s.logcat.txt" % name)
        with open(log_path, "w", encoding="utf-8") as handle:
            handle.write(log_text)
        events_path = os.path.join(self.logs, "%s.events.txt" % name)
        with open(events_path, "w", encoding="utf-8") as handle:
            handle.write(log_events)
        starts = self.start_lines(log_text)
        events = self.activity_events(log_text, log_events)
        error_log_new = [line for line in self.app_error_log()
                         if line not in error_log_before][:10]

        new_labels = []
        before_set = {norm(t) for t in before["texts"]}
        for text in after["texts"]:
            if norm(text) not in before_set:
                new_labels.append(text)

        lock_reason = self.lock_prompt(after) or self.lock_prompt(probes[-1] if probes else {})
        if lock_reason:
            verdict = {"verdict": "blocked_by_lock",
                       "why": "the tap reached the lock, not a screen: " + lock_reason}
            after_lock = self.dismiss_lock()
            record_lock = {"dismissed": True,
                           "activity_after_dismiss": after_lock["top_activity"]}
        else:
            verdict = self.classify(before, after, starts, new_labels, events)
            record_lock = {}

        record = {
            "step": name,
            "note": note,
            "label": label,
            "xy": [int(x), int(y)],
            "at": now_iso(),
            "tap_cmd_ms": round(tap_ms, 1),
            "tap_return_ms": round((t_tap - t0) * 1000, 1),
            "ms_to_change": first_change["ms"] if first_change else None,
            "ms_to_expected": expected_at,
            "change_signal": first_change["signal"] if first_change else None,
            "poll_rtt_ms": poll_rtts[:8],
            "poll_count": len(poll_rtts),
            "settle_ms": settle_ms,
            "activity_after_tap": activity_after_tap,
            "before": {k: v for k, v in before.items() if k != "screen"},
            "probes": probes,
            "after": {k: v for k, v in after.items() if k != "screen"},
            "new_labels": new_labels[:40],
            "start_lines": starts,
            "activity_created": events["created"],
            "activity_finished": events["finished"],
            "crashes": events["crashes"],
            "app_error_log_new": error_log_new,
            "logcat_window": "offset",
            "logcat": log_path,
            "events": events_path,
            "toast_shot": toast_shot.get("path"),
            "lock": record_lock,
            "verdict": verdict["verdict"],
            "why": verdict["why"],
        }
        self.steps.append(record)
        self.log("[tap] %-28s %-8s %5s ms  %s" % (
            name, record["verdict"],
            record["ms_to_change"] if record["ms_to_change"] is not None else "-",
            (record["before"]["top_activity"] + " -> " + record["after"]["top_activity"])[:90]))
        return record, before_root, after_root

    @staticmethod
    def start_lines(log_text):
        """Every ActivityTaskManager START line in the window, with the target
        component. This is the line that separates "the click never fired
        startActivity" from "the activity refused"."""
        out = []
        for line in (log_text or "").splitlines():
            if "START u0" not in line:
                continue
            if not any(tag in line for tag in EVIDENCE_TAGS):
                continue
            cmp_match = START_CMP_RE.search(line)
            act_match = START_ACT_RE.search(line)
            out.append({
                "line": line.strip()[:500],
                "component": cmp_match.group(1) if cmp_match else None,
                "action": act_match.group(1) if act_match else None,
            })
        return out

    @staticmethod
    def activity_events(main_text, events_text):
        """What the activity manager did during the window.

        The events buffer is the only place that says an activity was created
        and then finished inside the same window, which is the "a button closes
        the screen in the same moment it opens it" bug from SPEC rule 3.
        """
        created = []
        for line in (events_text or "").splitlines():
            if "am_create_activity" in line:
                match = EVENT_CREATE_RE.search(line)
                created.append(match.group(1) if match else line.strip()[:160])
        finished = []
        for line in (events_text or "").splitlines():
            if "am_finish_activity" in line:
                match = EVENT_FINISH_RE.search(line)
                finished.append(match.group(1) if match else line.strip()[:160])
        crashes = []
        for line in (events_text or "").splitlines():
            if "am_crash" in line:
                crashes.append(line.strip()[:300])
        for line in (main_text or "").splitlines():
            if "FATAL EXCEPTION" in line:
                crashes.append(line.strip()[:300])
        return {"created": created, "finished": finished, "crashes": crashes}

    @staticmethod
    def classify(before, after, starts, new_labels, events=None):
        """Turn the evidence into exactly one verdict.

        crashed             the app died during the window
        navigated           the screen in front changed (activity)
        navigated_in_place  START fired and the tree changed (in-app route)
        opened_and_closed   START fired, an activity was created and finished
                            inside the window, and the screen did not change
        refused             START fired, nothing changed: the activity refused
        dialog_or_message   tree changed and it said something new
        changed_silently    tree changed and it said nothing new
        silent              nothing happened at all
        blocked_by_lock     the tap reached the lock, which is not a verdict
        """
        events = events or {}
        created = events.get("created") or []
        finished = events.get("finished") or []
        crashes = events.get("crashes") or []
        tree_changed = after["tree_hash"] != before["tree_hash"]
        activity_changed = after["top_activity"] != before["top_activity"]
        started = bool(starts)
        if crashes and not activity_changed:
            return {"verdict": "crashed",
                    "why": "the app died in this window: %s" % crashes[0][:200]}
        if activity_changed:
            return {"verdict": "navigated",
                    "why": "top activity %s -> %s%s" % (
                        before["top_activity"] or "?",
                        after["top_activity"] or "?",
                        "; START fired" if started else "; no START line")}
        if started and tree_changed:
            return {"verdict": "navigated_in_place",
                    "why": "START u0 %s fired and the tree changed" %
                           (starts[0].get("component") or "?")}
        if started and not tree_changed:
            if created and finished:
                return {"verdict": "opened_and_closed",
                        "why": "START u0 %s fired, %s was created and finished "
                               "inside the same window, and the screen did not "
                               "change: it closed the screen in the moment it "
                               "opened it (SPEC rule 3)" %
                               (starts[0].get("component") or "?",
                                ", ".join(created[:2]))}
            return {"verdict": "refused",
                    "why": "START u0 %s fired but nothing on screen changed: "
                           "the intent left, the activity refused%s" %
                           (starts[0].get("component") or "?",
                            "; created %s" % ", ".join(created[:2]) if created else "")}
        if tree_changed and new_labels:
            return {"verdict": "dialog_or_message",
                    "why": "no START line; new text on screen: %s" %
                           " / ".join(new_labels[:3])}
        if tree_changed:
            return {"verdict": "changed_silently",
                    "why": "no START line and no new text: the tree changed "
                           "without saying anything"}
        return {"verdict": "silent",
                "why": "no START line, tree unchanged, nothing said"}


# ---------------------------------------------------------------------------
# Checks, screens and routes
# ---------------------------------------------------------------------------

PASS, FAIL, SKIP, NOT_VERIFIED = "PASS", "FAIL", "SKIP", "NOT-VERIFIED"

# Controls that write to the clinic database. The sweep never taps these: a
# device trace must not create a patient, take a payment or send a message to
# prove that a button exists. They are listed in the summary as skipped.
COMMIT_WORDS = ["حفظ", "تسجيل", "تأكيد", "إضافة", "دفع", "ارسال",
                "إرسال", "طباعة", "نسخ", "استيراد", "استرجاع", "تفعيل"]

NAV_VERDICTS = ("navigated", "navigated_in_place")

# A verdict that means the screen in front really changed. "dialog_or_message"
# is in here because a single-Activity Compose app routes in-app without firing
# startActivity: the tree changes and says something new, and no START line is
# expected. Every check that accepts it also demands the destination's own
# markers, so an error dialog cannot pass as a screen.
OPENED_VERDICTS = NAV_VERDICTS + ("dialog_or_message",)


class CheckerMixin:
    def add_check(self, name, status, detail, evidence=None):
        record = {"check": name, "status": status, "detail": detail,
                  "evidence": evidence or {}}
        self.checks.append(record)
        self.log("[%s] %-22s %s" % (status, name, detail))
        return record

    def markers_on(self, record_or_texts, markers):
        texts = record_or_texts
        if isinstance(record_or_texts, dict):
            texts = record_or_texts.get("texts", [])
        present = {norm(t) for t in texts}
        matched = []
        for marker in markers:
            want = norm(marker)
            if any(want == value or want in value for value in present):
                matched.append(marker)
        return matched

    def screen_is(self, observation, markers, need=2):
        matched = self.markers_on(observation, markers)
        return len(matched) >= need, matched

    def is_app(self, observation):
        return (observation.get("top_activity") or "").startswith(self.pkg)

    def miss_report(self, expected, observation):
        """What was expected, what was missing, and what the screen actually said.

        This is the answer to "the label did not match": the first run is then
        one constant to fix, with the app's own words next to it, instead of a
        mystery.
        """
        visible = [text for text in (observation.get("texts") or []) if text][:40]
        missing = [marker for marker in expected
                   if not self.markers_on(observation, [marker])]
        return {"expected": list(expected), "missing": missing, "visible": visible,
                "top_activity": observation.get("top_activity")}


class NavigationMixin:
    # -- where are we ------------------------------------------------------
    def find_app_icon(self):
        """Locate the launcher icon by the app's own name, not by a resource id
        we cannot know across launchers."""
        tried = []
        root, error, _ = self.dump_tree()
        tried.append("home screen")
        target = find_label(root, self.app_label)
        if target is None:
            # most launchers hide the full list behind a swipe up
            self.swipe(self.width // 2, int(self.height * 0.85),
                       self.width // 2, int(self.height * 0.25), 300)
            self.sleep(1.0)
            root, error, _ = self.dump_tree()
            tried.append("app drawer (swipe up)")
            target = find_label(root, self.app_label)
        if target is None:
            # some launchers expose an "all apps" button instead
            button = find_regex(root, r"كل التطبيقات|All apps|Apps|التطبيقات")
            if button is not None:
                node = tap_target(button)
                self.tap(*node.center)
                self.sleep(1.0)
                root, error, _ = self.dump_tree()
                tried.append("all apps button")
                target = find_label(root, self.app_label)
        return target, tried, error

    def wake_and_unlock(self):
        """A sleeping or locked emulator shows no launcher icons, and that must
        not read as 'the app icon is missing'."""
        for command in ("input keyevent KEYCODE_WAKEUP",
                        "wm dismiss-keyguard",
                        "input keyevent 82"):
            try:
                self.adb.sh(command)
            except AdbError:
                pass
        self.sleep(0.6)

    def launch_by_icon(self, allow_fallback=False):
        """Home -> launcher icon -> first screen. Returns (ok, detail, record)."""
        self.wake_and_unlock()
        self.force_stop()
        self.sleep(0.4)
        self.key("KEYCODE_HOME")
        self.sleep(1.2)
        target, tried, error = self.find_app_icon()
        if target is None:
            detail = ("app icon '%s' not found on the launcher (tried: %s; dump error: %s)"
                      % (self.app_label, ", ".join(tried), error or "none"))
            if not allow_fallback:
                return False, detail, None
            self.notes.append("launch fell back to `monkey -p %s`: the icon path is "
                              "NOT verified on this run" % self.pkg)
            try:
                self.adb.sh("monkey -p %s -c android.intent.category.LAUNCHER 1" % self.pkg)
            except AdbError as exc:
                return False, detail + "; monkey fallback failed: %s" % exc, None
            self.sleep(2.0)
            observation, _ = self.observe("app_icon-fallback-after", shot=True)
            ok = self.is_app(observation)
            return ok, detail + "; launched with monkey instead", None
        node = tap_target(target)
        cx, cy = node.center
        record, _, after_root = self.tap_and_observe(
            "app_icon", cx, cy, label=target.label,
            note="launcher icon -> first screen")
        started_ours = any((s.get("component") or "").startswith(self.pkg)
                           for s in record["start_lines"])
        ok = (record["verdict"] in NAV_VERDICTS and self.is_app(record["after"])
              and record["after"]["node_count"] > 0)
        detail = "%s; top activity now %s; START %s" % (
            record["verdict"], record["after"]["top_activity"] or "?",
            "fired for our package" if started_ours else
            ("fired elsewhere" if record["start_lines"] else "never fired"))
        return ok, detail, record

    def ensure_app_foreground(self):
        component, _ = self.top_activity()
        if component.startswith(self.pkg):
            return True
        ok, detail, _ = self.launch_by_icon(allow_fallback=True)
        if not ok:
            self.notes.append("could not bring the app to the front: %s" % detail)
        return ok

    def press_back_until(self, predicate, attempts=4, settle=0.4):
        for _ in range(attempts):
            observation, root = self.observe("back-probe", shot=False)
            if predicate(observation, root):
                return True, root
            self.key("KEYCODE_BACK")
            self.sleep(settle)
        observation, root = self.observe("back-probe", shot=False)
        return predicate(observation, root), root

    # -- routes ------------------------------------------------------------
    def tab_node(self, label, root=None):
        if root is None:
            root, _, _ = self.dump_tree()
        return find_label(root, label, clickable_only=True, prefer="bottom")

    def route_tab(self, label):
        """Tap a bottom-bar tab from wherever we are. The bar is on every
        screen (SPEC 2), so this is the one reliable route."""
        node = self.tab_node(label)
        if node is None:
            self.ensure_app_foreground()
            node = self.tab_node(label)
        if node is None:
            return False, "tab '%s' not on screen" % label
        target = tap_target(node)
        record, _, after_root = self.tap_and_observe(
            "route-" + norm(label), target.center[0], target.center[1],
            label=label, note="route to tab")
        return record["verdict"] in OPENED_VERDICTS, record["verdict"]

    def route_home(self):
        ok, why = self.route_tab("الرئيسية")
        if ok:
            return True, why
        ok, _ = self.press_back_until(
            lambda obs, root: find_label(root, "حجز جديد") is not None)
        return ok, why if ok else "home not reachable (%s)" % why

    def route_patient_file(self):
        self.ensure_app_foreground()
        self.route_home()
        rows = self.patient_rows()
        if not rows:
            for label in ("المرضى", "الحجوزات"):
                if self.tab_node(label) is not None:
                    self.route_tab(label)
                    rows = self.patient_rows()
                    if rows:
                        break
        if not rows:
            return False, "no patient row to open"
        row = rows[0]
        record, _, _ = self.tap_and_observe(
            "route-patient-file", row["center"][0], row["center"][1],
            label=row["label"], note="route: patient row -> file")
        ok, matched = self.screen_is(record["after"], PATIENT_FILE_MARKERS)
        return (record["verdict"] in OPENED_VERDICTS and ok), \
            "%s; markers %s" % (record["verdict"], ", ".join(matched) or "none")

    def route_booking(self):
        self.ensure_app_foreground()
        root, _, _ = self.dump_tree()
        if find_label(root, "حجز جديد") is None:
            self.route_home()
            root, _, _ = self.dump_tree()
        node = find_label(root, "حجز جديد", prefer="top")
        if node is None:
            return False, "'حجز جديد' not on screen"
        target = tap_target(node)
        record, _, _ = self.tap_and_observe(
            "route-booking", target.center[0], target.center[1],
            label="حجز جديد", note="route: booking screen")
        ok, matched = self.screen_is(record["after"], BOOKING_MARKERS, need=1)
        return record["verdict"] in OPENED_VERDICTS, \
            "%s; markers %s" % (record["verdict"], ", ".join(matched) or "none")

    def route_reports(self):
        self.ensure_app_foreground()
        return self.route_tab("التقارير")

    # -- rows --------------------------------------------------------------
    def patient_rows(self):
        root, error, _ = self.dump_tree()
        if root is None:
            return []
        return self.patient_rows_in(root)

    def patient_rows_in(self, root):
        rows = []
        min_h = int(self.height * 0.015)
        max_h = int(self.height * 0.13)
        min_w = int(self.width * 0.45)
        chrome = [norm(label) for label in CHROME_LABELS]
        for node in root.walk():
            if not node.clickable or not node.enabled:
                continue
            if node.width < min_w or not (min_h <= node.height <= max_h):
                continue
            label = node.label or (node.subtree_labels() or [""])[0]
            if not label:
                continue
            if label_matches(label, chrome):
                continue
            if norm(label).replace(" ", "").isdigit():
                continue
            inside_scroll = False
            parent = node.parent
            while parent is not None:
                if parent.scrollable:
                    inside_scroll = True
                    break
                parent = parent.parent
            rows.append({
                "label": label,
                "center": list(node.center),
                "bounds": list(node.bounds),
                "inside_scroll": inside_scroll,
                "cls": node.cls,
            })
        rows.sort(key=lambda row: (not row["inside_scroll"], row["bounds"][1]))
        return rows


# ---------------------------------------------------------------------------
# The five checks
# ---------------------------------------------------------------------------

class ChecksMixin:
    def check_app_icon(self, allow_fallback=False):
        ok, detail, record = self.launch_by_icon(allow_fallback=allow_fallback)
        self._first_screen = record["after"] if record else None
        evidence = {"record": record["step"] if record else None}
        if record:
            evidence.update({
                "before_activity": record["before"]["top_activity"],
                "after_activity": record["after"]["top_activity"],
                "ms_to_change": record["ms_to_change"],
                "start_lines": [s["component"] for s in record["start_lines"]],
                "shot_before": record["before"]["shot"]["path"],
                "shot_after": record["after"]["shot"]["path"],
            })
        self.add_check("app_icon", PASS if ok else FAIL, detail, evidence)
        return ok

    def check_session(self, observation):
        """A build that opens on the login screen cannot prove any screen behind
        it. This driver never types a password, so it says so instead of failing
        five checks in a row for the wrong reason."""
        login_markers = ["كلمة السر", "نسيت كلمة السر", "مساعد جديد", "البريد الإلكتروني"]
        matched = self.markers_on(observation, login_markers)
        if len(matched) >= 2:
            self.add_check(
                "session", FAIL,
                "the app opened on the login screen (saw: %s). This driver never "
                "types a password: sign in on the emulator once, then re-run."
                % ", ".join(matched), {"texts": observation["texts"][:20]})
            return False
        self.add_check("session", PASS, "the app opened past the login screen",
                       {"top_activity": observation["top_activity"]})
        return True

    def check_patient_row(self):
        self.ensure_app_foreground()
        home_ok, home_why = self.route_home()
        rows = self.patient_rows()
        if not rows:
            for label in ("الحجوزات", "المرضى"):
                if self.tab_node(label) is not None:
                    self.route_tab(label)
                    rows = self.patient_rows()
                    if rows:
                        break
        if not rows:
            self.add_check(
                "patient_row", FAIL,
                "no patient row on the home / bookings / patients screens "
                "(home route: %s). This check needs at least one patient in the "
                "device's database; run with --seed to create one through the UI."
                % home_why, {"home_route": home_why})
            return False
        row = rows[0]
        expect = lambda observation: \
            len(self.markers_on(observation, PATIENT_FILE_MARKERS)) >= 2
        record, _, _ = self.tap_and_observe(
            "patient_row", row["center"][0], row["center"][1], label=row["label"],
            note="patient row -> patient file", expect=expect)
        if record["verdict"] == "blocked_by_lock":
            self.add_check("patient_row", NOT_VERIFIED,
                           "the app asked for the lock instead of opening the screen: "
                           "%s. This driver does not unlock, so the screen is unverified."
                           % record["why"], {"step": record["step"]})
            return False
        enough, matched = self.screen_is(record["after"], PATIENT_FILE_MARKERS)
        ok = record["verdict"] in OPENED_VERDICTS and enough
        detail = "%s on '%s'; patient-file markers: %s" % (
            record["verdict"], row["label"], ", ".join(matched) or "none")
        if record["ms_to_expected"] is not None:
            detail += "; the file's markers were on screen %s ms after the touch" \
                      % record["ms_to_expected"]
        if record["verdict"] in OPENED_VERDICTS and not enough:
            detail += " - the tap moved the screen but the file did not show its " \
                      "markers; screen said: %s" % " / ".join(record["after"]["texts"][:8])
        self.add_check("patient_row", PASS if ok else FAIL, detail, {
            "label_misses": self.miss_report(PATIENT_FILE_MARKERS, record["after"]),
            "row": row,
            "before_activity": record["before"]["top_activity"],
            "after_activity": record["after"]["top_activity"],
            "ms_to_change": record["ms_to_change"],
            "start_lines": [s["component"] for s in record["start_lines"]],
            "shot_before": record["before"]["shot"]["path"],
            "shot_after": record["after"]["shot"]["path"],
        })
        return ok

    def check_new_booking(self):
        self.ensure_app_foreground()
        root, error, _ = self.dump_tree()
        if find_label(root, "حجز جديد") is None:
            self.route_home()
            root, error, _ = self.dump_tree()
        node = find_label(root, "حجز جديد", prefer="top")
        if node is None:
            observation, _ = self.observe("new_booking-label", shot=True)
            self.add_check(
                "new_booking", FAIL,
                "'حجز جديد' is not on the home screen (dump error: %s); "
                "the screen said: %s" % (error or "none",
                                         " / ".join(observation["texts"][:10])),
                {"label_misses": self.miss_report(["حجز جديد"], observation),
                 "texts": tree_texts(root)[:40]})
            return False
        target = tap_target(node)
        expect = lambda observation: \
            (len(self.markers_on(observation, BOOKING_MARKERS)) >= 1
             or bool(observation.get("editable")))
        record, _, _ = self.tap_and_observe(
            "new_booking", target.center[0], target.center[1], label="حجز جديد",
            note="booking screen", expect=expect)
        if record["verdict"] == "blocked_by_lock":
            self.add_check("new_booking", NOT_VERIFIED,
                           "the app asked for the lock instead of opening the screen: "
                           "%s. This driver does not unlock, so the screen is unverified."
                           % record["why"], {"step": record["step"]})
            return False
        enough, matched = self.screen_is(record["after"], BOOKING_MARKERS, need=1)
        has_field = bool(record["after"].get("editable"))
        ok = record["verdict"] in OPENED_VERDICTS and (enough or has_field)
        detail = "%s; booking markers: %s" % (
            record["verdict"], ", ".join(matched) or "none")
        if record["verdict"] in OPENED_VERDICTS and not (enough or has_field):
            detail += " - screen said: %s" % " / ".join(record["after"]["texts"][:8])
        if record["ms_to_expected"] is not None:
            detail += "; the form was on screen %s ms after the touch" \
                      % record["ms_to_expected"]
        self.add_check("new_booking", PASS if ok else FAIL, detail, {
            "label_misses": self.miss_report(BOOKING_MARKERS, record["after"]),
            "before_activity": record["before"]["top_activity"],
            "after_activity": record["after"]["top_activity"],
            "ms_to_change": record["ms_to_change"],
            "start_lines": [s["component"] for s in record["start_lines"]],
            "shot_before": record["before"]["shot"]["path"],
            "shot_after": record["after"]["shot"]["path"],
        })
        return ok

    def check_reports(self):
        self.ensure_app_foreground()
        root, _, _ = self.dump_tree()
        node = find_label(root, "التقارير", clickable_only=True, prefer="bottom")
        if node is None:
            observation, _ = self.observe("reports-label", shot=True)
            self.add_check("reports", FAIL,
                           "'التقارير' tab is not on screen; the screen said: %s"
                           % " / ".join(observation["texts"][:10]),
                           {"label_misses": self.miss_report(["التقارير"], observation),
                            "texts": tree_texts(root)[:40]})
            return False
        target = tap_target(node)
        expect = lambda observation: \
            len(self.markers_on(observation, REPORTS_MARKERS)) >= 2
        record, _, _ = self.tap_and_observe(
            "reports", target.center[0], target.center[1], label="التقارير",
            note="reports screen", expect=expect)
        if record["verdict"] == "blocked_by_lock":
            self.add_check("reports", NOT_VERIFIED,
                           "the app asked for the lock instead of opening the screen: "
                           "%s. This driver does not unlock, so the screen is unverified."
                           % record["why"], {"step": record["step"]})
            return False
        enough, matched = self.screen_is(record["after"], REPORTS_MARKERS)
        ok = record["verdict"] in OPENED_VERDICTS and enough
        detail = "%s; report markers: %s" % (
            record["verdict"], ", ".join(matched) or "none")
        if record["ms_to_expected"] is not None:
            detail += "; the report was on screen %s ms after the touch" \
                      % record["ms_to_expected"]
        if record["verdict"] in OPENED_VERDICTS and not enough:
            detail += " - screen said: %s" % " / ".join(record["after"]["texts"][:8])
        self.add_check("reports", PASS if ok else FAIL, detail, {
            "label_misses": self.miss_report(REPORTS_MARKERS, record["after"]),
            "before_activity": record["before"]["top_activity"],
            "after_activity": record["after"]["top_activity"],
            "ms_to_change": record["ms_to_change"],
            "start_lines": [s["component"] for s in record["start_lines"]],
            "shot_before": record["before"]["shot"]["path"],
            "shot_after": record["after"]["shot"]["path"],
        })
        return ok


# ---------------------------------------------------------------------------
# The silent-tap sweep
# ---------------------------------------------------------------------------

class SweepMixin:
    def judge_tap(self, record):
        """A tap passes only if it opened a screen or said something."""
        verdict = record["verdict"]
        if verdict in NAV_VERDICTS:
            return True, verdict
        if verdict == "dialog_or_message":
            return True, verdict
        return False, verdict

    def restore_to(self, baseline, route, attempts=3):
        """Get back to the screen the sweep started on.

        The route is tried first because it is usually one tap and does not
        depend on how deep the back stack got; BACK is the fallback.
        """
        observation, _ = self.observe("restore-probe", shot=False)
        if tuple(observation["screen"]) == tuple(baseline["screen"]):
            return True
        route()
        observation, _ = self.observe("restore-probe", shot=False)
        if tuple(observation["screen"]) == tuple(baseline["screen"]):
            return True
        for _ in range(attempts):
            if not self.is_app(observation):
                route()
            else:
                self.key("KEYCODE_BACK")
                self.sleep(0.35)
            observation, _ = self.observe("restore-probe", shot=False)
            if tuple(observation["screen"]) == tuple(baseline["screen"]):
                return True
        return False

    def resolve_control(self, control, seen_index):
        """Re-find a control in a fresh tree by label + class + occurrence."""
        root, _, _ = self.dump_tree()
        if root is None:
            return None
        want = norm(control["label"])
        matches = [node for node in root.walk()
                   if node.clickable and node.enabled and norm(node.label) == want]
        if not matches:
            matches = [node for node in root.walk()
                       if node.clickable and node.enabled and want in norm(node.label)]
        if not matches:
            return None
        index = min(seen_index, len(matches) - 1)
        return matches[index]

    def sweep_screen(self, screen, route, max_controls=40, skip_patterns=(),
                     forbid=()):
        name = "sweep:%s" % screen
        ok_route, why = route()
        if not ok_route:
            self.add_check(name, FAIL, "could not reach the screen: %s" % why)
            return False
        baseline, base_root = self.observe("sweep-%s-base" % screen, shot=True)
        controls = visible_controls(base_root, self.width, self.height)
        skipped = []
        results = []
        failures = []
        leaks = []
        blocked = []
        tapped = 0

        for control in controls:
            if tapped >= max_controls:
                break
            label = control["label"]
            if forbid:
                for pattern in forbid:
                    if re.search(pattern, label, re.IGNORECASE):
                        failures.append({"label": label, "why": "forbidden label on screen"})
            if control.get("selected"):
                skipped.append({"label": label,
                                "why": "already selected: tapping it opens nothing by definition"})
                continue
            if label_matches(label, list(skip_patterns), regex=True):
                skipped.append({"label": label, "why": "leaves the app (skip list)"})
                continue
            if label_matches(label, COMMIT_WORDS):
                skipped.append({"label": label, "why": "writes data (never tapped by the sweep)"})
                continue

            if not self.restore_to(baseline, route):
                self.add_check(name, FAIL,
                               "could not get back to the screen after tapping '%s'; "
                               "the sweep cannot continue safely" % label,
                               {"skipped": skipped, "results": results})
                return False

            node = self.resolve_control(control, 0)
            if node is None:
                skipped.append({"label": label, "why": "control disappeared before its turn"})
                continue
            cx, cy = node.center
            step_name = "sweep-%s-%02d" % (screen, tapped)
            record, _, _ = self.tap_and_observe(
                step_name, cx, cy, label=label, note="sweep: every visible control")
            tapped += 1

            # The lock is a state, not a verdict: neither a pass nor a failure,
            # and tap_and_observe has already dismissed the prompt.
            if record["verdict"] == "blocked_by_lock":
                blocked.append({"label": label, "why": record["why"],
                                "step": step_name})
                continue

            # Never confirm a destructive dialog: record it, then back out.
            dismissed = None
            if any(label_matches(text, DESTRUCTIVE_WORDS) or
                   label_matches(text, ["تأكيد", "موافق", "نعم"]) for text in record["new_labels"]):
                self.key("KEYCODE_BACK")
                self.sleep(0.3)
                dismissed = "dialog dismissed with BACK (not confirmed)"

            passed, verdict = self.judge_tap(record)
            if not passed and label_matches(label, TAB_LABELS) and \
                    verdict in ("silent", "refused"):
                # Tapping the tab you are already on is the one tap with nothing
                # to open. The tab's own screen is checked by the tab's check.
                skipped.append({"label": label,
                                "why": "tab already active (%s): nothing to open" % verdict})
                continue
            if forbid:
                for probe in record["probes"] + [record["after"], record["before"]]:
                    for pattern in forbid:
                        for text in probe.get("texts", []):
                            if re.search(pattern, text):
                                leaks.append({"label": label, "ms": probe.get("offset_ms"),
                                              "text": text, "pattern": pattern})
            results.append({
                "label": label,
                "verdict": verdict,
                "passed": passed,
                "ms_to_change": record["ms_to_change"],
                "before_activity": record["before"]["top_activity"],
                "after_activity": record["after"]["top_activity"],
                "start_lines": [s["component"] for s in record["start_lines"]],
                "new_labels": record["new_labels"][:6],
                "dismissed": dismissed,
                "step": step_name,
            })
            if not passed:
                failures.append({
                    "label": label, "verdict": verdict,
                    "why": record["why"],
                    "step": step_name,
                    "ms_to_change": record["ms_to_change"],
                })

        restored = self.restore_to(baseline, route)
        if not restored:
            failures.append({"label": "-", "verdict": "left_dirty",
                             "why": "the sweep ended on a different screen and could not "
                                    "get back", "step": None})

        if leaks:
            self.add_check(name, FAIL,
                           "%d forbidden text(s) appeared while sweeping; first: %r at %sms"
                           % (len(leaks), leaks[0]["text"], leaks[0]["ms"]),
                           {"leaks": leaks[:20], "results": results, "skipped": skipped})
            return False

        detail = "%d control(s) tapped, %d skipped" % (tapped, len(skipped))
        if blocked:
            detail += "; %d reached the lock (not counted as a failure)" % len(blocked)
        if failures:
            detail += "; %d silent or refused: %s" % (
                len(failures), ", ".join(sorted({f["label"] for f in failures})))
        if blocked and len(blocked) == tapped:
            detail += " - every tap hit the lock, so this sweep proves nothing " \
                      "about the screen behind it"
        self.add_check(name, FAIL if failures else PASS, detail, {
            "results": results, "skipped": skipped, "failures": failures,
            "blocked_by_lock": blocked,
            "baseline_activity": baseline["top_activity"],
        })
        return not failures


# ---------------------------------------------------------------------------
# Seeding (opt-in, writes)
# ---------------------------------------------------------------------------

class SeedMixin:
    def seed_patient(self):
        """Create one patient through the UI so the patient-row check has a row.

        This is the only path in this file that writes to the database, it needs
        --seed AND --allow-writes, and it types ASCII only because
        `adb shell input text` cannot type Arabic reliably.
        """
        if not self.allow_writes:
            self.add_check("seed", SKIP,
                           "--seed was given without --allow-writes; nothing written")
            return False
        self.ensure_app_foreground()
        self.route_home()
        root, _, _ = self.dump_tree()
        node = find_label(root, "حجز جديد")
        if node is None:
            self.add_check("seed", FAIL, "'حجز جديد' not on screen, cannot seed")
            return False
        target = tap_target(node)
        record, _, _ = self.tap_and_observe("seed-open-booking", target.center[0],
                                            target.center[1], label="حجز جديد",
                                            note="seed: open booking")
        root, _, _ = self.dump_tree()
        fields = [n for n in (root.walk() if root else [])
                  if n.cls.endswith("EditText") and n.enabled and n.width > 0]
        if not fields:
            self.add_check("seed", FAIL, "no editable field on the booking screen",
                           {"texts": tree_texts(root)[:30]})
            return False
        field = fields[0]
        self.tap(*field.center)
        self.sleep(0.3)
        try:
            self.adb.sh('input text "TraceTest"')
        except AdbError as exc:
            self.add_check("seed", FAIL, "could not type the name: %s" % exc)
            return False
        self.sleep(0.3)
        root, _, _ = self.dump_tree()
        save = find_label(root, "حفظ", "إضافة", "تسجيل", "تأكيد", "موافق")
        if save is None:
            self.add_check("seed", FAIL, "no save button on the booking screen",
                           {"texts": tree_texts(root)[:30]})
            return False
        save_target = tap_target(save)
        record, _, _ = self.tap_and_observe("seed-save", save_target.center[0],
                                            save_target.center[1], label=save.label,
                                            note="seed: save booking")
        self.sleep(0.6)
        self.route_home()
        rows = self.patient_rows()
        ok = bool(rows)
        self.add_check("seed", PASS if ok else FAIL,
                       "typed an ASCII name and saved through the UI; "
                       "%d row(s) visible afterwards" % len(rows),
                       {"save_verdict": record["verdict"],
                        "save_start_lines": [s["component"] for s in record["start_lines"]],
                        "rows": rows[:3]})
        return ok


# ---------------------------------------------------------------------------
# Summary
# ---------------------------------------------------------------------------

def git_commit():
    for key in ("GITHUB_SHA", "CI_COMMIT_SHA"):
        value = os.environ.get(key)
        if value:
            return value
    try:
        out = subprocess.run(["git", "rev-parse", "HEAD"], stdout=subprocess.PIPE,
                             stderr=subprocess.PIPE, timeout=10)
        if out.returncode == 0:
            return out.stdout.decode("utf-8", "replace").strip()
    except (OSError, subprocess.SubprocessError):
        pass
    return "unknown"


def write_summary(trace, out_dir, commit, started_at, setup_error=None):
    failed = [c for c in trace.checks if c["status"] == FAIL]
    passed = [c for c in trace.checks if c["status"] == PASS]
    skipped = [c for c in trace.checks if c["status"] in (SKIP, NOT_VERIFIED)]
    unverified = [c for c in trace.checks if c["status"] == NOT_VERIFIED]
    if failed or setup_error:
        overall = "FAIL"
    elif unverified:
        overall = "INCOMPLETE"
    else:
        overall = "PASS"

    lines = []
    lines.append("# Device trace - My clinic (%s)" % trace.pkg)
    lines.append("")
    lines.append("- commit: `%s`" % commit)
    lines.append("- device: %s (API %s), %s" % (
        trace.device.get("model") or "?", trace.device.get("api") or "?",
        trace.device.get("wm_size") or "?"))
    lines.append("- build: versionName %s" % (trace.device.get("version") or "unknown"))
    if getattr(trace, "apk_sha256", None):
        lines.append("- APK sha256: `%s`" % trace.apk_sha256)
    lines.append("- serial: %s" % (trace.adb.serial or "default device"))
    lines.append("- started: %s" % started_at)
    lines.append("- finished: %s" % now_iso())
    lines.append("- **result: %s** (%d PASS, %d FAIL, %d skipped/not verified)"
                 % (overall, len(passed), len(failed), len(skipped)))
    if setup_error:
        lines.append("- setup error: %s" % setup_error)
    if overall == "INCOMPLETE":
        lines.append("- INCOMPLETE is not a pass: a check that could not be verified "
                     "keeps the gate closed (exit 1), and the reason is in its row.")
    lines.append("")
    lines.append("## Checks")
    lines.append("")
    lines.append("| check | result | detail |")
    lines.append("|---|---|---|")
    for check in trace.checks:
        lines.append("| `%s` | **%s** | %s |" % (
            check["check"], check["status"],
            check["detail"].replace("|", "/").replace("\n", " ")))
    lines.append("")

    misses = [check for check in trace.checks
              if (check["evidence"] or {}).get("label_misses", {}).get("missing")]
    if misses:
        lines.append("## Labels that did not match")
        lines.append("")
        lines.append("The driver looks for the app's own words. When one is not there, "
                     "this is what the screen actually said, so the fix is one constant "
                     "at the top of `tools/trace.py` (TAB_LABELS, PATIENT_FILE_MARKERS, "
                     "BOOKING_MARKERS, REPORTS_MARKERS) instead of a guess.")
        lines.append("")
        lines.append("| check | expected but not on screen | what the screen said |")
        lines.append("|---|---|---|")
        for check in misses:
            report = check["evidence"]["label_misses"]
            lines.append("| `%s` | %s | %s |" % (
                check["check"],
                ", ".join(report.get("missing") or []).replace("|", "/"),
                " / ".join((report.get("visible") or [])[:12]).replace("|", "/")))
        lines.append("")

    locked = [step for step in trace.steps if step["verdict"] == "blocked_by_lock"]
    if locked:
        lines.append("## Taps that reached the lock")
        lines.append("")
        lines.append("The lock is a state, not a verdict (SPEC rule 4): these taps were "
                     "neither passed nor failed, the prompt was dismissed, and the driver "
                     "never tries to satisfy it.")
        lines.append("")
        lines.append("| step | control | why |")
        lines.append("|---|---|---|")
        for step in locked[:40]:
            lines.append("| `%s` | %s | %s |" % (
                step["step"], step["label"] or "-", step["why"].replace("|", "/")))
        lines.append("")

    if trace.steps:
        lines.append("## What the verdicts mean")
        lines.append("")
        lines.append("| verdict | meaning | where the fix is |")
        lines.append("|---|---|---|")
        lines.append("| `navigated` | a different activity is in front | none |")
        lines.append("| `navigated_in_place` | a START line fired and the tree changed | none |")
        lines.append("| `dialog_or_message` | no START line; the tree changed and said "
                     "something new (an in-app route in a single-Activity Compose app, "
                     "or a dialog) | none, unless the text is an error |")
        lines.append("| `crashed` | the app died in the tap's window (am_crash) | "
                     "the crash, from the stack trace in the window's logcat |")
        lines.append("| `opened_and_closed` | START fired, an activity was created and "
                     "finished in the same window, screen unchanged | the screen closed "
                     "itself in the moment it opened (SPEC rule 3) |")
        lines.append("| `refused` | **a START line fired and nothing on screen changed** | "
                     "the screen's gate: it must say why and offer a fix (SPEC rule 2) |")
        lines.append("| `changed_silently` | the tree changed and nothing new was said | "
                     "the screen changed state without telling the user |")
        lines.append("| `silent` | **no START line, no tree change, nothing said** | the "
                     "click handler: the tap never asked for anything |")
        lines.append("| `blocked_by_lock` | the tap landed on the fingerprint/keyguard "
                     "prompt | nothing: the lock is not a verdict |")
        lines.append("")
        lines.append("`refused` and `silent` are different bugs with different fixes, which "
                     "is why every tap carries its logcat window: `refused` means the intent "
                     "left and the activity turned it down, `silent` means no intent was ever "
                     "built. A single-Activity Compose app navigates in-app without a START "
                     "line by design; there the tree change is the evidence.")
        lines.append("")

    silent = [s for s in trace.steps
              if s["verdict"] in ("silent", "changed_silently", "refused")
              and not s["step"].startswith(("route-", "seed-", "restore"))]
    if silent:
        lines.append("## Taps that failed to show anything")
        lines.append("")
        lines.append("| step | control | verdict | START fired | why |")
        lines.append("|---|---|---|---|---|")
        for step in silent:
            starts = ", ".join(s["component"] or "?" for s in step["start_lines"]) or "no START line"
            lines.append("| `%s` | %s | %s | %s | %s |" % (
                step["step"], step["label"] or "-", step["verdict"], starts,
                step["why"].replace("|", "/")))
        lines.append("")

    if trace.steps:
        lines.append("## Timing: touch to screen")
        lines.append("")
        lines.append("| step | control | ms | signal | tap cmd ms | poll RTT ms | before -> after |")
        lines.append("|---|---|---|---|---|---|---|")
    for step in trace.steps:
        lines.append("| `%s` | %s | %s | %s | %s | %s | %s -> %s |" % (
            step["step"], step["label"] or "-",
            step["ms_to_change"] if step["ms_to_change"] is not None else "-",
            step["change_signal"] or "-", step["tap_cmd_ms"],
            ",".join(str(x) for x in step["poll_rtt_ms"][:3]) or "-",
            (step["before"]["top_activity"] or "?")[:40],
            (step["after"]["top_activity"] or "?")[:40]))
    lines.append("")
    lines.append("Milliseconds are measured from issuing `input tap` to the first "
                 "observation that differs from the tree/activity before the tap. "
                 "The poll round-trip in the table is the resolution floor: a "
                 "number cannot be finer than the poll that produced it.")
    lines.append("")

    lines.append("## Evidence files")
    lines.append("")
    lines.append("- `trace.json`: every step with the full trees, probes, START lines")
    lines.append("- `shots/`: before and after screenshots per step")
    lines.append("- `logs/`: the logcat window captured around each tap, plus the "
                 "events buffer (am_create_activity / am_finish_activity / am_crash)")
    lines.append("- `trees/`: the raw accessibility dump for every before/after")
    lines.append("")

    lines.append("## Not verified by this run")
    lines.append("")
    lines.append("Written down on purpose: a green run must not be read as more than it is.")
    lines.append("")
    lines.append("- **This is emulator evidence, not a real phone** (SPEC 9.9). "
                 "Touch latency, keyboard behaviour and real-device font metrics differ.")
    lines.append("- Fingerprint / face unlock (SPEC 3.3): an emulator has no enrolled "
                 "biometric and this driver never types a password, so the lock path "
                 "is not exercised here.")
    lines.append("- Permission-gated screens for a second account (REQUIREMENTS 8): "
                 "requires a second signed-in account; this driver runs on one session.")
    lines.append("- Push notifications while the app is locked (SPEC 12): needs a real "
                 "FCM send and a locked device.")
    lines.append("- Google Drive backup, printing, and the WhatsApp hand-off: they leave "
                 "the app or need external accounts.")
    lines.append("- The cloud database is never checked: this driver reads the screen, "
                 "not Firestore, so a write that fails silently is invisible to it.")
    for note in trace.notes:
        lines.append("- %s" % note)
    lines.append("")

    path = os.path.join(out_dir, "summary.md")
    with open(path, "w", encoding="utf-8") as handle:
        handle.write("\n".join(lines) + "\n")
    return path, overall


# ---------------------------------------------------------------------------
# The assembled tracer
# ---------------------------------------------------------------------------

class DeviceTrace(Trace, CheckerMixin, NavigationMixin, ChecksMixin, SweepMixin, SeedMixin):
    """Core plumbing plus the checks. Nothing here knows about a model."""

    def __init__(self, *args, allow_writes=False, **kwargs):
        super().__init__(*args, **kwargs)
        self.allow_writes = allow_writes

    def dump_json(self, path):
        payload = {
            "package": self.pkg,
            "device": self.device,
            "checks": self.checks,
            "steps": self.steps,
            "notes": self.notes,
        }
        with open(path, "w", encoding="utf-8") as handle:
            json.dump(payload, handle, ensure_ascii=False, indent=1)
        return path


# ---------------------------------------------------------------------------
# CLI
# ---------------------------------------------------------------------------

DEFAULT_SCREENS = ["home", "patient_file", "booking", "reports"]
ALL_TOKENS = ["app_icon", "patient_row", "new_booking", "reports", "sweep"]


def parse_probes(value):
    out = []
    for part in str(value).split(","):
        part = part.strip()
        if part:
            out.append(int(part))
    return tuple(sorted(out)) or (200, 500)


def build_parser():
    parser = argparse.ArgumentParser(
        description="Deterministic device trace for My clinic. No model in the loop.")
    parser.add_argument("--out", default=os.environ.get("TRACE_OUT", "results"),
                        help="evidence directory (default: $TRACE_OUT or results)")
    parser.add_argument("--apk", default=os.environ.get("TRACE_APK"),
                        help="APK to install with `adb install -r` first "
                             "(default: $TRACE_APK)")
    parser.add_argument("--record", action="store_true",
                        help="also screenrecord the run (best effort, one mp4)")
    parser.add_argument("--app-error-log", default="",
                        help="path inside the app of its own error log, read with "
                             "run-as as a diagnostic only (never a verdict)")
    parser.add_argument("--serial", default=os.environ.get("ANDROID_SERIAL"),
                        help="adb serial; defaults to $ANDROID_SERIAL or the only device")
    parser.add_argument("--adb", default="adb", help="adb binary (default: adb)")
    parser.add_argument("--package", default=PKG, help="package id (default: %s)" % PKG)
    parser.add_argument("--label", default=APP_LABEL, help="launcher label (default: %s)" % APP_LABEL)
    parser.add_argument("--only", default="", help="comma list: %s, sweep:home, ..." % ",".join(ALL_TOKENS))
    parser.add_argument("--screens", default=",".join(DEFAULT_SCREENS),
                        help="screens to sweep (default: %s)" % ",".join(DEFAULT_SCREENS))
    parser.add_argument("--max-controls", type=int, default=40,
                        help="max controls tapped per screen in the sweep")
    parser.add_argument("--sweep-skip", default=DEFAULT_SWEEP_SKIP,
                        help="regex of controls the sweep must not tap (leaves the app)")
    parser.add_argument("--forbid", action="append", default=[],
                        help="text that must never appear (patient name, amount); repeatable")
    parser.add_argument("--settle-ms", type=int, default=1500,
                        help="how long to wait for the screen to stop changing")
    parser.add_argument("--probes", default="200,500",
                        help="leak probe offsets in ms from the touch (default: 200,500)")
    parser.add_argument("--seed", action="store_true",
                        help="create one patient through the UI before the checks")
    parser.add_argument("--allow-writes", action="store_true",
                        help="required for --seed; the only path that writes data")
    parser.add_argument("--launch-fallback", action="store_true",
                        help="if the launcher icon cannot be found, launch with monkey "
                             "and mark the icon path NOT verified")
    parser.add_argument("--selftest", action="store_true",
                        help="run the built-in checks against a fake device (no adb needed)")
    return parser


def select_tokens(value):
    tokens = [t.strip() for t in (value or "").split(",") if t.strip()]
    if not tokens:
        return set(ALL_TOKENS + ["sweep:" + s for s in DEFAULT_SCREENS])
    out = set()
    for token in tokens:
        if token == "all":
            out |= set(ALL_TOKENS) | {"sweep:" + s for s in DEFAULT_SCREENS}
        elif token.startswith("sweep:"):
            out.add(token)
        else:
            out.add(token)
    return out


def run(args):
    started_at = now_iso()
    os.makedirs(args.out, exist_ok=True)
    adb = Adb(args.serial, args.adb)
    trace = DeviceTrace(
        adb, args.out, package=args.package, label=args.label,
        settle_ms=args.settle_ms, probes=parse_probes(args.probes),
        log=lambda message: print(message, flush=True),
        allow_writes=args.allow_writes,
    )
    commit = git_commit()

    trace.error_log_path = args.app_error_log or None
    setup_error = None
    try:
        adb.sh("wait-for-device")
    except AdbError as exc:
        setup_error = "no usable device: %s" % exc

    if setup_error is None and args.apk:
        try:
            with open(args.apk, "rb") as handle:
                digest = hashlib.sha256(handle.read()).hexdigest()
            out, _ = adb.install(args.apk)
        except (OSError, AdbError) as exc:
            setup_error = "could not install the APK: %s" % exc
        else:
            if "Success" not in out:
                setup_error = "adb install failed: %s" % out.strip()[:300]
            else:
                trace.apk_sha256 = digest
                print("installed %s (sha256 %s)" % (args.apk, digest[:16]), flush=True)
    if setup_error is None:
        try:
            trace.prepare()
        except AdbError as exc:
            setup_error = "could not read device info: %s" % exc
    if setup_error is None and not trace.app_installed():
        setup_error = "%s is not installed on the device" % args.package

    if setup_error:
        trace.add_check("setup", FAIL, setup_error)
        write_summary(trace, args.out, commit, started_at, setup_error=setup_error)
        trace.dump_json(os.path.join(args.out, "trace.json"))
        print("SETUP FAILED: %s" % setup_error, file=sys.stderr)
        return 2

    if args.record:
        try:
            adb.record_start()
        except (AdbError, OSError) as exc:
            trace.notes.append("screenrecord did not start: %s" % exc)

    tokens = select_tokens(args.only)
    wanted = lambda name: name in tokens

    def guarded(name, fn, *fn_args, **fn_kwargs):
        try:
            return fn(*fn_args, **fn_kwargs)
        except AdbError as exc:
            trace.add_check(name, FAIL, "adb failed: %s" % exc)
        except Exception as exc:  # a crash must read as a FAIL, never as silence
            trace.add_check(name, FAIL, "driver crashed: %s: %s"
                            % (type(exc).__name__, exc))
        return False

    try:
        if args.seed:
            guarded("seed", trace.seed_patient)
        if wanted("app_icon"):
            guarded("app_icon", trace.check_app_icon,
                    allow_fallback=args.launch_fallback)
        if trace._first_screen is not None:
            guarded("session", trace.check_session, trace._first_screen)
        if wanted("patient_row"):
            guarded("patient_row", trace.check_patient_row)
        if wanted("new_booking"):
            guarded("new_booking", trace.check_new_booking)
        if wanted("reports"):
            guarded("reports", trace.check_reports)

        routes = {
            "home": trace.route_home,
            "patient_file": trace.route_patient_file,
            "booking": trace.route_booking,
            "reports": trace.route_reports,
        }
        for screen in [s.strip() for s in args.screens.split(",") if s.strip()]:
            if not (wanted("sweep") or wanted("sweep:" + screen)):
                continue
            route = routes.get(screen)
            if route is None:
                trace.add_check("sweep:%s" % screen, SKIP, "unknown screen")
                continue
            guarded("sweep:%s" % screen, trace.sweep_screen, screen, route,
                    max_controls=args.max_controls,
                    skip_patterns=[args.sweep_skip],
                    forbid=args.forbid)
    finally:
        trace.close()
        if args.record:
            path = os.path.join(args.out, "screenrecord.mp4")
            if adb.record_stop(path):
                print("recording: %s" % path, flush=True)
            else:
                trace.notes.append("the screen recording could not be pulled off "
                                   "the device")
        summary_path, overall = write_summary(trace, args.out, commit, started_at)
        trace.dump_json(os.path.join(args.out, "trace.json"))
        print("\nsummary: %s\nresult: %s" % (summary_path, overall), flush=True)

    failed = [c for c in trace.checks if c["status"] == FAIL]
    unverified = [c for c in trace.checks if c["status"] == NOT_VERIFIED]
    return 0 if not failed and not unverified else 1


def main(argv=None):
    args = build_parser().parse_args(argv)
    if args.selftest:
        return run_selftest()
    return run(args)




# ---------------------------------------------------------------------------
# Selftest: a fake device, so the driver's own logic is proven without an
# emulator. `python3 tools/trace.py --selftest` must print every line PASS.
# ---------------------------------------------------------------------------

from xml.sax.saxutils import quoteattr


def fake_node(text="", desc="", cls="android.widget.TextView", b=(0, 0, 0, 0),
              clickable=False, scrollable=False, enabled=True, selected=False,
              rid="", children=""):
    return (
        '<node index="0" text=%s resource-id=%s class=%s '
        'package="com.drbadr.myclinic" content-desc=%s clickable="%s" '
        'enabled="%s" scrollable="%s" selected="%s" bounds="[%d,%d][%d,%d]">%s</node>'
        % (quoteattr(text), quoteattr(rid), quoteattr(cls), quoteattr(desc),
           "true" if clickable else "false", "true" if enabled else "false",
           "true" if scrollable else "false", "true" if selected else "false",
           b[0], b[1], b[2], b[3], children)
    )


def fake_tabs(active=None):
    out = []
    x = 0
    for label in TAB_LABELS:
        out.append(fake_node(text=label, b=(x, 2200, x + 108, 2400),
                             clickable=True, cls="android.widget.Button",
                             selected=(label == active)))
        x += 108
    return "".join(out)


def fake_launcher():
    return "".join([
        fake_node(desc="Phone", b=(80, 400, 360, 680), clickable=True),
        fake_node(desc="My clinic", b=(80, 800, 360, 1080), clickable=True),
        fake_node(desc="Camera", b=(80, 1200, 360, 1480), clickable=True),
    ])


def fake_home():
    rows = "".join([
        fake_node(text="احمد علي", b=(80, 760, 1000, 900), clickable=True),
        fake_node(text="منى سعيد", b=(80, 920, 1000, 1060), clickable=True),
    ])
    return "".join([
        fake_node(text="د. محمود بدر", b=(0, 100, 880, 200)),
        fake_node(text="تحديث", b=(900, 100, 1060, 200), clickable=True),
        fake_node(text="حجز جديد", b=(80, 420, 520, 540), clickable=True),
        fake_node(text="تحصيل", b=(560, 420, 1000, 540), clickable=True),
        fake_node(cls="androidx.recyclerview.widget.RecyclerView", b=(80, 700, 1000, 1300),
                  scrollable=True, children=rows),
        fake_tabs(active="الرئيسية"),
    ])


def fake_lock():
    return "".join([
        fake_node(text="بصمة الإصبع", b=(0, 300, 1080, 400)),
        fake_node(text="استخدم البصمة أو ادخل بالباسورد", b=(0, 420, 1080, 500)),
        fake_node(text="إلغاء", b=(80, 1800, 1000, 1900), clickable=True),
    ])


def fake_patient(bare=False):
    if bare:
        return "".join([
            fake_node(text="احمد علي", b=(0, 100, 880, 200)),
            fake_node(text="رجوع", b=(900, 100, 1060, 200), clickable=True),
            fake_tabs(active="المرضى"),
        ])
    return "".join([
        fake_node(text="احمد علي", b=(0, 100, 880, 200)),
        fake_node(text="الرصيد", b=(800, 300, 1000, 360)),
        fake_node(text="150", b=(800, 360, 1000, 420)),
        fake_node(text="تعديل الفلوس", b=(80, 600, 520, 720), clickable=True),
        fake_node(text="خلص الحساب", b=(560, 600, 1000, 720), clickable=True),
        fake_node(text="مسح ملف المريض", b=(80, 760, 520, 880), clickable=True),
        fake_node(text="واتساب", b=(560, 760, 1000, 880), clickable=True),
        fake_node(text="الزيارات", b=(0, 1000, 1080, 1060)),
        fake_node(text="رجوع", b=(900, 100, 1060, 200), clickable=True),
        fake_tabs(active="المرضى"),
    ])


def fake_booking():
    return "".join([
        fake_node(text="حجز جديد", b=(0, 100, 880, 200)),
        fake_node(text="اسم المريض", b=(0, 300, 1080, 360)),
        fake_node(cls="android.widget.EditText", b=(80, 380, 1000, 480), clickable=True),
        fake_node(text="تليفون", b=(0, 520, 1080, 580)),
        fake_node(cls="android.widget.EditText", b=(80, 600, 1000, 700), clickable=True),
        fake_node(text="حفظ", b=(80, 1800, 1000, 1920), clickable=True),
        fake_node(text="إلغاء", b=(80, 1960, 1000, 2080), clickable=True),
        fake_tabs(active="الحجوزات"),
    ])


def fake_login():
    return "".join([
        fake_node(text="My clinic", b=(0, 100, 1080, 200)),
        fake_node(text="البريد الإلكتروني", b=(0, 300, 1080, 360)),
        fake_node(cls="android.widget.EditText", b=(80, 380, 1000, 480), clickable=True),
        fake_node(text="كلمة السر", b=(0, 520, 1080, 580)),
        fake_node(cls="android.widget.EditText", b=(80, 600, 1000, 700), clickable=True),
        fake_node(text="دخول", b=(80, 800, 1000, 920), clickable=True),
        fake_node(text="نسيت كلمة السر", b=(80, 960, 1000, 1040), clickable=True),
        fake_node(text="مساعد جديد؟ اعمل حساب", b=(80, 1080, 1000, 1160), clickable=True),
    ])


def fake_reports():
    return "".join([
        fake_node(text="التقارير", b=(0, 100, 880, 200)),
        fake_node(text="النهاردة", b=(80, 300, 400, 420), clickable=True),
        fake_node(text="الأسبوع", b=(420, 300, 740, 420), clickable=True),
        fake_node(text="الشهر", b=(760, 300, 1080, 420), clickable=True),
        fake_node(text="صافي", b=(800, 900, 1000, 960)),
        fake_node(text="الدخل", b=(800, 1000, 1000, 1060)),
        fake_node(text="المصروفات", b=(800, 1100, 1000, 1160)),
        fake_tabs(active="التقارير"),
    ])


FAKE_SCREENS = {
    "lock": fake_lock,
    "login": fake_login,
    "launcher": fake_launcher,
    "home": fake_home,
    "patient": fake_patient,
    "booking": fake_booking,
    "reports": fake_reports,
}

FAKE_ACTIVITIES = {
    "lock": "com.android.systemui/.biometric.BiometricPrompt",
    "login": "com.drbadr.myclinic/.ui.LoginActivity",
    "launcher": "com.google.android.apps.nexuslauncher/.NexusLauncherActivity",
    "home": "com.drbadr.myclinic/.MainActivity",
    "patient": "com.drbadr.myclinic/.ui.PatientActivity",
    "booking": "com.drbadr.myclinic/.ui.BookingActivity",
    "reports": "com.drbadr.myclinic/.ui.ReportsActivity",
}

FAKE_TABS_TO = {
    norm("الرئيسية"): "home",
    norm("التقارير"): "reports",
}


class FakeLogStream:
    """The fake device's logcat: an offset into a list instead of a file."""

    def __init__(self, fake, buffer_name):
        self.fake = fake
        self.buffer_name = buffer_name
        self.closed = False

    def _lines(self):
        return self.fake.logcat if self.buffer_name == "main" else self.fake.events

    def mark(self):
        return len(self._lines())

    def since(self, mark):
        return "\n".join(self._lines()[mark or 0:])

    def stop(self):
        self.closed = True


class FakeAdb:
    """A device that answers the way an emulator does, so the driver's logic
    (matching, timing, verdicts, restore, summary) is testable here."""

    def __init__(self, silent=(), refused=(), login=False, closed=(), crash=(),
                 lock=(), bare_patient=False):
        self.login = login
        self.lock_labels = {norm(x) for x in lock}
        self.bare_patient = bare_patient
        self.screen = "launcher"
        self.dialog = None
        self.logcat = []
        self.events = []
        self.closed = {norm(c) for c in closed}
        self.crash = {norm(c) for c in crash}
        self.typed = []
        self.taps = []
        self.silent = {norm(s) for s in silent}
        self.refused = {norm(r) for r in refused}
        self.serial = None

    # -- rendering ---------------------------------------------------------
    def xml(self):
        if self.screen == "patient":
            inner = fake_patient(bare=self.bare_patient)
        else:
            inner = FAKE_SCREENS[self.screen]()
        if self.dialog:
            inner += fake_node(text=self.dialog, b=(80, 1000, 1000, 1140),
                               clickable=True, cls="android.widget.TextView")
        root = fake_node(cls="android.widget.FrameLayout", b=(0, 0, 1080, 2400),
                         children=inner)
        return '<?xml version="1.0" encoding="UTF-8"?><hierarchy rotation="0">%s</hierarchy>' % root

    def png(self):
        tag = "%s|%s" % (self.screen, self.dialog or "")
        return b"\x89PNG\r\n\x1a\n" + tag.encode("utf-8")

    def activity_line(self):
        return ("  topResumedActivity=ActivityRecord{1a2b3c u0 %s t42}"
                % FAKE_ACTIVITIES[self.screen])

    def focus_line(self):
        return "  mCurrentFocus=Window{1a2b3c u0 %s}" % FAKE_ACTIVITIES[self.screen]

    # -- input -------------------------------------------------------------
    def node_at(self, x, y):
        root, _ = parse_tree(self.xml())
        hits = [n for n in root.walk()
                if n.clickable and n.contains_point(x, y) and n.width and n.height]
        if not hits:
            return None
        hits.sort(key=lambda n: n.width * n.height)
        return hits[0]

    def do_tap(self, x, y):
        node = self.node_at(x, y)
        if node is None:
            self.taps.append((x, y, None))
            return
        label = node.label
        self.taps.append((x, y, label))
        self.apply(label)

    def apply(self, label):
        lab = norm(label)
        self.logcat.append(
            "12-23 22:00:00.100  1000  1000 I ClinicApp: navigated to %s" % (label or "-"))
        if self.dialog:
            return
        if lab in self.silent:
            return
        if lab in self.lock_labels:
            self.screen = "lock"
            self.dialog = None
            return
        if lab in self.crash:
            self.events.append("12-23 22:00:00.160  1234  1300 I am_crash: "
                               "[0,1234,567,com.drbadr.myclinic,0,java.lang.IllegalStateException,"
                               "boom,Clinic.kt,42]")
            return
        if lab in self.closed:
            self.events.append("12-23 22:00:00.150  1234  1300 I am_create_activity: "
                               "[0,1234,567,com.drbadr.myclinic/.ui.Stuck,"
                               "android.intent.action.MAIN,NULL,NULL,270532608]")
            self.events.append("12-23 22:00:00.180  1234  1300 I am_finish_activity: "
                               "[0,1234,567,com.drbadr.myclinic/.ui.Stuck,"
                               "app-request,0]")
            self.logcat.append(
                "12-23 22:00:00.150  1234  1300 I ActivityTaskManager: START u0 "
                "{act=android.intent.action.MAIN cmp=com.drbadr.myclinic/.ui.Stuck} "
                "from uid 10123")
            return
        if lab in self.refused:
            self.logcat.append(
                "12-23 22:00:00.150  1234  1300 I ActivityTaskManager: START u0 "
                "{act=android.intent.action.VIEW cmp=com.drbadr.myclinic/.ui.Stuck (has extras)} "
                "from uid 10123")
            return
        if self.screen == "launcher" and lab == norm("My clinic"):
            if self.login:
                self.goto("login", "com.drbadr.myclinic/.ui.LoginActivity")
            else:
                self.goto("home", "com.drbadr.myclinic/.MainActivity")
            return
        if lab == norm("احمد علي"):
            self.goto("patient", "com.drbadr.myclinic/.ui.PatientActivity")
            return
        if lab == norm("حجز جديد"):
            self.goto("booking", "com.drbadr.myclinic/.ui.BookingActivity")
            return
        if lab in (norm("رجوع"), norm("إلغاء")):
            self.goto("home", "com.drbadr.myclinic/.MainActivity")
            return
        if label_matches(label, DESTRUCTIVE_WORDS):
            self.dialog = "متأكد؟ المسح نهائي — حذف / إلغاء"
            return
        if lab in FAKE_TABS_TO:
            target = FAKE_TABS_TO[lab]
            if target == self.screen:
                return
            self.goto(target, FAKE_ACTIVITIES[target].replace("com.drbadr.myclinic/.", "com.drbadr.myclinic/."))
            return
        self.dialog = "قريباً"

    def goto(self, screen, component):
        self.screen = screen
        self.dialog = None
        self.events.append("12-23 22:00:00.150  1234  1300 I am_create_activity: "
                           "[0,1234,567,%s,android.intent.action.MAIN,NULL,NULL,270532608]"
                           % component)
        self.logcat.append(
            "12-23 22:00:00.150  1234  1300 I ActivityTaskManager: START u0 "
            "{act=android.intent.action.MAIN cmp=%s (has extras)} from uid 10123" % component)

    def back(self):
        if self.screen == "lock":
            self.screen = "home"
            self.dialog = None
            return
        if self.dialog:
            self.dialog = None
        elif self.screen == "home":
            self.screen = "launcher"
        elif self.screen in FAKE_SCREENS:
            self.screen = "home"
        self.logcat.append("12-23 22:00:00.200  1234  1300 I ActivityTaskManager: "
                           "finishActivity")

    # -- the adb surface the tracer uses ----------------------------------
    def respond(self, cmd, binary=False):
        if cmd.startswith("getprop ro.product.model"):
            return "sdk_gphone64_x86_64\n", 6.0
        if cmd.startswith("getprop ro.build.version.sdk"):
            return "34\n", 6.0
        if cmd == "wm size":
            return "Physical size: 1080x2400\n", 6.0
        if cmd == "wm density":
            return "Physical density: 440\n", 6.0
        if cmd.startswith("wait-for-device"):
            return "", 6.0
        if cmd.startswith("pm list packages"):
            return "package:com.drbadr.myclinic\n", 6.0
        if cmd.startswith("rm -f"):
            return "", 2.0
        if cmd.startswith("uiautomator dump"):
            return "UI hierchary dumped to: /sdcard/trace_dump.xml\n", 25.0
        if cmd.startswith("cat /sdcard"):
            return self.xml(), 15.0
        if cmd.startswith("screencap"):
            return self.png(), 35.0
        if cmd.startswith("logcat -c"):
            self.logcat = []
            return "", 6.0
        if cmd.startswith("logcat -d"):
            return "\n".join(self.logcat), 10.0
        if cmd.startswith("dumpsys activity"):
            return self.activity_line(), 14.0
        if cmd.startswith("dumpsys window"):
            return self.focus_line(), 14.0
        if cmd.startswith("input tap"):
            parts = cmd.split()
            self.do_tap(int(parts[2]), int(parts[3]))
            return "", 45.0
        if cmd.startswith("input keyevent 4") or cmd.startswith("input keyevent KEYCODE_BACK"):
            self.back()
            return "", 35.0
        if cmd.startswith("input keyevent 3") or cmd.startswith("input keyevent KEYCODE_HOME"):
            self.screen = "launcher"
            self.dialog = None
            return "", 35.0
        if cmd.startswith("input text"):
            self.typed.append(cmd)
            return "", 20.0
        if cmd.startswith("input swipe"):
            return "", 35.0
        if cmd.startswith("am force-stop"):
            self.screen = "launcher"
            self.dialog = None
            return "", 20.0
        if cmd.startswith("run-as"):
            return "cat: %s: No such file or directory\n" % (cmd.split()[-1]), 8.0
        if cmd.startswith("dumpsys package"):
            return "    versionName=1.2.99\n", 10.0
        if cmd.startswith("monkey"):
            self.screen = "home"
            return "", 20.0
        raise AdbError("fake device does not know: %r" % cmd)

    def sh(self, *args, **kwargs):
        return self.respond(" ".join(str(a) for a in args), kwargs.get("binary", False))

    def exec_out(self, *args, **kwargs):
        return self.respond(" ".join(str(a) for a in args), kwargs.get("binary", False))

    def open_log_stream(self, path, buffer_name="main"):
        return FakeLogStream(self, buffer_name)

    def install(self, apk_path):
        return "Success\n", 50.0

    def record_start(self, remote="/sdcard/trace_record.mp4"):
        self.recording = True

    def record_stop(self, out_path):
        self.recording = False
        return None


def _selftest_trace(fake, out_dir):
    import shutil as _shutil
    _shutil.rmtree(out_dir, ignore_errors=True)
    trace = DeviceTrace(fake, out_dir, settle_ms=60, probes=(10, 20),
                        fast=True, log=lambda m: None)
    trace.prepare()
    return trace


def run_selftest():
    results = []

    def check(name, condition, detail=""):
        results.append((name, bool(condition), detail))
        print("%s  %s%s" % ("PASS" if condition else "FAIL", name,
                            ("  (%s)" % detail) if detail and not condition else ""))
        return bool(condition)

    # 1. tree parsing and Arabic matching
    fake = FakeAdb()
    fake.screen = "home"
    root, error = parse_tree(fake.xml())
    check("parses a dump", root is not None and error is None, str(error))
    node = find_label(root, "حجز جديد")
    check("finds an Arabic label", node is not None and node.bounds == (80, 420, 520, 540),
          str(node.bounds if node else None))
    check("normalises hamza", norm("الإعدادات") == norm("الاعدادات"))
    check("normalises ta-marbuta", norm("الرئيسية") == norm("الرئيسيه"))
    check("bounds parse", parse_bounds("[80,420][520,540]") == (80, 420, 520, 540))
    check("empty dump is an error, not a crash", parse_tree("")[0] is None)

    # 2. verdicts
    before = {"top_activity": "a/.A", "tree_hash": "h1"}
    check("navigated", Trace.classify(before, {"top_activity": "a/.B", "tree_hash": "h2"},
                                      [{"component": "a/.B"}], [])["verdict"] == "navigated")
    check("refused: START fired, nothing changed",
          Trace.classify(before, {"top_activity": "a/.A", "tree_hash": "h1"},
                         [{"component": "a/.Stuck"}], [])["verdict"] == "refused")
    check("dialog: no START, new text",
          Trace.classify(before, {"top_activity": "a/.A", "tree_hash": "h2"},
                         [], ["مفيش نت"])["verdict"] == "dialog_or_message")
    check("silent: no START, no change",
          Trace.classify(before, {"top_activity": "a/.A", "tree_hash": "h1"},
                         [], [])["verdict"] == "silent")
    check("changed without saying anything",
          Trace.classify(before, {"top_activity": "a/.A", "tree_hash": "h2"},
                         [], [])["verdict"] == "changed_silently")

    # 3. logcat: only system tags count as evidence
    line = ("12-23 22:10:11.123  1234  1300 I ActivityTaskManager: START u0 "
            "{act=android.intent.action.MAIN cmp=com.drbadr.myclinic/.ui.BookingActivity "
            "(has extras)} from uid 10123")
    starts = Trace.start_lines(line)
    check("reads the START line and its component",
          starts and starts[0]["component"] == "com.drbadr.myclinic/.ui.BookingActivity",
          str(starts))
    check("ignores the app's own log tag",
          Trace.start_lines("12-23 I ClinicApp: START u0 {cmp=com.drbadr.myclinic/.Fake}") == [])

    # 4. end to end on the fake device: everything passes
    fake = FakeAdb()
    out = "/tmp/trace-selftest-pass"
    trace = _selftest_trace(fake, out)
    trace.check_app_icon()
    trace.check_patient_row()
    trace.check_new_booking()
    trace.check_reports()
    trace.sweep_screen("home", trace.route_home, max_controls=20,
                       skip_patterns=[DEFAULT_SWEEP_SKIP])
    trace.sweep_screen("patient_file", trace.route_patient_file, max_controls=20,
                       skip_patterns=[DEFAULT_SWEEP_SKIP])
    trace.sweep_screen("booking", trace.route_booking, max_controls=20,
                       skip_patterns=[DEFAULT_SWEEP_SKIP])
    summary, overall = write_summary(trace, out, "selftest", now_iso())
    trace.dump_json(os.path.join(out, "trace.json"))
    by_name = {c["check"]: c for c in trace.checks}
    for name in ("app_icon", "patient_row", "new_booking", "reports",
                 "sweep:home", "sweep:patient_file", "sweep:booking"):
        check("end to end %s passes" % name,
              by_name.get(name, {}).get("status") == "PASS",
              str(by_name.get(name, {}).get("detail"))[:200])
    check("overall result is PASS", overall == "PASS", overall)
    check("summary written", os.path.exists(summary) and
          "result: PASS" in open(summary, encoding="utf-8").read())
    check("screenshots captured",
          os.path.exists(os.path.join(out, "shots", "app_icon-before.png")))
    check("logcat kept per tap",
          os.path.exists(os.path.join(out, "logs", "app_icon.logcat.txt")))
    skipped = {s["label"]: s["why"] for s in
               by_name["sweep:patient_file"]["evidence"]["skipped"]}
    check("sweep skips the WhatsApp hand-off", "واتساب" in skipped, str(skipped))
    booking_skipped = {s["label"]: s["why"] for s in
                       by_name["sweep:booking"]["evidence"]["skipped"]}
    check("sweep never taps a save button",
          any("writes data" in why for why in booking_skipped.values()),
          str(booking_skipped))
    check("sweep records the destructive dialog without confirming it",
          any(r["dismissed"] for r in by_name["sweep:patient_file"]["evidence"]["results"]),
          str([r["label"] for r in by_name["sweep:patient_file"]["evidence"]["results"]]))

    # 5. a silent tap is a FAIL, and the control is named
    fake = FakeAdb(silent=["تحديث"])
    out = "/tmp/trace-selftest-fail"
    trace = _selftest_trace(fake, out)
    trace.check_app_icon()
    ok = trace.sweep_screen("home", trace.route_home, max_controls=20,
                            skip_patterns=[DEFAULT_SWEEP_SKIP])
    summary, overall = write_summary(trace, out, "selftest", now_iso())
    text = open(summary, encoding="utf-8").read()
    check("silent tap fails the sweep", ok is False and overall == "FAIL", overall)
    check("the silent control is named in the summary",
          "تحديث" in text and "silent" in text)
    check("the silent tap is in the summary table",
          "Taps that failed to show anything" in text)

    # 6. a START that changes nothing is 'refused', not 'silent'
    fake = FakeAdb(refused=["تحصيل"])
    out = "/tmp/trace-selftest-refused"
    trace = _selftest_trace(fake, out)
    trace.check_app_icon()
    trace.sweep_screen("home", trace.route_home, max_controls=20,
                       skip_patterns=[DEFAULT_SWEEP_SKIP])
    refused = [c for c in trace.checks if c["check"] == "sweep:home"][0]
    verdicts = {r["label"]: r["verdict"] for r in refused["evidence"]["results"]}
    check("START with no change reads as refused",
          verdicts.get("تحصيل") == "refused", str(verdicts))

    # 7. a build sitting on the login screen says so, once, plainly
    fake = FakeAdb(login=True)
    out = "/tmp/trace-selftest-login"
    trace = _selftest_trace(fake, out)
    trace.check_app_icon()
    session_ok = trace.check_session(trace._first_screen)
    login_check = [c for c in trace.checks if c["check"] == "session"][0]
    check("login screen is reported as a FAIL, not a crash",
          session_ok is False and login_check["status"] == "FAIL")
    check("the login FAIL says what to do",
          "sign in on the emulator" in login_check["detail"])

    # 8. a tap that lands on the lock is blocked_by_lock, not silent, and the
    #    prompt is dismissed without satisfying it
    fake = FakeAdb(lock=["الحسابات"])
    out = "/tmp/trace-selftest-lock"
    trace = _selftest_trace(fake, out)
    trace.check_app_icon()
    trace.sweep_screen("home", trace.route_home, max_controls=20,
                       skip_patterns=[DEFAULT_SWEEP_SKIP])
    sweep = [c for c in trace.checks if c["check"] == "sweep:home"][0]
    blocked = sweep["evidence"]["blocked_by_lock"]
    check("a tap on the lock reads as blocked_by_lock",
          any(item["label"] == "الحسابات" for item in blocked), str(blocked)[:200])
    check("the lock is not counted as a failure", sweep["status"] == "PASS",
          sweep["detail"])
    check("the prompt is dismissed and the app is back in front",
          fake.screen == "home", fake.screen)
    summary, overall = write_summary(trace, out, "selftest", now_iso())
    text = open(summary, encoding="utf-8").read()
    check("the summary has a section for taps that reached the lock",
          "Taps that reached the lock" in text)
    check("a lock does not fail the run", overall == "PASS", overall)

    # 9. an activity created and finished in the same window is named
    fake = FakeAdb(closed=["تحصيل"])
    trace = _selftest_trace(fake, "/tmp/trace-selftest-closed")
    trace.check_app_icon()
    trace.sweep_screen("home", trace.route_home, max_controls=20,
                       skip_patterns=[DEFAULT_SWEEP_SKIP])
    sweep = [c for c in trace.checks if c["check"] == "sweep:home"][0]
    verdicts = {item["label"]: item["verdict"] for item in sweep["evidence"]["results"]}
    check("created+finished with no screen change reads as opened_and_closed",
          verdicts.get("تحصيل") == "opened_and_closed", str(verdicts)[:200])
    check("opened_and_closed fails the sweep", sweep["status"] == "FAIL")

    # 10. a crash in the window is a crash, not silence
    fake = FakeAdb(crash=["تحديث"])
    trace = _selftest_trace(fake, "/tmp/trace-selftest-crash")
    trace.check_app_icon()
    trace.sweep_screen("home", trace.route_home, max_controls=20,
                       skip_patterns=[DEFAULT_SWEEP_SKIP])
    sweep = [c for c in trace.checks if c["check"] == "sweep:home"][0]
    verdicts = {item["label"]: item["verdict"] for item in sweep["evidence"]["results"]}
    check("a crash in the window reads as crashed",
          verdicts.get("تحديث") == "crashed", str(verdicts)[:200])

    # 11. a screen whose words differ fails with the app's own words printed
    fake = FakeAdb(bare_patient=True)
    out = "/tmp/trace-selftest-labels"
    trace = _selftest_trace(fake, out)
    trace.check_app_icon()
    patient_ok = trace.check_patient_row()
    patient = [c for c in trace.checks if c["check"] == "patient_row"][0]
    check("a patient file without its markers fails", patient_ok is False and
          patient["status"] == "FAIL")
    summary, overall = write_summary(trace, out, "selftest", now_iso())
    text = open(summary, encoding="utf-8").read()
    check("the summary prints the app's own words next to the missing labels",
          "Labels that did not match" in text and "الرصيد" in text and "رجوع" in text)

    # 12. the artifacts and the timing claim
    out = "/tmp/trace-selftest-artifacts"
    trace = _selftest_trace(FakeAdb(), out)
    trace.check_app_icon()
    trace.check_patient_row()
    patient = [c for c in trace.checks if c["check"] == "patient_row"][0]
    check("the patient file says when its markers appeared",
          "ms after the touch" in patient["detail"], patient["detail"])
    check("raw trees are kept, before and after",
          os.path.exists(os.path.join(out, "trees", "patient_row-before.xml"))
          and os.path.exists(os.path.join(out, "trees", "patient_row-after.xml")))
    check("the events window is kept",
          os.path.exists(os.path.join(out, "logs", "patient_row.events.txt")))
    summary, _ = write_summary(trace, out, "selftest", now_iso())
    check("the summary names the build",
          "versionName 1.2.99" in open(summary, encoding="utf-8").read())

    passed = sum(1 for _, ok, _ in results if ok)
    print("\n%d/%d selftest checks passed" % (passed, len(results)))
    return 0 if passed == len(results) else 1


if __name__ == "__main__":
    sys.exit(main())
