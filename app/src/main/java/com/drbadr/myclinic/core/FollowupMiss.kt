package com.drbadr.myclinic.core

import java.time.LocalDate

/**
 * «لم يحضر» مسموح بس يوم الميعاد أو بعده.
 *
 * الصفحة بترفض الغياب قبل الميعاد (`app.js:5158`: `if (f.date && f.date > t) return toast(...)`)،
 * والتطبيق كان بينقل الميعاد لبكره ويزوّد عدّاد الغياب من غير أي شرط — يعني مريض لسه
 * جاي بكره كان بيتسجل غايب النهاردة. الرقمين هنا `LocalDate` فالمقارنة على القيمة،
 * مش على نص تاريخ بيعتمد إنه ISO.
 */
fun followupMissAllowed(due: LocalDate, today: LocalDate): Boolean = !due.isAfter(today)
