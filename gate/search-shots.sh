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

echo "=== صور على الجهاز ==="
adb root >/dev/null 2>&1 || true
adb wait-for-device || true
adb shell 'find /data/user/0 /data/data /sdcard -name "*.png" -newermt "-40 minutes" 2>/dev/null | head -20' || true
adb shell 'find /data/user/0/com.drbadr.myclinic.demo -type d -name "layout-evidence" 2>/dev/null' || true

mkdir -p /tmp/shots
adb pull /data/user/0/com.drbadr.myclinic.demo/files/layout-evidence /tmp/shots/evidence || echo "السحب فشل — مفيش مجلد لقطات على الجهاز"
find /tmp/shots -name '*.png' | sort
echo "=== exit $RC ==="
exit $RC
