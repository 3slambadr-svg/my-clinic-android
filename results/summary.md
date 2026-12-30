# gate — 1e89b86b4be81726b5d8e491c4dcef0291173dae

RUN 52812881391  commit 1e89b86b4be8  written 2026-12-30T18:30:16Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: not measured — no result file in this run
- device tests: not measured — no device lane ran in this run
- static gates: 27 PASS, 1 FAIL, 2 not applicable

## red

- S15 no_locale_or_digit_traps — 4 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/AppUpdate.kt:44 val code = field("versionCode")?.toIntOrNull() ?: return null; app/src/main/java/com/drbadr/myclinic/core/AppUpdate.kt:60 MessageDigest.getInstance("MD5").digest(bytes).joinToString("") { "%02x".format
