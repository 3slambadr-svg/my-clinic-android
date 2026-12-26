#!/usr/bin/env python3
"""Refuse a push that would start a lane round nobody asked for.

Pushing to `lanes/**` runs `.github/workflows/lanes.yml`, which builds an APK and boots one
emulator per lane. That is the point of the branch — but a commit that only touches the harness
(`gate/`, `docs/`, `results/`) does not need a round: it changes how the walk is driven, not what
is being walked. The `ci:` prefix is the switch that skips the lane jobs, and on 26/12 it was
remembered for a docs commit and forgotten for the commit that mattered, which started a
nine-lane round at 16:57 while the head was frozen for other work.

So the rule is a check instead of a habit:

  a commit that touches nothing under app/ must start with `ci:` before it may go to lanes/**,
  or it must go to a branch that triggers no workflow at all (harness/**, docs/**, tool/**).

`app/` is the test: if the app changed, a round is the thing you want, and the push is allowed
with any message. If only the harness changed, the round would measure the same app tree with a
different instrument — useful once, on purpose, never by accident.

Used two ways:

  * as `.git/hooks/pre-push`, which `gate/install-hooks.sh` installs;
  * by the gate self-test, which is the only part of this harness that can tell you the harness
    is wrong.

The git side reads the pre-push protocol on stdin: `<local ref> <local sha> <remote ref> <remote sha>`
one line per ref, with `0000…` for a ref that does not exist yet.
"""
import os
import subprocess
import sys

# refs whose push runs a workflow with emulators behind it
ROUND_REFS = ("refs/heads/lanes/",)
# a commit touching any of these is a round worth running
APP_PATHS = ("app/",)
# a message starting with this skips the lane jobs (the plan job is gated on it)
SKIP_PREFIX = "ci:"


def changed_files(sha, repo="."):
    """Every path the commit changed, or None when the commit cannot be read."""
    try:
        out = subprocess.run(["git", "-C", repo, "diff-tree", "--no-commit-id", "--name-only",
                              "-r", "--root", sha],
                             capture_output=True, text=True, check=True).stdout
    except Exception:
        return None
    return [l for l in out.splitlines() if l.strip()]


def message_of(sha, repo="."):
    try:
        return subprocess.run(["git", "-C", repo, "log", "-1", "--format=%s", sha],
                              capture_output=True, text=True, check=True).stdout.strip()
    except Exception:
        return ""


def verdict(files, message, remote_ref):
    """(allowed, reason). Pure, so the self-test can pin it without a repository."""
    if not any(remote_ref.startswith(r) for r in ROUND_REFS):
        return True, "not a ref that starts a round"
    if files is None:
        return True, "the commit could not be read; not refusing a push on a failed read"
    if any(f.startswith(APP_PATHS) for f in files):
        return True, "the app changed, so a round is the thing this push is for"
    if message.lower().startswith(SKIP_PREFIX):
        return True, "harness-only commit, and the message starts with %r" % SKIP_PREFIX
    return False, ("this commit changes no file under app/ (%d file(s): %s) and its message does "
                   "not start with %r, so pushing it to %s would start a lane round that measures "
                   "the same app tree with a different instrument. Prefix the message with %r, or "
                   "push it to harness/** which triggers nothing."
                   % (len(files), ", ".join(files[:6]), SKIP_PREFIX, remote_ref, SKIP_PREFIX))


def main(argv=None, stdin=None):
    stdin = stdin or sys.stdin
    repo = os.environ.get("PREPUSH_REPO", ".")
    bad = []
    for line in stdin:
        parts = line.split()
        if len(parts) != 4:
            continue
        _local_ref, local_sha, remote_ref, _remote_sha = parts
        if set(local_sha) == {"0"}:
            continue                      # a delete: nothing to run
        ok, why = verdict(changed_files(local_sha, repo), message_of(local_sha, repo), remote_ref)
        if not ok:
            bad.append(why)
    if bad:
        for why in bad:
            print("pre-push refused: " + why, file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
