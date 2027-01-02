# gate — b30c8a090ead447969e5d649642e841a87d95c42

RUN 53228108646  commit b30c8a090ead  written 2027-01-02T01:20:28Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: not measured — no result file in this run
- device tests: not measured — no device lane ran in this run
- static gates: 31 PASS, 2 FAIL, 2 not applicable

## red

- S10 no_swallowed_failures — swallowed: .github/workflows/outbox-check.yml:23, .github/workflows/outbox-check.yml:30
- S15 no_locale_or_digit_traps — 1 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/Outbox.kt:180 .sortedBy { it.removePrefix(SIDE).removePrefix(".").toIntOrNull() ?: 1 }
