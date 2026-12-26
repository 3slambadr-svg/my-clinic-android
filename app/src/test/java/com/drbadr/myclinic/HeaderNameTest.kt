package com.drbadr.myclinic

import com.drbadr.myclinic.core.ClinicDoc
import com.drbadr.myclinic.core.Identity
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Membership
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.displayNameOf
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * الهيدر بيكتب اسم اللي داخل من مستند عضويته، مش نص مكتوب في الكود.
 *
 * كان `displayName` بيرجّع «د. محمود» لأي حساب مدير — يعني حساب تاني خالص كان الهيدر
 * بيقول عليه د. محمود، والمساعد كان بيتكتب بإيميله حتى لو مستنده فيه اسم. الاختبار ده
 * بيثبت مصدر الاسم: `users/{uid}.name`، وبعده الإيميل.
 */
class HeaderNameTest {

    private val clinic = ClinicDoc(ownerUid = "u-owner", name = "دكتور محمود سعيد بدر")

    @Test
    fun the_owner_is_named_from_his_membership_document() {
        val member = Membership(
            uid = "u-owner", email = "owner@clinic.test", role = Role.ADMIN,
            active = true, perms = emptyMap(), name = "محمود سعيد بدر"
        )
        val ready = Identity.resolve(clinic, member, "u-owner") as IdentityState.Ready
        assertEquals("محمود سعيد بدر", ready.name)
        assertEquals("محمود سعيد بدر", displayNameOf(ready))
    }

    @Test
    fun an_assistant_shows_his_own_name_not_the_doctor() {
        val member = Membership(
            uid = "u-a", email = "sara@clinic.test", role = Role.ASSISTANT,
            active = true, perms = emptyMap(), name = "سارة"
        )
        val ready = Identity.resolve(clinic, member, "u-a") as IdentityState.Ready
        assertEquals("سارة", displayNameOf(ready))
    }

    @Test
    fun a_blank_name_falls_back_to_the_email_never_to_another_person() {
        val member = Membership(
            uid = "u-a", email = "sara@clinic.test", role = Role.ASSISTANT,
            active = true, perms = emptyMap()
        )
        val ready = Identity.resolve(clinic, member, "u-a") as IdentityState.Ready
        assertEquals("sara@clinic.test", displayNameOf(ready))
    }

    @Test
    fun the_owner_without_a_membership_document_gets_the_clinic_name() {
        val ready = Identity.resolve(clinic, null, "u-owner") as IdentityState.Ready
        assertEquals("دكتور محمود سعيد بدر", displayNameOf(ready))
    }
}
