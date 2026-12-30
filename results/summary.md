# gate — 84df36010bcd6ec781c7a7799ff27883a50eb78c

## gate-evidence-84df36010bcd6ec781c7a7799ff27883a50eb78c-api29-flow
RUN 52631051350  commit 84df36010bcd  gate 6a6a00156d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 84df36010bcd  apk md5 9e605004973249a5126ba24acb7e6da0  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 6a6a00156d (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=9e605004973249a5126ba24acb7e6da0 installed_md5=9e605004973249a5126ba24acb7e6da0 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['11:46\xa0م', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 3.0 |
| C17 | 29.0 |
| C19 | 28.8 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 615.3 |
| C15 | 0.0 |
| total in the walk | 676.9 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-84df36010bcd6ec781c7a7799ff27883a50eb78c-api29-money
RUN 52631051350  commit 84df36010bcd  gate 6a6a00156d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 84df36010bcd  apk md5 9e605004973249a5126ba24acb7e6da0  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 6a6a00156d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=9e605004973249a5126ba24acb7e6da0 installed_md5=9e605004973249a5126ba24acb7e6da0 |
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
| C06 | 5.2 |
| C20a | 66.9 |
| C20b | 1.3 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 31.9 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 321.6 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 52.9 |
| C14 | 1.4 |
| C18 | 0.6 |
| C31 | 635.2 |
| C15 | 0.0 |
| total in the walk | 1117.0 |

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

## gate-evidence-84df36010bcd6ec781c7a7799ff27883a50eb78c-api29-paths
RUN 52631051350  commit 84df36010bcd  gate 6a6a00156d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 84df36010bcd  apk md5 9e605004973249a5126ba24acb7e6da0  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 6a6a00156d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=9e605004973249a5126ba24acb7e6da0 installed_md5=9e605004973249a5126ba24acb7e6da0 |
| C08 | icon_to_first_screen | PASS | OPENED in 5708 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1334 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2428 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1188 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1188 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1186 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1195 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2097 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1216 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1304 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1215 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1196 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1188 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.1 |
| C08 | 24.7 |
| C09 | 27.3 |
| C10 | 29.2 |
| C11 | 41.4 |
| C22 | 22.0 |
| C23 | 25.3 |
| C24 | 25.5 |
| C25 | 25.9 |
| C08r2 | 14.5 |
| C09r2 | 22.2 |
| C10r2 | 26.6 |
| C11r2 | 40.4 |
| C22r2 | 22.1 |
| C23r2 | 25.6 |
| C24r2 | 25.1 |
| C25r2 | 25.9 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 628.5 |
| C15 | 0.0 |
| total in the walk | 1055.1 |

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

## gate-evidence-84df36010bcd6ec781c7a7799ff27883a50eb78c-api30-flow
RUN 52631051350  commit 84df36010bcd  gate 6a6a00156d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 84df36010bcd  apk md5 9e605004973249a5126ba24acb7e6da0  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 6a6a00156d (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=9e605004973249a5126ba24acb7e6da0 installed_md5=9e605004973249a5126ba24acb7e6da0 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['11:58\xa0م', 'كريم عبد الله'] |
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
| C06 | 6.3 |
| C17 | 46.5 |
| C19 | 37.5 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.8 |
| C31 | 713.1 |
| C15 | 0.0 |
| total in the walk | 804.4 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-84df36010bcd6ec781c7a7799ff27883a50eb78c-api30-money
RUN 52631051350  commit 84df36010bcd  gate 6a6a00156d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 84df36010bcd  apk md5 9e605004973249a5126ba24acb7e6da0  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 6a6a00156d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=9e605004973249a5126ba24acb7e6da0 installed_md5=9e605004973249a5126ba24acb7e6da0 |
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
| C06 | 6.4 |
| C20a | 80.0 |
| C20b | 0.9 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 41.9 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 448.4 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 71.2 |
| C14 | 1.6 |
| C18 | 0.9 |
| C31 | 752.1 |
| C15 | 0.0 |
| total in the walk | 1403.4 |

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

## gate-evidence-84df36010bcd6ec781c7a7799ff27883a50eb78c-api30-paths
RUN 52631051350  commit 84df36010bcd  gate 6a6a00156d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 84df36010bcd  apk md5 9e605004973249a5126ba24acb7e6da0  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 6a6a00156d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=9e605004973249a5126ba24acb7e6da0 installed_md5=9e605004973249a5126ba24acb7e6da0 |
| C08 | icon_to_first_screen | PASS | OPENED in 1589 ms; START lines: 3 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1576 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1548 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1560 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1580 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1559 ms |
| C25 | booking_row_actions | FAIL | «كريم عبد الله» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1699 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1571 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1584 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1569 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1552 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1548 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 1.7 |
| C08 | 38.6 |
| C09 | 28.7 |
| C10 | 35.4 |
| C11 | 59.9 |
| C22 | 28.7 |
| C23 | 33.2 |
| C24 | 33.2 |
| C25 | 56.2 |
| C08r2 | 16.6 |
| C09r2 | 33.4 |
| C10r2 | 34.2 |
| C11r2 | 60.1 |
| C22r2 | 28.7 |
| C23r2 | 33.2 |
| C24r2 | 33.3 |
| C25r2 | 33.4 |
| C14 | 0.2 |
| C18 | 0.7 |
| C31 | 713.5 |
| C15 | 0.0 |
| total in the walk | 1302.9 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 FAIL: C11
- C22 PASS: C22
- C23 PASS: C23
- C24 PASS: C24
- C25 FAIL: C25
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

## gate-evidence-84df36010bcd6ec781c7a7799ff27883a50eb78c-api34-flow
RUN 52631051350  commit 84df36010bcd  gate 6a6a00156d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 84df36010bcd  apk md5 9e605004973249a5126ba24acb7e6da0  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 6a6a00156d (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=9e605004973249a5126ba24acb7e6da0 installed_md5=9e605004973249a5126ba24acb7e6da0 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['11:41\xa0م', 'كريم عبد الله', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 4.0 |
| C17 | 48.1 |
| C19 | 42.1 |
| C19b | 0.0 |
| C14 | 0.4 |
| C18 | 1.1 |
| C31 | 808.7 |
| C15 | 0.0 |
| total in the walk | 904.4 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-84df36010bcd6ec781c7a7799ff27883a50eb78c-api34-money
# gate — d0ee6719aa335a2c20cf03bae248071213f9b6e1

no lane produced an artifact

## gate-evidence-84df36010bcd6ec781c7a7799ff27883a50eb78c-api34-paths
RUN 52631051350  commit 84df36010bcd  gate 6a6a00156d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 84df36010bcd  apk md5 9e605004973249a5126ba24acb7e6da0  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 6a6a00156d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=9e605004973249a5126ba24acb7e6da0 installed_md5=9e605004973249a5126ba24acb7e6da0 |
| C08 | icon_to_first_screen | PASS | OPENED in 9446 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2083 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2770 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2059 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2068 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2033 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2002 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2088 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2086 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2095 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2052 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2047 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2031 ms |
| C25r2 | booking_row_actions | FAIL | «كريم عبد الله» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.6 |
| C08 | 29.7 |
| C09 | 41.4 |
| C10 | 46.5 |
| C11 | 57.5 |
| C22 | 36.6 |
| C23 | 41.3 |
| C24 | 40.9 |
| C25 | 42.0 |
| C08r2 | 20.6 |
| C09r2 | 36.6 |
| C10r2 | 44.5 |
| C11r2 | 56.7 |
| C22r2 | 36.2 |
| C23r2 | 41.1 |
| C24r2 | 40.7 |
| C25r2 | 63.4 |
| C14 | 1.2 |
| C18 | 1.3 |
| C31 | 814.7 |
| C15 | 0.0 |
| total in the walk | 1495.5 |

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
- C25r2 FAIL: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-84df36010bcd6ec781c7a7799ff27883a50eb78c-real
RUN 52631051350  commit 84df36010bcd  gate 6a6a00156d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 84df36010bcd  apk md5 8bc0ab5e071c2aac81011fa9d58cb56d  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 6a6a00156d (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=8bc0ab5e071c2aac81011fa9d58cb56d installed_md5=8bc0ab5e071c2aac81011fa9d58cb56d |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 7059 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.7 |
| C30a | 22.1 |
| C30b | 0.0 |
| C14 | 0.5 |
| C18 | 1.1 |
| C31 | 677.0 |
| C15 | 0.0 |
| total in the walk | 704.4 |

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
::notice::gate: 22 checks, 3 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 22 checks, 3 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
