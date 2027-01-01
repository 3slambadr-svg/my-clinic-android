#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
فحص الرموز قبل الدفع — بديل محلي رخيص عن الكومبايل، **مش كومبايل**.

ليه الملف ده موجود: تلات غلطات كومبايل في ساعة كلها عدّت `static_checks.py`،
واتكشفت بعد الدفع:

  1. `LocalShapes.current` جوه `drawWithContent` — لامدا DrawScope مش @Composable
  2. `s.motion.sheenMs` / `shapes.button` في تستات العقد بعد ما الحقول اتشالت
  3. `SkinGlass(sheenMs = …)` بعد ما الحقل اتشال من الكلاس

(١) مفيش حاجة غير كومبايل بتمسكها. (٢) و(٣) من نوع واحد: **اسم مستخدم مش موجود**،
وده اللي الملف ده بيمسكه — بالظبط وبس، من غير أي تخمين.

اللي بيتقاس:
  * كل argument مسمّى في `Skin(...)` / `SkinShapes(...)` / `SkinMotion(...)` /
    `SkinGlass(...)` / `SkinBarColors(...)` لازم يكون موجود في الـconstructor.
  * كل قراية `<حاجة>.motion.X` و`<حاجة>.glass.X` لازم يكون `X` موجود في
    `SkinMotion` / `SkinGlass`.

مش بيتقاس عن قصد: `.shapes.X` و`.bar.X` (بيتلخبطوا مع `MaterialTheme.shapes`)،
والـimports (بيتلخبطوا مع `R` و`BuildConfig` المولّدين، ومع الـtop-level `val`
اللي مش سهل يتقري بغير كومبايلر). الحاجات دي بتتقاس في الكومبايل الحقيقي:
`build` job في `acceptance.yml`.

عشان الملف ده يبقى دليل مش زينة، لازم يكون **أحمر على `43e7cbca`** (الشجرة
اللي مش بتكومبايل) و**أخضر على اللي بعدها**. الرقمين مكتوبين في تقرير الشغل.

الاستخدام:  python3 gate/symbol_preflight.py
"""

import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "app", "src")

# الكلاسات اللي عقد الثيمات مبني عليها: الـnamed argument لازم يتطابق.
CONTRACT_CLASSES = ["Skin", "SkinShapes", "SkinMotion", "SkinGlass", "SkinBarColors"]

# الخصائص اللي بتتنقّل لـmember جوه كلاس في العقد.
CONTRACT_PROPS = {"motion": "SkinMotion", "glass": "SkinGlass"}


def kotlin_files():
    for base, _dirs, files in os.walk(SRC):
        for f in sorted(files):
            if f.endswith(".kt"):
                yield os.path.join(base, f)


def strip_comments(text):
    """يشيل الكومنتات والنصوص، عشان مايقيسش على كود مش موجود."""
    out = []
    i, n = 0, len(text)
    while i < n:
        if text.startswith("//", i):
            j = text.find("\n", i)
            i = n if j < 0 else j
        elif text.startswith("/*", i):
            j = text.find("*/", i + 2)
            i = n if j < 0 else j + 2
        elif text.startswith('"""', i):
            j = text.find('"""', i + 3)
            i = n if j < 0 else j + 3
            out.append('""')
        elif text[i] == '"':
            j = i + 1
            while j < n and text[j] != '"':
                j += 2 if text[j] == "\\" else 1
            out.append('"S"')
            i = j + 1
        else:
            out.append(text[i])
            i += 1
    return "".join(out)


def class_params(text, name):
    """أسماء الـparameters في `class Name(...)`، أو None لو الكلاس مش في الملف."""
    m = re.search(r"\bclass\s+" + re.escape(name) + r"\s*\(", text)
    if not m:
        return None
    i, depth, start = m.end(), 1, m.end()
    while i < len(text) and depth:
        if text[i] in "([":
            depth += 1
        elif text[i] in ")]":
            depth -= 1
        i += 1
    body = text[start:i - 1]
    parts, depth, cur = [], 0, []
    for c in body:
        if c in "([{<":
            depth += 1
        elif c in ")]}>":
            depth -= 1
        if c == "," and depth == 0:
            parts.append("".join(cur))
            cur = []
        else:
            cur.append(c)
    if "".join(cur).strip():
        parts.append("".join(cur))
    names = []
    for p in parts:
        mm = re.match(
            r"\s*(?:@\w+(?:\([^)]*\))?\s*)*(?:private\s+|internal\s+|public\s+|override\s+)*"
            r"(?:val|var)\s+(\w+)",
            p,
        )
        if mm:
            names.append(mm.group(1))
    return names


def main():
    texts = {}
    for f in kotlin_files():
        with open(f, encoding="utf-8") as fh:
            texts[f] = strip_comments(fh.read())

    problems = []
    params = {}
    for name in CONTRACT_CLASSES:
        found = None
        for t in texts.values():
            p = class_params(t, name)
            if p:
                found = p
                break
        if not found:
            problems.append("مش لاقي تعريف الكلاس " + name + " — الفحص نفسه مش قادر يشتغل")
            continue
        params[name] = set(found)

    if problems:
        print("SYMBOLS: الفحص نفسه مكسور، مش الكود:")
        for p in problems:
            print("  " + p)
        return 2

    # (أ) arguments مسمّاة على الكلاسات
    for f, t in texts.items():
        for name in CONTRACT_CLASSES:
            for m in re.finditer(r"\b" + name + r"\s*\(", t):
                i, depth = m.end(), 1
                while i < len(t) and depth:
                    if t[i] == "(":
                        depth += 1
                    elif t[i] == ")":
                        depth -= 1
                    i += 1
                args = t[m.end():i - 1]
                flat, depth = [], 0
                for c in args:
                    if c in "([{":
                        depth += 1
                    elif c in ")]}":
                        depth -= 1
                    flat.append(c if depth == 0 else " ")
                for am in re.finditer(r"(?:^|,)\s*(\w+)\s*=", "".join(flat)):
                    arg = am.group(1)
                    if arg not in params[name]:
                        line = t[:m.start()].count("\n") + 1
                        problems.append(
                            "%s:%d  %s(%s = …) — مفيش parameter بالاسم ده. الموجود: %s"
                            % (os.path.relpath(f, ROOT), line, name, arg, ", ".join(sorted(params[name])))
                        )

    # (ب) member reads على motion/glass
    for f, t in texts.items():
        for prop, cls in CONTRACT_PROPS.items():
            for m in re.finditer(r"\.\s*" + prop + r"\s*\.\s*(\w+)", t):
                member = m.group(1)
                if member not in params[cls]:
                    line = t[:m.start()].count("\n") + 1
                    problems.append(
                        "%s:%d  .%s.%s — %s مالهوش member بالاسم ده. الموجود: %s"
                        % (
                            os.path.relpath(f, ROOT),
                            line,
                            prop,
                            member,
                            cls,
                            ", ".join(sorted(params[cls])),
                        )
                    )

    if problems:
        print("SYMBOLS: %d اسم مش موجود — مفيش دفع قبل ما يتصلحوا" % len(problems))
        for p in problems:
            print("  " + p)
        return 1
    print(
        "SYMBOLS: 0 — كل argument مسمّى على عقد الثيمات وكل قراية .motion/.glass "
        "موجودة. (ده مش كومبايل: الكومبايل الحقيقي هو build في acceptance.yml.)"
    )
    return 0


if __name__ == "__main__":
    sys.exit(main())
