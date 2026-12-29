#!/bin/sh
# شوط الإثبات: يثبّت الـdemo APK، يفتح التطبيق، ويسيب gate/evidence.py يصوّر التلاتة.
# الملف ده موجود عشان سكربت الـemulator بيتنفّذ سطر سطر و`#` جوّه سطر بيعلّق باقيه.
set +e
adb wait-for-device
i=0
while [ "$i" -lt 180 ]; do
  b=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')
  [ "$b" = "1" ] && break
  i=$((i+1))
  sleep 2
done
echo "boot_completed=$b after $((i*2))s"
sleep 30
adb shell input keyevent KEYCODE_HOME
sleep 5
adb shell settings put global window_animation_scale 0.0
adb shell settings put global transition_animation_scale 0.0
adb shell settings put global animator_duration_scale 0.0
APK=$(ls app/build/outputs/apk/demo/*.apk | head -n 1)
echo "evidence apk $APK"
adb install -r -t "$APK"
adb shell pm grant com.drbadr.myclinic.demo android.permission.POST_NOTIFICATIONS
mkdir -p results/evidence
python3 gate/evidence.py > results/evidence/run.log 2>&1
rc=$?
echo "evidence rc=$rc"
tail -n 80 results/evidence/run.log
printf 'rc=%s\n' "$rc" > results/evidence/verdict.txt
ls -la results/evidence
exit $rc
