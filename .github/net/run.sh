#!/usr/bin/env bash
# **التعليق بشبكة بطيئة** (٢/١).
#
# الأب: التعليق حصل على تطبيقين مختلفين، والمشترك بينهم فايربيز + نت الموبايل بتاع
# الدكتور. المحاكي عندنا على شبكة سريعة. فالسؤال: هل الفتح/التنقل بيتجمّد لما الشبكة
# تبقى GPRS/GSM؟
#
# بيقيس: فتح بارد سريع (خط الأساس) ×٣ · فتح بارد بطيء ×٣ · رحلة تنقل على الشبكة
# البطيئة · وستاك المين ثريد لأي فتحة عدّت ٥ ثواني.
set -uo pipefail

PKG=com.drbadr.myclinic.demo
ACT="$PKG/com.drbadr.myclinic.MainActivity"
OUT=/tmp/net
mkdir -p "$OUT"
NUM="$OUT/numbers.txt"
: > "$NUM"
say() { echo "$*" | tee -a "$NUM"; }
median() { sort -n | awk '{a[NR]=$1} END{if(NR==0){print "not measured"; exit} if(NR%2){print a[(NR+1)/2]} else {print int((a[NR/2]+a[NR/2+1])/2)}}'; }

adb wait-for-device
adb root >/dev/null 2>&1 || true
adb wait-for-device
PKG=$(adb shell pm list packages 2>/dev/null | tr -d '\r' | sed 's/package://' | grep 'myclinic' | grep -E '\.demo$' | head -1)
[ -n "${PKG:-}" ] || PKG=com.drbadr.myclinic.demo
ACT=$(adb shell cmd package resolve-activity --brief "$PKG" 2>/dev/null | tr -d '\r' | tail -1)
[ -n "${ACT:-}" ] || ACT="$PKG/com.drbadr.myclinic.MainActivity"
say "device: api $(adb shell getprop ro.build.version.sdk | tr -d '\r') · cores $(adb shell cat /proc/cpuinfo | grep -c processor)"
say "package: $PKG  activity: $ACT"

net() { # $1 = fast|slow
  if [ "$1" = "slow" ]; then
    adb emu network delay gprs >/dev/null 2>&1; adb emu network speed gsm >/dev/null 2>&1
  else
    adb emu network delay none >/dev/null 2>&1; adb emu network speed full >/dev/null 2>&1
  fi
  sleep 2
  say "network now: $(adb emu network status 2>&1 | tr -d '\r' | tr '\n' ' ')"
}

starts() { # $1 label  $2 runs  $3 threshold-ms for stack
  local label="$1" runs="$2" limit="$3" tmp
  tmp=$(mktemp)
  adb logcat -c >/dev/null 2>&1
  for _ in $(seq 1 "$runs"); do
    adb shell am force-stop "$PKG" >/dev/null 2>&1
    sleep 1
    local t
    t=$(adb shell am start -W -n "$ACT" 2>>"$OUT/am-$label.log" | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1)
    [ -n "$t" ] && echo "$t" >> "$tmp"
    if [ -z "$t" ] || [ "$t" -gt "$limit" ]; then
      local pid; pid=$(adb shell pidof "$PKG" 2>/dev/null | tr -d '\r')
      if [ -n "$pid" ]; then
        adb shell kill -3 "$pid" >/dev/null 2>&1
        sleep 3
        local f; f=$(adb shell ls -t /data/anr/ 2>/dev/null | head -1 | tr -d '\r')
        [ -n "$f" ] && adb pull "/data/anr/$f" "$OUT/stack-$label-$(date +%s).txt" >/dev/null 2>&1 \
          && say "  !! ${t:-no TotalTime}ms — stack saved ($label)"
      fi
    fi
    sleep 2
  done
  say "$label | runs=$runs | median=$(median <"$tmp") ms | all=$(tr '\n' ' ' <"$tmp")| ANR=$(adb logcat -d 2>/dev/null | grep -c "ANR in $PKG")"
  rm -f "$tmp"
}

tour() { # $1 label
  adb logcat -c >/dev/null 2>&1
  adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1
  adb shell am start -W -n "$ACT" --ez tour true >/dev/null 2>&1
  sleep 75
  local lines; lines=$(adb logcat -d 2>/dev/null | grep -E "JANK\|" | sed 's/^.*JANK|/JANK|/' | sort -u)
  if [ -z "$lines" ]; then say "$1 | tour | not measured — no JANK lines"; else
    printf '%s\n' "$lines" | while IFS= read -r l; do say "$1 | tour | $l"; done
  fi
}

say ""
say "== شبكة سريعة (خط الأساس) =="
net fast
starts "fast" 3 5000

say ""
say "== شبكة بطيئة (GPRS/GSM) =="
net slow
starts "slow" 3 5000
tour "slow"

say ""
say "== رجّع الشبكة =="
net fast
say ""
say "== ANR =="
adb shell dumpsys activity lastanr 2>/dev/null | head -30 | tee -a "$NUM"
