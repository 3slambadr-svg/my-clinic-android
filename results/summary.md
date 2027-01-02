# gate — d81a23506ebd37d4c8a849da788d2e09e8a16c91

RUN 53227361303  commit d81a23506ebd  written 2027-01-02T01:13:02Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: not measured — no result file in this run
- device tests: not measured — no device lane ran in this run
- static gates: 31 PASS, 2 FAIL, 2 not applicable

## red

- S10 no_swallowed_failures — swallowed: .github/workflows/outbox-check.yml:23, .github/workflows/outbox-check.yml:30
- S15 no_locale_or_digit_traps — 1 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/Outbox.kt:180 .sortedBy { it.removePrefix(SIDE).removePrefix(".").toIntOrNull() ?: 1 }
