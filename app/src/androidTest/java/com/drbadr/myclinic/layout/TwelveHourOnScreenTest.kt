package com.drbadr.myclinic.layout

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/**
 * **كل وقت على شاشات الدكتور 12 ساعة بـ ص/م — بيتقاس من الشجرة، مش من الكود.**
 *
 * طلب إسلام (21/12): 12 ساعة في كل حاجة. والتستات اللي بتقرا الدوال بتقول إن `Fmt`
 * مظبوط؛ اللي مش مضمون هو **الشاشة**: وقت جاي من مستند الحجز «16:30»، أو من نص إشعار،
 * أو من صف في سجل الأخطاء، ممكن يتعرض زي ما هو. فالفحص هنا على النص المرسوم نفسه.
 *
 * القاعدة اللي بيحكم بيها: أي ساعة:دقيقة في نص على الشاشة لازم تكون **١..١٢ ووراها
 * ص/م** (بالمسافة اللي التطبيق بيستخدمها). وده بيلقط اللي الـregex الأهبل بيسيبه:
 * «٠٠:٣٠» و«٢٤:٠٠» و«16:30» من غير ص/م.
 *
 * الشاشات: التابات الخمسة اللي فيها وقت، وثلاث شاشات من الدرج — الإشعارات (نص إشعار
 * جاي من برّه)، سجل الأخطاء (سطور فيها أوقات)، والإعدادات (وفيها كارت النسخ الاحتياطي
 * اللي بيعرض وقت النسخة). الروشتة مش هنا: الورقة فيها تاريخ بس ومفيش ساعة
 * (`PrescriptionForm`/`PrescriptionPdf` بيستخدموا `Fmt.date` لوحده).
 */
@RunWith(AndroidJUnit4::class)
class TwelveHourOnScreenTest : LayoutTestBase() {

    /** ساعة:دقيقة — لاتيني أو عربي (سجل الأخطاء ممكن يطلع أرقام عربية). */
    private val clock = Regex("(?<![0-9\u0660-\u0669])([0-9\u0660-\u0669]{1,2}):([0-9\u0660-\u0669]{2})(?![0-9\u0660-\u0669])")

    /** ص/م بعد الوقت. المسافة اللي قبلها non-breaking (SPEC 107)، و`\s` مابيغطيهاش. */
    private val suffix = Regex("^[ \t\u00A0]*(ص|م)")

    private fun latin(s: String): String = buildString(s.length) {
        for (ch in s) append(if (ch in '\u0660'..'\u0669') '0' + (ch - '\u0660') else ch)
    }

    /**
     * كل ساعة:دقيقة في [text] لازم تكون 12 ساعة ووراها ص/م.
     * بيرجّع عدد الساعات اللي شافها (عشان اللوج يقول اتقاس كام، مش «مفيش» بس).
     */
    private fun judgeClock(screen: String, text: String): Int {
        var seen = 0
        clock.findAll(text).forEach { m ->
            seen++
            val h = latin(m.groupValues[1]).toIntOrNull()
            val after = text.substring(m.range.last + 1)
            val twelve = h != null && h in 1..12 && suffix.containsMatchIn(after)
            if (!twelve) {
                problem(
                    "$screen: ساعة 24 على الشاشة «${m.value}» جوه «${text.take(140)}» — " +
                        "كل وقت في التطبيق 12 ساعة بـ ص/م (Fmt.time / Fmt.timeInText)"
                )
            }
        }
        return seen
    }

    /** كل نص وكل وصف على الشاشة دلوقتي، زي ما قارئ الشاشة هيقراهم. */
    private fun everythingOnScreen(): List<String> {
        val out = mutableListOf<String>()
        flatten().forEach { n ->
            textOf(n).takeIf { it.isNotBlank() }?.let { out.add(it) }
            n.config.getOrNull(SemanticsProperties.ContentDescription)
                ?.filter { it.isNotBlank() }?.forEach { out.add(it) }
        }
        return out
    }

    @Test
    fun noTwentyFourHourClockOnTheDoctorScreens() {
        if (!waitIdentityReady(30_000)) {
            skippedStep("identity ready", "the app never reached a ready identity")
            finish("no 24-hour clock")
            return
        }
        val screens = listOf<Pair<String, () -> Boolean>>(
            "home" to { tapTab("الرئيسية") },
            "bookings" to { tapTab("الحجوزات") },
            "patients" to { tapTab("المرضى") },
            "reports" to { tapTab("التقارير") },
            "notifications" to { fromDrawer("الإشعارات") },
            "error log" to { fromDrawer("سجل الأخطاء") },
            "settings" to { fromDrawer("الإعدادات") }
        )
        var measured = 0
        var clocks = 0
        for ((name, open) in screens) {
            if (!open()) {
                skippedStep(name, "the screen did not open, so its texts were never read")
                continue
            }
            // الانتقال + تحميل البيانات: بنستنى الشاشة تسكن، مش ٤٠٠ms.
            settleScreen(name)
            measured++
            val texts = everythingOnScreen()
            val here = texts.sumOf { judgeClock(name, it) }
            clocks += here
            log("CLOCK $name: texts=${texts.size} clocks=$here")
            if (texts.isEmpty()) {
                problem("$name: مفيش نص واحد على الشاشة — «مفيش ساعة» هنا مش قياس")
            }
        }
        if (measured == 0) {
            skippedStep("the twelve-hour proof", "no screen was opened, so nothing was read")
        }
        log("CLOCK total: screens=$measured clocks=$clocks")
        finish("no 24-hour clock on $measured screens ($clocks clocks read)")
    }
}
