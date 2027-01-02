# gate — 1c48c463e914c3750d9221634fb96306a719100a

RUN 53288532227  commit 1c48c463e914  written 2027-01-02T11:13:24Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 892 tests, 0 failed, 0 skipped, 150 result files
- device tests: not measured — no device lane ran in this run
- static gates: 37 PASS, 2 FAIL, 0 not applicable

## red

- S15 no_locale_or_digit_traps — 3 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/BackupWorker.kt:28 if (i <= 0) null else kv.substring(0, i) to (kv.substring(i + 1).toIntOrNull() ?: return@mapNotNull null); app/src/main/java/com/drbadr/myclinic/core/Drive.kt:179 .joinToString("") { "%02x".format(i
- S35 cross_file_visibility_is_sound — 1 an internal declaration exposing a private type
