Emulator evidence, not a real device.

commit c2a8936ddce9  apk md5 7efbbc8211d8bae37dda6617544b67fc  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64

**No Firebase dependency in this build** (no auth, no Firestore, no FCM): a green tap run here is a green UI run, not a shippable app.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=7efbbc8211d8bae37dda6617544b67fc |
| C08 | icon_to_first_screen | FAIL | CRASH in 4659 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | CRASH in 2256 ms |
| C10 | new_booking | FAIL | CRASH in 2456 ms; spec says اختار مريض موجود, screen says اسم المريض |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, tap not attempted |
| C17 | bottom_nav_matches_spec | FAIL | nav is []; spec asks for 5 tabs, missing: ['الرئيسية', 'الحجوزات', 'المرضى', 'التقارير', 'المزيد'] |
| C12 | lock_not_a_refusal | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen or in the drawer footer |
| C12b | biometric_prompt | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen or in the drawer footer |
| C08r2 | icon_to_first_screen (round 2) | FAIL | CRASH in 2457 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | FAIL | CRASH in 2216 ms |
| C10r2 | new_booking (round 2) | FAIL | CRASH in 2211 ms; spec says اختار مريض موجود, screen says اسم المريض |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, tap not attempted |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C15 | evidence_complete | FAIL | missing: C11/verdict.json, C11/shot_450ms.png, C11/shot_after.png, C17/shot_before.png, C17/shot_450ms.png, C17/shot_after.png, C11r2/verdict.json, C11r2/shot_450ms.png |

## Evidence

- C08 FAIL: C08
- C09 FAIL: C09
- C10 FAIL: C10
- C11 FAIL: C11
- C17 FAIL: C17
- C12 NOT-TESTED: C12
- C12b NOT-TESTED: C12
- C08r2 FAIL: C08r2
- C09r2 FAIL: C09r2
- C10r2 FAIL: C10r2
- C11r2 FAIL: C11r2
- C14 PASS: C14
- C15 FAIL: C15
