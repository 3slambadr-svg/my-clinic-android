package com.drbadr.myclinic

import com.drbadr.myclinic.core.DemoRepo
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.ui.patients.statementRows
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * تاريخ الخصم وترتيب اليوم في الكشف (طلبه ٢٩/١٢ 18:58).
 *
 * **أ) ١٩٧٠.** `AddDiscountDialog` كان بيكتب `Fmt.date(now)` = `dd/MM/yyyy`، والقارئ
 * (`discountInstant`) كان بيفهم ISO بس. فكل خصم اتسجل من التطبيق كان تاريخه «مش مفهوم»:
 * بينزل ١٩٧٠ في الكشف، وبيغيب من تقارير الفترة (لأن `discountDay` بترجّع null).
 * الإصلاح من الطرفين: الكاتب بقى يكتب ISO، والقارئ بقى يفهم الصيغة القديمة كمان.
 *
 * **ب) الترتيب.** جوه اليوم الواحد: الخدمات مع بعض، بعدهم المدفوعات، بعدهم الخصومات —
 * مش بالوقت، لأن الخصم تاريخه ٠٠:٠٠ فكان بيقعد قبل الزيارة.
 */
class DiscountDateAndOrderTest {

    private val zone: ZoneId = ZoneId.of("Africa/Cairo")
    private val day: LocalDate = LocalDate.of(2026, 12, 29)

    private fun at(hour: Int): Instant = day.atTime(hour, 0).atZone(zone).toInstant()

    @Test
    fun `a discount written in the display format is not read as 1970`() {
        val repo = DemoRepo(day, canBrowsePatients = true)
        repo.addDiscount(
            Discount(
                id = "d-old",
                patientId = "p1",
                amount = 100.0,
                // الصيغة اللي كان `AddDiscountDialog` بيكتب بيها
                date = "29/12/2026",
                note = "خصم كشف",
                createdAt = at(10).toString()
            )
        )

        val rows = statementRows(repo, "p1")
        assertTrue(
            "مفيش سطر بتاريخ ١٩٧٠ — " + rows.filter { it.at == Instant.EPOCH },
            rows.none { it.at == Instant.EPOCH }
        )
        val line = rows.first { it.label.startsWith("خصم") }
        assertEquals("وبيتقري على اليوم اللي اتكتب", day, line.at.atZone(zone).toLocalDate())

        // ونفس الشيء في كشف الكور، ومابيتقالش عنه «تاريخ مش مفهوم».
        val core = Money(repo).statement("p1", 50)
        assertTrue(
            "الكشف مابيقولش «تاريخ مش مفهوم» على خصم مكتوب بالصيغة القديمة",
            core.none { it.text.contains("تاريخ مش مفهوم") }
        )
    }

    @Test
    fun `the discount date reads the same whichever way it was stored`() {
        assertEquals(
            "اليوم بصيغة ISO",
            "29/12/2026",
            com.drbadr.myclinic.core.discountDateText(Discount("a", "p1", 1.0, "2026-12-29", "", ""))
        )
        assertEquals(
            "والصيغة القديمة اللي التطبيق كتبها",
            "29/12/2026",
            com.drbadr.myclinic.core.discountDateText(Discount("b", "p1", 1.0, "29/12/2026", "", ""))
        )
    }

    @Test
    fun `inside one day the services come first, then the payments, then the discounts`() {
        val repo = DemoRepo(day, canBrowsePatients = true)
        repo.addVisit(
            Visit(
                id = "v-order", patientId = "p2", at = at(15),
                services = listOf(VisitLine("s1", "كشف", 300.0)),
                priceOverride = 300.0
            )
        )
        repo.addPayment(
            Payment("pay-order", "p2", 100.0, PayMethod.CASH, at(16), "د. محمود")
        )
        // خصم يومه النهاردة وتاريخه ٠٠:٠٠ — هو اللي كان بيقعد فوق الزيارة.
        repo.addDiscount(
            Discount("d-order", "p2", 50.0, day.toString(), "", at(9).toString())
        )

        val sameDay = statementRows(repo, "p2")
            .filter { it.at.atZone(zone).toLocalDate() == day }

        assertEquals(
            "خدمات، بعدهم مدفوعات، بعدهم خصومات — " + sameDay.map { it.label },
            listOf("كشف", "دفعة · كاش", "خصم"),
            sameDay.map { it.label }
        )
    }
}
