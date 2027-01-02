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

# **زمن النقلة، من الدوسة لحد ما الشاشة تغيّر وتهدى.**
#
# الـjank على الإيموليتور ضوضاء (swiftshader بيرسم كل فريم أبطأ من ١٦٫٦٧ms،
# فالنسختين طلعوا ٩٩٪ و١٠٠٪ ومش بيفرّقوا). اللي بيفرّق هو الزمن.
#
# الإشارة مش تسمية الشاشة الجديدة: «حجز جديد» موجودة على الرئيسية كمان، والتسمية
# اللي في الشريط موجودة في كل الشاشات. فالإشارة هي **تغيّر مجموعة النصوص** عن
# اللي قبل الدوسة، وبعدها ثبات: قراءتين ورا بعض متساويتين = الشاشة هديت.
# مفيش تسمية متوقعة من الشجرة، فالقياس واحد في النسختين مهما اختلفت شاشاتهما.
# قارئ واحد للشجرة، بيستخدمه القياس والدوسة. كان فيه اتنين (واحد في القياس وواحد
# في الدوسة) وواحد منهم اختفى في تعديل، فكل النقلات طلعت «not in the tree».
ui_xml() {
  local out
  out=$(adb exec-out uiautomator dump --compressed /dev/tty 2>/dev/null | tr -d '\r')
  case "$out" in
    *"<hierarchy"*) printf '%s' "$out"; return ;;
  esac
  # احتياطي: بعض النسخ مش بتطبع الشجرة على /dev/tty
  adb shell uiautomator dump --compressed /sdcard/jank-ui.xml >/dev/null 2>&1
  adb shell cat /sdcard/jank-ui.xml 2>/dev/null | tr -d '\r'
}

ui_texts() { ui_xml | grep -o 'text="[^"]*"' | sort -u; }

# tap_label <text>: دوسة على مركز التسمية كما هي في الشجرة، مش إحداثي محسوب.
tap_label() {
  local text="$1" xml b x1 y1 x2 y2
  xml=$(ui_xml)
  b=$(printf '%s' "$xml" | tr '<' '\n' | grep -F "text=\"$text\"" \
      | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | head -1)
  if [ -z "${b:-}" ]; then
    b=$(printf '%s' "$xml" | tr '<' '\n' | grep -F "content-desc=\"$text\"" \
        | grep -o 'bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | head -1)
  fi
  if [ -z "${b:-}" ]; then echo "MISS $text" >&2; return 1; fi
  x1=$(printf '%s' "$b" | sed -E 's/bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"/\1/')
  y1=$(printf '%s' "$b" | sed -E 's/bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"/\2/')
  x2=$(printf '%s' "$b" | sed -E 's/bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"/\3/')
  y2=$(printf '%s' "$b" | sed -E 's/bounds="\[([0-9]+),([0-9]+)\]\[([0-9]+),([0-9]+)\]"/\4/')
  adb shell input tap $(( (x1 + x2) / 2 )) $(( (y1 + y2) / 2 )) >/dev/null 2>&1
}

now_ms() { date +%s%3N; }

# nav_time <label> <tab> — يطبع الزمن بالمللي، أو not measured
nav_time() {
  local label="$1" tab="$2" before t0 t1 prev cur ms
  before=$(ui_texts)
  t0=$(now_ms)
  if ! tap_label "$tab"; then say "  $label: not measured — «$tab» not in the tree"; return; fi
  prev=""
  t1=""
  local deadline=$(( $(now_ms) + 15000 ))
  while [ "$(now_ms)" -lt "$deadline" ]; do
    cur=$(ui_texts)
    if [ -n "$cur" ] && [ "$cur" != "$before" ]; then
      if [ "$cur" = "$prev" ]; then t1=$(( $(now_ms) - t0 )); break; fi
      prev="$cur"
    fi
  done
  if [ -n "${t1:-}" ]; then
    say "  $label: ${t1}ms"
    printf '%s\n' "$t1" >> "$OUT/times-$LABEL.txt"
  else
    say "  $label: not measured — the screen did not settle within 15000ms"
  fi
}

median() { sort -n | awk '{a[NR]=$1} END {if(NR==0) print "not measured"; else if(NR%2) printf "%dms\n", a[(NR+1)/2]; else printf "%.0fms\n", (a[NR/2]+a[NR/2+1])/2}'; }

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

  # الفتح البارد: من قتل التطبيق لحد ما النشاط يظهر، خمس مرات، والوسيط.
  local i t times=""
  for i in 1 2 3 4 5; do
    adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 2
    t=$(adb shell am start -W -n "$ACT" 2>/dev/null | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1)
    if [ -n "${t:-}" ]; then times="$times $t"; say "  $label cold start $i: ${t}ms"; printf '%s\n' "$t" >> "$OUT/cold-$label.txt"; else say "  $label cold start $i: not measured"; fi
  done
  if [ -n "${times// /}" ]; then say "  $label cold start median: $(printf '%s\n' $times | median)"; fi
  adb shell am start -W -n "$ACT" >/dev/null 2>&1
  sleep 4
  shot "$label-00-start"

  for round in 1 2 3 4 5; do
    say "  -- round $round"
    LABEL="$label"
    nav_time "$label r$round home->bookings" "الحجوزات"
    nav_time "$label r$round bookings->patients" "المرضى"
    nav_time "$label r$round patients->home" "الرئيسية"
  done
  shot "$label-99-end"
  say "  $label navigation median: $(cat "$OUT/times-$label.txt" 2>/dev/null | median) over $(cat "$OUT/times-$label.txt" 2>/dev/null | wc -l) moves"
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
