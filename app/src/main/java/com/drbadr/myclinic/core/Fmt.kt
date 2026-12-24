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
        return "$hour12:$minute $suffix"
    }

    /** مبلغ بالجنيه، من غير كسور لو الرقم صحيح. مثال: 1,250 ج.م */
    fun money(value: Double): String {
        val rounded = Math.round(value * 100.0) / 100.0
        return if (rounded == Math.floor(rounded)) {
            String.format(Locale.US, "%,.0f", rounded) + " ج.م"
        } else {
            String.format(Locale.US, "%,.2f", rounded) + " ج.م"
        }
    }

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

    fun daysBetween(from: LocalDate, to: LocalDate): Long =
        java.time.temporal.ChronoUnit.DAYS.between(from, to)

    /** «متأخرة 3 أيام» / «النهاردة» / «بعد 5 أيام» */
    fun relativeDay(target: LocalDate, today: LocalDate): String {
        val d = daysBetween(today, target)
        return when {
            d == 0L -> "النهاردة"
            d == 1L -> "بكرة"
            d == -1L -> "متأخرة يوم"
            d > 1 -> "بعد $d أيام"
            else -> "متأخرة ${-d} أيام"
        }
    }
}
