package com.drbadr.myclinic.core

import android.content.Context
import android.util.Log
import com.drbadr.myclinic.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * الاتصال بالسحابة — نفس مشروع الصفحة، ونفس المسار `clinics/main2`.
 *
 * **مفيش إعدادات في الريبو.** الريبو عام، فالمفتاح ومعرّف المشروع بييجوا من
 * `local.properties` أو متغيرات البيئة وقت البناء. لو مش موجودين، التطبيق بيشتغل
 * على البيانات التجريبية، وده اللي بيخلي نكهة الاختبار (demo) مستحيل تلمس بيانات
 * العيادة الحقيقية.
 */
object Cloud {

    /**
     * المسار اللي الصفحة والتطبيق بيتقابلوا فيه.
     *
     * **مش ثابت في الكود** (١/١ ٢١:١٠): بييجي من `buildConfigField` عشان نكهة القياس
     * (`probe`) تقرا وتكتب على `clinics/probe` — بيانات منفصلة تمامًا، فأي حجز
     * تجريبي في الاختبار مستحيل يوصل لبيانات العيادة الحقيقية. النسخة اللي في
     * إيد الدكتور (`clinic`) لسه على `clinics/main2` بالحرف.
     */
    val CLINIC_PATH: String
        get() = BuildConfig.CLINIC_PATH

    /**
     * شكل معرّف التطبيق اللي في السر — من غير ما نطبع قيمته.
     *
     * معرّف تطبيق أندرويد في فايربيز بيبقى `1:<رقم>:android:<هيكس>`، ومعرّف الويب
     * `1:<رقم>:web:<هيكس>`. لو السر فيه معرّف الويب، فايربيز بيعتبر الجهاز مش مسجّل،
     * فمفيش توكن بيتصدر خالص — وكل حاجة بتبان شغالة لأن الـ API key والمشروع سليمين.
     * ده بالظبط السكوت اللي بيكلّف أيام، فبيبان هنا في سطر واحد.
     */
    val appIdKind: String
        get() {
            val id = BuildConfig.FB_APP_ID.trim()
            return when {
                id.isBlank() -> "missing"
                id.contains(":android:") -> "android"
                id.contains(":web:") -> "web"
                else -> "unknown"
            }
        }

    val configured: Boolean
        get() = BuildConfig.FB_API_KEY.isNotBlank() && BuildConfig.FB_PROJECT_ID.isNotBlank()

    /** مشكلة إعداد تستاهل تظهر في سجل الأخطاء: null يعني مفيش مشكلة معروفة. */
    fun configProblem(): String? = when (appIdKind) {
        "android" -> null
        "missing" -> "FB_APP_ID فاضي: التوكن مش هيتصدر، والإشعارات مش هتوصل"
        "web" -> "FB_APP_ID فيه معرّف الويب مش معرّف أندرويد: التوكن مش هيتصدر"
        else -> "FB_APP_ID مش على شكل معرّف فايربيز: التوكن مش هيتصدر"
    }

    private var ready = false

    fun init(ctx: Context): Boolean {
        if (!configured) return false
        if (FirebaseApp.getApps(ctx).isEmpty()) {
            val builder = FirebaseOptions.Builder()
                .setApiKey(BuildConfig.FB_API_KEY)
                .setProjectId(BuildConfig.FB_PROJECT_ID)
            if (BuildConfig.FB_APP_ID.isNotBlank()) builder.setApplicationId(BuildConfig.FB_APP_ID)
            FirebaseApp.initializeApp(ctx, builder.build())
        }
        // السطر ده هو الفرق بين «مش شغال» و«بيبان شغال ومش بيوصل»: بيتكتب مرة عند الإقلاع
        // ومش بيطبع أي سر — بيقول بس شكل معرّف التطبيق.
        configProblem()?.let { Log.w("ClinicCloud", it) }
        Outbox.init(ctx)
        ready = true
        return true
    }

    fun auth(): FirebaseAuth = FirebaseAuth.getInstance()

    /**
     * المثيل الوحيد. **مش `getInstance()` كل مرة:** الخزنة هي اللي بتقرر إمتى
     * يتبني مثيل جديد وإمتى لأ (شوف [FirestoreSlot]) — أثناء المسح بترمي
     * [CloudNotReady] بدل ما تبني مثيل يلمس الكاش اللي بيتنضّف.
     */
    private val slot = FirestoreSlot({ FirebaseFirestore.getInstance() })

    fun db(): FirebaseFirestore = slot.get()

    /**
     * **بيمسح كاش Firestore من الجهاز** (جرد الخصوصية ١/١ ٥:٠٥ ص).
     *
     * الكاش الافتراضي بيحتفظ بكل مستند اتقرأ — مرضى بأسمائهم وتليفوناتهم وملاحظاتهم،
     * دفعات، روشتات — في صندوق التطبيق. `FirestoreRepo.reset()` بيمسح الذاكرة بس،
     * فالبيانات كانت بتفضل على الجهاز بعد الخروج وبعد «امسح البيانات من الجهاز ده».
     *
     * **الترتيب اللي SDK بيفرضه:** `terminate()` الأول (بعدها `clearPersistence()`
     * بترفض على قاعدة شغالة)، وبعدها التنضيف على مثيل **لسه محدش لمسه**.
     *
     * **ولو المسح فشل بترمي [CloudNotReady] ومابتكملش** (٢/١): الخروج كان بيقول
     * «اتنضف» وكاش الحساب اللي قبله لسه على الجهاز، وده تسريب بيانات مش عيب شكلي.
     * المسح بيتأكد قبل أي حاجة تانية في [com.drbadr.myclinic.ui.AppState.beginAccount].
     */
    suspend fun wipeLocalCache() {
        if (!ready || !configured) return
        val attempts = slot.wipe(
            terminate = { it.terminate().await() },
            clear = { it.clearPersistence().await() },
        )
        Log.i("ClinicCloud", "كاش Firestore اتمسح (محاولات: " + attempts + ")")
    }

    /**
     * نفس المسح من غير بوابة «مربوط بالسحابة ولا لأ».
     *
     * البوابة في [wipeLocalCache] بتحمي النسخة التجريبية (مفاتيحها فاضية)، لكنها
     * بتمنع اختبار المسح على SDK حقيقي من غير مفاتيح الدكتور. التست هو اللي بينادي
     * الدالة دي، ومفيش كود في التطبيق بيناديها.
     */
    internal suspend fun wipeLocalCacheUnguarded(): Int = slot.wipe(
        terminate = { it.terminate().await() },
        clear = { it.clearPersistence().await() },
    )

    fun isReady(): Boolean = ready && configured
}

/**
 * حالة الدخول للسحابة. الهوية في التطبيق بتتقرأ من مستند العيادة ومستند العضوية،
 * والدخول نفسه من Firebase Auth بالإيميل والباسورد.
 */
sealed interface CloudAuth {
    data object NotConfigured : CloudAuth
    data object SignedOut : CloudAuth
    data class SignedIn(val uid: String, val email: String) : CloudAuth
    data class Failed(val cause: String) : CloudAuth
}

object AuthGate {

    fun current(): CloudAuth {
        if (!Cloud.isReady()) return CloudAuth.NotConfigured
        val user = Cloud.auth().currentUser ?: return CloudAuth.SignedOut
        return CloudAuth.SignedIn(user.uid, user.email ?: "")
    }

    fun signIn(email: String, password: String, onResult: (CloudAuth) -> Unit) {
        if (!Cloud.isReady()) {
            onResult(CloudAuth.NotConfigured)
            return
        }
        Cloud.auth().signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val u = result.user
                onResult(
                    if (u == null) CloudAuth.Failed("الدخول رجع من غير حساب")
                    else CloudAuth.SignedIn(u.uid, u.email ?: "")
                )
            }
            .addOnFailureListener { e ->
                // السبب الحقيقي، مش «حصل خطأ»
                val why = e.message ?: e.javaClass.simpleName
                onResult(CloudAuth.Failed(why))
            }
    }

    fun signOut() {
        if (Cloud.isReady()) Cloud.auth().signOut()
    }
}
