#!/bin/sh
# ============================================================================
# **التطبيق الجديد يتركب جنب القديم، والقديم يفضل شغال** — على جهاز، مش بالكود.
#
# الحزمة الجديدة `com.drbadr.myclinic.app` موجودة عشان جوجل مش بتقبل اسم حزمة
# مستخدم في حساب توزيع مجاني. الحاجة اللي لازم تتقاس: التطبيقين على نفس التليفون،
# الاتنين بيفتحوا، ومفيش واحد شال التاني.
#
# كل فشل ليه اسمه في reasons.txt، والحكم في verdict.txt:
#   OLD-APK-MISSING / NEW-APK-MISSING   البناء مطلعش ملف — مفيش حاجة تتجرّب.
#   OLD-INSTALL-FAILED / NEW-INSTALL-FAILED  التركيب نفسه رجع فشل (شوف اللوج).
#   OLD-NOT-ON-DEVICE / NEW-NOT-ON-DEVICE    pm list مش شايف الحزمة بعد التركيب.
#   OLD-DID-NOT-OPEN / NEW-DID-NOT-OPEN      التطبيق ماتفتحش (المقدمة مش بتاعته).
#   OLD-CRASHED / NEW-CRASHED                FATAL EXCEPTION في اللوج بعد الفتح.
#   OLD-REMOVED-BY-NEW                       القديم كان موجود واتشال بعد تركيب الجديد.
#
# الاستخدام: sh gate/coinstall.sh
# ============================================================================
set -u

OUT=${OUT:-results/coinstall}
OLD_APK=${OLD_APK:-$(ls app/build/outputs/apk/clinic/*.apk 2>/dev/null | head -n 1)}
NEW_APK=${NEW_APK:-$(ls app/build/outputs/apk/appid/*.apk 2>/dev/null | head -n 1)}
OLD_PKG=${OLD_PKG:-com.drbadr.myclinic.clinic}
NEW_PKG=${NEW_PKG:-com.drbadr.myclinic.app}
ACT=${ACT:-com.drbadr.myclinic.MainActivity}
WAIT_S=${WAIT_S:-30}

mkdir -p "$OUT"
rm -f "$OUT/reasons.txt" "$OUT/verdict.txt"
failed=0
note() { printf '%s — %s\n' "$1" "$2" >> "$OUT/reasons.txt"; failed=1; }

printf 'old_apk=%s\nnew_apk=%s\n' "${OLD_APK:-<none>}" "${NEW_APK:-<none>}" > "$OUT/apks.txt"
[ -n "${OLD_APK:-}" ] && [ -f "$OLD_APK" ] || note OLD-APK-MISSING "مفيش APK لـ $OLD_PKG في app/build/outputs/apk/clinic/"
[ -n "${NEW_APK:-}" ] && [ -f "$NEW_APK" ] || note NEW-APK-MISSING "مفيش APK لـ $NEW_PKG في app/build/outputs/apk/appid/"

# ---- 1) القديم الأول ------------------------------------------------------
if [ -f "${OLD_APK:-/nonexistent}" ]; then
  adb install -r "$OLD_APK" > "$OUT/01-old-install.log" 2>&1
  if [ $? -ne 0 ]; then note OLD-INSTALL-FAILED "$(tail -n 3 "$OUT/01-old-install.log" | tr '\n' ' ')"; fi
fi
adb shell pm list packages 2>/dev/null | tr -d '\r' | grep -q "package:$OLD_PKG" \
  || note OLD-NOT-ON-DEVICE "$OLD_PKG مش على الجهاز بعد التركيب"

# ---- 2) الجديد جنبه -------------------------------------------------------
if [ -f "${NEW_APK:-/nonexistent}" ]; then
  adb install -r "$NEW_APK" > "$OUT/02-new-install.log" 2>&1
  if [ $? -ne 0 ]; then note NEW-INSTALL-FAILED "$(tail -n 3 "$OUT/02-new-install.log" | tr '\n' ' ')"; fi
fi
adb shell pm list packages 2>/dev/null | tr -d '\r' | sort > "$OUT/03-packages.txt"
grep -q "package:$NEW_PKG" "$OUT/03-packages.txt" || note NEW-NOT-ON-DEVICE "$NEW_PKG مش على الجهاز بعد التركيب"
# **القديم لسه موجود؟** ده السؤال الحقيقي: التركيب الجديد مابيشيلش القديم.
grep -q "package:$OLD_PKG" "$OUT/03-packages.txt" || note OLD-REMOVED-BY-NEW "$OLD_PKG اختفى بعد تركيب $NEW_PKG"

printf 'packages:\n%s\n' "$(grep drbadr "$OUT/03-packages.txt" | tr '\n' ' ')" > "$OUT/03-drbadr.txt"
adb shell dumpsys package "$NEW_PKG" 2>/dev/null | tr -d '\r' | grep -m1 versionCode > "$OUT/04-new-vcode.txt" || true
adb shell dumpsys package "$OLD_PKG" 2>/dev/null | tr -d '\r' | grep -m1 versionCode > "$OUT/05-old-vcode.txt" || true

# ---- 3) الاتنين بيفتحوا ---------------------------------------------------
open_and_check() {
  pkg="$1"; label="$2"; tag="$3"
  adb logcat -c >/dev/null 2>&1 || true
  adb shell am start -n "$pkg/$ACT" > "$OUT/$tag-start.log" 2>&1
  i=0
  focus=""
  # **`mResumedActivity` مش `mCurrentFocus`.** الرن الأول (53306449738) قال
  # «DID-NOT-OPEN» واللوج بيقول العكس: `START … result code=0`، والعملية اتفتحت،
  # وشاشة البداية ظهرت، والتطبيق طلب شبكة. `mCurrentFocus` فضل على اللانشر وقت
  # القياس، والحكم اتكتب على السطر الغلط. اللي بيسأل عنه أندرويد هو الـactivity
  # اللي في المقدمة فعلًا: `mResumedActivity` (ونفس اللي `install-check` بيقيس بيه).
  while [ "$i" -lt "$WAIT_S" ]; do
    focus=$(adb shell dumpsys activity activities 2>/dev/null | tr -d '\r' \
      | grep -E 'mResumedActivity|topResumedActivity' | head -n 1 || true)
    case "$focus" in *"$pkg"*) break ;; esac
    i=$((i + 1)); sleep 1
  done
  printf '%s\n' "${focus:-<none>}" > "$OUT/$tag-resumed.txt"
  adb exec-out screencap -p > "$OUT/$tag-screen.png" 2>/dev/null || true
  case "${focus:-}" in
    *"$pkg"*) : ;;
    *) note "$label-DID-NOT-OPEN" "الـactivity في المقدمة بعد ${WAIT_S}s: ${focus:-<none>} (شوف $tag-start.log)" ;;
  esac
  adb logcat -d > "$OUT/$tag-logcat.txt" 2>/dev/null || true
  if grep -q "FATAL EXCEPTION" "$OUT/$tag-logcat.txt" 2>/dev/null; then
    crash=$(grep -A3 "FATAL EXCEPTION" "$OUT/$tag-logcat.txt" | head -n 4 | tr '\n' ' ')
    note "$label-CRASHED" "$crash"
  fi
}
open_and_check "$OLD_PKG" OLD old
open_and_check "$NEW_PKG" NEW new

# ---- 4) الحكم -------------------------------------------------------------
if [ "$failed" -eq 0 ]; then
  printf 'PASS\n' > "$OUT/verdict.txt"
  printf 'run=%s sha=%s old=%s new=%s\n' "${GITHUB_RUN_ID:-local}" "${GITHUB_SHA:-local}" "$OLD_PKG" "$NEW_PKG" >> "$OUT/verdict.txt"
else
  printf 'FAIL\n' > "$OUT/verdict.txt"
  printf 'run=%s sha=%s\n' "${GITHUB_RUN_ID:-local}" "${GITHUB_SHA:-local}" >> "$OUT/verdict.txt"
fi
cat "$OUT/verdict.txt"
[ -f "$OUT/reasons.txt" ] && cat "$OUT/reasons.txt"
[ "$failed" -eq 0 ] || exit 1
exit 0
