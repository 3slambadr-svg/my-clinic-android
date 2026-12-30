#!/usr/bin/env bash
# التجربة اللي بتثبت إن التحديث بيشتغل فعلًا (طلب الدكتور ٣٠/١٢ ١٩:٥٤):
# نسطّب نسخة أقدم → نفتحها → الحوار يطلع → تحميل → تثبيت → النسخة تتغيّر.
#
# مفيش هنا أي حكم من الكود: كل خطوة بتتقرا من شجرة الواجهة على الجهاز، والرقم
# الأخير بيتقرا من `dumpsys package` — يعني من النظام مش من التطبيق.
#
# الاستخدام: gate/update_probe.sh <old.apk> <expected-version-code> <out-dir>
set -uo pipefail
OLD="$1"; EXPECT="${2:-}"; OUT="${3:-/tmp/update-cycle}"
PKG="${PKG:-com.drbadr.myclinic}"
# **الاسم الكامل مش `.MainActivity`:** معرّف التطبيق في نكهة `clinic` هو
# `com.drbadr.myclinic.clinic`، والكلاس في حزمة `com.drbadr.myclinic`. الاختصار
# بيتحوّل لـ`com.drbadr.myclinic.clinic.MainActivity` — مش موجود، فـ`am start` بيفشل
# والتطبيق مايفتحش (رن 52820749914 و52826046413: الصورة طلعت شاشة الهوم).
ACT="${ACT:-$PKG/com.drbadr.myclinic.MainActivity}"
mkdir -p "$OUT"
FAILED=0

say() { printf '%s\n' "$*"; }
# **علامة خطوة مقروءة للمقارنة بين الأجهزة** (طلب الدكتور ٢٢:٠١: روبوتين مع بعض عشان
# نعرف الغلط فين). كل خطوة بتطبع سطر واحد بنفس الشكل على أي إصدار أندرويد.
step() { printf 'STEP|%s|%s\n' "$1" "$2"; }
fail() { printf 'FAIL %s\n' "$*"; FAILED=1; }
shot() { adb exec-out screencap -p > "$OUT/$1.png" 2>/dev/null || true; }
dump() { adb exec-out uiautomator dump /dev/tty 2>/dev/null | tr -d '\r' > "$OUT/ui-$1.xml"; }

# يرجّع مركز أول عقدة نصها فيه الجزء المطلوب
center_of() {
  python3 - "$OUT/$1" "$2" <<'PYQ'
import re,sys
xml=open(sys.argv[1],encoding='utf-8',errors='replace').read()
want=sys.argv[2]
nodes=[]
for m in re.finditer(r'<node[^>]*>', xml):
    t=m.group(0)
    tx=re.search(r'text="([^"]*)"', t)
    b=re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', t)
    if tx and b:
        nodes.append((tx.group(1), b.groups()))
# مطابقة تامة الاول، والبحث الجزئي تاني: «تثبيت» كان بيلاقي سطر الحالة قبل الزرار
for exact in (True, False):
    for text, g in nodes:
        hit = (text == want) if exact else (want in text)
        if hit:
            x1,y1,x2,y2 = g
            print((int(x1)+int(x2))//2, (int(y1)+int(y2))//2)
            sys.exit(0)
PYQ
}

wait_for_text() { # <part> <seconds>
  local part="$1" secs="$2" i
  for i in $(seq 1 "$secs"); do
    dump "poll"
    if grep -q "$part" "$OUT/ui-poll.xml"; then return 0; fi
    sleep 1
  done
  return 1
}

say "== install the older build"
adb install -r "$OLD" || { fail "the old build did not install"; step install_old FAIL; exit 1; }
step install_old OK
adb shell appops set "$PKG" REQUEST_INSTALL_PACKAGES allow || true
# السطر فيه `versionCode=499 minSdk=26 targetSdk=35` — `tr -dc 0-9` بيجمعهم كلهم
# («4992635» في رن 52822487457). بناخد رقم versionCode بالظبط.
OLD_CODE=$(adb shell dumpsys package "$PKG" | grep -m1 -o 'versionCode=[0-9]*' | cut -d= -f2)
say "   installed versionCode=$OLD_CODE"

say "== open it"
adb shell am start -n "$ACT" >/dev/null
sleep 8
shot "01-opened"
if wait_for_text "فيه نسخة جديدة" 25; then
  say "   the dialog is on screen"
  step dialog_shown OK
  shot "02-dialog"
else
  fail "no update dialog appeared on a clean install"
  step dialog_shown FAIL
  shot "02-no-dialog"
  exit 1
fi

say "== tap download"
C=$(center_of ui-poll.xml "تحميل")
[ -n "${C:-}" ] || { fail "the download button was not found"; step tap_download FAIL; exit 1; }
step tap_download OK
adb shell input tap $C
sleep 2
shot "03-downloading"

if wait_for_text "تثبيت" 150; then
  say "   the button became install (download finished and the md5 matched)"
  step download_and_md5 OK
  shot "04-ready-to-install"
else
  fail "the button never became install — the download or the md5 check failed"
  step download_and_md5 FAIL
  shot "04-download-failed"
  exit 1
fi

say "== tap install"
step tap_install OK
C=$(center_of ui-poll.xml "تثبيت")
adb shell input tap $C
sleep 6
shot "05-installer"

# شاشة أندرويد نفسها: دور على زر التثبيت (إنجليزي أو عربي) ودوسه
for i in $(seq 1 20); do
  dump "installer"
  if grep -qiE 'text="(Install|Update|تثبيت|تحديث)"' "$OUT/ui-installer.xml"; then
    C=$(center_of ui-installer.xml "Install"); [ -n "${C:-}" ] || C=$(center_of ui-installer.xml "تثبيت")
    [ -n "${C:-}" ] && adb shell input tap $C && break
  fi
  sleep 2
done
sleep 8
shot "06-after-install"

# **رأي النظام في التثبيت بالحرف** — من غير ده كنا بنشوف «النسخة ماغيّرتش» ومش عارفين ليه.
adb logcat -d -s UpdateInstaller:* > "$OUT/installer-log.txt" 2>/dev/null || true
# **رأي النظام نفسه** مش رأي التطبيق: سبب الرفض بيتكتب هنا باسم INSTALL_FAILED_*.
adb logcat -d 2>/dev/null | grep -iE "PackageManager|PackageInstaller|INSTALL_FAILED|installPackage" | tail -40 > "$OUT/system-install-log.txt" || true
grep -h "UpdateInstaller" "$OUT/installer-log.txt" | tail -5 || true

NEW_CODE=$(adb shell dumpsys package "$PKG" | grep -m1 -o 'versionCode=[0-9]*' | cut -d= -f2)
say "   versionCode after install = $NEW_CODE (expected ${EXPECT:-?})"

if [ -n "${EXPECT:-}" ] && [ "$NEW_CODE" != "$EXPECT" ]; then
  fail "the installed version did not change: $OLD_CODE -> $NEW_CODE, expected $EXPECT"
  step version_changed FAIL
else
  step version_changed OK
fi
# ---------------------------------------------------------------------------------
# تشخيص عند الفشل: هل الملف المنشور بيتسطّب على الجهاز ده أصلًا؟
#
# الفرق بين «الملف مش قابل للتسطيب على الجهاز ده» و«مسار التطبيق مابيوصلوش» هو كل
# اللي محتاجينه لما `version_changed` يفشل. `adb install` بيدخل من بره التطبيق.
if [ "$NEW_CODE" != "$EXPECT" ]; then
  say "== diagnostic: install the published file from outside the app"
  MANIFEST=https://3slambadr-svg.github.io/clinic-app/download/test/app-version.json
  curl -s "$MANIFEST" -o /tmp/pub.json || true
  PUB_URL=$(python3 -c "import json;print(json.load(open('/tmp/pub.json'))['url'])" 2>/dev/null || true)
  if [ -n "${PUB_URL:-}" ]; then
    curl -sL "$PUB_URL" -o /tmp/pub.apk || true
    say "   downloaded $(stat -c%s /tmp/pub.apk 2>/dev/null || echo 0) bytes"
    adb install -r /tmp/pub.apk > /tmp/adb-install.txt 2>&1 && say "   adb install: OK" || say "   adb install: FAILED"
    tail -3 /tmp/adb-install.txt || true
    DIAG_CODE=$(adb shell dumpsys package "$PKG" | grep -m1 -o 'versionCode=[0-9]*' | cut -d= -f2)
    say "   versionCode after adb install = $DIAG_CODE"
  else
    say "   could not read the published url"
  fi
fi

say "== open it again: the dialog must not come back"
adb shell am force-stop "$PKG"
sleep 1
adb shell am start -n "$ACT" >/dev/null
sleep 10
shot "07-opened-again"
if wait_for_text "فيه نسخة جديدة" 8; then
  fail "the dialog came back after the update — the number in the APK or in the file is wrong"
  step dialog_gone FAIL
  shot "08-dialog-again"
else
  say "   no dialog: the installed build is now the published one"
  step dialog_gone OK
fi

printf 'RESULT|old=%s|new=%s|expect=%s|failed=%s\n' "$OLD_CODE" "$NEW_CODE" "${EXPECT:-?}" "$FAILED"
[ "$FAILED" = "0" ] && say "== OK: the app updated itself, $OLD_CODE -> $NEW_CODE"
exit "$FAILED"
