package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.EncryptedPrefs
import com.drbadr.myclinic.core.Outbox
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * **الطابور المشفّر اللي مفتاحه راح مايتمسحش ولا يتكتب فوقه.**
 *
 * العيب اللي الاختبار ده بيقفله (٢/١): لما مفتاح الـKeystore يضيع (مسح بيانات،
 * استرجاع نسخة، مفتاح اتشال)، `readQueue` كانت بترجّع `[]`. أول كتابة بعدها كانت
 * بتحفظ طابور فيه البند الجديد بس → **كل اللي كان مستني يتبعت يتمسح**، ومحدش عارف.
 * وده فلوس: دفعة اتسجلت على التليفون ومشيت.
 *
 * اللي بيتأكد هنا بالترتيب:
 *   ١. الطابور المشفّر مفتاحه راح → `hasUnreadable()` = true (مش «فاضي»).
 *   ٢. أول كتابة جديدة **بتنقل الأصل** لخانة جانبية قبل ما تكتب، وماتمسحوش.
 *   ٣. المفتاح لما يرجع، البنود القديمة والجديدة بيبقوا في الطابور مع بعض.
 *   ٤. النص المشفّر الأصلي محفوظ لحد آخر لحظة (في `.unreadable` ثم `queue.restored`).
 */
@RunWith(RobolectricTestRunner::class)
class OutboxDataLossTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()
    private fun prefs() = ctx().getSharedPreferences("outbox", Context.MODE_PRIVATE)

    /** مفتاح شغال: بيلف النص بعلامة، وفكّه بيرجّعه. */
    private val live = object : EncryptedPrefs.Sealer {
        override fun seal(plain: String): String? = EncryptedPrefs.PREFIX + plain
        override fun open(blob: String): String? =
            if (blob.startsWith(EncryptedPrefs.PREFIX)) blob.removePrefix(EncryptedPrefs.PREFIX) else null
    }

    /** المفتاح راح: مش قادر يفك أي حاجة. */
    private val lost = object : EncryptedPrefs.Sealer {
        override fun seal(plain: String): String? = EncryptedPrefs.PREFIX + plain
        override fun open(blob: String): String? = null
    }

    @Before
    fun setUp() {
        Outbox.init(ctx())
        prefs().edit().clear().commit()
        Outbox.sealer = live
        Outbox.clear()
        prefs().edit().clear().commit()
    }

    @After
    fun tearDown() {
        Outbox.sealer = EncryptedPrefs.KeystoreSealer
        Outbox.clear()
    }

    @Test
    fun anUnreadableQueueIsNeverOverwrittenOrDeleted() {
        // ١) دفعة حقيقية في الطابور، متشفّرة.
        assertTrue(
            "الدفعة مااتسجلتش في الطابور أصلاً",
            Outbox.enqueue("payments", "pay-a", mapOf("amount" to 300), "uid-1")
        )
        assertEquals(1, Outbox.size())
        val sealedBefore = prefs().getString("queue", null)
        assertNotNull("مفيش قيمة مشفّرة على القرص", sealedBefore)
        assertTrue("الطابور مش مشفّر: $sealedBefore", sealedBefore!!.startsWith(EncryptedPrefs.PREFIX))

        // ٢) المفتاح راح. القراءة مابقتش تفك → الطابور «موجود بس مش مقروء».
        Outbox.sealer = lost
        // **مفتاح الـKeystore مابيضيعش والعملية شغالة.** بيضيع بين عملية وأخرى (مسح
        // بيانات التطبيق، استرجاع نسخة، مفتاح اتشال)، فالإقلاع الجديد جزء من السيناريو
        // نفسه مش تسهيل: `init` بتفضّي الكاش اللي اتفك بالمفتاح القديم، وده اللي بيخلي
        // «مفتاح ضايع» تعني حاجة. من غيرها الكاش القديم بيرد «مقروء» والعملية شغالة.
        Outbox.init(ctx())
        assertTrue("المفتاح راح والقراءة لسه شايفاه مقروء؟", Outbox.hasUnreadable())
        assertEquals("القراءة رجّعت بنود وهي مش قادرة تفك", 0, Outbox.size())

        // ٣) أول كتابة جديدة: ممنوع تكتب فوق الأصل.
        assertTrue(
            "الكتابة الجديدة اترفضت — الأصل مااتأمّنش",
            Outbox.enqueue("payments", "pay-b", mapOf("amount" to 50), "uid-1")
        )
        val side = prefs().all.filterKeys { it.startsWith("queue.unreadable") }.values.toList()
        assertEquals("الأصل ماتنقلش لخانة جانبية", 1, side.size)
        assertEquals("الخانة الجانبية مش هي الأصل بالحرف", sealedBefore, side[0])

        // ٤) المفتاح رجع: البندين لازم يرجعوا.
        // رجوع المفتاح برضه عملية جديدة: `restore` بتحاول مرة كل ٣٠ ثانية (RETRY_MS)
        // عشان ما تضربش الـKeystore مع كل قراية، فمحاولة الاسترجاع اللي حصلت في الكتابة
        // فوق لسه محسوبة. `init` بتقلّد الفتحة الجديدة — وهي اللي بترجّع البنود في الواقع.
        Outbox.sealer = live
        Outbox.init(ctx())
        val ids = Outbox.all().map { it.optString("id") }.toSet()
        assertTrue("البند القديم ماترجّعش بعد رجوع المفتاح: $ids", ids.contains("pay-a"))
        assertTrue("البند الجديد مش في الطابور: $ids", ids.contains("pay-b"))
        assertEquals("في بند زيادة أو ناقص", 2, ids.size)
        assertFalse("لسه شايف إن فيه حاجة مش مقروءة بعد الاسترجاع", Outbox.hasUnreadable())

        // ٥) الأصل المشفّر اتحفظ في `queue.restored` — ماتمسحش.
        val restored = prefs().all.filterKeys { it.startsWith("queue.restored") }.values.toList()
        assertEquals("الأصل المشفّر اتمسح بعد الاسترجاع", 1, restored.size)
        assertEquals(sealedBefore, restored[0])
    }
}
