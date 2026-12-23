package com.drbadr.myclinic.core

import com.drbadr.myclinic.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

/**
 * باب الباسورد اللي تحت القفل.
 *
 * القفل بيتفتح بحاجة واحدة من اتنين: بصمة/وش، أو باسورد الحساب نفسه.
 * مفيش باب تالت: الضغطة لوحدها مابتفتحش حاجة.
 *
 * في نسخة التشغيل (release) الباسورد بيتأكد من حساب Firebase بتاعه:
 * signInWithEmailAndPassword بنفس الإيميل، وبعدين نتأكد إن الـ uid اللي رجع
 * هو نفسه الـ uid اللي التطبيق مفتوح عليه. يعني مفيش سر تاني جوه التطبيق
 * يتزامن ولا يتكسر، ومفيش نسخة معدّلة تقدر تفتح من غير باسورد صح.
 *
 * الثمن: من غير نت، الباسورد مايتأكدش. في الحالة دي التطبيق بيفضل مقفول
 * وبيقول كده — مابيفتحش بالشك. البصمة شغالة أوفلاين لأنها من الجهاز.
 *
 * في نسخة demo مفيش حساب حقيقي ومفيش سحابة (FB_* فاضية بالقصد)، فالباسورد
 * فيها ثابت موثّق ومعروف للبوابة بس، ومستحيل يتأكد على المشروع الحقيقي
 * لأن النسخة دي مالهاش مفاتيح سحابة أصلاً.
 */
object PasswordGate {

    data class Verdict(val ok: Boolean, val message: String?)

    suspend fun verify(email: String, password: String): Verdict {
        if (password.isBlank()) return Verdict(false, "اكتب الباسورد")
        if (BuildConfig.DEMO_MODE) {
            return if (password == BuildConfig.DEMO_PASSWORD) Verdict(true, null)
            else Verdict(false, "الباسورد غلط — التطبيق لسه مقفول")
        }
        if (email.isBlank()) return Verdict(false, "مش عارف الحساب — التطبيق لسه مقفول")
        return try {
            val auth = FirebaseAuth.getInstance()
            val before = auth.currentUser?.uid
            val res = auth.signInWithEmailAndPassword(email, password).await()
            val after = res.user?.uid
            if (after != null && after == before) Verdict(true, null)
            else Verdict(false, "الباسورد غلط — التطبيق لسه مقفول")
        } catch (e: Exception) {
            // رسالة واحدة، من غير تفاصيل ومن غير أي حاجة عن مريض.
            Verdict(false, "مش قادر أتأكد من الباسورد دلوقتي — محتاج نت، والتطبيق لسه مقفول")
        }
    }
}
