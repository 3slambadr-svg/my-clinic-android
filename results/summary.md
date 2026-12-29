# gate — 969683bf58c83e1227dbfc2c5127f21fa3302089

## gate-evidence-969683bf58c83e1227dbfc2c5127f21fa3302089-api29-flow
RUN 52515750678  commit 969683bf58c8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 969683bf58c8  apk md5 1ac510dbb99de104bb06effc83ce38cd  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1ac510dbb99de104bb06effc83ce38cd installed_md5=1ac510dbb99de104bb06effc83ce38cd |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1303 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 1500 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.3 |
| C17 | 35.2 |
| C19 | 29.0 |
| C19b | 12.0 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 348.7 |
| C15 | 0.0 |
| total in the walk | 429.3 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-969683bf58c83e1227dbfc2c5127f21fa3302089-api29-money
RUN 52515750678  commit 969683bf58c8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 969683bf58c8  apk md5 1ac510dbb99de104bb06effc83ce38cd  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1ac510dbb99de104bb06effc83ce38cd installed_md5=1ac510dbb99de104bb06effc83ce38cd |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2108) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1173 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | 50 ج.م | دفعة واحدة | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 12:18 م · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ |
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
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» after 2 swipe(s) and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C20a | 151.4 |
| C20b | 1.4 |
| C20c | 11.6 |
| C20d | 20.2 |
| C20e | 28.6 |
| C20f | 26.5 |
| C20g | 67.1 |
| C20h | 102.7 |
| C21a | 39.4 |
| C21b | 13.1 |
| C21c | 7.3 |
| C21d | 12.3 |
| C21e | 65.7 |
| C21f | 0.0 |
| C12 | 160.3 |
| C12b | 0.3 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 63.8 |
| C14 | 2.1 |
| C18 | 0.7 |
| C31 | 343.4 |
| C15 | 0.0 |
| total in the walk | 1121.8 |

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

## gate-evidence-969683bf58c83e1227dbfc2c5127f21fa3302089-api29-paths
RUN 52515750678  commit 969683bf58c8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 969683bf58c8  apk md5 1ac510dbb99de104bb06effc83ce38cd  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1ac510dbb99de104bb06effc83ce38cd installed_md5=1ac510dbb99de104bb06effc83ce38cd |
| C08 | icon_to_first_screen | PASS | OPENED in 6709 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1274 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1696 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1192 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1240 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1213 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1204 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1185 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1206 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1211 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1286 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1205 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1225 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1234 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1196 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1192 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 1538 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.4 |
| C08 | 30.9 |
| C09 | 28.5 |
| C10 | 30.6 |
| C11 | 21.9 |
| C22 | 25.6 |
| C23 | 25.9 |
| C24 | 29.9 |
| C25 | 26.3 |
| C08r2 | 15.5 |
| C09r2 | 22.7 |
| C10r2 | 27.4 |
| C11r2 | 21.3 |
| C22r2 | 25.7 |
| C23r2 | 25.9 |
| C24r2 | 25.7 |
| C25r2 | 26.3 |
| C14 | 0.2 |
| C18 | 0.7 |
| C31 | 368.6 |
| C15 | 0.0 |
| total in the walk | 785.0 |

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

## gate-evidence-969683bf58c83e1227dbfc2c5127f21fa3302089-api30-flow
RUN 52515750678  commit 969683bf58c8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 969683bf58c8  apk md5 1ac510dbb99de104bb06effc83ce38cd  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1ac510dbb99de104bb06effc83ce38cd installed_md5=1ac510dbb99de104bb06effc83ce38cd |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1224 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 1658 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 1.9 |
| C17 | 39.3 |
| C19 | 33.9 |
| C19b | 15.8 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 408.3 |
| C15 | 0.0 |
| total in the walk | 500.4 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-969683bf58c83e1227dbfc2c5127f21fa3302089-api30-money
RUN 52515750678  commit 969683bf58c8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 969683bf58c8  apk md5 1ac510dbb99de104bb06effc83ce38cd  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1ac510dbb99de104bb06effc83ce38cd installed_md5=1ac510dbb99de104bb06effc83ce38cd |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2109) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | FAIL | balance 200.0 -> 150.0, moved -50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1564 ms) |
| C20f | shows_in_accounts_today | FAIL | no row on the payments screen carries أحمد محمود with فودافون كاش and 50; the screen says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | 50 | تحصيل الشهر | 500 ج.م | 3 دفعات | 3 دفعات مسجلة | 29/12/2026 | أحمد محمود | ج.م | 29/12/2026 12:24 م · فودافون كاش · سجّلها: د. محمود | متابعة | اتحفظ | مسح | 27/12/2026 |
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
| C06 | 5.8 |
| C20a | 174.3 |
| C20b | 1.8 |
| C20c | 20.6 |
| C20d | 26.0 |
| C20e | 36.6 |
| C20f | 33.6 |
| C20g | 84.9 |
| C20h | 132.4 |
| C21a | 48.4 |
| C21b | 17.1 |
| C21c | 10.0 |
| C21d | 15.7 |
| C21e | 73.6 |
| C21f | 0.0 |
| C12 | 194.9 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 79.1 |
| C14 | 2.4 |
| C18 | 0.9 |
| C31 | 395.2 |
| C15 | 0.0 |
| total in the walk | 1353.7 |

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

## gate-evidence-969683bf58c83e1227dbfc2c5127f21fa3302089-api30-paths
RUN 52515750678  commit 969683bf58c8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 969683bf58c8  apk md5 1ac510dbb99de104bb06effc83ce38cd  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1ac510dbb99de104bb06effc83ce38cd installed_md5=1ac510dbb99de104bb06effc83ce38cd |
| C08 | icon_to_first_screen | PASS | OPENED in 1588 ms; START lines: 3 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1576 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1793 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1590 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1584 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1590 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1582 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1596 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1741 ms; START lines: 3 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1597 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1626 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1606 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1580 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1571 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1575 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1557 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 1675 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.4 |
| C08 | 42.3 |
| C09 | 28.9 |
| C10 | 35.3 |
| C11 | 35.2 |
| C22 | 33.5 |
| C23 | 33.6 |
| C24 | 38.7 |
| C25 | 33.8 |
| C08r2 | 31.9 |
| C09r2 | 28.9 |
| C10r2 | 34.5 |
| C11r2 | 35.2 |
| C22r2 | 33.4 |
| C23r2 | 33.4 |
| C24r2 | 33.4 |
| C25r2 | 33.7 |
| C14 | 0.2 |
| C18 | 0.7 |
| C31 | 433.1 |
| C15 | 0.0 |
| total in the walk | 984.1 |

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

## gate-evidence-969683bf58c83e1227dbfc2c5127f21fa3302089-api34-flow
RUN 52515750678  commit 969683bf58c8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 969683bf58c8  apk md5 1ac510dbb99de104bb06effc83ce38cd  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1ac510dbb99de104bb06effc83ce38cd installed_md5=1ac510dbb99de104bb06effc83ce38cd |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['كريم عبد الله'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1299 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-أحمد محمود.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 2484 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.6 |
| C17 | 57.8 |
| C19 | 44.3 |
| C19b | 21.4 |
| C14 | 0.5 |
| C18 | 1.6 |
| C31 | 446.0 |
| C15 | 0.0 |
| total in the walk | 577.2 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-969683bf58c83e1227dbfc2c5127f21fa3302089-api34-money
# gate — 3349d413440719dab1c0338721c8904992dac1be

no lane produced an artifact

## gate-evidence-969683bf58c83e1227dbfc2c5127f21fa3302089-api34-paths
RUN 52515750678  commit 969683bf58c8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 969683bf58c8  apk md5 1ac510dbb99de104bb06effc83ce38cd  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1ac510dbb99de104bb06effc83ce38cd installed_md5=1ac510dbb99de104bb06effc83ce38cd |
| C08 | icon_to_first_screen | PASS | OPENED in 2199 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2058 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2210 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2053 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2084 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2067 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2032 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2039 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2077 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2056 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2091 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2035 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2074 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2055 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2044 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1987 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار مرفوضة — locked in 2357 ms from «اقفل الآن» after 1 swipe(s) to reach it — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-day.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.8 |
| C08 | 26.0 |
| C09 | 38.9 |
| C10 | 46.2 |
| C11 | 32.9 |
| C22 | 41.3 |
| C23 | 41.7 |
| C24 | 47.2 |
| C25 | 42.4 |
| C08r2 | 19.5 |
| C09r2 | 36.8 |
| C10r2 | 44.6 |
| C11r2 | 32.6 |
| C22r2 | 41.3 |
| C23r2 | 41.6 |
| C24r2 | 41.1 |
| C25r2 | 42.0 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 459.3 |
| C15 | 0.0 |
| total in the walk | 1080.8 |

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

## gate-evidence-969683bf58c83e1227dbfc2c5127f21fa3302089-real
RUN 52515750678  commit 969683bf58c8  gate 349f723424
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 969683bf58c8  apk md5 9f22e485c6afd52816d3d2e850ae07fb  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 349f723424 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=9f22e485c6afd52816d3d2e850ae07fb installed_md5=9f22e485c6afd52816d3d2e850ae07fb |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6718 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.2 |
| C30a | 23.5 |
| C30b | 0.0 |
| C14 | 0.5 |
| C18 | 1.3 |
| C31 | 685.4 |
| C15 | 0.0 |
| total in the walk | 714.9 |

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
