package com.drbadr.myclinic

import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * سلكة جملة الطابور: كل مكان بيقول للدكتور **ليه** الكتابة مستنية بيسأل `queuedLabel`.
 *
 * [QueuedLabelTest] بيثبت إن الدالة بتحوّل كود الحصة لجملة صح. مابيثبتش إن الشاشات
 * بتستخدمها: `receiptLine` في حوارات المريض، وحفظ الروشتة، وحفظ الدوا، وشارة المزامنة
 * كانوا لسه بيكتبوا «هيتبعت لما النت يرجع» بإيدهم — فالسحابة تقفل بالحصة والنت سليم،
 * والدكتور يدوّر على عطل في الشبكة مش موجود.
 *
 * فحص ستاتيكي زي [OverlayWiringTest]: بيقرا الكود المصدري، وبيفشل لو الجملة رجعت
 * مكتوبة بإيد في أي ملف تاني. الكومنتات مستثناة — الكومنت مش كلام بيتقال للدكتور.
 */
class QueueLabelWiringTest {

    private fun root(): File {
        val candidates = listOf(File("app/src/main/java"), File("src/main/java"))
        candidates.firstOrNull { it.isDirectory }?.let { return it }
        fail("مش لاقي app/src/main/java من ${File(".").absolutePath}")
        error("unreachable")
    }

    private fun kotlinSources(): List<File> =
        root().walkTopDown().filter { it.isFile && it.name.endsWith(".kt") }.toList()

    /** السطور اللي فيها كود، من غير الكومنتات. */
    private fun codeLines(f: File): List<Pair<Int, String>> = f.readLines()
        .mapIndexed { i, line -> (i + 1) to line }
        .filterNot { (_, line) ->
            val t = line.trimStart()
            t.startsWith("//") || t.startsWith("*") || t.startsWith("/*")
        }

    @Test
    fun noScreenWritesTheNetworkSentenceByHand() {
        // الصيغ اللي بتدّعي إن السبب شبكة. «أول ما النت يرجع» في شارة «مش متصل»
        // مش منها: الفرع ده مابيظهرش غير والشبكة مقطوعة فعلاً.
        val phrases = listOf("هيتبعت لما النت يرجع", "مستنية النت")
        val hits = mutableListOf<String>()
        for (f in kotlinSources()) {
            // Outbox.kt هو مصدر الجملة نفسه: `queuedLabel` بتكتبها في حالة واحدة بس.
            if (f.name == "Outbox.kt") continue
            for ((n, line) in codeLines(f)) {
                if (phrases.any { line.contains(it) }) hits += "${f.path}:$n"
            }
        }
        assertTrue(
            "الجملة اللي بتقول «النت يرجع» لسه مكتوبة بإيد بره queuedLabel: $hits",
            hits.isEmpty()
        )
    }

    @Test
    fun everyScreenThatSaysWhyAWriteIsWaitingAsksTheQueue() {
        val places = listOf(
            "com/drbadr/myclinic/ui/patients/PatientDialogs.kt",
            "com/drbadr/myclinic/ui/prescriptions/PrescriptionForm.kt",
            "com/drbadr/myclinic/ui/settings/SettingsPage.kt",
            "com/drbadr/myclinic/ui/PaymentsScreen.kt",
            "com/drbadr/myclinic/ui/expenses/ExpensesTab.kt"
        )
        for (rel in places) {
            val f = File(root(), rel)
            assertTrue("مش لاقي $rel", f.isFile)
            assertTrue("$rel بيقول سبب الانتظار من غير queuedLabel", f.readText().contains("queuedLabel("))
        }
    }

    @Test
    fun theSyncBadgeSaysTheCloudIsClosedInsteadOfSyncing() {
        val quota = com.drbadr.myclinic.core.syncBadge(true, true, true, 3, "RESOURCE_EXHAUSTED")
        assertTrue(
            "الشارة بتقول «بيزامن» والسحابة مقفولة بالحصة: ${quota.label}",
            !quota.label.contains("بيزامن")
        )
        assertTrue(
            "جسم الشارة مابيقولش إن السبب الحصة اليومية: ${quota.body}",
            quota.body.contains("الحد اليومي")
        )
        val normal = com.drbadr.myclinic.core.syncBadge(true, true, true, 3, null)
        assertTrue(
            "من غير كود فشل، الشارة مارجعتش لسلوكها القديم: ${normal.label}",
            normal.label.contains("بيزامن")
        )
    }
}
