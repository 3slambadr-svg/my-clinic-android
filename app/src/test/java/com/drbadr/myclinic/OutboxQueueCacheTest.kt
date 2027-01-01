package com.drbadr.myclinic

import android.content.Context
import com.drbadr.myclinic.core.Outbox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * **الطابور بيتقرا مرة واحدة، مش مرة لكل صف** (٢/١).
 *
 * العيب اللي الملف ده بيحرسه: `FirestoreRepo.writeState` بيسأل `Outbox.pendingIds`
 * و`pendingDeletes` في كل نداء، والشاشة بتنادي `writeState` **لكل صف**. مع طابور
 * مشفّر، كل قراية = فك تشفير Keystore (`Cipher.getInstance` + `init` + `doFinal`).
 * ١٢٠ دفعة = ~٤٨٠ فك تشفير على الـmain thread وانت بتفتح الشاشة.
 *
 * اللي بيقيسه: `Outbox.reads` — كل قراية من القرص بتزيد واحد. النداءات هنا ٢٤٠ زي
 * ما الشاشة بتعمل بالظبط (٢ لكل صف × ١٢٠ صف)، والمطلوب إنها تقرا **مرة واحدة**.
 *
 * ومابيقيسهوش: التكلفة الحقيقية للـKeystore بالمللي ثانية — دي على جهاز، لأن
 * Robolectric ماعندهاش Keystore. اللي هنا هو **عدد المرات**، وهو اللي بيتحكم في الزمن.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class OutboxQueueCacheTest {

    private fun ctx(): Context = RuntimeEnvironment.getApplication()

    private fun fields(i: Int) = mapOf<String, Any?>(
        "patientId" to "p$i", "amount" to 100.0 + i, "method" to "كاش",
        "date" to "2026-12-30", "by" to "د/ إسلام"
    )

    @Before
    fun setUp() {
        Outbox.init(ctx())
        Outbox.clear()
    }

    @Test
    fun theQueueIsReadOnceForAHundredAndTwentyRows() {
        for (i in 1..120) Outbox.enqueue("payments", "pay$i", fields(i), "uid1")
        Outbox.reads.set(0)

        var withPending = 0
        repeat(240) {
            if (Outbox.pendingIds("payments").isNotEmpty()) withPending++
        }

        assertEquals("الطابور اتقرا مرة لكل نداء — الكاش مش شغال", 1L, Outbox.reads.get())
        assertEquals("النداءات اللي شافت شغل معلّق", 240, withPending)
    }

    @Test
    fun aChangeToTheQueueIsSeenImmediately() {
        Outbox.enqueue("payments", "pay1", fields(1), "uid1")
        assertTrue(Outbox.pendingIds("payments").contains("pay1"))
        Outbox.reads.set(0)

        // الكتابة بتغيّر النص المخزّن، فأول قراية بعدها لازم تفك من جديد.
        Outbox.enqueue("payments", "pay2", fields(2), "uid1")
        val ids = Outbox.pendingIds("payments")
        assertTrue("الطابور الجديد مش ظاهر — الكاش مابقاش يتصفّر مع التغيير", ids.contains("pay2"))
        assertEquals("القراية بعد التغيير لازم تكون من القرص", 1L, Outbox.reads.get())

        // وبعد كده كاش تاني: ١٠ نداءات = صفر قراية زيادة.
        Outbox.reads.set(0)
        repeat(10) { Outbox.pendingIds("payments") }
        assertEquals("القراية اتكررت من غير أي تغيير", 0L, Outbox.reads.get())
    }
}
