#!/usr/bin/env bash
# **عدّ فتحات الـKeystore لكل شاشة** (٢/١).
#
# كل `SecretVault.openText` = عملية Keystore كاملة. الشاشات كانت بتنادي `writeStateOf`
# مرة لكل صف، وكل نداء بيفك تشفير الطابور مرتين. الرن ده بيمشي رحلة تنقل وبيطبع لكل
# نقلة: عدد فتحات الـKeystore + فريماتها.
set -uo pipefail
PKG=com.drbadr.myclinic.demo
ACT="$PKG/com.drbadr.myclinic.MainActivity"
OUT=/tmp/tour
mkdir -p "$OUT"
NUM="$OUT/numbers.txt"
: > "$NUM"
say() { echo "$*" | tee -a "$NUM"; }

adb wait-for-device
adb root >/dev/null 2>&1 || true
adb wait-for-device
PKG=$(adb shell pm list packages 2>/dev/null | tr -d '\r' | sed 's/package://' | grep 'myclinic' | grep -E '\.demo$' | head -1)
[ -n "${PKG:-}" ] || PKG=com.drbadr.myclinic.demo
ACT=$(adb shell cmd package resolve-activity --brief "$PKG" 2>/dev/null | tr -d '\r' | tail -1)
[ -n "${ACT:-}" ] || ACT="$PKG/com.drbadr.myclinic.MainActivity"
adb shell pm grant "$PKG" android.permission.POST_NOTIFICATIONS >/dev/null 2>&1 || true
say "device: api $(adb shell getprop ro.build.version.sdk | tr -d '\r') · cores $(adb shell cat /proc/cpuinfo | grep -c processor)"
say "package: $PKG  activity: $ACT"
say ""

say "== فتح بارد (٣) =="
for i in 1 2 3; do
  adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1
  t=$(adb shell am start -W -n "$ACT" 2>>"$OUT/am.log" | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1)
  say "cold run $i: ${t:-not measured} ms"
  sleep 2
done

say ""
say "== رحلة التنقل: فتحات Keystore لكل نقلة =="
adb logcat -c >/dev/null 2>&1
adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1
adb shell am start -W -n "$ACT" --ez tour true >/dev/null 2>&1
sleep 80
adb logcat -d 2>/dev/null | grep -E "JANK\|" | sed 's/^.*JANK|/JANK|/' | sort -u | tee -a "$NUM"
adb logcat -d 2>/dev/null | grep -c "JANK|" >/dev/null 2>&1 || true
say ""
say "== فتح المدفوعات مباشرة (٣) =="
for i in 1 2 3; do
  adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1
  t=$(adb shell am start -W -n "$ACT" 2>>"$OUT/am.log" | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1)
  say "cold run $i: ${t:-not measured} ms"
  sleep 2
done

# ---------------------------------------------------------------------------------
# **الإعدادات** (٢/١): الدكتور داس «الإعدادات» من قائمة «المزيد» والتطبيق جمّد ٧ ثواني.
# الشاشة دي فيها منتقي الثيمات (`ThemeCard`) — ٨ كروت. القياس هنا: زمن أول فريم عند
# الفتح المباشر على الشاشة، وستاك المين ثريد لو عدّى ٢ ثانية.
#
# الفتح المباشر بـ`--es clinic.route settings`: نفس المسار اللي الإشعار بيستخدمه
# (`MainActivity.openFromNotification` → `state.open(Route.Settings)`)، و`--es skin`
# بيحط الثيم قبل الرسم عشان نقيس نفس اللي الدكتور شايله.
# ---------------------------------------------------------------------------------
say ""
say "== الإعدادات: زمن الفتح لكل ثيم =="
for skin in default royal_gold glass brutal neon; do
  for i in 1 2; do
    adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1
    adb logcat -c >/dev/null 2>&1
    t=$(adb shell am start -W -n "$ACT" --es clinic.route settings --es skin "$skin" 2>>"$OUT/am.log" | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1)
    say "settings open (skin=$skin) run $i: ${t:-not measured} ms"
    sleep 2
    adb logcat -d 2>/dev/null | grep -E "JANK\|phase=to-settings" | sed 's/^.*JANK|/JANK|/' | tail -1 | tee -a "$NUM"
    if [ -n "${t:-}" ] && [ "$t" -gt 2000 ] 2>/dev/null; then
      pid=$(adb shell pidof "$PKG" 2>/dev/null | tr -d '\r' | awk '{print $1}')
      if [ -n "${pid:-}" ]; then
        adb shell kill -3 "$pid" >/dev/null 2>&1
        sleep 3
        say "--- main thread stack (skin=$skin, ${t}ms) ---"
        adb shell "cat /data/anr/traces.txt 2>/dev/null" | tr -d '\r' | sed -n '/"main"/,/^$/p' | head -45 | tee -a "$NUM"
      fi
    fi
  done
done

# ---------------------------------------------------------------------------------
# **هل فيه حاجة بتشتغل طول الوقت؟** (٢/١)
#
# الدكتور: «حصل من وقت ما ضفنا الثيمات». الجرد الساكن لقى **صفر** أنيميشن ما بيقفش
# (`rememberInfiniteTransition`/`infiniteRepeatable`/`withInfiniteAnimationFrameMillis`
# مش موجودين في الشجرة خالص). فالسؤال بقى يتقاس مش يتخمّن:
#
# `dumpsys gfxinfo` بيعدّ الفريمات **تراكميًا**. بنقرا العدّاد، ونسيب التطبيق ساكن
# ٥ ثواني من غير أي لمس، ونقراه تاني. الفرق = فريمات اترسمت والتطبيق ساكن.
# سكون حقيقي ≈ ٠–٢. أي رقم كبير معناه فيه حاجة بتعيد الرسم من غير أي إدخال.
# ---------------------------------------------------------------------------------
say ""
say "== المدفوعات: زمن الفتح + فريمات السكون =="
for i in 1 2 3; do
  adb shell am force-stop "$PKG" >/dev/null 2>&1; sleep 1
  t=$(adb shell am start -W -n "$ACT" --es clinic.route payments 2>>"$OUT/am.log" | tr -d '\r' | sed -n 's/^TotalTime: //p' | head -1)
  say "payments open run $i: ${t:-not measured} ms"
  sleep 3
  f1=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | sed -n 's/^Total frames rendered: //p' | head -1)
  sleep 5
  f2=$(adb shell dumpsys gfxinfo "$PKG" 2>/dev/null | tr -d '\r' | sed -n 's/^Total frames rendered: //p' | head -1)
  if [ -n "${f1:-}" ] && [ -n "${f2:-}" ]; then
    say "idle frames in 5s (no input) run $i: $((f2 - f1))   [total $f1 -> $f2]"
  else
    say "idle frames in 5s run $i: not measured"
  fi
  adb logcat -d 2>/dev/null | grep -E "JANK\|phase=to-payments" | sed 's/^.*JANK|/JANK|/' | tail -1 | tee -a "$NUM"
done
