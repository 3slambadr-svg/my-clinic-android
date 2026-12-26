#!/bin/sh
# SIGKILL على عملية **حيّة** ودفعة في الطابور — وإثبات إن القتل حصل.
#
# اللي بيختلف عن `am force-stop`: ده بيلغي شغل WorkManager والمنبهات وبيوقف الخدمات،
# فمابيقيسش موت العملية زي ما النظام بيعمله لما الذاكرة تخلص. هنا `kill -9`: مفيش
# `onDestroy`، مفيش `onTimeout`، ومفيش فرصة لكتابة معلّقة إنها تخلص.
#
# والقاعدة اللي الحارسين دول موجودين عشانها: **رن مايقدرش يثبت إنه قتل العملية
# مايقدرش ينشر حكم**. كل شرط مسبق فاشل بيطلع `NOT-MEASURED` و`exit 3`، مش أحمر
# ومش أخضر. ومفيش نزول تلقائي لـ`force-stop` لو الـSIGKILL مش ممكن.
#
# الاستخدام: sh gate/queued-payment-kill.sh
#   ADB, PKG, RUNNER, CLASS, OUT, WAIT_MARKER  كلهم يتغيروا من البيئة.
set -u

ADB=${ADB:-adb}
PKG=${PKG:-com.drbadr.myclinic.demo}
RUNNER=${RUNNER:-com.drbadr.myclinic.demo.test/androidx.test.runner.AndroidJUnitRunner}
CLASS=${CLASS:-com.drbadr.myclinic.QueuedPaymentKillTest}
OUT=${OUT:-results/kill}
WAIT_MARKER=${WAIT_MARKER:-120}

mkdir -p "$OUT"
note() { printf 'kill|%s\n' "$*" | tee -a "$OUT/log.txt"; }
not_measured() {
  printf 'NOT-MEASURED: %s\n' "$1" > "$OUT/verdict.txt"
  note "NOT-MEASURED $1"
  exit 3
}

note "adb=$ADB pkg=$PKG class=$CLASS out=$OUT"

# 0) ماركر من تشغيل قديم مش دليل على حاجة.
$ADB shell run-as "$PKG" rm -f files/kill-flight.txt >/dev/null 2>&1 || true

# 1) مرحلة arm في الخلفية: الدفعة على القرص، والتست مستني يتقتل.
$ADB shell am instrument -w -r -e phase arm -e class "$CLASS" "$RUNNER" > "$OUT/arm.txt" 2>&1 &
ARM=$!

# 2) الماركر: من غيره مفيش دليل إن الدفعة كانت متجهزة قبل القتل.
i=0
MARK=""
while [ "$i" -lt "$WAIT_MARKER" ]; do
  MARK=$($ADB shell run-as "$PKG" cat files/kill-flight.txt 2>/dev/null | tr -d '\r')
  case "$MARK" in
    *pid=*) break ;;
  esac
  MARK=""
  sleep 1
  i=$((i + 1))
done
if [ -z "$MARK" ]; then
  kill "$ARM" 2>/dev/null
  not_measured "مرحلة arm ماعملتش ماركر في ${WAIT_MARKER} ثانية — الدفعة ماتجهزتش، فمفيش حاجة تتقتل"
fi
printf '%s\n' "$MARK" > "$OUT/marker.txt"

# 3) العملية عايشة وقت القتل؟ (ده الفحص اللي كان ناقص في رن سابق: القتل عدّى وهو مابيقيسش)
PID_BEFORE=$($ADB shell pidof "$PKG" 2>/dev/null | tr -d '\r' | tr ' ' '\n' | head -1)
if [ -z "$PID_BEFORE" ]; then
  # مش بنستنى الشغل اللي في الخلفية: لو العملية ماتت، مرحلة arm ممكن تكون علّقت،
  # و`wait` مفتوح هنا معناه رن بيموت من غير حكم.
  kill "$ARM" 2>/dev/null
  not_measured "التطبيق مش شغال وقت القتل — القتل كان هيعدّي وهو مابيقيسش حاجة"
fi
printf '%s\n' "$PID_BEFORE" > "$OUT/pid-before.txt"

# 4) SIGKILL. لو مفيش صلاحية، محاولة واحدة بـ root؛ وبعدها نقول إننا مش قادرين.
$ADB shell kill -9 "$PID_BEFORE" >/dev/null 2>&1
KILL_RC=$?
if [ "$KILL_RC" -ne 0 ]; then
  note "kill -9 اترفض (rc=$KILL_RC) — محاولة بـ root"
  $ADB root >/dev/null 2>&1
  sleep 2
  $ADB wait-for-device >/dev/null 2>&1
  $ADB shell kill -9 "$PID_BEFORE" >/dev/null 2>&1
  KILL_RC=$?
fi
# بنستنى العملية تختفي، بس بحد. `wait` مفتوح على شغل في الخلفية بيعلّق السكربت
# للأبد لو القتل ماحصلش — وساعتها الرن يبان «شغال» بدل ما يقول NOT-MEASURED.
n=0
while [ "$n" -lt 15 ]; do
  PID_AFTER=$($ADB shell pidof "$PKG" 2>/dev/null | tr -d '\r')
  [ -z "$PID_AFTER" ] && break
  sleep 1
  n=$((n + 1))
done
n=0
ARM_RC=1
while [ "$n" -lt 5 ]; do
  if ! kill -0 "$ARM" 2>/dev/null; then
    wait "$ARM" 2>/dev/null
    ARM_RC=$?
    break
  fi
  sleep 1
  n=$((n + 1))
done
kill "$ARM" 2>/dev/null
printf 'arm_rc=%s kill_rc=%s\n' "$ARM_RC" "$KILL_RC" > "$OUT/arm-rc.txt"
if [ "$KILL_RC" -ne 0 ]; then
  not_measured "مقدرتش أعمل SIGKILL (kill -9 rc=$KILL_RC) — الصورة دي مابتدعمش root. مش نازل لـ force-stop لأن ده حدث تاني"
fi

# 5) القتل حصل فعلاً؟ اتنين مشاهدين: العملية اختفت، والـ instrumentation مات.
if [ -n "$PID_AFTER" ]; then
  not_measured "العملية عايشة بعد kill -9 (pid=$PID_AFTER) — القتل ماحصلش"
fi
if [ "$ARM_RC" -eq 0 ]; then
  not_measured "مرحلة arm خلصت لوحدها (rc=0) — القتل ماجاش وهي مستنية"
fi

# 6) مرحلة read في عملية جديدة.
$ADB shell am instrument -w -r -e phase read -e class "$CLASS" "$RUNNER" > "$OUT/read.txt" 2>&1
READ_RC=$?
printf 'read_rc=%s\n' "$READ_RC" >> "$OUT/arm-rc.txt"

if [ "$READ_RC" -eq 0 ] && grep -q 'OK (' "$OUT/read.txt"; then
  printf 'PASS: SIGKILL على عملية حيّة، والدفعة فضلت بند واحد بنفس النسخة\n' > "$OUT/verdict.txt"
  note "PASS pid_before=$PID_BEFORE kill_rc=$KILL_RC read_rc=$READ_RC"
  exit 0
fi
{
  printf 'FAIL: مرحلة read رجعت %s\n' "$READ_RC"
  grep -E 'FAILURES|AssertionError|KILL-READ' "$OUT/read.txt" | head -20
} > "$OUT/verdict.txt"
note "FAIL read_rc=$READ_RC pid_before=$PID_BEFORE kill_rc=$KILL_RC"
exit 1
