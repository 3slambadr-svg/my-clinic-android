RUN 51609595251  commit c71b09cd76d9  gate a6fa3b954f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit c71b09cd76d9  apk md5 34e0cbc6f9b8338cdb1905cf68353565  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 a6fa3b954f (drive.py, paths.json, static_checks.py)

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=34e0cbc6f9b8338cdb1905cf68353565 installed_md5=34e0cbc6f9b8338cdb1905cf68353565 |
| C08 | icon_to_first_screen | FAIL | REFUSED_ACTIVITY in 27162 ms; missing: طابور النهاردة; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2036 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1993 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2025 ms |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['حجز جديد', 'روشتة', 'مصروف'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1488 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | found: /storage/emulated/0/Download/روشتة.pdf, 1 page(s), 595.00x841.00 pt (A4 is 595.28x841.89), page 1 rendered to a 155754 byte image with ink on it; saved as page1.jpg |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174); amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576)); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1305)); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 200.0, moved 0.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | «مدفوعات النهاردة» on الحسابات lists أحمد محمود with 50 |
| C20g | delete_restores_balance | FAIL | after delete: balance 200.0 (was 200.0), rows 0 -> 0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message, and the emulator's fingerprint sensor reports no enrolled print(s) after enrolment was attempted, so a system prompt cannot be raised here. The biometric prompt has to be verified on his phone. Last steps: pin submit -> no button matched; screen changed: yes || 03_after_pin -> on screen: Set up Pixel Imprint | Use your fingerprint to unlock your device or verify it’s you, like when you sign in to apps or approve a purchase | How it works  || enrolment stopped at its ceiling before the sensor stage. Screens and the full log: results/C12/enroll/ |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C08r2 | icon_to_first_screen (round 2) | FAIL | REFUSED_ACTIVITY in 27073 ms; missing: طابور النهاردة; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1995 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1986 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1993 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C12b biometric_prompt

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.9 |
| C08 | 47.9 |
| C09 | 57.1 |
| C10 | 57.4 |
| C11 | 50.2 |
| C17 | 45.3 |
| C19 | 64.4 |
| C19b | 77.3 |
| C20a | 150.2 |
| C20b | 2.0 |
| C20c | 4.2 |
| C20d | 53.1 |
| C20e | 52.9 |
| C20f | 53.1 |
| C20g | 120.8 |
| C20h | 100.4 |
| C12 | 152.8 |
| C12b | 11.2 |
| C12c | 20.1 |
| C12d | 15.7 |
| C08r2 | 43.2 |
| C09r2 | 56.2 |
| C10r2 | 56.9 |
| C11r2 | 50.1 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 1345.8 |

## Evidence

- C08 FAIL: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g FAIL: C20
- C20h PASS: C20
- C12 PASS: C12
- C12b NOT-TESTED: C12
- C12c PASS: C12
- C12d PASS: C12
- C08r2 FAIL: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 PASS: C11r2
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15
