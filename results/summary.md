# gate — 33d6de45dc14569a58baf8b99750fd04ccff7404

## gate-evidence-33d6de45dc14569a58baf8b99750fd04ccff7404-api29-flow
RUN 52528662867  commit 33d6de45dc14  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 33d6de45dc14  apk md5 10a2f23d02793c1cf005444df75a438c  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=10a2f23d02793c1cf005444df75a438c installed_md5=10a2f23d02793c1cf005444df75a438c |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1303 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 4.3 |
| C17 | 37.7 |
| C19 | 28.4 |
| C19b | 12.4 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 638.4 |
| C15 | 0.0 |
| total in the walk | 722.3 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-33d6de45dc14569a58baf8b99750fd04ccff7404-api29-money
RUN 52528662867  commit 33d6de45dc14  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 33d6de45dc14  apk md5 10a2f23d02793c1cf005444df75a438c  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=10a2f23d02793c1cf005444df75a438c installed_md5=10a2f23d02793c1cf005444df75a438c |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1165 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | 50 ج.م | دفعة واحدة | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 1:33 م · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ |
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
| C06 | 2.3 |
| C20a | 139.2 |
| C20b | 1.3 |
| C20c | 11.8 |
| C20d | 19.8 |
| C20e | 28.3 |
| C20f | 25.9 |
| C20g | 65.6 |
| C20h | 101.0 |
| C21a | 38.3 |
| C21b | 12.9 |
| C21c | 7.0 |
| C21d | 12.1 |
| C21e | 64.7 |
| C21f | 0.0 |
| C12 | 154.3 |
| C12b | 0.3 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 62.5 |
| C14 | 2.0 |
| C18 | 0.6 |
| C31 | 599.3 |
| C15 | 0.5 |
| total in the walk | 1349.7 |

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

## gate-evidence-33d6de45dc14569a58baf8b99750fd04ccff7404-api29-paths
RUN 52528662867  commit 33d6de45dc14  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 33d6de45dc14  apk md5 10a2f23d02793c1cf005444df75a438c  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=10a2f23d02793c1cf005444df75a438c installed_md5=10a2f23d02793c1cf005444df75a438c |
| C08 | icon_to_first_screen | PASS | OPENED in 7995 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1437 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2550 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1215 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1239 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1252 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1226 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1216 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1250 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1246 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1274 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1220 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1240 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1272 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1218 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1252 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.3 |
| C08 | 34.9 |
| C09 | 33.5 |
| C10 | 33.4 |
| C11 | 23.4 |
| C22 | 26.4 |
| C23 | 26.3 |
| C24 | 30.6 |
| C25 | 27.0 |
| C08r2 | 15.7 |
| C09r2 | 23.3 |
| C10r2 | 27.9 |
| C11r2 | 21.8 |
| C22r2 | 26.1 |
| C23r2 | 26.5 |
| C24r2 | 26.3 |
| C25r2 | 26.9 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 658.7 |
| C15 | 0.0 |
| total in the walk | 1095.1 |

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

## gate-evidence-33d6de45dc14569a58baf8b99750fd04ccff7404-api30-flow
RUN 52528662867  commit 33d6de45dc14  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 33d6de45dc14  apk md5 10a2f23d02793c1cf005444df75a438c  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=10a2f23d02793c1cf005444df75a438c installed_md5=10a2f23d02793c1cf005444df75a438c |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1224 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 5.2 |
| C17 | 39.4 |
| C19 | 34.1 |
| C19b | 15.7 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 725.0 |
| C15 | 0.0 |
| total in the walk | 820.6 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-33d6de45dc14569a58baf8b99750fd04ccff7404-api30-money
RUN 52528662867  commit 33d6de45dc14  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 33d6de45dc14  apk md5 10a2f23d02793c1cf005444df75a438c  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=10a2f23d02793c1cf005444df75a438c installed_md5=10a2f23d02793c1cf005444df75a438c |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2109) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1561 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 1:37 م · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ | مسح | 27/12/2026 |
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
| C06 | 2.8 |
| C20a | 169.0 |
| C20b | 1.8 |
| C20c | 15.4 |
| C20d | 25.9 |
| C20e | 36.6 |
| C20f | 33.8 |
| C20g | 85.5 |
| C20h | 131.9 |
| C21a | 48.2 |
| C21b | 17.0 |
| C21c | 9.8 |
| C21d | 15.5 |
| C21e | 73.3 |
| C21f | 0.0 |
| C12 | 195.8 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 79.2 |
| C14 | 2.2 |
| C18 | 0.8 |
| C31 | 681.1 |
| C15 | 0.0 |
| total in the walk | 1626.0 |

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

## gate-evidence-33d6de45dc14569a58baf8b99750fd04ccff7404-api30-paths
RUN 52528662867  commit 33d6de45dc14  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 33d6de45dc14  apk md5 10a2f23d02793c1cf005444df75a438c  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=10a2f23d02793c1cf005444df75a438c installed_md5=10a2f23d02793c1cf005444df75a438c |
| C08 | icon_to_first_screen | PASS | OPENED in 4338 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1564 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1779 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1551 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1553 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1537 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1522 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1611 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1540 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1587 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1526 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1538 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1552 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1529 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1522 ms |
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
| C08 | 27.8 |
| C09 | 29.3 |
| C10 | 35.2 |
| C11 | 34.3 |
| C22 | 32.7 |
| C23 | 32.8 |
| C24 | 37.9 |
| C25 | 32.9 |
| C08r2 | 15.7 |
| C09r2 | 28.2 |
| C10r2 | 33.4 |
| C11r2 | 34.4 |
| C22r2 | 32.5 |
| C23r2 | 32.7 |
| C24r2 | 32.7 |
| C25r2 | 32.8 |
| C14 | 0.2 |
| C18 | 0.7 |
| C31 | 748.6 |
| C15 | 0.0 |
| total in the walk | 1258.5 |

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

## gate-evidence-33d6de45dc14569a58baf8b99750fd04ccff7404-api34-flow
# gate — ab32918a41d861a8a692a1fa872b8b29f765bf41

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api29-flow
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1303 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 1482 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.0 |
| C17 | 29.8 |
| C19 | 28.2 |
| C19b | 12.1 |
| C14 | 0.3 |
| C18 | 1.0 |
| C31 | 352.3 |
| C15 | 0.0 |
| total in the walk | 426.7 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api29-money
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1180 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | 50 ج.م | دفعة واحدة | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 11:48 ص · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ |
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
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» after 1 swipe(s) and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.4 |
| C20a | 153.3 |
| C20b | 1.4 |
| C20c | 12.3 |
| C20d | 20.2 |
| C20e | 28.7 |
| C20f | 26.4 |
| C20g | 67.2 |
| C20h | 103.8 |
| C21a | 39.6 |
| C21b | 13.3 |
| C21c | 7.1 |
| C21d | 12.5 |
| C21e | 65.8 |
| C21f | 0.0 |
| C12 | 161.8 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 64.1 |
| C14 | 2.2 |
| C18 | 0.7 |
| C31 | 341.9 |
| C15 | 0.0 |
| total in the walk | 1128.1 |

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

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api29-paths
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C08 | icon_to_first_screen | PASS | OPENED in 1249 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1164 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2047 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1161 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1159 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1147 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1159 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1806 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1166 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1292 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1151 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1146 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1161 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1138 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 1483 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.6 |
| C08 | 17.6 |
| C09 | 22.2 |
| C10 | 27.0 |
| C11 | 20.4 |
| C22 | 24.5 |
| C23 | 24.6 |
| C24 | 28.5 |
| C25 | 24.9 |
| C08r2 | 13.8 |
| C09r2 | 21.4 |
| C10r2 | 25.7 |
| C11r2 | 20.0 |
| C22r2 | 24.4 |
| C23r2 | 24.7 |
| C24r2 | 24.3 |
| C25r2 | 25.0 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 359.4 |
| C15 | 0.0 |
| total in the walk | 731.8 |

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

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api30-flow
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1224 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 1794 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.9 |
| C17 | 45.2 |
| C19 | 35.8 |
| C19b | 16.9 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 422.9 |
| C15 | 0.0 |
| total in the walk | 529.3 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api30-money
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2109) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1521 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 11:48 ص · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ | مسح | 27/12/2026 |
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
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» after 1 swipe(s) and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 7.2 |
| C20a | 166.7 |
| C20b | 1.7 |
| C20c | 14.8 |
| C20d | 25.2 |
| C20e | 35.7 |
| C20f | 32.7 |
| C20g | 82.7 |
| C20h | 128.3 |
| C21a | 46.9 |
| C21b | 16.5 |
| C21c | 9.4 |
| C21d | 15.0 |
| C21e | 72.3 |
| C21f | 0.0 |
| C12 | 191.6 |
| C12b | 0.3 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 77.4 |
| C14 | 2.0 |
| C18 | 0.6 |
| C31 | 390.4 |
| C15 | 0.0 |
| total in the walk | 1317.4 |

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

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api30-paths
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C08 | icon_to_first_screen | PASS | OPENED in 4428 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1532 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1597 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1527 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1529 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1536 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1508 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1512 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1640 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1531 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1565 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1517 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1526 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1560 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1521 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1515 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 1637 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.8 |
| C08 | 22.1 |
| C09 | 27.9 |
| C10 | 33.5 |
| C11 | 33.9 |
| C22 | 32.0 |
| C23 | 32.3 |
| C24 | 37.4 |
| C25 | 32.4 |
| C08r2 | 15.5 |
| C09r2 | 27.9 |
| C10r2 | 33.6 |
| C11r2 | 33.9 |
| C22r2 | 32.3 |
| C23r2 | 32.4 |
| C24r2 | 32.3 |
| C25r2 | 32.4 |
| C14 | 0.2 |
| C18 | 0.5 |
| C31 | 423.8 |
| C15 | 0.0 |
| total in the walk | 923.1 |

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

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api34-flow
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['كريم عبد الله'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1299 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 2677 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.9 |
| C17 | 60.7 |
| C19 | 53.4 |
| C19b | 24.6 |
| C14 | 0.6 |
| C18 | 2.7 |
| C31 | 472.1 |
| C15 | 0.0 |
| total in the walk | 620.0 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api34-money
# gate — 49a211ef3893218eb394ce87344c13514eb99459

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api29-flow
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1303 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 3.3 |
| C17 | 36.6 |
| C19 | 29.5 |
| C19b | 12.8 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 642.9 |
| C15 | 0.0 |
| total in the walk | 726.3 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api29-money
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1213 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | 50 ج.م | دفعة واحدة | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 4:45 ص · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1307) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · الحسابات · بحث · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 26/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 29/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · الحسابات · بحث · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 26/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 29/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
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
| C20a | 160.3 |
| C20b | 1.5 |
| C20c | 12.4 |
| C20d | 20.7 |
| C20e | 29.3 |
| C20f | 27.2 |
| C20g | 68.9 |
| C20h | 107.0 |
| C21a | 41.0 |
| C21b | 13.7 |
| C21c | 8.0 |
| C21d | 12.8 |
| C21e | 67.3 |
| C21f | 0.0 |
| C12 | 166.8 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 65.9 |
| C14 | 2.4 |
| C18 | 0.9 |
| C31 | 604.8 |
| C15 | 0.8 |
| total in the walk | 1417.7 |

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

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api29-paths
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C08 | icon_to_first_screen | PASS | OPENED in 7305 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2308 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 3086 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1242 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1221 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1238 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1213 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1233 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2301 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1232 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1263 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1199 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1229 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1234 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1228 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1208 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.0 |
| C08 | 33.8 |
| C09 | 33.4 |
| C10 | 34.9 |
| C11 | 23.6 |
| C22 | 26.1 |
| C23 | 26.3 |
| C24 | 30.3 |
| C25 | 27.1 |
| C08r2 | 15.1 |
| C09r2 | 23.0 |
| C10r2 | 28.1 |
| C11r2 | 21.5 |
| C22r2 | 26.1 |
| C23r2 | 26.5 |
| C24r2 | 26.1 |
| C25r2 | 26.8 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 658.0 |
| C15 | 0.0 |
| total in the walk | 1092.8 |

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

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api30-flow
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1224 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 1.9 |
| C17 | 52.7 |
| C19 | 34.7 |
| C19b | 15.6 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 724.7 |
| C15 | 0.0 |
| total in the walk | 830.8 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api30-money
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2109) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1517 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 4:45 ص · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ | مسح | 27/12/2026 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1386) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 26/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 29/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 26/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 29/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج |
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
| C20a | 162.6 |
| C20b | 1.7 |
| C20c | 14.8 |
| C20d | 25.5 |
| C20e | 35.9 |
| C20f | 32.9 |
| C20g | 83.0 |
| C20h | 127.7 |
| C21a | 47.2 |
| C21b | 16.5 |
| C21c | 9.0 |
| C21d | 14.9 |
| C21e | 71.6 |
| C21f | 0.0 |
| C12 | 189.3 |
| C12b | 0.3 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 76.6 |
| C14 | 2.0 |
| C18 | 0.6 |
| C31 | 672.3 |
| C15 | 0.0 |
| total in the walk | 1589.5 |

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

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api30-paths
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C08 | icon_to_first_screen | PASS | OPENED in 1560 ms; START lines: 3 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1597 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1713 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1553 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1581 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1632 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1569 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1655 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1612 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1618 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1569 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1592 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1578 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1577 ms |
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
| C08 | 39.9 |
| C09 | 28.7 |
| C10 | 35.2 |
| C11 | 35.3 |
| C22 | 33.1 |
| C23 | 33.2 |
| C24 | 38.7 |
| C25 | 33.6 |
| C08r2 | 15.8 |
| C09r2 | 28.6 |
| C10r2 | 34.2 |
| C11r2 | 35.0 |
| C22r2 | 33.1 |
| C23r2 | 33.3 |
| C24r2 | 33.2 |
| C25r2 | 33.5 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 743.9 |
| C15 | 0.0 |
| total in the walk | 1273.2 |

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

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api34-flow
# gate — cf02c641926c6f5f59182e62d8e8709eef014f44

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api29-flow
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1303 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 4.5 |
| C17 | 50.5 |
| C19 | 32.8 |
| C19b | 12.5 |
| C14 | 0.4 |
| C18 | 1.1 |
| C31 | 645.5 |
| C15 | 0.0 |
| total in the walk | 747.3 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api29-money
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1216 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1307) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,803][312,935] (bottom 935 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.1 |
| C20a | 161.5 |
| C20b | 1.5 |
| C20c | 12.3 |
| C20d | 20.5 |
| C20e | 29.3 |
| C20f | 23.0 |
| C20g | 72.8 |
| C20h | 104.5 |
| C21a | 40.5 |
| C21b | 13.6 |
| C21c | 7.5 |
| C21d | 13.0 |
| C21e | 67.5 |
| C21f | 0.0 |
| C12 | 164.7 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 66.4 |
| C14 | 2.4 |
| C18 | 0.9 |
| C31 | 569.7 |
| C15 | 0.0 |
| total in the walk | 1377.1 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api29-paths
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C08 | icon_to_first_screen | PASS | OPENED in 5710 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1276 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2450 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1275 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1201 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1201 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1203 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1198 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1996 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1269 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1185 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1194 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1214 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1198 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.3 |
| C08 | 30.0 |
| C09 | 28.0 |
| C10 | 29.5 |
| C11 | 22.3 |
| C22 | 25.6 |
| C23 | 25.6 |
| C24 | 29.8 |
| C25 | 26.0 |
| C08r2 | 14.5 |
| C09r2 | 22.2 |
| C10r2 | 27.0 |
| C11r2 | 20.9 |
| C22r2 | 25.3 |
| C23r2 | 25.7 |
| C24r2 | 25.3 |
| C25r2 | 25.8 |
| C14 | 0.2 |
| C18 | 0.7 |
| C31 | 658.2 |
| C15 | 0.0 |
| total in the walk | 1067.9 |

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

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api30-flow
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1224 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 5.2 |
| C17 | 36.3 |
| C19 | 33.6 |
| C19b | 15.8 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 717.4 |
| C15 | 0.0 |
| total in the walk | 809.4 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api30-money
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2109) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1539 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1386) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,803][312,935] (bottom 935 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» after 1 swipe(s) and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.8 |
| C20a | 165.5 |
| C20b | 1.8 |
| C20c | 14.9 |
| C20d | 25.6 |
| C20e | 36.1 |
| C20f | 28.6 |
| C20g | 88.7 |
| C20h | 128.6 |
| C21a | 47.5 |
| C21b | 16.7 |
| C21c | 9.3 |
| C21d | 15.2 |
| C21e | 72.9 |
| C21f | 0.0 |
| C12 | 192.2 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 78.0 |
| C14 | 2.2 |
| C18 | 0.7 |
| C31 | 393.3 |
| C15 | 0.0 |
| total in the walk | 1322.0 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api30-paths
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C08 | icon_to_first_screen | FAIL | WRONG_TARGET in 36849 ms; scrolled 3; missing: طابور النهاردة; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1533 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1607 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1530 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1539 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1531 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1528 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1517 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1581 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1522 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1518 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1517 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1539 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1534 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1529 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1518 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.8 |
| C08 | 55.4 |
| C09 | 45.9 |
| C10 | 33.5 |
| C11 | 34.1 |
| C22 | 32.6 |
| C23 | 32.6 |
| C24 | 37.1 |
| C25 | 32.1 |
| C08r2 | 15.6 |
| C09r2 | 27.6 |
| C10r2 | 32.6 |
| C11r2 | 33.9 |
| C22r2 | 32.1 |
| C23r2 | 32.3 |
| C24r2 | 32.6 |
| C25r2 | 32.6 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 738.0 |
| C15 | 0.0 |
| total in the walk | 1284.2 |

## Evidence

- C08 FAIL: C08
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

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api34-flow
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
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
| C06 | 2.9 |
| C17 | 56.8 |
| C19 | 47.4 |
| C19b | 22.4 |
| C14 | 0.6 |
| C18 | 1.8 |
| C31 | 780.6 |
| C15 | 0.0 |
| total in the walk | 912.5 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api34-money
# gate — 8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api29-flow
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C17 | bottom_nav_matches_spec | FAIL | nav []; missing from the spec's 5 tabs: ['الرئيسية', 'الحجوزات', 'المرضى', 'التقارير', 'المزيد'] |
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
| C06 | 2.5 |
| C17 | 26.9 |
| C19 | 28.2 |
| C19b | 0.0 |
| C14 | 0.3 |
| C18 | 0.7 |
| C31 | 527.1 |
| C15 | 0.0 |
| total in the walk | 585.7 |

## Evidence

- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api29-money
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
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
| C06 | 3.4 |
| C20a | 67.5 |
| C20b | 1.2 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 31.5 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 339.8 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 54.4 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 570.4 |
| C15 | 0.0 |
| total in the walk | 1070.5 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api29-paths
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C08 | icon_to_first_screen | PASS | OPENED in 6187 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1235 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2850 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1223 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1201 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1200 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2007 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1268 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1182 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1210 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1179 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1177 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.8 |
| C08 | 24.6 |
| C09 | 42.8 |
| C10 | 34.8 |
| C11 | 45.9 |
| C22 | 35.1 |
| C23 | 43.3 |
| C24 | 47.3 |
| C25 | 30.6 |
| C08r2 | 14.2 |
| C09r2 | 35.4 |
| C10r2 | 31.8 |
| C11r2 | 44.7 |
| C22r2 | 35.0 |
| C23r2 | 43.1 |
| C24r2 | 43.2 |
| C25r2 | 30.7 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 543.0 |
| C15 | 0.0 |
| total in the walk | 1130.1 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api30-flow
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C17 | bottom_nav_matches_spec | FAIL | nav []; missing from the spec's 5 tabs: ['الرئيسية', 'الحجوزات', 'المرضى', 'التقارير', 'المزيد'] |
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
| C06 | 10.6 |
| C17 | 45.6 |
| C19 | 37.4 |
| C19b | 0.0 |
| C14 | 0.3 |
| C18 | 1.1 |
| C31 | 607.2 |
| C15 | 0.0 |
| total in the walk | 702.2 |

## Evidence

- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api30-money
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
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
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — locked in 1799 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C20a | 69.1 |
| C20b | 0.9 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 40.5 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 439.2 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 68.6 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 378.4 |
| C15 | 0.0 |
| total in the walk | 1003.9 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api30-paths
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C08 | icon_to_first_screen | PASS | OPENED in 1983 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1574 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1632 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1571 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1576 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1558 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2004 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1572 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1560 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1572 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1570 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1565 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1554 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.9 |
| C08 | 29.2 |
| C09 | 46.3 |
| C10 | 41.2 |
| C11 | 59.8 |
| C22 | 45.5 |
| C23 | 54.5 |
| C24 | 59.6 |
| C25 | 38.5 |
| C08r2 | 16.6 |
| C09r2 | 45.4 |
| C10r2 | 39.2 |
| C11r2 | 59.8 |
| C22r2 | 45.5 |
| C23r2 | 54.5 |
| C24r2 | 54.5 |
| C25r2 | 38.4 |
| C14 | 0.3 |
| C18 | 0.7 |
| C31 | 619.6 |
| C15 | 0.0 |
| total in the walk | 1352.0 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api34-flow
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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api34-money
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 2005 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1377) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,795][312,927] (bottom 927 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار ناقصة — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.3 |
| C20a | 201.8 |
| C20b | 2.4 |
| C20c | 15.4 |
| C20d | 30.3 |
| C20e | 41.0 |
| C20f | 34.2 |
| C20g | 103.3 |
| C20h | 143.1 |
| C21a | 57.5 |
| C21b | 20.5 |
| C21c | 10.8 |
| C21d | 18.7 |
| C21e | 87.6 |
| C21f | 0.0 |
| C12 | 194.6 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 85.6 |
| C14 | 3.0 |
| C18 | 1.3 |
| C31 | 774.6 |
| C15 | 0.0 |
| total in the walk | 1830.4 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api34-paths
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C08 | icon_to_first_screen | PASS | OPENED in 10870 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2488 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 3058 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2078 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2150 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2084 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2022 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2092 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2096 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2134 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2073 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2128 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2118 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2064 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2033 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 2104 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.1 |
| C08 | 39.2 |
| C09 | 46.7 |
| C10 | 48.7 |
| C11 | 35.5 |
| C22 | 42.7 |
| C23 | 43.0 |
| C24 | 49.3 |
| C25 | 43.0 |
| C08r2 | 21.0 |
| C09r2 | 37.6 |
| C10r2 | 45.3 |
| C11r2 | 33.4 |
| C22r2 | 42.4 |
| C23r2 | 43.1 |
| C24r2 | 42.2 |
| C25r2 | 42.5 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 709.3 |
| C15 | 0.0 |
| total in the walk | 1370.6 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-real
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 50c423f3c216a82d840aee90605b5d01  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=50c423f3c216a82d840aee90605b5d01 installed_md5=50c423f3c216a82d840aee90605b5d01 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 4570 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.1 |
| C30a | 22.7 |
| C30b | 0.0 |
| C14 | 0.6 |
| C18 | 1.1 |
| C31 | 690.4 |
| C15 | 0.0 |
| total in the walk | 719.9 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 1 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 25 checks, 1 failed, 19 not tested (1 of them unmeasurable here: C31), 18 gaps
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 1 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 25 checks, 1 failed, 19 not tested (1 of them unmeasurable here: C31), 18 gaps
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 2 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api34-paths
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C08 | icon_to_first_screen | PASS | OPENED in 9082 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2105 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2773 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2039 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2174 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2081 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2080 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2044 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 5271 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2088 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2530 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2052 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2143 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2095 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2035 ms |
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
| C06 | 4.4 |
| C08 | 85.0 |
| C09 | 39.3 |
| C10 | 46.8 |
| C11 | 33.5 |
| C22 | 41.9 |
| C23 | 42.6 |
| C24 | 48.2 |
| C25 | 42.8 |
| C08r2 | 21.8 |
| C09r2 | 37.5 |
| C10r2 | 43.9 |
| C11r2 | 33.3 |
| C22r2 | 42.1 |
| C23r2 | 42.4 |
| C24r2 | 41.7 |
| C25r2 | 42.2 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 777.2 |
| C15 | 0.0 |
| total in the walk | 1468.2 |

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

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-real
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 65a243ddd9ce3f42a9da6457a709b299  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=65a243ddd9ce3f42a9da6457a709b299 installed_md5=65a243ddd9ce3f42a9da6457a709b299 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 3829 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.4 |
| C30a | 21.7 |
| C30b | 0.0 |
| C14 | 0.4 |
| C18 | 1.8 |
| C31 | 687.2 |
| C15 | 0.0 |
| total in the walk | 714.5 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 2 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 2 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 1 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api34-money
# gate — cf02c641926c6f5f59182e62d8e8709eef014f44

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api29-flow
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1303 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 4.5 |
| C17 | 50.5 |
| C19 | 32.8 |
| C19b | 12.5 |
| C14 | 0.4 |
| C18 | 1.1 |
| C31 | 645.5 |
| C15 | 0.0 |
| total in the walk | 747.3 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api29-money
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1216 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1307) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,803][312,935] (bottom 935 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.1 |
| C20a | 161.5 |
| C20b | 1.5 |
| C20c | 12.3 |
| C20d | 20.5 |
| C20e | 29.3 |
| C20f | 23.0 |
| C20g | 72.8 |
| C20h | 104.5 |
| C21a | 40.5 |
| C21b | 13.6 |
| C21c | 7.5 |
| C21d | 13.0 |
| C21e | 67.5 |
| C21f | 0.0 |
| C12 | 164.7 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 66.4 |
| C14 | 2.4 |
| C18 | 0.9 |
| C31 | 569.7 |
| C15 | 0.0 |
| total in the walk | 1377.1 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api29-paths
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C08 | icon_to_first_screen | PASS | OPENED in 5710 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1276 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2450 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1275 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1201 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1201 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1203 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1198 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1996 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1269 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1185 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1194 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1214 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1198 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.3 |
| C08 | 30.0 |
| C09 | 28.0 |
| C10 | 29.5 |
| C11 | 22.3 |
| C22 | 25.6 |
| C23 | 25.6 |
| C24 | 29.8 |
| C25 | 26.0 |
| C08r2 | 14.5 |
| C09r2 | 22.2 |
| C10r2 | 27.0 |
| C11r2 | 20.9 |
| C22r2 | 25.3 |
| C23r2 | 25.7 |
| C24r2 | 25.3 |
| C25r2 | 25.8 |
| C14 | 0.2 |
| C18 | 0.7 |
| C31 | 658.2 |
| C15 | 0.0 |
| total in the walk | 1067.9 |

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

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api30-flow
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1224 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 5.2 |
| C17 | 36.3 |
| C19 | 33.6 |
| C19b | 15.8 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 717.4 |
| C15 | 0.0 |
| total in the walk | 809.4 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api30-money
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2109) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1539 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1386) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,803][312,935] (bottom 935 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» after 1 swipe(s) and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.8 |
| C20a | 165.5 |
| C20b | 1.8 |
| C20c | 14.9 |
| C20d | 25.6 |
| C20e | 36.1 |
| C20f | 28.6 |
| C20g | 88.7 |
| C20h | 128.6 |
| C21a | 47.5 |
| C21b | 16.7 |
| C21c | 9.3 |
| C21d | 15.2 |
| C21e | 72.9 |
| C21f | 0.0 |
| C12 | 192.2 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 78.0 |
| C14 | 2.2 |
| C18 | 0.7 |
| C31 | 393.3 |
| C15 | 0.0 |
| total in the walk | 1322.0 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api30-paths
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C08 | icon_to_first_screen | FAIL | WRONG_TARGET in 36849 ms; scrolled 3; missing: طابور النهاردة; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1533 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1607 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1530 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1539 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1531 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1528 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1517 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1581 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1522 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1518 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1517 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1539 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1534 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1529 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1518 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.8 |
| C08 | 55.4 |
| C09 | 45.9 |
| C10 | 33.5 |
| C11 | 34.1 |
| C22 | 32.6 |
| C23 | 32.6 |
| C24 | 37.1 |
| C25 | 32.1 |
| C08r2 | 15.6 |
| C09r2 | 27.6 |
| C10r2 | 32.6 |
| C11r2 | 33.9 |
| C22r2 | 32.1 |
| C23r2 | 32.3 |
| C24r2 | 32.6 |
| C25r2 | 32.6 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 738.0 |
| C15 | 0.0 |
| total in the walk | 1284.2 |

## Evidence

- C08 FAIL: C08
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

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api34-flow
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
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
| C06 | 2.9 |
| C17 | 56.8 |
| C19 | 47.4 |
| C19b | 22.4 |
| C14 | 0.6 |
| C18 | 1.8 |
| C31 | 780.6 |
| C15 | 0.0 |
| total in the walk | 912.5 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api34-money
# gate — 8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api29-flow
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C17 | bottom_nav_matches_spec | FAIL | nav []; missing from the spec's 5 tabs: ['الرئيسية', 'الحجوزات', 'المرضى', 'التقارير', 'المزيد'] |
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
| C06 | 2.5 |
| C17 | 26.9 |
| C19 | 28.2 |
| C19b | 0.0 |
| C14 | 0.3 |
| C18 | 0.7 |
| C31 | 527.1 |
| C15 | 0.0 |
| total in the walk | 585.7 |

## Evidence

- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api29-money
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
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
| C06 | 3.4 |
| C20a | 67.5 |
| C20b | 1.2 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 31.5 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 339.8 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 54.4 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 570.4 |
| C15 | 0.0 |
| total in the walk | 1070.5 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api29-paths
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C08 | icon_to_first_screen | PASS | OPENED in 6187 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1235 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2850 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1223 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1201 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1200 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2007 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1268 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1182 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1210 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1179 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1177 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.8 |
| C08 | 24.6 |
| C09 | 42.8 |
| C10 | 34.8 |
| C11 | 45.9 |
| C22 | 35.1 |
| C23 | 43.3 |
| C24 | 47.3 |
| C25 | 30.6 |
| C08r2 | 14.2 |
| C09r2 | 35.4 |
| C10r2 | 31.8 |
| C11r2 | 44.7 |
| C22r2 | 35.0 |
| C23r2 | 43.1 |
| C24r2 | 43.2 |
| C25r2 | 30.7 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 543.0 |
| C15 | 0.0 |
| total in the walk | 1130.1 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api30-flow
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C17 | bottom_nav_matches_spec | FAIL | nav []; missing from the spec's 5 tabs: ['الرئيسية', 'الحجوزات', 'المرضى', 'التقارير', 'المزيد'] |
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
| C06 | 10.6 |
| C17 | 45.6 |
| C19 | 37.4 |
| C19b | 0.0 |
| C14 | 0.3 |
| C18 | 1.1 |
| C31 | 607.2 |
| C15 | 0.0 |
| total in the walk | 702.2 |

## Evidence

- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api30-money
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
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
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — locked in 1799 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C20a | 69.1 |
| C20b | 0.9 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 40.5 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 439.2 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 68.6 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 378.4 |
| C15 | 0.0 |
| total in the walk | 1003.9 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api30-paths
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C08 | icon_to_first_screen | PASS | OPENED in 1983 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1574 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1632 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1571 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1576 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1558 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2004 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1572 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1560 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1572 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1570 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1565 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1554 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.9 |
| C08 | 29.2 |
| C09 | 46.3 |
| C10 | 41.2 |
| C11 | 59.8 |
| C22 | 45.5 |
| C23 | 54.5 |
| C24 | 59.6 |
| C25 | 38.5 |
| C08r2 | 16.6 |
| C09r2 | 45.4 |
| C10r2 | 39.2 |
| C11r2 | 59.8 |
| C22r2 | 45.5 |
| C23r2 | 54.5 |
| C24r2 | 54.5 |
| C25r2 | 38.4 |
| C14 | 0.3 |
| C18 | 0.7 |
| C31 | 619.6 |
| C15 | 0.0 |
| total in the walk | 1352.0 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api34-flow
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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api34-money
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 2005 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1377) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,795][312,927] (bottom 927 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار ناقصة — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.3 |
| C20a | 201.8 |
| C20b | 2.4 |
| C20c | 15.4 |
| C20d | 30.3 |
| C20e | 41.0 |
| C20f | 34.2 |
| C20g | 103.3 |
| C20h | 143.1 |
| C21a | 57.5 |
| C21b | 20.5 |
| C21c | 10.8 |
| C21d | 18.7 |
| C21e | 87.6 |
| C21f | 0.0 |
| C12 | 194.6 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 85.6 |
| C14 | 3.0 |
| C18 | 1.3 |
| C31 | 774.6 |
| C15 | 0.0 |
| total in the walk | 1830.4 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api34-paths
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C08 | icon_to_first_screen | PASS | OPENED in 10870 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2488 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 3058 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2078 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2150 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2084 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2022 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2092 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2096 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2134 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2073 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2128 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2118 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2064 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2033 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 2104 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.1 |
| C08 | 39.2 |
| C09 | 46.7 |
| C10 | 48.7 |
| C11 | 35.5 |
| C22 | 42.7 |
| C23 | 43.0 |
| C24 | 49.3 |
| C25 | 43.0 |
| C08r2 | 21.0 |
| C09r2 | 37.6 |
| C10r2 | 45.3 |
| C11r2 | 33.4 |
| C22r2 | 42.4 |
| C23r2 | 43.1 |
| C24r2 | 42.2 |
| C25r2 | 42.5 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 709.3 |
| C15 | 0.0 |
| total in the walk | 1370.6 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-real
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 50c423f3c216a82d840aee90605b5d01  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=50c423f3c216a82d840aee90605b5d01 installed_md5=50c423f3c216a82d840aee90605b5d01 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 4570 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.1 |
| C30a | 22.7 |
| C30b | 0.0 |
| C14 | 0.6 |
| C18 | 1.1 |
| C31 | 690.4 |
| C15 | 0.0 |
| total in the walk | 719.9 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 1 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 25 checks, 1 failed, 19 not tested (1 of them unmeasurable here: C31), 18 gaps
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 1 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 25 checks, 1 failed, 19 not tested (1 of them unmeasurable here: C31), 18 gaps
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 2 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api34-paths
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C08 | icon_to_first_screen | PASS | OPENED in 9082 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2105 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2773 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2039 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2174 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2081 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2080 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2044 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 5271 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2088 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2530 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2052 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2143 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2095 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2035 ms |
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
| C06 | 4.4 |
| C08 | 85.0 |
| C09 | 39.3 |
| C10 | 46.8 |
| C11 | 33.5 |
| C22 | 41.9 |
| C23 | 42.6 |
| C24 | 48.2 |
| C25 | 42.8 |
| C08r2 | 21.8 |
| C09r2 | 37.5 |
| C10r2 | 43.9 |
| C11r2 | 33.3 |
| C22r2 | 42.1 |
| C23r2 | 42.4 |
| C24r2 | 41.7 |
| C25r2 | 42.2 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 777.2 |
| C15 | 0.0 |
| total in the walk | 1468.2 |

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

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-real
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 65a243ddd9ce3f42a9da6457a709b299  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=65a243ddd9ce3f42a9da6457a709b299 installed_md5=65a243ddd9ce3f42a9da6457a709b299 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 3829 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.4 |
| C30a | 21.7 |
| C30b | 0.0 |
| C14 | 0.4 |
| C18 | 1.8 |
| C31 | 687.2 |
| C15 | 0.0 |
| total in the walk | 714.5 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 2 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 2 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 1 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api34-paths
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C08 | icon_to_first_screen | PASS | OPENED in 5639 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2063 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2567 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2051 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2092 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2083 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2060 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2108 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2100 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2075 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2068 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2052 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2067 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2089 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2022 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1992 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.4 |
| C08 | 72.7 |
| C09 | 37.1 |
| C10 | 43.8 |
| C11 | 32.9 |
| C22 | 41.4 |
| C23 | 41.7 |
| C24 | 47.4 |
| C25 | 42.8 |
| C08r2 | 20.1 |
| C09r2 | 36.8 |
| C10r2 | 44.5 |
| C11r2 | 32.8 |
| C22r2 | 41.1 |
| C23r2 | 41.8 |
| C24r2 | 41.2 |
| C25r2 | 41.9 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 780.4 |
| C15 | 0.0 |
| total in the walk | 1445.4 |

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

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-real
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 1411e6292d0dcf819009b998b652f2ac  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=1411e6292d0dcf819009b998b652f2ac installed_md5=1411e6292d0dcf819009b998b652f2ac |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 7094 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.5 |
| C30a | 21.1 |
| C30b | 0.0 |
| C14 | 0.4 |
| C18 | 1.6 |
| C31 | 685.4 |
| C15 | 0.0 |
| total in the walk | 713.0 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 3 failed, 4 not tested (0 of them unmeasurable here: none), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 3 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api34-paths
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C08 | icon_to_first_screen | PASS | OPENED in 2563 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2148 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2112 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2022 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2022 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2001 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1983 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1955 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2092 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2011 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1988 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1992 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2005 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1986 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1964 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2007 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 2276 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.4 |
| C08 | 32.2 |
| C09 | 39.2 |
| C10 | 44.5 |
| C11 | 32.1 |
| C22 | 40.0 |
| C23 | 40.2 |
| C24 | 45.8 |
| C25 | 40.6 |
| C08r2 | 19.8 |
| C09r2 | 35.2 |
| C10r2 | 42.4 |
| C11r2 | 31.4 |
| C22r2 | 39.7 |
| C23r2 | 40.2 |
| C24r2 | 39.9 |
| C25r2 | 40.6 |
| C14 | 0.3 |
| C18 | 1.0 |
| C31 | 451.0 |
| C15 | 0.0 |
| total in the walk | 1059.5 |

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

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-real
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 47b34245fedc602c851933ac125c250e  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=47b34245fedc602c851933ac125c250e installed_md5=47b34245fedc602c851933ac125c250e |
| C30a | real_build_opens | PASS | opened: icon tapped (workspace, try 1 attempt 2) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6768 ms; cloud: no cloud-config problem logged |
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
| C30a | 27.0 |
| C30b | 0.0 |
| C14 | 0.4 |
| C18 | 2.0 |
| C31 | 694.8 |
| C15 | 0.0 |
| total in the walk | 729.8 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 3 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 3 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-33d6de45dc14569a58baf8b99750fd04ccff7404-api34-money
# gate — ab32918a41d861a8a692a1fa872b8b29f765bf41

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api29-flow
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1303 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 1482 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.0 |
| C17 | 29.8 |
| C19 | 28.2 |
| C19b | 12.1 |
| C14 | 0.3 |
| C18 | 1.0 |
| C31 | 352.3 |
| C15 | 0.0 |
| total in the walk | 426.7 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api29-money
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1180 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | 50 ج.م | دفعة واحدة | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 11:48 ص · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ |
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
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» after 1 swipe(s) and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.4 |
| C20a | 153.3 |
| C20b | 1.4 |
| C20c | 12.3 |
| C20d | 20.2 |
| C20e | 28.7 |
| C20f | 26.4 |
| C20g | 67.2 |
| C20h | 103.8 |
| C21a | 39.6 |
| C21b | 13.3 |
| C21c | 7.1 |
| C21d | 12.5 |
| C21e | 65.8 |
| C21f | 0.0 |
| C12 | 161.8 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 64.1 |
| C14 | 2.2 |
| C18 | 0.7 |
| C31 | 341.9 |
| C15 | 0.0 |
| total in the walk | 1128.1 |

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

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api29-paths
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C08 | icon_to_first_screen | PASS | OPENED in 1249 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1164 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2047 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1161 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1159 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1147 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1159 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1806 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1166 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1292 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1151 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1146 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1161 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1138 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1158 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 1483 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.6 |
| C08 | 17.6 |
| C09 | 22.2 |
| C10 | 27.0 |
| C11 | 20.4 |
| C22 | 24.5 |
| C23 | 24.6 |
| C24 | 28.5 |
| C25 | 24.9 |
| C08r2 | 13.8 |
| C09r2 | 21.4 |
| C10r2 | 25.7 |
| C11r2 | 20.0 |
| C22r2 | 24.4 |
| C23r2 | 24.7 |
| C24r2 | 24.3 |
| C25r2 | 25.0 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 359.4 |
| C15 | 0.0 |
| total in the walk | 731.8 |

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

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api30-flow
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1224 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 1794 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.9 |
| C17 | 45.2 |
| C19 | 35.8 |
| C19b | 16.9 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 422.9 |
| C15 | 0.0 |
| total in the walk | 529.3 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api30-money
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2109) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1521 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 11:48 ص · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ | مسح | 27/12/2026 |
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
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» after 1 swipe(s) and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 7.2 |
| C20a | 166.7 |
| C20b | 1.7 |
| C20c | 14.8 |
| C20d | 25.2 |
| C20e | 35.7 |
| C20f | 32.7 |
| C20g | 82.7 |
| C20h | 128.3 |
| C21a | 46.9 |
| C21b | 16.5 |
| C21c | 9.4 |
| C21d | 15.0 |
| C21e | 72.3 |
| C21f | 0.0 |
| C12 | 191.6 |
| C12b | 0.3 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 77.4 |
| C14 | 2.0 |
| C18 | 0.6 |
| C31 | 390.4 |
| C15 | 0.0 |
| total in the walk | 1317.4 |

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

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api30-paths
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C08 | icon_to_first_screen | PASS | OPENED in 4428 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1532 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1597 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1527 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1529 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1536 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1508 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1512 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1640 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1531 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1565 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1517 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1526 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1560 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1521 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1515 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 1637 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.8 |
| C08 | 22.1 |
| C09 | 27.9 |
| C10 | 33.5 |
| C11 | 33.9 |
| C22 | 32.0 |
| C23 | 32.3 |
| C24 | 37.4 |
| C25 | 32.4 |
| C08r2 | 15.5 |
| C09r2 | 27.9 |
| C10r2 | 33.6 |
| C11r2 | 33.9 |
| C22r2 | 32.3 |
| C23r2 | 32.4 |
| C24r2 | 32.3 |
| C25r2 | 32.4 |
| C14 | 0.2 |
| C18 | 0.5 |
| C31 | 423.8 |
| C15 | 0.0 |
| total in the walk | 923.1 |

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

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api34-flow
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['كريم عبد الله'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1299 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 2677 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.9 |
| C17 | 60.7 |
| C19 | 53.4 |
| C19b | 24.6 |
| C14 | 0.6 |
| C18 | 2.7 |
| C31 | 472.1 |
| C15 | 0.0 |
| total in the walk | 620.0 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api34-money
# gate — 49a211ef3893218eb394ce87344c13514eb99459

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api29-flow
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1303 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 3.3 |
| C17 | 36.6 |
| C19 | 29.5 |
| C19b | 12.8 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 642.9 |
| C15 | 0.0 |
| total in the walk | 726.3 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api29-money
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1213 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | 50 ج.م | دفعة واحدة | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 4:45 ص · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1307) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · الحسابات · بحث · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 26/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 29/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · الحسابات · بحث · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 26/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 29/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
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
| C20a | 160.3 |
| C20b | 1.5 |
| C20c | 12.4 |
| C20d | 20.7 |
| C20e | 29.3 |
| C20f | 27.2 |
| C20g | 68.9 |
| C20h | 107.0 |
| C21a | 41.0 |
| C21b | 13.7 |
| C21c | 8.0 |
| C21d | 12.8 |
| C21e | 67.3 |
| C21f | 0.0 |
| C12 | 166.8 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 65.9 |
| C14 | 2.4 |
| C18 | 0.9 |
| C31 | 604.8 |
| C15 | 0.8 |
| total in the walk | 1417.7 |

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

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api29-paths
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C08 | icon_to_first_screen | PASS | OPENED in 7305 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2308 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 3086 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1242 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1221 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1238 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1213 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1233 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2301 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1232 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1263 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1199 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1229 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1234 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1228 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1208 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.0 |
| C08 | 33.8 |
| C09 | 33.4 |
| C10 | 34.9 |
| C11 | 23.6 |
| C22 | 26.1 |
| C23 | 26.3 |
| C24 | 30.3 |
| C25 | 27.1 |
| C08r2 | 15.1 |
| C09r2 | 23.0 |
| C10r2 | 28.1 |
| C11r2 | 21.5 |
| C22r2 | 26.1 |
| C23r2 | 26.5 |
| C24r2 | 26.1 |
| C25r2 | 26.8 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 658.0 |
| C15 | 0.0 |
| total in the walk | 1092.8 |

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

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api30-flow
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1224 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 1.9 |
| C17 | 52.7 |
| C19 | 34.7 |
| C19b | 15.6 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 724.7 |
| C15 | 0.0 |
| total in the walk | 830.8 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api30-money
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2109) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1517 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 4:45 ص · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ | مسح | 27/12/2026 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1386) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 26/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 29/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 26/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 27/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 29/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 29/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج |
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
| C20a | 162.6 |
| C20b | 1.7 |
| C20c | 14.8 |
| C20d | 25.5 |
| C20e | 35.9 |
| C20f | 32.9 |
| C20g | 83.0 |
| C20h | 127.7 |
| C21a | 47.2 |
| C21b | 16.5 |
| C21c | 9.0 |
| C21d | 14.9 |
| C21e | 71.6 |
| C21f | 0.0 |
| C12 | 189.3 |
| C12b | 0.3 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 76.6 |
| C14 | 2.0 |
| C18 | 0.6 |
| C31 | 672.3 |
| C15 | 0.0 |
| total in the walk | 1589.5 |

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

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api30-paths
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C08 | icon_to_first_screen | PASS | OPENED in 1560 ms; START lines: 3 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1597 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1713 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1553 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1581 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1632 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1569 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1655 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1612 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1618 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1569 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1562 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1592 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1578 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1577 ms |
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
| C08 | 39.9 |
| C09 | 28.7 |
| C10 | 35.2 |
| C11 | 35.3 |
| C22 | 33.1 |
| C23 | 33.2 |
| C24 | 38.7 |
| C25 | 33.6 |
| C08r2 | 15.8 |
| C09r2 | 28.6 |
| C10r2 | 34.2 |
| C11r2 | 35.0 |
| C22r2 | 33.1 |
| C23r2 | 33.3 |
| C24r2 | 33.2 |
| C25r2 | 33.5 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 743.9 |
| C15 | 0.0 |
| total in the walk | 1273.2 |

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

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api34-flow
# gate — cf02c641926c6f5f59182e62d8e8709eef014f44

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api29-flow
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1303 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 4.5 |
| C17 | 50.5 |
| C19 | 32.8 |
| C19b | 12.5 |
| C14 | 0.4 |
| C18 | 1.1 |
| C31 | 645.5 |
| C15 | 0.0 |
| total in the walk | 747.3 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api29-money
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1216 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1307) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,803][312,935] (bottom 935 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.1 |
| C20a | 161.5 |
| C20b | 1.5 |
| C20c | 12.3 |
| C20d | 20.5 |
| C20e | 29.3 |
| C20f | 23.0 |
| C20g | 72.8 |
| C20h | 104.5 |
| C21a | 40.5 |
| C21b | 13.6 |
| C21c | 7.5 |
| C21d | 13.0 |
| C21e | 67.5 |
| C21f | 0.0 |
| C12 | 164.7 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 66.4 |
| C14 | 2.4 |
| C18 | 0.9 |
| C31 | 569.7 |
| C15 | 0.0 |
| total in the walk | 1377.1 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api29-paths
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C08 | icon_to_first_screen | PASS | OPENED in 5710 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1276 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2450 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1275 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1201 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1201 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1203 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1198 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1996 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1269 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1185 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1194 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1214 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1198 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.3 |
| C08 | 30.0 |
| C09 | 28.0 |
| C10 | 29.5 |
| C11 | 22.3 |
| C22 | 25.6 |
| C23 | 25.6 |
| C24 | 29.8 |
| C25 | 26.0 |
| C08r2 | 14.5 |
| C09r2 | 22.2 |
| C10r2 | 27.0 |
| C11r2 | 20.9 |
| C22r2 | 25.3 |
| C23r2 | 25.7 |
| C24r2 | 25.3 |
| C25r2 | 25.8 |
| C14 | 0.2 |
| C18 | 0.7 |
| C31 | 658.2 |
| C15 | 0.0 |
| total in the walk | 1067.9 |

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

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api30-flow
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1224 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 5.2 |
| C17 | 36.3 |
| C19 | 33.6 |
| C19b | 15.8 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 717.4 |
| C15 | 0.0 |
| total in the walk | 809.4 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api30-money
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2109) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1539 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1386) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,803][312,935] (bottom 935 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» after 1 swipe(s) and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.8 |
| C20a | 165.5 |
| C20b | 1.8 |
| C20c | 14.9 |
| C20d | 25.6 |
| C20e | 36.1 |
| C20f | 28.6 |
| C20g | 88.7 |
| C20h | 128.6 |
| C21a | 47.5 |
| C21b | 16.7 |
| C21c | 9.3 |
| C21d | 15.2 |
| C21e | 72.9 |
| C21f | 0.0 |
| C12 | 192.2 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 78.0 |
| C14 | 2.2 |
| C18 | 0.7 |
| C31 | 393.3 |
| C15 | 0.0 |
| total in the walk | 1322.0 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api30-paths
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C08 | icon_to_first_screen | FAIL | WRONG_TARGET in 36849 ms; scrolled 3; missing: طابور النهاردة; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1533 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1607 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1530 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1539 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1531 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1528 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1517 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1581 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1522 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1518 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1517 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1539 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1534 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1529 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1518 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.8 |
| C08 | 55.4 |
| C09 | 45.9 |
| C10 | 33.5 |
| C11 | 34.1 |
| C22 | 32.6 |
| C23 | 32.6 |
| C24 | 37.1 |
| C25 | 32.1 |
| C08r2 | 15.6 |
| C09r2 | 27.6 |
| C10r2 | 32.6 |
| C11r2 | 33.9 |
| C22r2 | 32.1 |
| C23r2 | 32.3 |
| C24r2 | 32.6 |
| C25r2 | 32.6 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 738.0 |
| C15 | 0.0 |
| total in the walk | 1284.2 |

## Evidence

- C08 FAIL: C08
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

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api34-flow
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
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
| C06 | 2.9 |
| C17 | 56.8 |
| C19 | 47.4 |
| C19b | 22.4 |
| C14 | 0.6 |
| C18 | 1.8 |
| C31 | 780.6 |
| C15 | 0.0 |
| total in the walk | 912.5 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api34-money
# gate — 8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api29-flow
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C17 | bottom_nav_matches_spec | FAIL | nav []; missing from the spec's 5 tabs: ['الرئيسية', 'الحجوزات', 'المرضى', 'التقارير', 'المزيد'] |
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
| C06 | 2.5 |
| C17 | 26.9 |
| C19 | 28.2 |
| C19b | 0.0 |
| C14 | 0.3 |
| C18 | 0.7 |
| C31 | 527.1 |
| C15 | 0.0 |
| total in the walk | 585.7 |

## Evidence

- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api29-money
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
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
| C06 | 3.4 |
| C20a | 67.5 |
| C20b | 1.2 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 31.5 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 339.8 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 54.4 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 570.4 |
| C15 | 0.0 |
| total in the walk | 1070.5 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api29-paths
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C08 | icon_to_first_screen | PASS | OPENED in 6187 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1235 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2850 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1223 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1201 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1200 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2007 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1268 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1182 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1210 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1179 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1177 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.8 |
| C08 | 24.6 |
| C09 | 42.8 |
| C10 | 34.8 |
| C11 | 45.9 |
| C22 | 35.1 |
| C23 | 43.3 |
| C24 | 47.3 |
| C25 | 30.6 |
| C08r2 | 14.2 |
| C09r2 | 35.4 |
| C10r2 | 31.8 |
| C11r2 | 44.7 |
| C22r2 | 35.0 |
| C23r2 | 43.1 |
| C24r2 | 43.2 |
| C25r2 | 30.7 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 543.0 |
| C15 | 0.0 |
| total in the walk | 1130.1 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api30-flow
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C17 | bottom_nav_matches_spec | FAIL | nav []; missing from the spec's 5 tabs: ['الرئيسية', 'الحجوزات', 'المرضى', 'التقارير', 'المزيد'] |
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
| C06 | 10.6 |
| C17 | 45.6 |
| C19 | 37.4 |
| C19b | 0.0 |
| C14 | 0.3 |
| C18 | 1.1 |
| C31 | 607.2 |
| C15 | 0.0 |
| total in the walk | 702.2 |

## Evidence

- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api30-money
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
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
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — locked in 1799 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C20a | 69.1 |
| C20b | 0.9 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 40.5 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 439.2 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 68.6 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 378.4 |
| C15 | 0.0 |
| total in the walk | 1003.9 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api30-paths
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C08 | icon_to_first_screen | PASS | OPENED in 1983 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1574 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1632 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1571 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1576 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1558 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2004 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1572 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1560 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1572 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1570 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1565 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1554 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.9 |
| C08 | 29.2 |
| C09 | 46.3 |
| C10 | 41.2 |
| C11 | 59.8 |
| C22 | 45.5 |
| C23 | 54.5 |
| C24 | 59.6 |
| C25 | 38.5 |
| C08r2 | 16.6 |
| C09r2 | 45.4 |
| C10r2 | 39.2 |
| C11r2 | 59.8 |
| C22r2 | 45.5 |
| C23r2 | 54.5 |
| C24r2 | 54.5 |
| C25r2 | 38.4 |
| C14 | 0.3 |
| C18 | 0.7 |
| C31 | 619.6 |
| C15 | 0.0 |
| total in the walk | 1352.0 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api34-flow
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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api34-money
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 2005 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1377) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,795][312,927] (bottom 927 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار ناقصة — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.3 |
| C20a | 201.8 |
| C20b | 2.4 |
| C20c | 15.4 |
| C20d | 30.3 |
| C20e | 41.0 |
| C20f | 34.2 |
| C20g | 103.3 |
| C20h | 143.1 |
| C21a | 57.5 |
| C21b | 20.5 |
| C21c | 10.8 |
| C21d | 18.7 |
| C21e | 87.6 |
| C21f | 0.0 |
| C12 | 194.6 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 85.6 |
| C14 | 3.0 |
| C18 | 1.3 |
| C31 | 774.6 |
| C15 | 0.0 |
| total in the walk | 1830.4 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api34-paths
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C08 | icon_to_first_screen | PASS | OPENED in 10870 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2488 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 3058 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2078 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2150 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2084 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2022 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2092 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2096 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2134 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2073 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2128 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2118 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2064 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2033 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 2104 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.1 |
| C08 | 39.2 |
| C09 | 46.7 |
| C10 | 48.7 |
| C11 | 35.5 |
| C22 | 42.7 |
| C23 | 43.0 |
| C24 | 49.3 |
| C25 | 43.0 |
| C08r2 | 21.0 |
| C09r2 | 37.6 |
| C10r2 | 45.3 |
| C11r2 | 33.4 |
| C22r2 | 42.4 |
| C23r2 | 43.1 |
| C24r2 | 42.2 |
| C25r2 | 42.5 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 709.3 |
| C15 | 0.0 |
| total in the walk | 1370.6 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-real
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 50c423f3c216a82d840aee90605b5d01  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=50c423f3c216a82d840aee90605b5d01 installed_md5=50c423f3c216a82d840aee90605b5d01 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 4570 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.1 |
| C30a | 22.7 |
| C30b | 0.0 |
| C14 | 0.6 |
| C18 | 1.1 |
| C31 | 690.4 |
| C15 | 0.0 |
| total in the walk | 719.9 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 1 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 25 checks, 1 failed, 19 not tested (1 of them unmeasurable here: C31), 18 gaps
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 1 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 25 checks, 1 failed, 19 not tested (1 of them unmeasurable here: C31), 18 gaps
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 2 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api34-paths
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C08 | icon_to_first_screen | PASS | OPENED in 9082 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2105 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2773 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2039 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2174 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2081 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2080 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2044 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 5271 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2088 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2530 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2052 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2143 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2095 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2035 ms |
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
| C06 | 4.4 |
| C08 | 85.0 |
| C09 | 39.3 |
| C10 | 46.8 |
| C11 | 33.5 |
| C22 | 41.9 |
| C23 | 42.6 |
| C24 | 48.2 |
| C25 | 42.8 |
| C08r2 | 21.8 |
| C09r2 | 37.5 |
| C10r2 | 43.9 |
| C11r2 | 33.3 |
| C22r2 | 42.1 |
| C23r2 | 42.4 |
| C24r2 | 41.7 |
| C25r2 | 42.2 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 777.2 |
| C15 | 0.0 |
| total in the walk | 1468.2 |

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

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-real
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 65a243ddd9ce3f42a9da6457a709b299  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=65a243ddd9ce3f42a9da6457a709b299 installed_md5=65a243ddd9ce3f42a9da6457a709b299 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 3829 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.4 |
| C30a | 21.7 |
| C30b | 0.0 |
| C14 | 0.4 |
| C18 | 1.8 |
| C31 | 687.2 |
| C15 | 0.0 |
| total in the walk | 714.5 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 2 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 2 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 1 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api34-money
# gate — cf02c641926c6f5f59182e62d8e8709eef014f44

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api29-flow
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1303 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 4.5 |
| C17 | 50.5 |
| C19 | 32.8 |
| C19b | 12.5 |
| C14 | 0.4 |
| C18 | 1.1 |
| C31 | 645.5 |
| C15 | 0.0 |
| total in the walk | 747.3 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api29-money
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1216 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1307) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,803][312,935] (bottom 935 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.1 |
| C20a | 161.5 |
| C20b | 1.5 |
| C20c | 12.3 |
| C20d | 20.5 |
| C20e | 29.3 |
| C20f | 23.0 |
| C20g | 72.8 |
| C20h | 104.5 |
| C21a | 40.5 |
| C21b | 13.6 |
| C21c | 7.5 |
| C21d | 13.0 |
| C21e | 67.5 |
| C21f | 0.0 |
| C12 | 164.7 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 66.4 |
| C14 | 2.4 |
| C18 | 0.9 |
| C31 | 569.7 |
| C15 | 0.0 |
| total in the walk | 1377.1 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api29-paths
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C08 | icon_to_first_screen | PASS | OPENED in 5710 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1276 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2450 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1275 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1201 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1201 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1203 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1198 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1996 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1269 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1185 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1194 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1214 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1212 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1198 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.3 |
| C08 | 30.0 |
| C09 | 28.0 |
| C10 | 29.5 |
| C11 | 22.3 |
| C22 | 25.6 |
| C23 | 25.6 |
| C24 | 29.8 |
| C25 | 26.0 |
| C08r2 | 14.5 |
| C09r2 | 22.2 |
| C10r2 | 27.0 |
| C11r2 | 20.9 |
| C22r2 | 25.3 |
| C23r2 | 25.7 |
| C24r2 | 25.3 |
| C25r2 | 25.8 |
| C14 | 0.2 |
| C18 | 0.7 |
| C31 | 658.2 |
| C15 | 0.0 |
| total in the walk | 1067.9 |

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

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api30-flow
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1224 px with طباعة, نسخ, إغلاق around it |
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
| C06 | 5.2 |
| C17 | 36.3 |
| C19 | 33.6 |
| C19b | 15.8 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 717.4 |
| C15 | 0.0 |
| total in the walk | 809.4 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api30-money
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2109) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1539 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1386) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · الوضع الليلي · الإشعارات · بحث · الحسابات · القائمة | مدير | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | حشو · 400 ج.م | تنظيف جير · 250 ج |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,803][312,935] (bottom 935 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» after 1 swipe(s) and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.8 |
| C20a | 165.5 |
| C20b | 1.8 |
| C20c | 14.9 |
| C20d | 25.6 |
| C20e | 36.1 |
| C20f | 28.6 |
| C20g | 88.7 |
| C20h | 128.6 |
| C21a | 47.5 |
| C21b | 16.7 |
| C21c | 9.3 |
| C21d | 15.2 |
| C21e | 72.9 |
| C21f | 0.0 |
| C12 | 192.2 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 78.0 |
| C14 | 2.2 |
| C18 | 0.7 |
| C31 | 393.3 |
| C15 | 0.0 |
| total in the walk | 1322.0 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api30-paths
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C08 | icon_to_first_screen | FAIL | WRONG_TARGET in 36849 ms; scrolled 3; missing: طابور النهاردة; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1533 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1607 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1530 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1539 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1531 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1528 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1517 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1581 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1522 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1518 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1517 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1539 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1534 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1529 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1518 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.8 |
| C08 | 55.4 |
| C09 | 45.9 |
| C10 | 33.5 |
| C11 | 34.1 |
| C22 | 32.6 |
| C23 | 32.6 |
| C24 | 37.1 |
| C25 | 32.1 |
| C08r2 | 15.6 |
| C09r2 | 27.6 |
| C10r2 | 32.6 |
| C11r2 | 33.9 |
| C22r2 | 32.1 |
| C23r2 | 32.3 |
| C24r2 | 32.6 |
| C25r2 | 32.6 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 738.0 |
| C15 | 0.0 |
| total in the walk | 1284.2 |

## Evidence

- C08 FAIL: C08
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

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api34-flow
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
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
| C06 | 2.9 |
| C17 | 56.8 |
| C19 | 47.4 |
| C19b | 22.4 |
| C14 | 0.6 |
| C18 | 1.8 |
| C31 | 780.6 |
| C15 | 0.0 |
| total in the walk | 912.5 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api34-money
# gate — 8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api29-flow
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C17 | bottom_nav_matches_spec | FAIL | nav []; missing from the spec's 5 tabs: ['الرئيسية', 'الحجوزات', 'المرضى', 'التقارير', 'المزيد'] |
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
| C06 | 2.5 |
| C17 | 26.9 |
| C19 | 28.2 |
| C19b | 0.0 |
| C14 | 0.3 |
| C18 | 0.7 |
| C31 | 527.1 |
| C15 | 0.0 |
| total in the walk | 585.7 |

## Evidence

- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api29-money
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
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
| C06 | 3.4 |
| C20a | 67.5 |
| C20b | 1.2 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 31.5 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 339.8 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 54.4 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 570.4 |
| C15 | 0.0 |
| total in the walk | 1070.5 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api29-paths
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C08 | icon_to_first_screen | PASS | OPENED in 6187 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1235 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2850 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1223 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1201 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1200 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2007 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1268 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1182 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1210 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1179 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1177 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.8 |
| C08 | 24.6 |
| C09 | 42.8 |
| C10 | 34.8 |
| C11 | 45.9 |
| C22 | 35.1 |
| C23 | 43.3 |
| C24 | 47.3 |
| C25 | 30.6 |
| C08r2 | 14.2 |
| C09r2 | 35.4 |
| C10r2 | 31.8 |
| C11r2 | 44.7 |
| C22r2 | 35.0 |
| C23r2 | 43.1 |
| C24r2 | 43.2 |
| C25r2 | 30.7 |
| C14 | 0.2 |
| C18 | 0.6 |
| C31 | 543.0 |
| C15 | 0.0 |
| total in the walk | 1130.1 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api30-flow
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C17 | bottom_nav_matches_spec | FAIL | nav []; missing from the spec's 5 tabs: ['الرئيسية', 'الحجوزات', 'المرضى', 'التقارير', 'المزيد'] |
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
| C06 | 10.6 |
| C17 | 45.6 |
| C19 | 37.4 |
| C19b | 0.0 |
| C14 | 0.3 |
| C18 | 1.1 |
| C31 | 607.2 |
| C15 | 0.0 |
| total in the walk | 702.2 |

## Evidence

- C17 FAIL: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api30-money
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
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
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — locked in 1799 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.9 |
| C20a | 69.1 |
| C20b | 0.9 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 40.5 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 439.2 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 68.6 |
| C14 | 1.5 |
| C18 | 0.8 |
| C31 | 378.4 |
| C15 | 0.0 |
| total in the walk | 1003.9 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api30-paths
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C08 | icon_to_first_screen | PASS | OPENED in 1983 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1574 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1632 ms |
| C11 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1567 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1571 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1576 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1558 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2004 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1572 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1560 ms |
| C11r2 | reports_tab | FAIL | «التقارير» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1572 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1570 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1565 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1554 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.9 |
| C08 | 29.2 |
| C09 | 46.3 |
| C10 | 41.2 |
| C11 | 59.8 |
| C22 | 45.5 |
| C23 | 54.5 |
| C24 | 59.6 |
| C25 | 38.5 |
| C08r2 | 16.6 |
| C09r2 | 45.4 |
| C10r2 | 39.2 |
| C11r2 | 59.8 |
| C22r2 | 45.5 |
| C23r2 | 54.5 |
| C24r2 | 54.5 |
| C25r2 | 38.4 |
| C14 | 0.3 |
| C18 | 0.7 |
| C31 | 619.6 |
| C15 | 0.0 |
| total in the walk | 1352.0 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api34-flow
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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api34-money
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 2005 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1377) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing «خصم − 50» after 3 swipe(s) of the file, so they are not on the page and not merely below the first screen (the screen says the selected tab is not saying). It says: د. محمود · بحث · الوضع الليلي · الإشعارات · الحسابات · القائمة | مدير | + زيارة / خدمة · + دفعة · + خصم | تعديل الفلوس · + متابعة · + روشتة | 📍 ابودره | كشف الحساب · عليه 800 ج.م | التاريخ · البيان · المبلغ · الرصيد بعدها | 25/12/2026 · حشو · 400 · عليه 400 ج.م · ج.م | 26/12/2026 · دفعة · كاش · 200 · عليه 200 ج.م · ج.م | حشو + تنظيف جير | 28/12/2026 · 600 · عليه 800 ج.م · ج.م · الخدمات 650 ج.م بعد خصم 50 ج.م | الزيارات (2) · المدفوعات (1) · الخصومات (0) | 28/12/2026 · 600 ج.م | الخدمات 650 ج.م | |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12b | biometric_prompt | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build |
| C12e | lock_button_tap_unlocks_at_font_13 | PASS | font 1.3, «دخول» at [66,795][312,927] (bottom 927 of 2340 px), tapped with the keyboard up: the right password opened the app |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار ناقصة — ناقص: home-followups-day.png, home-followups-night.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.3 |
| C20a | 201.8 |
| C20b | 2.4 |
| C20c | 15.4 |
| C20d | 30.3 |
| C20e | 41.0 |
| C20f | 34.2 |
| C20g | 103.3 |
| C20h | 143.1 |
| C21a | 57.5 |
| C21b | 20.5 |
| C21c | 10.8 |
| C21d | 18.7 |
| C21e | 87.6 |
| C21f | 0.0 |
| C12 | 194.6 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 85.6 |
| C14 | 3.0 |
| C18 | 1.3 |
| C31 | 774.6 |
| C15 | 0.0 |
| total in the walk | 1830.4 |

## Evidence

- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d FAIL: C20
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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-api34-paths
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 f0cd66350983b45fb5760c00dcd3d1a9  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=f0cd66350983b45fb5760c00dcd3d1a9 installed_md5=f0cd66350983b45fb5760c00dcd3d1a9 |
| C08 | icon_to_first_screen | PASS | OPENED in 10870 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2488 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 3058 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2078 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2101 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2150 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2084 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2022 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2092 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2096 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2134 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2073 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2128 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2118 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2064 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2033 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 2104 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.1 |
| C08 | 39.2 |
| C09 | 46.7 |
| C10 | 48.7 |
| C11 | 35.5 |
| C22 | 42.7 |
| C23 | 43.0 |
| C24 | 49.3 |
| C25 | 43.0 |
| C08r2 | 21.0 |
| C09r2 | 37.6 |
| C10r2 | 45.3 |
| C11r2 | 33.4 |
| C22r2 | 42.4 |
| C23r2 | 43.1 |
| C24r2 | 42.2 |
| C25r2 | 42.5 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 709.3 |
| C15 | 0.0 |
| total in the walk | 1370.6 |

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

## gate-evidence-8fbd7e47a4c9a39d7b94f3cb4b26f428b31d9e15-real
RUN 52358849373  commit 8fbd7e47a4c9  gate fa5901295d
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8fbd7e47a4c9  apk md5 50c423f3c216a82d840aee90605b5d01  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 fa5901295d (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=50c423f3c216a82d840aee90605b5d01 installed_md5=50c423f3c216a82d840aee90605b5d01 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 4570 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.1 |
| C30a | 22.7 |
| C30b | 0.0 |
| C14 | 0.6 |
| C18 | 1.1 |
| C31 | 690.4 |
| C15 | 0.0 |
| total in the walk | 719.9 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 1 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 25 checks, 1 failed, 19 not tested (1 of them unmeasurable here: C31), 18 gaps
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 1 failed, 3 not tested (1 of them unmeasurable here: C31), 2 gaps
::notice::gate: 25 checks, 1 failed, 19 not tested (1 of them unmeasurable here: C31), 18 gaps
::notice::gate: 22 checks, 2 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 2 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-api34-paths
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 914c166e3ab4246818baec49d4613001  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=914c166e3ab4246818baec49d4613001 installed_md5=914c166e3ab4246818baec49d4613001 |
| C08 | icon_to_first_screen | PASS | OPENED in 9082 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2105 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2773 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2039 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2174 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2081 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2080 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2044 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 5271 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2088 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2530 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2052 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2143 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2095 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2035 ms |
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
| C06 | 4.4 |
| C08 | 85.0 |
| C09 | 39.3 |
| C10 | 46.8 |
| C11 | 33.5 |
| C22 | 41.9 |
| C23 | 42.6 |
| C24 | 48.2 |
| C25 | 42.8 |
| C08r2 | 21.8 |
| C09r2 | 37.5 |
| C10r2 | 43.9 |
| C11r2 | 33.3 |
| C22r2 | 42.1 |
| C23r2 | 42.4 |
| C24r2 | 41.7 |
| C25r2 | 42.2 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 777.2 |
| C15 | 0.0 |
| total in the walk | 1468.2 |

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

## gate-evidence-cf02c641926c6f5f59182e62d8e8709eef014f44-real
RUN 52373956536  commit cf02c641926c  gate d0059dc82e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit cf02c641926c  apk md5 65a243ddd9ce3f42a9da6457a709b299  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 d0059dc82e (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=65a243ddd9ce3f42a9da6457a709b299 installed_md5=65a243ddd9ce3f42a9da6457a709b299 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 3829 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.4 |
| C30a | 21.7 |
| C30b | 0.0 |
| C14 | 0.4 |
| C18 | 1.8 |
| C31 | 687.2 |
| C15 | 0.0 |
| total in the walk | 714.5 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 2 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 2 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 1 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-api34-paths
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 2b827686ba605712582d024c8049ecc3  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=2b827686ba605712582d024c8049ecc3 installed_md5=2b827686ba605712582d024c8049ecc3 |
| C08 | icon_to_first_screen | PASS | OPENED in 5639 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2063 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2567 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2051 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2092 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2083 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2060 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2108 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2100 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2075 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2068 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2052 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2067 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2089 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2022 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1992 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.4 |
| C08 | 72.7 |
| C09 | 37.1 |
| C10 | 43.8 |
| C11 | 32.9 |
| C22 | 41.4 |
| C23 | 41.7 |
| C24 | 47.4 |
| C25 | 42.8 |
| C08r2 | 20.1 |
| C09r2 | 36.8 |
| C10r2 | 44.5 |
| C11r2 | 32.8 |
| C22r2 | 41.1 |
| C23r2 | 41.8 |
| C24r2 | 41.2 |
| C25r2 | 41.9 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 780.4 |
| C15 | 0.0 |
| total in the walk | 1445.4 |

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

## gate-evidence-49a211ef3893218eb394ce87344c13514eb99459-real
RUN 52449483852  commit 49a211ef3893  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 49a211ef3893  apk md5 1411e6292d0dcf819009b998b652f2ac  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=1411e6292d0dcf819009b998b652f2ac installed_md5=1411e6292d0dcf819009b998b652f2ac |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 7094 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.5 |
| C30a | 21.1 |
| C30b | 0.0 |
| C14 | 0.4 |
| C18 | 1.6 |
| C31 | 685.4 |
| C15 | 0.0 |
| total in the walk | 713.0 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 3 failed, 4 not tested (0 of them unmeasurable here: none), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 3 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-api34-paths
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 1933009d4ebf8dfc42bac970a931d273  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1933009d4ebf8dfc42bac970a931d273 installed_md5=1933009d4ebf8dfc42bac970a931d273 |
| C08 | icon_to_first_screen | PASS | OPENED in 2563 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2148 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2112 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2022 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2022 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2001 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1983 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1955 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2092 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2011 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1988 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1992 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2005 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1986 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1964 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2007 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 2276 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.4 |
| C08 | 32.2 |
| C09 | 39.2 |
| C10 | 44.5 |
| C11 | 32.1 |
| C22 | 40.0 |
| C23 | 40.2 |
| C24 | 45.8 |
| C25 | 40.6 |
| C08r2 | 19.8 |
| C09r2 | 35.2 |
| C10r2 | 42.4 |
| C11r2 | 31.4 |
| C22r2 | 39.7 |
| C23r2 | 40.2 |
| C24r2 | 39.9 |
| C25r2 | 40.6 |
| C14 | 0.3 |
| C18 | 1.0 |
| C31 | 451.0 |
| C15 | 0.0 |
| total in the walk | 1059.5 |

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

## gate-evidence-ab32918a41d861a8a692a1fa872b8b29f765bf41-real
RUN 52511908601  commit ab32918a41d8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit ab32918a41d8  apk md5 47b34245fedc602c851933ac125c250e  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=47b34245fedc602c851933ac125c250e installed_md5=47b34245fedc602c851933ac125c250e |
| C30a | real_build_opens | PASS | opened: icon tapped (workspace, try 1 attempt 2) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6768 ms; cloud: no cloud-config problem logged |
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
| C30a | 27.0 |
| C30b | 0.0 |
| C14 | 0.4 |
| C18 | 2.0 |
| C31 | 694.8 |
| C15 | 0.0 |
| total in the walk | 729.8 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 3 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 3 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps

## gate-evidence-33d6de45dc14569a58baf8b99750fd04ccff7404-api34-paths
RUN 52528662867  commit 33d6de45dc14  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 33d6de45dc14  apk md5 10a2f23d02793c1cf005444df75a438c  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=10a2f23d02793c1cf005444df75a438c installed_md5=10a2f23d02793c1cf005444df75a438c |
| C08 | icon_to_first_screen | PASS | OPENED in 7682 ms; START lines: 3 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2160 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2904 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2070 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2113 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2102 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2073 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2106 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 5440 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2103 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2314 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2087 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2111 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2142 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2092 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2061 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.8 |
| C08 | 75.3 |
| C09 | 39.0 |
| C10 | 45.5 |
| C11 | 33.6 |
| C22 | 42.3 |
| C23 | 42.9 |
| C24 | 48.4 |
| C25 | 43.4 |
| C08r2 | 21.4 |
| C09r2 | 38.0 |
| C10r2 | 46.0 |
| C11r2 | 33.9 |
| C22r2 | 42.5 |
| C23r2 | 42.6 |
| C24r2 | 41.9 |
| C25r2 | 42.8 |
| C14 | 0.4 |
| C18 | 1.3 |
| C31 | 781.4 |
| C15 | 0.0 |
| total in the walk | 1466.4 |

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

## gate-evidence-33d6de45dc14569a58baf8b99750fd04ccff7404-real
RUN 52528662867  commit 33d6de45dc14  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 33d6de45dc14  apk md5 df46ae7c3f981a88de8791e077794166  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=df46ae7c3f981a88de8791e077794166 installed_md5=df46ae7c3f981a88de8791e077794166 |
| C30a | real_build_opens | PASS | opened: icon tapped (workspace, try 1 attempt 2) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 5712 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 7.5 |
| C30a | 26.3 |
| C30b | 0.0 |
| C14 | 0.3 |
| C18 | 1.0 |
| C31 | 691.1 |
| C15 | 0.0 |
| total in the walk | 726.2 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 3 failed, 4 not tested (0 of them unmeasurable here: none), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 25 checks, 3 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
