#!/usr/bin/env bash
# **قياس التقطيع على جهاز ضعيف — أرقام بس، وكل رقم من أمر اتنفّذ.**
#
# الدكتور: «كان سريع قبل التحديث… عايزه يفضل بنفس السرعة». فالسؤال مش «إزاي نسرّع»،
# السؤال «إيه اللي اتضاف بين ١٨٣٩ و٢٢١١ وخلّاه يقطّع». فالقياس **A/B**:
# نسخة ١٨٣٩ ونسخة ٢٢١١، على نفس الجهاز الضعيف، بنفس الأوامر، والفرق هو الحكم.
#
# الرقم الأساسي: **كام فريم عدّى ١٦ms وأطول فريم** — مش زمن الفتح.
#
# المخرجات: /tmp/measure/numbers.txt + صور /tmp/measure/<label>-*.png
set -uo pipefail

OUT=/tmp/measure
mkdir -p "$OUT"
NUM="$OUT/numbers.txt"
: > "$NUM"

say() { echo "$*" | tee -a "$NUM"; }

adb wait-for-device
W=$(adb shell wm size 2>/dev/null | tr -d '\r' | sed -n 's/.*: \([0-9]*\)x\([0-9]*\)/\1/p'); W=${W:-1080}
H=$(adb shell wm size 2>/dev/null | tr -d '\r' | sed -n 's/.*: \([0-9]*\)x\([0-9]*\)/\2/p'); H=${H:-1920}
say "device: $(adb shell getprop ro.product.model 2>/dev/null | tr -d '\r') · api $(adb shell getprop ro.build.version.sdk 2>/dev/null | tr -d '\r') · cores $(adb shell cat /proc/cpuinfo 2>/dev/null | grep -c processor) · $(adb shell cat /proc/meminfo 2>/dev/null | head -1 | tr -d '\r')"
say "screen: ${W}x${H}"
say ""

shot() { adb exec-out screencap -p > "$OUT/$1.png" 2>/dev/null; }

# قارئ الأرقام — من `framestats` (سطر لكل فريم)، مش من الهيستوجرام المختصر.
#
# الهيستوجرام المختصر رجّع «٠ فريم» على نقلات اتغيّرت فيها الشاشة فعلًا (الصور
# مختلفة)، يعني العدّاد مش موثوق. `framestats` بيدي صف لكل فريم بأعمدة ns، فمنه
# بنحسب: عدد الفريمات، وكام واحد أطول من ١٦٫٦٧ms، وأطول فريم — بالرقم.
# **العدّاد بيتقري بالفرق، مش بالـreset** (١/١): `dumpsys gfxinfo <pkg> reset`
# بيسيب عدّاد الفريمات على صفر لعملية شغّالة — الفتح (اللي بيبدأ عملية جديدة بعد
# force-stop) طلع ٤ صفوف، وكل تنقلة بين التابات طلعت **صفر صفوف** وهي بتغيّر
# الشاشة فعلًا (الصور مختلفة). يعني الـreset هو اللي كان بيمسح الدليل.
# الطريقة الصح: نعدّ صفوف framestats **قبل** الحركة، نعمل الحركة، نعدّ تاني،
# ونحسب الفرق. مفيش reset خالص.
frame_rows() {
  # **`^[0-9]+،` مش `^[0-9]`** (٢/١): سطور `50th percentile:` و`90th` و`95th` و`99th`
  # بادئتها رقم، فكانت بتتحسب «فريم» — ٣٣ صف بدل ٩. الفرق ده كان بيخلّي `skip` أكبر من
  # عدد الصفوف الحقيقية، فكلهم يتشالوا والنتيجة «صفر فريم» والبيانات موجودة في الـdump.
  adb shell dumpsys gfxinfo "$PKG" framestats 2>/dev/null | tr -d '\r' | grep -cE '^[0-9]+,'
}

read_frames_delta() {
  local label="$1" before="$2" raw
  raw=$(adb shell dumpsys gfxinfo "$PKG" framestats 2>/dev/null | tr -d '\r')
  printf '%s\n' "$raw" > "/tmp/measure/frames-$label.txt"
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

read_frames() {
  local label="$1" raw
  raw=$(adb shell dumpsys gfxinfo "$PKG" framestats 2>/dev/null | tr -d '\r')
  printf '%s\n' "$raw" > "/tmp/measure/frames-$label.txt"
  printf '%s\n' "$raw" | awk -v label="$label" '
    /^Flags,/ {
      n=split($0, h, ",");
      for (i=1;i<=n;i++) { if (h[i]=="IntendedVsync") iv=i; if (h[i]=="FrameCompleted") fc=i }
      inrows=1; next
    }
    inrows && /^---/ { inrows=0; next }
    inrows && NF>5 && $1 ~ /^[0-9-]+$/ {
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

# measure_apk <label> <apk>
measure_apk() {
  local label="$1" apk="$2"
  say "=============================================================="
  say "== $label"
  if [ ! -f "$apk" ]; then say "  not measured — no APK at $apk"; return 1; fi
  say "  apk: $apk ($(stat -c%s "$apk") bytes)"
  if ! adb install -r "$apk" > "$OUT/install-$label.log" 2>&1; then
    say "  not measured — install failed"; tail -3 "$OUT/install-$label.log" | tee -a "$NUM"; return 1
  fi
  PKG=$(adb shell pm list packages 2>/dev/null | tr -d '\r' | sed 's/package://' | grep 'myclinic' | grep -E '\.demo$' | head -1)
  [ -n "${PKG:-}" ] || PKG=$(adb shell pm list packages 2>/dev/null | tr -d '\r' | sed 's/package://' | grep 'myclinic' | head -1)
  if [ -z "${PKG:-}" ]; then say "  not measured — the package did not install"; return 1; fi
  ACT=$(adb shell cmd package resolve-activity --brief "$PKG" 2>/dev/null | tr -d '\r' | tail -1)
  [ -n "${ACT:-}" ] || ACT="$PKG/.MainActivity"
  say "  package: $PKG  activity: $ACT"
  adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS >/dev/null 2>&1 || true

  # ١) فتح بارد: خمس مرات والوسيط
  local times="" t i med
  for i in 1 2 3 4 5; do
    adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 2
    t=$(adb shell am start -W -n "$ACT" 2>/dev/null | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1)
    if [ -n "${t:-}" ]; then times="$times $t"; say "  cold start run $i: ${t}ms"; else say "  cold start run $i: not measured"; fi
  done
  if [ -n "${times// /}" ]; then
    med=$(printf '%s\n' $times | sort -n | awk '{a[NR]=$1} END {print (NR%2) ? a[(NR+1)/2] : int((a[NR/2]+a[NR/2+1])/2)}')
    say "  cold start median: ${med}ms"
  fi

  # ٢) أول ٣ ثواني من الفتح
  adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 2
  # الفتح: عملية جديدة، فالـreset هنا بيشتغل (ده اللي طلّع ٤ صفوف المرة اللي فاتت).
  adb shell dumpsys gfxinfo "$PKG" reset >/dev/null 2>&1
  adb shell am start -W -n "$ACT" >/dev/null 2>&1
  sleep 3
  read_frames "launch 0-3s"
  shot "$label-01-launch"

  # ٣) خمس نقلات بين التابات — وصورة بعد كل نقلة عشان الرقم يبقى منسوب لشاشة معروفة
  local fx X Y
  Y=$(( H * 94 / 100 )); i=0
  for fx in 10 30 50 70 90; do
    X=$(( W * fx / 100 ))
    local before
    before=$(frame_rows)
    adb shell input tap "$X" "$Y" >/dev/null 2>&1
    sleep 2
    i=$((i+1))
    read_frames_delta "tab $i (${X},${Y})" "$before"
    shot "$label-0$((i+1))-tab-$i"
  done

  # ٤) القايمة: فتح وقفل
  local before
  before=$(frame_rows)
  adb shell input tap $(( W * 96 / 100 )) $(( H * 5 / 100 )) >/dev/null 2>&1
  sleep 2
  read_frames_delta "drawer open" "$before"
  shot "$label-08-drawer-open"
  before=$(frame_rows)
  adb shell input tap $(( W * 96 / 100 )) $(( H * 5 / 100 )) >/dev/null 2>&1
  sleep 2
  read_frames_delta "drawer close" "$before"
  shot "$label-09-drawer-closed"
  adb uninstall "$PKG" >/dev/null 2>&1 || true
  say ""
}

measure_apk "old-1839" /tmp/measure/old/app-demo.apk
measure_apk "new-2211" "$(ls app/build/outputs/apk/demo/*.apk 2>/dev/null | head -1)"

say "=============================================================="
say "== the numbers above are the record; anything printed 'not measured' was not measured."
cat "$NUM"
