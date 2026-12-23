Emulator evidence, not a real device.

commit 327d4513166f  apk md5 777e38b10448de4d07452d67a7a54fee  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=777e38b10448de4d07452d67a7a54fee |
| C08 | icon_to_first_screen | PASS | OPENED in 4186 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2601 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2344 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2235 ms |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['الإعدادات', 'التنبيهات', 'سجل الأخطاء'] |
| C12b | biometric_prompt_and_fingerprint | NOT-TESTED | ENV_FAIL: no fingerprint enrolled on the emulator, so the system prompt never appeared. The app showed its documented «مفيش بصمة متسجلة على الموبايل» message instead. |
| C12 | lock_not_a_refusal | FAIL | step 3 broke: the lock engaged and did not refuse, but after unlocking the app is not on «المرضى» (first texts: My clinic | التطبيق مقفول | هيفتح على: المرضى | افتح بالبصمة | مفيش بصمة متسجلة على الموبايل — سجّلها من إعدادات الجهاز، أو ادخل بالباسورد | دخول بالباسورد) |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2211 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2089 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2061 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2069 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C12/shot_before.png, C12/shot_450ms.png, C12/shot_after.png |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C17 PASS: C17
- C12b NOT-TESTED: C12
- C12 FAIL: C12
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 PASS: C11r2
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15
