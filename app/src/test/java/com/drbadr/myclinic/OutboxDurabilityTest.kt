package com.drbadr.myclinic

import com.drbadr.myclinic.core.Outbox
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * الدفعة لازم تكون على القرص قبل ما الشاشة تقول «اتسجلت».
 *
 * `Outbox` كان بيكتب بـ`apply()` في كل الحالات. `apply()` بترجع فورًا والكتابة بتحصل
 * بعدين، والخروج العادي بيستنّى الكتابة — لكن `am force-stop` وموت العملية من نظام
 * الذاكرة مابيستنّوش. اللي بيضيع من حجز أو مريض بيتكتب تاني؛ اللي بيضيع من دفعة هو
 * كاش اتاخد من مريض ومش هيتعوّض.
 *
 * ## اللي الاختبار ده بيقيسه فعلاً، واللي مابيقيسهوش
 * `SharedPreferences.apply()` في Robolectric بتخلص قبل ما الدالة ترجع، فقراءة
 * الطابور بعد `enqueue` **بتنجح في الحالتين** — يعني الاختبار ده لو قاس القراءة بس
 * كان هيبقى أخضر على الكود المكسور، وهو بالظبط نوع الفحص اللي بيطمّن على الفاضي.
 * اللي بيفرق هنا إننا بنقيس **اللي اتنادى**: `Outbox.lastPersistSync` بتتحط من
 * `persist` نفسها، فلو حد رجّع `apply()` للدفعات الاختبار بيسقط.
 *
 * البقاء الحقيقي بعد موت العملية مابيتقاسش إلا على جهاز، وده `QueuedPaymentRestartTest`
 * ووظيفته — بشرط إن قتل العملية هناك يثبت إنه قتل حاجة.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class OutboxDurabilityTest {

    @Before
    fun setUp() {
        Outbox.init(RuntimeEnvironment.getApplication())
        Outbox.clear()
    }

    private fun fields(amount: Double) = mapOf<String, Any?>(
        "patientId" to "p1", "amount" to amount, "method" to "كاش",
        "date" to "2026-12-26", "by" to "د/ إسلام"
    )

    @Test
    fun aQueuedPaymentIsWrittenSynchronously() {
        Outbox.enqueue("payments", "pay1", fields(300.0), "uid1")
        assertTrue(
            "الدفعة اتكتبت بـapply() — الكتابة بتتأجل، واللي بيتأجل ممكن يضيع مع موت العملية",
            Outbox.lastPersistSync
        )
        assertTrue("والدفعة نفسها في الطابور", Outbox.pendingIds("payments").contains("pay1"))
    }

    @Test
    fun aQueuedBookingStaysOnTheFastPath() {
        Outbox.enqueue("bookings", "bk1", mapOf("patientId" to "p1", "date" to "2026-12-26"), "uid1")
        assertFalse(
            "الحجز اتحوّل لكتابة متزامنة — ده بيبطّأ كل كتابة من غير ما يحمي حاجة: الحجز بيتكتب تاني",
            Outbox.lastPersistSync
        )
        assertTrue(Outbox.pendingIds("bookings").contains("bk1"))
    }

    @Test
    fun aQueuedPaymentDeleteIsWrittenSynchronously() {
        Outbox.enqueue("payments", "pay2", fields(50.0), "uid1")
        Outbox.enqueueDelete("payments", "pay2", "uid1")
        assertTrue(
            "مسح دفعة اتكتب بـapply() — المسح اللي بيضيع معناه دفعة ترجع وتتحسب مرتين",
            Outbox.lastPersistSync
        )
    }

    /**
     * ملاحظة على التست ده تحديدًا: **مابيقيسش** إن الكتابة متزامنة. `apply()` في
     * Robolectric بتخلص قبل ما الدالة ترجع، فالقراءة بتنجح على الكود المكسور كمان.
     * اللي بيفرق هو `lastPersistSync` فوق. السطر ده هنا عشان اللي يقرا الملف ما يفترضش
     * إن القراءة هي الفحص.
     */
    @Test
    fun theQueueIsReadableFromAFreshPreferencesInstance() {
        Outbox.enqueue("payments", "pay3", fields(75.0), "uid1")
        val fresh = RuntimeEnvironment.getApplication()
            .getSharedPreferences("outbox", android.content.Context.MODE_PRIVATE)
        assertTrue(
            "الطابور مش مقروء من نسخة SharedPreferences جديدة بعد ما enqueue رجعت",
            fresh.getString("queue", "[]")!!.contains("pay3")
        )
    }
}
