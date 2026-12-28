package com.drbadr.myclinic

import android.content.Intent
import com.drbadr.myclinic.core.Wa
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * رقم المريض والحزمة اللي شات الروشتة بيفتح فيها (SPEC 8.4).
 *
 * كل حاجة هنا بتتقاس من الدوال اللي الشاشة بتنادي عليها فعلاً (`Wa.number` /
 * `Wa.chatLink` / `Wa.intent`) — مش من نص متوقع في الشاشة.
 *
 * ليه الفحص ده موجود: الرقم الغلط مش بيطلع رسالة خطأ، بيفتح شات على حد تاني.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class WaChatTest {

    @Test
    fun egyptianNumbersGoOutAs201() {
        assertEquals("201012345678", Wa.number("01012345678"))
        assertEquals("201012345678", Wa.number("1012345678"))
        assertEquals("201012345678", Wa.number("+20 101 234 5678"))
        assertEquals("201012345678", Wa.number("00201012345678"))
        assertEquals("201012345678", Wa.number("0101 234 5678"))
        assertEquals("201000000000", Wa.number("01000000000"))   // رقم العيادة
    }

    @Test
    fun aNumberTypedWithArabicDigitsIsTheSameNumber() {
        // لوحة المفاتيح العربية بتبعت ٠١٢٣٤٥٦٧٨٩. `isDigit` بتقبلها زي ما هي، فالرابط كان
        // بيطلع «٢٠١٠١٢٣٤٥٦٧٨» — مش رقم، والشات مايفتحش على المريض.
        assertEquals("201012345678", Wa.number("٠١٠١٢٣٤٥٦٧٨"))
    }

    @Test
    fun junkIsNotANumberSoNoChatOpensOnIt() {
        assertEquals("", Wa.number(""))
        assertEquals("", Wa.number("مفيش"))
        assertEquals("", Wa.number("1234"))
        assertNull(Wa.chatLink("1234", "نص"))
        assertNull(Wa.intent("", "نص"))
    }

    @Test
    fun thePatientChatIsBusinessOnly() {
        val link = Wa.chatLink("01012345678", "روشتة")!!
        assertTrue("الرابط مش intent:// — مش بيخاطب سكيمة واتساب", link.startsWith("intent://send?phone=201012345678"))
        assertTrue(link.contains("scheme=whatsapp"))
        assertTrue("الحزمة مش واتساب بزنس", link.contains("package=com.whatsapp.w4b;"))
        assertFalse("فيه مسار للواتساب الشخصي", link.contains("package=com.whatsapp;"))
        assertFalse("فيه شيت مشاركة", link.contains("ACTION_SEND"))
    }

    @Test
    fun theStoreOrderIsTheOnlyOneOnPersonalWhatsApp() {
        val link = Wa.chatLink("01000000000", "طلب", business = false)!!
        assertTrue("طلب المستلزمات مش على الواتساب الشخصي", link.contains("package=com.whatsapp;"))
    }

    @Test
    fun theIntentHandedToAndroidIsBusinessOnly() {
        val i: Intent = Wa.intent("01012345678", "نص")!!
        assertEquals("com.whatsapp.w4b", i.`package`)
        assertEquals(Intent.ACTION_VIEW, i.action)
        assertEquals("whatsapp", i.data?.scheme)
    }
}
