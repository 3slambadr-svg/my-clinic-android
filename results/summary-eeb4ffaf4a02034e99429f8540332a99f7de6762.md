# gate — eeb4ffaf4a02034e99429f8540332a99f7de6762

RUN 53240474067  commit eeb4ffaf4a02  written 2027-01-02T03:22:22Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 869 tests, 1 failed, 0 skipped, 143 result files
- device tests: not measured — no device lane ran in this run
- static gates: 32 PASS, 1 FAIL, 2 not applicable

## red

- S15 no_locale_or_digit_traps — 3 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/BackupWorker.kt:28 if (i <= 0) null else kv.substring(0, i) to (kv.substring(i + 1).toIntOrNull() ?: return@mapNotNull null); app/src/main/java/com/drbadr/myclinic/core/Drive.kt:162 .joinToString("") { "%02x".format(i
- unit com.drbadr.myclinic.LiveWindowWiringTest.theBackgroundClosesTheListenersAndTheReturnOpensThem
