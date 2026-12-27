package com.drbadr.myclinic

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * الفحص الستاتيكي لزرار الطابور وأفعال المتابعة في الشاشة الرئيسية.
 *
 * العيب اللي الدكتور وقف قدامه: «زرار وصل وخلص ودخل مش شغالين». السبب مش الدوسة —
 * المستودع بيحفظ في قايمة عادية مش observable، وكل كتابة بتزوّد `AppState.revision`،
 * والشاشة اللي مابتقراهوش مابتترسمش تاني. الطابور وأفعال المتابعة كانوا بيكتبوا
 * ويجوّزوا العدّاد من غير ما `HomeScreen` تقرا الرقم، فالصف بيفضل على حالته والدوسة
 * تبان ميتة (والكتابة بتتكرر على نفس الحالة في كل دوسة).
 *
 * زي [PendingLabelWiringTest]: بيقرا الملف المصدري، من غير أندرويد ومن غير شبكة.
 * بيفشل لو النداء اتشال — مش لو الملف اتعمله reformat.
 */
class HomeQueueWiringTest {

    private fun source(rel: String): String {
        for (c in listOf(rel, "app/$rel")) {
            val f = File(c)
            if (f.isFile) return f.readText()
        }
        fail("مش لاقي $rel من ${File(".").absolutePath}")
        error("unreachable")
    }

    private fun screens(): String = source("src/main/java/com/drbadr/myclinic/ui/Screens.kt")

    private fun bookings(): String = source("src/main/java/com/drbadr/myclinic/ui/bookings/BookingsScreen.kt")

    private fun bodyOf(src: String, signature: String): String {
        val start = src.indexOf(signature)
        assertTrue("مفيش دالة بالشكل ده: $signature", start >= 0)
        val open = src.indexOf('{', start)
        assertTrue("مفيش جسم للدالة: $signature", open >= 0)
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
        fail("جسم الدالة مابيقفلش: $signature")
        error("unreachable")
    }

    private fun flat(s: String): String = s.replace(Regex("\\s+"), " ").trim()

    private fun home(): String = flat(bodyOf(screens(), "fun HomeScreen(state: AppState)"))

    /**
     * الشرط الوحيد اللي بيخلي الشاشة تشوف الكتابة. من غيره الصف بيفضل زي ما هو
     * والدوسة على «دخل» بتكتب `inchair` كل مرة من غير ما حد يشوف حاجة.
     */
    @Test
    fun theHomeScreenReadsTheWriteCounter() {
        val home = home()
        assertTrue(
            "HomeScreen لازم تقرا `state.revision`: المرآة مش observable، وأي كتابة " +
                "بتزوّد العدّاد — والشاشة اللي مابتقراهوش مابتترسمش بعد الكتابة",
            home.contains("state.revision")
        )
    }

    /**
     * «خلص» من الطابور لازم يمشي على شاشة الحساب، مش يحوّل الحالة لـ`done` وخلاص.
     * التحويل المباشر كان بيخرج الحجز من الطابور من غير زيارة ومن غير فلوس.
     */
    @Test
    fun theQueueRowSettlesThroughTheCheckout() {
        val home = home()
        assertTrue(
            "زرار «خلص» في الطابور لازم يفتح CheckoutDialog — نفس مسار شاشة الحجوزات",
            home.contains("CheckoutDialog")
        )
        assertFalse(
            "ممنوع تحويل حالة الحجز لـdone من زرار الطابور على طول: الفلوس بتضيع",
            home.contains("setBookingStatus(b.id, next.second)")
        )
    }

    /** الزرار لازم يبقى طوله 48dp على الأقل: «مش واضحين ومش بيتداسوا» كانت شكوى عنه. */
    @Test
    fun theRowActionsAreFullSizeTargets() {
        val home = home()
        assertTrue(
            "زرار الطابور وأفعال المتابعة لازم يبقوا على شكل زرار (ActionChip) مش TextButton",
            home.contains("ActionChip(")
        )
        val chip = flat(bodyOf(screens(), "private fun ActionChip("))
        assertTrue(
            "والزرار طوله 48dp على الأقل (heightIn(min = 48.dp)) — دوسة الإيد مش كلمة",
            chip.contains("heightIn(min = 48.dp)")
        )
    }

    /**
     * «حجز جديد» بيفتح الفورم نفسه مش قايمة الحجوزات، والفورم بيستقبل الكتابة على طول:
     * الطلب بيتحط في `AppState` والشاشة بتقراه مرة واحدة، والمؤشر بيروح لخانة الاسم.
     */
    @Test
    fun newBookingOpensTheFormReadyToType() {
        val home = home()
        assertTrue(
            "«حجز جديد» لازم يقول للحجوزات تفتح الفورم — مش تفتح القايمة وخلاص",
            home.contains("openNewBooking()")
        )
        val page = flat(bodyOf(bookings(), "fun BookingsPage(state: AppState)"))
        assertTrue(
            "BookingsPage لازم تقرا طلب «حجز جديد» وتفتح الفورم",
            page.contains("consumeNewBooking()")
        )
        val form = flat(bodyOf(bookings(), "private fun BookingFormDialog("))
        assertTrue(
            "الفورم لازم يركّز على خانة اسم المريض أول ما يفتح",
            form.contains("requestFocus()")
        )
    }
}
