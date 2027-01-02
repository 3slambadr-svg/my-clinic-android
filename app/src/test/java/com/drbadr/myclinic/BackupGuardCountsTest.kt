package com.drbadr.myclinic

import com.drbadr.myclinic.core.FULL_READ_LIMIT
import com.drbadr.myclinic.core.LOAD_LIMIT
import com.drbadr.myclinic.core.parseSrvCounts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * حارس «العدد مايقلّش» بيتقارن بعدد السيرفر المكتوب في وصف النسخة اللي قبلها.
 * لو القراية من الوصف غلط، الحارس بيقارن بصفر أو بلا حاجة — ويسيب نسخة ناقصة تعدي.
 *
 * القيم هنا من الشكل الحقيقي اللي `Drive.kt` بيكتبه:
 * `نسخة احتياطية — 646 سجل · per=patients:101,... · srv=bookings:91,payments:120`
 */
class BackupGuardCountsTest {

    @Test
    fun `بيقرا أعداد السيرفر من الوصف`() {
        val desc = "نسخة احتياطية — 646 سجل · per=patients:101,visits:183 · srv=bookings:91,payments:120"
        val got = parseSrvCounts(desc)
        assertEquals(mapOf("bookings" to 91, "payments" to 120), got)
    }

    @Test
    fun `الوصف الفاضي أو اللي مافيهوش srv بيرجّع خريطة فاضية مش صفر`() {
        // الفرق مهم: خريطة فاضية = مفيش مقارنة (أول نسخة). صفر = «كله ضاع».
        assertTrue(parseSrvCounts(null).isEmpty())
        assertTrue(parseSrvCounts("").isEmpty())
        assertTrue(parseSrvCounts("نسخة احتياطية — 646 سجل · per=patients:101").isEmpty())
    }

    @Test
    fun `المدخلات الغلط مابتوقعش الحارس`() {
        // قيمة مش رقم أو مفتاح فاضي: تتشال، والباقي يتقرا.
        val got = parseSrvCounts("srv=bookings:91,payments:x,:5,visits:183")
        assertEquals(mapOf("bookings" to 91, "visits" to 183), got)
    }

    @Test
    fun `السقف الكامل أكبر من سقف الفتح العادي`() {
        // ٢ يناير: القراية الكاملة كانت بتستخدم سقف الفتح (٢٠٠٠) فتقصّ في صمت.
        // السقف دلوقتي ٢٠٠٠٠، ولو حد رجّعه لـ٢٠٠٠ التست ده بيفشل.
        assertEquals(2000L, LOAD_LIMIT)
        assertTrue(
            "سقف القراية الكاملة لازم يبقى أكبر بكتير من سقف الفتح",
            FULL_READ_LIMIT >= 20000L
        )
    }
}
