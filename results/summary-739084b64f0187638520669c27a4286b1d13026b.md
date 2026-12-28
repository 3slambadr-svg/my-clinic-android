# gate — 739084b64f0187638520669c27a4286b1d13026b

RUN 52346910895  commit 739084b64f01  written 2026-12-28T17:28:37Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: not measured — no result file in this run
- device tests: not measured — no device lane ran in this run
- static gates: 24 PASS, 1 FAIL, 2 not applicable

## red

- S15 no_locale_or_digit_traps — 1 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/ui/ScrollMemory.kt:47 return raw.substringAfter('|', "").toIntOrNull()?.coerceAtLeast(0) ?: 0
