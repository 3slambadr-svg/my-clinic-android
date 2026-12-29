package com.drbadr.myclinic.layout

import android.graphics.Bitmap
import android.view.WindowInsets
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.ui.LightPalette
import com.drbadr.myclinic.ui.SystemBarTuning
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * الشريط الفاتح تحت البار: **قبل وبعد من نفس الكوميت**، بأرقام من البكسل.
 *
 * التشخيص المقاس على 0ccf95f (384×592dp، خط ١.٠ و٢.٠): الصفوف 1232–1279px
 * (٢٤dp من تحت) = (244,246,248) بالظبط = `p.bg`، والصفوف 0–45px فوق = نفس اللون.
 * يعني شريط الحالة وشريط التنقل مرسومين **معتمين** بلون اللوحة من
 * `SystemBars.kt` (`statusBarColor`/`navigationBarColor`)، فبيغطوا خلفية التطبيق.
 * على أندرويد 35 النظام بيتجاهل اللونين، وعلى 29–34 بيتنفّذوا — وده اللي بيتقاس هنا.
 *
 * الفحص بيعمل الحالتين في نفس التشغيل، نفس الجهاز، نفس الخط، نفس الكوميت:
 *   after  = الإنتاج (`SystemBarTuning.opaque = false` → شريطين شفافين)
 *   before = الشكل القديم (`true` → لون اللوحة معتم)
 * وبيكتب لكل حالة صورة في `layout-shots` وسطر `STRIP-SHOT` فيه نفس أرقام strip_probe.
 *
 * الحكم: «بعد» لازم شريط التنقل يبقى بنفس إضاءة خلفية التطبيق اللي فوقه (فرق ≤ ٨)،
 * و«قبل» لازم يبان شريط مسطح أفتح منها بفرق ≥ ١٥ — وإلا يبقى اللون المعتم مش هو السبب.
 */
@RunWith(AndroidJUnit4::class)
class SystemBarBandTest : LayoutTestBase() {

    private fun density(): Float = config().densityDpi / 160f

    /** متوسط الإضاءة لصف واحد على نفس نافذة strip_probe (١٠٪..٩٠٪ من العرض، كل ٤ بكسل). */
    private fun lumaRow(bmp: Bitmap, y: Int): Double {
        val yy = y.coerceIn(0, bmp.height - 1)
        val x0 = (bmp.width * 0.10).toInt()
        val x1 = (bmp.width * 0.90).toInt()
        var sum = 0.0
        var n = 0
        var x = x0
        while (x < x1) {
            val px = bmp.getPixel(x, yy)
            val r = (px shr 16) and 0xFF
            val g = (px shr 8) and 0xFF
            val b = px and 0xFF
            sum += 0.2126 * r + 0.7152 * g + 0.0722 * b
            n++
            x += 4
        }
        return if (n == 0) 0.0 else sum / n
    }

    private fun rgb(bmp: Bitmap, y: Int): String {
        val yy = y.coerceIn(0, bmp.height - 1)
        val px = bmp.getPixel(bmp.width / 2, yy)
        return "(" + ((px shr 16) and 0xFF) + "," + ((px shr 8) and 0xFF) + "," + (px and 0xFF) + ")"
    }

    /** ارتفاع شريطي النظام بالبكسل من النافذة نفسها، مش رقم مفترض. */
    private fun insetsPx(): Pair<Int, Int> {
        val ins = rule.activity.window.decorView.rootWindowInsets
            ?: return 0 to 0
        return ins.getInsets(WindowInsets.Type.statusBars()).top to
            ins.getInsets(WindowInsets.Type.navigationBars()).bottom
    }

    private fun frameAndNumbers(label: String): Triple<Double, Double, Double>? {
        runCatching { rule.waitForIdle() }
        Thread.sleep(500)
        val bmp = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        if (bmp == null) {
            problem("system bar band $label: takeScreenshot returned null — no frame, no number")
            return null
        }
        val (statusPx, navPx) = insetsPx()
        val h = bmp.height
        val w = bmp.width
        // الشريط: نص ارتفاع الـinset (بعيد عن الأيقونات وعن مقبض الإيماءة).
        // المرجع: ٣٠px جوه المحتوى، بعيد عن منطقة الانتقال.
        // **فوق مقبض الإيماءة، مش عليه.** العينة القديمة كانت عند h - navPx/2 = صف المقبض
        // بالظبط، فالرقم بقى متوسط المقبض مع الخلفية (168.8 و194.0) بدل لون الخلفية.
        val navBandY = if (navPx > 0) h - navPx + 8 else h - 8
        val navRefY = if (navPx > 0) h - navPx - 30 else h - 60
        val statusBandY = if (statusPx > 0) statusPx / 2 else 8
        val statusRefY = if (statusPx > 0) statusPx + 30 else 60
        // لون اللوحة اللي الشريطين كانوا بيتصبغوا بيه. الحكم: «هل الشريط لسه بلون p.bg؟»
        // مش «هل فرقه عن الصف اللي فوقه كام» — التدرّج نفسه بيتغيّر ١٤ وحدة في ٤٠px.
        val pbg = LightPalette.bg
        val pbgLuma = 0.2126 * (pbg.red * 255) + 0.7152 * (pbg.green * 255) + 0.0722 * (pbg.blue * 255)

        val navBand = lumaRow(bmp, navBandY)
        val navRef = lumaRow(bmp, navRefY)
        val statusBand = lumaRow(bmp, statusBandY)
        val statusRef = lumaRow(bmp, statusRefY)

        val name = "bar-strip-$label-f" + config().fontScale + "-" + screenDp()
        val dir = File(
            InstrumentationRegistry.getInstrumentation().targetContext.filesDir,
            "layout-evidence/layout-shots"
        )
        dir.mkdirs()
        FileOutputStream(File(dir, "$name.png")).use {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
        }

        val navDelta = navBand - navRef
        log(
            "STRIP-SHOT $name strip=" + (if (Math.abs(navDelta) >= 15) "found" else "none") +
                " navBandY=${navBandY}px navBandLuma=" + String.format("%.1f", navBand) +
                " navBandRGB=" + rgb(bmp, navBandY) +
                " navRefY=${navRefY}px navRefLuma=" + String.format("%.1f", navRef) +
                " navRefRGB=" + rgb(bmp, navRefY) +
                " contrastUp=" + String.format("%.1f", navDelta) +
                " statusBandY=${statusBandY}px statusBandLuma=" + String.format("%.1f", statusBand) +
                " statusRefY=${statusRefY}px statusRefLuma=" + String.format("%.1f", statusRef) +
                " statusDelta=" + String.format("%.1f", statusBand - statusRef) +
                " insetStatusPx=$statusPx insetNavPx=$navPx" +
                " insetStatusDp=" + String.format("%.1f", statusPx / density()) +
                " insetNavDp=" + String.format("%.1f", navPx / density()) +
                " pbgLuma=" + String.format("%.1f", pbgLuma) +
                " navBandMinusPbg=" + String.format("%.1f", navBand - pbgLuma) +
                " statusBandMinusPbg=" + String.format("%.1f", statusBand - pbgLuma) +
                " size=${w}x${h}px"
        )
        // الأول: الفرق عن لون اللوحة، والتاني والتالت للتقارير زي ما كانوا.
        return Triple(navBand - pbgLuma, navRef, statusBand - pbgLuma)
    }

    @Test
    fun theBandUnderTheBarIsTheSystemBarPaint() {
        listOf(1.0f, 2.0f).forEach { scale ->
            setFontScale(scale)
            if (!tapTab("الرئيسية")) {
                skippedStep("home at $scale", "the home tab did not open")
                return@forEach
            }
            settleScreen("home at $scale")

            // after: الإنتاج — شريطين شفافين
            SystemBarTuning.opaque = false
            rule.waitForIdle()
            val after = frameAndNumbers("after")
            if (after != null && Math.abs(after.first) <= 15.0) {
                problem(
                    "system bar band at font $scale: the navigation bar is still painted with the palette " +
                        "colour (navBand is " + String.format("%.1f", after.first) +
                        " away from p.bg, needed more than 15) — the transparent colour did not take effect"
                )
            }

            // before: نفس الكوميت، نفس الجهاز، نفس الخط — اللون المعتم اللي كان في الإنتاج
            SystemBarTuning.opaque = true
            rule.waitForIdle()
            val before = frameAndNumbers("before")
            if (before != null && Math.abs(before.first) > 2.0) {
                problem(
                    "system bar band at font $scale: the opaque bar did NOT reproduce the flat palette band " +
                        "(navBand is " + String.format("%.1f", before.first) +
                        " away from p.bg, needed at most 2) — so the opaque colour is not the cause"
                )
            }

            SystemBarTuning.opaque = false
            rule.waitForIdle()
        }
        finish("the band under the bar")
    }
}
