# gate — 969d410cf038b623aca3f0a58ac41fe3a62eed69

RUN 52289514784  commit 969d410cf038  written 2026-12-28T12:03:12Z
If those numbers are not the run and the commit you are reading about, this file is stale.

## what this run measured

- unit tests: 472 tests, 65 failed, 0 skipped, 77 result files
- device tests: not measured — no device lane ran in this run
- static gates: 25 PASS, 0 FAIL, 2 not applicable

## red

- unit com.drbadr.myclinic.BackupEnvelopeTest.base64OfGzipIsUnwrapped
- unit com.drbadr.myclinic.BackupEnvelopeTest.anEmptyFileIsRefused
- unit com.drbadr.myclinic.BackupEnvelopeTest.base64OfPlainJsonIsUnwrapped
- unit com.drbadr.myclinic.BackupEnvelopeTest.rawGzipReadAsTextIsUnwrapped
- unit com.drbadr.myclinic.BackupEnvelopeTest.theScriptWrapperIsUnwrapped
- unit com.drbadr.myclinic.BackupEnvelopeTest.plainJsonIsPassedThrough
- unit com.drbadr.myclinic.BackupEnvelopeTest.junkIsRefusedWithAReason
- unit com.drbadr.myclinic.BackupEnvelopeTest.theEncodingWrapperIsUnwrapped
- unit com.drbadr.myclinic.FollowupAttendTest.attending closes the same follow-up and leaves its date alone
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
