#!/bin/sh
# تشغيل بارد والراديو مقفول، من شغّال ADB — مش من جوه العملية.
#
# الاختبارات اللي جوه التطبيق بتشتغل في نفس عملية التطبيق، فماتقدرش تقتله وتشوف
# الفتحة اللي بعده. الفتحة الباردة دي بتتقاس من هنا: طيران، قتل، فتح، صورة، ولوج.
# الملف بيسجّل حقائق بس (في كام FATAL، في كام ANR، الشاشة فيها الرئيسية ولا لأ)؛
# الحكم على التطبيق بيتكتب في التقرير، مش هنا.
set -u
PKG=com.drbadr.myclinic.demo
OUT=results/stress
mkdir -p "$OUT"

adb shell cmd connectivity airplane-mode enable > "$OUT/airplane-mode.txt" 2>&1
sleep 3
adb shell am force-stop "$PKG"
adb logcat -c
adb shell am start -W -n "$PKG"/com.drbadr.myclinic.MainActivity > "$OUT/cold-start-offline.txt" 2>&1
sleep 12
adb shell uiautomator dump /sdcard/ui-offline.xml > /dev/null 2>&1
adb pull /sdcard/ui-offline.xml "$OUT/ui-offline.xml" > /dev/null 2>&1
adb exec-out screencap -p > "$OUT/cold-start-offline.png" 2>/dev/null
adb logcat -d -v time > "$OUT/logcat-offline.txt" 2>/dev/null

fatal=$(grep -c "FATAL EXCEPTION" "$OUT/logcat-offline.txt" 2>/dev/null)
anr=$(grep -c "ANR in $PKG" "$OUT/logcat-offline.txt" 2>/dev/null)
home=$(grep -c "حجوزات النهاردة\|طابور النهاردة" "$OUT/ui-offline.xml" 2>/dev/null)
started=$(grep -c "Status: ok" "$OUT/cold-start-offline.txt" 2>/dev/null)
printf 'radio=off\nactivity_started_ok=%s\nfatal_exceptions=%s\nanr=%s\nhome_text_on_screen=%s\n' \
  "${started:-0}" "${fatal:-0}" "${anr:-0}" "${home:-0}" > "$OUT/airplane-verdict.txt"

adb shell cmd connectivity airplane-mode disable > /dev/null 2>&1
exit 0
