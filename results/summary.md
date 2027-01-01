# gate — 1d1ab89d58a3bf581deeaa8a994b85c7e4f2dab9

## gate-evidence-1d1ab89d58a3bf581deeaa8a994b85c7e4f2dab9-api29-flow
RUN 53143904692  commit 1d1ab89d58a3  gate 8c9947ae14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d1ab89d58a3  apk md5 d0187964fd575d11c5c81b48a734326a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 8c9947ae14 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=d0187964fd575d11c5c81b48a734326a installed_md5=d0187964fd575d11c5c81b48a734326a |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['3:38\xa0م', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1281 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-2027-01-01-1baab.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 1.5 |
| C17 | 31.6 |
| C19 | 29.7 |
| C19b | 11.9 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 583.5 |
| C15 | 0.5 |
| total in the walk | 659.9 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

driver exit 

## gate-evidence-1d1ab89d58a3bf581deeaa8a994b85c7e4f2dab9-api29-money
RUN 53143904692  commit 1d1ab89d58a3  gate 8c9947ae14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d1ab89d58a3  apk md5 d0187964fd575d11c5c81b48a734326a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 8c9947ae14 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=d0187964fd575d11c5c81b48a734326a installed_md5=d0187964fd575d11c5c81b48a734326a |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,1938) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved -50.0, expected -50.0 (a payment against a debt lowers it), recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1194 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1307) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | PASS | two service lines with their prices, the discount line, «الخدمات 650», and net 600 on the first screen |
| C21f | statement_row_and_net | PASS | «حشو + تنظيف جير» with «الخدمات 650 بعد خصم 50» under it and 600 in the amount column |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build. DECIDED BY THE DOCTOR 1/1: the bar is not on the lock screen, and the app is meant to work without it. This check is not measured on purpose — it is not a pass and it is not a failure |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build. DECIDED BY THE DOCTOR 1/1: the bar is not on the lock screen, and the app is meant to work without it. This check is not measured on purpose — it is not a pass and it is not a failure |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C12c wrong_password_stays_locked, C12d right_password_opens_tapped_screen

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.1 |
| C20a | 150.6 |
| C20b | 1.4 |
| C20c | 11.7 |
| C20d | 20.8 |
| C20e | 28.7 |
| C20f | 22.5 |
| C20g | 71.5 |
| C20h | 104.0 |
| C21a | 39.3 |
| C21b | 13.3 |
| C21c | 7.8 |
| C21d | 12.3 |
| C21e | 19.4 |
| C21f | 17.3 |
| C12 | 161.1 |
| C12c | 0.3 |
| C12d | 0.0 |
| C14 | 69.6 |
| C18 | 0.6 |
| C31 | 601.3 |
| C15 | 0.7 |
| total in the walk | 1359.3 |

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
- C21e PASS: C21
- C21f PASS: C21
- C12 PASS: C12
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

driver exit 

## gate-evidence-1d1ab89d58a3bf581deeaa8a994b85c7e4f2dab9-api29-paths
RUN 53143904692  commit 1d1ab89d58a3  gate 8c9947ae14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d1ab89d58a3  apk md5 d0187964fd575d11c5c81b48a734326a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 8c9947ae14 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=d0187964fd575d11c5c81b48a734326a installed_md5=d0187964fd575d11c5c81b48a734326a |
| C08 | icon_to_first_screen | PASS | OPENED in 7373 ms; START lines: 4 |
| C09 | patient_row_to_file | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C10 | new_booking | FAIL | «حجز جديد» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1226 ms |
| C22 | expenses_screen | FAIL | «المصروفات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C23 | supplies_screen | FAIL | «مستلزمات العيادة» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C24 | settings_screen | FAIL | «الإعدادات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C25 | booking_row_actions | FAIL | «كريم عبد الله» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 3167 ms; START lines: 4 |
| C09r2 | patient_row_to_file | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C10r2 | new_booking | FAIL | «حجز جديد» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1211 ms |
| C22r2 | expenses_screen | FAIL | «المصروفات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C23r2 | supplies_screen | FAIL | «مستلزمات العيادة» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C24r2 | settings_screen | FAIL | «الإعدادات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C25r2 | booking_row_actions | FAIL | «كريم عبد الله» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.5 |
| C08 | 48.9 |
| C09 | 90.7 |
| C10 | 102.7 |
| C11 | 18.7 |
| C22 | 89.4 |
| C23 | 104.4 |
| C24 | 102.9 |
| C25 | 103.2 |
| C08r2 | 33.8 |
| C09r2 | 85.8 |
| C10r2 | 102.9 |
| C11r2 | 21.9 |
| C22r2 | 86.6 |
| C23r2 | 102.8 |
| C24r2 | 102.4 |
| C25r2 | 103.9 |
| C14 | 0.8 |
| C18 | 0.7 |
| C31 | 589.9 |
| C15 | 0.8 |
| total in the walk | 1897.7 |

## Evidence

- C08 PASS: C08
- C09 FAIL: C09
- C10 FAIL: C10
- C11 PASS: C11
- C22 FAIL: C22
- C23 FAIL: C23
- C24 FAIL: C24
- C25 FAIL: C25
- C08r2 PASS: C08r2
- C09r2 FAIL: C09r2
- C10r2 FAIL: C10r2
- C11r2 PASS: C11r2
- C22r2 FAIL: C22r2
- C23r2 FAIL: C23r2
- C24r2 FAIL: C24r2
- C25r2 FAIL: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

## gate-evidence-1d1ab89d58a3bf581deeaa8a994b85c7e4f2dab9-api30-flow
RUN 53143904692  commit 1d1ab89d58a3  gate 8c9947ae14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d1ab89d58a3  apk md5 d0187964fd575d11c5c81b48a734326a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 8c9947ae14 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=d0187964fd575d11c5c81b48a734326a installed_md5=d0187964fd575d11c5c81b48a734326a |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['2:31\xa0م', 'كريم عبد الله'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1202 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-2027-01-01-1baab.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 1.8 |
| C17 | 40.9 |
| C19 | 34.6 |
| C19b | 16.0 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 655.3 |
| C15 | 0.7 |
| total in the walk | 750.5 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

driver exit 

## gate-evidence-1d1ab89d58a3bf581deeaa8a994b85c7e4f2dab9-api30-money
RUN 53143904692  commit 1d1ab89d58a3  gate 8c9947ae14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d1ab89d58a3  apk md5 d0187964fd575d11c5c81b48a734326a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 8c9947ae14 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=d0187964fd575d11c5c81b48a734326a installed_md5=d0187964fd575d11c5c81b48a734326a |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,1938) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved -50.0, expected -50.0 (a payment against a debt lowers it), recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1534 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1386) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | PASS | two service lines with their prices, the discount line, «الخدمات 650», and net 600 on the first screen |
| C21f | statement_row_and_net | PASS | «حشو + تنظيف جير» with «الخدمات 650 بعد خصم 50» under it and 600 in the amount column |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build. DECIDED BY THE DOCTOR 1/1: the bar is not on the lock screen, and the app is meant to work without it. This check is not measured on purpose — it is not a pass and it is not a failure |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build. DECIDED BY THE DOCTOR 1/1: the bar is not on the lock screen, and the app is meant to work without it. This check is not measured on purpose — it is not a pass and it is not a failure |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار ناقصة — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C12c wrong_password_stays_locked, C12d right_password_opens_tapped_screen, C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C20a | 166.1 |
| C20b | 1.7 |
| C20c | 15.1 |
| C20d | 26.1 |
| C20e | 36.3 |
| C20f | 28.6 |
| C20g | 89.3 |
| C20h | 135.4 |
| C21a | 47.5 |
| C21b | 16.8 |
| C21c | 9.4 |
| C21d | 15.2 |
| C21e | 25.2 |
| C21f | 19.5 |
| C12 | 192.7 |
| C12c | 0.4 |
| C12d | 0.0 |
| C14 | 86.8 |
| C18 | 0.6 |
| C31 | 675.5 |
| C15 | 0.0 |
| total in the walk | 1592.1 |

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
- C21e PASS: C21
- C21f PASS: C21
- C12 PASS: C12
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-1d1ab89d58a3bf581deeaa8a994b85c7e4f2dab9-api30-paths
RUN 53143904692  commit 1d1ab89d58a3  gate 8c9947ae14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d1ab89d58a3  apk md5 d0187964fd575d11c5c81b48a734326a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 8c9947ae14 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=d0187964fd575d11c5c81b48a734326a installed_md5=d0187964fd575d11c5c81b48a734326a |
| C08 | icon_to_first_screen | PASS | OPENED in 1805 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C10 | new_booking | FAIL | «حجز جديد» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1533 ms |
| C22 | expenses_screen | FAIL | «المصروفات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C23 | supplies_screen | FAIL | «مستلزمات العيادة» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C24 | settings_screen | FAIL | «الإعدادات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C25 | booking_row_actions | FAIL | «كريم عبد الله» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1656 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C10r2 | new_booking | FAIL | «حجز جديد» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1534 ms |
| C22r2 | expenses_screen | FAIL | «المصروفات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C23r2 | supplies_screen | FAIL | «مستلزمات العيادة» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C24r2 | settings_screen | FAIL | «الإعدادات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C25r2 | booking_row_actions | FAIL | «كريم عبد الله» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C08 | 26.1 |
| C09 | 118.2 |
| C10 | 115.9 |
| C11 | 34.3 |
| C22 | 101.9 |
| C23 | 116.8 |
| C24 | 117.6 |
| C25 | 135.0 |
| C08r2 | 16.3 |
| C09r2 | 97.2 |
| C10r2 | 135.4 |
| C11r2 | 34.0 |
| C22r2 | 101.4 |
| C23r2 | 118.1 |
| C24r2 | 116.1 |
| C25r2 | 117.3 |
| C14 | 1.0 |
| C18 | 1.0 |
| C31 | 661.9 |
| C15 | 0.6 |
| total in the walk | 2170.0 |

## Evidence

- C08 PASS: C08
- C09 FAIL: C09
- C10 FAIL: C10
- C11 PASS: C11
- C22 FAIL: C22
- C23 FAIL: C23
- C24 FAIL: C24
- C25 FAIL: C25
- C08r2 PASS: C08r2
- C09r2 FAIL: C09r2
- C10r2 FAIL: C10r2
- C11r2 PASS: C11r2
- C22r2 FAIL: C22r2
- C23r2 FAIL: C23r2
- C24r2 FAIL: C24r2
- C25r2 FAIL: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

## gate-evidence-1d1ab89d58a3bf581deeaa8a994b85c7e4f2dab9-api34-flow
RUN 53143904692  commit 1d1ab89d58a3  gate 8c9947ae14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d1ab89d58a3  apk md5 d0187964fd575d11c5c81b48a734326a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 8c9947ae14 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=d0187964fd575d11c5c81b48a734326a installed_md5=d0187964fd575d11c5c81b48a734326a |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['1:36\xa0م', 'كريم عبد الله', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1277 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-2027-01-01-1baab.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.5 |
| C17 | 49.7 |
| C19 | 43.6 |
| C19b | 20.1 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 756.0 |
| C15 | 0.0 |
| total in the walk | 874.5 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-1d1ab89d58a3bf581deeaa8a994b85c7e4f2dab9-api34-money
RUN 53143904692  commit 1d1ab89d58a3  gate 8c9947ae14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d1ab89d58a3  apk md5 d0187964fd575d11c5c81b48a734326a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 8c9947ae14 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=d0187964fd575d11c5c81b48a734326a installed_md5=d0187964fd575d11c5c81b48a734326a |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2086) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved -50.0, expected -50.0 (a payment against a debt lowers it), recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1982 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1377) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | PASS | two service lines with their prices, the discount line, «الخدمات 650», and net 600 on the first screen |
| C21f | statement_row_and_net | PASS | «حشو + تنظيف جير» with «الخدمات 650 بعد خصم 50» under it and 600 in the amount column |
| C12 | lock_holds_without_password | PASS | the bar is not on the lock screen (it came off by the doctor's decision on 26/12), so the tap went to the middle of the screen: the app stayed locked and opened nothing |
| C12c | wrong_password_stays_locked | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build. DECIDED BY THE DOCTOR 1/1: the bar is not on the lock screen, and the app is meant to work without it. This check is not measured on purpose — it is not a pass and it is not a failure |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the bar is not on the lock screen, so the tapped-screen premise does not exist in this build. DECIDED BY THE DOCTOR 1/1: the bar is not on the lock screen, and the app is meant to work without it. This check is not measured on purpose — it is not a pass and it is not a failure |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار ناقصة — ناقص: lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C12c wrong_password_stays_locked, C12d right_password_opens_tapped_screen, C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.3 |
| C20a | 185.0 |
| C20b | 2.2 |
| C20c | 14.9 |
| C20d | 30.4 |
| C20e | 40.1 |
| C20f | 33.4 |
| C20g | 101.6 |
| C20h | 139.9 |
| C21a | 53.8 |
| C21b | 20.0 |
| C21c | 10.5 |
| C21d | 17.5 |
| C21e | 30.6 |
| C21f | 23.9 |
| C12 | 187.2 |
| C12c | 0.3 |
| C12d | 0.0 |
| C14 | 94.2 |
| C18 | 0.8 |
| C31 | 697.6 |
| C15 | 0.0 |
| total in the walk | 1687.2 |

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
- C21e PASS: C21
- C21f PASS: C21
- C12 PASS: C12
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-1d1ab89d58a3bf581deeaa8a994b85c7e4f2dab9-api34-paths
RUN 53143904692  commit 1d1ab89d58a3  gate 8c9947ae14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d1ab89d58a3  apk md5 d0187964fd575d11c5c81b48a734326a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 8c9947ae14 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=d0187964fd575d11c5c81b48a734326a installed_md5=d0187964fd575d11c5c81b48a734326a |
| C08 | icon_to_first_screen | PASS | OPENED in 10077 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2321 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 3146 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2125 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2143 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2245 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2148 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2078 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2165 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2154 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2205 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2155 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2158 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2162 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2103 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2089 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.4 |
| C08 | 36.4 |
| C09 | 77.2 |
| C10 | 73.0 |
| C11 | 35.0 |
| C22 | 68.4 |
| C23 | 68.2 |
| C24 | 68.1 |
| C25 | 68.7 |
| C08r2 | 21.5 |
| C09r2 | 68.9 |
| C10r2 | 70.7 |
| C11r2 | 34.2 |
| C22r2 | 66.9 |
| C23r2 | 67.4 |
| C24r2 | 67.0 |
| C25r2 | 67.7 |
| C14 | 0.5 |
| C18 | 1.4 |
| C31 | 769.4 |
| C15 | 0.0 |
| total in the walk | 1733.0 |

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

## gate-evidence-1d1ab89d58a3bf581deeaa8a994b85c7e4f2dab9-real
RUN 53143904692  commit 1d1ab89d58a3  gate 8c9947ae14
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 1d1ab89d58a3  apk md5 9d6927d4094b0c5cbe6c96ce263ddc93  versionName 1.0.0  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 8c9947ae14 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0 md5=9d6927d4094b0c5cbe6c96ce263ddc93 installed_md5=9d6927d4094b0c5cbe6c96ce263ddc93 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 4137 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن»: not on screen, not in the drawer after «القائمة», not in Settings, and not after 12 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن»: not on screen, not in the drawer after «القائمة», not in Settings, and not after 12 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.2 |
| C30a | 17.9 |
| C30b | 0.0 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 1072.1 |
| C15 | 0.0 |
| total in the walk | 1094.3 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 0 failed, 2 not tested (2 of them unmeasurable here: C12c, C12d), 0 gaps
::notice::gate: 22 checks, 12 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 9 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 0 failed, 3 not tested (3 of them unmeasurable here: C12c, C12d, C31), 0 gaps
::notice::gate: 22 checks, 12 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 23 checks, 0 failed, 3 not tested (3 of them unmeasurable here: C12c, C12d, C31), 0 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
