#!/bin/sh
# شوط «حالات الجهاز»: البناء حصل بره، وهنا الإيموليتور بيدوس.
# الملف موجود عشان `script:` في الأكشن بيتنفّذ سطر واحد: أي `#` جوّه سطر بيلغي باقيه،
# وده اللي خلّى لانة كاملة تطلع بدون ولا اختبار (device-tests#254).
set +e
mkdir -p results/stress
adb wait-for-device

# ١) تشغيل بارد والراديو مقفول — من برّه العملية، لأن الاختبار جوّه العملية مابيقدرش يقتلها.
sh gate/stress-airplane.sh > results/stress/airplane.txt 2>&1

# ٢) اختبارات الحالات: الراديو، التخزين، الحركة، الرجوع، الشيك أوت، تعديل الفلوس.
gradle :app:connectedDemoAndroidTest --no-daemon \
  -Pandroid.testInstrumentationRunnerArguments.package=com.drbadr.myclinic.states \
  > results/stress/gradle.log 2>&1
rc=$?
tail -n 40 results/stress/gradle.log

cp -r app/build/outputs/androidTest-results/connected results/stress/xml 2>/dev/null
adb pull /sdcard/Android/data/com.drbadr.myclinic.demo/files/stress results/stress/shots 2>/dev/null
adb exec-out screencap -p > results/stress/final.png 2>/dev/null

tests=$(grep -ho 'tests="[0-9]*"' results/stress/xml/*.xml 2>/dev/null | grep -o '[0-9]*' | awk '{s+=$1} END{print s+0}')
fails=$(grep -ho 'failures="[0-9]*"' results/stress/xml/*.xml 2>/dev/null | grep -o '[0-9]*' | awk '{s+=$1} END{print s+0}')
skips=$(grep -ho 'skipped="[0-9]*"' results/stress/xml/*.xml 2>/dev/null | grep -o '[0-9]*' | awk '{s+=$1} END{print s+0}')
printf 'rc=%s\ntests=%s\nfailures=%s\nskipped=%s\n' "$rc" "${tests:-0}" "${fails:-0}" "${skips:-0}" > results/stress/verdict.txt
if [ "${tests:-0}" -eq 0 ]; then
  printf 'NOT-MEASURED: the states package produced no test results — this is not a pass\n' >> results/stress/verdict.txt
fi
exit $rc
