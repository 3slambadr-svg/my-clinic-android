package com.drbadr.myclinic.core

import android.content.Context
import android.os.Build
import com.drbadr.myclinic.BuildConfig

/**
 * الإشعارات اللي التطبيق بيكتبها **على التليفون بس** — بتتكتب في السحابة كمان.
 *
 * سكريبت التنبيهات اللي على حساب الدكتور بيقرا من السحابة، فبيشوف ١٢ نوع من ١٤.
 * النوعين الناقصين هما الوحيدين اللي مصدرهم الجهاز: «خطأ في التطبيق» و«بيانات لسه
 * ماطلعتش للسحابة». الملف ده بيكتبهم كحدث في السحابة بنفس شكل حدث الإشعار، والسكريبت
 * بيقراهم زي الباقي.
 *
 * **مش بديل للإشعار المحلي.** اللي على التليفون بيفضل زي ما هو (السجل + الشريط)،
 * والكتابة دي **زيادة**. فشلها (مفيش شبكة، مفيش صلاحية) مايوقفش أي حاجة ومايتقالش
 * عنه حاجة — الإشعار المحلي بيوصل برضه.
 *
 * **الخصوصية:** النوعين دول ما فيهمش اسم مريض ولا مبلغ — اللي فيهم اسم الحاجز اللي
 * وقع (زي «المزامنة») وعدد التسجيلات المستنية. وبيتبعتوا من جهاز المدير بس، لأن
 * [NotifyGate.once] أصلاً بيمنع غير المدير.
 */
object NotifyMirror {

    /** خطأ في التطبيق (سجل الأخطاء). */
    const val KIND_APP_ERROR = "app_error"

    /** بيانات مسجّلة على التليفون ولسه ماطلعتش للسحابة. */
    const val KIND_NOT_UPLOADED = "not_uploaded"

    /**
     * المجموعة اللي الحدث بيتكتب فيها.
     *
     * **الاسم ده لسه محتاج تأكيد من الدكتور:** سكريبت السحابة هو اللي بيقرا، وأنا
     * ماشفتوش. لو بيقرا مجموعة تانية، الاسم والحقول بيتغيّروا من هنا وبس.
     */
    const val COLLECTION = "notifyEvents"

    fun post(ctx: Context, kind: String, title: String, body: String, route: String) {
        // نسخة القراءة فقط مابتنبّهش أصلاً، فمفيش حدث يتكتب.
        if (BuildConfig.READ_ONLY) return
        if (!Cloud.isReady()) return
        val uid = (AuthGate.current() as? CloudAuth.SignedIn)?.uid ?: ""
        try {
            Cloud.db().document(Cloud.CLINIC_PATH).collection(COLLECTION)
                // معرّف بيفضل ثابت لو نفس الحدث اتبعت تاني في نفس المللي: السكريبت
                // بيمنع التكرار بمفتاح الحدث، مش بعدد المستندات.
                .document(kind + "-" + System.currentTimeMillis())
                .set(
                    mapOf(
                        "kind" to kind,
                        "title" to title,
                        "body" to body,
                        "route" to route,
                        "device" to (Build.MODEL ?: ""),
                        "uid" to uid,
                        "createdAt" to java.time.Instant.now().toString(),
                        "at" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    )
                )
        } catch (e: Exception) {
            // زيادة على الإشعار المحلي مش بديل عنه: الفشل هنا مايوقفش الإشعار ولا السجل.
        }
    }
}
