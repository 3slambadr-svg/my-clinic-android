package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.FirestoreRepo
import com.drbadr.myclinic.core.Outbox
import com.drbadr.myclinic.core.PENDING_COLLECTIONS
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.WriteState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.Instant

/**
 * الشغل اللي في الطابور على الشاشة.
 *
 * ده كان العطل اللي قعد يوم: دفعة اتسجلت والشبكة واقعة، وبعد إعادة التشغيل الشاشة
 * فاضية وهي في الطابور، والدكتور يسجلها تاني. العطل مكانش في الطابور — كان في إن
 * المرآة مابتقراش الطابور خالص بعد أول فتحة.
 *
 * الاختبار بيشتغل على JVM من غير Firebase ومن غير جهاز، زي باقي اختبارات المستودع:
 * `FirestoreRepo` مابيفتحش السحابة غير عند أول قراءة/كتابة، والمسار اللي بيتقاس هنا
 * (التحميل اللي فشل) مابيقراش السحابة أصلاً — بيتنده عليه بالظبط زي ما `loadAll`
 * بينده لما التحميل يفشل. عشان كده النداء بـ reflection على `overlayPending` نفسها،
 * مش نسخة تانية من منطقها: لو الدالة اتشالت أو اتغيّر اسمها، الاختبار ده بيفشل.
 *
 * اللي مش مغطى هنا: طلبات Firestore نفسها (محتاجة جهاز/محاكي)، وشكل الشاشة.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class OfflineOverlayTest {

    private lateinit var ctx: Context
    private val at: Instant = Instant.parse("2026-12-25T13:05:00Z")

    @Before
    fun setUp() {
        ctx = RuntimeEnvironment.getApplication()
        Outbox.init(ctx)
        Outbox.clear()
    }

    /**
     * نفس اللي `loadAll` بيعمله لما التحميل يفشل: كل مجموعة عليها شغل في الطابور.
     *
     * النداء بـ reflection **مقصود، وممنوع «يتنضّف» لبوابة عامة في الإنتاج**: مسار
     * التحميل الفاشل هو المسار الوحيد اللي مفيش فيه بيانات سحابة أصلاً، و`loadAll`
     * نفسها مابتشتغلش في اختبار JVM لأن `FirebaseFirestore.getInstance()` بيرمي من غير
     * تطبيق Firebase متهيّأ. يعني الطريق الوحيد للمسار ده إما خطّاف في الإنتاج (ممنوع)
     * أو reflection. لو حد فتح `overlayPending` أو عملها public عشان الاختبار يبقى أنضف،
     * العطل اللي اتقفل هنا بيرجع من الباب التاني.
     */
    private fun overlayEverything(repo: FirestoreRepo) {
        val m = FirestoreRepo::class.java.getDeclaredMethod("overlayPending", String::class.java)
        m.isAccessible = true
        PENDING_COLLECTIONS.forEach { m.invoke(repo, it) }
    }

    /** الحالة اللي `addPayment` بيسيبها في الطابور لما الكتابة تفشل. */
    private fun queuedPayment(id: String = "pay-9", amount: Double = 150.0) {
        Outbox.enqueue(
            "payments", id,
            mapOf(
                "patientId" to "p1", "amount" to amount, "method" to PayMethod.CASH.label,
                "date" to "2026-12-25", "createdAt" to at.toString(),
                "visitId" to "", "by" to "د/ إسلام"
            ),
            "uid-doctor"
        )
    }

    /**
     * 1) دفعة في الطابور، والتطبيق اتقفل واتفتح، والنت لسه واقع: الدفعة على الشاشة
     * بحقولها اللي اتكتبت، وحالتها QUEUED — مش ACKED ومش مخفية.
     */
    @Test
    fun aQueuedPaymentIsOnScreenWithItsRealStateAfterARestart() {
        queuedPayment()
        // إعادة تشغيل: مستودع جديد وذاكرته فاضية — الطابور هو اللي على الجهاز.
        val repo = FirestoreRepo("uid-doctor", readOnly = false)
        assertTrue("قبل التحميل مفيش صف في المرآة", repo.paymentsOf("p1").isEmpty())

        overlayEverything(repo)

        val pay = repo.paymentsOf("p1").singleOrNull()
        assertEquals("الدفعة لازم تكون على الشاشة", "pay-9", pay?.id)
        assertEquals("المبلغ اللي اتكتب", 150.0, pay!!.amount, 0.001)
        assertEquals("الطريقة اللي اتكتبت", PayMethod.CASH, pay.method)
        assertEquals("المريض اللي اتكتب", "p1", pay.patientId)
        assertEquals(
            "حالتها الحقيقية: لسه في الطابور",
            WriteState.QUEUED, repo.writeState("payments", "pay-9")
        )
    }

    /**
     * 2) التحميل فشل خالص (مفيش نت ومفيش كاش): الشاشة بتوري اللي في الطابور،
     * ومابتخترعش صفوف لمجموعات ملهاش شغل.
     */
    @Test
    fun aFailedLoadStillShowsWhatIsQueued() {
        Outbox.enqueue(
            "bookings", "bk-1",
            mapOf(
                "patientId" to "p1", "patientName" to "سارة", "date" to "2026-12-25",
                "time" to "17:30", "status" to BookingStatus.ARRIVED,
                "price" to 300.0, "serviceName" to "حشو"
            ),
            "uid-doctor"
        )
        queuedPayment()
        val repo = FirestoreRepo("uid-doctor", readOnly = false)
        assertFalse("لسه ماحصلش تحميل", repo.isLoaded())

        overlayEverything(repo)

        assertEquals("الحجز لازم يبان", listOf("bk-1"), repo.bookings().map { it.id })
        assertEquals("اسم صاحب الحجز", "سارة", repo.bookings().first().patientName)
        assertEquals("والدفعة كمان", listOf("pay-9"), repo.paymentsOf("p1").map { it.id })
        assertTrue("مفيش مرضى متخترعين", repo.patients().isEmpty())
        assertTrue("مفيش مصاريف متخترعة", repo.expenses().isEmpty())
        assertTrue("مفيش مستلزمات متخترعة", repo.supplies().isEmpty())
    }

    /**
     * 3) حالة السطر بتتقرا من الطابور، مش من ذاكرة المستودع: نفس السجل، قبل ما يدخل
     * الطابور وبعده وبعد ما يخرج منه — والمسح اللي في الطابور حالته QUEUED برضه.
     */
    @Test
    fun writeStateReadsTheOutbox() {
        val repo = FirestoreRepo("uid-doctor", readOnly = false)
        // «اتحفظ» ادعاء محتاج دليل حالي: المستند لازم يكون جه في تحميل نجح. المستودع
        // ده لسه ماحمّلش حاجة (ومفيش Firebase في تست JVM)، فالسطر ممنوع يقول ACKED —
        // يقول «هيتبعت لما النت يرجع»، ودي مش ادعاء. النص التاني للقاعدة (مستند اتحمّل
        // فعلًا بيقرا ACKED، والتحميل الفاشل بيقرا QUEUED) مقيس في هارنس التكافؤ
        // `cloud_pending.*` و`restart_after_failed_load.*`، لأن بناء تحميل ناجح هنا
        // محتاج `DocumentSnapshot` من SDK حقيقي.
        assertEquals(
            "مفيش تحميل ولا شغل: QUEUED مش ACKED",
            WriteState.QUEUED, repo.writeState("payments", "pay-9")
        )

        queuedPayment()
        assertEquals(
            "بند في الطابور ممنوع يقرا ACKED",
            WriteState.QUEUED, repo.writeState("payments", "pay-9")
        )

        Outbox.remove("payments", "pay-9")
        assertEquals(
            "خرج من الطابور ومفيش تحميل يثبت إن السحابة خدته: لسه QUEUED",
            WriteState.QUEUED, repo.writeState("payments", "pay-9")
        )

        Outbox.enqueueDelete("payments", "pay-9", "uid-doctor")
        assertEquals(
            "مسح في الطابور: لسه مستني",
            WriteState.QUEUED, repo.writeState("payments", "pay-9")
        )
    }
}
