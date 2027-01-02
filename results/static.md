GATE S01 single_refusal_path PASS  0 direct Refusal( constructions outside Identity.kt, 526 files scanned
GATE S02 no_mutable_global_identity PASS  no mutable var on an object in identity files
GATE S03 no_raw_threads_or_schedulers PASS  none found
GATE S04 dependencies_from_catalog PASS  every dependency comes from gradle/libs.versions.toml
GATE S05 sdk_levels PASS  targetSdk=35 minSdk=26
GATE S06 app_name_my_clinic PASS  app_name is "My clinic", spec says "My clinic"
GATE S07 supports_rtl PASS  android:supportsRtl=true
GATE S08 every_route_reachable PASS  16 routes, all reachable from a control
GATE S09 no_secrets_in_repo PASS  no key, no keystore, no production config
GATE S10 no_swallowed_failures PASS  no `|| true` on a build or a driver
GATE S11 test_apk_isolated PASS  clinic-app-8a117 is not in any entry of the APK
GATE S13 rtl_not_from_device_locale PASS  LocalLayoutDirection is provided with LayoutDirection.Rtl, so an English device still lays out Arabic right to left
GATE S12 notification_text_has_no_patient_data PASS  9 notification file(s): the payload contributes only body and by and eventId and kind and title and uid, and the visible text comes only from the builder
GATE S14 no_api34_only_time_calls PASS  no java.time call that needs API 34; the app's floor is minSdk 26
GATE S15 no_locale_or_digit_traps PASS  no digit or locale trap in 526 files
GATE S16 first_read_waits_for_identity PASS  no clinic read or listener starts from a session alone, and every door calls the gate
GATE S17 assistant_reach_is_gated PASS  the patient file and the shared-data settings cards ask for a permission
GATE S18 braces_balanced PASS  424 kotlin file(s), every brace and paren closes
GATE S19 dark_mode_can_follow_the_phone PASS  the root reads the phone's night setting, and Settings offers it as a third choice
GATE S20 header_search_uses_the_patient_matcher PASS  the header search is the app's one folded patient matcher, not a raw contains()
GATE S21 no_fixed_colour_ignores_the_dark_palette PASS  every surface and ink in 96 ui file(s) is read from the palette or gated by darkness (translucent highlights and the reviewed hero aside)
GATE S22 dark_palette_is_legible PASS  34 ink/fill pairs used by the screens; the gold accent on the dark capsule is 8.09:1, and the darkest ink on it is 5.58:1
GATE S23 dark_tab_ink_is_the_palette_gold PASS  the open tab's icon and label both read the palette's gold in dark mode (2 use(s))
GATE S24 screen_outside_the_shell_paints_its_background PASS  the sign-in screen and the lock screen paint the palette's own background
GATE S25 no_twenty_four_hour_clock_in_the_ui PASS  287 UI file(s): every clock is built in Fmt.kt, and Fmt.kt still prints ص/م
GATE S27 dialogs_and_error_log_take_the_palette PASS  9 custom dialog(s) open onto a Surface, and the error log reads the palette
GATE S29 glass_is_real_frost PASS  the panel paints a quarter-scale box-blurred capture of our own window under the tint, with a 22dp shadow, a 180ms sheen and a solid fallback
GATE S28 signing_pin_guards_the_apk PASS  the APK is signed by the pinned certificate (5885dbc0939070ff…)
GATE S30 instant_poll_is_reachable_and_off_the_caller_thread PASS  18 ping site(s), each one reachable, and ping() only launches
GATE S31 audit_write_pings_the_script_on_success PASS  Audit.put() calls InstantPoll.ping() after the document is written
GATE S32 every_prefs_file_is_classified PASS  27 prefs file(s): 19 cleared with the account, 8 device-only with a stated reason
GATE S33 audit_is_owned_and_manager_only PASS  every audit row names its writer, and the feed only runs on the manager's device
GATE S34 push_sender_reads_the_right_path PASS  runQuery posts to clinics/main2:runQuery with a parent, and a failed read is logged
GATE S35 cross_file_visibility_is_sound PASS  A/B/C are zero (D 93 unused imports, E 1 extension receivers, both warnings)
GATE S36 text_size_multiplies_density_once PASS  every text size goes through dp.toSp(), so density is applied once
GATE S37 surface_alpha_multiplies_not_replaces PASS  every translucent surface multiplies its own alpha instead of replacing it
GATE S38 design_reads_from_the_catalogue PASS  baseline 59 files / 1740 literals, none grew
GATE S39 catalogue_nav_is_the_six_tabs PASS  the bottom bar is the six tabs the doctor chose: الرئيسية · الحجوزات · المرضى · المالية · التقارير · المزيد
GATE S40 only_the_uncapturable_screen_is_waived PASS  C29 is the only check whose screenshots are waived (secure window)
::notice::static checks: 39, failed: 0, not applicable yet: 0

static checks exit 0
