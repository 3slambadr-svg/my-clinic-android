# gate — 8edbfe6828735eb761f12b13492805ac340b7a6b

## gate-evidence-8edbfe6828735eb761f12b13492805ac340b7a6b-api29-flow
RUN 51664400228  commit 8edbfe682873  gate 02a540413b
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8edbfe682873  apk md5 d95ae99a39d8e6214adb71321123ce34  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 02a540413b (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=d95ae99a39d8e6214adb71321123ce34 installed_md5=d95ae99a39d8e6214adb71321123ce34 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order |
| C19 | prescription_screen | PASS | the paper renders 1024x1447 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | found: /storage/emulated/0/Download/روشتة.pdf, 1 page(s), 595.00x841.00 pt (A4 is 595.28x841.89), page 1 rendered to a 492592 byte image with ink on it; saved as page1.jpg |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.3 |
| C17 | 30.4 |
| C19 | 22.6 |
| C19b | 73.3 |
| C14 | 0.3 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 130.2 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-8edbfe6828735eb761f12b13492805ac340b7a6b-api29-money
RUN 51664400228  commit 8edbfe682873  gate 02a540413b
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8edbfe682873  apk md5 d95ae99a39d8e6214adb71321123ce34  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 02a540413b (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=d95ae99a39d8e6214adb71321123ce34 installed_md5=d95ae99a39d8e6214adb71321123ce34 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2107); amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,506)); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (888,1169)); no keyboard panel up |
| C20b | dialog_closed | FAIL | the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 GT | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C20c | row_added_once | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 GT | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C20d | balance_moved_by_amount | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 GT | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C20e | row_reads_acked | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 GT | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C20f | shows_in_accounts_today | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 GT | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C20g | delete_restores_balance | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 GT | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C20h | zero_amount_refused | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 GT | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (819,1243) |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | PASS | saved with «حفظ» and the form closed |
| C21e | visit_lines_on_the_visits_tab | FAIL | the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250; «خصم − 50»; «الخدمات 650»; the net 600 on the row. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | خدمات الزيارة الحالية | 400 ج.م | 21/12/2026 | متأخر من قبل | مفيش | القديم كله متسدد | المتبقي عليه | 200 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_lines_on_the_visits_tab: the الزيارات tab is missing a line «حشو» carrying 400; a line «تنظيف جير» carrying 250; «خصم − 50»; «الخدمات 650»; the net 600 on the row. It says: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | خدمات الزيارة الحالية | 400 ج.م | 21/12/2026 | متأخر من قبل | مفيش | القديم كله متسدد | المتبقي عليه | 200 ج.م | مطلوب تحصيله | + زيارة / خدمة | + دفعة | + خصم | تعديل الفلوس | + متابعة | + روشتة | 📍 ابودره | كشف الحساب |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: enrolment did not complete, so the system prompt never appeared and the app showed its documented no-fingerprint message. Last steps: pin submit -> no button matched; screen changed: yes || 03_after_pin -> on screen: Re-enter your PIN | Enter your device PIN to continue | •••• || enrolment stopped at its ceiling before the sensor stage. Screens and the full log: results/C12/enroll/ |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C21/verdict.json, C21/shot_before.png, C21/shot_450ms.png, C21/shot_after.png, C21/verdict.json, C21/shot_before.png, C21/shot_450ms.png, C21/shot_after.png |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C12b biometric_prompt

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.9 |
| C20a | 96.1 |
| C20b | 4.0 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 20.9 |
| C21b | 4.1 |
| C21c | 7.4 |
| C21d | 5.3 |
| C21e | 8.1 |
| C21f | 0.0 |
| C12 | 117.9 |
| C12b | 9.0 |
| C12c | 20.5 |
| C12d | 17.4 |
| C14 | 0.3 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 315.1 |

## Evidence

- C20a PASS: C20
- C20b FAIL: C20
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
- C12c PASS: C12
- C12d PASS: C12
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15

## gate-evidence-8edbfe6828735eb761f12b13492805ac340b7a6b-api29-paths
RUN 51664400228  commit 8edbfe682873  gate 02a540413b
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8edbfe682873  apk md5 d95ae99a39d8e6214adb71321123ce34  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 29  profile pixel_5  google_apis x86_64
gate files sha256 02a540413b (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=d95ae99a39d8e6214adb71321123ce34 installed_md5=d95ae99a39d8e6214adb71321123ce34 |
| C08 | icon_to_first_screen | PASS | OPENED in 4625 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 1209 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1199 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 1172 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 1169 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 1172 ms |
| C24 | settings_screen | FAIL | WRONG_SCREEN in 21052 ms; missing: المستخدمين والصلاحيات, المظهر |
| C25 | booking_row_actions | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1192 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 1178 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1169 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 1167 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1185 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 1167 ms |
| C24r2 | settings_screen (round 2) | FAIL | WRONG_SCREEN in 21054 ms; missing: المستخدمين والصلاحيات, المظهر |
| C25r2 | booking_row_actions | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C25/verdict.json, C25/shot_450ms.png, C25/shot_after.png, C25r2/verdict.json, C25r2/shot_450ms.png, C25r2/shot_after.png |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.9 |
| C08 | 25.4 |
| C09 | 18.5 |
| C10 | 22.4 |
| C11 | 14.1 |
| C22 | 20.0 |
| C23 | 20.2 |
| C24 | 43.8 |
| C25 | 37.2 |
| C08r2 | 13.4 |
| C09r2 | 16.3 |
| C10r2 | 20.3 |
| C11r2 | 14.0 |
| C22r2 | 19.8 |
| C23r2 | 19.9 |
| C24r2 | 43.4 |
| C25r2 | 37.0 |
| C14 | 0.2 |
| C18 | 0.1 |
| C15 | 0.0 |
| total in the walk | 388.9 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C22 PASS: C22
- C23 PASS: C23
- C24 FAIL: C24
- C25 FAIL: C25
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 PASS: C11r2
- C22r2 PASS: C22r2
- C23r2 PASS: C23r2
- C24r2 FAIL: C24r2
- C25r2 FAIL: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15

## gate-evidence-8edbfe6828735eb761f12b13492805ac340b7a6b-api30-flow
RUN 51664400228  commit 8edbfe682873  gate 02a540413b
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8edbfe682873  apk md5 d95ae99a39d8e6214adb71321123ce34  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 02a540413b (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=d95ae99a39d8e6214adb71321123ce34 installed_md5=d95ae99a39d8e6214adb71321123ce34 |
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
| C06 | 4.5 |
| C17 | 39.8 |
| C19 | 35.9 |
| C19b | 0.0 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 80.6 |

## Evidence

- C17 PASS: C17
- C19 NOT-TESTED: C19
- C19b NOT-TESTED: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

## gate-evidence-8edbfe6828735eb761f12b13492805ac340b7a6b-api30-money
RUN 51664400228  commit 8edbfe682873  gate 02a540413b
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8edbfe682873  apk md5 d95ae99a39d8e6214adb71321123ce34  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 02a540413b (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=d95ae99a39d8e6214adb71321123ce34 installed_md5=d95ae99a39d8e6214adb71321123ce34 |
| C20a | save_tap_pressed | FAIL | the balance line on «أحمد محمود» could not be read, so the money path cannot be measured |
| C20b | dialog_closed | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20c | row_added_once | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20d | balance_moved_by_amount | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20e | row_reads_acked | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20f | shows_in_accounts_today | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20g | delete_restores_balance | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C20h | zero_amount_refused | NOT-TESTED | stopped at save_tap_pressed: the balance line could not be read |
| C21a | visit_form_opened | FAIL | no «+ زيارة / خدمة» control on the patient file: no pressable control among ['+ زيارة / خدمة']; what was there: nothing |
| C21b | services_selected | NOT-TESTED | stopped at visit_form_opened: no «+ زيارة / خدمة» control on the patient file: no pressable control among ['+ زيارة / خدمة']; what was there: nothing |
| C21c | discount_typed | NOT-TESTED | stopped at visit_form_opened: no «+ زيارة / خدمة» control on the patient file: no pressable control among ['+ زيارة / خدمة']; what was there: nothing |
| C21d | visit_saved | NOT-TESTED | stopped at visit_form_opened: no «+ زيارة / خدمة» control on the patient file: no pressable control among ['+ زيارة / خدمة']; what was there: nothing |
| C21e | visit_lines_on_the_visits_tab | NOT-TESTED | stopped at visit_form_opened: no «+ زيارة / خدمة» control on the patient file: no pressable control among ['+ زيارة / خدمة']; what was there: nothing |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_form_opened: no «+ زيارة / خدمة» control on the patient file: no pressable control among ['+ زيارة / خدمة']; what was there: nothing |
| C12 | lock_holds_without_password | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C12b | biometric_prompt | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C12c | wrong_password_stays_locked | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C12d | right_password_opens_tapped_screen | NOT-TESTED | the lock control is not in this build yet: no control labelled «اقفل الآن» on screen, and not after 4 swipes of the container it lives in |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C20/verdict.json, C20/shot_before.png, C20/shot_450ms.png, C20/shot_after.png, C21/verdict.json, C21/shot_before.png, C21/shot_450ms.png, C21/shot_after.png |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 5.8 |
| C20a | 47.9 |
| C20b | 0.0 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 48.2 |
| C21b | 0.0 |
| C21c | 0.0 |
| C21d | 0.0 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 157.4 |
| C12b | 0.0 |
| C12c | 0.0 |
| C12d | 0.0 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 259.7 |

## Evidence

- C20a FAIL: C20
- C20b NOT-TESTED: C20
- C20c NOT-TESTED: C20
- C20d NOT-TESTED: C20
- C20e NOT-TESTED: C20
- C20f NOT-TESTED: C20
- C20g NOT-TESTED: C20
- C20h NOT-TESTED: C20
- C21a FAIL: C21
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
- C15 FAIL: C15

## gate-evidence-8edbfe6828735eb761f12b13492805ac340b7a6b-api30-paths
RUN 51664400228  commit 8edbfe682873  gate 02a540413b
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8edbfe682873  apk md5 d95ae99a39d8e6214adb71321123ce34  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 30  profile pixel_5  google_apis x86_64
gate files sha256 02a540413b (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=d95ae99a39d8e6214adb71321123ce34 installed_md5=d95ae99a39d8e6214adb71321123ce34 |
| C08 | icon_to_first_screen | PASS | OPENED in 1842 ms; START lines: 2 |
| C09 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 1589 ms |
| C11 | reports_tab | FAIL | SILENT_CLICK in 21978 ms; missing: أسبوع, شهر |
| C22 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C23 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C24 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C25 | booking_row_actions | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 1604 ms; START lines: 2 |
| C09r2 | patient_row_to_file | FAIL | pre-step failed: tapping «المرضى» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 1561 ms |
| C11r2 | reports_tab (round 2) | FAIL | SILENT_CLICK in 20027 ms; missing: أسبوع, شهر |
| C22r2 | expenses_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C23r2 | supplies_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C24r2 | settings_screen | FAIL | pre-step failed: tapping «المزيد» changed nothing on the screen — a silent click, so the tab was never reached. On screen: القائمة | د. محمود | 🌙 | تحديث | التنبيهات | المديونيات | 1 | أهلاً د. محمود | 24/12/2026 | حجز جديد |
| C25r2 | booking_row_actions | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C09/verdict.json, C09/shot_before.png, C09/shot_450ms.png, C09/shot_after.png, C22/verdict.json, C22/shot_before.png, C22/shot_450ms.png, C22/shot_after.png |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 3.7 |
| C08 | 28.2 |
| C09 | 24.5 |
| C10 | 21.6 |
| C11 | 53.7 |
| C22 | 25.2 |
| C23 | 25.2 |
| C24 | 25.2 |
| C25 | 44.1 |
| C08r2 | 15.5 |
| C09r2 | 24.5 |
| C10r2 | 21.8 |
| C11r2 | 51.9 |
| C22r2 | 25.3 |
| C23r2 | 25.4 |
| C24r2 | 25.5 |
| C25r2 | 44.5 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 486.2 |

## Evidence

- C08 PASS: C08
- C09 FAIL: C09
- C10 PASS: C10
- C11 FAIL: C11
- C22 FAIL: C22
- C23 FAIL: C23
- C24 FAIL: C24
- C25 FAIL: C25
- C08r2 PASS: C08r2
- C09r2 FAIL: C09r2
- C10r2 PASS: C10r2
- C11r2 FAIL: C11r2
- C22r2 FAIL: C22r2
- C23r2 FAIL: C23r2
- C24r2 FAIL: C24r2
- C25r2 FAIL: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15

## gate-evidence-8edbfe6828735eb761f12b13492805ac340b7a6b-api34-flow
RUN 51664400228  commit 8edbfe682873  gate 02a540413b
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8edbfe682873  apk md5 d95ae99a39d8e6214adb71321123ce34  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 02a540413b (drive.py, paths.json, static_checks.py)
shard nav,rx — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=d95ae99a39d8e6214adb71321123ce34 installed_md5=d95ae99a39d8e6214adb71321123ce34 |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['حجز جديد', 'روشتة', 'مصروف'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1443 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | PASS | found: /storage/emulated/0/Download/روشتة.pdf, 1 page(s), 595.00x841.00 pt (A4 is 595.28x841.89), page 1 rendered to a 492172 byte image with ink on it; saved as page1.jpg |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.9 |
| C17 | 35.3 |
| C19 | 28.1 |
| C19b | 89.8 |
| C14 | 0.3 |
| C18 | 0.3 |
| C15 | 0.0 |
| total in the walk | 156.7 |

## Evidence

- C17 PASS: C17
- C19 PASS: C19
- C19b PASS: C19
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15

driver exit 

## gate-evidence-8edbfe6828735eb761f12b13492805ac340b7a6b-api34-money
RUN 51664400228  commit 8edbfe682873  gate 02a540413b
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8edbfe682873  apk md5 d95ae99a39d8e6214adb71321123ce34  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 02a540413b (drive.py, paths.json, static_checks.py)
shard money,lock — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=d95ae99a39d8e6214adb71321123ce34 installed_md5=d95ae99a39d8e6214adb71321123ce34 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; «احفظ»<android.view.View> hops=1 at (364,2174); amount field «50» read back from payment_amount; patient «أحمد محمود» picked from the list the field offers («أحمد محمود · 01000000001 · عليه 200 ج.م»<android.view.View> hops=1 at (540,576)); method «فودافون كاش» pressed («فودافون كاش»<android.view.View> hops=1 at (890,1239)); no keyboard panel up |
| C20b | dialog_closed | FAIL | the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 by | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C20c | row_added_once | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 by | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C20d | balance_moved_by_amount | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 by | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C20e | row_reads_acked | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 by | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C20f | shows_in_accounts_today | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 by | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C20g | delete_restores_balance | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 by | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C20h | zero_amount_refused | NOT-TESTED | stopped at dialog_closed: the dialog's amount field is still on screen after «احفظ», so the dialog never closed and nothing can be said about the save. The dialog says: دفعة جديدة | أحمد محمود | عليه 200 ج.م | تغيير المريض | خدمة | متابعة | المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة. | 50 by | المبلغ | المتبقي عليه 200 ج.م | دفع السعر كله | طريقة الدفع |
| C21a | visit_form_opened | PASS | opened the visit form with «+ زيارة / خدمة»; «+ زيارة / خدمة»<android.view.View> hops=1 at (820,1313) |
| C21b | services_selected | PASS | picked حشو · 400; تنظيف جير · 250 |
| C21c | discount_typed | PASS | the discount field reads '50' |
| C21d | visit_saved | FAIL | «خصم (اختياري)» is still on screen after «حفظ», so the visit form never closed |
| C21e | visit_lines_on_the_visits_tab | NOT-TESTED | stopped at visit_saved: «خصم (اختياري)» is still on screen after «حفظ», so the visit form never closed |
| C21f | statement_row_and_net | NOT-TESTED | stopped at visit_saved: «خصم (اختياري)» is still on screen after «حفظ», so the visit form never closed |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message, and the emulator's fingerprint sensor reports no enrolled print(s) after enrolment was attempted, so a system prompt cannot be raised here. The biometric prompt has to be verified on his phone. Last steps: pin submit -> no button matched; screen changed: yes || 03_after_pin -> on screen: Set up Pixel Imprint | Use your fingerprint to unlock your device or verify it’s you, like when you sign in to apps or approve a purchase | How it works  || enrolment stopped at its ceiling before the sensor stage. Screens and the full log: results/C12/enroll/ |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C21/verdict.json, C21/shot_before.png, C21/shot_450ms.png, C21/shot_after.png, C21/verdict.json, C21/shot_before.png, C21/shot_450ms.png, C21/shot_after.png |

Unmeasurable on the emulator, not a pass and not a failure — verify on his phone: C12b biometric_prompt

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.6 |
| C20a | 114.0 |
| C20b | 6.6 |
| C20c | 0.0 |
| C20d | 0.0 |
| C20e | 0.0 |
| C20f | 0.0 |
| C20g | 0.0 |
| C20h | 0.0 |
| C21a | 27.9 |
| C21b | 6.6 |
| C21c | 10.9 |
| C21d | 7.2 |
| C21e | 0.0 |
| C21f | 0.0 |
| C12 | 149.3 |
| C12b | 11.5 |
| C12c | 26.0 |
| C12d | 20.3 |
| C14 | 0.5 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 385.6 |

## Evidence

- C20a PASS: C20
- C20b FAIL: C20
- C20c NOT-TESTED: C20
- C20d NOT-TESTED: C20
- C20e NOT-TESTED: C20
- C20f NOT-TESTED: C20
- C20g NOT-TESTED: C20
- C20h NOT-TESTED: C20
- C21a PASS: C21
- C21b PASS: C21
- C21c PASS: C21
- C21d FAIL: C21
- C21e NOT-TESTED: C21
- C21f NOT-TESTED: C21
- C12 PASS: C12
- C12b NOT-TESTED: C12
- C12c PASS: C12
- C12d PASS: C12
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15

## gate-evidence-8edbfe6828735eb761f12b13492805ac340b7a6b-api34-paths
RUN 51664400228  commit 8edbfe682873  gate 02a540413b
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 8edbfe682873  apk md5 d95ae99a39d8e6214adb71321123ce34  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 02a540413b (drive.py, paths.json, static_checks.py)
shard paths,round2 — بقية الشرايح على أجهزة تانية، والملخص الكامل بيتجمع برّه

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=d95ae99a39d8e6214adb71321123ce34 installed_md5=d95ae99a39d8e6214adb71321123ce34 |
| C08 | icon_to_first_screen | PASS | OPENED in 27002 ms; scrolled 1; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2107 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2087 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2098 ms |
| C22 | expenses_screen | PASS | IN_PROCESS_ROUTE in 2098 ms |
| C23 | supplies_screen | PASS | IN_PROCESS_ROUTE in 2135 ms |
| C24 | settings_screen | FAIL | WRONG_SCREEN in 20609 ms; missing: المستخدمين والصلاحيات, المظهر |
| C25 | booking_row_actions | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 25784 ms; scrolled 1; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2116 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2157 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2094 ms |
| C22r2 | expenses_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2100 ms |
| C23r2 | supplies_screen (round 2) | PASS | IN_PROCESS_ROUTE in 2081 ms |
| C24r2 | settings_screen (round 2) | FAIL | WRONG_SCREEN in 20229 ms; missing: المستخدمين والصلاحيات, المظهر |
| C25r2 | booking_row_actions | FAIL | «أحمد محمود» is not on the screen we arrived at, and not after 4 swipe(s) of the container it lives in, tap not attempted |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C25/verdict.json, C25/shot_450ms.png, C25/shot_after.png, C25r2/verdict.json, C25r2/shot_450ms.png, C25r2/shot_after.png |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 4.0 |
| C08 | 52.1 |
| C09 | 60.0 |
| C10 | 34.6 |
| C11 | 22.9 |
| C22 | 33.3 |
| C23 | 33.3 |
| C24 | 57.6 |
| C25 | 56.8 |
| C08r2 | 46.6 |
| C09r2 | 27.7 |
| C10r2 | 34.1 |
| C11r2 | 22.8 |
| C22r2 | 32.9 |
| C23r2 | 32.9 |
| C24r2 | 56.6 |
| C25r2 | 55.7 |
| C14 | 0.2 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 664.3 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C22 PASS: C22
- C23 PASS: C23
- C24 FAIL: C24
- C25 FAIL: C25
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 PASS: C11r2
- C22r2 PASS: C22r2
- C23r2 PASS: C23r2
- C24r2 FAIL: C24r2
- C25r2 FAIL: C25r2
- C14 PASS: C14
- C18 PASS: C18
- C15 FAIL: C15

## the gate line from every lane
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 3 failed, 8 not tested (1 of them unmeasurable here: C12b), 7 gaps
::notice::gate: 21 checks, 5 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 2 not tested (0 of them unmeasurable here: none), 2 gaps
::notice::gate: 23 checks, 3 failed, 16 not tested (0 of them unmeasurable here: none), 16 gaps
::notice::gate: 21 checks, 13 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 8 checks, 0 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
::notice::gate: 23 checks, 3 failed, 9 not tested (1 of them unmeasurable here: C12b), 8 gaps
::notice::gate: 21 checks, 5 failed, 0 not tested (0 of them unmeasurable here: none), 0 gaps
