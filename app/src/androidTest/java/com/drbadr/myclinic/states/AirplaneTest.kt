package com.drbadr.myclinic.states

import android.graphics.Bitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.patients.PatientFileScreen
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.io.FileOutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * **الراديو مقفول** — مش `disableNetwork()`.
 *
 * كل اختبار «من غير نت» في الريبو بيقفل شبكة الـSDK (`disableNetwork`)، والنظام ساعتها
 * لسه شايف شبكة شغالة: `NetWatch` بيقول «متصل»، والوركرز بيحاولوا، والمحاولات بترجع
 * بسرعة. الوضع اللي الدكتور عايش فيه في القرية مختلف: الراديو نفسه مقفول، فالنظام
 * بيقول «مفيش شبكة» وكل حاجة بتفشل بسرعة تانية.
 *
 * اللي بيقيسه الاختبار:
 *   1. الشرط الأول: الراديو المقفول **بيقطع** فعلًا الوصول للسيرفر (سوكيت لـ10.0.2.2).
 *      لو ماقطعش، الاختبار بيقول LANE PROBLEM ومابيحكمش على التطبيق.
 *   2. الشاشة المفتوحة **مابتفرغش** لما الإشارة تروح: المريض ورصيده لسه عليها.
 *   3. دفعة بتتاخد والإشارة مقطوعة: بتوصل **القرص** (الطابور)، مش بس الشاشة.
 *   4. الإشارة بترجع والتطبيق مابيكررش الدفعة ومابيقعش.
 */
class AirplaneTest {

    companion object {
        private const val HOST = "10.0.2.2"
        private const val PORT = 8080
        private const val PROJECT = "demo-clinic"
        private const val UID = "uid-airplane"
        private const val PATIENT_ID = "p-airplane"
        private const val PATIENT = "منى"

        @BeforeClass
        @JvmStatic
        fun pointAtTheEmulator() {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:000000000000:android:airplane")
                .setProjectId(PROJECT)
                .setApiKey("emulator-only")
                .build()
            if (FirebaseApp.getApps(ctx).isEmpty()) FirebaseApp.initializeApp(ctx, options)
            runCatching { FirebaseFirestore.getInstance().useEmulator(HOST, PORT) }
        }

        /** السيرفر بيوصل؟ ده اللي بيقيس «الشبكة شغالة» من جوه الجهاز نفسه. */
        private fun reachable(): Boolean = runCatching {
            Socket().use { it.connect(InetSocketAddress(HOST, PORT), 700) }
            true
        }.getOrDefault(false)
    }

    @get:Rule
    val rule = createComposeRule()

    private fun shell(cmd: String) {
        InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(cmd).close()
    }

    private fun awaitTrue(timeoutMs: Long, pollMs: Long = 200L, condition: () -> Boolean): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (condition()) return true
            Thread.sleep(pollMs)
        }
        return condition()
    }

    private fun texts(): List<String> {
        val out = mutableListOf<String>()
        val nodes = runCatching {
            rule.onAllNodes(SemanticsMatcher("أي عقدة") { true }).fetchSemanticsNodes()
        }.getOrDefault(emptyList())
        for (n in nodes) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { out.add(it.text) }
            n.config.getOrNull(SemanticsProperties.ContentDescription)?.forEach { out.add(it) }
        }
        return out
    }

    private fun shot(name: String): String? = runCatching {
        val bmp: Bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot() ?: return null
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null), "stress").apply { mkdirs() }
        val f = File(dir, "$name.png")
        FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        f.absolutePath
    }.getOrNull()

    @Before
    fun requireTheEmulator() {
        Assume.assumeTrue(
            "مفيش إيموليتور Firestore على اللانة دي (مفيش حاجة بتسمع على $HOST:$PORT)، فالاختبار " +
                "بيتخطى بسبب مكتوب بدل ما يفشل: من غيره مفيش شبكة تتقفل ولا تتفتح.",
            reachable()
        )
    }

    @Test
    fun theRadioGoingOffKeepsTheScreenAndPutsThePaymentOnDisk() {
        shell("cmd connectivity airplane-mode disable")
        assertTrue(
            "الشبكة مارجعتش قبل ما الاختبار يبدأ — مفيش حالة تتقاس",
            awaitTrue(20_000) { reachable() }
        )

        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        Outbox.init(ctx)
        Outbox.clear()
        Outbox.enqueue(
            "patients", PATIENT_ID,
            mapOf("name" to PATIENT, "phone" to "01000000000", "address" to "", "notes" to ""),
            UID
        )
        Outbox.enqueue(
            "visits", "v-airplane",
            mapOf(
                "patientId" to PATIENT_ID, "price" to 300.0, "discount" to 0.0,
                "date" to LocalDate.now().toString(), "createdAt" to Instant.parse("2026-12-28T09:00:00Z").toString()
            ),
            UID
        )

        val repo = FirestoreRepo(UID, readOnly = false)
        val latch = CountDownLatch(1)
        repo.loadAll { _, _ -> latch.countDown() }
        latch.await(45, TimeUnit.SECONDS)

        val state = AppState(demo = true, initialRepo = repo)
        state.identity = IdentityState.Ready(UID, "doctor@clinic.test", Role.ADMIN, emptyMap())
        state.session.signIn(UID)
        rule.setContent { MaterialTheme { PatientFileScreen(state, PATIENT_ID) } }
        rule.waitForIdle()

        assertTrue(
            "ملف المريض مافتحش قبل ما نقفل الشبكة — الاختبار ماقاسش حاجة. " +
                "اللي على الشاشة: " + texts().take(25),
            awaitTrue(20_000) { texts().any { it.contains(PATIENT) } }
        )

        // ---- الشرط الأول: الراديو المقفول بيقطع الوصول فعلًا ----
        shell("cmd connectivity airplane-mode enable")
        val cut = awaitTrue(30_000) { !reachable() }
        if (!cut) {
            shell("cmd connectivity airplane-mode disable")
            throw AssertionError(
                "LANE PROBLEM: الراديو اتقفل و$HOST:$PORT لسه بيرد — يعني الانقطاع اللي " +
                    "الاختبار محتاجه ماحصلش، ومفيش حكم على التطبيق من التشغيل ده."
            )
        }

        // ---- ٢) الشاشة مابتفرغش ----
        val stillThere = awaitTrue(10_000) { texts().any { it.contains(PATIENT) } }
        shot("airplane-screen")
        assertTrue(
            "الإشارة راحت والشاشة فقدت المريض — العيادة بقت فاضية قدام الدكتور. " +
                "اللي على الشاشة: " + texts().take(25),
            stillThere
        )

        // ---- ٣) دفعة والإشارة مقطوعة: لازم تبقى على القرص ----
        Outbox.remove("payments", "pay-airplane")
        rule.onAllNodes(hasText("+ دفعة")).onFirst().performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("payment_amount").performTextInput("200")
        rule.waitForIdle()
        rule.onAllNodes(hasText("حفظ")).onFirst().performClick()
        rule.waitForIdle()
        val queued = awaitTrue(15_000) { Outbox.pendingIds("payments").isNotEmpty() }
        shot("airplane-after-payment")
        assertTrue(
            "الدفعة اتاخدت والراديو مقفول وهي **مش** في الطابور على القرص — " +
                "يعني اتقالت للدكتور وضاعت. اللي على الشاشة: " + texts().take(25),
            queued
        )

        // ---- ٤) الإشارة ترجع ----
        shell("cmd connectivity airplane-mode disable")
        assertTrue(
            "الراديو اتفتح والشبكة مارجعتش — رجوع الشبكة ماتقاسش",
            awaitTrue(30_000) { reachable() }
        )
        val pending = Outbox.pendingIds("payments")
        shot("airplane-network-back")
        assertTrue(
            "بعد رجوع الشبكة الطابور فيه ${pending.size} دفعة ($pending) — الدفعة اتكررت",
            pending.size <= 1
        )
    }
}
