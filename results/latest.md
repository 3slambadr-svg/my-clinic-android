# gate — 43a0ca90f8d4762c65c86aa20efcf013485019b1

RUN 52807308810  commit 43a0ca90f8d4  written 2026-12-30T17:55:28Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: not measured — no result file in this run
- device tests: not measured — no device lane ran in this run
- static gates: 27 PASS, 1 FAIL, 2 not applicable

## red

- S15 no_locale_or_digit_traps — 2 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/AppUpdate.kt:32 val code = field("versionCode")?.toIntOrNull() ?: return null; app/src/main/java/com/drbadr/myclinic/core/AppUpdate.kt:47 MessageDigest.getInstance("MD5").digest(bytes).joinToString("") { "%02x".format
