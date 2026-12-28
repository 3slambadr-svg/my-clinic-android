# gate — a83475ea5936ef7c2e8be68a82d083be822785a2

## gate-evidence-a83475ea5936ef7c2e8be68a82d083be822785a2-api29-flow
RUN 52364344665  commit a83475ea5936  gate 1b59e9b7d4
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit a83475ea5936  apk md5 59a0459c59ad7ded6233204365bb862c  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 1b59e9b7d4 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=59a0459c59ad7ded6233204365bb862c installed_md5=59a0459c59ad7ded6233204365bb862c |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | NOT-TESTED | could not reach the prescription list through المزيد → الروشتات: a step did not change the screen |
| C19b | prescription_prints_to_pdf | NOT-TESTED | the prescription screen was not reached, so printing could not start |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.9 |
| C17 | 43.8 |
| C19 | 36.1 |
| C19b | 0.0 |
| C14 | 0.5 |
| C18 | 1.1 |
| C31 | 537.7 |
| C15 | 0.0 |
| total in the walk | 625.1 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-a83475ea5936ef7c2e8be68a82d083be822785a2-api29-money
# gate — 542c91aa91eee4d79ee858890f8ef42c729d7c52

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 4.6 |
| C17 | 33.7 |
| C19 | 22.5 |
| C19b | 79.2 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 141.6 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1243) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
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
| C06 | 3.4 |
| C20a | 123.5 |
| C20b | 1.3 |
| C20c | 2.5 |
| C20d | 16.2 |
| C20e | 18.5 |
| C20f | 18.6 |
| C20g | 52.1 |
| C20h | 80.2 |
| C21a | 21.0 |
| C21b | 10.5 |
| C21c | 7.1 |
| C21d | 10.7 |
| C21e | 12.2 |
| C21f | 0.0 |
| C12 | 116.5 |
| C12b | 9.1 |
| C12c | 19.2 |
| C12d | 16.7 |
| C14 | 0.3 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 540.4 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 2210 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1241 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1229 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1165 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1145 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1133 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1161 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1156 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1154 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1164 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1152 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1143 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1172 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.3 |
| C08 | 15.8 |
| C09 | 17.2 |
| C10 | 20.3 |
| C11 | 13.9 |
| C22 | 20.1 |
| C23 | 19.8 |
| C24 | 23.5 |
| C25 | 19.8 |
| C08r2 | 13.0 |
| C09r2 | 16.1 |
| C10r2 | 20.0 |
| C11r2 | 13.8 |
| C22r2 | 19.7 |
| C23r2 | 19.5 |
| C24r2 | 23.6 |
| C25r2 | 19.7 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 299.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 5.0 |
| C17 | 35.3 |
| C19 | 35.9 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 77.6 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 3.3 |
| C20a | 44.7 |
| C20b | 0.5 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 20.7 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 153.9 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 224.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 3356 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 20137 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1541 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1665 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 20169 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1542 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C08 | 30.9 |
| C09 | 28.0 |
| C10 | 22.1 |
| C11 | 52.6 |
| C22 | 26.3 |
| C23 | 26.3 |
| C24 | 26.3 |
| C25 | 21.9 |
| C08r2 | 15.9 |
| C09r2 | 25.7 |
| C10r2 | 22.2 |
| C11r2 | 52.5 |
| C22r2 | 26.3 |
| C23r2 | 26.4 |
| C24r2 | 26.3 |
| C25r2 | 21.9 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 457.9 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1313) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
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
| C06 | 2.7 |
| C20a | 161.8 |
| C20b | 2.2 |
| C20c | 4.2 |
| C20d | 23.6 |
| C20e | 27.6 |
| C20f | 27.6 |
| C20g | 76.1 |
| C20h | 115.0 |
| C21a | 31.8 |
| C21b | 16.2 |
| C21c | 10.7 |
| C21d | 15.7 |
| C21e | 18.6 |
| C21f | 0.0 |
| C12 | 147.1 |
| C12b | 11.5 |
| C12c | 24.2 |
| C12d | 19.7 |
| C14 | 0.4 |
| C18 | 0.6 |
| C15 | 0.4 |
| total in the walk | 737.7 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 26519 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2416 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2089 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2116 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2083 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2087 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2057 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25520 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2124 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2069 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2122 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2088 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2046 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C08 | 59.1 |
| C09 | 31.9 |
| C10 | 35.0 |
| C11 | 23.3 |
| C22 | 33.0 |
| C23 | 32.9 |
| C24 | 38.7 |
| C25 | 33.7 |
| C08r2 | 46.9 |
| C09r2 | 27.7 |
| C10r2 | 34.3 |
| C11r2 | 22.8 |
| C22r2 | 33.0 |
| C23r2 | 33.1 |
| C24r2 | 38.8 |
| C25r2 | 33.5 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 563.2 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-real
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 dc48cdcde74057d0164a76c7676b5470  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=dc48cdcde74057d0164a76c7676b5470 installed_md5=dc48cdcde74057d0164a76c7676b5470 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer_scrolled, try 1 attempt 3) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6511 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.8 |
| C30a | 34.4 |
| C30b | 0.0 |
| C14 | 0.5 |
| C18 | 1.7 |
| C15 | 1.0 |
| total in the walk | 44.4 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 1 failed, 17 not tested (0 of them unmeasurable here: none), 17 gaps
::notice::gate: 21 checks, 10 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 7 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps

## gate-evidence-a83475ea5936ef7c2e8be68a82d083be822785a2-api29-paths
# gate — 542c91aa91eee4d79ee858890f8ef42c729d7c52

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 4.6 |
| C17 | 33.7 |
| C19 | 22.5 |
| C19b | 79.2 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 141.6 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1243) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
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
| C06 | 3.4 |
| C20a | 123.5 |
| C20b | 1.3 |
| C20c | 2.5 |
| C20d | 16.2 |
| C20e | 18.5 |
| C20f | 18.6 |
| C20g | 52.1 |
| C20h | 80.2 |
| C21a | 21.0 |
| C21b | 10.5 |
| C21c | 7.1 |
| C21d | 10.7 |
| C21e | 12.2 |
| C21f | 0.0 |
| C12 | 116.5 |
| C12b | 9.1 |
| C12c | 19.2 |
| C12d | 16.7 |
| C14 | 0.3 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 540.4 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 2210 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1241 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1229 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1165 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1145 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1133 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1161 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1156 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1154 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1164 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1152 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1143 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1172 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.3 |
| C08 | 15.8 |
| C09 | 17.2 |
| C10 | 20.3 |
| C11 | 13.9 |
| C22 | 20.1 |
| C23 | 19.8 |
| C24 | 23.5 |
| C25 | 19.8 |
| C08r2 | 13.0 |
| C09r2 | 16.1 |
| C10r2 | 20.0 |
| C11r2 | 13.8 |
| C22r2 | 19.7 |
| C23r2 | 19.5 |
| C24r2 | 23.6 |
| C25r2 | 19.7 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 299.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 5.0 |
| C17 | 35.3 |
| C19 | 35.9 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 77.6 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 3.3 |
| C20a | 44.7 |
| C20b | 0.5 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 20.7 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 153.9 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 224.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 3356 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 20137 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1541 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1665 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 20169 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1542 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C08 | 30.9 |
| C09 | 28.0 |
| C10 | 22.1 |
| C11 | 52.6 |
| C22 | 26.3 |
| C23 | 26.3 |
| C24 | 26.3 |
| C25 | 21.9 |
| C08r2 | 15.9 |
| C09r2 | 25.7 |
| C10r2 | 22.2 |
| C11r2 | 52.5 |
| C22r2 | 26.3 |
| C23r2 | 26.4 |
| C24r2 | 26.3 |
| C25r2 | 21.9 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 457.9 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1313) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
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
| C06 | 2.7 |
| C20a | 161.8 |
| C20b | 2.2 |
| C20c | 4.2 |
| C20d | 23.6 |
| C20e | 27.6 |
| C20f | 27.6 |
| C20g | 76.1 |
| C20h | 115.0 |
| C21a | 31.8 |
| C21b | 16.2 |
| C21c | 10.7 |
| C21d | 15.7 |
| C21e | 18.6 |
| C21f | 0.0 |
| C12 | 147.1 |
| C12b | 11.5 |
| C12c | 24.2 |
| C12d | 19.7 |
| C14 | 0.4 |
| C18 | 0.6 |
| C15 | 0.4 |
| total in the walk | 737.7 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 26519 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2416 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2089 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2116 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2083 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2087 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2057 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25520 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2124 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2069 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2122 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2088 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2046 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C08 | 59.1 |
| C09 | 31.9 |
| C10 | 35.0 |
| C11 | 23.3 |
| C22 | 33.0 |
| C23 | 32.9 |
| C24 | 38.7 |
| C25 | 33.7 |
| C08r2 | 46.9 |
| C09r2 | 27.7 |
| C10r2 | 34.3 |
| C11r2 | 22.8 |
| C22r2 | 33.0 |
| C23r2 | 33.1 |
| C24r2 | 38.8 |
| C25r2 | 33.5 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 563.2 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-real
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 dc48cdcde74057d0164a76c7676b5470  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=dc48cdcde74057d0164a76c7676b5470 installed_md5=dc48cdcde74057d0164a76c7676b5470 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer_scrolled, try 1 attempt 3) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6511 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.8 |
| C30a | 34.4 |
| C30b | 0.0 |
| C14 | 0.5 |
| C18 | 1.7 |
| C15 | 1.0 |
| total in the walk | 44.4 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 1 failed, 17 not tested (0 of them unmeasurable here: none), 17 gaps
::notice::gate: 21 checks, 10 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 7 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps

## gate-evidence-a83475ea5936ef7c2e8be68a82d083be822785a2-api30-flow
# gate — 542c91aa91eee4d79ee858890f8ef42c729d7c52

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 4.6 |
| C17 | 33.7 |
| C19 | 22.5 |
| C19b | 79.2 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 141.6 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1243) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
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
| C06 | 3.4 |
| C20a | 123.5 |
| C20b | 1.3 |
| C20c | 2.5 |
| C20d | 16.2 |
| C20e | 18.5 |
| C20f | 18.6 |
| C20g | 52.1 |
| C20h | 80.2 |
| C21a | 21.0 |
| C21b | 10.5 |
| C21c | 7.1 |
| C21d | 10.7 |
| C21e | 12.2 |
| C21f | 0.0 |
| C12 | 116.5 |
| C12b | 9.1 |
| C12c | 19.2 |
| C12d | 16.7 |
| C14 | 0.3 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 540.4 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 2210 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1241 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1229 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1165 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1145 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1133 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1161 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1156 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1154 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1164 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1152 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1143 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1172 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.3 |
| C08 | 15.8 |
| C09 | 17.2 |
| C10 | 20.3 |
| C11 | 13.9 |
| C22 | 20.1 |
| C23 | 19.8 |
| C24 | 23.5 |
| C25 | 19.8 |
| C08r2 | 13.0 |
| C09r2 | 16.1 |
| C10r2 | 20.0 |
| C11r2 | 13.8 |
| C22r2 | 19.7 |
| C23r2 | 19.5 |
| C24r2 | 23.6 |
| C25r2 | 19.7 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 299.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 5.0 |
| C17 | 35.3 |
| C19 | 35.9 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 77.6 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 3.3 |
| C20a | 44.7 |
| C20b | 0.5 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 20.7 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 153.9 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 224.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 3356 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 20137 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1541 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1665 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 20169 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1542 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C08 | 30.9 |
| C09 | 28.0 |
| C10 | 22.1 |
| C11 | 52.6 |
| C22 | 26.3 |
| C23 | 26.3 |
| C24 | 26.3 |
| C25 | 21.9 |
| C08r2 | 15.9 |
| C09r2 | 25.7 |
| C10r2 | 22.2 |
| C11r2 | 52.5 |
| C22r2 | 26.3 |
| C23r2 | 26.4 |
| C24r2 | 26.3 |
| C25r2 | 21.9 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 457.9 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1313) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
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
| C06 | 2.7 |
| C20a | 161.8 |
| C20b | 2.2 |
| C20c | 4.2 |
| C20d | 23.6 |
| C20e | 27.6 |
| C20f | 27.6 |
| C20g | 76.1 |
| C20h | 115.0 |
| C21a | 31.8 |
| C21b | 16.2 |
| C21c | 10.7 |
| C21d | 15.7 |
| C21e | 18.6 |
| C21f | 0.0 |
| C12 | 147.1 |
| C12b | 11.5 |
| C12c | 24.2 |
| C12d | 19.7 |
| C14 | 0.4 |
| C18 | 0.6 |
| C15 | 0.4 |
| total in the walk | 737.7 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 26519 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2416 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2089 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2116 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2083 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2087 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2057 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25520 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2124 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2069 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2122 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2088 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2046 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C08 | 59.1 |
| C09 | 31.9 |
| C10 | 35.0 |
| C11 | 23.3 |
| C22 | 33.0 |
| C23 | 32.9 |
| C24 | 38.7 |
| C25 | 33.7 |
| C08r2 | 46.9 |
| C09r2 | 27.7 |
| C10r2 | 34.3 |
| C11r2 | 22.8 |
| C22r2 | 33.0 |
| C23r2 | 33.1 |
| C24r2 | 38.8 |
| C25r2 | 33.5 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 563.2 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-real
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 dc48cdcde74057d0164a76c7676b5470  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=dc48cdcde74057d0164a76c7676b5470 installed_md5=dc48cdcde74057d0164a76c7676b5470 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer_scrolled, try 1 attempt 3) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6511 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.8 |
| C30a | 34.4 |
| C30b | 0.0 |
| C14 | 0.5 |
| C18 | 1.7 |
| C15 | 1.0 |
| total in the walk | 44.4 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 1 failed, 17 not tested (0 of them unmeasurable here: none), 17 gaps
::notice::gate: 21 checks, 10 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 7 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps

## gate-evidence-a83475ea5936ef7c2e8be68a82d083be822785a2-api30-money
# gate — 542c91aa91eee4d79ee858890f8ef42c729d7c52

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 4.6 |
| C17 | 33.7 |
| C19 | 22.5 |
| C19b | 79.2 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 141.6 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1243) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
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
| C06 | 3.4 |
| C20a | 123.5 |
| C20b | 1.3 |
| C20c | 2.5 |
| C20d | 16.2 |
| C20e | 18.5 |
| C20f | 18.6 |
| C20g | 52.1 |
| C20h | 80.2 |
| C21a | 21.0 |
| C21b | 10.5 |
| C21c | 7.1 |
| C21d | 10.7 |
| C21e | 12.2 |
| C21f | 0.0 |
| C12 | 116.5 |
| C12b | 9.1 |
| C12c | 19.2 |
| C12d | 16.7 |
| C14 | 0.3 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 540.4 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 2210 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1241 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1229 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1165 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1145 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1133 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1161 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1156 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1154 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1164 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1152 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1143 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1172 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.3 |
| C08 | 15.8 |
| C09 | 17.2 |
| C10 | 20.3 |
| C11 | 13.9 |
| C22 | 20.1 |
| C23 | 19.8 |
| C24 | 23.5 |
| C25 | 19.8 |
| C08r2 | 13.0 |
| C09r2 | 16.1 |
| C10r2 | 20.0 |
| C11r2 | 13.8 |
| C22r2 | 19.7 |
| C23r2 | 19.5 |
| C24r2 | 23.6 |
| C25r2 | 19.7 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 299.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 5.0 |
| C17 | 35.3 |
| C19 | 35.9 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 77.6 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 3.3 |
| C20a | 44.7 |
| C20b | 0.5 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 20.7 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 153.9 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 224.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 3356 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 20137 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1541 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1665 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 20169 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1542 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C08 | 30.9 |
| C09 | 28.0 |
| C10 | 22.1 |
| C11 | 52.6 |
| C22 | 26.3 |
| C23 | 26.3 |
| C24 | 26.3 |
| C25 | 21.9 |
| C08r2 | 15.9 |
| C09r2 | 25.7 |
| C10r2 | 22.2 |
| C11r2 | 52.5 |
| C22r2 | 26.3 |
| C23r2 | 26.4 |
| C24r2 | 26.3 |
| C25r2 | 21.9 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 457.9 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1313) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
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
| C06 | 2.7 |
| C20a | 161.8 |
| C20b | 2.2 |
| C20c | 4.2 |
| C20d | 23.6 |
| C20e | 27.6 |
| C20f | 27.6 |
| C20g | 76.1 |
| C20h | 115.0 |
| C21a | 31.8 |
| C21b | 16.2 |
| C21c | 10.7 |
| C21d | 15.7 |
| C21e | 18.6 |
| C21f | 0.0 |
| C12 | 147.1 |
| C12b | 11.5 |
| C12c | 24.2 |
| C12d | 19.7 |
| C14 | 0.4 |
| C18 | 0.6 |
| C15 | 0.4 |
| total in the walk | 737.7 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 26519 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2416 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2089 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2116 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2083 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2087 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2057 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25520 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2124 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2069 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2122 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2088 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2046 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C08 | 59.1 |
| C09 | 31.9 |
| C10 | 35.0 |
| C11 | 23.3 |
| C22 | 33.0 |
| C23 | 32.9 |
| C24 | 38.7 |
| C25 | 33.7 |
| C08r2 | 46.9 |
| C09r2 | 27.7 |
| C10r2 | 34.3 |
| C11r2 | 22.8 |
| C22r2 | 33.0 |
| C23r2 | 33.1 |
| C24r2 | 38.8 |
| C25r2 | 33.5 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 563.2 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-real
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 dc48cdcde74057d0164a76c7676b5470  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=dc48cdcde74057d0164a76c7676b5470 installed_md5=dc48cdcde74057d0164a76c7676b5470 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer_scrolled, try 1 attempt 3) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6511 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.8 |
| C30a | 34.4 |
| C30b | 0.0 |
| C14 | 0.5 |
| C18 | 1.7 |
| C15 | 1.0 |
| total in the walk | 44.4 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 1 failed, 17 not tested (0 of them unmeasurable here: none), 17 gaps
::notice::gate: 21 checks, 10 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 7 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps

## gate-evidence-a83475ea5936ef7c2e8be68a82d083be822785a2-api30-paths
# gate — 542c91aa91eee4d79ee858890f8ef42c729d7c52

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 4.6 |
| C17 | 33.7 |
| C19 | 22.5 |
| C19b | 79.2 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 141.6 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1243) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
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
| C06 | 3.4 |
| C20a | 123.5 |
| C20b | 1.3 |
| C20c | 2.5 |
| C20d | 16.2 |
| C20e | 18.5 |
| C20f | 18.6 |
| C20g | 52.1 |
| C20h | 80.2 |
| C21a | 21.0 |
| C21b | 10.5 |
| C21c | 7.1 |
| C21d | 10.7 |
| C21e | 12.2 |
| C21f | 0.0 |
| C12 | 116.5 |
| C12b | 9.1 |
| C12c | 19.2 |
| C12d | 16.7 |
| C14 | 0.3 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 540.4 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 2210 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1241 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1229 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1165 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1145 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1133 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1161 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1156 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1154 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1164 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1152 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1143 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1172 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.3 |
| C08 | 15.8 |
| C09 | 17.2 |
| C10 | 20.3 |
| C11 | 13.9 |
| C22 | 20.1 |
| C23 | 19.8 |
| C24 | 23.5 |
| C25 | 19.8 |
| C08r2 | 13.0 |
| C09r2 | 16.1 |
| C10r2 | 20.0 |
| C11r2 | 13.8 |
| C22r2 | 19.7 |
| C23r2 | 19.5 |
| C24r2 | 23.6 |
| C25r2 | 19.7 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 299.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 5.0 |
| C17 | 35.3 |
| C19 | 35.9 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 77.6 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 3.3 |
| C20a | 44.7 |
| C20b | 0.5 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 20.7 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 153.9 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 224.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 3356 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 20137 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1541 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1665 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 20169 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1542 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C08 | 30.9 |
| C09 | 28.0 |
| C10 | 22.1 |
| C11 | 52.6 |
| C22 | 26.3 |
| C23 | 26.3 |
| C24 | 26.3 |
| C25 | 21.9 |
| C08r2 | 15.9 |
| C09r2 | 25.7 |
| C10r2 | 22.2 |
| C11r2 | 52.5 |
| C22r2 | 26.3 |
| C23r2 | 26.4 |
| C24r2 | 26.3 |
| C25r2 | 21.9 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 457.9 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1313) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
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
| C06 | 2.7 |
| C20a | 161.8 |
| C20b | 2.2 |
| C20c | 4.2 |
| C20d | 23.6 |
| C20e | 27.6 |
| C20f | 27.6 |
| C20g | 76.1 |
| C20h | 115.0 |
| C21a | 31.8 |
| C21b | 16.2 |
| C21c | 10.7 |
| C21d | 15.7 |
| C21e | 18.6 |
| C21f | 0.0 |
| C12 | 147.1 |
| C12b | 11.5 |
| C12c | 24.2 |
| C12d | 19.7 |
| C14 | 0.4 |
| C18 | 0.6 |
| C15 | 0.4 |
| total in the walk | 737.7 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 26519 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2416 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2089 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2116 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2083 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2087 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2057 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25520 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2124 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2069 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2122 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2088 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2046 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C08 | 59.1 |
| C09 | 31.9 |
| C10 | 35.0 |
| C11 | 23.3 |
| C22 | 33.0 |
| C23 | 32.9 |
| C24 | 38.7 |
| C25 | 33.7 |
| C08r2 | 46.9 |
| C09r2 | 27.7 |
| C10r2 | 34.3 |
| C11r2 | 22.8 |
| C22r2 | 33.0 |
| C23r2 | 33.1 |
| C24r2 | 38.8 |
| C25r2 | 33.5 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 563.2 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-real
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 dc48cdcde74057d0164a76c7676b5470  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=dc48cdcde74057d0164a76c7676b5470 installed_md5=dc48cdcde74057d0164a76c7676b5470 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer_scrolled, try 1 attempt 3) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6511 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.8 |
| C30a | 34.4 |
| C30b | 0.0 |
| C14 | 0.5 |
| C18 | 1.7 |
| C15 | 1.0 |
| total in the walk | 44.4 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 1 failed, 17 not tested (0 of them unmeasurable here: none), 17 gaps
::notice::gate: 21 checks, 10 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 7 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps

## gate-evidence-a83475ea5936ef7c2e8be68a82d083be822785a2-api34-flow
# gate — 542c91aa91eee4d79ee858890f8ef42c729d7c52

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 4.6 |
| C17 | 33.7 |
| C19 | 22.5 |
| C19b | 79.2 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 141.6 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1243) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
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
| C06 | 3.4 |
| C20a | 123.5 |
| C20b | 1.3 |
| C20c | 2.5 |
| C20d | 16.2 |
| C20e | 18.5 |
| C20f | 18.6 |
| C20g | 52.1 |
| C20h | 80.2 |
| C21a | 21.0 |
| C21b | 10.5 |
| C21c | 7.1 |
| C21d | 10.7 |
| C21e | 12.2 |
| C21f | 0.0 |
| C12 | 116.5 |
| C12b | 9.1 |
| C12c | 19.2 |
| C12d | 16.7 |
| C14 | 0.3 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 540.4 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 2210 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1241 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1229 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1165 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1145 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1133 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1161 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1156 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1154 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1164 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1152 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1143 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1172 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.3 |
| C08 | 15.8 |
| C09 | 17.2 |
| C10 | 20.3 |
| C11 | 13.9 |
| C22 | 20.1 |
| C23 | 19.8 |
| C24 | 23.5 |
| C25 | 19.8 |
| C08r2 | 13.0 |
| C09r2 | 16.1 |
| C10r2 | 20.0 |
| C11r2 | 13.8 |
| C22r2 | 19.7 |
| C23r2 | 19.5 |
| C24r2 | 23.6 |
| C25r2 | 19.7 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 299.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 5.0 |
| C17 | 35.3 |
| C19 | 35.9 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 77.6 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 3.3 |
| C20a | 44.7 |
| C20b | 0.5 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 20.7 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 153.9 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 224.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 3356 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 20137 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1541 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1665 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 20169 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1542 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C08 | 30.9 |
| C09 | 28.0 |
| C10 | 22.1 |
| C11 | 52.6 |
| C22 | 26.3 |
| C23 | 26.3 |
| C24 | 26.3 |
| C25 | 21.9 |
| C08r2 | 15.9 |
| C09r2 | 25.7 |
| C10r2 | 22.2 |
| C11r2 | 52.5 |
| C22r2 | 26.3 |
| C23r2 | 26.4 |
| C24r2 | 26.3 |
| C25r2 | 21.9 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 457.9 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1313) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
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
| C06 | 2.7 |
| C20a | 161.8 |
| C20b | 2.2 |
| C20c | 4.2 |
| C20d | 23.6 |
| C20e | 27.6 |
| C20f | 27.6 |
| C20g | 76.1 |
| C20h | 115.0 |
| C21a | 31.8 |
| C21b | 16.2 |
| C21c | 10.7 |
| C21d | 15.7 |
| C21e | 18.6 |
| C21f | 0.0 |
| C12 | 147.1 |
| C12b | 11.5 |
| C12c | 24.2 |
| C12d | 19.7 |
| C14 | 0.4 |
| C18 | 0.6 |
| C15 | 0.4 |
| total in the walk | 737.7 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 26519 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2416 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2089 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2116 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2083 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2087 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2057 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25520 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2124 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2069 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2122 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2088 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2046 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C08 | 59.1 |
| C09 | 31.9 |
| C10 | 35.0 |
| C11 | 23.3 |
| C22 | 33.0 |
| C23 | 32.9 |
| C24 | 38.7 |
| C25 | 33.7 |
| C08r2 | 46.9 |
| C09r2 | 27.7 |
| C10r2 | 34.3 |
| C11r2 | 22.8 |
| C22r2 | 33.0 |
| C23r2 | 33.1 |
| C24r2 | 38.8 |
| C25r2 | 33.5 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 563.2 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-real
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 dc48cdcde74057d0164a76c7676b5470  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=dc48cdcde74057d0164a76c7676b5470 installed_md5=dc48cdcde74057d0164a76c7676b5470 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer_scrolled, try 1 attempt 3) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6511 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.8 |
| C30a | 34.4 |
| C30b | 0.0 |
| C14 | 0.5 |
| C18 | 1.7 |
| C15 | 1.0 |
| total in the walk | 44.4 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 1 failed, 17 not tested (0 of them unmeasurable here: none), 17 gaps
::notice::gate: 21 checks, 10 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 7 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps

## gate-evidence-a83475ea5936ef7c2e8be68a82d083be822785a2-api34-money
# gate — 542c91aa91eee4d79ee858890f8ef42c729d7c52

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 4.6 |
| C17 | 33.7 |
| C19 | 22.5 |
| C19b | 79.2 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 141.6 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1243) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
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
| C06 | 3.4 |
| C20a | 123.5 |
| C20b | 1.3 |
| C20c | 2.5 |
| C20d | 16.2 |
| C20e | 18.5 |
| C20f | 18.6 |
| C20g | 52.1 |
| C20h | 80.2 |
| C21a | 21.0 |
| C21b | 10.5 |
| C21c | 7.1 |
| C21d | 10.7 |
| C21e | 12.2 |
| C21f | 0.0 |
| C12 | 116.5 |
| C12b | 9.1 |
| C12c | 19.2 |
| C12d | 16.7 |
| C14 | 0.3 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 540.4 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 2210 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1241 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1229 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1165 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1145 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1133 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1161 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1156 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1154 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1164 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1152 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1143 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1172 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.3 |
| C08 | 15.8 |
| C09 | 17.2 |
| C10 | 20.3 |
| C11 | 13.9 |
| C22 | 20.1 |
| C23 | 19.8 |
| C24 | 23.5 |
| C25 | 19.8 |
| C08r2 | 13.0 |
| C09r2 | 16.1 |
| C10r2 | 20.0 |
| C11r2 | 13.8 |
| C22r2 | 19.7 |
| C23r2 | 19.5 |
| C24r2 | 23.6 |
| C25r2 | 19.7 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 299.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 5.0 |
| C17 | 35.3 |
| C19 | 35.9 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 77.6 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 3.3 |
| C20a | 44.7 |
| C20b | 0.5 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 20.7 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 153.9 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 224.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 3356 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 20137 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1541 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1665 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 20169 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1542 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C08 | 30.9 |
| C09 | 28.0 |
| C10 | 22.1 |
| C11 | 52.6 |
| C22 | 26.3 |
| C23 | 26.3 |
| C24 | 26.3 |
| C25 | 21.9 |
| C08r2 | 15.9 |
| C09r2 | 25.7 |
| C10r2 | 22.2 |
| C11r2 | 52.5 |
| C22r2 | 26.3 |
| C23r2 | 26.4 |
| C24r2 | 26.3 |
| C25r2 | 21.9 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 457.9 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1313) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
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
| C06 | 2.7 |
| C20a | 161.8 |
| C20b | 2.2 |
| C20c | 4.2 |
| C20d | 23.6 |
| C20e | 27.6 |
| C20f | 27.6 |
| C20g | 76.1 |
| C20h | 115.0 |
| C21a | 31.8 |
| C21b | 16.2 |
| C21c | 10.7 |
| C21d | 15.7 |
| C21e | 18.6 |
| C21f | 0.0 |
| C12 | 147.1 |
| C12b | 11.5 |
| C12c | 24.2 |
| C12d | 19.7 |
| C14 | 0.4 |
| C18 | 0.6 |
| C15 | 0.4 |
| total in the walk | 737.7 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 26519 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2416 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2089 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2116 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2083 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2087 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2057 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25520 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2124 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2069 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2122 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2088 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2046 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C08 | 59.1 |
| C09 | 31.9 |
| C10 | 35.0 |
| C11 | 23.3 |
| C22 | 33.0 |
| C23 | 32.9 |
| C24 | 38.7 |
| C25 | 33.7 |
| C08r2 | 46.9 |
| C09r2 | 27.7 |
| C10r2 | 34.3 |
| C11r2 | 22.8 |
| C22r2 | 33.0 |
| C23r2 | 33.1 |
| C24r2 | 38.8 |
| C25r2 | 33.5 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 563.2 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-real
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 dc48cdcde74057d0164a76c7676b5470  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=dc48cdcde74057d0164a76c7676b5470 installed_md5=dc48cdcde74057d0164a76c7676b5470 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer_scrolled, try 1 attempt 3) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6511 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.8 |
| C30a | 34.4 |
| C30b | 0.0 |
| C14 | 0.5 |
| C18 | 1.7 |
| C15 | 1.0 |
| total in the walk | 44.4 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 1 failed, 17 not tested (0 of them unmeasurable here: none), 17 gaps
::notice::gate: 21 checks, 10 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 7 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps

## gate-evidence-a83475ea5936ef7c2e8be68a82d083be822785a2-api34-paths
# gate — 542c91aa91eee4d79ee858890f8ef42c729d7c52

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 4.6 |
| C17 | 33.7 |
| C19 | 22.5 |
| C19b | 79.2 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 141.6 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1243) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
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
| C06 | 3.4 |
| C20a | 123.5 |
| C20b | 1.3 |
| C20c | 2.5 |
| C20d | 16.2 |
| C20e | 18.5 |
| C20f | 18.6 |
| C20g | 52.1 |
| C20h | 80.2 |
| C21a | 21.0 |
| C21b | 10.5 |
| C21c | 7.1 |
| C21d | 10.7 |
| C21e | 12.2 |
| C21f | 0.0 |
| C12 | 116.5 |
| C12b | 9.1 |
| C12c | 19.2 |
| C12d | 16.7 |
| C14 | 0.3 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 540.4 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 2210 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1241 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1229 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1165 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1145 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1133 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1161 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1156 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1154 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1164 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1152 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1143 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1172 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.3 |
| C08 | 15.8 |
| C09 | 17.2 |
| C10 | 20.3 |
| C11 | 13.9 |
| C22 | 20.1 |
| C23 | 19.8 |
| C24 | 23.5 |
| C25 | 19.8 |
| C08r2 | 13.0 |
| C09r2 | 16.1 |
| C10r2 | 20.0 |
| C11r2 | 13.8 |
| C22r2 | 19.7 |
| C23r2 | 19.5 |
| C24r2 | 23.6 |
| C25r2 | 19.7 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 299.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 5.0 |
| C17 | 35.3 |
| C19 | 35.9 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 77.6 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 3.3 |
| C20a | 44.7 |
| C20b | 0.5 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 20.7 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 153.9 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 224.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 3356 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 20137 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1541 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1665 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 20169 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1542 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C08 | 30.9 |
| C09 | 28.0 |
| C10 | 22.1 |
| C11 | 52.6 |
| C22 | 26.3 |
| C23 | 26.3 |
| C24 | 26.3 |
| C25 | 21.9 |
| C08r2 | 15.9 |
| C09r2 | 25.7 |
| C10r2 | 22.2 |
| C11r2 | 52.5 |
| C22r2 | 26.3 |
| C23r2 | 26.4 |
| C24r2 | 26.3 |
| C25r2 | 21.9 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 457.9 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1313) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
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
| C06 | 2.7 |
| C20a | 161.8 |
| C20b | 2.2 |
| C20c | 4.2 |
| C20d | 23.6 |
| C20e | 27.6 |
| C20f | 27.6 |
| C20g | 76.1 |
| C20h | 115.0 |
| C21a | 31.8 |
| C21b | 16.2 |
| C21c | 10.7 |
| C21d | 15.7 |
| C21e | 18.6 |
| C21f | 0.0 |
| C12 | 147.1 |
| C12b | 11.5 |
| C12c | 24.2 |
| C12d | 19.7 |
| C14 | 0.4 |
| C18 | 0.6 |
| C15 | 0.4 |
| total in the walk | 737.7 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 26519 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2416 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2089 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2116 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2083 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2087 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2057 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25520 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2124 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2069 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2122 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2088 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2046 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C08 | 59.1 |
| C09 | 31.9 |
| C10 | 35.0 |
| C11 | 23.3 |
| C22 | 33.0 |
| C23 | 32.9 |
| C24 | 38.7 |
| C25 | 33.7 |
| C08r2 | 46.9 |
| C09r2 | 27.7 |
| C10r2 | 34.3 |
| C11r2 | 22.8 |
| C22r2 | 33.0 |
| C23r2 | 33.1 |
| C24r2 | 38.8 |
| C25r2 | 33.5 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 563.2 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-real
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 dc48cdcde74057d0164a76c7676b5470  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=dc48cdcde74057d0164a76c7676b5470 installed_md5=dc48cdcde74057d0164a76c7676b5470 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer_scrolled, try 1 attempt 3) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6511 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.8 |
| C30a | 34.4 |
| C30b | 0.0 |
| C14 | 0.5 |
| C18 | 1.7 |
| C15 | 1.0 |
| total in the walk | 44.4 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 1 failed, 17 not tested (0 of them unmeasurable here: none), 17 gaps
::notice::gate: 21 checks, 10 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 7 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps

## gate-evidence-a83475ea5936ef7c2e8be68a82d083be822785a2-real
# gate — 542c91aa91eee4d79ee858890f8ef42c729d7c52

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 4.6 |
| C17 | 33.7 |
| C19 | 22.5 |
| C19b | 79.2 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 141.6 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1243) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 | حشو | +400 |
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
| C06 | 3.4 |
| C20a | 123.5 |
| C20b | 1.3 |
| C20c | 2.5 |
| C20d | 16.2 |
| C20e | 18.5 |
| C20f | 18.6 |
| C20g | 52.1 |
| C20h | 80.2 |
| C21a | 21.0 |
| C21b | 10.5 |
| C21c | 7.1 |
| C21d | 10.7 |
| C21e | 12.2 |
| C21f | 0.0 |
| C12 | 116.5 |
| C12b | 9.1 |
| C12c | 19.2 |
| C12d | 16.7 |
| C14 | 0.3 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 540.4 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api29-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 2210 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1241 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1229 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1165 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1145 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1133 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1161 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1156 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1154 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1164 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1152 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1143 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1172 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.3 |
| C08 | 15.8 |
| C09 | 17.2 |
| C10 | 20.3 |
| C11 | 13.9 |
| C22 | 20.1 |
| C23 | 19.8 |
| C24 | 23.5 |
| C25 | 19.8 |
| C08r2 | 13.0 |
| C09r2 | 16.1 |
| C10r2 | 20.0 |
| C11r2 | 13.8 |
| C22r2 | 19.7 |
| C23r2 | 19.5 |
| C24r2 | 23.6 |
| C25r2 | 19.7 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 299.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-flow
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 5.0 |
| C17 | 35.3 |
| C19 | 35.9 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 77.6 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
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
| C06 | 3.3 |
| C20a | 44.7 |
| C20b | 0.5 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 20.7 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 153.9 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.5 |
| C15 | 0.3 |
| total in the walk | 224.1 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api30-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 3356 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 20137 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1541 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1665 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 20169 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 25/12/2026 | حجز جديد |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1542 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C08 | 30.9 |
| C09 | 28.0 |
| C10 | 22.1 |
| C11 | 52.6 |
| C22 | 26.3 |
| C23 | 26.3 |
| C24 | 26.3 |
| C25 | 21.9 |
| C08r2 | 15.9 |
| C09r2 | 25.7 |
| C10r2 | 22.2 |
| C11r2 | 52.5 |
| C22r2 | 26.3 |
| C23r2 | 26.4 |
| C24r2 | 26.3 |
| C25r2 | 21.9 |
| C14 | 0.2 |
| C18 | 0.7 |
| C15 | 0.5 |
| total in the walk | 457.9 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-money
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1313) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | 800 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب | عليه 800 ج.م | بيوريك فاضل كام بعد كل سطر | التاريخ | البيان | المبلغ | الرصيد بعدها | 22/12/2026 |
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
| C06 | 2.7 |
| C20a | 161.8 |
| C20b | 2.2 |
| C20c | 4.2 |
| C20d | 23.6 |
| C20e | 27.6 |
| C20f | 27.6 |
| C20g | 76.1 |
| C20h | 115.0 |
| C21a | 31.8 |
| C21b | 16.2 |
| C21c | 10.7 |
| C21d | 15.7 |
| C21e | 18.6 |
| C21f | 0.0 |
| C12 | 147.1 |
| C12b | 11.5 |
| C12c | 24.2 |
| C12d | 19.7 |
| C14 | 0.4 |
| C18 | 0.6 |
| C15 | 0.4 |
| total in the walk | 737.7 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f PASS: C20
- C20g PASS: C20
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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-api34-paths
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 bbc6708d5f6630bc69311c0249fb64ce  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=bbc6708d5f6630bc69311c0249fb64ce installed_md5=bbc6708d5f6630bc69311c0249fb64ce |
| C08 | icon_to_first_screen | PASS | OPENED in 26519 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2416 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2089 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2116 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2083 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2087 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2057 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25520 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2124 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2069 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2122 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2088 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2046 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C08 | 59.1 |
| C09 | 31.9 |
| C10 | 35.0 |
| C11 | 23.3 |
| C22 | 33.0 |
| C23 | 32.9 |
| C24 | 38.7 |
| C25 | 33.7 |
| C08r2 | 46.9 |
| C09r2 | 27.7 |
| C10r2 | 34.3 |
| C11r2 | 22.8 |
| C22r2 | 33.0 |
| C23r2 | 33.1 |
| C24r2 | 38.8 |
| C25r2 | 33.5 |
| C14 | 0.3 |
| C18 | 0.8 |
| C15 | 0.5 |
| total in the walk | 563.2 |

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

## gate-evidence-542c91aa91eee4d79ee858890f8ef42c729d7c52-real
RUN 51698339940  commit 542c91aa91ee  gate 42d5bbad1f
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 542c91aa91ee  apk md5 dc48cdcde74057d0164a76c7676b5470  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 42d5bbad1f (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=dc48cdcde74057d0164a76c7676b5470 installed_md5=dc48cdcde74057d0164a76c7676b5470 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer_scrolled, try 1 attempt 3) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6511 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.8 |
| C30a | 34.4 |
| C30b | 0.0 |
| C14 | 0.5 |
| C18 | 1.7 |
| C15 | 1.0 |
| total in the walk | 44.4 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 1 failed, 17 not tested (0 of them unmeasurable here: none), 17 gaps
::notice::gate: 21 checks, 10 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 2 not tested (1 of them unmeasurable here: C12b), 1 gaps
::notice::gate: 21 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 7 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 28 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C12b), 0 gaps
