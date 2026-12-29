package com.drbadr.myclinic

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.printToString
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.*
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.patients.PatientFileScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream
import java.time.Instant

/**
 * شاشة الدفعة المتعارضة **على الجهاز**: اللي بيتقاس هو اللي على الشاشة واللي في المستودع،
 * مش إن الكومبوزابل اتنادى.
 *
 * السؤال اللي الملف ده بيجاوبه: الربط في `PatientScreen.kt` (الحوار جوّه ملف المريض) —
 * هو بيظهر فعلًا؟ على المريض صاحبه بس؟ والتلات أزرار بيعملوا إيه في المستودع؟
 *
 * **إزاي التعارض بيحصل أصلًا** (وده اللي الزرع هنا بيقلّده، مش بيخترعه):
 *   1. الجهاز ده بيسجّل دفعة (٣٠٠) على مستند `pay1`، والبند بيدخل الطابور.
 *   2. الطابور بيروح يكتب، ويلاقي نفس المستند في السحابة بمبلغ تاني (٢٠٠) كتبه جهاز تاني.
 *   3. `Outbox.flushPayment` مابيمسحش المستند: بيكتب مستند تعارض جنبه ويرجّع `CONFLICT`
 *      (`Outbox.kt:620`).
 *   4. الطابور بينادي `PaymentConflicts.add` بالسجل ده (`Outbox.kt:765`) — والمستودع المحلي
 *      بيفضل شايل **مبلغ الجهاز ده** (٣٠٠) لحد ما الدكتور يقرر.
 *
 * فالزرع هو الخطوة ٤ بالحرف: مستودع فيه `pay1` بـ٣٠٠، وسجل تعارض (A=٢٠٠ من «منى (مساعد)»،
 * B=٣٠٠ من «د. محمود») على نفس المريض. اللي بعده كله كود التطبيق الحقيقي.
 *
 * الصور بتتكتب في `files/layout-evidence/layout-shots` — نفس المجلد اللي `gate/device-lane.sh`
 * بيسحبه من الجهاز، فاللقطة بتبقى في الأرتيفاكت مش على الجهاز بس.
 */
@RunWith(AndroidJUnit4::class)
class ConflictScreenDeviceTest {

    @get:Rule
    val rule = createComposeRule()

    private val ctx get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val failures = mutableListOf<String>()

    // ---------------------------------------------------------------- evidence

    private fun evidenceDir(): File = File(ctx.filesDir, "layout-evidence")

    private fun log(line: String) {
        android.util.Log.i("conflict-test", line)
        runCatching {
            val f = File(evidenceDir(), "layout-report.log")
            f.parentFile?.mkdirs()
            f.appendText(line + "\n")
        }
    }

    /** حكم واحد: بيتكتب في اللوج بالحرف، والفشل بيتجمع لحد آخر التست. */
    private fun check(what: String, ok: Boolean, detail: String) {
        if (ok) {
            log("CONFLICTCHECK PASS $what — $detail")
        } else {
            failures += "$what — $detail"
            log("CONFLICTCHECK FAIL $what — $detail")
        }
    }

    private fun shot(name: String): String? = try {
        runCatching { rule.waitForIdle() }
        // أثر اللمسة (ripple) بيفضل شغال ~300ms بعد الضغطة.
        Thread.sleep(400)
        val bmp: Bitmap? = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        if (bmp == null) {
            failures += "shot $name: takeScreenshot returned null"
            log("CONFLICTCHECK FAIL shot $name — takeScreenshot returned null")
            null
        } else {
            val dir = File(evidenceDir(), "layout-shots")
            dir.mkdirs()
            val f = File(dir, name + ".png")
            FileOutputStream(f).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            log("CONFLICTCHECK SHOT $name ${f.absolutePath} ${bmp.width}x${bmp.height}")
            f.absolutePath
        }
    } catch (t: Throwable) {
        failures += "shot $name: ${t.message}"
        log("CONFLICTCHECK FAIL shot $name — ${t.message}")
        null
    }

    /** كل النصوص اللي على الشاشة، من كل الجذور — الحوار نافذة لوحده، فالمجموع لازم يشمله. */
    private fun screenTexts(): List<String> = runCatching {
        rule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.Text),
            useUnmergedTree = true
        ).fetchSemanticsNodes().mapNotNull { n ->
            n.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }
        }.filter { it.isNotBlank() }
    }.getOrDefault(emptyList())

    private fun dump(what: String) {
        log("CONFLICTCHECK DUMP $what | text=" + screenTexts().joinToString(" | ").take(1500))
        val tree = runCatching { rule.onRoot(useUnmergedTree = true).printToString(maxDepth = 6) }
            .getOrDefault("")
        log("CONFLICTCHECK TREE $what | " + tree.replace("\n", " / ").take(2500))
    }

    private fun questionIsUp(): Boolean =
        rule.onAllNodesWithTag("conflict.both", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /**
     * الزرار اللي بره الشاشة زرار مش موجود: الشاشة بتتقاس بالبكسل، والحدود من الشجرة.
     *
     * قبل كده الفحص كان بيقول «الأزرار موجودة» وده صح — الحوار بيولّدها كلها — وفريم
     * فونت ٢.٠ كان بيوري «بعدين» مش على الشاشة خالص. الوجود في الشجرة مش وجود على الشاشة،
     * والفرق ده بالظبط اللي ضيّع الزرار.
     */
    /** مكان زرار: داخل الشاشة، وبيتلمس، وهل احتاج سحبة. */
    private data class ControlBox(val inside: Boolean, val neededScroll: Boolean, val clickable: Boolean, val box: String)

    /**
     * كل زرار: مكانه بالبكسل، وهل وصل بعد سحبة واحدة.
     *
     * قبل كده الفحص كان بيقول «الأزرار موجودة» وده صح — الحوار بيولّدها كلها — وفريم
     * فونت ٢.٠ كان بيوري «بعدين» مش على الشاشة خالص. الوجود في الشجرة مش وجود على الشاشة.
     */
    private fun measureControls(): Map<String, ControlBox> {
        val dm = ctx.resources.displayMetrics
        fun read(tag: String): ControlBox {
            val nodes = rule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
            if (nodes.isEmpty()) return ControlBox(false, false, false, "MISSING")
            val n = nodes.first()
            val b = n.boundsInRoot
            val inside = b.top >= 0f && b.left >= 0f &&
                b.bottom <= dm.heightPixels.toFloat() && b.right <= dm.widthPixels.toFloat() &&
                b.width > 0f && b.height > 0f
            val clickable = n.config.contains(androidx.compose.ui.semantics.SemanticsActions.OnClick)
            return ControlBox(
                inside, false, clickable,
                b.left.toInt().toString() + "," + b.top.toInt() + ".." + b.right.toInt() + "," + b.bottom.toInt()
            )
        }
        val out = mutableMapOf<String, ControlBox>()
        listOf("conflict.both", "conflict.keepFirst", "conflict.keepSecond", "conflict.later").forEach { tag ->
            // **القياس الأول بلا أي سحبة.** ده اللي بيقول إيه اللي بيبان لحظة ما الحوار بيفتح.
            out[tag] = read(tag)
        }
        return out
    }

    /**
     * الوصول بعد سحبة واحدة، لمّا يكون فيه زرار بره الشاشة.
     *
     * الفرق بين ده وبين [measureControls] هو الفرق بين «ظاهر» و«يتوصل»: القرار بتاع
     * الدكتور لازم يبان من غير سحبة، والسحبة بتتسجل كملاحظة مش كحكم.
     */
    private fun reachAfterOneScroll(): Map<String, ControlBox> {
        val out = mutableMapOf<String, ControlBox>()
        measureControls().forEach { (tag, first) ->
            if (first.inside) {
                out[tag] = first
            } else {
                val scrolled = runCatching { rule.onNodeWithTag(tag).performScrollTo() }.isSuccess
                val after = measureControls()[tag] ?: first
                out[tag] = after.copy(neededScroll = scrolled)
                log("CONFLICTCHECK SCROLL $tag needed a scroll=$scrolled after=" + after.box + " inside=" + after.inside)
            }
        }
        return out
    }

    /** نص في الحوار: النص، نتيجة تنسيقه، وعرض الصندوق اللي اترسم فيه. */
    private data class DialogText(
        val text: String,
        val layout: androidx.compose.ui.text.TextLayoutResult?,
        /** مكان النص على الشاشة: نقطة البداية اللي نتيجة التنسيق بتتحسب منها. */
        val left: Float,
        /** حدود الأب: الكارت هو اللي بيقصّ، مش النص نفسه. */
        val parentLeft: Float,
        val parentRight: Float
    )

    /**
     * نصوص **الحوار وحده** مع نتيجة تنسيقها.
     *
     * من غير الحصر ده الفحص بيقرا خلفية الملف كمان: «26/12/2026» اللي في كارت الزيارة
     * ورا الحوار اتقرا تاريخ التعارض واتقال عليه «مقصوص» — إصابة كاذبة على نص مش بتاع
     * الحوار أصلاً. الحصر بيبدأ من زرار في الحوار ويطلع لجذر نافذته.
     */
    private fun dialogTexts(): List<DialogText> {
        val start = runCatching {
            rule.onAllNodesWithTag("conflict.both", useUnmergedTree = true).fetchSemanticsNodes().firstOrNull()
        }.getOrNull() ?: return emptyList()
        var root = start
        var hops = 0
        while (root.parent != null && hops < 64) {
            root = root.parent!!
            hops++
        }
        val out = mutableListOf<DialogText>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
            val t = n.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }
            if (!t.isNullOrBlank()) {
                val holder = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
                n.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult)
                    ?.action?.invoke(holder)
                val parent = n.parent?.boundsInRoot
                out += DialogText(
                    t,
                    holder.firstOrNull(),
                    n.boundsInRoot.left,
                    parent?.left ?: n.boundsInRoot.left,
                    parent?.right ?: n.boundsInRoot.right
                )
            }
            n.children.forEach { walk(it) }
        }
        walk(root)
        return out
    }

    /** هل التاريخ اتقصّ بـ«…» أو اتكسر في نص الرقم؟ `29/12/2`+`026` أو `29/12/…`. */
    private fun dateCut(): String? {
        val date = Regex("\\d{1,2}/\\d{1,2}/\\d{4}")
        dialogTexts().forEach { t ->
            val text = t.text
            val lr = t.layout
            val m = date.find(text) ?: return@forEach
            if (lr == null) return "«" + text + "» has no layout result, so nothing was measured"
            // **القصّ مش بس «…»، وبيحصل عند الأب مش عند النص.** الحوار بيقصّ
            // بـ`TextOverflow.Clip` (مفيش «…»، و`isLineEllipsized` بترجّع false)،
            // والـText بيرسم بعرضه الطبيعي فـ`didOverflowWidth` بيسكت. جولة ٢٩/١٢:
            // الفحص قال «مقصوص» على تاريخ كامل وقال «تمام» على تاريخ ناقص رقم.
            // الحكم من الهندسة: آخر رقم في التاريخ مقابل حدود الكارت اللي بيرسمه. الـText بيرسم بعرضه الطبيعي
            // (`softWrap = false`)، والكارت هو اللي بيقصّه — فمقارنة الرقم بصندوق النص
            // نفسه مابتكشفش حاجة (جولة ٢٩/١٢: الفحص عدّى على تاريخ ناقص رقم في الفريم).
            // المقارنة الصح: آخر رقم في التاريخ مقابل حدود الأب.
            val lastDigit = m.range.last
            val bb = runCatching { lr.getBoundingBox(lastDigit) }.getOrNull()
                ?: return "«" + text + "» has no box for its last digit, so nothing was measured"
            val digitRight = t.left + bb.right
            val digitLeft = t.left + bb.left
            if (digitRight > t.parentRight + 0.5f || digitLeft < t.parentLeft - 0.5f) {
                return "«" + text + "»: its last digit ends at " + digitRight.toInt() +
                    "px but its card ends at " + t.parentRight.toInt() + "px — the date is cut"
            }
            for (i in 0 until lr.lineCount) {
                if (lr.isLineEllipsized(i)) return "«" + text + "» line " + (i + 1) + " is ellipsized — the date is cut"
            }
            for (i in 0 until lr.lineCount - 1) {
                val end = lr.getLineEnd(i, visibleEnd = false)
                if (end > m.range.first && end < m.range.last + 1) {
                    return "«" + text + "» line " + (i + 1) + " ends at " + end +
                        ", inside the date " + m.value + " (" + m.range.first + ".." + (m.range.last + 1) + ")"
                }
            }
        }
        return null
    }

    /** اسم اللي سجّل كامل، مش «منى (مس…». */
    private fun nameCut(): String? {
        val wanted = listOf("منى (مساعد)", "د. محمود")
        val seen = mutableSetOf<String>()
        dialogTexts().forEach { t ->
            val text = t.text
            val lr = t.layout
            if (text !in wanted) return@forEach
            seen += text
            if (lr != null) {
                for (i in 0 until lr.lineCount) {
                    if (lr.isLineEllipsized(i)) return "«" + text + "» line " + (i + 1) + " is ellipsized"
                }
            }
        }
        val missing = wanted.filter { it !in seen }
        return if (missing.isEmpty()) null else "not in the dialog at all: " + missing.joinToString(", ")
    }

    private fun describeControls(m: Map<String, ControlBox>): String =
        m.entries.joinToString(" | ") { (tag, c) ->
            tag + " box=" + c.box + " inside=" + c.inside + " neededScroll=" + c.neededScroll + " clickable=" + c.clickable
        }

    /** ضغطة على زرار: بتوصل له بسحبة لو محتاج، وبعدين بتدوس. */
    private fun tap(tag: String) {
        val node = rule.onNodeWithTag(tag)
        runCatching { node.performScrollTo() }
        node.performClick()
        rule.waitForIdle()
    }

    private fun closeOut(what: String) {
        PaymentConflicts.clear(ctx)
        if (failures.isNotEmpty()) {
            throw AssertionError(what + "\n" + failures.joinToString("\n"))
        }
        log("CONFLICTCHECK PASS $what — every check in this test passed")
    }

    // -------------------------------------------------------------- the store

    /** الدكتور: دوره مدير، فكل الصلاحيات مفتوحة زي التطبيق الحقيقي. */
    private fun doctor(): AppState = AppState(demo = true).apply {
        identity = IdentityState.Ready("u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap(), "د. محمود")
    }

    /**
     * زرع حالة التعارض زي ما الطابور بيسيبها: المستودع شايل مبلغ الجهاز ده (٣٠٠)،
     * والسجل شايل الاتنين (السحابة ٢٠٠ / الجهاز ٣٠٠).
     */
    private fun seedConflict(patientId: String = "p1", paymentId: String = "pay1"): PaymentConflict {
        val now = System.currentTimeMillis()
        val c = PaymentConflict(
            conflictDocId = paymentId + "-conflict-" + now,
            paymentId = paymentId,
            patientId = patientId,
            patientName = "أحمد محمود",
            bookingId = "",
            visitId = "v1",
            amountA = 20_000L,
            byA = "منى (مساعد)",
            atA = now - 3_600_000L,
            amountB = 30_000L,
            byB = "د. محمود",
            atB = now,
            bookingLabel = ""
        )
        PaymentConflicts.clear(ctx)
        PaymentConflicts.add(ctx, c)
        return c
    }

    /** اللي في المستودع بعد الضغطة: عدد مستندات الدفعة، مبالغها، وإجمالي الزيارة. */
    private fun storeLine(repo: ClinicRepo, patientId: String): String {
        val m = Money(repo)
        val pays = repo.paymentsOf(patientId)
        val sb = StringBuilder("paymentDocs=").append(pays.size)
        pays.forEach { p ->
            sb.append(" [").append(p.id).append(" ").append(Money.textOf(Money.piastersOf(p.amount)))
            if (p.isVoided) sb.append(" VOIDED(").append(p.voidedBy).append(")")
            sb.append(" ").append(p.method.label).append("]")
        }
        sb.append(" paid=").append(Money.textOf(m.paid(patientId)))
        sb.append(" charges=").append(Money.textOf(m.charges(patientId)))
        sb.append(" balance=").append(Money.textOf(m.balance(patientId)))
        repo.visitsOf(patientId).forEach { v ->
            sb.append(" visit[").append(v.id).append("] total=").append(Money.textOf(Money.piastersOf(v.total)))
            sb.append(" visitPaid=").append(Money.textOf(m.visitPaid(v)))
        }
        return sb.toString()
    }

    private fun render(s: AppState, patientId: String) {
        rule.setContent { MaterialTheme { PatientFileScreen(s, patientId) } }
        rule.waitForIdle()
    }

    /**
     * مستودع بيحتفظ بالدفعة الملغاة زي `FirestoreRepo.voidPayment` بالحرف
     * (`FirestoreRepo.kt:1126`): المستند بيفضل بمبلغه ومين سجّله، وبيتعلّم ملغاة، وبيخرج من
     * المجاميع. نسخة العرض (`DemoRepo`) مالهاش `voidPayment` خالص، فده اللي بيخلي الزرار
     * التالت يتقاس على مستودع شبه اللي في الإنتاج.
     */
    private class VoidingStore(private val inner: DemoRepo) : ClinicRepo by inner {
        private val voided = java.util.Collections.synchronizedMap(mutableMapOf<String, String>())

        override fun voidPayment(id: String, by: String): WriteReceipt {
            val p = inner.payments().firstOrNull { it.id == id }
                ?: return WriteReceipt("payments", id, WriteState.FAILED)
            voided[id] = by
            return WriteReceipt("payments", id, WriteState.QUEUED)
        }

        override fun paymentsOf(patientId: String): List<Payment> =
            inner.paymentsOf(patientId).map { p ->
                val by = voided[p.id]
                if (by == null) p else p.copy(voidedAt = p.voidedAt ?: Instant.now(), voidedBy = by)
            }

        override fun payments(): List<Payment> = inner.payments().map { p ->
            val by = voided[p.id]
            if (by == null) p else p.copy(voidedAt = p.voidedAt ?: Instant.now(), voidedBy = by)
        }
    }

    // ------------------------------------------------------------------ tests

    /** ١ — السؤال بيظهر على ملف المريض صاحبه، وبالأرقام اللي الدكتور بيقارنها. */
    @Test
    fun theQuestionAppearsOnThePatientWhoOwnsIt() {
        val s = doctor()
        s.repo.editPayment("pay1", 300.0, PayMethod.CASH)
        seedConflict("p1")
        render(s, "p1")

        val texts = screenTexts()
        check(
            "the question is on the owner's file",
            questionIsUp(),
            "tag conflict.both present=" + questionIsUp() + " | on screen: " + texts.joinToString(" | ").take(500)
        )
        check(
            "both amounts are readable on the question",
            texts.any { it.contains("200") } && texts.any { it.contains("300") },
            "texts=" + texts.filter { it.contains("ج.م") || it.contains("٢") }.joinToString(" | ")
        )
        check(
            "the three buttons are on screen",
            listOf("conflict.both", "conflict.keepFirst", "conflict.keepSecond", "conflict.later")
                .all { tag -> rule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() },
            "both/keepFirst/keepSecond/later = " + listOf("conflict.both", "conflict.keepFirst", "conflict.keepSecond", "conflict.later")
                .joinToString(",") { tag ->
                    tag + "=" + rule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
                }
        )
        // **الصورة قبل أي قياس.** فحص الحدود بيسحب الجسم، والسحبة بتحرّك الشاشة — صورة
        // بعدها بتوري حالة مش الحالة اللي الحوار بيفتح عليها (جولة ٢٩/١٢: فريم فونت ٢.٠
        // كان بعد سحبة، والكروت بان منها سطر الوقت بس). فالفريم الأول هو لحظة الفتح.
        if (!questionIsUp()) dump("owner file p1")
        shot("conflict-01-question-on-owner-p1")

        // كل زرار جوه الشاشة وبيتلمس — بالبكسل، مش بالوجود في الشجرة. الزرار اللي جوه
        // منطقة بتمرر بيتقاس بعد سحبة واحدة (نفس قاعدة C26 في البواب)، و«بعدين» ممنوع
        // يحتاج سحبة: هو مفتاح الخروج، والإصلاح بيخليه بره المنطقة اللي بتتمرر.
        val dm = ctx.resources.displayMetrics
        val measure = measureControls()
        check(
            "«بعدين» is on screen without any scroll",
            measure["conflict.later"]?.inside == true,
            "screen=" + dm.widthPixels + "x" + dm.heightPixels + describeControls(measure)
        )
        check(
            "every control is on screen before any scroll",
            measure.values.all { it.inside && it.clickable },
            "screen=" + dm.widthPixels + "x" + dm.heightPixels + describeControls(measure)
        )
        check(
            "the date is complete, not cut and not broken",
            dateCut() == null,
            dateCut() ?: "both dates are drawn whole on one line"
        )
        check(
            "the name of whoever recorded it is complete",
            nameCut() == null,
            nameCut() ?: "«منى (مساعد)» and «د. محمود» are drawn without ellipsis"
        )
        if (!questionIsUp()) dump("owner file p1")
        // الوصول بسحبة واحدة: ملاحظة، مش حكم — الحكم فوق إن كل زرار باين من غير سحبة.
        val reach = reachAfterOneScroll()
        log("CONFLICTCHECK NOTE reach after one scroll: " + describeControls(reach))
        // نفس الحوار بعد السحبة: الفرق بين الفريمين هو اللي بيقول إن القص من التمرير.
        shot("conflict-01b-same-question-after-bounds-check")
        closeOut("question on the owner")
    }

    /** ٢ — ومابيظهرش على مريض تاني: نفس السجل، ملف مختلف. */
    @Test
    fun theQuestionDoesNotAppearOnAnotherPatient() {
        val s = doctor()
        s.repo.editPayment("pay1", 300.0, PayMethod.CASH)
        seedConflict("p1")
        render(s, "p2")

        val texts = screenTexts()
        check(
            "another patient's file shows no question",
            !questionIsUp() && texts.none { it.contains("دفعة متعارضة") },
            "conflict.both present=" + questionIsUp() + " | on screen: " + texts.joinToString(" | ").take(400)
        )
        if (questionIsUp()) dump("other patient p2")
        shot("conflict-02-no-question-on-other-patient-p2")
        closeOut("no question on another patient")
    }

    /** ٣ — «الدفعتين صح»: الدفعتين بيتحسبوا، والمستند الأصلي مايتلمسش. */
    @Test
    fun bothAreRightKeepsBothPayments() {
        val s = doctor()
        s.repo.editPayment("pay1", 300.0, PayMethod.CASH)
        seedConflict("p1")
        render(s, "p1")
        if (!questionIsUp()) {
            check("the question is up before the press", false, "there is nothing to press")
            dump("bothAreRight before")
            closeOut("both are right")
            return
        }
        val before = storeLine(s.repo, "p1")
        tap("conflict.both")
        rule.waitForIdle()

        val after = storeLine(s.repo, "p1")
        log("CONFLICTCHECK STORE bothAreRight before=$before after=$after")
        check("«الدفعتين صح» closes the question", !questionIsUp(), "conflict.both still up=" + questionIsUp())
        check(
            "«الدفعتين صح» leaves two payment documents",
            s.repo.paymentsOf("p1").count { !it.isVoided } == 2,
            after
        )
        check(
            "«الدفعتين صح» adds up both amounts",
            Money(s.repo).paid("p1") == 60_000L,
            after
        )
        check(
            "the visit total is unchanged by the decision",
            Money(s.repo).visitNet(s.repo.visitsOf("p1").first { it.id == "v1" }) == 40_000L,
            after
        )
        if (questionIsUp()) dump("bothAreRight after")
        shot("conflict-03-both-are-right")
        closeOut("both are right")
    }

    /** ٤ — «احتفظ بالأول»: الرقم اللي في السحابة هو اللي بيفضل، ومفيش مستند جديد. */
    @Test
    fun keepFirstRestoresTheCloudAmount() {
        val s = doctor()
        s.repo.editPayment("pay1", 300.0, PayMethod.CASH)
        seedConflict("p1")
        render(s, "p1")
        if (!questionIsUp()) {
            check("the question is up before the press", false, "there is nothing to press")
            dump("keepFirst before")
            closeOut("keep first")
            return
        }
        val before = storeLine(s.repo, "p1")
        tap("conflict.keepFirst")
        rule.waitForIdle()

        val after = storeLine(s.repo, "p1")
        log("CONFLICTCHECK STORE keepFirst before=$before after=$after")
        check("«احتفظ بالأول» closes the question", !questionIsUp(), "conflict.both still up=" + questionIsUp())
        check(
            "«احتفظ بالأول» leaves one payment document",
            s.repo.paymentsOf("p1").size == 1,
            after
        )
        check(
            "«احتفظ بالأول» puts the cloud amount back",
            Money(s.repo).paid("p1") == 20_000L,
            after
        )
        check(
            "the visit total is unchanged by the decision",
            Money(s.repo).visitNet(s.repo.visitsOf("p1").first { it.id == "v1" }) == 40_000L,
            after
        )
        if (questionIsUp()) dump("keepFirst after")
        shot("conflict-04-keep-first")
        closeOut("keep first")
    }

    /**
     * ٥ — «احتفظ بالتاني» على نسخة العرض اللي كل اختبارات الجهاز بتشتغل عليها.
     *
     * المتوقع من الربط: الحوار يتقفل، A تتعلّم ملغاة، B تتكتب. اللي بيحصل على نسخة العرض
     * إن `DemoRepo` مالوش `voidPayment` (الافتراضي في `ClinicRepo` بيرجّع FAILED)،
     * فـ`ConflictResolve.keepSecond` بترجّع false والسجل بيفضل. الفحص ده بيسجّل الفرق.
     */
    @Test
    fun keepSecondOnTheDemoBuild() {
        val s = doctor()
        s.repo.editPayment("pay1", 300.0, PayMethod.CASH)
        seedConflict("p1")
        render(s, "p1")
        if (!questionIsUp()) {
            check("the question is up before the press", false, "there is nothing to press")
            dump("keepSecond demo before")
            closeOut("keep second (demo)")
            return
        }
        val before = storeLine(s.repo, "p1")
        tap("conflict.keepSecond")
        rule.waitForIdle()

        val after = storeLine(s.repo, "p1")
        log("CONFLICTCHECK STORE keepSecondDemo before=$before after=$after")
        check(
            "«احتفظ بالتاني» closes the question on the shipped demo store",
            !questionIsUp(),
            "conflict.both still up=" + questionIsUp() + " | store: " + after +
                (if (s.repo.paymentsOf("p1").none { it.isVoided })
                    " — nothing was voided either, so the store under the screen refused the void " +
                        "(ClinicRepo.voidPayment defaults to FAILED, Model.kt:541; a DemoRepo that does not " +
                        "override it cannot decide this question)"
                else "")
        )
        check(
            "«احتفظ بالتاني» voids the first payment on the shipped demo store",
            s.repo.paymentsOf("p1").any { it.isVoided },
            after
        )
        shot("conflict-05-keep-second-demo-build")
        closeOut("keep second (demo)")
    }

    /**
     * ٦ — نفس الزرار على مستودع بيحتفظ بالدفعة الملغاة زي `FirestoreRepo`:
     * عشان يتقال إيه اللي هيحصل لما المستودع تحت الشاشة يبقى شبه اللي في الإنتاج.
     */
    @Test
    fun keepSecondWithAVoidingStore() {
        val inner = DemoRepo(canBrowsePatients = true)
        val store = VoidingStore(inner)
        val s = AppState(demo = true, initialRepo = store).apply {
            identity = IdentityState.Ready("u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap(), "د. محمود")
        }
        s.repo.editPayment("pay1", 300.0, PayMethod.CASH)
        seedConflict("p1")
        render(s, "p1")
        if (!questionIsUp()) {
            check("the question is up before the press", false, "there is nothing to press")
            dump("keepSecond voiding before")
            closeOut("keep second (voiding store)")
            return
        }
        val before = storeLine(s.repo, "p1")
        tap("conflict.keepSecond")
        rule.waitForIdle()

        val after = storeLine(s.repo, "p1")
        log("CONFLICTCHECK STORE keepSecondVoiding before=$before after=$after")
        check("«احتفظ بالتاني» closes the question", !questionIsUp(), "conflict.both still up=" + questionIsUp())
        check(
            "the first payment is still in the record, marked voided",
            s.repo.paymentsOf("p1").any { it.id == "pay1" && it.isVoided },
            after
        )
        check(
            "the second amount is a payment of its own",
            s.repo.paymentsOf("p1").any { it.id == "pay1-b" && !it.isVoided },
            after
        )
        check(
            "only the second amount counts",
            Money(s.repo).paid("p1") == 30_000L,
            after
        )
        check(
            "the visit total is unchanged by the decision",
            Money(s.repo).visitNet(s.repo.visitsOf("p1").first { it.id == "v1" }) == 40_000L,
            after
        )
        if (questionIsUp()) dump("keepSecond voiding after")
        shot("conflict-06-keep-second-voiding-store")
        closeOut("keep second (voiding store)")
    }

    /** ٧ — «بعدين»: السجل مايتشالش، والسؤال مايرجعش في نفس الجلسة. */
    @Test
    fun laterKeepsTheRecordAndStaysQuiet() {
        val s = doctor()
        s.repo.editPayment("pay1", 300.0, PayMethod.CASH)
        val c = seedConflict("p1")
        val onFile = mutableStateOf(true)
        rule.setContent {
            MaterialTheme {
                if (onFile.value) PatientFileScreen(s, "p1") else Box(Modifier.fillMaxSize())
            }
        }
        rule.waitForIdle()
        if (!questionIsUp()) {
            check("the question is up before the press", false, "there is nothing to press")
            dump("later before")
            closeOut("later")
            return
        }
        tap("conflict.later")
        rule.waitForIdle()

        check("«بعدين» closes the question", !questionIsUp(), "conflict.both still up=" + questionIsUp())
        check(
            "«بعدين» keeps the record",
            PaymentConflicts.all(ctx).any { it.conflictDocId == c.conflictDocId },
            "records=" + PaymentConflicts.all(ctx).size
        )
        // نفس الجلسة: إعادة رسم (زي أي كتابة ترفع العدّاد) مابترجّعش السؤال.
        s.bumpRevision()
        rule.waitForIdle()
        check(
            "the question does not come back in the same session",
            !questionIsUp(),
            "after bumpRevision conflict.both up=" + questionIsUp()
        )
        shot("conflict-07-later")

        // ملاحظة مسجّلة، مش حكم: الخروج من الملف والرجوع له بيعمل تركيب جديد، و`conflictLater`
        // في `remember` جوه الشاشة — فالسؤال بيرجع. ده سلوك مقصود؟ السجل لسه مستني قرار،
        // بس الدكتور اللي داس «بعدين» هيتسأل تاني أول ما يفتح الملف.
        rule.runOnIdle { onFile.value = false }
        rule.waitForIdle()
        rule.runOnIdle { onFile.value = true }
        rule.waitForIdle()
        log(
            "CONFLICTCHECK NOTE after leaving the file and coming back: question up=" + questionIsUp() +
                " records=" + PaymentConflicts.all(ctx).size
        )
        closeOut("later")
    }

    /** ٨ — البوابة: مساعد من غير «الحسابات» مايشوفش ولا مبلغ على الشاشة دي. */
    @Test
    fun assistantWithoutAccountsSeesNoAmount() {
        val s = AppState(demo = true).apply {
            identity = IdentityState.Ready(
                "u-assistant",
                "assistant@clinic.test",
                Role.ASSISTANT,
                mapOf("patients" to true),
                "منى"
            )
        }
        s.repo.editPayment("pay1", 300.0, PayMethod.CASH)
        seedConflict("p1")
        render(s, "p1")

        val texts = screenTexts()
        val joined = texts.joinToString(" | ")
        check(
            "the assistant is told this is the doctor's permission",
            texts.any { it.contains("محتاج صلاحية الحسابات") },
            "on screen: " + joined.take(500)
        )
        check(
            "no amount is drawn for the assistant",
            texts.none { it.contains("ج.م") } &&
                texts.none { it.contains("200") } &&
                texts.none { it.contains("300") },
            "money-shaped texts on screen: " + texts.filter { it.contains("ج.م") || it.contains("200") || it.contains("300") }
                .joinToString(" | ")
        )
        check(
            "the amounts of the conflict are not on screen either",
            !questionIsUp(),
            "the money question itself is drawn for an assistant without «الحسابات»"
        )
        shot("conflict-08-assistant-without-accounts")
        closeOut("assistant guard")
    }
}
