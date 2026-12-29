# gate — 8144fdd714f9150279666484fe113da4ddb121f0

## gate-evidence-8144fdd714f9150279666484fe113da4ddb121f0-api29-flow
RUN 52614649620  commit 8144fdd714f9  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8144fdd714f9  apk md5 6818cf4ca23bc8e9436c7653cbf87196  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=6818cf4ca23bc8e9436c7653cbf87196 installed_md5=6818cf4ca23bc8e9436c7653cbf87196 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['9:40\xa0م', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
| C19 | prescription_screen | FAIL | the paper is 1024x1488 px but the screen is missing: نسخ, إغلاق (after one scroll). texts: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | أحمد محمود |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.4 |
| C17 | 43.8 |
| C19 | 37.4 |
| C19b | 14.1 |
| C14 | 0.4 |
| C18 | 1.1 |
| C31 | 585.2 |
| C15 | 0.8 |
| total in the walk | 687.2 |

## Evidence

- C17 PASS: C17
- C19 FAIL: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

## gate-evidence-8144fdd714f9150279666484fe113da4ddb121f0-api29-money
RUN 52614649620  commit 8144fdd714f9  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8144fdd714f9  apk md5 6818cf4ca23bc8e9436c7653cbf87196  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=6818cf4ca23bc8e9436c7653cbf87196 installed_md5=6818cf4ca23bc8e9436c7653cbf87196 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2086) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1163 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | 50 ج.م | دفعة واحدة | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 9:41 م · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1307) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · الحسابات · بحث · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | البيان · المبلغ · الباقي | 26/12/2026 · السبت | حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · الأحد | دفعة · كاش · 200 · عليه 200 ج.م · ج.م | 29/12/2026 · الثلاثاء | حشو + تنظيف جير · 600 · عليه 800 ج.م · ج.م | الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (1) | 29/12/2026 · 600 ج.م | الخدما |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · الحسابات · بحث · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | البيان · المبلغ · الباقي | 26/12/2026 · السبت | حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · الأحد | دفعة · كاش · 200 · عليه 200 ج.م · ج.م | 29/12/2026 · الثلاثاء | حشو + تنظيف جير · 600 · عليه 800 ج.م · ج.م | الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (1) | 29/12/2026 · 600 ج.م | الخدما |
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
| C06 | 3.7 |
| C20a | 133.4 |
| C20b | 1.3 |
| C20c | 11.7 |
| C20d | 20.0 |
| C20e | 28.4 |
| C20f | 26.1 |
| C20g | 66.1 |
| C20h | 101.9 |
| C21a | 38.6 |
| C21b | 13.0 |
| C21c | 7.3 |
| C21d | 12.1 |
| C21e | 65.2 |
| C21f | 0.0 |
| C12 | 160.7 |
| C12b | 0.3 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 64.0 |
| C14 | 2.1 |
| C18 | 0.7 |
| C31 | 600.9 |
| C15 | 0.6 |
| total in the walk | 1358.1 |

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

## gate-evidence-8144fdd714f9150279666484fe113da4ddb121f0-api29-paths
RUN 52614649620  commit 8144fdd714f9  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8144fdd714f9  apk md5 6818cf4ca23bc8e9436c7653cbf87196  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=6818cf4ca23bc8e9436c7653cbf87196 installed_md5=6818cf4ca23bc8e9436c7653cbf87196 |
| C08 | icon_to_first_screen | PASS | OPENED in 5087 ms; START lines: 3 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1293 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1671 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1208 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1233 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1239 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1224 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2357 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1244 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1293 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1211 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1234 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1263 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1214 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.8 |
| C08 | 48.3 |
| C09 | 30.1 |
| C10 | 30.9 |
| C11 | 22.5 |
| C22 | 26.2 |
| C23 | 26.3 |
| C24 | 26.2 |
| C25 | 26.8 |
| C08r2 | 15.4 |
| C09r2 | 23.2 |
| C10r2 | 28.2 |
| C11r2 | 21.6 |
| C22r2 | 26.3 |
| C23r2 | 26.3 |
| C24r2 | 26.3 |
| C25r2 | 26.5 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 583.4 |
| C15 | 0.8 |
| total in the walk | 1021.2 |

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

## gate-evidence-8144fdd714f9150279666484fe113da4ddb121f0-api30-flow
RUN 52614649620  commit 8144fdd714f9  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8144fdd714f9  apk md5 6818cf4ca23bc8e9436c7653cbf87196  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=6818cf4ca23bc8e9436c7653cbf87196 installed_md5=6818cf4ca23bc8e9436c7653cbf87196 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['9:48\xa0م', 'كريم عبد الله'] |
| C19 | prescription_screen | FAIL | the paper is 1024x1488 px but the screen is missing: نسخ, إغلاق (after one scroll). texts: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | أحمد محمود |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.0 |
| C17 | 43.3 |
| C19 | 38.8 |
| C19b | 16.2 |
| C14 | 0.4 |
| C18 | 1.1 |
| C31 | 652.5 |
| C15 | 0.8 |
| total in the walk | 758.1 |

## Evidence

- C17 PASS: C17
- C19 FAIL: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

## gate-evidence-8144fdd714f9150279666484fe113da4ddb121f0-api30-money
RUN 52614649620  commit 8144fdd714f9  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8144fdd714f9  apk md5 6818cf4ca23bc8e9436c7653cbf87196  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=6818cf4ca23bc8e9436c7653cbf87196 installed_md5=6818cf4ca23bc8e9436c7653cbf87196 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2087) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1549 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 9:52 م · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ | مسح | 27/12/2026 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1386) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · الحسابات · بحث · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | البيان · المبلغ · الباقي | 26/12/2026 · السبت | حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · الأحد | دفعة · كاش · 200 · عليه 200 ج.م · ج.م | 29/12/2026 · الثلاثاء | حشو + تنظيف جير · 600 · عليه 800 ج.م · ج.م | الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (1) | 29/12/2026 · 600 ج.م | الخدما |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · الحسابات · بحث · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | البيان · المبلغ · الباقي | 26/12/2026 · السبت | حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · الأحد | دفعة · كاش · 200 · عليه 200 ج.م · ج.م | 29/12/2026 · الثلاثاء | حشو + تنظيف جير · 600 · عليه 800 ج.م · ج.م | الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (1) | 29/12/2026 · 600 ج.م | الخدما |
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
| C06 | 4.7 |
| C20a | 188.0 |
| C20b | 1.8 |
| C20c | 15.3 |
| C20d | 25.9 |
| C20e | 36.7 |
| C20f | 33.6 |
| C20g | 85.1 |
| C20h | 131.3 |
| C21a | 48.3 |
| C21b | 17.0 |
| C21c | 9.7 |
| C21d | 15.5 |
| C21e | 73.9 |
| C21f | 0.0 |
| C12 | 195.4 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 79.5 |
| C14 | 2.3 |
| C18 | 0.8 |
| C31 | 681.9 |
| C15 | 0.0 |
| total in the walk | 1647.1 |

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

## gate-evidence-8144fdd714f9150279666484fe113da4ddb121f0-api30-paths
RUN 52614649620  commit 8144fdd714f9  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8144fdd714f9  apk md5 6818cf4ca23bc8e9436c7653cbf87196  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=6818cf4ca23bc8e9436c7653cbf87196 installed_md5=6818cf4ca23bc8e9436c7653cbf87196 |
| C08 | icon_to_first_screen | PASS | OPENED in 3256 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1542 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1651 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1526 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1540 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1538 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1538 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1515 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1629 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1552 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1524 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1526 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1541 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1547 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1532 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1542 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.5 |
| C08 | 25.0 |
| C09 | 28.4 |
| C10 | 34.6 |
| C11 | 34.4 |
| C22 | 32.6 |
| C23 | 32.7 |
| C24 | 32.6 |
| C25 | 32.8 |
| C08r2 | 15.6 |
| C09r2 | 28.0 |
| C10r2 | 33.5 |
| C11r2 | 34.1 |
| C22r2 | 32.5 |
| C23r2 | 32.6 |
| C24r2 | 32.6 |
| C25r2 | 33.1 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 660.0 |
| C15 | 0.6 |
| total in the walk | 1160.0 |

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

## gate-evidence-8144fdd714f9150279666484fe113da4ddb121f0-api34-flow
RUN 52614649620  commit 8144fdd714f9  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8144fdd714f9  apk md5 6818cf4ca23bc8e9436c7653cbf87196  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=6818cf4ca23bc8e9436c7653cbf87196 installed_md5=6818cf4ca23bc8e9436c7653cbf87196 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['9:43\xa0م', 'كريم عبد الله', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
| C19 | prescription_screen | FAIL | the paper is 1024x1488 px but the screen is missing: نسخ, إغلاق (after one scroll). texts: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | أحمد محمود |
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
| C06 | 4.1 |
| C17 | 53.0 |
| C19 | 49.1 |
| C19b | 21.6 |
| C14 | 0.5 |
| C18 | 1.4 |
| C31 | 756.6 |
| C15 | 0.0 |
| total in the walk | 886.3 |

## Evidence

- C17 PASS: C17
- C19 FAIL: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-8144fdd714f9150279666484fe113da4ddb121f0-api34-money
RUN 52614649620  commit 8144fdd714f9  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8144fdd714f9  apk md5 6818cf4ca23bc8e9436c7653cbf87196  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=6818cf4ca23bc8e9436c7653cbf87196 installed_md5=6818cf4ca23bc8e9436c7653cbf87196 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2152) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 2069 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | دفعة واحدة | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 9:40 م · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ | مسح |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1377) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · الحسابات · بحث · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | البيان · المبلغ · الباقي | 26/12/2026 · السبت | حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · الأحد | دفعة · كاش · 200 · عليه 200 ج.م · ج.م | 29/12/2026 · الثلاثاء | حشو + تنظيف جير · 600 · عليه 800 ج.م · ج.م | الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (1) | 29/12/2026 · 600 ج.م | الخدما |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · الحسابات · بحث · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | البيان · المبلغ · الباقي | 26/12/2026 · السبت | حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · الأحد | دفعة · كاش · 200 · عليه 200 ج.م · ج.م | 29/12/2026 · الثلاثاء | حشو + تنظيف جير · 600 · عليه 800 ج.م · ج.م | الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (1) | 29/12/2026 · 600 ج.م | الخدما |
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
| C06 | 2.8 |
| C20a | 195.5 |
| C20b | 2.3 |
| C20c | 16.0 |
| C20d | 30.5 |
| C20e | 41.6 |
| C20f | 39.2 |
| C20g | 99.7 |
| C20h | 146.7 |
| C21a | 58.2 |
| C21b | 20.9 |
| C21c | 10.5 |
| C21d | 18.6 |
| C21e | 80.3 |
| C21f | 0.0 |
| C12 | 196.4 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 83.9 |
| C14 | 2.8 |
| C18 | 1.2 |
| C31 | 720.4 |
| C15 | 0.0 |
| total in the walk | 1767.9 |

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

## gate-evidence-8144fdd714f9150279666484fe113da4ddb121f0-api34-paths
RUN 52614649620  commit 8144fdd714f9  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8144fdd714f9  apk md5 6818cf4ca23bc8e9436c7653cbf87196  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=6818cf4ca23bc8e9436c7653cbf87196 installed_md5=6818cf4ca23bc8e9436c7653cbf87196 |
| C08 | icon_to_first_screen | PASS | OPENED in 7939 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2149 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2645 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2064 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2095 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2179 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2093 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2193 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 6699 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2112 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2766 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2050 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2122 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2115 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2072 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2033 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.7 |
| C08 | 81.1 |
| C09 | 39.4 |
| C10 | 48.3 |
| C11 | 33.4 |
| C22 | 42.0 |
| C23 | 42.8 |
| C24 | 42.0 |
| C25 | 44.0 |
| C08r2 | 23.3 |
| C09r2 | 37.6 |
| C10r2 | 45.2 |
| C11r2 | 33.2 |
| C22r2 | 41.7 |
| C23r2 | 42.3 |
| C24r2 | 41.7 |
| C25r2 | 43.0 |
| C14 | 0.5 |
| C18 | 1.3 |
| C31 | 761.8 |
| C15 | 0.0 |
| total in the walk | 1448.3 |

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

## gate-evidence-8144fdd714f9150279666484fe113da4ddb121f0-real
RUN 52614649620  commit 8144fdd714f9  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8144fdd714f9  apk md5 a2e6f305c3f51e26dbd7e5cd02559d05  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=a2e6f305c3f51e26dbd7e5cd02559d05 installed_md5=a2e6f305c3f51e26dbd7e5cd02559d05 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 2 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 7973 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.2 |
| C30a | 42.1 |
| C30b | 0.0 |
| C14 | 0.4 |
| C18 | 1.6 |
| C31 | 695.8 |
| C15 | 0.0 |
| total in the walk | 746.1 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 1 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 25 checks, 3 failed, 4 not tested (0 of them unmeasurable here: none), 4 gaps
::notice::gate: 22 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 9 checks, 1 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 25 checks, 3 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 9 checks, 1 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 3 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
