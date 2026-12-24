RUN 51616817540  commit 375d3053c5de  gate a6fa3b954f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 375d3053c5de  apk md5 addb2c782791221e3c79adcda9201991  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 a6fa3b954f (drive.py, paths.json, static_checks.py)

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=addb2c782791221e3c79adcda9201991 installed_md5=addb2c782791221e3c79adcda9201991 |
| C08 | icon_to_first_screen | PASS | OPENED in 3906 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 3081 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2134 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2125 ms |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['200 ج.م', '2 مرضى في المتابعة · بتتحسب في المديونيات أول ما تتشال متابعتهم'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1488 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | found: /storage/emulated/0/Download/روشتة.pdf, 1 page(s), 595.00x841.00 pt (A4 is 595.28x841.89), page 1 rendered to a 155754 byte image with ink on it; saved as page1.jpg |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174); amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576)); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1305)); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | «مدفوعات النهاردة» on الحسابات lists أحمد محمود with 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message, and the emulator's fingerprint sensor reports no enrolled print(s) after enrolment was attempted, so a system prompt cannot be raised here. The biometric prompt has to be verified on his phone. Last steps: pin submit -> no button matched; screen changed: yes || 03_after_pin -> on screen: Set up Pixel Imprint | Use your fingerprint to unlock your device or verify it’s you, like when you sign in to apps or approve a purchase | How it works  || enrolment stopped at its ceiling before the sensor stage. Screens and the full log: results/C12/enroll/ |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2106 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2154 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2024 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2050 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C12b biometric_prompt

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C08 | 25.7 |
| C09 | 19.5 |
| C10 | 24.4 |
| C11 | 21.4 |
| C17 | 10.4 |
| C19 | 24.5 |
| C19b | 78.0 |
| C20a | 80.4 |
| C20b | 2.1 |
| C20c | 4.4 |
| C20d | 18.1 |
| C20e | 17.9 |
| C20f | 18.1 |
| C20g | 51.6 |
| C20h | 67.4 |
| C12 | 145.5 |
| C12b | 11.6 |
| C12c | 21.0 |
| C12d | 16.0 |
| C08r2 | 18.6 |
| C09r2 | 16.1 |
| C10r2 | 22.3 |
| C11r2 | 20.3 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 739.6 |

## Evidence

- C08 PASS: C08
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

driver exit 
