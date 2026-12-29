package com.drbadr.myclinic.states

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * «خلص وحساب» لازم تعرض قايمة الأسعار.
 *
 * ده كان بلاغه هو: الشاشة بتفتح من غير ولا خدمة، فالخدمة اللي اتعملت في الكرسي
 * مالهاش سطر، والدكتور يكتبها بإيده أو مايسجلهاش. على الفرع ده القايمة اتضافت
 * (`BookingsScreen.kt` — «اختار خدمة من قايمة الأسعار» + `checkout_pick_*`)،
 * والاختبار ده بيقفل الباب إنها تختفي تاني.
 *
 * الحكم من الشاشة: النص ظاهر، وفيه زرار خدمة واحد على الأقل — مش من الكود.
 */
class CheckoutServiceListTest : StatesBase() {

    private fun priceButtons(): Int = count(
        SemanticsMatcher("زرار خدمة من قايمة الأسعار") { n ->
            n.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("checkout_pick_") == true
        }
    )

    @Test
    fun theCheckoutShowsThePriceList() {
        openBookings()
        val opened = openCheckout()
        assertTrue(
            "مفيش حجز مفتوح في الطابور، فالشاشة ماتفتحتش والاختبار ماقاسش حاجة — ده عيب في " +
                "التست مش في التطبيق. اللي على الشاشة: " + texts().take(20),
            opened
        )
        val label = awaitCondition(15_000) { texts().any { it.contains("اختار خدمة من قايمة الأسعار") } }
        val buttons = priceButtons()
        shot("checkout-service-list")
        assertTrue(
            "شاشة «خلص وحساب» فتحت من غير قايمة الأسعار: النص ظاهر=$label، " +
                "وزراير الخدمات=$buttons. يعني مفيش طريقة تسجّل خدمة اتعملت في الكرسي غير " +
                "الكتابة الحرّة. اللي على الشاشة: " + texts().take(30),
            label && buttons > 0
        )
    }
}
