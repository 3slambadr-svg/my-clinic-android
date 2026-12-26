#!/usr/bin/env bash
# Put one lane's device settings on the emulator before the walk.
#
# Runs inside the emulator-runner script, so adb is already up. What it changes:
#   LANE_LOCALE  the system locale. Anything but en-US needs root and a reboot,
#                because persist.sys.locale only takes effect on a fresh zygote.
#   LANE_FONT    system font_scale, the accessibility setting that clips labels.
# It writes $TRACE_OUT/setup.json so the report can say what the device really
# was, not what we asked for. It never fails the lane: a lane whose locale did
# not apply is still a valid walk, it is just not a locale lane, and it says so.
set -u

OUT="${TRACE_OUT:-results}"
mkdir -p "$OUT"
LOC="${LANE_LOCALE:-en-US}"
FONT="${LANE_FONT:-1.0}"
REBOOT_SECONDS=0

warn() { echo "::warning::$*"; echo "lane_setup: $*"; }

# ---- the device has to answer before anything else is worth doing ----------
# 51958096214: the pixel5 emulator's launcher ANR'd, every adb call hung for seconds, and the
# lane burned four minutes before reporting «2 failed» as if it had measured the app. The
# dialog is also suppressed at the source, because an ANR dialog over the app is the device
# talking, never the app.
adb shell settings put global hide_error_dialogs 1 >/dev/null 2>&1 || true
adb shell settings put secure anr_show_background 0 >/dev/null 2>&1 || true
live=0
for i in 1 2 3 4 5 6; do
  if timeout 20 adb shell echo ok 2>/dev/null | grep -q ok; then live=1; break; fi
  sleep 5
done
if [ "$live" != "1" ]; then
  echo "lane_setup: the device never became usable (adb shell did not answer in 2 minutes)" >&2
  echo "{\"device_never_usable\": true, \"why\": \"adb shell echo ok did not answer\"}" > "$OUT/device.json"
  warn "the device never became usable: adb shell did not answer"
fi

adb wait-for-device || warn "adb never came up"

# ---- locale -----------------------------------------------------------------
applied_locale=$(adb shell getprop persist.sys.locale 2>/dev/null | tr -d '\r\n')
if [ "$LOC" != "en-US" ] && [ "$LOC" != "$applied_locale" ]; then
  root_ok=0
  adb root >/dev/null 2>&1 && root_ok=1
  sleep 2
  adb wait-for-device || true
  if adb shell setprop persist.sys.locale "$LOC" >/dev/null 2>&1; then
    echo "lane_setup: locale $LOC written, rebooting to apply it"
    t0=$(date +%s)
    adb reboot >/dev/null 2>&1 || warn "adb reboot failed"
    sleep 5
    adb wait-for-device || warn "adb did not come back after the locale reboot"
    i=0
    while [ "$i" -lt 150 ]; do
      b=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r\n')
      [ "$b" = "1" ] && break
      sleep 2
      i=$((i + 1))
    done
    REBOOT_SECONDS=$(( $(date +%s) - t0 ))
    echo "lane_setup: booted again after ${REBOOT_SECONDS}s"
  else
    warn "could not write persist.sys.locale (root=$root_ok): this lane will run in the default locale"
  fi
fi
applied_locale=$(adb shell getprop persist.sys.locale 2>/dev/null | tr -d '\r\n')
if [ "$LOC" != "en-US" ] && [ "$applied_locale" != "$LOC" ]; then
  warn "locale asked for $LOC, device reports '$applied_locale': NOT a locale lane, read it as a plain API 34 lane"
fi

# ---- font scale -------------------------------------------------------------
adb shell settings put system font_scale "$FONT" >/dev/null 2>&1 || warn "font_scale could not be set"
applied_font=$(adb shell settings get system font_scale 2>/dev/null | tr -d '\r\n')

# keep the screen awake for the walk
adb shell settings put system screen_off_timeout 1800000 >/dev/null 2>&1 || true
adb shell input keyevent KEYCODE_WAKEUP >/dev/null 2>&1 || true
adb shell wm dismiss-keyguard >/dev/null 2>&1 || true

# ---- screen shape ------------------------------------------------------------
# A lane can name a screen the AVD does not have. His phone is a vivo V19: 1080x2400 at
# 420 dpi, which is 411x914 dp. No AVD profile is that phone, so the shape is set here and
# read back, and setup.json carries the numbers the device really reported afterwards.
SIZE="${LANE_WM_SIZE:-}"
DENS="${LANE_WM_DENSITY:-}"
if [ -n "$SIZE" ]; then
  adb shell wm size "$SIZE" >/dev/null 2>&1 || warn "wm size $SIZE did not take"
  echo "lane_setup: wm size -> $(adb shell wm size 2>/dev/null | tr -d '\r\n')"
fi
if [ -n "$DENS" ]; then
  adb shell wm density "$DENS" >/dev/null 2>&1 || warn "wm density $DENS did not take"
  echo "lane_setup: wm density -> $(adb shell wm density 2>/dev/null | tr -d '\r\n')"
fi

cat > "$OUT/setup.json" <<JSON
{
 "locale_requested": "$LOC",
 "locale_applied": "$applied_locale",
 "locale_ok": $([ "$applied_locale" = "$LOC" ] && echo true || echo false),
 "font_scale_requested": "$FONT",
 "font_scale_applied": "$applied_font",
 "reboot_seconds": $REBOOT_SECONDS,
 "sdk": $(adb shell getprop ro.build.version.sdk 2>/dev/null | tr -d '\r\n' | grep -E '^[0-9]+$' || echo 0),
 "release": "$(adb shell getprop ro.build.version.release 2>/dev/null | tr -d '\r\n')",
 "abi": "$(adb shell getprop ro.product.cpu.abi 2>/dev/null | tr -d '\r\n')",
 "model": "$(adb shell getprop ro.product.model 2>/dev/null | tr -d '\r\n')",
 "size": "$(adb shell wm size 2>/dev/null | tr -d '\r\n')",
 "density": "$(adb shell wm density 2>/dev/null | tr -d '\r\n')",
 "wm_size_requested": "$SIZE",
 "wm_density_requested": "$DENS",
 "dp": "$(adb shell wm size 2>/dev/null | grep -oE '[0-9]+x[0-9]+' | tail -1 | awk -F x -v d="${DENS:-0}" '{ if (d>0) printf "%dx%d", $1*160/d, $2*160/d }')"
}
JSON
echo "lane_setup: $(cat "$OUT/setup.json" | tr '\n' ' ')"
exit 0
