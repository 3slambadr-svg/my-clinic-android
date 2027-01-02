#!/usr/bin/env python3
"""**كل إثبات مطلوب لازم يكون موجود وأخضر، وإلا الرن أحمر.**

المشكلة اللي الملف ده موجود عشانها: فحص اتشال من الـmatrix (أو خطوة اتخطّت)، والرن
طلع أخضر وهو مابيقيسش حاجة. الأخضر من غير إثبات أسوأ من الأحمر: بيقول «متقاس»
وهو مش متقاس.

الاستخدام:
    python3 gate/proofs_check.py --dir all-artifacts --required gate/required.json --sha "$GITHUB_SHA"

كل إثبات = `receipts/<id>.json` فيه:
    {"id": "...", "verdict": "pass"|"fail", "sha": "...", "run": "...", "detail": "..."}
"""
import argparse
import json
import os
import sys


def load_required(path):
    with open(path, encoding="utf-8") as f:
        data = json.load(f)
    proofs = data.get("proofs") or []
    ids = []
    for p in proofs:
        if not isinstance(p, dict) or not p.get("id"):
            sys.exit(f"required.json: إثبات من غير id: {p!r}")
        ids.append(p["id"])
    if not ids:
        sys.exit("required.json: مفيش ولا إثبات مطلوب — الملف ده مش بيحمي حاجة")
    return ids


def find_receipts(root):
    out = {}
    for dirpath, _dirnames, filenames in os.walk(root):
        if os.path.basename(dirpath) != "receipts":
            continue
        for name in filenames:
            if not name.endswith(".json"):
                continue
            full = os.path.join(dirpath, name)
            try:
                with open(full, encoding="utf-8") as f:
                    body = json.load(f)
            except Exception as e:  # noqa: BLE001 — إثبات مكسور = إثبات مش موجود
                out[name[: -len(".json")]] = {"_broken": str(e)}
                continue
            rid = body.get("id") or name[: -len(".json")]
            out[rid] = body
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--dir", required=True, help="جذر الأرتيفاكتات المنزّلة")
    ap.add_argument("--required", default="gate/required.json")
    ap.add_argument("--sha", default="")
    args = ap.parse_args()

    required = load_required(args.required)
    found = find_receipts(args.dir)

    print(f"proofs: required={len(required)} receipts_found={len(found)}")
    missing, failed, stale = [], [], []
    for rid in required:
        body = found.get(rid)
        if body is None:
            missing.append(rid)
            print(f"  MISSING  {rid}")
            continue
        if "_broken" in body:
            failed.append((rid, "receipt مكسور: " + body["_broken"]))
            print(f"  BROKEN   {rid}")
            continue
        verdict = str(body.get("verdict", "")).lower()
        if verdict != "pass":
            failed.append((rid, body.get("detail") or f"verdict={verdict or '<none>'}"))
            print(f"  NOT-PASS {rid}  {body.get('detail', '')}")
            continue
        if args.sha and body.get("sha") and body["sha"] != args.sha:
            stale.append((rid, body["sha"]))
            print(f"  STALE    {rid}  sha={body['sha']} != {args.sha}")
            continue
        print(f"  OK       {rid}  {body.get('detail', '')}")

    # إثباتات زيادة: مش خطأ، بس بنقولها عشان مايتبقاش فيه إثبات بيدور على مين يقراه.
    extra = sorted(set(found) - set(required))
    if extra:
        print("  (إثباتات مش مطلوبة: " + ", ".join(extra) + ")")

    if missing or failed or stale:
        print()
        if missing:
            print("ناقص: " + ", ".join(missing))
        for rid, why in failed:
            print(f"مش أخضر: {rid} — {why}")
        for rid, sha in stale:
            print(f"sha قديم: {rid} — {sha}")
        print("الحكم: FAIL — إثبات مطلوب مش موجود أو مش أخضر. ده مش «متقاس».")
        return 1
    print("الحكم: PASS — كل إثبات مطلوب موجود وأخضر على نفس الـsha.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
