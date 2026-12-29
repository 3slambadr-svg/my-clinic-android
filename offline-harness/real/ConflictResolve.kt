package com.drbadr.myclinic.core

/**
 * تنفيذ قرار الدكتور في دفعة متعارضة.
 *
 * **القاعدة اللي بيمشي عليها الملف ده:** دفعة اتسجلت فعلًا ماتختفيش — لا مبلغها، ولا
 * إنها اتسجلت، ولا مين سجّلها. «احتفظ بالتاني» معناها إن التاني هو الصح، **مش** إن
 * الأول ماحصلش. بعد شهور الدكتور هيسأل الزيارة دي فيها كذا ليه، والتطبيق لازم يعرف
 * يجاوب.
 *
 * عشان كده:
 * - مفيش مسح لدفعة في أي قرار.
 * - مفيش كتابة بره الطابور.
 * - الدفعة اللي بتخسر بتفضل موجودة ومعلّمة **ملغاة** ([Payment.voidedAt]) بمين وإمتى،
 *   وبتخرج من المجاميع بس ([Money.paid] و[visitPaid] بيتخطوها).
 *
 * وكل دالة بترجّع `true` لما الكتابة تنجح فعلًا — مش لما النداء يحصل.
 */
object ConflictResolve {

    /**
     * «الدفعتين صح»: الاتنين فلوس حقيقية.
     *
     * B بتتكتب مستند لوحدها بمعرّف جديد (المستند مش موجود، فحارس التعارض بيقبلها)،
     * والمستند الأصلي بيفضل زي ما هو. الإجمالي بيشيل الاتنين.
     */
    fun bothAreRight(repo: ClinicRepo, c: PaymentConflict, by: String): Boolean {
        val second = secondPayment(repo, c, by) ?: return false
        val receipt = repo.addPayment(second)
        return receipt.state != WriteState.FAILED
    }

    /**
     * «احتفظ بالأول»: اللي في السحابة هو الصح.
     *
     * مفيش كتابة مبلغ جديدة في السحابة — السحابة فيها A أصلًا. اللي بيتظبط هو السجل
     * المحلي اللي كان شايل B، عشان الشاشة ماتفضلش تقول رقم غير اللي في السحابة.
     */
    fun keepFirst(repo: ClinicRepo, c: PaymentConflict, by: String): Boolean {
        val current = repo.paymentsOf(c.patientId).firstOrNull { it.id == c.paymentId }
            ?: return false
        if (Money.piastersOf(current.amount) == c.amountA) return true
        val receipt = repo.editPayment(c.paymentId, c.amountA / 100.0, current.method)
        return receipt.state != WriteState.FAILED
    }

    /**
     * «احتفظ بالتاني»: B هي الصح.
     *
     * **A مابتتمسحش.** بتتعلّم ملغاة (مين وإمتى) وبتخرج من المجاميع، وB بتتكتب مستند
     * لوحدها. النتيجة: إجمالي الزيارة = B، والسجل فيه الاتنين.
     */
    fun keepSecond(repo: ClinicRepo, c: PaymentConflict, by: String): Boolean {
        // الإلغاء الأول: لو إضافة B نجحت وإلغاء A فشل، الزيارة تبقى A+B — رقم أكبر
        // من الحقيقة. بالترتيب ده أسوأ حالة هي B بس، مش الاتنين.
        val voided = repo.voidPayment(c.paymentId, by)
        if (voided.state == WriteState.FAILED) return false
        val second = secondPayment(repo, c, by) ?: return false
        val receipt = repo.addPayment(second)
        return receipt.state != WriteState.FAILED
    }

    /**
     * الدفعة التانية (B) كمستند جديد.
     *
     * الطريقة بتتاخد من الدفعة الأصلية مش من التخمين: `CASH` كانت هتكتب «كاش» على دفعة
     * ممكن تكون إنستاباي، وده كلام في فلوسه.
     */
    private fun secondPayment(repo: ClinicRepo, c: PaymentConflict, by: String): Payment? {
        val first = repo.paymentsOf(c.patientId).firstOrNull { it.id == c.paymentId }
        val method = first?.method ?: return null
        return Payment(
            id = c.paymentId + "-b",
            patientId = c.patientId,
            amount = c.amountB / 100.0,
            method = method,
            at = java.time.Instant.ofEpochMilli(if (c.atB > 0L) c.atB else System.currentTimeMillis()),
            recordedBy = c.byB.ifBlank { by },
            visitId = c.visitId
        )
    }
}
