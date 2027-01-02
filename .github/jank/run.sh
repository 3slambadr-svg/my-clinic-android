#!/usr/bin/env bash
# jank before/after — ٢٢٧٧ مقابل الشجرة الحالية، على نفس الجهاز وبنفس التنقل.
#
# اللي بيطلبه الدكتور: رقمين لكل نسخة — عدد الفريمات الـjanky ونسبتهم — على نفس
# التنقل: الرئيسية → الحجوزات → المرضى → رجوع للرئيسية، خمس مرات.
#
# **التنقل بالاسم مش بالإحداثيات.** الشريط في ٢٢٧٧ خمس تابات وفي الشجرة الحالية
# ستة، فأي إحداثيات ثابتة هتدوس على تابين مختلفين في النسختين والرقمين مايبقوش
# لنفس الحركة. الدوسة بتتحدد من الشجرة: التسمية → مركز الـbounds.
#
# **العدّ بالفرق مش بالـreset**: `gfxinfo reset` بيسيب العدّاد على صفر لعملية
# شغّالة (شوف .github/measure/run.sh)، فالفرق بين عدد صفوف framestats قبل الحركة
# وبعدها هو اللي بيتحسب.
set -uo pipefail

OUT=${OUT:-/tmp/jank}
NUM="$OUT/numbers.txt"
mkdir -p "$OUT"
: > "$NUM"

say() { echo "$*" | tee -a "$NUM"; }
shot() { adb exec-out screencap -p > "$OUT/$1.png" 2>/dev/null; }

SIZE=$(adb shell wm size 2>/dev/null | tr -d '\r' | sed -n 's/.*: //p' | head -1)
W=${SIZE%x*}; H=${SIZE#*x}
[ -n "${W:-}" ] && [ -n "${H:-}" ] || { W=1080; H=2340; }

# **العدّ من ملخّص gfxinfo، مش من framestats.**
#
# أول تشغيل (53262509354) طلع `framestats had no frame rows` في كل نقلة على
# api34 — القسم ده مش بيطلع على ٣٤ بنفس اللي بيطلع على ٣٠. الملخّص اللي فوقه
# موجود في كل النسخ: «Total frames rendered» و«Janky frames»، وهما بالظبط
# الرقمين المطلوبين. العدّ بالفرق (من غير reset، لأن الـreset بيصفّر عدّاد
# عملية شغّالة).
counters() {
  adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | awk '
    /^Total frames rendered:/ { f=$4 }
    /^Janky frames:/ { j=$3 }
    END { printf "%d %d\n", (f==""?0:f), (j==""?0:j) }'
}

nav_step() {
  local label="$1" tab="$2" bf bj af aj df dj
  read -r bf bj <<< "$(counters)"
  if ! tap_label "$tab"; then say "  $label: not measured — «$tab» not in the tree"; return; fi
  sleep 2
  read -r af aj <<< "$(counters)"
  df=$(( af - bf )); dj=$(( aj - bj ))
  if [ "$df" -gt 0 ]; then
    say "  $label: frames=$df janky=$dj ($(( 100 * dj / df ))%)"
  else
    say "  $label: not measured — gfxinfo counted no new frames (before=$bf after=$af)"
  fi
}

# tap_label <text>: دوسة على مركز التسمية كما هي في الشجرة، مش إحداثي محسوب.
tap_label() {
  local text="$1" xml b x1 y1 x2 y2
  adb shell uiautomator dump /sdcard/jank-ui.xml >/dev/null 2>&1
  xml=$(adb shell cat /sdcard/jank-ui.xml 2>/dev/null | tr -d '\r')
  b=$(printf '%s' "$xml" | tr '<' '\n' \
      | grep -F "text=\"$text\"" \
      | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | head -1)
  if [ -z "${b:-}" ]; then
    # التسمية ممكن تكون في content-desc بدل text
    b=$(printf '%s' "$xml" | tr '<' '\n' \
        | grep -F "content-desc=\"$text\"" \
        | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | head -1)
  fi
  if [ -z "${b:-}" ]; then echo "MISS $text" >&2; return 1; fi
  x1=$(printf '%s' "$b" | sed -E 's/bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"/\1/')
  y1=$(printf '%s' "$b" | sed -E 's/bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"/\2/')
  x2=$(printf '%s' "$b" | sed -E 's/bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"/\3/')
  y2=$(printf '%s' "$b" | sed -E 's/bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"/\4/')
  adb shell input tap $(( (x1 + x2) / 2 )) $(( (y1 + y2) / 2 )) >/dev/null 2>&1
}

measure_apk() {
  local label="$1" apk="$2" round i
  say "=============================================================="
  say "== $label"
  if [ ! -f "$apk" ]; then say "  not measured — no APK at $apk"; return 1; fi
  say "  apk: $apk ($(stat -c%s "$apk") bytes)  md5 $(md5sum "$apk" | cut -d' ' -f1)"
  adb uninstall com.drbadr.myclinic.demo >/dev/null 2>&1 || true
  if ! adb install -r "$apk" > "$OUT/install-$label.log" 2>&1; then
    say "  not measured — install failed"; tail -3 "$OUT/install-$label.log" | tee -a "$NUM"; return 1
  fi
  PKG=$(adb shell pm list packages 2>/dev/null | tr -d '\r' | sed 's/package://' | grep 'myclinic' | grep -E '\.demo$' | head -1)
  [ -n "${PKG:-}" ] || PKG=$(adb shell pm list packages 2>/dev/null | tr -d '\r' | sed 's/package://' | grep 'myclinic' | head -1)
  [ -n "${PKG:-}" ] || { say "  not measured — the package did not install"; return 1; }
  ACT=$(adb shell cmd package resolve-activity --brief "$PKG" 2>/dev/null | tr -d '\r' | tail -1)
  [ -n "${ACT:-}" ] || ACT="$PKG/.MainActivity"
  say "  package: $PKG"
  adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS >/dev/null 2>&1 || true

  adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 2
  adb shell am start -W -n "$ACT" >/dev/null 2>&1
  sleep 4
  shot "$label-00-start"

  for round in 1 2 3 4 5; do
    say "  -- round $round"
    nav_step "$label r$round home->bookings" "الحجوزات"
    nav_step "$label r$round bookings->patients" "المرضى"
    nav_step "$label r$round patients->home" "الرئيسية"
  done
  shot "$label-99-end"
  adb uninstall "$PKG" >/dev/null 2>&1 || true
  say ""
}

say "device: ${W}x${H}  api $(adb shell getprop ro.build.version.sdk | tr -d '\r')  model $(adb shell getprop ro.product.model | tr -d '\r')"
say "font_scale $(adb shell settings get system font_scale 2>/dev/null | tr -d '\r')"

measure_apk "old-2277" /tmp/jank/old/app-demo.apk
measure_apk "new-2344" "$(ls app/build/outputs/apk/demo/*.apk 2>/dev/null | head -1)"

say "=============================================================="
say "== every number above came from a command that ran; anything printed 'not measured' was not."
cat "$NUM"
