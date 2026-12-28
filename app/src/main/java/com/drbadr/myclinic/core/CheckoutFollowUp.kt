package com.drbadr.myclinic.core

import java.time.Instant
import java.time.LocalDate

/**
 * الميعاد الجاي في شاشة «خلص» — نفس اللي في شاشة «خلص الحساب» في الصفحة
 * (`ckFollowupHTML`، app.js:4089-4104).
 *
 * قراره 28/12: الميعاد الجاي بيتحدد من شاشة الدفع بإيده، ولو ما حددش ميعاد مفيش متابعة.
 * «حضر» مش هنا: القفل على نفس المستند في [followUpAfterAttend].
 *
 * الحكم والكتابة الاتنين هنا عشان يتفحصوا من غير Compose، والحوار بينادي عليهم.
 */

/** «آخر إجراء» لما الميعاد يتنقل من شاشة الدفع — نفس اللي بتكتبه الصفحة. */
const val FOLLOWUP_MOVED = "moved"

/** «آخر إجراء» لما المتابعة القايمة تتلغي من شاشة الدفع — نفس اللي بتكتبه الصفحة. */
const val FOLLOWUP_CANCELLED = "cancelled"

/**
 * أزرار تحديد الميعاد السريعة: (الأيام من النهاردة، النص) — نفس الخمسة اللي في الصفحة
 * (`fuAfterLabel`). مش `Ar.every`: دي بتقول «بعد أسبوع» لأنها بتحدد تاريخ، مش دورة تتكرر.
 */
val checkoutFollowUpDays: List<Pair<Int, String>> = listOf(
    1 to "بعد يوم",
    2 to "بعد يومين",
    7 to "بعد أسبوع",
    15 to "بعد 15 يوم",
    30 to "بعد شهر"
)

/**
 * المتابعة اللي شاشة الدفع بتعرضها وبتعدّلها: أقرب متابعة مفتوحة للمريض.
 *
 * الصفحة بتاخد أول واحدة في القايمة (`(db.followups || []).find(...)`)، والتطبيق بياخد
 * الأقرب تاريخًا — هو اللي بيظهر فوق في قايمة «متأخرة / النهاردة / بكره».
 */
fun openFollowUpOf(followUps: List<FollowUp>, patientId: String): FollowUp? =
    followUps.filter { it.patientId == patientId && !it.done && !it.cancelled }
        .minByOrNull { it.due }

/** اللي شاشة «خلص» هتكتبه في المتابعة لما يتداس «حفظ». */
sealed class CheckoutFollowUp {
    /** مفيش ميعاد في الخانة ومحدش داس «بدون متابعة»/«إلغاء»: مفيش كتابة خالص. */
    object None : CheckoutFollowUp()

    /**
     * ميعاد اتحدد. [open] هي المتابعة اللي هتتعدّل، و`null` معناها مفيش متابعة قايمة
     * فتتكتب واحدة جديدة.
     */
    data class Set(val due: LocalDate, val open: FollowUp?) : CheckoutFollowUp()

    /** «إلغاء المتابعة القايمة»: المتابعة دي تتلغي. */
    data class Cancel(val followUp: FollowUp) : CheckoutFollowUp()
}

/**
 * الحكم: الميعاد المكتوب في الخانة + زر الإلغاء → اللي هيتكتب.
 *
 * - ميعاد مكتوب: بيتحفظ، سواء كان فيه متابعة قايمة (بتتعدّل) أو لأ (واحدة جديدة).
 * - مفيش ميعاد + «إلغاء» على متابعة قايمة: بتتلغي.
 * - مفيش ميعاد + مفيش إلغاء: مفيش كتابة، والمتابعة القايمة (لو فيه) بتفضل زي ما هي —
 *   مريض عنده ميعاد جاي وحضر زيارة تانية مايفقدش ميعاده من غير ما حد يقول.
 */
fun checkoutFollowUp(open: FollowUp?, typed: LocalDate?, clearPressed: Boolean): CheckoutFollowUp = when {
    typed != null -> CheckoutFollowUp.Set(typed, open)
    clearPressed && open != null -> CheckoutFollowUp.Cancel(open)
    else -> CheckoutFollowUp.None
}

/**
 * بيكتب نتيجة [checkoutFollowUp] في المستودع، ويرجّع السطر اللي بيتضاف لرسالة «حفظ»
 * (فاضي لو مفيش حاجة اتكتبت).
 *
 * معرّف المتابعة الجديدة من الحجز (`fu` + معرّف الحجز) زي الزيارة والدفعة: إعادة المحاولة
 * بتكتب نفس المستند، مش متابعة تانية لنفس الحجز.
 */
fun applyCheckoutFollowUp(
    repo: ClinicRepo,
    bookingId: String,
    patientId: String,
    patientName: String,
    plan: CheckoutFollowUp,
    at: Instant
): String = when (plan) {
    is CheckoutFollowUp.Set -> {
        val doc = plan.open?.copy(
            due = plan.due,
            lastAction = FOLLOWUP_MOVED,
            lastActionAt = at
        ) ?: FollowUp(
            id = "fu" + bookingId,
            patientId = patientId,
            patientName = patientName,
            due = plan.due
        )
        repo.addFollowUp(doc)
        " · الميعاد الجاي " + Fmt.date(plan.due)
    }
    is CheckoutFollowUp.Cancel -> {
        repo.addFollowUp(
            plan.followUp.copy(
                cancelled = true,
                lastAction = FOLLOWUP_CANCELLED,
                lastActionAt = at
            )
        )
        " · المتابعة اتلغت"
    }
    CheckoutFollowUp.None -> ""
}
