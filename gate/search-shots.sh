#!/bin/sh
# بحث المرضى: تشغيل تستات الشاشة على الإيموليتور وسحب اللقطات من الجهاز.
#
# ليه سكربت مش سطر في الـworkflow: أكشن الإيموليتور بينفّذ `script` سطر واحد، وعلامات
# التنصيص اللي جواه بتتكسر. والسكربت ده بيطبع فشل التستات من ملفات XML نفسها، لأن
# لوج Gradle بيطلّع اسم التست بس، والرسالة اللي بتقول السبب بتضيع في اللوج الطويل —
# وده بالظبط اللي وقّفنا أول تشغيل: «1 failure» ومفيش رسالة.
set -u

RC=0
gradle :app:connectedDemoAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.drbadr.myclinic.SearchMessageShotTest \
  --no-daemon || RC=$?

# grep -r مش حلقة على نتيجة find: اسم ملف النتيجة فيه مسافة
# («TEST-emulator-5554 - 14.xml»)، والحلقة بتقسم عليه وبتقول «مفيش ملف» وهو موجود.
echo "=== نتايج التستات (من ملفات XML) ==="
grep -rh -o 'testcase name="[^"]*"' app/build/outputs/androidTest-results 2>/dev/null | head -20
echo "--- الفشل:"
grep -rh -o 'failure message="[^"]*"' app/build/outputs/androidTest-results 2>/dev/null | head -10
grep -rh -o 'error message="[^"]*"' app/build/outputs/androidTest-results 2>/dev/null | head -10
# الرسالة لوحدها مش كفاية لو التست وقع باستثناء: أول 40 سطر من كل ملف نتيجة
# بيورّي نوع الاستثناء ومكانه، من غير ما نفتح تقرير HTML على الرانر.
for f in app/build/outputs/androidTest-results/connected/demo/*.xml; do
  [ -f "$f" ] || continue
  echo "--- $f"
  head -c 3000 "$f"
  echo
done

echo "=== صور على الجهاز ==="
adb root >/dev/null 2>&1 || true
adb wait-for-device || true
adb shell 'find /data/user/0 /data/data /sdcard -name "*.png" -newermt "-40 minutes" 2>/dev/null | head -20' || true
adb shell 'find /data/user/0/com.drbadr.myclinic.demo -type d -name "layout-evidence" 2>/dev/null' || true

echo "--- اللي في مجلد التطبيق:"
adb shell 'ls -la /data/user/0/com.drbadr.myclinic.demo/files/ /data/user/0/com.drbadr.myclinic.demo/files/layout-evidence/layout-shots/ 2>&1' || true
adb shell 'cat /data/user/0/com.drbadr.myclinic.demo/files/layout-evidence/layout-shots/*.txt 2>&1' || true
mkdir -p /tmp/shots
adb pull /data/user/0/com.drbadr.myclinic.demo/files/layout-evidence /tmp/shots/evidence || echo "السحب فشل — مفيش مجلد لقطات على الجهاز"
find /tmp/shots -name '*.png' | sort
echo "=== exit $RC ==="
exit $RC
