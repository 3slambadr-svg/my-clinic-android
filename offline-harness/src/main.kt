package harness

import android.content.Context
import androidx.work.WorkerParameters
import com.drbadr.myclinic.core.*
import com.google.firebase.firestore.FakeServer
import kotlinx.coroutines.runBlocking
import java.time.Instant
import java.time.LocalDate

val CLINIC = "clinics/main2"

fun hdr(n: String, t: String) = println("\n===== $n: $t =====")

fun main() {
    val ctx = Context()
    Outbox.init(ctx)
    val day = LocalDate.of(2026, 12, 25)
    val at = Instant.parse("2026-12-25T13:05:00Z")

    // ---------------------------------------------------------------- A
    hdr("A", "two writes to the SAME document in the queue")
    FakeServer.reset(); Outbox.clear()
    Outbox.enqueue("bookings", "b1", mapOf("patientId" to "p1", "date" to "2026-12-25", "price" to 300.0), "uid-doctor")
    Outbox.enqueue("bookings", "b1", mapOf("status" to "done"), "uid-doctor")
    println("queue size = ${Outbox.size()}")
    println("queued payload = ${Outbox.all().first().getJSONObject("fields")}")

    // ---------------------------------------------------------------- B
    hdr("B", "booking created offline (write fails), then status changed while online")
    FakeServer.reset(); Outbox.clear()
    val repo = FirestoreRepo("uid-doctor", readOnly = false)
    val b = Booking(
        id = "bk-1", patientId = "p1", patientName = "سارة",
        date = day, at = at, price = 300.0, serviceName = "حشو"
    )
    FakeServer.mode = FakeServer.Mode.ERROR
    repo.addBooking(b)
    println("after failed create  -> app queue = ${Outbox.size()}")
    FakeServer.mode = FakeServer.Mode.ONLINE
    repo.setBookingStatus("bk-1", BookingStatus.ARRIVED, "")
    println("after status ACKED   -> app queue = ${Outbox.size()}")
    println("cloud booking doc    = ${FakeServer.docs["$CLINIC/bookings/bk-1"]}")

    // ---------------------------------------------------------------- C
    hdr("C", "payment recorded, then deleted with no network")
    FakeServer.reset(); Outbox.clear()
    val r2 = FirestoreRepo("uid-doctor", readOnly = false)
    r2.addPayment(Payment("pay-1", "p1", 300.0, PayMethod.CASH, at, "د/ إسلام"))
    println("cloud has pay-1 before delete = ${FakeServer.docs.containsKey("$CLINIC/payments/pay-1")}")
    FakeServer.mode = FakeServer.Mode.ERROR
    val del = r2.deletePayment("pay-1")
    println("delete receipt = ${del.state} | app queue = ${Outbox.size()} | cloud still has pay-1 = ${FakeServer.docs.containsKey("$CLINIC/payments/pay-1")}")
    FakeServer.mode = FakeServer.Mode.ONLINE
    val r3 = FirestoreRepo("uid-doctor", readOnly = false)
    var ok: Boolean? = null
    r3.loadAll { o, _ -> ok = o }
    println("next launch online: loadAll ok=$ok, payments on screen for p1 = ${r3.paymentsOf("p1").map { it.id }}")

    // ---------------------------------------------------------------- D
    hdr("D", "visit (with service items) recorded offline, then the queue replays it")
    FakeServer.reset(); Outbox.clear()
    val r4 = FirestoreRepo("uid-doctor", readOnly = false)
    FakeServer.mode = FakeServer.Mode.ERROR
    r4.addVisit(Visit("v1", "p1", at, services = listOf(VisitLine("s1", "حشو", 300.0, 1))))
    val item = Outbox.all().firstOrNull()
    println("queued = ${item != null}, items field class = ${item?.getJSONObject("fields")?.get("items")?.javaClass?.name}")
    FakeServer.mode = FakeServer.Mode.ONLINE
    val res4 = runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }
    println("worker: retry=${res4.wantsRetry} | queue after = ${Outbox.size()} | cloud visit = ${FakeServer.docs["$CLINIC/visits/v1"]}")

    // ---------------------------------------------------------------- E
    hdr("E", "queue entry sealed to another account")
    FakeServer.reset(); Outbox.clear()
    Outbox.enqueue("payments", "x1", mapOf("amount" to 100.0), "uid-other-account")
    val res5 = runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }
    println("worker: retry=${res5.wantsRetry} | queue after = ${Outbox.size()} | cloud has x1 = ${FakeServer.docs.containsKey("$CLINIC/payments/x1")}")

    // ---------------------------------------------------------------- F
    hdr("F", "a queued payment, then the app is closed and reopened")
    FakeServer.reset(); Outbox.clear()
    FakeServer.mode = FakeServer.Mode.ERROR
    val r5 = FirestoreRepo("uid-doctor", readOnly = false)
    r5.addPayment(Payment("pay-9", "p1", 150.0, PayMethod.CASH, at, "x"))
    println("same run:      row state = ${r5.writeState("payments", "pay-9")} | queue = ${Outbox.size()}")
    val r6 = FirestoreRepo("uid-doctor", readOnly = false)
    println("after restart: row state = ${r6.writeState("payments", "pay-9")} | queue = ${Outbox.size()}")

    // ---------------------------------------------------------------- G
    hdr("G", "cold start, no network, nothing in the Firestore cache")
    FakeServer.reset(); Outbox.clear()
    FakeServer.mode = FakeServer.Mode.ERROR
    val r7 = FirestoreRepo("uid-doctor", readOnly = false)
    var loaded: Boolean? = null
    var err: String? = null
    r7.loadAll { o, e -> loaded = o; err = e }
    println("loadAll ok=$loaded err=$err | patients=${r7.patients().size} bookings=${r7.bookings().size} payments=${r7.paymentsOf("p1").size}")
    println("isLoaded()=${r7.isLoaded()}  (nothing in ui/ reads isLoaded or lastError)")

    // ---------------------------------------------------------------- H
    hdr("H", "write while Firestore keeps it pending (offline persistence)")
    FakeServer.reset(); Outbox.clear()
    FakeServer.mode = FakeServer.Mode.PENDING
    val r8 = FirestoreRepo("uid-doctor", readOnly = false)
    val rec = r8.addPayment(Payment("pay-10", "p1", 200.0, PayMethod.CASH, at, "x"))
    println("receipt = ${rec.state} | app queue = ${Outbox.size()} | row state = ${r8.writeState("payments", "pay-10")} | mirror has it = ${r8.paymentsOf("p1").map { it.id }}")

    // ---------------------------------------------------------------- I
    hdr("I", "write online: what the receipt says vs what the row says")
    FakeServer.reset(); Outbox.clear()
    FakeServer.mode = FakeServer.Mode.ONLINE
    val r9 = FirestoreRepo("uid-doctor", readOnly = false)
    val rec9 = r9.addPayment(Payment("pay-11", "p1", 250.0, PayMethod.CASH, at, "x"))
    println("receipt = ${rec9.state} | row state = ${r9.writeState("payments", "pay-11")} | cloud has it = ${FakeServer.docs.containsKey("$CLINIC/payments/pay-11")}")

    // ---------------------------------------------------------------- J
    hdr("J", "deleting a whole patient file with no network")
    FakeServer.reset(); Outbox.clear()
    FakeServer.mode = FakeServer.Mode.ONLINE
    val r10 = FirestoreRepo("uid-doctor", readOnly = false)
    FakeServer.docs["$CLINIC/patients/p1"] = linkedMapOf("name" to "سارة")
    FakeServer.docs["$CLINIC/payments/pay-1"] = linkedMapOf("patientId" to "p1", "amount" to 300.0)
    var ok10: Boolean? = null
    r10.loadAll { o, _ -> ok10 = o }
    println("loaded=$ok10 patients=${r10.patients().map { it.id }}")
    FakeServer.mode = FakeServer.Mode.ERROR
    r10.deletePatient("p1")
    println("after offline delete: screen patients = ${r10.patients().map { it.id }} | row state = ${r10.writeState("patients", "p1")} | app queue = ${Outbox.size()} | cloud still has patient = ${FakeServer.docs.containsKey("$CLINIC/patients/p1")} | cloud still has payment = ${FakeServer.docs.containsKey("$CLINIC/payments/pay-1")}")


    // ---------------------------------------------------------------- K
    hdr("K", "booking deleted on the web page while the phone was offline, then the phone sends a status change")
    FakeServer.reset(); Outbox.clear()
    FakeServer.mode = FakeServer.Mode.ONLINE
    val r11 = FirestoreRepo("uid-doctor", readOnly = false)
    r11.addBooking(Booking(id = "bk-web", patientId = "p1", patientName = "سارة", date = day, at = at, price = 300.0, serviceName = "حشو"))
    println("booking created online = ${FakeServer.docs["$CLINIC/bookings/bk-web"]?.keys}")
    FakeServer.docs.remove("$CLINIC/bookings/bk-web")   // the web page deletes it
    FakeServer.mode = FakeServer.Mode.ERROR
    r11.setBookingStatus("bk-web", BookingStatus.DONE, "")
    println("offline status change on a booking the web deleted -> queue = ${Outbox.size()}")
    FakeServer.mode = FakeServer.Mode.ONLINE
    println("worker: retry=${runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }.wantsRetry}")
    println("cloud doc for a booking the web page had deleted = ${FakeServer.docs["$CLINIC/bookings/bk-web"]}")

    // ---------------------------------------------------------------- L
    hdr("L", "queued payment, then the app reloads from the cloud")
    FakeServer.reset(); Outbox.clear()
    FakeServer.mode = FakeServer.Mode.ERROR
    val r12 = FirestoreRepo("uid-doctor", readOnly = false)
    r12.addPayment(Payment("pay-20", "p1", 400.0, PayMethod.CASH, at, "x"))
    println("after failed write: screen payments = ${r12.paymentsOf("p1").map { it.id }} | queue = ${Outbox.size()}")
    FakeServer.mode = FakeServer.Mode.ONLINE
    var okL: Boolean? = null
    r12.loadAll { o, _ -> okL = o }
    println("after loadAll online: screen payments = ${r12.paymentsOf("p1").map { it.id }} | queue = ${Outbox.size()} | cloud = ${FakeServer.docs.keys.filter { it.contains("payments") }}")

    // ---------------------------------------------------------------- M
    hdr("M", "replay order and a second replay of the same queue")
    FakeServer.reset(); Outbox.clear()
    for (i in 1..3) Outbox.enqueue("payments", "p$i", mapOf("amount" to i.toDouble()), "uid-doctor")
    println("first replay: retry=${runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }.wantsRetry} order=${FakeServer.log}")
    FakeServer.log.clear()
    println("second replay: queue=${Outbox.size()} log=${FakeServer.log} docs=${FakeServer.docs.keys.filter { it.contains("payments") }}")


    // ---------------------------------------------------------------- N
    hdr("N", "the readonly build: a payment, a booking, an expense")
    FakeServer.reset(); Outbox.clear(); FakeServer.mode = FakeServer.Mode.ONLINE
    val ro = FirestoreRepo("uid-doctor", readOnly = true)
    for ((name, call) in listOf<Pair<String, () -> Any>>(
        "addPayment" to { ro.addPayment(Payment("pay-ro", "p1", 100.0, PayMethod.CASH, at, "x")) },
        "addBooking" to { ro.addBooking(Booking("bk-ro", "p1", "سارة", day, at, price = 100.0)) },
        "addExpense" to { ro.addExpense(Expense("ex-ro", "كهربا", 50.0, at)) },
        "addDiscount" to { ro.addDiscount(Discount("d-ro", "p1", 25.0)) }
    )) {
        val got = try { call(); "NO EXCEPTION" } catch (e: Exception) { e.javaClass.simpleName + ": " + (e.message ?: "") }
        println("$name -> $got")
    }
    println("queue = ${Outbox.size()} | cloud docs = ${FakeServer.docs.size}")

    println("\n===== done =====")
}
