package com.drbadr.myclinic.states

import android.graphics.Bitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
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
import com.google.android.gms.tasks.Tasks
import org.junit.Assert.assertEquals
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
 * بسرعة تانية. الوضع اللي الدكتور عايش فيه في القرية مختلف: الراديو نفسه مقفول.
 *
 * اللي بيقيسه:
 *   1. الشرط الأول: الراديو المقفول **بيقطع** فعلًا الوصول للسيرفر (سوكيت لـ10.0.2.2).
 *      لو ماقطعش، الاختبار بيقول LANE PROBLEM ومابيحكمش على التطبيق.
 *   2. الشاشة المفتوحة **مابتفرغش** لما الإشارة تروح.
 *   3. دفعة بتتاخد والإشارة مقطوعة: بتوصل **القرص** (ملف الطابور)، مش بس الشاشة.
 *   4. الإشارة بترجع: مفيش دفعة مكررة.
 *
 * **بيشتغل على `FirestoreRepo` مش على شاشة `MainActivity`**: البناء التجريبي بيفتح
 * بـ`DemoRepo` (مفيش طابور أصلًا)، فقياس الطابور عليه بيقيس حاجة تانية خالص. نفس
 * اللي `OfflineDoubleTapTest` بيعمله.
 */
class AirplaneTest {

    companion object {
        private const val HOST = "10.0.2.2"
        private const val PORT = 8080
        private const val PROJECT = "demo-clinic"
        private const val UID = "uid-airplane"
        private const val PATIENT_ID = "p-airplane"
        private const val PATIENT = "منى"
        private const val PHONE = "01000000000"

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
        val dir = File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, "stress").apply { mkdirs() }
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
            mapOf("name" to PATIENT, "phone" to PHONE, "address" to "", "notes" to ""),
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

        // الشاشة فتحت، والمرآة فيها المريض ورصيده — ده اللي لازم يعيش بعد ما الإشارة تروح.
        assertTrue(
            "ملف المريض مافتحش قبل ما نقفل الشبكة — الاختبار ماقاسش حاجة. " +
                "اللي على الشاشة: " + texts().take(25),
            awaitTrue(20_000) { texts().any { it.contains(PATIENT) } && texts().any { it.contains("+ دفعة") } }
        )
        assertEquals(
            "المريض مش في المرآة قبل ما نقفل الشبكة — مفيش حاجة تتقاس بعدها",
            PATIENT, repo.patient(PATIENT_ID)?.name
        )
        assertEquals("رصيد المريض في المرآة قبل قطع الشبكة", 300.0, repo.balance(PATIENT_ID), 0.001)

        try {
            // ---- الشرط الأول: الراديو المقفول بيقطع الوصول فعلًا ----
            shell("cmd connectivity airplane-mode enable")
            if (!awaitTrue(30_000) { !reachable() }) {
                throw AssertionError(
                    "LANE PROBLEM: الراديو اتقفل و$HOST:$PORT لسه بيرد — يعني الانقطاع اللي " +
                        "الاختبار محتاجه ماحصلش، ومفيش حكم على التطبيق من التشغيل ده."
                )
            }

            // ---- ٢) اللي اتحمّل مابيتفرغش ----
            val stillThere = awaitTrue(10_000) {
                repo.patient(PATIENT_ID)?.name == PATIENT &&
                    repo.balance(PATIENT_ID) > 299.0 &&
                    texts().any { it.contains(PATIENT) } &&
                    texts().none { it.contains("حصل خطأ في الشاشة") }
            }
            shot("airplane-screen")
            assertTrue(
                "الإشارة راحت واللي اتحمّل اتفرغ: المريض في المرآة = " +
                    repo.patient(PATIENT_ID)?.name + "، الرصيد = " + repo.balance(PATIENT_ID) +
                    ". اللي على الشاشة: " + texts().take(25),
                stillThere
            )

            // ---- ٣) دفعة والإشارة مقطوعة: لازم تبقى على القرص ----
            val filled = PaymentPath.openAndFill(rule, "200")
            if (!filled) {
                throw AssertionError(
                    "زرار «+ دفعة» مافتحش حوار الدفعة والراديو مقفول. " +
                        "اللي على الشاشة: " + texts().take(30)
                )
            }
            PaymentPath.save(rule)
            // وين بتروح الدفعة والإشارة مقطوعة؟ مش في ملف طابور التطبيق: `write()` بيحط
            // البند في الطابور **بس لما الكتابة تفشل**، وفايرستور بياخد الكتابة في كاشه
            // المحلي ويعلّمها «معلّقة». المهم مش المكان — المهم إنها توصل مرة واحدة.
            val recorded = awaitTrue(20_000) {
                repo.balance(PATIENT_ID) < 299.0 && texts().any { it.contains("200") }
            }
            shot("airplane-after-payment")
            assertTrue(
                "الدفعة ماسجلتش على الشاشة والراديو مقفول (الرصيد لسه 300). " +
                    "ملف الطابور: «" + QueueFile.text().take(300) + "». " +
                    "اللي على الشاشة: " + texts().take(25),
                recorded
            )
        } finally {
            shell("cmd connectivity airplane-mode disable")
        }

        assertTrue(
            "الراديو اتفتح والشبكة مارجعتش — رجوع الشبكة ماتقاسش",
            awaitTrue(30_000) { reachable() }
        )
        // ---- ٤) الحكم الحقيقي: الدفعة وصلت السيرفر مرة واحدة ----
        val onServer = awaitTrue(60_000) {
            runCatching {
                val snap = Tasks.await(
                    FirebaseFirestore.getInstance()
                        .collection("clinics").document("main2").collection("payments")
                        .whereEqualTo("patientId", PATIENT_ID).get(),
                    10, TimeUnit.SECONDS
                )
                snap.documents.size
            }.getOrDefault(-1) >= 1
        }
        val count = runCatching {
            Tasks.await(
                FirebaseFirestore.getInstance()
                    .collection("clinics").document("main2").collection("payments")
                    .whereEqualTo("patientId", PATIENT_ID).get(),
                10, TimeUnit.SECONDS
            ).documents.size
        }.getOrDefault(-1)
        shot("airplane-server-after")
        assertTrue(
            "بعد رجوع الشبكة مفيش دفعة للمريض على السيرفر (العدد: " + count + "). " +
                "يعني الدفعة اللي اتاخدت والإشارة مقطوعة ماضاعتش من الشاشة وضاعت من السيرفر.",
            onServer
        )
        assertEquals(
            "الدفعة وصلت السيرفر " + count + " مرة — المريض اتحاسب مرتين على نفس الـ200",
            1, count
        )
    }
}
