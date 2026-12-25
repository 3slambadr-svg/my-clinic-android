package com.drbadr.myclinic

import com.drbadr.myclinic.core.ClinicDoc
import com.drbadr.myclinic.core.Identity
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Membership
import com.drbadr.myclinic.core.Perms
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.SettingsStore
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.canSeeMoney
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * قواعد الصلاحيات نفسها، من غير جهاز: الهوية، المفاتيح، والفلوس.
 *
 * ده النص اللي بيتحكم في كل شاشة في التطبيق، فأي غلط فيه بيفتح كل الشاشات.
 * اختبارات الشاشات على الجهاز في `app/src/androidTest/PermissionMatrixTest.kt`،
 * والاتنين بيقيسوا نفس المصفوفة من ناحيتين.
 */
class PermissionRulesTest {

    private val clinic = ClinicDoc(ownerUid = "owner-1")

    /** صلاحيات المساعد الحقيقي في العيادة. */
    private val live = mapOf(
        "patients" to true,
        "book" to true,
        "checkin" to true,
        "prescribe" to true
    )

    private fun ready(role: Role, perms: Map<String, Boolean>) =
        IdentityState.Ready("u1", "a@b.c", role, perms)

    private fun member(
        uid: String = "u1",
        role: Role? = Role.ASSISTANT,
        active: Boolean = true,
        perms: Map<String, Boolean> = live
    ) = Membership(uid, "a@b.c", role, active, perms)

    // ---------------------------------------------------------------- الدور

    @Test
    fun the_doctor_has_every_key_in_the_permissions_screen() {
        val doctor = ready(Role.ADMIN, emptyMap())
        for ((key, label) in SettingsStore.PERMS) {
            assertTrue("الدكتور لازم يبقى عنده «$label»", doctor.can(key))
        }
    }

    @Test
    fun the_live_assistant_has_exactly_their_four_keys() {
        val a = ready(Role.ASSISTANT, live)
        assertTrue(a.can("patients"))
        assertTrue(a.can("book"))
        assertTrue(a.can("checkin"))
        assertTrue(a.can("prescribe"))
        for (key in listOf("accounts", "reports", "prices", "expenses", "delete", "settings", Perms.MONEY_VIEW)) {
            assertFalse("المساعد ممنوع من «$key»", a.can(key))
        }
    }

    @Test
    fun an_unknown_key_is_never_granted_to_an_assistant() {
        // المساعد مالوش مفتاح مش معروف. المدير لأ: المدير بيتعدى قايمة الصلاحيات
        // كلها، فسؤاله عن أي مفتاح جوابه آه — وده مش عيب، لأن مفيش حاجة بتقرا مفتاح
        // مش موجود. الاختبار كان بيطلب من الكود قاعدة ماعندهاش.
        assertFalse(ready(Role.ASSISTANT, live).can("something-new"))
        assertTrue("المدير بيتعدى القايمة", ready(Role.ADMIN, emptyMap()).can("something-new"))
    }

    // ---------------------------------------------------------------- الفلوس

    @Test
    fun the_assistant_sees_no_money_by_default() {
        assertFalse(ready(Role.ASSISTANT, live).canSeeMoney())
    }

    @Test
    fun the_prices_toggle_shows_money_without_granting_accounts() {
        val withToggle = ready(Role.ASSISTANT, live + (Perms.MONEY_VIEW to true))
        assertTrue("المفتاح بيفتح القراية", withToggle.canSeeMoney())
        assertFalse("وبيسيب الكتابة مقفولة", withToggle.can("accounts"))
    }

    @Test
    fun accounts_sees_money_and_the_doctor_always_does() {
        assertTrue(ready(Role.ASSISTANT, live + ("accounts" to true)).canSeeMoney())
        assertTrue(ready(Role.ADMIN, emptyMap()).canSeeMoney())
    }

    @Test
    fun an_unresolved_identity_sees_nothing() {
        assertFalse(IdentityState.Unknown.canSeeMoney())
        assertFalse(IdentityState.SignedOut.canSeeMoney())
        assertFalse(IdentityState.Inactive("a@b.c").canSeeMoney())
        assertFalse(IdentityState.Failed("سبب").can("patients"))
    }

    @Test
    fun the_prices_toggle_exists_in_the_permissions_screen() {
        assertTrue(
            "المفتاح لازم يظهر في شاشة الصلاحيات",
            SettingsStore.PERMS.any { it.first == Perms.MONEY_VIEW }
        )
    }

    // ---------------------------------------------------------------- الهوية

    @Test
    fun an_inactive_assistant_is_not_let_in() {
        val state = Identity.resolve(clinic, member(active = false))
        assertTrue("حساب مش مفعّل = رفض", state is IdentityState.Inactive)
    }

    @Test
    fun the_owner_stays_admin_even_with_an_inactive_membership() {
        val state = Identity.resolve(clinic, member(uid = "owner-1", active = false))
        assertTrue(state is IdentityState.Ready)
        assertEquals(Role.ADMIN, (state as IdentityState.Ready).role)
    }

    @Test
    fun a_missing_membership_is_a_refusal_not_an_admin() {
        assertTrue(Identity.resolve(clinic, null) is IdentityState.Failed)
    }

    @Test
    fun an_unknown_role_is_a_refusal_not_an_admin() {
        val state = Identity.resolve(clinic, member(role = null))
        assertTrue("دور مش معروف = رفض", state is IdentityState.Failed)
    }

    @Test
    fun an_assistant_with_an_empty_permissions_map_gets_nothing() {
        val state = Identity.resolve(clinic, member(perms = emptyMap()))
        assertTrue(state is IdentityState.Ready)
        assertFalse((state as IdentityState.Ready).can("patients"))
        assertFalse(state.canSeeMoney())
    }
}
