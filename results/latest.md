# gate — 742b325e5b080e1154ab83562c1dd1293f833127

RUN 52344039176  commit 742b325e5b08  written 2026-12-28T17:32:34Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 528 tests, 5 failed, 0 skipped, 88 result files
- device tests: not measured — no device lane ran in this run
- static gates: 24 PASS, 1 FAIL, 2 not applicable

## red

- S15 no_locale_or_digit_traps — 1 trap(s) that break on an ar-EG phone: app/src/main/java/com/drbadr/myclinic/ui/ScrollMemory.kt:47 return raw.substringAfter('|', "").toIntOrNull()?.coerceAtLeast(0) ?: 0
- unit com.drbadr.myclinic.MoneyLeakRemindersTest.the_weekly_report_carries_no_money_without_accounts
- unit com.drbadr.myclinic.MoneyLeakRemindersTest.the_daily_report_carries_no_money_without_accounts
- unit com.drbadr.myclinic.MoneyLeakRemindersTest.the_monthly_report_carries_no_money_without_accounts
- unit com.drbadr.myclinic.QueueLabelWiringTest.everyScreenThatSaysWhyAWriteIsWaitingAsksTheQueue
- unit com.drbadr.myclinic.QueueLabelWiringTest.noScreenWritesTheNetworkSentenceByHand
