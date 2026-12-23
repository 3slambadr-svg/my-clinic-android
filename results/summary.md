Emulator evidence, not a real device.

commit 7a9d7041c2a2  apk md5 53478a7f1152b7b74bccd6e3243ac428  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64

**No Firebase dependency in this build** (no auth, no Firestore, no FCM): a green tap run here is a green UI run, not a shippable app.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=53478a7f1152b7b74bccd6e3243ac428 |
| C08 | icon_to_first_screen | PASS | OPENED in 2274 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2107 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2061 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1984 ms |
| C17 | bottom_nav_matches_spec | FAIL | nav is ['المزيد', 'سجل الأخطاء', 'التقارير', 'المرضى', 'التنبيهات', 'الحجوزات', 'الإعدادات', 'الرئيسية']; spec asks for 5 tabs, missing: [] |
| C12 | lock_not_a_refusal | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen or in the drawer footer |
| C12b | biometric_prompt | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen or in the drawer footer |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2039 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2020 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1982 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1996 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C14/shot_before.png, C14/shot_450ms.png, C14/shot_after.png, C18/shot_before.png, C18/shot_450ms.png, C18/shot_after.png |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C17 FAIL: C17
- C12 NOT-TESTED: C12
- C12b NOT-TESTED: C12
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 PASS: C11r2
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15
