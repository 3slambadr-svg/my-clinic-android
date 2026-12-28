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
 * الخروج من الحساب مابيضيّعش كتابة لسه في الطابور.
 *
 * السيناريو اللي الملف ده بيحرسه: مساعد بيقفل ورديته والسحابة مقفولة (أو النت واقع)،
 * وفيه دفعات اتسجلت وماطلعتش. لو الخروج مسح الطابور، الشغل ده ضاع — والدفعة مالهاش
 * نسخة تانية: هي الورقة اللي اتدفعت والرقم اللي المساعد مسؤوله.
 *
 * الكود قبل كده كان بيمسح: `clear()` كانت بتتندى من الخروج ومن `reset()` ومن
 * `clearLocal()`. دلوقتي [Outbox.parkForSignOut] بتشيل الطابور **بس وهو فاضي**.
 *
 * ## اللي الاختبار ده بيقيسه، واللي مابيقيسهوش
 * بيقيس الطابور نفسه: البنود لسه موجودة على القرص ومختومة بصاحبها. مابيقيسش باقي
 * مسار الخروج (`AppState.signOut` بيمسح المرآة والجلسة) ولا بيقيس إن الشغل بيطلع بعد
 * الدخول التاني — ده بيفضل زي ما كان: أول محاولة كتابة جديدة، أو «زامن دلوقتي»، أو
 * سلسلة إعادة محاولة لسه معلّقة في WorkManager.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class OutboxSignOutTest {

    @Before
    fun setUp() {
        Outbox.init(RuntimeEnvironment.getApplication())
        Outbox.clear()
    }

    private fun prefs() = RuntimeEnvironment.getApplication()
        .getSharedPreferences("outbox", Context.MODE_PRIVATE)

    @Test
    fun signingOutKeepsWritesThatNeverReachedTheCloud() {
        Outbox.enqueue("payments", "pay1", mapOf("amount" to 300.0), "uid-assistant")
        Outbox.enqueue("bookings", "bk1", mapOf("date" to "2026-12-28"), "uid-assistant")

        Outbox.parkForSignOut()

        assertEquals(
            "الخروج مسح الطابور — الدفعة اللي ماطلعتش للسحابة ضاعت",
            2,
            Outbox.pendingCount()
        )
        assertTrue(Outbox.pendingIds("payments").contains("pay1"))
        assertTrue(Outbox.pendingIds("bookings").contains("bk1"))
        assertTrue(
            "البنود لسه على القرص، مش في الذاكرة بس",
            prefs().getString("queue", "[]")!!.contains("pay1")
        )
    }

    @Test
    fun signingOutWithNothingWaitingClearsIt() {
        // الطابور الفاضي مالوش لازمة يتساب: الخروج بينضّف اللي مفيش فيه شغل.
        Outbox.enqueue("payments", "pay2", mapOf("amount" to 50.0), "uid-assistant")
        Outbox.remove("payments", "pay2")
        assertEquals(0, Outbox.pendingCount())

        Outbox.parkForSignOut()

        assertEquals("[]", prefs().getString("queue", "[]"))
    }

    @Test
    fun anotherAccountCannotPickUpWhatItDidNotWrite() {
        Outbox.enqueue("payments", "pay3", mapOf("amount" to 75.0), "uid-assistant")
        Outbox.parkForSignOut()

        assertEquals(
            "طابور حساب ظاهر لحساب تاني — ده اللي الختم بيمنعه",
            0,
            Outbox.pendingCount("uid-doctor")
        )
        assertEquals(1, Outbox.pendingCount("uid-assistant"))
    }
}
