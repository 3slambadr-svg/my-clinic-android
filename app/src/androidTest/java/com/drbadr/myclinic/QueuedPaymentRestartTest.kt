package com.drbadr.myclinic

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.printToString
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.couldNotRead
import com.drbadr.myclinic.core.loadError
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
 * دلوقتي: seed بتسجّل pidها في نفس ملف الطابور، **وبتفضل عايشة** (`-e hold`) لحد ما
 * `gate/queued-payment-kill.sh` تقتلها بـ `am force-stop`، وبعدها read في عملية جديدة.
 * يعني اللي اتقتل هي **نفس العملية اللي كتبت الدفعة** — مش عملية تانية اتفتحت مخصوص
 * عشان تتقتل، لأن قتل عملية مافيهاش الكتابة مابيقولش حاجة عن الكتابة.
 * وread بتفشل في تلات حالات:
 *   1. مفيش pid مسجّل → مفيش دفن، مفيش موت يتقاس.
 *   2. pid الدفن = pid العملية اللي بتقرا → التطبيق مارجعش، الفحص في نفس العملية.
 *   3. `/proc/<pid الدفن>` لسه موجود → العملية القديمة عايشة، القتل ماضربش.
 * لو التلاتة عدّوا، الموت حصل فعلاً والطابور عدّاه — ودي الحاجة اللي بنقيسها.
 *
 * ## اللي اللانة بتوفره
 * `gate/queued-payment-kill.sh` (بيتنادى من `gate/device-lane.sh` على lane الـ api34-small):
 *      adb shell am instrument -r -e phase seed -e hold 90000 -e class ...
 *          (من غير `-w`: العملية تفضل عايشة بعد ما تكتب)
 *      # اللانة تستنى seed_pid في shared_prefs/outbox.xml، وتشوف الدفعة على القرص،
 *      # وتأكد إن العملية الحية هي نفس الـ pid ده، وبعدين تقتل
 *      adb shell am force-stop com.drbadr.myclinic.demo
 *      adb shell am instrument -w -r -e phase read -e class ...
 *    والحكم من `results/queued/verdict.txt`، وكل سبب فشل باسمه في `reasons.txt`.
 *    تشغيل واحد من غير `-e phase` (زي `connectedDemoAndroidTest`) = التستات دي بتتقفز
 *    بـ `assumeTrue`، وده مكتوب في الرسالة نفسها، مش سايبينه يبان كأنه نجح.
 * مفيش سيرفر مطلوب: الشبكة بتتقفل بـ `disableNetwork()` فالسحابة بتفشل زي ما بتفشل
 * على تليفونه في الشارع، ومفيش أي كتابة بتوصل مشروع حقيقي.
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

        /**
         * تطبيق فايربيز **باسمه**، مش الافتراضي.
         *
         * الافتراضي في نفس اللين ممكن يكون اتفتح قبل التست ده على المشروع الحقيقي
         * (`MainActivity` بينادي `Cloud.init`)، و`getApps().isEmpty()` مش حارس: أول
         * ما تطبيق تاني يفتح الافتراضي، `initializeApp(ctx, options)` بترجّع الموجود
         * وساعتها كل النداءات بتروح لمشروع مش بتاعنا. وباسم، التست بيملك مثيله
         * ومحدش بيشاركه، و`FirestoreRepo` بياخده بالحقن.
         */
        private const val APP_NAME = "queued-restart"

        @Volatile
        private var app: FirebaseApp? = null

        /** قاعدة بيانات التست: مثيل التطبيق المسمّى، ومابيترجعش الافتراضي أبدًا. */
        fun testDb(): FirebaseFirestore = FirebaseFirestore.getInstance(
            app ?: error("تطبيق «$APP_NAME» ماتعملش — @BeforeClass ماشتغلتش")
        )

        @BeforeClass
        @JvmStatic
        fun pointAtNothingReal() {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:000000000000:android:queued-restart")
                .setProjectId("demo-clinic")
                .setApiKey("offline-only")
                .build()
            app = FirebaseApp.getApps(ctx).firstOrNull { it.name == APP_NAME }
                ?: FirebaseApp.initializeApp(ctx, options, APP_NAME)
            // نفس اللي بيحصل على تليفونه في الشارع: مفيش شبكة. مفيش مشروع حقيقي هنا.
            runCatching { Tasks.await(testDb().disableNetwork(), 30, TimeUnit.SECONDS) }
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

    /**
     * **الدفعة من المسار الحقيقي، مش من الطابور على طول** (طلب الأب ٢/١: «أثبتها
     * أو انفيها باختبار حقيقي، مش بقراءة كود»).
     *
     * قبل كده الفانكشن دي كانت بتنادي `Outbox.enqueue` بنفسها، فالفحص كان بيقول
     * «الطابور عاش بعد الموت» وهو أصلاً اللي حطّ الدفعة في الطابور — يعني كان
     * بيعدّي على الكود المكسور برضه. العيب الحقيقي: `writePaymentGuarded` كانت
     * بتكتب في السحابة الأول وتنادي `Outbox.enqueue` في `addOnFailureListener`
     * بس. في الأوفلاين فايرستور **مابيفشلش** — بيدبّر الكتابة في الذاكرة وخلاص،
     * فمفيش فشل، فمفيش طابور، والتطبيق يتقتل = الدفعة تضيع.
     *
     * دلوقتي المريض والدفعة بيتكتبوا بالـAPI اللي الشاشة بتنادي عليه بالظبط،
     * والشبكة مقفولة. اللي بيتقاس بعدها: الدفعة على **القرص** قبل أي قتل.
     */
    private fun queueAPaymentThroughTheRealPath() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        Outbox.init(ctx)
        Outbox.clear()
        val repo = FirestoreRepo(
            UID, readOnly = false, canBrowsePatients = true, injectedDb = testDb()
        )
        repo.addPatient(Patient(id = PATIENT_ID, name = "منى", phone = "01000000000"))
        repo.addPayment(
            Payment(
                id = PAY_ID, patientId = PATIENT_ID, amount = 150.0,
                method = PayMethod.CASH, at = at, recordedBy = "د/ إسلام"
            )
        )
    }

    /**
     * علامة مرحلة على القرص. المرحلة بتتكتب **قبل** حكمها، فاللانة تعرف من الملف
     * الأخير اللي اتكتب فين وقف الفحص: القراية نفسها، ولا علم القراية الناقصة،
     * ولا بيانات الطابور. من غيرها كل فشل بيتسمّى «الطابور ضاع» وهو ممكن يكون
     * حاجة تانية خالص — حصل مرتين في ليلة واحدة.
     */
    private fun stage(ctx: android.content.Context, name: String, text: String) {
        runCatching {
            val dir = java.io.File(ctx.filesDir, "queued").apply { mkdirs() }
            java.io.File(dir, name).writeText(text + "\n")
        }
    }

    /**
     * صورة الشاشة وشجرة الـ semantics في ملفات التطبيق.
     *
     * بتتنادى وقت الفشل بس: «الصف مش ظاهر» لازم يبقى معاها الشكل اللي المستخدم
     * شايفه، والشجرة اللي بتقول الصف موجود فين وقياسه كام — الاتنين من غير
     * سكرين شوت بيبقوا تخمين. الفشل هنا مايبلعش الفشل الأصلي: كل حاجة runCatching.
     */
    private fun captureScreen(ctx: android.content.Context, name: String) {
        val dir = java.io.File(ctx.filesDir, "queued").apply { mkdirs() }
        runCatching {
            java.io.File(dir, "$name-semantics.txt").writeText(
                rule.onRoot(useUnmergedTree = true).printToString(maxDepth = Int.MAX_VALUE)
            )
        }
        runCatching {
            val shot = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            if (shot != null) {
                java.io.File(dir, "$name-screen.png").outputStream().use {
                    shot.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
                }
                shot.recycle()
            }
        }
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
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        queueAPaymentThroughTheRealPath()
        // **دي الجملة اللي بتفضح العيب القديم.** على الكود اللي كان فيه
        // `enqueue` في `addOnFailureListener` بس، الجملتين دول كانوا بيفشلوا:
        // الشبكة مقفولة، فايرستور مابيرجعش فشل، فالطابور بيفضل فاضي — والدفعة
        // في الذاكرة بس، وأول موت للعملية بيودّيها.
        assertTrue(
            "الدفعة مش على القرص بعد `addPayment` والشبكة مقفولة — يعني في الذاكرة " +
                "بس، وأي موت للعملية بيودّيها (ده العيب ٢/١ بالظبط)",
            Outbox.pendingIds("payments").contains(PAY_ID)
        )
        assertTrue("والمريض كمان", Outbox.pendingIds("patients").contains(PATIENT_ID))
        // **دليل القرص بيتكتب من فك التشفير، مش بالبحث عن الـid في `outbox.xml`.**
        // الطابور مشفّر بمفتاح Keystore، فالبحث النصي في الملف كان بيقول «مش على
        // القرص» على كود سليم. السكربت بيقرا الملف ده بدل ما يخمّن.
        stage(
            ctx, "on-disk-before.txt",
            "payment=" + Outbox.pendingIds("payments").contains(PAY_ID) +
                " patient=" + Outbox.pendingIds("patients").contains(PATIENT_ID) +
                " count=" + Outbox.pendingCount(UID)
        )
        // الـ pid اللي بيتقاس عليه الموت في المرحلة التانية. من غيره «بعد إعادة التشغيل»
        // كلام مش مقيس — وده بالظبط اللي اللانة لقيته أول مرة.
        val me = android.os.Process.myPid()
        InstrumentationRegistry.getInstrumentation().targetContext
            .getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)
            .edit().putInt(PID_KEY, me).commit()
        println("QUEUED-RESTART: seed pid=$me — العملية دي لازم تتقتل وهي عايشة، وبعدين read")

        // العملية اللي كتبت الطابور تفضل عايشة لحد ما اللانة تقتلها.
        //
        // من غير كده `am instrument` بتخلص والعملية بتموت لوحدها، و`am force-stop`
        // بعدها مابيلاقيش حاجة يقتلها — وده بالظبط اللي طلع KILL-MEASURED-NOTHING:
        // «الطابور عاش بعد الموت» كان كلام عن موت طبيعي، مش عن قتل. القتل لازم يضرب
        // على **نفس العملية** اللي كتبت الدفعة، وهي شايلاها في الذاكرة وعلى القرص.
        //
        // القتل مش بيخلّي التست يرجّع حاجة: العملية بتختفي. اللي بيوصل لآخر السطر ده
        // يعني محدش قتلها، وساعتها الفحص كله مالوش معنى ولازم يقول كده.
        val holdMs = InstrumentationRegistry.getArguments().getString("hold")?.toLongOrNull() ?: 0L
        if (holdMs > 0L) {
            val until = System.currentTimeMillis() + holdMs
            while (System.currentTimeMillis() < until) Thread.sleep(200)
            throw AssertionError(
                "KILL-NEVER-ARRIVED: العملية اللي كتبت الطابور فضلت عايشة $holdMs مللي ثانية " +
                    "ومحدش قتلها — مفيش قتل، فمفيش حكم على الطابور"
            )
        }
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

        // العلامة بتتكتب **قبل** الحكم: لو الحكم فشل، السكربت لازم يعرف الفرق بين
        // «الدفعة اختفت من الطابور» و«التست ماشتغلتش» — وده اللي الملف ده بيقوله.
        stage(
            ctx, "on-disk-after.txt",
            "payment=" + Outbox.pendingIds("payments").contains(PAY_ID) +
                " count=" + Outbox.pendingCount(UID)
        )
        assertTrue(
            "الطابور مافيش فيه الدفعة بعد موت العملية — يا إما العملية ماتت قبل ما تكتب، " +
                "أو SharedPreferences مابيفضلوش، وده بالظبط اللي التست ده موجود عشانه",
            Outbox.pendingIds("payments").contains(PAY_ID)
        )

        // نفس اللي `App.kt:760` بيعمله: `canBrowsePatients = ready.can("patients")`.
        // من غيرها `patients()` بترجع **فاضية** (FirestoreRepo.kt:496) والشاشة بتبني
        // سطورها من `patients()` (PaymentsScreen.kt:111) — فالصف مابيتعملش خالص،
        // و`performScrollTo` بتقول «مفيش عقدة» وتتقري «صف بمساحة صفر». ده كان سبب
        // الفشل الحقيقي، مش التخطيط.
        val repo = FirestoreRepo(
            UID, readOnly = false, canBrowsePatients = true, injectedDb = testDb()
        )
        // الشبكة مقفولة، والرد على `get()` بيتغيّر حسب الجهاز: جهاز شاف السحابة قبل
        // كده بيرد من الكاش المحلي **بنجاح** (`isFromCache=true`)، وجهاز نضيف مالقاش
        // كاش **بيفشل**. الاتنين قراية ناقصة، والفحص القديم كان بيعتبر الأول فشل
        // (`assertFalse(loadOffline(repo))`) وبيتطلب نص رسالة واحد — وده كان بيوصف
        // تطبيق سحابي مش تطبيق الدكتور: التليفون هو الأصل والسحابة للاسترجاع.
        // اللي بيتقاس: التطبيق يقول إن القراية ناقصة بأي شكل، بدل ما يعرض عيادة
        // فاضية كأنها الحقيقة.
        val loaded = loadOffline(repo)
        stage(ctx, "stage-load.txt", "loaded=$loaded couldNotRead=${repo.couldNotRead()}")
        // **القراية الناقصة ليها شكلين، والفحص كان بيقبل واحد بس.**
        // `couldNotRead()` معناها بالحرف «كله جه من الكاش وصفر سطور» — يعني الجهاز شاف
        // السحابة قبل كده مرة، وبعدين قفل النت. الشكل التاني: مفيش كاش أصلاً، فالقراية
        // **بتفشل** (`lastError != null`) و`couldNotRead()` بترجع false بالتصميم.
        //
        // على المحاكي الشكل التاني هو اللي بيحصل دايمًا: التست بيبني تطبيق فايربيز باسمه
        // ومشروع مش حقيقي (`pointAtNothingReal`)، فكل قراية بترجع فشل. يعني الشرط القديم
        // (`assertTrue(repo.couldNotRead())`) **مستحيل يعدّي على جهاز نضيف**، وكان بيقف
        // قبل سطر الصف بأربعة سطور — واللي بيتقري «الصف مش بيتسحب» وهو «التست ماوصلش ليه».
        //
        // اللي بيتقاس هنا بدله: القراية **ناقصة بأي شكل**، وده اللي الشاشة بتوعى بيه
        // (`if (!ready || couldNotRead)`). الشكل «كله من الكاش» نفسه مقيس في الهارنس
        // على JVM (بلوك G و L) — هناك الكاش بيتحكم فيه، وهنا لأ.
        val shape = when {
            !repo.isLoaded() -> "failed"
            repo.couldNotRead() -> "cache-only"
            else -> "full"
        }
        stage(
            ctx, "read-shape.txt",
            "shape=$shape loaded=$loaded isLoaded=${repo.isLoaded()} " +
                "couldNotRead=${repo.couldNotRead()} error=${repo.loadError()}"
        )
        assertTrue(
            "الشبكة مقفولة والقراية طلعت كاملة (shape=$shape) — التست مش بيقيس الحالة " +
                "اللي بيدّعيها، فأي حكم بعده مالوش معنى",
            shape != "full"
        )

        val pay = repo.paymentsOf(PATIENT_ID).singleOrNull()
        assertEquals("الدفعة لازم تكون في المرآة بعد إعادة التشغيل", PAY_ID, pay?.id)
        assertEquals("بمبلغها اللي اتكتب", 150.0, pay!!.amount, 0.001)
        assertEquals("وبطريقتها", PayMethod.CASH, pay.method)
        assertEquals("وحالتها الحقيقية", WriteState.QUEUED, repo.writeState("payments", PAY_ID))
        println("QUEUED-RESTART: العملية الجديدة شافت الدفعة ${pay.id} بحالة ${repo.writeState("payments", PAY_ID)}")

        // علامة على القرص للمرحلة: البيانات اتقرت. من غيرها اللانة مابتفرقش بين
        // «الطابور ضاع بعد القتل» و«الشاشة ماعرضتش الصف» — والاتنين حكايتين مختلفتين،
        // وأول تشغيل (52031017980) اتكتب عنه «الطابور ضاع» وهو كان موجود ومقروء.
        stage(ctx, "read-data-ok.txt",
            "payment=${pay.id} amount=${pay.amount} state=${repo.writeState("payments", PAY_ID)}")

        // والشاشة: الصف مرسوم، وعلامته بتقول إنه مستني — مش صف مسدد. والصف ده
        // موجود **رغم** إن القراية ناقصة، لأن اللي في الطابور بيتحط فوق القايمة.
        renderPayments(repo)
        // سطر «مفيش نت» بيتقاس **قبل** السحب: هو فوق القايمة، والسحب لتحت بيطلعه من
        // الشاشة على 384x592dp — فطلبه بعد السحب كان بيتناقض مع طلب إن الصف يبان.
        //
        // والنص اللي بيتطلب هو اللي الشكلين بيتشاركوا فيه («اتأكد من النت»)، مش نص واحد
        // منهم: الشاشة بتقول «مفيش نت ومفيش حاجة محفوظة» في حالة الكاش، و«البيانات ما
        // اتحمّلتش من السحابة» في حالة الفشل — والاتنين معناهم واحد للدكتور، والاتنين
        // بيقولوا له يتأكد من النت. طلب نص واحد منهم كان بيخلّي الفحص يعدّي على جهاز
        // واحد بس ويحمرّ على التاني من غير عيب في التطبيق.
        rule.onNode(hasText("اتأكد من النت", substring = true)).assertIsDisplayed()
        // وبعدين الصف: بيتسحب ليه، وبيتقاس **حجمه من التخطيط** وبعده **ظهوره**.
        try {
            // التاج شرطي (`writeStateOf(...) != ACKED`)، فلو الحالة بقت ACKED في نص التست
            // الصف بيختفي من الشجرة، و`performScrollToNode` بيرمي «node not found» — واللي
            // بيتقري «الصف مش مرسوم» وهو في الحقيقة «الصف اتبعت فمابقاش مستني». الرسالة
            // بتقول الحالة بنفسها، فالفرق بين الحالتين يبقى في اللوج مش في تخمين اللي بيقرا.
            val writeStateNow = repo.writeState("payments", PAY_ID)
            val scrolled = runCatching {
                rule.onNodeWithTag("payments_list").performScrollToNode(hasTestTag("queued_row"))
            }
            if (scrolled.isFailure) {
                org.junit.Assert.fail(
                    "الصف المستني مش في الشجرة. حالة الكتابة دلوقتي $writeStateNow — " +
                        "التاج بيتحط بس لما الحالة تبقى غير ACKED، فلو الحالة اتغيّرت في نص " +
                        "التست فالفشل ده معناه «الصف اتبعت» مش «الصف مش مرسوم». " +
                        "الخطأ الأصلي: ${scrolled.exceptionOrNull()?.message}"
                )
            }
            rule.waitForIdle()
            val row = rule.onNodeWithTag("queued_row").fetchSemanticsNode()
            // `size` هو مقاس التخطيط، مش `boundsInRoot`: الاتنين مش حاجة واحدة.
            // `boundsInRoot` **مقصوصة على الجذر**، فالصف اللي تحت الطية بيرجع 0x0
            // وهو متحطّ بمقاسه الكامل — وده اللي خلّى «مساحة صفر» تتكتب عن صف سليم.
            //
            // والرقم بيتكتب في ملف مرحلة، مش في `println` بس: `println` بيروح لوجكات
            // ومابيوصلش لستريام `am instrument` (الرن 52317028225 طبع «العملية الجديدة
            // شافت الدفعة» وماطبعش سطرَي الحجم)، والملف بيتسحب في الأرتيفاكت.
            val rowSize = row.size
            val rowVisible = row.boundsInRoot
            // **القياس لازم يقول على أنهي شاشة.** «الصف ظاهر» على تابلت مش دليل على إنه
            // ظاهر على 384x592dp، واللانة اللي بتشغّل التست ده بتتقري كأنها قاست الشاشة
            // الصغيرة. فمقاس النافذة بيتكتب في نفس السطر مع مقاس الصف واللستة، والحكم
            // اللي تحت بيتقاس على اللي اتكتب ده — مش على الشاشة اللي اللانة فاكرة نفسها فيها.
            val density = ctx.resources.displayMetrics.density
            val windowPx = rule.onRoot().fetchSemanticsNode().size
            val listSize = rule.onNodeWithTag("payments_list").fetchSemanticsNode().size
            val floorPx = Math.round(48f * density)
            stage(
                ctx, "queued-row.txt",
                "window=${windowPx.width}x${windowPx.height}px " +
                    "(${(windowPx.width / density).toInt()}x${(windowPx.height / density).toInt()}dp) " +
                    "list=${listSize.width}x${listSize.height}px " +
                    "size=${rowSize.width}x${rowSize.height}px " +
                    "visible=${rowVisible.width}x${rowVisible.height}px"
            )
            // `stage` بتلف الكتابة في runCatching، فملف مرحلة فاشل بيسيب التست يعدّي وهو
            // فاكر إنه سجّل دليل. اللانة بتقرا الملف ده كدليل، فغيابه لازم يبان هنا بالاسم
            // مش هناك كـ«الصف ماتقاسش».
            assertTrue(
                "ملف المرحلة queued-row.txt ماتكتبش — التست مش ساجّل دليل، واللانة بتقرا الملف ده",
                java.io.File(java.io.File(ctx.filesDir, "queued"), "queued-row.txt").isFile
            )
            println("QUEUED-ROW: size=${rowSize.width}x${rowSize.height}px")
            assertTrue(
                "الصف متحطّ بمساحة ${rowSize.width}x${rowSize.height}px — لازم يبقى له عرض وارتفاع",
                rowSize.width > 0 && rowSize.height > 0
            )
            // الأرضية اللي الصف بيدّعيها (48dp) بتتقاس بالبكسل، مش «أكبر من صفر»: صف
            // بارتفاع ٣px بيعدّي «أكبر من صفر» وهو مش صف حد يقدر يدوس عليه.
            assertTrue(
                "ارتفاع الصف ${rowSize.height}px أقل من الأرضية 48dp = ${floorPx}px",
                rowSize.height >= floorPx
            )
            // ونفس الحاجة في العرض: صف متلمّ لصفر عرض موجود في الشجرة وبلا معنى على الشاشة.
            assertTrue(
                "عرض الصف ${rowSize.width}px من ${listSize.width}px — مش واخد عرض اللستة",
                rowSize.width * 2 >= listSize.width
            )
            // وبعد السحب لازم يبقى **ظاهر**: الجزء المقصوص منه على الشاشة مش فاضي.
            println("QUEUED-ROW: visible=${rowVisible.width}x${rowVisible.height}px")
            assertTrue(
                "بعد السحب الصف لسه مش ظاهر — الظاهر منه ${rowVisible.width}x${rowVisible.height}px",
                rowVisible.width > 0f && rowVisible.height > 0f
            )
            rule.onNode(hasText("منى", substring = true)).assertIsDisplayed()
            rule.onNodeWithText("هيتبعت لما النت يرجع").assertIsDisplayed()
        } catch (e: AssertionError) {
            // الصف مش ظاهر ومش بيتسحب ليه: الصورة وشجرة الشجرة هما الدليل، ومن
            // غيرهم «الصف مش ظاهر» تخمين. اللانة بتسحبهم من files/queued.
            captureScreen(ctx, "payments")
            throw e
        }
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

        // نفس مستودع المرحلة اللي فوق بالحرف، بما فيه `canBrowsePatients` — الضابط
        // مالوش معنى لو المستودع مش نفس المستودع.
        val repo = FirestoreRepo(
            UID, readOnly = false, canBrowsePatients = true, injectedDb = testDb()
        )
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
        // `writeState` مش ضابط: لسجل مش عارفه بترجع QUEUED افتراضي، وده مقصود
        // (`FirestoreRepo.kt`: «مش عارفين حاجة عنه … بنقول التانية»). أول تشغيل
        // للقتل (52031017980) وقع هنا: الطابور فاضي والمرآة فاضية، و`writeState`
        // رجعت QUEUED لأنها مش عارفة السجل — مش لأن فيه كتابة معلّقة.
        // فالضابط على اللي بيتقاس فعلاً: المرآة فاضية، والاسم مش على الشاشة.

        // والشاشة: سطر الخطأ بيقول الحقيقة، ومفيش صف مستني بيتخترع.
        renderPayments(repo)
        rule.onNode(hasText("مفيش نت ومفيش حاجة محفوظة", substring = true)).assertIsDisplayed()
        rule.onNodeWithText("هيتبعت لما النت يرجع").assertDoesNotExist()
        rule.onNode(hasText("منى", substring = true)).assertDoesNotExist()
    }
}
