#!/usr/bin/env python3
"""Sweep the app source for the two classes of bug that reached a phone tonight.

1. An API that is newer than minSdk (26). `LocalDate.ofInstant` is API 34, so on Android 10
   the reports tab threw NoSuchMethodError. Compiling against compileSdk 35 says nothing about
   what the phone has: only lint's NewApi knows, and no lint runs in this repo.
2. Something that changes behaviour when the device language is Arabic. `String.format` and
   `NumberFormat` write ٠١٢٣٤٥٦٧٨٩ on an ar-EG phone, and `toDoubleOrNull` cannot read a
   number typed on an Arabic keyboard. java.time is NOT in that list: DateTimeFormatter never
   localises digits, so `Fmt.date` was already safe and only the `"%02d".format` calls were not.

This is an audit, not a gate: it prints what it finds and exits 0, so it can be read tonight
without turning a build red for a file whose owner is still working. Run it with --strict to
make findings an error once the list is empty.

    python3 gate/locale_audit.py            # read the list
    python3 gate/locale_audit.py --strict   # fail if anything is left

Nothing here reads the device, the network or the APK.
"""

import argparse
import os
import re
import sys

SRC = os.path.join("app", "src", "main", "java")

# --- 1. APIs newer than minSdk 26 ---------------------------------------------------------
# Named one by one on purpose: a name that is not on this list is not silently assumed safe,
# it is simply not claimed. Add to it when lint or a crash teaches us another one.
NEWER_THAN_26 = [
    (r"\.ofInstant\s*\(", "LocalDate/LocalTime/LocalDateTime.ofInstant is API 34"),
    (r"\.datesUntil\s*\(", "LocalDate.datesUntil is API 33"),
    (r"\.toSecondsPart\s*\(|\.toMinutesPart\s*\(|\.toHoursPart\s*\(|\.toDaysPart\s*\(",
     "java.time Duration part accessors are API 33"),
    (r"\bList\.of\s*\(|\bSet\.of\s*\(|\bMap\.of\s*\(", "java.util.List/Set/Map.of is API 30"),
    (r"\bCollectors\.", "java.util.stream.Collectors needs desugaring"),
    (r"\.stream\s*\(\s*\)\s*\.", "java.util.stream needs desugaring"),
    (r"\bObjects\.requireNonNullElse\s*\(", "Objects.requireNonNullElse is API 30"),
    (r"\bOptional\b", "java.util.Optional needs desugaring"),
    (r"\.getSerializableExtra\s*\([^)]*,\s*", "the typed getSerializableExtra is API 33"),
    (r"\.getParcelableExtra\s*\([^)]*,\s*", "the typed getParcelableExtra is API 33"),
    (r"registerReceiver\s*\([^)]*RECEIVER_NOT_EXPORTED", "RECEIVER_NOT_EXPORTED is API 33"),
]

# --- 2. Locale-dependent behaviour --------------------------------------------------------
DIGIT_CONVERSION = re.compile(r"%(?:[0-9]*,?[0-9]*)?[doxX]")
FORMAT_CALL = re.compile(r"String\.format\s*\(|\.format\s*\(")
PATTERN_CALL = re.compile(r"SimpleDateFormat\s*\(")
NUMBER_LOOKUP = re.compile(r"NumberFormat\.getInstance\s*\(|DecimalFormat\s*\(")
CASE_CALL = re.compile(r"\.toLowerCase\s*\(\s*\)|\.toUpperCase\s*\(\s*\)")
# the helpers that already do the normalising, so a parse through them is not a finding
SAFE_PARSE = ("Fmt.amount(", "Fmt.day(", "Fmt.latinDigits(", "numberOf(", "amountOf(",
              "payAmountOf(", "latinDigits(", "arabicDigits(", "\u0660", "'\u0660'")
PARSE_CALL = re.compile(r"\.toDoubleOrNull\s*\(\s*\)|\.toIntOrNull\s*\(\s*\)")


def kotlin_files(root):
    base = os.path.join(root, SRC)
    for dirpath, _dirs, names in os.walk(base):
        for n in sorted(names):
            if n.endswith(".kt"):
                yield os.path.join(dirpath, n)


def strip_comments(text):
    """Remove // and /* */ so a comment about a bug is never counted as the bug."""
    text = re.sub(r"/\*.*?\*/", "", text, flags=re.S)
    return re.sub(r"//[^\n]*", "", text)


def scan(root):
    findings = []
    for path in kotlin_files(root):
        rel = os.path.relpath(path, root)
        raw = open(path, encoding="utf-8").read()
        code = strip_comments(raw)
        lines = code.splitlines()
        for i, line in enumerate(lines, 1):
            # a parse is only unsafe when nothing normalised the digits just above it: the
            # normalising often sits three or four lines up, inside the same function
            # `lines[i - 9:i]` stopped one short of the parse itself, so
            # `val h = Fmt.latinDigits(hh).toIntOrNull()` — normalised, on one line, and the
            # clearest way to write it — was still reported. The line being read counts too.
            window = lines[max(0, i - 9):i + 1]
            normalised = any(marker in ln for ln in window for marker in SAFE_PARSE)
            for pattern, why in NEWER_THAN_26:
                if re.search(pattern, line):
                    findings.append((rel, i, "API", why, line.strip()[:110]))
            if FORMAT_CALL.search(line) and DIGIT_CONVERSION.search(line) and "Locale" not in line:
                findings.append((rel, i, "LOCALE",
                                 "format() without Locale writes ٠١٢٣ on an ar-EG phone",
                                 line.strip()[:110]))
            if PATTERN_CALL.search(line) and "Locale" not in line:
                findings.append((rel, i, "LOCALE",
                                 "SimpleDateFormat takes the device language, digits and month names included",
                                 line.strip()[:110]))
            if NUMBER_LOOKUP.search(line) and "Locale" not in line:
                findings.append((rel, i, "LOCALE",
                                 "NumberFormat/DecimalFormat without Locale groups and digits by device language",
                                 line.strip()[:110]))
            if CASE_CALL.search(line) and "Locale" not in line:
                findings.append((rel, i, "LOCALE",
                                 "toLowerCase()/toUpperCase() without Locale.ROOT depends on device language",
                                 line.strip()[:110]))
            if PARSE_CALL.search(line) and not normalised:
                findings.append((rel, i, "DIGITS",
                                 "parses typed text without normalising Arabic-Indic digits first",
                                 line.strip()[:110]))
    return findings


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--root", default=".")
    ap.add_argument("--strict", action="store_true",
                    help="exit 1 when anything is found, for use as a gate step")
    args = ap.parse_args()
    findings = scan(args.root)
    if not findings:
        print("no API-above-minSdk call and no locale-dependent formatting found")
        return 0
    print("%d finding(s), by file" % len(findings))
    print("")
    for rel, line, kind, why, text in sorted(findings):
        print("%-58s:%-4d %-7s %s" % (rel, line, kind, why))
        print("      %s" % text)
    print("")
    kinds = {}
    for f in findings:
        kinds[f[2]] = kinds.get(f[2], 0) + 1
    print("totals: " + ", ".join("%s=%d" % (k, v) for k, v in sorted(kinds.items())))
    return 1 if args.strict else 0


if __name__ == "__main__":
    sys.exit(main())
