package com.drbadr.myclinic.stress

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * المقاطعة: رجوع في نص الفورم، دوران الشاشة في نص الفورم وفي نص الحوار،
 * والتطبيق في الخلفية وبنسيبه شوية وبعدين نرجع.
 *
 * **اللي مش هنا، وبيده سبب:** قتل التطبيق (سحب المهمة من قايمة التطبيقات) في نص كتابة
 * مش ممكن يتقاس من جوه التطبيق — الاختبار بيشتغل في نفس العملية، فقتل العملية بيقتل
 * الاختبار نفسه قبل ما يقول أي حاجة. الحالتين دول (اتقتل وهو بيكتب، واتقتل والفورم
 * نصّه مكتوب) لازم يتقاسوا من برّه العملية: من شغّال ADB (زي gate/drive.py) أو من
 * lane بيدوس `am force-stop` في نص الثانية اللي بعد الحفظ. مش مسجّلين هنا كـ pass.
 */
class InterruptionTest : ClinicStressBase() {

    @Test
    fun backOnHalfFilledFormLeavesNoGhost() {
        openBookings()
        val before = counter("محجوز")

        openBookingForm()
        pickPatient()
        rule.onAllNodes(hasTestTag("booking_new_name")).onFirst().performTextInput("777")
        rule.waitForIdle()

        // الفورم لازم يكون مفتوح قبل ما ندوس رجوع. لو مافتحش، الدوسة بتقيس حاجة
        // تانية خالص وwaitFormClosed بترجع true على فورم مقفول أصلاً — يعني
        // الاختبار يعدّي وهو ماقاسش حاجة.
        assertTrue(
            "فورم الحجز مافتحش، فالرجوع ده ماقاسش الفورم. الاختبار بيقيس الفورم مش نفسه.",
            formOpen()
        )
        // الكيبورد بياكل أول رجوع (أو أول اتنين) — اللوج من #185.
        backOutOfForm()
        val closed = waitFormClosed(10_000)
        assertTrue(
            "مفتاح الرجوع ماقفلش فورم الحجز — الفورم لسه على الشاشة، والوحيد اللي بيقفله " +
                "هو زرار «إلغاء» بتاع التطبيق.",
            closed
        )

        val after = counter("محجوز")
        assertEquals(
            "الرجوع على فورم نصّه مكتوب سجل حجز برضه: «محجوز» $before → $after. " +
                "ده سجل شبح — المستخدم مادوسش حفظ.",
            before,
            after
        )

        // والفورم لما يتفتح تاني لازم يفتح فاضي: نص المحاولة اللي اتلغت مش ملك الحجز الجاي.
        openBookingForm()
        val name = textOfTag("booking_new_name")
        val search = textOfTag("booking_patient_search")
        assertTrue(
            "الفورم اتفتح تاني وفيه نص المحاولة القديمة (الاسم: «$name»، البحث: «$search»). " +
                "الحجز الجاي ممكن يتسجل على مريض المستخدم ماختارهوش المرة دي.",
            name.isNullOrBlank() && search.isNullOrBlank()
        )
    }

    @Test
    fun rotationMidFormKeepsTheFormAndItsText() {
        openBookings()
        openBookingForm()
        pickPatient()
        rule.onAllNodes(hasTestTag("booking_new_name")).onFirst().performTextInput("2468")
        rule.waitForIdle()

        var landscapeOpen = false
        var landscapeText: String? = null
        var portraitOpen = false
        var portraitText: String? = null
        try {
            rotateTo(landscape = true)
            landscapeOpen = exists(hasTestTag("booking_new_name"))
            landscapeText = textOfTag("booking_new_name")
            rotateTo(landscape = false)
            portraitOpen = exists(hasTestTag("booking_new_name"))
            portraitText = textOfTag("booking_new_name")
        } finally {
            restoreRotation()
        }

        assertTrue(
            "دوران الشاشة والفورم مفتوح قفله: مفتوح في الأفقي=$landscapeOpen، " +
                "ورجع في الرأسي=$portraitOpen، والنص في الأفقي=«$landscapeText». " +
                "لفة إيد واحدة بترمي كل اللي المستخدم كتبه.",
            landscapeOpen && portraitOpen
        )
        assertEquals(
            "الفورم عاش الدوران ونصه ماضاعش: في الأفقي «$landscapeText» وفي الرأسي «$portraitText» " +
                "(المكتوب «2468»).",
            "2468",
            portraitText
        )
    }

    @Test
    fun rotationMidPaymentDialogKeepsTheAmount() {
        openPayments()
        openPaymentDialog()
        rule.onAllNodes(hasTestTag("payment_amount")).onFirst().performTextReplacement("64")
        rule.waitForIdle()

        var landscapeOpen = false
        var landscapeAmount: String? = null
        var portraitOpen = false
        var portraitAmount: String? = null
        try {
            rotateTo(landscape = true)
            landscapeOpen = exists(hasTestTag("payment_amount"))
            landscapeAmount = textOfTag("payment_amount")
            rotateTo(landscape = false)
            portraitOpen = exists(hasTestTag("payment_amount"))
            portraitAmount = textOfTag("payment_amount")
        } finally {
            restoreRotation()
        }

        assertTrue(
            "دوران الشاشة وحوار الدفعة مفتوح قفله: مفتوح في الأفقي=$landscapeOpen، " +
                "ورجع في الرأسي=$portraitOpen، والمبلغ في الأفقي=«$landscapeAmount». " +
                "دفعة نصّها مكتوب بتضيع بلفة إيد.",
            landscapeOpen && portraitOpen
        )
        assertEquals(
            "الحوار عاش الدوران ومبلغه ماضاعش: في الأفقي «$landscapeAmount» وفي الرأسي " +
                "«$portraitAmount» (المكتوب «64»).",
            "64",
            portraitAmount
        )
    }

    @Test
    fun backgroundedWithUnsavedInputKeepsIt() {
        openBookings()
        openBookingForm()
        pickPatient()
        rule.onAllNodes(hasTestTag("booking_new_name")).onFirst().performTextInput("1357")
        rule.waitForIdle()

        backgroundFor(4_000)

        val open = exists(hasTestTag("booking_new_name"))
        val text = textOfTag("booking_new_name")
        assertTrue(
            "التطبيق راح الخلفية ورجع والفورم اتقفل (مفتوح=$open). الرجوع من الخلفية مش " +
                "إلغاء — اللي المستخدم بيكتبه لازم يلاقيه.",
            open
        )
        assertEquals(
            "التطبيق راح الخلفية ورجع والفورم فتح بنص ناقص: «$text» بدل «1357».",
            "1357",
            text
        )
    }
}
