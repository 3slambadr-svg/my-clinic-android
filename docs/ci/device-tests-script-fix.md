# ليه الـ script بتاع المحاكي بيتقطع: سطرين مش متساويين في المسافات

## الأعراض

`device-tests` بيفشل بعد ٦ ثواني من تشغيل المحاكي، قبل أي gradle، وبمخرجات:

```
/usr/bin/sh: 1: Syntax error: end of file unexpected (expecting "fi")
##[error]The process '/usr/bin/sh' failed with exit code 2
```

ومفيش أي أرتيفاكت (`No files were found with the provided path: results/layout/`)،
يعني الرن ده ماقاسش ولا حاجة. الرقم الأحمر بتاعه مش نتيجة اختبار.

## السبب

`script: >-` هو block scalar مطوي: بيلزق السطور في سطر واحد **بشرط** إن كل
السطور بنفس المسافة البادئة. أي سطر بمسافة زيادة بيتحول لسطر جديد حقيقي في
القيمة النهائية.

الستة سطور بتوع فحص القتل (`KILL-MEASURED-NOTHING` و`SURVIVED-FORCE-STOP`) في
`35501de` متزحزحين ١٤ مسافة بدل ١٢. النتيجة:

| الـ sha | طول السكربت | عدد السطور | اللي حصل |
| --- | --- | --- | --- |
| `8216b0ba` (#247) | 3432 حرف | **0** | اتشغّل كامل، وطلع XML |
| `1ff2557` (#254) | 4276 حرف | 6 | اتشغّل أول سطر (2627 حرف) وبعدين وقع |
| `35501de` (#256) | 3991 حرف | 6 | اتشغّل أول سطر (2342 حرف) وبعدين وقع |

والدليل إن ده هو السبب بالظبط: أول 2342 حرف من سكربت `35501de`، لو اتشغّلوا لوحدهم:

```
$ dash -n first-line.sh
first-line.sh: 1: Syntax error: end of file unexpected (expecting "fi")
```

نفس الرسالة، ونفس الطول اللي ظهر في اللوج (`[command]/usr/bin/sh -c ...` وقف
عند 2342 حرف).

`1ff2557` كان فيه سبب تاني فوق ده: تعليقات `#` جوّه السكربت المطوي، وأول `#`
بيعلّق باقي السطر. `35501de` شالها، وده صح، لكنه مالمسش المسافات — ففضل يقع
بنفس الشكل.

## الإصلاح الأدنى

في `.github/workflows/device-tests.yml`، السطور الستة دي لازم ترجع ١٢ مسافة
زي الباقي (في `35501de`: 154، 155، 156، 158، 159، 160):

```yaml
            if [ "$q_pid_before_rc" -ne 0 ] || [ ! -s results/queued/pid-before-kill.txt ]; then
            echo "KILL-MEASURED-NOTHING: the app process was not running when the kill ran, so 'the queue survived' proves nothing" | tee results/queued/kill-not-measured.txt;
            q_fail=1;
            fi;
            if [ "$q_pid_rc" -eq 0 ]; then
            echo "SURVIVED-FORCE-STOP: the process is still alive after am force-stop" | tee results/queued/kill-not-measured.txt;
            q_fail=1;
            fi;
```

## الإصلاح اللي بيمنع تكراره

سكربت بأربع آلاف حرف جوّه `with:` سطر واحد هش: أي مسافة غلط بتمسح الرن كله،
والرن بيفضل يبان أحمر كأنه نتيجة. الشكل الصح هو اللي الريبو بيعمله أصلاً في
`gate/biometric-enroll.sh`:

```yaml
          script: >-
            bash scripts/ci-lane.sh
```

والسكربت نفسه يبقى ملف في الريبو: بيتقرا، بيتشغّل محلياً، وأي تعديل عليه
بيبان في الديف مش في سطر مدفون في YAML.
