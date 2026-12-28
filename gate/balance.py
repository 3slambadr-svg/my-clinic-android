#!/usr/bin/env python3
"""توازن الأقواس في ملفات Kotlin قبل أي كوميت.

الدرس: تعارض اتحل بالقراءة، والملف كان فيه قوس زيادة، والترجمة وقعت في اللانز.
الرقم اللي بيطبع ومحدش بيقف عنده مش فحص. ده بيرجع بكود فشل بدل ما يطبع رقم.

بيشيل الكومنتات والسلاسل النصية والـ char literals قبل ما يعد، عشان «{» جوه
نص عربي أو JSON مش يتعد قوس كود.
"""
import sys, pathlib

def strip(src: str) -> str:
    out = []
    i, n = 0, len(src)
    while i < n:
        c = src[i]
        if c == '/' and i + 1 < n and src[i+1] == '/':
            j = src.find('\n', i)
            i = n if j < 0 else j
        elif c == '/' and i + 1 < n and src[i+1] == '*':
            j = src.find('*/', i + 2)
            i = n if j < 0 else j + 2
            out.append('\n')
        elif src.startswith('"""', i):
            j = src.find('"""', i + 3)
            i = n if j < 0 else j + 3
            out.append('""')
        elif c == '`':
            # أسماء الدوال بين backticks في كوتلن (اسم التست) ممكن تحتوي ' أو " أو { —
            # والسكانر كان بيقرا اللي جوه على إنه char literal أو نص، فيختل التوازن
            # ويفشل على كود سليم. الاسم كله بيتشال.
            j = src.find('`', i + 1)
            i = n if j < 0 else j + 1
            out.append('``')
        elif c == '"':
            i += 1
            while i < n:
                if src[i] == '\\':
                    i += 2
                    continue
                if src[i] == '"':
                    i += 1
                    break
                i += 1
            out.append('""')
        elif c == "'":
            i += 1
            while i < n:
                if src[i] == '\\':
                    i += 2
                    continue
                if src[i] == "'":
                    i += 1
                    break
                i += 1
            out.append("''")
        else:
            out.append(c)
            i += 1
    return ''.join(out)

PAIRS = {'{': '}', '(': ')', '[': ']'}
CLOSERS = {v: k for k, v in PAIRS.items()}

def check(path: pathlib.Path):
    src = path.read_text(encoding='utf-8', errors='replace')
    clean = strip(src)
    line = 1
    stack = []
    for ch in clean:
        if ch == '\n':
            line += 1
        elif ch in PAIRS:
            stack.append((ch, line))
        elif ch in CLOSERS:
            if not stack:
                return f"{path}:{line}: «{ch}» زيادة، مفيش قوس مفتوح يقفلها"
            open_ch, open_line = stack.pop()
            if open_ch != CLOSERS[ch]:
                return f"{path}:{line}: «{ch}» بتقفل «{open_ch}» اللي اتفتح في سطر {open_line}"
    if stack:
        open_ch, open_line = stack[-1]
        return f"{path}:{open_line}: «{open_ch}» مفتوح ومش مقفول (فاضل {len(stack)} قوس مفتوح)"
    return None

def main(argv):
    root = pathlib.Path(argv[1] if len(argv) > 1 else 'app/src')
    files = sorted(f for f in root.rglob('*.kt') if f.is_file())
    bad = [m for m in (check(f) for f in files) if m]
    for m in bad:
        print(m)
    print(f"balance: {len(files)} kotlin file(s), {len(bad)} unbalanced")
    return 1 if bad else 0

if __name__ == '__main__':
    sys.exit(main(sys.argv))
