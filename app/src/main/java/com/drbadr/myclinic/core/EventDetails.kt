package com.drbadr.myclinic.core

/**
 * سطور **السجل المحلي** لحدث حجز أو دفعة — مش نص إشعار.
 *
 * الفرق مقصود ومهم: نص الإشعار ([NotifyText]) بيمشي على شاشة مقفولة، فمافيهوش
 * اسم ولا مبلغ. السجل اللي جوه التطبيق ورا القفل بالبصمة هو اللي فيه التفاصيل
 * (SPEC 12.4)، زي التطبيق القديم بالحرف (`EventWatch`: «حجز جديد · منى»).
 *
 * وحكمه هو اللي بيحدد التفاصيل: **الدكتور بيشوف تفاصيل الدفعة، والمساعد اسم المريض
 * بس — من غير مبلغ** (قراره 28/12: «مش بيشوف المبالغ»). ده **بيلغي** القاعدة القديمة
 * من 21/12 اللي كانت بتدي المساعد المبلغ. الدور مش معروف = بنمشي بأضيق نسخة، مش بأوسعها.
 */
object EventDetails {

    fun booking(
        name: String,
        day: String,
        time: String,
        service: String,
        by: String,
        price: String = ""
    ): Pair<String, String> {
        val title = "حجز جديد — " + (name.ifBlank { "حجز من غير اسم" })
        val parts = mutableListOf<String>()
        if (day.isNotBlank()) parts.add(day)
        // الوقت في مستند الحجز «HH:mm» (الصفحة بتقراه كده)، والسطر ده بيتعرض للدكتور.
        // من غير التحويل كان بيقرا «16:30» في تطبيق كله بيقول «4:30 م».
        if (time.isNotBlank()) parts.add(Fmt.timeInText(time))
        if (service.isNotBlank()) parts.add(service)
        // **السعر في إشعار الحجز** (طلبه 28/12 23:34). كان ممنوع بحكم S12 القديم،
        // والفحص اتعدّل بقراره — التفاصيل بقت في الإشعار زي ما هي في السجل.
        if (price.isNotBlank()) parts.add(price)
        if (by.isNotBlank()) parts.add("سجّله " + by)
        return title to parts.joinToString(" · ")
    }

    fun payment(role: Role, name: String, paid: String, method: String, by: String): Pair<String, String> {
        val title = "دفعة جديدة — " + (name.ifBlank { "دفعة على حساب" })
        // **المساعد مابيشوفش مبلغ في إشعار ولا في السجل.** قبل كده كان السطر ده
        // `return title to paid` — يعني نص الإشعار عند المساعد كان **المبلغ لوحده**،
        // وده أسوأ من إنه يبان في سطر: الرقم هو الرسالة كلها.
        if (role != Role.ADMIN) return title to if (by.isNotBlank()) "سجّلها " + by else ""
        val parts = mutableListOf(paid)
        if (method.isNotBlank()) parts.add(method)
        if (by.isNotBlank()) parts.add("سجّلها " + by)
        return title to parts.joinToString(" · ")
    }
}
