RUN 51573405262  commit 8ce9ad73dbac  gate 4ed31f112e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8ce9ad73dbac  apk md5 1c4636754c344cace5cc441b823b06d0  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 4ed31f112e (drive.py, paths.json, static_checks.py)

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1c4636754c344cace5cc441b823b06d0 |
| C08 | icon_to_first_screen | PASS | OPENED in 4165 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2502 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2301 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2090 ms |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | NOT-TESTED | no image node carries «ورقة الروشتة», so the paper itself cannot be observed on this screen. texts: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | طابور النهاردة: 2 |
| C19b | prescription_prints_to_pdf | NOT-TESTED | the print stage could not confirm it was still on the screen C19 judged: the paper node is gone and «طباعة» is missing in the dump.  On screen now: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | طابور النهاردة: 2 | • كريم عبد الله | • هدى فتحي. top activity: topResumedActivity=ActivityRecord{715fe3c u0 com.drbadr.myclinic.demo/com.drbadr |
| C20a | save_tap_pressed | NOT-TESTED | the balance of «أحمد محمود» could not be read on screen, so the money path cannot be measured |
| C20b | dialog_closed | NOT-TESTED | the balance of «أحمد محمود» could not be read on screen, so the money path cannot be measured |
| C20c | row_added_once | NOT-TESTED | the balance of «أحمد محمود» could not be read on screen, so the money path cannot be measured |
| C20d | balance_moved_by_amount | NOT-TESTED | the balance of «أحمد محمود» could not be read on screen, so the money path cannot be measured |
| C20e | row_reads_acked | NOT-TESTED | the balance of «أحمد محمود» could not be read on screen, so the money path cannot be measured |
| C20f | shows_in_accounts_today | NOT-TESTED | the balance of «أحمد محمود» could not be read on screen, so the money path cannot be measured |
| C20g | delete_restores_balance | NOT-TESTED | the balance of «أحمد محمود» could not be read on screen, so the money path cannot be measured |
| C20h | zero_amount_refused | NOT-TESTED | the balance of «أحمد محمود» could not be read on screen, so the money path cannot be measured |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message, and the emulator's fingerprint sensor reports no enrolled print(s) after enrolment was attempted, so a system prompt cannot be raised here. The biometric prompt has to be verified on his phone. Last steps: pin submit -> no button matched; screen changed: yes || 03_after_pin -> on screen: Set up Pixel Imprint | Use your fingerprint to unlock your device or verify it’s you, like when you sign in to apps or approve a purchase | How it works  || enrolment stopped at its ceiling before the sensor stage. Screens and the full log: results/C12/enroll/ |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: wrong-0000 by |
| C12d | right_password_opens_tapped_screen | FAIL | the right password did not unlock the app. texts: القائمة | د. محمود | test1234 by | 🌙 | تحديث | التنبيهات |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2084 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2049 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2068 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2038 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C12b biometric_prompt

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.4 |
| C08 | 26.9 |
| C09 | 19.6 |
| C10 | 25.0 |
| C11 | 22.7 |
| C17 | 10.2 |
| C19 | 27.9 |
| C19b | 17.1 |
| C20a | 12.5 |
| C20b | 0.0 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C12 | 144.5 |
| C12b | 11.6 |
| C12c | 27.2 |
| C12d | 29.4 |
| C08r2 | 19.7 |
| C09r2 | 16.0 |
| C10r2 | 22.1 |
| C11r2 | 20.3 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 456.5 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C20a NOT-TESTED: C20
- C20b NOT-TESTED: C20
- C20c NOT-TESTED: C20
- C20d NOT-TESTED: C20
- C20e NOT-TESTED: C20
- C20f NOT-TESTED: C20
- C20g NOT-TESTED: C20
- C20h NOT-TESTED: C20
- C12 PASS: C12
- C12b NOT-TESTED: C12
- C12c PASS: C12
- C12d FAIL: C12
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 PASS: C11r2
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15
