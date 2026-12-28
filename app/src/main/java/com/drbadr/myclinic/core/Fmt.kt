package com.drbadr.myclinic.core

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * التنسيق الموحّد في التطبيق كله: وقت 12 ساعة بـ ص/م، وتاريخ أرقام dd/MM/yyyy، وفلوس بالجنيه.
 * ممنوع أي شاشة تعمل تنسيق لوحدها.
 */
object Fmt {

    private val zone: ZoneId get() = ZoneId.systemDefault()
    private val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US)

    fun date(d: LocalDate): String = d.format(dateFormatter)

    fun date(t: Instant): String = t.atZone(zone).toLocalDate().format(dateFormatter)

    /**
     * اسم اليوم بالعربي: «الأحد».
     *
     * من غير `getDisplayName` و`Locale("ar")`: النتيجة بتتغيّر مع نسخة الـICU على
     * الجهاز («الإثنين» و«الاثنين» الاتنين طالعين من نسخ مختلفة)، والتطبيق كله بيكتب
     * التواريخ أرقام على طول. الجدول هنا ثابت ويتقرا في اختبار واحد.
     */
    fun weekday(d: LocalDate): String = when (d.dayOfWeek) {
        DayOfWeek.SATURDAY -> "السبت"
        DayOfWeek.SUNDAY -> "الأحد"
        DayOfWeek.MONDAY -> "الاثنين"
        DayOfWeek.TUESDAY -> "الثلاثاء"
        DayOfWeek.WEDNESDAY -> "الأربعاء"
        DayOfWeek.THURSDAY -> "الخميس"
        DayOfWeek.FRIDAY -> "الجمعة"
    }

    /**
     * «بكره 29/12/2026» / «الاثنين 04/01/2027» — كلمة اليوم وتاريخه الرقمي جانب بعض.
     *
     * كلمة اليوم بتتحدد من [today] اللي الشاشة عارفاها (نفس `rememberToday` في كل
     * الشاشات)، مش من `LocalDate.now()` هنا، عشان نص الليل مايخليش حاجة تتحسب على
     * يوم وحاجة على يوم تاني في نفس الرسم.
     */
    fun dayAndDate(d: LocalDate, today: LocalDate): String {
        val word = when {
            d == today -> "النهاردة"
            d == today.plusDays(1) -> "بكره"
            else -> weekday(d)
        }
        return word + " " + date(d)
    }

    fun dateTime(t: Instant): String = date(t) + " " + time(t)

    /** وقت 12 ساعة، مثال: 3:05 م — ص قبل الظهر وم بعدها. */
    fun time(t: Instant): String {
        val lt = t.atZone(zone).toLocalTime()
        return twelve(lt.hour, lt.minute)
    }

    /**
     * ساعة ودقيقة على 12 ساعة بـ ص/م — الشكل الوحيد المسموح في التطبيق كله.
     *
     * المسافة قبل ص/م غير قابلة للكسر (SPEC 107): «4:30 م» مايتقسمش على سطرين
     * و«م» مايبقاش لوحده في أول السطر اللي بعده.
     */
    private fun twelve(hour: Int, minute: Int): String {
        val hour12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val suffix = if (hour < 12) "ص" else "م"
        val mm = if (minute < 10) "0" + minute else minute.toString()
        return "$hour12:$mm\u00A0$suffix"
    }

    /**
     * وقت مكتوب في نص («16:30») → «4:30 م».
     *
     * ليه: حقل `time` في مستند الحجز بيتكتب «HH:mm» عشان الصفحة بتقراه بـ`\d`،
     * وكان بيتحط في سطر التنبيه زي ما هو، فالتنبيه بيقول «16:30» والتطبيق كله
     * بيقول «4:30 م». التحويل هنا مرة واحدة، ومابيمسّش التواريخ: «16/12/2026»
     * مافيهاش نقطتين، والنمط بيطلب `H:mm` بنقطتين ورقمين على الآخر.
     */
    fun timeInText(text: String): String = clockToken.replace(text) { m ->
        val h = latinDigits(m.groupValues[1]).toIntOrNull()
        val mi = latinDigits(m.groupValues[2]).toIntOrNull()
        if (h == null || mi == null || h !in 0..23 || mi !in 0..59) m.value else twelve(h, mi)
    }

    /**
     * وقت جاي من برّه كنص («2026-12-27T18:42:11.000Z» أو «...+02:00») → «27/12/2026 6:42 م».
     *
     * ليه: قايمة نسخ درايف كانت بتاخد أول 16 حرف من النص وتشيل الـT، فبتقرا
     * «2026-12-27 18:42» — 24 ساعة وتاريخ مش dd/MM/yyyy، في أخص شاشة بيسأل فيها
     * «أسترجع أنهي نسخة؟». التحويل هنا مرة واحدة زي `timeInText`.
     *
     * النص اللي مش وقت مفهوم مابيتعرضش زي ما هو: بيرجع فاضي، واللي بينادي بيتصرف.
     */
    fun stamp(iso: String): String {
        val s = iso.trim()
        if (s.isEmpty()) return ""
        val t = runCatching { Instant.parse(s) }.getOrNull()
            ?: runCatching { java.time.OffsetDateTime.parse(s).toInstant() }.getOrNull()
            ?: runCatching { java.time.LocalDateTime.parse(s).atZone(zone).toInstant() }.getOrNull()
        return if (t == null) "" else dateTime(t)
    }

    /** «16:30» بس، وإلا النص زي ما هو — للنداء من مكان واحد. */
    private val clockToken =
        Regex("(?<![0-9\u0660-\u0669])([0-9\u0660-\u0669]{1,2}):([0-9\u0660-\u0669]{2})(?![0-9\u0660-\u0669])")

    /** مبلغ بالجنيه، من غير كسور لو الرقم صحيح. مثال: 1,250 ج.م */
    /**
     * مبلغ بالجنيه — من نفس دالة العرض اللي `Money` بيستخدمها، مش حساب تاني.
     * كان فيه اتنين: `Money.text` بيقرّب بالقروش (HALF_UP) وده `Math.round`، فـ١٫٠٠٥
     * كان بيتعرض «١٫٠١ ج.م» في شاشة المدفوعات و«١ ج.م» في ملف المريض (M-13).
     */
    fun money(value: Double): String = com.drbadr.myclinic.core.Money.textOf(
        com.drbadr.myclinic.core.Money.piastersOf(value)
    )

    /**
     * نص الروشتة للواتساب — نفس `rxText` في الصفحة بالحرف:
     * «روشتة <اسم العيادة>» / المريض / التاريخ dd/MM/yyyy / خط فاصل / البنود / ملاحظات / «ت: <رقم>».
     * ممنوع نغيّر الترتيب أو الشرطة، لأن ده اللي بيوصل للمريض.
     */
    fun rxWhatsApp(rx: Prescription, clinicName: String, clinicPhone: String): String {
        val sb = StringBuilder()
        sb.append("روشتة ").append(clinicName).append('\n')
        sb.append("المريض: ").append(rx.patientName).append('\n')
        sb.append("التاريخ: ").append(date(rx.at)).append('\n')
        sb.append("— — — — —\n")
        sb.append(rx.lines.mapIndexed { i, l ->
            (i + 1).toString() + ". " + l.drugEn + if (l.doseAr.isNotBlank()) " — " + l.doseAr else ""
        }.joinToString("\n"))
        if (rx.notes.isNotBlank()) sb.append("\n\nملاحظات: ").append(rx.notes)
        sb.append("\n\n")
        if (clinicPhone.isNotBlank()) sb.append("ت: ").append(clinicPhone)
        return sb.toString()
    }

    // ---- أرقام وأيام مكتوبة بالعربي ----
    //
    // لوحة مفاتيح الجهاز لما لغته عربي بتبعت ٠١٢٣٤٥٦٧٨٩، و`toDoubleOrNull` مابيعرفهاش،
    // فالمبلغ الصح بيترفض بـ«المبلغ لازم أكبر من صفر». و`String.format` من غير Locale
    // بيكتب أرقام عربية على جهاز لغته عربي — يعني «٠٢/٠١» جوه نص التطبيق و«٠٢:٣٠» في
    // خانة الوقت اللي بتتكتب على السحابة. الاتنين بيتصلحوا هنا مرة واحدة.

    private val ARABIC_INDIC = '\u0660'..'\u0669'      // ٠-٩
    private val EXTENDED_ARABIC = '\u06F0'..'\u06F9'   // ۰-۹ (فارسي/أوردو)

    /** أي رقم مكتوب بالعربي → الرقم اللاتيني المقابل، والفاصلة العشرية العربية → نقطة. */
    fun latinDigits(text: String): String = buildString(text.length) {
        for (c in text) append(
            when {
                c in ARABIC_INDIC -> '0' + (c - '\u0660')
                c in EXTENDED_ARABIC -> '0' + (c - '\u06F0')
                c == '\u066B' -> '.'   // ٫
                c == '\u066C' -> ','   // ٬
                else -> c
            }
        )
    }

    /** مبلغ من نص مكتوب بأرقام عربية أو لاتينية، من غير «ج.م» ومن غير فواصل الآلاف. */
    fun amount(text: String): Double? =
        latinDigits(text).filter { it.isDigit() || it == '.' }.toDoubleOrNull()

    /** تاريخ يوم/شهر/سنة بأرقام عربية أو لاتينية. */
    fun day(text: String): LocalDate? {
        val parts = latinDigits(text.trim()).split("/")
        if (parts.size != 3) return null
        val d = parts[0].trim().toIntOrNull() ?: return null
        val m = parts[1].trim().toIntOrNull() ?: return null
        val y = parts[2].trim().toIntOrNull() ?: return null
        return runCatching { LocalDate.of(y, m, d) }.getOrNull()
    }

    /**
     * رقمين بعلامة صفر لاتينية مهما كانت لغة الجهاز.
     * «%02d».format(5) بيرجع «٠٥» على جهاز لغته عربي، وده اللي كان بيطلع في تواريخ المتابعة.
     */
    fun two(v: Int): String = if (v in 0..9) "0$v" else v.toString()

    fun daysBetween(from: LocalDate, to: LocalDate): Long =
        java.time.temporal.ChronoUnit.DAYS.between(from, to)

    /** «متأخرة 3 أيام» / «النهاردة» / «بعد 5 أيام» — الصيغ كلها من [Ar]. */
    fun relativeDay(target: LocalDate, today: LocalDate): String {
        val d = daysBetween(today, target)
        return when {
            d == 0L -> "النهاردة"
            d == 1L -> "بكرة"
            d < 0L -> Ar.lateByDays((-d).toInt())
            else -> Ar.afterDays(d.toInt())
        }
    }
}
