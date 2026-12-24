RUN 51623214054  commit 65fd261763a6  gate fffa835f14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 65fd261763a6  apk md5 bee529d1fd0cd6746879bee380735079  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fffa835f14 (drive.py, paths.json, static_checks.py)

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bee529d1fd0cd6746879bee380735079 installed_md5=bee529d1fd0cd6746879bee380735079 |
| C08 | icon_to_first_screen | PASS | OPENED in 25745 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2407 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2264 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2185 ms |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['حجز جديد', 'روشتة', 'مصروف'] |
| C19 | prescription_screen | NOT-TESTED | the prescription list has no «فتح» action, so there is no record to open |
| C19b | prescription_prints_to_pdf | NOT-TESTED | no prescription record could be opened |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174); amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576)); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1305)); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message, and the emulator's fingerprint sensor reports no enrolled print(s) after enrolment was attempted, so a system prompt cannot be raised here. The biometric prompt has to be verified on his phone. Last steps: pin submit -> no button matched; screen changed: yes || 03_after_pin -> on screen: Set up Pixel Imprint | Use your fingerprint to unlock your device or verify it’s you, like when you sign in to apps or approve a purchase | How it works  || enrolment stopped at its ceiling before the sensor stage. Screens and the full log: results/C12/enroll/ |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 26388 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2189 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2130 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2215 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C12b biometric_prompt

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.1 |
| C08 | 54.3 |
| C09 | 53.8 |
| C10 | 25.7 |
| C11 | 22.4 |
| C17 | 11.2 |
| C19 | 33.5 |
| C19b | 0.0 |
| C20a | 89.1 |
| C20b | 2.3 |
| C20c | 5.5 |
| C20d | 19.1 |
| C20e | 18.9 |
| C20f | 19.0 |
| C20g | 54.2 |
| C20h | 73.0 |
| C12 | 146.2 |
| C12b | 12.0 |
| C12c | 23.1 |
| C12d | 18.5 |
| C08r2 | 49.6 |
| C09r2 | 17.1 |
| C10r2 | 23.8 |
| C11r2 | 21.6 |
| C14 | 0.3 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 799.6 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
- C20h PASS: C20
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
