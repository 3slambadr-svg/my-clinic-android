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

frame_rows() {
  adb shell dumpsys gfxinfo "$PKG" framestats 2>/dev/null | tr -d '\r' | grep -c '^[0-9]'
}

read_frames_delta() {
  local label="$1" before="$2" raw
  raw=$(adb shell dumpsys gfxinfo "$PKG" framestats 2>/dev/null | tr -d '\r')
  printf '%s\n' "$raw" > "$OUT/frames-$(echo "$label" | tr ' /()' '____').txt"
  printf '%s\n' "$raw" | awk -v label="$label" -v skip="$before" '
    /^Flags,/ {
      n=split($0, h, ",");
      for (i=1;i<=n;i++) { if (h[i]=="IntendedVsync") iv=i; if (h[i]=="FrameCompleted") fc=i }
      inrows=1; next
    }
    inrows && /^---/ { inrows=0; next }
    inrows && NF>5 && $1 ~ /^[0-9-]+$/ {
      seen++
      if (seen<=skip) next
      total++
      dur=($fc-$iv)/1000000.0
      if (dur>longest) longest=dur
      if (dur>16.67) janky++
      sum+=dur
    }
    END {
      if (total>0) printf "  %s: frames=%d janky=%d (%.0f%%) longest=%.1fms mean=%.1fms\n", label, total, janky, 100*janky/total, longest, sum/total
      else printf "  %s: not measured — framestats had no frame rows\n", label
    }'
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

# nav_step <label> <tab-name>: قياس الفرق حوالين نقلة واحدة
nav_step() {
  local label="$1" tab="$2" before
  before=$(frame_rows)
  if ! tap_label "$tab"; then say "  $label: not measured — «$tab» not in the tree"; return; fi
  sleep 2
  read_frames_delta "$label" "$before" | tee -a "$NUM"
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
