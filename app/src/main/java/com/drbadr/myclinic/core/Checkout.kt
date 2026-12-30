package com.drbadr.myclinic.core

/**
 * اللي «خلص الحساب» بيكتبه — في مكان واحد يقدر يتفحص، مش جوّه الحوار.
 *
 * الحجز بيحفظ `price` = الصافي بعد الخصم و`discount` = الخصم. وقت الحساب محتاجين
 * التلاتة: قيمة الخدمة قبل الخصم (`gross`)، خصم الزيارة، وصافي الزيارة. ولو الخصم
 * أكبر من قيمة الخدمة، الزيادة **خصم على حساب المريض** بسطر لوحده — من غيرها كانت
 * بتضيع: حجز خدمته ٥٠٠ بخصم ٧٠٠ كان بيتسجل صفر على الحساب بدل «له ٢٠٠» (SPEC 5.3/M2).
 */
data class CheckoutWrite(
    /** قيمة الخدمة قبل الخصم — سطر البند في الزيارة. */
    val gross: Double,
    /** خصم الزيارة — مايزيدش عن قيمة الخدمة. */
    val visitDiscount: Double,
    /** صافي الزيارة — اللي على المريض منها. */
    val net: Double,
    /** الجزء اللي فوق قيمة الخدمة — خصم على حساب المريض. */
    val accountDiscount: Double
)

/**
 * @param price سعر الحجز بعد الخصم (اللي الحجز حافظه في `price`).
 * @param discount خصم الحجز.
 * @param serviceGross قيمة الخدمة قبل الخصم لو الحجز حافظها (حجز قديم = صفر).
 * @param hideMoney المساعد اللي مش من حقه يشوف فلوس: الزيارة بتتسجل بالخدمات وبصفر فلوس.
 */
fun checkoutWrite(
    price: Double,
    discount: Double,
    serviceGross: Double = 0.0,
    hideMoney: Boolean = false
): CheckoutWrite {
    if (hideMoney) return CheckoutWrite(0.0, 0.0, 0.0, 0.0)
    val p = if (price > 0.0) price else 0.0
    val d = if (discount > 0.0) discount else 0.0
    // **الفرق بين `p` و`p + d` هو اللي كان بيبلع الخصم.**
    //
    // `p` هو الصافي اللي في خانة السعر. لو مفيش سعر خالص (`p = 0`) — زي حجز متابعة
    // ماسعّرهاش حد — كانت `p + d` بتخلي الإجمالي = الخصم، فالخصم كله يدخل «خصم زيارة»
    // على زيارة قيمتها صفر، ومايفضلش حاجة تخصمها: المريض بيدفع والخصم مايبانش.
    // الدكتور ٣٠/١٢: «حطيت الفلوس اللي دفعها، وعملت له خصم ١٠٠ — اللي حطيتهم انحسبوا،
    // بس الخصم ما اتحسبش». الإجمالي الحقيقي هو اللي في الخانة؛ صفر = مفيش خدمة تتسعّر،
    // والخصم كله بيبقى على الحساب (`accountDiscount`).
    val gross = if (serviceGross > 0.0) serviceGross else p
    val visitDiscount = if (d > gross) gross else d
    val net = if (p > 0.0) p else if (gross > d) gross - d else 0.0
    val excess = if (d > gross) d - gross else 0.0
    return CheckoutWrite(gross, visitDiscount, net, excess)
}

/**
 * رصيد المريض **بعد** ما الحجز ده يتخلص: اللي عليه قبل + المطلوب − المدفوع.
 *
 * الدكتور ٣٠/١٢: «لازم يبقى في حاجة تعرفك هو عليه كم، وادفع كم، والخصم بكم، وكله
 * بيتحسب». الشاشة كانت بتعرض سعر الحجز والمدفوع بس — والرصيد القديم كان مخفي،
 * فكان بيفتح ملف المريض عشان يعرف.
 *
 * الدالة في `core` عشان تتفحص من غير شاشة: ٥٠٠ عليه + خدمة ٢٠٠ − خصم ١٠٠ − دفع ١٠٠
 * = ٥٠٠ لسه عليه.
 */
fun balanceAfter(before: Long, charge: Double, paid: Double): Long =
    before + piasters(charge) - piasters(paid)
