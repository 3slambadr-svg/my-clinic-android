package com.drbadr.myclinic.core

import android.content.Context
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * تجميد التطبيق وهو على شاشة «انقل للتطبيق الجديد».
 *
 * **ليه تجميد مش مجرد شاشة:** الدكتور بيسيب التطبيق القديم مفتوح ويروح يفتح الجديد.
 * لو القديم فضل بيشتغل في ضهره — خدمة دايمة، مستمعين لحظيين، مزامنة كل ربع ساعة —
 * ممكن يكتب على السحابة بعد ما هو اتطمن على الجديد، واللي بيتكتب ساعتها مش اللي
 * شافه. فالشاشة بتوقف الشغل، **إلا طابور الرفع**: الطابور هو الحاجة اللي البوابة
 * بتستناها تفضى، فإيقافه وهو بيقيسها كان هيخلّي الفحص يفشل بنفسه.
 *
 * مفيش أي مسح ولا خروج في الملف ده. [release] بترجّع الشغل زي ما كان بالحرف.
 */
object MigrateFreeze {

    /** وقف الخدمة والمستمعين والمهام المجدولة، وسيب الطابور شغال. */
    fun engage(ctx: Context) {
        // ١) الخدمة الدايمة والمستمع اللحظي: دول اللي بيخلّوا التطبيق «حي» وهو مقفول.
        runCatching { EventFeed.stop() }
        runCatching { ClinicLiveService.stop(ctx) }
        // ٢) المهام المجدولة كلها. كل واحدة `cancel` بتحرس نفسها (ديمو/قراءة فقط)،
        //    و`runCatching` عشان واحدة فاشلة ماتمنعش الباقي.
        runCatching { SyncSchedule.cancel(ctx) }
        runCatching { ReminderSchedule.cancel(ctx) }
        runCatching { RolloverSchedule.cancel(ctx) }
        runCatching { BackupSchedule.cancel(ctx) }
        runCatching { QueueWatch.cancel(ctx) }
        runCatching { HealthSchedule.cancel(ctx) }
        runCatching { SweepSchedule.cancel(ctx) }
        // ٣) **الطابور بيفضل شغال** — عكس كل اللي فوق.
        runCatching { Outbox.schedule() }
        Diag.record(Guards.DATA, "بوابة النقل: التطبيق اتجمّد", "الخدمة والمهام المجدولة وقفت، والطابور شغال")
    }

    /** رجوع من البوابة: كل حاجة تتجدول تاني زي ما كانت، والطابور يتم جدولته لو فيه شغل. */
    fun release(ctx: Context, uid: String?) {
        // جهاز «اتنقل» مابيرجعش للشغل: العلامة معناها القديم قفل، والرجوع بيفتحه
        // تاني ويكتب — وده بالظبط اللي قاعدة المفتاح الواحد بتمنعه.
        if (MigrateHandoff.moved(ctx)) {
            Diag.record(Guards.DATA, "بوابة النقل: رجوع مرفوض", "الجهاز اتنقل — القديم مابيرجعش يكتب")
            return
        }
        runCatching { SyncSchedule.ensure(ctx) }
        runCatching { ReminderSchedule.ensure(ctx) }
        runCatching { RolloverSchedule.ensure(ctx) }
        runCatching { BackupSchedule.ensure(ctx) }
        runCatching { QueueWatch.ensure(ctx) }
        runCatching { HealthSchedule.ensure(ctx) }
        runCatching { SweepSchedule.ensure(ctx) }
        if (!uid.isNullOrBlank()) {
            runCatching { EventFeed.start(ctx, uid) }
            runCatching { ClinicLiveService.start(ctx) }
            runCatching { if (Outbox.pendingCount(uid) > 0) Outbox.schedule() }
        }
        Diag.record(Guards.DATA, "بوابة النقل: رجع للشغل", "المزامنة والمهام المجدولة رجعت")
    }
}

/**
 * تصدير اللي على التليفون كنص — **آخر باب للمدير**.
 *
 * الحالة اللي الملف ده موجود عشانها: مساعد الطابور عنده سجلات مستنية، ومش قادر
 * يسجّل دخول (باسورد غلط، عضوية موقوفة، جهاز جديد). ساعتها مفيش قدامنا إننا
 * «نستنى السحابة» — لازم حد ياخد السجل بصورته ويوديه للدكتور. فالتصدير بيطلع
 * **كل** اللي في الطابور والمرفوض والتعارضات كنص واحد، يتنسخ أو يتبعت.
 *
 * النص فيه أسماء مرضى ومبالغ — ده بيانات العيادة، ومكانه اللي بيتنسخ منه مكان
 * الدكتور نفسه. مفيش كتابة على أي ملف ولا على السحابة: دالة بترجع نص بس.
 */
object MigrateExport {

    private val stamp = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.US)

    fun text(ctx: Context, uid: String?): String {
        val b = StringBuilder()
        b.appendLine("نسخة من اللي على التليفون — قبل مسح التطبيق القديم")
        b.appendLine("الوقت: " + stamp.format(Instant.now().atZone(ZoneId.systemDefault())))
        b.appendLine("الحساب اللي فاتح: " + (uid?.takeIf { it.isNotBlank() } ?: "مفيش"))
        b.appendLine()

        val queue = runCatching { Outbox.all() }.getOrDefault(emptyList())
        b.appendLine("== الطابور: " + queue.size + " سجل لسه ماطلعش للسحابة ==")
        if (queue.isEmpty()) b.appendLine("(فاضي)")
        queue.forEachIndexed { i, o ->
            b.appendLine("--- " + (i + 1) + ") " + o.optString("collection") + "/" + o.optString("id"))
            b.appendLine("الحساب: " + o.optString("uid"))
            b.appendLine("اتكتب: " + at(o.optLong("at", 0L)))
            if (o.optBoolean("patch")) b.appendLine("نوع الكتابة: تعديل جزئي")
            if (o.optBoolean(Outbox.DELETE) || o.optJSONObject("fields")?.optBoolean(Outbox.DELETE) == true) {
                b.appendLine("نوع الكتابة: مسح")
            }
            b.appendLine("الحقول: " + (o.optJSONObject("fields")?.toString() ?: "{}"))
        }
        b.appendLine()

        val refused = runCatching { Outbox.refused() }.getOrDefault(emptyList())
        b.appendLine("== السحابة رفضت " + refused.size + " سجل ==")
        if (refused.isEmpty()) b.appendLine("(مفيش)")
        refused.forEach { o ->
            b.appendLine(
                "- " + o.optString("collection") + "/" + o.optString("id") +
                    " · الحساب: " + o.optString("uid") +
                    " · الرفض: " + o.optString("code")
            )
        }
        b.appendLine()

        val conflicts = runCatching { PaymentConflicts.all(ctx) }.getOrDefault(emptyList())
        b.appendLine("== دفعات متعارضة: " + conflicts.size + " ==")
        if (conflicts.isEmpty()) b.appendLine("(مفيش)")
        conflicts.forEach { c ->
            b.appendLine("--- " + c.conflictDocId + " · الدفعة: " + c.paymentId)
            b.appendLine("المريض: " + c.patientName + " · الحجز: " + c.bookingLabel.ifBlank { c.bookingId })
            b.appendLine("الأول: " + money(c.amountA) + " · " + c.byA + " · " + at(c.atA))
            b.appendLine("التاني: " + money(c.amountB) + " · " + c.byB + " · " + at(c.atB))
        }
        b.appendLine()

        // التحقق الكامل: الفروق **بأسمائها**. ده أهم قسم في النص — اللي هياخده
        // محتاج يعرف بالظبط أنهي مستند مش مطابق، مش إن «فيه فروق».
        val verify = MigrateGate.lastVerify
        b.appendLine("== التحقق الكامل ==")
        if (verify == null) {
            b.appendLine("(مالوش نتيجة — الفحص ماخلصش)")
        } else {
            b.appendLine(
                "مستندات التليفون: " + verify.localDocs + " · السيرفر: " + verify.serverDocs +
                    " · صفحات: " + verify.pages + " · مجموعات: " + verify.collections
            )
            b.appendLine(
                "الفلوس: التليفون " + money(verify.localMoney) + " · السيرفر " + money(verify.serverMoney) +
                    if (verify.localMoney == verify.serverMoney) " (زي بعض)" else " (مختلفة)"
            )
            if (verify.diffs.isEmpty()) b.appendLine("(مفيش فروق)")
            verify.diffs.forEach { b.appendLine("- " + it) }
        }
        b.appendLine()
        b.appendLine("ده نص بس — مفيش حاجة اتمسحت ولا اتبعتت.")
        return b.toString()
    }

    /** القروش هي الوحدة اللي التطبيق بيحسب بيها، فالجنيه بيتحسب منها مش العكس. */
    private fun money(piasters: Long): String {
        val sign = if (piasters < 0) "-" else ""
        val v = kotlin.math.abs(piasters)
        return sign + (v / 100) + "." + (v % 100).toString().padStart(2, '0') + " ج"
    }

    private fun at(millis: Long): String =
        if (millis <= 0L) "وقت غير معروف"
        else stamp.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))
}
