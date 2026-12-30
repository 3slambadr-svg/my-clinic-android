package com.drbadr.myclinic.layout

import android.graphics.Bitmap
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs
import kotlin.math.max

/**
 * جولة الزجاج: كل حوار — هل النص اللي وراه بيبان جوه اللوح؟
 *
 * الخلفية (٣٠/١٢): `FrostedPanel` كان بيحسب التلوين من نيّة الضباب (`plan.frost`) مش
 * من اللقطة نفسها، فحوار في نافذة لوحده كان بيطلع بتلوين ٠٫٧٨ بلا ضباب — يعني ٢٢٪ من
 * النص الحاد اللي وراه بيبان جوه كلامه. الإصلاح (`6109cac`) بيحوّل اللوح لمصمت لما
 * اللقطة تبقى `null`.
 *
 * الاختبار ده بيسأل سؤال واحد على الشاشة نفسها، لكل حوار: **في مساحة اللوح اللي
 * مافيهاش محتوى للحوار، فيه حواف حادة؟**
 *
 *   - مصمت (اللقطة `null`): المساحة الفاضية لون واحد، وفرق البكسل لجاره ≈ ٠–٢.
 *   - ضباب حقيقي (اللقطة موجودة): المساحة الفاضية فيها شكل اللي ورا بس **مضبّب** —
 *     تغيّر بطيء، برضه فرق البكسل صغير.
 *   - تسريب: حواف نص حاد جوه المساحة الفاضية — فرق البكسل ١٢ وفوق على عشرات البكسلات.
 *
 * القياس على البكسل مش على النية: محتوى الحوار نفسه (كل عقدة في شجرة الحوار) بيتحسب
 * «متوقع» وبيتستثنى، فاللي بيفضل هو المساحة اللي المفروض تبقى فاضية.
 *
 * كل حوار بياخد صورته لوحده (`dialog-<name>`)، والسطر اللي في اللوج بيقول الأرقام.
 */
@RunWith(AndroidJUnit4::class)
class DialogGlassAuditTest : LayoutTestBase() {

    // ------------------------------------------------------------------ المدخلات

    @Test
    fun everyDialogHidesWhatIsBehindIt() {
        // «تقليل الحركة» بيحوّل كل لوح لمصمت بحكم التصميم (`GlassSpec.plan`)، فالجولة
        // كلها بتبقى بلا معنى. الرقم ده بيتطبع قبل أي حوار عشان الحكم يتقرا معاه.
        val scale = shell("settings get global animator_duration_scale").getOrNull()?.trim()
        log("DIALOG-AUDIT animator_duration_scale=$scale")
        if (scale == "0" || scale == "0.0") {
            shell("settings put global animator_duration_scale 1")
            runCatching { rule.activityRule.scenario.recreate() }
            Thread.sleep(2_000)
            log("DIALOG-AUDIT animations were off, turned on: " + shell("settings get global animator_duration_scale").getOrNull()?.trim())
        }
        restoreDevice()
        rule.waitForIdle()

        val audited = mutableListOf<String>()
        val missing = mutableListOf<String>()
        for ((name, open) in steps()) {
            val verdict = audit(name, open)
            if (verdict == "NOT-OPENED") missing.add(name) else audited.add("$name=$verdict")
        }
        log("DIALOG-AUDIT measured=${audited.size} notOpened=${missing.size}")
        log("DIALOG-AUDIT measured: " + audited.joinToString(" · "))
        log("DIALOG-AUDIT notOpened: " + missing.joinToString(" · "))
        finish("dialog glass audit")
    }

    /**
     * الحوارات اللي الجولة بتفتحها. الأسماء من الكود نفسه (`GlassAlertDialog`/`GlassDialog`
     * في `app/src/main/java`)، مش مخترعة.
     *
     * الحوارات اللي محتاجة حساب مساعد أو حالة تعارض (`دفعة متعارضة`، `محتاج صلاحية
     * الحسابات`، حوارات الدخول) مش هنا: مسارها في `ConflictScreenDeviceTest` و
     * `PermissionMatrixTest`، والجولة دي بتغطي اللي بيتفتح من حساب الدكتور.
     */
    private fun steps(): List<Pair<String, () -> Boolean>> = listOf(
        // ---- الرئيسية والمرضى
        "new-patient" to { home() && clickText("مريض جديد") },
        "patient-payment" to { patientFile() && clickText("دفعة") },
        "patient-discount" to { patientFile() && clickText("خصم") },
        "patient-visit" to { patientFile() && clickText("زيارة / خدمة") },
        "patient-followup" to { patientFile() && clickText("متابعة") },
        "patient-edit" to { patientFile() && clickText("تعديل البيانات") },
        "patient-money" to { patientFile() && clickText("تعديل الفلوس") },
        "patient-delete" to { patientFile() && clickText("مسح الملف") },

        // ---- الحجوزات
        "booking-sheet" to { bookings() && clickText("أحمد محمود") },
        "booking-cancel" to { bookings() && clickText("أحمد محمود") && clickText("إلغاء الحجز") },
        "booking-delete" to { bookings() && clickText("أحمد محمود") && clickText("حذف") },
        "booking-form" to { bookings() && clickText("+ حجز جديد") },
        "booking-date" to { bookings() && clickText("+ حجز جديد") && clickText("التاريخ") },
        "booking-time" to { bookings() && clickText("+ حجز جديد") && clickText("الوقت") },
        "booking-service" to { bookings() && clickText("+ حجز جديد") && clickText("ضيف خدمة") },
        "booking-checkout" to { bookings() && clickText("أحمد محمود") && clickText("خلص وحساب") },

        // ---- المصروفات
        "expense-new" to { fromDrawer("المصروفات") && clickText("+ مصروف جديد") },
        "expense-type" to { fromDrawer("المصروفات") && clickText("+ مصروف جديد") && clickText("+ نوع") },

        // ---- المستلزمات
        "supply-new" to { fromDrawer("مستلزمات العيادة") && clickText("+ نقص جديد") },
        "store-new" to { fromDrawer("مستلزمات العيادة") && clickText("+ استور جديد") },
        "supply-order-sent" to { fromDrawer("مستلزمات العيادة") && clickText("تم الإرسال") },
        "supply-all-arrived" to { fromDrawer("مستلزمات العيادة") && clickText("الكل وصل") },

        // ---- المدفوعات والإعدادات والسجل
        "payment-new" to { fromDrawer("المدفوعات") && clickText("+ دفعة") },
        "settings-add-assistant" to { fromDrawer("الإعدادات") && clickText("إضافة مساعد") },
        "settings-wipe" to { fromDrawer("الإعدادات") && clickText("مسح البيانات من الجهاز") },
        "diag-clear" to { fromDrawer("سجل الأخطاء") && clickText("مسح السجل") },

        // ---- الروشتة كاملة الشاشة
        "prescription-view" to { fromDrawer("الروشتات") && clickText("فتح") },

        // ---- حارس البيانات غير المحفوظة
        "unsaved-guard" to {
            if (!bookings() || !clickText("+ حجز جديد")) false else {
                runCatching {
                    rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("1")
                }
                Thread.sleep(500)
                pressBack()
                Thread.sleep(800)
                true
            }
        }
    )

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

    private fun patientFile(): Boolean {
        if (!tapTab("المرضى")) return false
        Thread.sleep(450)
        if (!clickText("أحمد محمود")) return false
        Thread.sleep(600)
        return true
    }

    // ------------------------------------------------------------------ الجولة

    private fun audit(name: String, open: () -> Boolean): String {
        var verdict = "NOT-OPENED"
        try {
            val before = roots().size
            val clicked = runCatching { open() }.getOrDefault(false)
            val up = clicked && waitRoots(before + 1, 6_000)
            if (!up) {
                log("DIALOG $name open=false roots=${roots().size} texts=" + allTexts().take(6))
                closeTo(before)
                return "NOT-OPENED"
            }
            runCatching { rule.waitForIdle() }
            Thread.sleep(500)
            val r = measure()
            verdict = r.first
            shot("dialog-$name")
            log("DIALOG $name open=true verdict=$verdict ${r.second}")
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

    private fun closeTo(before: Int) {
        var presses = 0
        while (presses < 3 && roots().size > before) {
            pressBack()
            presses++
            Thread.sleep(400)
        }
        rule.waitForIdle()
    }

    // ------------------------------------------------------------------ القياس

    private fun dp(v: Float): Int = (v * rule.activity.resources.displayMetrics.density).toInt()

    private fun lum(c: Int): Int {
        val r = (c shr 16) and 0xFF
        val g = (c shr 8) and 0xFF
        val b = c and 0xFF
        return (r * 299 + g * 587 + b * 114) / 1000
    }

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

        // مرشّحان لإطار الحوار: من النظام، ومن تمركز Compose. اللي حوافه الأربعة
        // لون واحد هو الصح — لو التقدير غلط، الحواف هتقع على الشاشة اللي ورا.
        val cands = mutableListOf<IntArray>()
        focusedWindowFrame()?.let { cands.add(it) }
        cands.add(intArrayOf((w - rw) / 2, (h - rh) / 2, (w - rw) / 2 + rw, (h - rh) / 2 + rh))
        val insetX = dp(16f)
        val insetY = dp(14f)
        var frame: IntArray? = null
        var panel: IntArray? = null
        var cornerNote = ""
        for (f in cands) {
            if (f[2] <= f[0] || f[3] <= f[1]) continue
            val p = intArrayOf(f[0] + insetX, f[1] + insetY, f[2] - insetX, f[3] - insetY)
            if (p[2] - p[0] < dp(60f) || p[3] - p[1] < dp(60f)) continue
            // **الإطار لازم يطابق حجم جذر الحوار.** من غير الشرط ده، إطار نافذة
            // الأكتيفيتي (شاشة كاملة، مضاءة بشكل متساوي تحت الحجاب) بيعدّي فحص
            // الحواف، والقياس بيبقى على الشاشة كلها — وكل نص في التطبيق يطلع «تسريب».
            val expW = rw - 2 * insetX
            val expH = rh - 2 * insetY
            if (abs((p[2] - p[0]) - expW) > dp(8f) || abs((p[3] - p[1]) - expH) > dp(8f)) continue
            val cs = listOf(
                lum(bmp.getPixel(p[0] + dp(6f), p[1] + dp(6f))),
                lum(bmp.getPixel(p[2] - dp(6f), p[1] + dp(6f))),
                lum(bmp.getPixel(p[0] + dp(6f), p[3] - dp(6f))),
                lum(bmp.getPixel(p[2] - dp(6f), p[3] - dp(6f)))
            )
            val spread = (cs.maxOrNull() ?: 0) - (cs.minOrNull() ?: 0)
            cornerNote = "corners=$cs spread=$spread frame=${f.joinToString(",")}"
            if (spread <= 12) {
                frame = f
                panel = p
                break
            }
        }
        val f = frame ?: return "UNKNOWN" to "panel edge not found ($cornerNote)"
        val p = panel!!

        // اللي الحوار نفسه بيرسمه = «متوقع». كل عقدة في شجرة الحوار، متوسّعة ٤dp.
        val mask = Array(h) { BooleanArray(w) }
        val dil = dp(4f)
        val perRoot = flattenPerRoot()
        val dialogNodes: List<SemanticsNode> = perRoot.lastOrNull().orEmpty()
        for (n in dialogNodes) {
            val b = n.boundsInRoot
            if (b.width < 1f || b.height < 1f) continue
            val x0 = (f[0] + b.left).toInt() - dil
            val y0 = (f[1] + b.top).toInt() - dil
            val x1 = (f[0] + b.right).toInt() + dil
            val y1 = (f[1] + b.bottom).toInt() + dil
            var y = max(0, y0)
            while (y < minOf(h, y1)) {
                var x = max(0, x0)
                while (x < minOf(w, x1)) {
                    mask[y][x] = true
                    x++
                }
                y++
            }
        }

        var blank = 0
        var maxDelta = 0
        var over12 = 0
        var over20 = 0
        var sum = 0L
        var sumSq = 0.0
        val colors = HashMap<Int, Int>()
        val step = 2
        var y = p[1]
        while (y < p[3] - step) {
            var x = p[0]
            while (x < p[2] - step) {
                if (!mask[y][x] && !mask[y][x + step] && !mask[y + step][x]) {
                    val c = bmp.getPixel(x, y)
                    val l = lum(c)
                    blank++
                    sum += l
                    sumSq += l.toDouble() * l
                    colors[c] = (colors[c] ?: 0) + 1
                    val d = max(
                        abs(l - lum(bmp.getPixel(x + step, y))),
                        abs(l - lum(bmp.getPixel(x, y + step)))
                    )
                    if (d > maxDelta) maxDelta = d
                    if (d >= 12) over12++
                    if (d >= 20) over20++
                }
                x += step
            }
            y += step
        }
        if (blank < 400) {
            return "NO-BLANK" to "blank=$blank panel=${p[2] - p[0]}x${p[3] - p[1]} ($cornerNote)"
        }
        val mean = sum.toDouble() / blank
        val sd = kotlin.math.sqrt(max(0.0, sumSq / blank - mean * mean))
        val dom = (colors.values.maxOrNull() ?: 0) * 100 / blank
        val detail = "blank=$blank mean=${mean.toInt()} sd=${String.format("%.1f", sd)} dom=$dom% " +
            "maxDelta=$maxDelta over12=$over12 over20=$over20 panel=${p[2] - p[0]}x${p[3] - p[1]} $cornerNote"
        val verdict = when {
            over20 >= 25 || (over12 >= 60 && maxDelta >= 16) -> "BLEED"
            else -> "CLEAN"
        }
        return verdict to detail
    }
}
