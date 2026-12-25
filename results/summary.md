# gate — 2423bc76108e04b55a7307192cd9310ef255eb69

## gate-evidence-2423bc76108e04b55a7307192cd9310ef255eb69-api29-flow
RUN 51698141959  commit 2423bc76108e  gate 511b0f33ce
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 2423bc76108e  apk md5 c8a0944070ca7d072c260bba774007f4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 511b0f33ce (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=c8a0944070ca7d072c260bba774007f4 installed_md5=c8a0944070ca7d072c260bba774007f4 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1447 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | found: /storage/emulated/0/Download/روشتة.pdf, 1 page(s), 595.00x841.00 pt (A4 is 595.28x841.89), page 1 rendered to a 493318 byte image with ink on it; saved as page1.jpg |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.1 |
| C17 | 29.7 |
| C19 | 21.4 |
| C19b | 80.4 |
| C14 | 0.3 |
| C18 | 0.9 |
| C15 | 0.6 |
| total in the walk | 139.4 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-2423bc76108e04b55a7307192cd9310ef255eb69-api29-paths
RUN 51698141959  commit 2423bc76108e  gate 511b0f33ce
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 2423bc76108e  apk md5 c8a0944070ca7d072c260bba774007f4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 511b0f33ce (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=c8a0944070ca7d072c260bba774007f4 installed_md5=c8a0944070ca7d072c260bba774007f4 |
| C08 | icon_to_first_screen | PASS | OPENED in 5647 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1490 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1299 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1273 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1251 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1259 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1240 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1240 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1793 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1250 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1254 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1260 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1244 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1247 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1224 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1225 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.8 |
| C08 | 30.9 |
| C09 | 24.0 |
| C10 | 34.0 |
| C11 | 16.1 |
| C22 | 21.4 |
| C23 | 21.4 |
| C24 | 25.4 |
| C25 | 21.6 |
| C08r2 | 14.9 |
| C09r2 | 17.5 |
| C10r2 | 21.8 |
| C11r2 | 15.0 |
| C22r2 | 21.4 |
| C23r2 | 21.2 |
| C24r2 | 25.5 |
| C25r2 | 21.4 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 361.7 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C22 PASS: C22
- C23 PASS: C23
- C24 PASS: C24
- C25 PASS: C25
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 PASS: C11r2
- C22r2 PASS: C22r2
- C23r2 PASS: C23r2
- C24r2 PASS: C24r2
- C25r2 PASS: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-2423bc76108e04b55a7307192cd9310ef255eb69-api30-flow
RUN 51698141959  commit 2423bc76108e  gate 511b0f33ce
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 2423bc76108e  apk md5 c8a0944070ca7d072c260bba774007f4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 511b0f33ce (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=c8a0944070ca7d072c260bba774007f4 installed_md5=c8a0944070ca7d072c260bba774007f4 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['طابور النهاردة (2)', 'كل الحجوزات'] |
| C19 | prescription_screen | NOT-TESTED | could not reach the prescription list: «الروشتات» is not on screen after scrolling |
| C19b | prescription_prints_to_pdf | NOT-TESTED | the prescription screen was not reached, so printing could not start |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 1.8 |
| C17 | 30.8 |
| C19 | 34.5 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 68.1 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-2423bc76108e04b55a7307192cd9310ef255eb69-api30-money
RUN 51698141959  commit 2423bc76108e  gate 511b0f33ce
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 2423bc76108e  apk md5 c8a0944070ca7d072c260bba774007f4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 511b0f33ce (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=c8a0944070ca7d072c260bba774007f4 installed_md5=c8a0944070ca7d072c260bba774007f4 |
| C20a | save_tap_pressed | FAIL | the balance line on «أحمد محمود» could not be read, so the money path cannot be measured |
| C20b | dialog_closed | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20c | row_added_once | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20d | balance_moved_by_amount | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20e | row_reads_acked | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20f | shows_in_accounts_today | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20g | delete_restores_balance | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20h | zero_amount_refused | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C21a | visit_form_opened | NOT-TESTED | the patients screen could not be reached |
| C21b | services_selected | NOT-TESTED | the patients screen could not be reached |
| C21c | discount_typed | NOT-TESTED | the patients screen could not be reached |
| C21d | visit_saved | NOT-TESTED | the patients screen could not be reached |
| C21e | visit_lines_on_the_visits_tab | NOT-TESTED | the patients screen could not be reached |
| C21f | statement_row_and_net | NOT-TESTED | the patients screen could not be reached |
| C12 | lock_holds_without_password | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C12b | biometric_prompt | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C12c | wrong_password_stays_locked | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.5 |
| C20a | 47.9 |
| C20b | 0.6 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 21.0 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 155.7 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.6 |
| C15 | 0.4 |
| total in the walk | 229.9 |

## Evidence

- C20a FAIL: C20
- C20b NOT-TESTED: C20
- C20c NOT-TESTED: C20
- C20d NOT-TESTED: C20
- C20e NOT-TESTED: C20
- C20f NOT-TESTED: C20
- C20g NOT-TESTED: C20
- C20h NOT-TESTED: C20
- C21a NOT-TESTED: C21
- C21b NOT-TESTED: C21
- C21c NOT-TESTED: C21
- C21d NOT-TESTED: C21
- C21e NOT-TESTED: C21
- C21f NOT-TESTED: C21
- C12 NOT-TESTED: C12
- C12b NOT-TESTED: C12
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-2423bc76108e04b55a7307192cd9310ef255eb69-api34-flow
RUN 51698141959  commit 2423bc76108e  gate 511b0f33ce
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 2423bc76108e  apk md5 c8a0944070ca7d072c260bba774007f4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 511b0f33ce (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=c8a0944070ca7d072c260bba774007f4 installed_md5=c8a0944070ca7d072c260bba774007f4 |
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
| C06 | 4.0 |
| C17 | 1045.5 |
| C19 | 1342.9 |
| C19b | 0.0 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.6 |
| total in the walk | 2394.1 |

## Evidence

- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 1 failed, 17 not tested (0 of them unmeasurable here: none), 17 gaps
::notice::gate: 8 checks, 1 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
