package com.drbadr.myclinic.states

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * الوضع الليلي بيتقلب **والحوار مفتوح** — زي ما بيحصل لما التليفون يقلب لوحده على
 * المغرب، أو لما الدكتور يدوس الوضع الليلي في الدرج وهو بيسجّل دفعة.
 *
 * المتوقع: الحوار يفضل مفتوح، والمبلغ يفضل مكانه، والشكل يتغيّر من غير ما الشاشة تقع.
 * اللي بيتقاس هنا: الحوار والمبلغ والنصوص — مش الشكل نفسه. الشكل بيتقاس من الصور
 * اللي الاختبار بيسيبها (`dark-before` / `dark-night` / `dark-back`)، واللي بيراجعها
 * حد بيبص على البكسل، مش الاختبار.
 */
class DarkMidScreenTest : StatesBase() {

    private fun night(on: Boolean) {
        shell("cmd uimode night " + if (on) "yes" else "no")
        // النظام بيعمل إعادة رسم كاملة؛ بنستنى الشجرة تتقرا تاني بدل ما نقرا في نص التغيير.
        awaitCondition(20_000) { texts().isNotEmpty() }
        rule.waitForIdle()
    }

    @Test
    fun nightTurningOnWithThePaymentDialogOpenKeepsItAndItsAmount() {
        openPayments()
        openPaymentDialog()
        fillPayment("64")
        shot("dark-before")

        var openInNight = false
        var amountInNight: String? = null
        try {
            night(true)
            openInNight = exists(hasTestTag("payment_amount"))
            amountInNight = textOfTag("payment_amount")
            shot("dark-night")
        } finally {
            night(false)
        }

        val openBack = exists(hasTestTag("payment_amount"))
        val amountBack = textOfTag("payment_amount")
        shot("dark-back")
        assertTrue(
            "الحوار قفل لما الوضع الليلي اتقلب وهو مفتوح: في الليلي=$openInNight، " +
                "وبعد الرجوع للنهاري=$openBack. اللي على الشاشة: " + texts().take(25),
            openInNight && openBack
        )
        assertEquals(
            "المبلغ ضاع مع قلب الوضع الليلي: في الليلي «$amountInNight» وبعد الرجوع «$amountBack» (المكتوب 64)",
            "64", amountBack
        )
    }

    @Test
    fun nightTurningOnWithTheBookingFormOpenKeepsItAndItsText() {
        openBookings()
        openBookingForm()
        pickPatient()
        rule.onAllNodes(androidx.compose.ui.test.hasTestTag("booking_new_name")).onFirst()
            .performTextInput("2468")
        rule.waitForIdle()
        shot("dark-form-before")

        var openInNight = false
        try {
            night(true)
            openInNight = exists(hasTestTag("booking_new_name"))
            shot("dark-form-night")
        } finally {
            night(false)
        }
        val openBack = exists(hasTestTag("booking_new_name"))
        val textBack = textOfTag("booking_new_name")
        assertTrue(
            "فورم الحجز قفل مع قلب الوضع الليلي: في الليلي=$openInNight، وبعد الرجوع=$openBack. " +
                "اللي على الشاشة: " + texts().take(25),
            openInNight && openBack
        )
        assertEquals("نص الفورم ضاع مع قلب الوضع الليلي", "2468", textBack)
    }
}
