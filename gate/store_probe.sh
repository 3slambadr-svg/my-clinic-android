#!/usr/bin/env bash
# عيب الدكتور ٣١/١٢ ١:٤٦ — «الاستور مش بيظهر غير لما اعمل إضافة ناقص جديد».
#
# السكربت ده بيسأل سؤال واحد على جهاز واحد: **هل كارت الاستور بيرسم من غير أي لمسة؟**
# الاختبار اللي بيجاوبه `SuppliesStoreVisibleTest` (app/src/androidTest) بيحاكي مستودع
# زي فايربيز بالحرف: `stores()` فاضية لحد ما `loadStores` ترد، والرد بييجي بعد أول فريم.
#
# مفيش حكم من السكربت: كل STEP بيتقرا من ملف نتايج الـandroidTest نفسه، والصور بتتسحب
# من الجهاز قبل ما الإيميوليتور يموت.
#
# الاستخدام: bash gate/store_probe.sh <api-level> [out-dir]
set -uo pipefail
API="${1:-?}"
OUT="${2:-/tmp/store-probe}"
PKG="${PKG:-com.drbadr.myclinic.demo}"
# اسم الاختبار والصورة من برّه: نفس السكربت بيخدم أكتر من شاشة.
CLASS="${CLASS:-com.drbadr.myclinic.SuppliesStoreVisibleTest}"
SHOT="${SHOT:-supplies-fixed}"
# ممكن يكون فيه أكتر من صورة (شاشة المزيد + التنبيهات).
SHOTS="${SHOTS:-$SHOT}"
mkdir -p "$OUT"

adb wait-for-device
# نفس الخط اللي في device-lane.sh: الخط الافتراضي، عشان الشاشة تتحسب زي ما هي.
adb shell settings put system font_scale 1.0 || true
adb shell am force-stop "$PKG" || true

echo "== run $CLASS on api$API"
# **`leaveApksInstalledAfterRun`** مش رفاهية: من غيره الـtask بيشيل التطبيق بعد الاختبار،
# و`run-as` بيرد «unknown package» — وده اللي حصل في رن 52870431145 (الصورة طلعت ٥٠ بايت
# نص خطأ). نفس العلم اللي اللينز بتستخدمه في gate/device-lane.sh.
gradle :app:connectedDemoAndroidTest --no-daemon \
  -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true \
  -Pandroid.testInstrumentationRunnerArguments.class=$CLASS \
  > "$OUT/gradle.log" 2>&1
RC=$?
tail -n 40 "$OUT/gradle.log"

# كومبايل فاشل مش نتيجة اختبار — و«صفر فشل» من غير اختبارات كان هيبان أخضر.
if grep -qE 'compileDemoAndroidTestKotlin FAILED|> Task :app:compile[^ ]* FAILED|^e: file' "$OUT/gradle.log"; then
  printf 'STEP|tests_compiled|FAIL\n'
  printf 'RESULT|api=%s|compiled=no|tests=0|failed=0|shot=no\n' "$API"
  echo "== NOT-COMPILED: the tests never ran, so this is not a test result"
  exit 1
fi

# نتايج الـXML بتتحفظ في الأرتيفاكت: في رن 52865383593 الفشل كان بيتقري من اللوج بس،
# واللوج بيقول «مهلة» من غير ما يقول مستني إيه.
mkdir -p "$OUT/results"
find app/build/outputs/androidTest-results -name '*.xml' -exec cp {} "$OUT/results/" \; 2>/dev/null || true

# الدليل البصري: الاختبار بيكتب الصورة في `filesDir` بتاع التطبيق.
# **بتتسحب من جوه التطبيق بـ`run-as`**، مش من /sdcard: الاختبار بيكتب في `filesDir`،
# والمجلد الخارجي رجع فاضي على الإيموليتور في رن 52868676590.
: > "$OUT/pull.txt"
for n in $SHOTS; do
  adb exec-out run-as "$PKG" cat "files/$n.png" > "$OUT/$n.png" 2>>"$OUT/pull.txt" || true
  adb exec-out run-as "$PKG" cat "files/$n.status.txt" > "$OUT/$n.status.txt" 2>>"$OUT/pull.txt" || true
done
# ملف ٥٠ بايت بنص خطأ مش صورة. الحكم على التوقيع مش على وجود الملف.
python3 - "$OUT/$SHOT.png" <<'PY'
import sys
p = sys.argv[1]
try:
    b = open(p, "rb").read(8)
except Exception:
    b = b""
if not (len(b) == 8 and b[:8] == b"\x89PNG\r\n\x1a\n"):
    import os
    if os.path.exists(p):
        print("   not a PNG, removed: " + open(p, encoding="utf-8", errors="replace").read(200))
        os.remove(p)
PY
adb exec-out screencap -p > "$OUT/screen-after-test.png" 2>/dev/null || true
cat "$OUT/pull.txt" || true

python3 - "$OUT" "$API" "$RC" <<'PY'
import glob
import os
import sys
import xml.etree.ElementTree as ET

out, api, rc = sys.argv[1], sys.argv[2], sys.argv[3]

# الأسماء الطويلة بتفضل زي ما هي في STEP عشان أي حد يلاقيها في الـXML؛ والاسم القصير
# اللي بيتقارن بين الأجهزة جنبه.
SHORT = {
    "the_store_shows_up_without_adding_anything": "store_visible_without_any_edit",
    "a_failed_read_says_so_and_offers_a_retry": "failed_read_is_not_zero",
    "an_instant_read_shows_the_stores_and_leaves_no_loading_line": "instant_read_no_stuck_loading",
}

# **الأصناف من `CLASS` مش مثبتة في السكربت**: كان مكتوب `SuppliesStoreVisibleTest`
# بالنص، فلما السكربت خدم MoreScreenNoLockRowTest كل التستات اشتغلت والصورة اتاخدت
# والعدّ طلع صفر — رن 52886504726: `tests=0` على التلات أجهزة والحارس قال RED وهو محق.
WANTED = [c.split(".")[-1].strip() for c in os.environ.get("CLASS", "").split(",") if c.strip()]
tests = failures = errors = 0
for f in sorted(glob.glob("app/build/outputs/androidTest-results/**/*.xml", recursive=True)):
    try:
        root = ET.parse(f).getroot()
    except Exception as e:
        print("   unreadable %s: %s" % (f, e))
        continue
    for tc in root.iter("testcase"):
        cls = tc.get("classname") or ""
        if WANTED and not any(w in cls for w in WANTED):
            continue
        tests += 1
        bad = False
        for tag in ("failure", "error"):
            node = tc.find(tag)
            if node is not None:
                bad = True
                if tag == "failure":
                    failures += 1
                else:
                    errors += 1
                msg = (node.get("message") or node.text or "").strip().splitlines()
                print("   %s %s: %s" % (tc.get("name"), tag, msg[0] if msg else ""))
        name = tc.get("name") or "?"
        print("STEP|%s|%s" % (SHORT.get(name, name), "FAIL" if bad else "OK"))

shot = "yes" if os.path.isfile(os.path.join(out, os.environ.get("SHOT", "supplies-fixed") + ".png")) else "no"
status_file = os.path.join(out, os.environ.get("SHOT", "supplies-fixed") + ".status.txt")
if shot == "no" and os.path.isfile(status_file):
    print("   screenshot: " + open(status_file, encoding="utf-8").read().strip())

line = ("RESULT|api=%s|tests=%d|failed=%d|errors=%d|shot=%s|gradle_rc=%s"
        % (api, tests, failures, errors, shot, rc))
print(line)
# ملف الحكم: التجميع بعد التلات أجهزة بيقرا من هنا مش من اللوج.
try:
    open(os.path.join(out, "verdict.txt"), "w", encoding="utf-8").write(line + "\n")
except Exception:
    pass

# صفر اختبار مش نجاح: لازم الاختبارات تكون اشتغلت فعلًا.
sys.exit(0 if tests > 0 and failures == 0 and errors == 0 else 1)
PY
VERDICT=$?
exit $VERDICT
