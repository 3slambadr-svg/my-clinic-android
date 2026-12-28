# gate — af72e6248a2dc7f552e08a8caabd472c8aa1cebd

RUN 52347681582  commit af72e6248a2d  written 2026-12-28T17:37:25Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 534 tests, 0 failed, 0 skipped, 90 result files
- device tests: not measured — no device lane ran in this run
- static gates: 26 PASS, 1 FAIL, 0 not applicable

## red

- S15 no_locale_or_digit_traps — 1 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/ui/ScrollMemory.kt:47 return raw.substringAfter('|', "").toIntOrNull()?.coerceAtLeast(0) ?: 0
