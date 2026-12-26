package com.drbadr.myclinic

import com.drbadr.myclinic.core.ClinicDoc
import com.drbadr.myclinic.core.Diagnostics
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Identity
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Membership
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Session
import com.drbadr.myclinic.core.can
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * فحوص الوحدة الأساسية: الوقت 12 ساعة، التاريخ أرقام، الفلوس، الهوية، الجلسة، وسجل التشخيص.
 * مفيش هنا أي حاجة لـ Android ولا للسحابة — بيشتغل كـ unit test عادي.
 */
class CoreTest {

    private fun at(y: Int, m: Int, d: Int, h: Int, min: Int) =
        LocalDateTime.of(y, m, d, h, min).atZone(ZoneId.systemDefault()).toInstant()

    // المسافة قبل ص/م غير قابلة للكسر (SPEC 107): «4:30 م» مايتقسمش على سطرين،
    // و«م» مايبقاش لوحده في أول السطر اللي بعده. الفحص على \u00A0 نفسه، مش على شكل النص
    // في المحرر — مسافة عادية هنا كانت هتعدّي الاختبار وتكسر السطر على الشاشة.
    private val NBSP = "\u00A0"

    @Test
    fun time_is_twelve_hour_with_arabic_suffix() {
        assertEquals("3:05${NBSP}م", Fmt.time(at(2026, 12, 23, 15, 5)))
        assertEquals("12:30${NBSP}ص", Fmt.time(at(2026, 12, 23, 0, 30)))
        assertEquals("12:00${NBSP}م", Fmt.time(at(2026, 12, 23, 12, 0)))
        assertEquals("11:59${NBSP}ص", Fmt.time(at(2026, 12, 23, 11, 59)))
    }

    @Test
    fun the_space_before_the_suffix_is_not_a_line_break() {
        val s = Fmt.time(at(2026, 12, 23, 15, 5))
        assertTrue("مفيش مسافة غير قابلة للكسر: $s", s.contains(NBSP))
        assertFalse("مسافة عادية قبل ص/م: $s", s.contains(" م") || s.contains(" ص"))
    }

    @Test
    fun no_24_hour_anywhere_in_the_day() {
        for (h in 0..23) {
            val s = Fmt.time(at(2026, 12, 23, h, 7))
            assertTrue("ظهرت صيغة 24 ساعة في $h: $s", s.contains("ص") || s.contains("م"))
            assertFalse("ظهر رقم 24 في $h: $s", s.contains("24:"))
        }
    }

    @Test
    fun date_is_numeric_dd_MM_yyyy_and_has_no_letters() {
        val s = Fmt.date(LocalDate.of(2026, 12, 16))
        assertEquals("16/12/2026", s)
        for (m in 1..12) {
            val out = Fmt.date(LocalDate.of(2026, m, 5))
            assertFalse("في اسم شهر في $out", out.any { it.isLetter() })
        }
    }

    @Test
    fun money_has_no_decimals_when_whole() {
        assertEquals("1,250 ج.م", Fmt.money(1250.0))
        assertEquals("0 ج.م", Fmt.money(0.0))
        assertTrue(Fmt.money(12.5).contains("12.50"))
    }

    @Test
    fun owner_is_admin_even_with_empty_perms() {
        val clinic = ClinicDoc("owner-1")
        val member = Membership("owner-1", "o@example.com", Role.ADMIN, true, emptyMap())
        val id = Identity.resolve(clinic, member)
        assertTrue(id is IdentityState.Ready)
        assertTrue((id as IdentityState.Ready).role == Role.ADMIN)
        assertTrue(id.can("accounts"))
    }

    @Test
    fun owner_is_not_locked_out_by_a_stray_inactive_flag() {
        val clinic = ClinicDoc("owner-1")
        val member = Membership("owner-1", "o@example.com", Role.ADMIN, false, emptyMap())
        val id = Identity.resolve(clinic, member)
        assertTrue("صاحب العيادة مايتقفلش من عضويته", id is IdentityState.Ready)
    }

    @Test
    fun assistant_with_empty_perms_gets_nothing() {
        val clinic = ClinicDoc("owner-1")
        val member = Membership("u2", "a@example.com", Role.ASSISTANT, true, emptyMap())
        val id = Identity.resolve(clinic, member)
        assertTrue(id is IdentityState.Ready)
        assertFalse(id.can("accounts"))
        assertFalse(id.can("delete"))
    }

    @Test
    fun inactive_assistant_is_inactive_not_admin() {
        val clinic = ClinicDoc("owner-1")
        val member = Membership("u2", "a@example.com", Role.ASSISTANT, false, emptyMap())
        assertTrue(Identity.resolve(clinic, member) is IdentityState.Inactive)
    }

    @Test
    fun absence_never_grants() {
        val clinic = ClinicDoc("owner-1")
        // مفيش مستند عضوية
        assertTrue(Identity.resolve(clinic, null) is IdentityState.Failed)
        // الدور مش معروف
        val noRole = Membership("u3", "x@example.com", null, true, emptyMap())
        assertTrue(Identity.resolve(clinic, noRole) is IdentityState.Failed)
        // مستند العيادة من غير ownerUid
        val noOwner = Membership("u3", "x@example.com", Role.ASSISTANT, true, emptyMap())
        val id = Identity.resolve(ClinicDoc(null), noOwner)
        assertFalse(id.can("accounts"))
    }

    @Test
    fun session_cache_is_stamped_by_account() {
        val s = Session()
        s.signIn("a")
        s.put("k", "value-for-a")
        assertEquals("value-for-a", s.get<String>("k"))
        s.signIn("b")
        assertNull("حاجة اتحسبت لحساب ممنوع ترد على حساب تاني", s.get<String>("k"))
        s.reset()
        assertNull(s.get<String>("k"))
    }

    @Test
    fun diagnostics_strips_patient_names_and_numbers() {
        val d = Diagnostics()
        d.record("permission", "منى سعيد مش مسموح لها بالحسابات 1250", "اتعرض السبب")
        val text = d.export(listOf("منى سعيد"))
        assertFalse(text.contains("منى سعيد"))
        assertFalse(text.contains("1250"))
        assertTrue(text.contains("permission"))
    }
}
