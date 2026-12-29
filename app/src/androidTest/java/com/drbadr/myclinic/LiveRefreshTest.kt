package com.drbadr.myclinic

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.HomeScreen
import com.drbadr.myclinic.ui.MyClinicTheme
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import java.net.InetSocketAddress
import java.net.Socket
import java.time.LocalDate
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * The patient is open on the phone and the assistant takes the money on the web page.
 *
 * The web page is on a Firestore snapshot listener, so it moves at once. This app reads every
 * collection once, at sign-in (App.kt: onSignedIn -> r.loadAll), and the 15-minute SyncWorker
 * does nothing while the app is in the foreground (SyncWorker.kt: if (Foreground.active) return
 * success) and only posts notifications — it never refreshes the mirror. The only manual reload
 * is buried in Settings. So while the app is open, a payment taken anywhere else is invisible,
 * and he reads the old balance to a patient.
 *
 * This test is the proof, and it needs a real server: a fake repo cannot show it, because a fake
 * repo's data changes in memory and the screen re-reads on every recomposition. What has to be
 * true is that a write from ANOTHER CLIENT reaches this screen without a restart.
 *
 * WHAT THE LANE MUST PROVIDE (it cannot run on the current lanes as they are):
 *   1. A Firestore emulator on the runner, started before the instrumentation run:
 *        firebase emulators:start --only firestore --project demo-clinic
 *      listening on 127.0.0.1:8080. From inside the emulator that is 10.0.2.2:8080. No
 *      firestore.rules file: the emulator then runs open, which is why this test needs no auth.
 *   2. The demo variant (DEMO_MODE = true), so nothing in the app initialises a real FirebaseApp
 *      and MainActivity never calls Cloud.init. This test builds its own app instance.
 *   3. Cleartext to 10.0.2.2 allowed for the test build — android:usesCleartextTraffic="true" on
 *      the debug manifest, or a network-security-config listing 10.0.2.2. The SDK's channel to a
 *      local emulator is plaintext and Android 9+ blocks that by default.
 *   4. debugImplementation("androidx.compose.ui:ui-test-manifest"), which createComposeRule needs.
 *
 * If the emulator is not there, the first assertion says so in words instead of timing out
 * somewhere confusing: a check that could not run must not look like a check that passed.
 */
class LiveRefreshTest {

    companion object {
        private const val HOST = "10.0.2.2"
        private const val PORT = 8080
        private const val PROJECT = "demo-clinic"
        private const val UID = "uid-live-refresh"
        private const val PEER_APP = "peer-client"

        /**
         * One peer client for the whole class.
         *
         * `useEmulator()` throws when the instance already exists — "Cannot call useEmulator()
         * after instance has already been initialized" — so building the peer per call made the
         * second test fail on the first test's leftovers, which is an order-dependent failure in
         * the harness and not a word about the app.
         */
        @Volatile
        private var peerDb: FirebaseFirestore? = null

        /** Whatever stopped the default instance being pointed at the emulator, for the skip text. */
        @Volatile
        private var emulatorProblem: String? = null

        @BeforeClass
        @JvmStatic
        fun pointAtTheEmulator() {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:000000000000:android:live-refresh")
                .setProjectId(PROJECT)
                .setApiKey("emulator-only")
                .build()
            // The default app is what Cloud.db() hands to FirestoreRepo. Nothing here points at
            // a real project: the id is a demo id and every call is redirected to the emulator.
            if (FirebaseApp.getApps(ctx).isEmpty()) FirebaseApp.initializeApp(ctx, options)
            emulatorProblem = runCatching { FirebaseFirestore.getInstance().useEmulator(HOST, PORT) }
                .exceptionOrNull()
                ?.let { "the default instance could not be pointed at the emulator: ${it.message}" }
        }

        /** Is anything listening on the emulator port? This is the whole prerequisite. */
        private fun emulatorListening(): Boolean = runCatching {
            Socket().use { it.connect(InetSocketAddress(HOST, PORT), 800) }
            true
        }.getOrDefault(false)
    }

    /**
     * No emulator on this lane means this check cannot run — and that is a skip with a reason,
     * not a failure.
     *
     * The class comment lists what the lane has to provide. Until the runner starts
     * `firebase emulators:start --only firestore`, the honest verdict is "not measured here".
     * Before this, the first test waited 45 seconds for a load that could never happen and the
     * second died on `useEmulator()` — two failures that looked like the app's fault and were
     * the lane's.
     */
    @Before
    fun requireTheEmulator() {
        val why = if (emulatorListening()) {
            ""
        } else {
            "no Firestore emulator on this lane: nothing is listening on $HOST:$PORT, so this " +
                "check is excluded from the verdict instead of failing. What the lane needs: " +
                "`firebase emulators:start --only firestore --project $PROJECT` on the runner " +
                "(see the class comment)."
        }
        Assume.assumeTrue(why, why.isEmpty())
    }

    @get:Rule
    val rule = createComposeRule()

    private val today: LocalDate = LocalDate.now()

    /** The peer client, built once. Instrumentation runs one test at a time, so the cache is enough. */
    private fun peer(): FirebaseFirestore {
        val cached = peerDb
        if (cached != null) return cached
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val options = FirebaseOptions.Builder()
            .setApplicationId("1:000000000000:android:peer")
            .setProjectId(PROJECT)
            .setApiKey("emulator-only")
            .build()
        val app = FirebaseApp.getApps(ctx).firstOrNull { it.name == PEER_APP }
            ?: FirebaseApp.initializeApp(ctx, options, PEER_APP)!!
        val db = FirebaseFirestore.getInstance(app)
        runCatching { db.useEmulator(HOST, PORT) }
        peerDb = db
        return db
    }

    /**
     * The tap's outcome has not landed yet: the row is still in the mirror, or the reason it left
     * is not recorded. A failed read counts as "not in yet" and is retried — an unreadable mirror
     * is not an answer.
     */
    private fun outcomeNotInYet(repo: FirestoreRepo): Boolean = runCatching {
        repo.bookings().any { it.id == "bk-ghost" } || repo.lastError?.contains("bk-ghost") != true
    }.getOrDefault(true)

    private fun FirestoreRepo.loadOrFail() {
        val latch = CountDownLatch(1)
        var loaded = false
        loadAll { ok, _ -> loaded = ok; latch.countDown() }
        assertTrue(
            "the Firestore emulator is listening on $HOST:$PORT but the repository did not load " +
                "from it within 45s. That is a real failure: the emulator is there and the app " +
                "still could not read." + (emulatorProblem?.let { " ($it)" } ?: ""),
            latch.await(45, TimeUnit.SECONDS) && loaded
        )
    }

    @Test
    fun aPaymentTakenOnAnotherClientReachesTheOpenScreen() {
        val clinic = peer().collection("clinics").document("main2")

        // the patient and the visit exist before the app opens: an unpaid 300 visit
        Tasks.await(
            clinic.collection("patients").document("p-live")
                .set(mapOf("name" to "منى", "phone" to "01000000000", "address" to "", "notes" to "")),
            30, TimeUnit.SECONDS
        )
        Tasks.await(
            clinic.collection("visits").document("v-live").set(
                mapOf(
                    "patientId" to "p-live",
                    "price" to 300.0,
                    "discount" to 0.0,
                    "date" to today.toString(),
                    "items" to listOf(mapOf("name" to "حشو", "price" to 300.0))
                )
            ),
            30, TimeUnit.SECONDS
        )

        // the app opens on this patient's file, reading through the real repo
        val repo = FirestoreRepo(UID, canBrowsePatients = true)
        repo.loadOrFail()
        val state = AppState(demo = true, initialRepo = repo)
        state.identity = IdentityState.Ready(UID, "doctor@clinic.test", Role.ADMIN, emptyMap())
        state.session.signIn(UID)
        rule.setContent { MyClinicTheme(dark = false) { HomeScreen(state) } }
        rule.waitForIdle()

        // **مش نود واحدة.** `HomeTile` بيرسم الليبل والقيمة في `Text`ين منفصلين
        // (`Screens.kt:1059-1060`)، فالسؤال عن نود فيها الاتنين كان بيوقع **قبل** ما
        // الدفعة تتكتب (السطر ٢٠٧) — والاختبار كان بيتقرأ «التحديث اللحظي فشل» وهو
        // لسه مابدأش. اللي بيتقاس هنا: المربّع موجود، وقيمته 0 قبل الدفعة.
        assertTrue(
            "مفيش مربّع «محصّل النهاردة» على الرئيسية — مفيش حاجة تتقاس",
            rule.onAllNodes(hasText("محصّل النهاردة")).fetchSemanticsNodes().isNotEmpty()
        )
        assertTrue(
            "مربّع التحصيل مش على 0 ج.م قبل الدفعة",
            rule.onAllNodes(hasText("0 ج.م")).fetchSemanticsNodes().isNotEmpty()
        )

        // the assistant takes the money on the web page (another client, same database)
        Tasks.await(
            clinic.collection("payments").document("pay-live").set(
                mapOf(
                    "patientId" to "p-live",
                    "amount" to 300.0,
                    "method" to "كاش",
                    "date" to today.toString(),
                    "note" to "حساب الزيارة",
                    "by" to "المساعد"
                )
            ),
            30, TimeUnit.SECONDS
        )

        // the screen must move on its own: no restart, no pull, no trip to Settings
        try {
            rule.waitUntil(timeoutMillis = 20_000) {
                rule.onAllNodes(hasText("300 ج.م")).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (e: Throwable) {
            throw AssertionError(
                "the home still shows 0 ج.م twenty seconds after another client wrote a 300 ج.م " +
                    "payment. FirestoreRepo.attachLive holds a snapshot listener on the same " +
                    "collections loadAll reads, so the write has to reach the open screen without " +
                    "a restart. It did not. Repo error: " +
                    (repo.lastError ?: "none"),
                e
            )
        }
    }

    /**
     * The other half of the same gap, and the one that costs a record rather than a number: the
     * app keeps a booking the web page deleted, so the next thing he does to it (marking it
     * «وصل») writes it back — a booking with no patient, no date and no price. That behaviour is
     * already measured at the document level in the offline harness (CROSS W5); this asserts it
     * at the level he sees, on a real server, in the same run.
     */
    @Test
    fun aBookingDeletedOnAnotherClientStopsBeingOfferedHere() {
        val clinic = peer().collection("clinics").document("main2")
        Tasks.await(
            clinic.collection("bookings").document("bk-live").set(
                mapOf(
                    "patientId" to "p-live",
                    "patientName" to "منى",
                    "date" to today.toString(),
                    "time" to "17:30",
                    "status" to "booked",
                    "price" to 300.0
                )
            ),
            30, TimeUnit.SECONDS
        )

        val repo = FirestoreRepo(UID, canBrowsePatients = true)
        repo.loadOrFail()
        val state = AppState(demo = true, initialRepo = repo)
        state.identity = IdentityState.Ready(UID, "doctor@clinic.test", Role.ADMIN, emptyMap())
        state.session.signIn(UID)
        rule.setContent { MyClinicTheme(dark = false) { HomeScreen(state) } }
        rule.waitForIdle()
        rule.onNode(hasText("حجوزات النهاردة") and hasText("1")).assertExists()

        // the booking is deleted on the web page while the app is open
        Tasks.await(clinic.collection("bookings").document("bk-live").delete(), 30, TimeUnit.SECONDS)

        try {
            rule.waitUntil(timeoutMillis = 20_000) {
                rule.onAllNodes(hasText("حجوزات النهاردة") and hasText("0"))
                    .fetchSemanticsNodes().isNotEmpty()
            }
        } catch (e: Throwable) {
            throw AssertionError(
                "the home still counts a booking that was deleted on the other client twenty " +
                    "seconds later. The listener did not take it off the screen; the tap that " +
                    "would then write it back is measured by " +
                    "aTapOnABookingDeletedOnAnotherClientDoesNotPutItBack. Repo error: " +
                    (repo.lastError ?: "none"),
                e
            )
        }
    }

    /**
     * The half of a deleted booking that costs a record instead of a number: the row is still on
     * the phone, and the doctor taps it.
     *
     * [aBookingDeletedOnAnotherClientStopsBeingOfferedHere] proves the listener takes the row off
     * the screen. This one covers the seconds before it does, and the offline case where it cannot:
     * the page deleted the booking, the phone has not been told, and he marks it «وصل». A
     * `set(merge)` there writes the booking back with the status and nothing else — no patient, no
     * time, no price — and the assistant on the page sees a booking for nobody.
     *
     * The write has to fail instead: the row leaves the mirror, the cloud document stays deleted,
     * and the screen is told why. The listener is deliberately not wired here, because the
     * assertion is about the write path and not about how fast a snapshot arrives.
     *
     * The same behaviour is measured on the JVM harness at the document level (CROSS W5:
     * `booking.deleted_on_web.stays_deleted`). This is that check on a real server, at the level
     * the doctor sees.
     */
    @Test
    fun aTapOnABookingDeletedOnAnotherClientDoesNotPutItBack() {
        val clinic = peer().collection("clinics").document("main2")
        Tasks.await(
            clinic.collection("bookings").document("bk-ghost").set(
                mapOf(
                    "patientId" to "p-live",
                    "patientName" to "منى",
                    "date" to today.toString(),
                    "time" to "17:30",
                    "status" to "booked",
                    "price" to 300.0
                )
            ),
            30, TimeUnit.SECONDS
        )

        val repo = FirestoreRepo(UID, canBrowsePatients = true)
        repo.loadOrFail()
        assertTrue(
            "the booking the peer client wrote is not in the mirror after a load that succeeded, " +
                "so this check would be testing nothing. Mirror: " + repo.bookings().map { it.id },
            repo.bookings().any { it.id == "bk-ghost" }
        )

        // the page deletes it while the phone still has the row on screen
        Tasks.await(clinic.collection("bookings").document("bk-ghost").delete(), 30, TimeUnit.SECONDS)

        val receipt = repo.setBookingStatus("bk-ghost", BookingStatus.ARRIVED, "")

        // The write is asynchronous, so wait on the answer itself instead of on a stretch of
        // time: the row leaves the mirror AND the reason it left is recorded. Those are the two
        // things the assertions below read, and they are written by the same completion, so
        // waiting for both means an assertion can only fail if the app never got there. The loop
        // used to watch the mirror only, so a read could land between the mirror update and
        // `lastError` and call it a lost reason.
        val deadline = System.currentTimeMillis() + 10_000
        while (System.currentTimeMillis() < deadline && outcomeNotInYet(repo)) {
            Thread.sleep(50)
        }

        val after = Tasks.await(
            clinic.collection("bookings").document("bk-ghost").get(), 30, TimeUnit.SECONDS
        )
        assertTrue(
            "the tap put the deleted booking back on the server as a document with no patient: " +
                after.data,
            !after.exists()
        )
        assertTrue(
            "the row is still in the mirror ten seconds after the server answered NOT_FOUND: " +
                repo.bookings().map { it.id },
            repo.bookings().none { it.id == "bk-ghost" }
        )
        assertTrue(
            "the screen was not told the booking is gone; lastError = " + (repo.lastError ?: "none"),
            repo.lastError?.contains("bk-ghost") == true
        )
        assertTrue(
            "the tap reported " + receipt.state + " for a booking that no longer exists; a " +
                "receipt may say QUEUED or FAILED, never ACKED",
            receipt.state != WriteState.ACKED
        )
    }
}
