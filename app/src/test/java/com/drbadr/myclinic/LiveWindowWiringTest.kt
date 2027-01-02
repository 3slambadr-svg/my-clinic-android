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
     * `pauseLive` لازم تنادي `stopLive` (اللي بيعمل `remove()` على كل تسجيل)، و`attachLive`
     * لازم ترفض تفتح وهي موقوفة — وإلا الشاشة تفضل بتقرا وهي في جيب الدكتور.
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
        // والشاشة: ON_STOP بيقفل، والرجوع بيفتح
        val app = flat(source("src/main/java/com/drbadr/myclinic/ui/App.kt"))
        assertTrue("App.kt لازم تقفل المستمعين في ON_STOP", app.contains("(state.repo as? FirestoreRepo)?.pauseLive()"))
        assertTrue("App.kt لازم تفتحهم عند الرجوع", app.contains("r.resumeLive()"))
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
     * **المستمعين على الشاشة الظاهرة بس.**
     *
     * العيب اللي بيمنعه الفحص: الحساب بيفتح مستمع على كل نافذة أول ما التطبيق يفتح،
     * ويفضلوا كلهم شغالين على كل شاشة — قراءات وقاعدة شغالة على حاجة الدكتور مش
     * شايفها. اللي لازم يفضل موجود في المستودع: خريطة الشاشات، ودالة بتغيّر الشاشة
     * وتعيد الضبط، والمقارنة اللي بتقفل اللي مش عليها.
     */
    @Test
    fun theListenersFollowTheVisibleScreen() {
        val src = source()
        val repo = flat(src)
        assertTrue("لازم تكون فيه خريطة نوافذ لكل شاشة", repo.contains("internal val SCREEN_COLLS"))
        assertTrue("ولازم تكون فيه دالة بتقول للمستودع إيه الشاشة الظاهرة", repo.contains("fun setScreen(id: String)"))
        val setScreen = flat(bodyOf(src, "fun setScreen(id: String) {"))
        assertTrue("setScreen لازم تحفظ الشاشة", setScreen.contains("screenId = id"))
        assertTrue("ولازم تعيد ضبط المستمعين", setScreen.contains("attachLive()"))
        // الشاشة اللي مالهاش خريطة بتاخد كل النوافذ — الغلط في الاتجاه الآمن.
        val wanted = flat(bodyOf(src, "private fun wantedWindows(): List<LiveWindow> {"))
        assertTrue("شاشة مش في الخريطة = كل النوافذ", wanted.contains("val id = screenId ?: return all"))
        assertTrue("والشاشة اللي مالهاش نوافذ مابتفتحش حاجة", wanted.contains("mapped + reads"))
        assertTrue("وقراية الشاشة بتتضاف لنوافذها", wanted.contains("screenReads.toSet()"))
        // والمستمع اللي مش على الشاشة بيتشال فعلاً (مش بس بيتساب).
        val attach = flat(bodyOf(src, "private fun attachLive() {"))
        assertTrue("attachLive لازم تقفل اللي مش على الشاشة الظاهرة",
            attach.contains("liveRegs.keys.filter { it !in names }"))
        assertTrue("والقفل لازم ينادي remove()", attach.contains("reg.remove()"))
        assertTrue("والتطبيق في الخلفية ممنوع يفتح", attach.contains("if (livePaused) return"))
    }

    /**
     * الشاشة نفسها هي اللي بتقول للمستودع إيه اللي عليها — من غير ما كل شاشة
     * تفتكر تنادي.
     */
    @Test
    fun everyRouteChangeTellsTheRepository() {
        val app = flat(source("src/main/java/com/drbadr/myclinic/ui/App.kt"))
        assertTrue(
            "`route` لازم يعرّف المستودع بالشاشة الجديدة في الـsetter",
            app.contains("(repoState as? FirestoreRepo)?.setScreen(value.id)")
        )
        assertTrue(
            "والمستودع الجديد بياخد الشاشة الحالية قبل ما يفتح أي مستمع",
            app.contains("r.setScreen(route.id)")
        )
    }

    /**
     * أسماء الخريطة لازم تكون مجموعات ليها نوافذ فعلًا.
     *
     * `stores` و`storePays` بيتقروا مع الفتح ومالهمش مستمع — اسم منهم في الخريطة
     * كان هيبقى سطر مالوش أي أثر، والشاشة تفضل على صورة قديمة والسبب مش باين.
     */
    @Test
    fun everyScreenEntryIsARealWindow() {
        val repo = source()
        val from = repo.indexOf("internal val LIVE_WINDOWS")
        assertTrue("مش لاقي LIVE_WINDOWS", from >= 0)
        val to = repo.indexOf("\n)", from)
        assertTrue("LIVE_WINDOWS مابيقفلش", to > from)
        val windows = Regex("LiveWindow\\(\\s*\"([a-zA-Z]+)\"")
            .findAll(repo.substring(from, to))
            .map { it.groupValues[1] }
            .toSet()
        assertTrue("مش لاقي نوافذ في LIVE_WINDOWS", windows.size >= 5)
        val mapFrom = repo.indexOf("internal val SCREEN_COLLS")
        assertTrue("مش لاقي SCREEN_COLLS", mapFrom >= 0)
        val mapTo = repo.indexOf("\n)", mapFrom)
        assertTrue("SCREEN_COLLS مابيقفلش", mapTo > mapFrom)
        val map = repo.substring(mapFrom, mapTo)
        // مفاتيح الخريطة أسماء شاشات؛ اللي بيتحقق منه هو القيم — أسماء المجموعات.
        val used = Regex("setOf\\(([^)]*)\\)")
            .findAll(map)
            .flatMap { m -> Regex("\"([a-zA-Z]+)\"").findAll(m.groupValues[1]).map { it.groupValues[1] } }
            .filter { it !in windows }
            .toSet()
        assertTrue("أسماء في SCREEN_COLLS مالهاش نافذة: $used", used.isEmpty())
    }

    /**
     * القراية نفسها بتفتح النافذة — عشان الخريطة تبقى تسريع مش شرط صحة.
     *
     * الشاشة اللي بتقرا مجموعة مش مكتوبة في خريطتها (شارة الدرج، بحث المرضى)
     * ممنوع تفضل على صفوف قديمة لأن حد نسي يضيف سطر في الجدول.
     */
    @Test
    fun aReadOpensTheWindowToo() {
        val src = source()
        assertTrue("لازم تكون فيه noteRead", flat(src).contains("private fun noteRead(collection: String)"))
        val note = flat(bodyOf(src, "private fun noteRead(collection: String) {"))
        assertTrue("noteRead بتحفظ القراية", note.contains("screenReads.add(collection)"))
        assertTrue("وبتفتح المستمع", note.contains("attachLive()"))
        for (c in listOf("patients", "bookings", "payments", "visits", "expenses", "supplies", "prescriptions")) {
            assertTrue("قارئ $c لازم يقول للمستودع إنه قرا",
                flat(src).contains("noteRead(\"$c\")"))
        }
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
