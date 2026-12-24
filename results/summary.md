RUN 51521309662  commit 64795efdd4be  gate 5afe41c001
If those numbers are not the run and the commit you are reading about, this file is stale.

Emulator evidence, not a real device.

commit 64795efdd4be  apk md5 222cff68838c3744b1980f2287a97db7  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64
gate files sha256 5afe41c001 (drive.py, paths.json, static_checks.py)

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=222cff68838c3744b1980f2287a97db7 |
| C08 | icon_to_first_screen | PASS | OPENED in 3297 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2434 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2195 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2073 ms |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['سجل الأخطاء'] |
| C19 | prescription_screen | PASS | the paper renders 1024x1488 px with طباعة, نسخ, إغلاق around it |
| C19b | prescription_prints_to_pdf | FAIL | the print sheet opened, but no confirm control matched ['PDF', 'Save as PDF', 'حفظ كـ PDF', 'Save', 'SAVE', 'حفظ', 'حفظ في التنزيلات', 'Downloads']. The buttons on the sheet were: Expand handle | Summary, copies 1, paper size Letter | Page 1 of 1. top activity: topResumedActivity=ActivityRecord{6d8322a u0 com.android.printspooler/.ui.PrintActivity t8 |
| C20a | save_tap_pressed | PASS | pressed «احفظ»; amount field by test tag; patient «أحمد محمود» picked from the list after typing «أحمد»; no keyboard panel up |
| C20b | dialog_closed | PASS | the dialog closed after «احفظ» |
| C20c | row_added_once | PASS | rows carrying «فودافون كاش» went 0 -> 1 |
| C20d | balance_moved_by_amount | PASS | balance 200.0 -> 150.0, moved 50.0, recorded 50.0 |
| C20e | row_reads_acked | PASS | the row reads «اتحفظ» |
| C20f | shows_in_accounts_today | FAIL | block present=True, row found=False. texts: إجمالي المديونيات | 150 ج.م | 1 مريض | متأخرين 7 يوم+ | 0 | العدّاد من آخر حركة، والمتابعة المفتوحة مش مديونية | محصّل الشهر ده | 500 ج.م | 3 دفعة | مدفوعات النهاردة |
| C20g | delete_restores_balance | FAIL | after delete: balance 150.0 (was 200.0), rows 1 -> 1 |
| C20h | zero_amount_refused | FAIL | zero amount: rows 1 -> 1, a reason on screen=False |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message, and the emulator's fingerprint sensor reports no enrolled print(s) after enrolment was attempted, so a system prompt cannot be raised here. The biometric prompt has to be verified on his phone. Last steps: pin submit -> no button matched; screen changed: yes || 03_after_pin -> on screen: Set up Pixel Imprint | Use your fingerprint to unlock your device or verify it’s you, like when you sign in to apps or approve a purchase | How it works  || enrolment stopped at its ceiling before the sensor stage. Screens and the full log: results/C12/enroll/ |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2064 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2055 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2013 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2035 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Time

| check | seconds |
|---|---|
| C05 | 0.0 |
| C06 | 2.8 |
| C08 | 22.7 |
| C09 | 18.8 |
| C10 | 24.4 |
| C11 | 21.1 |
| C17 | 10.6 |
| C19 | 28.4 |
| C19b | 283.1 |
| C20a | 82.4 |
| C20b | 2.0 |
| C20c | 4.4 |
| C20d | 17.9 |
| C20e | 17.7 |
| C20f | 17.9 |
| C20g | 47.2 |
| C20h | 65.3 |
| C12 | 142.5 |
| C12b | 11.6 |
| C12c | 19.9 |
| C12d | 14.9 |
| C08r2 | 18.2 |
| C09r2 | 15.8 |
| C10r2 | 21.6 |
| C11r2 | 20.1 |
| C14 | 0.3 |
| C18 | 0.2 |
| C15 | 0.0 |
| total in the walk | 931.8 |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C17 PASS: C17
- C19 PASS: C19
- C19b FAIL: C19
- C20a PASS: C20
- C20b PASS: C20
- C20c PASS: C20
- C20d PASS: C20
- C20e PASS: C20
- C20f FAIL: C20
- C20g FAIL: C20
- C20h FAIL: C20
- C12 PASS: C12
- C12b NOT-TESTED: C12
- C12c PASS: C12
- C12d PASS: C12
- C08r2 PASS: C08r2
- C09r2 PASS: C09r2
- C10r2 PASS: C10r2
- C11r2 PASS: C11r2
- C14 PASS: C14
- C18 PASS: C18
- C15 PASS: C15
