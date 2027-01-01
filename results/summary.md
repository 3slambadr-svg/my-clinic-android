# gate — 978d95b00e222abc573b7a28c1405f1b8f990afe

## gate-evidence-978d95b00e222abc573b7a28c1405f1b8f990afe-api29-flow
RUN 53086018744  commit 978d95b00e22  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 978d95b00e22  apk md5 8336a4d8dc958cf5f0872c4c99278d77  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=8336a4d8dc958cf5f0872c4c99278d77 installed_md5=8336a4d8dc958cf5f0872c4c99278d77 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['4:10\xa0ص', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 3.7 |
| C17 | 45.7 |
| C19 | 34.6 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.7 |
| C31 | 623.8 |
| C15 | 0.0 |
| total in the walk | 708.7 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-978d95b00e222abc573b7a28c1405f1b8f990afe-api29-money
# gate — 80ad190b61b2ed0a395a05ed99adede71355d2ce

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:27\xa0ص', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 4.5 |
| C17 | 42.5 |
| C19 | 36.9 |
| C19b | 0.0 |
| C14 | 0.4 |
| C18 | 1.0 |
| C31 | 626.0 |
| C15 | 0.0 |
| total in the walk | 711.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C06 | 6.1 |
| C20a | 73.1 |
| C20b | 1.3 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 33.3 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 344.4 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 54.5 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 636.7 |
| C15 | 0.0 |
| total in the walk | 1151.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 5267 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1382 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1442 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1206 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1182 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1222 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2039 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1208 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1254 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1203 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1181 ms |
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
| C08 | 24.3 |
| C09 | 27.6 |
| C10 | 29.1 |
| C11 | 42.4 |
| C22 | 22.2 |
| C23 | 25.6 |
| C24 | 25.5 |
| C25 | 26.0 |
| C08r2 | 14.4 |
| C09r2 | 22.3 |
| C10r2 | 27.0 |
| C11r2 | 40.1 |
| C22r2 | 21.9 |
| C23r2 | 25.5 |
| C24r2 | 25.4 |
| C25r2 | 25.9 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 624.2 |
| C15 | 0.0 |
| total in the walk | 1055.2 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:22\xa0ص', 'كريم عبد الله'] |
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
| C06 | 2.7 |
| C17 | 42.0 |
| C19 | 37.0 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 705.6 |
| C15 | 0.0 |
| total in the walk | 788.1 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C20a | 66.6 |
| C20b | 0.6 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 38.0 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 415.5 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 65.9 |
| C14 | 1.4 |
| C18 | 0.6 |
| C31 | 712.5 |
| C15 | 0.0 |
| total in the walk | 1304.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 1547 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1544 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1520 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1505 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1496 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1578 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1514 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1512 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1509 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1507 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.4 |
| C08 | 19.1 |
| C09 | 27.4 |
| C10 | 33.3 |
| C11 | 57.4 |
| C22 | 27.4 |
| C23 | 31.9 |
| C24 | 31.8 |
| C25 | 31.9 |
| C08r2 | 15.1 |
| C09r2 | 27.3 |
| C10r2 | 32.5 |
| C11r2 | 57.6 |
| C22r2 | 27.5 |
| C23r2 | 31.8 |
| C24r2 | 31.9 |
| C25r2 | 31.9 |
| C14 | 0.2 |
| C18 | 0.5 |
| C31 | 701.2 |
| C15 | 0.0 |
| total in the walk | 1222.1 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:17\xa0ص', 'كريم عبد الله', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 2.4 |
| C17 | 55.3 |
| C19 | 45.7 |
| C19b | 0.0 |
| C14 | 0.6 |
| C18 | 1.5 |
| C31 | 810.8 |
| C15 | 0.0 |
| total in the walk | 916.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-money
# gate — e84d889942310fac964c35b1e8cd66d985c4de37

no lane produced an artifact

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 9124 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2121 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2986 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2095 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2059 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2028 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2126 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2132 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2074 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2078 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2080 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1994 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.2 |
| C08 | 82.2 |
| C09 | 39.4 |
| C10 | 46.3 |
| C11 | 57.7 |
| C22 | 37.3 |
| C23 | 42.4 |
| C24 | 41.9 |
| C25 | 43.3 |
| C08r2 | 21.5 |
| C09r2 | 37.4 |
| C10r2 | 45.4 |
| C11r2 | 57.9 |
| C22r2 | 37.2 |
| C23r2 | 42.0 |
| C24r2 | 41.4 |
| C25r2 | 42.6 |
| C14 | 0.5 |
| C18 | 1.3 |
| C31 | 815.7 |
| C15 | 0.0 |
| total in the walk | 1537.6 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-real
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 9048c34705e3f12af40ec2fb1921d499  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=9048c34705e3f12af40ec2fb1921d499 installed_md5=9048c34705e3f12af40ec2fb1921d499 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 10478 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 7.2 |
| C30a | 23.4 |
| C30b | 0.0 |
| C14 | 0.6 |
| C18 | 1.7 |
| C31 | 696.8 |
| C15 | 0.0 |
| total in the walk | 729.7 |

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
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-978d95b00e222abc573b7a28c1405f1b8f990afe-api29-paths
# gate — 80ad190b61b2ed0a395a05ed99adede71355d2ce

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:27\xa0ص', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 4.5 |
| C17 | 42.5 |
| C19 | 36.9 |
| C19b | 0.0 |
| C14 | 0.4 |
| C18 | 1.0 |
| C31 | 626.0 |
| C15 | 0.0 |
| total in the walk | 711.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C06 | 6.1 |
| C20a | 73.1 |
| C20b | 1.3 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 33.3 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 344.4 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 54.5 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 636.7 |
| C15 | 0.0 |
| total in the walk | 1151.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 5267 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1382 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1442 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1206 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1182 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1222 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2039 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1208 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1254 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1203 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1181 ms |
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
| C08 | 24.3 |
| C09 | 27.6 |
| C10 | 29.1 |
| C11 | 42.4 |
| C22 | 22.2 |
| C23 | 25.6 |
| C24 | 25.5 |
| C25 | 26.0 |
| C08r2 | 14.4 |
| C09r2 | 22.3 |
| C10r2 | 27.0 |
| C11r2 | 40.1 |
| C22r2 | 21.9 |
| C23r2 | 25.5 |
| C24r2 | 25.4 |
| C25r2 | 25.9 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 624.2 |
| C15 | 0.0 |
| total in the walk | 1055.2 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:22\xa0ص', 'كريم عبد الله'] |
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
| C06 | 2.7 |
| C17 | 42.0 |
| C19 | 37.0 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 705.6 |
| C15 | 0.0 |
| total in the walk | 788.1 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C20a | 66.6 |
| C20b | 0.6 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 38.0 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 415.5 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 65.9 |
| C14 | 1.4 |
| C18 | 0.6 |
| C31 | 712.5 |
| C15 | 0.0 |
| total in the walk | 1304.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 1547 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1544 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1520 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1505 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1496 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1578 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1514 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1512 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1509 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1507 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.4 |
| C08 | 19.1 |
| C09 | 27.4 |
| C10 | 33.3 |
| C11 | 57.4 |
| C22 | 27.4 |
| C23 | 31.9 |
| C24 | 31.8 |
| C25 | 31.9 |
| C08r2 | 15.1 |
| C09r2 | 27.3 |
| C10r2 | 32.5 |
| C11r2 | 57.6 |
| C22r2 | 27.5 |
| C23r2 | 31.8 |
| C24r2 | 31.9 |
| C25r2 | 31.9 |
| C14 | 0.2 |
| C18 | 0.5 |
| C31 | 701.2 |
| C15 | 0.0 |
| total in the walk | 1222.1 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:17\xa0ص', 'كريم عبد الله', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 2.4 |
| C17 | 55.3 |
| C19 | 45.7 |
| C19b | 0.0 |
| C14 | 0.6 |
| C18 | 1.5 |
| C31 | 810.8 |
| C15 | 0.0 |
| total in the walk | 916.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-money
# gate — e84d889942310fac964c35b1e8cd66d985c4de37

no lane produced an artifact

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 9124 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2121 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2986 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2095 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2059 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2028 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2126 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2132 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2074 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2078 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2080 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1994 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.2 |
| C08 | 82.2 |
| C09 | 39.4 |
| C10 | 46.3 |
| C11 | 57.7 |
| C22 | 37.3 |
| C23 | 42.4 |
| C24 | 41.9 |
| C25 | 43.3 |
| C08r2 | 21.5 |
| C09r2 | 37.4 |
| C10r2 | 45.4 |
| C11r2 | 57.9 |
| C22r2 | 37.2 |
| C23r2 | 42.0 |
| C24r2 | 41.4 |
| C25r2 | 42.6 |
| C14 | 0.5 |
| C18 | 1.3 |
| C31 | 815.7 |
| C15 | 0.0 |
| total in the walk | 1537.6 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-real
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 9048c34705e3f12af40ec2fb1921d499  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=9048c34705e3f12af40ec2fb1921d499 installed_md5=9048c34705e3f12af40ec2fb1921d499 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 10478 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 7.2 |
| C30a | 23.4 |
| C30b | 0.0 |
| C14 | 0.6 |
| C18 | 1.7 |
| C31 | 696.8 |
| C15 | 0.0 |
| total in the walk | 729.7 |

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
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-978d95b00e222abc573b7a28c1405f1b8f990afe-api30-flow
RUN 53086018744  commit 978d95b00e22  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 978d95b00e22  apk md5 8336a4d8dc958cf5f0872c4c99278d77  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=8336a4d8dc958cf5f0872c4c99278d77 installed_md5=8336a4d8dc958cf5f0872c4c99278d77 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['4:09\xa0ص', 'كريم عبد الله'] |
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
| C06 | 4.1 |
| C17 | 35.7 |
| C19 | 36.7 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 701.7 |
| C15 | 0.0 |
| total in the walk | 779.0 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-978d95b00e222abc573b7a28c1405f1b8f990afe-api30-money
# gate — 80ad190b61b2ed0a395a05ed99adede71355d2ce

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:27\xa0ص', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 4.5 |
| C17 | 42.5 |
| C19 | 36.9 |
| C19b | 0.0 |
| C14 | 0.4 |
| C18 | 1.0 |
| C31 | 626.0 |
| C15 | 0.0 |
| total in the walk | 711.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C06 | 6.1 |
| C20a | 73.1 |
| C20b | 1.3 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 33.3 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 344.4 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 54.5 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 636.7 |
| C15 | 0.0 |
| total in the walk | 1151.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 5267 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1382 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1442 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1206 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1182 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1222 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2039 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1208 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1254 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1203 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1181 ms |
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
| C08 | 24.3 |
| C09 | 27.6 |
| C10 | 29.1 |
| C11 | 42.4 |
| C22 | 22.2 |
| C23 | 25.6 |
| C24 | 25.5 |
| C25 | 26.0 |
| C08r2 | 14.4 |
| C09r2 | 22.3 |
| C10r2 | 27.0 |
| C11r2 | 40.1 |
| C22r2 | 21.9 |
| C23r2 | 25.5 |
| C24r2 | 25.4 |
| C25r2 | 25.9 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 624.2 |
| C15 | 0.0 |
| total in the walk | 1055.2 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:22\xa0ص', 'كريم عبد الله'] |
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
| C06 | 2.7 |
| C17 | 42.0 |
| C19 | 37.0 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 705.6 |
| C15 | 0.0 |
| total in the walk | 788.1 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C20a | 66.6 |
| C20b | 0.6 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 38.0 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 415.5 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 65.9 |
| C14 | 1.4 |
| C18 | 0.6 |
| C31 | 712.5 |
| C15 | 0.0 |
| total in the walk | 1304.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 1547 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1544 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1520 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1505 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1496 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1578 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1514 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1512 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1509 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1507 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.4 |
| C08 | 19.1 |
| C09 | 27.4 |
| C10 | 33.3 |
| C11 | 57.4 |
| C22 | 27.4 |
| C23 | 31.9 |
| C24 | 31.8 |
| C25 | 31.9 |
| C08r2 | 15.1 |
| C09r2 | 27.3 |
| C10r2 | 32.5 |
| C11r2 | 57.6 |
| C22r2 | 27.5 |
| C23r2 | 31.8 |
| C24r2 | 31.9 |
| C25r2 | 31.9 |
| C14 | 0.2 |
| C18 | 0.5 |
| C31 | 701.2 |
| C15 | 0.0 |
| total in the walk | 1222.1 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:17\xa0ص', 'كريم عبد الله', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 2.4 |
| C17 | 55.3 |
| C19 | 45.7 |
| C19b | 0.0 |
| C14 | 0.6 |
| C18 | 1.5 |
| C31 | 810.8 |
| C15 | 0.0 |
| total in the walk | 916.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-money
# gate — e84d889942310fac964c35b1e8cd66d985c4de37

no lane produced an artifact

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 9124 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2121 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2986 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2095 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2059 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2028 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2126 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2132 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2074 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2078 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2080 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1994 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.2 |
| C08 | 82.2 |
| C09 | 39.4 |
| C10 | 46.3 |
| C11 | 57.7 |
| C22 | 37.3 |
| C23 | 42.4 |
| C24 | 41.9 |
| C25 | 43.3 |
| C08r2 | 21.5 |
| C09r2 | 37.4 |
| C10r2 | 45.4 |
| C11r2 | 57.9 |
| C22r2 | 37.2 |
| C23r2 | 42.0 |
| C24r2 | 41.4 |
| C25r2 | 42.6 |
| C14 | 0.5 |
| C18 | 1.3 |
| C31 | 815.7 |
| C15 | 0.0 |
| total in the walk | 1537.6 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-real
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 9048c34705e3f12af40ec2fb1921d499  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=9048c34705e3f12af40ec2fb1921d499 installed_md5=9048c34705e3f12af40ec2fb1921d499 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 10478 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 7.2 |
| C30a | 23.4 |
| C30b | 0.0 |
| C14 | 0.6 |
| C18 | 1.7 |
| C31 | 696.8 |
| C15 | 0.0 |
| total in the walk | 729.7 |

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
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-978d95b00e222abc573b7a28c1405f1b8f990afe-api30-paths
# gate — 80ad190b61b2ed0a395a05ed99adede71355d2ce

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:27\xa0ص', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 4.5 |
| C17 | 42.5 |
| C19 | 36.9 |
| C19b | 0.0 |
| C14 | 0.4 |
| C18 | 1.0 |
| C31 | 626.0 |
| C15 | 0.0 |
| total in the walk | 711.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C06 | 6.1 |
| C20a | 73.1 |
| C20b | 1.3 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 33.3 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 344.4 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 54.5 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 636.7 |
| C15 | 0.0 |
| total in the walk | 1151.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 5267 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1382 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1442 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1206 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1182 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1222 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2039 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1208 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1254 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1203 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1181 ms |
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
| C08 | 24.3 |
| C09 | 27.6 |
| C10 | 29.1 |
| C11 | 42.4 |
| C22 | 22.2 |
| C23 | 25.6 |
| C24 | 25.5 |
| C25 | 26.0 |
| C08r2 | 14.4 |
| C09r2 | 22.3 |
| C10r2 | 27.0 |
| C11r2 | 40.1 |
| C22r2 | 21.9 |
| C23r2 | 25.5 |
| C24r2 | 25.4 |
| C25r2 | 25.9 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 624.2 |
| C15 | 0.0 |
| total in the walk | 1055.2 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:22\xa0ص', 'كريم عبد الله'] |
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
| C06 | 2.7 |
| C17 | 42.0 |
| C19 | 37.0 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 705.6 |
| C15 | 0.0 |
| total in the walk | 788.1 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C20a | 66.6 |
| C20b | 0.6 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 38.0 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 415.5 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 65.9 |
| C14 | 1.4 |
| C18 | 0.6 |
| C31 | 712.5 |
| C15 | 0.0 |
| total in the walk | 1304.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 1547 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1544 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1520 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1505 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1496 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1578 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1514 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1512 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1509 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1507 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.4 |
| C08 | 19.1 |
| C09 | 27.4 |
| C10 | 33.3 |
| C11 | 57.4 |
| C22 | 27.4 |
| C23 | 31.9 |
| C24 | 31.8 |
| C25 | 31.9 |
| C08r2 | 15.1 |
| C09r2 | 27.3 |
| C10r2 | 32.5 |
| C11r2 | 57.6 |
| C22r2 | 27.5 |
| C23r2 | 31.8 |
| C24r2 | 31.9 |
| C25r2 | 31.9 |
| C14 | 0.2 |
| C18 | 0.5 |
| C31 | 701.2 |
| C15 | 0.0 |
| total in the walk | 1222.1 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:17\xa0ص', 'كريم عبد الله', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 2.4 |
| C17 | 55.3 |
| C19 | 45.7 |
| C19b | 0.0 |
| C14 | 0.6 |
| C18 | 1.5 |
| C31 | 810.8 |
| C15 | 0.0 |
| total in the walk | 916.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-money
# gate — e84d889942310fac964c35b1e8cd66d985c4de37

no lane produced an artifact

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 9124 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2121 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2986 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2095 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2059 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2028 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2126 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2132 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2074 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2078 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2080 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1994 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.2 |
| C08 | 82.2 |
| C09 | 39.4 |
| C10 | 46.3 |
| C11 | 57.7 |
| C22 | 37.3 |
| C23 | 42.4 |
| C24 | 41.9 |
| C25 | 43.3 |
| C08r2 | 21.5 |
| C09r2 | 37.4 |
| C10r2 | 45.4 |
| C11r2 | 57.9 |
| C22r2 | 37.2 |
| C23r2 | 42.0 |
| C24r2 | 41.4 |
| C25r2 | 42.6 |
| C14 | 0.5 |
| C18 | 1.3 |
| C31 | 815.7 |
| C15 | 0.0 |
| total in the walk | 1537.6 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-real
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 9048c34705e3f12af40ec2fb1921d499  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=9048c34705e3f12af40ec2fb1921d499 installed_md5=9048c34705e3f12af40ec2fb1921d499 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 10478 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 7.2 |
| C30a | 23.4 |
| C30b | 0.0 |
| C14 | 0.6 |
| C18 | 1.7 |
| C31 | 696.8 |
| C15 | 0.0 |
| total in the walk | 729.7 |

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
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-978d95b00e222abc573b7a28c1405f1b8f990afe-api34-flow
# gate — 80ad190b61b2ed0a395a05ed99adede71355d2ce

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:27\xa0ص', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 4.5 |
| C17 | 42.5 |
| C19 | 36.9 |
| C19b | 0.0 |
| C14 | 0.4 |
| C18 | 1.0 |
| C31 | 626.0 |
| C15 | 0.0 |
| total in the walk | 711.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C06 | 6.1 |
| C20a | 73.1 |
| C20b | 1.3 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 33.3 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 344.4 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 54.5 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 636.7 |
| C15 | 0.0 |
| total in the walk | 1151.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 5267 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1382 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1442 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1206 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1182 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1222 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2039 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1208 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1254 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1203 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1181 ms |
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
| C08 | 24.3 |
| C09 | 27.6 |
| C10 | 29.1 |
| C11 | 42.4 |
| C22 | 22.2 |
| C23 | 25.6 |
| C24 | 25.5 |
| C25 | 26.0 |
| C08r2 | 14.4 |
| C09r2 | 22.3 |
| C10r2 | 27.0 |
| C11r2 | 40.1 |
| C22r2 | 21.9 |
| C23r2 | 25.5 |
| C24r2 | 25.4 |
| C25r2 | 25.9 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 624.2 |
| C15 | 0.0 |
| total in the walk | 1055.2 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:22\xa0ص', 'كريم عبد الله'] |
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
| C06 | 2.7 |
| C17 | 42.0 |
| C19 | 37.0 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 705.6 |
| C15 | 0.0 |
| total in the walk | 788.1 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C20a | 66.6 |
| C20b | 0.6 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 38.0 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 415.5 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 65.9 |
| C14 | 1.4 |
| C18 | 0.6 |
| C31 | 712.5 |
| C15 | 0.0 |
| total in the walk | 1304.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 1547 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1544 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1520 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1505 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1496 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1578 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1514 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1512 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1509 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1507 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.4 |
| C08 | 19.1 |
| C09 | 27.4 |
| C10 | 33.3 |
| C11 | 57.4 |
| C22 | 27.4 |
| C23 | 31.9 |
| C24 | 31.8 |
| C25 | 31.9 |
| C08r2 | 15.1 |
| C09r2 | 27.3 |
| C10r2 | 32.5 |
| C11r2 | 57.6 |
| C22r2 | 27.5 |
| C23r2 | 31.8 |
| C24r2 | 31.9 |
| C25r2 | 31.9 |
| C14 | 0.2 |
| C18 | 0.5 |
| C31 | 701.2 |
| C15 | 0.0 |
| total in the walk | 1222.1 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:17\xa0ص', 'كريم عبد الله', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 2.4 |
| C17 | 55.3 |
| C19 | 45.7 |
| C19b | 0.0 |
| C14 | 0.6 |
| C18 | 1.5 |
| C31 | 810.8 |
| C15 | 0.0 |
| total in the walk | 916.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-money
# gate — e84d889942310fac964c35b1e8cd66d985c4de37

no lane produced an artifact

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 9124 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2121 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2986 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2095 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2059 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2028 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2126 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2132 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2074 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2078 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2080 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1994 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.2 |
| C08 | 82.2 |
| C09 | 39.4 |
| C10 | 46.3 |
| C11 | 57.7 |
| C22 | 37.3 |
| C23 | 42.4 |
| C24 | 41.9 |
| C25 | 43.3 |
| C08r2 | 21.5 |
| C09r2 | 37.4 |
| C10r2 | 45.4 |
| C11r2 | 57.9 |
| C22r2 | 37.2 |
| C23r2 | 42.0 |
| C24r2 | 41.4 |
| C25r2 | 42.6 |
| C14 | 0.5 |
| C18 | 1.3 |
| C31 | 815.7 |
| C15 | 0.0 |
| total in the walk | 1537.6 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-real
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 9048c34705e3f12af40ec2fb1921d499  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=9048c34705e3f12af40ec2fb1921d499 installed_md5=9048c34705e3f12af40ec2fb1921d499 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 10478 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 7.2 |
| C30a | 23.4 |
| C30b | 0.0 |
| C14 | 0.6 |
| C18 | 1.7 |
| C31 | 696.8 |
| C15 | 0.0 |
| total in the walk | 729.7 |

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
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-978d95b00e222abc573b7a28c1405f1b8f990afe-api34-money
# gate — 80ad190b61b2ed0a395a05ed99adede71355d2ce

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:27\xa0ص', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 4.5 |
| C17 | 42.5 |
| C19 | 36.9 |
| C19b | 0.0 |
| C14 | 0.4 |
| C18 | 1.0 |
| C31 | 626.0 |
| C15 | 0.0 |
| total in the walk | 711.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C06 | 6.1 |
| C20a | 73.1 |
| C20b | 1.3 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 33.3 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 344.4 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 54.5 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 636.7 |
| C15 | 0.0 |
| total in the walk | 1151.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 5267 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1382 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1442 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1206 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1182 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1222 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2039 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1208 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1254 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1203 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1181 ms |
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
| C08 | 24.3 |
| C09 | 27.6 |
| C10 | 29.1 |
| C11 | 42.4 |
| C22 | 22.2 |
| C23 | 25.6 |
| C24 | 25.5 |
| C25 | 26.0 |
| C08r2 | 14.4 |
| C09r2 | 22.3 |
| C10r2 | 27.0 |
| C11r2 | 40.1 |
| C22r2 | 21.9 |
| C23r2 | 25.5 |
| C24r2 | 25.4 |
| C25r2 | 25.9 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 624.2 |
| C15 | 0.0 |
| total in the walk | 1055.2 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:22\xa0ص', 'كريم عبد الله'] |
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
| C06 | 2.7 |
| C17 | 42.0 |
| C19 | 37.0 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 705.6 |
| C15 | 0.0 |
| total in the walk | 788.1 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C20a | 66.6 |
| C20b | 0.6 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 38.0 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 415.5 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 65.9 |
| C14 | 1.4 |
| C18 | 0.6 |
| C31 | 712.5 |
| C15 | 0.0 |
| total in the walk | 1304.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 1547 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1544 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1520 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1505 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1496 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1578 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1514 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1512 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1509 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1507 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.4 |
| C08 | 19.1 |
| C09 | 27.4 |
| C10 | 33.3 |
| C11 | 57.4 |
| C22 | 27.4 |
| C23 | 31.9 |
| C24 | 31.8 |
| C25 | 31.9 |
| C08r2 | 15.1 |
| C09r2 | 27.3 |
| C10r2 | 32.5 |
| C11r2 | 57.6 |
| C22r2 | 27.5 |
| C23r2 | 31.8 |
| C24r2 | 31.9 |
| C25r2 | 31.9 |
| C14 | 0.2 |
| C18 | 0.5 |
| C31 | 701.2 |
| C15 | 0.0 |
| total in the walk | 1222.1 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:17\xa0ص', 'كريم عبد الله', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 2.4 |
| C17 | 55.3 |
| C19 | 45.7 |
| C19b | 0.0 |
| C14 | 0.6 |
| C18 | 1.5 |
| C31 | 810.8 |
| C15 | 0.0 |
| total in the walk | 916.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-money
# gate — e84d889942310fac964c35b1e8cd66d985c4de37

no lane produced an artifact

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 9124 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2121 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2986 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2095 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2059 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2028 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2126 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2132 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2074 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2078 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2080 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1994 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.2 |
| C08 | 82.2 |
| C09 | 39.4 |
| C10 | 46.3 |
| C11 | 57.7 |
| C22 | 37.3 |
| C23 | 42.4 |
| C24 | 41.9 |
| C25 | 43.3 |
| C08r2 | 21.5 |
| C09r2 | 37.4 |
| C10r2 | 45.4 |
| C11r2 | 57.9 |
| C22r2 | 37.2 |
| C23r2 | 42.0 |
| C24r2 | 41.4 |
| C25r2 | 42.6 |
| C14 | 0.5 |
| C18 | 1.3 |
| C31 | 815.7 |
| C15 | 0.0 |
| total in the walk | 1537.6 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-real
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 9048c34705e3f12af40ec2fb1921d499  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=9048c34705e3f12af40ec2fb1921d499 installed_md5=9048c34705e3f12af40ec2fb1921d499 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 10478 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 7.2 |
| C30a | 23.4 |
| C30b | 0.0 |
| C14 | 0.6 |
| C18 | 1.7 |
| C31 | 696.8 |
| C15 | 0.0 |
| total in the walk | 729.7 |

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
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-978d95b00e222abc573b7a28c1405f1b8f990afe-api34-paths
# gate — 80ad190b61b2ed0a395a05ed99adede71355d2ce

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:27\xa0ص', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 4.5 |
| C17 | 42.5 |
| C19 | 36.9 |
| C19b | 0.0 |
| C14 | 0.4 |
| C18 | 1.0 |
| C31 | 626.0 |
| C15 | 0.0 |
| total in the walk | 711.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C06 | 6.1 |
| C20a | 73.1 |
| C20b | 1.3 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 33.3 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 344.4 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 54.5 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 636.7 |
| C15 | 0.0 |
| total in the walk | 1151.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api29-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 5267 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1382 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1442 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1206 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1182 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1222 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2039 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1208 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1254 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1203 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1190 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1181 ms |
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
| C08 | 24.3 |
| C09 | 27.6 |
| C10 | 29.1 |
| C11 | 42.4 |
| C22 | 22.2 |
| C23 | 25.6 |
| C24 | 25.5 |
| C25 | 26.0 |
| C08r2 | 14.4 |
| C09r2 | 22.3 |
| C10r2 | 27.0 |
| C11r2 | 40.1 |
| C22r2 | 21.9 |
| C23r2 | 25.5 |
| C24r2 | 25.4 |
| C25r2 | 25.9 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 624.2 |
| C15 | 0.0 |
| total in the walk | 1055.2 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:22\xa0ص', 'كريم عبد الله'] |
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
| C06 | 2.7 |
| C17 | 42.0 |
| C19 | 37.0 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 705.6 |
| C15 | 0.0 |
| total in the walk | 788.1 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-money
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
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
| C20a | 66.6 |
| C20b | 0.6 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 38.0 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 415.5 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 65.9 |
| C14 | 1.4 |
| C18 | 0.6 |
| C31 | 712.5 |
| C15 | 0.0 |
| total in the walk | 1304.7 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api30-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 1547 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1544 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1520 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1505 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1496 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1578 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1510 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1514 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1512 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1509 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1501 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1507 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.4 |
| C08 | 19.1 |
| C09 | 27.4 |
| C10 | 33.3 |
| C11 | 57.4 |
| C22 | 27.4 |
| C23 | 31.9 |
| C24 | 31.8 |
| C25 | 31.9 |
| C08r2 | 15.1 |
| C09r2 | 27.3 |
| C10r2 | 32.5 |
| C11r2 | 57.6 |
| C22r2 | 27.5 |
| C23r2 | 31.8 |
| C24r2 | 31.9 |
| C25r2 | 31.9 |
| C14 | 0.2 |
| C18 | 0.5 |
| C31 | 701.2 |
| C15 | 0.0 |
| total in the walk | 1222.1 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-flow
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:17\xa0ص', 'كريم عبد الله', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 2.4 |
| C17 | 55.3 |
| C19 | 45.7 |
| C19b | 0.0 |
| C14 | 0.6 |
| C18 | 1.5 |
| C31 | 810.8 |
| C15 | 0.0 |
| total in the walk | 916.3 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-money
# gate — e84d889942310fac964c35b1e8cd66d985c4de37

no lane produced an artifact

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-api34-paths
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 e1102e66c1510c3d2b9814b442c39491  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e1102e66c1510c3d2b9814b442c39491 installed_md5=e1102e66c1510c3d2b9814b442c39491 |
| C08 | icon_to_first_screen | PASS | OPENED in 9124 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2121 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2986 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2095 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2059 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2028 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2126 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2097 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2132 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2074 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2078 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2080 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1994 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.2 |
| C08 | 82.2 |
| C09 | 39.4 |
| C10 | 46.3 |
| C11 | 57.7 |
| C22 | 37.3 |
| C23 | 42.4 |
| C24 | 41.9 |
| C25 | 43.3 |
| C08r2 | 21.5 |
| C09r2 | 37.4 |
| C10r2 | 45.4 |
| C11r2 | 57.9 |
| C22r2 | 37.2 |
| C23r2 | 42.0 |
| C24r2 | 41.4 |
| C25r2 | 42.6 |
| C14 | 0.5 |
| C18 | 1.3 |
| C31 | 815.7 |
| C15 | 0.0 |
| total in the walk | 1537.6 |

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

## gate-evidence-80ad190b61b2ed0a395a05ed99adede71355d2ce-real
RUN 52650721719  commit 80ad190b61b2  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 80ad190b61b2  apk md5 9048c34705e3f12af40ec2fb1921d499  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=9048c34705e3f12af40ec2fb1921d499 installed_md5=9048c34705e3f12af40ec2fb1921d499 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 10478 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 7.2 |
| C30a | 23.4 |
| C30b | 0.0 |
| C14 | 0.6 |
| C18 | 1.7 |
| C31 | 696.8 |
| C15 | 0.0 |
| total in the walk | 729.7 |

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
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-978d95b00e222abc573b7a28c1405f1b8f990afe-real
RUN 53086018744  commit 978d95b00e22  gate 5a1b90f077
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 978d95b00e22  apk md5 d847460045e5692d091ce9a80a60d812  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5a1b90f077 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=d847460045e5692d091ce9a80a60d812 installed_md5=d847460045e5692d091ce9a80a60d812 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 10683 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.6 |
| C30a | 24.7 |
| C30b | 0.0 |
| C14 | 0.4 |
| C18 | 1.7 |
| C31 | 696.4 |
| C15 | 0.0 |
| total in the walk | 728.8 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 9 checks, 0 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
