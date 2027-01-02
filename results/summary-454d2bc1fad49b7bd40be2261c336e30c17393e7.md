# gate — 454d2bc1fad49b7bd40be2261c336e30c17393e7

RUN 53307546788  commit 454d2bc1fad4  written 2027-01-02T14:10:09Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 911 tests, 1 failed, 0 skipped, 154 result files
- device tests: not measured — no device lane ran in this run
- static gates: 35 PASS, 2 FAIL, 2 not applicable

## red

- S25 no_twenty_four_hour_clock_in_the_ui — app/src/main/java/com/drbadr/myclinic/core/MigrateFreeze.kt:72 a DateTimeFormatter pattern that prints an hour («private val stamp = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US)»)
- S38 design_reads_from_the_catalogue — app/src/main/java/com/drbadr/myclinic/ui/MigrateGateScreen.kt +19 (was 0, now 19)
- unit com.drbadr.myclinic.TwelveHourProofTest.noSourceBuildsATwentyFourHourClockOfItsOwn
