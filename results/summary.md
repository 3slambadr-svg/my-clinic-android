Emulator evidence, not a real device.

commit 28069a6d6caa  apk md5 00fc1b3f81647263a11e8f34a7f12b22  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=00fc1b3f81647263a11e8f34a7f12b22 |
| C08 | icon_to_first_screen | PASS | OPENED in 6627 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2604 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2279 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2241 ms |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['سجل الأخطاء'] |
| C19 | prescription_screen | FAIL | driver exception: too many values to unpack (expected 2, got 4) |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; amount field by test tag |
| C20b | dialog_closed | FAIL | the dialog was still open after «احفظ», so nothing can be said about the save |
| C20c | row_added_once | NOT-TESTED | stopped at dialog_closed: the dialog was still open after «احفظ», so nothing can be said about the save |
| C20d | balance_moved_by_amount | NOT-TESTED | stopped at dialog_closed: the dialog was still open after «احفظ», so nothing can be said about the save |
| C20e | row_reads_acked | NOT-TESTED | stopped at dialog_closed: the dialog was still open after «احفظ», so nothing can be said about the save |
| C20f | shows_in_accounts_today | NOT-TESTED | stopped at dialog_closed: the dialog was still open after «احفظ», so nothing can be said about the save |
| C20g | delete_restores_balance | NOT-TESTED | stopped at dialog_closed: the dialog was still open after «احفظ», so nothing can be said about the save |
| C20h | zero_amount_refused | NOT-TESTED | stopped at dialog_closed: the dialog was still open after «احفظ», so nothing can be said about the save |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message. Last steps: done -> not found | on screen: Face & Fingerprint Unlock | Navigate up | When you set up Face Unlock and Fingerprint Unlock, your phone will ask for your fingerprint when you wear  || fingerprint service: Dumping for sensorId: 0, provider: FingerprintProvider | Fps state: 0 | {"service":"FingerprintProvider\/default","prints":[{"id":0,"count":0,"accept":0,"rejec || enrolled prints: 0. Screens and the full log: results/C12/enroll/ |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2163 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2131 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2080 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2105 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C20a/verdict.json, C20b/verdict.json |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C17 PASS: C17
- C19 FAIL: C19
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
- C15 FAIL: C15
