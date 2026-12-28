#!/usr/bin/env python3
"""عرض اللوح الظاهر في صورة الدرج — بالبكسل، من الصورة نفسها.

السؤال: الدرج وهو بيتقفل **بيتزحلق** (المحتوى بيمشي مع الحرف) ولا **بيتصغّر**
(القصّ بيقطع اللوح والمحتوى واقف)؟ الـsemantics بيقول موضع المحتوى، والصورة بتقول
عرض اللوح الظاهر. الفرق بينهم هو الإجابة:

    المتوقع في الزحلقة:  (W0 - Wt) ≈ (Xt - X0)
    لو بيتصغّر:          (W0 - Wt) >> (Xt - X0)

اللوح لونه `surface` بـ٠٫٩٧ ألفا: أعمدة اللوح سطوعها ثابت، واللي بره اللوح (شاشة
مخفّفة بالسكریم) أغمق. فبنقيس عرض اللوح كأطول مقطع متصل من أعمدة سطوعها فوق
العتبة، جاي من الحرف اللي اللوح متثبّت فيه.

الاستخدام:
    python3 drawer_probe.py <مجلد الصور>            # كل motion-drawer-*.png
    python3 drawer_probe.py <صورة.png>              # صورة واحدة

بيطبع سطر لكل صورة، ولو المقاس مش واضح بيقول FAILED بدل ما يخترع رقم.
"""
import os
import re
import struct
import sys
import zlib


def png_decode(data):
    """PNG → (w, h, nch, rows). نفس فك الترميز اللي في strip_probe، من غير PIL."""
    assert data[:8] == b"\x89PNG\r\n\x1a\n", "not a png"
    i = 8
    w = h = depth = ctype = None
    idat = b""
    while i < len(data):
        ln = struct.unpack(">I", data[i:i + 4])[0]
        typ = data[i + 4:i + 8]
        body = data[i + 8:i + 8 + ln]
        i += 12 + ln
        if typ == b"IHDR":
            w, h, depth, ctype = struct.unpack(">IIBB", body[:10])
        elif typ == b"IDAT":
            idat += body
        elif typ == b"IEND":
            break
    assert depth == 8, "only 8-bit png"
    nch = {0: 1, 2: 3, 4: 2, 6: 4}[ctype]
    raw = zlib.decompress(idat)
    stride = w * nch
    rows = []
    prev = bytearray(stride)
    pos = 0
    for _ in range(h):
        f = raw[pos]
        pos += 1
        line = bytearray(raw[pos:pos + stride])
        pos += stride
        if f == 1:
            for x in range(nch, stride):
                line[x] = (line[x] + line[x - nch]) & 0xFF
        elif f == 2:
            for x in range(stride):
                line[x] = (line[x] + prev[x]) & 0xFF
        elif f == 3:
            for x in range(stride):
                a = line[x - nch] if x >= nch else 0
                line[x] = (line[x] + ((a + prev[x]) >> 1)) & 0xFF
        elif f == 4:
            for x in range(stride):
                a = line[x - nch] if x >= nch else 0
                b = prev[x]
                c = prev[x - nch] if x >= nch else 0
                p = a + b - c
                pa, pb, pc = abs(p - a), abs(p - b), abs(p - c)
                pr = a if (pa <= pb and pa <= pc) else (b if pb <= pc else c)
                line[x] = (line[x] + pr) & 0xFF
        rows.append(bytes(line))
        prev = line
    return w, h, nch, rows


def column_luma(w, h, nch, rows, y0, y1):
    """وسط سطوع كل عمود (median) — الوسيط بيشيل النص اللي جوه الصفوف."""
    out = []
    ys = list(range(y0, y1, 2))
    for x in range(w):
        vals = []
        o = x * nch
        for y in ys:
            line = rows[y]
            vals.append(0.2126 * line[o] + 0.7152 * line[o + 1] + 0.0722 * line[o + 2])
        vals.sort()
        out.append(vals[len(vals) // 2])
    return out


def median(v):
    s = sorted(v)
    return s[len(s) // 2] if s else 0.0


def panel_width(w, h, nch, rows):
    """(side, width_px, detail). side = 'right' أو 'left'."""
    y0, y1 = int(h * 0.28), int(h * 0.72)
    med = column_luma(w, h, nch, rows, y0, y1)
    edge = max(8, int(w * 0.04))
    best = None
    for side in ("right", "left"):
        if side == "right":
            inside = med[w - edge:w]
            outside = med[:edge]
            order = list(range(w - 1, -1, -1))
        else:
            inside = med[:edge]
            outside = med[w - edge:]
            order = list(range(w))
        pin = median(inside)
        pout = median(outside)
        sep = abs(pin - pout)
        thr = (pin + pout) / 2.0
        width = 0
        for x in order:
            if med[x] >= thr:
                width += 1
            else:
                break
        cand = {"side": side, "width": width, "sep": sep, "in": pin, "out": pout}
        if best is None or cand["sep"] > best["sep"]:
            best = cand
    best["w"] = w
    best["h"] = h
    return best


FRAME_RE = re.compile(r"motion-drawer-(r\d+)-(t\d+|open|settled|realtime)(?:-.*)?\.png$")


def frame_key(name):
    m = FRAME_RE.search(name)
    if not m:
        return None
    round_no = m.group(1)
    tag = m.group(2)
    t = 0 if tag == "open" else (720 if tag == "settled" else (1000 if tag == "realtime" else int(tag[1:])))
    return round_no, tag, t


def main(argv):
    if len(argv) < 2:
        print("usage: drawer_probe.py <dir-or-png> [--log layout-report.log]", flush=True)
        return 2
    target = argv[1]
    log_text = {}
    if "--log" in argv:
        try:
            log_text = read_log_text(argv[argv.index("--log") + 1])
        except Exception as e:
            print("DRAWER-LOG-FAILED %s" % e, flush=True)
    paths = []
    if os.path.isdir(target):
        for n in sorted(os.listdir(target)):
            if FRAME_RE.search(n):
                paths.append(os.path.join(target, n))
    else:
        paths.append(target)
    if not paths:
        print("DRAWER-PX-FAILED no motion-drawer-*.png frames in %s" % target, flush=True)
        return 1

    by_round = {}
    for p in paths:
        key = frame_key(os.path.basename(p))
        if key is None:
            continue
        round_no, tag, t = key
        round_no = round_no.lstrip("r")   # اسم الملف r1، واللوج بيكتب 1
        with open(p, "rb") as f:
            data = f.read()
        try:
            w, h, nch, rows = png_decode(data)
        except Exception as e:
            print("DRAWER-PX-FAILED %s: %s" % (os.path.basename(p), e), flush=True)
            continue
        r = panel_width(w, h, nch, rows)
        # الثقة: اللوح واللي بره لازم يبقوا مفصولين بفرق سطوع حقيقي. لو مش مفصولين،
        # اللوح مش على الشاشة (الشاشة كلها لون واحد) — وده «مفيش لوح»، مش «عرض ١٣px».
        confident = r["sep"] >= 6.0
        width = r["width"] if confident else None
        print("DRAWER-PX %s t=%dms side=%s width=%s screen=%dpx sep=%.1f "
              "panelLuma=%.0f outsideLuma=%.0f conf=%s file=%s"
              % (round_no, t, r["side"],
                 ("%dpx" % width) if width is not None else "not-on-screen",
                 r["w"], r["sep"], r["in"], r["out"],
                 "high" if confident else "low", os.path.basename(p)), flush=True)
        by_round.setdefault(round_no, []).append((t, r["side"], width, r["sep"]))

    for round_no in sorted(by_round):
        frames = sorted(by_round[round_no], key=lambda f: f[0])
        print("DRAWER-SERIES %s %s"
              % (round_no, " ".join("%dms=%s" % (t, ("%dpx" % wd) if wd is not None else "off")
                                    for t, _, wd, _ in frames)), flush=True)
        if log_text:
            verdict(round_no, frames, log_text)
    return 0


TEXTX_RE = re.compile(r"DRAWER r=(\d+) (?:t=(\d+)ms|open)\b.*?textX=(-?\d+)\.\.(-?\d+)")


def read_log_text(path):
    """مواضع المحتوى من لوج الاختبار: (round, t) → left, right."""
    out = {}
    with open(path, encoding="utf-8", errors="replace") as f:
        for line in f:
            m = TEXTX_RE.search(line)
            if m:
                t = 0 if m.group(2) is None else int(m.group(2))
                out[(m.group(1), t)] = (int(m.group(3)), int(m.group(4)))
    return out


def verdict(round_no, frames, log_text):
    """الزحلقة مقابل التصغير: العرض الظاهر بينقص قد إيه مقابل ما المحتوى بيتحرك."""
    base = next((f for f in frames if f[0] == 0 and f[2]), None)
    if base is None:
        print("DRAWER-VERDICT %s unknown: no open frame with a measured width" % round_no, flush=True)
        return
    w0 = base[2]
    x0 = log_text.get((round_no, 0))
    if x0 is None:
        print("DRAWER-VERDICT %s unknown: no textX for the open frame in the log" % round_no, flush=True)
        return
    worst = None
    for t, _, wt, _ in frames:
        if t == 0 or wt is None:
            continue
        xt = log_text.get((round_no, t))
        if xt is None:
            continue
        travel = abs(xt[0] - x0[0])
        drop = w0 - wt
        shrink_by = drop - travel
        print("DRAWER-SHAPE %s t=%dms visible=%dpx drop=%dpx contentMoved=%dpx shrinkBy=%dpx"
              % (round_no, t, wt, drop, travel, shrink_by), flush=True)
        if worst is None or shrink_by > worst[1]:
            worst = (t, shrink_by, wt)
    if worst is None:
        print("DRAWER-VERDICT %s unknown: no closing frame has both a width and a textX" % round_no,
              flush=True)
        return
    t, shrink_by, wt = worst
    tol = max(8, int(0.15 * w0))
    if shrink_by > tol:
        what = "SHRINK"
    elif shrink_by < -tol:
        what = "UNEXPLAINED"   # العرض نقص أقل من حركة المحتوى — قياس مش متسق
    else:
        what = "SLIDE"
    print("DRAWER-VERDICT %s %s worstT=%dms shrinkBy=%dpx tolerance=%dpx openWidth=%dpx worstWidth=%dpx"
          % (round_no, what, t, shrink_by, tol, w0, wt), flush=True)


if __name__ == "__main__":
    sys.exit(main(sys.argv))
