package com.drbadr.myclinic

import com.drbadr.myclinic.core.DentalArch
import com.drbadr.myclinic.core.DentalRecord
import com.drbadr.myclinic.core.ToothPlanStep
import com.drbadr.myclinic.core.ToothCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

/**
 * خريطة الأسنان وخطة العلاج — الموديل والتسلسل، من غير فايربيج ولا جهاز.
 *
 * اللي بيتثبت هنا هو اللي الشاشة والكتابة بيعتمدوا عليه: السجل بيروح وييجي من
 * المستند زي ما هو، والسن المختارة بتحتفظ بتاريخها، والخطوة اللي خلصت بترفع النسبة،
 * والمريض اللي لسه مالوش `dental` بيفتح على سجل فاضي من غير كراش.
 */
class DentalRecordTest {

    private val t1 = Instant.parse("2027-01-01T09:00:00Z")
    private val t2 = Instant.parse("2027-01-02T10:30:00Z")
    private val t3 = Instant.parse("2027-01-03T11:00:00Z")

    // ------------------------------------------------------------------ التسلسل

    @Test
    fun aRecordSurvivesTheRoundTripToTheDocument() {
        val record = DentalRecord.EMPTY
            .withTooth(18, ToothCondition.CARIES, "وجع بارد", t1)
            .withTooth(18, ToothCondition.FILLING, "اتحشى كومبوزيت", t2)
            .withTooth(46, ToothCondition.ROOT, "عصب", t3)
            .addStep("حشو ١٨", at = t1, tooth = 18, id = "s1")
            .withStep("s1", done = true, at = t2)
            .addStep("تركيبة ٤٦", at = t2, tooth = 46, id = "s2")
            .copy(updatedBy = "uid-doctor")

        val back = DentalRecord.fromMap(record.toMap())

        assertEquals("الحالات زي ما هي", record.teeth, back.teeth)
        assertEquals("الخطة زي ما هي", record.plan, back.plan)
        assertEquals(record.updatedAt, back.updatedAt)
        assertEquals("uid-doctor", back.updatedBy)
        assertEquals("مفيش حاجة مش مفهومة", 0, back.unreadable)
        assertEquals("السجل بيرجع بنفس الترتيب", 2, back.tooth(18).history.size)
        assertEquals(ToothCondition.FILLING, back.tooth(18).state)
        assertEquals("اتحشى كومبوزيت", back.tooth(18).note)
    }

    @Test
    fun theWrittenMapCarriesOnlyTheDentalField() {
        val record = DentalRecord.EMPTY
            .withTooth(11, ToothCondition.CROWN, "", t1)
            .addStep("تركيبة", at = t1, tooth = 11, id = "s1")
        val map = record.toMap()
        assertEquals(
            "الحقل اللي بيتكتب على المستند هو `dental` وبس — مفيش فلوس ولا اسم",
            setOf("teeth", "plan", "updatedAt"),
            map.keys
        )
        assertEquals("dental", DentalRecord.FIELD)
        @Suppress("UNCHECKED_CAST")
        val teeth = map["teeth"] as Map<String, Any?>
        assertEquals("المفتاح نص (فايربيج) والرقم هو رقم السن", setOf("11"), teeth.keys)
        @Suppress("UNCHECKED_CAST")
        val one = teeth["11"] as Map<String, Any?>
        assertEquals("crown", one["state"])
    }

    // ------------------------------------------------------------------ السن المختارة

    @Test
    fun changingAToothKeepsEveryEarlierStateInItsHistory() {
        var record = DentalRecord.EMPTY
        record = record.withTooth(36, ToothCondition.CARIES, "تسوس سطحي", t1)
        record = record.withTooth(36, ToothCondition.FILLING, "اتحشى", t2)

        val tooth = record.tooth(36)
        assertEquals(ToothCondition.FILLING, tooth.state)
        assertEquals("اتحشى", tooth.note)
        assertEquals("كل تغيير سطر", 2, tooth.history.size)
        assertEquals(ToothCondition.CARIES, tooth.history[0].state)
        assertEquals(t1, tooth.history[0].at)
        assertEquals(ToothCondition.FILLING, tooth.history[1].state)
        assertEquals(t2, tooth.history[1].at)
    }

    @Test
    fun savingTheSameStateAndNoteAgainWritesNoNewHistoryLine() {
        val once = DentalRecord.EMPTY.withTooth(36, ToothCondition.CARIES, "تسوس", t1)
        val again = once.withTooth(36, ToothCondition.CARIES, "تسوس", t2)
        assertSame("مفيش تغيير = نفس النسخة، مفيش كتابة", once, again)
        assertEquals(1, again.tooth(36).history.size)
    }

    @Test
    fun aToothOutsideTheFdiNumberingIsRefusedNotStored() {
        val record = DentalRecord.EMPTY.withTooth(99, ToothCondition.CARIES, "؟", t1)
        assertTrue("السن ٩٩ مش في الخريطة", record.teeth.isEmpty())
        assertNull(DentalArch.offsetY(99))
    }

    // ------------------------------------------------------------------ خطة العلاج

    @Test
    fun completingAStepRaisesTheBarAndClearingItPutsItBack() {
        var record = DentalRecord.EMPTY
            .addStep("حشو ١٨", at = t1, tooth = 18, id = "s1")
            .addStep("تنظيف", at = t1, id = "s2")

        assertEquals(0f, record.ratio, 0.0001f)
        assertEquals(0, record.doneCount)

        record = record.withStep("s1", done = true, at = t2)
        assertEquals("نص الخطة", 0.5f, record.ratio, 0.0001f)
        assertEquals(1, record.doneCount)
        assertEquals(t2, record.plan.first { it.id == "s1" }.doneAt)

        record = record.withStep("s1", done = false, at = t3)
        assertEquals(0f, record.ratio, 0.0001f)
        assertNull("الرجوع بيفضّي وقت الإنجاز", record.plan.first { it.id == "s1" }.doneAt)
    }

    @Test
    fun aStepIsTheOneWithItsIdEvenAfterTheOrderChanges() {
        val record = DentalRecord.EMPTY
            .addStep("أول", at = t1, id = "a")
            .addStep("تاني", at = t1, id = "b")
        val done = record.withStep("b", done = true, at = t2)
        assertEquals(
            listOf("a" to false, "b" to true),
            done.plan.map { it.id to it.done }
        )
    }

    @Test
    fun aStepWithNoTitleIsNotAStepAndAnUnknownToothIsNotAttached() {
        val record = DentalRecord.EMPTY
            .addStep("   ", at = t1, id = "x")
            .addStep("تنظيف", at = t1, tooth = 77, id = "y")
        assertEquals(1, record.plan.size)
        assertEquals("السن اللي بره الترقيم بيسيب الخطوة من غير سنة", 0, record.plan[0].tooth)
        assertEquals("الخطة خلصت؟ لأ", 0f, record.ratio, 0.0001f)
    }

    @Test
    fun aFullPlanReadsAsOneHundredPercent() {
        val record = DentalRecord.EMPTY
            .addStep("أ", at = t1, id = "a")
            .withStep("a", done = true, at = t2)
        assertEquals(1f, record.ratio, 0.0001f)
        assertEquals(1, record.doneCount)
    }

    // ------------------------------------------------------------------ مريض بلا خريطة

    @Test
    fun aPatientWithNoDentalFieldOpensAsAnEmptyChart() {
        val cases = listOf(
            "الحقل مش موجود خالص" to null,
            "مستند فاضي" to emptyMap<String, Any?>(),
            "خريطة فاضية" to mapOf("teeth" to emptyMap<String, Any?>(), "plan" to emptyList<Any?>()),
            "نوع غلط (نص بدل خريطة)" to "dental"
        )
        for ((why, raw) in cases) {
            val record = DentalRecord.fromMap(raw)
            assertEquals(why + ": مفيش أسنان", 0, record.teeth.size)
            assertEquals(why + ": مفيش خطة", 0, record.plan.size)
            assertEquals(why + ": النسبة صفر", 0f, record.ratio, 0.0001f)
            assertEquals(why + ": مفيش حاجة مش مفهومة", 0, record.unreadable)
            assertEquals(why + ": السن بترجع سليمة", ToothCondition.HEALTHY, record.tooth(18).state)
        }
        // والسجل الفاضي بيتكتب من غير ما يقع: خريطة أسنان فاضية مستند صالح.
        val map = DentalRecord.EMPTY.toMap()
        assertTrue(map["teeth"] is Map<*, *>)
        assertTrue(map["plan"] is List<*>)
    }

    @Test
    fun aConditionTheAppDoesNotKnowIsCountedAndNotDrawnAsHealthy() {
        val raw = mapOf(
            "teeth" to mapOf(
                "18" to mapOf("state" to "implant", "note" to ""),
                "99" to mapOf("state" to "caries"),
                "17" to mapOf("state" to "caries", "note" to "سليم"),
                "16" to mapOf(
                    "state" to "caries",
                    "history" to listOf(mapOf("at" to "مش تاريخ", "state" to "caries"))
                )
            ),
            "plan" to listOf(
                mapOf("id" to "", "title" to "بلا معرّف"),
                mapOf("id" to "ok", "title" to "شغل", "tooth" to 18, "done" to true)
            )
        )
        val record = DentalRecord.fromMap(raw)
        assertEquals("السنة اللي حالتها مش معروفة مابتترسمش", null, record.teeth[18])
        assertEquals("السن بره الترقيم مابيتخزنش", null, record.teeth[99])
        assertEquals("اللي مفهوم بيتقرا عادي", ToothCondition.CARIES, record.teeth[17]?.state)
        assertEquals("السطر اللي تاريخه مش مفهوم بيتشال", 0, record.teeth[16]?.history?.size)
        assertEquals("خطوة بلا معرّف مش خطوة", 1, record.plan.size)
        assertEquals("ok", record.plan[0].id)
        assertEquals("كل واحدة من دول اتعدّت", 4, record.unreadable)
    }

    @Test
    fun aToothNumberWrittenInArabicDigitsStillReads() {
        // تليفون بلغته ar-EG: مفتاح «١٨» بأرقام عربية لازم يتقرا ١٨ مش يتشال.
        val raw = mapOf("teeth" to mapOf("\u0661\u0668" to mapOf("state" to "caries")))
        val record = DentalRecord.fromMap(raw)
        assertEquals(ToothCondition.CARIES, record.teeth[18]?.state)
        assertEquals("مش حالة غلط — رقم مقروء", 0, record.unreadable)
    }

    @Test
    fun anUnreadableCountIsNeverWrittenBackToTheDocument() {
        val raw = mapOf("teeth" to mapOf("18" to mapOf("state" to "implant")))
        val record = DentalRecord.fromMap(raw)
        assertEquals(1, record.unreadable)
        val map = record.toMap()
        assertEquals("العدّاد للشاشة بس", setOf("teeth", "plan"), map.keys)
    }

    // ------------------------------------------------------------------ الانحناء والترتيب

    @Test
    fun theArchIsTheModelsOrderAndCurve() {
        assertEquals(
            listOf(18, 17, 16, 15, 14, 13, 12, 11, 21, 22, 23, 24, 25, 26, 27, 28),
            DentalArch.UPPER
        )
        assertEquals(
            listOf(48, 47, 46, 45, 44, 43, 42, 41, 31, 32, 33, 34, 35, 36, 37, 38),
            DentalArch.LOWER
        )
        assertEquals("٣٢ سنة", 32, DentalArch.ALL.size)
        assertEquals("مفيش رقم مكرر", 32, DentalArch.ALL.toSet().size)

        assertEquals("الطرف", 9, DentalArch.curve(0))
        assertEquals("النص", 0, DentalArch.curve(7))
        assertEquals("الطرف التاني", 9, DentalArch.curve(15))

        assertEquals("فوق: موجب", 9, DentalArch.offsetY(18))
        assertEquals("فوق: النص صفر", 0, DentalArch.offsetY(11))
        assertEquals("تحت: سالب", -9, DentalArch.offsetY(48))
        assertEquals("تحت: النص صفر", 0, DentalArch.offsetY(41))
        assertNotNull(DentalArch.offsetY(28))
    }

    // --------------------------------------------------- خطة بتتولّد من الأسنان

    @Test
    fun aTreatmentPlanIsGeneratedFromTheTeethThatNeedWork() {
        // قرار الدكتور: «خطة العلاج تتولّد من أسنانه، وفيه زرار أضف خطوة كمان».
        val record = DentalRecord.EMPTY
            .withTooth(18, ToothCondition.CARIES, "", t1)
            .withTooth(46, ToothCondition.ROOT, "عصب", t1)
            .withTooth(11, ToothCondition.HEALTHY, "", t1)

        val generated = record.generatedPlan()

        assertEquals("كل سن مش سليمة = خطوة، والسليمة مالهاش خطوة", 2, generated.size)
        assertEquals(listOf(18, 46), generated.map { it.tooth })
        assertEquals("علاج تسوس سنة 18", generated[0].title)
        assertEquals("علاج عصب سنة 46", generated[1].title)
        assertEquals("الـid ثابت عشان «خلصت» تروح لنفس الخطوة", DentalRecord.autoId(18), generated[0].id)
        assertTrue("خطوة مولّدة", DentalRecord.isAutoStep(generated[0].id))
        assertTrue("مش بتتعلّم خلصت لوحدها", generated.none { it.done })
    }

    @Test
    fun aToothThatAlreadyHasAStepIsNotDuplicated() {
        val record = DentalRecord.EMPTY
            .withTooth(18, ToothCondition.CARIES, "", t1)
            .addStep("حشو ١٨", at = t1, tooth = 18, id = "s1")

        val generated = record.generatedPlan()

        assertEquals("السن اللي ليه خطوة في الخطة مابيتكررش", 0, generated.size)
        assertEquals("withGeneratedPlan مابيزودش حاجة", record.plan, record.withGeneratedPlan().plan)
    }

    @Test
    fun theGeneratedPlanCanBeCompletedAndSurvivesTheRoundTrip() {
        val shown = DentalRecord.EMPTY
            .withTooth(36, ToothCondition.FILLING, "", t1)
            .withGeneratedPlan()
        assertEquals(1, shown.plan.size)
        val id = shown.plan[0].id

        val done = shown.withStep(id, done = true, at = t2)
        assertEquals("الخطوة المولّدة خلصت", true, done.plan[0].done)
        assertEquals("النسبة بقت ١٠٠٪", 1f, done.ratio)

        val back = DentalRecord.fromMap(done.toMap())
        assertEquals("الخطوة رجعت من المستند زي ما هي", done.plan, back.plan)
        assertEquals("مفيش توليد تاني بعد ما اتخزنت", back.plan, back.withGeneratedPlan().plan)
    }

    @Test
    fun aPatientWithNoDentalRecordGetsNoGeneratedSteps() {
        assertEquals("مريض جديد مالوش خريطة = مفيش خطة مولّدة", 0, DentalRecord.EMPTY.generatedPlan().size)
        assertEquals(0, DentalRecord.EMPTY.withGeneratedPlan().plan.size)
    }

    @Test
    fun sanitizeDropsWhatCannotBeStoredAndKeepsTheRest() {
        val dirty = DentalRecord(
            teeth = mapOf(18 to DentalRecord.EMPTY.tooth(18), 99 to DentalRecord.EMPTY.tooth(18)),
            plan = listOf(
                ToothPlanStep(id = "a", title = "  حشو  ", tooth = 99),
                ToothPlanStep(id = "b", title = "   ")
            )
        )
        val clean = dirty.sanitized()
        assertEquals("السن الغلط بيتشال", setOf(18), clean.teeth.keys)
        assertEquals("العنوان بيتقصّ، والخطوة الفاضية بتتشال", 1, clean.plan.size)
        assertEquals("حشو", clean.plan[0].title)
        assertEquals("سنة الخطوة الغلط بتصفر", 0, clean.plan[0].tooth)
    }
}
