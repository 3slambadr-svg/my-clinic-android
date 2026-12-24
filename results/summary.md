# gate — 52499c779305738d2b2e49d4c4f511e4fd9c4af8

## gate-evidence-52499c779305738d2b2e49d4c4f511e4fd9c4af8-api30-flow
RUN 51661037896  commit 52499c779305  gate ac7e4906a4
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 52499c779305  apk md5 2ec7b2c676ae1034e97921e38079d9a6  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 ac7e4906a4 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2ec7b2c676ae1034e97921e38079d9a6 installed_md5=2ec7b2c676ae1034e97921e38079d9a6 |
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
| C06 | 2.7 |
| C17 | 32.9 |
| C19 | 34.4 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 70.4 |

## Evidence

- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-52499c779305738d2b2e49d4c4f511e4fd9c4af8-api34-flow
RUN 51661037896  commit 52499c779305  gate ac7e4906a4
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 52499c779305  apk md5 2ec7b2c676ae1034e97921e38079d9a6  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 ac7e4906a4 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2ec7b2c676ae1034e97921e38079d9a6 installed_md5=2ec7b2c676ae1034e97921e38079d9a6 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['حجز جديد', 'روشتة', 'مصروف'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1443 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | found: /storage/emulated/0/Download/روشتة.pdf, 1 page(s), 595.00x841.00 pt (A4 is 595.28x841.89), page 1 rendered to a 492172 byte image with ink on it; saved as page1.jpg |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 7.4 |
| C17 | 38.8 |
| C19 | 30.3 |
| C19b | 81.8 |
| C14 | 0.4 |
| C18 | 0.4 |
| C15 | 0.0 |
| total in the walk | 159.1 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-52499c779305738d2b2e49d4c4f511e4fd9c4af8-api34-paths
RUN 51661037896  commit 52499c779305  gate ac7e4906a4
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 52499c779305  apk md5 2ec7b2c676ae1034e97921e38079d9a6  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 ac7e4906a4 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2ec7b2c676ae1034e97921e38079d9a6 installed_md5=2ec7b2c676ae1034e97921e38079d9a6 |
| C08 | icon_to_first_screen | PASS | OPENED in 27320 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2028 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2117 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2032 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 27132 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2056 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1977 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1976 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.3 |
| C08 | 51.5 |
| C09 | 53.9 |
| C10 | 32.5 |
| C11 | 21.6 |
| C08r2 | 46.1 |
| C09r2 | 52.2 |
| C10r2 | 32.2 |
| C11r2 | 21.3 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 316.0 |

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
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 13 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
