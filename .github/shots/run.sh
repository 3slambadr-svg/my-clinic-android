#!/usr/bin/env bash
# **صور كل ثيم (غامق وفاتح) + الفتح البارد قبل/بعد + السكون** — على دفعات.
#
# ليه دفعات: جلسة إيميوليتور واحدة طويلة (٦٤ لقطة × ٤ فتحات) بتقع في النص على
# الـrunner (الجهاز بيختفي و`adb` بيرمي `error: closed`)، وكل اللي بعد الوقفة بيضيع.
# كل دفعة بتفتح جهاز جديد، بتعمل شريحة صغيرة، وبتنزّل صورها — فوقفة واحدة بتخسّر
# شريحة واحدة بس.
#
# الاستخدام: `bash run.sh <slice>`، والشرائح:
#   before   — نسخة 2277 (المرجع): الأساسي بس، الوضعين، + فتح بارد
#   g1       — بعد: royal_gold · glass · bubbly (غامق/فاتح) + فتح بارد لرويال جولد
#   g2       — بعد: neon · minimal · brutal · base (غامق/فاتح)
#   g3       — بعد: الأساسي · المواعيد · السحبة · السكون · فتح بارد
set -uo pipefail
SLICE="${1:-all}"
OUT=/tmp/shots; mkdir -p "$OUT"
NUM="$OUT/numbers.txt"; : > "$NUM.$SLICE"
say() { echo "$*" | tee -a "$NUM.$SLICE" >> "$NUM"; }

adb wait-for-device
adb root >/dev/null 2>&1 || true
adb wait-for-device

# **الاكتشاف بعد التثبيت، مش قبله.** الجهاز الجديد ماعليهوش التطبيق، فالسكربت كان
# بيدوّر على الـpackage قبل ما يثبّته وبيطلع بلا حاجة (`no demo package installed`)
# وكل شريحة تفشل قبل أول لقطة.
discover() {
  PKG=$(adb shell pm list packages 2>/dev/null | tr -d '\r' | sed 's/package://' | grep 'myclinic' | grep -E '\.demo$' | head -1)
  [ -n "${PKG:-}" ] || { echo "no demo package installed"; exit 1; }
  ACT=$(adb shell cmd package resolve-activity --brief "$PKG" 2>/dev/null | tr -d '\r' | tail -1)
  [ -n "${ACT:-}" ] || ACT="$PKG/com.drbadr.myclinic.MainActivity"
  say "slice=$SLICE device: api $(adb shell getprop ro.build.version.sdk | tr -d '\r') · cores $(adb shell cat /proc/cpuinfo | grep -c processor) · pkg $PKG"
}

shot() { adb exec-out screencap -p > "$OUT/$1.png" 2>/dev/null; }

set_skin() {
  # **دمج مش استبدال.** قبل كده كان بيكتب `clinic.xml` كله بـ`theme_skin` وبس،
  # فأي مفتاح تاني في الملف (منها الجلسة) كان بيتمسح — والتطبيق كان بيرجع
  # لشاشة «بندخل…» بدل الشاشات.
  adb shell am force-stop "$PKG" >/dev/null 2>&1
  sleep 0.4
  local cur
  cur=$(adb shell "run-as $PKG sh -c 'cat shared_prefs/clinic.xml 2>/dev/null'" | tr -d '\r')
  case "$cur" in
    *"<map"*) : ;;
    *) cur="<?xml version='1.0' encoding='utf-8' standalone='yes' ?><map></map>" ;;
  esac
  printf '%s' "$cur" \
    | sed 's|<string name="theme_skin">[^<]*</string>||' \
    | sed "s|</map>|    <string name=\"theme_skin\">$1</string>\n</map>|" \
    | adb shell "run-as $PKG sh -c 'cat > shared_prefs/clinic.xml'" >/dev/null 2>&1
}

# **الدخول قبل أي صورة.** البيلد التجريبي بياخد أي إيميل مع الباسورد التجريبي
# (`DEMO_PASSWORD` = test1234 في `build.gradle.kts`, فلڤر demo). من غير الخطوة دي
# التطبيق بيقف على «بندخل…» وكل الصور تطلع نفس الشاشة.
signin() {
  adb shell pm clear "$PKG" >/dev/null 2>&1
  adb shell am start -n "$ACT" >/dev/null 2>&1
  sleep 3
  local f email_x email_y pass_x pass_y
  f=$(adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb shell cat /sdcard/ui.xml 2>/dev/null | tr -d '\r')
  local b1 b2
  b1=$(printf '%s' "$f" | grep -o 'class="android.widget.EditText"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | sed -n '1p' | sed -n 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/p')
  b2=$(printf '%s' "$f" | grep -o 'class="android.widget.EditText"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | sed -n '2p' | sed -n 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/p')
  if [ -z "${b1:-}" ] || [ -z "${b2:-}" ]; then
    say "signin: مالقيتش خانات الدخول"
    return 1
  fi
  set -- $b1; adb shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 )); sleep 0.6
  adb shell input text 'demo@clinic.local'; sleep 0.6
  set -- $b2; adb shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 )); sleep 0.6
  adb shell input text 'test1234'; sleep 0.6
  adb shell input keyevent 111 >/dev/null 2>&1   # ESC يقفل الكيبورد
  sleep 0.6
  local btn
  btn=$(adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb shell cat /sdcard/ui.xml 2>/dev/null | tr -d '\r' \
        | grep -o 'text="دخول"[^>]*bounds="\[[0-9]*,[0-9]*\]\[[0-9]*,[0-9]*\]"' | head -1 \
        | sed -n 's/.*bounds="\[\([0-9]*\),\([0-9]*\)\]\[\([0-9]*\),\([0-9]*\)\]".*/\1 \2 \3 \4/p')
  if [ -z "${btn:-}" ]; then say "signin: مالقيتش زرار دخول"; return 1; fi
  set -- $btn; adb shell input tap $(( ($1 + $3) / 2 )) $(( ($2 + $4) / 2 ))
  sleep 7
  f=$(adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; adb shell cat /sdcard/ui.xml 2>/dev/null | tr -d '\r')
  if printf '%s' "$f" | grep -q 'resuming_session'; then
    say "signin: لسه على شاشة الانتظار"
    return 1
  fi
  say "signin: دخل"
  return 0
}

set_night() {
  adb shell cmd uimode night "$1" >/dev/null 2>&1
  sleep 0.8
}

open() { # route [timed]
  adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 0.5
  if [ "${2:-}" = "timed" ]; then
    adb shell am start -W -n "$ACT" --es clinic.route "$1" 2>>"$OUT/am.log" | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1
  else
    adb shell am start -n "$ACT" --es clinic.route "$1" >/dev/null 2>&1
  fi
}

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

grid() { # prefix skin mode
  local pre="$1" skin="$2" mode="$3"
  set_skin "$skin"
  set_night "$mode"
  # **اسم الثيم في اسم الملف**: قبل كده كل الثيمات كانت بتكتب نفس الأسماء على نفس
  # الجهاز، فآخر ثيم بس هو اللي كان بيفضل في الأرتيفاكت.
  open home; sleep 2.2; shot "${pre}_${skin}_home"
  open payments; sleep 2.4; shot "${pre}_${skin}_payments"
  open settings; sleep 2.2; shot "${pre}_${skin}_settings"
  open_more; shot "${pre}_${skin}_more"
}

cold() { # skin
  local skin="$1" i t
  set_skin "$skin"
  say ""
  say "== فتح بارد · skin=$skin =="
  for i in 1 2 3 4 5; do
    t=$(open payments timed)
    say "open $i: ${t:-not measured} ms"
  done
}

idle() { # skin
  local skin="$1" f1 f2 j
  set_skin "$skin"
  open payments; sleep 3
  f1=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | sed -n 's/^Total frames rendered: //p' | head -1)
  j=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | sed -n 's/^Janky frames: //p' | head -1)
  sleep 5
  f2=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | sed -n 's/^Total frames rendered: //p' | head -1)
  if [ -n "${f1:-}" ] && [ -n "${f2:-}" ]; then
    say "idle 5s · skin=$skin: $((f2 - f1)) frames (total $f1 -> $f2) · janky: ${j:-?}"
  else
    say "idle 5s · skin=$skin: not measured"
  fi
}

# **صور من الاختبار الآلي** — الطريق اللي بيعدّي شاشة «بندخل…».
#
# نسخة `demo` مابتدخلش Firebase، فالهوية بتفضل `IdentityState.Unknown` و`App.kt`
# بيرسم `ResumingSession` للأبد (سطر ١٥٧٨) — يعني أي محاولة دخول من `adb` مالهاش معنى.
# `SkinShotTest` بيحقن `IdentityState.Ready(ADMIN)` ويرسم `MyClinicApp` كامل ويكتب
# PNG في `filesDir`؛ بنسحبها بـ`run-as`.
# **قياس شاشة الفتح** (٢ يناير ٢٠٢٧): من `am start` لحد ما التاج يختفي من الشجرة.
# السقف المفروض ١٠٠٠ms — الرقم ده هو اللي بيقول إنها بتختفي فعلًا ولا بتقعد.
splash_time() {
  adb shell am force-stop "$PKG" >/dev/null 2>&1
  sleep 0.5
  # **الرقم من جوه التطبيق** (٢/١): التطبيق بيكتب `SPLASH_MS=` في logcat لحظة ما
  # السبلاش تختفي، ومن `Process.getStartElapsedRealtime` — يعني من أول ما العملية
  # بدأت. القياس اللي تحت بـ`uiautomator` بيفضل كاحتياطي، لأنه بياخد أكتر من عمر
  # السبلاش في الشجرة وبيقول «ماشوفتهاش».
  adb logcat -c >/dev/null 2>&1 || true
  local inapp=""
  local t0 t1 ms seen=0
  t0=$(date +%s%3N)
  adb shell am start -n "$ACT" >/dev/null 2>&1
  for i in $(seq 1 60); do
    adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    if adb shell cat /sdcard/ui.xml 2>/dev/null | tr -d '\r' | grep -q 'عيادة د. محمود بدر'; then
      seen=1
    else
      if [ "$seen" = "1" ]; then break; fi
    fi
    sleep 0.1
  done
  t1=$(date +%s%3N)
  inapp=$(adb logcat -d -s MyClinicSplash 2>/dev/null | tr -d '\r' | sed -n 's/.*SPLASH_MS=\([0-9]*\).*/\1/p' | tail -1)
  if [ -n "${inapp:-}" ]; then
    say "splash: ${inapp} ms من أول ما العملية بدأت لحد اختفائها (مقيس جوه التطبيق، سقف ١٠٠٠)"
    return
  fi
  if [ "$seen" = "1" ]; then
    ms=$((t1 - t0))
    say "splash: ظهرت واختفت في $ms ms (سقف ١٠٠٠)"
  else
    say "splash: ماشوفتهاش في الشجرة خالص (يمكن اختفت قبل أول dump)"
  fi
}

instrument_shots() {
  adb install -r /tmp/after.apk >/dev/null 2>&1
  adb install -r -t /tmp/after-test.apk >/dev/null 2>&1 || adb install -r -t /tmp/after-test.apk
  discover
  local tpkg="$PKG.test"
  say ""
  say "== instrumented shots · $tpkg =="
  adb shell am instrument -w -e class com.drbadr.myclinic.SkinShotTest \
    "$tpkg/androidx.test.runner.AndroidJUnitRunner" 2>&1 | tr -d '\r' | tail -30 | tee -a "$NUM.$SLICE" >> "$NUM"
  local f list
  # **بلا `sh -c`**: `adb shell run-as pkg sh -c 'ls files'` بيوصل للجهاز كـ
  # `sh -c ls files` — الكوتس بتتشال في الطرف المحلي، فالأمر بيرجع فاضي والصورة
  # ماتنسحبش (الرن الأول: التست OK والصور ٠). `run-as pkg ls files` مباشرة صح.
  list=$(adb shell run-as "$PKG" ls files 2>/dev/null | tr -d '\r')
  printf '%s\n' "$list" | grep -E '\.png$|\.status\.txt$' | while read -r f; do
    [ -n "${f:-}" ] || continue
    adb exec-out run-as "$PKG" cat "files/$f" > "$OUT/instr_$f" 2>/dev/null
  done
  say "instrumented shots: $(ls "$OUT"/instr_skin-*.png 2>/dev/null | wc -l) png"
  cat "$OUT"/instr_skin-*.status.txt 2>/dev/null | tr -d '\r' | sed 's|^|status: |' | tee -a "$NUM.$SLICE" >> "$NUM"
}

install_after() {
  adb install -r /tmp/after.apk >/dev/null 2>&1 || adb install -r /tmp/after.apk
  discover
}

# ------------------------------------------------------------------ الشرائح
case "$SLICE" in
  before)
    adb install -r -d /tmp/before.apk >/dev/null 2>&1 || adb install -r /tmp/before.apk >/dev/null 2>&1
    discover
    signin
    grid before default no
    grid before default yes
    cold default
    cold royal_gold
    cold glass
    ;;
  g1)
    install_after
    signin
    set_night no
    grid after_light royal_gold no; grid after_dark royal_gold yes
    grid after_light glass no;      grid after_dark glass yes
    grid after_light bubbly no;     grid after_dark bubbly yes
    set_night no
    cold royal_gold
    ;;
  g2)
    install_after
    signin
    set_night no
    grid after_light neon no;    grid after_dark neon yes
    grid after_light minimal no; grid after_dark minimal yes
    grid after_light brutal no;  grid after_dark brutal yes
    grid after_light base no;    grid after_dark base yes
    ;;
  skin)
    instrument_shots
    splash_time
    ;;
  g3)
    install_after
    signin
    set_night no
    grid after_light default no
    grid after_dark default yes
    # شاشة المواعيد: ثيم غير الأساسي والأساسي، الوضعين + السحب
    for skin in royal_gold default; do
      set_skin "$skin"
      for mode in no yes; do
        set_night "$mode"
        open bookings; sleep 2.6; shot "bookings_${skin}_${mode}"
      done
    done
    set_skin royal_gold; set_night no
    open bookings; sleep 2.6; shot "bookings_swipe_0"
    adb shell input swipe 620 700 140 700 220 >/dev/null 2>&1; sleep 1.2; shot "bookings_swipe_left"
    adb shell input swipe 140 700 620 700 220 >/dev/null 2>&1; sleep 1.2; shot "bookings_swipe_right"
    idle default
    idle royal_gold
    idle glass
    idle neon
    idle bubbly
    cold glass
    cold default
    ;;
  *)
    echo "unknown slice: $SLICE"; exit 2;;
esac

say ""
say "slice $SLICE shots so far: $(ls "$OUT"/*.png 2>/dev/null | wc -l)"
[ -f "$OUT/more-misses.txt" ] && say "more-tab misses: $(wc -l < "$OUT/more-misses.txt")"
exit 0
