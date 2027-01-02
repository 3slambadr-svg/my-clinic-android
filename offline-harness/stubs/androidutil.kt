package android.util

/**
 * `android.util.Log` للهارنس — على الـJVM مفيش `android.util`، والـ`real/` بيتاخد
 * من الشجرة الحقيقية قبل الكومبايل. من غير الستب دي، سطر عدّاد المجموعات
 * (`MyClinicCounts` في `FirestoreRepo`) بيوقّع الهارنس بـ`unresolved reference 'util'`.
 *
 * مابيطبعش ومابيعملش حاجة: الهارنس بيقيس منطق، مش لوجكات.
 */
object Log {
    @JvmStatic fun i(tag: String, msg: String): Int = 0
    @JvmStatic fun i(tag: String, msg: String, tr: Throwable?): Int = 0
    @JvmStatic fun w(tag: String, msg: String): Int = 0
    @JvmStatic fun e(tag: String, msg: String): Int = 0
    @JvmStatic fun e(tag: String, msg: String, tr: Throwable?): Int = 0
    @JvmStatic fun v(tag: String, msg: String): Int = 0
    @JvmStatic fun d(tag: String, msg: String): Int = 0
}
