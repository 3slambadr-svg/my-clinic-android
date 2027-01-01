package com.drbadr.myclinic

import com.drbadr.myclinic.core.NewPasswordRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** شروط الباسورد الجديد — نفس الأربعة اللي طلبها الدكتور ١/١ ٥:٠٢ ص. */
class NewPasswordRulesTest {

    @Test
    fun a_good_password_passes() {
        assertNull(NewPasswordRules.problem("OldPass123", "NewClinic2027", "NewClinic2027"))
    }

    @Test
    fun short_is_refused() {
        assertEquals("الباسورد الجديد لازم 8 حروف على الأقل",
            NewPasswordRules.problem("OldPass123", "Abc123", "Abc123"))
    }

    @Test
    fun letters_only_or_digits_only_is_refused() {
        assertEquals("لازم حروف وأرقام مع بعض",
            NewPasswordRules.problem("OldPass123", "abcdefgh", "abcdefgh"))
        assertEquals("لازم حروف وأرقام مع بعض",
            NewPasswordRules.problem("OldPass123", "12345678", "12345678"))
    }

    @Test
    fun the_same_password_is_refused() {
        assertEquals("الجديد لازم يختلف عن القديم",
            NewPasswordRules.problem("OldPass123", "OldPass123", "OldPass123"))
    }

    @Test
    fun the_confirmation_must_match() {
        assertEquals("التأكيد مش زي الباسورد",
            NewPasswordRules.problem("OldPass123", "NewClinic2027", "NewClinic202"))
    }

    @Test
    fun empty_is_refused_first() {
        assertEquals("اكتب الباسورد الجديد", NewPasswordRules.problem("OldPass123", "", ""))
    }
}
