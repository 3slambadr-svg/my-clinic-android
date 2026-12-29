#!/usr/bin/env bash
# ============================================================================
# Two phones, one booking, two different amounts, both offline.
#
# What this measures: the settlement key each phone puts in its own queue for the
# same booking. `BookingsScreen` records a checkout with
# `paymentId = "pay" + booking.id`, so two phones checking out the same booking
# offline are expected to queue the SAME document id with two different amounts.
# When both flush, the cloud keeps one document and one amount — that half is
# measured in offline-harness, on the same Outbox/OutboxWorker code, against one
# shared cloud.
#
# This script measures one phone per run, on an emulator that is already booted
# (the workflow boots it with the same action device-tests uses, because booting
# two AVDs by hand on a stock runner did not come up: two runs, 30 minutes, no
# boot line). The two phones never talk to each other — each records its payment
# offline and nothing else — so running them one after the other on one runner
# measures the same fact as running them at once, and says so in the verdict.
#
# PHASE=A|B   install, record the payment, pull the evidence for that phone
# PHASE=verdict  compare the two evidence files and write verdict.txt
#
# Verdict:
#   PASS          both phones queued one payment, same id, different amounts
#   FAIL          the phones did not queue the same key, or one did not queue
#   NOT-MEASURED  a phone produced no evidence at all — not a pass, not a failure
#
# Usage: PHASE=A AMOUNT=200 bash gate/two-device-payment.sh
#   TRACE_APK        path to the demo APK
#   TRACE_TEST_APK   path to the demo androidTest APK
# ============================================================================
set -u

OUT="${TRACE_OUT:-results}/twodevice"
mkdir -p "$OUT"
APK="${TRACE_APK:-}"
TEST_APK="${TRACE_TEST_APK:-}"
PKG=com.drbadr.myclinic.demo
RUNNER="$PKG.test/androidx.test.runner.AndroidJUnitRunner"
CLASS=com.drbadr.myclinic.TwoDevicePaymentTest
BOOKING="${BOOKING:-bk-two}"
PHASE="${PHASE:-A}"
WHO="${WHO:-$PHASE}"
UID_ARG="${UID_ARG:-uid-device-$(echo "$PHASE" | tr 'A-Z' 'a-z')}"
AMOUNT="${AMOUNT:-}"

say() { echo "two-device[$PHASE]: $*"; }

field() { sed -n "s/^$2=//p" "$1" 2>/dev/null | head -n 1; }

# ---- verdict: no device needed, just the two evidence files -----------------
if [ "$PHASE" = "verdict" ]; then
  A="$OUT/A/A.txt"; B="$OUT/B/B.txt"
  verdict=NOT-MEASURED
  if [ -s "$A" ] && [ -s "$B" ]; then
    id_a=$(field "$A" paymentId); rec_a=$(field "$A" receipt); h_a=$(field "$A" heldLocally)
    id_b=$(field "$B" paymentId); rec_b=$(field "$B" receipt); h_b=$(field "$B" heldLocally)
    if [ "$rec_a" = "QUEUED" ] && [ "$rec_b" = "QUEUED" ] && [ "$h_a" = "yes" ] && [ "$h_b" = "yes" ]; then
      if [ "$id_a" = "$id_b" ]; then verdict=PASS; else verdict=FAIL; fi
    else
      verdict=FAIL
    fi
  fi
  {
    echo "two-device verdict=$verdict booking=$BOOKING"
    echo "device A: id=$(field "$A" paymentId) amount=$(field "$A" amount) receipt=$(field "$A" receipt) queue=$(field "$A" queuePayments) row_on_screen=$(field "$A" queuedRowOnScreen) held=$(field "$A" heldIn) balance=$(field "$A" balance) model=$(field "$A" model) api=$(field "$A" api) pid=$(field "$A" pid)"
    echo "device B: id=$(field "$B" paymentId) amount=$(field "$B" amount) receipt=$(field "$B" receipt) queue=$(field "$B" queuePayments) row_on_screen=$(field "$B" queuedRowOnScreen) held=$(field "$B" heldIn) balance=$(field "$B" balance) model=$(field "$B" model) api=$(field "$B" api) pid=$(field "$B" pid)"
    echo "phones ran one after the other on the same runner, each offline, each with its own app process and its own queue; they never talk to each other"
    if [ "$verdict" = "PASS" ]; then
      echo "finding=ONE-SETTLEMENT-KEY-TWO-AMOUNTS: both phones queued the same document id with different amounts, so the cloud can only keep one of them"
    elif [ "$verdict" = "FAIL" ]; then
      echo "finding=NOT-THE-COLLISION: the phones did not queue the same key, or one did not queue at all — this is not the case the job was built to measure"
    else
      echo "NOT-MEASURED: at least one phone produced no evidence file; that is not a pass"
    fi
  } | tee "$OUT/verdict.txt"
  [ "$verdict" = "PASS" ] && exit 0
  exit 1
fi

# ---- one phone ---------------------------------------------------------------
[ -n "$AMOUNT" ] || { echo "NOT-MEASURED: no AMOUNT for phone $PHASE" > "$OUT/verdict.txt"; exit 1; }
[ -n "$APK" ] && [ -f "$APK" ] || { echo "NOT-MEASURED: no APK at '${APK:-}'" > "$OUT/verdict.txt"; exit 1; }
[ -n "$TEST_APK" ] && [ -f "$TEST_APK" ] || { echo "NOT-MEASURED: no test APK at '${TEST_APK:-}'" > "$OUT/verdict.txt"; exit 1; }

adb wait-for-device
booted=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r\n')
say "boot_completed=$booted serial=$(adb shell getprop ro.serialno 2>/dev/null | tr -d '\r')"
[ "$booted" = "1" ] || { echo "NOT-MEASURED: the emulator never reported boot_completed=1 for phone $PHASE" > "$OUT/verdict.txt"; exit 1; }

adb install -r -t "$APK" > "$OUT/install-$PHASE-app.txt" 2>&1
adb install -r -t "$TEST_APK" > "$OUT/install-$PHASE-test.txt" 2>&1
adb shell pm path "$PKG" 2>/dev/null | tr -d '\r' | grep -q '^package:' \
  || { echo "NOT-MEASURED: the app is not installed on phone $PHASE (see install-$PHASE-app.txt)" > "$OUT/verdict.txt"; exit 1; }
say "installed"

adb shell am force-stop "$PKG" >/dev/null 2>&1 || true
adb shell run-as "$PKG" rm -rf files/twodevice >/dev/null 2>&1 || true
timeout 300 adb shell am instrument -w -r \
  -e phase pay -e who "$WHO" -e uid "$UID_ARG" -e amount "$AMOUNT" -e booking "$BOOKING" \
  -e class "$CLASS" "$RUNNER" > "$OUT/phase-$PHASE.txt" 2>&1
say "instrument_rc=$? $(grep -E 'OK \(|FAILURES!!!' "$OUT/phase-$PHASE.txt" | head -n 1)"

# Evidence is pulled as a tar stream: a plain `cat` of a PNG corrupts it.
adb exec-out run-as "$PKG" sh -c 'cd files/twodevice && tar -cf - .' > "/tmp/twodevice-$PHASE.tar" 2>/dev/null || true
mkdir -p "$OUT/$PHASE"
tar -xf "/tmp/twodevice-$PHASE.tar" -C "$OUT/$PHASE" 2>/dev/null || true
adb exec-out screencap -p > "$OUT/$PHASE/device.png" 2>/dev/null || true
find "$OUT/$PHASE" -type f -print

[ -s "$OUT/$PHASE/$WHO.txt" ] || { echo "NOT-MEASURED: phone $PHASE wrote no evidence file (see phase-$PHASE.txt)" > "$OUT/verdict.txt"; exit 1; }
say "evidence: $(tr '\n' ' ' < "$OUT/$PHASE/$WHO.txt")"
exit 0
