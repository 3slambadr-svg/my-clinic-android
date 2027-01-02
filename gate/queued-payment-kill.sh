#!/bin/sh
# ============================================================================
# قتل حقيقي على العملية اللي كتبت الطابور — والحكم من القتل، مش من الفشل.
#
# المشكلة اللي الملف ده موجود عشانها: اللانة القديمة كانت بتشغّل seed بـ
# `am instrument -w`، والـ instrumentation بتخلص فالعملية بتموت لوحدها، وبعدها
# `am force-stop` مابيلاقيش حاجة يقتلها. النتيجة كانت KILL-MEASURED-NOTHING:
# «الطابور عاش بعد الموت» كان كلام عن موت طبيعي، مش عن قتل.
#
# هنا: seed بتشتغل **من غير -w**، وبعد ما تكتب الدفعة في الطابور تفضل عايشة
# (`-e hold`). اللانة بتستنى pidها في ملف الطابور، وبتشوف الدفعة على القرص،
# وبعدين بتقتل **نفس العملية دي**، وبتأكد إنها اختفت، وبعدين بتشغّل read في
# عملية جديدة.
#
# كل سبب فشل ليه اسمه في reasons.txt، والحكم في verdict.txt:
#   RUN-AS-UNAVAILABLE        مش قادرين نقرا ملف التطبيق — مفيش دليل أصلاً.
#   SEED-NEVER-STARTED        مفيش seed_pid اتكتب: الـ seed ماشتغلتش أو وقعت قبل الكتابة.
#   SEED-WROTE-NO-MARKER      مرحلة seed ماسجلتش اللي شافته في الطابور — مفيش دليل.
#   PAYMENT-NEVER-QUEUED      الدفعة مش في الطابور بعد addPayment: اتحفظت في الذاكرة بس.
#   MARKER-LOST-ON-KILL       ملف العلامة نفسه اختفى بعد القتل — القرص مابقاش موثوق.
#
# (PAYMENT-NOT-ON-DISK اتشال: كان بيدوّر على معرّف الدفعة كنص في outbox.xml،
#  والطابور مشفّر بمفتاح Keystore — فالسطر ده كان بيقول «مش على القرص» على كود
#  سليم. الدليل بقى من فك التشفير نفسه: التست بيكتب on-disk-before/after.txt من
#  Outbox.pendingIds، والسكربت بيقرا الملفين دول.)
#   KILL-MEASURED-NOTHING     مفيش عملية حية وقت القتل — القتل ماضربش على حاجة.
#   KILL-WRONG-PROCESS        العملية الحية مش اللي كتبت الطابور.
#   KILL-DID-NOT-LAND         العملية لسه عايشة بعد am force-stop.
#   QUEUE-FILE-LOST-ON-KILL   الدفعة اختفت من الملف بعد القتل.
#   READ-NEVER-RAN            مرحلة read ماجابتش OK — مفيش حكم.
#   READ-CONTROL-MISSING      الضابط السلبي ماشتغلش — الحكم ممكن يعدّي على ثابت.
#   QUEUE-LOST-AFTER-KILL     read قرت الطابور والدفعة مش موجودة فيه (مش مستعمل دلوقتي:
#                             بقى SCREEN-DID-NOT-SHOW-QUEUED أو READ-NOT-MARKED-INCOMPLETE).
#   READ-NOT-MARKED-INCOMPLETE read وقفت عند علم «القراية ناقصة» قبل ما تقرا الدفعة.
#   READ-DID-NOT-START        مرحلة read ماشتغلتش خالص — مفيش علامة مرحلة.
#   SCREEN-DID-NOT-SHOW-QUEUED read قرت الدفعة من الطابور والشاشة ماعرضتش الصف.
#
# الاستخدام: sh gate/queued-payment-kill.sh
# ============================================================================
set -u

Q_PKG=${Q_PKG:-com.drbadr.myclinic.demo}
Q_RUNNER=${Q_RUNNER:-com.drbadr.myclinic.demo.test/androidx.test.runner.AndroidJUnitRunner}
Q_CLASS=${Q_CLASS:-com.drbadr.myclinic.QueuedPaymentRestartTest}
OUT=${OUT:-results/queued}
PAY_ID=${PAY_ID:-pay-restart}
HOLD_MS=${HOLD_MS:-90000}
READY_TIMEOUT=${READY_TIMEOUT:-60}
LIVE_TIMEOUT=${LIVE_TIMEOUT:-15}
GONE_TIMEOUT=${GONE_TIMEOUT:-15}

mkdir -p "$OUT"
rm -f "$OUT/seed-launch.txt" "$OUT/seed-ready.txt" "$OUT/pid-before-kill.txt" \
      "$OUT/pid-after-kill.txt" "$OUT/kill.txt" "$OUT/outbox-before-kill.xml" \
      "$OUT/outbox-after-kill.xml" "$OUT/phase-read.txt" "$OUT/phase-read-retry.txt" "$OUT/read-data-ok.txt" "$OUT/verdict.txt" \
      "$OUT/reasons.txt" "$OUT/logcat.txt"

NOTES="$OUT/reasons.txt"
: > "$NOTES"
failed=0
abort=0
seed_pid=""
live=""
after=""
seed_launch_rc=""
read_rc=""
read_tests=""
disk_before=no
disk_after=no

note() { printf '%s: %s\n' "$1" "$2" | tee -a "$NOTES"; }

# ---- 0) لازم يكون فيه تطبيق، ولازم نقدر نقرا ملفه -------------------------
if ! adb shell pm path "$Q_PKG" 2>/dev/null | tr -d '\r' | grep -q '^package:'; then
  note SEED-NEVER-STARTED "التطبيق $Q_PKG مش متركّب على الجهاز — مفيش عملية تتقتل ومفيش طابور يتقاس"
  abort=1; failed=1
fi
if [ "$abort" -eq 0 ]; then
  if ! adb shell run-as "$Q_PKG" id 2>&1 | tr -d '\r' | grep -q 'uid='; then
    note RUN-AS-UNAVAILABLE "run-as $Q_PKG مابيشتغلش (نسخة مش debuggable؟) — مفيش طريقة نقرا بيها ملف الطابور، فمفيش دليل"
    abort=1; failed=1
  fi
fi

# ---- 1) امسح أثر أي جري قديم: pid قديم أو طابور قديم بيتقروا كأنهم من الجري ده
if [ "$abort" -eq 0 ]; then
  adb shell am force-stop "$Q_PKG" >/dev/null 2>&1 || true
  adb shell run-as "$Q_PKG" rm -f shared_prefs/outbox.xml files/queued/read-data-ok.txt files/queued/stage-load.txt files/queued/read-shape.txt files/queued/queued-row.txt files/queued/payments-semantics.txt files/queued/payments-screen.png > "$OUT/wipe.txt" 2>&1 || true
  if adb shell run-as "$Q_PKG" ls shared_prefs/outbox.xml 2>/dev/null | tr -d '\r' | grep -q outbox; then
    note SEED-NEVER-STARTED "ملف الطابور القديم ماتمسحش — الطابور اللي هيتقاس مش مضمون إنه من الجري ده"
    abort=1; failed=1
  fi
fi

# ---- 2) seed من غير -w: العملية تفضل عايشة بعد ما تكتب ---------------------
if [ "$abort" -eq 0 ]; then
  # من غير -w: الأمر بيرجع فورًا والـ instrumentation بتفضل شغالة في عملية التطبيق.
  # `timeout` عشان لو adb نفسه علّق، اللانة تفضل ماشية بدل ما تعلق 45 دقيقة.
  timeout 60 adb shell am instrument -r -e phase seed -e hold "$HOLD_MS" -e class "$Q_CLASS" "$Q_RUNNER" \
    > "$OUT/seed-launch.txt" 2>&1
  seed_launch_rc=$?
  printf 'seed_launch_rc=%s hold_ms=%s\n' "$seed_launch_rc" "$HOLD_MS" >> "$OUT/seed-launch.txt"
fi

# ---- 3) استنى pid الكاتب يظهر في ملف الطابور -------------------------------
i=0
while [ "$abort" -eq 0 ] && [ "$i" -lt "$READY_TIMEOUT" ]; do
  seed_pid=$(adb shell run-as "$Q_PKG" cat shared_prefs/outbox.xml 2>/dev/null \
    | tr -d '\r' \
    | sed -n 's/.*<int name="seed_pid" value="\([0-9][0-9]*\)".*/\1/p' \
    | head -n 1)
  [ -n "$seed_pid" ] && break
  i=$((i + 1))
  sleep 1
done
printf 'seed_pid=%s waited_s=%s\n' "$seed_pid" "$i" > "$OUT/seed-ready.txt"
if [ "$abort" -eq 0 ] && [ -z "$seed_pid" ]; then
  note SEED-NEVER-STARTED "مفيش seed_pid في الطابور بعد ${READY_TIMEOUT} ثانية — الـ seed ماشتغلتش، أو وقعت قبل ما تكتب الدفعة (شوف seed-launch.txt)"
  abort=1; failed=1
fi

# ---- 4) الدفعة على القرص قبل القتل: من فك التشفير، مش من الـXML -------
if [ "$abort" -eq 0 ]; then
  adb shell run-as "$Q_PKG" cat files/queued/on-disk-before.txt > "$OUT/on-disk-before.txt" 2>/dev/null
  if [ ! -s "$OUT/on-disk-before.txt" ]; then
    note SEED-WROTE-NO-MARKER "مرحلة seed ماسجلتش اللي شافته في الطابور (files/queued/on-disk-before.txt) — مفيش دليل على إن الدفعة اتحددت، فمفيش حاجة تتقاس"
    abort=1; failed=1
  elif grep -q 'payment=true' "$OUT/on-disk-before.txt"; then
    disk_before=yes
  else
    note PAYMENT-NEVER-QUEUED "الدفعة مش في الطابور بعد addPayment والشبكة مقفولة (on-disk-before: $(tr -d '\n' < "$OUT/on-disk-before.txt")) — يعني اتحفظت في الذاكرة بس، وأي موت للعملية بيودّيها"
    abort=1; failed=1
  fi
fi

# ---- 5) العملية الحية لازم تكون هي الكاتب ---------------------------------
if [ "$abort" -eq 0 ]; then
  i=0
  while [ "$i" -lt "$LIVE_TIMEOUT" ]; do
    live=$(adb shell pidof "$Q_PKG" 2>/dev/null | tr -d '\r')
    [ -n "$live" ] && break
    i=$((i + 1))
    sleep 1
  done
  printf '%s\n' "$live" > "$OUT/pid-before-kill.txt"
  case " $live " in
    *" $seed_pid "*) : ;;
    *)
      if [ -z "$live" ]; then
        note KILL-MEASURED-NOTHING "مفيش عملية حية لـ $Q_PKG وقت القتل — am force-stop هيمر على الفراغ، و'الطابور عاش' مش هيثبت حاجة"
      else
        note KILL-WRONG-PROCESS "العملية الحية ($live) مش اللي كتبت الطابور (seed pid=$seed_pid) — القتل هيضرب على عملية ماشاركتش في الكتابة"
      fi
      abort=1; failed=1
      ;;
  esac
fi

# ---- 6) اقتل، وأكد إن القتل وقع -------------------------------------------
alive_s=0
if [ "$abort" -eq 0 ]; then
  t0=$(date +%s)
  # **`am force-stop` مش زي موت العملية العادي**: بيلغي المهام المجدولة (WorkManager)
  # كمان، فلو الطابور كان بيتزامن من شغل مجدول، القتل بيلغي السبب مش النتيجة.
  # اللي بنقيسه: العملية اللي كتبت الطابور تموت فجأة وهي شايلاه. `kill -9` من نفس
  # الـuid بيعمل كده بالظبط، وبيسيب المواعيد المجدولة زي ما هي.
  adb shell run-as "$Q_PKG" kill -9 "$seed_pid" > "$OUT/kill.txt" 2>&1
  kill_rc=$?
  printf 'kill_9_pid=%s rc=%s\n' "$seed_pid" "$kill_rc" >> "$OUT/kill.txt"
  i=0
  while [ "$i" -lt "$GONE_TIMEOUT" ]; do
    after=$(adb shell pidof "$Q_PKG" 2>/dev/null | tr -d '\r')
    [ -z "$after" ] && break
    i=$((i + 1))
    sleep 1
  done
  alive_s=$(( $(date +%s) - t0 ))
  printf '%s\n' "$after" > "$OUT/pid-after-kill.txt"
  if [ -n "$after" ]; then
    note KILL-DID-NOT-LAND "العملية $after لسه عايشة بعد kill -9 (${GONE_TIMEOUT} ثانية) — القتل ماضربش"
    failed=1
  fi
fi

# ---- 7) علامة القرص لسه موجودة بعد القتل ---------------------------------
# الملف اللي كتبته مرحلة seed قبل القتل: لو اختفى، يبقى مفيش حاجة على القرص
# تتقاس بعد كده (والقرص نفسه بقى مش موثوق).
if [ "$abort" -eq 0 ] && [ "$failed" -eq 0 ]; then
  adb shell run-as "$Q_PKG" cat files/queued/on-disk-before.txt > "$OUT/on-disk-after-kill.txt" 2>/dev/null
  if [ -s "$OUT/on-disk-after-kill.txt" ]; then
    disk_after=yes
  else
    note MARKER-LOST-ON-KILL "ملف العلامة اللي كتبته مرحلة seed اختفى بعد القتل — مفيش دليل على القرص بعد الموت"
    failed=1
  fi
fi

# ---- 8) عملية جديدة تقرا الطابور ------------------------------------------
if [ "$abort" -eq 0 ]; then
  # القتل ممكن يسبق إشعار النظام إن الـ instrumentation اللي اتقتلت خلصت، فأول
  # محاولة تقرا ممكن ترد «instrumentation already running». دي مش نتيجة فحص،
  # فبنستنى ونعيد مرة واحدة — والملفين محفوظين عشان الفرق يبان.
  rm -f "$OUT/phase-read-retry.txt"
  sleep 3
  timeout 600 adb shell am instrument -w -r -e phase read -e class "$Q_CLASS" "$Q_RUNNER" \
    > "$OUT/phase-read.txt" 2>&1
  read_rc=$?
  if ! grep -q 'OK (' "$OUT/phase-read.txt" && ! grep -q 'FAILURES!!!' "$OUT/phase-read.txt"; then
    sleep 5
    timeout 600 adb shell am instrument -w -r -e phase read -e class "$Q_CLASS" "$Q_RUNNER" \
      > "$OUT/phase-read-retry.txt" 2>&1
    read_rc=$?
    if grep -q 'OK (' "$OUT/phase-read-retry.txt" || grep -q 'FAILURES!!!' "$OUT/phase-read-retry.txt"; then
      cp "$OUT/phase-read-retry.txt" "$OUT/phase-read.txt"
    fi
  fi
  read_tests=$(sed -n 's/^OK (\([0-9][0-9]*\) tests\?.*/\1/p' "$OUT/phase-read.txt" | head -n 1)
  if grep -q 'FAILURES!!!' "$OUT/phase-read.txt"; then
    # التست بيكتب العلامة دي بعد ما يقرا الدفعة من الطابور وقبل ما يرسم الشاشة،
    # فوجودها معناه إن اللي وقع هو الشاشة مش الطابور.
    # علامات المراحل: كل واحدة بتتكتب قبل حكمها، فآخر واحدة موجودة بتقول فين وقف.
    # الملفات بتتكتب في results/queued **بس لو فيها حاجة** — سحب فاضي بيعمل ملف
    # فاضي، وملف فاضي في الأرتيفاكت بيبان كأنه دليل.
    data_ok=$(adb shell run-as "$Q_PKG" cat files/queued/read-data-ok.txt 2>/dev/null | tr -d '\r')
    stage_load=$(adb shell run-as "$Q_PKG" cat files/queued/stage-load.txt 2>/dev/null | tr -d '\r')
    # شكل القراية الناقصة (فشل / كله من الكاش): الحكم تحت بيفرق بينهم، والأرتيفاكت
    # لازم يقول أنهي واحد حصل — من غير السطر ده «القراية ناقصة» كلام مش مقيس.
    read_shape=$(adb shell run-as "$Q_PKG" cat files/queued/read-shape.txt 2>/dev/null | tr -d '\r')
    [ -n "$data_ok" ] && printf '%s\n' "$data_ok" > "$OUT/read-data-ok.txt"
    [ -n "$stage_load" ] && printf '%s\n' "$stage_load" > "$OUT/stage-load.txt"
    [ -n "$read_shape" ] && printf '%s\n' "$read_shape" > "$OUT/read-shape.txt"
    if [ -n "$data_ok" ]; then
      note SCREEN-DID-NOT-SHOW-QUEUED "مرحلة read قرت الدفعة من الطابور ($data_ok) والشاشة ماعرضتش الصف — الطابور عاش، العرض اللي وقع (شوف phase-read.txt)"
    elif [ -n "$stage_load" ]; then
      note READ-NOT-MARKED-INCOMPLETE "مرحلة read وصلت للقراية ($stage_load) وفشلت قبل ما تقرا الدفعة — يعني علم «القراية ناقصة» مكانش مرفوع، مش إن الطابور ضاع (شوف phase-read.txt)"
    else
      note READ-DID-NOT-START "مرحلة read ماشتغلتش خالص — مفيش علامة مرحلة على القرص، فمفيش أي حكم على الطابور (شوف phase-read.txt)"
    fi
    failed=1
  elif grep -q 'INSTRUMENTATION_FAILED' "$OUT/phase-read.txt" \
    || grep -q 'INSTRUMENTATION_STATUS_CODE: -2' "$OUT/phase-read.txt" \
    || ! grep -q 'OK (' "$OUT/phase-read.txt"; then
    note READ-NEVER-RAN "مرحلة read ماجابتش OK — التستات ماشتغلتش، فمفيش حكم (ده مش فشل تست)"
    failed=1
  elif [ -z "$read_tests" ] || [ "$read_tests" -lt 2 ]; then
    note READ-CONTROL-MISSING "مرحلة read شغّلت ${read_tests:-0} تست — الضابط السلبي ماشتغلش، فالحكم ممكن يعدّي على ثابت"
    failed=1
  fi

  # ---- 8b) الطابور في العملية الجديدة: من فك التشفير، مش من الـXML ---------
  # التلات حالات مفصولة: مش اتحدد خالص (اتقاس في الخطوة ٤) · اتحدد على القرص
  # وضاع بعد الموت (هنا) · اتحدد وموجود (السكوت = الطابور عاش).
  adb shell run-as "$Q_PKG" cat files/queued/on-disk-after.txt > "$OUT/on-disk-after.txt" 2>/dev/null
  if [ -s "$OUT/on-disk-after.txt" ]; then
    if grep -q 'payment=true' "$OUT/on-disk-after.txt"; then
      printf 'on_disk_after=%s\n' "$(tr -d '\n' < "$OUT/on-disk-after.txt")" >> "$OUT/reasons.txt"
    else
      note QUEUE-LOST-ON-KILL "الدفعة كانت على القرص قبل القتل (on-disk-before: payment=true) ومش موجودة في العملية الجديدة (on-disk-after: $(tr -d '\n' < "$OUT/on-disk-after.txt")) — دفعة اتاخدت من مريض وضاعت"
      failed=1
    fi
  fi
fi

# ---- 9) اللوج، عشان أي فشل يتقرا من غير تخمين ------------------------------
# صورة الشاشة وشجرة الـ semantics: الدليل اللي بيقول الصف كان فين وقت الفشل.
# الصورة بـ exec-out لأن cat العادي بيحوّل البايتات وبيخرّب الـ PNG.
# رقم الصف: اللي بيحوّل «الصف ظاهر» من وعد لرقم. PASS من غير الرقم هو بالظبط اللي
# وقف الرن 52317028225 — الحكم أخضر والسطر مش مقيس. فغياب الملف **بيفشّل** الرن بدل
# ما يكتب سطر في reasons ويسيبه أخضر. والملف نفسه بيتشال في الخطوة (١) فمافيش دليل قديم.
if adb shell run-as "$Q_PKG" ls files/queued/queued-row.txt 2>/dev/null | tr -d '\r' | grep -q queued-row; then
  adb shell run-as "$Q_PKG" cat files/queued/queued-row.txt > "$OUT/queued-row.txt" 2>/dev/null || true
fi
if [ ! -s "$OUT/queued-row.txt" ]; then
  note QUEUED-ROW-FILE-MISSING "مفيش ملف قياس للصف: الاختبار ماطبعش size/visible — الصف مش مقيس، والحكم مايقراش PASS من غيره"
  failed=1
fi
if adb shell run-as "$Q_PKG" ls files/queued/payments-semantics.txt 2>/dev/null | tr -d '\r' | grep -q payments-semantics; then
  adb shell run-as "$Q_PKG" cat files/queued/payments-semantics.txt > "$OUT/payments-semantics.txt" 2>/dev/null || true
fi
if adb shell run-as "$Q_PKG" ls files/queued/payments-screen.png 2>/dev/null | tr -d '\r' | grep -q payments-screen; then
  adb exec-out run-as "$Q_PKG" cat files/queued/payments-screen.png > "$OUT/payments-screen.png" 2>/dev/null || true
fi
adb logcat -d -v brief 2>/dev/null \
  | grep -Ei 'QUEUED-RESTART|QUEUED-ROW|QueuedPaymentRestartTest|AndroidRuntime|am_crash' \
  | tail -n 200 > "$OUT/logcat.txt" || true

# ---- 10) الحكم ------------------------------------------------------------
if [ "$failed" -eq 0 ]; then
  result=PASS
else
  result=FAIL
fi
printf 'queued-kill verdict=%s seed_pid=%s pid_before=%s pid_after=%s disk_before=%s disk_after=%s kill_confirm_s=%s seed_launch_rc=%s read_rc=%s read_tests=%s hold_ms=%s\n' \
  "$result" "$seed_pid" "$live" "$after" "$disk_before" "$disk_after" "$alive_s" \
  "$seed_launch_rc" "$read_rc" "${read_tests:-0}" "$HOLD_MS" | tee -a "$OUT/verdict.txt"
# والرقم نفسه على سطر الحكم: بيتقرا في لوج الرن من غير ما حد ينزّل أرتيفاكت.
if [ -s "$OUT/queued-row.txt" ]; then
  printf 'queued-row %s\n' "$(tr -d '\r' < "$OUT/queued-row.txt")" | tee -a "$OUT/verdict.txt"
fi
if [ "$failed" -ne 0 ]; then
  printf 'queued-kill: FAIL — الأسباب بأسمائها في reasons.txt، والملفات في %s\n' "$OUT" | tee -a "$OUT/verdict.txt"
  exit 1
fi
printf 'queued-kill: PASS — عملية حية كتبت الدفعة، اتقتلت، والدفعة اتقرت في عملية جديدة\n' | tee -a "$OUT/verdict.txt"
exit 0
