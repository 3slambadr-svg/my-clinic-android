package com.drbadr.myclinic

import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.followUpAfterAttend
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * قراره 28/12 على التطبيق: **الميعاد الجاي هو اللي بيحدده بإيده كل مرة. لو ما حددش،
 * مايبقاش فيه متابعة.**
 *
 * يعني «حضر» مابيقدّمش الميعاد ومابيعملش متابعة جديدة — نفس المستند بيتقفل (`done` مع
 * `lastAction`/`lastActionAt`) وبيخرج من قايمة المتابعات ومن الترحيل، والزيارة بتفضل في
 * ملف المريض. و«لم يحضر» بيسجل غياب من غير ما ينقل الميعاد لبكره.
 *
 * الفحوصين الأولانيين على الدالة الخالصة [followUpAfterAttend]، والتانيين على السلكة:
 * بيقروا `Screens.kt` نفسه، لأن الحكم ده جوه `onClick` مش دالة تتنده.
 */
class FollowupAttendTest {

    private val zone: ZoneId = ZoneId.of("Africa/Cairo")
    private val today: LocalDate = LocalDate.of(2026, 12, 28)
    private val at: Instant = today.atTime(17, 30).atZone(zone).toInstant()

    private fun followUp(
        due: LocalDate = today,
        everyDays: Int = 7,
        missedCount: Int = 0,
        origDate: LocalDate? = null,
    ) = FollowUp(
        id = "f1",
        patientId = "p1",
        patientName = "منى",
        due = due,
        note = "مراجعة",
        everyDays = everyDays,
        missedCount = missedCount,
        origDate = origDate,
    )

    @Test
    fun `attending closes the same follow-up and leaves its date alone`() {
        val f = followUp()
        val after = followUpAfterAttend(f, at)

        assertTrue("المتابعة بتتقفل", after.done)
        assertEquals("وبتتسجل زي الصفحة (`app.js:5213`)", FollowUp.ATTENDED, after.lastAction)
        assertEquals("وبوقتها", at, after.lastActionAt)
        assertEquals("الميعاد مابيتقدّمش — هو اللي بيحدده", today, after.due)
        assertEquals("ولا المدة بتتغيّر", 7, after.everyDays)
        assertEquals("ولا عدّاد الغياب", 0, after.missedCount)
        // الأصل بيتثبت على ميعاد المتابعة نفسها، مش بيفضل فاضي: لو «حضر» اتضغطت غلط
        // والحجز اتمسح، `restoredFollowUp` بترجّعها على `origDate` — ولو كان فاضي
        // كانت هترجع على النهاردة، يعني متابعة متأخرة ٣ أيام تتنقل للنهاردة.
        assertEquals("والأصل بيتثبت على ميعادها", today, after.origDate)
        assertEquals("ونفس المستند مش مستند جديد", "f1", after.id)
        assertEquals("ونفس المريض", "p1", after.patientId)
        assertFalse("ومش متلغية", after.cancelled)
    }

    @Test
    fun `attending an overdue follow-up keeps its overdue date and its original date`() {
        // متابعة فاتت ٣ أيام واتنقلت قبل كده مرة: الميعاد بيفضل زي ما هو، والأصل كمان —
        // عشان «مسح الحجز يرجّع المتابعة» يفضل على اللي كان متسجل.
        val due = today.minusDays(3)
        val original = today.minusDays(10)
        val after = followUpAfterAttend(followUp(due = due, missedCount = 2, origDate = original), at)

        assertEquals("الميعاد زي ما هو", due, after.due)
        assertEquals("والأصل زي ما هو", original, after.origDate)
        assertEquals("وعدّاد الغياب زي ما هو — القفل مش غياب", 2, after.missedCount)
        assertTrue(after.done)
    }

    // ------------------------------------------------------------------ السلكة

    private fun source(rel: String): String {
        for (c in listOf(rel, "app/$rel")) {
            val f = File(c)
            if (f.isFile) return f.readText()
        }
        fail("مش لاقي $rel من ${File(".").absolutePath}")
        error("unreachable")
    }

    /** نص الـlambda من أول قوسها لآخر قوس بيقفلها — عشان البحث يبقى جوه الفعل مش في الملف. */
    private fun bodyOf(src: String, signature: String): String {
        val start = src.indexOf(signature)
        assertTrue("مفيش حاجة بالشكل ده: $signature", start >= 0)
        val open = src.indexOf('{', start)
        assertTrue("مفيش جسم: $signature", open >= 0)
        var depth = 0
        for (i in open until src.length) {
            when (src[i]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return src.substring(open, i + 1)
                }
            }
        }
        fail("الجسم مابيقفلش: $signature")
        error("unreachable")
    }

    /**
     * الإجراءات بقت في `ui/HomeActions.kt` (١/١): «حضر» و«لم يحضر» مابقوش lambdas جوه
     * `Screens.kt`، الشاشتين بتنادي نفس الدالة — فالفحص بيتحاكم على الدالة.
     */
    private val actions = "src/main/java/com/drbadr/myclinic/ui/HomeActions.kt"

    @Test
    fun `the attend button closes the follow-up instead of moving it`() {
        val attend = bodyOf(source(actions), "internal fun AppState.attendFollowUp(")

        assertTrue(
            "«حضر» لازم يمشي على followUpAfterAttend — القفل مرة واحدة في core",
            attend.contains("followUpAfterAttend(")
        )
        assertFalse(
            "ومفيش ميعاد جديد بيتحسب من everyDays (كان due = today + everyDays)",
            attend.contains("plusDays(")
        )
        assertFalse(
            "ومفيش `due =` جديد على المتابعة",
            attend.contains("due =")
        )
        assertTrue(
            "والمريض لسه بيدخل طابور النهاردة بحجز «وصل» (ده اللي فضل زي ما هو)",
            attend.contains("BookingStatus.ARRIVED")
        )
    }

    @Test
    fun `the miss button moves the date through the one rule`() {
        val miss = bodyOf(source(actions), "internal fun AppState.missFollowUp(")

        // القرار ٢٩/١٢ (١٣:٣٧): «لم يحضر» بيرجّع الميعاد لليوم اللي بعده «زي الأول».
        // والنقلة نفسها في `followUpAfterMiss` في الكور — زي `followUpAfterAttend` —
        // عشان تتحكم عليها من غير أندرويد؛ `FollowupMissRolloverTest` بيقيس القاعدة
        // نفسها (due+1، prevDate، missedOn، rolledAt).
        assertTrue(
            "«لم يحضر» بينادي القاعدة الوحيدة",
            miss.contains("followUpAfterMiss(f, today, Instant.now())")
        )
        assertFalse(
            "ومفيش نسخة تانية من القاعدة جوه الشاشة",
            miss.contains("missedCount = f.missedCount + 1")
        )
        assertTrue(
            "وقبل الميعاد لسه ممنوع",
            miss.contains("followupMissAllowed(")
        )
    }
}
