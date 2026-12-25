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
    val gross = if (serviceGross > 0.0) serviceGross else p + d
    val visitDiscount = if (d > gross) gross else d
    val net = if (p > 0.0) p else if (gross > d) gross - d else 0.0
    val excess = if (d > gross) d - gross else 0.0
    return CheckoutWrite(gross, visitDiscount, net, excess)
}
