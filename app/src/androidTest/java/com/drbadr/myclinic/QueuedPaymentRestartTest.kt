package com.drbadr.myclinic

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.couldNotRead
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.PaymentsScreen
import org.junit.BeforeClass
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * الدفعة اللي في الطابور بعد **موت العملية** — الحاجة الوحيدة اللي الهارنس مش قادر يثبتها.
 *
 * الهارنس على JVM بيعمل مستودع جديد في نفس العملية، فبيمتحن التحويل من الطابور للمرآة.
 * اللي مابيمتحنهوش: إن الطابور نفسه (SharedPreferences) بيفضل على الجهاز بعد ما النظام
 * بيقتل التطبيق، وإن العملية الجديدة بتبنيه من جديد. المحاكي هو المكان الوحيد اللي فيه
 * موت عملية حقيقي؛ `ActivityScenario.recreate()` مش موت ومابيثبتش حاجة.
 *
 * ## الموت نفسه بيتقاس، مش بيتفترض
 *
 * أول تشغيل على اللانة طلع `KILL-MEASURED-NOTHING`: `am instrument` بتخلص وبتموت هي
 * والعملية معاها، فـ`am force-stop` بعدها مالقاش حاجة يقتلها. يعني «الطابور عاش بعد
 * الموت» كان كلام عن عملية ماتت لوحدها، مش عن قتل مقيس.
 *
 * دلوقتي: seed بتسجّل pidها في نفس ملف الطابور، واللانة بتفتح التطبيق بعدها (عملية
 * حية)، وبعدين `am force-stop`، وبعدين read. وread بتفشل في تلات حالات:
 *   1. مفيش pid مسجّل → مفيش دفن، مفيش موت يتقاس.
 *   2. pid الدفن = pid العملية اللي بتقرا → التطبيق مارجعش، الفحص في نفس العملية.
 *   3. `/proc/<pid الدفن>` لسه موجود → العملية القديمة عايشة، القتل ماضربش.
 * لو التلاتة عدّوا، الموت حصل فعلاً والطابور عدّاه — ودي الحاجة اللي بنقيسها.
 *
 * ## اللي اللانة لازم توفره (ومش موجود دلوقتي)
 * 1. **تشغيلين للـ instrumentation، وبينهم `adb shell am force-stop com.drbadr.myclinic.demo`**:
 *      adb shell am instrument -w -e phase seed -e class com.drbadr.myclinic.QueuedPaymentRestartTest \
 *          com.drbadr.myclinic.demo.test/androidx.test.runner.AndroidJUnitRunner
 *      adb shell am force-stop com.drbadr.myclinic.demo
 *      adb shell am instrument -w -e phase read -e class com.drbadr.myclinic.QueuedPaymentRestartTest \
 *          com.drbadr.myclinic.demo.test/androidx.test.runner.AndroidJUnitRunner
 *    اللانة الحالية بتشغّل `connectedDemoAndroidTest` مرة واحدة، فالتستات هنا بتتقفز
 *    بـ `assumeTrue` بدل ما تفشل. تشغيل واحد من غير `-e phase` = مفيش فحص، وده مكتوب
 *    في الرسالة نفسها، مش سايبينه يبان كأنه نجح.
 * 2. مفيش سيرفر مطلوب: الشبكة بتتقفل بـ `disableNetwork()` فالسحابة بتفشل زي ما بتفشل
 *    على تليفونه في الشارع، ومفيش أي كتابة بتوصل مشروع حقيقي.
 *
 * ## الشاشة، مش المستودع بس
 * الفحص في مرحلة read بيبص على الشاشة نفسها كمان: `PaymentsScreen` بترسم الصف
 * وعلامته «هيتبعت لما النت يرجع». الفحص ده **أحمر على الشجرة اللي قبل تغيير الشاشة**
 * ومقصود: الشاشة كانت بتبص على `isReady()` (= `isLoaded()`) وبتكتب «البيانات ما اتحمّلتش
 * من السحابة» و**مابترسمش أي سطر** لما التحميل يفشل. الصف في المرآة مش صف على الشاشة.
 */
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class QueuedPaymentRestartTest {

    companion object {
        private const val UID = "uid-queued-restart"
        private const val PATIENT_ID = "p-restart"
        private const val PAY_ID = "pay-restart"

        @BeforeClass
        @JvmStatic
        fun pointAtNothingReal() {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:000000000000:android:queued-restart")
                .setProjectId("demo-clinic")
                .setApiKey("offline-only")
                .build()
            if (FirebaseApp.getApps(ctx).isEmpty()) FirebaseApp.initializeApp(ctx, options)
            // نفس اللي بيحصل على تليفونه في الشارع: مفيش شبكة. مفيش مشروع حقيقي هنا.
            runCatching { Tasks.await(FirebaseFirestore.getInstance().disableNetwork(), 30, TimeUnit.SECONDS) }
        }

        private fun phase(): String =
            InstrumentationRegistry.getArguments().getString("phase") ?: ""

        /** نفس ملف الطابور: pid العملية اللي دفنت الشغل. */
        private const val PREFS = "outbox"
        private const val PID_KEY = "seed_pid"
    }

    @get:Rule
    val rule = createComposeRule()

    private val at: Instant = Instant.parse("2026-12-25T13:05:00Z")

    private fun queueAPayment() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        Outbox.init(ctx)
        Outbox.clear()
        // المريض والدفعة بنفس الحقول اللي `addPatient` و`addPayment` بيكتبوها لما
        // الكتابة تفشل. الطابور هو المدخل هنا؛ مسار الكتابة→الطابور مقيس في الهارنس
        // (بلوك P) وفي اختبارات الوحدة، واللي بيتقاس هنا هو البقاء بعد موت العملية.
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

    /** تحميل بيفشل زي ما بيفشل من غير نت. بيرجع نجح/فشل بدل ما يعلّق. */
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

    /** الشاشة اللي الدكتور بيبص عليها، على نفس المستودع اللي التست بيقيسه. */
    private fun renderPayments(repo: FirestoreRepo) {
        val state = AppState(demo = true, initialRepo = repo)
        state.identity = IdentityState.Ready(UID, "doctor@clinic.test", Role.ADMIN, emptyMap())
        state.session.signIn(UID)
        rule.setContent { MyClinicTheme(dark = false) { PaymentsScreen(state) } }
        rule.waitForIdle()
    }

    /**
     * المرحلة 1: دفعة بتدخل الطابور، وبعدها اللانة بتقتل العملية.
     * التست مابيقتلش نفسه — `am force-stop` من برّه هو اللي بيعمل كده.
     */
    @Test
    fun a_seedPhasePutsAPaymentInTheQueue() {
        assumeTrue("مش مرحلة seed — اللانة لازم تشغّلها بـ -e phase seed", phase() == "seed")
        queueAPayment()
        assertTrue("الدفعة لازم تكون في الطابور قبل القتل", Outbox.pendingIds("payments").contains(PAY_ID))
        assertTrue("والمريض كمان", Outbox.pendingIds("patients").contains(PATIENT_ID))
        // الـ pid اللي بيتقاس عليه الموت في المرحلة التانية. من غيره «بعد إعادة التشغيل»
        // كلام مش مقيس — وده بالظبط اللي اللانة لقيته أول مرة.
        val me = android.os.Process.myPid()
        InstrumentationRegistry.getInstrumentation().targetContext
            .getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)
            .edit().putInt(PID_KEY, me).commit()
        println("QUEUED-RESTART: seed pid=$me — اللانة لازم تفتح التطبيق، تقتله بـ am force-stop، وبعدين read")
    }

    /**
     * المرحلة 2، في عملية **جديدة**: الطابور لسه على الجهاز، والصف بيتبني منه وحالته
     * QUEUED. ده اللي مفيش اختبار على JVM يقدر يقوله.
     */
    @Test
    fun b_readPhaseShowsTheRowAfterARealRestart() {
        assumeTrue("مش مرحلة read — اللانة لازم تشغّلها بـ -e phase read", phase() == "read")
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        Outbox.init(ctx)

        // الأول: الموت حصل فعلاً؟ من غير التلاتة دول، أي كلام عن «بقاء» مش مقيس.
        val me = android.os.Process.myPid()
        val seedPid = ctx.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)
            .getInt(PID_KEY, -1)
        assertTrue(
            "مفيش pid للدفن (seedPid=$seedPid): مرحلة seed ماشتغلتش أو ماسجلتش نفسها، " +
                "فمفيش موت عملية مقيس — والفحص ده كله عن الموت",
            seedPid > 0
        )
        assertTrue(
            "الفحص شغال في نفس العملية اللي دفنت (pid=$me): التطبيق مارجعش، فالطابور " +
                "ماعدّاش على موت عملية أصلاً",
            seedPid != me
        )
        assertFalse(
            "العملية اللي دفنت (pid=$seedPid) لسه عايشة: am force-stop ماضربش على عملية حية، " +
                "فالفحص بيقيس نفس العملية مش عملية جديدة",
            java.io.File("/proc/$seedPid").exists()
        )
        println("QUEUED-RESTART: موت مقيس — seed pid=$seedPid، read pid=$me")

        assertTrue(
            "الطابور مافيش فيه الدفعة بعد موت العملية — يا إما العملية ماتت قبل ما تكتب، " +
                "أو SharedPreferences مابيفضلوش، وده بالظبط اللي التست ده موجود عشانه",
            Outbox.pendingIds("payments").contains(PAY_ID)
        )

        val repo = FirestoreRepo(UID, readOnly = false)
        // الشبكة مقفولة، وفايرستور بيرد على `get()` من الكاش المحلي **بنجاح**. يعني
        // `loaded` بيبقى true والقراية ناقصة — والفحص القديم هنا كان بيعتبر ده فشل
        // (`assertFalse(loadOffline(repo))`)، وده كان بيوصف تطبيق سحابي مش تطبيق
        // الدكتور: التليفون هو الأصل والسحابة للاسترجاع. اللي بيتقاس بدله: التطبيق
        // يقول إن القراية ناقصة بدل ما يعرض عيادة فاضية كأنها الحقيقة.
        loadOffline(repo)
        assertTrue(
            "قراية كلها من الكاش لازم تتعلّم إنها ناقصة — من غير كده قايمة فاضية " +
                "بتتقري «عيادة فاضية» مش «مش قادر أقرا»",
            repo.couldNotRead()
        )

        val pay = repo.paymentsOf(PATIENT_ID).singleOrNull()
        assertEquals("الدفعة لازم تكون في المرآة بعد إعادة التشغيل", PAY_ID, pay?.id)
        assertEquals("بمبلغها اللي اتكتب", 150.0, pay!!.amount, 0.001)
        assertEquals("وبطريقتها", PayMethod.CASH, pay.method)
        assertEquals("وحالتها الحقيقية", WriteState.QUEUED, repo.writeState("payments", PAY_ID))
        println("QUEUED-RESTART: العملية الجديدة شافت الدفعة ${pay.id} بحالة ${repo.writeState("payments", PAY_ID)}")

        // والشاشة: الصف مرسوم، وعلامته بتقول إنه مستني — مش صف مسدد. والصف ده
        // موجود **رغم** إن القراية ناقصة، لأن اللي في الطابور بيتحط فوق القايمة.
        renderPayments(repo)
        rule.onNode(hasText("منى", substring = true)).assertIsDisplayed()
        rule.onNodeWithText("هيتبعت لما النت يرجع").assertIsDisplayed()
        rule.onNode(hasText("مفيش نت ومفيش حاجة محفوظة", substring = true)).assertIsDisplayed()
    }

    /**
     * الضابط السلبي: نفس العملية الجديدة، بس الطابور اتفضّى (يعني الشغل اتبعت خلاص).
     * الصف ممنوع يبقى موجود، والحالة ممنوعة تكون QUEUED — وإلا يبقى التست اللي فوق
     * بيعدّي على ثابت، مش على قراءة.
     */
    @Test
    fun c_readPhaseWithoutTheQueueShowsNothingQueued() {
        assumeTrue("مش مرحلة read — اللانة لازم تشغّلها بـ -e phase read", phase() == "read")
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        Outbox.init(ctx)
        // الشغل اتبعت: الطابور فضي، والسجل مش على الشاشة كحاجة مستنية.
        Outbox.clear()

        val repo = FirestoreRepo(UID, readOnly = false)
        // نفس قراية المرحلة اللي فوق بالحرف — والفرق الوحيد إن الطابور فضي.
        loadOffline(repo)
        assertTrue(
            "الضابط ده بيقيس إن الشاشة بتفرّق بين «مفيش صفوف» و«مش قادر أقرا» — " +
                "ولو couldNotRead رجعت false يبقى القراية نجحت فعلاً والفحص مالوش معنى",
            repo.couldNotRead()
        )

        assertTrue(
            "الطابور فاضي، فمافيش صف يتخترع من العدم",
            repo.paymentsOf(PATIENT_ID).isEmpty()
        )
        assertEquals(
            "سجل مش في الطابور ومش متأكد من السحابة ممنوع يقرا QUEUED — ده اللي بيمسك " +
                "`writeState` لو رجعت لثابت",
            WriteState.ACKED, repo.writeState("payments", PAY_ID)
        )

        // والشاشة: سطر الخطأ بيقول الحقيقة، ومفيش صف مستني بيتخترع.
        renderPayments(repo)
        rule.onNode(hasText("مفيش نت ومفيش حاجة محفوظة", substring = true)).assertIsDisplayed()
        rule.onNodeWithText("هيتبعت لما النت يرجع").assertDoesNotExist()
    }
}
