RUN 51626841049  commit 42b59b17a695  gate fffa835f14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 42b59b17a695  apk md5 64c1fc66aa2837f56c8f746d0ef2a1f3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fffa835f14 (drive.py, paths.json, static_checks.py)

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=64c1fc66aa2837f56c8f746d0ef2a1f3 installed_md5=64c1fc66aa2837f56c8f746d0ef2a1f3 |
| C08 | icon_to_first_screen | FAIL | WRONG_TARGET in 26936 ms; scrolled 3; missing: طابور النهاردة; START lines: 3 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2394 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2161 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2377 ms |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['حجز جديد', 'روشتة', 'مصروف'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1488 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | found: /storage/emulated/0/Download/روشتة.pdf, 1 page(s), 595.00x841.00 pt (A4 is 595.28x841.89), page 1 rendered to a 155754 byte image with ink on it; saved as page1.jpg |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174); amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576)); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1305)); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message, and the emulator's fingerprint sensor reports no enrolled print(s) after enrolment was attempted, so a system prompt cannot be raised here. The biometric prompt has to be verified on his phone. Last steps: pin submit -> no button matched; screen changed: yes || 03_after_pin -> on screen: How it works | Pixel Imprint creates a unique model of your fingerprint to verify it’s you. To create this fingerprint model during setup, you will take  || enrolment stopped at its ceiling before the sensor stage. Screens and the full log: results/C12/enroll/ |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25903 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2193 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2071 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2169 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C12b biometric_prompt

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.2 |
| C08 | 59.9 |
| C09 | 42.1 |
| C10 | 24.5 |
| C11 | 22.2 |
| C17 | 10.9 |
| C19 | 25.5 |
| C19b | 81.0 |
| C20a | 85.3 |
| C20b | 2.2 |
| C20c | 4.6 |
| C20d | 18.5 |
| C20e | 18.3 |
| C20f | 18.5 |
| C20g | 52.6 |
| C20h | 70.1 |
| C12 | 143.2 |
| C12b | 11.9 |
| C12c | 22.6 |
| C12d | 17.4 |
| C08r2 | 48.0 |
| C09r2 | 45.3 |
| C10r2 | 23.2 |
| C11r2 | 21.2 |
| C14 | 0.3 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 872.8 |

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
