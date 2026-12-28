# gate — 70d20509814b3ccdf62ab4c1d7eb73f13741a25c

RUN 52284158731  commit 70d20509814b  written 2026-12-28T11:29:07Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 468 tests, 64 failed, 0 skipped, 76 result files
- device tests: not measured — no device lane ran in this run
- static gates: 24 PASS, 1 FAIL, 2 not applicable

## red

- S21 no_fixed_colour_ignores_the_dark_palette — these keep their light-mode colour in the dark theme: app/src/main/java/com/drbadr/myclinic/ui/Shell.kt:637 0xFF5E605E; app/src/main/java/com/drbadr/myclinic/ui/Shell.kt:637 0xFF555756; app/src/main/java/com/drbadr/myclinic/ui/Shell.kt:638 0xFFE7E7E3; app/src/main/java/com/drbadr/myclinic/ui/Shell.k
- unit com.drbadr.myclinic.BackupEnvelopeTest.base64OfGzipIsUnwrapped
- unit com.drbadr.myclinic.BackupEnvelopeTest.anEmptyFileIsRefused
- unit com.drbadr.myclinic.BackupEnvelopeTest.base64OfPlainJsonIsUnwrapped
- unit com.drbadr.myclinic.BackupEnvelopeTest.rawGzipReadAsTextIsUnwrapped
- unit com.drbadr.myclinic.BackupEnvelopeTest.theScriptWrapperIsUnwrapped
- unit com.drbadr.myclinic.BackupEnvelopeTest.plainJsonIsPassedThrough
- unit com.drbadr.myclinic.BackupEnvelopeTest.junkIsRefusedWithAReason
- unit com.drbadr.myclinic.BackupEnvelopeTest.theEncodingWrapperIsUnwrapped
- unit com.drbadr.myclinic.LockFlowTest.unlockingKeepsTheRouteParameter
- unit com.drbadr.myclinic.LockFlowTest.unlockingLandsOnTheScreenTappedUnderTheLock
- unit com.drbadr.myclinic.LockFlowTest.unlockingWithNothingPendingStaysWhereItWas
- unit com.drbadr.myclinic.LockFlowTest.assigningAnAlreadyEnabledFaceSettingDoesNotDuplicateItsLog
- unit com.drbadr.myclinic.LockFlowTest.lockNowLocksAgainAndTakesTheNextRequest
- unit com.drbadr.myclinic.OfflineOverlayTest.aQueuedPaymentIsOnScreenWithItsRealStateAfterARestart
- unit com.drbadr.myclinic.OfflineOverlayTest.writeStateReadsTheOutbox
- unit com.drbadr.myclinic.OfflineOverlayTest.aFailedLoadStillShowsWhatIsQueued
- unit com.drbadr.myclinic.OutboxDurabilityTest.theQueueIsReadableFromAFreshPreferencesInstance
- unit com.drbadr.myclinic.OutboxDurabilityTest.aQueuedPaymentIsWrittenSynchronously
- unit com.drbadr.myclinic.OutboxDurabilityTest.aQueuedBookingStaysOnTheFastPath
- unit com.drbadr.myclinic.OutboxDurabilityTest.aQueuedPaymentDeleteIsWrittenSynchronously
- unit com.drbadr.myclinic.RouteMemoryTest.anotherAccountDoesNotInheritTheScreen
- unit com.drbadr.myclinic.RouteMemoryTest.anUnknownKeyOpensNothing
- unit com.drbadr.myclinic.RouteMemoryTest.aPatientFileReopensOnTheSamePatient
- unit com.drbadr.myclinic.RxDrugJourneyTest.adding_a_drug_lands_in_the_repository_and_shows_in_the_picker
- unit com.drbadr.myclinic.RxDrugJourneyTest.a_removed_line_does_not_come_back_when_the_prescription_is_saved_again
- unit com.drbadr.myclinic.RxDrugJourneyTest.the_drug_survives_closing_and_reopening_the_screen
- unit com.drbadr.myclinic.RxDrugJourneyTest.deleting_removes_it_from_the_repository_and_it_does_not_come_back
- unit com.drbadr.myclinic.RxDrugJourneyTest.adding_the_same_name_twice_keeps_one_drug
- unit com.drbadr.myclinic.RxFileTest.anEmptyPdfIsRefusedWithAReason
- unit com.drbadr.myclinic.RxFileTest.thePdfIsBuiltForTheWholePrescriptionAndIsA4
- unit com.drbadr.myclinic.RxFileTest.theFileNameIsThePatientNameAndNothingThatBreaksAPath
- unit com.drbadr.myclinic.RxFileTest.theFileIsWrittenToTheDiskAndTheScreenIsToldWhere
- unit com.drbadr.myclinic.RxPaperA4Test.thePaperFillsTheSheetLikeThePage
- unit com.drbadr.myclinic.RxPaperA4Test.theScreenPaperStaysTheLetterheadSize
- unit com.drbadr.myclinic.RxPaperA4Test.theSheetIsA4
- unit com.drbadr.myclinic.RxPrintAdapterTest.theSpoolersRequestIsWhatGetsWritten
- unit com.drbadr.myclinic.RxPrintAdapterTest.aBrokenRenderThrowsWithTheReasonInsteadOfWritingAnEmptyFile
- unit com.drbadr.myclinic.RxPrintAdapterTest.theRangesComeBackInTheShapeTheSpoolerSent
- unit com.drbadr.myclinic.RxPrintAdapterTest.ifTwoHundredDpiAlsoFailsTheReasonIsReportedAndNothingIsWritten
