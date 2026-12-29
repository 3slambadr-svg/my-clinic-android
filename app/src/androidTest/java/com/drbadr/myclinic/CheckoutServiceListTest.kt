package com.drbadr.myclinic

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.bookings.BookingsPage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * «خلص وحساب» على حجز من غير خدمة: الخدمة بتتاختار من قايمة الأسعار.
 *
 * العيب اللي لقاه الدكتور بنفسه في `feb2043`: فتح «خلص» على حجز من غير خدمة، فمكانش
 * قدامه غير حقلين كتابة حرة («خدمة زيادة» + «السعر») والإجمالي صفر — «ازاي اكتب خدمه
 * وحط السعر». القايمة نفسها كانت موجودة في التطبيق وبتستخدمها شاشة الحجز وحوار
 * «زيارة / خدمة»، بس مش شاشة «خلص».
 *
 * الحكم على الشاشة اللي الدكتور بيشوفها: السطر اللي بيتضاف والإجمالي اللي بيتحرك.
 * الخدمات من بذرة العرض (`s1` كشف 50 · `s3` تنظيف جير 250).
 */
@RunWith(AndroidJUnit4::class)
class CheckoutServiceListTest {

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
    fun theServiceIsPickedFromThePriceListAndTheTotalMoves() {
        val s = doctor()
        val booking = s.repo.bookings().first { it.id == "b1" }

        openCheckout(s)

        rule.onNodeWithTag("checkout_pick_s1").performScrollTo().performClick()
        rule.waitForIdle()

        rule.onNodeWithText("• كشف — 50 ج.م").assertExists()
        rule.onNodeWithText("الإجمالي بعد الخصم: " + Fmt.money(booking.price + 50.0)).assertExists()
    }

    @Test
    fun twoServicesFromTheListAddTwoLines() {
        val s = doctor()
        val booking = s.repo.bookings().first { it.id == "b1" }

        openCheckout(s)

        rule.onNodeWithTag("checkout_pick_s1").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("checkout_pick_s3").performScrollTo().performClick()
        rule.waitForIdle()

        rule.onNodeWithText("• كشف — 50 ج.م").assertExists()
        rule.onNodeWithText("• تنظيف جير — 250 ج.م").assertExists()
        rule.onNodeWithText("الإجمالي بعد الخصم: " + Fmt.money(booking.price + 300.0)).assertExists()
    }

    /** الكتابة الحرة فضلت موجودة — خيار تاني جنب القايمة، مش بدالها. */
    @Test
    fun theFreeTextRowStillAddsAService() {
        val s = doctor()
        val booking = s.repo.bookings().first { it.id == "b1" }

        openCheckout(s)

        rule.onNodeWithTag("checkout_service_name").performScrollTo().performTextInput("حشو")
        rule.onNodeWithTag("checkout_service_price").performTextInput("600")
        rule.onNodeWithText("إضافة").performClick()
        rule.waitForIdle()

        rule.onNodeWithText("• حشو — 600 ج.م").assertExists()
        rule.onNodeWithText("الإجمالي بعد الخصم: " + Fmt.money(booking.price + 600.0)).assertExists()
    }
}
