#!/usr/bin/env python3
"""Turn a lanes request into a GitHub Actions matrix: one job per (lane, group).

Reads LANES and CHECKS from the environment (they come from the workflow inputs,
empty on a push) and prints GitHub-output lines. Nothing here boots anything.

  LANES   "auto" (default) picks by the policy in gate/lanes.json: one lane on a branch,
          three on the head. "all" is every lane, or a comma list of names.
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


def request():
    """What this branch asked for, when nobody passed inputs.

    Dispatching a workflow needs a token with Actions write; pushing does not. So a branch
    can carry lanes-request.json at the repo root and the push trigger will honour it.
    Workflow inputs always win over the file.
    """
    # A branch's request file is a branch-level ask. It must not shrink the head's run: the
    # head is where a ship decision is read from, and it gets its three lanes whatever a
    # feature branch happened to leave at the root.
    head = (CAT.get("policy") or {}).get("head_ref") or ""
    if head and (os.environ.get("GITHUB_REF_NAME") or "") == head:
        return {}
    for p in ("lanes-request.json", "gate/lanes-request.json"):
        if os.path.exists(p):
            try:
                return json.load(open(p, encoding="utf-8"))
            except Exception as e:
                print("::warning::%s is not valid JSON (%s); ignoring it" % (p, e))
                return {}
    return {}


def fail(msg):
    print("::error::" + msg)
    sys.exit(1)


def main():
    req = request()
    lanes_in = (os.environ.get("LANES") or "").strip() or str(req.get("lanes") or "auto").strip()
    checks_in = (os.environ.get("CHECKS") or "").strip() or str(req.get("checks") or "all").strip()
    if req:
        print("plan: request file lanes=%r checks=%r" % (lanes_in, checks_in), file=sys.stderr)
    names = [l["name"] for l in CAT["lanes"]]

    if lanes_in in ("", "auto"):
        # Capacity policy, from the catalogue: a lane is one runner for up to an hour, and six
        # lanes on every branch run is what put the screenshots forty minutes behind. A branch
        # gets one small device; the head gets three, because the head is the tree a ship
        # decision is read from and the small device at font 1.3 is the configuration that
        # found the bar covering «دخول».
        policy = CAT.get("policy") or {}
        ref = os.environ.get("GITHUB_REF_NAME") or ""
        head = policy.get("head_ref") or ""
        names = policy.get("head_lanes" if (head and ref == head) else "branch_lanes") or []
        lanes = [l for l in CAT["lanes"] if l["name"] in names]
        if not lanes:
            lanes = [l for l in CAT["lanes"] if l["name"] == "api34-small"] or list(CAT["lanes"])[:1]
        print("plan: ref %r -> %d lane(s) by policy" % (ref, len(lanes)), file=sys.stderr)
    elif lanes_in == "all":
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

    # A reserved proof job: the proof-of-the-hour checks on one lane, on its own runner, so a
    # twenty-minute walk can never sit in front of the answer someone is waiting for. Asked for
    # with "proof" in the request file (or the workflow input), as a check list.
    proof = (os.environ.get("PROOF") or "").strip() or str(req.get("proof") or "").strip()
    if proof:
        pl = str(req.get("proof_lane") or "api34-small").strip()
        entry = next((dict(l) for l in CAT["lanes"] if l["name"] == pl), None)
        if entry is None:
            fail("proof lane %r is not in gate/lanes.json" % pl)
        entry["group"] = "proof"
        entry["checks"] = proof
        include.append(entry)

    label = "%d lane(s) x %s%s" % (len(lanes), "+".join(groups), " + proof" if proof else "")
    print("count=%d" % len(include))
    print("label=%s" % label)
    print("matrix<<LANES_MATRIX")
    print(json.dumps({"include": include}))
    print("LANES_MATRIX")
    print("plan: %s -> %d job(s)" % (label, len(include)), file=sys.stderr)


if __name__ == "__main__":
    main()
