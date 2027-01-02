package com.drbadr.myclinic

import com.drbadr.myclinic.core.ClinicDoc
import com.drbadr.myclinic.core.IdentityReader
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.mustLeave
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * الصلاحية بتتغيّر والمساعد فاتح التطبيق.
 *
 * الدكتور ٣٠/١٢: «انا عوزها لحظيه». [com.drbadr.myclinic.core.MembershipWatch] بقى
 * بيحسب الهوية من **نفس اللقطة** اللي وصلته (من غير قراية شبكة تانية)، عن طريق
 * [IdentityReader.stateOf] و[IdentityReader.memberOf] — نفس الدالتين اللي
 * [IdentityReader.load] بيستخدمهم عند الدخول.
 *
 * الاختبارات دي بتضرب نفس الدالتين بالقيم اللي اللقطة بتحملها، فبتقيس القرار
 * (الهوية والشاشة) مش الرسم: تغيير `perms` = شاشة بتتفتح أو بتتقفل في نفس اللحظة.
 */
class MembershipSnapshotTest {

    private val clinic = ClinicDoc(ownerUid = "doctor-uid", name = "عيادة النور")
    private val assistant = "assistant-uid"

    /** اللقطة اللي وصلت، مقروءة بنفس الدالة اللي المستمع بيستخدمها. */
    private fun stateOf(perms: Map<String, Any?>, active: Boolean = true, role: String? = "assistant") =
        IdentityReader.stateOf(
            uid = assistant,
            email = "assistant@clinic.test",
            clinic = clinic,
            member = IdentityReader.memberOf(
                uid = assistant,
                email = "assistant@clinic.test",
                exists = true,
                role = role,
                active = active,
                permsRaw = perms,
                memberEmail = "assistant@clinic.test",
                name = "سارة",
                label = null
            )
        )

    /**
     * تعديل مقصود (٢ يناير ٢٠٢٧): الفحص ده كان بيقيس «الإعدادات» كشاشة بمفتاح.
     * قرار الدكتور ١/١ إن الإعدادات مفتوحة لأي حساب والإخفاء بيحصل على الصفوف جوه
     * الصفحة (`permForRoute("settings") = null`)، فالمفتاح اللي بيقيسه بقى
     * «المصروفات»، ومعاه سطر بيتأكد إن الإعدادات فضلت مفتوحة من غير أي مفتاح.
     */
    @Test
    fun a_perm_turned_on_in_the_snapshot_unlocks_the_screen_now() {
        val before = stateOf(mapOf("expenses" to false))
        assertTrue("شاشة المصروفات المفروض تتقفل قبل التفعيل", mustLeave(before, "expenses"))
        assertFalse("الإعدادات مفتوحة لأي حساب (قرار الدكتور ١/١)", mustLeave(before, "settings"))

        val after = stateOf(mapOf("expenses" to true))
        assertFalse("شاشة المصروفات لازم تتفتح مع نفس اللقطة", mustLeave(after, "expenses"))
        assertTrue(after.can("expenses"))
    }

    @Test
    fun a_perm_pulled_in_the_snapshot_closes_the_screen_now() {
        val before = stateOf(mapOf("reports" to true))
        assertFalse(mustLeave(before, "reports"))

        val after = stateOf(mapOf("reports" to false))
        assertTrue("سحب التقارير لازم يقفل الشاشة وهو فاتح", mustLeave(after, "reports"))
    }

    @Test
    fun a_snapshot_without_the_qr_key_reads_as_no_qr() {
        // نفس حالة المساعد اللي مستنده قديم: ١١ مفتاح ومفيهوش `qr`.
        val old = stateOf(
            mapOf(
                "patients" to true, "accounts" to true, "expenses" to true,
                "reports" to true, "settings" to true, "prescribe" to true,
                "followups" to true, "backup" to true, "users" to true,
                "money_view" to false, "active" to true
            )
        )
        assertFalse("مفتاح مش موجود = ممنوع", old.can("qr"))
        assertTrue(stateOf(mapOf("qr" to true)).can("qr"))
    }

    @Test
    fun only_a_real_true_grants_a_perm() {
        // الصفحة ممكن تكتب نص أو رقم؛ القاعدة: `true` بس.
        val weird = stateOf(mapOf("settings" to "true", "reports" to 1, "expenses" to null))
        assertFalse(weird.can("settings"))
        assertFalse(weird.can("reports"))
        assertFalse(weird.can("expenses"))
    }

    @Test
    fun an_inactive_snapshot_leaves_the_clinic() {
        val gone = stateOf(mapOf("patients" to true), active = false)
        assertTrue("حساب متوقف لازم يخرج", gone is IdentityState.Inactive)
        assertFalse(gone.can("patients"))
    }

    @Test
    fun an_unknown_role_is_refused_not_promoted() {
        val unknown = stateOf(mapOf("patients" to true), role = "")
        assertTrue(unknown is IdentityState.Failed)
        assertFalse(unknown.can("patients"))
    }

    @Test
    fun the_owner_needs_no_member_doc_but_a_stranger_does() {
        val owner = IdentityReader.stateOf("doctor-uid", "doctor@clinic.test", clinic, null)
        assertTrue(owner is IdentityState.Ready)
        assertEquals(Role.ADMIN, (owner as IdentityState.Ready).role)

        val stranger = IdentityReader.stateOf(assistant, "x@clinic.test", clinic, null)
        assertTrue("غياب المستند مش سلطة", stranger is IdentityState.Failed)
    }
}
