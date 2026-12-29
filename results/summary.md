# gate — 027a422963385a59ac4877afcf838af96711063f

## gate-evidence-027a422963385a59ac4877afcf838af96711063f-api29-flow
RUN 52593920412  commit 027a42296338  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 027a42296338  apk md5 dd2a0b342d2c946c2eac0ce97fcb5198  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=dd2a0b342d2c946c2eac0ce97fcb5198 installed_md5=dd2a0b342d2c946c2eac0ce97fcb5198 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1303 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.8 |
| C17 | 40.5 |
| C19 | 30.0 |
| C19b | 12.1 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 587.4 |
| C15 | 0.7 |
| total in the walk | 675.7 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

driver exit 

## gate-evidence-027a422963385a59ac4877afcf838af96711063f-api29-money
RUN 52593920412  commit 027a42296338  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 027a42296338  apk md5 dd2a0b342d2c946c2eac0ce97fcb5198  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=dd2a0b342d2c946c2eac0ce97fcb5198 installed_md5=dd2a0b342d2c946c2eac0ce97fcb5198 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2086) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1236 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | 50 ج.م | دفعة واحدة | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 7:28 م · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1307) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | البيان · المبلغ · الباقي | 26/12/2026 · السبت | حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · الأحد | دفعة · كاش · 200 · عليه 200 ج.م · ج.م | 29/12/2026 · الثلاثاء | حشو + تنظيف جير · 600 · عليه 800 ج.م · ج.م | الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (1) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف  |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | البيان · المبلغ · الباقي | 26/12/2026 · السبت | حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · الأحد | دفعة · كاش · 200 · عليه 200 ج.م · ج.م | 29/12/2026 · الثلاثاء | حشو + تنظيف جير · 600 · عليه 800 ج.م · ج.م | الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (1) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف  |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,803][312,935] (bottom 935 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.6 |
| C20a | 163.7 |
| C20b | 1.5 |
| C20c | 12.3 |
| C20d | 20.6 |
| C20e | 29.3 |
| C20f | 27.2 |
| C20g | 68.5 |
| C20h | 107.7 |
| C21a | 40.9 |
| C21b | 13.8 |
| C21c | 7.7 |
| C21d | 12.8 |
| C21e | 67.5 |
| C21f | 0.0 |
| C12 | 168.4 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 66.3 |
| C14 | 2.3 |
| C18 | 0.9 |
| C31 | 611.3 |
| C15 | 0.8 |
| total in the walk | 1429.5 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
- C20e PASS: C20
- C20f FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

## gate-evidence-027a422963385a59ac4877afcf838af96711063f-api29-paths
RUN 52593920412  commit 027a42296338  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 027a42296338  apk md5 dd2a0b342d2c946c2eac0ce97fcb5198  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=dd2a0b342d2c946c2eac0ce97fcb5198 installed_md5=dd2a0b342d2c946c2eac0ce97fcb5198 |
| C08 | icon_to_first_screen | PASS | OPENED in 2290 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1151 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1512 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1174 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1155 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1151 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1146 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1185 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1158 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1144 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1237 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1142 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1156 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1155 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1166 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1154 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.3 |
| C08 | 15.7 |
| C09 | 22.3 |
| C10 | 28.0 |
| C11 | 20.1 |
| C22 | 24.4 |
| C23 | 24.5 |
| C24 | 24.4 |
| C25 | 25.0 |
| C08r2 | 13.9 |
| C09r2 | 21.3 |
| C10r2 | 25.9 |
| C11r2 | 20.0 |
| C22r2 | 24.6 |
| C23r2 | 24.4 |
| C24r2 | 24.4 |
| C25r2 | 24.8 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 578.0 |
| C15 | 0.6 |
| total in the walk | 946.4 |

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
- C31 PASS: C31
- C15 PASS: C15

driver exit 

## gate-evidence-027a422963385a59ac4877afcf838af96711063f-api30-flow
RUN 52593920412  commit 027a42296338  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 027a42296338  apk md5 dd2a0b342d2c946c2eac0ce97fcb5198  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=dd2a0b342d2c946c2eac0ce97fcb5198 installed_md5=dd2a0b342d2c946c2eac0ce97fcb5198 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1224 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.8 |
| C17 | 39.9 |
| C19 | 34.6 |
| C19b | 16.0 |
| C14 | 0.3 |
| C18 | 1.0 |
| C31 | 656.1 |
| C15 | 0.7 |
| total in the walk | 752.4 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

driver exit 

## gate-evidence-027a422963385a59ac4877afcf838af96711063f-api30-money
RUN 52593920412  commit 027a42296338  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 027a42296338  apk md5 dd2a0b342d2c946c2eac0ce97fcb5198  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=dd2a0b342d2c946c2eac0ce97fcb5198 installed_md5=dd2a0b342d2c946c2eac0ce97fcb5198 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2087) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1548 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 7:23 م · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ | مسح | 27/12/2026 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1386) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | 📍 ابودره | كشف الحساب · عليه 800 ج.م | البيان · المبلغ · الباقي | 26/12/2026 · السبت | حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · الأحد | دفعة · كاش · 200 · عليه 200 ج.م · ج.م | 29/12/2026 · الثلاثاء | حشو + تنظيف جير · 600 · عليه 800 ج.م · ج.م | الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (1) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج.م | خصم 50 ج.م | 26/12/2 |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | 📍 ابودره | كشف الحساب · عليه 800 ج.م | البيان · المبلغ · الباقي | 26/12/2026 · السبت | حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · الأحد | دفعة · كاش · 200 · عليه 200 ج.م · ج.م | 29/12/2026 · الثلاثاء | حشو + تنظيف جير · 600 · عليه 800 ج.م · ج.م | الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (1) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج.م | خصم 50 ج.م | 26/12/2 |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,803][312,935] (bottom 935 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار ناقصة — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.1 |
| C20a | 169.8 |
| C20b | 1.8 |
| C20c | 15.4 |
| C20d | 25.9 |
| C20e | 36.5 |
| C20f | 33.6 |
| C20g | 85.1 |
| C20h | 131.6 |
| C21a | 48.0 |
| C21b | 17.0 |
| C21c | 9.7 |
| C21d | 15.4 |
| C21e | 73.1 |
| C21f | 0.0 |
| C12 | 195.1 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 78.7 |
| C14 | 2.2 |
| C18 | 0.7 |
| C31 | 682.0 |
| C15 | 0.0 |
| total in the walk | 1627.1 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
- C20e PASS: C20
- C20f FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-027a422963385a59ac4877afcf838af96711063f-api30-paths
RUN 52593920412  commit 027a42296338  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 027a42296338  apk md5 dd2a0b342d2c946c2eac0ce97fcb5198  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=dd2a0b342d2c946c2eac0ce97fcb5198 installed_md5=dd2a0b342d2c946c2eac0ce97fcb5198 |
| C08 | icon_to_first_screen | PASS | OPENED in 4704 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1588 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1844 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1583 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1604 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1604 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1570 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1954 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1596 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1619 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1565 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1615 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1600 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1581 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1563 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.4 |
| C08 | 36.0 |
| C09 | 29.5 |
| C10 | 37.2 |
| C11 | 35.9 |
| C22 | 33.8 |
| C23 | 34.1 |
| C24 | 33.9 |
| C25 | 33.9 |
| C08r2 | 16.7 |
| C09r2 | 29.2 |
| C10r2 | 35.7 |
| C11r2 | 35.4 |
| C22r2 | 33.9 |
| C23r2 | 33.8 |
| C24r2 | 33.8 |
| C25r2 | 34.2 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 670.6 |
| C15 | 0.8 |
| total in the walk | 1203.9 |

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
- C31 PASS: C31
- C15 PASS: C15

driver exit 

## gate-evidence-027a422963385a59ac4877afcf838af96711063f-api34-flow
RUN 52593920412  commit 027a42296338  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 027a42296338  apk md5 dd2a0b342d2c946c2eac0ce97fcb5198  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=dd2a0b342d2c946c2eac0ce97fcb5198 installed_md5=dd2a0b342d2c946c2eac0ce97fcb5198 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['كريم عبد الله'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1299 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.2 |
| C17 | 56.1 |
| C19 | 44.6 |
| C19b | 20.4 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 759.8 |
| C15 | 0.0 |
| total in the walk | 885.7 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-027a422963385a59ac4877afcf838af96711063f-api34-money
RUN 52593920412  commit 027a42296338  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 027a42296338  apk md5 dd2a0b342d2c946c2eac0ce97fcb5198  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=dd2a0b342d2c946c2eac0ce97fcb5198 installed_md5=dd2a0b342d2c946c2eac0ce97fcb5198 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2152) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 2015 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | دفعة واحدة | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 7:24 م · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ | مسح |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1377) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | البيان · المبلغ · الباقي | 26/12/2026 · السبت | حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · الأحد | دفعة · كاش · 200 · عليه 200 ج.م · ج.م | 29/12/2026 · الثلاثاء | حشو + تنظيف جير · 600 · عليه 800 ج.م · ج.م | الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (1) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف  |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | البيان · المبلغ · الباقي | 26/12/2026 · السبت | حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · الأحد | دفعة · كاش · 200 · عليه 200 ج.م · ج.م | 29/12/2026 · الثلاثاء | حشو + تنظيف جير · 600 · عليه 800 ج.م · ج.م | الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (1) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف  |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,795][312,927] (bottom 927 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار ناقصة — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.3 |
| C20a | 192.8 |
| C20b | 2.3 |
| C20c | 15.5 |
| C20d | 30.2 |
| C20e | 41.0 |
| C20f | 38.9 |
| C20g | 99.0 |
| C20h | 143.5 |
| C21a | 58.1 |
| C21b | 20.7 |
| C21c | 11.1 |
| C21d | 18.4 |
| C21e | 87.9 |
| C21f | 0.0 |
| C12 | 194.7 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 85.8 |
| C14 | 2.8 |
| C18 | 1.2 |
| C31 | 714.4 |
| C15 | 0.0 |
| total in the walk | 1763.0 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
- C20e PASS: C20
- C20f FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-027a422963385a59ac4877afcf838af96711063f-api34-paths
RUN 52593920412  commit 027a42296338  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 027a42296338  apk md5 dd2a0b342d2c946c2eac0ce97fcb5198  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=dd2a0b342d2c946c2eac0ce97fcb5198 installed_md5=dd2a0b342d2c946c2eac0ce97fcb5198 |
| C08 | icon_to_first_screen | PASS | OPENED in 9332 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2218 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 3244 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2079 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2120 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2159 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2074 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2015 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2095 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2120 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2058 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2075 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2121 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2107 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2058 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2007 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.6 |
| C08 | 38.2 |
| C09 | 44.2 |
| C10 | 51.3 |
| C11 | 34.4 |
| C22 | 42.1 |
| C23 | 42.9 |
| C24 | 42.0 |
| C25 | 43.3 |
| C08r2 | 21.0 |
| C09r2 | 38.5 |
| C10r2 | 46.0 |
| C11r2 | 33.4 |
| C22r2 | 41.7 |
| C23r2 | 42.2 |
| C24r2 | 42.2 |
| C25r2 | 42.6 |
| C14 | 0.5 |
| C18 | 1.3 |
| C31 | 762.6 |
| C15 | 0.0 |
| total in the walk | 1414.0 |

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
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-027a422963385a59ac4877afcf838af96711063f-real
RUN 52593920412  commit 027a42296338  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 027a42296338  apk md5 6d67d13b6d5ae333c8af7462e06ee4e1  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=6d67d13b6d5ae333c8af7462e06ee4e1 installed_md5=6d67d13b6d5ae333c8af7462e06ee4e1 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer_scrolled, try 2 attempt 3) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 2728 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.3 |
| C30a | 171.6 |
| C30b | 0.0 |
| C14 | 0.2 |
| C18 | 0.5 |
| C31 | 670.0 |
| C15 | 0.0 |
| total in the walk | 845.6 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 25 checks, 3 failed, 4 not tested (0 of them unmeasurable here: none), 4 gaps
::notice::gate: 22 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 9 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 25 checks, 3 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 3 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
