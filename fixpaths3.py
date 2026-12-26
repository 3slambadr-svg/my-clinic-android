p = 'gate/paths.json'
lines = open(p, encoding='utf-8').read().split('\n')
# the array that used to be followed by more keys now ends the object: drop the dangling comma
for n, l in enumerate(lines):
    if l == '    ],' and n + 1 < len(lines) and lines[n + 1] == '  },':
        lines[n] = '    ]'
        break
open(p, 'w', encoding='utf-8').write('\n'.join(lines))
import json
d = json.load(open(p, encoding='utf-8'))
c = [x for x in d['paths'] if x.get('id') == 'C24'][0]
print('C24:', {k: c.get(k) for k in ('id', 'timeoutMs', 'scrollToExpect')})
print('money scrollToExpect:', 'scrollToExpect' in d['money'])
