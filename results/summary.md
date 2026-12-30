# gate — 0c6d9e1003888ff6bb7455f2faa01a005f01d554

## gate-evidence-0c6d9e1003888ff6bb7455f2faa01a005f01d554-api29-flow
RUN 52645264650  commit 0c6d9e100388  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0c6d9e100388  apk md5 383d51a5723946112703f4173462ece4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=383d51a5723946112703f4173462ece4 installed_md5=383d51a5723946112703f4173462ece4 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['12:38\xa0ص', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
| C19 | prescription_screen | NOT-TESTED | could not reach the prescription list through المزيد → الروشتات: a step did not change the screen |
| C19b | prescription_prints_to_pdf | NOT-TESTED | the prescription screen was not reached, so printing could not start |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.3 |
| C17 | 41.6 |
| C19 | 34.5 |
| C19b | 0.0 |
| C14 | 0.3 |
| C18 | 0.6 |
| C31 | 623.3 |
| C15 | 0.0 |
| total in the walk | 705.6 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-0c6d9e1003888ff6bb7455f2faa01a005f01d554-api29-money
RUN 52645264650  commit 0c6d9e100388  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0c6d9e100388  apk md5 383d51a5723946112703f4173462ece4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=383d51a5723946112703f4173462ece4 installed_md5=383d51a5723946112703f4173462ece4 |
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
| C12e | lock_button_tap_unlocks_at_font_13 | NOT-TESTED | could not reach the locked state at font 1.3: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 7.4 |
| C20a | 74.4 |
| C20b | 1.0 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 32.5 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 346.9 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 55.5 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 638.4 |
| C15 | 0.0 |
| total in the walk | 1158.4 |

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
- C12e NOT-TESTED: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-0c6d9e1003888ff6bb7455f2faa01a005f01d554-api29-paths
RUN 52645264650  commit 0c6d9e100388  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0c6d9e100388  apk md5 383d51a5723946112703f4173462ece4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=383d51a5723946112703f4173462ece4 installed_md5=383d51a5723946112703f4173462ece4 |
| C08 | icon_to_first_screen | PASS | OPENED in 4371 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1194 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1663 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1162 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1154 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1166 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1441 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1148 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1161 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1149 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1160 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1164 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1136 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.1 |
| C08 | 19.5 |
| C09 | 22.2 |
| C10 | 26.8 |
| C11 | 39.6 |
| C22 | 21.3 |
| C23 | 24.5 |
| C24 | 24.4 |
| C25 | 24.8 |
| C08r2 | 13.6 |
| C09r2 | 21.3 |
| C10r2 | 25.7 |
| C11r2 | 38.9 |
| C22r2 | 21.2 |
| C23r2 | 24.4 |
| C24r2 | 24.5 |
| C25r2 | 24.9 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 614.8 |
| C15 | 0.0 |
| total in the walk | 1016.3 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 FAIL: C11
- C22 PASS: C22
- C23 PASS: C23
- C24 PASS: C24
- C25 PASS: C25
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 FAIL: C11r2
- C22r2 PASS: C22r2
- C23r2 PASS: C23r2
- C24r2 PASS: C24r2
- C25r2 PASS: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-0c6d9e1003888ff6bb7455f2faa01a005f01d554-api30-flow
RUN 52645264650  commit 0c6d9e100388  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0c6d9e100388  apk md5 383d51a5723946112703f4173462ece4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=383d51a5723946112703f4173462ece4 installed_md5=383d51a5723946112703f4173462ece4 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['12:48\xa0ص', 'كريم عبد الله'] |
| C19 | prescription_screen | NOT-TESTED | could not reach the prescription list through المزيد → الروشتات: a step did not change the screen |
| C19b | prescription_prints_to_pdf | NOT-TESTED | the prescription screen was not reached, so printing could not start |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C17 | 48.3 |
| C19 | 37.4 |
| C19b | 0.0 |
| C14 | 0.3 |
| C18 | 1.0 |
| C31 | 715.0 |
| C15 | 0.0 |
| total in the walk | 806.9 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-0c6d9e1003888ff6bb7455f2faa01a005f01d554-api30-money
RUN 52645264650  commit 0c6d9e100388  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0c6d9e100388  apk md5 383d51a5723946112703f4173462ece4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=383d51a5723946112703f4173462ece4 installed_md5=383d51a5723946112703f4173462ece4 |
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
| C12e | lock_button_tap_unlocks_at_font_13 | NOT-TESTED | could not reach the locked state at font 1.3: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.0 |
| C20a | 75.9 |
| C20b | 0.7 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 39.5 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 482.4 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 67.2 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 718.4 |
| C15 | 0.0 |
| total in the walk | 1391.4 |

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
- C12e NOT-TESTED: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-0c6d9e1003888ff6bb7455f2faa01a005f01d554-api30-paths
RUN 52645264650  commit 0c6d9e100388  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0c6d9e100388  apk md5 383d51a5723946112703f4173462ece4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=383d51a5723946112703f4173462ece4 installed_md5=383d51a5723946112703f4173462ece4 |
| C08 | icon_to_first_screen | PASS | OPENED in 1954 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1620 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1614 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1563 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1555 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1541 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1662 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1573 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1548 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1564 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1569 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1549 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1547 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.0 |
| C08 | 25.7 |
| C09 | 28.8 |
| C10 | 35.1 |
| C11 | 59.1 |
| C22 | 28.6 |
| C23 | 33.1 |
| C24 | 33.0 |
| C25 | 33.3 |
| C08r2 | 16.0 |
| C09r2 | 28.6 |
| C10r2 | 34.1 |
| C11r2 | 59.5 |
| C22r2 | 28.7 |
| C23r2 | 33.2 |
| C24r2 | 33.2 |
| C25r2 | 33.3 |
| C14 | 0.2 |
| C18 | 0.7 |
| C31 | 714.2 |
| C15 | 0.0 |
| total in the walk | 1262.4 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 FAIL: C11
- C22 PASS: C22
- C23 PASS: C23
- C24 PASS: C24
- C25 PASS: C25
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 FAIL: C11r2
- C22r2 PASS: C22r2
- C23r2 PASS: C23r2
- C24r2 PASS: C24r2
- C25r2 PASS: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-0c6d9e1003888ff6bb7455f2faa01a005f01d554-api34-flow
RUN 52645264650  commit 0c6d9e100388  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0c6d9e100388  apk md5 383d51a5723946112703f4173462ece4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=383d51a5723946112703f4173462ece4 installed_md5=383d51a5723946112703f4173462ece4 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['12:41\xa0ص', 'كريم عبد الله', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
| C19 | prescription_screen | NOT-TESTED | could not reach the prescription list through المزيد → الروشتات: a step did not change the screen |
| C19b | prescription_prints_to_pdf | NOT-TESTED | the prescription screen was not reached, so printing could not start |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C17 | 51.7 |
| C19 | 46.3 |
| C19b | 0.0 |
| C14 | 0.5 |
| C18 | 1.3 |
| C31 | 816.5 |
| C15 | 0.0 |
| total in the walk | 920.2 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-0c6d9e1003888ff6bb7455f2faa01a005f01d554-api34-money
RUN 52645264650  commit 0c6d9e100388  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0c6d9e100388  apk md5 383d51a5723946112703f4173462ece4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=383d51a5723946112703f4173462ece4 installed_md5=383d51a5723946112703f4173462ece4 |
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
| C12e | lock_button_tap_unlocks_at_font_13 | NOT-TESTED | could not reach the locked state at font 1.3: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.6 |
| C20a | 77.0 |
| C20b | 1.6 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 42.9 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 503.3 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 69.5 |
| C14 | 1.6 |
| C18 | 1.1 |
| C31 | 745.4 |
| C15 | 0.0 |
| total in the walk | 1446.0 |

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
- C12e NOT-TESTED: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-0c6d9e1003888ff6bb7455f2faa01a005f01d554-api34-paths
RUN 52645264650  commit 0c6d9e100388  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0c6d9e100388  apk md5 383d51a5723946112703f4173462ece4  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=383d51a5723946112703f4173462ece4 installed_md5=383d51a5723946112703f4173462ece4 |
| C08 | icon_to_first_screen | PASS | OPENED in 9292 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2821 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2560 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2093 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2031 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2207 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2086 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2115 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2072 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2119 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2065 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2003 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.2 |
| C08 | 32.4 |
| C09 | 46.1 |
| C10 | 48.1 |
| C11 | 58.7 |
| C22 | 37.2 |
| C23 | 42.8 |
| C24 | 41.8 |
| C25 | 42.9 |
| C08r2 | 21.6 |
| C09r2 | 37.3 |
| C10r2 | 45.7 |
| C11r2 | 57.5 |
| C22r2 | 37.1 |
| C23r2 | 42.2 |
| C24r2 | 41.3 |
| C25r2 | 42.7 |
| C14 | 0.4 |
| C18 | 1.3 |
| C31 | 818.4 |
| C15 | 0.0 |
| total in the walk | 1498.7 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 FAIL: C11
- C22 PASS: C22
- C23 PASS: C23
- C24 PASS: C24
- C25 PASS: C25
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 FAIL: C11r2
- C22r2 PASS: C22r2
- C23r2 PASS: C23r2
- C24r2 PASS: C24r2
- C25r2 PASS: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-0c6d9e1003888ff6bb7455f2faa01a005f01d554-real
RUN 52645264650  commit 0c6d9e100388  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 0c6d9e100388  apk md5 39b79d0a166efda9d839355b1f464a7a  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=39b79d0a166efda9d839355b1f464a7a installed_md5=39b79d0a166efda9d839355b1f464a7a |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6054 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.8 |
| C30a | 23.7 |
| C30b | 0.0 |
| C14 | 0.4 |
| C18 | 0.8 |
| C31 | 674.0 |
| C15 | 0.0 |
| total in the walk | 704.7 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 25 checks, 1 failed, 19 not tested (1 of them unmeasurable here: C31), 18 gaps
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 25 checks, 1 failed, 19 not tested (1 of them unmeasurable here: C31), 18 gaps
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 25 checks, 1 failed, 19 not tested (1 of them unmeasurable here: C31), 18 gaps
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
