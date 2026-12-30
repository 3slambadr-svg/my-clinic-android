# gate — f210fb534a353c684de481806a0f13f8cc1fec5f

RUN 52859666376  commit f210fb534a35  written 2026-12-30T23:19:44Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 739 tests, 0 failed, 0 skipped, 127 result files
- device tests: not measured — no device lane ran in this run
- static gates: 29 PASS, 1 FAIL, 0 not applicable

## red

- S15 no_locale_or_digit_traps — 1 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/UpdateInstaller.kt:85 intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
