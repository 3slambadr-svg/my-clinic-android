# gate — 4fc17ac595cb6c4bdb1c63875833a7e7636f9fbc

## gate-evidence-4fc17ac595cb6c4bdb1c63875833a7e7636f9fbc-api29-flow
RUN 53168820693  commit 4fc17ac595cb  gate 64dea33c8e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 4fc17ac595cb  apk md5 e44d678c057e78a2cf04b23b07c4a09a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 64dea33c8e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=e44d678c057e78a2cf04b23b07c4a09a installed_md5=e44d678c057e78a2cf04b23b07c4a09a |
| C17 | bottom_nav_matches_spec | FAIL | nav []; missing from the spec's 5 tabs: ['الرئيسية', 'الحجوزات', 'المرضى', 'التقارير', 'المزيد'] |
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
| C06 | 5.7 |
| C17 | 98.1 |
| C19 | 30.8 |
| C19b | 12.3 |
| C14 | 0.4 |
| C18 | 1.1 |
| C31 | 601.8 |
| C15 | 0.8 |
| total in the walk | 751.0 |

## Evidence

- C17 FAIL: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

## gate-evidence-4fc17ac595cb6c4bdb1c63875833a7e7636f9fbc-api29-money
RUN 53168820693  commit 4fc17ac595cb  gate 64dea33c8e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 4fc17ac595cb  apk md5 e44d678c057e78a2cf04b23b07c4a09a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 64dea33c8e (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=e44d678c057e78a2cf04b23b07c4a09a installed_md5=e44d678c057e78a2cf04b23b07c4a09a |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,1938) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved -50.0, expected -50.0 (a payment against a debt lowers it), recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1293 ms) |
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
| C06 | 5.6 |
| C20a | 231.7 |
| C20b | 1.6 |
| C20c | 13.1 |
| C20d | 22.6 |
| C20e | 31.2 |
| C20f | 24.5 |
| C20g | 77.6 |
| C20h | 116.9 |
| C21a | 106.8 |
| C21b | 14.8 |
| C21c | 8.5 |
| C21d | 13.8 |
| C21e | 21.7 |
| C21f | 18.8 |
| C12 | 234.5 |
| C12c | 0.4 |
| C12d | 0.0 |
| C14 | 92.6 |
| C18 | 0.9 |
| C31 | 617.9 |
| C15 | 0.9 |
| total in the walk | 1656.4 |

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

## gate-evidence-4fc17ac595cb6c4bdb1c63875833a7e7636f9fbc-api29-paths
RUN 53168820693  commit 4fc17ac595cb  gate 64dea33c8e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 4fc17ac595cb  apk md5 e44d678c057e78a2cf04b23b07c4a09a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 64dea33c8e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=e44d678c057e78a2cf04b23b07c4a09a installed_md5=e44d678c057e78a2cf04b23b07c4a09a |
| C08 | icon_to_first_screen | PASS | OPENED in 3716 ms; START lines: 4 |
| C09 | patient_row_to_file | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C10 | new_booking | FAIL | «حجز جديد» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1160 ms |
| C22 | expenses_screen | FAIL | «المصروفات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C23 | supplies_screen | FAIL | «مستلزمات العيادة» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C24 | settings_screen | FAIL | «الإعدادات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C25 | booking_row_actions | FAIL | «كريم عبد الله» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1669 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C10r2 | new_booking | FAIL | «حجز جديد» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1143 ms |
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
| C06 | 3.1 |
| C08 | 34.3 |
| C09 | 81.6 |
| C10 | 99.2 |
| C11 | 17.7 |
| C22 | 84.0 |
| C23 | 97.8 |
| C24 | 96.2 |
| C25 | 95.4 |
| C08r2 | 14.1 |
| C09r2 | 78.7 |
| C10r2 | 94.7 |
| C11r2 | 19.5 |
| C22r2 | 81.3 |
| C23r2 | 94.2 |
| C24r2 | 94.6 |
| C25r2 | 165.2 |
| C14 | 0.6 |
| C18 | 0.6 |
| C31 | 589.0 |
| C15 | 0.6 |
| total in the walk | 1842.4 |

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

## gate-evidence-4fc17ac595cb6c4bdb1c63875833a7e7636f9fbc-api30-flow
RUN 53168820693  commit 4fc17ac595cb  gate 64dea33c8e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 4fc17ac595cb  apk md5 e44d678c057e78a2cf04b23b07c4a09a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 64dea33c8e (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=e44d678c057e78a2cf04b23b07c4a09a installed_md5=e44d678c057e78a2cf04b23b07c4a09a |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['7:13\xa0م', 'كريم عبد الله'] |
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
| C06 | 3.3 |
| C17 | 41.4 |
| C19 | 34.2 |
| C19b | 16.2 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 654.6 |
| C15 | 0.7 |
| total in the walk | 751.6 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

driver exit 

## gate-evidence-4fc17ac595cb6c4bdb1c63875833a7e7636f9fbc-api30-money
RUN 53168820693  commit 4fc17ac595cb  gate 64dea33c8e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 4fc17ac595cb  apk md5 e44d678c057e78a2cf04b23b07c4a09a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 64dea33c8e (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=e44d678c057e78a2cf04b23b07c4a09a installed_md5=e44d678c057e78a2cf04b23b07c4a09a |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,1938) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved -50.0, expected -50.0 (a payment against a debt lowers it), recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1559 ms) |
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
| C06 | 2.8 |
| C20a | 168.1 |
| C20b | 1.8 |
| C20c | 15.3 |
| C20d | 26.6 |
| C20e | 36.7 |
| C20f | 29.1 |
| C20g | 90.7 |
| C20h | 138.1 |
| C21a | 48.2 |
| C21b | 17.0 |
| C21c | 9.6 |
| C21d | 15.4 |
| C21e | 25.6 |
| C21f | 19.8 |
| C12 | 196.2 |
| C12c | 0.4 |
| C12d | 0.0 |
| C14 | 87.6 |
| C18 | 0.7 |
| C31 | 674.9 |
| C15 | 0.0 |
| total in the walk | 1604.6 |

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

## gate-evidence-4fc17ac595cb6c4bdb1c63875833a7e7636f9fbc-api30-paths
RUN 53168820693  commit 4fc17ac595cb  gate 64dea33c8e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 4fc17ac595cb  apk md5 e44d678c057e78a2cf04b23b07c4a09a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 64dea33c8e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=e44d678c057e78a2cf04b23b07c4a09a installed_md5=e44d678c057e78a2cf04b23b07c4a09a |
| C08 | icon_to_first_screen | PASS | OPENED in 1958 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C10 | new_booking | FAIL | «حجز جديد» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1534 ms |
| C22 | expenses_screen | FAIL | «المصروفات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C23 | supplies_screen | FAIL | «مستلزمات العيادة» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C24 | settings_screen | FAIL | «الإعدادات» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C25 | booking_row_actions | FAIL | «كريم عبد الله» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1783 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C10r2 | new_booking | FAIL | «حجز جديد» is not on the screen we arrived at, and not after 8 swipe(s) of the container it lives in, tap not attempted |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1552 ms |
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
| C06 | 10.0 |
| C08 | 24.9 |
| C09 | 118.3 |
| C10 | 118.1 |
| C11 | 34.3 |
| C22 | 122.3 |
| C23 | 116.0 |
| C24 | 116.3 |
| C25 | 135.0 |
| C08r2 | 16.4 |
| C09r2 | 97.8 |
| C10r2 | 154.7 |
| C11r2 | 34.4 |
| C22r2 | 122.0 |
| C23r2 | 116.9 |
| C24r2 | 136.3 |
| C25r2 | 117.0 |
| C14 | 0.7 |
| C18 | 0.7 |
| C31 | 672.1 |
| C15 | 0.7 |
| total in the walk | 2264.9 |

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

## gate-evidence-4fc17ac595cb6c4bdb1c63875833a7e7636f9fbc-api34-flow
# gate — 8225e4f166b13e5aa8f060544b3328f1828145d1

no lane produced an artifact

## gate-evidence-4fc17ac595cb6c4bdb1c63875833a7e7636f9fbc-api34-money
# gate — 8225e4f166b13e5aa8f060544b3328f1828145d1

no lane produced an artifact

## gate-evidence-4fc17ac595cb6c4bdb1c63875833a7e7636f9fbc-api34-paths
RUN 53168820693  commit 4fc17ac595cb  gate 64dea33c8e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 4fc17ac595cb  apk md5 e44d678c057e78a2cf04b23b07c4a09a  versionName 1.0.0  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 64dea33c8e (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0 md5=e44d678c057e78a2cf04b23b07c4a09a installed_md5=e44d678c057e78a2cf04b23b07c4a09a |
| C08 | icon_to_first_screen | PASS | OPENED in 2860 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2075 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2082 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2026 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1988 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2001 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1978 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1958 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2000 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2027 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2023 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1997 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1959 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1989 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1974 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1948 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.3 |
| C08 | 31.0 |
| C09 | 65.2 |
| C10 | 66.2 |
| C11 | 31.3 |
| C22 | 61.9 |
| C23 | 62.1 |
| C24 | 61.5 |
| C25 | 62.3 |
| C08r2 | 19.1 |
| C09r2 | 63.0 |
| C10r2 | 64.6 |
| C11r2 | 31.0 |
| C22r2 | 61.3 |
| C23r2 | 61.6 |
| C24r2 | 61.4 |
| C25r2 | 61.6 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 742.8 |
| C15 | 0.0 |
| total in the walk | 1611.4 |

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

## gate-evidence-4fc17ac595cb6c4bdb1c63875833a7e7636f9fbc-real
RUN 53168820693  commit 4fc17ac595cb  gate 64dea33c8e
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 4fc17ac595cb  apk md5 1320252af3e0a8fe390006c48a9e0166  versionName 1.0.0  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 64dea33c8e (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0 md5=1320252af3e0a8fe390006c48a9e0166 installed_md5=1320252af3e0a8fe390006c48a9e0166 |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | FAIL | no sign-in control on screen within 25 s. On screen: New in Gmail | All the features you love with a fresh new look | GOT IT. Cloud says: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن»: not on screen, not in the drawer after «القائمة», not in Settings, and not after 12 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن»: not on screen, not in the drawer after «القائمة», not in Settings, and not after 12 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C30a | 41.1 |
| C30b | 0.0 |
| C14 | 0.4 |
| C18 | 1.5 |
| C31 | 1053.1 |
| C15 | 0.0 |
| total in the walk | 1100.0 |

## Evidence

- C30a PASS: C30
- C30b FAIL: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 1 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 0 failed, 2 not tested (2 of them unmeasurable here: C12c, C12d), 0 gaps
::notice::gate: 22 checks, 12 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 9 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 0 failed, 3 not tested (3 of them unmeasurable here: C12c, C12d, C31), 0 gaps
::notice::gate: 22 checks, 12 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 1 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
