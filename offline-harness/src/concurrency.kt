package harness.concurrency

import android.content.Context
import com.drbadr.myclinic.core.*
import com.google.firebase.firestore.FakeServer
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * سيناريوهات **الكتابة المتزامنة** — الحارس على الكود الحقيقي، مش على نسخة منه.
 *
 * الملف ده بيترجم نفس ملفات offline-harness/real اللي الـCI بينسخها من
 * `app/src/main/java/.../core/` (يعني `FirestoreRepo` و`Rollover` و`PaymentWrite` بتوع
 * الفرع نفسه)، وبيشتغل على `FakeServer` — Firestore مزيّف في الذاكرة.
 *
 * **إيه اللي الفيك بيمثّله وإيه اللي لأ:** الفيك بيقرا الحالة الحقيقية وقت الـtransaction
 * وبيكتب بعد البلوك، فجهازين بيتنفّذوا ورا بعض = الجهاز التاني بيقرا اللي الأول كتبه.
 * ده بالظبط الوضع اللي الحارس لازم ينجح فيه (فايرستور بيعيد البلوك عند التعارض). اللي
 * الفيك **مش** بيمثّله هو التعارض اللحظي (كتابتين في نفس المللي ثانية) — الحارس بتاعه
 * هو الـtransaction نفسه، ومكانه في فايرستور مش هنا.
 *
 * التشغيل (زي الـREADME):
 *   kotlinc -cp json:coroutines -d out.jar stubs real src/concurrency.kt (بال glob على كل ملفات .kt)
 *   java -cp out.jar:json:coroutines:kotlin-stdlib harness.concurrency.ConcurrencyKt
 */
private const val CLINIC = "clinics/main2"

private var failures = 0

private fun check(name: String, got: Any?, want: Any?) {
    val ok = got?.toString() == want?.toString()
    if (!ok) failures++
    println("CONC|$name|got=$got|want=$want|" + if (ok) "PASS" else "FAIL")
}

private fun hdr(n: String, t: String) = println("\n===== $n: $t =====")

private fun seedBooking(id: String, date: LocalDate, status: String = BookingStatus.BOOKED) {
    FakeServer.docs["$CLINIC/bookings/$id"] = linkedMapOf(
        "patientId" to "p1", "patientName" to "منى", "date" to date.toString(),
        "time" to "10:00", "at" to "${date}T10:00:00Z", "price" to 300.0,
        "serviceName" to "حشو", "status" to status
    )
}

private fun seedFollowUp(id: String, due: LocalDate) {
    FakeServer.docs["$CLINIC/followups/$id"] = linkedMapOf(
        "patientId" to "p1", "patientName" to "منى", "date" to due.toString(),
        "everyDays" to 7, "done" to false, "cancelled" to false
    )
}

private fun seedPatient() {
    FakeServer.docs["$CLINIC/patients/p1"] = linkedMapOf(
        "name" to "منى", "phone" to "01000000000", "createdAt" to "2026-11-01T10:00:00Z"
    )
}

private fun device(): FirestoreRepo {
    val repo = FirestoreRepo("uid-doctor", readOnly = false)
    repo.loadAll { _, _ -> }
    return repo
}

fun main() {
    System.setOut(java.io.PrintStream(java.io.FileOutputStream(java.io.FileDescriptor.out), true, "UTF-8"))
    Outbox.init(Context())

    // نفس اليوم اللي الحارس بيحسب بيه المتابعات: من `at` في توقيت الجهاز، مش توقيت ثابت.
    val at = Instant.parse("2026-12-29T10:00:00Z")
    val today = at.atZone(ZoneId.systemDefault()).toLocalDate()
    val yesterday = today.minusDays(1)

    // ---------------------------------------------------------------- R1
    hdr("R1", "الترحيل المتزامن: جهازين على نفس الحجز")
    FakeServer.reset(); Outbox.clear()
    seedBooking("bk-1", yesterday)
    val a = device()
    val b = device()
    check("r1.both_mirrors_start_yesterday", a.bookings().first().date, yesterday)

    // الجهاز الأول بيرحّل.
    val movedA = applyRollover(a, rolloverDue(a.bookings(), a.followUps(), today, at))
    check("r1.device_a_moved", movedA.count, 1)

    // الجهاز التاني مرايته لسه إمبارح — بيرحّل هو كمان، بنفس الحساب القديم.
    val staleB = b.bookings().first().date
    check("r1.device_b_mirror_is_stale", staleB, yesterday)
    val movedB = applyRollover(b, rolloverDue(b.bookings(), b.followUps(), today, at))

    val cloud = FakeServer.docs["$CLINIC/bookings/bk-1"] ?: emptyMap()
    check("r1.cloud_date", cloud["date"], today)
    check("r1.cloud_roll_count", cloud["rollCount"], 1)
    check("r1.cloud_orig_date", cloud["origDate"], yesterday)
    check("r1.device_b_mirror_synced", b.bookings().first().date, today)
    check("r1.moved_by_b_claimed", movedB.count, 1)

    // ---------------------------------------------------------------- R2
    hdr("R2", "جهاز ساعته ورا: الحجز مايرجعش ورا")
    FakeServer.reset(); Outbox.clear()
    seedBooking("bk-2", today)
    val behind = device()
    val movedBack = applyRollover(
        behind,
        rolloverDue(behind.bookings(), behind.followUps(), today.minusDays(1), at)
    )
    check("r2.cloud_date_unchanged", FakeServer.docs["$CLINIC/bookings/bk-2"]?.get("date"), today)
    check("r2.cloud_roll_count", FakeServer.docs["$CLINIC/bookings/bk-2"]?.get("rollCount"), null)
    check("r2.moved_count", movedBack.count, 0)

    // ---------------------------------------------------------------- R3
    hdr("R3", "المتابعة: خطوة يوم واحد، وجهازين مايقدّموهاش خطوتين")
    FakeServer.reset(); Outbox.clear()
    seedFollowUp("fu-1", yesterday)
    val fa = device()
    val fb = device()
    applyRollover(fa, rolloverDue(fa.bookings(), fa.followUps(), today, at))
    check("r3.cloud_due_after_a", FakeServer.docs["$CLINIC/followups/fu-1"]?.get("date"), today)
    check("r3.cloud_roll_count", FakeServer.docs["$CLINIC/followups/fu-1"]?.get("rollCount"), 1)
    // الجهاز التاني بنفس المرآة القديمة.
    check("r3.b_mirror_is_stale", fb.followUps().first().due, yesterday)
    applyRollover(fb, rolloverDue(fb.bookings(), fb.followUps(), today, at))
    check("r3.cloud_due_after_b", FakeServer.docs["$CLINIC/followups/fu-1"]?.get("date"), today)
    check("r3.cloud_roll_count_after_b", FakeServer.docs["$CLINIC/followups/fu-1"]?.get("rollCount"), 1)

    // ---------------------------------------------------------------- R4
    hdr("R4", "جهاز رجع أونلاين بعد يومين: مايقطعش العدّاد ولا يرجع التاريخ")
    FakeServer.reset(); Outbox.clear()
    val day0 = today.minusDays(2)
    seedBooking("bk-4", day0)
    val late = device()                       // مرايته: ٢٧، والعدّاد صفر
    // وجهاز تاني رحّل مرتين وهو بعيد: السحابة بقت النهاردة والعدّاد ٢.
    FakeServer.docs["$CLINIC/bookings/bk-4"]!!.putAll(
        mapOf(
            "date" to today.toString(), "origDate" to day0.toString(),
            "rollFrom" to yesterday.toString(), "rollCount" to 2, "rolledAt" to at.toString()
        )
    )
    applyRollover(late, rolloverDue(late.bookings(), late.followUps(), today, at))
    check("r4.cloud_date", FakeServer.docs["$CLINIC/bookings/bk-4"]?.get("date"), today)
    check("r4.cloud_roll_count_kept", FakeServer.docs["$CLINIC/bookings/bk-4"]?.get("rollCount"), 2)
    check("r4.cloud_roll_from_kept", FakeServer.docs["$CLINIC/bookings/bk-4"]?.get("rollFrom"), yesterday)

    // ---------------------------------------------------------------- R5
    hdr("R5", "نفس الحالة للمتابعة: ما ترجعش ورا خطوة")
    FakeServer.reset(); Outbox.clear()
    seedFollowUp("fu-5", day0)
    val lateFu = device()                     // مرايته: ٢٧
    FakeServer.docs["$CLINIC/followups/fu-5"]!!.putAll(
        mapOf(
            "date" to today.toString(), "origDate" to day0.toString(),
            "rollFrom" to yesterday.toString(), "rollCount" to 2, "rolledAt" to at.toString()
        )
    )
    applyRollover(lateFu, rolloverDue(lateFu.bookings(), lateFu.followUps(), today, at))
    check("r5.cloud_due", FakeServer.docs["$CLINIC/followups/fu-5"]?.get("date"), today)
    check("r5.cloud_roll_count_kept", FakeServer.docs["$CLINIC/followups/fu-5"]?.get("rollCount"), 2)

    // ---------------------------------------------------------------- P1
    hdr("P1", "الدفعة المتزامنة: نفس المستند، مبلغين")
    FakeServer.reset(); Outbox.clear()
    seedPatient()
    // الجهازين بيتعملوا **قبل** أي دفعة: كل واحد بمرآة مافيهاش دفعة التاني، زي جهازين
    // مسجلين نفس الدفعة وهما أوفلاين.
    val pa = device()
    val pb = device()
    pa.addPayment(Payment("pay-1", "p1", 200.0, PayMethod.CASH, at, "د/إسلام"))
    pb.addPayment(Payment("pay-1", "p1", 300.0, PayMethod.CASH, at, "د/إسلام"))
    val payCloud = FakeServer.docs["$CLINIC/payments/pay-1"] ?: emptyMap()
    check("p1.cloud_amount", payCloud["amount"], 200.0)
    check("p1.cloud_by", payCloud["by"], "د/إسلام")
    val conflicts = FakeServer.docs.keys.filter { it.contains("pay-1-conflict-") }
    check("p1.conflict_docs", conflicts.size, 1)
    check("p1.second_device_saw_conflict", pb.lastConflict?.amountB, 30000L)
    check("p1.money_on_screen", pa.payments().sumOf { it.amount }, 200.0)
    // **جهاز جديد فتح بعد التعارض**: مستند التعارض مكتوب جوّه مجموعة `payments` نفسها،
    // فلو القارئ مايفلترهوش بيظهر صف دفعة بصفر جنيه وتاريخ ١٩٧٠ جنب الدفعة الحقيقية.
    val fresh = device()
    println("CONC-PROBE|p1.fresh_device_rows|" + fresh.payments().map { it.id + "=" + it.amount + "@" + it.at })
    check("p1.fresh_device_payment_rows", fresh.payments().size, 1)
    check("p1.fresh_device_amount", fresh.payments().firstOrNull()?.amount, 200.0)

    // ---------------------------------------------------------------- P2
    hdr("P2", "نفس الدفعة مرتين: مستند واحد، ومفيش تعارض")
    FakeServer.reset(); Outbox.clear()
    seedPatient()
    val pc = device()
    val pd = device()
    pc.addPayment(Payment("pay-2", "p1", 200.0, PayMethod.CASH, at, "د/إسلام"))
    pd.addPayment(Payment("pay-2", "p1", 200.0, PayMethod.CASH, at, "د/إسلام"))
    val pay2 = FakeServer.docs["$CLINIC/payments/pay-2"] ?: emptyMap()
    check("p2.cloud_amount", pay2["amount"], 200.0)
    check("p2.no_conflict", FakeServer.docs.keys.count { it.contains("pay-2-conflict-") }, 0)
    check("p2.single_document", FakeServer.docs.keys.count { it.contains("/payments/pay-2") }, 1)

    // ---------------------------------------------------------------- P3
    hdr("P3", "دفعتين مختلفتين على نفس الحجز: الاتنين بيتكتبوا")
    FakeServer.reset(); Outbox.clear()
    seedPatient()
    val pe = device()
    pe.addPayment(Payment("pay-3a", "p1", 200.0, PayMethod.CASH, at, "د/إسلام", visitId = "v1"))
    pe.addPayment(Payment("pay-3b", "p1", 300.0, PayMethod.CASH, at, "د/إسلام", visitId = "v1"))
    check("p3.two_documents", FakeServer.docs.keys.count { it.contains("/payments/pay-3") }, 2)
    check("p3.no_conflict", FakeServer.docs.keys.count { it.contains("-conflict-") }, 0)
    check("p3.total", pe.payments().sumOf { it.amount }, 500.0)

    println("\nCONC-SUMMARY failures=$failures")
    if (failures > 0) kotlin.system.exitProcess(1)
}
