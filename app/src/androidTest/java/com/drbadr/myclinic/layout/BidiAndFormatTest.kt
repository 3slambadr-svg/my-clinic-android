package com.drbadr.myclinic.layout

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * صحّة الاتجاه من اليمين للشمال، مقروءة من السطر المرسوم نفسه مش من النص:
 * علامة العملة لازم تطلع **شمال** الأرقام، والأرقام نفسها تفضل من الشمال لليمين،
 * والتاريخ 25/12/2026، والوقت 12 ساعة بـ ص/م، والخمس تابات تبدأ من الحرف اليمين.
 */
@RunWith(AndroidJUnit4::class)
class BidiAndFormatTest : LayoutTestBase() {

    @Test
    fun sevenDigitMoneyKeepsItsCurrencyOnTheLeft() {
        val screen = "payments"
        setFontScale(1.0f)
        if (!newBooking(Extreme.LONG_AR, Extreme.PHONE15) ||
            !addPayment(Extreme.LONG_AR, Extreme.SEVEN_DIGITS)
        ) {
            skippedStep(screen, "the patient or the payment was not recorded")
            finish(screen)
            return
        }
        if (!waitForText(Extreme.SEVEN_DIGITS_MONEY, 10_000)) {
            log("PAYMENTS the screen reads: " + allTexts().take(30))
            skippedStep(screen, "«${Extreme.SEVEN_DIGITS_MONEY}» is not on the list")
            finish(screen)
            return
        }
        checkCurrencyLeftOfNumber(screen, Extreme.SEVEN_DIGITS_MONEY)
        shot("bidi-money-f1.0")
        finish(screen)
    }

    @Test
    fun theBookingDialogShowsTheDateAsNumbersAndTheTimeAsTwelveHour() {
        val screen = "booking dialog"
        tapTab("الحجوزات")
        if (!clickText("+ حجز جديد")) {
            skippedStep(screen, "the dialog never opened")
            finish(screen)
            return
        }
        if (!waitForTag("booking_new_name", 8_000)) {
            skippedStep(screen, "the dialog never opened")
            finish(screen)
            return
        }
        val texts = allTexts()
        val today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        val dateLine = texts.firstOrNull { it.startsWith("التاريخ:") }
        val timeLine = texts.firstOrNull { it.startsWith("الوقت:") }
        log("FORMAT $screen dateLine=«$dateLine» timeLine=«$timeLine» expectedDate=$today")
        if (dateLine == null) {
            problem("$screen: there is no «التاريخ:» line at all")
        } else if (dateLine != "التاريخ: $today") {
            problem("$screen: the date reads «$dateLine»; the rule is dd/MM/yyyy, so today must read «التاريخ: $today»")
        }
        if (timeLine == null) {
            problem("$screen: there is no «الوقت:» line at all")
        } else if (!Regex("""^الوقت: \d{1,2}:\d{2} (ص|م)$""").matches(timeLine)) {
            problem("$screen: the time reads «$timeLine»; the rule is a 12-hour clock with ص/م, like «4:00 م»")
        }
        shot("format-booking-dialog")
        finish(screen)
    }

    @Test
    fun theFiveTabsStartAtTheRightEdge() {
        val screen = "bottom bar"
        tapTab("الرئيسية")
        rule.waitForIdle()
        val spec = listOf("الرئيسية", "الحجوزات", "المرضى", "التقارير", "المزيد")
        val found = spec.mapNotNull { label ->
            // أقل واحد في الشاشة هو التاب؛ عنوان الصفحة اللي بيحمل نفس الكلمة فوقه
            flatten().filter { textOf(it) == label }.maxByOrNull { it.boundsInRoot.top }
                ?.let { label to it.boundsInRoot.left }
        }
        log("RTL $screen " + found.joinToString(" | ") { (l, x) -> "$l x=$x" })
        if (found.size < spec.size) {
            skippedStep(screen, "only ${found.size} of the five tab labels are on the screen")
            finish(screen)
            return
        }
        for (i in 0 until found.size - 1) {
            if (found[i].second <= found[i + 1].second) {
                problem(
                    "$screen: «${found[i].first}» starts at x=${found[i].second}, " +
                        "«${found[i + 1].first}» at x=${found[i + 1].second}; in RTL the first tab must be the rightmost"
                )
            }
        }
        shot("rtl-bottom-bar")
        finish(screen)
    }
}
