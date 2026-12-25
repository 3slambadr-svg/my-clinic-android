#!/usr/bin/env python3
"""Record the lock flow on the emulator, for the doctor to watch.

Temporary tool: it is not part of the gate and nothing depends on it. It drives the
app with the same functions the gate uses (gate/drive.py), so every tap in the video
is a tap the gate already makes — nothing here is staged.

Reads TRACE_APK and TRACE_OUT like the driver does. Writes:
  $TRACE_OUT/lock.mp4     the recording
  $TRACE_OUT/record.log   what happened, step by step
  $TRACE_OUT/frames.txt   how many frames the fallback grabber took
"""

import os
import subprocess
import sys
import threading
import time
import traceback

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__))))
import drive  # noqa: E402

OUT = os.environ.get("TRACE_OUT") or os.path.join(drive.ROOT, "results")
APK = os.environ.get("TRACE_APK") or ""
D = os.path.join(OUT, "C12")
NOTES = []


def note(msg):
    print(msg, flush=True)
    NOTES.append(str(msg))
    with open(os.path.join(OUT, "record.log"), "w") as f:
        f.write("\n".join(NOTES) + "\n")


def main():
    os.makedirs(D, exist_ok=True)
    note("apk: %s exists=%s" % (APK, os.path.exists(APK)))

    drive.sh("input", "keyevent", "KEYCODE_WAKEUP")
    drive.sh("wm", "dismiss-keyguard")
    drive.sh("settings", "put", "system", "screen_off_timeout", "1800000")
    drive.sh("settings", "put", "global", "window_animation_scale", "1")
    drive.adb("uninstall", drive.PKG)
    note("install: %s" % drive.adb("install", "-r", "-t", APK).strip()[:200])

    # a fingerprint on the emulator, BEFORE the recording: the enrolment screens are
    # Android Settings, not the app, and they do not belong in the video.
    enrolled = False
    try:
        enrolled, elog = drive.enroll_fingerprint(D)
    except Exception:
        elog = ["enrolment raised: " + traceback.format_exc()]
    note("enrolled: %s" % enrolled)
    with open(os.path.join(D, "enrol.log"), "w") as f:
        f.write("\n".join(str(x) for x in elog))
    try:
        drive.dismiss_keyguard("1234")
    except Exception:
        note("dismiss_keyguard failed: " + traceback.format_exc())
    time.sleep(1)

    ok_home = drive.ensure_home()
    note("home: %s" % ok_home)
    time.sleep(2.0)

    cfg = drive.CFG["lock"]

    # two captures at once: the real screenrecord, and a frame grabber kept as a fallback
    # in case this image cannot run the video encoder.
    frames = "/tmp/frames"
    os.makedirs(frames, exist_ok=True)
    stop = threading.Event()
    count = [0]

    def grab():
        while not stop.is_set():
            t0 = time.time()
            try:
                data = drive.adb_bytes("exec-out", "screencap", "-p", timeout=30)
            except Exception:
                data = b""
            if data[:8] == b"\x89PNG\r\n\x1a\n":
                count[0] += 1
                with open(os.path.join(frames, "f%05d.png" % count[0]), "wb") as f:
                    f.write(data)
            stop.wait(max(0.0, 0.30 - (time.time() - t0)))

    grabber = threading.Thread(target=grab, daemon=True)
    grabber.start()
    subprocess.Popen(
        ["adb", "shell", "screenrecord", "--size", "720x1560",
         "--bit-rate", "2500000", "--time-limit", "120", "/sdcard/lock.mp4"],
        stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    time.sleep(2.5)

    ok, why = drive.lock_app(cfg)
    note("lock: %r %s" % (ok, why))
    time.sleep(2.0)

    # the biometric prompt, only when the emulator really has a print to ask for
    if enrolled:
        hits, _ = drive.find_scroll(cfg["openWithBiometric"])
        if hits:
            drive.tap(*hits[0]["tap"])
            up, _, _ = drive.wait_text_any(cfg["promptTexts"], 6.0)
            note("prompt up: %s" % up)
            if up:
                for _ in range(4):
                    drive.adb("emu", "finger", "touch", "1")
                    time.sleep(1.0)
                    if not drive.is_locked(cfg):
                        break
                time.sleep(1.5)
            else:
                time.sleep(2.5)
            if not drive.is_locked(cfg):
                drive.lock_app(cfg)
                time.sleep(2.0)

    still, new, how = drive.password_route(cfg, cfg["wrongPassword"], D, "wrong")
    note("wrong: still_locked=%r note=%s new=%s" % (still, how, " | ".join(new[:4])))
    time.sleep(2.5)
    still2, new2, how2 = drive.password_route(cfg, cfg["testPassword"], D, "right")
    note("right: still_locked=%r note=%s" % (still2, how2))
    time.sleep(3.0)

    subprocess.run(["adb", "shell", "pkill", "-INT", "screenrecord"])
    time.sleep(2.5)
    stop.set()
    grabber.join(timeout=10)
    with open(os.path.join(OUT, "frames.txt"), "w") as f:
        f.write("%d\n" % count[0])
    note("frames: %d" % count[0])
    note("on device: %s" % drive.adb("shell", "ls", "-l", "/sdcard/lock.mp4").strip())
    subprocess.run(["adb", "pull", "/sdcard/lock.mp4", os.path.join(OUT, "lock.mp4")])
    mp4 = os.path.join(OUT, "lock.mp4")
    note("mp4 bytes: %s" % (os.path.getsize(mp4) if os.path.exists(mp4) else "missing"))


if __name__ == "__main__":
    try:
        main()
    except Exception:
        note("FAILED: " + traceback.format_exc())
