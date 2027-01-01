#!/usr/bin/env bash
# **زمن فتح شاشة المدفوعات + فريمات السكون** (٢/١).
#
# الشاشة اللي الدكتور بيقول إنها بتعلّق. الفتح المباشر بـ`--es clinic.route payments`
# (نفس مسار الإشعار)، والثيم بـ`--es skin`. القياس لكل ثيم:
#   - `am start -W` TotalTime: من أول لمسة لحد أول فريم للشاشة (٥ فتحات باردة).
#   - `dumpsys gfxinfo`: نسبة الفريمات المتأخرة بعد الفتح، وفريمات في ٥ ثواني سكون.
set -uo pipefail
PKG=com.drbadr.myclinic.demo
OUT=/tmp/tour; mkdir -p "$OUT"; NUM="$OUT/numbers.txt"; : > "$NUM"
say() { echo "$*" | tee -a "$NUM"; }

adb wait-for-device
adb root >/dev/null 2>&1 || true
adb wait-for-device
PKG=$(adb shell pm list packages 2>/dev/null | tr -d '\r' | sed 's/package://' | grep 'myclinic' | grep -E '\.demo$' | head -1)
[ -n "${PKG:-}" ] || PKG=com.drbadr.myclinic.demo
ACT=$(adb shell cmd package resolve-activity --brief "$PKG" 2>/dev/null | tr -d '\r' | tail -1)
[ -n "${ACT:-}" ] || ACT="$PKG/com.drbadr.myclinic.MainActivity"
say "device: api $(adb shell getprop ro.build.version.sdk | tr -d '\r') · cores $(adb shell cat /proc/cpuinfo | grep -c processor)"
say "package: $PKG"

for skin in default royal_gold glass; do
  say ""
  say "== المدفوعات · skin=$skin =="
  for i in 1 2 3 4 5; do
    adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1
    t=$(adb shell am start -W -n "$ACT" --es clinic.route payments --es skin "$skin" 2>>"$OUT/am.log" | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1)
    say "open $i: ${t:-not measured} ms"
    if [ "$i" = "5" ]; then
      sleep 3
      j=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | sed -n 's/^Janky frames: //p' | head -1)
      say "janky frames after open: ${j:-not measured}"
      f1=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | sed -n 's/^Total frames rendered: //p' | head -1)
      sleep 5
      f2=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | sed -n 's/^Total frames rendered: //p' | head -1)
      if [ -n "${f1:-}" ] && [ -n "${f2:-}" ]; then say "idle frames in 5s: $((f2 - f1))"; else say "idle frames in 5s: not measured"; fi
    fi
  done
done
