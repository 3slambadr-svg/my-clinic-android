# gate — db1f5b15a670161b30e46681ac049d65186e3bad

## gate-evidence-db1f5b15a670161b30e46681ac049d65186e3bad-api29-flow
RUN 51689286304  commit db1f5b15a670  gate 9ea6fc7d14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit db1f5b15a670  apk md5 b059e70b96446f9e182b8beef3acb1be  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 9ea6fc7d14 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=b059e70b96446f9e182b8beef3acb1be installed_md5=b059e70b96446f9e182b8beef3acb1be |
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
| C06 | 2.8 |
| C17 | 21.3 |
| C19 | 18.8 |
| C19b | 76.4 |
| C14 | 0.3 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 119.9 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-db1f5b15a670161b30e46681ac049d65186e3bad-api29-money
RUN 51689286304  commit db1f5b15a670  gate 9ea6fc7d14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit db1f5b15a670  apk md5 b059e70b96446f9e182b8beef3acb1be  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 9ea6fc7d14 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=b059e70b96446f9e182b8beef3acb1be installed_md5=b059e70b96446f9e182b8beef3acb1be |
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
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 750 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 21/12/2026 | حشو | +400 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 750 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 21/12/2026 | حشو | +400 |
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
| C20a | 109.0 |
| C20b | 1.2 |
| C20c | 2.5 |
| C20d | 13.8 |
| C20e | 13.8 |
| C20f | 13.7 |
| C20g | 56.8 |
| C20h | 75.4 |
| C21a | 18.7 |
| C21b | 10.2 |
| C21c | 6.9 |
| C21d | 10.8 |
| C21e | 12.2 |
| C21f | 0.0 |
| C12 | 118.4 |
| C12b | 20.1 |
| C12c | 19.5 |
| C12d | 16.1 |
| C14 | 0.3 |
| C18 | 0.1 |
| C15 | 0.0 |
| total in the walk | 523.3 |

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

## gate-evidence-db1f5b15a670161b30e46681ac049d65186e3bad-api29-paths
RUN 51689286304  commit db1f5b15a670  gate 9ea6fc7d14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit db1f5b15a670  apk md5 b059e70b96446f9e182b8beef3acb1be  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 9ea6fc7d14 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=b059e70b96446f9e182b8beef3acb1be installed_md5=b059e70b96446f9e182b8beef3acb1be |
| C08 | icon_to_first_screen | PASS | OPENED in 1261 ms; START lines: 3 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1226 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1254 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1207 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1286 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1227 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C25 | booking_row_actions | FAIL | «كريم عبد الله» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1701 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1232 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1242 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1213 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1207 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1214 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1200 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1207 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C08 | 39.9 |
| C09 | 17.7 |
| C10 | 21.5 |
| C11 | 15.0 |
| C22 | 21.2 |
| C23 | 21.0 |
| C24 | 24.8 |
| C25 | 38.9 |
| C08r2 | 14.7 |
| C09r2 | 17.2 |
| C10r2 | 21.2 |
| C11r2 | 14.7 |
| C22r2 | 20.8 |
| C23r2 | 21.0 |
| C24r2 | 24.8 |
| C25r2 | 21.1 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 359.8 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C22 PASS: C22
- C23 PASS: C23
- C24 PASS: C24
- C25 FAIL: C25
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

## gate-evidence-db1f5b15a670161b30e46681ac049d65186e3bad-api30-flow
RUN 51689286304  commit db1f5b15a670  gate 9ea6fc7d14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit db1f5b15a670  apk md5 b059e70b96446f9e182b8beef3acb1be  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 9ea6fc7d14 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=b059e70b96446f9e182b8beef3acb1be installed_md5=b059e70b96446f9e182b8beef3acb1be |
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
| C06 | 2.7 |
| C17 | 28.1 |
| C19 | 35.7 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 66.9 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-db1f5b15a670161b30e46681ac049d65186e3bad-api30-money
RUN 51689286304  commit db1f5b15a670  gate 9ea6fc7d14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit db1f5b15a670  apk md5 b059e70b96446f9e182b8beef3acb1be  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 9ea6fc7d14 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=b059e70b96446f9e182b8beef3acb1be installed_md5=b059e70b96446f9e182b8beef3acb1be |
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
| C06 | 3.0 |
| C20a | 47.7 |
| C20b | 0.0 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 53.8 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 158.9 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 263.8 |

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

## gate-evidence-db1f5b15a670161b30e46681ac049d65186e3bad-api30-paths
RUN 51689286304  commit db1f5b15a670  gate 9ea6fc7d14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit db1f5b15a670  apk md5 b059e70b96446f9e182b8beef3acb1be  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 9ea6fc7d14 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=b059e70b96446f9e182b8beef3acb1be installed_md5=b059e70b96446f9e182b8beef3acb1be |
| C08 | icon_to_first_screen | PASS | OPENED in 2391 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1549 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 20151 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C25 | booking_row_actions | FAIL | «كريم عبد الله» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1705 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1545 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 20089 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1538 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 7.6 |
| C08 | 28.1 |
| C09 | 26.7 |
| C10 | 22.1 |
| C11 | 52.8 |
| C22 | 26.2 |
| C23 | 26.2 |
| C24 | 26.1 |
| C25 | 44.8 |
| C08r2 | 16.5 |
| C09r2 | 25.8 |
| C10r2 | 22.1 |
| C11r2 | 52.4 |
| C22r2 | 26.2 |
| C23r2 | 26.4 |
| C24r2 | 26.3 |
| C25r2 | 21.8 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 478.5 |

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
- C25r2 PASS: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-db1f5b15a670161b30e46681ac049d65186e3bad-api34-flow
RUN 51689286304  commit db1f5b15a670  gate 9ea6fc7d14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit db1f5b15a670  apk md5 b059e70b96446f9e182b8beef3acb1be  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 9ea6fc7d14 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=b059e70b96446f9e182b8beef3acb1be installed_md5=b059e70b96446f9e182b8beef3acb1be |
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
| C06 | 2.2 |
| C17 | 33.8 |
| C19 | 27.2 |
| C19b | 99.9 |
| C14 | 0.3 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 163.7 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-db1f5b15a670161b30e46681ac049d65186e3bad-api34-money
RUN 51689286304  commit db1f5b15a670  gate 9ea6fc7d14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit db1f5b15a670  apk md5 b059e70b96446f9e182b8beef3acb1be  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 9ea6fc7d14 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=b059e70b96446f9e182b8beef3acb1be installed_md5=b059e70b96446f9e182b8beef3acb1be |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | FAIL | after delete: balance 150.0 (was 200.0), rows 1 -> 1 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1313) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 750 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 750 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 21/12/2026 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 750 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 750 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 21/12/2026 |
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
| C06 | 3.2 |
| C20a | 162.1 |
| C20b | 2.1 |
| C20c | 4.5 |
| C20d | 20.2 |
| C20e | 20.1 |
| C20f | 20.2 |
| C20g | 82.2 |
| C20h | 111.1 |
| C21a | 28.2 |
| C21b | 16.3 |
| C21c | 11.1 |
| C21d | 16.0 |
| C21e | 18.9 |
| C21f | 0.0 |
| C12 | 149.3 |
| C12b | 27.5 |
| C12c | 25.2 |
| C12d | 20.7 |
| C14 | 0.5 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 739.6 |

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

## gate-evidence-db1f5b15a670161b30e46681ac049d65186e3bad-api34-paths
RUN 51689286304  commit db1f5b15a670  gate 9ea6fc7d14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit db1f5b15a670  apk md5 b059e70b96446f9e182b8beef3acb1be  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 9ea6fc7d14 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=b059e70b96446f9e182b8beef3acb1be installed_md5=b059e70b96446f9e182b8beef3acb1be |
| C08 | icon_to_first_screen | PASS | OPENED in 26322 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2217 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2144 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2048 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2094 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2085 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2031 ms |
| C25 | booking_row_actions | FAIL | «كريم عبد الله» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 27511 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2071 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2025 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2040 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2055 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2061 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2019 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2008 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.1 |
| C08 | 51.4 |
| C09 | 30.2 |
| C10 | 33.6 |
| C11 | 22.5 |
| C22 | 32.4 |
| C23 | 32.3 |
| C24 | 37.7 |
| C25 | 55.2 |
| C08r2 | 48.2 |
| C09r2 | 53.6 |
| C10r2 | 33.3 |
| C11r2 | 22.3 |
| C22r2 | 32.2 |
| C23r2 | 32.2 |
| C24r2 | 37.6 |
| C25r2 | 32.3 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 590.5 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C22 PASS: C22
- C23 PASS: C23
- C24 PASS: C24
- C25 FAIL: C25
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

## gate-evidence-db1f5b15a670161b30e46681ac049d65186e3bad-real
RUN 51689286304  commit db1f5b15a670  gate 9ea6fc7d14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit db1f5b15a670  apk md5 none  versionName none  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 9ea6fc7d14 (drive.py, paths.json, static_checks.py)

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C01b | apk_present | FAIL | TRACE_APK is '' and does not exist, so nothing could be installed |

## Time

| check | seconds |
|---|---|
| C01b | 0.0 |
| total in the walk | 0.0 |

## Evidence


## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 2 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 21 checks, 1 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 3 failed, 16 not tested (0 of them unmeasurable here: none), 16 gaps
::notice::gate: 21 checks, 11 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 2 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 21 checks, 1 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
