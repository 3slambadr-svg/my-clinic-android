package com.drbadr.myclinic

import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PatientSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * بحث المرضى بالاسم والرقم — بأسماء حقيقية بالهجاءين اللي الدكتور بيكتب بيهم.
 *
 * الاختبارات دي بتفشل على الشجرة القديمة (فلترة `contains` بالحرف): «احمد» مش بيلاقي
 * «أحمد»، والرقم بأرقام عربية مش بيلاقي الرقم الإنجليزي، والمسافة في الأول بتضيّع البحث.
 */
class PatientSearchTest {

    private val ahmed = Patient(id = "p1", name = "أحمد محمود", phone = "01000000001")
    private val mostafa = Patient(id = "p2", name = "مصطفى كامل", phone = "01111111111")
    private val fatma = Patient(id = "p3", name = "فاطمة السيد", phone = "01222222222")
    private val all = listOf(ahmed, mostafa, fatma)

    @Test
    fun `alef without hamza finds the name written with hamza`() {
        assertEquals(listOf(ahmed), PatientSearch.patients(all, "احمد"))
    }

    @Test
    fun `hamza finds the name written without it`() {
        assertEquals(listOf(ahmed), PatientSearch.patients(all, "أحمد"))
    }

    @Test
    fun `a leading and trailing space does not empty the results`() {
        assertEquals(listOf(ahmed), PatientSearch.patients(all, "  أحمد  "))
    }

    @Test
    fun `teh marbuta and heh are the same letter`() {
        // «فاطمة» بالهاء: نفس المريضة
        assertEquals(listOf(fatma), PatientSearch.patients(all, "فاطمه"))
    }

    @Test
    fun `alef maqsura and yeh are the same letter`() {
        // «مصطفى» بالياء
        assertEquals(listOf(mostafa), PatientSearch.patients(all, "مصطفي"))
    }

    @Test
    fun `arabic-indic digits find an english-digit phone`() {
        assertEquals(listOf(ahmed), PatientSearch.patients(all, "٠١٠٠٠٠٠٠٠٠١"))
    }

    @Test
    fun `a partial phone with spaces finds the patient`() {
        assertEquals(listOf(ahmed), PatientSearch.patients(all, "0100 000 0001"))
    }

    @Test
    fun `a partial name returns suggestions`() {
        val r = PatientSearch.patients(all, "محم")
        assertEquals(listOf(ahmed), r)
        assertTrue("الاقتراح لازم يطلع قبل ما الاسم يكتمل", r.isNotEmpty())
    }

    @Test
    fun `a medicine name returns nothing`() {
        // «باراسيتامول» مش اسم مريض — البحث بيرجّع المرضى بس، والدوا مكانه بحث الروشتة.
        assertTrue(PatientSearch.patients(all, "باراسيتامول").isEmpty())
    }

    @Test
    fun `a booking or debt word returns nothing`() {
        assertTrue(PatientSearch.patients(all, "حجز").isEmpty())
        assertTrue(PatientSearch.patients(all, "دين").isEmpty())
    }

    @Test
    fun `an empty query returns nothing and does not dump the list`() {
        assertTrue(PatientSearch.patients(all, "").isEmpty())
        assertTrue(PatientSearch.patients(all, "   ").isEmpty())
    }

    @Test
    fun `the definite article typed against a name stored without it`() {
        // «السيد» مكتوبة في البحث، والاسم متسجل «سيد محمد» — نفس المريض.
        val sayed = Patient(id = "p5", name = "سيد محمد", phone = "01444444444")
        val r = PatientSearch.patients(listOf(sayed), "السيد")
        assertEquals("«ال» في البحث مش لازم تمنع اللقاء", listOf(sayed), r)
    }

    @Test
    fun `a name stored with the article is found without it`() {
        val elsayed = Patient(id = "p6", name = "السيد كامل", phone = "01555555555")
        assertEquals(listOf(elsayed), PatientSearch.patients(all + elsayed, "سيد كامل"))
    }

    @Test
    fun `names starting with the query come before names containing it`() {
        val mahmoud = Patient(id = "p4", name = "محمود أحمد", phone = "01333333333")
        val list = listOf(ahmed, mahmoud)
        val r = PatientSearch.patients(list, "محمود")
        assertEquals("اللي اسمه يبدأ بالكلمة الأول", mahmoud, r.first())
    }

    @Test
    fun `no more than the limit comes back`() {
        val many = (1..12).map { Patient(id = "x$it", name = "مريض رقم $it", phone = "0100000000$it") }
        assertEquals(6, PatientSearch.patients(many, "مريض").size)
        assertEquals(3, PatientSearch.patients(many, "مريض", limit = 3).size)
    }

    /**
     * الحالات التلاتة اللي الدكتور طلبها بالنص، في اختبار واحد بأسماء عربية:
     * «احمد» يلاقي «أحمد»، و«عياده» تلاقي «عيادة»، و«المريض» تلاقي «مريض».
     */
    @Test
    fun `the three cases - hamza, teh marbuta, and the definite article`() {
        val hamza = Patient(id = "p10", name = "أحمد محمود", phone = "01000000010")
        val marbuta = Patient(id = "p11", name = "عيادة النور", phone = "01000000011")
        val article = Patient(id = "p12", name = "مريض تجريبي", phone = "01000000012")
        val list = listOf(hamza, marbuta, article)

        assertEquals("«احمد» لازم تلاقي «أحمد»", listOf(hamza), PatientSearch.patients(list, "احمد"))
        assertEquals("«عياده» لازم تلاقي «عيادة»", listOf(marbuta), PatientSearch.patients(list, "عياده"))
        assertEquals("«المريض» لازم تلاقي «مريض»", listOf(article), PatientSearch.patients(list, "المريض"))

        // والعكس كمان: اللي متسجل بالهمزة بيتلاقى بالهمزة، واللي متسجل من غير «ال»
        // بيتلاقى بـ«ال» — الاتجاهين، مش اتجاه واحد.
        assertEquals(listOf(hamza), PatientSearch.patients(list, "أحمد"))
        assertEquals(listOf(marbuta), PatientSearch.patients(list, "عيادة"))
        assertEquals(listOf(article), PatientSearch.patients(list, "مريض"))
    }

    /**
     * البحث بيرجّع مرضى بس. دوا/خدمة/حجز/مصروف — ولا واحد فيهم بيطلع نتيجة، ولا حتى
     * لو الاسم المكتوب هو نفسه اسم حاجة تانية في العيادة.
     */
    @Test
    fun `a medicine, a service, a booking and an expense return nothing`() {
        val list = listOf(ahmed, mostafa, fatma)
        listOf("باراسيتامول", "أوجمنتين", "كشف", "حشو عصب", "حجز", "متابعة", "مصروف", "مستلزمات")
            .forEach { word ->
                assertTrue("«$word» مش اسم مريض — المفروض مفيش نتيجة", PatientSearch.patients(list, word).isEmpty())
            }
    }
}
