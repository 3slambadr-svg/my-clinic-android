package com.drbadr.myclinic

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.MyClinicTheme
import com.drbadr.myclinic.ui.skins.Skins
import com.drbadr.myclinic.ui.themed.ThemedBookingsScreen
import com.drbadr.myclinic.ui.themed.ThemedInvoicesScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream
import java.time.Instant
import java.time.LocalDate

/**
 * لقطات فلوس الفواتير والحجوزات — الحاجات اللي الدكتور شافها بعينه على الشاشة.
 *
 * التلاتة اللي بيصوّرهم:
 *  1. مريض عليه دين قديم ٧٠٠ + زيارة النهاردة ٩٠٠ + دفعة ٧٠٠ على الحساب → اللي عليه ٩٠٠.
 *  2. زيارة صافيها صفر ومفيش دفع عليها → **مش «مدفوع»**.
 *  3. حجوزات: متابعة اتحسبت ٩٠٠ · حجز لسه مستني من غير رقم · حجز خدمة ٥٠٠ ماتحاسبش.
 *
 * **مريض من عندي** (`p-shot`) مش من بيانات العرض: بيانات العرض فيها زيارات ومدفوعات
 * جاهزة، فأي رقم فيها مش هيكون من الحالة اللي بعتها. المريض ده بيتضاف في الـrepo
 * بتاع اللقطة بس — مفيش أي كتابة على داتا حقيقية.
 */
@RunWith(AndroidJUnit4::class)
class MoneyShotsTest {

    @get:Rule
    val rule = createComposeRule()

    private val patient = "p-shot"

    private fun doctor(repo: ClinicRepo): AppState = AppState(demo = true, initialRepo = repo).apply {
        identity = IdentityState.Ready(
            "u-doctor", "doctor@clinic.test", Role.ADMIN, emptyMap(), name = "د/ إسلام"
        )
    }

    private fun shot(name: String) {
        val dir = InstrumentationRegistry.getInstrumentation().targetContext.filesDir
        runCatching {
            val bmp: Bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
            FileOutputStream(File(dir, "$name.png")).use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
            File(dir, "$name.status.txt").writeText("ok ${bmp.width}x${bmp.height}")
        }.onFailure { e ->
            File(dir, "$name.status.txt").writeText("failed: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    private fun freshRepo(): DemoRepo {
        val r = DemoRepo(canBrowsePatients = true)
        r.addPatient(Patient(patient, "مريض اللقطة"))
        return r
    }

    /** ١) دين قديم ٧٠٠ + زيارة النهاردة ٩٠٠ + دفعة ٧٠٠ على الحساب = ٩٠٠ لسه عليه. */
    private fun repoWithOldDebt(): ClinicRepo {
        val r = freshRepo()
        val now = Instant.now()
        r.addVisit(
            Visit("v-old", patient, now.minusSeconds(86_400L * 30),
                services = listOf(VisitLine("s1", "كشف", 700.0)))
        )
        r.addVisit(
            Visit("v-today", patient, now,
                services = listOf(VisitLine("s2", "حشو", 900.0)))
        )
        r.addPayment(Payment("pay-1", patient, 700.0, PayMethod.CASH, now, "u-doctor", note = "على الحساب"))
        return r
    }

    /** ٢) زيارة صافيها صفر ومفيش دفع عليها — لازم تبان مش مدفوعة. */
    private fun repoWithZeroVisit(): ClinicRepo {
        val r = freshRepo()
        val now = Instant.now()
        r.addVisit(
            Visit("v-zero", patient, now,
                services = listOf(VisitLine("s1", "كشف", 0.0)))
        )
        return r
    }

    /** ٣) متابعة اتحسبت ٩٠٠ · حجز مستني من غير رقم · حجز خدمة ٥٠٠ ماتحاسبش. */
    private fun repoWithBookings(): ClinicRepo {
        val r = freshRepo()
        val now = Instant.now()
        val day = LocalDate.now()
        r.addBooking(
            Booking("b-follow", patient, "مريض اللقطة", day, now,
                isFollowUp = true, serviceName = "متابعة", price = 0.0)
        )
        r.settleBookingMoney("b-follow", 900.0, 0.0, 900.0)
        r.addBooking(
            Booking("b-wait", patient, "مريض اللقطة", day, now.plusSeconds(60),
                serviceName = "حشو", price = 0.0, pricePending = true)
        )
        r.addBooking(
            Booking("b-500", patient, "مريض اللقطة", day, now.plusSeconds(120),
                serviceName = "تنظيف", serviceId = "s3", price = 500.0)
        )
        return r
    }

    /** الساعة بإيدنا — نفس سبب `PlanCardShotTest`: شاشة فيها فلوس مابتسكنش لوحدها. */
    private fun settle() {
        rule.mainClock.advanceTimeBy(1_200)
        rule.waitForIdle()
    }

    private fun renderInvoices(repo: ClinicRepo) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            MyClinicTheme(dark = true, skin = Skins.byId("royal_gold")) {
                ThemedInvoicesScreen(doctor(repo))
            }
        }
        settle()
    }

    private fun renderBookings(repo: ClinicRepo) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            MyClinicTheme(dark = true, skin = Skins.byId("royal_gold")) {
                ThemedBookingsScreen(doctor(repo))
            }
        }
        settle()
    }

    @Test
    fun invoicesOldDebtPlusToday() {
        renderInvoices(repoWithOldDebt())
        shot("invoices-old-debt")
    }

    @Test
    fun invoicesZeroNetVisit() {
        renderInvoices(repoWithZeroVisit())
        shot("invoices-zero-visit")
    }

    @Test
    fun bookingsPrices() {
        renderBookings(repoWithBookings())
        shot("bookings-prices")
    }
}
