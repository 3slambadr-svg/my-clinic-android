#!/bin/sh
# التلات أسئلة اللي لازم تتسأل قبل ما الشوط يتكتب عنه أي حكم:
#   1. هل التطبيق اتركّب على الجهاز أصلاً؟
#   2. هل أي فحص كتب حكم؟
#   3. هل السواق (layout driver) قال إنه فحص؟
# الشوط اللي مبيعديش التلاتة دول مش أخضر ومش أحمر: هو NOT-MEASURED.
# الاستخدام: sh gate/publish-check.sh /tmp/lane-artifacts /tmp/verdicts.txt
set -u
ART=${1:-/tmp/lane-artifacts}
OUT=${2:-/tmp/verdicts.txt}
: > "$OUT"
total=0; measured=0; no_verdict=0; never=0
for a in "$ART"/layout-*; do
  [ -d "$a" ] || continue
  total=$((total + 1))
  name=${a##*/}
  gradle_log=$(find "$a" -name 'gradle-connected.log' -print -quit 2>/dev/null)
  report=$(find "$a" -name 'layout-report.log' -print -quit 2>/dev/null)
  verdict=$(find "$a" -iname '*verdict*' -print -quit 2>/dev/null)
  installed=no
  if [ -n "$gradle_log" ] && grep -qE 'Installing APK|Starting [0-9]+ tests|Starting .* tests on' "$gradle_log"; then installed=yes; fi
  if [ -d "$a/app/build/outputs/androidTest-results/connected" ]; then installed=yes; fi
  driver=no;  [ -n "$report" ] && [ -s "$report" ] && driver=yes
  said=no;    [ -n "$verdict" ] && said=yes
  if [ "$installed" = yes ] && [ "$driver" = yes ] && [ "$said" = yes ]; then
    measured=$((measured + 1))
    printf '%s measured=yes installed=%s driver=%s verdict=%s\n' "$name" "$installed" "$driver" "$said" >> "$OUT"
  else
    if [ "$installed" = no ]; then never=$((never + 1)); else no_verdict=$((no_verdict + 1)); fi
    printf '%s measured=NO installed=%s driver=%s verdict=%s\n' "$name" "$installed" "$driver" "$said" >> "$OUT"
  fi
done
printf 'lanes=%s measured=%s with_no_verdict=%s never_measured=%s\n' "$total" "$measured" "$no_verdict" "$never" >> "$OUT"
echo "lanes=$total measured=$measured with no verdict=$no_verdict never measured anything=$never"
if [ "$total" -eq 0 ]; then
  echo "NOT-MEASURED: no lane artifacts were downloaded at all - nothing about this ref was measured" | tee -a "$OUT"
  exit 1
fi
if [ "$never" -gt 0 ]; then
  echo "NOT-MEASURED: $never lane(s) never installed the app - that is not a test failure and not a pass" | tee -a "$OUT"
fi
if [ "$no_verdict" -gt 0 ]; then
  echo "NOT-MEASURED: $no_verdict lane(s) installed the app but no check wrote a verdict" | tee -a "$OUT"
fi
exit 0
