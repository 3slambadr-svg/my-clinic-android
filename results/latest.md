# gate — c29690b88799e94cfa241d31f1590be5f63e8a95

RUN 53239728576  commit c29690b88799  written 2027-01-02T03:08:33Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: not measured — no result file in this run
- device tests: not measured — no device lane ran in this run
- static gates: 32 PASS, 1 FAIL, 2 not applicable

## red

- S15 no_locale_or_digit_traps — 3 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/BackupWorker.kt:28 if (i <= 0) null else kv.substring(0, i) to (kv.substring(i + 1).toIntOrNull() ?: return@mapNotNull null); app/src/main/java/com/drbadr/myclinic/core/Drive.kt:162 .joinToString("") { "%02x".format(i
