#!/usr/bin/env python3
"""Which certificate signed this APK, and is it the one Google is registered against?

The doctor's Drive client is an Android OAuth client: Google matches it by the
package name **and** the signing certificate. If either changes, `authorize()`
answers DEVELOPER_ERROR (10) and the app cannot reach Drive — the backup card
still says "Drive is not connected" and it reads like an app bug.

    python3 gate/signing_fingerprint.py /downloads/clinic-2026-12-29-58936871.apk
    python3 gate/signing_fingerprint.py APK --expect .github/signing-pin.txt

Exit codes: 0 = printed (and matched the pin when one was given), 2 = the
certificate is not the pinned one, 3 = the APK carries no v2 signature.

This is the same read `S28` does inside `gate/static_checks.py`; it is separate
because the console step needs the number on its own, before a build exists in
CI, and because the value is pasted by a person into Google.
"""
import hashlib
import struct
import sys
import zipfile

V2_ID = 0x7109871A


def cert_der(path):
    """DER of the first certificate in the APK Signature Scheme v2 block."""
    with open(path, "rb") as f:
        data = f.read()
    with zipfile.ZipFile(path) as z:
        cd = z.start_dir
    if data[cd - 16:cd] != b"APK Sig Block 42":
        raise ValueError("no APK Signing Block before the central directory: not v2-signed")
    size = struct.unpack("<Q", data[cd - 24:cd - 16])[0]
    pos, end = cd - 8 - size + 8, cd - 24
    block = None
    while pos + 12 <= end:
        ln = struct.unpack("<Q", data[pos:pos + 8])[0]
        if struct.unpack("<I", data[pos + 8:pos + 12])[0] == V2_ID:
            block = data[pos + 12:pos + 8 + ln]
            break
        pos += 8 + ln
    if block is None:
        raise ValueError("the APK carries no v2 signature block")

    def lp(buf, off):
        n = struct.unpack("<I", buf[off:off + 4])[0]
        return buf[off + 4:off + 4 + n], off + 4 + n

    signers, _ = lp(block, 0)
    signer, _ = lp(signers, 0)
    signed, _ = lp(signer, 0)
    _, off = lp(signed, 0)                # digests
    certs, _ = lp(signed, off)
    cert, _ = lp(certs, 0)
    return cert


def colon(digest):
    return ":".join("%02X" % b for b in digest)


def main(argv):
    apk = None
    expect = None
    i = 0
    while i < len(argv):
        if argv[i] == "--expect" and i + 1 < len(argv):
            expect = argv[i + 1]
            i += 2
            continue
        apk = argv[i]
        i += 1
    if not apk:
        print(__doc__.strip().splitlines()[0])
        print("usage: gate/signing_fingerprint.py APK [--expect .github/signing-pin.txt]")
        return 3
    try:
        der = cert_der(apk)
    except Exception as e:
        print("FAIL  %s: %s" % (apk, e))
        return 3

    sha1 = colon(hashlib.sha1(der).digest())
    sha256 = colon(hashlib.sha256(der).digest())
    print("APK      %s" % apk)
    print("SHA-1    %s" % sha1)      # the value the Android OAuth client asks for
    print("SHA-256  %s" % sha256)

    if expect:
        want = None
        with open(expect, encoding="utf-8") as f:
            for line in f:
                if line.strip().upper().startswith("SHA256:"):
                    want = line.split(":", 1)[1].strip().replace(":", "").lower()
        if not want:
            print("FAIL  %s has no SHA256: line, so nothing was compared" % expect)
            return 2
        got = sha256.replace(":", "").lower()
        if got != want:
            print("FAIL  this APK is signed by %s and the pin says %s" % (got, want))
            print("      a build signed by another key cannot reach the doctor's Drive client")
            return 2
        print("OK    it is the certificate in %s" % expect)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
