#!/usr/bin/env python3
"""Turn a lanes request into a GitHub Actions matrix: one job per (lane, group).

Reads LANES and CHECKS from the environment (they come from the workflow inputs,
empty on a push) and prints GitHub-output lines. Nothing here boots anything.

  LANES   "all" (default) or a comma list of names from gate/lanes.json
  CHECKS  "all" (default)   the whole walk on every lane
          "split"           one job per screen group, so screens run in parallel
          "home,money"      any comma list of group names or check ids
"""
import json
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
CAT = json.load(open(os.path.join(HERE, "lanes.json"), encoding="utf-8"))
GROUPS = CAT["groups"]


def fail(msg):
    print("::error::" + msg)
    sys.exit(1)


def main():
    lanes_in = (os.environ.get("LANES") or "all").strip()
    checks_in = (os.environ.get("CHECKS") or "all").strip()
    names = [l["name"] for l in CAT["lanes"]]

    if lanes_in in ("", "all"):
        lanes = list(CAT["lanes"])
    else:
        want = [n.strip() for n in lanes_in.split(",") if n.strip()]
        unknown = [n for n in want if n not in names]
        if unknown:
            fail("unknown lane(s): %s. Known lanes: %s" % (", ".join(unknown), ", ".join(names)))
        lanes = [l for l in CAT["lanes"] if l["name"] in want]

    if checks_in in ("", "all"):
        groups = ["all"]
    elif checks_in == "split":
        groups = [g for g in ("home", "prescription", "money", "lock") if g in GROUPS]
    else:
        groups = [g.strip() for g in checks_in.split(",") if g.strip()]
        bad = [g for g in groups if g not in GROUPS and not g.upper().startswith("C")]
        if bad:
            fail("unknown check group(s): %s. Known groups: %s (or check ids like C19)"
                 % (", ".join(bad), ", ".join(GROUPS)))

    include = []
    for l in lanes:
        for g in groups:
            entry = dict(l)
            entry["group"] = g
            # what lane.py gets in TRACE_ONLY: a group is expanded to its ids so
            # lane.py never has to re-read the catalogue to know what to run
            entry["checks"] = ",".join(GROUPS.get(g, [])) if g in GROUPS else g
            include.append(entry)

    label = "%d lane(s) x %s" % (len(lanes), "+".join(groups))
    print("count=%d" % len(include))
    print("label=%s" % label)
    print("matrix<<LANES_MATRIX")
    print(json.dumps({"include": include}))
    print("LANES_MATRIX")
    print("plan: %s -> %d job(s)" % (label, len(include)), file=sys.stderr)


if __name__ == "__main__":
    main()
