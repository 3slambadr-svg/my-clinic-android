package com.drbadr.myclinic.core

/**
 * **كل أرقام الفلوس اللي الشاشات بتعرضها، محسوبة مرة واحدة** (٢/١).
 *
 * السبب: الرئيسية كانت بتنادي `totalDebt()` و`collectedToday()` و`rows(today)` و`rows()`
 * جوه الرسمة — أربع لفات كاملة على كل المرضى وكل الزيارات وكل الدفعات وكل المصروفات،
 * على الـmain thread، قبل أول فريم. الحسابات والمدفوعات بيعيدوا نفس اللفة. النتيجة على
 * جهاز فيه سنين بيانات: التطبيق بيعلّق (ANR) — والسجل فاضي لأنه تعليق مش استثناء.
 *
 * الملخص بيتحسب في الخلفية على [SnapshotRepo] (نسخة مقروءة آمنة من المستودع) بمفتاح
 * `AppState.revision`، وكل الشاشات بتقرا منه. الأرقام نفسها بالحرف: كل حقل هنا
 * متساوي مع الدالة القديمة اللي كان بيستخدمها (و`MoneySummaryTest` بيقيس ده).
 */
data class MoneySummary(
    /** صف لكل مريض — نفس `Money.rows(today)`. */
    val rows: List<AccountRow>,
    /** نفس `Money.totalDebt(today)`. */
    val totalDebt: Long,
    /** نفس `Money.debtInFollowUp(today)`. */
    val debtInFollowUp: Long,
    /** نفس `Money.collectedOn(today)`. */
    val today: PeriodTotals,
    /** نفس `Money.collectedThisMonth(today)`. */
    val month: PeriodTotals,
    /** نفس `Money.overdueRows(today)`. */
    val overdue: List<AccountRow>
)
