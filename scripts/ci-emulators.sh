#!/usr/bin/env bash
# عالم الـ CI لنسخة citest: Auth و Firestore إيميوليتور على جهاز الـ CI.
#
# ليه إيميوليتور ومش مشروع Firebase: الاختبار اللي عايزينه (إشعار بيوصل والتطبيق
# في الخلفية، وكتابة من عميل تاني) محتاج سحابة حقيقية *سلوكياً* — SDK حقيقي،
# قواعد حقيقية، مستمع حقيقي. مش محتاج حساب جوجل ولا مفتاح، والإيميوليتور بيدي
# نفس السلوك ده من غير ما حاجة تتسرب. القواعد بتتحمّل من ملف الريبو نفسه،
# فالنظام اللي بيتقاس هو اللي بيتشحن.
#
# الاستخدام:
#   scripts/ci-emulators.sh start   # يشغّل الإيميوليتورز ويستنى البورتات
#   scripts/ci-emulators.sh seed    # ينشئ حساب الـ CI والعيادة بتاعته
set -euo pipefail

PROJECT="${CI_PROJECT:-demo-clinic}"
RULES_REPO="${CI_RULES_REPO:-3slambadr-svg/clinic-app}"
RULES_REF="${CI_RULES_REF:-main}"
CLINIC="${CI_CLINIC:-main2}"
WORK="${CI_EMULATOR_DIR:-.ci-emulators}"
LOG="${CI_EMULATOR_LOG:-/tmp/emulators.log}"
FIRESTORE_PORT="${CI_FIRESTORE_PORT:-8080}"
AUTH_PORT="${CI_AUTH_PORT:-9099}"

say() { printf 'ci-emulators|%s\n' "$*"; }

wait_for_port() {
  local port="$1" name="$2" tries=120
  for _ in $(seq 1 "$tries"); do
    if curl -s -o /dev/null "http://127.0.0.1:${port}/" ; then say "$name up on $port"; return 0; fi
    sleep 1
  done
  say "$name NEVER CAME UP on $port — the proof cannot run, and this is not a test result"
  tail -n 40 "$LOG" || true
  return 1
}

start() {
  mkdir -p "$WORK"
  # القواعد من ريبو الصفحة: مصدر واحد للحقيقة. لو التحميل فشل، بنفشل — إيميوليتور
  # بقواعد مفتوحة بيعدّي كل حاجة، وده بالظبط اللي عايزين نقيسه.
  curl -sSfL "https://raw.githubusercontent.com/${RULES_REPO}/${RULES_REF}/firestore.rules" \
    -o "$WORK/firestore.rules" || { say "RULES NOT DOWNLOADED — refusing to run with open rules"; return 1; }
  say "rules bytes=$(wc -c < "$WORK/firestore.rules") from ${RULES_REPO}@${RULES_REF}"
  cat > "$WORK/firebase.json" <<JSON
{
  "firestore": { "rules": "firestore.rules" },
  "emulators": {
    "auth": { "port": ${AUTH_PORT} },
    "firestore": { "port": ${FIRESTORE_PORT} },
    "ui": { "enabled": false }
  }
}
JSON
  ( cd "$WORK" && npx --yes firebase-tools@13 emulators:start --only auth,firestore --project "$PROJECT" > "$LOG" 2>&1 ) &
  wait_for_port "$AUTH_PORT" auth
  wait_for_port "$FIRESTORE_PORT" firestore
}

# توكن حساب الـ CI. التسجيل أول مرة، والدخول بعدها — السكربت بيتشغّل كل مرة.
token() {
  local email="$1" password="$2" out
  out=$(curl -sS -X POST \
    "http://127.0.0.1:${AUTH_PORT}/identitytoolkit.googleapis.com/v1/accounts:signUp?key=fake" \
    -H 'Content-Type: application/json' \
    -d "{\"email\":\"${email}\",\"password\":\"${password}\",\"returnSecureToken\":true}")
  if ! printf '%s' "$out" | grep -q '"idToken"'; then
    out=$(curl -sS -X POST \
      "http://127.0.0.1:${AUTH_PORT}/identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=fake" \
      -H 'Content-Type: application/json' \
      -d "{\"email\":\"${email}\",\"password\":\"${password}\",\"returnSecureToken\":true}")
  fi
  printf '%s' "$out"
}

seed() {
  local email="${MYCLINIC_CI_EMAIL:?MYCLINIC_CI_EMAIL is required}"
  local password="${MYCLINIC_CI_PASSWORD:?MYCLINIC_CI_PASSWORD is required}"
  local resp id_token uid
  resp=$(token "$email" "$password")
  id_token=$(printf '%s' "$resp" | python3 -c 'import json,sys;print(json.load(sys.stdin)["idToken"])')
  uid=$(printf '%s' "$resp" | python3 -c 'import json,sys;print(json.load(sys.stdin)["localId"])')
  say "account ready uid-len=${#uid}"

  local base="http://127.0.0.1:${FIRESTORE_PORT}/v1/projects/${PROJECT}/databases/(default)/documents"
  # العيادة: القاعدة بتسمح لأي مستخدم مسجل ينشئها **لو مش موجودة** وownerUid هو هو.
  local code
  code=$(curl -sS -o /tmp/seed-clinic.json -w '%{http_code}' -X PATCH \
    -H "Authorization: Bearer ${id_token}" -H 'Content-Type: application/json' \
    -d "{\"fields\":{\"ownerUid\":{\"stringValue\":\"${uid}\"},\"name\":{\"stringValue\":\"عيادة الـ CI\"}}}" \
    "${base}/clinics/${CLINIC}")
  say "clinic ${CLINIC} -> HTTP ${code}"

  # عضوية المدير: القاعدة بتشترط ownerUid == uid وrole admin وactive true.
  code=$(curl -sS -o /tmp/seed-user.json -w '%{http_code}' -X PATCH \
    -H "Authorization: Bearer ${id_token}" -H 'Content-Type: application/json' \
    -d "{\"fields\":{\"role\":{\"stringValue\":\"admin\"},\"active\":{\"booleanValue\":true},\"email\":{\"stringValue\":\"${email}\"}}}" \
    "${base}/clinics/${CLINIC}/users/${uid}")
  say "member doc -> HTTP ${code}"

  if [ "$code" -ge 300 ]; then
    say "SEED FAILED — the rules refused the member doc; nothing downstream is meaningful"
    cat /tmp/seed-user.json || true
    return 1
  fi
  say "seeded: project=${PROJECT} clinic=${CLINIC} (throwaway world, no patient data)"
}

case "${1:-}" in
  start) start ;;
  seed) seed ;;
  *) echo "usage: $0 start|seed" >&2; exit 2 ;;
esac
