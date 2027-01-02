# gate — 30a717515508254cff580d94b800c8740a480beb

## gate-evidence-30a717515508254cff580d94b800c8740a480beb-api29-flow
RUN 53310444208  commit 30a717515508  gate 2abb411545
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 30a717515508  apk md5 6572f55933325e260ab60879bc9c9e9b  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 2abb411545 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=6572f55933325e260ab60879bc9c9e9b installed_md5=6572f55933325e260ab60879bc9c9e9b |
| C17 | bottom_nav_matches_spec | PASS | all 6 spec tabs present and in order; extra labels ignored: ['4:02\xa0م', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1281 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-2027-01-02-1baab.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.7 |
| C17 | 30.4 |
| C19 | 28.2 |
| C19b | 12.2 |
| C14 | 0.3 |
| C18 | 1.0 |
| C31 | 589.1 |
| C15 | 0.7 |
| total in the walk | 664.6 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

driver exit 

## gate-evidence-30a717515508254cff580d94b800c8740a480beb-api29-money
RUN 53310444208  commit 30a717515508  gate 2abb411545
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 30a717515508  apk md5 6572f55933325e260ab60879bc9c9e9b  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 2abb411545 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=6572f55933325e260ab60879bc9c9e9b installed_md5=6572f55933325e260ab60879bc9c9e9b |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,1938) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved -50.0, expected -50.0 (a payment against a debt lowers it), recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1190 ms) |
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
| C06 | 2.5 |
| C20a | 144.4 |
| C20b | 1.4 |
| C20c | 11.9 |
| C20d | 20.6 |
| C20e | 28.8 |
| C20f | 22.6 |
| C20g | 71.3 |
| C20h | 104.3 |
| C21a | 39.7 |
| C21b | 13.3 |
| C21c | 7.7 |
| C21d | 12.4 |
| C21e | 19.4 |
| C21f | 17.3 |
| C12 | 161.5 |
| C12c | 0.3 |
| C12d | 0.0 |
| C14 | 70.9 |
| C18 | 0.6 |
| C31 | 600.2 |
| C15 | 0.7 |
| total in the walk | 1351.8 |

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

## gate-evidence-30a717515508254cff580d94b800c8740a480beb-api29-paths
RUN 53310444208  commit 30a717515508  gate 2abb411545
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 30a717515508  apk md5 6572f55933325e260ab60879bc9c9e9b  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 2abb411545 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=6572f55933325e260ab60879bc9c9e9b installed_md5=6572f55933325e260ab60879bc9c9e9b |
| C08 | icon_to_first_screen | PASS | OPENED in 2381 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1367 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2646 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1227 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1254 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1257 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1218 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1220 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1245 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1243 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1364 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1216 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1249 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1233 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1222 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1224 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.3 |
| C08 | 35.4 |
| C09 | 38.8 |
| C10 | 30.6 |
| C11 | 23.8 |
| C22 | 25.1 |
| C23 | 25.0 |
| C24 | 25.1 |
| C25 | 25.6 |
| C08r2 | 20.6 |
| C09r2 | 28.1 |
| C10r2 | 27.0 |
| C11r2 | 23.0 |
| C22r2 | 24.8 |
| C23r2 | 25.3 |
| C24r2 | 24.9 |
| C25r2 | 25.6 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 588.1 |
| C15 | 0.8 |
| total in the walk | 1024.0 |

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

## gate-evidence-30a717515508254cff580d94b800c8740a480beb-api30-flow
RUN 53310444208  commit 30a717515508  gate 2abb411545
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 30a717515508  apk md5 6572f55933325e260ab60879bc9c9e9b  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 2abb411545 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=6572f55933325e260ab60879bc9c9e9b installed_md5=6572f55933325e260ab60879bc9c9e9b |
| C17 | bottom_nav_matches_spec | PASS | all 6 spec tabs present and in order; extra labels ignored: ['3:31\xa0م', 'كريم عبد الله'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1202 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-2027-01-02-1baab.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.4 |
| C17 | 40.4 |
| C19 | 34.1 |
| C19b | 15.7 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 651.8 |
| C15 | 0.7 |
| total in the walk | 747.3 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

driver exit 

## gate-evidence-30a717515508254cff580d94b800c8740a480beb-api30-money
RUN 53310444208  commit 30a717515508  gate 2abb411545
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 30a717515508  apk md5 6572f55933325e260ab60879bc9c9e9b  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 2abb411545 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=6572f55933325e260ab60879bc9c9e9b installed_md5=6572f55933325e260ab60879bc9c9e9b |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,1938) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved -50.0, expected -50.0 (a payment against a debt lowers it), recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1566 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1386) keyboard_up=False screen_changed=yes |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the «الزيارات» tab did not become active: after 1 swipe(s) and pressing it, the statement's own content is still on screen (the tab does not report itself selected). It says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | أهلاً د. محمود | 02/01/2027 | حجز جديد | حجوزات النهاردة | 2 | مفيش حد خلص | مستنيين الدكتور | 0 | مفيش حد مستني | محصّل النهاردة | 0 ج.م | مفيش تحصيل لسه | إجمالي المديونيات | إجمالي مديونيات المتابعات | 800 ج.م | اختصارات | مريض جديد |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the «الزيارات» tab did not become active: after 1 swipe(s) and pressing it, the statement's own content is still on screen (the tab does not report itself selected). It says: القائمة | د. محمود | مدير | بحث | الوضع الليلي | الإشعارات | الحسابات | أهلاً د. محمود | 02/01/2027 | حجز جديد | حجوزات النهاردة | 2 | مفيش حد خلص | مستنيين الدكتور | 0 | مفيش حد مستني | محصّل النهاردة | 0 ج.م | مفيش تحصيل لسه | إجمالي المديونيات | إجمالي مديونيات المتابعات | 800 ج.م | اختصارات | مريض جديد |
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
| C06 | 5.9 |
| C20a | 173.4 |
| C20b | 1.8 |
| C20c | 15.3 |
| C20d | 26.7 |
| C20e | 36.7 |
| C20f | 29.1 |
| C20g | 90.8 |
| C20h | 137.7 |
| C21a | 48.6 |
| C21b | 17.1 |
| C21c | 9.6 |
| C21d | 15.6 |
| C21e | 24.8 |
| C21f | 0.0 |
| C12 | 196.9 |
| C12c | 0.4 |
| C12d | 0.0 |
| C14 | 90.9 |
| C18 | 0.8 |
| C31 | 675.4 |
| C15 | 0.0 |
| total in the walk | 1597.5 |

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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-30a717515508254cff580d94b800c8740a480beb-api30-paths
RUN 53310444208  commit 30a717515508  gate 2abb411545
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 30a717515508  apk md5 6572f55933325e260ab60879bc9c9e9b  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 2abb411545 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=6572f55933325e260ab60879bc9c9e9b installed_md5=6572f55933325e260ab60879bc9c9e9b |
| C08 | icon_to_first_screen | PASS | OPENED in 1815 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1577 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1716 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1566 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1575 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1586 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1553 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1554 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1579 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1579 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1554 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1606 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1564 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1570 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1560 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1537 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.1 |
| C08 | 32.2 |
| C09 | 36.2 |
| C10 | 35.2 |
| C11 | 37.2 |
| C22 | 31.8 |
| C23 | 31.9 |
| C24 | 31.7 |
| C25 | 31.8 |
| C08r2 | 22.4 |
| C09r2 | 34.4 |
| C10r2 | 33.0 |
| C11r2 | 37.3 |
| C22r2 | 31.7 |
| C23r2 | 31.7 |
| C24r2 | 31.7 |
| C25r2 | 31.8 |
| C14 | 0.3 |
| C18 | 0.8 |
| C31 | 653.7 |
| C15 | 0.8 |
| total in the walk | 1180.7 |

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

## gate-evidence-30a717515508254cff580d94b800c8740a480beb-api34-flow
RUN 53310444208  commit 30a717515508  gate 2abb411545
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 30a717515508  apk md5 6572f55933325e260ab60879bc9c9e9b  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 2abb411545 (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=6572f55933325e260ab60879bc9c9e9b installed_md5=6572f55933325e260ab60879bc9c9e9b |
| C17 | bottom_nav_matches_spec | PASS | all 6 spec tabs present and in order; extra labels ignored: ['2:42\xa0م', 'كريم عبد الله', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1277 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | «حفظ PDF» wrote /storage/emulated/0/Download/My clinic/روشتة-2027-01-02-1baab.pdf on the device and it reads as 1 page(s); the app writes the file itself, so no print sheet was involved |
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
| C17 | 53.7 |
| C19 | 47.5 |
| C19b | 22.8 |
| C14 | 0.6 |
| C18 | 1.6 |
| C31 | 777.5 |
| C15 | 0.0 |
| total in the walk | 908.0 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

driver exit 

## gate-evidence-30a717515508254cff580d94b800c8740a480beb-api34-money
RUN 53310444208  commit 30a717515508  gate 2abb411545
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 30a717515508  apk md5 6572f55933325e260ab60879bc9c9e9b  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 2abb411545 (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=6572f55933325e260ab60879bc9c9e9b installed_md5=6572f55933325e260ab60879bc9c9e9b |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2086) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved -50.0, expected -50.0 (a payment against a debt lowers it), recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 2122 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
| C20g | delete_restores_balance | PASS | the row is gone from the payments list and the balance is back to 200.0 |
| C20h | zero_amount_refused | PASS | a zero amount wrote no row and said why |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1377) keyboard_up=False screen_changed=no |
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
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي ناقصة · شاشة القفل نهار مرفوضة — locked from «اقفل الآن» after 4 swipe(s) and the system prompt «بصمة أو وش» is up — ناقص: home-followups-day.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C12c wrong_password_stays_locked, C12d right_password_opens_tapped_screen, C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.3 |
| C20a | 224.6 |
| C20b | 2.6 |
| C20c | 16.2 |
| C20d | 33.0 |
| C20e | 42.7 |
| C20f | 35.2 |
| C20g | 108.1 |
| C20h | 150.6 |
| C21a | 59.1 |
| C21b | 21.7 |
| C21c | 10.7 |
| C21d | 19.4 |
| C21e | 32.4 |
| C21f | 22.1 |
| C12 | 200.1 |
| C12c | 0.5 |
| C12d | 0.0 |
| C14 | 98.5 |
| C18 | 1.3 |
| C31 | 680.1 |
| C15 | 0.0 |
| total in the walk | 1761.2 |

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

## gate-evidence-30a717515508254cff580d94b800c8740a480beb-api34-paths
RUN 53310444208  commit 30a717515508  gate 2abb411545
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 30a717515508  apk md5 6572f55933325e260ab60879bc9c9e9b  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 2abb411545 (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=6572f55933325e260ab60879bc9c9e9b installed_md5=6572f55933325e260ab60879bc9c9e9b |
| C08 | icon_to_first_screen | PASS | OPENED in 2251 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2016 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 3069 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2004 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2041 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2090 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2043 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2000 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2044 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2075 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2030 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2024 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2033 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2086 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2054 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2036 ms |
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
| C08 | 38.8 |
| C09 | 45.7 |
| C10 | 42.9 |
| C11 | 34.3 |
| C22 | 38.2 |
| C23 | 38.6 |
| C24 | 38.0 |
| C25 | 38.8 |
| C08r2 | 24.0 |
| C09r2 | 39.8 |
| C10r2 | 41.4 |
| C11r2 | 34.0 |
| C22r2 | 38.4 |
| C23r2 | 38.8 |
| C24r2 | 38.8 |
| C25r2 | 39.3 |
| C14 | 0.3 |
| C18 | 1.1 |
| C31 | 750.2 |
| C15 | 0.0 |
| total in the walk | 1364.6 |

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

## gate-evidence-30a717515508254cff580d94b800c8740a480beb-real
RUN 53310444208  commit 30a717515508  gate 2abb411545
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 30a717515508  apk md5 503812bee0a64e2848b8afa5299a08dc  versionName 1.0.0  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 2abb411545 (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0 md5=503812bee0a64e2848b8afa5299a08dc installed_md5=503812bee0a64e2848b8afa5299a08dc |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer_scrolled, try 2 attempt 3) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 2883 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن»: not on screen, not in the drawer after «القائمة», not in Settings, and not after 12 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن»: not on screen, not in the drawer after «القائمة», not in Settings, and not after 12 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.2 |
| C30a | 224.7 |
| C30b | 0.0 |
| C14 | 0.2 |
| C18 | 0.7 |
| C31 | 1079.4 |
| C15 | 0.0 |
| total in the walk | 1309.2 |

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
::notice::gate: 22 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 9 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 1 failed, 4 not tested (3 of them unmeasurable here: C12c, C12d, C31), 1 gaps
::notice::gate: 22 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 9 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 23 checks, 0 failed, 3 not tested (3 of them unmeasurable here: C12c, C12d, C31), 0 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
