package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.bookings.BookingsPage
import com.drbadr.myclinic.ui.patients.statementRows
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * الخصم وسعر الخدمة **من شاشة «خلص» نفسها** (طلبه 29/12 18:24).
 *
 * كان في الشاشة دي: سعر الحجز والخصم بيتقروا من الحجز ويتطبعوا للقراءة بس، والإجمالي
 * مكتوب فوقه «بعد الخصم» ومفيش خانة تعمل خصم. الخانتين دول بيتكتبوا هنا، والحكم على
 * اللي بيتحفظ فعلًا مش على اللي مكتوب في الكود:
 *
 * 1. تعديل السعر بيتحفظ على **الزيارة** — وقايمة الأسعار (`repo.services()`) ماتتلمسش.
 * 2. الخصم بينزل من الإجمالي وبيتحفظ على الزيارة، فبيظهر في الكشف تحت تاريخ الزيارة
 *    (النهاردة) — مش سطر بتاريخ 01/01/1970.
 *
 * الخدمة من بذرة العرض: `s1` كشف بـ50. الحجز `b1`.
 */
@RunWith(AndroidJUnit4::class)
class CheckoutDiscountTest {

    @get:Rule
    val rule = createComposeRule()

    private fun doctor(): AppState {
        val s = AppState(demo = true)
        s.identity = IdentityState.Ready(
            uid = "u-doctor",
            email = "doctor@clinic.test",
            role = Role.ADMIN,
            perms = emptyMap()
        )
        return s
    }

    private fun openCheckout(s: AppState) {
        rule.setContent { MaterialTheme { BookingsPage(s) } }
        rule.onNodeWithTag("booking_row_b1").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText("خلص وحساب").performClick()
        rule.waitForIdle()
    }

    @Test
    fun theServicePriceIsEditedForThisVisitOnly() {
        val s = doctor()
        val booking = s.repo.bookings().first { it.id == "b1" }
        val listPriceBefore = s.repo.services().first { it.id == "s1" }.price

        openCheckout(s)

        rule.onNodeWithTag("checkout_pick_s1").performScrollTo().performClick()
        rule.waitForIdle()
        // الخانة جاية بسعر القايمة، مش فاضية
        rule.onNodeWithTag("checkout_extra_price_0").assertTextContains("50")

        // الدكتور داس على السعر وكتب 30
        rule.onNodeWithTag("checkout_extra_price_0").performScrollTo().performTextClearance()
        rule.onNodeWithTag("checkout_extra_price_0").performTextInput("30")
        rule.waitForIdle()

        rule.onNodeWithText("الإجمالي بعد الخصم: " + Fmt.money(booking.price + 30.0)).assertExists()

        rule.onNodeWithText("حفظ").performClick()
        rule.waitForIdle()

        val visit = s.repo.visitsOf(booking.patientId).first { it.bookingId == "b1" }
        assertEquals(
            "سطر الخدمة اتحفظ بسعر الزيارة (30) مش بسعر القايمة",
            30.0,
            visit.services.first { it.serviceId == "s1" }.price,
            0.01
        )
        assertEquals(
            "والصافي على الزيارة = سعر الحجز + 30",
            booking.price + 30.0,
            visit.priceOverride ?: 0.0,
            0.01
        )
        assertEquals(
            "وقايمة الأسعار المحفوظة ماتلمستش",
            listPriceBefore,
            s.repo.services().first { it.id == "s1" }.price,
            0.01
        )
    }

    /**
     * «حفظ» بيفضل في متناول الإيد بعد ما الكارت كبر، والدوسة عليه بتسجّل الحجز فعلًا.
     *
     * الدكتور ٣٠/١٢: تليفونه vivo V19 على أندرويد ١٠/١١ (api29/30)، والكارت زوّد طول
     * الحوار. الزرار مثبّت **بره** منطقة السكرول (`Column.weight(1f).verticalScroll`
     * جوه، والأزرار بعدها)، فالتست بيدوسه من غير سكرول — ولو الزرار اتحرك جوه السكرول
     * أو خرج بره الشاشة، `assertIsDisplayed` هيقع.
     */
    @Test
    fun theSummaryKeepsSaveReachableAndSavingWorks() {
        val s = doctor()
        val booking = s.repo.bookings().first { it.id == "b1" }
        val paymentsBefore = s.repo.paymentsOf(booking.patientId).size
        openCheckout(s)
        rule.onNodeWithTag("checkout_pick_s1").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("checkout_discount").performScrollTo().performTextInput("20")
        rule.waitForIdle()
        rule.onNodeWithTag("checkout_paid").performScrollTo().performTextClearance()
        rule.onNodeWithTag("checkout_paid").performTextInput("10")
        rule.waitForIdle()

        rule.onNodeWithText("حفظ").assertIsDisplayed()
        rule.onNodeWithText("حفظ").performClick()
        rule.waitForIdle()

        val visit = s.repo.visitsOf(booking.patientId).first { it.bookingId == "b1" }
        assertEquals("الخصم اتحفظ على الزيارة", 20.0, visit.discount, 0.01)
        val payments = s.repo.paymentsOf(booking.patientId)
        assertEquals("اتسجلت دفعة واحدة", paymentsBefore + 1, payments.size)
        assertEquals("والمبلغ اللي اتكتب هو اللي اتسجل", 10.0, payments.last().amount, 0.01)
    }

    /**
     * خانة المدفوع بتفتح متملّية، والكتابة فوقها **بتستبدل** مش بتضيف.
     *
     * الدكتور ٣٠/١٢: الخانة كانت ٥٠٣٠ بعد ما كتب ٥٠، والكارت قال «له ٥٬٠٠٠» وهو بيطالب.
     * التملية نفسها مطلوبة (دوسة واحدة تحصّل الكل)، فاللي بيتغيّر هو التحديد وقت التركيز.
     */
    @Test
    fun typingOverTheFilledPaymentReplacesIt() {
        val s = doctor()
        openCheckout(s)
        val due = s.repo.bookings().first { it.id == "b1" }.price.toLong().toString()
        rule.onNodeWithTag("checkout_paid").assertTextEquals(due)
        rule.onNodeWithTag("checkout_paid").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("checkout_paid").performTextInput("50")
        rule.waitForIdle()
        rule.onNodeWithTag("checkout_paid").assertTextEquals("50")
    }

    /** ومن غير كتابة: التركيز لوحده مايغيّرش الرقم — الدوسة الواحدة لسه بتحصّل الكل. */
    @Test
    fun focusingTheFilledPaymentKeepsTheWholeAmount() {
        val s = doctor()
        openCheckout(s)
        val due = s.repo.bookings().first { it.id == "b1" }.price.toLong().toString()
        rule.onNodeWithTag("checkout_paid").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("checkout_paid").assertTextEquals(due)
    }

    @Test
    fun theDiscountComesOffTheTotalAndLandsOnTheVisit() {
        val s = doctor()
        val booking = s.repo.bookings().first { it.id == "b1" }
        val gross = booking.price + 50.0

        openCheckout(s)

        rule.onNodeWithTag("checkout_pick_s1").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("checkout_discount").performScrollTo().performTextInput("20")
        rule.waitForIdle()

        rule.onNodeWithText("الإجمالي بعد الخصم: " + Fmt.money(gross - 20.0)).assertExists()

        rule.onNodeWithText("حفظ").performClick()
        rule.waitForIdle()

        val visit = s.repo.visitsOf(booking.patientId).first { it.bookingId == "b1" }
        assertEquals("الخصم اتحفظ على الزيارة", 20.0, visit.discount, 0.01)
        assertEquals("والصافي بعد الخصم", gross - 20.0, visit.priceOverride ?: 0.0, 0.01)

        // الكشف: سطر الزيارة بيحمل خصمه وتاريخه تاريخ الزيارة (النهاردة).
        val row = statementRows(s.repo, booking.patientId).first { it.charge && it.at == visit.at }
        assertEquals("الكشف بيوري خصم الزيارة", 20.0, row.discount, 0.01)
        assertEquals("وإجماليها", gross, row.gross, 0.01)
        assertTrue(
            "ومفيش سطر خصم بتاريخ 1970 من الشاشة دي",
            statementRows(s.repo, booking.patientId).none { it.at == java.time.Instant.EPOCH }
        )
    }
}
