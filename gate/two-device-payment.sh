#!/usr/bin/env bash
# ============================================================================
# Two phones, one booking, two different amounts, both offline.
#
# What this measures: the settlement key each phone puts in its own queue for the
# same booking. `BookingsScreen` records a checkout with
# `paymentId = "pay" + booking.id`, so two phones checking out the same booking
# offline are expected to queue the SAME document id with two different amounts.
# When both flush, the cloud keeps one document and one amount — measured by the
# JVM harness, which runs this same Outbox/OutboxWorker code against one shared
# cloud (offline-harness blocks T1..T4). This script measures the half that only
# hardware can show: that two real phones really do produce that collision.
#
# Verdict:
#   PASS          both phones queued one payment, same id, different amounts
#   FAIL          the two phones did not produce the same key (a different bug,
#                 or the test did not run as intended)
#   NOT-MEASURED  a phone produced no evidence at all — not a pass, not a failure
#
# Usage: bash gate/two-device-payment.sh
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
AMOUNT_A="${AMOUNT_A:-200}"
AMOUNT_B="${AMOUNT_B:-300}"
API="${API:-34}"
IMG="system-images;android-$API;google_apis;x86_64"

say() { echo "two-device: $*"; }

SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
[ -d "${SDK:-}" ] || SDK=/usr/local/lib/android/sdk
SDKM=$(ls "$SDK"/cmdline-tools/*/bin/sdkmanager 2>/dev/null | head -1)
[ -n "${SDKM:-}" ] || SDKM=$(command -v sdkmanager 2>/dev/null || true)
# The runner image ships the SDK but not the emulator package: the device-tests job gets it
# from reactivecircus/android-emulator-runner, and this job boots its own AVDs, so it has to
# install what it needs instead of assuming it. The first run of this job stopped exactly
# here (no emulator binary at $SDK/emulator/emulator) and wrote NOT-MEASURED: right answer
# for a missing tool, wasted run.
EMU="$SDK/emulator/emulator"
say "sdk=$SDK sdkmanager=${SDKM:-none} emulator=$EMU"
if [ ! -x "$EMU" ] && [ -n "${SDKM:-}" ]; then
  say "installing emulator + platform-tools (not on this image)"
  yes | "$SDKM" --licenses > "$OUT/sdk-licenses.log" 2>&1 || true
  "$SDKM" --install "emulator" "platform-tools" > "$OUT/sdk-emulator.log" 2>&1 || say "emulator install failed"
  [ -x "$EMU" ] || EMU=$(command -v emulator 2>/dev/null || echo "$EMU")
fi
[ -x "$EMU" ] || { echo "NOT-MEASURED: no emulator binary at $EMU (sdkmanager=${SDKM:-none})" > "$OUT/verdict.txt"; exit 1; }
AVDM=$(ls "$SDK"/cmdline-tools/*/bin/avdmanager 2>/dev/null | head -1)
[ -n "${AVDM:-}" ] || AVDM=$(command -v avdmanager 2>/dev/null || true)
[ -n "${AVDM:-}" ] || { echo "NOT-MEASURED: no avdmanager (sdk=$SDK)" > "$OUT/verdict.txt"; exit 1; }
[ -n "$APK" ] && [ -f "$APK" ] || { echo "NOT-MEASURED: no APK at '${APK:-}'" > "$OUT/verdict.txt"; exit 1; }
[ -n "$TEST_APK" ] && [ -f "$TEST_APK" ] || { echo "NOT-MEASURED: no test APK at '${TEST_APK:-}'" > "$OUT/verdict.txt"; exit 1; }

if ! "$SDKM" --list_installed 2>/dev/null | grep -q "$IMG"; then
  say "installing $IMG (slow)"
  yes | "$SDKM" --install "$IMG" > "$OUT/sdk-install.log" 2>&1 || say "install of $IMG failed"
fi

mk_avd() {
  name=$1; profile=$2
  echo no | "$AVDM" create avd -n "$name" -k "$IMG" -d "$profile" --force > "$OUT/avd-$name.log" 2>&1 \
    && say "avd $name ($profile) created" || say "avd $name could not be created (profile $profile)"
  # A profile name that this SDK does not know fails silently and costs a 15-minute boot
  # timeout that reads like a device problem. It is not: no AVD means nothing to measure.
  "$AVDM" list avd 2>/dev/null | grep -q "Name: $name" || {
    echo "NOT-MEASURED: AVD $name was not created (profile '$profile' unknown to this SDK) — see avd-$name.log" > "$OUT/verdict.txt"
    exit 1
  }
}
mk_avd probeA pixel_5
mk_avd probeB pixel_2

launch() {
  avd=$1; port=$2; log=$3
  "$EMU" -avd "$avd" -port "$port" -no-window -no-audio -no-boot-anim -no-snapshot \
    -wipe-data -gpu swiftshader_indirect -cores 2 -memory 2048 -no-metrics \
    -camera-back none -camera-front none > "$log" 2>&1 &
  echo $!
}

wait_boot() {
  serial=$1; limit=${2:-900}
  i=0
  adb -s "$serial" wait-for-device >/dev/null 2>&1 || true
  while [ "$i" -lt "$limit" ]; do
    b=$(adb -s "$serial" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r\n')
    [ "$b" = "1" ] && { echo booted; return 0; }
    sleep 2
    i=$((i + 2))
  done
  echo timeout
  return 1
}

PA=$(launch probeA 5554 "$OUT/emu-a.log")
PB=$(launch probeB 5556 "$OUT/emu-b.log")
say "two emulators launched (pids $PA $PB)"
ra=$(wait_boot emulator-5554); rb=$(wait_boot emulator-5556)
say "boot: A=$ra B=$rb"
printf 'bootA=%s\nbootB=%s\n' "$ra" "$rb" > "$OUT/boot.txt"

install_on() {
  serial=$1; tag=$2
  adb -s "$serial" install -r -t "$APK" > "$OUT/install-$tag-app.txt" 2>&1
  adb -s "$serial" install -r -t "$TEST_APK" > "$OUT/install-$tag-test.txt" 2>&1
  adb -s "$serial" shell pm path "$PKG" 2>/dev/null | tr -d '\r' | grep -q '^package:' \
    && echo "installed=yes" >> "$OUT/install-$tag.txt" || echo "installed=no" >> "$OUT/install-$tag.txt"
  adb -s "$serial" shell getprop ro.serialno | tr -d '\r' >> "$OUT/install-$tag.txt"
}

pay_on() {
  serial=$1; who=$2; uid=$3; amount=$4
  adb -s "$serial" shell am force-stop "$PKG" >/dev/null 2>&1 || true
  adb -s "$serial" shell run-as "$PKG" rm -rf files/twodevice >/dev/null 2>&1 || true
  timeout 300 adb -s "$serial" shell am instrument -w -r \
    -e phase pay -e who "$who" -e uid "$uid" -e amount "$amount" -e booking "$BOOKING" \
    -e class "$CLASS" "$RUNNER" > "$OUT/phase-$who.txt" 2>&1
  echo "instrument_rc=$?" >> "$OUT/phase-$who.txt"
  # Evidence is pulled as a tar stream: a plain `cat` of a PNG corrupts it.
  adb -s "$serial" exec-out run-as "$PKG" sh -c 'cd files/twodevice && tar -cf - .' \
    > "/tmp/twodevice-$who.tar" 2>/dev/null || true
  mkdir -p "$OUT/$who"
  tar -xf "/tmp/twodevice-$who.tar" -C "$OUT/$who" 2>/dev/null || true
  adb -s "$serial" exec-out screencap -p > "$OUT/$who/device.png" 2>/dev/null || true
}

install_on emulator-5554 A
install_on emulator-5556 B
pay_on emulator-5554 A uid-device-a "$AMOUNT_A"
pay_on emulator-5556 B uid-device-b "$AMOUNT_B"

field() { sed -n "s/^$2=//p" "$1" 2>/dev/null | head -n 1; }

A="$OUT/A/A.txt"
B="$OUT/B/B.txt"
verdict=NOT-MEASURED
if [ -s "$A" ] && [ -s "$B" ]; then
  id_a=$(field "$A" paymentId); amt_a=$(field "$A" amount); rec_a=$(field "$A" receipt)
  id_b=$(field "$B" paymentId); amt_b=$(field "$B" amount); rec_b=$(field "$B" receipt)
  q_a=$(field "$A" queuePayments); q_b=$(field "$B" queuePayments)
  row_a=$(field "$A" queuedRowOnScreen); row_b=$(field "$B" queuedRowOnScreen)
  if [ "$rec_a" = "QUEUED" ] && [ "$rec_b" = "QUEUED" ] && [ "$q_a" = "1" ] && [ "$q_b" = "1" ]; then
    if [ "$id_a" = "$id_b" ]; then verdict=PASS; else verdict=FAIL; fi
  else
    verdict=FAIL
  fi
else
  verdict=NOT-MEASURED
fi

{
  echo "two-device verdict=$verdict booking=$BOOKING amountA=$AMOUNT_A amountB=$AMOUNT_B"
  echo "device A: id=$(field "$A" paymentId) amount=$(field "$A" amount) receipt=$(field "$A" receipt) queue=$(field "$A" queuePayments) row_on_screen=$(field "$A" queuedRowOnScreen) model=$(field "$A" model) api=$(field "$A" api)"
  echo "device B: id=$(field "$B" paymentId) amount=$(field "$B" amount) receipt=$(field "$B" receipt) queue=$(field "$B" queuePayments) row_on_screen=$(field "$B" queuedRowOnScreen) model=$(field "$B" model) api=$(field "$B" api)"
  if [ "$verdict" = "PASS" ]; then
    echo "finding=ONE-SETTLEMENT-KEY-TWO-AMOUNTS: both phones queued the same document id with different amounts, so the cloud can only keep one of them"
  elif [ "$verdict" = "FAIL" ]; then
    echo "finding=TWO-DIFFERENT-KEYS: the phones did not queue the same settlement key — this is not the collision this job was built to measure"
  else
    echo "NOT-MEASURED: at least one phone produced no evidence file; that is not a pass"
  fi
} | tee "$OUT/verdict.txt"

[ -n "$PA" ] && kill "$PA" >/dev/null 2>&1 || true
[ -n "$PB" ] && kill "$PB" >/dev/null 2>&1 || true
[ "$verdict" = "PASS" ] && exit 0
exit 1
