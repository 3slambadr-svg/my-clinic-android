#!/bin/sh
# إثبات إن سكربت القتل **بيقيس**: بنشغّله على adb مزيّف بست حالات، وكل حالة
# لازم تطلع الحكم اللي المفروض تطلعه. من غير الفحص ده، السكربت ممكن يعدّي
# وهو مابيقيسش حاجة — وده اللي حصل قبل كده بالظبط مع pid-after-kill.txt.
#
# مابيحتاج جهاز ولا إيميوليتور: بيشتغل على أي ماكينة فيها sh و sleep.
set -u
HERE=$(dirname "$0")
WORK=$(mktemp -d)
trap 'rm -rf "$WORK"' EXIT INT TERM

cat > "$WORK/fakeadb" <<'FAKE'
#!/usr/bin/env python3
import os, signal, subprocess, sys, time
STATE = os.environ["FAKE_STATE"]
MODE = os.environ.get("FAKE_MODE", "ok")
MARKER = os.path.join(STATE, "marker.txt")
PIDF = os.path.join(STATE, "pid.txt")
os.makedirs(STATE, exist_ok=True)

def alive(pid):
    try:
        os.kill(pid, 0)
    except OSError:
        return False
    try:
        st = open("/proc/%d/stat" % pid).read().split(") ", 1)[1].split()[0]
    except (FileNotFoundError, IndexError):
        return False
    return st != "Z"

args = sys.argv[1:]
if not args:
    sys.exit(0)
if args[0] in ("root", "wait-for-device"):
    sys.exit(0)
if args[0] != "shell":
    sys.exit(0)
line = " ".join(args[1:])

if line.startswith("run-as"):
    parts = line.split()
    op = parts[2] if len(parts) > 2 else ""
    if op == "rm":
        try: os.remove(MARKER)
        except FileNotFoundError: pass
        sys.exit(0)
    if op == "cat" and os.path.exists(MARKER):
        print(open(MARKER).read().strip())
        sys.exit(0)
    sys.exit(1)

if line.startswith("pidof"):
    if MODE == "nopid" or not os.path.exists(PIDF):
        sys.exit(1)
    pid = int(open(PIDF).read().strip())
    if MODE == "survives" or alive(pid):
        print(pid)
        sys.exit(0)
    sys.exit(1)

if line.startswith("kill -9"):
    if MODE == "nokill":
        sys.exit(1)
    pid = int(line.split()[-1])
    if MODE == "survives":
        sys.exit(0)
    try:
        os.kill(pid, signal.SIGKILL)
    except OSError:
        sys.exit(1)
    sys.exit(0)

if "am instrument" in line:
    if "-e phase arm" in line:
        p = subprocess.Popen(["sleep", "300"])
        open(PIDF, "w").write(str(p.pid))
        open(MARKER, "w").write("pid=%d\nrev=7\nscheduled=true\nat=0\n" % p.pid)
        if MODE == "armexit0":
            print("OK (1 test)")
            sys.exit(0)
        while alive(p.pid):
            time.sleep(0.1)
        print("INSTRUMENTATION_RESULT: shortMsg=Process crashed.")
        sys.exit(1)
    if "-e phase read" in line:
        if MODE == "readfail":
            print("FAILURES!!!")
            print("java.lang.AssertionError: بندين للدفعة بعد القتل")
            sys.exit(1)
        print("OK (1 test)")
        sys.exit(0)
    sys.exit(1)
sys.exit(0)
FAKE
chmod +x "$WORK/fakeadb"

check() {
  mode="$1"; want_rc="$2"; want_word="$3"
  state="$WORK/state-$mode"
  out="$WORK/out-$mode"
  rm -rf "$state" "$out"
  FAKE_STATE="$state" FAKE_MODE="$mode" ADB="$WORK/fakeadb" OUT="$out" WAIT_MARKER=6 \
    timeout 60 sh "$HERE/queued-payment-kill.sh" > "$WORK/$mode.log" 2>&1
  rc=$?
  got=$(head -1 "$out/verdict.txt" 2>/dev/null)
  case "$got" in
    "$want_word"*) ok="ok" ;;
    *) ok="WRONG" ;;
  esac
  if [ "$rc" -ne "$want_rc" ] || [ "$ok" = "WRONG" ]; then
    printf 'SELFTEST FAIL %-9s exit=%s (wanted %s) verdict=%s\n' "$mode" "$rc" "$want_rc" "$got"
    return 1
  fi
  printf 'SELFTEST ok   %-9s exit=%s verdict=%s\n' "$mode" "$rc" "$got"
  return 0
}

bad=0
check ok        0 "PASS"          || bad=1
check readfail  1 "FAIL"          || bad=1
check nopid     3 "NOT-MEASURED"  || bad=1
check nokill    3 "NOT-MEASURED"  || bad=1
check survives  3 "NOT-MEASURED"  || bad=1
check armexit0  3 "NOT-MEASURED"  || bad=1

if [ "$bad" -ne 0 ]; then
  echo "SELFTEST: سكربت القتل مابقاش بيقيس زي ما المفروض"
  exit 1
fi
echo "SELFTEST: الست حالات طلعت أحكامها الصح — السكربت بيقيس"
