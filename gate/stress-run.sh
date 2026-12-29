#!/bin/sh
# شوط «حالات الجهاز»: البناء حصل بره، وهنا الإيموليتور بيدوس.
# الملف موجود عشان `script:` في الأكشن بيتنفّذ سطر واحد: أي `#` جوّه سطر بيلغي باقيه،
# وده اللي خلّى لانة كاملة تطلع بدون ولا اختبار (device-tests#254).
set +e
mkdir -p results/stress
# **تفريغ قبل الشوط.** خطوة «Keep the evidence» بتاخد كل حاجة في `results/stress` ما عدا
# `run-*`، فأي ملف الرن ده مابيكتبهوش بيتنقل من الرن اللي قبله باسم جديد: ملف نافذة
# `-1` في «كل رن»، و`gradle.log` بيقول ١٥ تست في رن فيه ٨، وXML بتاع ٠٣:٢٧ تحت رن
# ٠٣:٤٠. التفريغ هنا بيضمن إن اللي بيتنقل هو اللي الرن ده كتبه بس.
rm -rf results/stress/xml results/stress/xml-control results/stress/shots
rm -f results/stress/*.txt results/stress/*.log

# ٠) التنصيب قبل أي حاجة: الفتحة الباردة في الخطوة اللي بعدها محتاجة التطبيق على الجهاز.
apk=$(ls app/build/outputs/apk/demo/*.apk 2>/dev/null | head -n 1)
adb install -r -t "$apk" > results/stress/install.txt 2>&1
grep -c "Success" results/stress/install.txt > results/stress/install-ok.txt

# ١) تشغيل بارد والراديو مقفول — من برّه العملية، لأن الاختبار جوّه العملية مابيقدرش يقتلها.
sh gate/stress-airplane.sh > results/stress/airplane.txt 2>&1

# ٢) اختبارات الحالات: الراديو، التخزين، الحركة، الرجوع، الشيك أوت، تعديل الفلوس.
gradle :app:connectedDemoAndroidTest --no-daemon \
  -Pandroid.testInstrumentationRunnerArguments.package=com.drbadr.myclinic.states \
  -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true \
  > results/stress/gradle.log 2>&1
rc=$?
tail -n 40 results/stress/gradle.log

# ٣) حوارات الزجاج على خط ٢.٠: تراكب النصوص ووصول الأزرار (GlassDialogsAtFont2Test).
gradle :app:connectedDemoAndroidTest --no-daemon \
  -Pandroid.testInstrumentationRunnerArguments.class=com.drbadr.myclinic.layout.GlassDialogsAtFont2Test \
  -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true \
  > results/stress/gradle-dialogs.log 2>&1
echo "dialogs rc=$?"; tail -n 30 results/stress/gradle-dialogs.log

# ٤) صور الستة اللي الدكتور طلبهم (DoctorSixShotsTest).
gradle :app:connectedDemoAndroidTest --no-daemon \
  -Pandroid.testInstrumentationRunnerArguments.class=com.drbadr.myclinic.states.DoctorSixShotsTest \
  -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true \
  > results/stress/gradle-doctor.log 2>&1
echo "doctor shots rc=$?"; tail -n 30 results/stress/gradle-doctor.log

mkdir -p results/stress/xml
cp -r app/build/outputs/androidTest-results/connected/. results/stress/xml/ 2>/dev/null

# التحكم: اختبار الريبو نفسه للحالة دي (`LiveRefreshTest`: دفعة من عميل تاني توصل
# للشاشة المفتوحة). لو ده عدّى والاختبار بتاعنا لأ، الفرق في الهارنس مش في التطبيق.
gradle :app:connectedDemoAndroidTest --no-daemon \
  -Pandroid.testInstrumentationRunnerArguments.class=com.drbadr.myclinic.LiveRefreshTest \
  > results/stress/gradle-control.log 2>&1
control_rc=$?
mkdir -p results/stress/xml-control
cp -r app/build/outputs/androidTest-results/connected/. results/stress/xml-control/ 2>/dev/null
printf 'control_rc=%s\n' "$control_rc" >> results/stress/verdict.txt

# الصور: الاختبارات بتكتبها في files/stress جوه التطبيق، والـrun-as هو الطريق المسموح.
#
# **بس `connectedDemoAndroidTest` بيشيل الـAPK لما يخلص**، فـ`run-as` بيرجع
# `unknown package` والسحب بيفشل — والسكربت كان بيكمّل ويكتب ملف من رن قديم بنفس الاسم.
# عشان كده: إعادة تركيب الـAPK قبل السحب.
adb install -r -t "$apk" >/dev/null 2>&1
# **مكان الصور: external files، مش internal.** `StatesBase.shot` بيكتب في
# `getExternalFilesDir(null)/stress` = `/sdcard/Android/data/<pkg>/files/stress`.
# السكربت كان بيسحب `files/stress` (الداخلي) فبيرجع «No such file or directory»
# في كل رن، والصور عمرها ما وصلت — عشان كده `المزيد` والشريط السفلي ماكانش ليهم
# دليل بصري في أي رن.
SHOTS_DIR=/sdcard/Android/data/com.drbadr.myclinic.demo/files/stress
adb shell ls -l "$SHOTS_DIR" > results/stress/shots-listing.txt 2>&1
rm -rf /tmp/stress-shots && mkdir -p /tmp/stress-shots
adb pull "$SHOTS_DIR" /tmp/stress-shots/ >> results/stress/shots-listing.txt 2>&1
# والطريق القديم (run-as) بيفضل كاحتياط لو الجهاز ماسمحش بالـpull.
if [ ! -d /tmp/stress-shots/stress ] || [ -z "$(ls -A /tmp/stress-shots/stress 2>/dev/null)" ]; then
  adb exec-out run-as com.drbadr.myclinic.demo sh -c 'cd files && tar -cf - stress' > /tmp/stress-shots.tar 2>/dev/null
  mkdir -p /tmp/stress-shots && tar -xf /tmp/stress-shots.tar -C /tmp/stress-shots 2>/dev/null
fi
mv /tmp/stress-shots/stress /tmp/stress-shots/_s 2>/dev/null || true
# **وتفريغ قبل الاستخراج**: من غير `rm -rf` الملفات القديمة بتفضل، وملف رن قديم
# بيتنقل باسم رن جديد — وده اللي خلّى `-1` يبان في رنات كتير كأنه قياس.
rm -rf results/stress/shots
mkdir -p results/stress/shots
cp -a /tmp/stress-shots/_s/. results/stress/shots/ 2>/dev/null || true
find results/stress/shots -type f | sed 's/^/shot: /' >> results/stress/shots-listing.txt

adb exec-out screencap -p > results/stress/final.png 2>/dev/null

tests=$(find results/stress/xml -name 'TEST-*.xml' -exec grep -ho 'tests="[0-9]*"' {} + 2>/dev/null | grep -o '[0-9]*' | awk '{s+=$1} END{print s+0}')
fails=$(find results/stress/xml -name 'TEST-*.xml' -exec grep -ho 'failures="[0-9]*"' {} + 2>/dev/null | grep -o '[0-9]*' | awk '{s+=$1} END{print s+0}')
skips=$(find results/stress/xml -name 'TEST-*.xml' -exec grep -ho 'skipped="[0-9]*"' {} + 2>/dev/null | grep -o '[0-9]*' | awk '{s+=$1} END{print s+0}')
printf 'rc=%s\ntests=%s\nfailures=%s\nskipped=%s\n' "$rc" "${tests:-0}" "${fails:-0}" "${skips:-0}" > results/stress/verdict.txt
if [ "${tests:-0}" -eq 0 ]; then
  printf 'NOT-MEASURED: the states package produced no test results — this is not a pass\n' >> results/stress/verdict.txt
fi
exit $rc
