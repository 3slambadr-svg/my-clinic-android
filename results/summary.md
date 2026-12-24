# gate — d5b5f36ee0047a96393c6fe775eb3ce64610d702

## gate-evidence-d5b5f36ee0047a96393c6fe775eb3ce64610d702-api29-flow
RUN 51678475000  commit d5b5f36ee004  gate f48482ad3e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit d5b5f36ee004  apk md5 e0d91ea8f787972a185954e952da5a9d  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 f48482ad3e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e0d91ea8f787972a185954e952da5a9d installed_md5=e0d91ea8f787972a185954e952da5a9d |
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
| C06 | 7.5 |
| C17 | 41.0 |
| C19 | 26.5 |
| C19b | 81.4 |
| C14 | 0.3 |
| C18 | 0.4 |
| C15 | 0.0 |
| total in the walk | 157.1 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-d5b5f36ee0047a96393c6fe775eb3ce64610d702-api29-money
RUN 51678475000  commit d5b5f36ee004  gate f48482ad3e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit d5b5f36ee004  apk md5 e0d91ea8f787972a185954e952da5a9d  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 f48482ad3e (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e0d91ea8f787972a185954e952da5a9d installed_md5=e0d91ea8f787972a185954e952da5a9d |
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
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 750 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 750 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 21/12/2026 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 750 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 750 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 21/12/2026 |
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
| C06 | 4.4 |
| C20a | 139.6 |
| C20b | 1.2 |
| C20c | 2.7 |
| C20d | 14.6 |
| C20e | 14.4 |
| C20f | 14.5 |
| C20g | 60.1 |
| C20h | 80.5 |
| C21a | 19.9 |
| C21b | 10.8 |
| C21c | 7.5 |
| C21d | 11.4 |
| C21e | 12.8 |
| C21f | 0.0 |
| C12 | 122.8 |
| C12b | 9.4 |
| C12c | 21.9 |
| C12d | 18.3 |
| C14 | 0.4 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 567.4 |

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

## gate-evidence-d5b5f36ee0047a96393c6fe775eb3ce64610d702-api29-paths
RUN 51678475000  commit d5b5f36ee004  gate f48482ad3e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit d5b5f36ee004  apk md5 e0d91ea8f787972a185954e952da5a9d  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 f48482ad3e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e0d91ea8f787972a185954e952da5a9d installed_md5=e0d91ea8f787972a185954e952da5a9d |
| C08 | icon_to_first_screen | PASS | OPENED in 3518 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1401 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1381 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1240 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1258 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1235 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1220 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1247 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1852 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1265 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1224 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1216 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1255 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1225 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1220 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1225 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.0 |
| C08 | 26.6 |
| C09 | 24.8 |
| C10 | 25.2 |
| C11 | 15.1 |
| C22 | 22.0 |
| C23 | 21.5 |
| C24 | 25.4 |
| C25 | 21.3 |
| C08r2 | 15.0 |
| C09r2 | 17.6 |
| C10r2 | 21.8 |
| C11r2 | 14.9 |
| C22r2 | 21.4 |
| C23r2 | 21.2 |
| C24r2 | 25.4 |
| C25r2 | 21.4 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 347.0 |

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

## gate-evidence-d5b5f36ee0047a96393c6fe775eb3ce64610d702-api30-flow
RUN 51678475000  commit d5b5f36ee004  gate f48482ad3e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit d5b5f36ee004  apk md5 e0d91ea8f787972a185954e952da5a9d  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 f48482ad3e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e0d91ea8f787972a185954e952da5a9d installed_md5=e0d91ea8f787972a185954e952da5a9d |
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
| C06 | 2.0 |
| C17 | 28.9 |
| C19 | 35.7 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 67.0 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-d5b5f36ee0047a96393c6fe775eb3ce64610d702-api30-money
RUN 51678475000  commit d5b5f36ee004  gate f48482ad3e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit d5b5f36ee004  apk md5 e0d91ea8f787972a185954e952da5a9d  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 f48482ad3e (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e0d91ea8f787972a185954e952da5a9d installed_md5=e0d91ea8f787972a185954e952da5a9d |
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
| C06 | 4.7 |
| C20a | 52.5 |
| C20b | 0.0 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 56.5 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 165.5 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.3 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 279.8 |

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

## gate-evidence-d5b5f36ee0047a96393c6fe775eb3ce64610d702-api30-paths
RUN 51678475000  commit d5b5f36ee004  gate f48482ad3e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit d5b5f36ee004  apk md5 e0d91ea8f787972a185954e952da5a9d  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 f48482ad3e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e0d91ea8f787972a185954e952da5a9d installed_md5=e0d91ea8f787972a185954e952da5a9d |
| C08 | icon_to_first_screen | PASS | OPENED in 1981 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1532 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 21999 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1516 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1605 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1529 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 22020 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1532 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.3 |
| C08 | 29.4 |
| C09 | 25.4 |
| C10 | 21.7 |
| C11 | 54.1 |
| C22 | 25.9 |
| C23 | 25.7 |
| C24 | 25.8 |
| C25 | 21.4 |
| C08r2 | 15.4 |
| C09r2 | 25.0 |
| C10r2 | 21.5 |
| C11r2 | 53.9 |
| C22r2 | 25.7 |
| C23r2 | 25.8 |
| C24r2 | 25.9 |
| C25r2 | 21.5 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 447.8 |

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

## gate-evidence-d5b5f36ee0047a96393c6fe775eb3ce64610d702-api34-flow
RUN 51678475000  commit d5b5f36ee004  gate f48482ad3e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit d5b5f36ee004  apk md5 e0d91ea8f787972a185954e952da5a9d  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 f48482ad3e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e0d91ea8f787972a185954e952da5a9d installed_md5=e0d91ea8f787972a185954e952da5a9d |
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
| C06 | 4.8 |
| C17 | 99.1 |
| C19 | 149.6 |
| C19b | 0.0 |
| C14 | 0.3 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 254.1 |

## Evidence

- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-d5b5f36ee0047a96393c6fe775eb3ce64610d702-api34-money
RUN 51678475000  commit d5b5f36ee004  gate f48482ad3e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit d5b5f36ee004  apk md5 e0d91ea8f787972a185954e952da5a9d  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 f48482ad3e (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e0d91ea8f787972a185954e952da5a9d installed_md5=e0d91ea8f787972a185954e952da5a9d |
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
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 750 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 21/12/2026 | حشو | +400 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 750 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 21/12/2026 | حشو | +400 |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message, and the emulator's fingerprint sensor reports no enrolled print(s) after enrolment was attempted, so a system prompt cannot be raised here. The biometric prompt has to be verified on his phone. Last steps: pin submit -> no button matched; screen changed: yes || 03_after_pin -> on screen: Set up Pixel Imprint | Use your fingerprint to unlock your device or verify it’s you, like when you sign in to apps or approve a purchase | How it works  || enrolment stopped at its ceiling before the sensor stage. Screens and the full log: results/C12/enroll/ |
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
| C06 | 3.9 |
| C20a | 154.1 |
| C20b | 2.1 |
| C20c | 4.4 |
| C20d | 20.1 |
| C20e | 20.0 |
| C20f | 20.0 |
| C20g | 82.3 |
| C20h | 108.6 |
| C21a | 28.0 |
| C21b | 16.2 |
| C21c | 10.5 |
| C21d | 16.2 |
| C21e | 18.8 |
| C21f | 0.0 |
| C12 | 146.6 |
| C12b | 11.4 |
| C12c | 24.3 |
| C12d | 20.0 |
| C14 | 0.5 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 708.2 |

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

## gate-evidence-d5b5f36ee0047a96393c6fe775eb3ce64610d702-api34-paths
RUN 51678475000  commit d5b5f36ee004  gate f48482ad3e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit d5b5f36ee004  apk md5 e0d91ea8f787972a185954e952da5a9d  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 f48482ad3e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e0d91ea8f787972a185954e952da5a9d installed_md5=e0d91ea8f787972a185954e952da5a9d |
| C08 | icon_to_first_screen | PASS | OPENED in 26637 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2220 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2043 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2069 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2081 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2086 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2056 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2029 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25269 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2092 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2026 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2055 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2077 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2113 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2059 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2045 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.7 |
| C08 | 49.1 |
| C09 | 58.4 |
| C10 | 33.5 |
| C11 | 22.3 |
| C22 | 32.5 |
| C23 | 32.6 |
| C24 | 38.1 |
| C25 | 33.1 |
| C08r2 | 46.3 |
| C09r2 | 54.1 |
| C10r2 | 33.4 |
| C11r2 | 22.2 |
| C22r2 | 32.5 |
| C23r2 | 32.4 |
| C24r2 | 38.0 |
| C25r2 | 32.7 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 594.3 |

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

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 2 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 3 failed, 16 not tested (0 of them unmeasurable here: none), 16 gaps
::notice::gate: 21 checks, 10 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 1 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 2 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
