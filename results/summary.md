# gate — b69863bd8bd183322eaebdab7215d53bebadbb2a

## gate-evidence-b69863bd8bd183322eaebdab7215d53bebadbb2a-api29-flow
RUN 52623812527  commit b69863bd8bd1  gate f988b254cb
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit b69863bd8bd1  apk md5 1de45defea54fb603eea112ea84dd445  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 f988b254cb (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1de45defea54fb603eea112ea84dd445 installed_md5=1de45defea54fb603eea112ea84dd445 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['10:25\xa0م', 'هدى فتحي', 'محجوز', 'وصل', 'واتساب', 'مسح'] |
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
| C06 | 3.0 |
| C17 | 46.5 |
| C19 | 35.2 |
| C19b | 12.8 |
| C14 | 0.3 |
| C18 | 1.0 |
| C31 | 587.6 |
| C15 | 0.7 |
| total in the walk | 687.1 |

## Evidence

- C17 PASS: C17
- C19 FAIL: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

## gate-evidence-b69863bd8bd183322eaebdab7215d53bebadbb2a-api29-money
RUN 52623812527  commit b69863bd8bd1  gate f988b254cb
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit b69863bd8bd1  apk md5 1de45defea54fb603eea112ea84dd445  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 f988b254cb (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1de45defea54fb603eea112ea84dd445 installed_md5=1de45defea54fb603eea112ea84dd445 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2086) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,507) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1170) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved -50.0, expected -50.0 (a payment against a debt lowers it), recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1192 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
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
| C06 | 2.3 |
| C20a | 139.7 |
| C20b | 1.4 |
| C20c | 12.3 |
| C20d | 20.4 |
| C20e | 29.0 |
| C20f | 23.0 |
| C20g | 72.1 |
| C20h | 105.2 |
| C21a | 40.0 |
| C21b | 13.5 |
| C21c | 8.0 |
| C21d | 12.6 |
| C21e | 78.0 |
| C21f | 0.0 |
| C12 | 166.3 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 66.1 |
| C14 | 2.3 |
| C18 | 0.8 |
| C31 | 614.9 |
| C15 | 0.8 |
| total in the walk | 1409.1 |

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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

## gate-evidence-b69863bd8bd183322eaebdab7215d53bebadbb2a-api29-paths
RUN 52623812527  commit b69863bd8bd1  gate f988b254cb
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit b69863bd8bd1  apk md5 1de45defea54fb603eea112ea84dd445  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 f988b254cb (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1de45defea54fb603eea112ea84dd445 installed_md5=1de45defea54fb603eea112ea84dd445 |
| C08 | icon_to_first_screen | PASS | OPENED in 5772 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1251 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1533 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1232 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1214 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1230 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1205 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1203 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2371 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1227 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1352 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1206 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1220 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1229 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1195 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1226 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.6 |
| C08 | 22.4 |
| C09 | 24.2 |
| C10 | 29.0 |
| C11 | 22.3 |
| C22 | 25.8 |
| C23 | 26.0 |
| C24 | 25.9 |
| C25 | 26.6 |
| C08r2 | 15.2 |
| C09r2 | 23.0 |
| C10r2 | 27.9 |
| C11r2 | 21.6 |
| C22r2 | 25.9 |
| C23r2 | 26.0 |
| C24r2 | 25.8 |
| C25r2 | 26.4 |
| C14 | 0.2 |
| C18 | 0.7 |
| C31 | 590.4 |
| C15 | 0.7 |
| total in the walk | 988.6 |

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

## gate-evidence-b69863bd8bd183322eaebdab7215d53bebadbb2a-api30-flow
RUN 52623812527  commit b69863bd8bd1  gate f988b254cb
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit b69863bd8bd1  apk md5 1de45defea54fb603eea112ea84dd445  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 f988b254cb (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1de45defea54fb603eea112ea84dd445 installed_md5=1de45defea54fb603eea112ea84dd445 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['10:21\xa0م', 'كريم عبد الله'] |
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
| C06 | 3.3 |
| C17 | 39.1 |
| C19 | 38.1 |
| C19b | 15.9 |
| C14 | 0.3 |
| C18 | 0.9 |
| C31 | 655.4 |
| C15 | 0.7 |
| total in the walk | 753.7 |

## Evidence

- C17 PASS: C17
- C19 FAIL: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C31 PASS: C31
- C15 PASS: C15

## gate-evidence-b69863bd8bd183322eaebdab7215d53bebadbb2a-api30-money
RUN 52623812527  commit b69863bd8bd1  gate f988b254cb
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit b69863bd8bd1  apk md5 1de45defea54fb603eea112ea84dd445  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 f988b254cb (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1de45defea54fb603eea112ea84dd445 installed_md5=1de45defea54fb603eea112ea84dd445 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2087) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,585) keyboard_up=False screen_changed=yes); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1248) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 after walking the list (1 swipe(s)) |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved -50.0, expected -50.0 (a payment against a debt lowers it), recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» (on the payments screen, after 1552 ms) |
| C20f | shows_in_accounts_today | PASS | the payments screen lists a row with أحمد محمود, فودافون كاش and 50 |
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
| C06 | 3.9 |
| C20a | 167.3 |
| C20b | 1.7 |
| C20c | 14.9 |
| C20d | 25.4 |
| C20e | 36.4 |
| C20f | 28.6 |
| C20g | 88.8 |
| C20h | 128.6 |
| C21a | 47.6 |
| C21b | 16.6 |
| C21c | 9.1 |
| C21d | 15.2 |
| C21e | 86.3 |
| C21f | 0.0 |
| C12 | 192.8 |
| C12b | 0.3 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 77.8 |
| C14 | 2.2 |
| C18 | 0.7 |
| C31 | 684.8 |
| C15 | 0.0 |
| total in the walk | 1629.0 |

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
- C12c NOT-TESTED: C12
- C12d NOT-TESTED: C12
- C12e PASS: C12e
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## gate-evidence-b69863bd8bd183322eaebdab7215d53bebadbb2a-api30-paths
RUN 52623812527  commit b69863bd8bd1  gate f988b254cb
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit b69863bd8bd1  apk md5 1de45defea54fb603eea112ea84dd445  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 f988b254cb (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1de45defea54fb603eea112ea84dd445 installed_md5=1de45defea54fb603eea112ea84dd445 |
| C08 | icon_to_first_screen | PASS | OPENED in 1959 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1583 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1786 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1561 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1578 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1569 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 1555 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 1545 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1725 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1582 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1557 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1577 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1564 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1565 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1553 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 1568 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | PASS | ست صور: الرئيسية عند «متابعات قريبة» نهار موجودة · نفس المكان في الوضع الليلي موجودة · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.2 |
| C08 | 23.7 |
| C09 | 28.9 |
| C10 | 35.9 |
| C11 | 34.9 |
| C22 | 33.1 |
| C23 | 33.3 |
| C24 | 33.2 |
| C25 | 33.3 |
| C08r2 | 16.1 |
| C09r2 | 28.5 |
| C10r2 | 34.5 |
| C11r2 | 35.0 |
| C22r2 | 33.2 |
| C23r2 | 33.3 |
| C24r2 | 33.2 |
| C25r2 | 33.4 |
| C14 | 0.2 |
| C18 | 0.7 |
| C31 | 656.1 |
| C15 | 0.7 |
| total in the walk | 1165.4 |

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

## gate-evidence-b69863bd8bd183322eaebdab7215d53bebadbb2a-api34-flow
# gate — b5668e55cc8a923dccaa6cfed9f853f24a1ec950

no lane produced an artifact

## gate-evidence-b69863bd8bd183322eaebdab7215d53bebadbb2a-api34-money
RUN 52623812527  commit b69863bd8bd1  gate f988b254cb
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit b69863bd8bd1  apk md5 1de45defea54fb603eea112ea84dd445  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 f988b254cb (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1de45defea54fb603eea112ea84dd445 installed_md5=1de45defea54fb603eea112ea84dd445 |
| C20a | save_tap_pressed | FAIL | «احفظ» was pressed but no patient was picked, so no payment could be recorded: «احفظ»<android.view.View> hops=1 at (364,2152) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient NOT picked: focusing the patient field offered no «أحمد محمود» (no pressable control among ['أحمد محمود']; what was there: nothing); adb cannot type Arabic, so nothing was typed; method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,972) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20b | dialog_closed | NOT-TESTED | stopped at save_tap_pressed: «احفظ» was pressed but no patient was picked, so no payment could be recorded: «احفظ»<android.view.View> hops=1 at (364,2152) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient NOT picked: focusing the patient field offered no «أحمد محمود» (no pressable control among ['أحمد محمود']; what was there: nothing); adb cannot type Arabic, so nothing was typed; method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,972) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20c | row_added_once | NOT-TESTED | stopped at save_tap_pressed: «احفظ» was pressed but no patient was picked, so no payment could be recorded: «احفظ»<android.view.View> hops=1 at (364,2152) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient NOT picked: focusing the patient field offered no «أحمد محمود» (no pressable control among ['أحمد محمود']; what was there: nothing); adb cannot type Arabic, so nothing was typed; method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,972) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20d | balance_moved_by_amount | NOT-TESTED | stopped at save_tap_pressed: «احفظ» was pressed but no patient was picked, so no payment could be recorded: «احفظ»<android.view.View> hops=1 at (364,2152) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient NOT picked: focusing the patient field offered no «أحمد محمود» (no pressable control among ['أحمد محمود']; what was there: nothing); adb cannot type Arabic, so nothing was typed; method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,972) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20e | row_reads_acked | NOT-TESTED | stopped at save_tap_pressed: «احفظ» was pressed but no patient was picked, so no payment could be recorded: «احفظ»<android.view.View> hops=1 at (364,2152) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient NOT picked: focusing the patient field offered no «أحمد محمود» (no pressable control among ['أحمد محمود']; what was there: nothing); adb cannot type Arabic, so nothing was typed; method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,972) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20f | shows_in_accounts_today | NOT-TESTED | stopped at save_tap_pressed: «احفظ» was pressed but no patient was picked, so no payment could be recorded: «احفظ»<android.view.View> hops=1 at (364,2152) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient NOT picked: focusing the patient field offered no «أحمد محمود» (no pressable control among ['أحمد محمود']; what was there: nothing); adb cannot type Arabic, so nothing was typed; method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,972) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20g | delete_restores_balance | NOT-TESTED | stopped at save_tap_pressed: «احفظ» was pressed but no patient was picked, so no payment could be recorded: «احفظ»<android.view.View> hops=1 at (364,2152) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient NOT picked: focusing the patient field offered no «أحمد محمود» (no pressable control among ['أحمد محمود']; what was there: nothing); adb cannot type Arabic, so nothing was typed; method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,972) keyboard_up=False screen_changed=no); no keyboard panel up |
| C20h | zero_amount_refused | NOT-TESTED | stopped at save_tap_pressed: «احفظ» was pressed but no patient was picked, so no payment could be recorded: «احفظ»<android.view.View> hops=1 at (364,2152) keyboard_up=False screen_changed=yes; amount field «50» read back from payment_amount; patient NOT picked: focusing the patient field offered no «أحمد محمود» (no pressable control among ['أحمد محمود']; what was there: nothing); adb cannot type Arabic, so nothing was typed; method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,972) keyboard_up=False screen_changed=no); no keyboard panel up |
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
| C06 | 3.2 |
| C20a | 220.5 |
| C20b | 0.5 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 59.6 |
| C21b | 21.5 |
| C21c | 11.3 |
| C21d | 19.3 |
| C21e | 93.4 |
| C21f | 0.0 |
| C12 | 201.9 |
| C12b | 0.4 |
| C12c | 0.0 |
| C12d | 0.0 |
| C12e | 86.5 |
| C14 | 2.7 |
| C18 | 1.1 |
| C31 | 714.5 |
| C15 | 0.0 |
| total in the walk | 1436.4 |

## Evidence

- C20a FAIL: C20
- C20b NOT-TESTED: C20
- C20c NOT-TESTED: C20
- C20d NOT-TESTED: C20
- C20e NOT-TESTED: C20
- C20f NOT-TESTED: C20
- C20g NOT-TESTED: C20
- C20h NOT-TESTED: C20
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

## gate-evidence-b69863bd8bd183322eaebdab7215d53bebadbb2a-api34-paths
RUN 52623812527  commit b69863bd8bd1  gate f988b254cb
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit b69863bd8bd1  apk md5 1de45defea54fb603eea112ea84dd445  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 f988b254cb (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=1de45defea54fb603eea112ea84dd445 installed_md5=1de45defea54fb603eea112ea84dd445 |
| C08 | icon_to_first_screen | PASS | OPENED in 6733 ms; START lines: 3 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2190 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2322 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2105 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2112 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2131 ms |
| C24 | settings_screen | PASS | IN_PROCESS_ROUTE in 2137 ms |
| C25 | booking_row_actions | PASS | IN_PROCESS_ROUTE in 2057 ms |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2158 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2112 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2184 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2086 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2148 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2137 ms |
| C24r2 | settings_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2052 ms |
| C25r2 | booking_row_actions (round 2) | PASS | IN_PROCESS_ROUTE in 2048 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · نفس المكان في الوضع الليلي مرفوضة — «متابعات قريبة» never landed in 280..748 after 12 moves · شاشة المصروفات في الوضع الليلي موجودة · شاشة المصروفات نهار موجودة · شاشة القفل في الوضع الليلي موجودة · شاشة القفل نهار موجودة — ناقص: home-followups-day.png, home-followups-night.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.0 |
| C08 | 30.2 |
| C09 | 42.0 |
| C10 | 50.6 |
| C11 | 34.2 |
| C22 | 42.3 |
| C23 | 43.0 |
| C24 | 42.5 |
| C25 | 43.3 |
| C08r2 | 20.7 |
| C09r2 | 38.1 |
| C10r2 | 46.2 |
| C11r2 | 33.8 |
| C22r2 | 42.3 |
| C23r2 | 43.0 |
| C24r2 | 42.4 |
| C25r2 | 42.9 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 761.1 |
| C15 | 0.0 |
| total in the walk | 1403.2 |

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

## gate-evidence-b69863bd8bd183322eaebdab7215d53bebadbb2a-real
RUN 52623812527  commit b69863bd8bd1  gate f988b254cb
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit b69863bd8bd1  apk md5 88c7f438ad0cc54dbeffff8bd698096f  versionName 1.0.0-readonly  package com.drbadr.myclinic.readonly
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 f988b254cb (drive.py, paths.json, static_checks.py)
shard real — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.readonly versionName=1.0.0-readonly md5=88c7f438ad0cc54dbeffff8bd698096f installed_md5=88c7f438ad0cc54dbeffff8bd698096f |
| C30a | real_build_opens | PASS | opened: icon tapped (drawer, try 1 attempt 1) |
| C30b | real_build_reaches_signin | PASS | reached sign-in in 6498 ms; cloud: no cloud-config problem logged |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.readonly |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C31 | eye_shots | NOT-TESTED | ست صور: الرئيسية عند «متابعات قريبة» نهار مرفوضة — the app was not in the theme this picture is named after · نفس المكان في الوضع الليلي مرفوضة — the app was not in the theme this picture is named after · شاشة المصروفات في الوضع الليلي مرفوضة — the app was not in the night theme · شاشة المصروفات نهار مرفوضة — the app was not in the day theme · شاشة القفل في الوضع الليلي مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in · شاشة القفل نهار مرفوضة — no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in — ناقص: home-followups-day.png, home-followups-night.png, expenses-screen-night.png, expenses-screen-day.png, lock-screen-night.png, lock-screen-day.png |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C31 eye_shots

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.6 |
| C30a | 18.5 |
| C30b | 0.0 |
| C14 | 0.4 |
| C18 | 1.2 |
| C31 | 686.1 |
| C15 | 0.0 |
| total in the walk | 710.8 |

## Evidence

- C30a PASS: C30
- C30b PASS: C30
- C14 PASS: C14
- C18 PASS: C18
- C31 NOT-TESTED: C31
- C15 PASS: C15

## the gate line from every lane
::notice::gate: 9 checks, 1 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 25 checks, 1 failed, 4 not tested (0 of them unmeasurable here: none), 4 gaps
::notice::gate: 22 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 9 checks, 1 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 25 checks, 1 failed, 5 not tested (1 of them unmeasurable here: C31), 4 gaps
::notice::gate: 22 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 25 checks, 2 failed, 12 not tested (1 of them unmeasurable here: C31), 11 gaps
::notice::gate: 22 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
::notice::gate: 8 checks, 0 failed, 1 not tested (1 of them unmeasurable here: C31), 0 gaps
