# gate — 35aefa00658c76f80d9ec50abeaf3bf54e8e941a

RUN 52343777880  commit 35aefa00658c  written 2026-12-28T17:26:00Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 510 tests, 2 failed, 0 skipped, 84 result files
- device tests: not measured — no device lane ran in this run
- static gates: 24 PASS, 1 FAIL, 2 not applicable

## red

- S15 no_locale_or_digit_traps — 1 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/ui/ScrollMemory.kt:47 return raw.substringAfter('|', "").toIntOrNull()?.coerceAtLeast(0) ?: 0
- unit com.drbadr.myclinic.QueueLabelWiringTest.everyScreenThatSaysWhyAWriteIsWaitingAsksTheQueue
- unit com.drbadr.myclinic.QueueLabelWiringTest.noScreenWritesTheNetworkSentenceByHand
