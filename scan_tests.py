import subprocess

files = subprocess.run(
    ["git", "ls-tree", "-r", "--name-only", "4ce49b6", "app/src/androidTest"],
    capture_output=True, text=True, cwd="/tmp/work").stdout.split()
needles = ["\u0641\u0648\u062f\u0627\u0641\u0648\u0646", "rows", "C20", "scrollTo", "scroll"]
for f in files:
    src = subprocess.run(["git", "show", "4ce49b6:" + f],
                         capture_output=True, text=True, cwd="/tmp/work").stdout
    hits = [(i + 1, l.strip()) for i, l in enumerate(src.split("\n"))
            if needles[0] in l or "C20" in l or "rowsBefore" in l or "rows_after" in l]
    if hits:
        print("==", f)
        for n, l in hits[:12]:
            print("  %d: %s" % (n, l[:160]))
