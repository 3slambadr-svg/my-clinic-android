# gate — aa65aef89e243565a061c46dc703c2bb56ef6757

RUN 52807370083  commit aa65aef89e24  written 2026-12-30T18:04:11Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 738 tests, 0 failed, 0 skipped, 127 result files
- device tests: not measured — no device lane ran in this run
- static gates: 29 PASS, 1 FAIL, 0 not applicable

## red

- S15 no_locale_or_digit_traps — 2 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/AppUpdate.kt:32 val code = field("versionCode")?.toIntOrNull() ?: return null; app/src/main/java/com/drbadr/myclinic/core/AppUpdate.kt:47 MessageDigest.getInstance("MD5").digest(bytes).joinToString("") { "%02x".format
