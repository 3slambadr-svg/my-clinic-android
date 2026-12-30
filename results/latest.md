# gate — 09e24aa112cae4f96a1d789ee1a8085e4fdf9f2e

RUN 52859038518  commit 09e24aa112ca  written 2026-12-30T23:09:52Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: not measured — no result file in this run
- device tests: not measured — no device lane ran in this run
- static gates: 27 PASS, 1 FAIL, 2 not applicable

## red

- S15 no_locale_or_digit_traps — 1 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/UpdateInstaller.kt:85 intent.getParcelableExtra(PackageInstaller.EXTRA_INTENT, Intent::class.java)
