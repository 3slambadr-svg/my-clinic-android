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

# قارئ الأرقام: نفس الشكل في كل مرحلة عشان المقارنة تبقى ممكنة.
read_frames() {
  local d total janky pct longest
  d=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r')
  total=$(printf '%s\n' "$d" | sed -n 's/^Total frames rendered: \([0-9]*\)/\1/p' | head -1)
  janky=$(printf '%s\n' "$d" | sed -n 's/^Janky frames: \([0-9]*\).*/\1/p' | head -1)
  pct=$(printf '%s\n' "$d" | sed -n 's/^Janky frames: [0-9]* (\([0-9.]*%\)).*/\1/p' | head -1)
  longest=$(printf '%s\n' "$d" | awk '
    /^HISTOGRAM/ {inh=1; next}
    inh && /^[[:space:]]*[0-9]+ms/ {
      ms=$1; sub(/ms/,"",ms); gsub(/[^0-9]/,"",ms);
      cnt=$2; gsub(/[^0-9]/,"",cnt);
      if (cnt+0 > 0 && ms+0 > best) { best=ms+0; n=cnt }
    }
    /^[A-Z].*:/ { if (inh) inh=0 }
    END { if (best) printf "%dms", best }')
  if [ -n "${total:-}" ]; then
    say "  $1: frames=$total janky=${janky:-?} (${pct:-?}) longest>=${longest:-?}"
  else
    say "  $1: not measured — gfxinfo returned no frame data"
  fi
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
    adb shell dumpsys gfxinfo "$PKG" reset >/dev/null 2>&1
    adb shell input tap "$X" "$Y" >/dev/null 2>&1
    sleep 2
    i=$((i+1))
    read_frames "tab $i (${X},${Y})"
    shot "$label-0$((i+1))-tab-$i"
  done

  # ٤) القايمة: فتح وقفل
  adb shell dumpsys gfxinfo "$PKG" reset >/dev/null 2>&1
  adb shell input tap $(( W * 96 / 100 )) $(( H * 5 / 100 )) >/dev/null 2>&1
  sleep 2
  read_frames "drawer open"
  shot "$label-08-drawer-open"
  adb shell dumpsys gfxinfo "$PKG" reset >/dev/null 2>&1
  adb shell input tap $(( W * 96 / 100 )) $(( H * 5 / 100 )) >/dev/null 2>&1
  sleep 2
  read_frames "drawer close"
  shot "$label-09-drawer-closed"
  adb uninstall "$PKG" >/dev/null 2>&1 || true
  say ""
}

measure_apk "old-1839" /tmp/measure/old/app-demo.apk
measure_apk "new-2211" "$(ls app/build/outputs/apk/demo/*.apk 2>/dev/null | head -1)"

say "=============================================================="
say "== the numbers above are the record; anything printed 'not measured' was not measured."
cat "$NUM"
