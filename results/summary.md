# gate — 0f41412921be2d86f5968f024dc584ecc48d1eb9

## gate-evidence-0f41412921be2d86f5968f024dc584ecc48d1eb9-api30-flow
RUN 51658301846  commit 0f41412921be  gate 007dc0874d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0f41412921be  apk md5 183ec8145524da5b680a46a50fe8449a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 007dc0874d (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=183ec8145524da5b680a46a50fe8449a installed_md5=183ec8145524da5b680a46a50fe8449a |
| C17 | bottom_nav_matches_spec | FAIL | nav ['طابور النهاردة (2)', 'كل الحجوزات']; missing from the spec's 5 tabs: ['الرئيسية', 'الحجوزات', 'المرضى', 'التقارير', 'المزيد']; also in the bottom band, not a tab: ['طابور النهاردة (2)', 'كل الحجوزات'] |
| C19 | prescription_screen | NOT-TESTED | could not reach the prescription list: «الروشتات» is not on screen after scrolling |
| C19b | prescription_prints_to_pdf | NOT-TESTED | the prescription screen was not reached, so printing could not start |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.8 |
| C17 | 31.7 |
| C19 | 34.7 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 71.6 |

## Evidence

- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-0f41412921be2d86f5968f024dc584ecc48d1eb9-api30-money
RUN 51658301846  commit 0f41412921be  gate 007dc0874d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0f41412921be  apk md5 183ec8145524da5b680a46a50fe8449a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 007dc0874d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=183ec8145524da5b680a46a50fe8449a installed_md5=183ec8145524da5b680a46a50fe8449a |
| C20a | save_tap_pressed | FAIL | the balance line on «أحمد محمود» could not be read, so the money path cannot be measured |
| C20b | dialog_closed | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20c | row_added_once | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20d | balance_moved_by_amount | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20e | row_reads_acked | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20f | shows_in_accounts_today | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20g | delete_restores_balance | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20h | zero_amount_refused | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C12 | lock_holds_without_password | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C12b | biometric_prompt | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C12c | wrong_password_stays_locked | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C20/verdict.json, C20/shot_before.png, C20/shot_450ms.png, C20/shot_after.png |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.0 |
| C20a | 40.9 |
| C20b | 0.0 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C12 | 152.0 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 196.3 |

## Evidence

- C20a FAIL: C20
- C20b NOT-TESTED: C20
- C20c NOT-TESTED: C20
- C20d NOT-TESTED: C20
- C20e NOT-TESTED: C20
- C20f NOT-TESTED: C20
- C20g NOT-TESTED: C20
- C20h NOT-TESTED: C20
- C12 NOT-TESTED: C12
- C12b NOT-TESTED: C12
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15

## gate-evidence-0f41412921be2d86f5968f024dc584ecc48d1eb9-api30-paths
RUN 51658301846  commit 0f41412921be  gate 007dc0874d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0f41412921be  apk md5 183ec8145524da5b680a46a50fe8449a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 007dc0874d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=183ec8145524da5b680a46a50fe8449a installed_md5=183ec8145524da5b680a46a50fe8449a |
| C08 | icon_to_first_screen | PASS | OPENED in 1907 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | NO_CLICKABLE_ANCESTOR: «أحمد محمود» at [823,1940][997,1992] has no clickable ancestor |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1618 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 20148 ms; missing: أسبوع, شهر |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1644 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | NO_CLICKABLE_ANCESTOR: «أحمد محمود» at [823,1843][997,1895] has no clickable ancestor |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1556 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 20155 ms; missing: أسبوع, شهر |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C09/verdict.json, C09/shot_450ms.png, C09/shot_after.png, C09r2/verdict.json, C09r2/shot_450ms.png, C09r2/shot_after.png |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.8 |
| C08 | 29.7 |
| C09 | 14.9 |
| C10 | 38.1 |
| C11 | 51.2 |
| C08r2 | 15.9 |
| C09r2 | 14.1 |
| C10r2 | 37.9 |
| C11r2 | 51.0 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 259.0 |

## Evidence

- C08 PASS: C08
- C09 FAIL: C09
- C10 PASS: C10
- C11 FAIL: C11
- C08r2 PASS: C08r2
- C09r2 FAIL: C09r2
- C10r2 PASS: C10r2
- C11r2 FAIL: C11r2
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15

## gate-evidence-0f41412921be2d86f5968f024dc584ecc48d1eb9-api34-flow
RUN 51658301846  commit 0f41412921be  gate 007dc0874d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0f41412921be  apk md5 183ec8145524da5b680a46a50fe8449a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 007dc0874d (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=183ec8145524da5b680a46a50fe8449a installed_md5=183ec8145524da5b680a46a50fe8449a |
| C17 | bottom_nav_matches_spec | FAIL | nav []; missing from the spec's 5 tabs: ['الرئيسية', 'الحجوزات', 'المرضى', 'التقارير', 'المزيد'] |
| C19 | prescription_screen | NOT-TESTED | could not reach the prescription list: «المزيد» is not on screen after scrolling |
| C19b | prescription_prints_to_pdf | NOT-TESTED | the prescription screen was not reached, so printing could not start |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.5 |
| C17 | 43.3 |
| C19 | 60.9 |
| C19b | 0.0 |
| C14 | 0.3 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 108.3 |

## Evidence

- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-0f41412921be2d86f5968f024dc584ecc48d1eb9-api34-money
RUN 51658301846  commit 0f41412921be  gate 007dc0874d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0f41412921be  apk md5 183ec8145524da5b680a46a50fe8449a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 007dc0874d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=183ec8145524da5b680a46a50fe8449a installed_md5=183ec8145524da5b680a46a50fe8449a |
| C20a | save_tap_pressed | FAIL | the balance line on «أحمد محمود» could not be read, so the money path cannot be measured |
| C20b | dialog_closed | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20c | row_added_once | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20d | balance_moved_by_amount | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20e | row_reads_acked | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20f | shows_in_accounts_today | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20g | delete_restores_balance | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20h | zero_amount_refused | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message, and the emulator's fingerprint sensor reports no enrolled print(s) after enrolment was attempted, so a system prompt cannot be raised here. The biometric prompt has to be verified on his phone. Last steps: intro 0 -> not found || no sensor screen after the intro and the PIN step: not touching blind. On screen: Pixel Launcher isn't responding | Close app | Wait || 04_no_sensor -> on screen: Pixel Launcher isn't responding | Close app | Wait. Screens and the full log: results/C12/enroll/ |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C20/verdict.json, C20/shot_before.png, C20/shot_450ms.png, C20/shot_after.png |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C12b biometric_prompt

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.4 |
| C20a | 69.8 |
| C20b | 0.0 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C12 | 123.2 |
| C12b | 11.6 |
| C12c | 22.6 |
| C12d | 16.7 |
| C14 | 0.5 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 247.0 |

## Evidence

- C20a FAIL: C20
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
- C12d PASS: C12
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15

## gate-evidence-0f41412921be2d86f5968f024dc584ecc48d1eb9-api34-paths
RUN 51658301846  commit 0f41412921be  gate 007dc0874d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0f41412921be  apk md5 183ec8145524da5b680a46a50fe8449a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 007dc0874d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=183ec8145524da5b680a46a50fe8449a installed_md5=183ec8145524da5b680a46a50fe8449a |
| C08 | icon_to_first_screen | PASS | OPENED in 27549 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2185 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2093 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25888 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2156 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2107 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2105 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.6 |
| C08 | 54.5 |
| C09 | 49.2 |
| C10 | 22.8 |
| C11 | 21.0 |
| C08r2 | 48.0 |
| C09r2 | 43.8 |
| C10r2 | 22.7 |
| C11r2 | 20.7 |
| C14 | 0.3 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 286.8 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 PASS: C11r2
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## the gate line from every lane
::notice::gate: 8 checks, 1 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 17 checks, 2 failed, 11 not tested (0 of them unmeasurable here: none), 11 gaps
::notice::gate: 13 checks, 5 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 1 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 17 checks, 2 failed, 8 not tested (1 of them unmeasurable here: C12b), 7 gaps
::notice::gate: 13 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
