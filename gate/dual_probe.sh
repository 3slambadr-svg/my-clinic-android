#!/usr/bin/env bash
# Two emulators on one GitHub runner: does it fit, and what does it cost?
#
# The gate has always booted one emulator per job. This measures the other
# arrangement on a stock 4-vCPU / 16-GB ubuntu-latest runner: two AVDs at once,
# two different Android versions, each pinned to 2 cores, each doing the same
# install and the same cold start of the same APK. Then it kills the second one
# and repeats the cold start on the first, so the contention is measured on one
# device rather than guessed from two different devices.
#
# It decides nothing about the app. It answers one question: can a second
# emulator share a runner, or must every lane have its own?
set -u

OUT="${TRACE_OUT:-results}/dual"
mkdir -p "$OUT"
APK="${TRACE_APK:-}"
PKG=com.drbadr.myclinic.demo
say() { echo "dual: $*"; }

SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
[ -d "${SDK:-}" ] || SDK=/usr/local/lib/android/sdk
AVDM=$(ls "$SDK"/cmdline-tools/*/bin/avdmanager 2>/dev/null | head -1)
SDKM=$(ls "$SDK"/cmdline-tools/*/bin/sdkmanager 2>/dev/null | head -1)
EMU="$SDK/emulator/emulator"
say "sdk=$SDK avdmanager=${AVDM:-none} emulator=$EMU"

A_API=34
B_API=29
A_AVD=probeA
B_AVD=probeB
IMG_A="system-images;android-$A_API;google_apis;x86_64"
IMG_B="system-images;android-$B_API;google_apis;x86_64"

have_image() { [ -n "$SDKM" ] && "$SDKM" --list_installed 2>/dev/null | grep -q "$1"; }
for img in "$IMG_A" "$IMG_B"; do
  if have_image "$img"; then
    say "$img already on the runner"
  else
    say "installing $img (this is the slow part)"
    yes | "$SDKM" --install "$img" >/dev/null 2>&1 || say "install of $img failed"
  fi
done

mk_avd() {
  name=$1; img=$2; profile=$3
  echo no | "$AVDM" create avd -n "$name" -k "$img" -d "$profile" --force >/dev/null 2>&1 \
    && say "avd $name ($img, $profile) created" || say "avd $name could not be created"
}
mk_avd "$A_AVD" "$IMG_A" pixel_5
mk_avd "$B_AVD" "$IMG_B" pixel_2

launch() {
  avd=$1; port=$2; cores=$3; log=$4
  "$EMU" -avd "$avd" -port "$port" -no-window -no-audio -no-boot-anim -no-snapshot \
    -wipe-data -gpu swiftshader_indirect -cores "$cores" -memory 2048 -no-metrics \
    -camera-back none -camera-front none > "$log" 2>&1 &
  echo $!
}

wait_boot() {
  serial=$1; limit=${2:-600}
  i=0
  adb -s "$serial" wait-for-device >/dev/null 2>&1 || true
  while [ "$i" -lt "$limit" ]; do
    b=$(adb -s "$serial" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r\n')
    [ "$b" = "1" ] && { echo "booted"; return 0; }
    sleep 2
    i=$((i + 2))
  done
  echo "timeout"
  return 1
}

# ---- two at once ------------------------------------------------------------
t0=$(date +%s)
PA=$(launch "$A_AVD" 5554 2 "$OUT/emu-a.log")
PB=$(launch "$B_AVD" 5556 2 "$OUT/emu-b.log")
say "both emulators launched (pids $PA $PB), waiting for boot"
ra=$(wait_boot emulator-5554 900); ta=$(( $(date +%s) - t0 ))
rb=$(wait_boot emulator-5556 900); tb=$(( $(date +%s) - t0 ))
say "boot: A($A_API) $ra ${ta}s · B($B_API) $rb ${tb}s"

component_of() {
  serial=$1
  c=$(adb -s "$serial" shell cmd package resolve-activity --brief \
        -a android.intent.action.MAIN -c android.intent.category.LAUNCHER "$PKG" 2>/dev/null \
        | tr -d '\r' | tail -1)
  echo "${c:-$PKG/com.drbadr.myclinic.MainActivity}"
}

install_both() {
  if [ -n "$APK" ] && [ -f "$APK" ]; then
    ( s=$(date +%s); adb -s emulator-5554 install -r -t "$APK" > "$OUT/install-a.txt" 2>&1; \
      echo $(( $(date +%s) - s )) > "$OUT/install-a.secs" ) &
    ( s=$(date +%s); adb -s emulator-5556 install -r -t "$APK" > "$OUT/install-b.txt" 2>&1; \
      echo $(( $(date +%s) - s )) > "$OUT/install-b.secs" ) &
    wait
    say "installed on both: A $(cat "$OUT/install-a.secs" 2>/dev/null)s B $(cat "$OUT/install-b.secs" 2>/dev/null)s"
  else
    say "no APK at '${APK:-}' — install and cold start are skipped"
  fi
}

cold() {
  serial=$1; tag=$2
  adb -s "$serial" shell am force-stop "$PKG" >/dev/null 2>&1 || true
  sleep 2
  out=$(adb -s "$serial" shell am start -W -n "$(component_of "$serial")" 2>&1 | tr -d '\r')
  total=$(echo "$out" | grep -i '^TotalTime:' | head -1 | tr -dc '0-9')
  [ -n "$total" ] || total=$(echo "$out" | grep -i '^TotalTime' | head -1)
  echo "${total:-0}" > "$OUT/cold-$tag.txt"
  echo "$out" > "$OUT/cold-$tag.log"
  say "cold start $tag: ${total:-?} ms"
}

install_both
if [ -n "$APK" ] && [ -f "$APK" ]; then
  cold emulator-5554 both-a
  cold emulator-5556 both-b
  adb -s emulator-5554 exec-out screencap -p > "$OUT/both-a.png" 2>/dev/null || true
  adb -s emulator-5556 exec-out screencap -p > "$OUT/both-b.png" 2>/dev/null || true

  say "killing B, re-measuring A alone"
  adb -s emulator-5556 emu kill >/dev/null 2>&1 || true
  pkill -f "avd $B_AVD" >/dev/null 2>&1 || true
  sleep 20
  cold emulator-5554 alone-a
fi
[ -n "$PA" ] && kill "$PA" >/dev/null 2>&1 || true
[ -n "$PB" ] && kill "$PB" >/dev/null 2>&1 || true

# ---- report -----------------------------------------------------------------
a_both=$(cat "$OUT/cold-both-a.txt" 2>/dev/null || echo "?")
a_alone=$(cat "$OUT/cold-alone-a.txt" 2>/dev/null || echo "?")
b_both=$(cat "$OUT/cold-both-b.txt" 2>/dev/null || echo "?")
{
  echo "## Two emulators on one runner"
  echo ""
  echo "One stock \`ubuntu-latest\` runner (4 vCPU, 16 GB), two AVDs booted at the same time,"
  echo "2 cores each, two different Android versions, the same APK on both."
  echo ""
  echo "| measurement | value |"
  echo "|---|---|"
  echo "| boot A (API $A_API, 2 cores, while B was booting) | ${ta:-?} s ($ra) |"
  echo "| boot B (API $B_API, 2 cores, while A was booting) | ${tb:-?} s ($rb) |"
  echo "| install on A | $(cat "$OUT/install-a.secs" 2>/dev/null || echo '?') s |"
  echo "| install on B | $(cat "$OUT/install-b.secs" 2>/dev/null || echo '?') s |"
  echo "| cold start on A with B running | ${a_both} ms |"
  echo "| cold start on B with A running | ${b_both} ms |"
  echo "| cold start on A alone (B killed) | ${a_alone} ms |"
  echo ""
  if [ "$a_both" != "?" ] && [ "$a_alone" != "?" ] && [ "$a_alone" -gt 0 ] 2>/dev/null; then
    extra=$(( a_both - a_alone ))
    echo "A pays ${extra} ms (${a_both} with B alive vs ${a_alone} alone) for sharing the runner."
  fi
  echo ""
  echo "Screenshots of both devices after their cold start: both-a.png, both-b.png."
} > "$OUT/report.md"
cat "$OUT/report.md"
exit 0
