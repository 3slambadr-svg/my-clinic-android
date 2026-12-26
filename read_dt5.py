import re

for j, lane in (("160450472734", "api34-small"), ("160450472981", "api34-bigfont"), ("160450473133", "api34-pixel5")):
    p = "/tmp/dt5_%s.txt" % j
    log = open(p, encoding="utf-8", errors="replace").read().split("\n")
    fails = {}
    for i, line in enumerate(log):
        m = re.search(r"myclinic\.([A-Za-z.]+) > ([a-zA-Z_]+)\[", line)
        if m and "FAILED" in line:
            k = m.group(1) + "." + m.group(2)
            for k2 in range(i + 1, min(i + 6, len(log))):
                t = re.sub(r"^\S+Z\s*", "", log[k2]).strip()
                if t and not t.startswith("emulator-"):
                    fails[k] = t[:130]
                    break
    print("====", lane, len(fails), "failures")
    for k in sorted(fails):
        print("  ", k, "::", fails[k])
    skip = [l for l in log if "skipped" in l and "Tests" in l]
    if skip:
        print("   tally:", re.sub(r"^\S+Z\s*", "", skip[-1]).strip())
