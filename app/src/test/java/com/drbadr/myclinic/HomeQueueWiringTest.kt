package com.drbadr.myclinic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * الفحص الستاتيكي لزرار الطابور وأفعال المتابعة في الشاشة الرئيسية.
 *
 * العيب اللي الدكتور وقف قدامه: «زرار وصل وخلص ودخل مش شغالين». السبب مش الدوسة —
 * المستودع بيحفظ في قايمة عادية مش observable، وكل كتابة بتزوّد `AppState.revision`،
 * والشاشة اللي مابتقراهوش مابتترسمش تاني. الطابور وأفعال المتابعة كانوا بيكتبوا
 * ويجوّزوا العدّاد من غير ما `HomeScreen` تقرا الرقم، فالصف بيفضل على حالته والدوسة
 * تبان ميتة (والكتابة بتتكرر على نفس الحالة في كل دوسة).
 *
 * زي [PendingLabelWiringTest]: بيقرا الملف المصدري، من غير أندرويد ومن غير شبكة.
 * بيفشل لو النداء اتشال — مش لو الملف اتعمله reformat.
 */
class HomeQueueWiringTest {

    private fun source(rel: String): String {
        for (c in listOf(rel, "app/$rel")) {
            val f = File(c)
            if (f.isFile) return f.readText()
        }
        fail("مش لاقي $rel من ${File(".").absolutePath}")
        error("unreachable")
    }

    private fun screens(): String = source("src/main/java/com/drbadr/myclinic/ui/Screens.kt")

    private fun actions(): String = source("src/main/java/com/drbadr/myclinic/ui/HomeActions.kt")

    private fun themed(): String = source("src/main/java/com/drbadr/myclinic/ui/themed/ThemedHomeScreen.kt")

    private fun shell(): String = source("src/main/java/com/drbadr/myclinic/ui/Shell.kt")

    private fun bookings(): String = source("src/main/java/com/drbadr/myclinic/ui/bookings/BookingsScreen.kt")

    /**
     * جسم دالة بالاسم، **بأي ظهور**: `private` أو `internal`.
     *
     * الشاشات المثيمة بتنادي مكوّنات الرئيسية والحوارات، فبقوا `internal` (١/١). التست
     * كان بيدوّر على النص `private fun X(` حرفيًا، فوقع على تغيير ظهور مش تغيير سلوك.
     * اللي بيتقاس هنا **السلوك**، والظهور مش جزء منه.
     */
    private fun bodyOf(src: String, signature: String): String {
        val bare = signature
            .replace("private fun ", "")
            .replace("internal fun ", "")
            .replace("public fun ", "")
        val start = listOf("private fun ", "internal fun ", "public fun ", "")
            .map { src.indexOf(it + bare) }
            .firstOrNull { it >= 0 } ?: -1
        assertTrue("مفيش دالة بالشكل ده: $signature", start >= 0)
        val open = src.indexOf('{', start)
        assertTrue("مفيش جسم للدالة: $signature", open >= 0)
        var depth = 0
        for (i in open until src.length) {
            when (src[i]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return src.substring(open, i + 1)
                }
            }
        }
        fail("جسم الدالة مابيقفلش: $signature")
        error("unreachable")
    }

    private fun flat(s: String): String = s.replace(Regex("\\s+"), " ").trim()

    private fun home(): String = flat(bodyOf(screens(), "fun HomeScreen(state: AppState)"))

    /**
     * الشرط الوحيد اللي بيخلي الشاشة تشوف الكتابة. من غيره الصف بيفضل زي ما هو
     * والدوسة على «دخل» بتكتب `inchair` كل مرة من غير ما حد يشوف حاجة.
     */
    @Test
    fun theHomeScreenReadsTheWriteCounter() {
        val home = home()
        assertTrue(
            "HomeScreen لازم تقرا `state.revision`: المرآة مش observable، وأي كتابة " +
                "بتزوّد العدّاد — والشاشة اللي مابتقراهوش مابتترسمش بعد الكتابة",
            home.contains("state.revision")
        )
    }

    /**
     * «خلص» من الطابور لازم يمشي على شاشة الحساب، مش يحوّل الحالة لـ`done` وخلاص.
     * التحويل المباشر كان بيخرج الحجز من الطابور من غير زيارة ومن غير فلوس.
     */
    @Test
    fun theQueueRowSettlesThroughTheCheckout() {
        val home = home()
        assertTrue(
            "زرار «خلص» في الطابور لازم يفتح CheckoutDialog — نفس مسار شاشة الحجوزات",
            home.contains("CheckoutDialog")
        )
        assertFalse(
            "ممنوع تحويل حالة الحجز لـdone من زرار الطابور على طول: الفلوس بتضيع",
            home.contains("setBookingStatus(b.id, next.second)")
        )
    }

    /**
     * الستة اللي طلب شيلهم بكلامه: جملة آخر الطابور وسطر الاختصارات. الاتنين موجودين على
     * `8618050`، والفحص ده بيفشل عليهم — وفيه كمان الفاصل اللي طلبه بين المرضى في المتابعات.
     */
    @Test
    fun theSentencesHeAskedToRemoveAreGone() {
        val src = screens()
        assertFalse(
            "جملة «خلصوا النهاردة وخرجوا من الطابور» اتشالت بطلبه — الرقم والشرح مع بعض",
            src.contains("خلصوا النهاردة")
        )
        assertFalse(
            "سطر «المريض الجديد بيتضاف من «حجز جديد»» اتشال بطلبه",
            src.contains("المريض الجديد بيتضاف")
        )
        assertTrue(
            "وفيه فاصل بين كل مريض واللي بعده في المتابعات",
            home().contains("HorizontalDivider(")
        )
    }

    /**
     * الهيدر: الكبسولة كلها بتفتح الكتابة والكيبورد. خانة النص لوحدها بتاخد ~٢٤dp من
     * فوق، والباقي كان بيتداس على الفاضي — وده اللي بيقرا «البحث مش شغال».
     */
    @Test
    fun theSearchPillOpensTheKeyboardFromAnywhere() {
        val header = flat(bodyOf(shell(), "fun ClinicHeader(state: AppState, onMenu: () -> Unit)"))
        assertTrue(
            "بحث الهيدر لازم يفضل على PatientSearch — مش contains بالحرف",
            header.contains("PatientSearch.patients")
        )
        assertTrue(
            "والكبسولة لازم تطلّع الكيبورد لما تتلمس، مش تسيب الكتابة مستنية تركيز ما جاش",
            header.contains("keyboard?.show()")
        )
    }

    /**
     * «مريض جديد» جنب «حجز جديد» — وفرقهم هو اللي الدكتور قاله: «حجز جديد» بيدخل
     * طابور النهاردة، و«مريض جديد» بيسجّل ملف بس. فالفورم بتاعه ممنوع ينادى
     * `addBooking` أو يلمس حالة حجز.
     */
    @Test
    fun newPatientIsAFileOnlyNotABooking() {
        val home = home()
        assertTrue("«مريض جديد» لازم يبقى في الاختصارات", home.contains("مريض جديد"))
        assertTrue("وبيفتح فورم المريض", home.contains("NewPatientDialog"))
        val dialog = flat(
            bodyOf(
                source("src/main/java/com/drbadr/myclinic/ui/patients/PatientDialogs.kt"),
                "internal fun NewPatientDialog("
            )
        )
        assertTrue("الفورم بيسجّل المريض في صفحة المرضى", dialog.contains("addPatient("))
        assertFalse("ومن غير أي حجز — «مريض جديد» مش بيدخل الطابور", dialog.contains("addBooking("))
        assertFalse("ومابيلمسش حالة حجز", dialog.contains("setBookingStatus("))
        // مدخلين لفورم واحد: الرئيسية وصفحة المرضى.
        val src = screens()
        val patients = flat(bodyOf(src, "fun PatientsScreen(state: AppState)"))
        assertTrue("زرار «+ مريض جديد» فوق لستة المرضى", patients.contains("+ مريض جديد"))
        assertTrue("وبيفتح نفس الفورم", patients.contains("NewPatientDialog"))
        assertEquals(
            "فورم واحد ومدخلين — ممنوع نسختين",
            2,
            Regex("NewPatientDialog\\s*\\(").findAll(src).count()
        )
    }

    /**
     * «إلغاء المتابعة» بيسأل قبل ما يلغي — زي الصفحة بالحرف (`app.js:5264`).
     * دوسة غلط على كلمة جنب «حضر» كانت بتشيل متابعة المريض من غير رجعة.
     */
    @Test
    fun cancellingAFollowUpAsksFirst() {
        val home = home()
        assertTrue(
            "الزرار لازم يفتح سؤال تأكيد، مش يلغي على طول",
            home.contains("cancelFollowUp")
        )
        assertTrue(
            "والسؤال نفسه في `HomeActions.kt` — نص واحد للشاشتين",
            actions().contains("تلغي المتابعة دي؟ مش هتظهر تاني في متابعات قريبة.")
        )
    }

    /**
     * «لم يحضر» من التطبيق لازم يسيب نفس الحقلين اللي الصفحة بتسيبهم: `missedOn` و
     * `prevDate`. من غير `missedOn` الصفحة مابتقدرش تعرض «رجّعه النهاردة» لغياب
     * اتسجل من التليفون (`fuUndoable`، `app.js:1821`) — فقدان وظيفة على الطرف التاني.
     */
    @Test
    fun aMissRecordsTheSameTwoFieldsThePageWrites() {
        val repo = source("src/main/java/com/drbadr/myclinic/core/FirestoreRepo.kt")
        assertTrue(
            "الحقلين لازم يتقروا من المستند",
            repo.contains("missedOn = f.str(\"missedOn\")") && repo.contains("prevDate = f.str(\"prevDate\")")
        )
        assertTrue(
            "ولازم يتكتبوا مع أي حفظ متابعة",
            repo.contains("\"missedOn\" to") && repo.contains("\"prevDate\" to")
        )
        // «لم يحضر» بقى بينادي `followUpAfterMiss` (قرار ٢٩/١٢: الميعاد يرجع لليوم اللي
        // بعده)، والقاعدة نفسها بتكتب `missedOn` و`prevDate` و`rolledAt` مع بعض —
        // الحقلين لسه بيتكتبوا، بس من مكان واحد بدل ما الشاشة تكررهم.
        assertTrue(
            "و«لم يحضر» في الرئيسية بيمشي على القاعدة — من `HomeActions.kt`",
            actions().contains("followUpAfterMiss(f, today, Instant.now())")
        )
        val model = source("src/main/java/com/drbadr/myclinic/core/Model.kt")
        assertTrue("والحقلين في نموذج المتابعة", model.contains("val missedOn") && model.contains("val prevDate"))
    }

    @Test
    fun theQueueRowActionIsAFullSizeTarget() {
        val home = home()
        assertTrue(
            "زرار الطابور وأفعال المتابعة لازم يبقوا على شكل زرار (ActionChip) مش TextButton",
            home.contains("ActionChip(")
        )
        val chip = flat(bodyOf(screens(), "private fun ActionChip("))
        assertTrue(
            "والزرار طوله 48dp على الأقل (heightIn(min = 48.dp)) — دوسة الإيد مش كلمة",
            chip.contains("heightIn(min = 48.dp)")
        )
    }

    /**
     * «حجز جديد» بيفتح الفورم نفسه مش قايمة الحجوزات، والفورم بيستقبل الكتابة على طول:
     * الطلب بيتحط في `AppState` والشاشة بتقراه مرة واحدة، والمؤشر بيروح لخانة الاسم.
     */
    @Test
    fun newBookingOpensTheFormReadyToType() {
        val home = home()
        assertTrue(
            "«حجز جديد» لازم يقول للحجوزات تفتح الفورم — مش تفتح القايمة وخلاص",
            home.contains("openNewBooking()")
        )
        val page = flat(bodyOf(bookings(), "fun BookingsPage(state: AppState)"))
        assertTrue(
            "BookingsPage لازم تقرا طلب «حجز جديد» وتفتح الفورم",
            page.contains("consumeNewBooking()")
        )
        val form = flat(bodyOf(bookings(), "private fun BookingFormDialog("))
        assertTrue(
            "الفورم لازم يركّز على خانة اسم المريض أول ما يفتح",
            form.contains("requestFocus()")
        )
    }

    /**
     * **الشاشتين على نفس الدوال.** البلوكات الستة (تحريك الحجز، حضر، لم يحضر، رجّعه،
     * إلغاء/تعديل، مسح) كانت مكتوبة جوه `HomeScreen`، والنسخة المثيمة نسختها — فأي
     * إصلاح في واحدة بيسيب التانية على السلوك القديم. دلوقتي الاتنين بينادوا
     * `ui/HomeActions.kt`، والفحص ده بيفشل لو حاجة رجعت تتكتب جوه شاشة تاني.
     */
    @Test
    fun bothHomeScreensCallTheSameActions() {
        val homeSrc = flat(home())
        val themedSrc = flat(
            bodyOf(themed(), "fun ThemedHomeScreen(state: AppState, skin: Skin = LocalSkin.current)")
        )
        val calls = listOf(
            "state.moveBooking(", "state.attendFollowUp(", "state.missFollowUp(",
            "state.restoreFollowUpToday(", "state.cancelFollowUpNow(",
            "state.rescheduleFollowUp(", "state.deleteBookingConfirmed("
        )
        for (call in calls) {
            assertTrue("الرئيسية الافتراضية لازم تنادي $call", homeSrc.contains(call))
            assertTrue("والنسخة المثيمة لازم تنادي نفس الـ$call", themedSrc.contains(call))
        }
        // ومفيش نسخة تانية من القاعدة جوه أي شاشة
        assertFalse("ممنوع `followUpAfterAttend` جوه الشاشة الافتراضية", homeSrc.contains("followUpAfterAttend("))
        assertFalse("ولا جوه المثيمة", themedSrc.contains("followUpAfterAttend("))
        assertFalse("ولا `followUpAfterMiss` جوه الافتراضية", homeSrc.contains("followUpAfterMiss("))
        assertFalse("ولا جوه المثيمة", themedSrc.contains("followUpAfterMiss("))
        assertFalse("ولا مسح مباشر من غير الدالة", homeSrc.contains("state.repo.deleteBooking("))
        assertFalse("ولا جوه المثيمة", themedSrc.contains("state.repo.deleteBooking("))
    }
}
