package com.drbadr.myclinic

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.couldNotRead
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.PaymentsScreen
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
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * دفعة في الطابور، والعملية **حيّة**، وبعدها SIGKILL — مش `am force-stop`.
 *
 * الفرق بين ده و`QueuedPaymentRestartTest`: هناك القتل بيجي بعد ما مرحلة seed تخلص
 * والتست راجع، و`am force-stop` كمان بيلغي شغل WorkManager والمنبهات. هنا القتل
 * بيجي والتست **لسه شغال** والعملية عايشة، وبيجي بـ`kill -9` من برّه — يعني موت
 * العملية من غير أي توديع: لا `onDestroy`، لا `onTimeout`، ولا فرصة لأي كتابة
 * معلّقة إنها تخلص.
 *
 * اللي بيتقاس:
 *  1. الدفعة كانت **على القرص** (commit) قبل القتل، مش في الذاكرة.
 *  2. العملية كانت عايشة وقت القتل — الهارنس بيثبت ده بـ`pidof` قبل وبعد.
 *  3. بعد القتل: بند واحد بس في الطابور، بنفس `rev`، وبنفس المبلغ والطريقة.
 *  4. المرآة والشاشة بيقولوا «مستنية» — مش مسددة ومش ضايعة.
 *
 * واللي **مش** بيتقاس هنا، وبيتقال صريح بدل ما يبان أخضر: إن الطابور هيتفرّغ فعلاً
 * بعد كده. في نسخة العرض مفيش سحابة، فالعامل بيرجع `success` من أول سطر ومابيحاولش
 * يبعت، فالفحص ده بيتسجّل NOT-TESTED بسبب مكتوب. على نسخة ليها سحابة بيتحوّل لفحص
 * حقيقي: لازم يكون فيه شغل معلّق في WorkManager يقدر يفرّغ الطابور.
 */
@RunWith(AndroidJUnit4::class)
class QueuedPaymentKillTest {

    companion object {
        private const val UID = "uid-kill-flight"
        private const val PATIENT_ID = "p-kill"
        private const val PAY_ID = "pay-kill-flight"
        private const val MARKER = "kill-flight.txt"

        @BeforeClass
        @JvmStatic
        fun pointAtNothingReal() {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:000000000000:android:kill-flight")
                .setProjectId("demo-clinic")
                .setApiKey("offline-only")
                .build()
            if (FirebaseApp.getApps(ctx).isEmpty()) FirebaseApp.initializeApp(ctx, options)
            // مفيش شبكة: نفس اللي بيحصل على تليفونه في الشارع. مفيش مشروع حقيقي هنا.
            runCatching { Tasks.await(FirebaseFirestore.getInstance().disableNetwork(), 30, TimeUnit.SECONDS) }
        }

        private fun phase(): String =
            InstrumentationRegistry.getInstrumentation().arguments?.getString("phase") ?: ""

        private fun marker(): File =
            File(InstrumentationRegistry.getInstrumentation().targetContext.filesDir, MARKER)
    }

    @get:Rule
    val rule = createComposeRule()

    private val at: Instant = Instant.parse("2026-12-26T21:00:00Z")

    private fun queueAPaymentTheWayAFailedWriteDoes() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        Outbox.init(ctx)
        Outbox.clear()
        // نفس البند اللي `FirestoreRepo.write` بيكتبه في `addOnFailureListener` بالحرف:
        // المريض والدفعة بنفس الحقول، والدفعة بـ`commit()` لأنها فلوس.
        Outbox.enqueue(
            "patients", PATIENT_ID,
            mapOf("name" to "منى", "phone" to "01000000000", "address" to "", "notes" to ""),
            UID
        )
        Outbox.enqueue(
            "payments", PAY_ID,
            mapOf(
                "patientId" to PATIENT_ID, "amount" to 150.0, "method" to PayMethod.CASH.label,
                "date" to LocalDate.now().toString(), "createdAt" to at.toString(),
                "visitId" to "", "by" to "د/ إسلام"
            ),
            UID
        )
    }

    private fun loadOffline(repo: FirestoreRepo) {
        val latch = CountDownLatch(1)
        repo.loadAll { _, _ -> latch.countDown() }
        assertTrue(
            "التحميل ماخلصش في ٣٠ ثانية والشبكة مقفولة — التست مابيقيسش حاجة كده",
            latch.await(30, TimeUnit.SECONDS)
        )
    }

    /**
     * مرحلة arm: الدفعة تتحفظ على القرص، ومحاولة إرسال تبدأ، وبعدها التست **بيستنى
     * القتل**. لو محدش قتله، التست بيفشل — قياس من غير قتل مابيقيسش حاجة.
     */
    @Test
    fun a_armPhaseLeavesAPaymentOnDiskAndWaitsToBeKilled() {
        assumeTrue("مش مرحلة arm — اللانة لازم تشغّلها بـ -e phase arm", phase() == "arm")
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        queueAPaymentTheWayAFailedWriteDoes()

        assertTrue(
            "الدفعة لازم تكون على القرص قبل القتل: الكتابة لازم تكون commit مش apply. " +
                "لو `lastPersistSync` false، فدفعة اتاخدت من مريض ممكن تضيع في نفس الثانية",
            Outbox.lastPersistSync
        )
        assertTrue("الدفعة لازم تكون في الطابور قبل القتل", Outbox.pendingIds("payments").contains(PAY_ID))
        val rev = Outbox.revOf("payments", PAY_ID)
        assertTrue("البند لازم يكون له رقم نسخة", rev > 0)

        // محاولة إرسال: نفس اللي بيحصل بعد كتابة فاشلة. في نسخة العرض مفيش سحابة،
        // فالعامل بيرجع من أول سطر — بنسجّل ده بدل ما نتصور إنه بيحاول.
        val scheduled = runCatching { Outbox.schedule() }.isSuccess

        val pid = android.os.Process.myPid()
        marker().writeText("pid=$pid\nrev=$rev\nscheduled=$scheduled\nat=${System.currentTimeMillis()}\n")
        println("KILL-ARM|ready|pid=$pid|rev=$rev|scheduled=$scheduled|queued=${Outbox.pendingIds("payments")}")

        // بنستنى القتل من برّه. المهلة طويلة عن قصد: الهارنس بيسحب الماركر ويقتل،
        // والوقت ده هو اللي بيخلي القتل يجي والعملية شغالة.
        val deadline = System.currentTimeMillis() + 120_000
        while (System.currentTimeMillis() < deadline) Thread.sleep(100)
        throw AssertionError(
            "محدش قتل العملية في ١٢٠ ثانية — مفيش موت، فمفيش قياس. الماركر: ${marker().absolutePath}"
        )
    }

    /**
     * مرحلة read، في عملية **جديدة** بعد SIGKILL: بند واحد، بنفس النسخة، وبنفس الفلوس،
     * والمرآة والشاشة بيقولوا مستنية.
     */
    @Test
    fun b_readPhaseKeepsExactlyOnePaymentAfterASigkill() {
        assumeTrue("مش مرحلة read — اللانة لازم تشغّلها بـ -e phase read", phase() == "read")
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        Outbox.init(ctx)

        val m = marker()
        assertTrue(
            "ماركر مرحلة arm مش موجود — يعني مفيش دليل إن الدفعة كانت متجهزة قبل القتل. " +
                "من غير الماركر، «البند لسه موجود» ممكن يكون بقايا تشغيل قديم، مش بقاء بعد قتل",
            m.exists()
        )
        val marked = m.readLines().mapNotNull { it.split("=", limit = 2).takeIf { p -> p.size == 2 } }
            .associate { it[0] to it[1] }
        val armedRev = marked["rev"]?.toLongOrNull() ?: -1L
        println("KILL-READ|marker=$marked")

        // 1) بند واحد بالظبط. نسختين لنفس المستند = بعتّه مرتين، وده فلوس.
        val mine = Outbox.all().filter {
            it.optString("collection") == "payments" && it.optString("id") == PAY_ID
        }
        assertEquals(
            "لازم يكون فيه بند واحد بالظبط للدفعة بعد القتل — لقيت ${mine.size}: $mine",
            1, mine.size
        )
        assertEquals(
            "البند اللي في الطابور بعد القتل لازم يكون **نفس** اللي كان قبل القتل (نفس rev)، " +
                "مش بند جديد اتعمل من قراءة تانية",
            armedRev, mine[0].optLong("rev", -2L)
        )
        val fields = mine[0].optJSONObject("fields")!!
        assertEquals("المبلغ لازم يفضل زي ما هو", 150.0, fields.optDouble("amount", -1.0), 0.001)
        assertEquals("وطريقة الدفع", PayMethod.CASH.label, fields.optString("method"))
        assertTrue(
            "الدفعة مافيش عليها علامة مسح — القتل ممنوع يحوّل كتابة لتومبستون",
            !mine[0].optBoolean(Outbox.DELETE)
        )
        assertTrue("والدفعة لازم تفضل مستنية تتبعت", Outbox.pendingIds("payments").contains(PAY_ID))

        // 2) المرآة: الصف مبني من الطابور، وحالته الحقيقية QUEUED.
        val repo = FirestoreRepo(UID, readOnly = false)
        loadOffline(repo)
        assertTrue(
            "قراية كلها من الكاش لازم تتعلّم إنها ناقصة",
            repo.couldNotRead()
        )
        val pay = repo.paymentsOf(PATIENT_ID).singleOrNull()
        assertEquals("الدفعة لازم تكون في المرآة بعد SIGKILL", PAY_ID, pay?.id)
        assertEquals("بمبلغها", 150.0, pay!!.amount, 0.001)
        assertEquals("وبحالتها الحقيقية", WriteState.QUEUED, repo.writeState("payments", PAY_ID))

        // 3) الشاشة: الصف مرسوم، وعلامته «مستني».
        val state = AppState(demo = true, initialRepo = repo)
        state.identity = IdentityState.Ready(UID, "doctor@clinic.test", Role.ADMIN, emptyMap())
        state.session.signIn(UID)
        rule.setContent { MyClinicTheme(dark = false) { PaymentsScreen(state) } }
        rule.waitForIdle()
        rule.onNode(hasText("منى", substring = true)).assertIsDisplayed()
        rule.onNodeWithText("هيتبعت لما النت يرجع").assertIsDisplayed()

        // 4) هل الطابور هيتفرّغ؟ في نسخة العرض لأ (مفيش سحابة)، وبنقولها بدل ما نخليها
        //    تبان خضراء. على نسخة ليها سحابة، الفحص ده حقيقي.
        if (!com.drbadr.myclinic.core.Cloud.configured) {
            println(
                "KILL-READ|NOT-TESTED|will-it-drain|" +
                    "نسخة العرض مالهاش سحابة، فالعامل بيرجع success من أول سطر ومابيحاولش يبعت. " +
                    "«الطابور هيتفرّغ لوحده» مش مقيس هنا، ومسجّل كده مش أخضر."
            )
        } else {
            val infos = androidx.work.WorkManager.getInstance(ctx)
                .getWorkInfosForUniqueWork("outbox").get(30, TimeUnit.SECONDS)
            val pending = infos.filter {
                it.state == androidx.work.WorkInfo.State.ENQUEUED ||
                    it.state == androidx.work.WorkInfo.State.RUNNING ||
                    it.state == androidx.work.WorkInfo.State.BLOCKED
            }
            assertTrue(
                "الدفعة في الطابور ومفيش شغل معلّق في WorkManager يفرّغها — يعني هتفضل " +
                    "«هيتبعت لما النت يرجع» لحد ما حد يكتب حاجة تانية. الحالات: " +
                    infos.joinToString { it.state.name },
                pending.isNotEmpty()
            )
        }
        println("KILL-READ|ok|$PAY_ID|rev=$armedRev|amount=150.0|state=QUEUED")
    }
}
