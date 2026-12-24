GATE S01 single_refusal_path PASS  0 direct Refusal( constructions outside Identity.kt, 45 files scanned
GATE S02 no_mutable_global_identity PASS  no mutable var on an object in identity files
GATE S03 no_raw_threads_or_schedulers PASS  none found
GATE S04 dependencies_from_catalog PASS  every dependency comes from gradle/libs.versions.toml
GATE S05 sdk_levels PASS  targetSdk=35 minSdk=26
GATE S06 app_name_my_clinic PASS  app_name is "My clinic", spec says "My clinic"
GATE S07 supports_rtl PASS  android:supportsRtl=true
GATE S08 every_route_reachable PASS  12 routes, all reachable from a control
GATE S09 no_secrets_in_repo PASS  no key, no keystore, no production config
GATE S10 no_swallowed_failures PASS  no `|| true` on a build or a driver
GATE S11 test_apk_isolated PASS  clinic-app-8a117 is not in any entry of the APK
GATE S13 rtl_not_from_device_locale PASS  LocalLayoutDirection is provided with LayoutDirection.Rtl, so an English device still lays out Arabic right to left
GATE S12 notification_text_has_no_patient_data FAIL  app/src/main/java/com/drbadr/myclinic/core/SyncWorker.kt puts '"عيادة"' into the notification text instead of the builder's output; app/src/main/java/com/drbadr/myclinic/core/SyncWorker.kt puts 'lines.joinToString(" · "' into the notification text instead of the builder's output
::notice::static checks: 13, failed: 1, not applicable yet: 0

static checks exit 1
