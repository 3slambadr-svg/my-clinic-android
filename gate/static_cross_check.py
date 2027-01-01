#!/usr/bin/env python3
"""فحص تقاطعي ساكن لشجرة الكوتلن — الأخطاء اللي الكومبايلر بيلقطها بعد ١٥ دقيقة في الطابور.

كل فحص بيطبع سطر:  CHECK  file:line  تفصيل

  A  private  على المستوى الأعلى (نوع/دالة) بيتنادى من ملف تاني في نفس الپاكدج
  B  دالة/كلاس مش private بيكشف نوع private في توقيعه
  C  پاراميتر كونستراكتور من غير val/var بيتقرا جوه دالة عضو
  D  استيراد مش مستخدم (تحذير، مش بيكسر البناء)
  E  إكستنشن معرّف في المشروع بيتنادى من غير مستقبِل ومفيش مستقبِل ضمني في النطاق

الاستخدام: python3 static_cross_check.py [app/src/main/java]
"""
import os
import re
import sys
from collections import defaultdict

ROOT = sys.argv[1] if len(sys.argv) > 1 else "app/src/main/java"
IDENT = r"[A-Za-z_]\w*"
MOD = r"(?:private|internal|protected|public)"
DELEGATION = {"getValue", "setValue", "provideDelegate", "plus", "minus", "times", "div", "rem",
              "contains", "get", "set", "invoke", "rangeTo", "compareTo", "iterator", "next",
              "component1", "component2", "component3", "component4", "component5"}


def clean(src):
    out = []
    i, n = 0, len(src)
    while i < n:
        c = src[i]
        nxt = src[i + 1] if i + 1 < n else ""
        if c == "/" and nxt == "/":
            while i < n and src[i] != "\n":
                out.append(" ")
                i += 1
            continue
        if c == "/" and nxt == "*":
            depth = 1
            out.append("  ")
            i += 2
            while i < n and depth:
                if src.startswith("/*", i):
                    depth += 1
                    out.append("  ")
                    i += 2
                    continue
                if src.startswith("*/", i):
                    depth -= 1
                    out.append("  ")
                    i += 2
                    continue
                out.append("\n" if src[i] == "\n" else " ")
                i += 1
            continue
        if src.startswith('"""', i):
            out.append("   ")
            i += 3
            while i < n and not src.startswith('"""', i):
                out.append("\n" if src[i] == "\n" else " ")
                i += 1
            out.append("   ")
            i += 3
            continue
        if c in "\"'":
            q = c
            out.append(" ")
            i += 1
            while i < n and src[i] != q:
                if src[i] == "\\" and i + 1 < n:
                    out.append("  ")
                    i += 2
                    continue
                out.append("\n" if src[i] == "\n" else " ")
                i += 1
            out.append(" ")
            i += 1
            continue
        out.append(c)
        i += 1
    return "".join(out)


def depths(text):
    res, depth = [], 0
    for line in text.split("\n"):
        res.append(depth)
        depth += line.count("{") - line.count("}")
    return res


DECL_FUN = re.compile((r"^\s*(?:(%s)\s+)?(?:suspend\s+|inline\s+|operator\s+|override\s+)*fun\s+(?:<[^>]+>\s*)?(?:(" + IDENT + r")\.)?(" + IDENT + r")\s*\(") % MOD)
DECL_CLASS = re.compile((r"^\s*(?:(%s)\s+)?(?:(?:data|sealed|abstract|open|enum|annotation|value|inline)\s+)*class\s+(" + IDENT + r")") % MOD)
DECL_OBJ = re.compile((r"^\s*(?:(%s)\s+)?object\s+(" + IDENT + r")") % MOD)


class File:
    def __init__(self, path, raw):
        self.path = path
        self.rel = os.path.relpath(path, ROOT)
        self.clean = clean(raw)
        self.lines = self.clean.split("\n")
        self.depth = depths(self.clean)
        self.package = ""
        self.imports = []
        for idx, line in enumerate(self.lines):
            s = line.strip()
            if s.startswith("package "):
                self.package = s[8:].strip()
            elif s.startswith("import "):
                parts = s[7:].strip().split(" as ")
                used = parts[-1].strip() if len(parts) > 1 else parts[0].strip().split(".")[-1]
                if used != "*":
                    self.imports.append((idx + 1, parts[0].strip(), used))
        self.priv_types = {}
        self.priv_funs = {}
        self.decls = []          # (kind, vis, name, line, receiver, sig)
        self.public_names = set()


def collect(f):
    for idx, line in enumerate(f.lines):
        if f.depth[idx] != 0:
            continue
        m = DECL_FUN.match(line)
        if m:
            vis, recv, name = (m.group(1) or "public"), m.group(2), m.group(3)
            sig, j = line, idx
            while sig.count("(") > sig.count(")") and j + 1 < len(f.lines) and j - idx < 12:
                j += 1
                sig += " " + f.lines[j].strip()
            f.decls.append(("fun", vis, name, idx + 1, recv, sig))
            if vis == "private":
                f.priv_funs[name] = idx + 1
            else:
                f.public_names.add(name)
            continue
        for kind, rx in (("class", DECL_CLASS), ("object", DECL_OBJ)):
            m = rx.match(line)
            if m:
                vis, name = (m.group(1) or "public"), m.group(2)
                f.decls.append((kind, vis, name, idx + 1, None, line))
                if vis == "private":
                    f.priv_types[name] = idx + 1
                else:
                    f.public_names.add(name)
                break


def findings_A(files):
    """private نوع/دالة على المستوى الأعلى، والاسم مستخدم في ملف تاني في نفس الپاكدج."""
    out = []
    by_pkg = defaultdict(list)
    for f in files:
        by_pkg[f.package].append(f)
    for pkg, group in by_pkg.items():
        if len(group) < 2:
            continue
        declared_public = set()
        for f in group:
            declared_public |= f.public_names
        for f in group:
            items = list(f.priv_types.items()) + list(f.priv_funs.items())
            for name, line in items:
                if name in declared_public:
                    continue          # فيه رمز عام بنفس الاسم في الپاكدج — الاسم مش دليل
                rx_type = re.compile(r"(?<![\w.])(?:" + re.escape(name) + r"\s*[(<.:?]|:\s*" + re.escape(name) + r"\b)")
                rx_fun = re.compile(r"(?<![\w.])" + re.escape(name) + r"\s*\(")
                rx = rx_fun if name in f.priv_funs else rx_type
                for g in group:
                    if g is f:
                        continue
                    if re.search(r"\b(?:fun|val|var|class|object)\s+" + re.escape(name) + r"\b", g.clean):
                        continue      # الملف اللي بيستخدم الاسم عنده تعريفه الخاص (حتى لو عضو مش أعلى المستوى)
                    hit = None
                    for idx, l in enumerate(g.lines):
                        if rx.search(l):
                            hit = idx + 1
                            break
                    if hit:
                        out.append(("A", g.rel, hit,
                                    "بيستخدم '%s' وهي private في %s:%d" % (name, f.rel, line)))
    return out


def findings_B(files):
    out = []
    for f in files:
        if not f.priv_types:
            continue
        for kind, vis, name, line, recv, sig in f.decls:
            if vis == "private":
                continue
            head = sig.split("{")[0]
            for t, tline in f.priv_types.items():
                if re.search(r"\b" + re.escape(t) + r"\b", head):
                    out.append(("B", f.rel, line,
                                "%s '%s' (%s) في توقيعه النوع private '%s' (سطر %d)" % (kind, name, vis, t, tline)))
                    break
    return out


def split_params(text):
    parts, depth, cur = [], 0, ""
    for ch in text:
        if ch in "(<[{":
            depth += 1
        elif ch in ")>]}":
            depth -= 1
        if ch == "," and depth == 0:
            parts.append(cur)
            cur = ""
        else:
            cur += ch
    parts.append(cur)
    return parts


def matching(text, start, open_ch="{", close_ch="}"):
    d = 0
    for i in range(start, len(text)):
        if text[i] == open_ch:
            d += 1
        elif text[i] == close_ch:
            d -= 1
            if d == 0:
                return i
    return -1


def findings_C(files):
    """پاراميتر كونستراكتور من غير val/var بيتقرا جوه جسم دالة عضو."""
    out = []
    for f in files:
        text = f.clean
        for m in re.finditer(r"class\s+(" + IDENT + r")\s*(?:<[^>]*>)?\s*\(", text):
            name = m.group(1)
            p_open = m.end() - 1
            p_close = matching(text, p_open, "(", ")")
            if p_close < 0:
                continue
            params = text[p_open + 1:p_close]
            decl_line = text[:m.start()].count("\n") + 1
            bare = []
            for p in split_params(params):
                p = p.strip()
                if not p or re.match(r"^(?:private\s+|internal\s+|override\s+|open\s+)*(?:val|var)\b", p):
                    continue
                mm = re.match(r"(?:" + MOD + r"\s+)*(" + IDENT + r")\s*:", p)
                if mm:
                    bare.append(mm.group(1))
            if not bare:
                continue
            brace = -1
            k = p_close + 1
            d0 = text[:m.start()].count("\n")
            while k < len(text):
                ch = text[k]
                if ch == "{":
                    brace = k
                    break
                if ch in "=;":
                    break
                if ch == "\n":
                    nxt = text[k + 1:].lstrip()
                    if re.match(r"(?:" + MOD + r"\s+)?(?:@\w+\s+)*(?:(?:data|sealed|abstract|open|enum|value|inline)\s+)*(?:class|object|fun|val|var|private|internal)\b", nxt):
                        # سطر جديد بيبدأ تعريف تاني على نفس المستوى = الكلاس ده مالوش جسم
                        line_start = text.rfind("\n", 0, k) + 1
                        if len(text[line_start:k].strip()) == 0:
                            break
                k += 1
            if brace < 0:
                continue
            end = matching(text, brace)
            if end < 0:
                continue
            body = text[brace:end]
            body_line = text[:brace].count("\n") + 1
            # أجسام الدوال بس (مش مهيّئات الخصائص)
            for fm in re.finditer(r"\bfun\s+(?:<[^>]+>\s*)?(?:" + IDENT + r"\.)?" + IDENT + r"\s*\(", body):
                fo = body.find("(", fm.start())
                fc = matching(body, fo, "(", ")")
                if fc < 0:
                    continue
                fbody_open = body.find("{", fc)
                if fbody_open < 0:
                    continue
                if "=" in body[fc + 1:fbody_open]:
                    continue          # دالة بتعبير (=) مش بجسم — مفيش جسم ننسبه لها
                fbody_end = matching(body, fbody_open)
                if fbody_end < 0:
                    continue
                fbody = body[fbody_open:fbody_end]
                f_line = body_line + body[:fbody_open].count("\n")
                fparams = body[fo + 1:fc]
                shadowed = set(re.findall(r"(?:" + MOD + r"\s+)*(?:val\s+|var\s+)?(" + IDENT + r")\s*:", fparams))
                for nm in bare:
                    if nm in shadowed:
                        continue      # الدالة عندها پاراميتر بنفس الاسم
                    if re.search(r"\b(?:val|var)\s+" + re.escape(nm) + r"\b", fbody):
                        continue      # فيه متغيّر محلي بنفس الاسم جوه الدالة
                    if re.search(r"(?<![\w.])" + re.escape(nm) + r"\b", fbody):
                        out.append(("C", f.rel, f_line,
                                    "پاراميتر '%s' في '%s' (سطر %d) بيتقرا جوه دالة — لازم private val"
                                    % (nm, name, decl_line)))
                        break
    return out


def findings_D(files):
    out = []
    for f in files:
        body = "\n".join(l for l in f.lines if not l.strip().startswith("import "))
        for line, fq, used in f.imports:
            if used in DELEGATION:
                continue
            if not re.search(r"(?<![\w])" + re.escape(used) + r"\b", body):
                out.append(("D", f.rel, line, "استيراد '%s' مش مستخدم" % fq))
    return out


def enclosing_receiver(f, idx):
    """اسم النوع الحاوي للنداء (class/object) أو مستقبِل الدالة (fun X.y) عند السطر idx."""
    for j in range(idx, -1, -1):
        if f.depth[j] > f.depth[idx]:
            continue
        line = f.lines[j]
        m = DECL_FUN.match(line)
        if m and m.group(2):
            return m.group(2)
        m2 = re.match(r"^\s*" + MOD + r"?\s*(?:(?:data|sealed|abstract|open|enum|value|inline)\s+)*class\s+(" + IDENT + r")", line)
        if m2:
            return m2.group(1)
        m3 = re.match(r"^\s*" + MOD + r"?\s*object\s+(" + IDENT + r")", line)
        if m3:
            return m3.group(1)
    return None


def findings_E(files):
    ext = {}
    plain = defaultdict(set)
    for f in files:
        for kind, vis, name, line, recv, sig in f.decls:
            if kind != "fun":
                continue
            if recv:
                ext.setdefault(name, (f, line, recv))
            else:
                plain[name].add(f.package)
    out = []
    for f in files:
        imported = {used for _, _, used in f.imports}
        for name, (owner, line, recv) in ext.items():
            if name in plain and f.package in plain[name]:
                continue
            if name in imported:
                continue
            if owner is f:
                continue              # نفس الملف: المستقبِل الضمني غالبًا موجود
            rx = re.compile(r"(?<![\w.])" + re.escape(name) + r"\s*\(")
            for idx, l in enumerate(f.lines):
                if not rx.search(l):
                    continue
                if re.match(r"^\s*" + MOD + r"?\s*(?:suspend\s+)?fun\s", l):
                    continue
                if enclosing_receiver(f, idx) == recv:
                    continue          # مستقبِل ضمني في النطاق — النداء سليم
                out.append(("E", f.rel, idx + 1,
                            "'%s' إكستنشن على %s (معرّف في %s:%d) بيتنادى من غير مستقبِل ومفيش مستقبِل ضمني"
                            % (name, recv, owner.rel, line)))
                break
    return out


def main():
    files = []
    for base, _, names in os.walk(ROOT):
        for nm in names:
            if nm.endswith(".kt"):
                p = os.path.join(base, nm)
                with open(p, encoding="utf-8") as fh:
                    files.append(File(p, fh.read()))
    for f in files:
        collect(f)
    total = 0
    for cid, fn in (("A", findings_A), ("B", findings_B), ("C", findings_C), ("D", findings_D), ("E", findings_E)):
        res = fn(files)
        total += len(res)
        print("== %s: %d" % (cid, len(res)))
        for _, rel, line, detail in sorted(res, key=lambda r: (r[1], r[2])):
            print("%s  %s:%d  %s" % (cid, rel, line, detail))
    print("TOTAL %d  FILES %d" % (total, len(files)))


if __name__ == "__main__":
    main()
