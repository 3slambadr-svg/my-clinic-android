package com.drbadr.myclinic.core

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * نص التنبيه اللي بيروح تلجرام — **نفس صيغة السكريبت بالحرف**.
 *
 * الدكتور ٣٠/١٢ بعت الصيغة من كود الصفحة: عنوان بين `<b></b>`، وسطر تفاصيل
 * مفصول بـ` · `، وسطر «سجّله/سجّلها». الأجزاء الفاضية بتتشال، فمفيش ` · ` زيادة،
 * و`&`/`<`/`>` بتتحول لـentities عشان تلجرام مايفسّرش النص كـHTML غلط.
 *
 * المسارين (التطبيق → الـWorker، والسكريبت → تلجرام) لازم يطلعوا نفس الشكل،
 * فالصيغة هنا **مصدر واحد** ومافيش نسخة تانية منها في أي مكان.
 */
object AlertText {

    private val dayMonth = DateTimeFormatter.ofPattern("dd/MM", Locale.US)

    /** `&` و`<` و`>` — قبل أي حاجة تانية، وإلا النص بيتفسّر HTML. */
    fun esc(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")

    /** مبلغ بالفواصل، ومن غير كسور لو رقم صحيح: 1200 → «1,200»، 1200.5 → «1,200.50». */
    fun money(value: Double?): String {
        if (value == null || !value.isFinite() || value == 0.0) return ""
        val rounded = Math.round(value * 100.0) / 100.0
        val whole = rounded == Math.floor(rounded)
        return if (whole) {
            String.format(Locale.US, "%,.0f", rounded)
        } else {
            String.format(Locale.US, "%,.2f", rounded)
        }
    }

    /** «19:40» → «7:40 م». الساعة ٠ → ١٢، والضهر «12:00 م». */
    fun time12(hhmm: String): String {
        val parts = hhmm.trim().split(":")
        // أرقام لاتينية الأول: على موبايل عربي «٠٧:٤٠» كان بيطلع صفر.
        val h = Fmt.latinDigits(parts.getOrNull(0).orEmpty()).toIntOrNull() ?: return ""
        val m = Fmt.latinDigits(parts.getOrNull(1).orEmpty()).toIntOrNull() ?: 0
        val suffix = if (h < 12) "ص" else "م"
        val h12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return h12.toString() + ":" + String.format(Locale.US, "%02d", m) + " " + suffix
    }

    /** «2026-12-30» → «30/12». مش تاريخ = زي ما هو. */
    fun dayMonth(iso: String): String {
        if (iso.isBlank()) return ""
        return try {
            LocalDate.parse(iso).format(dayMonth)
        } catch (e: Exception) {
            iso
        }
    }

    private fun line(parts: List<String>): String =
        parts.filter { it.isNotBlank() }.joinToString(" · ")

    fun booking(name: String, service: String, price: Double?, discount: Double?, time: String, date: String, by: String): String {
        val head = "<b>حجز جديد</b>"
        val money = money(price).let { if (it.isBlank()) "" else "<b>" + it + "</b> ج.م" }
        val off = money(discount).let { if (it.isBlank()) "" else "خصم <b>" + it + "</b> ج.م" }
        val details = line(
            listOf(
                esc(name),
                esc(service),
                money,
                off,
                time12(time),
                dayMonth(date)
            )
        )
        val who = if (by.isBlank()) "" else "سجّله " + esc(by)
        return listOf(head, details, who).filter { it.isNotBlank() }.joinToString("\n")
    }

    fun payment(name: String, amount: Double?, method: String, date: String, by: String): String {
        val head = "<b>دفعة جديدة</b>"
        val money = money(amount).let { if (it.isBlank()) "" else "<b>" + it + "</b> ج.م" }
        val details = line(listOf(esc(name), money, esc(method), dayMonth(date)))
        val who = if (by.isBlank()) "" else "سجّلها " + esc(by)
        return listOf(head, details, who).filter { it.isNotBlank() }.joinToString("\n")
    }

    fun discount(name: String, amount: Double?, date: String): String {
        val head = "<b>خصم</b>"
        val money = money(amount).let { if (it.isBlank()) "" else "<b>" + it + "</b> ج.م" }
        val details = line(listOf(esc(name), money, dayMonth(date)))
        return listOf(head, details).filter { it.isNotBlank() }.joinToString("\n")
    }

    fun patientNew(name: String): String =
        listOf("<b>ملف مريض جديد</b>", esc(name)).filter { it.isNotBlank() }.joinToString("\n")

    fun patientEdit(name: String): String =
        listOf("<b>تعديل في ملف مريض</b>", esc(name)).filter { it.isNotBlank() }.joinToString("\n")
}
