package com.drbadr.myclinic

import com.drbadr.myclinic.core.ClinicDoc
import com.drbadr.myclinic.core.Identity
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Membership
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.mayLoadClinic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * بوابة أول قراية: مفيش بيانات عيادة على الجهاز قبل ما الهوية تبقى `Ready`.
 *
 * الفحص اللي كان ناقص: حساب مساعد اتوقف، وجلسة Firebase على جهازه لسه شغالة.
 * التطبيق كان بيعمل مستودع سحابي و`loadAll()` من الجلسة وحدها، فالجهاز كان بيفضل
 * ينزّل المرضى والدفعات. القاعدة: `mayLoadClinic()` بتفتح لـ`Ready` بس، والمكان
 * اللي بيستخدمها مفحوص في `gate/static_checks.py` (S16) — الاختبار ده بيثبت القرار،
 * والفحص الثابت بيثبت إن مفيش حد بيتخطاه.
 */
class IdentityGateTest {

    private val clinic = ClinicDoc(ownerUid = "u-doctor")

    private fun assistant(active: Boolean, perms: Map<String, Boolean> = emptyMap()) =
        Membership("u-assistant", "assistant@clinic.test", Role.ASSISTANT, active, perms)

    @Test
    fun only_a_ready_identity_may_load_the_clinic() {
        assertFalse(IdentityState.Unknown.mayLoadClinic())
        assertFalse(IdentityState.SignedOut.mayLoadClinic())
        assertFalse(IdentityState.Inactive("assistant@clinic.test").mayLoadClinic())
        assertFalse(IdentityState.Failed("مش عارفين نقرا").mayLoadClinic())
        assertTrue(
            IdentityState.Ready("u-assistant", "assistant@clinic.test", Role.ASSISTANT, emptyMap())
                .mayLoadClinic()
        )
    }

    @Test
    fun a_deactivated_assistant_is_never_ready_so_nothing_loads() {
        val id = Identity.resolve(clinic, assistant(active = false))
        assertTrue("الحساب الموقوف مش Ready", id is IdentityState.Inactive)
        assertFalse("ومفيش قراية عيادة على جهازه", id.mayLoadClinic())
    }

    @Test
    fun the_owner_without_a_membership_doc_is_still_admin() {
        val id = Identity.resolve(clinic, null, "u-doctor")
        assertTrue("المالك مش بيتقفل بره عيادته", id is IdentityState.Ready)
        assertEquals(Role.ADMIN, (id as IdentityState.Ready).role)
    }

    @Test
    fun anyone_else_without_a_membership_doc_is_refused() {
        // غياب المستند مش سلطة: اللي مش الـownerUid ماياخدش مدير، ولا حتى يقرا.
        val stranger = Identity.resolve(clinic, null, "u-assistant")
        assertTrue("مفيش عضوية ومش المالك = رفض", stranger is IdentityState.Failed)
        assertFalse(stranger.mayLoadClinic())

        // ومن غير ما نعرف مين بيسأل، مفيش سلطة برضه.
        val unknown = Identity.resolve(clinic, null, null)
        assertTrue(unknown is IdentityState.Failed)
        assertFalse(unknown.mayLoadClinic())
    }

    @Test
    fun a_member_without_an_owner_uid_and_without_a_membership_doc_is_refused() {
        val id = Identity.resolve(ClinicDoc(ownerUid = null), null, "u-doctor")
        assertTrue(id is IdentityState.Failed)
        assertFalse(id.mayLoadClinic())
    }
}
