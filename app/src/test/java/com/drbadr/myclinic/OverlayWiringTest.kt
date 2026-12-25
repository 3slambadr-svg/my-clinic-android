package com.drbadr.myclinic

import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * السلكة، مش السلوك: الشاشة بتمشي على الطابور فعلاً؟
 *
 * [OfflineOverlayTest] بيثبت إن الطابور بيتحول لصفوف صح. مابيثبتش إن `fill()` بتنادي
 * التحويل ده — لو حد شال السطر من `fill()`، التلاتة يفضلوا خضر والدفعة تختفي من
 * الشاشة تاني بعد أسبوعين. والفحص الوحيد للسلكة كان بره الريبو، في هارنس حد تاني.
 *
 * فحص ستاتيكي: بيقرا الملف المصدري نفسه، من غير أندرويد ومن غير شبكة ومن غير reflection.
 * بيفشل لو النداء اتشال — مش لو الملف اتعمله reformat، عشان المسافات بتتطبّع قبل المقارنة.
 */
class OverlayWiringTest {

    private fun source(): String {
        val rel = "src/main/java/com/drbadr/myclinic/core/FirestoreRepo.kt"
        val candidates = listOf(rel, "app/$rel")
        for (c in candidates) {
            val f = File(c)
            if (f.isFile) return f.readText()
        }
        // مفيش ملف = مفيش فحص. فحص مالوش موضوع ممنوع يعدّي.
        fail("مش لاقي $rel من ${File(".").absolutePath}")
        error("unreachable")
    }

    /** نص الدالة من أول قوسها لآخر قوس بيقفلها — عشان البحث يبقى جوه الدالة مش في الملف. */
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

    /** مسافات ونهايات سطور متساوية — الفحص عن السلكة، مش عن التنسيق. */
    private fun flat(s: String): String = s.replace(Regex("\\s+"), " ").trim()

    @Test
    fun fillRunsTheOverlayAfterTheCloudRows() {
        val fill = flat(bodyOf(source(), "private fun fill(name: String, docs: List<DocumentSnapshot>)"))
        val cloud = fill.indexOf("fillFromCloud(")
        val overlay = fill.indexOf("overlayPending(")
        assertTrue("fill() لازم تنادي fillFromCloud", cloud >= 0)
        assertTrue("fill() لازم تنادي overlayPending — من غيرها الشاشة بتمشي على السحابة بس", overlay >= 0)
        assertTrue("السحابة الأول وبعدها الطابور", cloud < overlay)
    }

    @Test
    fun aFailedLoadRunsTheOverlayForEveryPendingCollection() {
        val loadAll = flat(bodyOf(source(), "fun loadAll(onDone:"))
        assertTrue(
            "loadAll لازم تعرض اللي في الطابور لما التحميل يفشل: " +
                "if (failed != null) PENDING_COLLECTIONS.forEach { overlayPending(it) }",
            loadAll.contains("if (failed != null) PENDING_COLLECTIONS.forEach { overlayPending(it) }")
        )
    }

    @Test
    fun loadStoresRunsTheSamePath() {
        // الاستورات ودفعاتها بتتقري لوحدها، فالسلكة ليها بتتأكد لوحدها كمان.
        val stores = flat(bodyOf(source(), "override fun loadStores(onDone: (Boolean) -> Unit)"))
        assertTrue("loadStores لازم تنادي fill(\"stores\"", stores.contains("fill(\"stores\""))
        assertTrue("loadStores لازم تنادي fill(\"storePays\"", stores.contains("fill(\"storePays\""))
        assertTrue("فشل قراءة الاستورات بيعرض اللي في الطابور", stores.contains("overlayPending(\"stores\")"))
        assertTrue("فشل قراءة دفعات الاستورات بيعرض اللي في الطابور", stores.contains("overlayPending(\"storePays\")"))
    }
}
