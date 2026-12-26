package com.drbadr.myclinic

import com.drbadr.myclinic.core.Diagnostics
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.arabicCause
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * سجل الأخطاء بالعربي.
 *
 * الدكتور هو اللي بيقرا السجل ده لما حاجة تفشل، ومش مطلوب منه يفك `BACKUP` و
 * `UNAVAILABLE` وسط كلام عربي. الاختبار بيفشل لو أي اسم بوابة ظهر لاتيني في الشاشة،
 * أو لو سبب إنجليزي عدّى زي ما هو.
 */
class DiagnosticsArabicTest {

    private val latinWord = Regex("[A-Za-z]{3,}")

    @Test
    fun every_gateway_name_that_reaches_the_screen_is_arabic() {
        val codes = listOf(
            Guards.IDENTITY, Guards.SYNC, Guards.NETWORK, Guards.PERMISSION,
            Guards.LOCK, Guards.DATA, Guards.SCREEN,
            "BACKUP", "backup", "notify", "notification", "reminder", "reminders",
            "payments", "outbox", "cloud"
        )
        for (code in codes) {
            val label = Guards.label(code)
            assertFalse("اسم البوابة «$code» بيتعرض لاتيني: $label", latinWord.containsMatchIn(label))
        }
    }

    @Test
    fun an_unknown_gateway_keeps_its_code_but_says_it_is_unknown() {
        // القوسين استثناء مقصود: الكود لازم يفضل عشان التشخيص، بس بيتقرا ككود مش
        // ككلام إنجليزي. من غير القوسين كان هيبان جوه الجملة العربية.
        val label = Guards.label("SOMETHING_NEW")
        assertEquals("بوابة غير معروفة (SOMETHING_NEW)", label)
        assertTrue("لازم يبان إنها غير معروفة", label.contains("غير معروفة"))
    }

    @Test
    fun firebase_codes_become_the_reason_the_doctor_cares_about() {
        assertEquals("الشبكة قطعت أو السيرفر ماردّش", arabicCause("UNAVAILABLE: network error"))
        assertEquals("مفيش صلاحية على السحابة", arabicCause("PERMISSION_DENIED"))
        assertEquals("الجلسة انتهت — محتاج تدخل تاني", arabicCause("UNAUTHENTICATED"))
    }

    @Test
    fun an_arabic_cause_is_left_alone() {
        val ar = "مفيش نت: فتحنا بآخر هوية محفوظة"
        assertEquals(ar, arabicCause(ar))
    }

    @Test
    fun unknown_english_never_reaches_the_screen_as_prose() {
        val out = arabicCause("Something odd happened in the widget")
        assertFalse("السبب فيه كلام إنجليزي: $out", latinWord.containsMatchIn(out))
        assertTrue("السبب مش مفهوم كخطأ تقني: $out", out.startsWith("خطأ تقني"))
    }

    @Test
    fun the_recorded_entry_is_arabic_end_to_end() {
        val diag = Diagnostics()
        diag.record("BACKUP", "UNAVAILABLE: network error", "مفيش نسخة احتياطية — الباكب بيحاول تاني")
        val e = diag.all().first()
        assertFalse("البوابة في السجل لاتينية: ${e.guard}", latinWord.containsMatchIn(Guards.label(e.guard)))
        assertFalse("السبب في السجل لسه إنجليزي: ${e.cause}", latinWord.containsMatchIn(e.cause))
        assertFalse("اللي اتعمل في السجل لسه إنجليزي: ${e.action}", latinWord.containsMatchIn(e.action))
    }
}
