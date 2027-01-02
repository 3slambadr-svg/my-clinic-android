# gate — ab954eae7897ffa1a44b6383a23d9c2a4c75c8cf

RUN 53230235322  commit ab954eae7897  written 2027-01-02T01:44:05Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 870 tests, 0 failed, 0 skipped, 144 result files
- device tests: not measured — no device lane ran in this run
- static gates: 33 PASS, 2 FAIL, 0 not applicable

## red

- S10 no_swallowed_failures — swallowed: .github/workflows/outbox-check.yml:23, .github/workflows/outbox-check.yml:30
- S15 no_locale_or_digit_traps — 1 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/Outbox.kt:180 .sortedBy { it.removePrefix(SIDE).removePrefix(".").toIntOrNull() ?: 1 }
