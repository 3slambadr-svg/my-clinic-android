package com.drbadr.myclinic.core

/**
 * سطور **السجل المحلي** لحدث حجز أو دفعة — مش نص إشعار.
 *
 * **السطور دي بقت هي نص الإشعار كمان** (قراره 28/12 23:34: «كل الاشعارات عوزها
 * تتعرف»، وأكّد إن التفاصيل تبان على شاشة القفل). قبل كده كان النص المسموح
 * «افتح التطبيق للتفاصيل» والتفاصيل هنا للسجل بس.
 *
 * وحكمه هو اللي بيحدد التفاصيل: **الدكتور بيشوف المبلغ، والمساعد اسم المريض بس —
 * من غير مبلغ** (قراره 28/12: «مش بيشوف المبالغ»). الحكم واحد للحجز والدفعة:
 * [Role.ADMIN] بياخد السعر، وغيره لأ. الدور مش معروف = بنمشي بأضيق نسخة، مش بأوسعها.
 */
object EventDetails {

    fun booking(
        canSeeMoney: Boolean,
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
        // **المبلغ للمدير بس** — نفس حكم الدفعة بالحرف. قبل كده الحجز كان بيبعت
        // السعر لكل الأجهزة، فالمساعد كان بيشوف فلوس في إشعار الحجز ومش في إشعار الدفعة.
        // **المبلغ للي معاه صلاحية «الحسابات» بس** — القاعدة اللي قفلناها في feb2043
        // («مفيش فلوس خالص» للمساعد اللي مش معاه المفتاح)، مش على الدور لوحده.
        if (canSeeMoney && price.isNotBlank()) parts.add(price)
        if (by.isNotBlank()) parts.add("سجّله " + by)
        return title to parts.joinToString(" · ")
    }

    fun payment(canSeeMoney: Boolean, name: String, paid: String, method: String, by: String): Pair<String, String> {
        val title = "دفعة جديدة — " + (name.ifBlank { "دفعة على حساب" })
        // **المساعد مابيشوفش مبلغ في إشعار ولا في السجل.** قبل كده كان السطر ده
        // `return title to paid` — يعني نص الإشعار عند المساعد كان **المبلغ لوحده**،
        // وده أسوأ من إنه يبان في سطر: الرقم هو الرسالة كلها.
        if (!canSeeMoney) return title to if (by.isNotBlank()) "سجّلها " + by else ""
        val parts = mutableListOf(paid)
        if (method.isNotBlank()) parts.add(method)
        if (by.isNotBlank()) parts.add("سجّلها " + by)
        return title to parts.joinToString(" · ")
    }
}
