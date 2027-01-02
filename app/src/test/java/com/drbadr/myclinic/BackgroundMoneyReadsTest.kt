package com.drbadr.myclinic

import com.drbadr.myclinic.core.BOOKING_BRIEF
import com.drbadr.myclinic.core.DRUG_BRIEF
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.MONEY_COLLECTIONS
import com.drbadr.myclinic.core.PENDING_COLLECTIONS
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.SERVICE_BRIEF
import com.drbadr.myclinic.core.collectionsForMoney
import com.drbadr.myclinic.core.moneyAllowedFor
import com.drbadr.myclinic.core.windowsForMoney
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * «ممنوع سلطة من غياب حاجة» — في الشغل اللي بيشتغل والتطبيق مقفول.
 *
 * **الثغرة اللي الملف ده بيقفلها:** `readableCollections()` كانت بتقرا `actor == null`
 * على إنه «شغل خلفي، والاتنين للمدير أصلًا» وبترجّع كل المجموعات. `ReminderWorker`
 * بيبني مستودعه من غير هوية (مالوش هوية في الذاكرة)، وشرطه عضوية مفعّلة بس — يعني
 * بيشتغل على تليفون المساعد كمان. النتيجة: `loadFull` كانت بتنزّل `payments`
 * و`expenses` و`discounts` و`visits` في كاش فايرستور على جهاز مساعد مالوش
 * «الحسابات»، والمستمع اللحظي كان بيتفتح على نفس المجموعات.
 *
 * المستودع بقى بياخد «فلوس للقراية» صريحة لما مفيش هوية، والقرار كله في دالة نقية
 * عشان يتقاس من غير جهاز ومن غير سحابة.
 */
class BackgroundMoneyReadsTest {

    private fun assistant(perms: Map<String, Boolean>) =
        IdentityState.Ready("u1", "a@b.c", Role.ASSISTANT, perms)

    private fun doctor() = IdentityState.Ready("u0", "d@b.c", Role.ADMIN, emptyMap())

    @Test
    fun a_background_repo_without_money_permission_never_reads_the_money_collections() {
        val names = collectionsForMoney(false)
        MONEY_COLLECTIONS.forEach { assertFalse("لازم $it يغيب", it in names) }
        // واللي مالهوش فلوس يفضل يتقري: المرضى والمتابعات والخدمات والمستلزمات والروشتات.
        listOf("patients", "followups", "supplies", "prescriptions").forEach {
            assertTrue("لازم $it يفضل", it in names)
        }
        // والحجز والخدمة والدوا بيتقروا من نسختهم اللي بلا أسعار.
        assertTrue(BOOKING_BRIEF in names)
        assertTrue(SERVICE_BRIEF in names)
        assertTrue(DRUG_BRIEF in names)
        assertFalse("bookings" in names)
        assertFalse("services" in names)
        assertFalse("drugs" in names)
    }

    @Test
    fun with_money_permission_the_repo_reads_everything_like_before() {
        assertEquals(PENDING_COLLECTIONS, collectionsForMoney(true))
    }

    @Test
    fun the_live_listeners_follow_the_same_rule() {
        val without = windowsForMoney(false).map { it.name }
        MONEY_COLLECTIONS.forEach { assertFalse("مستمع على $it ممنوع", it in without) }
        assertTrue(BOOKING_BRIEF in without)
        assertFalse("bookings" in without)
        // ومع الفلوس: نفس النوافذ اللي كانت، من غير أي قص.
        assertTrue(windowsForMoney(true).isNotEmpty())
        assertTrue("bookings" in windowsForMoney(true).map { it.name })
    }

    @Test
    fun the_live_identity_wins_over_what_the_background_worker_claims() {
        // مساعد مالوش «الحسابات»: حتى لو الشغل الخلفي قال «مسموح»، الهوية الحيّة أصدق.
        assertFalse(moneyAllowedFor(assistant(emptyMap()), true))
        // والدكتور: حتى لو الشغل الخلفي قال «ممنوع»، هو كامل.
        assertTrue(moneyAllowedFor(doctor(), false))
        // مساعد بـ«الحسابات».
        assertTrue(moneyAllowedFor(assistant(mapOf("accounts" to true)), null))
        // مساعد بـ«فلوس للقراية» بس.
        assertTrue(moneyAllowedFor(assistant(mapOf("money_view" to true)), null))
    }

    @Test
    fun the_reminder_worker_answers_from_the_membership_document() {
        // اللي بيوصل من `MembershipGate.canSeeMoney` هو القرار لما مفيش هوية.
        assertFalse(moneyAllowedFor(null, false))
        assertTrue(moneyAllowedFor(null, true))
        // والافتراضي لما محدش قال حاجة: زي ما كان (مستودعات التستات والهارنس).
        assertTrue(moneyAllowedFor(null, null))
    }
}
