package com.drbadr.myclinic.core

import com.google.firebase.firestore.FirebaseFirestoreException

/**
 * الرد النهائي مقابل الفشل المؤقت.
 *
 * «مفيش نت» و«السيرفر مشغول» بيرجعوا لوحدهم. الرفض لأ: السيرفر قال كلمته، وإعادة
 * المحاولة بتعيد نفس الكلمة. قبل كده كل فشل كان بيتحط في الطابور، فكتابة مرفوضة
 * كانت بتفضل تتبعت كل شوية للأبد — بطارية وبيانات على تليفونه، والشاشة بتقول
 * «هتتبعت» وهي مش هتتبعت.
 *
 * `UNAUTHENTICATED` مش هنا بقصد: التوكن بيتبدّل لوحده، والبند اللي اتحفظ والحساب
 * خارج بيتستنى لحد ما نفس الحساب يدخل تاني.
 */
internal fun terminalRefusal(e: Throwable): Boolean {
    if (e is FirebaseFirestoreException) {
        return when (e.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            FirebaseFirestoreException.Code.INVALID_ARGUMENT,
            FirebaseFirestoreException.Code.FAILED_PRECONDITION,
            FirebaseFirestoreException.Code.NOT_FOUND -> true
            else -> false
        }
    }
    // البيانات نفسها غلط (نوع مش مسموح، مسار غلط): إعادة المحاولة مش بتصلّحها.
    return e is IllegalArgumentException
}

/** كود الرفض اللي بيتقال للمستخدم — قصير ومقروء، من غير نص المكتبة الإنجليزي. */
internal fun refusalCode(e: Throwable): String =
    if (e is FirebaseFirestoreException) e.code.name() else e::class.java.simpleName
