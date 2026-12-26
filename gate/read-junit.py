#!/usr/bin/env python3
"""يقرا XML بتاع الفحص المتصل ويطبع حكم لكل تست باسم الفصل بتاعه.

السبب: قراية الملف بـ regex على `<testcase name="X".*?</testcase>` بتخلط
النتايج، لأن العنصر اللي بيعدّي من غير جسم بيكون `<testcase ... />` مقفول
على نفسه، فالـ regex بيكمّل لحد `</testcase>` بتاع التست اللي بعده وبياخد
فشل حد تاني. ده حصل فعلاً على device-tests#258.

الاستخدام: python3 gate/read-junit.py <file.xml> [--failures]
"""
import sys
import xml.etree.ElementTree as ET

def verdict(case):
    if case.find('failure') is not None or case.find('error') is not None:
        return 'FAIL'
    if case.find('skipped') is not None:
        return 'SKIP'
    return 'PASS'

def main(argv):
    if not argv:
        print(__doc__)
        return 2
    path = argv[0]
    only_fail = '--failures' in argv
    root = ET.parse(path).getroot()
    cases = root.findall('.//testcase')
    counts = {'PASS': 0, 'FAIL': 0, 'SKIP': 0}
    rows = []
    for c in cases:
        v = verdict(c)
        counts[v] += 1
        cls = c.get('classname') or '?'
        name = c.get('name') or '?'
        body = ''
        f = c.find('failure')
        if f is None:
            f = c.find('error')
        if f is not None and f.text:
            body = f.text.strip().split('\n')[0][:160]
        rows.append((v, cls, name, body))
    print('file: %s' % path)
    print('tests=%d pass=%d fail=%d skip=%d' % (len(cases), counts['PASS'], counts['FAIL'], counts['SKIP']))
    for v, cls, name, body in rows:
        if only_fail and v != 'FAIL':
            continue
        print('%s  %s.%s' % (v, cls, name))
        if body:
            print('      %s' % body)
    return 0

if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
