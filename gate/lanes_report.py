#!/usr/bin/env python3
"""Collect every lane.json from a directory of downloaded artifacts into one table.

Usage: python3 gate/lanes_report.py artifacts > report.md
A lane that never wrote lane.json is still listed, as NO VERDICT, with its
artifact directory named: a missing result is a result.
"""
import glob
import json
import os
import sys


def load(root):
    rows = []
    seen = set()
    for p in sorted(glob.glob(os.path.join(root, "**", "lane.json"), recursive=True)):
        rel = os.path.relpath(p, root).split(os.sep)[0]
        try:
            d = json.load(open(p, encoding="utf-8"))
        except Exception as e:
            d = {"lane": rel, "verdict": "NO VERDICT", "error": str(e)}
        d["_artifact"] = rel
        seen.add(rel)
        rows.append(d)
    for d in sorted(os.listdir(root)) if os.path.isdir(root) else []:
        full = os.path.join(root, d)
        if os.path.isdir(full) and d not in seen:
            rows.append({"lane": d, "verdict": "NO VERDICT", "_artifact": d,
                         "failed": [], "not_tested": [],
                         "error": "no lane.json: the lane died before it judged anything"})
    return rows


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else "artifacts"
    rows = load(root)
    out = []
    out.append("## Lanes")
    out.append("")
    if not rows:
        out.append("No lane reported anything. Every lane died before writing a verdict.")
        print("\n".join(out))
        return
    green = [r for r in rows if r.get("verdict") == "PASS"]
    # A lane whose device never became usable measured nothing. It is not a red against the
    # app and it is not a lane with no verdict: it is its own number, so a reader can see how
    # much of the night the emulator ate instead of the app.
    env = [r for r in rows if r.get("device_never_usable")]
    red = [r for r in rows if r.get("verdict") == "FAIL" and not r.get("device_never_usable")]
    lost = [r for r in rows if r.get("verdict") not in ("PASS", "FAIL")
            and not r.get("device_never_usable")]
    out.append("%d lane job(s): **%d green, %d red, %d the device never became usable, "
               "%d with no verdict**." % (len(rows), len(green), len(red), len(env), len(lost)))
    out.append("")
    out.append("| lane | group | Android | screen | locale | font | checks | pass | fail | not tested | verdict | seconds |")
    out.append("|---|---|---|---|---|---|---|---|---|---|---|---|")
    for r in sorted(rows, key=lambda r: (str(r.get("lane")), str(r.get("group")))):
        c = r.get("counts") or {}
        st = r.get("setup") or {}
        screen = (st.get("size") or "").replace("Physical size: ", "") + " " + (st.get("density") or "").replace("Physical density: ", "")
        out.append("| %s | %s | %s | %s | %s | %s | %s | %s | %s | %s | %s | %s |" % (
            r.get("lane", "?"), r.get("group", ""),
            ("%s (%s)" % (r.get("api", ""), st.get("release", ""))).strip(),
            screen.strip() or r.get("profile", ""),
            r.get("locale", ""), r.get("font_scale", ""),
            len(r.get("checks_run") or []) or r.get("checks_requested", ""),
            c.get("PASS", 0), c.get("FAIL", 0), c.get("NOT-TESTED", 0),
            ("NOT-TESTED (device)" if r.get("device_never_usable")
             else r.get("verdict", "NO VERDICT")), r.get("seconds", "")))
    out.append("")
    for r in sorted(rows, key=lambda r: (str(r.get("lane")), str(r.get("group")))):
        if r.get("device_never_usable"):
            why = (r.get("env_blocked") or [{}])[0].get("detail", "")
            out.append("- **%s / %s measured nothing**: the device never became usable — %s"
                       % (r.get("lane"), r.get("group") or "", str(why)[:300]))
    for r in sorted(rows, key=lambda r: (str(r.get("lane")), str(r.get("group")))):
        if r.get("failed") or r.get("error"):
            reds = r.get("reds") or {}
            # The id alone costs a reader an artifact download to learn what failed. When the
            # lane kept the red's own words, they go in the row.
            said = "; ".join("%s: %s" % (k, str(v)[:200]) for k, v in reds.items())
            out.append("- **%s / %s failed**: %s%s%s" % (
                r.get("lane"), r.get("group") or "",
                ", ".join(r.get("failed") or []),
                (" — " + r["error"]) if r.get("error") else "",
                (" — " + said) if said else ""))
    for r in sorted(rows, key=lambda r: (str(r.get("lane")), str(r.get("group")))):
        if r.get("not_tested"):
            out.append("- %s / %s not tested (not a pass): %s"
                       % (r.get("lane"), r.get("group") or "", ", ".join(r["not_tested"])))
    out.append("")
    out.append("Screenshots and the full summary.md for each lane are in its artifact: `%s`."
               % (sorted({r.get("_artifact", "") for r in rows})[0] + "/…" if rows else "none"))
    print("\n".join(out))


if __name__ == "__main__":
    main()
