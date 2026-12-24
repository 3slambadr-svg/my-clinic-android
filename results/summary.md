# gate — 5641270f65bb72b2180d56507c3bcef06c652df8

## gate-evidence-5641270f65bb72b2180d56507c3bcef06c652df8-api29-flow
RUN 51665890113  commit 5641270f65bb  gate c5262c901f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 5641270f65bb  apk md5 0c9ffecd452fbfc5eeb03db1511fa35a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 c5262c901f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=0c9ffecd452fbfc5eeb03db1511fa35a installed_md5=0c9ffecd452fbfc5eeb03db1511fa35a |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1447 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | found: /storage/emulated/0/Download/روشتة.pdf, 1 page(s), 595.00x841.00 pt (A4 is 595.28x841.89), page 1 rendered to a 492592 byte image with ink on it; saved as page1.jpg |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.1 |
| C17 | 27.3 |
| C19 | 20.1 |
| C19b | 73.2 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 124.1 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-5641270f65bb72b2180d56507c3bcef06c652df8-api29-money
RUN 51665890113  commit 5641270f65bb  gate c5262c901f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 5641270f65bb  apk md5 0c9ffecd452fbfc5eeb03db1511fa35a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 c5262c901f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=0c9ffecd452fbfc5eeb03db1511fa35a installed_md5=0c9ffecd452fbfc5eeb03db1511fa35a |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108); amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,506)); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170)); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | FAIL | after delete: balance 150.0 (was 200.0), rows 1 -> 1 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1243) |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | FAIL | «خصم (اختياري)» is still on screen after «حفظ», so the visit form never closed |
| C21e | visit_lines_on_the_visits_tab | NOT-TESTED | stopped at visit_saved: «خصم (اختياري)» is still on screen after «حفظ», so the visit form never closed |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_saved: «خصم (اختياري)» is still on screen after «حفظ», so the visit form never closed |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: enrolment did not complete, so the system prompt never appeared and the app showed its documented no-fingerprint message. Last steps: pin submit -> no button matched; screen changed: yes || 03_after_pin -> on screen: Re-enter your PIN | Enter your device PIN to continue | •••• || enrolment stopped at its ceiling before the sensor stage. Screens and the full log: results/C12/enroll/ |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C12b biometric_prompt

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.7 |
| C20a | 79.0 |
| C20b | 1.2 |
| C20c | 2.6 |
| C20d | 13.8 |
| C20e | 13.6 |
| C20f | 13.8 |
| C20g | 53.7 |
| C20h | 51.8 |
| C21a | 15.9 |
| C21b | 4.1 |
| C21c | 7.1 |
| C21d | 8.2 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 117.8 |
| C12b | 8.7 |
| C12c | 19.3 |
| C12d | 16.1 |
| C14 | 0.3 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 430.9 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g FAIL: C20
- C20h PASS: C20
- C21a PASS: C21
- C21b PASS: C21
- C21c PASS: C21
- C21d FAIL: C21
- C21e NOT-TESTED: C21
- C21f NOT-TESTED: C21
- C12 PASS: C12
- C12b NOT-TESTED: C12
- C12c PASS: C12
- C12d PASS: C12
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-5641270f65bb72b2180d56507c3bcef06c652df8-api29-paths
RUN 51665890113  commit 5641270f65bb  gate c5262c901f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 5641270f65bb  apk md5 0c9ffecd452fbfc5eeb03db1511fa35a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 c5262c901f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=0c9ffecd452fbfc5eeb03db1511fa35a installed_md5=0c9ffecd452fbfc5eeb03db1511fa35a |
| C08 | icon_to_first_screen | PASS | OPENED in 2882 ms; START lines: 3 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1233 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1234 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1208 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1231 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1224 ms |
| C24 | settings_screen | FAIL | WRONG_SCREEN in 21546 ms; missing: المستخدمين والصلاحيات, المظهر |
| C25 | booking_row_actions | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1586 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1236 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1200 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1220 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1208 ms |
| C24r2 | settings_screen (round 2) | FAIL | WRONG_SCREEN in 21672 ms; missing: المستخدمين والصلاحيات, المظهر |
| C25r2 | booking_row_actions | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C25/verdict.json, C25/shot_450ms.png, C25/shot_after.png, C25r2/verdict.json, C25r2/shot_450ms.png, C25r2/shot_after.png |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.1 |
| C08 | 37.1 |
| C09 | 17.5 |
| C10 | 21.4 |
| C11 | 14.7 |
| C22 | 21.1 |
| C23 | 20.7 |
| C24 | 45.3 |
| C25 | 38.5 |
| C08r2 | 14.0 |
| C09r2 | 17.1 |
| C10r2 | 21.3 |
| C11r2 | 14.8 |
| C22r2 | 20.7 |
| C23r2 | 20.8 |
| C24r2 | 45.3 |
| C25r2 | 38.5 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 413.3 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C22 PASS: C22
- C23 PASS: C23
- C24 FAIL: C24
- C25 FAIL: C25
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 PASS: C11r2
- C22r2 PASS: C22r2
- C23r2 PASS: C23r2
- C24r2 FAIL: C24r2
- C25r2 FAIL: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15

## gate-evidence-5641270f65bb72b2180d56507c3bcef06c652df8-api30-flow
RUN 51665890113  commit 5641270f65bb  gate c5262c901f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 5641270f65bb  apk md5 0c9ffecd452fbfc5eeb03db1511fa35a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 c5262c901f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=0c9ffecd452fbfc5eeb03db1511fa35a installed_md5=0c9ffecd452fbfc5eeb03db1511fa35a |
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
| C06 | 7.1 |
| C17 | 30.3 |
| C19 | 35.2 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 73.0 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-5641270f65bb72b2180d56507c3bcef06c652df8-api30-money
RUN 51665890113  commit 5641270f65bb  gate c5262c901f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 5641270f65bb  apk md5 0c9ffecd452fbfc5eeb03db1511fa35a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 c5262c901f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=0c9ffecd452fbfc5eeb03db1511fa35a installed_md5=0c9ffecd452fbfc5eeb03db1511fa35a |
| C20a | save_tap_pressed | FAIL | the balance line on «أحمد محمود» could not be read, so the money path cannot be measured |
| C20b | dialog_closed | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20c | row_added_once | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20d | balance_moved_by_amount | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20e | row_reads_acked | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20f | shows_in_accounts_today | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20g | delete_restores_balance | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20h | zero_amount_refused | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C21a | visit_form_opened | FAIL | no «+ زيارة / خدمة» control on the patient file: no pressable control among ['+ زيارة / خدمة']; what was there: nothing |
| C21b | services_selected | NOT-TESTED | stopped at visit_form_opened: no «+ زيارة / خدمة» control on the patient file: no pressable control among ['+ زيارة / خدمة']; what was there: nothing |
| C21c | discount_typed | NOT-TESTED | stopped at visit_form_opened: no «+ زيارة / خدمة» control on the patient file: no pressable control among ['+ زيارة / خدمة']; what was there: nothing |
| C21d | visit_saved | NOT-TESTED | stopped at visit_form_opened: no «+ زيارة / خدمة» control on the patient file: no pressable control among ['+ زيارة / خدمة']; what was there: nothing |
| C21e | visit_lines_on_the_visits_tab | NOT-TESTED | stopped at visit_form_opened: no «+ زيارة / خدمة» control on the patient file: no pressable control among ['+ زيارة / خدمة']; what was there: nothing |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_form_opened: no «+ زيارة / خدمة» control on the patient file: no pressable control among ['+ زيارة / خدمة']; what was there: nothing |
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
| C06 | 3.1 |
| C20a | 43.4 |
| C20b | 0.0 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 50.1 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 153.3 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 250.3 |

## Evidence

- C20a FAIL: C20
- C20b NOT-TESTED: C20
- C20c NOT-TESTED: C20
- C20d NOT-TESTED: C20
- C20e NOT-TESTED: C20
- C20f NOT-TESTED: C20
- C20g NOT-TESTED: C20
- C20h NOT-TESTED: C20
- C21a FAIL: C21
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
- C15 FAIL: C15

## gate-evidence-5641270f65bb72b2180d56507c3bcef06c652df8-api30-paths
RUN 51665890113  commit 5641270f65bb  gate c5262c901f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 5641270f65bb  apk md5 0c9ffecd452fbfc5eeb03db1511fa35a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 c5262c901f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=0c9ffecd452fbfc5eeb03db1511fa35a installed_md5=0c9ffecd452fbfc5eeb03db1511fa35a |
| C08 | icon_to_first_screen | PASS | OPENED in 2844 ms; START lines: 3 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1543 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 20121 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C25 | booking_row_actions | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1651 ms; START lines: 3 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1552 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 20118 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C25r2 | booking_row_actions | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C09/verdict.json, C09/shot_before.png, C09/shot_450ms.png, C09/shot_after.png, C22/verdict.json, C22/shot_before.png, C22/shot_450ms.png, C22/shot_after.png |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.4 |
| C08 | 44.7 |
| C09 | 24.9 |
| C10 | 22.5 |
| C11 | 52.3 |
| C22 | 25.6 |
| C23 | 25.6 |
| C24 | 25.5 |
| C25 | 44.8 |
| C08r2 | 31.5 |
| C09r2 | 24.8 |
| C10r2 | 22.1 |
| C11r2 | 52.4 |
| C22r2 | 25.5 |
| C23r2 | 25.7 |
| C24r2 | 25.5 |
| C25r2 | 44.7 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 521.9 |

## Evidence

- C08 PASS: C08
- C09 FAIL: C09
- C10 PASS: C10
- C11 FAIL: C11
- C22 FAIL: C22
- C23 FAIL: C23
- C24 FAIL: C24
- C25 FAIL: C25
- C08r2 PASS: C08r2
- C09r2 FAIL: C09r2
- C10r2 PASS: C10r2
- C11r2 FAIL: C11r2
- C22r2 FAIL: C22r2
- C23r2 FAIL: C23r2
- C24r2 FAIL: C24r2
- C25r2 FAIL: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15

## gate-evidence-5641270f65bb72b2180d56507c3bcef06c652df8-api34-flow
RUN 51665890113  commit 5641270f65bb  gate c5262c901f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 5641270f65bb  apk md5 0c9ffecd452fbfc5eeb03db1511fa35a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 c5262c901f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=0c9ffecd452fbfc5eeb03db1511fa35a installed_md5=0c9ffecd452fbfc5eeb03db1511fa35a |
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
| C06 | 4.6 |
| C17 | 39.8 |
| C19 | 30.9 |
| C19b | 96.5 |
| C14 | 0.4 |
| C18 | 0.4 |
| C15 | 0.0 |
| total in the walk | 172.6 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-5641270f65bb72b2180d56507c3bcef06c652df8-api34-money
RUN 51665890113  commit 5641270f65bb  gate c5262c901f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 5641270f65bb  apk md5 0c9ffecd452fbfc5eeb03db1511fa35a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 c5262c901f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=0c9ffecd452fbfc5eeb03db1511fa35a installed_md5=0c9ffecd452fbfc5eeb03db1511fa35a |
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
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: enrolment did not complete, so the system prompt never appeared and the app showed its documented no-fingerprint message. Last steps: intro 0 -> not found || no sensor screen after the intro and the PIN step: not touching blind. On screen: Pixel Launcher isn't responding | Close app | Wait || 04_no_sensor -> on screen: Pixel Launcher isn't responding | Close app | Wait. Screens and the full log: results/C12/enroll/ |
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
| C06 | 3.8 |
| C20a | 101.4 |
| C20b | 0.0 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 97.6 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 119.1 |
| C12b | 11.2 |
| C12c | 25.5 |
| C12d | 19.5 |
| C14 | 0.4 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 378.7 |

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
- C12 PASS: C12
- C12b NOT-TESTED: C12
- C12c PASS: C12
- C12d PASS: C12
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15

## gate-evidence-5641270f65bb72b2180d56507c3bcef06c652df8-api34-paths
RUN 51665890113  commit 5641270f65bb  gate c5262c901f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 5641270f65bb  apk md5 0c9ffecd452fbfc5eeb03db1511fa35a  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 c5262c901f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=0c9ffecd452fbfc5eeb03db1511fa35a installed_md5=0c9ffecd452fbfc5eeb03db1511fa35a |
| C08 | icon_to_first_screen | FAIL | WRONG_TARGET in 27422 ms; scrolled 3; missing: طابور النهاردة; START lines: 3 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2222 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2220 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2098 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2127 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2129 ms |
| C24 | settings_screen | FAIL | WRONG_SCREEN in 20341 ms; missing: المستخدمين والصلاحيات, المظهر |
| C25 | booking_row_actions | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25531 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2132 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2055 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2109 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2143 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2100 ms |
| C24r2 | settings_screen (round 2) | FAIL | WRONG_SCREEN in 20199 ms; missing: المستخدمين والصلاحيات, المظهر |
| C25r2 | booking_row_actions | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C25/verdict.json, C25/shot_450ms.png, C25/shot_after.png, C25r2/verdict.json, C25r2/shot_450ms.png, C25r2/shot_after.png |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.4 |
| C08 | 61.6 |
| C09 | 52.8 |
| C10 | 35.3 |
| C11 | 23.0 |
| C22 | 33.0 |
| C23 | 33.0 |
| C24 | 57.3 |
| C25 | 56.3 |
| C08r2 | 47.6 |
| C09r2 | 28.0 |
| C10r2 | 34.3 |
| C11r2 | 22.9 |
| C22r2 | 33.1 |
| C23r2 | 32.9 |
| C24r2 | 56.9 |
| C25r2 | 55.8 |
| C14 | 0.3 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 668.8 |

## Evidence

- C08 FAIL: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C22 PASS: C22
- C23 PASS: C23
- C24 FAIL: C24
- C25 FAIL: C25
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 PASS: C11r2
- C22r2 PASS: C22r2
- C23r2 PASS: C23r2
- C24r2 FAIL: C24r2
- C25r2 FAIL: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 2 failed, 3 not tested (1 of them unmeasurable here: C12b), 2 gaps
::notice::gate: 21 checks, 5 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 3 failed, 16 not tested (0 of them unmeasurable here: none), 16 gaps
::notice::gate: 21 checks, 13 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 2 failed, 14 not tested (1 of them unmeasurable here: C12b), 13 gaps
::notice::gate: 21 checks, 6 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
