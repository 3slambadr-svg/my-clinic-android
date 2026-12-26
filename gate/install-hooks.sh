#!/usr/bin/env bash
# Install the pre-push check in this clone. Run once per clone; the hook is not versioned, the
# script it calls is.
set -eu
repo="$(git rev-parse --show-toplevel)"
hook="$repo/.git/hooks/pre-push"
cat > "$hook" <<'HOOK'
#!/usr/bin/env bash
# Installed by gate/install-hooks.sh — refuses a harness-only push to lanes/** that would start
# a lane round without being asked for.
exec python3 "$(git rev-parse --show-toplevel)/gate/prepush.py"
HOOK
chmod +x "$hook"
echo "installed $hook"
