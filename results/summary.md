RUN 51516420545  commit 5d29b61e83ec  gate 36635b2441
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 5d29b61e83ec  apk md5 4bb73642f5562e402c2ac8b8478e4690  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 36635b2441 (drive.py, paths.json, static_checks.py)

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=4bb73642f5562e402c2ac8b8478e4690 |
| C08 | icon_to_first_screen | PASS | OPENED in 3796 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2295 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2060 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2079 ms |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['سجل الأخطاء'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1488 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | NOT-TESTED | the prescription screen has no «طباعة» control |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; amount field by test tag |
| C20b | dialog_closed | FAIL | the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save |
| C20c | row_added_once | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save |
| C20d | balance_moved_by_amount | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save |
| C20e | row_reads_acked | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save |
| C20f | shows_in_accounts_today | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save |
| C20g | delete_restores_balance | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save |
| C20h | zero_amount_refused | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message, and the emulator's fingerprint sensor reports no enrolled print(s) after enrolment was attempted, so a system prompt cannot be raised here. The biometric prompt has to be verified on his phone. Last steps: pin submit -> no button matched; screen changed: yes || 03_after_pin -> on screen: How it works | Pixel Imprint creates a unique model of your fingerprint to verify it’s you. To create this fingerprint model during setup, you will take  || enrolment stopped at its 75 s ceiling before the sensor stage. Screens and the full log: results/C12/enroll/ |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2131 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2126 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2011 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2063 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.2 |
| C08 | 24.3 |
| C09 | 17.3 |
| C10 | 22.8 |
| C11 | 20.5 |
| C17 | 10.2 |
| C19 | 22.2 |
| C19b | 15.3 |
| C20a | 72.9 |
| C20b | 4.4 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C12 | 279.4 |
| C12b | 11.8 |
| C12c | 19.7 |
| C12d | 15.0 |
| C08r2 | 18.4 |
| C09r2 | 16.1 |
| C10r2 | 21.7 |
| C11r2 | 19.9 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 615.5 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C17 PASS: C17
- C19 PASS: C19
- C19b NOT-TESTED: C19
- C20a PASS: C20
- C20b FAIL: C20
- C20c NOT-TESTED: C20
- C20d NOT-TESTED: C20
- C20e NOT-TESTED: C20
- C20f NOT-TESTED: C20
- C20g NOT-TESTED: C20
- C20h NOT-TESTED: C20
- C12 PASS: C12
- C12b NOT-TESTED: C12
- C12c PASS: C12
- C12d PASS: C12
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 PASS: C11r2
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15
