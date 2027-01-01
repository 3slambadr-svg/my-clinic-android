package com.drbadr.myclinic.ui

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

/**
 * حفظ الـ PDF على الجهاز — من غير خدمة الطباعة.
 *
 * ليه ده موجود: زرار «طباعة» بيسلم الملف لخدمة الطباعة في النظام، والملف بعد كده في
 * إيد النظام: هو اللي بيختار المكان، وهو اللي بيطلع إشعار، وهو اللي ممكن يرفض. لو
 * الجهاز ماعندهوش خدمة «حفظ كـ PDF»، أو الحفظ وقع، الدكتور مابيلاقيش حاجة — وده
 * بالظبط «الـ PDF مش بينزل». المسار ده بيكتب الملف بنفسه في التنزيلات، وبيرجع اسم
 * المكان اللي كتب فيه، فالشاشة تقول له الملف فين.
 *
 * ولو التنزيلات نفسها اترفضت (صلاحية أو روم بيتلكك)، بيرجع لمكان التطبيق الخاص
 * وبيقول المسار — ملف في مكان معروف أحسن من رسالة «ماحصلش».
 */
object RxFile {

    /**
     * اسم الملف: «روشتة-<تاريخ>-<معرّف>.pdf» — **من غير اسم المريض**.
     *
     * كان «روشتة-<اسم المريض>.pdf» في مجلد «My clinic» جوه التنزيلات، وده **برّه صندوق
     * التطبيق**: أي مدير ملفات، أي وصلة USB، ونسخ جوجل فوتو التلقائي بيشوفوا اسم المريض
     * (جرد الخصوصية ١/١ ٥:٠٥ ص). المجلد نفسه زي ما هو — الدكتور طلبه.
     */
    fun fileName(stamp: String, id: String): String {
        val safe = (stamp + "-" + id).replace(Regex("[\\\\/:*?\"<>|]+"), "").ifBlank { "روشتة" }
        return "روشتة-$safe.pdf"
    }

    /** نتيجة الحفظ: الاسم، والمكان اللي الدكتور يدوّر فيه، والـ uri لو موجود. */
    data class Saved(val name: String, val where: String, val uri: String?)

    /**
     * بيكتب الـ PDF في «التنزيلات/My clinic». بيرمي استثناء بسبب عربي لو كل الأماكن
     * رفضت — الشاشة بتعرض السبب زي ما هو.
     */
    fun savePdf(ctx: Context, pdf: ByteArray, stamp: String, id: String): Saved {
        if (pdf.isEmpty()) throw IllegalStateException("الـ PDF فاضي — مفيش حاجة تتحفظ")
        val name = fileName(stamp, id)
        var lastError: Exception? = null

        // ١) التنزيلات عن طريق MediaStore (أندرويد ١٠ وأحدث)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, name)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/My clinic")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = ctx.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("التنزيلات رفضت تستقبل الملف")
                resolver.openOutputStream(uri).use { out ->
                    if (out == null) throw IllegalStateException("مش قادر أكتب في التنزيلات")
                    out.write(pdf)
                    out.flush()
                }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                return Saved(name, "التنزيلات/My clinic", uri.toString())
            } catch (e: Exception) {
                lastError = e
            }
        }

        // ٢) التنزيلات كملف عادي (أندرويد ٩ وأقدم، أو لو MediaStore رفض)
        try {
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "My clinic"
            )
            if (!dir.exists() && !dir.mkdirs()) throw IllegalStateException("مش قادر أعمل فولدر التنزيلات")
            val file = File(dir, name)
            FileOutputStream(file).use { it.write(pdf) }
            return Saved(name, file.absolutePath, null)
        } catch (e: Exception) {
            lastError = e
        }

        // ٣) مكان التطبيق الخاص — آخر مكان بيشتغل دايمًا، والمسار بيتقال للدكتور
        try {
            val dir = ctx.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: ctx.filesDir
            val file = File(dir, name)
            FileOutputStream(file).use { it.write(pdf) }
            return Saved(name, file.absolutePath, null)
        } catch (e: Exception) {
            throw IllegalStateException(
                "الملف ماتحفظش في أي مكان: " + (e.message ?: lastError?.message ?: "سبب غير معروف"),
                e
            )
        }
    }
}
