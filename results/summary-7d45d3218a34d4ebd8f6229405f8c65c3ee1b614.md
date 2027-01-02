# gate — 7d45d3218a34d4ebd8f6229405f8c65c3ee1b614

RUN 53239335230  commit 7d45d3218a34  written 2027-01-02T03:04:18Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: not measured — no result file in this run
- device tests: not measured — no device lane ran in this run
- static gates: 32 PASS, 1 FAIL, 2 not applicable

## red

- S15 no_locale_or_digit_traps — 3 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/BackupWorker.kt:28 if (i <= 0) null else kv.substring(0, i) to (kv.substring(i + 1).toIntOrNull() ?: return@mapNotNull null); app/src/main/java/com/drbadr/myclinic/core/Drive.kt:162 .joinToString("") { "%02x".format(i
