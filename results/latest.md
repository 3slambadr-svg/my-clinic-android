# gate — 50121bdf9b3fec65b4b950a75b6750df32912dbb

RUN 53294046983  commit 50121bdf9b3f  written 2027-01-02T12:07:09Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 903 tests, 0 failed, 0 skipped, 153 result files
- device tests: not measured — no device lane ran in this run
- static gates: 37 PASS, 2 FAIL, 0 not applicable

## red

- S15 no_locale_or_digit_traps — 3 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/BackupWorker.kt:28 if (i <= 0) null else kv.substring(0, i) to (kv.substring(i + 1).toIntOrNull() ?: return@mapNotNull null); app/src/main/java/com/drbadr/myclinic/core/Drive.kt:179 .joinToString("") { "%02x".format(i
- S35 cross_file_visibility_is_sound — 1 an internal declaration exposing a private type
