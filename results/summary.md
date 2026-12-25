# gate — 1d9d1d373a1acac0593b00934681ea02ca803cc6

## gate-evidence-1d9d1d373a1acac0593b00934681ea02ca803cc6-api29-flow
RUN 51694061982  commit 1d9d1d373a1a  gate 3fbee69c55
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d9d1d373a1a  apk md5 16a9313783e2b67a803be552fd656661  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 3fbee69c55 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=16a9313783e2b67a803be552fd656661 installed_md5=16a9313783e2b67a803be552fd656661 |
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
| C06 | 4.8 |
| C17 | 34.0 |
| C19 | 23.4 |
| C19b | 78.4 |
| C14 | 0.3 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 141.2 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-1d9d1d373a1acac0593b00934681ea02ca803cc6-api29-money
RUN 51694061982  commit 1d9d1d373a1a  gate 3fbee69c55
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d9d1d373a1a  apk md5 16a9313783e2b67a803be552fd656661  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 3fbee69c55 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=16a9313783e2b67a803be552fd656661 installed_md5=16a9313783e2b67a803be552fd656661 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | FAIL | after delete: balance 150.0 (was 200.0), rows 1 -> 1 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1243) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 750 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 750 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | no «افتح بالبصمة» control on the lock screen |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.8 |
| C20a | 117.7 |
| C20b | 1.2 |
| C20c | 2.5 |
| C20d | 16.3 |
| C20e | 18.4 |
| C20f | 18.5 |
| C20g | 63.9 |
| C20h | 80.2 |
| C21a | 21.2 |
| C21b | 10.3 |
| C21c | 6.9 |
| C21d | 10.8 |
| C21e | 12.2 |
| C21f | 0.0 |
| C12 | 118.1 |
| C12b | 20.1 |
| C12c | 19.2 |
| C12d | 16.1 |
| C14 | 0.3 |
| C18 | 0.1 |
| C15 | 0.0 |
| total in the walk | 557.8 |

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
- C21d PASS: C21
- C21e FAIL: C21
- C21f NOT-TESTED: C21
- C12 PASS: C12
- C12b NOT-TESTED: C12
- C12c PASS: C12
- C12d PASS: C12
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-1d9d1d373a1acac0593b00934681ea02ca803cc6-api29-paths
RUN 51694061982  commit 1d9d1d373a1a  gate 3fbee69c55
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d9d1d373a1a  apk md5 16a9313783e2b67a803be552fd656661  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 3fbee69c55 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=16a9313783e2b67a803be552fd656661 installed_md5=16a9313783e2b67a803be552fd656661 |
| C08 | icon_to_first_screen | PASS | OPENED in 6803 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1623 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1250 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1237 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1258 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1251 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1243 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1241 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1247 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1268 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1253 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1238 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1244 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1226 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1218 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1271 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.3 |
| C08 | 29.9 |
| C09 | 26.7 |
| C10 | 24.7 |
| C11 | 14.9 |
| C22 | 21.8 |
| C23 | 21.3 |
| C24 | 25.4 |
| C25 | 21.5 |
| C08r2 | 15.2 |
| C09r2 | 17.6 |
| C10r2 | 21.9 |
| C11r2 | 15.0 |
| C22r2 | 21.5 |
| C23r2 | 21.3 |
| C24r2 | 25.4 |
| C25r2 | 21.4 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 351.2 |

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

## gate-evidence-1d9d1d373a1acac0593b00934681ea02ca803cc6-api30-flow
RUN 51694061982  commit 1d9d1d373a1a  gate 3fbee69c55
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d9d1d373a1a  apk md5 16a9313783e2b67a803be552fd656661  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 3fbee69c55 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=16a9313783e2b67a803be552fd656661 installed_md5=16a9313783e2b67a803be552fd656661 |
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
| C06 | 4.8 |
| C17 | 30.6 |
| C19 | 35.7 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 71.5 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-1d9d1d373a1acac0593b00934681ea02ca803cc6-api30-money
RUN 51694061982  commit 1d9d1d373a1a  gate 3fbee69c55
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d9d1d373a1a  apk md5 16a9313783e2b67a803be552fd656661  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 3fbee69c55 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=16a9313783e2b67a803be552fd656661 installed_md5=16a9313783e2b67a803be552fd656661 |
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
| C15 | evidence_complete | FAIL | missing: C20/verdict.json, C20/shot_before.png, C20/shot_450ms.png, C20/shot_after.png |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.5 |
| C20a | 48.3 |
| C20b | 0.0 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 21.6 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 161.0 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.3 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 235.9 |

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
- C15 FAIL: C15

## gate-evidence-1d9d1d373a1acac0593b00934681ea02ca803cc6-api30-paths
RUN 51694061982  commit 1d9d1d373a1a  gate 3fbee69c55
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d9d1d373a1a  apk md5 16a9313783e2b67a803be552fd656661  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 3fbee69c55 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=16a9313783e2b67a803be552fd656661 installed_md5=16a9313783e2b67a803be552fd656661 |
| C08 | icon_to_first_screen | PASS | OPENED in 1564 ms; START lines: 3 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1611 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 21989 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1536 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1549 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1566 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 21956 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1516 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.6 |
| C08 | 39.0 |
| C09 | 25.0 |
| C10 | 21.8 |
| C11 | 53.7 |
| C22 | 25.8 |
| C23 | 25.8 |
| C24 | 25.9 |
| C25 | 21.4 |
| C08r2 | 16.4 |
| C09r2 | 25.1 |
| C10r2 | 21.6 |
| C11r2 | 53.7 |
| C22r2 | 25.7 |
| C23r2 | 25.7 |
| C24r2 | 25.7 |
| C25r2 | 21.4 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 457.7 |

## Evidence

- C08 PASS: C08
- C09 FAIL: C09
- C10 PASS: C10
- C11 FAIL: C11
- C22 FAIL: C22
- C23 FAIL: C23
- C24 FAIL: C24
- C25 PASS: C25
- C08r2 PASS: C08r2
- C09r2 FAIL: C09r2
- C10r2 PASS: C10r2
- C11r2 FAIL: C11r2
- C22r2 FAIL: C22r2
- C23r2 FAIL: C23r2
- C24r2 FAIL: C24r2
- C25r2 PASS: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-1d9d1d373a1acac0593b00934681ea02ca803cc6-api34-flow
RUN 51694061982  commit 1d9d1d373a1a  gate 3fbee69c55
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d9d1d373a1a  apk md5 16a9313783e2b67a803be552fd656661  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 3fbee69c55 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=16a9313783e2b67a803be552fd656661 installed_md5=16a9313783e2b67a803be552fd656661 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['حجز جديد', 'روشتة', 'مصروف'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1443 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | found: /storage/emulated/0/Download/روشتة.pdf, 1 page(s), 595.00x841.00 pt (A4 is 595.28x841.89), page 1 rendered to a 492902 byte image with ink on it; saved as page1.jpg |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.6 |
| C17 | 36.6 |
| C19 | 30.2 |
| C19b | 105.2 |
| C14 | 0.4 |
| C18 | 0.4 |
| C15 | 0.0 |
| total in the walk | 177.4 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-1d9d1d373a1acac0593b00934681ea02ca803cc6-api34-money
RUN 51694061982  commit 1d9d1d373a1a  gate 3fbee69c55
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d9d1d373a1a  apk md5 16a9313783e2b67a803be552fd656661  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 3fbee69c55 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=16a9313783e2b67a803be552fd656661 installed_md5=16a9313783e2b67a803be552fd656661 |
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
| C12b | biometric_prompt | NOT-TESTED | no «افتح بالبصمة» control on the lock screen |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C20/verdict.json, C20/shot_before.png, C20/shot_450ms.png, C20/shot_after.png |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.2 |
| C20a | 998.8 |
| C20b | 0.0 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 1384.0 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 342.6 |
| C12b | 27.8 |
| C12c | 25.4 |
| C12d | 21.0 |
| C14 | 0.6 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 2803.7 |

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

## gate-evidence-1d9d1d373a1acac0593b00934681ea02ca803cc6-api34-paths
RUN 51694061982  commit 1d9d1d373a1a  gate 3fbee69c55
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d9d1d373a1a  apk md5 16a9313783e2b67a803be552fd656661  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 3fbee69c55 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=16a9313783e2b67a803be552fd656661 installed_md5=16a9313783e2b67a803be552fd656661 |
| C08 | icon_to_first_screen | PASS | OPENED in 25726 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2727 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2077 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2369 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2131 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2112 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2056 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2026 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25510 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2119 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2084 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2105 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2114 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2098 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2073 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2022 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.5 |
| C08 | 53.9 |
| C09 | 32.3 |
| C10 | 34.9 |
| C11 | 23.3 |
| C22 | 33.1 |
| C23 | 32.9 |
| C24 | 38.8 |
| C25 | 33.2 |
| C08r2 | 48.8 |
| C09r2 | 57.4 |
| C10r2 | 34.1 |
| C11r2 | 22.7 |
| C22r2 | 33.0 |
| C23r2 | 32.9 |
| C24r2 | 38.5 |
| C25r2 | 33.2 |
| C14 | 0.3 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 587.1 |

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

## gate-evidence-1d9d1d373a1acac0593b00934681ea02ca803cc6-real
RUN 51694061982  commit 1d9d1d373a1a  gate 3fbee69c55
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d9d1d373a1a  apk md5 d336f6adce189512bbf1e5757d23bd7f  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 3fbee69c55 (drive.py, paths.json, static_checks.py)

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=d336f6adce189512bbf1e5757d23bd7f installed_md5=d336f6adce189512bbf1e5757d23bd7f |
| C08 | icon_to_first_screen | FAIL | REFUSED_ACTIVITY in 26468 ms; scrolled 3; missing: طابور النهاردة; START lines: 2 |
| C09 | patient_row_to_file | FAIL | pre-step failed: label المرضى not on screen |
| C10 | new_booking | FAIL | pre-step failed: label الحجوزات not on screen |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | FAIL | pre-step failed: label المزيد not on screen |
| C23 | supplies_screen | FAIL | pre-step failed: label المزيد not on screen |
| C24 | settings_screen | FAIL | pre-step failed: label المزيد not on screen |
| C25 | booking_row_actions | FAIL | pre-step failed: label الحجوزات not on screen |
| C17 | bottom_nav_matches_spec | FAIL | nav []; missing from the spec's 5 tabs: ['الرئيسية', 'الحجوزات', 'المرضى', 'التقارير', 'المزيد'] |
| C19 | prescription_screen | NOT-TESTED | could not reach the prescription list: «المزيد» is not on screen after scrolling |
| C19b | prescription_prints_to_pdf | NOT-TESTED | the prescription screen was not reached, so printing could not start |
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
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 2568 ms; cloud: no ClinicCloud line |
| C08r2 | icon_to_first_screen (round 2) | FAIL | REFUSED_ACTIVITY in 27422 ms; scrolled 3; missing: طابور النهاردة; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: label المرضى not on screen |
| C10r2 | new_booking | FAIL | pre-step failed: label الحجوزات not on screen |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen | FAIL | pre-step failed: label المزيد not on screen |
| C23r2 | supplies_screen | FAIL | pre-step failed: label المزيد not on screen |
| C24r2 | settings_screen | FAIL | pre-step failed: label المزيد not on screen |
| C25r2 | booking_row_actions | FAIL | pre-step failed: label الحجوزات not on screen |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C20/verdict.json, C20/shot_before.png, C20/shot_450ms.png, C20/shot_after.png, C30/verdict.json, C30/verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.5 |
| C08 | 66.8 |
| C09 | 63.4 |
| C10 | 62.3 |
| C11 | 87.3 |
| C22 | 62.0 |
| C23 | 61.5 |
| C24 | 61.7 |
| C25 | 61.3 |
| C17 | 57.2 |
| C19 | 82.2 |
| C19b | 0.0 |
| C20a | 82.0 |
| C20b | 0.0 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 84.3 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 195.9 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C30a | 12.2 |
| C30b | 0.0 |
| C08r2 | 53.7 |
| C09r2 | 61.2 |
| C10r2 | 60.6 |
| C11r2 | 86.4 |
| C22r2 | 61.7 |
| C23r2 | 61.0 |
| C24r2 | 61.5 |
| C25r2 | 61.2 |
| C14 | 0.3 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 1554.5 |

## Evidence

- C08 FAIL: C08
- C09 FAIL: C09
- C10 FAIL: C10
- C11 FAIL: C11
- C22 FAIL: C22
- C23 FAIL: C23
- C24 FAIL: C24
- C25 FAIL: C25
- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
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
- C30a PASS: C30
- C30b PASS: C30
- C08r2 FAIL: C08r2
- C09r2 FAIL: C09r2
- C10r2 FAIL: C10r2
- C11r2 FAIL: C11r2
- C22r2 FAIL: C22r2
- C23r2 FAIL: C23r2
- C24r2 FAIL: C24r2
- C25r2 FAIL: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 2 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 2 failed, 17 not tested (0 of them unmeasurable here: none), 17 gaps
::notice::gate: 21 checks, 10 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 2 failed, 14 not tested (0 of them unmeasurable here: none), 14 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 44 checks, 19 failed, 19 not tested (0 of them unmeasurable here: none), 19 gaps
