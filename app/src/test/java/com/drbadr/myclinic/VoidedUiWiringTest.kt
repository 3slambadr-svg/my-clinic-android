package com.drbadr.myclinic

import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * الفحص الستاتيكي للوصل في الشاشات: «ملغاة» بتتكتب على السطر، والعدّادات مابتعدّهاش.
 *
 * زي [HomeQueueWiringTest]: بيقرا الملف المصدري، من غير أندرويد ومن غير شبكة. الفحص
 * بيفشل لو النداء اتشال — مش لو الملف اتعمله reformat.
 *
 * السبب: الرقم اللي الدكتور بيشوفه. دفعة ملغاة كانت بتترسم بمبلغها في تاب المدفوعات
 * وفي شاشة المدفوعات وفي تقرير الفترة، ومجموعها مش محسوب (المجاميع بتستثنيها) — يعني
 * «٣ دفعات» وجنبها مجموع دفعتين، من غير أي كلمة تقول ليه.
 */
class VoidedUiWiringTest {

    private fun source(rel: String): String {
        for (c in listOf(rel, "app/$rel")) {
            val f = File(c)
            if (f.isFile) return f.readText()
        }
        fail("مش لاقي $rel من ${File(".").absolutePath}")
        error("unreachable")
    }

    private fun main(rel: String) = source("src/main/java/com/drbadr/myclinic/" + rel)

    @Test
    fun `the payments screen marks a voided payment and counts only the live ones`() {
        val src = main("ui/PaymentsScreen.kt")
        assertTrue("السطر بيقول ملغاة", src.contains("if (pay.isVoided) \" · ملغاة\" else \"\""))
        assertTrue(
            "العدّاد بيسيب الملغاة بره",
            src.contains("Ar.paymentsRecorded(rows.count { !it.second.isVoided })")
        )
    }

    @Test
    fun `the patient file marks a voided payment and its tab counter skips it`() {
        val src = main("ui/patients/PatientTabs.kt")
        assertTrue(src.contains("if (p.isVoided) \" · ملغاة\" else \"\""))
        assertTrue(src.contains("pays.count { !it.isVoided }"))
    }

    @Test
    fun `todays payments on the accounts screen mark a voided payment`() {
        val src = main("ui/AccountsScreen.kt")
        assertTrue(src.contains("if (pay.isVoided) \" · ملغاة\" else \"\""))
    }

    @Test
    fun `the period payments table marks a voided row and counts only the live ones`() {
        val src = main("ui/reports/ReportCards.kt")
        assertTrue(src.contains("if (pay.isVoided) \" · ملغاة\" else \"\""))
        assertTrue(src.contains("val live = sorted.count { !it.isVoided }"))
        assertTrue("الزرار بيقول العدد الحقيقي", src.contains("شوف كل \$live دفعة"))
    }

    @Test
    fun `the backup still writes the void fields and the restore now reads them`() {
        assertTrue(
            "الكاتب بيكتب voidedAt",
            main("core/Drive.kt").contains("pay.voidedAt?.let { o.put(\"voidedAt\", it.toString()) }")
        )
        val restore = main("core/BackupRestore.kt")
        assertTrue("القاري موجود", restore.contains("fun voidedOf(o: JSONObject)"))
        assertTrue("وبيوصل للدفعة", restore.contains("voidedAt = voided.first"))
        assertTrue("و«سجّلها» بيتقري بالاسم اللي الكاتب بيكتبه", restore.contains("recordedBy = recordedByOf(o)"))
    }

    @Test
    fun `a miss goes through the core rule and the undo clears the roll mark`() {
        // **الإجراءات انتقلت لـ`ui/HomeActions.kt`** (١/١): الشاشتين بتنادي نفس الدالة،
        // والفحص بيتحاكم على مكان القاعدة الواحد.
        val src = main("ui/HomeActions.kt")
        assertTrue(
            "«لم يحضر» بينادي `followUpAfterMiss`",
            src.contains("followUpAfterMiss(f, today, Instant.now())")
        )
        val restored = src.indexOf("FollowUp.RESTORED")
        assertTrue("مفيش سطر الرجوع", restored >= 0)
        val block = src.substring(restored, minOf(src.length, restored + 700))
        assertTrue("«رجّعه النهاردة» لازم يشيل rolledAt", block.contains("rolledAt = null"))
    }
}
