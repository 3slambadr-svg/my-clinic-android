# gate — 0a67f96cee477995736c2fbb8f5b6cecdc06b8e5

RUN 53292629980  commit 0a67f96cee47  written 2027-01-02T11:47:18Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: not measured — no result file in this run
- device tests: not measured — no device lane ran in this run
- static gates: 34 PASS, 3 FAIL, 2 not applicable

## red

- S15 no_locale_or_digit_traps — 4 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/BackupWorker.kt:28 if (i <= 0) null else kv.substring(0, i) to (kv.substring(i + 1).toIntOrNull() ?: return@mapNotNull null); app/src/main/java/com/drbadr/myclinic/core/Drive.kt:179 .joinToString("") { "%02x".format(i
- S35 cross_file_visibility_is_sound — 1 an internal declaration exposing a private type
- S38 design_reads_from_the_catalogue — app/src/main/java/com/drbadr/myclinic/ui/patients/PatientDialogs.kt +5 (was 27, now 32); app/src/main/java/com/drbadr/myclinic/ui/themed/ThemedPatientFileScreen.kt +2 (was 90, now 92)
