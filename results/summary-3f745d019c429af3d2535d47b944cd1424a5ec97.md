# gate — 3f745d019c429af3d2535d47b944cd1424a5ec97

RUN 52343866245  commit 3f745d019c42  written 2026-12-28T17:25:20Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 525 tests, 2 failed, 0 skipped, 87 result files
- device tests: not measured — no device lane ran in this run
- static gates: 24 PASS, 1 FAIL, 2 not applicable

## red

- S15 no_locale_or_digit_traps — 1 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/ui/ScrollMemory.kt:47 return raw.substringAfter('|', "").toIntOrNull()?.coerceAtLeast(0) ?: 0
- unit com.drbadr.myclinic.QueueLabelWiringTest.everyScreenThatSaysWhyAWriteIsWaitingAsksTheQueue
- unit com.drbadr.myclinic.QueueLabelWiringTest.noScreenWritesTheNetworkSentenceByHand
