# gate — 0826fb933ab7b1417d0d086bd3609a60d9da578e

RUN 53296225884  commit 0826fb933ab7  written 2027-01-02T12:29:29Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 907 tests, 0 failed, 0 skipped, 153 result files
- device tests: not measured — no device lane ran in this run
- static gates: 36 PASS, 3 FAIL, 0 not applicable

## red

- S15 no_locale_or_digit_traps — 4 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/ui/patients/PatientDialogs.kt:266 val tooth = if (general || toothText.isBlank()) null else toothText.trim().toIntOrNull(); app/src/main/java/com/drbadr/myclinic/core/BackupWorker.kt:28 if (i <= 0) null else kv.substring(0
- S35 cross_file_visibility_is_sound — 1 an internal declaration exposing a private type
- S38 design_reads_from_the_catalogue — app/src/main/java/com/drbadr/myclinic/ui/patients/PatientDialogs.kt +5 (was 27, now 32); app/src/main/java/com/drbadr/myclinic/ui/themed/ThemedPatientFileScreen.kt +2 (was 90, now 92)
