package com.drbadr.myclinic

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.PaymentsScreen
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * سطر الدفعة: **المبلغ مالوش يتزنق** مهما كان طول اسم المريض.
 *
 * الصف كان `SpaceBetween` من غير `weight`، و`Row` بيقيس اللي مالوش `weight` الأول:
 * الاسم بياخد اللي هو عايزه، والمبلغ بيتقاس بالباقي — وعلى شاشة ٣٨٤dp باسم طويل
 * الباقي بيبقى صفر. سطر فلوس من غير فلوس.
 *
 * الإصلاح: `weight(1f, fill = false)` على الاسم، فالمبلغ بيتقاس **الأول** بالعرض
 * الكامل ومايقدرش الاسم ياخد منه ولا بكسل، والاسم بياخد قدّ حاجته لما يبقى فاضل مكان
 * (`fill = false` = الشكل القديم بالحرف على الخط العادي).
 *
 * ## إزاي بيتقاس
 * نفس الشاشة، نفس الدفعة، نفس الجهاز — والفرق الوحيد طول الاسم. عرض المبلغ لازم
 * يفضل **هو هو**. مفيش رقم سحري ومفيش «أكبر من صفر»: لو الاسم قدر ياخد من المبلغ
 * بكسل واحد، الرقمين هيختلفوا والفحص بيحمرّ. والرقمين بيتكتبوا في ملف مرحلة عشان
 * الأرتيفاكت يقول على أنهي شاشة اتقاسوا.
 *
 * مش محتاج لانة معيّنة ولا قتل عملية: بيمشي على أي جهاز، وأقوى ما يكون على أضيق
 * شاشة في اللانّات (api34-small، ٣٨٤dp).
 */
@RunWith(AndroidJUnit4::class)
class PaymentsRowAmountTest {

    companion object {
        private const val APP_NAME = "payments-row-amount"
        private const val UID = "uid-row-amount"
        private const val PATIENT_ID = "p-row-amount"
        private const val PAY_ID = "pay-row-amount"
        private const val AMOUNT = 150.0

        /** اسم عادي — ده الضابط: عرض المبلغ في الحالة العادية. */
        private const val SHORT_NAME = "منى"

        /**
         * اسم عيلة كامل، ٤٥ حرف. على ٣٨٤dp وعرض الصف ٣٣٢dp (بعد هوامش الصندوق)
         * الاسم ده لوحده بياخد عرض الصف، فقبل الإصلاح المبلغ بياخد صفر.
         */
        private const val LONG_NAME = "أحمد محمود عبد الرحمن السيد عبد الله الششتاوي"

        @Volatile
        private var app: FirebaseApp? = null

        fun testDb(): FirebaseFirestore = FirebaseFirestore.getInstance(
            app ?: error("تطبيق «$APP_NAME» ماتعملش — @BeforeClass ماشتغلتش")
        )

        /**
         * تطبيق فايربيز باسمه على مشروع مش حقيقي، والشبكة مقفولة — نفس اللي بيعمله
         * `QueuedPaymentRestartTest`: التست مابيلمسش مشروع العيادة ولا الإنترنت.
         */
        @BeforeClass
        @JvmStatic
        fun pointAtNothingReal() {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:000000000000:android:payments-row-amount")
                .setProjectId("demo-clinic")
                .setApiKey("offline-only")
                .build()
            app = FirebaseApp.getApps(ctx).firstOrNull { it.name == APP_NAME }
                ?: FirebaseApp.initializeApp(ctx, options, APP_NAME)
            runCatching { Tasks.await(testDb().disableNetwork(), 30, TimeUnit.SECONDS) }
        }
    }

    @get:Rule
    val rule = createComposeRule()

    private val at: Instant = Instant.parse("2026-12-25T13:05:00Z")

    @Test
    fun theAmountKeepsItsWidthWhenTheNameGrows() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        Outbox.init(ctx)

        // (١) الاسم العادي: عرض المبلغ هنا هو المرجع.
        seedQueue(SHORT_NAME)
        val repo = FirestoreRepo(UID, readOnly = false, canBrowsePatients = true, injectedDb = testDb())
        loadOffline(repo)
        val state = AppState(demo = true, initialRepo = repo)
        state.identity = IdentityState.Ready(UID, "doctor@clinic.test", Role.ADMIN, emptyMap())
        state.session.signIn(UID)
        rule.setContent { MyClinicTheme(dark = false) { PaymentsScreen(state) } }
        rule.waitForIdle()
        val shortAmount = rule.onNodeWithTag("row_amount", useUnmergedTree = true).fetchSemanticsNode().size.width
        val shortRow = rule.onNodeWithTag("queued_row").fetchSemanticsNode().size.height

        // (٢) نفس الدفعة بنفس المعرّف، والاسم بقى ٤٥ حرف. مفيش أي حاجة تانية اتغيّرت.
        seedQueue(LONG_NAME)
        loadOffline(repo)
        state.bumpRevision()
        rule.waitForIdle()
        val longAmount = rule.onNodeWithTag("row_amount", useUnmergedTree = true).fetchSemanticsNode().size.width
        val longRow = rule.onNodeWithTag("queued_row").fetchSemanticsNode().size.height

        val density = ctx.resources.displayMetrics.density
        val window = rule.onNodeWithTag("payments_list").fetchSemanticsNode().size
        val floorPx = Math.round(48f * density)
        stage(
            ctx, "row-amount.txt",
            "window=${(window.width / density).toInt()}x${(window.height / density).toInt()}dp " +
                "amount_short=${shortAmount}px amount_long=${longAmount}px " +
                "row_short=${shortRow}px row_long=${longRow}px floor48dp=${floorPx}px"
        )

        assertTrue(
            "عرض المبلغ اتغيّر مع طول الاسم: قصير=${shortAmount}px طويل=${longAmount}px — " +
                "يعني الاسم بياخد من مساحة المبلغ، وده سطر فلوس من غير فلوس",
            longAmount == shortAmount
        )
        assertTrue("المبلغ عرضه ${longAmount}px — لازم يبقى له عرض", longAmount > 0)
        assertTrue(
            "ارتفاع الصف بالاسم الطويل ${longRow}px أقل من الأرضية 48dp = ${floorPx}px",
            longRow >= floorPx
        )
        assertTrue(
            "ارتفاع الصف بالاسم العادي ${shortRow}px أقل من الأرضية 48dp = ${floorPx}px",
            shortRow >= floorPx
        )
    }

    /** المريض والدفعة في الطابور — نفس حقول `addPatient`/`addPayment` لما الكتابة تفشل. */
    private fun seedQueue(name: String) {
        Outbox.clear()
        Outbox.enqueue(
            "patients", PATIENT_ID,
            mapOf("name" to name, "phone" to "01000000000", "address" to "", "notes" to ""),
            UID
        )
        Outbox.enqueue(
            "payments", PAY_ID,
            mapOf(
                "patientId" to PATIENT_ID, "amount" to AMOUNT, "method" to PayMethod.CASH.label,
                "date" to LocalDate.now().toString(), "createdAt" to at.toString(),
                "visitId" to "", "by" to "د/ إسلام"
            ),
            UID
        )
    }

    /**
     * قراية والشبكة مقفولة: بترجع فاشلة (مفيش كاش على جهاز نضيف)، واللي في الطابور
     * بيتحط فوق القايمة — فالسطر بيترسم. اللي بيتقاس هنا السطر، مش القراية.
     */
    private fun loadOffline(repo: FirestoreRepo) {
        val latch = CountDownLatch(1)
        repo.loadAll { _, _ -> latch.countDown() }
        assertTrue(
            "التحميل ماخلصش في ٣٠ ثانية والشبكة مقفولة — التست مابيقيسش حاجة كده",
            latch.await(30, TimeUnit.SECONDS)
        )
    }

    /** علامة مرحلة على القرص: الأرتيفاكت لازم يقول الأرقام والشاشة اللي اتقاست. */
    private fun stage(ctx: android.content.Context, name: String, text: String) {
        runCatching {
            val dir = java.io.File(ctx.filesDir, "queued").apply { mkdirs() }
            java.io.File(dir, name).writeText(text + "\n")
        }
    }
}
