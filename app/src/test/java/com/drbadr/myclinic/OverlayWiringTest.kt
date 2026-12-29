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

    private fun source(rel: String = "src/main/java/com/drbadr/myclinic/core/FirestoreRepo.kt"): String {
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

    /**
     * الفحص ده كان بيثبّت السطر بالحرف:
     * `if (failed != null) PENDING_COLLECTIONS.forEach { overlayPending(it) }`.
     *
     * وده كان بيخلي أي توسيع للشرط يفشل وهو صح: الشرط بقى
     * `failed != null || fromCacheOnly`، لأن قراية كلها من الكاش المحلي ممكن تكون
     * ناقصة من غير ما ترمي استثناء — والحالة دي بالظبط اللي كانت بتعرض عيادة فاضية.
     * الفحص اللي بيثبّت نص مش بيثبّت نية؛ بيثبّت تهجئة.
     *
     * فاللي بيتقاس دلوقتي هو النية: النداء موجود، والشرط اللي قبله لسه بيسأل عن
     * `failed` — يعني فشل التحميل لسه بيعرض الطابور. لو حد شال شرط الفشل، بيسقط.
     */
    @Test
    fun aFailedLoadRunsTheOverlayForEveryPendingCollection() {
        // ٢٩/١٢: الفتحة بقت **كاش أولًا** — `loadAll` بتقرا من الجهاز وتنادي
        // `onDone` من غير ما تستنى شبكة، فالنداء بقى غير مشروط فيها (وده المطلوب:
        // الشاشة تعرض شغل الطابور وهي لسه ماعندهاش سحابة). الشرط اللي بيسأل عن
        // الفشل عاش في `loadFromServer`، فالفحص بيتأكد من الاتنين: النداء موجود في
        // المسارين، وفشل السحابة لسه بيعرض الطابور. مش اتوسّع ولا اتشال.
        val call = "PENDING_COLLECTIONS.forEach { overlayPending(it) }"
        val loadAll = flat(bodyOf(source(), "fun loadAll(onDone:"))
        assertTrue(
            "الفتحة الكاش-أولًا لازم تعرض اللي في الطابور من غير ما تستنى السحابة: $call",
            loadAll.contains(call)
        )
        val server = flat(bodyOf(source(), "private fun loadFromServer("))
        val at = server.indexOf(call)
        assertTrue("فشل السحابة لازم يعرض اللي في الطابور: $call", at >= 0)
        val guard = server.substring(maxOf(0, at - 200), at)
        assertTrue(
            "النداء بقى مش محكوم بفشل التحميل — الشرط اللي قبله مافيهوش `failed`: …$guard",
            guard.contains("failed != null")
        )
    }

    /**
     * الشاشة المفتوحة بتتحدّث من جهاز تاني: المستودع بيفتح مستمع، والـ AppState بيربطه
     * بإعادة الرسم. لو السطر ده اتشال، المرآة تفضل على صورة الدخول والشاشة ماتتحركش —
     * وهي بالظبط الحاجة اللي `LiveRefreshTest` بيقيسها على السيرفر.
     */
    @Test
    fun theOpenScreenIsToldWhenTheCloudChanges() {
        val repo = flat(source())
        assertTrue("loadAll لازم تفتح المستمع بعد تحميل ناجح", repo.contains("if (failed == null) attachLive()"))
        assertTrue("reset لازم يقفل المستمع", repo.contains("stopLive()"))
        val app = flat(source("src/main/java/com/drbadr/myclinic/ui/App.kt"))
        // السطر اتكتب تاني في `324f854` (الـsetter بقى يفتح المستمعين كمان)، فالتثبيت
        // على الشكل القديم كان هيقع على سلوك موجود. اللي بيتأكد هنا: الربط بإعادة الرسم،
        // وفتح المستمعين معاه — الاتنين في نفس الـsetter.
        assertTrue(
            "AppState لازم يربط onLiveChange بإعادة الرسم",
            app.contains("r.onLiveChange = { bumpRevision() }")
        )
        assertTrue(
            "ويفتح المستمعين بعد الربط (مستودع اتحمّل قبل ما AppState يتولّد)",
            app.contains("r.resumeLive()")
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
