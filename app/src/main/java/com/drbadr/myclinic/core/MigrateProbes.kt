package com.drbadr.myclinic.core

import android.content.Context
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/**
 * الفحص الحقيقي على التطبيق: نفس المصادر اللي التطبيق بيستخدمها في الشغل العادي.
 *
 * **كله قراية.** مفيش أي كتابة ولا مسح ولا تسجيل خروج في الملف ده.
 */
class CloudMigrateProbes(
    private val ctx: Context,
    private val uid: String?
) : MigrateProbes {

    override suspend fun account(): MigrateProbe {
        val me = uid.orEmpty()
        if (me.isBlank()) return MigrateProbe(false, "مفيش حساب داخل على التطبيق")
        if (!Cloud.configured) return MigrateProbe(false, "النسخة دي مش متوصّلة بالسحابة")
        // جلسة فايربيز لازم تكون نفس الحساب اللي الشاشة شايفاه: لو اتنين مختلفين،
        // اللي بيتقرا مش اللي بيسأل.
        val auth = runCatching { Cloud.auth().currentUser?.uid.orEmpty() }.getOrDefault("")
        if (auth.isNotBlank() && auth != me) {
            return MigrateProbe(false, "جلسة السحابة على حساب تاني — اقفل التطبيق وافتحه تاني")
        }
        val last = runCatching { SessionWipe.lastAccount(ctx) }.getOrDefault("")
        if (last.isBlank()) return MigrateProbe(false, "مفيش حساب متسجّل على الجهاز — ادخل تاني")
        if (last != me) return MigrateProbe(false, "آخر حساب فتح على الجهاز مش الحساب ده")
        return try {
            val snap = Cloud.db().document(Cloud.CLINIC_PATH).collection("users").document(me)
                .get(Source.SERVER).await()
            when {
                !snap.exists() -> MigrateProbe(false, "مستند الحساب مش موجود على السيرفر")
                // نفس قاعدة `MembershipGate`: `active` أو `admin` — مفيش سلطة من غياب حاجة.
                !(snap.getBoolean("active") ?: false) && snap.getString("role") != "admin" ->
                    MigrateProbe(false, "العضوية موقوفة على السيرفر")
                else -> MigrateProbe(true, "نفس الحساب، والعضوية نشطة من السيرفر")
            }
        } catch (e: Exception) {
            MigrateProbe(false, "مش قادر أقرا العضوية من السيرفر: " + (e.message ?: "سبب غير معروف"))
        }
    }

    override suspend fun server(): MigrateProbe = try {
        val snap = Cloud.db().document(Cloud.CLINIC_PATH).get(Source.SERVER).await()
        if (snap.exists()) MigrateProbe(true, "قراية من السيرفر نجحت")
        else MigrateProbe(false, "مستند العيادة مش موجود على السيرفر")
    } catch (e: Exception) {
        MigrateProbe(false, "السيرفر مش رادّ: " + (e.message ?: "سبب غير معروف"))
    }

    override suspend fun drainWrites(budgetMs: Long): MigrateProbe {
        val left = budgetMs.coerceAtLeast(1L)
        val done = try {
            // `true` مش `null`: `Task<Void>` بيرجع null لما ينجح، ففحص الـnull
            // كان هيقول «لسه في الهوا» على نجاح. الحارس هنا على القيمة نفسها.
            withTimeoutOrNull(left) {
                Cloud.db().waitForPendingWrites().await()
                true
            }
        } catch (e: Exception) {
            return MigrateProbe(false, "مش قادر أستنى الكتابات: " + (e.message ?: "سبب غير معروف"))
        }
        return if (done == true) MigrateProbe(true, "مفيش كتابة مستنية")
        else MigrateProbe(false, "لسه فيه كتابات ماطلعتش للسحابة")
    }

    override fun queueReadable(): MigrateProbe {
        // «مفيش حاجة» و«فيه حاجة مابنقدرش نقراها» مش نفس الحاجة — نفس قاعدة
        // `Outbox.hasUnreadable` و`PaymentConflicts.unreadable`.
        if (Outbox.hasUnreadable()) {
            return MigrateProbe(false, "فيه نسخة من الطابور مابنقدرش نقراها — متفضّيهاش")
        }
        return try {
            val n = Outbox.all().size
            MigrateProbe(
                true,
                if (n == 0) "الطابور بيفك عادي" else "الطابور بيفك عادي (" + n + " سجل)"
            )
        } catch (e: Exception) {
            MigrateProbe(false, "الطابور مش بيفك: " + (e.message ?: "مفتاح التشفير مش على الجهاز"))
        }
    }

    override fun queueEmpty(): MigrateProbe {
        // **من غير uid**: البند اللي لحساب تاني على نفس التليفون بيضيع برضه لو
        // التطبيق اتمسح، وصاحبه مش موجود عشان يشوفه.
        val all = Outbox.pendingCount()
        if (all == 0) return MigrateProbe(true, "مفيش أي سجل مستني على التليفون")
        val mine = uid?.let { Outbox.pendingCount(it) } ?: 0
        val other = (all - mine).coerceAtLeast(0)
        val detail = buildString {
            append(all)
            append(" سجل لسه ماطلعش للسحابة")
            if (mine > 0) append(" · ").append(mine).append(" للحساب اللي فاتح")
            if (other > 0) append(" · ").append(other).append(" لحساب تاني على نفس التليفون")
        }
        return MigrateProbe(false, detail)
    }

    override fun payments(): MigrateProbe {
        if (PaymentConflicts.unreadable(ctx)) {
            return MigrateProbe(false, "سجل تعارضات الدفع مش مقروء — مش أقدر أقول إن مفيش تعارض")
        }
        val conflicts = PaymentConflicts.all(ctx)
        if (conflicts.isNotEmpty()) {
            return MigrateProbe(
                false,
                conflicts.size.toString() + " دفعة متعارضة لسه محتاجة قرار — حلها من شاشة الدفعات الأول"
            )
        }
        // السجل اللي السحابة رفضته بيتشال من الطابور وبيتحفظ لوحده؛ من غير الفحص ده
        // الطابور يبان فاضي وهو فيه سجل عمره ما هيطلع.
        val refused = Outbox.refused()
        if (refused.isNotEmpty()) {
            return MigrateProbe(
                false,
                refused.size.toString() + " سجل السحابة رفضته ولسه على الجهاز — اصدّره الأول"
            )
        }
        return MigrateProbe(true, "مفيش تعارض ولا سجل مرفوض")
    }
}
