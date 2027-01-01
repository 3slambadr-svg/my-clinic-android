"""حراسة المرآة: ملف في `core/` بيتنده من `real/` ومالوش نسخة في `real/`.

ليه: الـCI بينسخ `real/*.kt` من `core/` بالاسم. يعني ملف في `core/` مالهوش نسخة
في `real/` **مابيكومپايلش خالص** — واللي بينادي عليه من `real/` بيطلع `unresolved
reference` مش مفهوم، والفشل بيبان كأنه في الهارنس مش في المرآة.

حصلت تلات مرات في ليلة واحدة (٢٩/١٢): `Rollover.kt` و`RolloverNotify.kt` وبعدين
`Audit.kt`، وفي كل مرة ضاعت رنّة كاملة على رسالة مش بتقول السبب.

الفحص مابيقولش «كل ملف في core لازم يكون له نسخة» — الهارنس بيختار ملفات بعينها
عن قصد (٣٧ ملف مش محتاجهم). اللي بيقولّه: **الملف اللي بيتنده لازم يكون موجود**.

الملفات اللي ليها بديل في `stubs/` مستثناة: `Cloud` و`NotificationCenter` وأمثالهم
بيتعرّفوا في الستب مش في `real/`، وده مقصود.
"""
import os
import re
import shutil
import sys

ARGS = [a for a in sys.argv[1:] if not a.startswith("-")]
FIX = "--fix" in sys.argv[1:]
ROOT = ARGS[0] if ARGS else "."
CORE = os.path.join(ROOT, "app/src/main/java/com/drbadr/myclinic/core")
REAL = os.path.join(ROOT, "offline-harness/real")
STUBS = os.path.join(ROOT, "offline-harness/stubs")


def names(path):
    return {f[:-3] for f in os.listdir(path) if f.endswith(".kt")}


DECL = re.compile(
    r"^\s*(?:@\w+\s+)*(?:internal |public |private |open |abstract |sealed |data |annotation )*"
    r"(?:class|object|interface|enum class|fun|val|var|typealias)\s+([A-Za-z_][A-Za-z0-9_]*)",
    re.M,
)


def stub_symbols():
    """كل اسم بيعرّفه الستب — كلاس، أوبجكت، دالة، خاصية."""
    out = set()
    for f in os.listdir(STUBS):
        if f.endswith(".kt"):
            out |= {m.group(1) for m in DECL.finditer(open(os.path.join(STUBS, f), encoding="utf-8").read())}
    return out


COMMENT = re.compile(r"/\*.*?\*/|//[^\n]*", re.S)


def strip_comments(src):
    """الشيل الكومنتات قبل الفحص: `RolloverNotify` بتقول `NotifyText` في كومنت بس،
    والفحص اللي بيعدّ الكومنتات بيصرخ على حاجة مش موجودة في الكود أصلًا."""
    return COMMENT.sub("", src)


def main():
    if not (os.path.isdir(CORE) and os.path.isdir(REAL) and os.path.isdir(STUBS)):
        print("harness mirror: مجلد ناقص — مفيش فحص")
        return 0
    core, real = names(CORE), names(REAL)
    # أسماء الرموز اللي الستب بيعرّفها، مش أسماء ملفاته: NotificationCenter و
    # NotifyGate متعرّفين جوه stubs/reminders.kt وstubs/notify-gate.kt، والفحص اللي
    # بيقارن أسماء ملفات كان بيعدّهم ناقصين ويصرخ ٢٩ مرة على الفاضي.
    stubbed = stub_symbols()
    # اللي مش في المرآة ومش في الستب: لو حاجة في real بتنده عليه، الكومبايل هيسقط
    # برسالة مش بتقول السبب.
    missing = sorted(n for n in core - real if n not in stubbed)
    if not missing:
        print("harness mirror OK: كل ملف في core بيتنده من real له نسخة")
        return 0

    # **اسم الملف مش كفاية.** `StoreAccount.kt` فيه `StoreBuy` و`StoreTotals`،
    # والاسم `StoreAccount` نفسه مابيتكتبش في `real/` أبدًا — ففحص بأسماء الملفات
    # عدّاه، والكومبايل سقط بـ`unresolved reference 'StoreBuy'` (١/١ ٩:٠٥ م،
    # offline-harness ٥٣٠٢٢٣٠٦٨٢). فالفحص بيقرا الرموز اللي جوه الملف الناقص
    # كمان، مش اسمه بس.
    TOP = re.compile(
        r"^(?:@\w+\s+)*(?:internal |public |private |open |abstract |sealed |data |annotation )*"
        r"(?:class|object|interface|enum class|fun|typealias)\s+([A-Za-z_][A-Za-z0-9_]*)",
        re.M,
    )
    wanted = {}
    for n in missing:
        src = os.path.join(CORE, n + ".kt")
        syms = {n}
        if os.path.isfile(src):
            syms |= ({m.group(1) for m in TOP.finditer(strip_comments(open(src, encoding="utf-8").read()))} - stubbed)
        for sym in syms:
            wanted.setdefault(sym, n)

    bad = []
    for f in sorted(os.listdir(REAL)):
        if not f.endswith(".kt"):
            continue
        body = strip_comments(open(os.path.join(REAL, f), encoding="utf-8").read())
        for sym, n in sorted(wanted.items()):
            if re.search(r"(?<![\w.])" + re.escape(sym) + r"(?![\w])", body):
                bad.append((f, sym, n))
    if bad and FIX:
        # `--fix`: الملف اللي بيتنده بيتنسخ أوتوماتيك بدل ما حد يفتكر يضيفه.
        # القايمة المكتوبة بالإيد هي اللي كسرت الهارنس لما اتضاف `EncryptedPrefs.kt`
        # (١/١، offline-harness ٥٣١٣٢١٦٣٥٩٩): الفحص شاف النقص، بس مفيش حاجة صلّحته.
        copied = set()
        for _, _, n in bad:
            src, dst = os.path.join(CORE, n + ".kt"), os.path.join(REAL, n + ".kt")
            if os.path.isfile(src) and not os.path.exists(dst):
                shutil.copyfile(src, dst)
                copied.add(n)
        if copied:
            print("harness mirror: نسخت %s لـ real/ (كان بيتنده ومالهوش نسخة)"
                  % ", ".join(sorted(copied)))
            return main()
        print("harness mirror FAIL: real/ بينادي على ملفات مش موجودة في core كمان")
        for f, sym, n in bad:
            print("  offline-harness/real/%s → %s من %s.kt" % (f, sym, n))
        return 1
    if bad:
        print("harness mirror FAIL: real/ بينادي على ملفات مالهاش نسخة في real/")
        for f, sym, n in bad:
            print("  offline-harness/real/%s → %s من %s.kt (ناقص)" % (f, sym, n))
        print("  الحل: cp app/src/main/java/com/drbadr/myclinic/core/<file>.kt offline-harness/real/")
        print("  أو شغّل: python3 gate/harness_mirror.py . --fix")
        return 1
    print("harness mirror OK: %d ملف مش في المرآة ومحدش بينادي عليه" % len(missing))
    return 0


if __name__ == "__main__":
    sys.exit(main())
