package com.drbadr.myclinic

import com.drbadr.myclinic.core.CheckoutFollowUp
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.FOLLOWUP_CANCELLED
import com.drbadr.myclinic.core.FOLLOWUP_MOVED
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.applyCheckoutFollowUp
import com.drbadr.myclinic.core.checkoutFollowUp
import com.drbadr.myclinic.core.checkoutFollowUpDays
import com.drbadr.myclinic.core.openFollowUpOf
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
 * قراره 28/12 على التطبيق: **الميعاد الجاي بيتحدد من شاشة الدفع، ولو ما حددش ميعاد
 * مايبقاش فيه متابعة.** «حضر» مش هنا — القفل في [com.drbadr.myclinic.core.followUpAfterAttend].
 *
 * الفحوص الأولى على الحكم (`checkoutFollowUp`)، واللي بعدها على الكتابة في المستودع
 * (`applyCheckoutFollowUp` مع [DemoRepo])، والأخيرة على الحوار نفسه: بتقرا
 * `BookingsScreen.kt` لأن الشاشة مش دالة تتنده.
 */
class CheckoutFollowUpTest {

    private val zone: ZoneId = ZoneId.of("Africa/Cairo")
    private val today: LocalDate = LocalDate.of(2026, 12, 28)
    private val at: Instant = today.atTime(17, 30).atZone(zone).toInstant()

    private fun fu(
        id: String = "f1",
        pid: String = "p1",
        due: LocalDate = today.plusDays(4),
        done: Boolean = false,
        cancelled: Boolean = false,
    ) = FollowUp(id = id, patientId = pid, patientName = "منى", due = due, done = done, cancelled = cancelled)

    private fun repo() = DemoRepo(today, canBrowsePatients = true)

    // ------------------------------------------------------------------ الحكم

    @Test
    fun `the follow-up the screen shows is the nearest open one for that patient`() {
        val rows = listOf(
            fu(id = "far", due = today.plusDays(9)),
            fu(id = "near", due = today.plusDays(2)),
            fu(id = "closed", due = today, done = true),
            fu(id = "cancelled", due = today, cancelled = true),
            fu(id = "other", pid = "p2", due = today)
        )

        assertEquals("الأقرب تاريخًا هي اللي بتظهر", "near", openFollowUpOf(rows, "p1")?.id)
        assertNull("مريض مالوش متابعة مفتوحة مابيتعرضش له حاجة", openFollowUpOf(rows, "p3"))
        assertNull(
            "والمتابعة اللي خلصت أو اتلغت مش «قايمة»",
            openFollowUpOf(listOf(fu(done = true), fu(id = "x", cancelled = true)), "p1")
        )
    }

    @Test
    fun `a typed date is the next appointment, on the open follow-up or as a new one`() {
        val open = fu()
        val typed = today.plusDays(7)

        val onExisting = checkoutFollowUp(open, typed, false)
        assertTrue("لازم يكون ميعاد", onExisting is CheckoutFollowUp.Set)
        val set = onExisting as CheckoutFollowUp.Set
        assertEquals("الميعاد اللي اتحدد", typed, set.due)
        assertEquals("وهو اللي هيتكتب على المتابعة القايمة", "f1", set.open?.id)

        val fresh = checkoutFollowUp(null, typed, false) as CheckoutFollowUp.Set
        assertNull("ومفيش متابعة قايمة يعني واحدة جديدة", fresh.open)
    }

    @Test
    fun `an empty box means no follow-up`() {
        assertEquals(
            "مفيش ميعاد ومفيش إلغاء: مفيش كتابة",
            CheckoutFollowUp.None,
            checkoutFollowUp(fu(), null, false)
        )
        assertEquals(
            "و«بدون متابعة» ومفيش متابعة قايمة: مفيش كتابة برضه",
            CheckoutFollowUp.None,
            checkoutFollowUp(null, null, true)
        )
    }

    @Test
    fun `the clear button cancels the open follow-up`() {
        val open = fu()
        val plan = checkoutFollowUp(open, null, true)
        assertTrue(plan is CheckoutFollowUp.Cancel)
        assertEquals("نفس المستند هو اللي بيتلغي", "f1", (plan as CheckoutFollowUp.Cancel).followUp.id)
    }

    @Test
    fun `the quick buttons are the five the page has`() {
        assertEquals(listOf(1, 2, 7, 15, 30), checkoutFollowUpDays.map { it.first })
        assertEquals(
            listOf("بعد يوم", "بعد يومين", "بعد أسبوع", "بعد 15 يوم", "بعد شهر"),
            checkoutFollowUpDays.map { it.second }
        )
    }

    // ------------------------------------------------------------------ الكتابة
    //
    // `DemoRepo` مش فاضي: بيزرع متابعتين — `f1` لأحمد (p1) بتاريخ اليوم−٢، و`f2` لمنى (p2)
    // بتاريخ اليوم+٥. فالفحوص هنا بتشتغل على مريض خاص بيها (`px`) وبتقرا بالمعرّف، عشان ما
    // تتعلّقش بزرع المستودع ولا بعدد صفوفه.

    @Test
    fun `a typed date moves the open follow-up and does not write a second one`() {
        val repo = repo()
        val open = fu(id = "fx", pid = "px", due = today.plusDays(4))
        repo.addFollowUp(open)
        val typed = today.plusDays(7)

        val message = applyCheckoutFollowUp(
            repo, "b1", "px", "منى", checkoutFollowUp(open, typed, false), at
        )

        val rows = repo.followUps().filter { it.patientId == "px" }
        assertEquals("متابعة واحدة بس", 1, rows.size)
        assertEquals("الميعاد الجديد", typed, rows.first().due)
        assertEquals("وبيتسجل زي الصفحة", FOLLOWUP_MOVED, rows.first().lastAction)
        assertEquals(at, rows.first().lastActionAt)
        assertFalse("ومش متقفلة — ده ميعاد جاي", rows.first().done)
        assertFalse(rows.first().cancelled)
        assertEquals("والرسالة بتقول الميعاد", " · الميعاد الجاي " + Fmt.date(typed), message)
    }

    @Test
    fun `a typed date with no open follow-up writes a new one tied to the booking`() {
        val repo = repo()
        val typed = today.plusDays(2)

        val message = applyCheckoutFollowUp(
            repo, "b9", "px", "منى", checkoutFollowUp(null, typed, false), at
        )

        val rows = repo.followUps().filter { it.patientId == "px" }
        assertEquals("متابعة واحدة اتكتبت", 1, rows.size)
        assertEquals("معرّفها من الحجز — إعادة المحاولة بتكتب نفس المستند", "fub9", rows.first().id)
        assertEquals(typed, rows.first().due)
        assertEquals("px", rows.first().patientId)
        assertEquals("منى", rows.first().patientName)
        assertFalse(rows.first().done)
        assertFalse(rows.first().cancelled)
        assertEquals("مفيش إجراء سابق على متابعة جديدة", "", rows.first().lastAction)
        assertEquals(" · الميعاد الجاي " + Fmt.date(typed), message)
    }

    @Test
    fun `an empty box writes nothing and leaves the open follow-up alone`() {
        val repo = repo()
        val open = fu(id = "fx", pid = "px", due = today.plusDays(4))
        repo.addFollowUp(open)

        val message = applyCheckoutFollowUp(
            repo, "b1", "px", "منى", checkoutFollowUp(open, null, false), at
        )

        val rows = repo.followUps().filter { it.patientId == "px" }
        assertEquals("مفيش متابعة جديدة", 1, rows.size)
        assertEquals("والميعاد زي ما هو", today.plusDays(4), rows.first().due)
        assertEquals("ومفيش إجراء اتكتب", "", rows.first().lastAction)
        assertEquals("ومفيش سطر في الرسالة", "", message)
    }

    @Test
    fun `an empty box with no open follow-up writes nothing at all`() {
        val repo = repo()
        val message = applyCheckoutFollowUp(
            repo, "b1", "px", "منى", checkoutFollowUp(null, null, false), at
        )
        assertTrue("مفيش متابعة اتكتبت", repo.followUps().none { it.patientId == "px" })
        assertEquals("", message)
    }

    @Test
    fun `the clear button cancels the open follow-up instead of deleting it`() {
        val repo = repo()
        val open = fu(id = "fx", pid = "px")
        repo.addFollowUp(open)

        val message = applyCheckoutFollowUp(
            repo, "b1", "px", "منى", checkoutFollowUp(open, null, true), at
        )

        val row = repo.followUps().first { it.id == "fx" }
        assertTrue("اتلغت", row.cancelled)
        assertFalse("ومش «حضر»", row.done)
        assertEquals(FOLLOWUP_CANCELLED, row.lastAction)
        assertTrue("ووقت القفل اتكتب معها", row.closedAt.isNotBlank())
        assertEquals(" · المتابعة اتلغت", message)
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

    private val bookings = "src/main/java/com/drbadr/myclinic/ui/bookings/BookingsScreen.kt"

    @Test
    fun `the checkout screen has the follow-up section and reads its decision from core`() {
        val dialog = bodyOf(source(bookings), "internal fun CheckoutDialog(")

        assertTrue("القسم موجود باسمه في الصفحة", dialog.contains("الميعاد الجاي (متابعة)"))
        assertTrue("وبخانة تاريخ", dialog.contains("checkout_followup_date"))
        assertTrue("والأزرار الخمسة من core", dialog.contains("checkoutFollowUpDays"))
        assertTrue("والمتابعة القايمة اللي بتظهر", dialog.contains("openFollowUpOf("))
        assertTrue("و«بدون متابعة»/«إلغاء المتابعة القايمة»", dialog.contains("إلغاء المتابعة القايمة"))
        assertTrue("الحكم في core", dialog.contains("checkoutFollowUp(openFu, fuTyped, fuClear)"))
        assertTrue("والكتابة في core", dialog.contains("applyCheckoutFollowUp("))
        assertTrue("والتاريخ الغلط بيتوقف قبل أي كتابة", dialog.contains("Fmt.day(fuText)"))
        assertTrue(
            "والقسم والكتابة على صلاحية «حجز» زي الصفحة",
            dialog.contains("val canFu = state.identity.can(\"book\")") && dialog.contains("if (canFu) {")
        )
    }

    @Test
    fun `the checkout still closes the booking and does not touch the queue`() {
        val dialog = bodyOf(source(bookings), "internal fun CheckoutDialog(")
        assertTrue(
            "«حفظ» لسه بيقفل الحجز زي ما هو — المتابعة زيادة على الشاشة، مش تغيير في الحجز",
            dialog.contains("setBookingStatus(booking.id, BookingStatus.DONE)")
        )
        assertFalse(
            "ومفيش «تعديل ميعاد» لمتابعة قايمة من هنا (مش مطلوب)",
            dialog.contains("تعديل الميعاد")
        )
    }
}
