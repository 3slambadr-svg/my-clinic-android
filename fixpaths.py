import json

p = 'gate/paths.json'
d = json.load(open(p, encoding='utf-8'))
m = d['money']
for k in ('separateActivity', 'timeoutMs', 'scrollToExpect'):
    m.pop(k, None)
c = [x for x in d['paths'] if x.get('id') == 'C24'][0]
c['scrollToExpect'] = 2
with open(p, 'w', encoding='utf-8') as f:
    f.write(json.dumps(d, ensure_ascii=False, indent=1) + '\n')
print('money keys tail:', list(m.keys())[-3:])
print('C24:', {k: c[k] for k in ('id', 'separateActivity', 'timeoutMs', 'scrollToExpect')})
