#!/usr/bin/env bash
# ---------------------------------------------------------------------------------------
# الشجرة بتكومبايل ولا لأ — من غير Android SDK ومن غير Gradle.
#
# العمال ماعندهمش SDK، فكانوا بيسلّموا كود فيه import ناقص أو باراميتر ناقص، والغلطة
# بتظهر بعد ~٢٠ دقيقة رن في الـCI. الملف ده بيقولها في دقيقتين، قبل التسليم.
#
# الاستخدام:
#   tools/check.sh <مجلد العلبة>                       # كل الشجرة (app/src/main)
#   tools/check.sh <مجلد العلبة> app/src/main/.../X.kt # ملفات بعينها (أسرع)
#
# العلبة (`compilekit`) بتيجي من الـCI: رن `compile-check` بيرفع artifact اسمه
# `compilekit`. نزّله وفك ضغطه، ومحتاجه Java 17+ بس.
#
# **اللي بيثبت إن الفحص شغال:** الشجرة كلها بتعدّي، وشيل `import` من أي ملف بيخلّيه
# يفشل. فحص بيعدّي على ملف مكسور مابيفحصش حاجة.
#
# **اللي مش بيقيسه:** التستات، الموارد، الـmanifest، والسلوك وقت التشغيل. ده «بتتجمع
# ولا لأ» وبس — مش بديل عن `acceptance`.
# ---------------------------------------------------------------------------------------
set -uo pipefail

K="${1:-}"
[ -n "$K" ] && shift

if [ -z "$K" ] || [ ! -d "$K" ]; then
  echo "الاستخدام: tools/check.sh <مجلد العلبة> [ملفات...]"
  echo "العلبة بتنزّل من آرتيفاكت الرن \`compile-check\` (اسمه compilekit)."
  exit 2
fi
K="${K%/}"

missing=0
[ -x "$K/kotlinc/bin/kotlinc" ] || { echo "مفيش $K/kotlinc/bin/kotlinc — العلبة ناقصة."; missing=1; }
[ -f "$K/compose.jar" ]        || { echo "مفيش $K/compose.jar — بلاجن كومبوز ناقص."; missing=1; }
ls "$K"/lib/*.jar >/dev/null 2>&1 || { echo "مفيش jars في $K/lib — العلبة ناقصة."; missing=1; }
[ "$missing" = 0 ] || { echo "العلبة مش كاملة. نزّلها تاني من الرن، ومتخمّنش."; exit 2; }

ROOT=$(git rev-parse --show-toplevel 2>/dev/null || pwd)
cd "$ROOT" || exit 2

# الـclasspath: كل مكتبات الكومبايل + `app/` اللي فيه الـclasses المتولّدة (`BuildConfig`).
# من غير `app/` الشجرة كلها بتفشل على `BuildConfig` — وده مش خطأ في الكود.
CP=$(ls "$K"/lib/*.jar | paste -sd:)
if [ -d "$K/app" ] && [ -n "$(find "$K/app" -name '*.class' -print -quit)" ]; then
  CP="$K/app:$CP"
fi

# الوضع السريع (ملفات بعينها): كومبايل جزئي مش بيعرف حاجة عن باقي الشجرة، فبيحتاج
# الـclasses اللي اتجمعت في العلبة. **ده بيقلّل التغطية**: دالة اتشالت من ملف تاني
# هتتلقى في النسخة القديمة والفحص يعدّي. الوضع الكامل (من غير ملفات) مش بيستخدمها.
if [ "$#" -gt 0 ]; then
  SRC=("$@")
  [ -d "$K/classes" ] && CP="$K/classes:$CP"
else
  mapfile -t SRC < <(find app/src/main -name '*.kt' | sort)
fi
if [ "${#SRC[@]}" -eq 0 ]; then
  echo "مفيش ملفات .kt تفحصها."
  exit 2
fi

JAVA_MAJOR=$(java -version 2>&1 | sed -n 's/.*version "\([0-9]*\).*/\1/p' | head -1)
if [ -n "$JAVA_MAJOR" ] && [ "$JAVA_MAJOR" -lt 17 ]; then
  echo "الـJava اللي عندك $JAVA_MAJOR، والعلبة عايزة 17+."
  exit 2
fi

OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT

echo "العلبة: $K"
[ -f "$K/kit.txt" ] && sed 's/^/  /' "$K/kit.txt"
echo "بيفحص ${#SRC[@]} ملف..."

set +e
"$K/kotlinc/bin/kotlinc" \
  -J-Xmx"${KIT_XMX:-1300m}" \
  -jvm-target 17 \
  -module-name app_demo \
  -Xplugin="$K/compose.jar" \
  -classpath "$CP" \
  -d "$OUT" "${SRC[@]}" 2>&1 | tee "$OUT/log.txt"
code=${PIPESTATUS[0]}
set -e

if [ "$code" -ne 0 ]; then
  echo
  echo "أخطاء الكومبايل:"
  grep -E '(: error:|^e: |^error: )' "$OUT/log.txt" | head -40 || true
  echo
  echo "ماتجمّعش. متقولش خلصت."
  exit 1
fi

echo
echo "بيتجمّع."
exit 0
