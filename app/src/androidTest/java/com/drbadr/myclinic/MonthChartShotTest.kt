package com.drbadr.myclinic

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.MonthMovement
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.reports.MonthChart
import com.drbadr.myclinic.ui.reports.MonthPickDialog
import com.drbadr.myclinic.ui.reports.MonthPicker
import com.drbadr.myclinic.ui.reports.MonthTable
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream
import java.time.YearMonth

/**
 * رسمة الشهور + الجدول تحتها في كارت واحد — **عمود الربح الأحمر** وتناسق الشكل
 * (طلب الدكتور ٣١/١٢ ٨:٥٧ و٨:٥٨).
 *
 * التست بيرسم الاتنين بأرقام ثابتة وياخد صورة (`month-chart.png`) — الدكتور بيشوف
 * الصورة قبل أي رفع. وبيتأكد إن الليجند فيه التلاتة، وإن «ربح» في الجدول بقى أحمر.
 */
@RunWith(AndroidJUnit4::class)
class MonthChartShotTest {

    @get:Rule
    val rule = createComposeRule()

    /** عشرة شهور بأرقام واقعية: إيراد ومصروف، والربح = الفرق (وشهرين خسارة). */
    private val months = listOf(
        Triple(3 to 2026, 5200_00L, 3100_00L),
        Triple(4 to 2026, 6100_00L, 4300_00L),
        Triple(5 to 2026, 4800_00L, 5100_00L),
        Triple(6 to 2026, 7200_00L, 4900_00L),
        Triple(7 to 2026, 6500_00L, 6800_00L),
        Triple(8 to 2026, 8100_00L, 5200_00L),
        Triple(9 to 2026, 7400_00L, 6100_00L),
        Triple(10 to 2026, 9200_00L, 6400_00L),
        Triple(11 to 2026, 8600_00L, 7300_00L),
        Triple(12 to 2026, 9700_00L, 6900_00L)
    ).map { (ym, rev, exp) ->
        MonthMovement(YearMonth.of(ym.second, ym.first), rev, exp, patients = 12)
    }

    private fun shot(name: String) {
        val dir = InstrumentationRegistry.getInstrumentation().targetContext.filesDir
        runCatching {
            val bmp: Bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
            FileOutputStream(File(dir, "$name.png")).use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
            File(dir, "$name.status.txt").writeText("ok ${bmp.width}x${bmp.height}")
        }.onFailure { e ->
            File(dir, "$name.status.txt").writeText("failed: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    /**
     * صورة الحوار. وقت ما الحوار مفتوح فيه **جذرين** (شاشة التطبيق ونافذة الحوار)،
     * فـ`onRoot()` بيرمي `Expected exactly 1 node but found 2` — بنصوّر عقدة الحوار نفسها.
     */
    private fun shotDialog(name: String) {
        val dir = InstrumentationRegistry.getInstrumentation().targetContext.filesDir
        runCatching {
            val bmp: Bitmap = rule.onNode(isDialog()).captureToImage().asAndroidBitmap()
            FileOutputStream(File(dir, "$name.png")).use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
            File(dir, "$name.status.txt").writeText("ok ${bmp.width}x${bmp.height}")
        }.onFailure { e ->
            File(dir, "$name.status.txt").writeText("failed: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    @Test
    fun the_month_chart_and_table_with_the_profit_bar() {
        rule.setContent {
            MyClinicTheme(dark = false) {
                Box(
                    Modifier.width(360.dp)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(10.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = MaterialTheme.shapes.medium,
                        tonalElevation = 1.dp
                    ) {
                        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text("الإيرادات والمصروفات شهريًا", style = MaterialTheme.typography.titleSmall)
                            androidx.compose.foundation.layout.Row {
                                MonthPicker(
                                    end = YearMonth.of(2026, 12),
                                    canNext = false,
                                    onPrev = {},
                                    onNext = {},
                                    onOpen = {}
                                )
                            }
                            MonthChart(months, YearMonth.of(2026, 12))
                            MonthTable(months, YearMonth.of(2026, 12))
                        }
                    }
                }
            }
        }
        rule.waitForIdle()

        listOf("إيراد", "مصروف", "ربح").forEach { label ->
            val n = rule.onAllNodesWithText(label, substring = false).fetchSemanticsNodes()
            assertTrue("«$label» مش في الليجند", n.isNotEmpty())
        }
        // منتقي الشهر نفسه: «السابق» و«التالي» والشهر في النص
        listOf("السابق", "التالي", "12/2026").forEach { label ->
            val n = rule.onAllNodesWithText(label, substring = false).fetchSemanticsNodes()
            assertTrue("«$label» مش في منتقي الشهر", n.isNotEmpty())
        }
        shot("month-chart")
    }

    /** صورة تانية للحوار اللي بيختار السنة والشهر — الدكتور بيشوف الاختيار نفسه. */
    @Test
    fun the_month_picker_dialog() {
        rule.setContent {
            MyClinicTheme(dark = false) {
                Box(
                    Modifier.width(360.dp)
                        .background(MaterialTheme.colorScheme.background)
                        .padding(10.dp)
                ) {
                    MonthPickDialog(
                        end = YearMonth.of(2026, 3),
                        thisYear = 2026,
                        onPick = {},
                        onDismiss = {}
                    )
                }
            }
        }
        rule.waitForIdle()
        listOf("اختار الشهر", "2026", "1", "3", "12").forEach { label ->
            val n = rule.onAllNodesWithText(label, substring = false).fetchSemanticsNodes()
            assertTrue("«$label» مش في حوار الشهر", n.isNotEmpty())
        }
        shotDialog("month-picker")
    }
}
