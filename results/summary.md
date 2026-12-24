Emulator evidence, not a real device.

commit 28438a5deb9d  apk md5 68c72bf583a15d7c3848153031877540  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=68c72bf583a15d7c3848153031877540 |
| C08 | icon_to_first_screen | PASS | OPENED in 3547 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2481 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2257 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2195 ms |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['سجل الأخطاء'] |
| C19 | prescription_screen | FAIL | the prescription screen opened without: التوقيع. texts: أحمد محمود | طباعة | ورقة الروشتة | الروشتات | د. محمود | التنبيهات | الإعدادات | قفل |
| C19 | prescription_screen | FAIL | driver exception: [Errno 21] Is a directory: '/home/runner/work/my-clinic-android/my-clinic-android/results/C19/acct' |
| C20a | payment_row_method | PASS | the row reads «فودافون كاش», the method that was chosen |
| C20e | payment_acked_word | FAIL | no row reads «اتحفظ» after the write; states on screen: محفظة | احفظ |
| C20b | balance_decreased_by_amount | FAIL | balance 200.0 -> 200.0, moved 0.0, recorded 50.0 |
| C20c | shows_in_accounts_today | FAIL | accounts screen: block present=True, row found=False. texts: إجمالي المديونيات | 200 ج.م | 1 مريض | متأخرين 7 يوم+ | 0 | العدّاد من آخر حركة، والمتابعة المفتوحة مش مديونية | محصّل الشهر ده | 450 ج.م | 2 دفعة | مدفوعات النهاردة |
| C20d | delete_restores_balance | PASS | the row is gone and the balance is back to 200.0 |
| C20e | zero_amount_refused | FAIL | zero amount: rows 0 -> 1, message on screen=True |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message. Last steps: done -> not found | on screen: Looking at the phone can unlock it even when you don’t intend to. Your phone can also be unlocked by someone who looks a lot like you, like an identi || fingerprint service: Dumping for sensorId: 0, provider: FingerprintProvider | Fps state: 0 | {"service":"FingerprintProvider\/default","prints":[{"id":0,"count":0,"accept":0,"rejec || enrolled prints: 0. Screens and the full log: results/C12/enroll/ |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2093 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2122 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2072 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2053 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | FAIL | missing: C20a/shot_before.png, C20a/shot_450ms.png, C20a/shot_after.png, C20e/shot_before.png, C20e/shot_450ms.png, C20e/shot_after.png, C20b/shot_before.png, C20b/shot_450ms.png |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C17 PASS: C17
- C19 FAIL: C19
- C19 FAIL: C19
- C20a PASS: C20
- C20e FAIL: C20
- C20b FAIL: C20
- C20c FAIL: C20
- C20d PASS: C20
- C20e FAIL: C20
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
- C15 FAIL: C15
