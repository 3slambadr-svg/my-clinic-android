import re

log = open('/tmp/dt_160429147204.txt', encoding='utf-8', errors='replace').read().split('\n')
cur = None
out = {}
for i, line in enumerate(log):
    m = re.search(r'myclinic\.([A-Za-z.]+) > ([a-zA-Z_]+)\[', line)
    if m and 'FAILED' in line:
        cur = m.group(1) + '.' + m.group(2)
        out.setdefault(cur, [])
        # collect the next few non-timestamp lines as the reason
        for j in range(i + 1, min(i + 6, len(log))):
            t = re.sub(r'^\S+Z\s*', '', log[j]).strip()
            if t and not t.startswith('emulator-'):
                out[cur].append(t)
                break
for k in sorted(out):
    reason = out[k][0] if out[k] else '?'
    print(k, '::', reason[:150])
