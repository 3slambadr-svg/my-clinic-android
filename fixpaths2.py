p = 'gate/paths.json'
lines = open(p, encoding='utf-8').read().split('\n')

# 1. take the three lines out of the money block (they belong to the C24 screen)
i = [n for n, l in enumerate(lines) if l.strip() == '"scrollToExpect": 2'][0]
assert lines[i - 1].strip() == '"timeoutMs": 20000,'
assert lines[i - 2].strip() == '"separateActivity": false,'
del lines[i - 2:i + 1]

# 2. put scrollToExpect on the C24 settings screen, after its timeoutMs
c = [n for n, l in enumerate(lines) if l.strip().startswith('"id": "C24"')][0]
j = c
while lines[j].strip() != '"timeoutMs": 20000':
    j += 1
lines[j] = lines[j] + ','
lines.insert(j + 1, '      "scrollToExpect": 2')

open(p, 'w', encoding='utf-8').write('\n'.join(lines))
print('done')
