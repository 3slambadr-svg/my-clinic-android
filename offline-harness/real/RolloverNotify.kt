package com.drbadr.myclinic.core

import android.content.Context

/**
 * إشعار النقل التلقائي — «مفيش حجز النهاردة» مش حاجة الدكتور يفتكرها لوحده.
 *
 * القاعدة (كلامه 20/12): اللي بيتحوّل بيتحوّل **من غير غياب ومن غير فلوس**، وبس اللي
 * بيتحوّل بيتقال في الإشعار — العدد، ومن غير أي اسم مريض (زي باقي الإشعارات، SPEC 12.x).
 *
 * النص هنا مش في [NotifyText] لأن الملف ده ليد؛ لو حبيت تنقله هناك، الدالة نفسها تفضل زي ما هي.
 */
object RolloverNotify {

    const val KEY = "rollover"

    fun title(roll: Rollover): String =
        if (roll.count == 1) "فيه موعد واحد اتحوّل للنهاردة" else "فيه ${roll.count} مواعيد اتحوّلت للنهاردة"

    fun body(roll: Rollover): String {
        val what = roll.text()
        return if (what.isBlank()) "" else "$what من غير ما حد يعلّمها — اتحوّلت للنهاردة، ومحدش اتسجل غايب."
    }

    /** بيتنادى مرة واحدة بعد ما [applyRollover] يكتب. مفتاح ثابت = إشعار واحد في اليوم. */
    fun show(ctx: Context, roll: Rollover) {
        if (roll.isEmpty) return
        NotificationCenter.reminder(
            ctx = ctx,
            key = KEY,
            title = title(roll),
            body = body(roll),
            route = "bookings",
            details = listOf("تحويل تلقائي" to "حجوزات: ${roll.bookings.size} · متابعات: ${roll.followUps.size}")
        )
    }
}
