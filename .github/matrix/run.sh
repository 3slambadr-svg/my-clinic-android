#!/usr/bin/env bash
# **قياس: التعليق من البيانات ولا من الرسم؟** (٢/١)
#
# الأب: النظرية «الحسبة على كل التاريخ» وقعت لأن الدكتور عنده ~١٠٠ مريض مش آلاف.
# والدكتور زاد: «في تعليق كل شوية بين التنقلات، وأول كام ثانية لما بفتح التطبيق».
#
# فالحالات:
#   (أ) بيانات فاضية · (ب) ١٠٠ مريض بزرايعهم · (ج) نفس (ب) لكل ثيم من الثمانية
# والعمليات:
#   ١) فتح بارد   — `am start -W` بعد force-stop، ٥ مرات، والوسيط.
#   ٢) فتح دافي  — التطبيق في الخلفية (HOME) ويرجع، ٣ مرات.
#   ٣) تنقّل      — رحلة بين التابات الخمسة في الاتجاهين، وكل نقلة بسطر `JANK|...`
#                   من `JankProbe` جوه التطبيق (FrameMetrics المنصة، مفيش مكتبة زيادة).
#
# كل رقم هنا من أمر اتنفّذ. اللي مااتقاسش بيتكتب `not measured`.
set -uo pipefail

PKG=com.drbadr.myclinic.demo
# **الاكتيفيتي بيتحل من الجهاز نفسه** (٢/١): `$PKG/.MainActivity` غلط هنا —
# `applicationIdSuffix = ".demo"` بيخلّي الباكدج `com.drbadr.myclinic.demo`، لكن
# الـmanifest بيعرّف `.MainActivity` نسبةً لباكدج الـmanifest `com.drbadr.myclinic`،
# فالصح `com.drbadr.myclinic.demo/com.drbadr.myclinic.MainActivity`. الشكل الغلط
# خلّى `am start` يرجع فاضي (الخطأ بيروح على stderr)، فكل رقم طلع «not measured».
ACT="$PKG/com.drbadr.myclinic.MainActivity"
OUT=/tmp/matrix
mkdir -p "$OUT"
NUM="$OUT/numbers.txt"
: > "$NUM"
say() { echo "$*" | tee -a "$NUM"; }

median() { sort -n | awk '{a[NR]=$1} END{if(NR==0){print "not measured"; exit} if(NR%2){print a[(NR+1)/2]} else {print int((a[NR/2]+a[NR/2+1])/2)}}'; }
p95() { sort -n | awk '{a[NR]=$1} END{if(NR==0){print "not measured"; exit} i=int(NR*0.95+0.999); if(i<1)i=1; if(i>NR)i=NR; print a[i]}'; }

adb wait-for-device
# root عشان `/data/anr` (المحاكي بيسمح). من غيره مفيش ستاك وقت التعليق.
adb root >/dev/null 2>&1 || true
adb wait-for-device
PKG=$(adb shell pm list packages 2>/dev/null | tr -d '\r' | sed 's/package://' | grep 'myclinic' | grep -E '\.demo$' | head -1)
[ -n "${PKG:-}" ] || PKG=com.drbadr.myclinic.demo
RESOLVED=$(adb shell cmd package resolve-activity --brief "$PKG" 2>/dev/null | tr -d '\r' | tail -1)
[ -n "${RESOLVED:-}" ] && ACT="$RESOLVED"
adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS >/dev/null 2>&1 || true
say "device: api $(adb shell getprop ro.build.version.sdk 2>/dev/null | tr -d '\r') · cores $(adb shell cat /proc/cpuinfo 2>/dev/null | grep -c processor) · $(adb shell cat /proc/meminfo 2>/dev/null | head -1 | tr -d '\r')"
say "package: $PKG  activity: $ACT"
say ""

# $1 label · $2 seed · $3 skin · $4 runs · $5 cold(0)/warm(1)
starts() {
  local label="$1" seed="$2" skin="$3" runs="$4" warm="$5"
  local tmp; tmp=$(mktemp)
  adb logcat -c >/dev/null 2>&1
  for _ in $(seq 1 "$runs"); do
    if [ "$warm" = "1" ]; then
      adb shell input keyevent KEYCODE_HOME >/dev/null 2>&1
      sleep 3
    else
      adb shell am force-stop "$PKG" >/dev/null 2>&1
      sleep 1
    fi
    local t
    # **إكسترا بأ نوعها** (٢/١): `-e` بتبعت String، و`getIntExtra` بيقرا int —
    # يعني `-e demoSeed 100` كانت بتوصل صفر. `--ei` للـint و`--ez` للـboolean.
    t=$(adb shell am start -W -n "$ACT" --ei demoSeed "$seed" -e skin "$skin" 2>>"$OUT/am-$label.log" \
        | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1)
    if [ -z "$t" ]; then
      say "  am said: $(tail -2 "$OUT/am-$label.log" 2>/dev/null | tr '\n' ' ')"
    fi
    [ -n "$t" ] && echo "$t" >> "$tmp"
    # **ستاك وقت التعليق** (٢/١): فتحة بطيئة أو فاشلة = بنسحب ستاك المين ثريد
    # بالظبط. `kill -3` بيكتب ترييس كل الثريدات، والملف الأحدث في `/data/anr` هو
    # اللي بيتسحب. ده مش استنتاج — ده اللي المين ثريد واقف عليه.
    if [ -z "$t" ] || [ "$t" -gt 4000 ]; then
      say "  !! slow/failed start (${t:-no TotalTime}) — grabbing the stack"
      local pid; pid=$(adb shell pidof "$PKG" 2>/dev/null | tr -d '\r')
      if [ -n "$pid" ]; then
        adb shell kill -3 "$pid" >/dev/null 2>&1
        sleep 3
        local f; f=$(adb shell ls -t /data/anr/ 2>/dev/null | head -1 | tr -d '\r')
        if [ -n "$f" ]; then
          adb pull "/data/anr/$f" "$OUT/stack-$label-$(date +%s).txt" >/dev/null 2>&1 \
            && say "  stack: $(basename "$OUT"/stack-$label-*.txt 2>/dev/null | tail -1)"
        else
          say "  stack: not measured — no file in /data/anr"
        fi
      else
        say "  stack: not measured — process was gone"
      fi
    fi
    sleep 2
  done
  adb shell dumpsys activity lastanr > "$OUT/lastanr-$label.txt" 2>/dev/null || true
  if [ -s "$OUT/lastanr-$label.txt" ] && grep -qi "$PKG" "$OUT/lastanr-$label.txt"; then
    say "  ANR record saved: lastanr-$label.txt"
  fi
  local anr; anr=$(adb logcat -d 2>/dev/null | grep -c "ANR in $PKG")
  local fatal; fatal=$(adb logcat -d 2>/dev/null | grep -c "FATAL EXCEPTION")
  say "$label | seed=$seed skin=$skin | runs=$runs | median=$(median <"$tmp") ms | p95=$(p95 <"$tmp") ms | all=$(tr '\n' ' ' <"$tmp")| ANR=$anr FATAL=$fatal"
  rm -f "$tmp"
}

# $1 label · $2 seed — رحلة التنقل، وسطر لكل نقلة
tour() {
  local label="$1" seed="$2"
  adb logcat -c >/dev/null 2>&1
  adb shell am force-stop "$PKG" >/dev/null 2>&1
  sleep 1
  adb shell am start -W -n "$ACT" --ei demoSeed "$seed" -e skin default --ez tour true >/dev/null 2>&1
  sleep 70
  local lines
  lines=$(adb logcat -d 2>/dev/null | grep -E "JANK\|" | sed 's/^.*JANK|/JANK|/' | sort -u)
  if [ -z "$lines" ]; then
    say "$label | tour | not measured — no JANK lines in logcat"
  else
    printf '%s\n' "$lines" | while IFS= read -r l; do say "$label | tour | $l"; done
  fi
}

say "== (أ) بيانات فاضية =="
starts "A cold" 0 default 5 0
starts "A warm" 0 default 3 1
tour "A" 0

say ""
say "== (ب) ١٠٠ مريض =="
starts "B cold" 100 default 5 0
starts "B warm" 100 default 3 1
tour "B" 100

say ""
say "== (ج) ١٠٠ مريض، ثيم ثيم (فتح بارد) =="
for s in default royal_gold glass bubbly neon minimal brutal base; do
  starts "C $s" 100 "$s" 3 0
done

say ""
say ""
say "== ANR (لو حصل) =="
adb shell dumpsys activity lastanr 2>/dev/null | head -40 | tee -a "$NUM"
adb shell ls -t /data/anr/ 2>/dev/null | head -5 | tee -a "$NUM"

say "== صورة =="
adb shell am force-stop "$PKG" >/dev/null 2>&1
adb shell am start -W -n "$ACT" --ei demoSeed 100 -e skin default >/dev/null 2>&1
sleep 6
adb exec-out screencap -p > "$OUT/home-100-default.png" 2>/dev/null
say "home-100-default.png: $(stat -c%s "$OUT/home-100-default.png" 2>/dev/null || echo missing) bytes"
