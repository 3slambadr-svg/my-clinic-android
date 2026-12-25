GATE S01 single_refusal_path PASS  0 direct Refusal( constructions outside Identity.kt, 118 files scanned
GATE S02 no_mutable_global_identity PASS  no mutable var on an object in identity files
GATE S03 no_raw_threads_or_schedulers PASS  none found
GATE S04 dependencies_from_catalog PASS  every dependency comes from gradle/libs.versions.toml
GATE S05 sdk_levels PASS  targetSdk=35 minSdk=26
GATE S06 app_name_my_clinic PASS  app_name is "My clinic", spec says "My clinic"
GATE S07 supports_rtl PASS  android:supportsRtl=true
GATE S08 every_route_reachable PASS  13 routes, all reachable from a control
GATE S09 no_secrets_in_repo PASS  no key, no keystore, no production config
GATE S10 no_swallowed_failures PASS  no `|| true` on a build or a driver
GATE S11 test_apk_isolated NOT-APPLICABLE  no --apk given, so the APK bytes were not scanned
GATE S13 rtl_not_from_device_locale PASS  LocalLayoutDirection is provided with LayoutDirection.Rtl, so an English device still lays out Arabic right to left
GATE S12 notification_text_has_no_patient_data PASS  3 notification file(s): the payload contributes only by and kind, and the visible text comes only from the builder
GATE S14 no_api34_only_time_calls PASS  no java.time call that needs API 34; the app's floor is minSdk 26
GATE S15 no_locale_or_digit_traps PASS  no digit or locale trap in 118 files
::notice::static checks: 15, failed: 0, not applicable yet: 1
::notice::not applicable yet: S11 (test_apk_isolated)

static checks exit 0
