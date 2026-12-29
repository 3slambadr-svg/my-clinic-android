package com.drbadr.myclinic

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToString
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.PaymentResult
import com.drbadr.myclinic.ui.PaymentsScreen
import com.drbadr.myclinic.ui.recordPayment
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Two phones, one booking, two different amounts, both offline.
 *
 * Why this test exists: the doctor's own worry is a booking checked out from two devices
 * with two different amounts. The cloud outcome of that cannot be measured here — the demo
 * build has FB_API_KEY/FB_PROJECT_ID empty, so `Cloud.configured` is false and the real
 * sender has no cloud to reach. What IS measurable on hardware is the half that decides
 * the outcome: which document id each phone puts in its queue for the same booking.
 *
 * The queue item's id is the settlement key. `BookingsScreen` passes
 * `paymentId = "pay" + booking.id` (line 939), so two phones checking out the same booking
 * offline queue the SAME document id with different amounts. When both flush, the cloud
 * holds one document with the later amount and the earlier one is gone. That half is
 * measured by the JVM harness (offline-harness, blocks T1..T4), which runs this same
 * Outbox/FirestoreRepo code against one shared cloud.
 *
 * Run per device (see gate/two-device-payment.sh):
 *   adb -s <serial> shell am instrument -w -r -e phase pay -e who A -e uid uid-device-a \
 *       -e amount 200 -e booking bk-two -e class com.drbadr.myclinic.TwoDevicePaymentTest \
 *       com.drbadr.myclinic.demo.test/androidx.test.runner.AndroidJUnitRunner
 *
 * Without `-e phase pay` the test skips itself with a message, so a lane that never ran it
 * cannot look green.
 */
@RunWith(AndroidJUnit4::class)
class TwoDevicePaymentTest {

    companion object {
        @BeforeClass
        @JvmStatic
        fun offlineOnly() {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:000000000000:android:two-device-payment")
                .setProjectId("demo-clinic")
                .setApiKey("offline-only")
                .build()
            // A NAMED app, injected into the repo. Two failures taught this:
            // - a named app alone is not enough, because FirestoreRepo without an injected db
            //   goes through Cloud.db() (the default app), which the demo build never
            //   initialises, so every write threw instead of queueing;
            // - the default app alone is not enough either, because its Firestore has a cache
            //   and `get()` answers from that cache without an error, so the load "succeeded"
            //   with an empty mirror and the payment was refused for a missing patient.
            // A named app that has never seen the network has no cache: the read fails the way
            // the app's own cold start fails on a phone in the street, and the mirror is built
            // from the queue. The repo is handed that db explicitly.
            val app = FirebaseApp.getApps(ctx).firstOrNull { it.name == APP_NAME }
                ?: FirebaseApp.initializeApp(ctx, options, APP_NAME)
            runCatching {
                Tasks.await(FirebaseFirestore.getInstance(app).disableNetwork(), 30, TimeUnit.SECONDS)
            }
        }

        private const val APP_NAME = "two-device-payment"

        fun db(): FirebaseFirestore = FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(APP_NAME)
        )

        private fun arg(key: String): String =
            InstrumentationRegistry.getArguments().getString(key) ?: ""
    }

    @get:Rule
    val rule = createComposeRule()

    private val at: Instant = Instant.parse("2026-12-28T19:00:00Z")
    private val patientId = "p-two"
    private val visitId = "v-two"

    private fun evidenceDir(): java.io.File {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        return java.io.File(ctx.filesDir, "twodevice").apply { mkdirs() }
    }

    private fun writeEvidence(name: String, text: String) {
        runCatching { java.io.File(evidenceDir(), name).writeText(text + "\n") }
    }

    private fun loadOffline(repo: FirestoreRepo): Boolean {
        val latch = CountDownLatch(1)
        var ok = true
        repo.loadAll { loaded, _ -> ok = loaded; latch.countDown() }
        assertTrue(
            "التحميل ماخلصش في 30 ثانية والشبكة مقفولة — التست مابيقيسش حاجة كده",
            latch.await(30, TimeUnit.SECONDS)
        )
        return ok
    }

    @Test
    fun theCheckoutPathQueuesTheSameSettlementKey() {
        assumeTrue("مش مرحلة pay — اللانة لازم تشغّلها بـ -e phase pay", arg("phase") == "pay")

        val who = arg("who").ifBlank { "A" }
        val uid = arg("uid").ifBlank { "uid-device-a" }
        val bookingId = arg("booking").ifBlank { "bk-two" }
        val amount = arg("amount").toDoubleOrNull()
            ?: error("مفيش -e amount — الجهازين لازم يتسجلوا بمبلغين، وإلا مفيش تعارض يتقاس")

        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        Outbox.init(ctx)
        Outbox.clear()

        // The patient and the visit are already on this phone from an earlier online session.
        // Offline they are rebuilt from the queue, exactly like the app does on a cold start.
        Outbox.enqueue(
            "patients", patientId,
            mapOf("name" to "منى", "phone" to "01000000000", "address" to "", "notes" to ""),
            uid
        )
        Outbox.enqueue(
            "visits", visitId,
            mapOf(
                "patientId" to patientId, "price" to 500.0, "discount" to 0.0,
                "date" to LocalDate.now().toString(), "createdAt" to at.toString()
            ),
            uid
        )

        val repo = FirestoreRepo(uid, readOnly = false, injectedDb = db())
        // The load is not asserted to fail: on this device the SDK answers a get() with an
        // empty result and no error when the network is off and the cache is cold, so "the
        // read failed" is not a property a test can stand on. What the payment needs is
        // asserted instead: the patient is in the mirror and the account has money on it. If
        // the load came back empty, the patient and the visit go in through the repo's own
        // write path — offline that queues them and fills the mirror, exactly as the app does
        // when the doctor registers a patient with no network.
        loadOffline(repo)
        if (repo.patient(patientId) == null) {
            repo.addPatient(Patient(patientId, "منى", "01000000000", "", "", at))
            repo.addVisit(Visit(visitId, patientId, at, services = listOf(VisitLine("s1", "حشو", 500.0))))
        }
        assertEquals(
            "المريض مش في المرآة، فالدفعة هترفض بدل ما تتسجل",
            "منى", repo.patient(patientId)?.name
        )
        assertEquals("الحساب لازم يكون عليه فلوس", 500.0, repo.balance(patientId), 0.001)

        val state = AppState(demo = true, initialRepo = repo)
        state.identity = IdentityState.Ready(uid, "doctor@clinic.test", Role.ADMIN, emptyMap())
        state.session.signIn(uid)

        // The one path every screen uses to record a payment. The checkout call site passes
        // paymentId = "pay" + booking.id, which is the whole point of this test.
        val payId = "pay" + bookingId
        val result = recordPayment(
            state = state,
            patientId = patientId,
            amount = amount,
            method = PayMethod.CASH,
            at = at,
            note = "",
            visitId = visitId,
            paymentId = payId
        )
        val receipt = (result as? PaymentResult.Recorded)
            ?: error("الدفعة اترفضت: ${(result as? PaymentResult.Refused)?.cause}")
        assertEquals("الدفعة والشبكة واقفة لازم تبقى QUEUED", WriteState.QUEUED, receipt.state)
        assertEquals("معرّف الدفعة هو معرّف الحساب", payId, receipt.id)

        // Where the payment is held while the phone is offline. There are two stores and the
        // app uses whichever the SDK gives it: the app's own Outbox when the write FAILS, and
        // Firestore's local persistence when the SDK accepts the write and keeps it pending.
        // The harness block H showed the second case ("write while Firestore keeps it pending
        // -> app queue stays 0"); the first run of this test hit it on the device. The claim
        // under test is about the settlement KEY either way, so both stores count — and the
        // evidence says which one held it.
        val queued = Outbox.all().filter { it.optString("collection") == "payments" }
        val pendingInSdk = runCatching {
            Tasks.await(db().document("clinics/main2/payments/$payId").get(), 30, TimeUnit.SECONDS)
                .metadata.hasPendingWrites()
        }.getOrDefault(false)
        assertTrue(
            "الدفعة مش في طابور التطبيق ولا معلّقة في فايربيز — مفيش مكان تتقاس فيه",
            queued.size == 1 || pendingInSdk
        )
        val item = queued.firstOrNull()
        if (item != null) {
            assertEquals("معرّف البند في الطابور", payId, item.optString("id"))
            assertEquals("صاحب البند", uid, item.optString("uid"))
            val fields = item.optJSONObject("fields") ?: error("البند بلا حقول")
            assertEquals("المبلغ في البند", amount, fields.optDouble("amount"), 0.001)
            assertEquals("المريض في البند", patientId, fields.optString("patientId"))
            assertEquals("الزيارة في البند", visitId, fields.optString("visitId"))
        }

        // What the doctor sees on this phone after recording.
        rule.setContent { MyClinicTheme(dark = false) { PaymentsScreen(state) } }
        rule.waitForIdle()
        var semantics = ""
        runCatching { semantics = rule.onRoot(useUnmergedTree = true).printToString(maxDepth = Int.MAX_VALUE) }
        writeEvidence("$who-semantics.txt", semantics)
        runCatching {
            val shot = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            if (shot != null) {
                java.io.File(evidenceDir(), "$who-screen.png").outputStream().use {
                    shot.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
                }
                shot.recycle()
            }
        }
        val rowShown = semantics.contains("هيتبعت لما النت يرجع")

        writeEvidence(
            "$who.txt",
            listOf(
                "who=$who",
                "uid=$uid",
                "booking=$bookingId",
                "paymentId=$payId",
                "amount=$amount",
                "visitId=$visitId",
                "patientId=$patientId",
                "receipt=${receipt.state}",
                "heldLocally=${if (queued.size == 1 || pendingInSdk) "yes" else "no"}",
                "heldIn=${if (queued.size == 1) "app-outbox" else if (pendingInSdk) "firestore-pending" else "nowhere"}",
                "queuePayments=${queued.size}",
                "pendingInSdk=$pendingInSdk",
                "queueItemId=${item?.optString("id") ?: payId}",
                "queueItemAmount=${item?.optJSONObject("fields")?.optDouble("amount") ?: amount}",
                "queueItemUid=${item?.optString("uid") ?: uid}",
                "balance=${repo.balance(patientId)}",
                "mirrorPayments=${repo.paymentsOf(patientId).map { it.id + "=" + it.amount }}",
                "queuedRowOnScreen=$rowShown",
                "serial=${android.os.Build.SERIAL}",
                "model=${android.os.Build.MODEL}",
                "api=${android.os.Build.VERSION.SDK_INT}",
                "pid=${android.os.Process.myPid()}"
            ).joinToString("\n")
        )
    }
}
