package com.drbadr.myclinic

import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.PlanStep
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.planFields
import com.drbadr.myclinic.core.planOrdered
import com.drbadr.myclinic.core.planRatioOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.time.Instant

/**
 * خطة العلاج في ملف المريض.
 *
 * الكارت كان بيقول «مفيش خطة علاج مسجلة» و٠٪ لكل مريض للأبد، لأن الشاشة كانت بتكتب
 * `val plan: List<PlanStep> = emptyList()` بالإيد — مفيش موديل ولا قراية ولا كتابة.
 * الفحص هنا بيقيس تلات حاجات: القراية والكتابة والنسبة (على [DemoRepo]، من غير
 * سحابة)، وإن الشاشة نفسها بقت بتقرا من المستودع مش من قايمة مكتوبة بالإيد.
 */
class TreatmentPlanTest {

    private fun repo() = DemoRepo(canBrowsePatients = true)

    @Test
    fun `الخطة بتتقرا من ملف المريض`() {
        val r = repo()
        val steps = r.planStepsOf("p1")
        assertEquals(4, steps.size)
        // الخطوات اللي لسه ما تمتش الأول (الأقدم أولًا)، واللي تمت في الآخر.
        assertFalse(steps.first().done)
        assertTrue(steps.last().done)
        assertEquals(25, (planRatioOf(steps) * 100).toInt())
        // مريض مالهوش خطة = قايمة فاضية، مش خطأ.
        assertTrue(r.planStepsOf("p2").isEmpty())
        assertEquals(0f, planRatioOf(emptyList()), 0.0001f)
    }

    @Test
    fun `إضافة خطوة بتظهر في الخطة وتتزامن مع المريض`() {
        val r = repo()
        val before = r.planStepsOf("p1").size
        val step = PlanStep(
            id = "pl-new",
            patientId = "p1",
            tooth = 24,
            serviceId = "s2",
            serviceName = "حشو",
            addedAt = Instant.now(),
            note = "بعد التنظيف"
        )
        val receipt = r.addPlanStep(step)
        assertTrue("الكتابة لازم تروح للمريض نفسه", receipt.collection == "patients")
        val after = r.planStepsOf("p1")
        assertEquals(before + 1, after.size)
        val added = after.first { it.id == "pl-new" }
        assertEquals(24, added.tooth)
        assertEquals("حشو", added.serviceName)
        assertEquals("بعد التنظيف", added.note)
        // والخطة بتوصل مع صف المريض نفسه — نفس القراية اللي الشاشة بتقراها.
        assertEquals(after.size, r.patient("p1")?.plan?.size)
    }

    @Test
    fun `دوسة على الخطوة بتعلّمها تمت وبترجّعها`() {
        val r = repo()
        val at = Instant.now()
        r.setPlanStepDone("pl1", true, at)
        val done = r.planStepsOf("p1").first { it.id == "pl1" }
        assertTrue(done.done)
        assertNotNull(done.doneAt)

        r.setPlanStepDone("pl1", false, at)
        val back = r.planStepsOf("p1").first { it.id == "pl1" }
        assertFalse(back.done)
        assertNull("الترجيع بيشيل تاريخ التنفيذ", back.doneAt)
    }

    @Test
    fun `خطوة مش موجودة مابتتعدلش`() {
        val r = repo()
        assertEquals(WriteState.FAILED, r.setPlanStepDone("مش-موجودة", true, Instant.now()).state)
    }

    @Test
    fun `الخطوة العامة مالهاش سن في المستند`() {
        val general = PlanStep("pl-g", "p1", null, "s1", "كشف", false, Instant.now())
        val fields = planFields(listOf(general)).first()
        assertFalse("غياب الحقل هو اللي بيقول «عامة»", fields.containsKey("tooth"))
        assertEquals("كشف", fields["serviceName"])

        val onTooth = planFields(listOf(general.copy(tooth = 36))).first()
        assertEquals(36, onTooth["tooth"])
    }

    @Test
    fun `الترتيب بيقدّم اللي لسه ما تمش`() {
        val t = Instant.now()
        val ordered = planOrdered(
            listOf(
                PlanStep("b", "p", null, "", "تمت", true, t.minusSeconds(60)),
                PlanStep("a", "p", null, "", "لسه", false, t.minusSeconds(120)),
                PlanStep("c", "p", null, "", "لسه كمان", false, t.minusSeconds(30))
            )
        )
        assertEquals(listOf("a", "c", "b"), ordered.map { it.id })
    }

    // ---- السلكة: الشاشة بتقرا من المستودع، مش من قايمة مكتوبة بالإيد ----

    private fun source(rel: String): String {
        val candidates = listOf(rel, "app/$rel")
        for (c in candidates) {
            val f = File(c)
            if (f.isFile) return f.readText()
        }
        fail("مش لاقي $rel من ${File(".").absolutePath}")
        error("unreachable")
    }

    private fun flat(s: String): String = s.replace(Regex("\\s+"), " ").trim()

    @Test
    fun `الشاشة مابتكتبش خطة فاضية بالإيد`() {
        val screen = flat(
            source("src/main/java/com/drbadr/myclinic/ui/themed/ThemedPatientFileScreen.kt")
        )
        assertFalse(
            "الخطة الفاضية المكتوبة بالإيد هي العيب اللي الملف ده اتكتب عشانه",
            screen.contains("val plan: List<PlanStep> = emptyList()")
        )
        assertTrue("الشاشة لازم تقرا خطة المريض من المستودع", screen.contains("repo.planStepsOf(patientId)"))
        assertTrue("وفيها زر إضافة جوه الكارت", screen.contains("+ أضف للخطة"))
        assertTrue("والدوسة على الخطوة بتعلّمها تمت", screen.contains("setPlanStepDone("))
    }

    @Test
    fun `الخطة بتتكتب وتتقرا في نفس الحقل على مستند المريض`() {
        val repo = flat(source("src/main/java/com/drbadr/myclinic/core/FirestoreRepo.kt"))
        assertTrue(
            "الكتابة لازم تروح لـdental.plan على مستند المريض",
            repo.contains("\"dental\" to mapOf(\"plan\" to planFields(")
        )
        assertTrue("والقراءة من نفس الحقل", repo.contains("plan = planOf(f.any(\"dental\"))"))
        // **تعديل الخطة مابيطلعش تنبيه** (قرار ٢/١): الكتابة بتعدّي بـ`alert = false`،
        // وأي تعديل تاني على ملف المريض بيفضل ينبّه زي ما هو.
        assertTrue(
            "كتابة الخطة لازم تكون من غير تنبيه تعديل ملف",
            repo.contains("alert = false")
        )
        val writeFn = repo.substringAfter("private fun alertable(").substringBefore("private fun write(")
        assertTrue(
            "التنبيه بيتشال لما alert=false مش لما المجموعة تختلف",
            writeFn.contains("if (alert && collection in ALERT_COLLECTIONS)")
        )
    }

    @Test
    fun `الخطة بتتحفظ في النسخة الاحتياطية وبترجع مع المريض`() {
        val drive = flat(source("src/main/java/com/drbadr/myclinic/core/Drive.kt"))
        assertTrue("النسخة بتحمل dental.plan", drive.contains("o.put(\"dental\""))
        val restore = flat(source("src/main/java/com/drbadr/myclinic/core/BackupRestore.kt"))
        assertTrue("والاسترجاع بيرجّعها مع المريض", restore.contains("plan = planOf(o.optJSONObject(\"dental\"))"))
    }
}
