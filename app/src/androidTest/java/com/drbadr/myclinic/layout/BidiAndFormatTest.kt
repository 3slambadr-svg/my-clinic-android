package com.drbadr.myclinic.layout

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import com.drbadr.myclinic.core.Fmt
import java.time.LocalDate
import java.time.ZoneId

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
        // المبلغ والوحدة عقدتين على شاشة الحسابات، فالنص المدمج مابيوصلش. الرقم هو الشرط،
        // وcheckCurrencyLeftOfNumber بيتعامل مع الوحدة عقدة تانية على نفس السطر.
        // الدفعة بتتحفظ في الطابور الأول وبعدها بتظهر في الليستة: في #273 (e082538) الصف كان
        // في الـdump بعد الفشل بـ6 مللي ثانية — «تحصيل النهاردة | 1,000,000 ج.م» وبعده الصف
        // نفسه بتاريخه واسم المريض — والانتظار كان 10 ثانية بس. الشاشة بتقول
        // «اتحفظ على الجهاز — مستني يتبعت للسحابة» و«هيتبعت لما النت يرجع»، فالمدة دي
        // حقيقية مش تقلب. الانتظار بقى 30 ثانية.
        // «1000000» مش موجود على الشاشة — اللي مرسوم «1,000,000». substring مايتطابقش.
        if (!waitForText(Extreme.SEVEN_DIGITS_MONEY, 30_000)) {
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
        // المتوقع بيتبني بنفس الدوال اللي التطبيق بيبني بيها السطرين — مش بنص مكتوب
        // هنا تاني. الفرق مش شكلي: `DateTimeFormatter.ofPattern` من غير Locale بيطلع
        // أرقام عربية على موبايله (`Fmt` بيحمي منها بـ Locale.US)، و`Fmt.time` بيحط
        // مسافة غير قابلة للكسر (U+00A0) قبل ص/م (SPEC 107) — فـ regex مكتوب بمسافة
        // عادية كان بيفشل على وقت التطبيق الصح ويقول إن التطبيق هو الغلط.
        val today = Fmt.date(LocalDate.now())
        val dateLine = texts.firstOrNull { it.startsWith("التاريخ:") }
        val timeLine = texts.firstOrNull { it.startsWith("الوقت:") }
        log("FORMAT $screen dateLine=«$dateLine» timeLine=«$timeLine» expectedDate=$today")
        if (dateLine == null) {
            problem("$screen: there is no «التاريخ:» line at all")
        } else if (dateLine != "التاريخ: $today") {
            problem("$screen: the date reads «$dateLine»; the app's own Fmt.date(today) is «$today»")
        }
        if (timeLine == null) {
            problem("$screen: there is no «الوقت:» line at all")
        } else {
            // اللي بنقيسه هو الشكل اللي في العنوان: ساعة 1-12، دقيقتين، وبعدها ص أو م.
            // المسافة قبل ص/م مسموح فيها U+00A0/U+2007/U+202F لأن Fmt.time بيستخدمها.
            val m = Regex("^الوقت: (\\d{1,2}):(\\d{2})[\\s\\u00A0\\u2007\\u202F]*(ص|م)$").find(timeLine)
            val h = m?.groupValues?.get(1)?.toIntOrNull()
            val mi = m?.groupValues?.get(2)?.toIntOrNull()
            val pm = m?.groupValues?.get(3) == "م"
            if (m == null || h == null || mi == null) {
                problem(
                    "$screen: the time reads «$timeLine»; the rule is a 12-hour clock: " +
                        "hour 1-12, two minute digits, then ص or م"
                )
            } else if (h !in 1..12 || mi !in 0..59) {
                problem("$screen: the time reads «$timeLine»; $h:$mi is not a time on a 12-hour clock")
            } else {
                // نفس الساعة اللي على الشاشة، بتمرّ على `Fmt.time` نفسه، والمقارنة
                // نص بنص: لو التطبيق بيطبع الوقت بشكل تاني، دي هي اللي هتفشل.
                val hour24 = (h % 12) + if (pm) 12 else 0
                val expected = "الوقت: " + Fmt.time(
                    LocalDate.now().atTime(hour24, mi).atZone(ZoneId.systemDefault()).toInstant()
                )
                if (timeLine != expected) {
                    problem(
                        "$screen: the time reads «$timeLine», but the app's own Fmt.time " +
                            "for $h:$mi ${if (pm) "م" else "ص"} is «$expected»"
                    )
                }
            }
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
