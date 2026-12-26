p = 'app/src/androidTest/java/com/drbadr/myclinic/stress/RapidInputTest.kt'
s = open('/tmp/work/' + p, encoding='utf-8').read()
old = '''rule.onAllNodes(hasText("حفظ الحجز") and hasClickAction()).onFirst()
            .performScrollTo()
            .performTouchInput {'''
new = '''rule.onAllNodes(hasText("حفظ الحجز") and hasClickAction()).onFirst()
            .performTouchInput {'''
n = s.count(old)
s = s.replace(old, new)
open('/tmp/work/' + p, 'w', encoding='utf-8').write(s)
print('booking save taps without performScrollTo:', n)
print('performScrollTo left:', s.count('.performScrollTo()'))
