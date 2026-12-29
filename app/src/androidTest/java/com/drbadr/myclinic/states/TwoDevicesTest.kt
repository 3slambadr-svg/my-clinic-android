package com.drbadr.myclinic.states

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.patients.PatientFileScreen
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * **جهازين على نفس المريض**: المساعد بياخد الـ300 على تليفونه، والدكتور بيسجّل نفس الـ300
 * على تليفونه في نفس اللحظة.
 *
 * ده السيناريو اللي بيخسّر فلوس في عيادة فيها أكتر من جهاز: المريض بيدفع مرة،
 * والبرنامج بيسجّل مرتين — أو الشاشة بتوريه رصيد قديم فياخد تاني.
 *
 * اللي بيقيسه: بعد ما الجهاز التاني يسجّل الدفعة، الدكتور بيسجّل نفس المبلغ من غير ما
 * يعمل تحديث. الحكم على **السيرفر**: لازم تبقى دفعة واحدة للمريض، مش اتنين.
 *
 * «الجهاز التاني» هنا عميل تاني على نفس إيموليتور الفايرستور (زي `LiveRefreshTest`)،
 * مش جهاز حقيقي — والفرق مكتوب في التقرير، مش مخفي.
 */
class TwoDevicesTest {

    companion object {
        private const val HOST = "10.0.2.2"
        private const val PORT = 8080
        private const val PROJECT = "demo-clinic"
        private const val UID = "uid-two-devices"
        private const val PEER_APP = "peer-two-devices"
        private const val PATIENT_ID = "p-two-devices"
        private const val VISIT_ID = "v-two-devices"
        private const val PATIENT = "منى"
        private const val PHONE = "01000000000"
        private const val AMOUNT = 300.0

        @Volatile
        private var peerDb: FirebaseFirestore? = null

        private fun reachable(): Boolean = runCatching {
            Socket().use { it.connect(InetSocketAddress(HOST, PORT), 700) }
            true
        }.getOrDefault(false)

        @BeforeClass
        @JvmStatic
        fun pointAtTheEmulator() {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val options = FirebaseOptions.Builder()
                .setApplicationId("1:000000000000:android:two-devices")
                .setProjectId(PROJECT)
                .setApiKey("emulator-only")
                .build()
            if (FirebaseApp.getApps(ctx).isEmpty()) FirebaseApp.initializeApp(ctx, options)
            runCatching { FirebaseFirestore.getInstance().useEmulator(HOST, PORT) }
        }
    }

    @get:Rule
    val rule = createComposeRule()

    @Before
    fun requireTheEmulator() {
        Assume.assumeTrue(
            "مفيش إيموليتور Firestore على اللانة دي (مفيش حاجة بتسمع على $HOST:$PORT)، " +
                "فالاختبار بيتخطى بسبب مكتوب بدل ما يفشل.",
            reachable()
        )
    }

    /** الجهاز التاني: تطبيق فايربيز باسمه، على نفس الإيموليتور. */
    private fun peer(): FirebaseFirestore {
        peerDb?.let { return it }
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val options = FirebaseOptions.Builder()
            .setApplicationId("1:000000000000:android:peer-two-devices")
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

    private fun awaitTrue(timeoutMs: Long, pollMs: Long = 250L, condition: () -> Boolean): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (condition()) return true
            Thread.sleep(pollMs)
        }
        return condition()
    }

    /**
     * النافذة: قد إيه التطبيق بياخد لحد ما يشوف دفعة الجهاز التاني.
     *
     * الرقم ده هو اللي بيحوّل «ممكن يتحاسب مرتين» من كلام إلى مخاطرة مقاسة: لو ٤٠ مللي
     * يبقى نظريًا، ولو ثانيتين يبقى تليفونين على المكتب وواحد بياخد الفلوس.
     */
    private fun measureWindowMs(): Long {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val patient = "p-window"
        val clinic = peer().collection("clinics").document("main2")
        val now = Instant.now().toString()
        runCatching {
            Tasks.await(clinic.collection("payments").document("pay-window").delete(), 10, TimeUnit.SECONDS)
            Tasks.await(
                clinic.collection("patients").document(patient)
                    .set(mapOf("name" to "سلمى", "phone" to "01000000009", "address" to "", "notes" to "", "createdAt" to now)),
                10, TimeUnit.SECONDS
            )
            Tasks.await(
                clinic.collection("visits").document("v-window")
                    .set(mapOf("patientId" to patient, "price" to 150.0, "discount" to 0.0, "date" to LocalDate.now().toString(), "createdAt" to now)),
                10, TimeUnit.SECONDS
            )
        }
        val repo = FirestoreRepo(UID, readOnly = false)
        // **المستمع بيتفتح لما `onLiveChange` يبقى مش null** (`attachLive` بترجع فورًا
        // لو null). المستودع العريان ده كان بيقيس من غير ولا مستمع، فالرقم كان `-1`
        // بحكم الهارنس مش بحكم التطبيق (٢٩/١٢، مرتين).
        repo.onLiveChange = {}
        val latch = CountDownLatch(1)
        repo.loadAll { _, _ -> latch.countDown() }
        latch.await(45, TimeUnit.SECONDS)
        check(repo.liveAttached()) { "المستمعين مافتحوش — الرقم مالوش معنى" }
        // ---- تشخيص ٢٩/١٢: إيه اللي المستمع متسجل عليه، وهل بيرد أصلًا ----
        // السؤال اللي الرقم `-1` مابيردش عليه: المستمع فتح (الفحص فوق عدّى) والنافذة
        // لسه -1. فبنسجل تلات حاجات: الاستعلام اللي التطبيق بناه (الحقل والحد واليوم)،
        // وكل لقطة بتوصل لمستمع تحكّم على نفس الاستعلام وبنفس نسخة فايرستور، وهل
        // الدفعة وصلت السيرفر أصلًا.
        val day = LocalDate.now()
        val bound = day.minusDays(7).toString()
        val control = java.util.Collections.synchronizedList(mutableListOf<String>())
        val controlReg = FirebaseFirestore.getInstance()
            .collection("clinics").document("main2").collection("payments")
            .whereGreaterThanOrEqualTo("date", bound)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    control.add("ERR:" + (err.message ?: ""))
                } else {
                    control.add("snap:" + (snap?.documents?.size ?: -1) +
                        (snap?.documents?.joinToString(",") { it.id + "@" + (it.get("date") ?: "?") }?.let { "[" + it + "]" } ?: ""))
                }
            }
        val started = System.currentTimeMillis()
        runCatching {
            Tasks.await(
                clinic.collection("payments").document("pay-window")
                    .set(
                        mapOf(
                            "patientId" to patient, "amount" to 150.0, "method" to "كاش",
                            // `date` مش تزيين: نافذة الدفعات في التطبيق بتستعلم
                            // `whereGreaterThanOrEqualTo("date", …)`، ومستند بلا `date`
                            // مستحيل يرجع من المستمع — فالرقم كان `-1` بحكم المستند
                            // اللي الهارنس كتبه، مش بحكم التطبيق (٢٩/١٢).
                            "date" to LocalDate.now().toString(),
                            "at" to now, "createdAt" to now
                        )
                    ),
                10, TimeUnit.SECONDS
            )
        }
        var window = -1L
        while (System.currentTimeMillis() - started < 30_000) {
            if (runCatching { repo.balance(patient) <= 0.0 }.getOrDefault(false)) {
                window = System.currentTimeMillis() - started
                break
            }
            Thread.sleep(20)
        }
        val serverHas = runCatching {
            Tasks.await(clinic.collection("payments").document("pay-window").get(), 10, TimeUnit.SECONDS).exists()
        }.getOrDefault(false)
        runCatching { controlReg.remove() }
        // **قناة تانية للتشخيص.** الملف اللي السكربت بيسحبه طلع فيه سطر النافذة بس في
        // رنّين متتاليين، فالسطور مش بتوصل. اللوجكات بتتسحب لكل تست بالاسم، فبنكتب
        // نفس السطور هناك كمان — والقناة اللي توصل هي اللي هتتحاكم.
        runCatching {
            android.util.Log.w(
                "TwoDevices",
                "diag day=" + day + " bound=" + bound + " attached=" + repo.liveAttached() +
                    " server_has=" + serverHas + " control=" + control.joinToString("|") +
                    " mirror=" + runCatching {
                        repo.paymentsOf(patient).joinToString(",") { it.id + ":" + it.amount }
                    }.getOrDefault("ERR") +
                    " balance=" + runCatching { repo.balance(patient) }.getOrDefault(-1.0) +
                    // **الرقم في السطر نفسه.** الملف اللي السكربت بيسحبه وصل ناقص في
                    // رنّين، واللوجات بتتسحب ومابتمسحش — فالرقم لازم يبقى هنا كمان.
                    " window_ms=" + window
            )
        }
        runCatching {
            val dir = File(ctx.filesDir, "stress").apply { mkdirs() }
            // **التشخيص في نفس الملف اللي السكربت بيسحبه.** `two-devices-diag.txt` لوحده
            // مااتسحبش خالص في رن 52426993036 — السكربت بيسحب أسماء بعينها، والملف
            // الجديد مكانش فيها، فالتشخيص كله ضاع مع الرن.
            File(dir, "two-devices-window.txt").writeText("live_refresh_window_ms=" + window + "\n" +
                buildString {
                    appendLine("day=" + day + " bound=" + bound + " field=date limit=2000")
                    appendLine("listener_attached=" + repo.liveAttached())
                    appendLine("server_has_payment=" + serverHas)
                    appendLine("control_events=" + control.joinToString(" | "))
                    appendLine("mirror_payments=" + runCatching {
                        repo.paymentsOf(patient).joinToString(",") { it.id + ":" + it.amount }
                    }.getOrDefault("ERR"))
                    appendLine("balance=" + runCatching { repo.balance(patient) }.getOrDefault(-1.0))
                }
            )
        }
        return window
    }

    private fun paymentsOnServer(): Int = runCatching {
        Tasks.await(
            FirebaseFirestore.getInstance()
                .collection("clinics").document("main2").collection("payments")
                .whereEqualTo("patientId", PATIENT_ID).get(),
            10, TimeUnit.SECONDS
        ).documents.size
    }.getOrDefault(-1)

    @Test
    fun theSamePaymentTakenOnBothDevicesIsChargedOnce() {
        val clinic = peer().collection("clinics").document("main2")
        val now = Instant.now().toString()
        val today = LocalDate.now().toString()

        // الحالة اللي على السيرفر قبل أي حد يلمس حاجة: مريض وعليه زيارة 300.
        runCatching {
            Tasks.await(clinic.collection("payments").document("pay-peer").delete(), 10, TimeUnit.SECONDS)
            Tasks.await(clinic.collection("payments").document("pay-doctor").delete(), 10, TimeUnit.SECONDS)
            Tasks.await(
                clinic.collection("patients").document(PATIENT_ID)
                    .set(mapOf("name" to PATIENT, "phone" to PHONE, "address" to "", "notes" to "", "createdAt" to now)),
                10, TimeUnit.SECONDS
            )
            Tasks.await(
                clinic.collection("visits").document(VISIT_ID)
                    .set(
                        mapOf(
                            "patientId" to PATIENT_ID, "price" to AMOUNT, "discount" to 0.0,
                            "date" to today, "createdAt" to now
                        )
                    ),
                10, TimeUnit.SECONDS
            )
        }
        assertTrue(
            "السيرفر ماتظبطش (الإيموليتور شغال بس الكتابة فشلت) — مفيش حالة تتقاس",
            paymentsOnServer() == 0
        )

        // النافذة الأول، وقبل أي سباق: قد إيه التطبيق المفتوح بياخد لحد ما يشوف دفعة
        // الجهاز التاني. الرقم ده مستقل عن نتيجة السباق، وهو اللي بيقول السباق ده
        // نظري ولا حقيقي.
        val window = measureWindowMs()

        // الدكتور بيفتح التطبيق: بيقرا 300 على المريض.
        val repo = FirestoreRepo(UID, readOnly = false)
        // من غير الكولباك مفيش مستمع خالص (`attachLive` بترجع فورًا لو null)، فالشاشة
        // اللي الاختبار بيقيس عليها مالهاش مستمع أصلًا — والنتيجة تبقى عن الهارنس.
        repo.onLiveChange = { }
        val latch = CountDownLatch(1)
        repo.loadAll { _, _ -> latch.countDown() }
        latch.await(45, TimeUnit.SECONDS)
        assertEquals(
            "المريض مش في المرآة برصيد 300 قبل ما نبدأ — الاختبار ماقاسش حاجة",
            300.0, repo.balance(PATIENT_ID), 0.001
        )

        val state = AppState(demo = true, initialRepo = repo)
        state.identity = IdentityState.Ready(UID, "doctor@clinic.test", Role.ADMIN, emptyMap())
        state.session.signIn(UID)
        rule.setContent { MaterialTheme { PatientFileScreen(state, PATIENT_ID) } }
        rule.waitForIdle()

        // ---- الجهاز التاني بياخد الـ300 ----
        runCatching {
            Tasks.await(
                clinic.collection("payments").document("pay-peer")
                    .set(
                        mapOf(
                            "patientId" to PATIENT_ID, "amount" to AMOUNT, "method" to "كاش",
                            // نفس السبب: العميل التاني بيكتب بنفس شكل التطبيق
                            // (`FirestoreRepo.addPayment` بيكتب `date` يوم بصيغة ISO).
                            "date" to today,
                            "at" to now, "createdAt" to now, "recordedBy" to "assistant"
                        )
                    ),
                10, TimeUnit.SECONDS
            )
        }

        // ---- الدكتور بيسجّل نفس الـ300 من غير تحديث ----
        val filled = PaymentPath.openAndFill(rule, "300")
        assertTrue("حوار الدفعة مافتحش — مفيش حاجة اتقاست", filled)
        PaymentPath.save(rule)

        // التطبيق بياخد لحظة يستقبل التحديث ويرفض. الحكم بعدها على السيرفر.
        awaitTrue(20_000) { paymentsOnServer() >= 1 }

        val count = paymentsOnServer()
        assertEquals(
            "المريض دفع 300 مرة واحدة، والسيرفر عنده " + count + " دفعة. " +
                "الجهاز التاني سجّل الدفعة والدكتور سجّل نفسها — " +
                "المريض اتحاسب " + count + " مرات على نفس الفلوس. " +
                "نافذة التحديث المقاسة: " + window + " مللي.",
            1, count
        )
    }
}
