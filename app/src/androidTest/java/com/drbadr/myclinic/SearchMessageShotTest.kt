package com.drbadr.myclinic

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Expense
import com.drbadr.myclinic.core.FollowUp
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Prescription
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Service
import com.drbadr.myclinic.core.Supply
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ClinicHeader
import com.drbadr.myclinic.ui.MyClinicTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * رسالة البحث في الشريط العلوي — على الشاشة، وبصورة.
 *
 * القايمة الفاضية ليها معنيين، والدكتور محتاج يفرّق بينهم: «مفيش مريض بالاسم ده»
 * (قراية نجحت ومفيش مطابقة) و«مش قادر أقرا المرضى دلوقتي» (القراية نفسها فشلت).
 * الاتنين بيبانوا قايمة فاضية لو الرسالة اتشالت، والفرق هو اللي بيقول للدكتور
 * يكتب الاسم تاني ولا يستنى ويجرّب.
 *
 * الملف ده بيعمل حاجتين: بيقيس الرسالتين من الشجرة المرسومة، وبياخد صورة لكل
 * واحدة في نفس مكان لقطات باقي الاختبارات (`layout-evidence/layout-shots`).
 */
@RunWith(AndroidJUnit4::class)
class SearchMessageShotTest {

    /**
     * النشاط الحقيقي مش `createComposeRule`: من غير نافذة حقيقية `takeScreenshot`
     * بترجع null، فاللقطة بتضيع في صمت والاختبار بيعدّي من غير صورة — وده اللي حصل
     * في أول تشغيل (3 تستات، مفيش مجلد لقطات على الجهاز خالص).
     */
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val ahmed = Patient("m1", "أحمد محمود", "01000000201")
    private val hasan = Patient("m2", "حسن علي", "01000000202")
    private val fatma = Patient("m3", "فاطمة السيد", "01000000203")
    private val all = listOf(ahmed, hasan, fatma)

    private fun repo(): ClinicRepo {
        return object : ClinicRepo {
            override val canBrowsePatients: Boolean get() = true
            override fun patients(): List<Patient> = all
            override fun patient(id: String): Patient? = all.firstOrNull { it.id == id }
            override fun bookingsOn(date: LocalDate): List<Booking> = emptyList()
            override fun followUps(): List<FollowUp> = emptyList()
            override fun visitsOf(patientId: String): List<Visit> = emptyList()
            override fun paymentsOf(patientId: String): List<Payment> = emptyList()
            override fun services(): List<Service> = emptyList()
            override fun expenses(): List<Expense> = emptyList()
            override fun supplies(): List<Supply> = emptyList()
            override fun prescriptions(): List<Prescription> = emptyList()
            override fun balance(patientId: String): Double = 0.0
            override fun addPatient(p: Patient): Patient = p
            override fun addBooking(b: Booking) {}
            override fun addPayment(p: Payment): WriteReceipt =
                WriteReceipt("payments", p.id, WriteState.FAILED)
            override fun addVisit(v: Visit) {}
            override fun deletePatient(id: String) {}
        }
    }

    private fun state(readFailed: Boolean = false): AppState {
        val s = AppState(demo = true, initialRepo = repo())
        s.identity = IdentityState.Ready(
            uid = "u-search-message",
            email = "search-message@clinic.test",
            role = Role.ADMIN,
            perms = mapOf("patients" to true)
        )
        s.readFailed = readFailed
        return s
    }

    private fun header(s: AppState) {
        rule.setContent { MyClinicTheme(dark = false) { ClinicHeader(s, onMenu = {}) } }
        rule.waitForIdle()
    }

    /**
     * لقطة من الشاشة، في نفس مكان لقطات باقي الاختبارات.
     *
     * **المجلد بيتعمل قبل التصوير، والفشل بيتكتب في ملف.** أول تشغيلين ماكانش فيه
     * مجلد لقطات خالص على الجهاز، ومحدش يعرف السبب: `runCatching` كان بيبلع
     * الاستثناء، و`takeScreenshot` اللي بترجع null كانت بتعمل return قبل `mkdirs`.
     * دلوقتي لو الإطار مش جاي، فيه ملف نصي جنبه بيقول ليه.
     */
    private fun shot(name: String) {
        val inst = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
        val dir = java.io.File(inst.targetContext.filesDir, "layout-evidence/layout-shots")
        dir.mkdirs()
        try {
            val bmp: android.graphics.Bitmap? = inst.uiAutomation.takeScreenshot()
            if (bmp == null) {
                java.io.File(dir, "$name.NO-FRAME.txt").writeText("takeScreenshot returned null")
                return
            }
            java.io.FileOutputStream(java.io.File(dir, "$name.png")).use {
                bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            }
        } catch (t: Throwable) {
            java.io.File(dir, "$name.ERROR.txt").writeText(t.toString())
        }
    }

    private fun type(query: String) {
        rule.onAllNodesWithContentDescription("بحث").onFirst().performClick()
        val opened = try {
            rule.waitUntil(timeoutMillis = 5_000) {
                rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
            }
            true
        } catch (t: androidx.compose.ui.test.ComposeTimeoutException) {
            false
        }
        if (!opened) {
            shot("search-message-no-field")
            throw AssertionError("بعد الدوسة على «بحث» مفيش خانة كتابة في الشجرة بعد خمس ثواني")
        }
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(query)
        rule.waitForIdle()
    }

    private fun count(text: String): Int =
        rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    /**
     * قراية فشلت: السطر لازم يقول كده بالعربي، وممنوع يقول «مفيش مريض» — إحنا مش
     * عارفين، والدكتور لو قري «مفيش مريض» هيكتب المريض تاني أو يفتكر الملف ضاع.
     *
     * **النص بالهمزة زي الكود بالحرف.** أول تشغيل فشل هنا لأن الاختبار كان بيدوّر
     * على «اقرا» والكود بيقول «أقرا» — والفحص اللي بيسأل عن نص غير النص اللي على
     * الشاشة بيحمّر على نفسه. (نفس الغلطة موجودة في `HeaderSearchTest` على main.)
     */
    @Test
    fun aFailedReadSaysItCannotReadPatientsAndIsShot() {
        val s = state(readFailed = true)
        header(s)

        type("احمد")

        assertTrue(
            "القراية فشلت: لازم سطر عربي يقول «مش قادر أقرا المرضى»",
            count("مش قادر أقرا المرضى") > 0
        )
        assertEquals(
            "وممنوع «مفيش مريض» — القايمة الفاضية هنا معناها «مش عارف»، مش «مفيش»",
            0,
            count("مفيش مريض")
        )
        shot("search-read-failed")
    }

    /** قراية نجحت ومفيش مطابقة: دي الحالة الوحيدة اللي تقول «مفيش مريض بالاسم أو الرقم ده». */
    @Test
    fun anEmptyResultAfterAGoodReadSaysThereIsNoSuchPatientAndIsShot() {
        val s = state(readFailed = false)
        header(s)

        type("زياد")

        assertTrue(
            "قراية ناجحة ومفيش مطابقة: لازم سطر «مفيش مريض بالاسم أو الرقم ده»",
            count("مفيش مريض") > 0
        )
        assertEquals("وممنوع سطر فشل قراية", 0, count("مش قادر"))
        shot("search-no-patient")
    }

    /** «ال» التعريف على الشاشة: «الحسن» بيلاقي «حسن علي» — والصورة بتوريها. */
    @Test
    fun theDefiniteArticleFindsThePatientOnScreenAndIsShot() {
        val s = state(readFailed = false)
        header(s)

        type("الحسن")

        assertTrue(
            "«الحسن» في خانة البحث لازم يلاقي «حسن علي»",
            count("حسن علي") > 0
        )
        assertEquals("والقراية تمام، فمفيش سطر فشل", 0, count("مش قادر"))
        shot("search-al-article")
    }
}
