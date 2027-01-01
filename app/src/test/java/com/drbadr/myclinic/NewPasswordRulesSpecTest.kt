package com.drbadr.myclinic

import com.drbadr.myclinic.core.NewPasswordRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * شروط شاشة «اعمل باسورد جديد» — المصفوفة الكاملة، مش الحالة السعيدة بس.
 *
 * الدكتور طلب أربع شروط (١/١ ٥:٠٢ ص): ٨ حروف على الأقل · حروف وأرقام · ميكونش نفس
 * القديم · تأكيد مطابق. كل شرط هنا ليه: الحالة اللي بترفض، والحالة اللي بتعدّي،
 * والحد بالحرف (٧ مرفوض / ٨ بيعدّي)، والترتيب لما أكتر من شرط يقع مع بعض.
 *
 * الدالة بتترجع **أول** مشكلة بس، والنص الراجع هو اللي بيتعرض للمستخدم بالحرف —
 * فالتست بيقيس النص كمان، مش بس إن فيه رفض.
 */
class NewPasswordRulesSpecTest {

    private val OLD = "OldPass123"

    private fun problem(fresh: String, confirm: String = fresh, old: String = OLD) =
        NewPasswordRules.problem(old, fresh, confirm)

    // ── ١) أقل من ٨ مرفوض ────────────────────────────────────────────────

    @Test
    fun seven_characters_is_refused() {
        assertEquals(
            "الباسورد الجديد لازم 8 حروف على الأقل",
            problem("Abc1234")
        )
    }

    @Test
    fun exactly_eight_characters_passes() {
        assertNull("٨ بالحرف هو الحد المسموح", problem("Abcd1234"))
    }

    @Test
    fun the_refusal_names_the_length() {
        val msg = problem("Ab1") ?: ""
        assertTrue("الرسالة لازم تقول ٨ عشان المستخدم يعرف يعمل إيه: $msg", msg.contains("8"))
    }

    // ── ٢) من غير رقم مرفوض ─────────────────────────────────────────────

    @Test
    fun letters_without_a_digit_are_refused() {
        assertEquals("لازم حروف وأرقام مع بعض", problem("abcdefgh"))
    }

    @Test
    fun digits_without_a_letter_are_refused() {
        assertEquals("لازم حروف وأرقام مع بعض", problem("12345678"))
    }

    @Test
    fun a_symbol_does_not_stand_in_for_a_digit() {
        assertEquals("الرمز مش رقم", "لازم حروف وأرقام مع بعض", problem("Abcdefg!"))
    }

    @Test
    fun a_symbol_does_not_stand_in_for_a_letter() {
        assertEquals("الرمز مش حرف", "لازم حروف وأرقام مع بعض", problem("1234567!"))
    }

    // ── ٣) نفس القديم مرفوض ─────────────────────────────────────────────

    @Test
    fun the_old_password_itself_is_refused() {
        assertEquals("الجديد لازم يختلف عن القديم", problem(OLD, OLD))
    }

    @Test
    fun a_different_case_is_a_different_password() {
        // المقارنة بالحرف: الباسوردات حساسة لحالة الحروف في فايربيز، فالتغيير ده تغيير حقيقي.
        assertNull(problem("oldpass123"))
    }

    @Test
    fun a_blank_old_password_skips_the_comparison() {
        // أول دخول بعد لينك الاسترجاع: مفيش باسورد قديم في الشاشة، والمقارنة بتتخطّى.
        assertNull(NewPasswordRules.problem(old = "", fresh = "NewClinic2027", confirm = "NewClinic2027"))
    }

    // ── ٤) التأكيد مش مطابق مرفوض ───────────────────────────────────────

    @Test
    fun a_mismatched_confirmation_is_refused() {
        assertEquals("التأكيد مش زي الباسورد", problem("NewClinic2027", "NewClinic202"))
    }

    @Test
    fun an_empty_confirmation_is_refused() {
        assertEquals("التأكيد مش زي الباسورد", problem("NewClinic2027", ""))
    }

    @Test
    fun one_trailing_space_in_the_confirmation_is_a_mismatch() {
        assertEquals("مسافة زيادة = مش مطابق", "التأكيد مش زي الباسورد", problem("NewClinic2027", "NewClinic2027 "))
    }

    // ── ٥) الباسورد السليم بيعدّي ───────────────────────────────────────

    @Test
    fun a_good_password_passes() {
        assertNull(problem("NewClinic2027"))
    }

    @Test
    fun a_password_with_symbols_passes() {
        assertNull(problem("New#Clinic2027!"))
    }

    @Test
    fun a_long_password_passes() {
        assertNull(problem("NewClinic2027" + "x".repeat(120) + "9"))
    }

    @Test
    fun the_blank_new_password_is_refused_first() {
        assertEquals("اكتب الباسورد الجديد", problem(""))
        assertEquals("مسافات بس = فاضي", "اكتب الباسورد الجديد", problem("        "))
    }

    // ── الترتيب: أول مشكلة هي اللي بتتعرض ───────────────────────────────

    @Test
    fun short_and_without_a_digit_reports_the_length_first() {
        assertEquals("الباسورد الجديد لازم 8 حروف على الأقل", problem("Abcdefg"))
    }

    @Test
    fun same_as_old_and_mismatched_confirmation_reports_the_old_first() {
        assertEquals("الجديد لازم يختلف عن القديم", problem(OLD, "Other1234"))
    }

    @Test
    fun a_refusal_is_one_message_and_a_pass_is_null() {
        val refused = problem("Abcdefg")
        assertTrue("رسالة واحدة، مش لستة", refused != null && !refused.contains("\n"))
        assertNull(problem("NewClinic2027"))
    }
}
