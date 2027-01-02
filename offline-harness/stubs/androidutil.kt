package android.util

/**
 * `android.util.Log` بالحد اللي الكود بينادي عليه وبس.
 *
 * ليه موجود: `FirestoreRepo` بقى بيطبع سطر عدّ القرايات بـ`android.util.Log.i`
 * (`SERVER_COUNTS`)، والملف ده من ملفات الهارنس. من غير الستب ده الترجمة بتقف على
 * `unresolved reference 'util'` — والرسالة مش بتقول إن السبب ستب ناقص، فبتقرا كأنها
 * عيب في الكود. الستب مابيطبعش حاجة: الهارنس بيقرا الأرقام من مخرجاته، مش من logcat.
 */
object Log {
    fun v(tag: String, msg: String): Int = 0
    fun d(tag: String, msg: String): Int = 0
    fun i(tag: String, msg: String): Int = 0
    fun w(tag: String, msg: String): Int = 0
    fun e(tag: String, msg: String): Int = 0
}
