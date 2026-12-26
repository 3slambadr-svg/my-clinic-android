
Fš
n
CrossFrontEndTestcom.drbadr.myclinic*missingAFutureFollowUpDoesNotMoveItEarlier2•ª¼Ù€°ş›:
ª¼ÙÀ„=§
À	java.lang.IllegalStateException: No compose hierarchies found in the app. Possible reasons include: (1) the Activity that calls setContent did not launch; (2) setContent was not called; (3) setContent was called before the ComposeTestRule ran. If setContent is called by the Activity, make sure the Activity is launched after the ComposeTestRule runs
at androidx.compose.ui.test.TestContext.getAllSemanticsNodes$ui_test_release(TestOwner.kt:87)
at androidx.compose.ui.test.SemanticsNodeInteraction.fetchSemanticsNodes$ui_test_release(SemanticsNodeInteraction.kt:63)
at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow(SemanticsNodeInteraction.kt:157)
at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow$default(SemanticsNodeInteraction.kt:150)
at androidx.compose.ui.test.SemanticsNodeInteraction.fetchSemanticsNode(SemanticsNodeInteraction.kt:84)
at androidx.compose.ui.test.ActionsKt.performTouchInput(Actions.kt:394)
at androidx.compose.ui.test.Actions_androidKt.performClickImpl(Actions.android.kt:20)
at androidx.compose.ui.test.ActionsKt.performClick(Actions.kt:54)
at com.drbadr.myclinic.CrossFrontEndTest.missingAFutureFollowUpDoesNotMoveItEarlier(CrossFrontEndTest.kt:198)
java.lang.IllegalStateExceptionÀ	java.lang.IllegalStateException: No compose hierarchies found in the app. Possible reasons include: (1) the Activity that calls setContent did not launch; (2) setContent was not called; (3) setContent was called before the ComposeTestRule ran. If setContent is called by the Activity, make sure the Activity is launched after the ComposeTestRule runs
at androidx.compose.ui.test.TestContext.getAllSemanticsNodes$ui_test_release(TestOwner.kt:87)
at androidx.compose.ui.test.SemanticsNodeInteraction.fetchSemanticsNodes$ui_test_release(SemanticsNodeInteraction.kt:63)
at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow(SemanticsNodeInteraction.kt:157)
at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow$default(SemanticsNodeInteraction.kt:150)
at androidx.compose.ui.test.SemanticsNodeInteraction.fetchSemanticsNode(SemanticsNodeInteraction.kt:84)
at androidx.compose.ui.test.ActionsKt.performTouchInput(Actions.kt:394)
at androidx.compose.ui.test.Actions_androidKt.performClickImpl(Actions.android.kt:20)
at androidx.compose.ui.test.ActionsKt.performClick(Actions.kt:54)
at com.drbadr.myclinic.CrossFrontEndTest.missingAFutureFollowUpDoesNotMoveItEarlier(CrossFrontEndTest.kt:198)
"ò

logcatandroidÜ
Ù/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.CrossFrontEndTest-missingAFutureFollowUpDoesNotMoveItEarlier.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÜ
u
CrossFrontEndTestcom.drbadr.myclinic0aFollowUpCreatedOnTheWebPageShowsThePatientsName2ª¼Ù€Ö$: ª¼ÙÀ™Í™Ü
Şjava.lang.AssertionError: Failed: assertExists.
Reason: Expected exactly '1' node but could not find any node that satisfies: (Text + EditableText contains 'Ø³Ø§Ø±Ø© Ù…Ù†ØµÙˆØ±' (ignoreCase: false))

at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow(SemanticsNodeInteraction.kt:178)
at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow$default(SemanticsNodeInteraction.kt:150)
at androidx.compose.ui.test.SemanticsNodeInteraction.assertExists(SemanticsNodeInteraction.kt:125)
at androidx.compose.ui.test.SemanticsNodeInteraction.assertExists$default(SemanticsNodeInteraction.kt:124)
at com.drbadr.myclinic.CrossFrontEndTest.aFollowUpCreatedOnTheWebPageShowsThePatientsName(CrossFrontEndTest.kt:224)
java.lang.AssertionErrorŞjava.lang.AssertionError: Failed: assertExists.
Reason: Expected exactly '1' node but could not find any node that satisfies: (Text + EditableText contains 'Ø³Ø§Ø±Ø© Ù…Ù†ØµÙˆØ±' (ignoreCase: false))

at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow(SemanticsNodeInteraction.kt:178)
at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow$default(SemanticsNodeInteraction.kt:150)
at androidx.compose.ui.test.SemanticsNodeInteraction.assertExists(SemanticsNodeInteraction.kt:125)
at androidx.compose.ui.test.SemanticsNodeInteraction.assertExists$default(SemanticsNodeInteraction.kt:124)
at com.drbadr.myclinic.CrossFrontEndTest.aFollowUpCreatedOnTheWebPageShowsThePatientsName(CrossFrontEndTest.kt:224)
"ø

logcatandroidâ
ß/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.CrossFrontEndTest-aFollowUpCreatedOnTheWebPageShowsThePatientsName.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoæ
r
CrossFrontEndTestcom.drbadr.myclinic-attendingAFollowUpPutsThePatientInTodaysQueue2 ª¼ÙÀÆ¯:¤ª¼Ù€áëì
æjava.lang.AssertionError: Â«Ø­Ø¶Ø±Â» on the web page puts the patient in today's queue (app.js:5055). In the app the queue stayed empty: bookings today = []
at org.junit.Assert.fail(Assert.java:89)
at org.junit.Assert.assertTrue(Assert.java:42)
at com.drbadr.myclinic.CrossFrontEndTest.attendingAFollowUpPutsThePatientInTodaysQueue(CrossFrontEndTest.kt:167)
java.lang.AssertionErroræjava.lang.AssertionError: Â«Ø­Ø¶Ø±Â» on the web page puts the patient in today's queue (app.js:5055). In the app the queue stayed empty: bookings today = []
at org.junit.Assert.fail(Assert.java:89)
at org.junit.Assert.assertTrue(Assert.java:42)
at com.drbadr.myclinic.CrossFrontEndTest.attendingAFollowUpPutsThePatientInTodaysQueue(CrossFrontEndTest.kt:167)
"õ

logcatandroidß
Ü/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.CrossFrontEndTest-attendingAFollowUpPutsThePatientInTodaysQueue.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÉ
[
CrossFrontEndTestcom.drbadr.myclinichomeShowsTodaysBooking2¤ª¼Ù€Éş=:¦ª¼ÙÀæèÂ"Ş

logcatandroidÈ
Å/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.CrossFrontEndTest-homeShowsTodaysBooking.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo±
h
CrossFrontEndTestcom.drbadr.myclinic"aCancelledBookingLeavesTodaysQueue2¦ª¼ÙÀ×Å:©ª¼Ù€Õ‚âÌ
–java.lang.AssertionError: Failed: assertExists.
Reason: Expected exactly '1' node but could not find any node that satisfies: ((Text + EditableText contains 'Ø­Ø¬ÙˆØ²Ø§Øª Ø§Ù„Ù†Ù‡Ø§Ø±Ø¯Ø©' (ignoreCase: false)) && (Text + EditableText contains '1' (ignoreCase: false)))

at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow(SemanticsNodeInteraction.kt:178)
at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow$default(SemanticsNodeInteraction.kt:150)
at androidx.compose.ui.test.SemanticsNodeInteraction.assertExists(SemanticsNodeInteraction.kt:125)
at androidx.compose.ui.test.SemanticsNodeInteraction.assertExists$default(SemanticsNodeInteraction.kt:124)
at com.drbadr.myclinic.CrossFrontEndTest.aCancelledBookingLeavesTodaysQueue(CrossFrontEndTest.kt:116)
java.lang.AssertionError–java.lang.AssertionError: Failed: assertExists.
Reason: Expected exactly '1' node but could not find any node that satisfies: ((Text + EditableText contains 'Ø­Ø¬ÙˆØ²Ø§Øª Ø§Ù„Ù†Ù‡Ø§Ø±Ø¯Ø©' (ignoreCase: false)) && (Text + EditableText contains '1' (ignoreCase: false)))

at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow(SemanticsNodeInteraction.kt:178)
at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow$default(SemanticsNodeInteraction.kt:150)
at androidx.compose.ui.test.SemanticsNodeInteraction.assertExists(SemanticsNodeInteraction.kt:125)
at androidx.compose.ui.test.SemanticsNodeInteraction.assertExists$default(SemanticsNodeInteraction.kt:124)
at com.drbadr.myclinic.CrossFrontEndTest.aCancelledBookingLeavesTodaysQueue(CrossFrontEndTest.kt:116)
"ê

logcatandroidÔ
Ñ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.CrossFrontEndTest-aCancelledBookingLeavesTodaysQueue.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÿ
v
CrossFrontEndTestcom.drbadr.myclinic1totalDebtTreatsALateOpenFollowUpAsStillInFollowUp2©ª¼ÙÀô­å:¬ª¼Ù€©`"ù

logcatandroidã
à/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.CrossFrontEndTest-totalDebtTreatsALateOpenFollowUpAsStillInFollowUp.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoà
w
LiveRefreshTestcom.drbadr.myclinic3aBookingDeletedOnAnotherClientStopsBeingOfferedHere2¬ª¼ÙÀÑê:Ëª¼ÙÀÛ¤Éİ
˜java.util.concurrent.TimeoutException: Timed out waiting for Task
at com.google.android.gms.tasks.Tasks.await(com.google.android.gms:play-services-tasks@@18.1.0:19)
at com.drbadr.myclinic.LiveRefreshTest.aBookingDeletedOnAnotherClientStopsBeingOfferedHere(LiveRefreshTest.kt:184)
%java.util.concurrent.TimeoutException˜java.util.concurrent.TimeoutException: Timed out waiting for Task
at com.google.android.gms.tasks.Tasks.await(com.google.android.gms:play-services-tasks@@18.1.0:19)
at com.drbadr.myclinic.LiveRefreshTest.aBookingDeletedOnAnotherClientStopsBeingOfferedHere(LiveRefreshTest.kt:184)
"ù

logcatandroidã
à/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.LiveRefreshTest-aBookingDeletedOnAnotherClientStopsBeingOfferedHere.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo
t
LiveRefreshTestcom.drbadr.myclinic0aPaymentTakenOnAnotherClientReachesTheOpenScreen2Ëª¼ÙÀäÊ:Íª¼ÙÀ¿ö›“
öjava.lang.IllegalStateException: Cannot call useEmulator() after instance has already been initialized.
at com.google.firebase.firestore.FirebaseFirestore.useEmulator(FirebaseFirestore.java:285)
at com.drbadr.myclinic.LiveRefreshTest.peer(LiveRefreshTest.kt:93)
at com.drbadr.myclinic.LiveRefreshTest.aPaymentTakenOnAnotherClientReachesTheOpenScreen(LiveRefreshTest.kt:110)
java.lang.IllegalStateExceptionöjava.lang.IllegalStateException: Cannot call useEmulator() after instance has already been initialized.
at com.google.firebase.firestore.FirebaseFirestore.useEmulator(FirebaseFirestore.java:285)
at com.drbadr.myclinic.LiveRefreshTest.peer(LiveRefreshTest.kt:93)
at com.drbadr.myclinic.LiveRefreshTest.aPaymentTakenOnAnotherClientReachesTheOpenScreen(LiveRefreshTest.kt:110)
"ö

logcatandroidà
İ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.LiveRefreshTest-aPaymentTakenOnAnotherClientReachesTheOpenScreen.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo 
†
PatientListPermissionTestcom.drbadr.myclinic9assistant_without_patients_cannot_browse_the_patient_list2Íª¼Ù€Âà©:Ïª¼Ù€µ·I"‰

logcatandroidó
ğ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PatientListPermissionTest-assistant_without_patients_cannot_browse_the_patient_list.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo¶
‘
PatientListPermissionTestcom.drbadr.myclinicDassistant_with_patients_but_no_accounts_sees_no_balances_in_the_list2Ïª¼Ù€¾±J:Ğª¼Ù€¾Ã¾"”

logcatandroidş
û/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PatientListPermissionTest-assistant_with_patients_but_no_accounts_sees_no_balances_in_the_list.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo„
y
PermissionMatrixTestcom.drbadr.myclinic0assistant_with_prescribe_opens_the_prescriptions2Ğª¼ÙÀ·³Ë:Òª¼Ù€íï»"û

logcatandroidå
â/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_with_prescribe_opens_the_prescriptions.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo‘

PermissionMatrixTestcom.drbadr.myclinic7assistant_cannot_record_a_payment_from_the_patient_file2Òª¼Ù€öé¼:Õª¼ÙÀî¢"‚

logcatandroidì
é/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_cannot_record_a_payment_from_the_patient_file.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoñ
o
PermissionMatrixTestcom.drbadr.myclinic'assistant_payments_tab_shows_no_amounts2Õª¼Ù€æ¿3:Öª¼ÙÀÏ©Ÿ"ò

logcatandroidÜ
Ù/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_payments_tab_shows_no_amounts.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÚ
d
PermissionMatrixTestcom.drbadr.myclinicdoctor_can_record_a_payment2Öª¼ÙÀØ£ :Ùª¼ÙÀ®ÂÄ"æ

logcatandroidĞ
Í/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-doctor_can_record_a_payment.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoŒ
}
PermissionMatrixTestcom.drbadr.myclinic4assistant_home_with_the_prices_toggle_shows_balances2Ùª¼ÙÀ·¼Å:Ûª¼Ù€òÕË"ÿ

logcatandroidé
æ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_home_with_the_prices_toggle_shows_balances.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoæ
j
PermissionMatrixTestcom.drbadr.myclinic!assistantWithTheGrantSeesExpenses2Ûª¼Ù€ûÏÌ:İª¼Ù€Ñåö"ì

logcatandroidÖ
Ó/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistantWithTheGrantSeesExpenses.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoâ
h
PermissionMatrixTestcom.drbadr.myclinicassistant_cannot_add_a_discount2İª¼ÙÀÑü‘:àª¼ÙÀ¨·ø"ê

logcatandroidÔ
Ñ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_cannot_add_a_discount.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoì
m
PermissionMatrixTestcom.drbadr.myclinic$assistant_visits_tab_shows_no_prices2àª¼ÙÀê„:áª¼Ù€•™"ï

logcatandroidÙ
Ö/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_visits_tab_shows_no_prices.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoø
s
PermissionMatrixTestcom.drbadr.myclinic*assistantWithoutTheGrantCannotOpenExpenses2áª¼Ù€Šš:ãª¼Ù€áô‘"õ

logcatandroidß
Ü/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistantWithoutTheGrantCannotOpenExpenses.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoæ
j
PermissionMatrixTestcom.drbadr.myclinic!doctor_home_shows_the_money_tiles2ãª¼ÙÀå±’:äª¼ÙÀ·¼Å"ì

logcatandroidÖ
Ó/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-doctor_home_shows_the_money_tiles.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoì
m
PermissionMatrixTestcom.drbadr.myclinic$assistant_home_shows_no_money_at_all2äª¼Ù€¼ùÅ:æª¼ÙÀşÕœ"ï

logcatandroidÙ
Ö/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_home_shows_no_money_at_all.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoå
i
PermissionMatrixTestcom.drbadr.myclinic!doctor_payments_tab_shows_amounts2æª¼Ù€ƒ“:èª¼Ù€²¶ "ì

logcatandroidÖ
Ó/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-doctor_payments_tab_shows_amounts.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÙ
c
PermissionMatrixTestcom.drbadr.myclinicassistant_cannot_edit_money2èª¼Ù€»°!:êª¼ÙÀÁÛ‚"æ

logcatandroidĞ
Í/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_cannot_edit_money.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoî
n
PermissionMatrixTestcom.drbadr.myclinic%assistant_patient_file_shows_no_money2êª¼Ù€»Ë:ìª¼Ù€Û„´"ğ

logcatandroidÚ
×/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_patient_file_shows_no_money.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoæ
j
PermissionMatrixTestcom.drbadr.myclinic!doctor_opens_reports_with_numbers2ìª¼ÙÀßÁ´:íª¼Ù€Ÿ¸Ğ"ì

logcatandroidÖ
Ó/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-doctor_opens_reports_with_numbers.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoİ
d
PermissionMatrixTestcom.drbadr.myclinicassistant_cannot_open_accounts2
îª¼ÙÀ„=:ïª¼Ù€ôP"é

logcatandroidÓ
Ğ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_cannot_open_accounts.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÜ
d
PermissionMatrixTestcom.drbadr.myclinicassistant_can_start_a_booking2ïª¼Ù€û´^:òª¼ÙÀ•ŒF"è

logcatandroidÒ
Ï/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_can_start_a_booking.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÜ
d
PermissionMatrixTestcom.drbadr.myclinicassistant_cannot_open_reports2òª¼ÙÀ†G:ôª¼Ù€ş¬"è

logcatandroidÒ
Ï/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_cannot_open_reports.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoè
j
PermissionMatrixTestcom.drbadr.myclinic#assistant_cannot_add_a_priced_visit2ôª¼ÙÀ‚ê:öª¼Ù€Œû)"î

logcatandroidØ
Õ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_cannot_add_a_priced_visit.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoï
n
PermissionMatrixTestcom.drbadr.myclinic&assistant_without_prescribe_is_refused2öª¼ÙÀ¸*:÷ª¼ÙÀÊ"ñ

logcatandroidÛ
Ø/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_without_prescribe_is_refused.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoó
p
PermissionMatrixTestcom.drbadr.myclinic(assistant_patient_file_shows_the_patient2÷ª¼Ù€ôŸÄ:ùª¼Ù€Ÿb"ó

logcatandroidİ
Ú/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_patient_file_shows_the_patient.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÿ
v
PermissionMatrixTestcom.drbadr.myclinic.assistant_home_still_shows_the_non_money_tiles2ùª¼ÙÀ¼õr:úª¼ÙÀŞœø"ù

logcatandroidã
à/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.PermissionMatrixTest-assistant_home_still_shows_the_non_money_tiles.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoU
n
QueuedPaymentRestartTestcom.drbadr.myclinic!a_seedPhasePutsAPaymentInTheQueue2úª¼Ù€ÄÎ:üª¼ÙÀ‰š–­N
€'org.junit.AssumptionViolatedException: Ù…Ø´ Ù…Ø±Ø­Ù„Ø© seed â€” Ø§Ù„Ù„Ø§Ù†Ø© Ù„Ø§Ø²Ù… ØªØ´ØºÙ‘Ù„Ù‡Ø§ Ø¨Ù€ -e phase seed
at org.junit.Assume.assumeTrue(Assume.java:68)
at com.drbadr.myclinic.QueuedPaymentRestartTest.a_seedPhasePutsAPaymentInTheQueue(QueuedPaymentRestartTest.kt:146)
at java.lang.reflect.Method.invoke(Native Method)
at org.junit.runners.model.FrameworkMethod$1.runReflectiveCall(FrameworkMethod.java:59)
at org.junit.internal.runners.model.ReflectiveCallable.run(ReflectiveCallable.java:12)
at org.junit.runners.model.FrameworkMethod.invokeExplosively(FrameworkMethod.java:56)
at org.junit.internal.runners.statements.InvokeMethod.evaluate(InvokeMethod.java:17)
at org.junit.rules.ExternalResource$1.evaluate(ExternalResource.java:54)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:272)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:271)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.withDisposableContent(ComposeUiTest.android.kt:505)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1$1.invoke(ComposeUiTest.android.kt:333)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withComposeIdlingResource(ComposeUiTest.android.kt:385)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withComposeIdlingResource(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1.invoke(ComposeUiTest.android.kt:332)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withWindowRecomposer(ComposeUiTest.android.kt:359)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withWindowRecomposer(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1.invoke(ComposeUiTest.android.kt:331)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withTestCoroutines(ComposeUiTest.android.kt:372)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withTestCoroutines(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1.invoke(ComposeUiTest.android.kt:330)
at androidx.compose.ui.test.EspressoLink.withStrategy(EspressoLink.android.kt:66)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1.invoke(ComposeUiTest.android.kt:329)
at androidx.compose.ui.test.IdlingResourceRegistry.withRegistry(IdlingResourceRegistry.jvm.kt:155)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1.invoke(ComposeUiTest.android.kt:328)
at androidx.compose.ui.test.ComposeRootRegistry.withRegistry(ComposeRootRegistry.android.kt:146)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.runTest(ComposeUiTest.android.kt:327)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1.evaluate(AndroidComposeTestRule.android.kt:271)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.BlockJUnit4ClassRunner$1.evaluate(BlockJUnit4ClassRunner.java:100)
at org.junit.runners.ParentRunner.runLeaf(ParentRunner.java:366)
at org.junit.runners.BlockJUnit4ClassRunner.runChild(BlockJUnit4ClassRunner.java:103)
at org.junit.runners.BlockJUnit4ClassRunner.runChild(BlockJUnit4ClassRunner.java:63)
at org.junit.runners.ParentRunner$4.run(ParentRunner.java:331)
at org.junit.runners.ParentRunner$1.schedule(ParentRunner.java:79)
at org.junit.runners.ParentRunner.runChildren(ParentRunner.java:329)
at org.junit.runners.ParentRunner.access$100(ParentRunner.java:66)
at org.junit.runners.ParentRunner$2.evaluate(ParentRunner.java:293)
at org.junit.internal.runners.statements.RunBefores.evaluate(RunBefores.java:26)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.ParentRunner.run(ParentRunner.java:413)
at androidx.test.ext.junit.runners.AndroidJUnit4.run(AndroidJUnit4.java:162)
at org.junit.runners.Suite.runChild(Suite.java:128)
at org.junit.runners.Suite.runChild(Suite.java:27)
at org.junit.runners.ParentRunner$4.run(ParentRunner.java:331)
at org.junit.runners.ParentRunner$1.schedule(ParentRunner.java:79)
at org.junit.runners.ParentRunner.runChildren(ParentRunner.java:329)
at org.junit.runners.ParentRunner.access$100(ParentRunner.java:66)
at org.junit.runners.ParentRunner$2.evaluate(ParentRunner.java:293)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.ParentRunner.run(ParentRunner.java:413)
at org.junit.runner.JUnitCore.run(JUnitCore.java:137)
at org.junit.runner.JUnitCore.run(JUnitCore.java:115)
at androidx.test.internal.runner.TestExecutor.execute(TestExecutor.java:67)
at androidx.test.internal.runner.TestExecutor.execute(TestExecutor.java:58)
at androidx.test.runner.AndroidJUnitRunner.onStart(AndroidJUnitRunner.java:446)
at android.app.Instrumentation$InstrumentationThread.run(Instrumentation.java:2402)
%org.junit.AssumptionViolatedException€'org.junit.AssumptionViolatedException: Ù…Ø´ Ù…Ø±Ø­Ù„Ø© seed â€” Ø§Ù„Ù„Ø§Ù†Ø© Ù„Ø§Ø²Ù… ØªØ´ØºÙ‘Ù„Ù‡Ø§ Ø¨Ù€ -e phase seed
at org.junit.Assume.assumeTrue(Assume.java:68)
at com.drbadr.myclinic.QueuedPaymentRestartTest.a_seedPhasePutsAPaymentInTheQueue(QueuedPaymentRestartTest.kt:146)
at java.lang.reflect.Method.invoke(Native Method)
at org.junit.runners.model.FrameworkMethod$1.runReflectiveCall(FrameworkMethod.java:59)
at org.junit.internal.runners.model.ReflectiveCallable.run(ReflectiveCallable.java:12)
at org.junit.runners.model.FrameworkMethod.invokeExplosively(FrameworkMethod.java:56)
at org.junit.internal.runners.statements.InvokeMethod.evaluate(InvokeMethod.java:17)
at org.junit.rules.ExternalResource$1.evaluate(ExternalResource.java:54)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:272)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:271)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.withDisposableContent(ComposeUiTest.android.kt:505)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1$1.invoke(ComposeUiTest.android.kt:333)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withComposeIdlingResource(ComposeUiTest.android.kt:385)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withComposeIdlingResource(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1.invoke(ComposeUiTest.android.kt:332)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withWindowRecomposer(ComposeUiTest.android.kt:359)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withWindowRecomposer(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1.invoke(ComposeUiTest.android.kt:331)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withTestCoroutines(ComposeUiTest.android.kt:372)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withTestCoroutines(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1.invoke(ComposeUiTest.android.kt:330)
at androidx.compose.ui.test.EspressoLink.withStrategy(EspressoLink.android.kt:66)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1.invoke(ComposeUiTest.android.kt:329)
at androidx.compose.ui.test.IdlingResourceRegistry.withRegistry(IdlingResourceRegistry.jvm.kt:155)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1.invoke(ComposeUiTest.android.kt:328)
at androidx.compose.ui.test.ComposeRootRegistry.withRegistry(ComposeRootRegistry.android.kt:146)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.runTest(ComposeUiTest.android.kt:327)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1.evaluate(AndroidComposeTestRule.android.kt:271)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.BlockJUnit4ClassRunner$1.evaluate(BlockJUnit4ClassRunner.java:100)
at org.junit.runners.ParentRunner.runLeaf(ParentRunner.java:366)
at org.junit.runners.BlockJUnit4ClassRunner.runChild(BlockJUnit4ClassRunner.java:103)
at org.junit.runners.BlockJUnit4ClassRunner.runChild(BlockJUnit4ClassRunner.java:63)
at org.junit.runners.ParentRunner$4.run(ParentRunner.java:331)
at org.junit.runners.ParentRunner$1.schedule(ParentRunner.java:79)
at org.junit.runners.ParentRunner.runChildren(ParentRunner.java:329)
at org.junit.runners.ParentRunner.access$100(ParentRunner.java:66)
at org.junit.runners.ParentRunner$2.evaluate(ParentRunner.java:293)
at org.junit.internal.runners.statements.RunBefores.evaluate(RunBefores.java:26)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.ParentRunner.run(ParentRunner.java:413)
at androidx.test.ext.junit.runners.AndroidJUnit4.run(AndroidJUnit4.java:162)
at org.junit.runners.Suite.runChild(Suite.java:128)
at org.junit.runners.Suite.runChild(Suite.java:27)
at org.junit.runners.ParentRunner$4.run(ParentRunner.java:331)
at org.junit.runners.ParentRunner$1.schedule(ParentRunner.java:79)
at org.junit.runners.ParentRunner.runChildren(ParentRunner.java:329)
at org.junit.runners.ParentRunner.access$100(ParentRunner.java:66)
at org.junit.runners.ParentRunner$2.evaluate(ParentRunner.java:293)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.ParentRunner.run(ParentRunner.java:413)
at org.junit.runner.JUnitCore.run(JUnitCore.java:137)
at org.junit.runner.JUnitCore.run(JUnitCore.java:115)
at androidx.test.internal.runner.TestExecutor.execute(TestExecutor.java:67)
at androidx.test.internal.runner.TestExecutor.execute(TestExecutor.java:58)
at androidx.test.runner.AndroidJUnitRunner.onStart(AndroidJUnitRunner.java:446)
at android.app.Instrumentation$InstrumentationThread.run(Instrumentation.java:2402)
"ğ

logcatandroidÚ
×/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.QueuedPaymentRestartTest-a_seedPhasePutsAPaymentInTheQueue.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo¶U
t
QueuedPaymentRestartTestcom.drbadr.myclinic'b_readPhaseShowsTheRowAfterARealRestart2üª¼ÙÀÈğœ:ıª¼Ù€õÍú¹N
†'org.junit.AssumptionViolatedException: Ù…Ø´ Ù…Ø±Ø­Ù„Ø© read â€” Ø§Ù„Ù„Ø§Ù†Ø© Ù„Ø§Ø²Ù… ØªØ´ØºÙ‘Ù„Ù‡Ø§ Ø¨Ù€ -e phase read
at org.junit.Assume.assumeTrue(Assume.java:68)
at com.drbadr.myclinic.QueuedPaymentRestartTest.b_readPhaseShowsTheRowAfterARealRestart(QueuedPaymentRestartTest.kt:159)
at java.lang.reflect.Method.invoke(Native Method)
at org.junit.runners.model.FrameworkMethod$1.runReflectiveCall(FrameworkMethod.java:59)
at org.junit.internal.runners.model.ReflectiveCallable.run(ReflectiveCallable.java:12)
at org.junit.runners.model.FrameworkMethod.invokeExplosively(FrameworkMethod.java:56)
at org.junit.internal.runners.statements.InvokeMethod.evaluate(InvokeMethod.java:17)
at org.junit.rules.ExternalResource$1.evaluate(ExternalResource.java:54)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:272)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:271)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.withDisposableContent(ComposeUiTest.android.kt:505)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1$1.invoke(ComposeUiTest.android.kt:333)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withComposeIdlingResource(ComposeUiTest.android.kt:385)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withComposeIdlingResource(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1.invoke(ComposeUiTest.android.kt:332)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withWindowRecomposer(ComposeUiTest.android.kt:359)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withWindowRecomposer(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1.invoke(ComposeUiTest.android.kt:331)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withTestCoroutines(ComposeUiTest.android.kt:372)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withTestCoroutines(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1.invoke(ComposeUiTest.android.kt:330)
at androidx.compose.ui.test.EspressoLink.withStrategy(EspressoLink.android.kt:66)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1.invoke(ComposeUiTest.android.kt:329)
at androidx.compose.ui.test.IdlingResourceRegistry.withRegistry(IdlingResourceRegistry.jvm.kt:155)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1.invoke(ComposeUiTest.android.kt:328)
at androidx.compose.ui.test.ComposeRootRegistry.withRegistry(ComposeRootRegistry.android.kt:146)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.runTest(ComposeUiTest.android.kt:327)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1.evaluate(AndroidComposeTestRule.android.kt:271)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.BlockJUnit4ClassRunner$1.evaluate(BlockJUnit4ClassRunner.java:100)
at org.junit.runners.ParentRunner.runLeaf(ParentRunner.java:366)
at org.junit.runners.BlockJUnit4ClassRunner.runChild(BlockJUnit4ClassRunner.java:103)
at org.junit.runners.BlockJUnit4ClassRunner.runChild(BlockJUnit4ClassRunner.java:63)
at org.junit.runners.ParentRunner$4.run(ParentRunner.java:331)
at org.junit.runners.ParentRunner$1.schedule(ParentRunner.java:79)
at org.junit.runners.ParentRunner.runChildren(ParentRunner.java:329)
at org.junit.runners.ParentRunner.access$100(ParentRunner.java:66)
at org.junit.runners.ParentRunner$2.evaluate(ParentRunner.java:293)
at org.junit.internal.runners.statements.RunBefores.evaluate(RunBefores.java:26)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.ParentRunner.run(ParentRunner.java:413)
at androidx.test.ext.junit.runners.AndroidJUnit4.run(AndroidJUnit4.java:162)
at org.junit.runners.Suite.runChild(Suite.java:128)
at org.junit.runners.Suite.runChild(Suite.java:27)
at org.junit.runners.ParentRunner$4.run(ParentRunner.java:331)
at org.junit.runners.ParentRunner$1.schedule(ParentRunner.java:79)
at org.junit.runners.ParentRunner.runChildren(ParentRunner.java:329)
at org.junit.runners.ParentRunner.access$100(ParentRunner.java:66)
at org.junit.runners.ParentRunner$2.evaluate(ParentRunner.java:293)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.ParentRunner.run(ParentRunner.java:413)
at org.junit.runner.JUnitCore.run(JUnitCore.java:137)
at org.junit.runner.JUnitCore.run(JUnitCore.java:115)
at androidx.test.internal.runner.TestExecutor.execute(TestExecutor.java:67)
at androidx.test.internal.runner.TestExecutor.execute(TestExecutor.java:58)
at androidx.test.runner.AndroidJUnitRunner.onStart(AndroidJUnitRunner.java:446)
at android.app.Instrumentation$InstrumentationThread.run(Instrumentation.java:2402)
%org.junit.AssumptionViolatedException†'org.junit.AssumptionViolatedException: Ù…Ø´ Ù…Ø±Ø­Ù„Ø© read â€” Ø§Ù„Ù„Ø§Ù†Ø© Ù„Ø§Ø²Ù… ØªØ´ØºÙ‘Ù„Ù‡Ø§ Ø¨Ù€ -e phase read
at org.junit.Assume.assumeTrue(Assume.java:68)
at com.drbadr.myclinic.QueuedPaymentRestartTest.b_readPhaseShowsTheRowAfterARealRestart(QueuedPaymentRestartTest.kt:159)
at java.lang.reflect.Method.invoke(Native Method)
at org.junit.runners.model.FrameworkMethod$1.runReflectiveCall(FrameworkMethod.java:59)
at org.junit.internal.runners.model.ReflectiveCallable.run(ReflectiveCallable.java:12)
at org.junit.runners.model.FrameworkMethod.invokeExplosively(FrameworkMethod.java:56)
at org.junit.internal.runners.statements.InvokeMethod.evaluate(InvokeMethod.java:17)
at org.junit.rules.ExternalResource$1.evaluate(ExternalResource.java:54)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:272)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:271)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.withDisposableContent(ComposeUiTest.android.kt:505)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1$1.invoke(ComposeUiTest.android.kt:333)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withComposeIdlingResource(ComposeUiTest.android.kt:385)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withComposeIdlingResource(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1.invoke(ComposeUiTest.android.kt:332)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withWindowRecomposer(ComposeUiTest.android.kt:359)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withWindowRecomposer(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1.invoke(ComposeUiTest.android.kt:331)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withTestCoroutines(ComposeUiTest.android.kt:372)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withTestCoroutines(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1.invoke(ComposeUiTest.android.kt:330)
at androidx.compose.ui.test.EspressoLink.withStrategy(EspressoLink.android.kt:66)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1.invoke(ComposeUiTest.android.kt:329)
at androidx.compose.ui.test.IdlingResourceRegistry.withRegistry(IdlingResourceRegistry.jvm.kt:155)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1.invoke(ComposeUiTest.android.kt:328)
at androidx.compose.ui.test.ComposeRootRegistry.withRegistry(ComposeRootRegistry.android.kt:146)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.runTest(ComposeUiTest.android.kt:327)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1.evaluate(AndroidComposeTestRule.android.kt:271)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.BlockJUnit4ClassRunner$1.evaluate(BlockJUnit4ClassRunner.java:100)
at org.junit.runners.ParentRunner.runLeaf(ParentRunner.java:366)
at org.junit.runners.BlockJUnit4ClassRunner.runChild(BlockJUnit4ClassRunner.java:103)
at org.junit.runners.BlockJUnit4ClassRunner.runChild(BlockJUnit4ClassRunner.java:63)
at org.junit.runners.ParentRunner$4.run(ParentRunner.java:331)
at org.junit.runners.ParentRunner$1.schedule(ParentRunner.java:79)
at org.junit.runners.ParentRunner.runChildren(ParentRunner.java:329)
at org.junit.runners.ParentRunner.access$100(ParentRunner.java:66)
at org.junit.runners.ParentRunner$2.evaluate(ParentRunner.java:293)
at org.junit.internal.runners.statements.RunBefores.evaluate(RunBefores.java:26)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.ParentRunner.run(ParentRunner.java:413)
at androidx.test.ext.junit.runners.AndroidJUnit4.run(AndroidJUnit4.java:162)
at org.junit.runners.Suite.runChild(Suite.java:128)
at org.junit.runners.Suite.runChild(Suite.java:27)
at org.junit.runners.ParentRunner$4.run(ParentRunner.java:331)
at org.junit.runners.ParentRunner$1.schedule(ParentRunner.java:79)
at org.junit.runners.ParentRunner.runChildren(ParentRunner.java:329)
at org.junit.runners.ParentRunner.access$100(ParentRunner.java:66)
at org.junit.runners.ParentRunner$2.evaluate(ParentRunner.java:293)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.ParentRunner.run(ParentRunner.java:413)
at org.junit.runner.JUnitCore.run(JUnitCore.java:137)
at org.junit.runner.JUnitCore.run(JUnitCore.java:115)
at androidx.test.internal.runner.TestExecutor.execute(TestExecutor.java:67)
at androidx.test.internal.runner.TestExecutor.execute(TestExecutor.java:58)
at androidx.test.runner.AndroidJUnitRunner.onStart(AndroidJUnitRunner.java:446)
at android.app.Instrumentation$InstrumentationThread.run(Instrumentation.java:2402)
"ö

logcatandroidà
İ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.QueuedPaymentRestartTest-b_readPhaseShowsTheRowAfterARealRestart.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÉU
x
QueuedPaymentRestartTestcom.drbadr.myclinic,c_readPhaseWithoutTheQueueShowsNothingQueued2ıª¼ÙÀ› Œ:ÿª¼ÙÀíı\ÃN
‹'org.junit.AssumptionViolatedException: Ù…Ø´ Ù…Ø±Ø­Ù„Ø© read â€” Ø§Ù„Ù„Ø§Ù†Ø© Ù„Ø§Ø²Ù… ØªØ´ØºÙ‘Ù„Ù‡Ø§ Ø¨Ù€ -e phase read
at org.junit.Assume.assumeTrue(Assume.java:68)
at com.drbadr.myclinic.QueuedPaymentRestartTest.c_readPhaseWithoutTheQueueShowsNothingQueued(QueuedPaymentRestartTest.kt:191)
at java.lang.reflect.Method.invoke(Native Method)
at org.junit.runners.model.FrameworkMethod$1.runReflectiveCall(FrameworkMethod.java:59)
at org.junit.internal.runners.model.ReflectiveCallable.run(ReflectiveCallable.java:12)
at org.junit.runners.model.FrameworkMethod.invokeExplosively(FrameworkMethod.java:56)
at org.junit.internal.runners.statements.InvokeMethod.evaluate(InvokeMethod.java:17)
at org.junit.rules.ExternalResource$1.evaluate(ExternalResource.java:54)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:272)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:271)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.withDisposableContent(ComposeUiTest.android.kt:505)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1$1.invoke(ComposeUiTest.android.kt:333)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withComposeIdlingResource(ComposeUiTest.android.kt:385)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withComposeIdlingResource(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1.invoke(ComposeUiTest.android.kt:332)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withWindowRecomposer(ComposeUiTest.android.kt:359)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withWindowRecomposer(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1.invoke(ComposeUiTest.android.kt:331)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withTestCoroutines(ComposeUiTest.android.kt:372)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withTestCoroutines(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1.invoke(ComposeUiTest.android.kt:330)
at androidx.compose.ui.test.EspressoLink.withStrategy(EspressoLink.android.kt:66)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1.invoke(ComposeUiTest.android.kt:329)
at androidx.compose.ui.test.IdlingResourceRegistry.withRegistry(IdlingResourceRegistry.jvm.kt:155)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1.invoke(ComposeUiTest.android.kt:328)
at androidx.compose.ui.test.ComposeRootRegistry.withRegistry(ComposeRootRegistry.android.kt:146)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.runTest(ComposeUiTest.android.kt:327)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1.evaluate(AndroidComposeTestRule.android.kt:271)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.BlockJUnit4ClassRunner$1.evaluate(BlockJUnit4ClassRunner.java:100)
at org.junit.runners.ParentRunner.runLeaf(ParentRunner.java:366)
at org.junit.runners.BlockJUnit4ClassRunner.runChild(BlockJUnit4ClassRunner.java:103)
at org.junit.runners.BlockJUnit4ClassRunner.runChild(BlockJUnit4ClassRunner.java:63)
at org.junit.runners.ParentRunner$4.run(ParentRunner.java:331)
at org.junit.runners.ParentRunner$1.schedule(ParentRunner.java:79)
at org.junit.runners.ParentRunner.runChildren(ParentRunner.java:329)
at org.junit.runners.ParentRunner.access$100(ParentRunner.java:66)
at org.junit.runners.ParentRunner$2.evaluate(ParentRunner.java:293)
at org.junit.internal.runners.statements.RunBefores.evaluate(RunBefores.java:26)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.ParentRunner.run(ParentRunner.java:413)
at androidx.test.ext.junit.runners.AndroidJUnit4.run(AndroidJUnit4.java:162)
at org.junit.runners.Suite.runChild(Suite.java:128)
at org.junit.runners.Suite.runChild(Suite.java:27)
at org.junit.runners.ParentRunner$4.run(ParentRunner.java:331)
at org.junit.runners.ParentRunner$1.schedule(ParentRunner.java:79)
at org.junit.runners.ParentRunner.runChildren(ParentRunner.java:329)
at org.junit.runners.ParentRunner.access$100(ParentRunner.java:66)
at org.junit.runners.ParentRunner$2.evaluate(ParentRunner.java:293)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.ParentRunner.run(ParentRunner.java:413)
at org.junit.runner.JUnitCore.run(JUnitCore.java:137)
at org.junit.runner.JUnitCore.run(JUnitCore.java:115)
at androidx.test.internal.runner.TestExecutor.execute(TestExecutor.java:67)
at androidx.test.internal.runner.TestExecutor.execute(TestExecutor.java:58)
at androidx.test.runner.AndroidJUnitRunner.onStart(AndroidJUnitRunner.java:446)
at android.app.Instrumentation$InstrumentationThread.run(Instrumentation.java:2402)
%org.junit.AssumptionViolatedException‹'org.junit.AssumptionViolatedException: Ù…Ø´ Ù…Ø±Ø­Ù„Ø© read â€” Ø§Ù„Ù„Ø§Ù†Ø© Ù„Ø§Ø²Ù… ØªØ´ØºÙ‘Ù„Ù‡Ø§ Ø¨Ù€ -e phase read
at org.junit.Assume.assumeTrue(Assume.java:68)
at com.drbadr.myclinic.QueuedPaymentRestartTest.c_readPhaseWithoutTheQueueShowsNothingQueued(QueuedPaymentRestartTest.kt:191)
at java.lang.reflect.Method.invoke(Native Method)
at org.junit.runners.model.FrameworkMethod$1.runReflectiveCall(FrameworkMethod.java:59)
at org.junit.internal.runners.model.ReflectiveCallable.run(ReflectiveCallable.java:12)
at org.junit.runners.model.FrameworkMethod.invokeExplosively(FrameworkMethod.java:56)
at org.junit.internal.runners.statements.InvokeMethod.evaluate(InvokeMethod.java:17)
at org.junit.rules.ExternalResource$1.evaluate(ExternalResource.java:54)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:272)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:271)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.withDisposableContent(ComposeUiTest.android.kt:505)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1$1.invoke(ComposeUiTest.android.kt:333)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withComposeIdlingResource(ComposeUiTest.android.kt:385)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withComposeIdlingResource(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1.invoke(ComposeUiTest.android.kt:332)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withWindowRecomposer(ComposeUiTest.android.kt:359)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withWindowRecomposer(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1.invoke(ComposeUiTest.android.kt:331)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withTestCoroutines(ComposeUiTest.android.kt:372)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withTestCoroutines(ComposeUiTest.android.kt:219)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1.invoke(ComposeUiTest.android.kt:330)
at androidx.compose.ui.test.EspressoLink.withStrategy(EspressoLink.android.kt:66)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1.invoke(ComposeUiTest.android.kt:329)
at androidx.compose.ui.test.IdlingResourceRegistry.withRegistry(IdlingResourceRegistry.jvm.kt:155)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1.invoke(ComposeUiTest.android.kt:328)
at androidx.compose.ui.test.ComposeRootRegistry.withRegistry(ComposeRootRegistry.android.kt:146)
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.runTest(ComposeUiTest.android.kt:327)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1.evaluate(AndroidComposeTestRule.android.kt:271)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.BlockJUnit4ClassRunner$1.evaluate(BlockJUnit4ClassRunner.java:100)
at org.junit.runners.ParentRunner.runLeaf(ParentRunner.java:366)
at org.junit.runners.BlockJUnit4ClassRunner.runChild(BlockJUnit4ClassRunner.java:103)
at org.junit.runners.BlockJUnit4ClassRunner.runChild(BlockJUnit4ClassRunner.java:63)
at org.junit.runners.ParentRunner$4.run(ParentRunner.java:331)
at org.junit.runners.ParentRunner$1.schedule(ParentRunner.java:79)
at org.junit.runners.ParentRunner.runChildren(ParentRunner.java:329)
at org.junit.runners.ParentRunner.access$100(ParentRunner.java:66)
at org.junit.runners.ParentRunner$2.evaluate(ParentRunner.java:293)
at org.junit.internal.runners.statements.RunBefores.evaluate(RunBefores.java:26)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.ParentRunner.run(ParentRunner.java:413)
at androidx.test.ext.junit.runners.AndroidJUnit4.run(AndroidJUnit4.java:162)
at org.junit.runners.Suite.runChild(Suite.java:128)
at org.junit.runners.Suite.runChild(Suite.java:27)
at org.junit.runners.ParentRunner$4.run(ParentRunner.java:331)
at org.junit.runners.ParentRunner$1.schedule(ParentRunner.java:79)
at org.junit.runners.ParentRunner.runChildren(ParentRunner.java:329)
at org.junit.runners.ParentRunner.access$100(ParentRunner.java:66)
at org.junit.runners.ParentRunner$2.evaluate(ParentRunner.java:293)
at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
at org.junit.runners.ParentRunner.run(ParentRunner.java:413)
at org.junit.runner.JUnitCore.run(JUnitCore.java:137)
at org.junit.runner.JUnitCore.run(JUnitCore.java:115)
at androidx.test.internal.runner.TestExecutor.execute(TestExecutor.java:67)
at androidx.test.internal.runner.TestExecutor.execute(TestExecutor.java:58)
at androidx.test.runner.AndroidJUnitRunner.onStart(AndroidJUnitRunner.java:446)
at android.app.Instrumentation$InstrumentationThread.run(Instrumentation.java:2402)
"û

logcatandroidå
â/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.QueuedPaymentRestartTest-c_readPhaseWithoutTheQueueShowsNothingQueued.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÉ
[
	SmokeTestcom.drbadr.myclinictheAppOpensAndShowsTheFirstTab2ÿª¼ÙÀÿñ^:«¼ÙÀ·¼Å"Ş

logcatandroidÈ
Å/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.SmokeTest-theAppOpensAndShowsTheFirstTab.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoü
u
BidiAndFormatTestcom.drbadr.myclinic.layout(sevenDigitMoneyKeepsItsCurrencyOnTheLeft2«¼ÙÀÀ¶Æ:Ÿ«¼ÙÀ£õĞ"÷

logcatandroidá
Ş/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.BidiAndFormatTest-sevenDigitMoneyKeepsItsCurrencyOnTheLeft.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo¢
‡
BidiAndFormatTestcom.drbadr.myclinic.layout;theBookingDialogShowsTheDateAsNumbersAndTheTimeAsTwelveHour2 «¼Ù€’ô:£«¼ÙÀ‹ÿü"Š

logcatandroidô
ñ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.BidiAndFormatTest-theBookingDialogShowsTheDateAsNumbersAndTheTimeAsTwelveHour.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoè
k
BidiAndFormatTestcom.drbadr.myclinic.layouttheFiveTabsStartAtTheRightEdge2£«¼Ù€…ï‰:¦«¼ÙÀˆõÙ"í

logcatandroid×
Ô/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.BidiAndFormatTest-theFiveTabsStartAtTheRightEdge.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoú
t
BottomBarInsetTestcom.drbadr.myclinic.layout&errorLogLastRowIsNotUnderTheBarAtFont22¦«¼ÙÀ‘ïÚ:ì«¼ÙÀ¸Ï"ö

logcatandroidà
İ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.BottomBarInsetTest-errorLogLastRowIsNotUnderTheBarAtFont2.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo„
y
BottomBarInsetTestcom.drbadr.myclinic.layout+notificationsLastRowIsNotUnderTheBarAtFont22ì«¼Ù€Æ†:±¬¼Ù€®¢¯"û

logcatandroidå
â/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.BottomBarInsetTest-notificationsLastRowIsNotUnderTheBarAtFont2.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoú
t
BottomBarInsetTestcom.drbadr.myclinic.layout&settingsLastRowIsNotUnderTheBarAtFont12±¬¼Ù€·œ°:õ¬¼ÙÀ»Ù°"ö

logcatandroidà
İ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.BottomBarInsetTest-settingsLastRowIsNotUnderTheBarAtFont1.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoù
s
BottomBarInsetTestcom.drbadr.myclinic.layout&settingsLastRowIsNotUnderTheBarAtFont22õ¬¼ÙÀÄÓ±:»­¼Ù€™›"ö

logcatandroidà
İ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.BottomBarInsetTest-settingsLastRowIsNotUnderTheBarAtFont2.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÛ
d
DrawerReachTestcom.drbadr.myclinic.layoutdrawerAt640dpAndFontScale22»­¼Ù€¢•:À­¼ÙÀ÷«"ç

logcatandroidÑ
Î/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.DrawerReachTest-drawerAt640dpAndFontScale2.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoŞ
f
DrawerReachTestcom.drbadr.myclinic.layoutdrawerAt640dpAndFontScale132À­¼Ù€ˆç¸:Æ­¼ÙÀÀ­Ì"è

logcatandroidÒ
Ï/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.DrawerReachTest-drawerAt640dpAndFontScale13.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoû
t
ExtremeDataLayoutTestcom.drbadr.myclinic.layout$queueRowHoldsTheLongNameAtNormalSize2Æ­¼ÙÀª“å:×­¼Ù€€‰z"÷

logcatandroidá
Ş/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.ExtremeDataLayoutTest-queueRowHoldsTheLongNameAtNormalSize.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoú
s
ExtremeDataLayoutTestcom.drbadr.myclinic.layout$queueRowHoldsTheLongNameAtFontScale22×­¼Ù€‰ƒ{:è­¼ÙÀŸ´}"÷

logcatandroidá
Ş/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.ExtremeDataLayoutTest-queueRowHoldsTheLongNameAtFontScale2.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÁ
„
ExtremeDataLayoutTestcom.drbadr.myclinic.layout4patientsRowKeepsTheNameAndTheAmountApartAtBothScales2è­¼ÙÀÃœ:Œ®¼ÙÀ„Æz¢
Ájava.lang.AssertionError: patients row
patients row at font 1.0: the amount 60,361..204,399px runs into the name column 0,0..0,0px
patients row at font 2.0: name=false amount=true â€” one of the two is missing, so the row cannot be judged
at com.drbadr.myclinic.layout.LayoutTestBase.finish(LayoutTestBase.kt:104)
at com.drbadr.myclinic.layout.ExtremeDataLayoutTest.patientsRowKeepsTheNameAndTheAmountApartAtBothScales(ExtremeDataLayoutTest.kt:136)
java.lang.AssertionErrorÁjava.lang.AssertionError: patients row
patients row at font 1.0: the amount 60,361..204,399px runs into the name column 0,0..0,0px
patients row at font 2.0: name=false amount=true â€” one of the two is missing, so the row cannot be judged
at com.drbadr.myclinic.layout.LayoutTestBase.finish(LayoutTestBase.kt:104)
at com.drbadr.myclinic.layout.ExtremeDataLayoutTest.patientsRowKeepsTheNameAndTheAmountApartAtBothScales(ExtremeDataLayoutTest.kt:136)
"‡

logcatandroidñ
î/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.ExtremeDataLayoutTest-patientsRowKeepsTheNameAndTheAmountApartAtBothScales.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo
}
ExtremeDataLayoutTestcom.drbadr.myclinic.layout-patientsListHoldsBothExtremeNamesAtFontScale22Œ®¼Ù€óè“:®¼Ù€›÷|"€

logcatandroidê
ç/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.ExtremeDataLayoutTest-patientsListHoldsBothExtremeNamesAtFontScale2.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo…
y
ExtremeDataLayoutTestcom.drbadr.myclinic.layout)sevenDigitAmountKeepsItsCurrencyOnTheLeft2®¼Ù€©Å™:¹®¼ÙÀ÷œ"ü

logcatandroidæ
ã/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.ExtremeDataLayoutTest-sevenDigitAmountKeepsItsCurrencyOnTheLeft.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo
~
ExtremeDataLayoutTestcom.drbadr.myclinic.layout.patientFileHoldsTheNameAndTheFifteenDigitPhone2¹®¼ÙÀìÏ&:É®¼ÙÀŸÆñ"

logcatandroidë
è/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.ExtremeDataLayoutTest-patientFileHoldsTheNameAndTheFifteenDigitPhone.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoä
i
FontScaleSweepTestcom.drbadr.myclinic.layouttheDrawerItselfAtFontScale22É®¼ÙÀ¨Àò:Ï®¼Ù€öò¶"ë

logcatandroidÕ
Ò/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.FontScaleSweepTest-theDrawerItselfAtFontScale2.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoç
j
FontScaleSweepTestcom.drbadr.myclinic.layouteveryDrawerScreenAtFontScale22Ï®¼Ù€ı™Å:ã®¼ÙÀ‚ê"í

logcatandroid×
Ô/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.FontScaleSweepTest-everyDrawerScreenAtFontScale2.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÖ
p
FontScaleSweepTestcom.drbadr.myclinic.layout#bottomBarLabelsAreWholeAtFontScale22ã®¼Ù€‡§:è®¼ÙÀ•ºà
àjava.lang.AssertionError: the five tab labels at font 2.0
bottom bar at 384x592dp font 2.0: Â«Ø§Ù„Ø±Ø¦ÙŠØ³ÙŠØ©Â» at 580,1061..712,1121px is taller than its box (1 lines): Â«Ø§Ù„Ø±Ø¦ÙŠØ³ÙŠØ©Â»
bottom bar at 384x592dp font 2.0: Â«Ø§Ù„Ø­Ø¬ÙˆØ²Ø§ØªÂ» at 449,1061..580,1121px is taller than its box (1 lines): Â«Ø§Ù„Ø­Ø¬ÙˆØ²Ø§ØªÂ»
bottom bar at 384x592dp font 2.0: Â«Ø§Ù„Ù…Ø±Ø¶Ù‰Â» at 324,1061..443,1121px is wider than its box: Â«Ø§Ù„Ù…Ø±Ø¶Ù‰Â»
bottom bar at 384x592dp font 2.0: Â«Ø§Ù„ØªÙ‚Ø§Ø±ÙŠØ±Â» at 197,1061..308,1121px is wider than its box: Â«Ø§Ù„ØªÙ‚Ø§Ø±ÙŠØ±Â»
bottom bar at 384x592dp font 2.0: Â«Ø§Ù„Ù…Ø²ÙŠØ¯Â» at 77,1061..167,1121px is wider than its box: Â«Ø§Ù„Ù…Ø²ÙŠØ¯Â»
at com.drbadr.myclinic.layout.LayoutTestBase.finish(LayoutTestBase.kt:104)
at com.drbadr.myclinic.layout.FontScaleSweepTest.bottomBarLabelsAreWholeAtFontScale2(FontScaleSweepTest.kt:69)
java.lang.AssertionErroràjava.lang.AssertionError: the five tab labels at font 2.0
bottom bar at 384x592dp font 2.0: Â«Ø§Ù„Ø±Ø¦ÙŠØ³ÙŠØ©Â» at 580,1061..712,1121px is taller than its box (1 lines): Â«Ø§Ù„Ø±Ø¦ÙŠØ³ÙŠØ©Â»
bottom bar at 384x592dp font 2.0: Â«Ø§Ù„Ø­Ø¬ÙˆØ²Ø§ØªÂ» at 449,1061..580,1121px is taller than its box (1 lines): Â«Ø§Ù„Ø­Ø¬ÙˆØ²Ø§ØªÂ»
bottom bar at 384x592dp font 2.0: Â«Ø§Ù„Ù…Ø±Ø¶Ù‰Â» at 324,1061..443,1121px is wider than its box: Â«Ø§Ù„Ù…Ø±Ø¶Ù‰Â»
bottom bar at 384x592dp font 2.0: Â«Ø§Ù„ØªÙ‚Ø§Ø±ÙŠØ±Â» at 197,1061..308,1121px is wider than its box: Â«Ø§Ù„ØªÙ‚Ø§Ø±ÙŠØ±Â»
bottom bar at 384x592dp font 2.0: Â«Ø§Ù„Ù…Ø²ÙŠØ¯Â» at 77,1061..167,1121px is wider than its box: Â«Ø§Ù„Ù…Ø²ÙŠØ¯Â»
at com.drbadr.myclinic.layout.LayoutTestBase.finish(LayoutTestBase.kt:104)
at com.drbadr.myclinic.layout.FontScaleSweepTest.bottomBarLabelsAreWholeAtFontScale2(FontScaleSweepTest.kt:69)
"ó

logcatandroidİ
Ú/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.FontScaleSweepTest-bottomBarLabelsAreWholeAtFontScale2.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÖ
b
FontScaleSweepTestcom.drbadr.myclinic.layouteveryTabAtFontScale22è®¼Ù€»Ô:ó®¼Ù€Œ„¤"ä

logcatandroidÎ
Ë/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.layout.FontScaleSweepTest-everyTabAtFontScale2.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoî
n
MoneyOnDeviceTestcom.drbadr.myclinic.money"moneyAndDateTextKeepTheClinicShape2ó®¼ÙÀ…ô°:ó®¼Ù€Š±±"ğ

logcatandroidÚ
×/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.money.MoneyOnDeviceTest-moneyAndDateTextKeepTheClinicShape.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÚ
d
MoneyOnDeviceTestcom.drbadr.myclinic.moneyowedTextNeverShowsAMinus2ó®¼ÙÀ â³:ó®¼Ù€·“¶"æ

logcatandroidĞ
Í/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.money.MoneyOnDeviceTest-owedTextNeverShowsAMinus.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoŠ
|
MoneyOnDeviceTestcom.drbadr.myclinic.money0aPaymentJustAfterMidnightBelongsToItsOwnLocalDay2ó®¼ÙÀ»Ğ¶:ó®¼ÙÀ»Ğ¶"ş

logcatandroidè
å/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.money.MoneyOnDeviceTest-aPaymentJustAfterMidnightBelongsToItsOwnLocalDay.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo€
w
MoneyOnDeviceTestcom.drbadr.myclinic.money+smallPaymentsAddUpToTheExactPiasterOnDevice2ó®¼Ù€À·:ó®¼Ù€¾ºÄ"ù

logcatandroidã
à/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.money.MoneyOnDeviceTest-smallPaymentsAddUpToTheExactPiasterOnDevice.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoè
k
MoneyOnDeviceTestcom.drbadr.myclinic.moneytheOverdueCounterUsesLocalDates2ó®¼ÙÀ·ªÑ:ó®¼Ù€º”ß"í

logcatandroid×
Ô/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.money.MoneyOnDeviceTest-theOverdueCounterUsesLocalDates.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo·
m
InterruptionTestcom.drbadr.myclinic.stress!backOnHalfFilledFormLeavesNoGhost2ó®¼Ù€Ãà:†¯¼Ù€éŠÈ
ˆandroidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 15000 ms
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.waitUntil(ComposeUiTest.android.kt:441)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule.waitUntil(AndroidComposeTestRule.android.kt:306)
at com.drbadr.myclinic.stress.ClinicStressBase.openBookingForm(ClinicStressBase.kt:149)
at com.drbadr.myclinic.stress.InterruptionTest.backOnHalfFilledFormLeavesNoGhost(InterruptionTest.kt:54)
0androidx.compose.ui.test.ComposeTimeoutExceptionˆandroidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 15000 ms
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.waitUntil(ComposeUiTest.android.kt:441)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule.waitUntil(AndroidComposeTestRule.android.kt:306)
at com.drbadr.myclinic.stress.ClinicStressBase.openBookingForm(ClinicStressBase.kt:149)
at com.drbadr.myclinic.stress.InterruptionTest.backOnHalfFilledFormLeavesNoGhost(InterruptionTest.kt:54)
"ï

logcatandroidÙ
Ö/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.stress.InterruptionTest-backOnHalfFilledFormLeavesNoGhost.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÇ
r
InterruptionTestcom.drbadr.myclinic.stress&rotationMidPaymentDialogKeepsTheAmount2†¯¼ÙÀ‡Ù—:œ¯¼ÙÀ—ú¦Î
‹androidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 20000 ms
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.waitUntil(ComposeUiTest.android.kt:441)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule.waitUntil(AndroidComposeTestRule.android.kt:306)
at com.drbadr.myclinic.stress.ClinicStressBase.openPayments(ClinicStressBase.kt:140)
at com.drbadr.myclinic.stress.InterruptionTest.rotationMidPaymentDialogKeepsTheAmount(InterruptionTest.kt:103)
0androidx.compose.ui.test.ComposeTimeoutException‹androidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 20000 ms
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.waitUntil(ComposeUiTest.android.kt:441)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule.waitUntil(AndroidComposeTestRule.android.kt:306)
at com.drbadr.myclinic.stress.ClinicStressBase.openPayments(ClinicStressBase.kt:140)
at com.drbadr.myclinic.stress.InterruptionTest.rotationMidPaymentDialogKeepsTheAmount(InterruptionTest.kt:103)
"ô

logcatandroidŞ
Û/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.stress.InterruptionTest-rotationMidPaymentDialogKeepsTheAmount.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoğ
o
InterruptionTestcom.drbadr.myclinic.stress#backgroundedWithUnsavedInputKeepsIt2œ¯¼ÙÀ ô§:¦¯¼Ù€»Ë"ñ

logcatandroidÛ
Ø/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.stress.InterruptionTest-backgroundedWithUnsavedInputKeepsIt.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoó
p
InterruptionTestcom.drbadr.myclinic.stress%rotationMidFormKeepsTheFormAndItsText2¦¯¼ÙÀ¿ˆ:±¯¼ÙÀÅQ"ó

logcatandroidİ
Ú/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.stress.InterruptionTest-rotationMidFormKeepsTheFormAndItsText.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoŒ
g
RapidInputTestcom.drbadr.myclinic.stresstripleTapOnSaveMakesOneBooking2±¯¼ÙÀ“¹S:´¯¼ÙÀ¬ïÑ¨
Äjava.lang.AssertionError: Semantic Node has no parent layout with a Scroll SemanticsAction
at androidx.compose.ui.test.ActionsKt.scrollToNode(Actions.kt:92)
at androidx.compose.ui.test.ActionsKt.performScrollTo(Actions.kt:77)
at com.drbadr.myclinic.stress.RapidInputTest.tripleTapOnSaveMakesOneBooking(RapidInputTest.kt:61)
java.lang.AssertionErrorÄjava.lang.AssertionError: Semantic Node has no parent layout with a Scroll SemanticsAction
at androidx.compose.ui.test.ActionsKt.scrollToNode(Actions.kt:92)
at androidx.compose.ui.test.ActionsKt.performScrollTo(Actions.kt:77)
at com.drbadr.myclinic.stress.RapidInputTest.tripleTapOnSaveMakesOneBooking(RapidInputTest.kt:61)
"ê

logcatandroidÔ
Ñ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.stress.RapidInputTest-tripleTapOnSaveMakesOneBooking.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoç
j
RapidInputTestcom.drbadr.myclinic.stress!doubleTapOnNewBookingOpensOneForm2´¯¼ÙÀµéÒ:¸¯¼ÙÀ’‹"í

logcatandroid×
Ô/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.stress.RapidInputTest-doubleTapOnNewBookingOpensOneForm.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÖ
v
RapidInputTestcom.drbadr.myclinic.stress-doubleTapOnCheckoutMakesOneVisitAndOnePayment2¸¯¼Ù€—È:Í¯¼Ù€ûÏÌÔ
androidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 20000 ms
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.waitUntil(ComposeUiTest.android.kt:441)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule.waitUntil(AndroidComposeTestRule.android.kt:306)
at com.drbadr.myclinic.stress.ClinicStressBase.openPayments(ClinicStressBase.kt:140)
at com.drbadr.myclinic.stress.RapidInputTest.doubleTapOnCheckoutMakesOneVisitAndOnePayment(RapidInputTest.kt:109)
0androidx.compose.ui.test.ComposeTimeoutExceptionandroidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 20000 ms
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.waitUntil(ComposeUiTest.android.kt:441)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule.waitUntil(AndroidComposeTestRule.android.kt:306)
at com.drbadr.myclinic.stress.ClinicStressBase.openPayments(ClinicStressBase.kt:140)
at com.drbadr.myclinic.stress.RapidInputTest.doubleTapOnCheckoutMakesOneVisitAndOnePayment(RapidInputTest.kt:109)
"ù

logcatandroidã
à/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.stress.RapidInputTest-doubleTapOnCheckoutMakesOneVisitAndOnePayment.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoŒ
g
RapidInputTestcom.drbadr.myclinic.stressdoubleTapOnSaveMakesOneBooking2Í¯¼ÙÀÿŒÍ:Ò¯¼Ù€½ƒ¨
Äjava.lang.AssertionError: Semantic Node has no parent layout with a Scroll SemanticsAction
at androidx.compose.ui.test.ActionsKt.scrollToNode(Actions.kt:92)
at androidx.compose.ui.test.ActionsKt.performScrollTo(Actions.kt:77)
at com.drbadr.myclinic.stress.RapidInputTest.doubleTapOnSaveMakesOneBooking(RapidInputTest.kt:41)
java.lang.AssertionErrorÄjava.lang.AssertionError: Semantic Node has no parent layout with a Scroll SemanticsAction
at androidx.compose.ui.test.ActionsKt.scrollToNode(Actions.kt:92)
at androidx.compose.ui.test.ActionsKt.performScrollTo(Actions.kt:77)
at com.drbadr.myclinic.stress.RapidInputTest.doubleTapOnSaveMakesOneBooking(RapidInputTest.kt:41)
"ê

logcatandroidÔ
Ñ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.stress.RapidInputTest-doubleTapOnSaveMakesOneBooking.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo³
m
RapidInputTestcom.drbadr.myclinic.stress%doubleTapOnSavePaymentMakesOnePayment2Ò¯¼Ù€Äª":è¯¼ÙÀ€—Â
…androidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 20000 ms
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.waitUntil(ComposeUiTest.android.kt:441)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule.waitUntil(AndroidComposeTestRule.android.kt:306)
at com.drbadr.myclinic.stress.ClinicStressBase.openPayments(ClinicStressBase.kt:140)
at com.drbadr.myclinic.stress.RapidInputTest.doubleTapOnSavePaymentMakesOnePayment(RapidInputTest.kt:75)
0androidx.compose.ui.test.ComposeTimeoutException…androidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 20000 ms
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.waitUntil(ComposeUiTest.android.kt:441)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule.waitUntil(AndroidComposeTestRule.android.kt:306)
at com.drbadr.myclinic.stress.ClinicStressBase.openPayments(ClinicStressBase.kt:140)
at com.drbadr.myclinic.stress.RapidInputTest.doubleTapOnSavePaymentMakesOnePayment(RapidInputTest.kt:75)
"ñ

logcatandroidÛ
Ø/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.stress.RapidInputTest-doubleTapOnSavePaymentMakesOnePayment.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfoÜ
o
RapidInputTestcom.drbadr.myclinic.stress&samePatientFileFromTwoPathsIsOneScreen2è¯¼ÙÀ‰‘:°¼ÙÀü‹¤è	
Øandroidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 30000 ms
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.waitUntil(ComposeUiTest.android.kt:441)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule.waitUntil(AndroidComposeTestRule.android.kt:306)
at com.drbadr.myclinic.stress.ClinicStressBase.openHome(ClinicStressBase.kt:107)
at com.drbadr.myclinic.stress.ClinicStressBase.openBookings(ClinicStressBase.kt:123)
at com.drbadr.myclinic.stress.RapidInputTest.samePatientFileFromTwoPathsIsOneScreen(RapidInputTest.kt:164)
0androidx.compose.ui.test.ComposeTimeoutExceptionØandroidx.compose.ui.test.ComposeTimeoutException: Condition still not satisfied after 30000 ms
at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.waitUntil(ComposeUiTest.android.kt:441)
at androidx.compose.ui.test.junit4.AndroidComposeTestRule.waitUntil(AndroidComposeTestRule.android.kt:306)
at com.drbadr.myclinic.stress.ClinicStressBase.openHome(ClinicStressBase.kt:107)
at com.drbadr.myclinic.stress.ClinicStressBase.openBookings(ClinicStressBase.kt:123)
at com.drbadr.myclinic.stress.RapidInputTest.samePatientFileFromTwoPathsIsOneScreen(RapidInputTest.kt:164)
"ò

logcatandroidÜ
Ù/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/logcat-com.drbadr.myclinic.stress.RapidInputTest-samePatientFileFromTwoPathsIsOneScreen.txt"ª

device-infoandroid
Œ/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/device-info.pb"«

device-info.meminfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/meminfo"«

device-info.cpuinfoandroidˆ
…/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/cpuinfo" *
c
test-results.logOcom.google.testing.platform.runtime.android.driver.AndroidInstrumentationDriver™
–/home/runner/work/my-clinic-android/my-clinic-android/app/build/outputs/androidTest-results/connected/demo/emulator-5554 - 14/testlog/test-results.log 2
text/plain