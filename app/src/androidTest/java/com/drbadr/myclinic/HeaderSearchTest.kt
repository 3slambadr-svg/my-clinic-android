package com.drbadr.myclinic

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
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
import com.drbadr.myclinic.ui.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * بحث الهيدر — من الخانة اللي الدكتور بيكتب فيها، مش من `PatientSearch` لوحدها.
 *
 * `PatientSearch`/`ArabicSearch` كانوا موجودين واختبارهم بيعدّي، والهيدر كان بيعمل
 * `contains` بالحرف: «احمد» ماكانش بيلاقي «أحمد». يعني الاختبار القديم كان بيقيس
 * الدالة اللي محدش بينادي عليها، وهو نفسه كان هيعدّي على الشجرة المكسورة.
 * فكل حالة تحت بتتكتب في خانة البحث الحقيقية وبتتقاس من الشجرة المرسومة.
 *
 * المرضى هنا مش من `DemoRepo`: الأسماء اللي محتاجينها (همزات، تاء مربوطة، «ال»،
 * ترتيب) مش كلها في بيانات العرض، والمستودع ده بيوقف عليهم لوحده — مفيش اسم
 * اتضاف لبيانات التطبيق عشان الاختبار يعدّي.
 */
@RunWith(AndroidJUnit4::class)
class HeaderSearchTest {

    @get:Rule
    val rule = createComposeRule()

    // ---- المرضى اللي الحالات بتدور عليهم ----
    private val ahmed = Patient("p1", "أحمد محمود", "01000000001")
    private val ibrahim = Patient("p2", "إبراهيم فتحي", "01000000002")
    private val islam = Patient("p3", "إسلام سعيد", "01000000003")
    private val fatma = Patient("p4", "فاطمة السيد", "01000000004")
    private val mostafa = Patient("p5", "مصطفى كامل", "01000000005")
    private val elsayed = Patient("p6", "السيد كامل", "01000000006")
    private val sayed = Patient("p7", "سيد محمد", "01000000007")
    private val karim = Patient("p8", "كريم عبد الله", "01000000008")

    /** سبع أسامي «نور محمد» بتطابق «محمد» في النص، وواحد اسمه يبدأ بـ«محمد» — في الآخر. */
    private val noise = (1..7).map { Patient("n$it", "نور محمد $it", "0110000000$it") }
    private val startsWith = Patient("p9", "محمد علي", "01000000009")

    private fun repo(): ClinicRepo {
        val all = listOf(ahmed, ibrahim, islam, fatma, mostafa, elsayed, sayed, karim) + noise + startsWith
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

    private fun state(
        role: Role = Role.ADMIN,
        perms: Map<String, Boolean> = mapOf("patients" to true)
    ): AppState {
        val s = AppState(demo = true, initialRepo = repo())
        s.identity = IdentityState.Ready(
            uid = "u-search",
            email = "search@clinic.test",
            role = role,
            perms = perms
        )
        return s
    }

    private fun header(s: AppState) {
        rule.setContent { MyClinicTheme(dark = false) { ClinicHeader(s, onMenu = {}) } }
        rule.waitForIdle()
    }

    /**
     * لقطة من الشاشة فعليًا، في نفس مكان لقطات باقي الاختبارات عشان اللينة تسحبها.
     *
     * اتكتبت بعد تشغيل 2026-12-27: 19 تست فشلوا بـ«Failed to perform text input» ومفيش
     * ولا صورة تقول إيه اللي كان على الشاشة بعد الدوسة على «بحث». الفشل من غير صورة
     * بيخلّي التخمين يبان زي القراية.
     */
    private fun shot(name: String) {
        runCatching {
            val inst = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
            val bmp: android.graphics.Bitmap = inst.uiAutomation.takeScreenshot() ?: return
            val dir = java.io.File(inst.targetContext.filesDir, "layout-evidence/layout-shots")
            dir.mkdirs()
            java.io.FileOutputStream(java.io.File(dir, "$name.png")).use {
                bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }

    /** الأيقونة الصغيرة بتفتح الخانة، وبعدين نكتب فيها زي ما الدكتور بيكتب. */
    private fun type(query: String) {
        rule.onAllNodesWithContentDescription("بحث").onFirst().performClick()
        // السؤال اللي وقف الليلة: الخانة بتفتح بعد الدوسة ولا لأ؟ اللقطة بتجاوب،
        // وهي قبل أي انتظار — عشان الصورة تقول اللي على الشاشة فعلاً مش اللي
        // وصلناه بعد ما استنينا. (performClick نفسه بيستنى الشجرة تستقر.)
        shot("search-after-tap")
        // الانتظار على الشرط مش على وقت: `waitUntil` بيسأل «فيه خانة كتابة؟» لحد
        // خمس ثواني، وبيحرّك ساعة الاختبار في نفس الوقت. الحلقة اللي كانت بتنام
        // ١٠٠ مللي وتسأل الشجرة من برّه بتسيب الاختبار يتسابق الأنيميشن بنفسه.
        val opened = try {
            rule.waitUntil(timeoutMillis = 5_000) {
                rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
            }
            true
        } catch (t: androidx.compose.ui.test.ComposeTimeoutException) {
            false
        }
        // مفيش تخفيف للحكم: لو الخانة ماجتش في خمس ثواني، الاختبار بيفشل — بس ببقى
        // معاه صورة تقول الفرق بين «الاختبار بيتسابق الأنيميشن» و«الدوسة مابتفتحهاش».
        if (!opened) {
            shot("search-no-field")
            throw AssertionError(
                "بعد الدوسة على «بحث» مفيش خانة كتابة في الشجرة بعد خمس ثواني. اللقطة في " +
                    "layout-shots/search-after-tap.png: لو الخانة باينة فيها يبقى الاختبار " +
                    "بيتسابق الأنيميشن؛ لو مش باينة يبقى الدوسة مابتفتحهاش وده عطل في التطبيق."
            )
        }
        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput(query)
        rule.waitForIdle()
    }

    private fun count(text: String): Int =
        rule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    private fun assertFinds(query: String, name: String) {
        val s = state()
        header(s)
        type(query)
        assertTrue(
            "«$query» في خانة البحث لازم يلاقي «$name» — " +
                "النتايج اللي ظهرت: ${rule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size} خانة",
            count(name) > 0
        )
    }

    // ---------- الهمزات ----------

    @Test
    fun alefWithoutHamzaFindsHamzaOnAlef() = assertFinds("احمد", "أحمد محمود")

    @Test
    fun alefWithoutHamzaFindsHamzaBelow() = assertFinds("ابراهيم", "إبراهيم فتحي")

    @Test
    fun alefWithoutHamzaFindsPlainAlef() = assertFinds("اسلام", "إسلام سعيد")

    // ---------- ة/ه و ى/ي ----------

    @Test
    fun hehFindsTehMarbuta() = assertFinds("فاطمه", "فاطمة السيد")

    @Test
    fun yehFindsAlefMaqsura() = assertFinds("مصطفي", "مصطفى كامل")

    // ---------- «ال» التعريف ----------

    @Test
    fun withoutTheArticleFindsTheNameStoredWithIt() = assertFinds("سيد كامل", "السيد كامل")

    @Test
    fun withTheArticleFindsTheNameStoredWithoutIt() = assertFinds("السيد", "سيد محمد")

    // ---------- التشكيل والتطويل ----------

    @Test
    fun shaddaInTheQueryIsIgnored() = assertFinds("أحمّد", "أحمد محمود")

    @Test
    fun tatweelInTheQueryIsIgnored() = assertFinds("محـــمود", "أحمد محمود")

    // ---------- الأرقام ----------

    @Test
    fun arabicIndicDigitsFindThePhone() = assertFinds("٠١٠٠٠٠٠٠٠٠٣", "إسلام سعيد")

    @Test
    fun aPhoneWithDashesFindsThePatient() = assertFinds("0100-000-0005", "مصطفى كامل")

    @Test
    fun aPhoneWithoutTheLeadingZeroFindsThePatient() = assertFinds("1000000008", "كريم عبد الله")

    // ---------- مسافة في الآخر ----------

    @Test
    fun aTrailingSpaceDoesNotKillTheMatch() = assertFinds("احمد ", "أحمد محمود")

    // ---------- الترتيب ----------

    /**
     * اللي اسمه بيبدأ بالكلمة بييجي الأول، حتى لو قبله سبع نتايج بتطابق في النص.
     * من غير الترتيب ده كان `take(6)` بيرمي «محمد علي» بره الشاشة — وده اللي كان
     * بيحصل مع الترتيب اللي جاي من المستودع.
     */
    @Test
    fun aStartsWithMatchIsNotPushedOutBySubstringHits() {
        val s = state()
        header(s)
        type("محمد")

        assertTrue(
            "«محمد علي» اسمه يبدأ بالكلمة، ولازم يبان مهما كان عدد اللي فيه «محمد»",
            count("محمد علي") > 0
        )
    }

    // ---------- الدوسة على النتيجة ----------

    @Test
    fun tappingTheSuggestionOpensThePatientFile() {
        val s = state()
        header(s)
        type("احمد")

        TapInWindow.tap(rule, "نتيجة البحث", rule.onAllNodesWithText("أحمد محمود").onFirst())

        val route = s.route
        assertTrue("الدوسة على النتيجة بتفتح ملف المريض", route is Route.PatientFile)
        assertEquals("p1", (route as Route.PatientFile).patientId)
    }

    // ---------- المساحة على الشاشة ----------

    /**
     * **الصف لازم يكون له مساحة، مش بس اسم في الشجرة.**
     *
     * `tappingTheSuggestionOpensThePatientFile` كان بيدوّر على الاسم ويلاقيه، والدوسة
     * كانت بتفشل بـ«العقدة في الشجرة بس مساحتها على الشاشة صفر». السبب اتقاس بمسبار:
     * `Row(Modifier.fillMaxSize())` جوّه خانة البحث كانت بتاخد ارتفاع النافذة كله،
     * فالهدّر بقى بارتفاع الشاشة وSurface النتايج اللي تحته اتقاس 0×0. الفحص ده بيسأل
     * السؤال الصح: مساحة الصف على الشاشة أكبر من صفر؟
     */
    @Test
    fun theResultRowHasAreaOnScreen() {
        val s = state()
        header(s)
        type("احمد")
        val node = rule.onAllNodesWithText("أحمد محمود").onFirst().fetchSemanticsNode()
        val b = node.boundsInRoot
        shot("search-result-row")
        assertTrue(
            "صف النتيجة لازم يكون له عرض وارتفاع على الشاشة — العقدة في الشجرة " +
                "مساحتها ${b.width}x${b.height} عند $b",
            b.width > 0f && b.height > 0f
        )
    }

    /** الهوية لسه بتتحمّل: البحث ممنوع يبان زي «مفيش مريض بالاسم ده». */
    @Test
    fun aQueryBeforeIdentityIsReadySaysItCannotReadPatients() {
        val s = AppState(demo = true, initialRepo = repo())
        s.identity = IdentityState.Unknown
        header(s)
        type("احمد")
        assertTrue(
            "الهوية لسه بتتحمّل: لازم يقول «مش قادر أقرا» مش يسكت",
            count("مش قادر أقرا المرضى") > 0
        )
        assertEquals(
            "وممنوع يقول «مفيش مريض بالاسم ده» وهو لسه ما قراش",
            0,
            count("مفيش مريض")
        )
    }

    /** قراية فشلت: نفس رسالة «مش قادر أقرا»، مش رسالة «مفيش». */
    @Test
    fun aFailedReadSaysItCannotReadPatients() {
        val s = state()
        s.readFailed = true
        header(s)
        type("احمد")
        assertTrue(
            "القراية فشلت: لازم يقول «مش قادر أقرا»",
            count("مش قادر أقرا المرضى") > 0
        )
        assertEquals("وممنوع يقول «مفيش مريض بالاسم ده»", 0, count("مفيش مريض"))
    }

    // ---------- القايمة الفاضية ----------

    /**
     * القايمة الفاضية ليها معنيين، والاتنين متقاسين عشان سطر واحد مايعدّيش الحالتين:
     * «مفيش مريض بالاسم ده» مش «مش قادر أقرا».
     */
    @Test
    fun anEmptyResultAfterAGoodReadSaysThereIsNoSuchPatient() {
        val s = state()
        s.readFailed = false
        header(s)

        type("زياد")

        assertTrue("لازم سطر يقول مفيش مريض بالاسم ده", count("مفيش مريض") > 0)
        assertEquals("وممنوع يقول فشل قراية", 0, count("مش قادر أقرا"))
    }

    @Test
    fun aFailedReadSaysSoInsteadOfShowingAnEmptyList() {
        val s = state()
        s.readFailed = true
        header(s)

        type("احمد")

        assertTrue(
            "القراية فشلت: لازم سطر بالعربي يقول كده، مش قايمة فاضية",
            count("مش قادر أقرا") > 0
        )
        assertEquals("ومش «مفيش مريض» — إحنا مش عارفين", 0, count("مفيش مريض"))
    }

    /** البحث بيرجّع مرضى بس: دوا أو خدمة أو كلمة حجز مالهاش نتيجة، ومالهاش سطر فشل. */
    @Test
    fun aMedicineOrServiceNameBringsNoPatient() {
        val s = state()
        header(s)

        type("باراسيتامول")

        assertEquals("بحث المرضى مابيرجّعش أدوية", 0, count("أحمد محمود"))
        assertTrue("ومفيش مريض بالاسم ده", count("مفيش مريض") > 0)
        assertEquals("والقراية تمام، فمفيش سطر فشل", 0, count("مش قادر أقرا"))
    }

    /** المساعد اللي معندوش «عرض المرضى» مايشوفش ولا مريض، ومش بيتقاله إن القراية فشلت. */
    @Test
    fun anAssistantWithoutThePatientsKeyGetsNoSuggestions() {
        val s = state(role = Role.ASSISTANT, perms = mapOf("book" to true, "checkin" to true))
        s.readFailed = true
        header(s)

        type("احمد")

        assertEquals("من غير المفتاح: مفيش نتايج", 0, count("أحمد محمود"))
        assertEquals("ومفيش سطر فشل كمان — هو مش بيدوّر أصلاً", 0, count("مش قادر أقرا"))
        // والمفتاح الناقص ليه جملته: مش «مش قادر أقرا» (دي للقراية الفاشلة) ومش
        // «مفيش مريض» (دي لقراية ناجحة ومفيش مطابقة). صلاحية ناقصة = «مالكش صلاحية».
        assertTrue(
            "المفتاح الناقص بيقول «مالكش صلاحية تشوف المرضى»",
            count("مالكش صلاحية") > 0
        )
    }
}
