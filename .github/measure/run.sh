#!/usr/bin/env bash
# **قياس التقطيع على جهاز ضعيف — أرقام بس، وكل رقم من أمر اتنفّذ.**
#
# الفكرة: الدكتور قال «هو كان سريع، بس التقطيع هو المشكلة». فالرقم الأساسي مش زمن
# الفتح، هو **كام فريم عدّى ١٦ms وأطول فريم**، مقيس على نواة واحدة و١٫٥ جيجا وGPU
# برمجي — أضعف من تليفونات المساعدين.
#
# كل مرحلة: نصّفّر العدّاد (`gfxinfo reset`)، نعمل الحركة، نستنى، نقرا `gfxinfo`.
# وبنصوّر بعد كل حركة عشان الرقم يبقى منسوب لشاشة معروفة مش لتخمين.
#
# المخرجات: /tmp/measure/numbers.txt + صور /tmp/measure/*.png
set -uo pipefail

OUT=/tmp/measure
mkdir -p "$OUT"
NUM="$OUT/numbers.txt"
: > "$NUM"

say() { echo "$*" | tee -a "$NUM"; }
notmeasured() { say "  not measured — $1"; }

APK=$(ls app/build/outputs/apk/demo/*.apk 2>/dev/null | head -1)
if [ -z "$APK" ]; then say "RED: no demo APK was built"; exit 1; fi
say "apk: $APK"

adb wait-for-device
say "device: $(adb shell getprop ro.product.model 2>/dev/null | tr -d '\r') · api $(adb shell getprop ro.build.version.sdk 2>/dev/null | tr -d '\r') · cores $(adb shell cat /proc/cpuinfo 2>/dev/null | grep -c processor) · mem $(adb shell cat /proc/meminfo 2>/dev/null | head -1 | tr -d '\r')"

adb install -r "$APK" > "$OUT/install.log" 2>&1 || { say "RED: install failed"; tail -5 "$OUT/install.log" | tee -a "$NUM"; exit 1; }
PKG=$(adb shell pm list packages 2>/dev/null | tr -d '\r' | sed 's/package://' | grep 'myclinic' | grep -E '\.demo$' | head -1)
[ -n "${PKG:-}" ] || PKG=$(adb shell pm list packages 2>/dev/null | tr -d '\r' | sed 's/package://' | grep 'myclinic' | head -1)
[ -n "${PKG:-}" ] || { say "RED: the package did not install"; exit 1; }
say "package: $PKG"

ACT=$(adb shell cmd package resolve-activity --brief "$PKG" 2>/dev/null | tr -d '\r' | tail -1)
[ -n "${ACT:-}" ] || ACT="$PKG/.MainActivity"
say "activity: $ACT"

W=$(adb shell wm size 2>/dev/null | tr -d '\r' | sed -n 's/.*: \([0-9]*\)x\([0-9]*\)/\1/p')
H=$(adb shell wm size 2>/dev/null | tr -d '\r' | sed -n 's/.*: \([0-9]*\)x\([0-9]*\)/\2/p')
W=${W:-1080}; H=${H:-1920}
say "screen: ${W}x${H}"

shot() { adb exec-out screencap -p > "$OUT/$1.png" 2>/dev/null; }

# ---- قارئ الأرقام: نفس الشكل في كل مرحلة عشان «قبل» و«بعد» يتقارنوا ------------------
read_frames() { # $1 = label
  local d
  d=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r')
  local total janky pct
  total=$(printf '%s\n' "$d" | sed -n 's/^Total frames rendered: \([0-9]*\)/\1/p' | head -1)
  janky=$(printf '%s\n' "$d" | sed -n 's/^Janky frames: \([0-9]*\).*/\1/p' | head -1)
  pct=$(printf '%s\n' "$d" | sed -n 's/^Janky frames: [0-9]* (\([0-9.]*%\)).*/\1/p' | head -1)
  # أطول فريم من الهيستوجرام: أعلى شريحة فيها فريمات. الشريحة بتقول «≥ N ms».
  local longest
  longest=$(printf '%s\n' "$d" | awk '
    /^HISTOGRAM/ {inh=1; next}
    inh && /^[[:space:]]*[0-9]+ms/ {
      ms=$1; sub(/ms/,"",ms); gsub(/[^0-9]/,"",ms);
      cnt=$2; gsub(/[^0-9]/,"",cnt);
      if (cnt+0 > 0 && ms+0 > best) { best=ms+0; n=cnt }
    }
    /^[A-Z].*:/ { if (inh) inh=0 }
    END { if (best) printf "%dms (%d frames)", best, n }')
  if [ -n "${total:-}" ]; then
    say "  $1: frames=$total janky=${janky:-?} (${pct:-?}) longest>=${longest:-?}"
  else
    notmeasured "$1 — gfxinfo returned no frame data"
  fi
}

# ---- ١) فتح بارد: خمس مرات، الوسيط ------------------------------------------------
say ""
say "== cold start (am start -W, five runs, median)"
times=""
for i in 1 2 3 4 5; do
  adb shell am force-stop "$PKG" >/dev/null 2>&1
  sleep 2
  t=$(adb shell am start -W -n "$ACT" 2>/dev/null | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1)
  if [ -n "${t:-}" ]; then times="$times $t"; say "  run $i: ${t}ms"; else notmeasured "run $i"; fi
done
if [ -n "${times// /}" ]; then
  med=$(printf '%s\n' $times | sort -n | awk '{a[NR]=$1} END {print (NR%2) ? a[(NR+1)/2] : int((a[NR/2]+a[NR/2+1])/2)}')
  say "  median: ${med}ms"
fi

# ---- ٢) أول ٣ ثواني من الفتح ------------------------------------------------------
say ""
say "== first three seconds after launch"
adb shell am force-stop "$PKG" >/dev/null 2>&1
sleep 2
adb shell dumpsys gfxinfo "$PKG" reset >/dev/null 2>&1
adb shell am start -W -n "$ACT" >/dev/null 2>&1
sleep 3
read_frames "launch 0-3s"
shot "01-launch"

# ---- ٣) التنقل بين التابات --------------------------------------------------------
# خمسة أزرار في شريط تحت. النسبة من مقاس الشاشة، والصور بعد كل نقلة هي الدليل إن
# اللمسة وصلت للمكان الصح — مش تخمين.
say ""
say "== tab switches (five taps across the bottom bar, a shot after each)"
Y=$(( H * 94 / 100 ))
i=0
for fx in 10 30 50 70 90; do
  X=$(( W * fx / 100 ))
  adb shell dumpsys gfxinfo "$PKG" reset >/dev/null 2>&1
  adb shell input tap "$X" "$Y" >/dev/null 2>&1
  sleep 2
  i=$((i+1))
  read_frames "tap $i at ${X},${Y}"
  shot "0$((i+1))-tab-$i"
done

# ---- ٤) القايمة (الدرج) ----------------------------------------------------------
say ""
say "== drawer open and close"
adb shell dumpsys gfxinfo "$PKG" reset >/dev/null 2>&1
adb shell input tap $(( W * 96 / 100 )) $(( H * 5 / 100 )) >/dev/null 2>&1
sleep 2
read_frames "drawer open"
shot "08-drawer-open"
adb shell dumpsys gfxinfo "$PKG" reset >/dev/null 2>&1
adb shell input tap $(( W * 96 / 100 )) $(( H * 5 / 100 )) >/dev/null 2>&1
sleep 2
read_frames "drawer close"
shot "09-drawer-closed"

# ---- الخلاصة ---------------------------------------------------------------------
say ""
say "== numbers above are the record. Anything printed as 'not measured' was not measured."
cat "$NUM"
