package com.drbadr.myclinic.layout

import android.animation.ValueAnimator
import android.graphics.Bitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * جولة الزجاج: كل حوار — هل النص اللي وراه بيبان جوه اللوح؟
 *
 * الخلفية (٣٠/١٢): `FrostedPanel` كان بيحسب التلوين من نيّة الضباب (`plan.frost`) مش
 * من اللقطة نفسها، فحوار في نافذة لوحده كان بيطلع بتلوين ٠٫٧٨ بلا ضباب — يعني ٢٢٪ من
 * النص الحاد اللي وراه بيبان جوه كلامه. الإصلاح (`6109cac`) بيحوّل اللوح لمصمت لما
 * اللقطة تبقى `null`.
 *
 * **القياس:** الحزام اللي جوه حرف اللوح على طوله (padding الحوار: ١٨dp أفقي و١٤dp
 * رأسي، والحزام بيقف على ٨–٢٨px من الحرف فمفيش محتوى فيه). المساحة دي لو اللوح مصمت
 * بتبقى لون واحد: أقصى فرق بين بكسل وجاره ٠–٢. لو فيه ٢٢٪ من اللي ورا، حواف الكروت
 * والنص بتبان فيها: الفرق بيقفز فوق ١٢.
 *
 * **والفرق بين «مصمت» و«ضباب حقيقي»:** الضباب بيدي تغيّر بطيء (فرق صغير)، فالتلات
 * حالات بتتفرق بالرقم: ≤٤ مصمت · ٥–١٢ ضباب · >١٢ تسريب.
 *
 * **الحركة:** `LocalMotionOn` جوه التطبيق بيقرا `ValueAnimator.areAnimatorsEnabled()`،
 * ولو الحركة مقفولة كل لوح بيبقى مصمت بحكم التصميم — يعني الجولة كلها بتبقى بلا معنى.
 * عشان كده الاختبار بيقرا القيمة دي بنفسه، ويشغّل الحركة لو مقفولة، ويسجّلها مع كل حوار.
 */
@RunWith(AndroidJUnit4::class)
class DialogGlassAuditTest : LayoutTestBase() {

    private fun motionOn(): Boolean = runCatching { ValueAnimator.areAnimatorsEnabled() }.getOrDefault(false)

    private fun forceMotion() {
        shell("settings put global animator_duration_scale 1")
        shell("settings put global transition_animation_scale 1")
        shell("settings put global window_animation_scale 1")
    }

    @Test
    fun everyDialogHidesWhatIsBehindIt() {
        log("DIALOG-AUDIT motion at start=" + motionOn() +
            " animator=" + shell("settings get global animator_duration_scale").getOrNull()?.trim())
        if (!motionOn()) {
            forceMotion()
            runCatching { rule.activityRule.scenario.recreate() }
            Thread.sleep(2_500)
            log("DIALOG-AUDIT motion after forcing=" + motionOn())
        }
        restoreDevice()
        rule.waitForIdle()

        val measured = mutableListOf<String>()
        val missing = mutableListOf<String>()
        for ((name, open) in steps()) {
            ensureAlive()
            val verdict = audit(name, open)
            if (verdict == "NOT-OPENED") missing.add(name) else measured.add("$name=$verdict")
        }
        log("DIALOG-AUDIT motion at end=" + motionOn())
        log("DIALOG-AUDIT measured=${measured.size} notOpened=${missing.size}")
        log("DIALOG-AUDIT measured: " + measured.joinToString(" · "))
        log("DIALOG-AUDIT notOpened: " + missing.joinToString(" · "))
        finish("dialog glass audit")
    }

    /**
     * الحوارات اللي الجولة بتفتحها. الأسماء من الكود نفسه (`GlassAlertDialog`/`GlassDialog`
     * في `app/src/main/java`)، مش مخترعة.
     *
     * مش هنا: «دفعة متعارضة» و«محتاج صلاحية الحسابات» (مسارهم في `ConflictScreenDeviceTest`)،
     * وحوارات الدخول (بتخرج من الجلسة)، وتأكيدات الحذف اللي زرارها أيقونة من غير نص.
     */
    private fun steps(): List<Pair<String, () -> Boolean>> = listOf(
        "new-patient" to { patients() && open("مريض جديد") },
        "patient-payment" to { patientFile() && open("دفعة", "دفعة جديدة", "+ دفعة") },
        "patient-discount" to { patientFile() && open("خصم", "خصم جديد", "+ خصم") },
        "patient-visit" to { patientFile() && open("زيارة / خدمة", "+ زيارة", "زيارة") },
        "patient-followup" to { patientFile() && open("متابعة", "متابعة جديدة", "+ متابعة") },
        "patient-edit" to { patientFile() && open("تعديل البيانات") },
        "patient-money" to { patientFile() && open("تعديل الفلوس") },
        "patient-delete" to { patientFile() && open("مسح الملف", "مسح الملف بالكامل", "حذف الملف") },

        "booking-sheet" to { bookings() && tapBookingRow() },
        "booking-cancel" to { bookings() && tapBookingRow() && open("إلغاء الحجز") },
        "booking-delete" to { bookings() && tapBookingRow() && open("حذف") },
        "booking-form" to { bookings() && open("+ حجز جديد", "حجز جديد") },
        "booking-date" to { bookings() && open("+ حجز جديد", "حجز جديد") && open("التاريخ") },
        "booking-time" to { bookings() && open("+ حجز جديد", "حجز جديد") && open("الوقت") },
        "booking-service" to { bookings() && open("+ حجز جديد", "حجز جديد") && open("ضيف خدمة") },
        "booking-checkout" to { bookings() && tapBookingRow() && open("خلص وحساب") },

        "expense-new" to { fromDrawer("المصروفات") && open("+ مصروف جديد") },
        "expense-type" to { fromDrawer("المصروفات") && open("+ مصروف جديد") && open("+ نوع") },

        "supply-new" to { fromDrawer("مستلزمات العيادة") && open("+ نقص جديد") },
        "store-new" to { fromDrawer("مستلزمات العيادة") && open("+ استور جديد") },
        "supply-order-sent" to { fromDrawer("مستلزمات العيادة") && open("تم الإرسال") },
        "supply-all-arrived" to { fromDrawer("مستلزمات العيادة") && open("الكل وصل") },

        "payment-new" to { fromDrawer("المدفوعات") && open("+ دفعة") },
        "settings-add-assistant" to { fromDrawer("الإعدادات") && open("إضافة مساعد") },
        "settings-wipe" to { fromDrawer("الإعدادات") && open("مسح البيانات من الجهاز") },
        "diag-clear" to { fromDrawer("سجل الأخطاء") && open("مسح السجل") },
        "prescription-view" to { fromDrawer("الروشتات") && open("فتح", "عرض") },

        "unsaved-guard" to {
            if (!bookings() || !open("+ حجز جديد", "حجز جديد")) false else {
                runCatching { rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("1") }
                Thread.sleep(500)
                pressBack()
                Thread.sleep(900)
                true
            }
        }
    )

    // ------------------------------------------------------------------ التوصّل

    private fun home(): Boolean {
        val ok = tapTab("الرئيسية")
        Thread.sleep(350)
        return ok
    }

    private fun bookings(): Boolean {
        val ok = tapTab("الحجوزات")
        Thread.sleep(450)
        return ok
    }

    private fun patients(): Boolean {
        val ok = tapTab("المرضى")
        Thread.sleep(450)
        return ok
    }

    private fun patientFile(): Boolean {
        if (!patients()) return false
        if (!revealText(PATIENT)) return false
        if (!tapLabel(PATIENT)) return false
        Thread.sleep(700)
        return true
    }

    /** دوسة على أول عقدة **قابلة للدوس** بالنص، ومساحتها مش صفر — مش أول عقدة في الشجرة. */
    private fun tapLabel(label: String): Boolean {
        val all = rule.onAllNodes(hasText(label) and hasClickAction())
        val nodes = runCatching { all.fetchSemanticsNodes() }.getOrDefault(emptyList())
        val idx = nodes.indices.lastOrNull { nodes[it].boundsInRoot.width > 1f && nodes[it].boundsInRoot.height > 1f }
        if (idx == null) return false
        return runCatching { all[idx].performClick(); rule.waitForIdle(); true }.getOrDefault(false)
    }

    /** دوّر على واحد من الأسماء، وسحب للزرار لو كان تحت الطية. */
    private fun open(vararg labels: String): Boolean {
        for (l in labels) {
            revealText(l)
            if (tapLabel(l)) return true
        }
        return false
    }

    private fun tapBookingRow(): Boolean {
        val m = SemanticsMatcher("صف حجز") { n ->
            n.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("booking_row_") == true
        }
        val all = rule.onAllNodes(m)
        val nodes = runCatching { all.fetchSemanticsNodes() }.getOrDefault(emptyList())
        val idx = nodes.indices.lastOrNull { nodes[it].boundsInRoot.width > 1f } ?: return false
        return runCatching {
            all[idx].performScrollTo()
            all[idx].performClick()
            rule.waitForIdle()
            true
        }.getOrDefault(false)
    }

    private fun ensureAlive() {
        if (roots().isEmpty()) {
            log("DIALOG-AUDIT no roots — recreating the activity")
            runCatching { rule.activityRule.scenario.recreate() }
            Thread.sleep(2_500)
            runCatching { rule.waitForIdle() }
        }
    }

    // ------------------------------------------------------------------ الجولة

    private fun audit(name: String, open: () -> Boolean): String {
        var verdict = "NOT-OPENED"
        try {
            val before = roots().size
            val clicked = runCatching { open() }.getOrDefault(false)
            val up = clicked && waitRoots(before + 1, 7_000)
            if (!up) {
                log("DIALOG $name open=false roots=${roots().size} texts=" + allTexts().take(30))
                closeTo(before)
                return "NOT-OPENED"
            }
            runCatching { rule.waitForIdle() }
            Thread.sleep(600)
            val r = measure()
            verdict = r.first
            shot("dialog-$name")
            log("DIALOG $name open=true motion=${motionOn()} verdict=$verdict ${r.second}")
            if (verdict == "BLEED") {
                problem("تسريب زجاج في «$name»: ${r.second}")
            }
            closeTo(before)
        } catch (t: Throwable) {
            log("DIALOG $name CRASH ${t.javaClass.simpleName}: ${t.message}")
            runCatching { repeat(3) { pressBack(); Thread.sleep(300) } }
        }
        return verdict
    }

    private fun waitRoots(want: Int, timeoutMs: Long): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (roots().size >= want) return true
            Thread.sleep(150)
        }
        return false
    }

    /** الحوار بيتقفل بزرايره الأول — «رجوع» من حوار مقفول بيقفل النشاط. */
    private fun closeTo(before: Int) {
        if (roots().size <= before) return
        for (l in listOf("إلغاء", "إغلاق", "بعدين", "تمام", "لا")) {
            if (roots().size <= before) return
            tapLabel(l)
            Thread.sleep(350)
        }
        var presses = 0
        while (presses < 3 && roots().size > before) {
            pressBack()
            presses++
            Thread.sleep(400)
        }
        runCatching { rule.waitForIdle() }
    }

    // ------------------------------------------------------------------ القياس

    private fun dp(v: Float): Int = (v * rule.activity.resources.displayMetrics.density).toInt()

    private fun lum(c: Int): Int {
        val r = (c shr 16) and 0xFF
        val g = (c shr 8) and 0xFF
        val b = c and 0xFF
        return (r * 299 + g * 587 + b * 114) / 1000
    }

    private class Strip(val name: String, val mean: Double, val sd: Double, val maxDelta: Int, val n: Int)

    /** إطار النافذة اللي واخدة التركيز (الحوار) بإحداثيات الشاشة. */
    private fun focusedWindowFrame(): IntArray? {
        val d = runCatching { shell("dumpsys window windows").getOrNull() }.getOrNull() ?: return null
        val focus = d.lineSequence().firstOrNull { it.contains("mCurrentFocus") } ?: return null
        val hash = Regex("Window\\{([0-9a-f]+)").find(focus)?.groupValues?.get(1) ?: return null
        var inside = false
        for (line in d.lineSequence()) {
            if (line.contains("Window{$hash")) inside = true
            if (inside) {
                val m = Regex("mFrame=\\[(-?\\d+),(-?\\d+)\\]\\[(-?\\d+),(-?\\d+)\\]").find(line)
                if (m != null) {
                    return intArrayOf(
                        m.groupValues[1].toInt(), m.groupValues[2].toInt(),
                        m.groupValues[3].toInt(), m.groupValues[4].toInt()
                    )
                }
            }
        }
        return null
    }

    private fun measure(): Pair<String, String> {
        val bmp: Bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
            ?: return "UNKNOWN" to "screenshot=null"
        val w = bmp.width
        val h = bmp.height
        val dialogRoot = roots().lastOrNull() ?: return "UNKNOWN" to "no dialog root"
        val rw = dialogRoot.boundsInRoot.width.toInt()
        val rh = dialogRoot.boundsInRoot.height.toInt()
        if (rw >= (w * 0.92f).toInt() && rh >= (h * 0.92f).toInt()) {
            return "FULLSCREEN" to "root=${rw}x${rh} screen=${w}x${h} — الغلاف بيغطي الشاشة"
        }

        // مرشّحان لإطار الحوار: من النظام، ومن تمركز Compose. الإطار لازم يطابق حجم جذر
        // الحوار — من غير الشرط ده إطار الأكتيفيتي (شاشة كاملة) بيعدّي وبيتقاس مكان غلط.
        val insetX = dp(16f)
        val insetY = dp(14f)
        val cands = mutableListOf<IntArray>()
        focusedWindowFrame()?.let { cands.add(it) }
        cands.add(intArrayOf((w - rw) / 2, (h - rh) / 2, (w - rw) / 2 + rw, (h - rh) / 2 + rh))
        var chosen: IntArray? = null
        var note = ""
        for (f in cands) {
            if (f[2] <= f[0] || f[3] <= f[1]) continue
            val p = intArrayOf(f[0] + insetX, f[1] + insetY, f[2] - insetX, f[3] - insetY)
            if (p[2] - p[0] < dp(60f) || p[3] - p[1] < dp(60f)) continue
            if (abs((p[2] - p[0]) - (rw - 2 * insetX)) > dp(8f)) continue
            if (abs((p[3] - p[1]) - (rh - 2 * insetY)) > dp(8f)) continue
            // **الفحص على يمين/شمال في نفس السطر** مش على الأربع حوايف: اللوح فيه تدرّج
            // رأسي مقصود (غشاء أبيض فوق)، فمقارنة فوق بتخت مش بتقيس حاجة.
            val m = dp(34f)
            val yTop = min(p[1] + m, p[3] - m)
            val yBot = max(p[3] - m, p[1] + m)
            val leftTop = lum(bmp.getPixel(p[0] + m, yTop))
            val rightTop = lum(bmp.getPixel(p[2] - m, yTop))
            val leftBot = lum(bmp.getPixel(p[0] + m, yBot))
            val rightBot = lum(bmp.getPixel(p[2] - m, yBot))
            note = "corners=$leftTop/$rightTop/$leftBot/$rightBot frame=${f.joinToString(",")}"
            if (abs(leftTop - rightTop) <= 10 && abs(leftBot - rightBot) <= 10) {
                chosen = p
                break
            }
        }
        val p = chosen ?: return "UNKNOWN" to "panel edge not found ($note)"

        val corner = min(dp(70f), min((p[2] - p[0]) / 4, (p[3] - p[1]) / 4))
        val band = dp(10f)
        val edge = dp(4f)
        val strips = listOf(
            readStrip(bmp, p[0] + edge, p[1] + corner, p[0] + edge + band, p[3] - corner, "left"),
            readStrip(bmp, p[2] - edge - band, p[1] + corner, p[2] - edge, p[3] - corner, "right"),
            readStrip(bmp, p[0] + corner, p[1] + edge, p[2] - corner, p[1] + edge + band, "top"),
            readStrip(bmp, p[0] + corner, p[3] - edge - band, p[2] - corner, p[3] - edge, "bottom")
        ).filterNotNull()

        if (strips.isEmpty()) return "UNKNOWN" to "no measurable band panel=${p[2] - p[0]}x${p[3] - p[1]} $note"
        val worst = strips.maxOf { it.maxDelta }
        val detail = strips.joinToString(" · ") {
            "${it.name}: mean=${it.mean.toInt()} sd=${String.format("%.1f", it.sd)} max=${it.maxDelta}"
        } + " panel=${p[2] - p[0]}x${p[3] - p[1]} $note"
        val verdict = when {
            worst > 12 -> "BLEED"
            worst > 4 -> "FROSTED"
            else -> "SOLID"
        }
        return verdict to detail
    }

    private fun readStrip(bmp: Bitmap, x0: Int, y0: Int, x1: Int, y1: Int, name: String): Strip? {
        val ax = max(0, x0)
        val ay = max(0, y0)
        val bx = min(bmp.width, x1)
        val by = min(bmp.height, y1)
        if (bx - ax < 6 || by - ay < 6) return null
        val lumAt = HashMap<Long, Int>(1024)
        fun at(x: Int, y: Int): Int = lumAt.getOrPut(y.toLong() shl 20 or x.toLong()) { lum(bmp.getPixel(x, y)) }
        var sum = 0L
        var sumSq = 0.0
        var n = 0
        var maxDelta = 0
        for (y in ay until by) {
            for (x in ax until bx) {
                val l = at(x, y)
                sum += l
                sumSq += l.toDouble() * l
                n++
                if (x + 2 < bx) {
                    val d = abs(l - at(x + 2, y))
                    if (d > maxDelta) maxDelta = d
                }
                if (y + 2 < by) {
                    val d = abs(l - at(x, y + 2))
                    if (d > maxDelta) maxDelta = d
                }
            }
        }
        if (n == 0) return null
        val mean = sum.toDouble() / n
        val sd = kotlin.math.sqrt(max(0.0, sumSq / n - mean * mean))
        return Strip(name, mean, sd, maxDelta, n)
    }

    companion object {
        private const val PATIENT = "أحمد محمود"
    }
}
