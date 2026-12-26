package com.drbadr.myclinic

import com.drbadr.myclinic.core.Wa
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * قواعد إرسال الروشتة (SPEC 8.4 و8.5/6): كل رسالة مريض بتخرج من واتساب بزنس العيادة،
 * من غير chooser ومن غير ACTION_SEND ومن غير رجوع للواتساب الشخصي، والرقم بيتحول
 * في مكان واحد.
 *
 * الفحص ده على المصدر مش على الشاشة: الشاشة محتاجة جهاز، والقاعدة دي لو اتكسرت
 * بكرة في سطر واحد مش هيبان في أي سكرين شوت — هيبان مع أول مريض.
 */
class RxSendRulesTest {

    private val rxSources = File("src/main/java/com/drbadr/myclinic/ui/prescriptions")
        .listFiles { f -> f.extension == "kt" }
        ?.sortedBy { it.name }
        .orEmpty()

    /** الكود من غير تعليقات: التعليق اللي بيقول «ممنوع ACTION_SEND» مش ACTION_SEND. */
    private fun code(text: String): String = text
        .replace(Regex("/\\*[\\s\\S]*?\\*/"), " ")
        .replace(Regex("//[^\\n]*"), " ")

    private fun rxText(): String {
        assertTrue("مجلد الروشتات مش موجود", rxSources.isNotEmpty())
        return code(rxSources.joinToString("\n") { it.readText() })
    }

    @Test
    fun `prescription sources never build a chooser or a share sheet`() {
        val src = rxText()
        assertFalse("createChooser في مسار الروشتة — الدكتور طلب مفيش اختيار", src.contains("createChooser"))
        assertFalse("ACTION_SEND في مسار الروشتة — الصورة بتتحفظ والمعرض بيتفتح مش share", src.contains("ACTION_SEND"))
    }

    @Test
    fun `prescription whatsapp goes through Wa and only Wa`() {
        val src = rxText()
        assertTrue("الروشتة مش بتنادي Wa.intent — قاعدة واتساب بقت في أكتر من مكان", src.contains("Wa.intent("))
        // الباكدج مكتوب في Wa بس؛ أي سطر تاني فيه اسم الباكدج معناه نسخة تانية من القاعدة
        assertFalse(
            "اسم باكدج واتساب مكتوب بره Wa — قاعدة مكررة",
            src.contains("\"com.whatsapp.w4b\"") || src.contains("\"com.whatsapp\"")
        )
        // الرابط بيتعمل في Wa.link؛ لينك wa.me مكتوب بإيد الشاشة معناه تحويل رقم تاني
        assertFalse("لينك wa.me متبني في الشاشة بدل Wa.link", src.contains("wa.me/"))
    }

    @Test
    fun `print renders one page at a time, never the whole stack`() {
        val src = rxText()
        assertTrue("الطباعة مش بتسأل عدد الورق من RxPaper.pageCount", src.contains("RxPaper.pageCount("))
        assertTrue("الطباعة مش بترسم ورقة ورقة", src.contains("RxPaper.a4Page("))
        assertFalse("a4Pages (كل الورق مرة واحدة) لسه مستخدم في مسار الطباعة", src.contains("a4Pages("))
    }

    @Test
    fun `egyptian numbers normalise the way the page does`() {
        assertEquals("201033590390", Wa.number("01033590390"))
        assertEquals("201033590390", Wa.number("+20 103 359 0390"))
        assertEquals("201033590390", Wa.number("00201033590390"))
        assertEquals("", Wa.number(""))
        assertEquals("", Wa.number("مش رقم"))
    }

    @Test
    fun `the paper is the page's paper, not a second design`() {
        val src = File("src/main/java/com/drbadr/myclinic/ui/prescriptions/PrescriptionPrint.kt").readText()
        // أرقام rx-canvas.js: عرض الورقة وارتفاعها، وبداية عمود الاسم ونهايته
        assertTrue(src.contains("const val W = 1409"))
        assertTrue(src.contains("const val H = 2047"))
        assertTrue(src.contains("const val ROW_LEFT = 330f"))
        assertTrue(src.contains("const val ROW_RIGHT = 1240f"))
        // خط الصفحة نفسه: Cairo من assets، مش خط النظام
        assertTrue("الورقة بترسم بخط النظام — الاسم والجرعة مش زي الصفحة", src.contains("fonts/Cairo-Bold.ttf"))
    }
}
