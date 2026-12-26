package com.drbadr.myclinic.core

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

    fun dateTime(t: Instant): String = date(t) + " " + time(t)

    /** وقت 12 ساعة، مثال: 3:05 م — ص قبل الظهر وم بعدها. */
    fun time(t: Instant): String {
        val lt = t.atZone(zone).toLocalTime()
        val hour12 = when {
            lt.hour == 0 -> 12
            lt.hour > 12 -> lt.hour - 12
            else -> lt.hour
        }
        val suffix = if (lt.hour < 12) "ص" else "م"
        val minute = if (lt.minute < 10) "0" + lt.minute else lt.minute.toString()
        // المسافة قبل ص/م غير قابلة للكسر (SPEC 107): «4:30 م» مايتقسمش على سطرين
        // و«م» مايبقاش لوحده في أول السطر اللي بعده.
        return "$hour12:$minute\u00A0$suffix"
    }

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
