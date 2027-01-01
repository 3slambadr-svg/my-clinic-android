package com.drbadr.myclinic.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

/**
 * حفظ صورة الروشتة في المعرض (SPEC 8.4 و8.6): واتساب مابياخدش صورة من لينك،
 * فالصورة بتتحفظ في «My clinic» في المعرض، والدكتور بيرفقها بنفسه.
 *
 * الاسم: «روشتة-<اسم المريض>.jpg»، ولو أكتر من ورقة «-1» و«-2».
 * ونفس الملف ده هو اللي بيتطبع — صورة واحدة، مفيش نسختين بمقاسين.
 */
object RxGallery {

    /** نفس قاعدة الـPDF: التاريخ والمعرّف، مش اسم المريض (مجلد عام برّه صندوق التطبيق). */
    fun fileName(stamp: String, id: String, index: Int, total: Int): String {
        val safe = (stamp + "-" + id).replace(Regex("[\\\\/:*?\"<>|]+"), "").ifBlank { "روشتة" }
        return if (total <= 1) "روشتة-$safe.jpg" else "روشتة-$safe-${index + 1}.jpg"
    }

    /** بيرجع أسماء الملفات اللي اتحفظت. أي فشل بيطلع برسالة عربي فيها السبب الحقيقي. */
    fun save(ctx: Context, pages: List<Bitmap>, stamp: String, id: String): List<String> {
        if (pages.isEmpty()) throw IllegalStateException("مفيش ورق اترسم")
        val saved = mutableListOf<String>()
        // اللي اتحفظ فعلاً: لو ورقة وقعت في النص، اللي قبلها بيتشال — روشتة ناقصة
        // في المعرض أسوأ من رسالة خطأ، لأن الدكتور يفتكرها كاملة ويبعتها.
        val written = mutableListOf<android.net.Uri>()
        val writtenFiles = mutableListOf<File>()
        try {
        pages.forEachIndexed { i, bmp ->
            val name = fileName(stamp, id, i, pages.size)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, name)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/My clinic")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = ctx.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("المعرض رفض يستقبل الصورة")
                resolver.openOutputStream(uri).use { out ->
                    if (out == null || !bmp.compress(Bitmap.CompressFormat.JPEG, 93, out)) {
                        throw IllegalStateException("الكتابة في المعرض وقفت قبل ما تخلص")
                    }
                }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                written.add(uri)
            } else {
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "My clinic"
                )
                if (!dir.exists() && !dir.mkdirs()) {
                    throw IllegalStateException("مش قادر أعمل فولدر «My clinic» في المعرض")
                }
                val file = File(dir, name)
                FileOutputStream(file).use { out ->
                    if (!bmp.compress(Bitmap.CompressFormat.JPEG, 93, out)) {
                        throw IllegalStateException("الكتابة في الملف وقفت قبل ما تخلص")
                    }
                }
                writtenFiles.add(file)
            }
            saved.add(name)
        }
        } catch (e: Exception) {
            // تنضيف: مفيش روشتة نص نص في المعرض
            written.forEach { runCatching { ctx.contentResolver.delete(it, null, null) } }
            writtenFiles.forEach { runCatching { it.delete() } }
            throw e
        }
        return saved
    }
}
