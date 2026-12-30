# gate — 331d66019f68987ebdefa451afa0fe5f6f41eb85

RUN 52685429238  commit 331d66019f68  written 2026-12-30T05:25:21Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 688 tests, 0 failed, 0 skipped, 118 result files
- device tests: not measured — no device lane ran in this run
- static gates: 29 PASS, 1 FAIL, 0 not applicable

## red

- S15 no_locale_or_digit_traps — 3 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/AlertText.kt:33 val h = parts.getOrNull(0)?.toIntOrNull() ?: return ""; app/src/main/java/com/drbadr/myclinic/core/AlertText.kt:34 val m = parts.getOrNull(1)?.toIntOrNull() ?: 0; app/src/main/java/com/drbadr/myclinic/
