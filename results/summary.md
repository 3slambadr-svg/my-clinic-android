Emulator evidence, not a real device.

commit f8ba21c71aa6  apk md5 e2fb15a3e2225bb85ee48200e71fb2db  versionName 1.0.0-demo  package com.drbadr.myclinic.demo
runner ubuntu-latest  api 34  profile pixel_5  google_apis x86_64

Data layer present: firebase-auth, firebase-firestore, firebase-messaging.

| check | name | verdict | detail |
|---|---|---|---|
| C05 | emulator_booted | PASS | sys.boot_completed=1 |
| C06 | install_and_identity | PASS | installed com.drbadr.myclinic.demo versionName=1.0.0-demo md5=e2fb15a3e2225bb85ee48200e71fb2db |
| C08 | icon_to_first_screen | PASS | OPENED in 3030 ms; START lines: 2 |
| C09 | patient_row_to_file | PASS | IN_PROCESS_ROUTE in 2165 ms |
| C10 | new_booking | PASS | IN_PROCESS_ROUTE in 2134 ms |
| C11 | reports_tab | PASS | IN_PROCESS_ROUTE in 2072 ms |
| C17 | bottom_nav_matches_spec | PASS | all 5 spec tabs present and in order; extra labels ignored: ['الإعدادات', 'التنبيهات', 'سجل الأخطاء'] |
| C12 | lock_holds_without_password | PASS | a tab tap under the lock opened nothing and refused nothing |
| C12b | biometric_prompt | NOT-TESTED | ENV_FAIL: tapping the biometric control produced neither a prompt nor the no-fingerprint message. enrolment log: cmd lock_settings set-pin 1234 -> Pin set to '1234'; locksettings set-pin 1234 -> no output; direct intent -> on screen: Re-enter your PIN | Enter your device PIN to continue | PIN; security page -> on screen: Security & privacy | Navigate up | Security and privacy status. Device may be at risk. See alerts | Device may be at risk | See alerts | Device unlock | Alert. Device unlock | Dismiss | Set a screen lock | For added security, set a PIN, pattern, or password for this device. | Set screen lock | More alerts | 2 | Settings | App security | No info yet; device_unlock -> Device unlock | on screen: Device unlock | Navigate up | Security & privacy | Alert. Device unlock | Dismiss | Set a screen lock | For added security, set a PIN, pattern, or password for this device. | Set screen lock | Screen lock | None | Face & Fingerprint Unlock | Tap to set up; choose_pin -> PIN | on screen: Device unlock | Navigate up | Security & privacy | Alert. Device unlock | Dismiss | Set a screen lock | For added security, set a PIN, pattern, or password for this device. | Set screen lock | Screen lock | None | Face & Fingerprint Unlock | Tap to set up; after pin -> on screen: Device unlock | Navigate up | Security & privacy | Alert. Device unlock | Dismiss | Set a screen lock | For added security, set a PIN, pattern, or password for this device. | Set screen lock | Screen lock | None | Face & Fingerprint Unlock | Tap to set up; enrol after pin -> on screen: Device unlock | Navigate up | Security & privacy | Alert. Device unlock | Dismiss | Set a screen lock | For added security, set a PIN, pattern, or password for this device. | Set screen lock | Screen lock | None | Face & Fingerprint Unlock | Tap to set up; device_unlock_again -> Device unlock | on screen: Device unlock | Navigate up | Security & privacy | Alert. Device unlock | Dismiss | Set a screen lock | For added security, set a PIN, pattern, or password for this device. | Set screen lock | Screen lock | None | Face & Fingerprint Unlock | Tap to set up; fingerprint_entry -> Fingerprint | on screen: Re-enter your PIN | Enter your device PIN to continue | PIN; add_fingerprint -> not found | on screen: Re-enter your PIN | Enter your device PIN to continue | PIN; pin_before_sensor -> typed into 1 field(s); pin_continue -> not found | on screen: Re-enter your PIN | Enter your device PIN to continue | •••• | PIN; sensor screen -> on screen: Re-enter your PIN | Enter your device PIN to continue | •••• | PIN; done -> not found | on screen: Re-enter your PIN | Enter your device PIN to continue | •••• | PIN; fingerprint service: Dumping for sensorId: 0, provider: FingerprintProvider | Fps state: 0 | {"service":"FingerprintProvider\/default","prints":[{"id":0,"count":0,"accept":0,"reject":0,"acquire":0,"lockout":0,"permanentLockout":0,"acceptCrypto":0,"rejectCrypto":0,"acquireCrypto":0}]} | HAL deaths since last reboot: 0 |
| C12c | wrong_password_stays_locked | PASS | a wrong password kept the lock and said: الباسورد غلط — التطبيق لسه مقفول | باسورد الحساب | دخول |
| C12d | right_password_opens_tapped_screen | PASS | the right password opened «المرضى», the screen tapped under the lock |
| C08r2 | icon_to_first_screen (round 2) | PASS | OPENED in 2175 ms; START lines: 2 |
| C09r2 | patient_row_to_file (round 2) | PASS | IN_PROCESS_ROUTE in 2046 ms |
| C10r2 | new_booking (round 2) | PASS | IN_PROCESS_ROUTE in 2011 ms |
| C11r2 | reports_tab (round 2) | PASS | IN_PROCESS_ROUTE in 2055 ms |
| C14 | no_crash_in_run | PASS | no am_crash or FATAL EXCEPTION for com.drbadr.myclinic.demo |
| C18 | verdict_matches_evidence | PASS | every verdict agrees with the tree it recorded |
| C15 | evidence_complete | PASS | every check has its screenshots and verdict.json |

## Evidence

- C08 PASS: C08
- C09 PASS: C09
- C10 PASS: C10
- C11 PASS: C11
- C17 PASS: C17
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
