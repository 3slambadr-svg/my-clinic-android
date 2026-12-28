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
import sys

ROOT = sys.argv[1] if len(sys.argv) > 1 else "."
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

    bad = []
    for f in sorted(os.listdir(REAL)):
        if not f.endswith(".kt"):
            continue
        body = strip_comments(open(os.path.join(REAL, f), encoding="utf-8").read())
        for n in missing:
            if re.search(r"(?<![\w.])" + re.escape(n) + r"(?![\w])", body):
                bad.append((f, n))
    if bad:
        print("harness mirror FAIL: real/ بينادي على ملفات مالهاش نسخة في real/")
        for f, n in bad:
            print("  offline-harness/real/%s → %s.kt (ناقص)" % (f, n))
        print("  الحل: cp app/src/main/java/com/drbadr/myclinic/core/<file>.kt offline-harness/real/")
        return 1
    print("harness mirror OK: %d ملف مش في المرآة ومحدش بينادي عليه" % len(missing))
    return 0


if __name__ == "__main__":
    sys.exit(main())
