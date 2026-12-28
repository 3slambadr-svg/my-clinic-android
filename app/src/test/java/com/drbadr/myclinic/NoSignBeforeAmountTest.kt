package com.drbadr.myclinic

import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * حارس على الكود نفسه: مفيش ملف في التطبيق بيحط «+» أو «−» قبل مبلغ، وكل شاشة
 * فيها رقم ممكن يطلع سالب عدّت على الكلمة اللي بتقول اتجاهه.
 *
 * `MoneyWordingTest` بيثبت إن الدوال مابتطلعش علامة، لكنه مايمنعش شاشة جديدة تكتب
 * `"−" + Fmt.money(x)` بنفسها — وده اللي كان بيحصل في تسع مواضع. الفحص ده بيقرا
 * الشجرة كلها (ستاتيكي، من غير أندرويد) وبيسقط بأسماء الملفات والسطور.
 */
class NoSignBeforeAmountTest {

    private fun root(): File {
        for (c in listOf("src/main/java/com/drbadr/myclinic", "app/src/main/java/com/drbadr/myclinic")) {
            val f = File(c)
            if (f.isDirectory) return f
        }
        fail("مش لاقي مجلد الكود من ${File(".").absolutePath}")
        error("unreachable")
    }

    private fun source(rel: String): String {
        for (c in listOf(rel, "app/$rel")) {
            val f = File(c)
            if (f.isFile) return f.readText()
        }
        fail("مش لاقي $rel من ${File(".").absolutePath}")
        error("unreachable")
    }

    // علامة لوحدها في نص: «+» أو «−». (الشرطة العادية («-») مش داخلة: بتتستخدم في
    // مفاتيح زي «month-2026-12» و`replace("-", "")`، مش قبل مبلغ.)
    // و«−» الملزوقة بكلمة «خصم» في أي ناحية: «خصم − 100» و«الخدمات 1,000 − خصم 200».
    private val banned = listOf(
        Regex("\"[+−]\""),
        Regex("\"\\s*[−-]\\s*خصم"),
        Regex("\"خصم\\s*[−-]")
    )

    @Test
    fun noFilePutsASignInFrontOfAnAmount() {
        val hits = ArrayList<String>()
        val base = root()
        base.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { f ->
            val rel = f.relativeTo(base).path
            f.readLines().forEachIndexed { i, line ->
                if (banned.any { it.containsMatchIn(line) }) {
                    hits.add(rel + ":" + (i + 1) + "  " + line.trim())
                }
            }
        }
        assertTrue("علامة قبل مبلغ في:\n" + hits.joinToString("\n"), hits.isEmpty())
    }

    /**
     * السلكة مش السلوك بس: كل شاشة فيها مبلغ ممكن يطلع سالب لازم تعدّي على الكلمة
     * اللي بتقول اتجاهه — مش كفاية إن الدالة موجودة ومتحانة، زي `rolloverDue` اللي
     * كان مكتوب ومتحان ومحدش بينادي عليه.
     */
    @Test
    fun everyScreenThatCanShowANegativeGoesThroughAWord() {
        val needs = mapOf(
            "src/main/java/com/drbadr/myclinic/core/ReminderWorker.kt" to listOf("Money.netText("),
            "src/main/java/com/drbadr/myclinic/ui/reports/ReportCards.kt" to listOf("Money.netText(", "\"مردود \""),
            "src/main/java/com/drbadr/myclinic/ui/reports/ReportBlocks.kt" to listOf("\"خسارة \""),
            "src/main/java/com/drbadr/myclinic/ui/patients/PatientTabs.kt" to listOf("Money.visitNetText("),
            "src/main/java/com/drbadr/myclinic/ui/supplies/SupplyRow.kt" to listOf("Money.storeLeftText(")
        )
        for ((file, needles) in needs) {
            val src = source(file)
            for (needle in needles) {
                assertTrue("$file لازم ينادي $needle", src.contains(needle))
            }
        }
    }
}
