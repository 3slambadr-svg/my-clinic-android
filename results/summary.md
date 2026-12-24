Emulator evidence, not a real device.

commit 9b84126e5a88  apk md5 6c7aa0efe99ceea1bca565621de13ca6  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=6c7aa0efe99ceea1bca565621de13ca6 |
| C08 | icon_to_first_screen | PASS | OPENED in 3068 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2258 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2006 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2017 ms |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['الإعدادات', 'التنبيهات', 'سجل الأخطاء'] |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message. enrolment log: security entry: not found |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | no «دخول بالباسورد» control on the lock screen |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2087 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2023 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2015 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2035 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C17 PASS: C17
- C12 PASS: C12
- C12b NOT-TESTED: C12
- C12c PASS: C12
- C12d NOT-TESTED: C12
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 PASS: C11r2
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15
