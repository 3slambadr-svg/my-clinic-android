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

# ---- notifications permission -------------------------------------------------
# #198: the system dialog «Allow My clinic to send you notifications?» covered the first
# screen and every label search read the dialog instead of the app. The permission is granted
# here (and again in drive.py right after install, which is where it can actually land: the
# package may not exist yet when this script runs). POST_NOTIFICATIONS exists from API 33.
SDK=$(adb shell getprop ro.build.version.sdk 2>/dev/null | tr -d '\r\n' | grep -E '^[0-9]+$' || echo 0)
# لينة الكارت (LANE_NOTIF=card): الإذن بيتساب مرفوض بالقصد عشان كارت «فعّل الإشعارات» يبقى
# واقف على أول شاشة. من غير اللينة دي مفيش لينة بتقيس إن الكارت بيتشال — كل اللينز بتدي
# الإذن قبل ما التطبيق يفتح، فالرن بيمر والكارت عمره ما ظهر.
if [ "${LANE_NOTIF:-}" = "card" ]; then
  adb shell pm revoke com.drbadr.myclinic.demo android.permission.POST_NOTIFICATIONS >/dev/null 2>&1 || true
  echo "lane_setup: LANE_NOTIF=card — POST_NOTIFICATIONS left denied on purpose (the notifications card stays up for the dismissal check)"
elif [ "${SDK:-0}" -ge 33 ]; then
  adb shell pm grant com.drbadr.myclinic.demo android.permission.POST_NOTIFICATIONS >/dev/null 2>&1 \
    && echo "lane_setup: POST_NOTIFICATIONS granted" \
    || echo "lane_setup: pm grant POST_NOTIFICATIONS did not land yet (package may not be installed); drive.py grants it after install"
else
  echo "lane_setup: sdk=$SDK has no POST_NOTIFICATIONS, nothing to grant"
fi

# keep the screen awake for the walk
adb shell settings put system screen_off_timeout 1800000 >/dev/null 2>&1 || true
adb shell input keyevent KEYCODE_WAKEUP >/dev/null 2>&1 || true
adb shell wm dismiss-keyguard >/dev/null 2>&1 || true

# ---- what the screen and the keyguard were doing when the walk started ---------
# A dimmed screen or a keyguard makes every tap silent and every screenshot identical, which
# reads exactly like a dead button. Printed in the lane header so nobody has to guess.
wakefulness=$(adb shell dumpsys power 2>/dev/null | grep -m1 'mWakefulness=' | tr -d '\r' | sed 's/^ *//')
# the keyguard's own flags are named differently on every Android version, so take the first
# line that says anything: a keyguard that is up owns the focus, which is the fact that matters
keyguard=$(adb shell dumpsys window 2>/dev/null | grep -m1 -E 'mDreamingLockscreen=|mKeyguardShowing=|isStatusBarKeyguard=|mCurrentFocus=' | tr -d '\r' | sed 's/^ *//')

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
 "wakefulness": "${wakefulness:-unknown}",
 "keyguard": "${keyguard:-unknown}"
}
JSON
echo "lane_setup: $(cat "$OUT/setup.json" | tr '\n' ' ')"
exit 0
