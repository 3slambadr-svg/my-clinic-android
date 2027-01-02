#!/usr/bin/env bash
# **صور كل ثيم (غامق وفاتح) + الفتح البارد قبل/بعد** (٢/١).
#
# بيشتغل مرتين في نفس الجلسة:
#   1. الـAPK اللي قبل التعديل (`/tmp/before.apk`) — الأساسي بس، ٤ شاشات، وضعين.
#      ده المرجع اللي بنقارن بيه بكسل-ببكسل: لو الثيم الأساسي اتغيّر، الصور مش هتطابق.
#   2. الـAPK اللي بعد التعديل (`/tmp/after.apk`) — كل الثيمات × غامق/فاتح × ٤ شاشات،
#      + فتح بارد ٥ مرات لكل ثيم من التلاتة اللي بنقيسها، + سطور زمنية لشاشة الفتح.
#
# الثيم بيتحط في `SharedPreferences("clinic")` مفتاح `theme_skin` — بنكتب الملف بـ`run-as`
# (البناء التجريبي debuggable) والتطبيق مقفول، عشان يقراه عند الفتح.
set -uo pipefail
OUT=/tmp/shots; mkdir -p "$OUT"; rm -f "$OUT"/*.png 2>/dev/null || true
NUM="$OUT/numbers.txt"; : > "$NUM"
say() { echo "$*" | tee -a "$NUM"; }

adb wait-for-device
adb root >/dev/null 2>&1 || true
adb wait-for-device
if ! adb install -r -d /tmp/before.apk && ! adb install -r /tmp/before.apk; then
  echo 'baseline APK install failed'
  exit 1
fi

PKG=$(adb shell pm list packages 2>/dev/null | tr -d '\r' | sed 's/package://' | grep 'myclinic' | grep -E '\.demo$' | head -1)
[ -n "${PKG:-}" ] || { echo "no demo package installed"; exit 1; }
ACT=$(adb shell cmd package resolve-activity --brief "$PKG" 2>/dev/null | tr -d '\r' | tail -1)
[ -n "${ACT:-}" ] || ACT="$PKG/com.drbadr.myclinic.MainActivity"
say "device: api $(adb shell getprop ro.build.version.sdk | tr -d '\r') · cores $(adb shell cat /proc/cpuinfo | grep -c processor) · pkg $PKG"

shot() { adb exec-out screencap -p > "$OUT/$1.png" 2>/dev/null; }

set_skin() {
  adb shell am force-stop "$PKG" >/dev/null 2>&1
  sleep 0.4
  printf '%s' "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name=\"theme_skin\">$1</string>
</map>
" | adb shell "run-as $PKG sh -c 'mkdir -p shared_prefs && cat > shared_prefs/clinic.xml'" >/dev/null 2>&1
}

set_night() {
  adb shell cmd uimode night "$1" >/dev/null 2>&1
  sleep 0.8
}

# فتح على مسار معيّن. بيرجّع TotalTime لو طلبت.
open() { # route skin label [timed]
  adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 0.5
  if [ "${4:-}" = "timed" ]; then
    adb shell am start -W -n "$ACT" --es clinic.route "$1" 2>>"$OUT/am.log" | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1
  else
    adb shell am start -n "$ACT" --es clinic.route "$1" >/dev/null 2>&1
  fi
}

# تاب «المزيد» مش Route — بيتفتح بلمسة على التاب في الشريط السفلي.
open_more() {
  adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 0.5
  adb shell am start -n "$ACT" --es clinic.route home >/dev/null 2>&1
  sleep 2.2
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  local b
  b=$(adb shell cat /sdcard/ui.xml 2>/dev/null | tr -d '\r' \
      | grep -o 'text="المزيد"[^/]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | head -1 \
      | sed -n 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/p')
  if [ -n "${b:-}" ]; then
    set -- $b
    local x=$(( ($1 + $3) / 2 )) y=$(( ($2 + $4) / 2 ))
    adb shell input tap "$x" "$y" >/dev/null 2>&1
  else
    echo "more-tab-not-found" >> "$OUT/more-misses.txt"
    adb shell input tap 60 1100 >/dev/null 2>&1
  fi
  sleep 1.8
}

# ٤ شاشات لثيم واحد في وضع واحد. البادئة بتقول APK/ثيم/وضع.
grid() { # prefix skin mode
  local pre="$1" skin="$2" mode="$3"
  set_skin "$skin"
  set_night "$mode"
  open home; sleep 2.2; shot "${pre}_${skin}_${mode}_home"
  open payments; sleep 2.4; shot "${pre}_${skin}_${mode}_payments"
  open settings; sleep 2.2; shot "${pre}_${skin}_${mode}_settings"
  open_more; shot "${pre}_${skin}_${mode}_more"
}

cold() { # skin -> ٥ فتحات باردة على المدفوعات
  local skin="$1"
  set_skin "$skin"
  say ""
  say "== فتح بارد · skin=$skin =="
  local i t
  for i in 1 2 3 4 5; do
    t=$(open payments "$skin" "" timed)
    say "open $i: ${t:-not measured} ms"
  done
}

# ------------------------------------------------------------------ قبل
say "########## قبل التعديل (9490d7da) ##########"
grid before_light default no
grid before_dark default yes
cold default
cold royal_gold
cold glass
for mode in no yes; do
  set_skin default
  set_night "$mode"
  open bookings; sleep 2.6; shot "before_bookings_default_${mode}"
done
idle_before() {
  local skin="$1" mode="$2" f1 f2
  set_skin "$skin"
  set_night "$mode"
  open payments; sleep 3
  f1=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | sed -n 's/^Total frames rendered: //p' | head -1)
  sleep 5
  f2=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | sed -n 's/^Total frames rendered: //p' | head -1)
  if [ -n "${f1:-}" ] && [ -n "${f2:-}" ]; then
    say "idle 5s · stage=before · skin=$skin · dark=$mode: $((f2 - f1)) frames (total $f1 -> $f2)"
  else
    say "idle 5s · stage=before · skin=$skin · dark=$mode: not measured"
  fi
}
idle_before default no
idle_before default yes
adb uninstall "$PKG" >/dev/null 2>&1

# ------------------------------------------------------------------ بعد
say ""
say "########## بعد التعديل ##########"
adb install -r /tmp/after.apk >/dev/null 2>&1
set_night no
for skin in default brutal base; do
  grid after_light "$skin" no
  grid after_dark  "$skin" yes
done
set_night no

# **مفيش شاشة فتح**: ٤ لقطات ورا بعض بعد الفتح على ثيم — لازم يبان المحتوى من أول
# لقطة، مش طبقة فوقه.
set_skin royal_gold
set_night yes
adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 0.6
adb shell am start -n "$ACT" --es clinic.route payments >/dev/null 2>&1
t0=$(date +%s%3N)
for i in 1 2 3 4; do
  shot "first_${i}"
  echo "first frame $i at $(( $(date +%s%3N) - t0 )) ms" >> "$NUM"
done

# **فريمات السكون**: ٥ ثواني والتطبيق ساكن. لازم صفر — أي حركة متكررة بتحرق فريمات.
idle() { # skin mode stage
  local skin="$1" mode="$2" stage="${3:-after}"
  set_skin "$skin"
  set_night "$mode"
  open payments; sleep 3
  local f1 f2 j
  f1=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | sed -n 's/^Total frames rendered: //p' | head -1)
  j=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | sed -n 's/^Janky frames: //p' | head -1)
  sleep 5
  f2=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | sed -n 's/^Total frames rendered: //p' | head -1)
  if [ -n "${f1:-}" ] && [ -n "${f2:-}" ]; then
    say "idle 5s · stage=$stage · skin=$skin · dark=$mode: $((f2 - f1)) frames (total $f1 -> $f2) · janky: ${j:-?}"
  else
    say "idle 5s · stage=$stage · skin=$skin · dark=$mode: not measured"
  fi
}

cold default
cold royal_gold
cold glass

# **شاشة المواعيد**: ثيم غير الأساسي والأساسي، الوضعين + السحب (اللي كلود قال
# لازم يتجرّب على جهاز).
for skin in default brutal base; do
  for mode in no yes; do
    set_skin "$skin"
    set_night "$mode"
    open bookings; sleep 2.6; shot "after_bookings_${skin}_${mode}"
  done
done
set_skin royal_gold; set_night no
open bookings; sleep 2.6; shot "bookings_swipe_0"
adb shell input swipe 620 700 140 700 220 >/dev/null 2>&1; sleep 1.2; shot "bookings_swipe_left"
adb shell input swipe 140 700 620 700 220 >/dev/null 2>&1; sleep 1.2; shot "bookings_swipe_right"

for skin in default brutal base; do
  for mode in no yes; do
    idle "$skin" "$mode"
  done
done

say ""
say "shots: $(ls "$OUT"/*.png 2>/dev/null | wc -l)"
[ -f "$OUT/more-misses.txt" ] && say "more-tab misses: $(wc -l < "$OUT/more-misses.txt")"
exit 0
