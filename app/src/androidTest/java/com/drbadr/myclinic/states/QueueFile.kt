package com.drbadr.myclinic.states

import androidx.test.platform.app.InstrumentationRegistry
import java.io.File

/**
 * الطابور على **القرص**، مش في الذاكرة.
 *
 * `Outbox.pendingIds` بتقرا من `SharedPreferences`، و`commit()` اللي بيفشل بيسيب القيمة
 * في الذاكرة: يعني بعد فشل كتابة، `pendingIds` بتقول «فيه» والملف فاضي. القياس الحقيقي
 * هو نص الملف نفسه — ده اللي بيفضل بعد ما التليفون يقفل أو النظام يقتل التطبيق.
 *
 * اسم الملف من `Outbox.kt` (`PREFS = "outbox"`, `KEY = "queue"`).
 */
object QueueFile {

    fun file(): File = File(
        InstrumentationRegistry.getInstrumentation().targetContext.applicationInfo.dataDir,
        "shared_prefs/outbox.xml"
    )

    /**
     * نص الملف زي ما هو على القرص، أو "" لو مش موجود — **بعد فك ترميز الـXML**.
     *
     * الملف بتاع `SharedPreferences` ملف XML، فعلامات التنصيص جوّاه بتتكتب `&quot;`.
     * البحث عن `"collection":"payments"` في النص الخام عمره ما بيلاقي حاجة، وكان ده
     * اللي خلّى الاختبار يقول «مش على القرص» والدفعة على القرص.
     */
    fun text(): String = runCatching {
        file().readText().replace("&quot;", "\"").replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">")
    }.getOrDefault("")

    /** فيه بند للمجموعة دي على القرص؟ */
    fun has(collection: String): Boolean = text().contains("\"collection\":\"" + collection + "\"")

    /** عدد بنود المجموعة دي على القرص. */
    fun count(collection: String): Int {
        val t = text()
        val needle = "\"collection\":\"" + collection + "\""
        var n = 0
        var i = t.indexOf(needle)
        while (i >= 0) {
            n++
            i = t.indexOf(needle, i + needle.length)
        }
        return n
    }
}
