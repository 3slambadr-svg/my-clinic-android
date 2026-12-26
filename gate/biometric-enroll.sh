#!/usr/bin/env bash
# هل الجهاز ده يقدر يسجّل بصمة أصلاً، وبأي طريقة؟
#
# الاختبار اللي بيصور شاشة القفل بالبصمة محتاج بصمة متسجلة على الجهاز. السكربت ده
# بيحاول كل الطرق اللي الإيموليتور بيعرضها، وبيسجّل النتيجة زي ما هي — نجاح أو
# سبب الفشل — عشان اللانز يقول الحقيقة بدل ما الاختبار يتخطى ويبان أخضر.
set -u
out="${1:-results/biometric/enroll.txt}"
mkdir -p "$(dirname "$out")"
say() { echo "$@" | tee -a "$out"; }

say "== biometric probe $(date -u +%FT%TZ) =="
say "sdk=$(adb shell getprop ro.build.version.sdk | tr -d '\r') model=$(adb shell getprop ro.product.model | tr -d '\r')"

say "== before: can the device authenticate? =="
adb shell dumpsys fingerprint 2>/dev/null | grep -i "enroll\|sensor\|state" | head -6 | tee -a "$out" || say "(no dumpsys fingerprint)"

say "== try 1: emulator console finger touch =="
touch_out=$(adb -e emu finger touch 1 2>&1 | tr -d '\r')
say "finger touch -> $touch_out"

if echo "$touch_out" | grep -qi "ok"; then
  say "RESULT enrolled=yes method=emu-console"
  exit 0
fi

say "== try 2: a device PIN first, then retry (enrollment needs a secure lock) =="
adb shell locksettings set-pin 1234 2>&1 | head -2 | tee -a "$out" || true
sleep 2
touch_out2=$(adb -e emu finger touch 1 2>&1 | tr -d '\r')
say "finger touch after pin -> $touch_out2"
if echo "$touch_out2" | grep -qi "ok"; then
  say "RESULT enrolled=yes method=emu-console-after-pin"
  exit 0
fi

say "== try 3: is there a cmd surface? =="
for c in "cmd fingerprint" "cmd biometric" "cmd lock_settings"; do
  say "-- $c: $(adb shell $c 2>&1 | head -3 | tr -d '\r' | tr '\n' ' ')"
done

say "RESULT enrolled=no reason=$(echo "$touch_out" | head -1)"
exit 0
