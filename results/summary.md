# gate — 11ff805d07bfa26598b84d863c10b102d13a17d1

## gate-evidence-11ff805d07bfa26598b84d863c10b102d13a17d1-api29-flow
RUN 53165788038  commit 11ff805d07bf  gate 569f8eb45a
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 11ff805d07bf  apk md5 8399bc1b034732e891e958a0e5184164  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 569f8eb45a (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=8399bc1b034732e891e958a0e5184164 installed_md5=8399bc1b034732e891e958a0e5184164 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['6:40\xa0م', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 3.5 |
| C17 | 29.9 |
| C19 | 27.2 |
| C19b | 11.6 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 576.9 |
| C15 | 0.6 |
| total in the walk | 650.8 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

driver exit 

## gate-evidence-11ff805d07bfa26598b84d863c10b102d13a17d1-api29-money
RUN 53165788038  commit 11ff805d07bf  gate 569f8eb45a
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 11ff805d07bf  apk md5 8399bc1b034732e891e958a0e5184164  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 569f8eb45a (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=8399bc1b034732e891e958a0e5184164 installed_md5=8399bc1b034732e891e958a0e5184164 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,1938) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved -50.0, expected -50.0 (a payment against a debt lowers it), recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1152 ms) |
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
| C06 | 2.7 |
| C20a | 128.6 |
| C20b | 1.3 |
| C20c | 11.4 |
| C20d | 20.0 |
| C20e | 27.9 |
| C20f | 21.9 |
| C20g | 69.3 |
| C20h | 100.0 |
| C21a | 37.7 |
| C21b | 12.8 |
| C21c | 6.9 |
| C21d | 11.8 |
| C21e | 18.7 |
| C21f | 18.5 |
| C12 | 158.5 |
| C12c | 0.3 |
| C12d | 0.0 |
| C14 | 68.4 |
| C18 | 0.6 |
| C31 | 595.3 |
| C15 | 0.6 |
| total in the walk | 1313.2 |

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

## gate-evidence-11ff805d07bfa26598b84d863c10b102d13a17d1-api29-paths
RUN 53165788038  commit 11ff805d07bf  gate 569f8eb45a
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 11ff805d07bf  apk md5 8399bc1b034732e891e958a0e5184164  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 569f8eb45a (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=8399bc1b034732e891e958a0e5184164 installed_md5=8399bc1b034732e891e958a0e5184164 |
| C08 | icon_to_first_screen | PASS | OPENED in 5457 ms; START lines: 4 |
| C09 | patient_row_to_file | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C10 | new_booking | FAIL | «حجز جديد» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1210 ms |
| C22 | expenses_screen | FAIL | «المصروفات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C23 | supplies_screen | FAIL | «مستلزمات العيادة» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C24 | settings_screen | FAIL | «الإعدادات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C25 | booking_row_actions | FAIL | «كريم عبد الله» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 3340 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C10r2 | new_booking | FAIL | «حجز جديد» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1230 ms |
| C22r2 | expenses_screen | FAIL | «المصروفات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C23r2 | supplies_screen | FAIL | «مستلزمات العيادة» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C24r2 | settings_screen | FAIL | «الإعدادات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C25r2 | booking_row_actions | FAIL | NO_CLICKABLE_ANCESTOR: «كريم عبد الله» at [83,1898][997,1950] has no clickable ancestor |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.8 |
| C08 | 43.1 |
| C09 | 86.2 |
| C10 | 104.0 |
| C11 | 18.7 |
| C22 | 90.5 |
| C23 | 104.9 |
| C24 | 104.2 |
| C25 | 104.0 |
| C08r2 | 17.0 |
| C09r2 | 87.1 |
| C10r2 | 104.6 |
| C11r2 | 21.8 |
| C22r2 | 89.4 |
| C23r2 | 103.5 |
| C24r2 | 103.6 |
| C25r2 | 70.9 |
| C14 | 0.7 |
| C18 | 0.7 |
| C31 | 584.1 |
| C15 | 0.8 |
| total in the walk | 1845.6 |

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

## gate-evidence-11ff805d07bfa26598b84d863c10b102d13a17d1-api30-flow
RUN 53165788038  commit 11ff805d07bf  gate 569f8eb45a
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 11ff805d07bf  apk md5 8399bc1b034732e891e958a0e5184164  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 569f8eb45a (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=8399bc1b034732e891e958a0e5184164 installed_md5=8399bc1b034732e891e958a0e5184164 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['5:55\xa0م', 'كريم عبد الله'] |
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
| C06 | 3.9 |
| C17 | 43.8 |
| C19 | 34.4 |
| C19b | 15.9 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 656.3 |
| C15 | 0.7 |
| total in the walk | 756.2 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

driver exit 

## gate-evidence-11ff805d07bfa26598b84d863c10b102d13a17d1-api30-money
RUN 53165788038  commit 11ff805d07bf  gate 569f8eb45a
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 11ff805d07bf  apk md5 8399bc1b034732e891e958a0e5184164  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 569f8eb45a (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=8399bc1b034732e891e958a0e5184164 installed_md5=8399bc1b034732e891e958a0e5184164 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,1938) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved -50.0, expected -50.0 (a payment against a debt lowers it), recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1514 ms) |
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
| C06 | 2.2 |
| C20a | 163.6 |
| C20b | 1.7 |
| C20c | 14.9 |
| C20d | 25.7 |
| C20e | 35.6 |
| C20f | 28.3 |
| C20g | 87.7 |
| C20h | 131.5 |
| C21a | 46.5 |
| C21b | 16.3 |
| C21c | 9.1 |
| C21d | 14.8 |
| C21e | 24.5 |
| C21f | 19.1 |
| C12 | 189.5 |
| C12c | 0.3 |
| C12d | 0.0 |
| C14 | 85.5 |
| C18 | 0.5 |
| C31 | 668.7 |
| C15 | 0.0 |
| total in the walk | 1566.0 |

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

## gate-evidence-11ff805d07bfa26598b84d863c10b102d13a17d1-api30-paths
RUN 53165788038  commit 11ff805d07bf  gate 569f8eb45a
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 11ff805d07bf  apk md5 8399bc1b034732e891e958a0e5184164  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 569f8eb45a (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=8399bc1b034732e891e958a0e5184164 installed_md5=8399bc1b034732e891e958a0e5184164 |
| C08 | icon_to_first_screen | PASS | OPENED in 2145 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C10 | new_booking | FAIL | «حجز جديد» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1558 ms |
| C22 | expenses_screen | FAIL | «المصروفات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C23 | supplies_screen | FAIL | «مستلزمات العيادة» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C24 | settings_screen | FAIL | «الإعدادات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C25 | booking_row_actions | FAIL | «كريم عبد الله» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2333 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C10r2 | new_booking | FAIL | «حجز جديد» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1558 ms |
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
| C08 | 28.9 |
| C09 | 140.3 |
| C10 | 138.1 |
| C11 | 35.3 |
| C22 | 104.3 |
| C23 | 118.2 |
| C24 | 118.1 |
| C25 | 158.4 |
| C08r2 | 17.8 |
| C09r2 | 100.1 |
| C10r2 | 121.0 |
| C11r2 | 35.6 |
| C22r2 | 123.8 |
| C23r2 | 118.5 |
| C24r2 | 119.7 |
| C25r2 | 138.6 |
| C14 | 0.8 |
| C18 | 0.8 |
| C31 | 665.9 |
| C15 | 0.8 |
| total in the walk | 2289.5 |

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

## gate-evidence-11ff805d07bfa26598b84d863c10b102d13a17d1-api34-flow
RUN 53165788038  commit 11ff805d07bf  gate 569f8eb45a
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 11ff805d07bf  apk md5 8399bc1b034732e891e958a0e5184164  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 569f8eb45a (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=8399bc1b034732e891e958a0e5184164 installed_md5=8399bc1b034732e891e958a0e5184164 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['4:56\xa0م', 'كريم عبد الله', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 2.6 |
| C17 | 50.5 |
| C19 | 44.3 |
| C19b | 20.4 |
| C14 | 0.4 |
| C18 | 1.3 |
| C31 | 751.7 |
| C15 | 0.0 |
| total in the walk | 871.2 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-11ff805d07bfa26598b84d863c10b102d13a17d1-api34-money
RUN 53165788038  commit 11ff805d07bf  gate 569f8eb45a
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 11ff805d07bf  apk md5 8399bc1b034732e891e958a0e5184164  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 569f8eb45a (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=8399bc1b034732e891e958a0e5184164 installed_md5=8399bc1b034732e891e958a0e5184164 |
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
| C06 | 2.8 |
| C20a | 193.9 |
| C20b | 2.2 |
| C20c | 15.5 |
| C20d | 31.1 |
| C20e | 40.6 |
| C20f | 33.5 |
| C20g | 102.4 |
| C20h | 140.5 |
| C21a | 56.2 |
| C21b | 20.1 |
| C21c | 10.5 |
| C21d | 18.2 |
| C21e | 30.5 |
| C21f | 23.6 |
| C12 | 189.3 |
| C12c | 0.3 |
| C12d | 0.0 |
| C14 | 95.1 |
| C18 | 0.9 |
| C31 | 703.8 |
| C15 | 0.0 |
| total in the walk | 1711.0 |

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

## gate-evidence-11ff805d07bfa26598b84d863c10b102d13a17d1-api34-paths
RUN 53165788038  commit 11ff805d07bf  gate 569f8eb45a
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 11ff805d07bf  apk md5 8399bc1b034732e891e958a0e5184164  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 569f8eb45a (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=8399bc1b034732e891e958a0e5184164 installed_md5=8399bc1b034732e891e958a0e5184164 |
| C08 | icon_to_first_screen | PASS | OPENED in 2301 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2055 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2208 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1986 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1987 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2007 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1972 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1971 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2002 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2009 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2047 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1982 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1980 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2049 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1974 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1974 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.5 |
| C08 | 27.3 |
| C09 | 67.1 |
| C10 | 66.8 |
| C11 | 31.6 |
| C22 | 62.2 |
| C23 | 62.0 |
| C24 | 62.0 |
| C25 | 62.4 |
| C08r2 | 18.0 |
| C09r2 | 63.6 |
| C10r2 | 64.8 |
| C11r2 | 31.1 |
| C22r2 | 61.8 |
| C23r2 | 62.0 |
| C24r2 | 61.6 |
| C25r2 | 62.7 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 746.6 |
| C15 | 0.0 |
| total in the walk | 1617.3 |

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

## gate-evidence-11ff805d07bfa26598b84d863c10b102d13a17d1-real
RUN 53165788038  commit 11ff805d07bf  gate 569f8eb45a
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 11ff805d07bf  apk md5 ab5479c55ed9799d18080817a56e8e9c  versionName 1.0.0  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 569f8eb45a (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0 md5=ab5479c55ed9799d18080817a56e8e9c installed_md5=ab5479c55ed9799d18080817a56e8e9c |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 7714 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن»: not on screen, not in the drawer after «القائمة», not in Settings, and not after 12 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن»: not on screen, not in the drawer after «القائمة», not in Settings, and not after 12 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 6.7 |
| C30a | 23.4 |
| C30b | 0.0 |
| C14 | 1.1 |
| C18 | 2.6 |
| C31 | 1095.2 |
| C15 | 0.0 |
| total in the walk | 1129.0 |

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
