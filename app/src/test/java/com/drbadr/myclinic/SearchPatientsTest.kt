package com.drbadr.myclinic

import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PatientSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * بحث الشريط العلوي: المرضى بس، وبالهجاء اللي الدكتور بيكتب بيه.
 *
 * التلات حالات اللي طلبها بالنص، كل واحدة في الاتجاهين (الاسم متسجل بالهمزة والبحث
 * من غيرها، والعكس):
 *   - همزة: «احمد» يلاقي «أحمد»
 *   - تاء مربوطة: «فاطمه» تلاقي «فاطمة»
 *   - «ال» التعريف: «الحسن» يلاقي «حسن»، و«حسن» يلاقي «الحسن»
 *
 * وباقي الشاشة بتقيس حاجة واحدة كمان: البحث مابيرجّعش غير مرضى. الدوا مكانه بحث
 * الروشتة، والحجز مكانه شاشته، والمصروف شاشته — مفيش ولا واحد فيهم بيطلع نتيجة هنا.
 *
 * الاختبارات دي بتقيس `PatientSearch` نفسها — الدالة اللي `Shell.kt` بينادي عليها
 * في الهيدر — مش نسخة تانية من المطابقة.
 */
class SearchPatientsTest {

    private val ahmedWithHamza = Patient("s1", "أحمد محمود", "01000000101")
    private val ahmedPlain = Patient("s2", "احمد محمود", "01000000102")
    private val fatmaMarbuta = Patient("s3", "فاطمة السيد", "01000000103")
    private val fatmaHeh = Patient("s4", "فاطمه السيد", "01000000104")
    private val hasanPlain = Patient("s5", "حسن علي", "01000000105")
    private val hasanWithAl = Patient("s6", "الحسن علي", "01000000106")
    private val karim = Patient("s7", "كريم عبد الله", "01000000107")

    private val all = listOf(
        ahmedWithHamza, ahmedPlain, fatmaMarbuta, fatmaHeh, hasanPlain, hasanWithAl, karim
    )

    // ---------- الهمزة ----------

    @Test
    fun `alef without hamza finds the name written with hamza`() {
        val r = PatientSearch.patients(all, "احمد")
        assertTrue("«احمد» لازم يلاقي «أحمد محمود»", r.contains(ahmedWithHamza))
        assertEquals("واللي متسجل من غير همزة كمان — الاتنين نفس الاسم", 2, r.size)
    }

    @Test
    fun `hamza in the query finds the name written without it`() {
        assertTrue(
            "«أحمد» لازم يلاقي «احمد محمود»",
            PatientSearch.patients(all, "أحمد").contains(ahmedPlain)
        )
    }

    // ---------- التاء المربوطة ----------

    @Test
    fun `heh finds teh marbuta`() {
        val r = PatientSearch.patients(all, "فاطمه")
        assertTrue("«فاطمه» لازم تلاقي «فاطمة السيد»", r.contains(fatmaMarbuta))
        assertEquals("واللي متسجل بالهاء كمان", 2, r.size)
    }

    @Test
    fun `teh marbuta finds heh`() {
        assertTrue(
            "«فاطمة» لازم تلاقي «فاطمه السيد»",
            PatientSearch.patients(all, "فاطمة").contains(fatmaHeh)
        )
    }

    // ---------- «ال» التعريف ----------

    @Test
    fun `the definite article in the query finds the name stored without it`() {
        val r = PatientSearch.patients(all, "الحسن")
        assertTrue("«الحسن» لازم يلاقي «حسن علي»", r.contains(hasanPlain))
        assertTrue("و«الحسن علي» نفسه كمان", r.contains(hasanWithAl))
    }

    @Test
    fun `a name stored with the article is found without it`() {
        assertTrue(
            "«حسن» لازم يلاقي «الحسن علي»",
            PatientSearch.patients(all, "حسن").contains(hasanWithAl)
        )
    }

    @Test
    fun `the article does not swallow a name that starts with the same letters`() {
        // «الحسن» و«حسام» مش نفس الاسم: شيل «ال» مابيعملش مطابقة على أي كلمة.
        val husam = Patient("s8", "حسام فتحي", "01000000108")
        assertTrue(
            "«الحسن» ممنوع يلاقي «حسام»",
            PatientSearch.patients(all + husam, "الحسن").none { it.id == husam.id }
        )
    }

    // ---------- اقتراحات وهو بيكتب ----------

    @Test
    fun `a half-typed name suggests the patient`() {
        assertTrue(
            "«أحم» لازم يقترح «أحمد محمود» قبل ما الاسم يكتمل",
            PatientSearch.patients(all, "أحم").contains(ahmedWithHamza)
        )
        assertTrue(
            "و«الحس» لازم يقترح «حسن علي»",
            PatientSearch.patients(all, "الحس").contains(hasanPlain)
        )
    }

    // ---------- مرضى بس ----------

    @Test
    fun `a medicine, a service, a booking or an expense never comes back as a patient`() {
        listOf(
            "باراسيتامول", "أوجمنتين", "بنسلين",   // أدوية
            "كشف", "حشو عصب", "خلع",               // خدمات
            "حجز", "متابعة",                        // حجز ومتابعة
            "مصروف", "مستلزمات"                     // مصروفات ونواقص
        ).forEach { word ->
            assertTrue(
                "«$word» مش اسم مريض — البحث مابيرجّعش غير مرضى",
                PatientSearch.patients(all, word).isEmpty()
            )
        }
    }

    @Test
    fun `an empty query returns nothing instead of dumping every patient`() {
        assertTrue(PatientSearch.patients(all, "").isEmpty())
        assertTrue(PatientSearch.patients(all, "   ").isEmpty())
    }
}
