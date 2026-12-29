#!/bin/sh
# فتح التطبيق بالطيران مقفول — الرقم اللي الدكتور طلبه بالنص (٢٩/١٢ 12:47):
#
#   «من لحظة ما التطبيق يفتح لحد ما الأرقام تبان على الهوم = أقل من ١٠٠٠ مللي،
#    والطيران مقفول. ابعتلي الرقم اللي قِسته مع الصورة.»
#
# إزاي بنقيس من غير ما نقيس أداة القياس نفسها:
#   ١) الرقم الأول من **النظام**: `am start -W` بيرجّع `TotalTime` = الوقت لحد أول
#      فريم مرسوم. ده مش رأيي في التطبيق، ده رقم الـActivityManager.
#   ٢) والرقم التاني من **الشجرة**: أول `uiautomator dump` بعد الفتح بنشوف فيه
#      الأرقام ولا لأ، وبنكتب بعد كام مللي اتاخد اللقطة.
#
# القيد اللي لازم يتقال مع الرقم: `uiautomator dump` نفسها بتاخد ٣٠٠-٦٠٠ مللي،
# فالرقم التاني سقف أعلى (upper bound) مش قياس دقيق. الرقم الأول هو الحكم على
# «أقل من ثانية»، والتاني بيقول إن اللي ظهر هو الأرقام مش شاشة فاضية.
set -u
PKG=${PKG:-com.drbadr.myclinic.demo}
ACT=${ACT:-com.drbadr.myclinic.MainActivity}
SHOT=${SHOT:-results/stress/cold-open.png}

say() { echo "$@"; }

say "== COLD-OPEN: $PKG / $ACT"

# الطيران الأول: عشان أي قراية سحابة تفشل ويثبت إن الشاشة جاية من الجهاز.
adb shell cmd connectivity airplane-mode enable >/dev/null 2>&1
adb shell settings put global airplane_mode_on 1 >/dev/null 2>&1
sleep 2
say "airplane: $(adb shell settings get global airplane_mode_on 2>/dev/null | tr -d '\r')"

# التطبيق بيتقفل بالكامل: من غير كده إحنا بنقيس استئناف مش فتحة.
adb shell am force-stop "$PKG" >/dev/null 2>&1
sleep 1
adb logcat -c >/dev/null 2>&1 || true

# الرقم الرسمي: TotalTime من ActivityManager.
START=$(adb shell am start -W -n "$PKG/$ACT" 2>&1)
echo "$START" | tr -d '\r'
TOTAL=$(echo "$START" | tr -d '\r' | awk -F': *' '/^TotalTime:/ {print $2}' | head -1)
WAIT=$(echo "$START" | tr -d '\r' | awk -F': *' '/^WaitTime:/ {print $2}' | head -1)

# اللقطة: بنعدّ من نفس اللحظة اللي `am start` رجع فيها لحد ما الشجرة فيها رقم.
T0=$(date +%s%3N)
FOUND=no
DUMP_MS=""
for i in 1 2 3 4 5 6; do
  adb shell uiautomator dump /sdcard/cold-open.xml >/dev/null 2>&1
  adb pull /sdcard/cold-open.xml /tmp/cold-open.xml >/dev/null 2>&1
  NOW=$(date +%s%3N)
  if [ -f /tmp/cold-open.xml ]; then
    # «الأرقام» = أي مبلغ على الرئيسية. الشاشة الفاضية مافيهاش «ج.م».
    if grep -q "ج.م" /tmp/cold-open.xml 2>/dev/null; then
      FOUND=yes
      DUMP_MS=$((NOW - T0))
      cp /tmp/cold-open.xml results/stress/cold-open.xml 2>/dev/null || true
      break
    fi
  fi
  sleep 0.2
done

adb exec-out screencap -p > "$SHOT" 2>/dev/null || true

say "COLD-OPEN total_ms=${TOTAL:-?} wait_ms=${WAIT:-?} numbers_in_tree=$FOUND dump_after_ms=${DUMP_MS:-?} shot=$SHOT"

# الحكم: «أقل من ١٠٠٠» بالنص، وبيتكتب كسطر واحد بيتقرا بالـgrep.
if [ "${TOTAL:-}" != "" ] && [ "$TOTAL" -lt 1000 ] 2>/dev/null && [ "$FOUND" = yes ]; then
  say "COLD-OPEN-VERDICT PASS total_ms=$TOTAL"
  RC=0
else
  say "COLD-OPEN-VERDICT FAIL total_ms=${TOTAL:-?} numbers_in_tree=$FOUND"
  RC=1
fi

# الطيران يرجع زي ما كان — جهاز الـCI بيتنضف، بس السكربت مابيسيبش أثر.
adb shell cmd connectivity airplane-mode disable >/dev/null 2>&1
adb shell settings put global airplane_mode_on 0 >/dev/null 2>&1
exit $RC
