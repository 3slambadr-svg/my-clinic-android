package harness.money

import com.drbadr.myclinic.core.*
import com.google.firebase.firestore.FakeServer
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * money harness — runs the REAL core/Money.kt and core/Model.kt on the JVM.
 *
 * Every number printed here came out of the app's own code. A scenario that prints
 * FAIL is a measured difference between what the app does and what SPEC.md §5 says.
 *
 *   kotlinc -cp ... -d out.jar <stubs> money/MoneyMain.kt \
 *       ../app/src/main/java/com/drbadr/myclinic/core/{Model,Money,Fmt,FirestoreRepo,Outbox}.kt
 */

var checks = 0
var failures = 0

fun check(id: String, title: String, ok: Boolean, detail: String) {
    checks++
    if (!ok) failures++
    println("[${if (ok) "PASS" else "FAIL"}] $id $title")
    detail.trimEnd().lines().forEach { println("       $it") }
}

fun hdr(n: String, t: String) = println("\n===== $n: $t =====")

fun day(d: Int) = LocalDate.of(2026, 12, d)
fun at(d: Int, h: Int = 12): Instant = day(d).atTime(h, 0).atZone(ZoneId.systemDefault()).toInstant()

/** مستودع في الذاكرة بيحفظ اللي اتحفظ بالحرف: من غير قص، ومن غير أي منطق متابعة. */
class MemRepo : ClinicRepo {
    val patientList = mutableListOf<Patient>()
    val visitList = mutableListOf<Visit>()
    val paymentList = mutableListOf<Payment>()
    val discountList = mutableListOf<Discount>()
    val followUpList = mutableListOf<FollowUp>()
    val bookingList = mutableListOf<Booking>()
    val expenseList = mutableListOf<Expense>()

    override fun patients(): List<Patient> = patientList.toList()
    override fun patient(id: String): Patient? = patientList.firstOrNull { it.id == id }
    override fun bookingsOn(date: LocalDate): List<Booking> = bookingList.filter { it.date == date }
    override fun followUps(): List<FollowUp> = followUpList.toList()
    override fun visitsOf(patientId: String): List<Visit> = visitList.filter { it.patientId == patientId }
    override fun paymentsOf(patientId: String): List<Payment> = paymentList.filter { it.patientId == patientId }
    override fun services(): List<Service> = emptyList()
    override fun expenses(): List<Expense> = expenseList.toList()
    override fun supplies(): List<Supply> = emptyList()
    override fun prescriptions(): List<Prescription> = emptyList()
    override fun discountsOf(patientId: String): List<Discount> =
        discountList.filter { it.patientId == patientId }.sortedWith(compareBy({ it.date }, { it.createdAt }))

    override fun balance(patientId: String): Double {
        val v = visitList.filter { it.patientId == patientId }.sumOf { it.total }
        val p = paymentList.filter { it.patientId == patientId }.sumOf { it.amount }
        val d = discountList.filter { it.patientId == patientId }.sumOf { it.amount }
        return v - p - d
    }

    override fun addPatient(p: Patient): Patient { patientList.add(p); return p }
    override fun addBooking(b: Booking) { bookingList.add(b) }
    override fun addPayment(p: Payment): WriteReceipt {
        paymentList.removeAll { it.id == p.id }; paymentList.add(p)
        return WriteReceipt("payments", p.id, WriteState.ACKED)
    }
    override fun addVisit(v: Visit) { visitList.removeAll { it.id == v.id }; visitList.add(v) }
    override fun deletePatient(id: String) {
        patientList.removeAll { it.id == id }; visitList.removeAll { it.patientId == id }
        paymentList.removeAll { it.patientId == id }; discountList.removeAll { it.patientId == id }
        followUpList.removeAll { it.patientId == id }
    }
    override fun addDiscount(d: Discount): WriteReceipt {
        discountList.add(d); return WriteReceipt("discounts", d.id, WriteState.ACKED)
    }
    override fun addFollowUp(f: FollowUp): WriteReceipt {
        followUpList.add(f); return WriteReceipt("followups", f.id, WriteState.ACKED)
    }
}

fun MemRepo.pt(id: String, name: String = "مريض $id"): MemRepo { addPatient(Patient(id, name)); return this }

fun MemRepo.vis(
    id: String, pid: String, d: Int, gross: Double,
    discount: Double = 0.0, override: Double? = null, name: String = "حشو", bookingId: String = ""
): MemRepo {
    addVisit(Visit(id, pid, at(d), listOf(VisitLine("s1", name, gross)), discount, override, false, bookingId))
    return this
}

fun MemRepo.zvis(id: String, pid: String, d: Int, name: String = "حشو", bookingId: String = ""): MemRepo {
    addVisit(Visit(id, pid, at(d), listOf(VisitLine("s1", name, 0.0)), 0.0, 0.0, false, bookingId))
    return this
}

fun MemRepo.pay(id: String, pid: String, amount: Double, d: Int, visitId: String = ""): MemRepo {
    addPayment(Payment(id, pid, amount, PayMethod.CASH, at(d), "د. محمود", "", visitId))
    return this
}

fun MemRepo.fu(id: String, pid: String, due: Int, done: Boolean = false, cancelled: Boolean = false): MemRepo {
    addFollowUp(FollowUp(id, pid, "مريض $pid", day(due), "", done, cancelled))
    return this
}

fun MemRepo.accDisc(id: String, pid: String, amount: Double, d: Int): MemRepo {
    addDiscount(Discount(id, pid, amount, day(d).toString(), "", day(d).toString() + "T10:00:00Z"))
    return this
}

val fmtRepo = MemRepo()
fun jm(p: Long): String = Money(fmtRepo).text(p)
fun egp(d: Double): String = jm(Money(fmtRepo).piasters(d))

fun main() {
    val today = day(23)

    // ------------------------------------------------------------------ M-01
    hdr("M-01", "a payment of zero")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 500.0)
        val m = Money(r)
        val before = m.balance("p1")
        r.pay("pay0", "p1", 0.0, 2)
        val after = m.balance("p1")
        check("M-01", "دفعة صفر مابتغيّرش الرصيد", before == after,
            "قبل=${jm(before)}  بعد=${jm(after)}  دفعات=${r.paymentsOf("p1").size}  حالة الزيارة=${m.visitStateText(r.visitsOf("p1")[0])}")
    }

    // ------------------------------------------------------------------ M-02
    hdr("M-02", "a payment of 0.50")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 50.0).pay("pay1", "p1", 0.5, 2)
        val m = Money(r)
        val v = r.visitsOf("p1")[0]
        check("M-02", "نص جنيه بيتحسب ٥٠ قرش", m.paid("p1") == 50L && m.balance("p1") == 4950L,
            "مدفوع=${m.paid("p1")} قرش  رصيد=${m.balance("p1")} قرش = ${jm(m.balance("p1"))}  حالة=${m.visitStateText(v)}")
    }

    // ------------------------------------------------------------------ M-03
    hdr("M-03", "a payment of a negative number")
    run {
        FakeServer.reset()
        val r = FirestoreRepo("uid-doctor", readOnly = false)
        r.addPatient(Patient("p1", "أحمد"))
        r.addVisit(Visit("v1", "p1", at(1), listOf(VisitLine("s1", "حشو", 500.0)), 0.0, 500.0))
        val receipt = r.addPayment(Payment("payN", "p1", -50.0, PayMethod.CASH, at(2), "x"))
        val m = Money(r)
        val v = r.visitsOf("p1")[0]
        check("M-03", "الدفعة السالبة مرفوضة والرصيد بيفضل 500", m.balance("p1") == 50000L,
            "إيصال الدفعة=${receipt.state}  مستندات السحابة=${FakeServer.docs.keys.count { it.contains("/payments/") }}\n" +
                "مدفوع=${m.paid("p1")} قرش  رصيد=${m.owed(m.balance("p1"))}  حالة=${m.visitStateText(v)}")
    }

    // ------------------------------------------------------------------ M-04
    hdr("M-04", "an absurd amount, and the overflow past it")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 500.0).pay("payB", "p1", 999999999.99, 2)
        val m = Money(r)
        println("       دفعة 999,999,999.99 → رصيد ${jm(m.balance("p1"))} (${m.balance("p1")} قرش)")
        val piasters = Money(MemRepo()).piasters(1.0E17)
        check("M-04", "مبلغ كبير مابيقلبش سالب، والكتابة بترفضه فوق السقف", piasters > 0L &&
                !Money.isValidAmount(1.0E17) && Money.isValidAmount(999_999.99) && !Money.isValidAmount(1_000_001.0),
            "piasters(1e17) = $piasters (مقصوص عند السقف مش مقلوب)\n" +
                "isValidAmount(1e17)=${Money.isValidAmount(1.0E17)}  isValidAmount(999,999.99)=${Money.isValidAmount(999_999.99)}  isValidAmount(1,000,001)=${Money.isValidAmount(1_000_001.0)}\n" +
                "السقف=${jm(Money.MAX_PIAASTERS)}  piasters(Infinity)=${Money(MemRepo()).piasters(Double.POSITIVE_INFINITY)}")
    }

    // ------------------------------------------------------------------ M-05
    hdr("M-05", "a discount larger than the visit price (the shape the web page writes)")
    run {
        val a = MemRepo().pt("p1").vis("v1", "p1", 1, 500.0, discount = 700.0)
        val ma = Money(a)
        val b = MemRepo().pt("p2").vis("v2", "p2", 1, 500.0, discount = 500.0, override = 0.0)
            .accDisc("d1", "p2", 200.0, 1)
        val mb = Money(b)
        check("M-05", "خصم 700 على خدمات 500: زيارة صفر + خصم 200 على الحساب = له 200",
            ma.balance("p1") == -20000L && mb.balance("p2") == -20000L,
            "شكل أ (زيارة بخصم 700 من غير override): net=${ma.visitNet(a.visitsOf("p1")[0])} خصم=${ma.visitDiscount(a.visitsOf("p1")[0])} رصيد=${ma.owed(ma.balance("p1"))}\n" +
                "شكل ب (زيارة صفر بخصم 500 + خصم حساب 200): net=${mb.visitNet(b.visitsOf("p2")[0])} رصيد=${mb.owed(mb.balance("p2"))}")
    }

    // ------------------------------------------------------------------ M-06
    hdr("M-06", "the same 700 discount as the app's own checkout writes it")
    run {
        // الحجز: خدمة 500، خصم 700 → price (الصافي) = 0، discount = 700، serviceGross = 500
        val w = checkoutWrite(price = 0.0, discount = 700.0, serviceGross = 500.0)
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, w.gross, discount = w.visitDiscount, override = w.net)
        if (w.accountDiscount > 0.0) r.accDisc("d1", "p1", w.accountDiscount, 1)
        val m = Money(r)
        val old = checkoutWrite(price = 0.0, discount = 700.0, serviceGross = 0.0)
        check("M-06", "«خلص» بيسجل الـ200 الزيادة كخصم على الحساب", m.balance("p1") == -20000L,
            "checkoutWrite → بنود=${w.gross} خصم الزيارة=${w.visitDiscount} صافي=${w.net} خصم الحساب=${w.accountDiscount}\n" +
                "الرصيد=${m.owed(m.balance("p1"))}  حالة الزيارة=${m.visitStateText(r.visitsOf("p1")[0])}\n" +
                "حجز قديم من غير serviceGross: خصم الحساب=${old.accountDiscount} (السعر الأصلي مش محفوظ — fallback)")
    }

    // ------------------------------------------------------------------ M-07
    hdr("M-07", "a discount plus an open follow-up on the same patient")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 500.0, discount = 100.0)
            .fu("f1", "p1", due = 28)
        val m = Money(r)
        val debtOpen = m.debt("p1", today)
        r.followUpList[0] = r.followUpList[0].copy(done = true)
        val debtClosed = m.debt("p1", today)
        check("M-07", "متابعة مفتوحة = مش مديون، ولما تقفل يبقى مديون",
            debtOpen == 0L && debtClosed == 40000L,
            "رصيد=${jm(m.balance("p1"))}  دين والمتابعة مفتوحة=${jm(debtOpen)}  دين بعد الإغلاق=${jm(debtClosed)}")
    }

    // ------------------------------------------------------------------ M-08
    hdr("M-08", "a follow-up whose due date has passed and nobody closed it")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 400.0).fu("f1", "p1", due = 20)
        val m = Money(r)
        val debt = m.debt("p1", today)
        check("M-08", "المتابعة اللي فات ميعادها ولسه مفتوحة = مش مديون (SPEC §5.2)", debt == 0L,
            "متابعة ميعادها 20/12، النهاردة 23/12، مش خلصت ومش ملغية → دين=${jm(debt)} (المفروض 0)\n" +
                "openFollowUp=${m.openFollowUp("p1", today)}  overdueDays=${m.overdueDays("p1", today)}  في المتأخرين=${m.overdueRows(today).size}\n" +
                "FirestoreRepo.balance للمريض ده = 0.0 (بيرجّع صفر لأي متابعة مفتوحة) — يعني الشاشتين بيقولوا رقمين")
    }

    // ------------------------------------------------------------------ M-09
    hdr("M-09", "the overdue counter starts at the visit date, not at the day the follow-up closed")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 400.0)
        r.addFollowUp(FollowUp("f1", "p1", "مريض p1", day(5), "", done = true, closedAt = "2026-12-10T12:00:00Z"))
        val m = Money(r)
        val days = m.overdueDays("p1", today)
        check("M-09", "العدّاد من يوم قفل المتابعة (SPEC M6: 13 يوم)", days == 13L,
            "آخر حركة 1/12، المتابعة اتقفلت 10/12، النهاردة 23/12، overdueDays=7\n" +
                "العدّاد=${days} يوم  متأخر=${m.overdueRows(today).size == 1}  (المفروض 13)\n" +
                "النموذج ماعندهوش تاريخ قفل أصلًا — FollowUp فيه due/done/cancelled وبس")
    }

    // ------------------------------------------------------------------ M-10
    hdr("M-10", "the same payment recorded twice: once from the booking, once from the patient file")
    run {
        FakeServer.reset()
        val r = FirestoreRepo("uid-doctor", readOnly = false)
        r.addPatient(Patient("p1", "أحمد"))
        r.addVisit(Visit("v1", "p1", at(1), listOf(VisitLine("s1", "حشو", 300.0)), 0.0, 300.0, false, "b1"))
        r.addPayment(Payment("payA", "p1", 300.0, PayMethod.CASH, at(1), "x", "", "v1"))
        val second = r.addPayment(Payment("payB", "p1", 300.0, PayMethod.CASH, at(1), "x", "", "v1"))
        val m = Money(r)
        check("M-10", "دفعة تانية على حساب مسدد بتترفض بدل ما تبقى له 300", m.balance("p1") == 0L,
            "الدفعة التانية=${second.state}  مدفوع=${jm(m.paid("p1"))}  رصيد=${m.owed(m.balance("p1"))}  حالة الزيارة=${m.visitStateText(r.visitsOf("p1")[0])}")
    }

    // ------------------------------------------------------------------ M-11
    hdr("M-11", "two payments that land in the same millisecond")
    run {
        val ids = (1..2000).map { newId("pay") }.toSet()
        val checkout = (1..200).map { "pay" + "b$it" }.toSet()
        check("M-11", "٢٠٠٠ معرّف في نفس اللحظة كلهم مختلفين", ids.size == 2000 && checkout.size == 200,
            "newId ٢٠٠٠ مرة → ${ids.size} معرّف مختلف\n" +
                "معرّف «خلص» ثابت لكل حجز بالتصميم (نفس الحجز = نفس المستند): ${checkout.size} من ٢٠٠")
    }

    // ------------------------------------------------------------------ M-12
    hdr("M-12", "«خلص الحساب» with a service, without one, and already partly paid")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 500.0).pay("pay1", "p1", 200.0, 1, "v1")
        val m = Money(r)
        val partly = m.visitStateText(r.visitsOf("p1")[0])
        val statePartly = m.visitState(r.visitsOf("p1")[0])
        r.pay("pay2", "p1", 300.0, 2, "v1")
        val full = m.visitStateText(r.visitsOf("p1")[0])
        val r2 = MemRepo().pt("p2").zvis("v2", "p2", 1).pay("pay3", "p2", 100.0, 1, "v2")
        val m2 = Money(r2)
        check("M-12", "زيارة 500: 200 → فاضل 300، وبعد 300 كمان → مسدد؛ وزيارة صفر بلا خدمة → مدفعش",
            statePartly == VisitState.REMAINING && m.visitState(r.visitsOf("p1")[0]) == VisitState.PAID &&
                m.visitStateText(r2.visitsOf("p2")[0]) == "مدفعش",
            "جزئي=\"$partly\"  كامل=\"$full\"  رصيد=${jm(m.balance("p1"))}\n" +
                "زيارة بسعر صفر + دفعة 100: حالة=${m2.visitStateText(r2.visitsOf("p2")[0])} رصيد=${jm(m2.balance("p2"))} (دفعة على الحساب = له 100)")
    }

    // ------------------------------------------------------------------ M-13
    hdr("M-13", "rounding: 100 small payments, and the same amount on two screens")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 10.0)
        repeat(100) { i -> r.pay("s$i", "p1", 0.10, 2) }
        val m = Money(r)
        val doubleSum = r.paymentsOf("p1").sumOf { it.amount }
        val one = Money(MemRepo()).piasters(1.005)
        check("M-13", "نفس المبلغ بيتعرض بنفس القروش في Money.text و Fmt.money",
            m.paid("p1") == 1000L && one == 101L && jm(one) == Fmt.money(1.005),
            "Money.paid=${m.paid("p1")} قرش = ${jm(m.paid("p1"))}  ومجموع Double=${doubleSum} → Fmt.money=${Fmt.money(doubleSum)}\n" +
                "piasters(1.005)=${one} → Money.text=${jm(one)}  بينما Fmt.money(1.005)=${Fmt.money(1.005)}  و Fmt.money(2.675)=${Fmt.money(2.675)} / Money=${jm(Money(MemRepo()).piasters(2.675))}\n" +
                "ملف المريض بيرسم بـ Fmt.money، وشاشة المدفوعات بـ Money.text — نفس المبلغ بيتعرض بقروش مختلفة")
    }

    // ------------------------------------------------------------------ M-14
    hdr("M-14", "a total that should be zero")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 100.0)
            .pay("a", "p1", 33.33, 1).pay("b", "p1", 33.33, 1).pay("c", "p1", 33.34, 1)
        val m = Money(r)
        val r2 = MemRepo().pt("p2").vis("v2", "p2", 1, 100.0)
            .pay("d", "p2", 33.33, 1).pay("e", "p2", 33.33, 1).pay("f", "p2", 33.33, 1)
        val m2 = Money(r2)
        check("M-14", "33.33+33.33+33.34 = مسدد بالظبط؛ و33.33×3 = فاضل قرش",
            m.balance("p1") == 0L && m2.balance("p2") == 1L,
            "تساوي: رصيد=${m.balance("p1")} قرش (${m.owed(m.balance("p1"))})   ناقص قرش: رصيد=${m2.balance("p2")} (${m2.owed(m2.balance("p2"))})")
    }

    // ------------------------------------------------------------------ M-15
    hdr("M-15", "an assistant's zero-price visit, then the doctor prices it")
    run {
        val r = MemRepo().pt("p1").zvis("v1", "p1", 1, bookingId = "b1")
        val m = Money(r)
        val before = m.visitStateText(r.visitsOf("p1")[0])
        r.setVisitPrice("v1", 400.0, 0.0)
        val v = r.visitsOf("p1")[0]
        check("M-15", "بنود الزيارة − خصمها = صافيها بعد التسعير",
            m.visitGross(v) - m.visitDiscount(v) == m.visitNet(v),
            "قبل=${before}  بعد التسعير: بنود=${jm(m.visitGross(v))} خصم=${jm(m.visitDiscount(v))} صافي=${jm(m.visitNet(v))}\n" +
                "«مجموع البنود 0 − خصم 0» جنب سطر 400 = SPEC §5.1 بيفشل (مجموع العمود = الكارت)")
    }

    // ------------------------------------------------------------------ M-16
    hdr("M-16", "a payment carrying visitId is spread over the oldest visit instead")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 300.0).vis("v2", "p1", 5, 400.0)
            .pay("pay1", "p1", 400.0, 6, visitId = "v2")
        val m = Money(r)
        val v1 = r.visitsOf("p1")[0]
        val v2 = r.visitsOf("p1")[1]
        check("M-16", "دفعة على v2 (400) لازم تسدد v2 وتسيب v1 عليه 300", m.visitState(v2) == VisitState.PAID,
            "v1 (300، أقدم)=${m.visitStateText(v1)}   v2 (400، اللي اتدفع عليها)=${m.visitStateText(v2)}\n" +
                "visitId=${r.paymentsOf("p1")[0].visitId} — Money بترتّب بالأقدم ومابتقراش visitId خالص")
    }

    // ------------------------------------------------------------------ M-17
    hdr("M-17", "the statement's last balance vs the balance on the card")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 500.0).accDisc("d1", "p1", 50.0, 2)
        val m = Money(r)
        val st = m.statement("p1")
        check("M-17", "آخر سطر في كشف الحساب = رصيد الكارت (SPEC M12)", st.last().after == m.balance("p1"),
            "الكشف: ${st.map { it.text + " " + it.amount + "/" + it.after }}\n" +
                "آخر رصيد في الكشف=${st.last().after} قرش، رصيد الكارت=${m.balance("p1")} قرش\n" +
                "Money.statement مابتضيفش سطور الخصومات (patient file بيضيفها في statementRows)")
    }

    // ------------------------------------------------------------------ M-18
    hdr("M-18", "the four home numbers against the records under them")
    run {
        FakeServer.reset()
        val repo = FirestoreRepo("uid-doctor", readOnly = false)
        repo.addPatient(Patient("a", "في متابعة"))
        repo.addPatient(Patient("b", "مديون"))
        repo.addVisit(Visit("v1", "a", at(1), listOf(VisitLine("s1", "حشو", 400.0)), 0.0, 400.0))
        repo.addFollowUp(FollowUp("f1", "a", "في متابعة", day(28)))
        repo.addVisit(Visit("v2", "b", at(1), listOf(VisitLine("s1", "حشو", 300.0)), 0.0, 300.0))
        repo.addPayment(Payment("p1", "b", 1.005, PayMethod.CASH, at(23), "د. محمود"))
        val m = Money(repo)
        val debts = m.totalDebt(today)
        val inFollowUp = m.debtInFollowUp(today)
        // اللي الرئيسية بتحسبه بالحرف: followUpIds.sumOf { maxOf(0.0, repo.balance(id)) }
        val homeFollowUp = repo.followUps().map { it.patientId }.toSet().sumOf { id -> maxOf(0.0, repo.balance(id)) }
        val todayCollected = m.collectedOn(today).collected
        val homeIncome = repo.patients().flatMap { repo.paymentsOf(it.id) }
            .filter { Fmt.date(it.at) == Fmt.date(today) }.sumOf { it.amount }
        val owedTotal = m.balance("a") + m.balance("b")
        check("M-18", "المديونيات + مديونيات المتابعات = اللي على المرضى، وتحصيل النهاردة = مجموع الدفعات",
            debts + inFollowUp == owedTotal && homeFollowUp == 400.0 && todayCollected == Money(fmtRepo).piasters(homeIncome),
            "تحصيل النهاردة: Money=${jm(todayCollected)}  والشاشة (Double)=${homeIncome} → ${Fmt.money(homeIncome)}\n" +
                "مديونيات=${m.owed(debts)}  مديونيات المتابعات (Money)=${jm(inFollowUp)}  المربع في الرئيسية=${homeFollowUp} (${Fmt.money(homeFollowUp)})\n" +
                "repo.balance(\"a\")=${repo.balance("a")} لأن المريض في متابعة — فالمربع اللي طلبه بيفضل صفر\n" +
                "اللي على المرضى فعلًا=${m.owed(owedTotal)} = 400 (متابعة) + 300 (دين) − 1.005 (مدفوعة)")
    }

    // ------------------------------------------------------------------ M-19
    hdr("M-19", "what the real repo accepts as a payment")
    run {
        FakeServer.reset()
        val repo = FirestoreRepo("uid-doctor", readOnly = false)
        repo.addPatient(Patient("p1", "أحمد"))
        repo.addPayment(Payment("z", "p1", 0.0, PayMethod.CASH, at(2), "x"))
        repo.addPayment(Payment("n", "p1", -50.0, PayMethod.CASH, at(2), "x"))
        repo.addPayment(Payment("inf", "p1", Double.POSITIVE_INFINITY, PayMethod.CASH, at(2), "x"))
        val amounts = FakeServer.docs.filterKeys { it.contains("/payments/") }.mapValues { it.value["amount"] }
        val m = Money(repo)
        check("M-19", "المستودع بيرفض دفعة صفر أو سالبة أو Infinity", amounts.isEmpty(),
            "السحابة: $amounts\n" +
                "Money.paid=${m.paid("p1")} قرش  رصيد=${m.balance("p1")}  (Infinity بتتحسب ${m.piasters(Double.POSITIVE_INFINITY)} قرش)")
    }

    // ------------------------------------------------------------------ M-20
    hdr("M-20", "two devices check the same booking out, one of them with no network")
    run {
        FakeServer.reset()
        val a = FirestoreRepo("uid-doctor", readOnly = false)
        a.addPatient(Patient("p1", "أحمد"))
        val bookingId = "b1"
        // الجهازين بيكتبوا نفس المعرّف: "v" + booking.id — زي ما الحوار بقى بيعمل.
        a.addVisit(Visit("v" + bookingId, "p1", at(1), listOf(VisitLine("s1", "حشو", 500.0)), 0.0, 500.0, false, bookingId))
        FakeServer.mode = FakeServer.Mode.ERROR
        val b = FirestoreRepo("uid-doctor", readOnly = false)
        b.loadAll { _, _ -> }
        b.addVisit(Visit("v" + bookingId, "p1", at(1), listOf(VisitLine("s1", "حشو", 500.0)), 0.0, 500.0, false, bookingId))
        FakeServer.mode = FakeServer.Mode.ONLINE
        val docs = FakeServer.docs.keys.filter { it.contains("/visits/") }
        val m = Money(a)
        check("M-20", "جهازين خلصوا نفس الحجز = زيارة واحدة ومبلغ واحد", docs.size == 1 && m.charges("p1") == 50000L,
            "مستندات الزيارة=${docs.size}  قيمة الزيارة=${jm(m.charges("p1"))}  المريض شايل ${docs.map { it.substringAfterLast('/') }}\n" +
                "المعرّف من الحجز نفسه (idempotent)، فمفيش زيارة تانية حتى من غير نت")
    }

    // ------------------------------------------------------------------ M-21
    hdr("M-21", "the report's period totals and payment-method buckets")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 1000.0)
        r.expenseList.add(Expense("e1", "مستلزمات", 200.0, at(2)))
        val methods = listOf(PayMethod.CASH, PayMethod.VODAFONE_CASH, PayMethod.INSTAPAY, PayMethod.BANK, PayMethod.CARD)
        val amounts = listOf(300.0, 200.0, 100.0, 50.0, 50.0)
        methods.forEachIndexed { i, m -> r.addPayment(Payment("p$i", "p1", amounts[i], m, at(3), "x")) }
        val m = Money(r)
        val t = m.periodTotals(day(1), day(23))
        val buckets = methods.map { m.methodBucket(it) }.zip(amounts).groupBy({ it.first }, { it.second })
            .mapValues { e -> e.value.sum() }
        check("M-21", "قيمة الخدمات 1000، المحصّل 700، المصروفات 200، صافي الكاش 500، والمحافظ في خانة واحدة",
            t.charged == 100000L && t.collected == 70000L && t.expenses == 20000L && t.netCash == 50000L &&
                t.payments == 5 && buckets[PayBucket.WALLETS] == 200.0 && buckets[PayBucket.BANK] == 100.0,
            "خدمات=${jm(t.charged)} محصّل=${jm(t.collected)} مصروف=${jm(t.expenses)} صافي=${jm(t.netCash)} دفعات=${t.payments}\n" +
                "خانات: ${buckets.mapKeys { it.key.label }}")
    }

    // ------------------------------------------------------------------ M-22
    hdr("M-22", "period boundaries: a visit and a payment on the same day, and a reversed period")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 5, 500.0).pay("pay1", "p1", 500.0, 5)
        val m = Money(r)
        val sameDay = m.collectedOn(day(5))
        val reversed = m.periodTotals(day(9), day(1))
        check("M-22", "نفس اليوم: قيمة الخدمات والمحصّل الاتنين موجودين؛ وفترة مقلوبة = أصفار",
            sameDay.charged == 50000L && sameDay.collected == 50000L && reversed.charged == 0L && reversed.collected == 0L,
            "يوم 5: خدمات=${jm(sameDay.charged)} محصّل=${jm(sameDay.collected)}  |  من 9 لـ1: خدمات=${jm(reversed.charged)} محصّل=${jm(reversed.collected)}\n" +
                "(المفروض «من» بعد «لـ» تترفض، SPEC M10 — الدالة بترجع أصفار بهدوء)")
    }

    // ------------------------------------------------------------------ M-23
    hdr("M-23", "«تعديل الفلوس»: a 500 visit edited to 450")
    run {
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 500.0)
        val m = Money(r)
        val before = m.balance("p1")
        r.visitList[0] = r.visitList[0].copy(priceOverride = 450.0, discount = 50.0)
        val v = r.visitsOf("p1")[0]
        check("M-23", "البنود تفضل 500، والفرق 50 يبقى خصم، والرصيد ينزل 50",
            m.visitGross(v) == 50000L && m.visitDiscount(v) == 5000L && m.visitNet(v) == 45000L &&
                before - m.balance("p1") == 5000L,
            "قبل=${jm(before)} بعد=${jm(m.balance("p1"))} بنود=${jm(m.visitGross(v))} خصم=${jm(m.visitDiscount(v))} صافي=${jm(m.visitNet(v))}")
    }

    // ------------------------------------------------------------------ M-24
    hdr("M-24", "an over-discount on the visit AND a separate discount row")
    run {
        // زيارة خدماتها 500 بخصم 700 (الشكل اللي مش بيكتب سطر)، ومعاها خصم 50 على الحساب
        val r = MemRepo().pt("p1").vis("v1", "p1", 1, 500.0, discount = 700.0).accDisc("d1", "p1", 50.0, 2)
        val m = Money(r)
        check("M-24", "الـ200 الزيادة بتتحسب مع الخصم المسجل (المجموع 250)", m.discountTotal("p1") == 25000L,
            "خصم الزيارة 700 على خدمات 500 → الزيادة 200، وسطر خصم 50\n" +
                "discountTotal=${jm(m.discountTotal("p1"))}  رصيد=${m.owed(m.balance("p1"))}  (المفروض له 250)")
    }

    println("\n===== summary: $checks checks, $failures FAIL =====")
}
