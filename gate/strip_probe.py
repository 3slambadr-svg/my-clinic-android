#!/usr/bin/env python3
"""الشريط الفاتح تحت البار: قياس بالبكسل، مش رأي.

السؤال: الشريط اللي بعرض الشاشة تحت البار — من النظام (edge-to-edge على أندرويد 15،
navigationBarColor بقى متجاهل والنظام بيرسم scrim) ولا من التطبيق؟

القياس بيروح للجهاز نفسه: التطبيق بيتقفل ويفتح من جديد (فالشاشة هي شاشة البداية)،
وبعدها `screencap` خام، وتحليل البكسل في بايثون **بدون أي مكتبة** (فك PNG بـzlib
وبـunfilter مكتوب هنا، عشان اللينة تشتغل على runner مافيهوش PIL).

بيطبع سطر واحد لكل جهاز:
  STRIP top=<px> bottom=<px> height=<px> topDp=… heightDp=… density=…
        lumaAbove=<+3px فوق> lumaInside=<نص الشريط> lumaBelow=<+3px تحت> peak=<أعلى سطر>
وبيحفظ الصورة كاملة + قصاصة 40x40 مكبّرة (PPM) في مجلد اللينة، عشان الحافة تتشاف
بالعين: حادة ولا تدرّج.
"""
import os
import struct
import subprocess
import sys
import time
import zlib


def adb(*a, timeout=45):
    """Every adb call has a deadline. A probe that can hang is a lane that never ends:
    `screencap` and `monkey` both block when the emulator is busy, and a lane that never
    finishes produces no verdict at all."""
    try:
        return subprocess.run(["adb"] + [str(x) for x in a], capture_output=True,
                              timeout=timeout).stdout
    except subprocess.TimeoutExpired:
        print("STRIP adb timeout: %s" % " ".join(str(x) for x in a), flush=True)
        return b""


def png_decode(data):
    """PNG → (w, h, pixels) where pixels is a list of rows, each a bytes of RGB triples."""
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


def luma_rows(w, h, nch, rows, x0, x1):
    out = []
    for y in range(h):
        line = rows[y]
        tot = 0.0
        n = 0
        for x in range(x0, x1, 4):        # every 4th column is plenty for a mean
            o = x * nch
            r, g, b = line[o], line[o + 1], line[o + 2]
            tot += 0.2126 * r + 0.7152 * g + 0.0722 * b
            n += 1
        out.append(tot / max(1, n))
    return out


def density():
    out = adb("shell", "wm", "density").decode("utf-8", "replace")
    for line in out.splitlines():
        if "Physical density" in line:
            try:
                return float(line.split(":")[-1].strip())
            except ValueError:
                pass
    return 160.0


def write_ppm(path, w, h, nch, rows, box):
    """A 40x40 crop, nearest-upscaled 8x, as a binary PPM (no encoder needed)."""
    x0, y0, x1, y1 = box
    cw, ch = x1 - x0, y1 - y0
    scale = 8
    with open(path, "wb") as f:
        f.write(b"P6\n%d %d\n255\n" % (cw * scale, ch * scale))
        for y in range(y0, y1):
            line = rows[y]
            for _ in range(scale):
                out = bytearray()
                for x in range(x0, x1):
                    o = x * nch
                    px = bytes(line[o:o + 3])
                    out += px * scale
                f.write(bytes(out))


def measure(out_dir, label, ensure=None):
    # الشاشة اللي بنقيس عليها: التطبيق من الأول، على شاشته الأولى.
    pkg = os.environ.get("GATE_PKG") or os.environ.get("PKG") or "com.drbadr.myclinic.demo"
    adb("shell", "am", "force-stop", pkg)
    adb("shell", "input", "keyevent", "KEYCODE_HOME")
    adb("shell", "monkey", "-p", pkg, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(4)
    # التطبيق بيفتح على شاشة الدخول: القياس لازم يكون على الشاشة اللي الفحوص بتقيسها،
    # مش على شاشة الدخول. `ensure` هو `drive.ensure_home` — نفس مسار الدخول والتنقّل.
    if ensure is not None:
        try:
            ensure()
        except Exception as e:
            print("STRIP ensure() failed: %s" % e, flush=True)
        time.sleep(1.5)
    data = adb("exec-out", "screencap", "-p", timeout=90)
    if len(data) < 4096:
        raise RuntimeError("screencap returned %d bytes" % len(data))
    png = os.path.join(out_dir, "strip-%s.png" % label)
    with open(png, "wb") as f:
        f.write(data)

    w, h, nch, rows = png_decode(data)
    dpi = density()
    x0, x1 = int(w * 0.10), int(w * 0.90)
    lum = luma_rows(w, h, nch, rows, x0, x1)

    # **ذروة محلية، مش أعرض منطقة فاتحة.** «أسطع سطر في آخر الشاشة» التقط شاشة الدخول
    # كلها (164px، 82dp) بدل شريط 8dp: المنطقة الفاتحة الكبيرة سطوعها ثابت، فالتوسّع
    # بحدود 4 luma بلعها كلها. الشريط اللي بيتدور عليه أسطع **من اللي فوقه وتحته** —
    # فرق أكبر من 8 luma على بعد 3 بكسل من كل ناحية.
    lo = int(h * 0.85)
    cands = [y for y in range(lo, h - 4)
             if lum[y] > 200 and lum[y] - max(lum[y - 3], lum[y + 3]) > 8]
    if not cands:
        peak = max(range(lo, h), key=lambda y: lum[y])
        raise RuntimeError("no local bright strip near the bottom: the brightest row is y=%d "
                           "luma=%.1f, and nothing stands more than 8 luma above its neighbours"
                           % (peak, lum[peak]))
    # أطول مقطع متصل من المرشحين = الشريط.
    runs, cur = [], [cands[0]]
    for y in cands[1:]:
        if y - cur[-1] <= 2:
            cur.append(y)
        else:
            runs.append(cur)
            cur = [y]
    runs.append(cur)
    run = max(runs, key=len)
    top, bot = run[0], run[-1]
    peak = max(run, key=lambda y: lum[y])

    above = lum[max(0, top - 3)]
    inside = lum[(top + bot) // 2]
    below = lum[min(h - 1, bot + 3)]
    crop = os.path.join(out_dir, "strip-%s-40x40.ppm" % label)
    cy = (top + bot) // 2
    write_ppm(crop, w, h, nch, rows, (max(0, w // 2 - 20), max(0, cy - 20),
                                      min(w, w // 2 + 20), min(h, cy + 20)))

    d = dpi / 160.0
    print("STRIP lane=%s frame=%dx%d density=%.1f top=%dpx bottom=%dpx height=%dpx "
          "topDp=%.1f heightDp=%.1f lumaAbove=%.1f lumaInside=%.1f lumaBelow=%.1f peak=%.1f "
          "peakY=%d contrastUp=%.1f contrastDown=%.1f png=%s crop=%s"
          % (label, w, h, dpi, top, bot, bot - top + 1, top / d, (bot - top + 1) / d,
             above, inside, below, lum[peak], peak, inside - above, inside - below,
             png, crop), flush=True)
    return {"lane": label, "frame": [w, h], "density": dpi, "topPx": top, "bottomPx": bot,
            "heightPx": bot - top + 1, "topDp": round(top / d, 1),
            "heightDp": round((bot - top + 1) / d, 1),
            "lumaAbove": round(above, 1), "lumaInside": round(inside, 1),
            "lumaBelow": round(below, 1), "peak": round(lum[peak], 1), "peakY": peak,
            "png": png, "crop": crop}


if __name__ == "__main__":
    out_dir = sys.argv[1] if len(sys.argv) > 1 else "results"
    label = sys.argv[2] if len(sys.argv) > 2 else "lane"
    os.makedirs(out_dir, exist_ok=True)
    try:
        measure(out_dir, label)
    except Exception as e:
        print("STRIP-FAILED lane=%s %s" % (label, e), flush=True)
        sys.exit(1)
