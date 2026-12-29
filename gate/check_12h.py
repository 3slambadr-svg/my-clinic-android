#!/usr/bin/env python3
"""وقت 12 ساعة بص/م — فحص المصدر: مفيش سطح بيبني ساعته بنفسه.

ليه فحص مصدر: سطور الشاشات بتتبني جوه Compose ومابتتناداش من برّه، فالحاجة الوحيدة
اللي تتقاس على المصدر هي «مين بيعمل ساعة». وليه مش بحث: البحث عن «24» مايلاقيش
حاجة أبدًا، والـregex اللي بيقبل «16» مايمسكش 16:30 — فنتيجته الفاضية مابتثبتش حاجة.

القاعدة: كل بناء لساعة في الشجرة لازم يكون واحد من اتنين — دالة التنسيق الواحدة
(`Fmt` في التطبيق، `h12`/`fmtTime`/`fmtHM` في الصفحة) أو كاتب حقل التخزين
«HH:mm» اللي الصفحة بتقراه. أي بناء تالت = أحمر.

    python3 gate/check_12h.py <repo-root> [path/to/clinic-app/app.js] [--strict]

التنفيذ الحقيقي للدالة نفسها على كل دقيقة في اليوم في
`app/src/test/java/com/drbadr/myclinic/TwelveHourTimeTest.kt`، والصفحة في
`gate/check_page_12h.mjs`.
"""
import os
import re
import sys

KOTLIN_PATTERNS = [
    (re.compile(r"%0?2?d\s*:\s*%0?2?d"), "تنسيق ساعة:دقيقة بـString.format"),
    (re.compile(r'"HH:mm"'), "نص HH:mm في الكود"),
    (re.compile(r'ofPattern\(\s*"[^"]*[Hh][^"]*"'), "DateTimeFormatter بنمط ساعة"),
    (re.compile(r"\.hour\s*\}?\s*\+\s*\"[:٫]"), "ساعة ملزوقة بنقطتين"),
]

# المسموح: دالة التنسيق، وكاتب حقل التخزين.
KOTLIN_ALLOW = {
    "core/Fmt.kt": "الدالة الواحدة: twelve/time/dateTime/timeInText/stamp",
    "core/FirestoreRepo.kt": "بيكتب حقل time «HH:mm» للمستند، مش للعرض",
}

# معروف ومبلَّغ عنه: أسماء ملفات النسخ الاحتياطي. الاسم نفسه بيظهر في درايف وفي
# سطر السجل («نسخة احتياطية: clinic-backup-…»)، فالساعة 24 بتوصل عينه من هنا.
# القايمة دي بتطبع تحذير في كل تشغيل، و`--strict` بيحوّلها لأحمر.
KNOWN = {
    ("core/BackupWorker.kt", "yyyy-MM-dd-HHmm"): "اسم ملف النسخة التلقائية",
    ("ui/settings/BackupPage.kt", "yyyyMMddHH"): "اسم ملف «نسخة دلوقتي»",
}

JS_PATTERNS = [
    # وقت خام من المستند جوه قالب HTML: `${b.time}` — لازم يعدّي على fmtTime.
    # المستثنى: خانة <input type="time"> اللي قيمتها لازم تفضل 24 ساعة.
    (re.compile(r"\$\{[^}]*\.time\s*\}"), "وقت خام في القالب"),
    (re.compile(r"getHours\(\)\s*\)?\s*\.?\s*padStart"), "getHours + padStart"),
    (re.compile(r"String\([^)]*getHours\(\)[^)]*\)\s*\+\s*':'"), "getHours ملزوقة بنقطتين"),
    (re.compile(r"toLocaleTimeString"), "toLocaleTimeString (شكل الجهاز)"),
]
JS_ALLOW_MARKERS = ("function h12(", "function fmtTime(", "function fmtHM(", "const hhmm = String(now.getHours())")

SURFACES = {
    "ملف المريض": ["ui/patients/PatientTabs.kt", "ui/patients/PatientScreen.kt"],
    "الحجوزات": ["ui/bookings/BookingsScreen.kt"],
    "الطابور": ["ui/Screens.kt"],
    "المدفوعات": ["ui/PaymentsScreen.kt"],
    "كشف الحساب": ["ui/PatientStatement.kt"],
    "التقارير": ["ui/reports/ReportCards.kt", "ui/reports/ReportBlocks.kt"],
    "الطباعة (الروشتة)": ["ui/prescriptions/PrescriptionPrint.kt"],
}

TIME_CALL = re.compile(r"Fmt\.(time|dateTime|timeInText|stamp)\s*\(")


def scan_kotlin(src_root):
    violations, known, scanned = [], [], 0
    for root, _, files in os.walk(src_root):
        for f in files:
            if not f.endswith(".kt"):
                continue
            path = os.path.join(root, f)
            rel = os.path.relpath(path, src_root)
            rel = rel.split("com/drbadr/myclinic/", 1)[-1]
            for n, line in enumerate(open(path, encoding="utf-8"), 1):
                code = line.split("//")[0]
                if "/*" in code or code.strip().startswith("*"):
                    continue
                scanned += 1
                for rx, what in KOTLIN_PATTERNS:
                    if not rx.search(code):
                        continue
                    if rel in KOTLIN_ALLOW:
                        continue
                    hit = (rel, n, what, line.strip())
                    if any(rel == k[0] and k[1] in line for k in KNOWN):
                        known.append(hit)
                    else:
                        violations.append(hit)
    return violations, known, scanned


def scan_page(path):
    violations, scanned = [], 0
    for n, line in enumerate(open(path, encoding="utf-8"), 1):
        scanned += 1
        code = line.split("//")[0]
        if any(m in line for m in JS_ALLOW_MARKERS):
            continue
        if 'type="time"' in line or 'name="time"' in line or 'data-time12' in line:
            continue
        for rx, what in JS_PATTERNS:
            if rx.search(code):
                violations.append((os.path.basename(path), n, what, line.strip()))
    return violations, scanned


def surfaces(src_root):
    rows = []
    for name, files in SURFACES.items():
        uses, clocks = [], []
        for rel in files:
            path = os.path.join(src_root, rel)
            if not os.path.exists(path):
                rows.append((name, "أحمر", "الملف مش موجود", rel))
                continue
            text = open(path, encoding="utf-8").read()
            calls = sorted(set(TIME_CALL.findall(text)))
            if calls:
                uses.append(rel + ": " + ", ".join(calls))
            for rx, what in KOTLIN_PATTERNS:
                if rx.search(text) and rel not in KOTLIN_ALLOW:
                    clocks.append(rel + ": " + what)
        if clocks:
            rows.append((name, "أحمر", "بييبني ساعة بنفسه", "; ".join(clocks)))
        elif uses:
            rows.append((name, "مغطى بالدالة", "", "; ".join(uses)))
        else:
            rows.append((name, "مابيطبعش ساعة خالص", "تاريخ بس أو مفيش وقت", ""))
    return rows


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    strict = "--strict" in sys.argv
    root = args[0] if args else "."
    page = args[1] if len(args) > 1 else None
    src_root = os.path.join(root, "app/src/main/java/com/drbadr/myclinic")

    kv, known, scanned = scan_kotlin(src_root)
    print("== بناء ساعة خارج الدالة الوحيدة")
    for rel, n, what, text in kv:
        print(f"FAIL\t{rel}:{n}\t{what}\t{text}")
    for rel, n, what, text in known:
        print(f"WARN\t{rel}:{n}\t{what}\t{text}")
    print(f"(اتقرا {scanned} سطر Kotlin)")
    if page:
        jv, jn = scan_page(page)
        for rel, n, what, text in jv:
            print(f"FAIL\t{rel}:{n}\t{what}\t{text}")
        print(f"(اتقرا {jn} سطر JS من {page})")
        kv = kv + jv

    print()
    print("== الشاشات")
    bad = 0
    for name, status, why, detail in surfaces(src_root):
        if status == "أحمر":
            bad += 1
        mark = "FAIL" if status == "أحمر" else "OK  "
        print(f"{mark}\t{name}\t{status}\t{why}\t{detail}")

    total = len(kv) + bad + (len(known) if strict else 0)
    print()
    print(f"----\nviolations: {len(kv) + bad}   known: {len(known)}   strict: {strict}")
    if total:
        print("النتيجة: أحمر")
        return 1
    print("النتيجة: أخضر — مفيش بناء ساعة في الشجرة غير الدالة الوحيدة وكاتب التخزين")
    return 0


if __name__ == "__main__":
    sys.exit(main())
