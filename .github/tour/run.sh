#!/usr/bin/env bash
# **عدّ فتحات الـKeystore لكل شاشة** (٢/١).
#
# كل `SecretVault.openText` = عملية Keystore كاملة. الشاشات كانت بتنادي `writeStateOf`
# مرة لكل صف، وكل نداء بيفك تشفير الطابور مرتين. الرن ده بيمشي رحلة تنقل وبيطبع لكل
# نقلة: عدد فتحات الـKeystore + فريماتها.
set -uo pipefail
PKG=com.drbadr.myclinic.demo
ACT="$PKG/com.drbadr.myclinic.MainActivity"
OUT=/tmp/tour
mkdir -p "$OUT"
NUM="$OUT/numbers.txt"
: > "$NUM"
say() { echo "$*" | tee -a "$NUM"; }

adb wait-for-device
adb root >/dev/null 2>&1 || true
adb wait-for-device
PKG=$(adb shell pm list packages 2>/dev/null | tr -d '\r' | sed 's/package://' | grep 'myclinic' | grep -E '\.demo$' | head -1)
[ -n "${PKG:-}" ] || PKG=com.drbadr.myclinic.demo
ACT=$(adb shell cmd package resolve-activity --brief "$PKG" 2>/dev/null | tr -d '\r' | tail -1)
[ -n "${ACT:-}" ] || ACT="$PKG/com.drbadr.myclinic.MainActivity"
adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS >/dev/null 2>&1 || true
say "device: api $(adb shell getprop ro.build.version.sdk | tr -d '\r') · cores $(adb shell cat /proc/cpuinfo | grep -c processor)"
say "package: $PKG  activity: $ACT"
say ""

say "== فتح بارد (٣) =="
for i in 1 2 3; do
  adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1
  t=$(adb shell am start -W -n "$ACT" 2>>"$OUT/am.log" | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1)
  say "cold run $i: ${t:-not measured} ms"
  sleep 2
done

say ""
say "== رحلة التنقل: فتحات Keystore لكل نقلة =="
adb logcat -c >/dev/null 2>&1
adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1
adb shell am start -W -n "$ACT" --ez tour true >/dev/null 2>&1
sleep 80
adb logcat -d 2>/dev/null | grep -E "JANK\|" | sed 's/^.*JANK|/JANK|/' | sort -u | tee -a "$NUM"
adb logcat -d 2>/dev/null | grep -c "JANK|" >/dev/null 2>&1 || true
say ""
say "== فتح المدفوعات مباشرة (٣) =="
for i in 1 2 3; do
  adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1
  t=$(adb shell am start -W -n "$ACT" 2>>"$OUT/am.log" | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1)
  say "cold run $i: ${t:-not measured} ms"
  sleep 2
done
