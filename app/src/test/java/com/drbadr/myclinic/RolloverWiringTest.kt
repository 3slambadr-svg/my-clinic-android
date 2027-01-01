package com.drbadr.myclinic

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * السلكة، مش السلوك: الشاشتين فعلاً بتمشوا على المسار الصح؟
 *
 * الفحصين اللي هنا مالهمش لازمة لو الكود اتغيّر وسابهم: [RolloverPatchTest] بيثبت إن
 * التحويل بيكتب حقول التحويل بس، والـharness بيثبت إن الحوار بيرفض حجز DONE. اللي
 * مكنش مضمون هو النداء نفسه:
 *
 *  - طابور الرئيسية كان بينادي `setBookingStatus(b.id, DONE)` على طول، فحجز «خلص» من غير
 *    زيارة ومفيش خدمة ولا فلوس في التقارير. الصفحة بتفتح شاشة الحساب (`app.js:2037`).
 *  - `rolloverDue` و`applyRollover` كانوا مكتوبين ومتحانين ومحدش بيناديهم.
 *
 * فحص ستاتيكي: بيقرا الملف المصدري، من غير أندرويد ومن غير شبكة.
 */
class RolloverWiringTest {

    private fun source(rel: String): String {
        for (c in listOf(rel, "app/$rel")) {
            val f = File(c)
            if (f.isFile) return f.readText()
        }
        fail("مش لاقي $rel من ${File(".").absolutePath}")
        error("unreachable")
    }

    /** نص الدالة من أول قوسها لآخر قوس بيقفلها — عشان البحث يبقى جوه الدالة مش في الملف. */
    private fun bodyOf(src: String, signature: String): String {
        val start = src.indexOf(signature)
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

    /** مسافات ونهايات سطور متساوية — الفحص عن السلكة، مش عن التنسيق. */
    private fun flat(s: String): String = s.replace(Regex("\\s+"), " ").trim()

    private val screens = "src/main/java/com/drbadr/myclinic/ui/Screens.kt"
    private val app = "src/main/java/com/drbadr/myclinic/ui/App.kt"
    private val repo = "src/main/java/com/drbadr/myclinic/core/FirestoreRepo.kt"
    private val rollover = "src/main/java/com/drbadr/myclinic/core/Rollover.kt"

    @Test
    fun homeDoneOpensTheCheckoutInsteadOfMarkingDone() {
        val home = flat(bodyOf(source(screens), "fun HomeScreen(state: AppState)"))
        assertTrue(
            "«خلص» في طابور الرئيسية لازم يفتح حوار الحساب نفسه (زي app.js:2037)، مش يقدّم الحالة",
            Regex("checkoutFor\\s*=\\s*\\w+").containsMatchIn(home)
        )
        assertTrue(
            "الحوار لازم يكون حوار الحجوزات نفسه (CheckoutDialog)، مش نسخة تانية",
            home.contains("CheckoutDialog(")
        )
        assertTrue(
            "الحوار لازم يتعرض في الرئيسية",
            home.contains("checkoutFor?.let")
        )
    }

    @Test
    fun nothingOnHomeWritesDoneWithoutAVisit() {
        val src = flat(source(screens))
        assertFalse(
            "مفيش setBookingStatus(.., DONE) من الشاشة — «خلص» بيفتح شاشة الحساب",
            src.contains("setBookingStatus(b.id, com.drbadr.myclinic.core.BookingStatus.DONE)")
        )
        // الخريطة «الحالة اللي بعدها» فيها «خلص» ← DONE، وده **مقصود**: ده زرار شاشة
        // الحجوزات، مش طابور الرئيسية. اللي بيتحاكم هو المسار: أي DONE بيعدّي على حوار
        // الحساب قبل أي كتابة. الشرط القديم كان بيمنع ظهور الكلمة في الملف كله، فبقى
        // بيفشل على كود سليم — الفحص كان غلط مش الكود.
        val move = flat(bodyOf(src, "fun moveBooking(b: com.drbadr.myclinic.core.Booking, next: String)"))
        assertTrue(
            "«خلص» لازم يفتح حوار الحساب قبل أي كتابة",
            // السلوك، مش اسم المتغير: أي مرشّح بيتحط في checkoutFor ثم رجوع قبل الكتابة.
            Regex("BookingStatus\\.DONE\\)\\s*\\{\\s*checkoutFor\\s*=\\s*\\w+;\\s*return\\s*}").containsMatchIn(move)
        )
    }

    @Test
    fun rolloverRunsOnStartAndAfterTheRead() {
        val src = flat(source(app))
        assertTrue(
            "التحويل لازم يشتغل لما التطبيق يرجع للمقدمة",
            bodyOf(src, "Lifecycle.Event.ON_START ->").contains("state.rolloverNow()")
        )
        assertTrue(
            "ولازم يشتغل بعد قراءة السحابة، مش قبلها",
            Regex("rolloverNow\\(\\)").findAll(src).count() >= 4
        )
        assertTrue(
            "البوابة زي الصفحة: من غير «الحجز وتعديل المواعيد» مفيش كتابة",
            bodyOf(src, "fun rolloverNow(): Int").contains("can(\"book\")")
        )
    }

    @Test
    fun theSweepIsScheduledAndOwnedByTheManager() {
        // «زيارة من غير دفع» و«سعر خدمة اتغيّر» بيطلعوا من فحص على جهاز المدير، مش من
        // الشاشة اللي سجّلت — عشان يوصلوا لما المساعد هو اللي بيسجّل.
        val appSrc = flat(source(app))
        assertTrue("الفحص بيتجدول بعد الدخول", appSrc.contains("SweepSchedule.ensure(ctx)"))
        val worker = flat(source("src/main/java/com/drbadr/myclinic/core/UnpaidVisitWatch.kt"))
        assertTrue("وللمدير بس", worker.contains("if (!NotifyGate.isManager(app)) return Result.success()"))
        assertTrue(
            "وبيقرا زيارات النهاردة بالتاريخ مش createdAt",
            worker.contains("whereEqualTo(\"date\", todayText)")
        )
    }

    @Test
    fun everyDeleteWritesAnAuditRecord() {
        // مسح حجز ومسح دفعة ماكانش ليهم أي سجل خالص: الحذف بيتم على طول ومفيش مستند
        // بيفضل يقول إنه حصل ولا مين عمله. الدكتور طلب ٢٨/١٢ يعرف.
        val src = flat(source(repo))
        val patient = bodyOf(src, "override fun deletePatient(id: String)")
        assertTrue("مسح ملف المريض بيتسجل", patient.contains("Audit.write("))
        assertTrue("ونوعه patient_delete", patient.contains("Audit.KIND_DELETE"))
        val booking = bodyOf(src, "override fun deleteBooking(id: String)")
        assertTrue("مسح الحجز بيتسجل", booking.contains("Audit.write("))
        assertTrue("ونوعه booking_delete", booking.contains("Audit.KIND_BOOKING_DELETE"))
        val payment = bodyOf(src, "override fun deletePayment(id: String)")
        assertTrue("مسح الدفعة بيتسجل", payment.contains("Audit.write("))
        assertTrue("ونوعه payment_delete", payment.contains("Audit.KIND_PAYMENT_DELETE"))
    }

    @Test
    fun theRolloverNotificationIsWiredToTheWriteThatCausesIt() {
        // `RolloverNotify.show` كانت مكتوبة ومتحانة ومحدش بيناديها — يعني الدكتور طلب
        // إشعار «المواعيد اتحوّلت» (٢٠/١٢) وكان بيحصل في صمت. الفحص هنا على النداء
        // نفسه، جوه `rolloverNow` وبعد الكتابة.
        val body = flat(bodyOf(flat(source(app)), "fun rolloverNow(): Int"))
        assertTrue(
            "التحويل لازم يبلّغ بعد ما يكتب: مفيش RolloverNotify.show في rolloverNow",
            body.contains("RolloverNotify.show(")
        )
        assertTrue(
            "الإشعار بعد applyRollover، مش قبلها",
            body.indexOf("applyRollover(") < body.indexOf("RolloverNotify.show(")
        )
    }

    @Test
    fun rolloverWritesThePageFieldsOnlyUnderACompareAndSet() {
        // الفحص كان بيتأكد إن النقلة بتمشي على `patchExisting` (تعديل جزئي مش كتابة
        // كاملة). من ٢٩/١٢ المسار بقى `rollGuarded`: نفس التعديل الجزئي، **بس جوه
        // transaction** — لأن الكتابة على مرآة الجهاز من غير قراية السحابة هي اللي
        // كانت بتخلّي جهازين يقدّموا الحجز يومين. الشرطين بيتقاسوا هنا.
        val booking = flat(bodyOf(source(repo), "override fun rollBooking(b: Booking): WriteReceipt"))
        assertTrue("الحجز بيمشي على الحارس", booking.contains("rollGuarded("))
        assertTrue("والقرار من المستند مش من المرآة", booking.contains("bookingRollFields("))
        assertFalse("الكتابة الكاملة بترجّع حجز متمسوح وبتمسح createdAt", booking.contains("write(\"bookings\""))

        val followUp = flat(bodyOf(source(repo), "override fun rollFollowUp(f: FollowUp): WriteReceipt"))
        assertTrue("نفس المسار للمتابعة", followUp.contains("rollGuarded("))
        assertTrue("وقرارها من المستند", followUp.contains("followUpRollFields("))
        assertFalse("ونفس السبب", followUp.contains("write(\"followups\""))

        // الحارس نفسه: قراية جوه transaction، وكتابة **جزئية** بـupdate() — مش set()
        // اللي بيمسح أي حقل حد تاني كتبه على نفس المستند.
        val guard = flat(bodyOf(flat(source(repo)), "private fun rollGuarded("))
        assertTrue("الحارس transaction", guard.contains("db.runTransaction"))
        assertTrue("وبيقرا المستند جوه الـtransaction", guard.contains("tx.get(ref)"))
        assertTrue("وبيكتب جزئي", guard.contains("tx.update(ref,"))
        assertFalse("مفيش set جوه الحارس", guard.contains("tx.set("))
        assertFalse("والفشل مايتحطّش في الطابور بتاريخ محسوب على الجهاز", guard.contains("Outbox.enqueue("))
    }

    @Test
    fun applyRolloverGoesThroughThePatch() {
        val src = flat(source(rollover))
        val apply = bodyOf(src, "fun applyRollover(repo: ClinicRepo, roll: Rollover): Rollover")
        assertTrue("بينادي rollBooking", apply.contains("repo.rollBooking("))
        assertFalse("مش بيكتب الحجز كامل", apply.contains("repo.addBooking("))
        assertFalse("ولا المتابعة كاملة", apply.contains("repo.addFollowUp("))
        // **قرار 29/12**: المتابعة تتنقل يوم واحد، فمسار الكتابة بقى بيستخدم
        // `rollFollowUp` — نفس المسار اللي الصفحة بتستخدمه، مش كتابة جديدة.
        assertTrue("المتابعة بتتنقل بمسارها", apply.contains("repo.rollFollowUp("))
        val due = bodyOf(src, "fun rolloverDue(")
        assertFalse("ولا في rolloverDue نفسها", due.contains("due = today"))
        assertTrue("ويوم واحد بالظبط", due.contains("due = old.plusDays(1)"))
        assertTrue("ومرة واحدة في اليوم", due.contains("rolledAt"))
        assertTrue("والمتابعة بترجع في النتيجة", due.contains("Rollover(movedBookings, movedFollowUps)"))
    }

    @Test
    fun theHomeCheckoutBumpsTheScreenAfterItWrites() {
        val home = flat(bodyOf(source(screens), "fun HomeScreen(state: AppState)"))
        val at = home.indexOf("CheckoutDialog(")
        assertTrue("مفيش حوار حساب في الرئيسية", at >= 0)
        val tail = home.substring(at, minOf(home.length, at + 600))
        assertTrue(
            "بعد ما الحوار يخلص لازم الشاشة تقرا الأرقام الجديدة",
            tail.contains("state.bumpRevision()")
        )
    }
}
