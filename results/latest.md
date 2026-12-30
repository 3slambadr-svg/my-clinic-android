# gate — 3b865ea79dc4e97191bea8f918f4ffc08d48a181

RUN 52684991727  commit 3b865ea79dc4  written 2026-12-30T05:16:59Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: not measured — no result file in this run
- device tests: not measured — no device lane ran in this run
- static gates: 27 PASS, 1 FAIL, 2 not applicable

## red

- S15 no_locale_or_digit_traps — 1 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/core/WorkerPost.kt:92 ch.code < 0x20 -> sb.append(String.format("\\u%04x", ch.code))
