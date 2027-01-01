#!/usr/bin/env bash
# **قياس: التعليق من البيانات ولا من الرسم؟** (٢/١)
#
# الأب: النظرية «الحسبة على كل التاريخ» وقعت لأن الدكتور عنده ~١٠٠ مريض مش آلاف.
# فالسؤال بقى يتقاس مش يتخمّن:
#   (أ) بيانات فاضية (٤ مرضى بتوع النسخة التجريبية)
#   (ب) ١٠٠ مريض بزرايعهم (٦ زيارات و٤ دفعات ومتابعة لكل واحد)
#   (ج) نفس (ب) لكن كل ثيم لوحده — الثمانية
#
# الرقم: `am start -W` → TotalTime للفتح البارد (٥ مرات، والوسيط)، وعدّاد الـANR.
# كل رقم هنا من أمر اتنفّذ. اللي مااتقاسش بيتكتب `not measured`.
set -uo pipefail

PKG=com.drbadr.myclinic.demo
ACT="$PKG/.MainActivity"
OUT=/tmp/matrix
mkdir -p "$OUT"
NUM="$OUT/numbers.txt"
: > "$NUM"
say() { echo "$*" | tee -a "$NUM"; }

median() { # stdin: أرقام سطر لكل واحد
  sort -n | awk '{a[NR]=$1} END{if(NR==0){print "not measured"; exit} if(NR%2){print a[(NR+1)/2]} else {print int((a[NR/2]+a[NR/2+1])/2)}}'
}

adb wait-for-device
say "device: api $(adb shell getprop ro.build.version.sdk 2>/dev/null | tr -d '\r') · cores $(adb shell cat /proc/cpuinfo 2>/dev/null | grep -c processor) · $(adb shell cat /proc/meminfo 2>/dev/null | head -1 | tr -d '\r')"
say ""

case_run() {
  local label="$1" seed="$2" skin="$3" runs="$4"
  local tmp; tmp=$(mktemp)
  adb logcat -c >/dev/null 2>&1
  for _ in $(seq 1 "$runs"); do
    adb shell am force-stop "$PKG" >/dev/null 2>&1
    sleep 1
    local t
    t=$(adb shell am start -W -n "$ACT" -e demoSeed "$seed" -e skin "$skin" 2>/dev/null \
        | tr -d '\r' | sed -n 's/^TotalTime: //p')
    [ -n "$t" ] && echo "$t" >> "$tmp"
    sleep 2
  done
  local med; med=$(median < "$tmp")
  local all; all=$(tr '\n' ' ' < "$tmp")
  local anr; anr=$(adb logcat -d 2>/dev/null | grep -c "ANR in $PKG")
  local fatal; fatal=$(adb logcat -d 2>/dev/null | grep -c "FATAL EXCEPTION")
  say "$label | seed=$seed skin=$skin | runs=${runs} | TotalTime ms: $all| median=${med} | ANR=${anr} | FATAL=${fatal}"
  rm -f "$tmp"
}

say "== (أ) بيانات فاضية =="
case_run "A empty" 0 default 5

say ""
say "== (ب) ١٠٠ مريض =="
case_run "B 100" 100 default 5

say ""
say "== (ج) ١٠٠ مريض، ثيم ثيم =="
for s in default royal_gold glass bubbly neon minimal brutal base; do
  case_run "C $s" 100 "$s" 3
done

say ""
say "== صور =="
adb shell am force-stop "$PKG" >/dev/null 2>&1
adb shell am start -W -n "$ACT" -e demoSeed 100 -e skin default >/dev/null 2>&1
sleep 6
adb exec-out screencap -p > "$OUT/home-100-default.png" 2>/dev/null
say "home-100-default.png: $(stat -c%s "$OUT/home-100-default.png" 2>/dev/null || echo missing) bytes"
