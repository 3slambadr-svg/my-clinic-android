package com.drbadr.myclinic

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * الفحص الستاتيكي لحالة السطر: منين `writeState` بتاخد رأيها؟
 *
 * الحالة اللي بتكلف فلوس: دفعة اتسجلت من غير نت. Firestore بيمسك الكتابة في طابوره
 * هو (مفيش استثناء، فطابور التطبيق بيفضل فاضي)، والتطبيق بيتقفل. بعد الفتح الذاكرة
 * فاضية والطابور فاضي، فـ `writeState` كانت بترجع ACKED — السطر يقول «اتحفظ»
 * لكتابة السحابة نفسها بتقول إنها لسه ما وصلتهاش.
 *
 * زي [OverlayWiringTest]: بيقرا الملف المصدري، من غير أندرويد ومن غير شبكة. بيفشل لو
 * النداء اتشال أو لو رجع `?: ACKED` تاني — مش لو الملف اتعمله reformat.
 */
class PendingLabelWiringTest {

    private fun source(): String {
        val rel = "src/main/java/com/drbadr/myclinic/core/FirestoreRepo.kt"
        val candidates = listOf(rel, "app/$rel")
        for (c in candidates) {
            val f = File(c)
            if (f.isFile) return f.readText()
        }
        fail("مش لاقي $rel من ${File(".").absolutePath}")
        error("unreachable")
    }

    private fun bodyOf(src: String, signature: String): String {
        val start = src.indexOf(signature)
        assertTrue("مفيش دالة بالشكل ده: $signature", start >= 0)
        val open = src.indexOf('{', start)
        assertTrue("مفيش جسم للدالة: $signature", open >= 0)
        var depth = 0
        for (i in open until src.length) {
            when (src[i]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return src.substring(open, i + 1)
                }
            }
        }
        fail("جسم الدالة مابيقفلش: $signature")
        error("unreachable")
    }

    private fun flat(s: String): String = s.replace(Regex("\\s+"), " ").trim()

    @Test
    fun fillRecordsWhatTheCloudSaysAboutEachDocument() {
        val fill = flat(bodyOf(source(), "private fun fill(name: String, docs: List<DocumentSnapshot>)"))
        assertTrue(
            "fill() لازم تسجّل SnapshotMetadata.hasPendingWrites لكل مستند — من غيرها مفيش مصدر للحالة بعد إعادة التشغيل",
            fill.contains("metadata.hasPendingWrites()")
        )
        assertTrue("والتسجيل ده لازم يبقى قبل fillFromCloud", fill.indexOf("hasPendingWrites()") < fill.indexOf("fillFromCloud("))
    }

    @Test
    fun writeStateNeverCallsAnUnknownRowSaved() {
        val ws = flat(bodyOf(source(), "override fun writeState(collection: String, id: String): WriteState"))
        assertFalse(
            "ممنوع ترجع ACKED كحالة افتراضية: اللي مش عارفه يتقال عليه مستني، مش اتحفظ",
            ws.contains("?: WriteState.ACKED")
        )
        assertTrue("الطابور أولاً", ws.contains("Outbox.pendingIds"))
        assertTrue("وبعدين رأي السحابة", ws.contains("cloudPending["))
        assertTrue(
            "واللي مالوش حالة خالص يرجع QUEUED",
            ws.trimEnd().endsWith("return WriteState.QUEUED }")
        )
    }
}
