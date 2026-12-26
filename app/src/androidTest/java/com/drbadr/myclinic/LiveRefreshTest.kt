package com.drbadr.myclinic

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.HomeScreen
import com.drbadr.myclinic.ui.MyClinicTheme
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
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
            FirebaseFirestore.getInstance().useEmulator(HOST, PORT)
        }

        // One Firestore per app, configured once. useEmulator() on an instance that a previous
        // test already initialised throws IllegalStateException — that is how
        // aPaymentTakenOnAnotherClientReachesTheOpenScreen failed for a second, unrelated reason
        // while the emulator was missing anyway. The peer app is configured here, before any
        // test touches Firestore, so the day the emulator exists the test has one reason to
        // pass or fail and not two.
        private var peerDb: FirebaseFirestore? = null

        @BeforeClass
        @JvmStatic
        fun pointThePeerAtTheEmulator() {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:000000000000:android:peer")
                .setProjectId(PROJECT)
                .setApiKey("emulator-only")
                .build()
            val app = FirebaseApp.getApps(ctx).firstOrNull { it.name == PEER_APP }
                ?: FirebaseApp.initializeApp(ctx, options, PEER_APP)!!
            peerDb = FirebaseFirestore.getInstance(app).also { it.useEmulator(HOST, PORT) }
        }
    }

    @get:Rule
    val rule = createComposeRule()

    private val today: LocalDate = LocalDate.now()

    private fun peer(): FirebaseFirestore = peerDb
        ?: error("the peer Firestore was not initialised: pointThePeerAtTheEmulator did not run")

    private fun FirestoreRepo.loadOrFail() {
        val latch = CountDownLatch(1)
        var loaded = false
        loadAll { ok, _ -> loaded = ok; latch.countDown() }
        assertTrue(
            "the Firestore emulator is not reachable at $HOST:$PORT — this lane cannot host " +
                "LiveRefreshTest, and it must say so rather than pass. See the class comment " +
                "for what the lane needs.",
            latch.await(45, TimeUnit.SECONDS) && loaded
        )
    }

    @Test
    @Ignore("needs a Firestore emulator on the runner - see the class header")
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

        rule.onNode(hasText("محصّل النهاردة") and hasText("0 ج.م")).assertExists()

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
                rule.onAllNodes(hasText("محصّل النهاردة") and hasText("300 ج.م"))
                    .fetchSemanticsNodes().isNotEmpty()
            }
        } catch (e: Throwable) {
            throw AssertionError(
                "the home still shows 0 ج.م twenty seconds after another client wrote a 300 ج.م " +
                    "payment. The app reads once at sign-in and has no snapshot listener, and " +
                    "SyncWorker returns early while the app is in the foreground. Repo error: " +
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
    @Ignore("needs a Firestore emulator on the runner - see the class header")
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
                "the home still counts a booking that was deleted on the other client. The app " +
                    "has no snapshot listener, so the deleted booking stays on screen and the " +
                    "next tap on it writes it back as a booking with no patient. Repo error: " +
                    (repo.lastError ?: "none"),
                e
            )
        }
    }
}
