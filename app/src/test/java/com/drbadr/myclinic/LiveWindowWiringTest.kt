package com.drbadr.myclinic

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * سلكة التحديث اللحظي — من غير جهاز ومن غير سحابة.
 *
 * [offline-harness] بيقيس السلوك (حجز ممسوح بيختفي، دفعة في الطابور مابتهربش، مستمعين
 * بيتشالوا في الخلفية)، و`LiveRefreshTest` بيقيسه على سيرفر حقيقي لما يكون فيه محاكي.
 * اللي مابيقيسه حد فيهم: إن **الشاشة** فعلاً بتنادي اللي بيقفل المستمعين ويفتحهم، وإن
 * المستمعين اللي بيتفتحوا **نوافذ** مش مجموعات كاملة.
 *
 * الاتنين دول هما اللي بيرجعوا الحكاية من الأول لو حد لمسهم: مستمع على مجموعة كاملة =
 * لحد ٢٢٠٠٠ قراءة في الفتحة الواحدة (السقف المجاني ٥٠٠٠٠ في اليوم)، ومستمع مابيتقفلش
 * في الخلفية = قراءات وهو في جيب الدكتور. الاتنين مش أخطاء شكل، دول نفس اللي وقع
 * التطبيق القديم.
 *
 * فحص ستاتيكي على الملف نفسه — مش على التنسيق: المسافات بتتطبّع قبل المقارنة.
 */
class LiveWindowWiringTest {

    private fun source(rel: String = "src/main/java/com/drbadr/myclinic/core/FirestoreRepo.kt"): String {
        val candidates = listOf(rel, "app/$rel")
        for (c in candidates) {
            val f = File(c)
            if (f.isFile) return f.readText()
        }
        fail("مش لاقي $rel من ${File(".").absolutePath}")
        error("unreachable")
    }

    /** نص الدالة من أول قوسها لآخر قوس بيقفلها — البحث يبقى جوه الدالة مش في الملف. */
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

    /**
     * المستمع بيتفتح على نافذة، مش على المجموعة.
     *
     * لو حد رجّع `clinic.collection(name).limit(2000)` هنا، الفحص بيسقط — وده المقصود:
     * السطر ده بالظبط هو اللي بيقرا تاريخ العيادة كله مع كل فتحة.
     */
    @Test
    fun theListenersAreBoundedWindows() {
        val repo = flat(source())
        // النافذة بتبدأ من «النهاردة − N» أو من أول الشهر (`fromMonthStart`) — الاتنين
        // نوافذ، والمهم إن فيه N ومفيش مجموعة كاملة. النافذة الشهرية هي نطاق الفتح
        // العادي نفسه (`openStart`)، فاللي بيتقرا واللي بيتحدّث نفس الحاجة.
        assertTrue(
            "الحجوزات لازم يكون لها نافذة أيام — مش المجموعة كاملة: LiveWindow(\"bookings\", \"date\", N)",
            Regex("LiveWindow\\(\"bookings\", \"date\", \\d+(, fromMonthStart = true)?\\)").containsMatchIn(repo)
        )
        assertTrue(
            "الدفعات كمان: LiveWindow(\"payments\", \"date\", N)",
            Regex("LiveWindow\\(\"payments\", \"date\", \\d+\\)").containsMatchIn(repo)
        )
        val query = flat(bodyOf(source(), "private fun liveQuery(w: LiveWindow): Query {"))
        assertTrue(
            "الاستعلام نفسه لازم يفلتر على النافذة (whereGreaterThanOrEqualTo)، مش limit وبس",
            query.contains("whereGreaterThanOrEqualTo(")
        )
        // وبداية النافذة من نفس دالة الفتح: نافذة أوسع بتقرا تاريخ مش محمّل في كل
        // لقطة، وأضيق بتسيب صفوف محمّلة من غير تحديث.
        // `windowStart` جسمها تعبير مش بلوك، فبنقيس الملف كله بعد التطبيع.
        assertTrue(
            "بداية النافذة لازم تيجي من openStart زي قراية الفتح",
            repo.contains("if (w.fromMonthStart) openStart(w.name)")
        )
    }

    /**
     * اللقطة بتحط اللي في السحابة **وبتشيل** اللي مابقاش فيها، واللي في الطابور فوقها.
     *
     * الشيل هو نص التحديث اللحظي: أول لقطة بعد الرجوع من الخلفية مابتجيبش حدث حذف —
     * بتحط الحاضر بس. من غيره الحجز الممسوح يفضل على الشاشة ويتكتب تاني بضغطة.
     */
    @Test
    fun aSnapshotPrunesTheWindowAndKeepsTheQueueOnTop() {
        val body = flat(bodyOf(source(), "private fun applyLiveWindow("))
        val prune = body.indexOf("pruneWindow(")
        val overlay = body.indexOf("overlayPending(")
        assertTrue("اللقطة لازم تنادي pruneWindow", prune >= 0)
        assertTrue("اللقطة لازم تنادي overlayPending — اللي في الطابور فوق السحابة", overlay >= 0)
        assertTrue("السحابة الأول وبعدها الطابور", prune < overlay)
        assertTrue(
            "الشيل ممنوع يشتغل على لقطة من الكاش المحلي — ممكن تكون ناقصة فيختفي صف حقيقي",
            body.contains("isFromCache")
        )
    }

    /**
     * الخلفية بتقفل المستمعين فعلاً، والمقدمة بتفتحهم.
     *
     * **تعديل اختبار مقصود (٢ يناير ٢٠٢٧، مع دمج push/الدلتا):** الآلية اتغيّرت من
     * إغلاق بالإيد في `ON_STOP` (`pauseLive`) إلى ربط المستمع بدورة حياة الشاشة:
     * `ClinicLive.windows(...)` + `repeatOnLifecycle(STARTED)`، والـ`awaitClose`
     * هو اللي بيقفل. **الشرط زي ما هو** — صفر مستمعين والتطبيق في الخلفية — واللي
     * اتغيّر هو الطريقة اللي بتعمل كده. عشان كده الاختبار بقى يتحقق من الربط
     * بالـlifecycle بدل ما يدوّر على نداء اتمسح.
     */
    @Test
    fun theBackgroundClosesTheListenersAndTheReturnOpensThem() {
        val src = source()
        val pause = flat(bodyOf(src, "fun pauseLive() {"))
        assertTrue("pauseLive لازم تنادي stopLive()", pause.contains("stopLive()"))
        assertTrue("pauseLive لازم تعلّم الحالة", pause.contains("livePaused = true"))
        val attach = flat(bodyOf(src, "private fun attachLive() {"))
        assertTrue("attachLive ممنوع تفتح والتطبيق في الخلفية", attach.contains("if (livePaused) return"))
        val resume = flat(bodyOf(src, "fun resumeLive() {"))
        assertTrue("resumeLive لازم تفتح المستمعين من جديد", resume.contains("attachLive()"))
        // والشاشة: المستمع مربوط بدورة الحياة، فالخلفية بتقفله والرجوع بيفتحه
        val app = flat(source("src/main/java/com/drbadr/myclinic/ui/App.kt"))
        assertTrue("App.kt لازم تجمع ClinicLive.windows — مصدر المستمع الوحيد",
                   app.contains("ClinicLive.windows("))
        assertTrue("App.kt لازم تجمعه جوه repeatOnLifecycle(STARTED) — ده اللي بيقفله في الخلفية",
                   app.contains("repeatOnLifecycle(Lifecycle.State.STARTED)"))
        assertTrue("App.kt لازم تفتح المستمعين عند الرجوع (القراية الكاملة استثناء)",
                   app.contains("r.resumeLive()"))
    }

    /**
     * القراية الكاملة بقت استثناء (كل ٦ ساعات، ولما المستمعين مايفتحوش) — مش على كل رجوع.
     *
     * السطر ده هو الفرق بين يوم عيادة جوّه السقف المجاني ويوم بيضربه: القراية الكاملة
     * بتقرا كل مجموعة لحد ٢٠٠٠ مستند، والرجوع للتطبيق عشرين مرة في اليوم كان معناه
     * عشرات الآلاف من القراءات الزيادة.
     */
    @Test
    fun theFullReadIsTheExceptionNotEveryReturn() {
        val app = flat(source("src/main/java/com/drbadr/myclinic/ui/App.kt"))
        assertTrue("لازم يكون فيه فاصل ٦ ساعات للقراية الكاملة", app.contains("6 * 60 * 60 * 1000L"))
        assertTrue(
            "ولازم يكون فيه بديل لما المستمعين مايفتحوش (!liveAttached) — من غير مستمع مفيش حاجة بتحدّث الشاشة",
            app.contains("!r.liveAttached()")
        )
        assertFalse(
            "الفاصل القديم (دقيقتين على كل رجوع) ممنوع يرجع مكان القراية الكاملة",
            Regex("now - lastFullReadAt\\.get\\(\\) >= 120_000L").containsMatchIn(app)
        )
    }

    /**
     * الحجز الممسوح مايتكتبش تاني — السلكة، مش السلوك.
     *
     * السلوك مقيس في الهارنس (CROSS W5: `booking.deleted_on_web.stays_deleted`) وعلى
     * السيرفر (`LiveRefreshTest.aTapOnABookingDeletedOnAnotherClientDoesNotPutItBack`).
     * اللي بيتقاس هنا: إن تغيير الحالة بيمشي على `patchExisting` (اللي بيستخدم `update()`
     * وبيعامل `NOT_FOUND` كـ«اتشال من الشاشة»)، مش على `set(merge)` اللي بيكتب سجل فاضي.
     */
    @Test
    fun aStatusChangeNeverRecreatesADeletedBooking() {
        val body = flat(bodyOf(source(), "override fun setBookingStatus("))
        assertTrue("تغيير حالة الحجز لازم يمشي على patchExisting", body.contains("patchExisting(\"bookings\""))
        val patch = flat(bodyOf(source(), "private fun patchExisting("))
        assertTrue("patchExisting بيكتب بـ update()", patch.contains(".update(clean)"))
        assertTrue("و`NOT_FOUND` معناها الحجز اتشال — بيتشال من الشاشة", patch.contains("NOT_FOUND"))
        assertTrue("وبيتقال للدكتور", patch.contains("lastError ="))
    }
}
