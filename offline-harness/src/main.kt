package harness

import android.content.Context
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.drbadr.myclinic.core.*
import com.google.firebase.firestore.FakeServer
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

val CLINIC = "clinics/main2"

fun hdr(n: String, t: String) = println("\n===== $n: $t =====")


/**
 * النسخ في real/ هي اللي الهارنس بيترجمها، والهارنس بيعيش جوه الريبو نفسه — فأول حاجة
 * بيعملها إنه يتأكد من نسخه: كل نسخة ليها أصل في core/، وكل ملف في core/ الكود ده
 * بيستخدم منه اسم ومالوش نسخة بيتسمّى بالاسم. من غير كده الكومبايل بيفشل بعشر
 * unresolved reference ويبان كأن المنتج هو اللي باظ. وده الفحص الوحيد اللي بيشوف
 * ال drift ده قبل ما الكومبايل يضيع فيه.
 */
fun verifyRealSources(core: File, real: File, stubs: File, compiled: List<File>): List<String> {
    val problems = mutableListOf<String>()
    val realFiles = real.listFiles { f -> f.isFile && f.name.endsWith(".kt") }?.sortedBy { it.name } ?: emptyList()
    val coreFiles = core.listFiles { f -> f.isFile && f.name.endsWith(".kt") }?.sortedBy { it.name } ?: emptyList()
    val coreByName = coreFiles.associateBy { it.name }
    val realNames = realFiles.map { it.name }.toSet()

    for (f in realFiles) {
        if (f.name !in coreByName) {
            problems += "offline-harness/real/${f.name} has no source in core/ - delete it or restore the source"
        }
    }

    val code = compiled.filter { it.isFile }.joinToString("\n") { it.readText() }
        .lines()
        .filterNot { line ->
            val t = line.trimStart()
            t.startsWith("//") || t.startsWith("*") || t.startsWith("/*")
        }
        .joinToString("\n")
    val stubbed = (stubs.listFiles { f -> f.isFile && f.name.endsWith(".kt") }?.toList() ?: emptyList())
        .flatMap { declarations(it.readText()) }
        .toSet()

    for (f in coreFiles) {
        if (f.name in realNames) continue
        val used = declarations(f.readText())
            .filter { it.length >= 6 && it !in stubbed }
            .firstOrNull { Regex("(^|[^A-Za-z0-9_])${Regex.escape(it)}([^A-Za-z0-9_]|$)").containsMatchIn(code) }
        if (used != null) {
            problems += "core/${f.name} has no twin in offline-harness/real/, but the harness uses " +
                "'$used' from it - add offline-harness/real/${f.name} as a copy of this file"
        }
    }
    return problems
}

private val DECL = Regex(
    "^(?:internal |private |public )?(?:fun|class|object|interface|val|const val|var) +([A-Za-z_][A-Za-z0-9_]*)",
    RegexOption.MULTILINE
)

private fun declarations(body: String): Set<String> = DECL.findAll(body).map { it.groupValues[1] }.toSet()

fun main() {
    // The comparison is on Arabic text ("5:30 م", a patient name). A POSIX default charset
    // would turn both sides into '?' and hide a real difference, or invent one.
    System.setOut(java.io.PrintStream(java.io.FileOutputStream(java.io.FileDescriptor.out), true, "UTF-8"))
    // أول حاجة: نسخ real/ اللي بنترجمها فعلاً — قبل أي سيناريو، وقبل أي ضجيج.
    val drift = verifyRealSources(
        core = File("app/src/main/java/com/drbadr/myclinic/core"),
        real = File("offline-harness/real"),
        stubs = File("offline-harness/stubs"),
        compiled = listOf(File("offline-harness/src/main.kt")) +
            (File("offline-harness/real").listFiles()?.toList() ?: emptyList())
    )
    if (drift.isNotEmpty()) {
        drift.forEach { println("::error::$it") }
        println("real/ drift: ${drift.size} problem(s) - the harness is compiling a stale copy of core/")
        kotlin.system.exitProcess(1)
    }
    println("real/ matches core/ - the harness is compiling this branch's own sources")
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
    val r2 = loadedRepoWithPatient()
    r2.addPayment(Payment("pay-1", "p1", 300.0, PayMethod.CASH, at, "د/ إسلام"))
    println("cloud has pay-1 before delete = ${FakeServer.docs.containsKey("$CLINIC/payments/pay-1")}")
    FakeServer.mode = FakeServer.Mode.ERROR
    val del = r2.deletePayment("pay-1")
    println("delete receipt = ${del.state} | app queue = ${Outbox.size()} | cloud still has pay-1 = ${FakeServer.docs.containsKey("$CLINIC/payments/pay-1")}")
    FakeServer.mode = FakeServer.Mode.ONLINE
    println("replay: retry=${runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }.wantsRetry} | cloud pay-1 after replay = ${FakeServer.docs.containsKey("$CLINIC/payments/pay-1")}")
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
    val r5 = loadedRepoWithPatient()
    FakeServer.mode = FakeServer.Mode.ERROR
    r5.addPayment(Payment("pay-9", "p1", 150.0, PayMethod.CASH, at, "x"))
    println("same run:      row state = ${r5.writeState("payments", "pay-9")} | queue = ${Outbox.size()}")
    val r6 = FirestoreRepo("uid-doctor", readOnly = false)
    println("after restart: row state = ${r6.writeState("payments", "pay-9")} | queue = ${Outbox.size()}")
    FakeServer.mode = FakeServer.Mode.ONLINE
    println("after replay:  retry=${runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }.wantsRetry} | queue = ${Outbox.size()} | cloud = ${FakeServer.docs["$CLINIC/payments/pay-9"]}")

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
    val r8 = loadedRepoWithPatient()
    FakeServer.mode = FakeServer.Mode.PENDING
    val rec = r8.addPayment(Payment("pay-10", "p1", 200.0, PayMethod.CASH, at, "x"))
    println("receipt = ${rec.state} | app queue = ${Outbox.size()} | row state = ${r8.writeState("payments", "pay-10")} | mirror has it = ${r8.paymentsOf("p1").map { it.id }}")

    // ---------------------------------------------------------------- I
    hdr("I", "write online: what the receipt says vs what the row says")
    FakeServer.reset(); Outbox.clear()
    val r9 = loadedRepoWithPatient()
    FakeServer.mode = FakeServer.Mode.ONLINE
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
    val r12 = loadedRepoWithPatient()
    FakeServer.mode = FakeServer.Mode.ERROR
    r12.addPayment(Payment("pay-20", "p1", 400.0, PayMethod.CASH, at, "x"))
    println("after failed write: screen payments = ${r12.paymentsOf("p1").map { it.id }} | queue = ${Outbox.size()}")
    FakeServer.mode = FakeServer.Mode.ONLINE
    println("replay: retry=${runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }.wantsRetry} | queue = ${Outbox.size()}")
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


    // ---------------------------------------------------------------- T
    // زيارة بتتدفع على دفعات: ٥٠٠، النهاردة ٢٠٠ وبكرة ٣٠٠. ده اللي بيحصل في العيادة
    // كل يوم. وده بالظبط نفس الشكل اللي بيتشتبه فيه في الكتابة الغلط (جهازين بيدفعوا
    // نفس الزيارة): **الكتابة مابتفرّقش بينهم**، فمفتاح واحد للزيارة كان بيحوّل الدفعة
    // التانية لتعارض ويخفي الأولى — ٢٠٠ + ٣٠٠ كانوا بيبقوا ٢٥٠، والرصيد ٢٥٠ عليه
    // بدل صفر. الحماية من الزيادة مكانها **القراية** (سطر الزيادة المدفوعة على الزيارة
    // والدفعات اللي عملتها)، والكتابة بتسيب كل دفعة على مستندها.
    hdr("T", "a visit paid in two parts (200 then 300) settles, and does not collide")
    run {
        val pid = "p-split"
        val visitId = "v-bk-split"
        FakeServer.reset(); Outbox.clear(); FakeServer.mode = FakeServer.Mode.ONLINE
        seed("patients/$pid", "name" to "هدى", "phone" to "0100")
        val setup = FirestoreRepo("uid-doctor", readOnly = false)
        setup.loadAll { _, _ -> }
        setup.addVisit(Visit(visitId, pid, at, listOf(VisitLine("s1", "حشو", 500.0)), 0.0, 500.0, false, "bk-split"))
        // الدفعة بمعرّفها اللي الحوار بيولّده لكل محاولة (`newId("pay")`) — مسار «+ دفعة».
        fun payOffline(recorder: String, amount: Double) {
            Outbox.clear()
            val r = FirestoreRepo("uid-doctor", readOnly = false)
            r.loadAll { _, _ -> }
            FakeServer.mode = FakeServer.Mode.ERROR
            r.addPayment(Payment(newId("pay"), pid, amount, PayMethod.CASH, at, recorder, "", visitId))
            FakeServer.mode = FakeServer.Mode.ONLINE
        }
        fun drain() = runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }
        fun cloud(): FirestoreRepo {
            val r = FirestoreRepo("uid-doctor", readOnly = false)
            r.loadAll { _, _ -> }
            return r
        }
        fun paymentDocs() = FakeServer.docs.filterKeys { it.contains("/payments/") && !it.contains("-conflict-") }
        fun conflictDocs() = FakeServer.docs.filterKeys { it.contains("-conflict-") }

        // الدفعة الأولى: ٢٠٠ والنت واقف.
        payOffline("د/ إسلام", 200.0)
        pcheck("split.first.queued", Outbox.size().toString(), "1")
        drain()
        pcheck("split.first.docs", paymentDocs().size.toString(), "1")
        val first = cloud()
        val m1 = Money(first)
        pcheck("split.first.visit_state", m1.visitState(first.visitsOf(pid).first()).name, "REMAINING")
        pcheck("split.first.balance", m1.balance(pid).toString(), "30000")

        // الدفعة التانية: ٣٠٠، من تليفون تاني كمان — نفس الشكل، ومفيش تعارض.
        payOffline("د/ سارة", 300.0)
        drain()
        pcheck("split.second.docs", paymentDocs().size.toString(), "2")
        pcheck("split.second.conflicts", conflictDocs().size.toString(), "0")
        pcheck("split.second.queue", Outbox.size().toString(), "0")
        val both = cloud()
        val m2 = Money(both)
        pcheck("split.second.visit_state", m2.visitState(both.visitsOf(pid).first()).name, "PAID")
        pcheck("split.second.balance", m2.balance(pid).toString(), "0")
        pcheck("split.second.amounts", both.paymentsOf(pid).sumOf { it.amount }.toString(), "500.0")
        pcheck("split.second.each_keeps_its_document",
            both.paymentsOf(pid).map { it.id }.distinct().size.toString() + "|" +
                both.paymentsOf(pid).all { it.visitId == visitId },
            "2|true")

        // قراره ٢٩/١٢: زيادة عن سعر الزيارة تتكتب «زايد X» مش «مسدد». قبل كده ٨٠٠ على
        // زيارة ٥٠٠ كانت بتقرا «مسدد» — نفس كلمة اللي دفع بالظبط.
        // ٣٥٠ مش ٣٠٠: `paymentRefusal` بيرفض نفس المبلغ بنفس الطريقة والحساب مسدد —
        // وده اللي بيمنع الدوسة المكررة، فمابنستخدمهوش كدفعة زيادة في التست.
        payOffline("د/ سارة", 350.0)
        drain()
        val over = cloud()
        pcheck("split.overpaid.state_text",
            Money(over).visitStateText(over.visitsOf(pid).first()), "زايد 350 ج.م")
        pcheck("split.overpaid.balance", Money(over).balance(pid).toString(), "-35000")
    }

    // ---------------------------------------------------------------- T2
    // نفس المعرّف بمبلغين، **أونلاين**: الحارس لازم يشتغل في المسار المباشر كمان،
    // مش في الطابور بس. قبل كده `addPayment` كانت `set(merge)`، فالتاني كان بيمسح
    // الأول في صمت (اتقاس ٢٩/١٢).
    hdr("T2", "the same payment id with two amounts, online: a conflict, and the first amount stands")
    run {
        val pid = "p-same-id"
        FakeServer.reset(); Outbox.clear(); FakeServer.mode = FakeServer.Mode.ONLINE
        seed("patients/$pid", "name" to "سلمى", "phone" to "0101")
        val a = FirestoreRepo("uid-doctor", readOnly = false)
        a.loadAll { _, _ -> }
        a.addPayment(Payment("pay-same", pid, 200.0, PayMethod.CASH, at, "د/ إسلام"))
        pcheck("sameid.first.amount",
            (FakeServer.docs["$CLINIC/payments/pay-same"]?.get("amount") ?: 0.0).toString(), "200.0")
        val b = FirestoreRepo("uid-doctor2", readOnly = false)
        b.loadAll { _, _ -> }
        b.addPayment(Payment("pay-same", pid, 300.0, PayMethod.CASH, at, "د/ سارة"))
        pcheck("sameid.cloud_amount",
            (FakeServer.docs["$CLINIC/payments/pay-same"]?.get("amount") ?: 0.0).toString(), "200.0")
        pcheck("sameid.conflict_docs",
            FakeServer.docs.keys.count { it.contains("-conflict-") }.toString(), "1")
        pcheck("sameid.conflict_is_known", (b.lastConflict != null).toString(), "true")
        pcheck("sameid.queue_untouched", Outbox.size().toString(), "0")
    }

    // ---------------------------------------------------------------- U
    // مفتاح الرجوع: قرار واحد في مكان واحد (`core/BackStep.kt`).
    //
    // كان قرارين مش عارفين عن بعض: معالج التطبيق بينقل الشاشة من غير ما يعرف إن فيه
    // حوار مفتوح — فدوسة رجوع على فورم الحجز كانت بتنقل الشاشة والفورم لسه فوقها
    // (حوار فوق شاشة تانية)، ومعالج جوّه الفورم بينادي `onClose` على طول — فيقفل فورم
    // نصّه مكتوب من غير سؤال «فيه بيانات مش محفوظة». أي واحد يكسب، الحالة غلط.
    hdr("U", "the back key: one decision, and an open form never leaves a ghost")
    run {
        fun step(modal: Boolean, drawer: Boolean, trail: Int, above: Boolean) =
            backStep(modal, drawer, trail, above).name
        // الحوار الأول: الشاشة ماتتحركش، والفورم هو اللي بيسأل أو يقفل.
        pcheck("back.form_open.stays", step(true, false, 0, true), "MODAL")
        pcheck("back.form_open_beats_a_detail", step(true, false, 3, true), "MODAL")
        pcheck("back.form_open_beats_the_drawer", step(true, true, 0, true), "MODAL")
        // وبعده الدرج، وبعده المسار.
        pcheck("back.drawer_closes_first", step(false, true, 2, true), "DRAWER")
        pcheck("back.detail_returns_to_its_screen", step(false, false, 2, true), "DETAIL")
        // وأي تاب (أو «المزيد») بيرجع للرئيسية بدوسة واحدة.
        pcheck("back.tab_goes_home", step(false, false, 0, true), "HOME")
        // ومن الرئيسية، النظام يعمل اللي بيعمله أي تطبيق.
        pcheck("back.home_leaves_the_app", step(false, false, 0, false), "EXIT")
    }

    // ---------------------------------------------------------------- T3
    // **جهاز المساعد مابيشوفش سعر الحجز، لا في الشاشة ولا في المستند.** مستند الحجز فيه
    // `price` و`items[].price`، وفايرستور مابيقدرش يخفي حقل — فالحل مجموعة تانية
    // (`bookingBrief`) بلا فلوس، والمساعد بيقراها هي وبس.
    hdr("T3", "an assistant's device reads bookingBrief, never the booking document")
    run {
        val pid = "p-brief"
        val bid = "bk-brief"
        FakeServer.reset(); Outbox.clear(); FakeServer.mode = FakeServer.Mode.ONLINE
        seed("patients/$pid", "name" to "سلمى", "phone" to "0101", "address" to "", "notes" to "")
        seed(
            "bookings/$bid",
            "patientId" to pid, "patientName" to "سلمى", "date" to day.toString(),
            "time" to "10:30", "at" to at.toString(), "status" to "BOOKED",
            "price" to 500.0, "discount" to 0.0, "serviceGross" to 500.0,
            "serviceName" to "حشو", "items" to listOf(mapOf("name" to "حشو", "price" to 500.0, "qty" to 1))
        )
        seed(
            "bookingBrief/$bid",
            "patientId" to pid, "patientName" to "سلمى", "date" to day.toString(),
            "time" to "10:30", "at" to at.toString(), "status" to "BOOKED",
            "serviceName" to "حشو"
        )
        // الخدمات نفسها فيها أسعار: قايمة الخدمات بتتقري على تليفون المساعد للحجز.
        seed("services/svc-brief", "name" to "حشو", "price" to 800.0, "active" to true, "order" to 3.0)
        seed("serviceBrief/svc-brief", "name" to "حشو", "active" to true, "order" to 3.0)
        seed("drugs/drg-brief", "name" to "Augmentin", "dose" to "قرص", "price" to 120.0, "active" to true)
        seed("drugBrief/drg-brief", "name" to "Augmentin", "dose" to "قرص", "active" to true)
        FakeServer.log.clear()
        val assistant = FirestoreRepo(
            "uid-assistant",
            readOnly = false,
            actor = IdentityState.Ready("uid-assistant", "a@y", Role.ASSISTANT, emptyMap())
        )
        assistant.loadAll { _, _ -> }
        // الفيك بيسجل القراية على شكل «Q <المسار>» — المسار كامل من غير شرطة في الآخر.
        val readBookingDoc = FakeServer.log.any { it.contains("clinics/main2/bookings") }
        val readBrief = FakeServer.log.any { it.contains("clinics/main2/bookingBrief") }
        pcheck("brief.assistant.reads_brief", readBrief.toString(), "true")
        pcheck("brief.assistant.no_booking_doc", readBookingDoc.toString(), "false")
        val b = assistant.bookings().firstOrNull { it.id == bid }
        pcheck("brief.assistant.row_exists", (b != null).toString(), "true")
        pcheck("brief.assistant.no_price", (b?.price ?: -1.0).toString() + "|" + (b?.serviceGross ?: -1.0), "0.0|0.0")
        pcheck("brief.assistant.name_kept", (b?.patientName ?: ""), "سلمى")
        pcheck("brief.assistant.service_kept", (b?.serviceName ?: ""), "حشو")
        pcheck("brief.assistant.no_services_doc",
            FakeServer.log.any { it.contains("clinics/main2/services") }.toString(), "false")
        pcheck("brief.assistant.reads_service_brief",
            FakeServer.log.any { it.contains("clinics/main2/serviceBrief") }.toString(), "true")
        pcheck("brief.assistant.service_price",
            (assistant.services().firstOrNull { it.id == "svc-brief" }?.price ?: -1.0).toString(), "0.0")
        pcheck("brief.assistant.service_name",
            (assistant.services().firstOrNull { it.id == "svc-brief" }?.name ?: ""), "حشو")
        pcheck("brief.assistant.drug_price",
            (assistant.drugs().firstOrNull { it.id == "drg-brief" }?.price ?: -1.0).toString(), "0.0")

        // والمدير على نفس البيانات: بيقرا مستند الحجز، وبالسعر.
        FakeServer.log.clear()
        val doctor = FirestoreRepo("uid-doctor", readOnly = false, actor = IdentityState.Ready("uid-doctor", "d@y", Role.ADMIN, emptyMap()))
        doctor.loadAll { _, _ -> }
        pcheck("brief.doctor.reads_booking_doc", FakeServer.log.any { it.contains("clinics/main2/bookings") }.toString(), "true")
        pcheck("brief.doctor.price", (doctor.bookings().firstOrNull { it.id == bid }?.price ?: -1.0).toString(), "500.0")
    }

    // ---------------------------------------------------------------- V
    // الدفعة الملغاة: مش فلوس في أي مكان، ورصيد الكارت = آخر رصيد في الكشف.
    //
    // الإلغاء بقرار (٢٩/١٢) بيسيب المستند بمبلغه وبمين سجّله، وبيشيله من المجاميع.
    // اللي كان ناقص: كشف **ملف المريض** (`statementRows`) لسه بيعدّها دفعة، فآخر سطر
    // فيه كان بيطلع أقل من رصيد الكارت فوقه بقيمة الدفعة الملغاة بالظبط.
    hdr("V", "a voided payment is not money anywhere, and the card equals the statement")
    run {
        FakeServer.reset(); Outbox.clear(); FakeServer.mode = FakeServer.Mode.ONLINE
        val pid = "p-void"
        seed("patients/$pid", "name" to "هدى", "phone" to "0100")
        val repo = FirestoreRepo("uid-doctor", readOnly = false)
        repo.loadAll { _, _ -> }
        repo.addVisit(Visit("v-void", pid, at, listOf(VisitLine("s1", "حشو", 500.0)), 0.0, 500.0))
        repo.addDiscount(Discount("d-void", pid, 50.0, date = "2026-12-25", note = "خصم"))

        // (١) دفعة عادية: تتسجل ومحدش بيمنعها
        val payId = newId("pay")
        val r = repo.addPayment(Payment(payId, pid, 200.0, PayMethod.CASH, at, "د/ إسلام", "", "v-void"))
        val doc = FakeServer.docs["$CLINIC/payments/$payId"]
        pcheck("normal.recorded", r.state.toString(), "ACKED")
        pcheck("normal.amount", (doc?.get("amount") as? Number)?.toDouble().toString(), "200.0")
        pcheck("normal.by", (doc?.get("by") ?: "—").toString(), "د/ إسلام")
        val m0 = Money(repo)
        pcheck("normal.in_today", m0.collectedOn(day).collected.toString(), "20000")
        pcheck("normal.balance", m0.balance(pid).toString(), "25000")
        pcheck("normal.in_statement", m0.statement(pid).count { it.text.contains("دفعة") }.toString(), "1")

        // (٢) إلغاء الدفعة: المستند بيفضل، والفلوس بتخرج
        val v = repo.voidPayment(payId, "د/ إسلام")
        val voidDoc = FakeServer.docs["$CLINIC/payments/$payId"]
        pcheck("void.recorded", v.state.toString(), "ACKED")
        pcheck("void.cloud_voided", (voidDoc?.get("voidedAt") != null).toString(), "true")
        pcheck("void.amount_kept", (voidDoc?.get("amount") as? Number)?.toDouble().toString(), "200.0")
        pcheck("void.by_kept", (voidDoc?.get("voidedBy") ?: "—").toString(), "د/ إسلام")

        val m = Money(repo)
        val st = m.statement(pid)
        pcheck("void.out_of_today", m.collectedOn(day).collected.toString(), "0")
        pcheck("void.out_of_statement", st.count { it.text.contains("دفعة") }.toString(), "0")
        pcheck("void.card_equals_statement", st.last().after.toString(), m.balance(pid).toString())

        // (٣) وكشف ملف المريض — نفس الشاشة اللي الكارت فوقها
        val rows = com.drbadr.myclinic.ui.patients.statementRows(repo, pid)
        val card = com.drbadr.myclinic.ui.patients.patientMoney(repo, pid)
        pcheck("file.no_voided_row", rows.count { it.label.contains("دفعة") }.toString(), "0")
        pcheck("file.card_equals_last_row",
            (rows.last().after * 100.0).toLong().toString(), card.balancePiasters.toString())

        // (٤) إقلاع بارد من كاش الجهاز، وبعدين دمج مع السحابة: الدفعة العادية بتفضل
        FakeServer.reset(); Outbox.clear(); FakeServer.mode = FakeServer.Mode.ONLINE
        seed("patients/p-cache", "name" to "منى", "phone" to "0100")
        val first = FirestoreRepo("uid-doctor", readOnly = false)
        first.loadAll { _, _ -> }
        first.addVisit(Visit("v-cache", "p-cache", at, listOf(VisitLine("s1", "حشو", 400.0)), 0.0, 400.0))
        first.addPayment(Payment(newId("pay"), "p-cache", 150.0, PayMethod.CASH, at, "د/ إسلام", "", "v-cache"))
        FakeServer.mode = FakeServer.Mode.ERROR
        val cold = FirestoreRepo("uid-doctor", readOnly = false)
        cold.loadAll { _, _ -> }
        pcheck("cache.payment_from_disk", cold.paymentsOf("p-cache").size.toString(), "1")
        pcheck("cache.not_voided", cold.paymentsOf("p-cache").all { !it.isVoided }.toString(), "true")
        cold.addPayment(Payment(newId("pay"), "p-cache", 100.0, PayMethod.CASH, at, "د/ إسلام", "", "v-cache"))
        FakeServer.mode = FakeServer.Mode.ONLINE
        runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }
        val merged = FirestoreRepo("uid-doctor", readOnly = false)
        merged.loadAll { _, _ -> }
        val m2 = Money(merged)
        pcheck("merge.no_duplicate",
            FakeServer.docs.keys.count { it.contains("/payments/") && !it.contains("-conflict-") }.toString(), "2")
        pcheck("merge.both_kept", merged.paymentsOf("p-cache").size.toString(), "2")
        pcheck("merge.none_voided", merged.paymentsOf("p-cache").all { !it.isVoided }.toString(), "true")
        pcheck("merge.today_counts_both", m2.collectedOn(day).collected.toString(), "25000")
        pcheck("merge.balance", m2.balance("p-cache").toString(), "15000")
    }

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

    // ---------------------------------------------------------------- P
    // التلاتة اللي على الجهاز، بنفس الكود ده: دفعة في الطابور باينة على الشاشة بعد
    // إعادة التشغيل، والتحميل الفاشل بيوري اللي في الطابور مش عيادة فاضية، والدفعة
    // نفسها مابتتسجلش مرتين.
    hdr("P", "queued work on screen: after a restart, after a failed load, entered once")
    FakeServer.reset(); Outbox.clear()
    seed("patients/p-queue", "name" to "سارة", "phone" to "0100")
    seed("visits/v-queue", "patientId" to "p-queue", "price" to 150.0, "discount" to 0.0,
        "date" to day.toString())
    val q1 = FirestoreRepo("uid-doctor", readOnly = false)
    FakeServer.mode = FakeServer.Mode.ONLINE
    q1.loadAll { _, _ -> }
    FakeServer.mode = FakeServer.Mode.ERROR
    q1.addPayment(Payment("pay-9", "p-queue", 150.0, PayMethod.CASH, at, "د/ إسلام"))

    // التطبيق اتقفل واتفتح تاني، والنت لسه واقع: مش من المرآة، من الطابور.
    val q2 = FirestoreRepo("uid-doctor", readOnly = false)
    var okQ: Boolean? = null
    q2.loadAll { o, _ -> okQ = o }
    val onScreen = q2.paymentsOf("p-queue")
    println("failed load=$okQ | on screen = ${onScreen.map { it.id }} | " +
        "amount=${onScreen.firstOrNull()?.amount} | method=${onScreen.firstOrNull()?.method} | " +
        "state=${q2.writeState("payments", "pay-9")}")
    pcheck("queued_payment.on_screen_after_restart", onScreen.map { it.id }.toString(), "[pay-9]")
    pcheck("queued_payment.real_state_after_restart",
        q2.writeState("payments", "pay-9").toString(), "QUEUED")
    pcheck("queued_payment.fields_kept",
        "${onScreen.firstOrNull()?.patientId}|${onScreen.firstOrNull()?.amount}|${onScreen.firstOrNull()?.method?.label}",
        "p-queue|150.0|كاش")

    // الشبكة رجعت والتحميل نجح: الدفعة ممنوعة تختفي من الشاشة وهي لسه في الطابور.
    FakeServer.mode = FakeServer.Mode.ONLINE
    q2.loadAll { _, _ -> }
    println("after load online: on screen = ${q2.paymentsOf("p-queue").map { it.id }} | state = ${q2.writeState("payments", "pay-9")}")
    pcheck("queued_payment.survives_a_load", q2.paymentsOf("p-queue").map { it.id }.toString(), "[pay-9]")

    // نفس الدفعة تاني: الحساب مسدد بالدفعة اللي في الطابور، فلازم تترفض بسبب التكرار
    // نفسه (مش «المريض مش موجود») — يعني الدفعة المعلّقة بتمنع الإدخال المزدوج.
    val again = Payment("pay-9b", "p-queue", 150.0, PayMethod.CASH, at, "د/ إسلام")
    val refusal = q2.paymentRefusal(again) ?: ""
    println("second entry refusal = $refusal")
    pcheck("queued_payment.blocks_second_entry",
        if (refusal.contains("مسجلة النهاردة")) "duplicate" else if (refusal.isBlank()) "accepted" else refusal,
        "duplicate")

    // الطابور بيمشي والشبكة راجعة: الدفعة تتحط في السحابة مرة واحدة، وحالتها ACKED.
    // الفحص ده في نفس سيناريو الدفعة بقصد — السيناريوهات اللي بعده بتعمل reset على
    // السحابة وعلى الطابور، فمستحيل يفضل معتمد على حالة جايبها من بره.
    FakeServer.mode = FakeServer.Mode.ONLINE
    runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }
    q2.loadAll { _, _ -> }
    println("after replay: queue=${Outbox.size()} | on screen = ${q2.paymentsOf("p-queue").map { it.id }} | state = ${q2.writeState("payments", "pay-9")} | cloud = ${FakeServer.docs.containsKey("$CLINIC/payments/pay-9")}")
    pcheck("queued_payment.once_after_replay", q2.paymentsOf("p-queue").map { it.id }.toString(), "[pay-9]")
    pcheck("queued_payment.state_after_replay",
        q2.writeState("payments", "pay-9").toString(), "ACKED")

    // الفرع التاني من حكم السحابة: السحابة نفسها بتقول «الكتابة دي لسه معلّقة».
    // الحالة QUEUED هنا من غير أي بند في الطابور — الدليل من المستند مش من Outbox —
    // وبعد ما السحابة تأكّدها وبنقرا تاني، بترجع ACKED.
    seed("payments/pay-cloud", "patientId" to "p-queue", "amount" to 80.0, "method" to "كاش",
        "date" to day.toString())
    FakeServer.pendingDocs.add("$CLINIC/payments/pay-cloud")
    val cp = FirestoreRepo("uid-doctor", readOnly = false)
    cp.loadAll { _, _ -> }
    println("cloud pending: queue=${Outbox.size()} | state=${cp.writeState("payments", "pay-cloud")}")
    pcheck("cloud_pending.reads_queued", cp.writeState("payments", "pay-cloud").toString(), "QUEUED")
    FakeServer.pendingDocs.remove("$CLINIC/payments/pay-cloud")
    val cp2 = FirestoreRepo("uid-doctor", readOnly = false)
    cp2.loadAll { _, _ -> }
    pcheck("cloud_pending.reads_acked_after_cleared", cp2.writeState("payments", "pay-cloud").toString(), "ACKED")

    // مين يكسب لما التطبيق نفسه كتب الدفعة، والسحابة بعدها قالت إن الكتابة لسه معلّقة؟
    FakeServer.mode = FakeServer.Mode.ONLINE
    val sess = FirestoreRepo("uid-doctor", readOnly = false)
    sess.loadAll { _, _ -> }
    sess.addPayment(Payment("pay-sess", "p-queue", 60.0, PayMethod.CASH, at, "د/ إسلام"))
    val sessAcked = sess.writeState("payments", "pay-sess")
    FakeServer.pendingDocs.add("$CLINIC/payments/pay-sess")
    sess.loadAll { _, _ -> }
    println("session vs cloud: after write=$sessAcked | same instance reload=${sess.writeState("payments", "pay-sess")} | cloud says pending=true")
    pcheck("cloud_pending.session_result_wins", sess.writeState("payments", "pay-sess").toString(), "ACKED")
    val sess2 = FirestoreRepo("uid-doctor", readOnly = false)
    sess2.loadAll { _, _ -> }
    pcheck("cloud_pending.fresh_instance_says_queued", sess2.writeState("payments", "pay-sess").toString(), "QUEUED")
    FakeServer.pendingDocs.remove("$CLINIC/payments/pay-sess")

    // نفس القاعدة بعد إعادة تشغيل والتحميل فشل: مستند موجود في السحابة، والنسخة دي
    // ماشافتهوش في أي تحميل. ممنوع تقول ACKED — «اتحفظ» ادعاء محتاج دليل حالي.
    // الضابط في الاتجاه التاني هو cloud_pending.reads_acked_after_cleared فوق.
    // من ٢٩/١٢ الفتحة بتقرا الكاش الأول، فبقى فيه حالتين والفحص بيقيس التنين:
    //   (أ) الجهاز شاف المستند قبل كده → القراية من الجهاز نفسها دليل إنه محفوظ.
    //   (ب) جهاز نضيف مالوش كاش والسيرفر واقع → ممنوع يقول «اتحفظ».
    // الحالة القديمة كانت بتخلط الاتنين: كانت بتفترض إن «التحميل فشل = شفنا صفر»،
    // وده مابقاش صح بعد الكاش-أولًا.
    FakeServer.mode = FakeServer.Mode.ERROR
    val nf = FirestoreRepo("uid-doctor", readOnly = false)
    nf.loadAll { _, _ -> }
    println("failed load, device has it cached: state=${nf.writeState("payments", "pay-cloud")} | in mirror=${nf.paymentsOf("p-queue").map { it.id }}")
    pcheck("restart_after_failed_load.cached_row_is_known",
        nf.writeState("payments", "pay-cloud").toString(), "ACKED")
    FakeServer.cache.clear()
    val fresh = FirestoreRepo("uid-doctor", readOnly = false)
    fresh.loadAll { _, _ -> }
    println("failed load, empty cache: state=${fresh.writeState("payments", "pay-cloud")} | in mirror=${fresh.paymentsOf("p-queue").map { it.id }}")
    pcheck("restart_after_failed_load.unknown_row_is_queued",
        fresh.writeState("payments", "pay-cloud").toString(), "QUEUED")
    pcheck("restart_after_failed_load.no_acked_claim",
        (fresh.writeState("payments", "pay-cloud") != WriteState.ACKED).toString(), "true")
    FakeServer.mode = FakeServer.Mode.ONLINE

    // تعديل حالة اتسجل والشبكة واقعة، وبعدها تحميل ناجح: الصف لازم يفضل كامل
    // (اسم وسعر من السحابة) وحالته الجديدة من الطابور — مش حجز من غير اسم.
    seed("bookings/bk-q", "patientId" to "p-queue", "patientName" to "سارة",
        "date" to day.toString(), "time" to "17:30", "status" to "booked",
        "price" to 300.0, "serviceName" to "حشو")
    FakeServer.mode = FakeServer.Mode.ONLINE
    val q3 = FirestoreRepo("uid-doctor", readOnly = false)
    q3.loadAll { _, _ -> }
    FakeServer.mode = FakeServer.Mode.ERROR
    q3.setBookingStatus("bk-q", BookingStatus.ARRIVED, "")
    FakeServer.mode = FakeServer.Mode.ONLINE
    q3.loadAll { _, _ -> }
    val bq = q3.bookings().firstOrNull { it.id == "bk-q" }
    println("patched booking on screen = ${bq?.patientName}|${bq?.price}|${bq?.status}")
    pcheck("queued_patch.keeps_cloud_fields", "${bq?.patientName}|${bq?.price}|${bq?.status}", "سارة|300.0|arrived")

    // دفعة استور اتسجلت والشبكة واقعة: الاستورات ودفعاتها بتتقري لوحدها (`loadStores`)
    // مش مع `loadAll`، فمن غير نفس المسار كانت بتختفي بعد إعادة التشغيل وهي في الطابور.
    // سيناريو جديد: بنمشّي الطابور الأول وبعدها بنمسح. reset على طابور فيه شغل
    // بيضيّع الشغل من غير ما حد يقول، وبيخلّي فحص في سيناريو تاني يفشل في مكان تالت.
    val pendingBefore = Outbox.all().map { it.optString("collection") + "/" + it.optString("id") }
    if (pendingBefore.isNotEmpty()) {
        FakeServer.mode = FakeServer.Mode.ONLINE
        runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }
    }
    println("new scenario: pending before reset = $pendingBefore | after flush = ${Outbox.size()}")
    FakeServer.reset(); Outbox.clear()
    seed("stores/s1", "name" to "النور", "phone" to "0100", "opening" to 0.0)
    FakeServer.mode = FakeServer.Mode.ONLINE
    val s1 = FirestoreRepo("uid-doctor", readOnly = false)
    s1.loadStores { }
    FakeServer.mode = FakeServer.Mode.ERROR
    s1.addStorePay("s1", 200.0, day.toString(), "قفازات")
    val spId = s1.storePaysOf("s1").firstOrNull()?.id ?: "MISSING"
    val s2 = FirestoreRepo("uid-doctor", readOnly = false)
    var okStore: Boolean? = null
    s2.loadStores { okStore = it }
    println("loadStores ok=$okStore | store payments on screen = ${s2.storePaysOf("s1").map { it.id }} | " +
        "amount=${s2.storePaysOf("s1").firstOrNull()?.amount} | state=${s2.writeState("storePays", spId)}")
    pcheck("queued_store_payment.on_screen_after_restart",
        "${s2.storePaysOf("s1").map { it.id }}|${s2.storePaysOf("s1").firstOrNull()?.amount}",
        "[$spId]|200.0")
    pcheck("queued_store_payment.state", s2.writeState("storePays", spId).toString(), "QUEUED")

    // ---------------------------------------------------------------- Q
    // النسخة الاحتياطية والأدوية: الاسترجاع بياخد قايمة الأدوية معاه، والنسخة اللي
    // مالهاش مفتاح `drugs` (كل اللي اتكتب قبل النهاردة) بترجع من غير ما تفشل.
    hdr("Q", "restoring a backup: the medicine list comes back, and a backup with no drugs key still restores")
    FakeServer.reset(); Outbox.clear(); FakeServer.mode = FakeServer.Mode.ONLINE
    val rx = FirestoreRepo("uid-doctor", readOnly = false)
    rx.loadAll { _, _ -> }
    val withDrugs = JSONObject()
        .put("version", 2)
        .put("patients", JSONArray().put(JSONObject().put("id", "p-rx").put("name", "منى").put("phone", "0100")))
        .put(
            "drugs", BackupRestore.drugsJson(
                listOf(
                    Drug("dr-aug", "أوجمنتين 1 جم", "قرص كل 12 ساعة لمدة 5 أيام", 45.0, true),
                    Drug("dr-bru", "بروفين 600", "قرص عند اللزوم", 0.0, false)
                )
            )
        )
    val firstRx = BackupRestore.apply(rx, withDrugs.toString())
    println("written=${firstRx.written} skipped=${firstRx.skippedExisting} summary=${firstRx.summary()}")
    pcheck("restore.drugs.written", (firstRx.written["أدوية"] ?: -1).toString(), "2")
    pcheck("restore.drugs.on_screen", rx.drugs().map { it.id }.sorted().toString(), "[dr-aug, dr-bru]")
    pcheck("restore.drugs.dose_kept", rx.drugs().first { it.id == "dr-aug" }.dose, "قرص كل 12 ساعة لمدة 5 أيام")
    pcheck("restore.drugs.price_kept", rx.drugs().first { it.id == "dr-aug" }.price.toString(), "45.0")
    pcheck("restore.drugs.active_kept", rx.drugs().first { it.id == "dr-bru" }.active.toString(), "false")
    pcheck(
        "restore.drugs.in_cloud",
        FakeServer.docs.keys.filter { it.contains("/drugs/") }.sorted().toString(),
        "[$CLINIC/drugs/dr-aug, $CLINIC/drugs/dr-bru]"
    )
    // نفس الملف تاني: صفر دوا جديد، ومفيش نسخة تانية من نفس الدوا.
    val secondRx = BackupRestore.apply(rx, withDrugs.toString())
    pcheck("restore.drugs.no_duplicate", "${secondRx.written["أدوية"]}|${rx.drugs().size}", "0|2")
    // دوا من غير معرّف (ملف مش من الصفحة ولا من التطبيق): معرّف مشتق من اسمه، ومش بيتكرر.
    val noId = JSONObject().put("version", 2).put(
        "drugs", JSONArray().put(JSONObject().put("name", "أوجمنتين 500").put("dose", ""))
    )
    BackupRestore.apply(rx, noId.toString())
    val derived = "dr" + arabicKey("أوجمنتين 500")
    pcheck("restore.drugs.derived_id", rx.drugs().any { it.id == derived }.toString(), "true")
    BackupRestore.apply(rx, noId.toString())
    pcheck("restore.drugs.derived_id_no_duplicate", rx.drugs().size.toString(), "3")
    // نسخة قديمة مالهاش مفتاح drugs خالص: بترجع المرضى، ومابتلمسش القايمة، ومابتقولش إنها فشلت.
    val noKey = JSONObject().put("version", 2)
        .put("patients", JSONArray().put(JSONObject().put("id", "p-old").put("name", "سارة")))
    val thirdRx = BackupRestore.apply(rx, noKey.toString())
    pcheck("restore.no_drugs_key.error", thirdRx.error ?: "none", "none")
    pcheck("restore.no_drugs_key.patient_written", (thirdRx.written["مرضى"] ?: -1).toString(), "1")
    pcheck("restore.no_drugs_key.drugs_untouched", rx.drugs().size.toString(), "3")

    // ---------------------------------------------------------------- Q
    // الشاشة مفتوحة، والحجز/الدفعة بيتكتبوا من جهاز تاني (الصفحة). المرآة كانت بتتقري
    // مرة واحدة عند الدخول، فالشاشة تفضل على صورة قديمة لحد «زامن».
    hdr("Q", "a change from another client reaches the mirror while the app is open")
    FakeServer.reset(); Outbox.clear()
    // **تاريخ النهاردة، مش `day`** (٢/١): نوافذ المستمع بتتحسب من `LocalDate.now()`،
    // والسيناريو كان بيحط ٢٥/١٢. في ٢ يناير الصف بقى بره نافذة الدفعات (٧ أيام)،
    // فالفحص بقى أحمر على تريي مسطحة من غير أي تغيير في التطبيق — والفحص اللي
    // بيقول «مفيش تحديث» وهو مابيسألش على الصف من الأصل مش فحص.
    val qDay = LocalDate.now()
    seed("patients/p-live", "name" to "منى", "phone" to "0100")
    FakeServer.mode = FakeServer.Mode.ONLINE
    val rq = FirestoreRepo("uid-doctor", readOnly = false)
    var bumps = 0
    rq.onLiveChange = { bumps++ }
    rq.loadAll { _, _ -> }
    println("after load: listeners=${FakeServer.listeners.count { it.active }} payments=${rq.paymentsOf("p-live").map { it.id }} bumps=$bumps")
    pcheck("live.listener_is_open",
        FakeServer.listeners.count { it.active }.toString(), PENDING_COLLECTIONS.size.toString())
    pcheck("live.same_paths_as_loadAll",
        FakeServer.listeners.filter { it.active }.map { it.path.removePrefix("$CLINIC/") }.sorted().joinToString(","),
        PENDING_COLLECTIONS.sorted().joinToString(","))

    // المساعد بياخد الفلوس على الصفحة
    seed("payments/pay-live", "patientId" to "p-live", "amount" to 300.0, "method" to "كاش", "date" to qDay.toString())
    FakeServer.notify("$CLINIC/payments")
    println("after the other client took 300: payments=${rq.paymentsOf("p-live").map { it.id }} bumps=$bumps")
    pcheck("live.payment_reaches_the_open_screen", rq.paymentsOf("p-live").map { it.id }.toString(), "[pay-live]")
    pcheck("live.the_screen_is_told", if (bumps > 0) "bumped" else "silent", "bumped")

    // حجز اتعمل على الصفحة، وبعدين اتشال: ممنوع يفضل في الطابور
    seed("bookings/bk-live", "patientId" to "p-live", "patientName" to "منى",
        "date" to qDay.toString(), "time" to "17:30", "status" to "booked", "price" to 300.0)
    FakeServer.notify("$CLINIC/bookings")
    println("booking from the page: ${rq.bookings().map { it.id }}")
    pcheck("live.booking_from_the_page_arrives", rq.bookings().map { it.id }.toString(), "[bk-live]")
    FakeServer.docs.remove("$CLINIC/bookings/bk-live")
    FakeServer.notify("$CLINIC/bookings")
    println("booking deleted on the page: ${rq.bookings().map { it.id }}")
    pcheck("live.deleted_booking_leaves_the_queue", rq.bookings().map { it.id }.toString(), "[]")

    // والتحديث اللحظي ممنوع ياكل الشغل اللي في الطابور
    Outbox.enqueue("payments", "pay-off", mapOf("patientId" to "p-live", "amount" to 150.0,
        "method" to PayMethod.CASH.label, "date" to qDay.toString()), "uid-doctor")
    FakeServer.notify("$CLINIC/payments")
    println("live refresh with queued work: payments=${rq.paymentsOf("p-live").map { it.id }} state=${rq.writeState("payments", "pay-off")}")
    pcheck("live.queued_work_survives_a_live_refresh",
        rq.paymentsOf("p-live").map { it.id }.toString(), "[pay-live, pay-off]")
    pcheck("live.queued_work_still_queued", rq.writeState("payments", "pay-off").toString(), "QUEUED")

    // والقراءة اللحظية ممنوعة تكرر السطور: نفس اللقطة تاني وتاني = نفس الصفوف
    FakeServer.notify("$CLINIC/payments")
    FakeServer.notify("$CLINIC/payments")
    println("after two more snapshots: payments=${rq.paymentsOf("p-live").map { it.id }} bookings=${rq.bookings().size}")
    pcheck("live.no_duplicates_after_repeated_snapshots",
        rq.paymentsOf("p-live").map { it.id }.toString(), "[pay-live, pay-off]")

    // ولما المستودع يتصفّر (خروج)، المستمعين بيتقفلوا
    rq.reset()
    println("after reset: active listeners=${FakeServer.listeners.count { it.active }}")
    pcheck("live.listeners_closed_on_reset", FakeServer.listeners.count { it.active }.toString(), "0")

    // ---------------------------------------------------------------- الأوفلاين من أوله لآخره
    // اللي بيتقاس هنا: إن التطبيق **طلب** الإشعار بالكلام الصح، وإنه **طلب** من النظام
    // يبعت الطابور لما الشبكة ترجع. تسليم الإشعار لشريط النظام، وتشغيل العامل والتطبيق
    // مقفول، حاجتين مابيتقاسوش على JVM — دول في `androidTest`.
    Outbox.clear(); NotifyGate.reset()
    val stuckKey = "outbox"
    val sixteenMinAgo = System.currentTimeMillis() - 16L * 60L * 1000L
    val aged = org.json.JSONArray().put(
        org.json.JSONObject().apply {
            put("collection", "payments"); put("id", "pay-stuck"); put("uid", "uid-doctor")
            put("rev", 1L); put("at", sixteenMinAgo)
            put("fields", org.json.JSONObject().put("amount", 100.0))
        }
    )
    ctx.getSharedPreferences("outbox", 0).edit().putString("queue", aged.toString()).apply()
    NotifyGate.manager = true
    Outbox.checkStuck(ctx)
    pcheck("offline.notice_for_a_stuck_queue",
        NotifyGate.calls.lastOrNull()?.let { it.second } ?: "none",
        "فيه بيانات لسه ماطلعتش للسحابة")

    // بند لسه جديد: مفيش إشعار. الشريط بيقول، والإشعار لسه بدري عليه.
    NotifyGate.reset()
    Outbox.clear()
    Outbox.enqueue("payments", "pay-fresh", mapOf("amount" to 50.0), "uid-doctor")
    Outbox.checkStuck(ctx)
    NotifyGate.manager = false
    pcheck("offline.no_notice_before_a_quarter_of_an_hour",
        if (NotifyGate.calls.isEmpty()) "silent" else "told:${NotifyGate.calls}", "silent")

    // والطابور اتفضّى: الإشعار اللي فات لازم يتشال.
    NotifyGate.reset()
    Outbox.clear()
    Outbox.checkStuck(ctx)
    pcheck("offline.notice_cleared_when_the_queue_empties",
        if (NotifyGate.cleared.contains(stuckKey)) "cleared" else "still-there", "cleared")

    // الطابور بيتطلب من النظام يتبعت أول ما الشبكة ترجع — الشرط ده هو اللي بيخلي
    // الإرسال يحصل والتطبيق مقفول.
    // الصحوة المحلية: بتتسجّل **من غير** شرط شبكة، وبتعمل الإشعار بس — مفيش رفع،
    // ومفيش قراية من السحابة، والطابور ما بيتلمسش. باقي الشغل كله بشرط CONNECTED،
    // فلولاها الدكتور مابيعرفش إن فيه شغل مستني وهو مقفول والنت واقف.
    WorkManager.getInstance(ctx).periodic.clear()
    QueueWatch.ensure(ctx)
    pcheck("offline.queue_watch_is_registered_without_the_network",
        WorkManager.getInstance(ctx).periodic.lastOrNull() ?: "none",
        "clinic-queue-watch-15m/KEEP/NOT_REQUIRED/15m")

    FakeServer.log.clear(); NotifyGate.reset()
    val watchAged = org.json.JSONArray().put(
        org.json.JSONObject().apply {
            put("collection", "payments"); put("id", "pay-watch"); put("uid", "uid-doctor")
            put("rev", 1L); put("at", System.currentTimeMillis() - 16L * 60L * 1000L)
            put("fields", org.json.JSONObject().put("amount", 100.0))
        }
    )
    ctx.getSharedPreferences("outbox", 0).edit().putString("queue", watchAged.toString()).apply()
    NotifyGate.manager = true
    val watchResult = runBlocking { QueueWatchWorker(ctx, WorkerParameters()).doWork() }
    NotifyGate.manager = false
    // **العدّ بيتحسب على مسار السجل المستني، مش على السحابة كلها** (٢٩/١٢):
    // الحارس اللي هنا هو «المسار ده مابيرفعش اللي مستني»، مش «مابيلمسش أي مستند».
    // الكتابة الوحيدة اللي بتحصل من هنا هي حدث `upload_pending` في
    // `clinics/main2/audit` — ده إشعار للسحابة، مش رفع للسجل المستني، وبيتكتب مرة
    // واحدة لكل حلقة بقرار الدكتور. استثناؤه بقصد: **لو المسار ده حاول يرفع
    // `pay-watch` نفسه، العدّ بيرجع أكبر من صفر والتست يبقى أحمر** — وده اللي
    // بيحمي الفلوس.
    val queueCloudOps = FakeServer.log.count { it.contains("pay-watch") }
    pcheck("offline.queue_watch_only_notifies",
        "notice=" + (NotifyGate.calls.lastOrNull()?.second ?: "none") +
            "|cloud=" + queueCloudOps +
            "|queue=" + Outbox.pendingCount("uid-doctor") +
            "|retry=" + watchResult.wantsRetry,
        "notice=فيه بيانات لسه ماطلعتش للسحابة|cloud=0|queue=1|retry=false")
    Outbox.clear()

    WorkManager.getInstance(ctx).enqueued.clear()
    Outbox.enqueue("payments", "pay-sched", mapOf("amount" to 25.0), "uid-doctor")
    // نفس اللي مسار الكتابة بيعمله بعد الحفظ: بيطلب من النظام محاولة إرسال لما الشبكة ترجع.
    Outbox.schedule()
    pcheck("offline.upload_is_scheduled_for_when_the_network_returns",
        WorkManager.getInstance(ctx).enqueued.lastOrNull() ?: "none",
        "outbox/APPEND_OR_REPLACE/CONNECTED")
    Outbox.clear()

    // الشريط اللي بيقول للدكتور «فيه N سجل لسه ماطلعش»: العدّاد من الطابور نفسه،
    // والقافلة هي اللي بتخلّي الشاشة تعرف إنه اتغيّر — من غيرها الشريط بيفضل على
    // رقمه القديم بعد ما الشغل يطلع، أو مايظهرش أصلاً والنت واقع.
    Outbox.clear()
    var queueNotices = 0
    Outbox.onChange = { queueNotices++ }
    Outbox.enqueue("payments", "pay-badge", mapOf("amount" to 100.0), "uid-doctor")
    pcheck("queue.badge.counts_the_outbox", Outbox.pendingCount("uid-doctor").toString(), "1")
    pcheck("queue.badge.screen_is_told_on_enqueue", if (queueNotices > 0) "told" else "silent", "told")
    Outbox.removeIfUnchanged("payments", "pay-badge", Outbox.revOf("payments", "pay-badge"))
    pcheck("queue.badge.clears_when_the_cloud_took_it", Outbox.pendingCount("uid-doctor").toString(), "0")
    pcheck("queue.badge.screen_is_told_on_flush", if (queueNotices >= 2) "told" else "silent", "told")
    pcheck("queue.badge.another_account_is_not_counted",
        Outbox.pendingCount("uid-someone-else").toString(), "0")
    Outbox.onChange = null
    pcheck("queue.badge.text.one", queueBanner(1) ?: "null",
        "سجل واحد لسه في الطابور — محفوظ على الجهاز ومستني يطلع للسحابة")
    pcheck("queue.badge.text.two", queueBanner(2) ?: "null",
        "سجلين لسه في الطابور — محفوظين على الجهاز ومستنيين يطلعوا للسحابة")
    pcheck("queue.badge.text.many", queueBanner(7) ?: "null",
        "7 سجلات لسه في الطابور — محفوظة على الجهاز ومستنية تطلع للسحابة")
    pcheck("queue.badge.text.none", queueBanner(0) ?: "null", "null")


    // ---------------------------------------------------------------- R
    // نسخة الصفحة على درايف: base64 لجواه gzip، مش JSON. قبل الفك كانت بتترفض عند
    // `JSONObject(json)` فمابترجعش خالص. الفحص ده بيبني نفس الشكل اللي
    // `BackupCore.encodePayload` في backup.js بيبنيه، وبيرجّعه على الاسترجاع.
    hdr("R", "the page's Drive envelope: base64(gzip(snapshot)) restores, and junk is refused before any write")
    FakeServer.reset(); Outbox.clear(); FakeServer.mode = FakeServer.Mode.ONLINE
    val rxEnv = FirestoreRepo("uid-doctor", readOnly = false, canBrowsePatients = true)
    rxEnv.loadAll { _, _ -> }
    val snapshot = JSONObject()
        .put("patients", JSONArray().put(JSONObject().put("id", "p-env").put("name", "منى")
            .put("phone", "0100").put("notes", "ملاحظة من الصفحة")))
        .put("visits", JSONArray().put(JSONObject().put("id", "v-env").put("patientId", "p-env")
            .put("date", "2026-12-26").put("serviceName", "حشو").put("price", 400.0)))
        .put("payments", JSONArray().put(JSONObject().put("id", "pay-env").put("patientId", "p-env")
            .put("amount", 300.0).put("method", "كاش").put("date", "2026-12-26")))
        .put("discounts", JSONArray().put(JSONObject().put("id", "d-env").put("patientId", "p-env")
            .put("amount", 50.0).put("date", "2026-12-26")))
        .put("services", JSONArray().put(JSONObject().put("id", "sv-env").put("name", "حشو").put("price", 400.0)))
        .put("drugs", JSONArray().put(JSONObject().put("id", "dr-env").put("name", "أوجمنتين")))
        .put("bookings", JSONArray().put(JSONObject().put("id", "bk-env").put("patientId", "p-env")
            .put("patientName", "منى").put("date", "2026-12-27").put("time", "17:30").put("price", 400.0)
            .put("serviceName", "حشو")))
        .put("expenses", JSONArray()
            .put(JSONObject().put("id", "ex-env").put("category", "كهربا").put("amount", 200.0).put("date", "2026-12-26"))
            .put(JSONObject().put("id", "ex-sp-env").put("category", "خامات ومستلزمات")
                .put("amount", 200.0).put("date", "2026-12-20").put("supplyPayId", "sp-env")))
        .put("stores", JSONArray().put(JSONObject().put("id", "st-env").put("name", "النور").put("opening", 1200.0)))
        .put("storePays", JSONArray().put(JSONObject().put("id", "sp-env").put("storeId", "st-env")
            .put("amount", 200.0).put("date", "2026-12-20").put("note", "قفازات").put("expenseId", "ex-sp-env")))
        .put("prescriptions", JSONArray().put(JSONObject().put("id", "rx-env").put("patientId", "p-env")
            .put("patientName", "منى").put("date", "2026-12-26T10:00:00Z").put("notes", "كمّل الأسبوع")
            .put("items", JSONArray().put(JSONObject().put("name", "Augmentin").put("dose", "قرص كل 12 ساعة")))))
    val raw = snapshot.toString().toByteArray(Charsets.UTF_8)
    val gz = java.io.ByteArrayOutputStream().also { out ->
        java.util.zip.GZIPOutputStream(out).use { it.write(raw) }
    }.toByteArray()
    val b64 = java.util.Base64.getEncoder().encodeToString(gz)
    println("envelope starts with: " + b64.take(4) + " (H4sI = base64 gzip), bytes=" + b64.length)
    val envReport = BackupRestore.apply(rxEnv, b64)
    println("env: error=${envReport.error} written=${envReport.written} notRestorable=${envReport.notRestorable}")
    pcheck("envelope.error", envReport.error ?: "none", "none")
    pcheck("envelope.patients", rxEnv.patients().map { it.id }.toString(), "[p-env]")
    pcheck("envelope.notes_field", rxEnv.patient("p-env")?.note ?: "", "ملاحظة من الصفحة")
    pcheck("envelope.visit_line", rxEnv.visitsOf("p-env").firstOrNull()?.services?.map { it.name }?.toString() ?: "none", "[حشو]")
    pcheck("envelope.payment", rxEnv.paymentsOf("p-env").map { it.id }.toString(), "[pay-env]")
    pcheck("envelope.discount", rxEnv.discountsOf("p-env").map { it.id }.toString(), "[d-env]")
    pcheck("envelope.service", rxEnv.services().map { it.id }.toString(), "[sv-env]")
    pcheck("envelope.drug", rxEnv.drugs().map { it.id }.toString(), "[dr-env]")
    // الحجوزات والمصروفات والاستورات والروشتات بقت بترجع — مش في «مش قادر أسترجع».
    pcheck("envelope.booking_restored", rxEnv.bookings().map { it.id }.toString(), "[bk-env]")
    pcheck("envelope.booking_not_in_unrestorable", (envReport.notRestorable.keys.contains("حجوزات")).toString(), "false")
    // استرجاع تاني: مفيش سجل جديد في أي مجموعة، ولا مصروف دفعة استور بيتكرر.
    val countsBefore = "${rxEnv.patients().size}|${rxEnv.services().size}|${rxEnv.bookings().size}|${rxEnv.expenses().size}|${rxEnv.allStorePays().size}"
    BackupRestore.apply(rxEnv, b64)
    val countsAfter = "${rxEnv.patients().size}|${rxEnv.services().size}|${rxEnv.bookings().size}|${rxEnv.expenses().size}|${rxEnv.allStorePays().size}"
    pcheck("envelope.second_restore_no_growth", countsAfter, countsBefore)
    // ملف بايظ: مفيش أي كتابة، والسبب مكتوب
    FakeServer.reset(); Outbox.clear(); FakeServer.mode = FakeServer.Mode.ONLINE
    val rxJunk = FirestoreRepo("uid-doctor", readOnly = false, canBrowsePatients = true)
    rxJunk.loadAll { _, _ -> }
    val junkReport = BackupRestore.apply(rxJunk, "hello, not a backup")
    pcheck("junk.refused_with_reason", if ((junkReport.error ?: "").isBlank()) "blank" else "reason", "reason")
    pcheck("junk.wrote_nothing", "${rxJunk.patients().size}|${rxJunk.services().size}", "0|0")

    // ---------------------------------------------------------------- W
    // إعدادات العيادة من جهاز تاني: الدكتور يشيل نوع مصروف من تليفونه، والتليفون التاني
    // لازم يشوفه من غير ما التطبيق يتقفل ويتفتح. المجموعات كلها ليها مستمع لحظي،
    // ومستند العيادة (`expenseCats` عليه) ماكانش ليه — فالتغيير كان بيوصل عند الفتح بس،
    // وده نفس عائلة عيب «الدوا بيتمسح ومابيوصلش».
    hdr("O", "expense types changed on another device arrive without a reload")
    FakeServer.reset(); Outbox.clear()
    FakeServer.docs[CLINIC] = linkedMapOf(
        "name" to "العيادة", "expenseCats" to listOf("أدوات تعقيم"))
    val rw = FirestoreRepo("uid-doctor", readOnly = false)
    var clinicBumps = 0
    rw.watchClinic { clinicBumps++ }
    pcheck("clinic.first_snapshot", rw.expenseCats().toString(), "[أدوات تعقيم]")
    pcheck("clinic.one_listener", FakeServer.listeners.count { it.active }.toString(), "1")
    rw.watchClinic { clinicBumps++ }
    pcheck("clinic.watch_is_idempotent", FakeServer.listeners.count { it.active }.toString(), "1")
    // الجهاز التاني شال النوع
    FakeServer.docs[CLINIC] = linkedMapOf("name" to "العيادة", "expenseCats" to emptyList<String>())
    FakeServer.notify(CLINIC)
    pcheck("clinic.deletion_arrives", rw.expenseCats().toString(), "[]")
    pcheck("clinic.screen_is_bumped", (clinicBumps >= 2).toString(), "true")
    // ونوع جديد بيتضاف من الجهاز التاني
    FakeServer.docs[CLINIC] = linkedMapOf("name" to "العيادة", "expenseCats" to listOf("سفر"))
    FakeServer.notify(CLINIC)
    pcheck("clinic.addition_arrives", rw.expenseCats().toString(), "[سفر]")
    // ومستند مش موجود (أو قراية فاشلة) مابيمسحش القايمة اللي عندنا
    FakeServer.docs.remove(CLINIC)
    FakeServer.notify(CLINIC)
    pcheck("clinic.missing_doc_keeps_the_list", rw.expenseCats().toString(), "[سفر]")


    // ---------------------------------------------------------------- L
    // التحديث اللحظي: الشاشة المفتوحة بتمشي على السحابة، والمستمع بيتقفل في الخلفية.
    //
    // اللي بيتقاس هنا حاجة واحدة بعينها: **الحجز الممسوح على الصفحة** — أخطر حالة في
    // التطبيق كله، لأن الصف اللي بيفضل على الشاشة بيتكتب تاني بضغطة واحدة من غير مريض.
    // واللي بيتقاس كمان: الدفعة اللي في الطابور مابتهربش من الشاشة لما السحابة ترد،
    // والمستمعين بيتقفلوا فعلاً في الخلفية (مش بيتنادى عليهم وخلاص).
    // ---------------------------------------------------------------- Y
    // اللي مفيش في Q: النافذة (اللي بره النافذة مابيتشالشش)، والخلفية (المستمعين
    // بيتشالوا فعلاً)، والرجوع (أول لقطة بتشيل اللي اتمسح وهو بره).
    hdr("Y", "background closes the listeners, and the return reconciles the window")
    FakeServer.reset(); Outbox.clear()
    val yToday = LocalDate.now()
    seed("patients/p1", "name" to "سارة", "phone" to "0100", "createdAt" to at.toString())
    seed("bookings/bk-today", "patientId" to "p1", "patientName" to "سارة",
        "date" to yToday.toString(), "time" to "17:30", "status" to "booked", "price" to 300.0)
    seed("bookings/bk-old", "patientId" to "p1", "patientName" to "سارة",
        "date" to yToday.minusDays(30).toString(), "time" to "17:30", "status" to "done", "price" to 300.0)
    val ry = FirestoreRepo("uid-doctor", readOnly = false)
    var yBumps = 0
    ry.onLiveChange = { yBumps++ }
    ry.loadAll { _, _ -> }
    pcheck("bg.one_listener_per_window", FakeServer.listeners.count { it.active }.toString(), LIVE_WINDOWS.size.toString())
    pcheck("bg.windowed_listeners", FakeServer.listeners.count { it.active && it.field != null }.toString(),
        LIVE_WINDOWS.count { it.field != null }.toString())
    pcheck("bg.history_is_in_the_mirror", ry.bookings().size.toString(), "2")

    // التطبيق رايح للخلفية: كل مستمع بيتشال فعلاً (مش نداء وخلاص)، ومفيش قراءة.
    ry.pauseLive()
    pcheck("bg.every_listener_is_removed", FakeServer.listeners.count { it.active }.toString(), "0")
    val yBefore = yBumps
    seed("bookings/bk-away", "patientId" to "p1", "patientName" to "سارة",
        "date" to yToday.toString(), "time" to "18:00", "status" to "booked", "price" to 0.0)
    FakeServer.notify("$CLINIC/bookings")
    pcheck("bg.no_redraw_while_paused", if (yBumps == yBefore) "silent" else "bumped", "silent")
    pcheck("bg.mirror_untouched_while_paused", ry.bookings().any { it.id == "bk-away" }.toString(), "false")

    // الرجوع: المستمعين بيفتحوا تاني، وأول لقطة بتحط اللي وصل وهو بره.
    ry.resumeLive()
    pcheck("fg.every_listener_reopens", FakeServer.listeners.count { it.active }.toString(), LIVE_WINDOWS.size.toString())
    pcheck("fg.arrived_while_away_arrives_on_return", ry.bookings().any { it.id == "bk-away" }.toString(), "true")

    // واتمسح وهو في الخلفية: أول لقطة مابتجيبش حدث حذف — بتحط الحاضر بس. الشيل هو
    // اللي بيشيله، وإلا الصف يفضل على الشاشة ويتكتب تاني بضغطة.
    ry.pauseLive()
    FakeServer.docs.remove("$CLINIC/bookings/bk-away")
    ry.resumeLive()
    pcheck("fg.deleted_while_away_leaves_on_return", ry.bookings().any { it.id == "bk-away" }.toString(), "false")

    // والنافذة حد: الحجز القديم مش في نتيجة المستمع، فمابيتشالشش من الشاشة بالغلط.
    // (ده اللي بيمنع النافذة إنها تبقى مسح جماعي لتاريخ العيادة.)
    pcheck("fg.history_outside_the_window_is_kept", ry.bookings().any { it.id == "bk-old" }.toString(), "true")
    pcheck("fg.todays_booking_is_still_there", ry.bookings().any { it.id == "bk-today" }.toString(), "true")
    ry.reset()

    // ---------------------------------------------------------------- S
    // المستمعين على الشاشة الظاهرة بس (٢/١).
    //
    // قبل كده الحساب كان بيفتح مستمع على كل نافذة أول ما التطبيق يفتح ويفضلوا كلهم
    // شغالين على كل شاشة: الشاشة اللي قدّام الدكتور بتتحدّث، وكل اللي وراها بيتحدّث
    // معاها وهو مش شايفه. اللي بيتقاس هنا: الانتقال بيفتح نوافذ الشاشة الجديدة ويقفل
    // التانية، الشاشة اللي بترجع بتلاقي اللي كان عليها، والصف اللي اتمسح وهي بعيدة
    // بيتشال أول ما ترجع.
    hdr("S", "listeners open for the visible screen and close when you leave it")
    FakeServer.reset(); Outbox.clear()
    val sToday = LocalDate.now()
    val sNow = Instant.now()
    seed("patients/p1", "name" to "سارة", "phone" to "0100", "createdAt" to sNow.toString())
    seed("bookings/bk-s", "patientId" to "p1", "patientName" to "سارة",
        "date" to sToday.toString(), "time" to "17:30", "status" to "booked", "price" to 300.0)
    seed("payments/pay-s", "patientId" to "p1", "amount" to 300.0, "method" to "كاش",
        "date" to sToday.toString())
    seed("expenses/ex-s", "date" to sToday.toString(), "amount" to 50.0, "category" to "خامات")
    seed("supplies/sup-s", "name" to "قفازات", "status" to "needed")
    FakeServer.mode = FakeServer.Mode.ONLINE
    val rs = FirestoreRepo("uid-doctor", readOnly = false)
    rs.onLiveChange = { }
    rs.loadAll { _, _ -> }
    val openNow = {
        FakeServer.listeners.filter { it.active }.map { it.path.removePrefix("$CLINIC/") }.sorted()
    }
    println("no screen set yet: ${openNow()}")
    // من غير شاشة (شغل خلفي، أو الشاشة لسه ما قالتش) السلوك زي الأول: كل النوافذ.
    pcheck("screen.no_screen_keeps_every_window", openNow().size.toString(), LIVE_WINDOWS.size.toString())

    rs.setScreen("expenses")
    println("expenses screen: ${openNow()}")
    pcheck("screen.expenses_screen_opens_expenses_only", openNow().joinToString(","), "expenses")

    // شاشة بتقرا مجموعة مش في خريطتها: القراية نفسها بتفتح مستمعها.
    rs.supplies()
    println("after the screen read supplies: ${openNow()}")
    pcheck("screen.a_read_opens_its_window", openNow().joinToString(","), "expenses,supplies")

    // والبيانات اللي على الشاشة اللي سابها مابتتمسحش من المرآة.
    pcheck("screen.rows_of_the_left_screen_stay", rs.payments().size.toString(), "1")
    pcheck("screen.reading_payments_opens_them", openNow().contains("payments").toString(), "true")

    // الرجوع للرئيسية: نوافذها هي اللي بتفتح، والمصروفات بتتقفل.
    rs.setScreen("home")
    println("home screen: ${openNow()}")
    pcheck("screen.home_opens_its_own_windows", openNow().joinToString(","),
        SCREEN_COLLS.getValue("home").sorted().joinToString(","))
    pcheck("screen.expenses_window_closed_on_leave", openNow().contains("expenses").toString(), "false")

    // واتمسح وهو على شاشة تانية: مفيش مستمع يسمعه، وأول لقطة بعد الرجوع هي اللي بتشيله.
    rs.setScreen("expenses")
    pcheck("screen.payments_closed_while_away", openNow().contains("payments").toString(), "false")
    FakeServer.docs.remove("$CLINIC/payments/pay-s")
    FakeServer.notify("$CLINIC/payments")
    rs.setScreen("home")
    pcheck("screen.deleted_while_away_leaves_on_return", rs.payments().size.toString(), "0")

    // وكتابة من شاشة مستمعها مقفول: بتتكتب، وبتفضل على الشاشة اللي بترجع.
    rs.setScreen("expenses")
    val sRec = rs.addPayment(Payment("pay-new", "p1", 120.0, PayMethod.CASH, Instant.now(), "د/ إسلام"))
    println("payment written from the expenses screen: ${sRec.state}")
    rs.setScreen("home")
    pcheck("screen.a_write_from_a_closed_window_is_there_on_return",
        rs.payments().map { it.id }.contains("pay-new").toString(), "true")

    // شاشة مالهاش نوافذ: مفيش مستمع، ومفيش قراية كاملة بديلة كمان.
    rs.setScreen("qr")
    pcheck("screen.a_screen_with_no_windows_closes_everything", openNow().size.toString(), "0")
    pcheck("screen.nothing_to_open_counts_as_wired", rs.liveAttached().toString(), "true")
    rs.reset()

    // والمساعد: نفس الشاشة، والنافذة الفعلية اللي بتفتح اسمها `bookingBrief`.
    val sAsst = FirestoreRepo(
        "uid-assistant",
        readOnly = false,
        actor = IdentityState.Ready("uid-assistant", "a@y", Role.ASSISTANT, emptyMap())
    )
    sAsst.onLiveChange = { }
    sAsst.loadAll { _, _ -> }
    sAsst.setScreen("bookings")
    println("assistant on the bookings screen: ${openNow()}")
    pcheck("screen.assistant_opens_the_brief_window", openNow().contains("bookingBrief").toString(), "true")
    pcheck("screen.assistant_never_opens_the_money_booking_doc", openNow().contains("bookings").toString(), "false")
    sAsst.reset()

    // ---------------------------------------------------------------- Z
    // الضغطة على حجز اتمسح على الصفحة: ممنوع تكتب أي حاجة، والصف يتشال، والشاشة تتقال.
    hdr("Z", "a booking deleted on the page: the tap writes nothing and says so")
    FakeServer.reset(); Outbox.clear()
    seed("patients/p1", "name" to "سارة", "phone" to "0100", "createdAt" to at.toString())
    seed("bookings/bk-ghost", "patientId" to "p1", "patientName" to "سارة",
        "date" to LocalDate.now().toString(), "time" to "17:30", "status" to "booked", "price" to 300.0)
    val rz = FirestoreRepo("uid-doctor", readOnly = false)
    rz.loadAll { _, _ -> }
    pcheck("ghost.row_is_on_screen", rz.bookings().any { it.id == "bk-ghost" }.toString(), "true")
    // الصفحة مسحته، والتليفون لسه شايفه (المستمع لسه ماجاش، أو التطبيق أوفلاين)
    FakeServer.docs.remove("$CLINIC/bookings/bk-ghost")
    val ghost = rz.setBookingStatus("bk-ghost", BookingStatus.ARRIVED, "")
    pcheck("ghost.nothing_is_written", FakeServer.docs.containsKey("$CLINIC/bookings/bk-ghost").toString(), "false")
    pcheck("ghost.row_leaves_the_screen", rz.bookings().any { it.id == "bk-ghost" }.toString(), "false")
    pcheck("ghost.screen_is_told", (rz.lastError?.contains("bk-ghost") == true).toString(), "true")
    pcheck("ghost.receipt_is_not_acked", (ghost.state != WriteState.ACKED).toString(), "true")
    pcheck("ghost.nothing_queued", Outbox.size().toString(), "0")
    // ونفس الحاجة لتعديل الحجز نفسه (تعديل الميعاد/السعر) — مسار تاني لنفس الصف
    FakeServer.docs.remove("$CLINIC/bookings/bk-ghost2")
    seed("bookings/bk-ghost2", "patientId" to "p1", "patientName" to "سارة",
        "date" to LocalDate.now().toString(), "time" to "18:00", "status" to "booked", "price" to 100.0)
    rz.loadAll { _, _ -> }
    val g2 = rz.bookings().first { it.id == "bk-ghost2" }
    FakeServer.docs.remove("$CLINIC/bookings/bk-ghost2")
    rz.updateBooking(g2.copy(price = 250.0))
    pcheck("ghost.edit_writes_nothing", FakeServer.docs.containsKey("$CLINIC/bookings/bk-ghost2").toString(), "false")
    pcheck("ghost.edit_row_leaves_the_screen", rz.bookings().any { it.id == "bk-ghost2" }.toString(), "false")
    rz.reset()

    // ---------------------------------------------------------------- IP
    // النبضة اللحظية لسكريبت تلجرام: النداء مابيستناش، ومابيوقفش حفظ، ونداء واحد لكل
    // حدث محفوظ، ومابيشيلش أي بيانات. النداء الحقيقي بيتبدّل بدالة بتسجّل — الجهاز ده
    // مابيخرجش منه طلب في أي فحص.
    hdr("IP", "النبضة: نداء واحد لكل حدث، مابيستناش، ومابيكسرش حفظ")
    FakeServer.reset(); Outbox.clear()
    val net = android.net.ConnectivityManager().apply { connected = true }
    ctx.connectivity = net
    val calls = java.util.Collections.synchronizedList(mutableListOf<String>())
    var slowMs = 0L
    InstantPoll.transport = { url ->
        calls.add(url)
        if (slowMs > 0) Thread.sleep(slowMs)
    }
    fun reached(list: MutableList<String>, n: Int, ms: Long = 3000): Boolean {
        val end = System.currentTimeMillis() + ms
        while (System.currentTimeMillis() < end) {
            if (list.size >= n) return true
            Thread.sleep(10)
        }
        return list.size >= n
    }

    seed("patients/p1", "name" to "سارة", "phone" to "0100", "createdAt" to at.toString())
    val rip = FirestoreRepo("uid-doctor", readOnly = false)
    rip.loadAll { _, _ -> }
    InstantPoll.attach(ctx)

    // ١) السكريبت لسه ماحطّش عنوانه: الحفظ بيسأل السحابة مرة، مابيلقاش حاجة، ومابيتصلش.
    val receipt0 = rip.addPayment(Payment("pay-ip0", "p1", 50.0, PayMethod.CASH, at, "د/ إسلام"))
    Thread.sleep(400)
    pcheck("ip.no_endpoint_no_call", calls.size.toString(), "0")
    pcheck("ip.no_endpoint_save_is_acked", (receipt0.state == WriteState.ACKED).toString(), "true")

    // ٢) السكريبت حطّ عنوانه في `backups/_script`: أول حفظ بعد كده بينادي مرة واحدة،
    //    والعنوان اللي بيخرج هو العنوان والتوكن وبس — مفيش اسم ولا مبلغ ولا معرّف.
    FakeServer.docs["$CLINIC/backups/_script"] = linkedMapOf(
        "url" to "https://script.google.com/macros/s/EXAMPLE/exec",
        "secret" to "s3cr3t-EXAMPLE"
    )
    val t0 = System.nanoTime()
    rip.addPayment(Payment("pay-ip1", "p1", 75.0, PayMethod.CASH, at, "د/ إسلام"))
    val saveMs = (System.nanoTime() - t0) / 1_000_000
    pcheck("ip.save_returns_before_the_call", (saveMs < 150).toString(), "true")
    pcheck("ip.call_lands", reached(calls, 1).toString(), "true")
    pcheck("ip.one_call_per_save", calls.size.toString(), "1")
    // **العقد زاد (١/١ ٩:٠٧):** الـping بقى بيشيل بيانات الحدث. اللي لسه مضمون: العنوان
    // نفسه من مستند العيادة، والسر منه، ومفيش endpoint تاني — فبنفحص البداية بالحرف
    // ووجود `ev=payment`. التغيير في القارئ مش في التوقع: لو الحدث ضاع، الفحص يفشل.
    val firstCall = calls.firstOrNull().orEmpty()
    pcheck(
        "ip.request_is_the_endpoint_and_the_key_only",
        (firstCall.startsWith("https://script.google.com/macros/s/EXAMPLE/exec?k=s3cr3t-EXAMPLE") &&
            firstCall.contains("&ev=payment")).toString(),
        "true"
    )

    // ٣) نداء بطيء (٣٠٠ مللي) والحفظ برضه بيرجع على طول — الحفظ مابيستناش الشبكة.
    slowMs = 300
    val t1 = System.nanoTime()
    rip.addPayment(Payment("pay-ip2", "p1", 25.0, PayMethod.CASH, at, "د/ إسلام"))
    val slowSaveMs = (System.nanoTime() - t1) / 1_000_000
    pcheck("ip.slow_call_does_not_slow_the_save", (slowSaveMs < 150).toString(), "true")
    pcheck("ip.slow_call_still_lands", reached(calls, 2).toString(), "true")
    slowMs = 0

    // ٤) النداء بيرمي: الحفظ بيخلص ACKED، والمستند في السحابة، ومفيش رسالة خطأ للمستخدم.
    InstantPoll.transport = { throw java.io.IOException("no route to host") }
    val receipt3 = rip.addPayment(Payment("pay-ip3", "p1", 40.0, PayMethod.CASH, at, "د/ إسلام"))
    Thread.sleep(300)
    pcheck("ip.throwing_call_leaves_the_save_acked", (receipt3.state == WriteState.ACKED).toString(), "true")
    pcheck("ip.throwing_call_keeps_the_document", FakeServer.docs.containsKey("$CLINIC/payments/pay-ip3").toString(), "true")
    pcheck("ip.throwing_call_says_nothing_to_the_screen", (rip.lastError == null).toString(), "true")

    // ٥) مفيش نت: مفيش نداء خالص (ولا طابور نداءات — المؤقت بيلقط الحدث لما النت يرجع).
    val mark = java.util.Collections.synchronizedList(mutableListOf<String>())
    InstantPoll.transport = { url -> mark.add(url) }
    net.connected = false
    rip.addPayment(Payment("pay-ip4", "p1", 60.0, PayMethod.CASH, at, "د/ إسلام"))
    Thread.sleep(400)
    pcheck("ip.offline_skips_the_call", mark.size.toString(), "0")
    net.connected = true

    // ٦) الحفظ اللي بيكتب مستند كامل (٦ حقول) = نداء واحد، مش نداء لكل حقل.
    mark.clear()
    rip.addPatient(Patient("p-ip", "منى", "0111", "", ""))
    pcheck("ip.one_call_per_document_not_per_field", reached(mark, 1).toString(), "true")
    Thread.sleep(200)
    pcheck("ip.one_call_count", mark.size.toString(), "1")

    // ٧) المسح والحذف والـrollover كلهم بينادوا مرة واحدة برضه.
    mark.clear()
    rip.setBookingStatus("bk-ip", BookingStatus.ARRIVED, "")
    Thread.sleep(300)
    pcheck("ip.missing_booking_changes_nothing_and_calls_nothing", mark.size.toString(), "0")
    seed("bookings/bk-ip", "patientId" to "p1", "patientName" to "سارة",
        "date" to LocalDate.now().toString(), "time" to "17:30", "status" to "booked", "price" to 300.0)
    rip.loadAll { _, _ -> }
    mark.clear()
    rip.rollBooking(rip.bookings().first { it.id == "bk-ip" }.copy(date = LocalDate.now().plusDays(1)))
    pcheck("ip.rollover_calls_once", reached(mark, 1).toString(), "true")
    Thread.sleep(200)
    pcheck("ip.rollover_count", mark.size.toString(), "1")
    mark.clear()
    rip.deletePayment("pay-ip1")
    pcheck("ip.delete_calls_once", reached(mark, 1).toString(), "true")
    Thread.sleep(200)
    pcheck("ip.delete_count", mark.size.toString(), "1")

    // ٧ب) تليفون مساعد: قواعد فايرستور بترفض قراية `backups/_script` (المدير بس).
    //     الرفض نهائي، فبيسأل مرة واحدة وبس — مش مع كل حفظ.
    InstantPoll.forget()
    FakeServer.denyReads = true
    val deniedFrom = FakeServer.log.size
    mark.clear()
    rip.addPayment(Payment("pay-ip5", "p1", 15.0, PayMethod.CASH, at, "د/ إسلام"))
    Thread.sleep(400)
    rip.addPayment(Payment("pay-ip6", "p1", 20.0, PayMethod.CASH, at, "د/ إسلام"))
    Thread.sleep(400)
    pcheck("ip.denied_endpoint_calls_nothing", mark.size.toString(), "0")
    pcheck("ip.denied_endpoint_is_asked_once",
        FakeServer.log.drop(deniedFrom).count { it.contains("backups/_script") }.toString(), "1")
    FakeServer.denyReads = false

    // ٧ج) تليفون مساعد بعد ما السكريبت كتب العنوان في **مستند العيادة**: النبضة بتشتغل.
    //     ده الطريق اللي مالوش تغيير في القواعد: `backups/_script` مرفوض للمساعد،
    //     و`clinics/main2` مفتوح لكل عضو وهو أصلاً بيتقرا عند فتح التطبيق.
    InstantPoll.forget()
    FakeServer.denyPaths.add("$CLINIC/backups/_script")
    FakeServer.docs["$CLINIC"] = linkedMapOf(
        "ownerUid" to "uid-doctor", "name" to "عيادة",
        "tgUrl" to "https://script.google.com/macros/s/CLINIC/exec", "tgKey" to "k-CLINIC")
    mark.clear()
    val tAssist = System.nanoTime()
    rip.addPayment(Payment("pay-ip7", "p1", 30.0, PayMethod.CASH, at, "د/ إسلام"))
    val assistSaveMs = (System.nanoTime() - tAssist) / 1_000_000
    pcheck("ip.assistant.save_returns_before_the_call", (assistSaveMs < 150).toString(), "true")
    pcheck("ip.assistant.call_lands", reached(mark, 1).toString(), "true")
    // **العقد زاد (١/١ ٩:٠٧)**: الدفعة بقت تبعث بيانات الحدث مع نفس الـping، فالعنوان
    // مابقاش ينتهي عند `?k=`. اللي **مهم** لسه زي ما هو: العنوان نفسه من مستند العيادة
    // والسر منه — فالفحص بيتأكد من البداية بالحرف، ومن إن `ev=payment` راكب معاه.
    // التغيير في القارئ مش في التوقع: لو الحدث مش بيروح، الفحص بيفشل زي الأول.
    val pingUrl = mark.firstOrNull().orEmpty()
    pcheck(
        "ip.assistant.endpoint_comes_from_the_clinic_doc",
        (pingUrl.startsWith("https://script.google.com/macros/s/CLINIC/exec?k=k-CLINIC") &&
            pingUrl.contains("&ev=payment")).toString(),
        "true"
    )
    pcheck("ip.assistant.the_save_is_acked",
        (FakeServer.docs.containsKey("$CLINIC/payments/pay-ip7")).toString(), "true")
    FakeServer.denyPaths.clear()

    // ٨) نسخة القراءة فقط: الكتابة بترمي قبل أي نداء، فمفيش نداء أصلاً.
    mark.clear()
    val roIp = FirestoreRepo("uid-doctor", readOnly = true)
    runCatching { roIp.addPayment(Payment("pay-ro", "p1", 10.0, PayMethod.CASH, at, "د/ إسلام")) }
    Thread.sleep(300)
    pcheck("ip.readonly_writes_no_call", mark.size.toString(), "0")

    // ---------------------------------------------------------------- W16
    hdr("W16", "مستند فاضي في payments: مش دفعة، ومش تحذير، ومش صف ١٩٧٠")
    // اللي عند الدكتور: `paymyafdcmd51f9a6342ac4` فيه `alerted` و`alertedAt` وبس.
    // قبل الإصلاح كان بيتقرا دفعة بتاريخ ١٩٧٠ → صف غلط + شريط «سجل تاريخه محتاج تصحيح»،
    // وكان بيفضل على الجهاز بعد مسحه من السحابة لأن ١٩٧٠ بره نافذة المستمع.
    FakeServer.reset(); Outbox.clear()
    seed("patients/p1", "name" to "سارة", "phone" to "0100", "address" to "", "notes" to "")
    seed("payments/paymyafdcmd51f9a6342ac4", "alerted" to true,
        "alertedAt" to "2026-12-30T18:00:00Z")
    seed("payments/pay-good", "patientId" to "p1", "amount" to 300.0, "method" to "كاش",
        "date" to "2026-12-20", "createdAt" to "2026-12-20T09:15:00Z", "by" to "د/ إسلام")
    net.connected = true
    // مستودع لوحده: `repo` في النطاق ده `val`، ومش عايزين نغيّر حالة البلوكس اللي قبله.
    val payRepo = FirestoreRepo("uid-doctor", readOnly = false)
    payRepo.loadAll { _, _ -> }
    val emptyDocRow = payRepo.payments().firstOrNull { it.id == "paymyafdcmd51f9a6342ac4" }
    pcheck("payments.empty_doc.not_a_row", (emptyDocRow == null).toString(), "true")
    pcheck("payments.empty_doc.no_warning", payRepo.unreadableDates.toString(), "0")
    pcheck("payments.empty_doc.not_in_totals",
        payRepo.payments().size.toString() + "|" +
            payRepo.payments().filter { it.id == "pay-good" }.size.toString(), "1|1")
    pcheck("payments.empty_doc.no_1970_row",
        payRepo.payments().count { it.at == unknownTime }.toString(), "0")

    // خروج الحساب بينسى التوكن، والشبكة بترجع مقطوعة عشان البلوك اللي بعده يبقى ساكت.
    InstantPoll.forget()
    net.connected = false
    InstantPoll.transport = { }

    // ---------------------------------------------------------------- ROLL
    // الترحيل: جهازين على نفس المستند (١/١). كل جهاز بيرحّل لوحده بعلامة محلية، والكتابة
    // كانت بتاخد تاريخ محسوب على **مرآة الجهاز** — فجهازين = كتابتين، والتاني بيقدّم
    // الحجز خطوة زيادة أو بيرجّعه ورا. الفحص بيحط جهازين قدام نفس السحابة ويتأكد إن
    // النتيجة نقلة واحدة، والفلوس ما اتلمستش.
    hdr("ROLL", "two devices roll the same booking and follow-up against one cloud")
    FakeServer.reset(); Outbox.clear()
    val rollDay = LocalDate.of(2027, 1, 1)
    val rollAt = Instant.parse("2026-12-31T22:05:00Z")   // ١٢:٠٥ بالليل بتوقيت القاهرة
    FakeServer.docs["$CLINIC/bookings/bk-r"] = mutableMapOf(
        "patientId" to "p1", "patientName" to "سارة", "date" to "2026-12-31",
        "time" to "10:00", "at" to "2026-12-31T08:00:00Z", "price" to 300.0,
        "status" to "booked", "rollCount" to 0, "serviceName" to "حشو"
    )
    FakeServer.docs["$CLINIC/followups/fu-r"] = mutableMapOf(
        "patientId" to "p1", "patientName" to "سارة", "date" to "2026-12-31",
        "note" to "مراجعة", "done" to false, "cancelled" to false, "rollCount" to 0
    )
    val dev1 = FirestoreRepo("uid-doctor", readOnly = false)
    val dev2 = FirestoreRepo("uid-doctor", readOnly = false)
    dev1.loadAll { _, _ -> }
    dev2.loadAll { _, _ -> }
    // المرآتين شافوا الحجز والمتابعة **قبل** أي نقلة
    val mirror1 = dev1.bookings().first { it.id == "bk-r" }
    val mirror2 = dev2.bookings().first { it.id == "bk-r" }
    val fu1 = dev1.followUps().first { it.id == "fu-r" }
    val fu2 = dev2.followUps().first { it.id == "fu-r" }
    applyRollover(dev1, rolloverDue(listOf(mirror1), listOf(fu1), rollDay, rollAt))
    applyRollover(dev2, rolloverDue(listOf(mirror2), listOf(fu2), rollDay, rollAt.plusSeconds(3)))
    val rolledB = FakeServer.docs["$CLINIC/bookings/bk-r"]
    val rolledF = FakeServer.docs["$CLINIC/followups/fu-r"]
    pcheck("roll.two_devices.booking_date", rolledB?.get("date")?.toString() ?: "MISSING", "2027-01-01")
    pcheck("roll.two_devices.booking_count", (rolledB?.get("rollCount") as? Number)?.toInt().toString(), "1")
    pcheck("roll.two_devices.booking_price_kept", (rolledB?.get("price") as? Number)?.toInt().toString(), "300")
    pcheck("roll.two_devices.followup_date", rolledF?.get("date")?.toString() ?: "MISSING", "2027-01-01")
    pcheck("roll.two_devices.followup_count", (rolledF?.get("rollCount") as? Number)?.toInt().toString(), "1")

    // وجهاز مرآته قديمة (شايف ٢٠/١٢ والسحابة على ٥/١) مايرجّعش الميعاد ورا
    FakeServer.reset(); Outbox.clear()
    FakeServer.docs["$CLINIC/followups/fu-w"] = mutableMapOf(
        "patientId" to "p1", "patientName" to "سارة", "date" to "2027-01-05",
        "note" to "مراجعة", "done" to false, "cancelled" to false, "rollCount" to 6
    )
    val staleDev = FirestoreRepo("uid-doctor", readOnly = false)
    staleDev.loadAll { _, _ -> }
    val staleFu = staleDev.followUps().first { it.id == "fu-w" }
    // المرآة القديمة: الميعاد ٢٠/١٢ (زي ما الجهاز فاكره من أسبوع)
    applyRollover(staleDev, rolloverDue(emptyList(), listOf(staleFu.copy(due = LocalDate.of(2026, 12, 20))), rollDay, rollAt))
    val rewound = FakeServer.docs["$CLINIC/followups/fu-w"]
    pcheck("roll.stale_mirror.no_rewind", rewound?.get("date")?.toString() ?: "MISSING", "2027-01-05")

    // **جهازين على نفس الحجز: واحد ساعته مقدّمة يوم، والتاني مرآته قديمة.**
    // ده شكل «حجوزات بتقفز» اللي الدكتور شكا منه. اللي **بنضمنه** بيتقاس بفحص، واللي
    // **مش بنضمنه** بيتطبع تحته كسطر قياس صريح — مش كفحص ناجح.
    FakeServer.reset(); Outbox.clear()
    FakeServer.docs["$CLINIC/bookings/bk-k"] = mutableMapOf(
        "patientId" to "p1", "patientName" to "سارة", "date" to "2026-12-31",
        "time" to "10:00", "at" to "2026-12-31T08:00:00Z", "price" to 300.0,
        "status" to "booked", "rollCount" to 0, "serviceName" to "حشو"
    )
    val clockOkDev = FirestoreRepo("uid-doctor", readOnly = false)
    val clockAheadDev = FirestoreRepo("uid-doctor", readOnly = false)
    clockOkDev.loadAll { _, _ -> }
    clockAheadDev.loadAll { _, _ -> }
    val mClockOk = clockOkDev.bookings().first { it.id == "bk-k" }
    val mClockAhead = clockAheadDev.bookings().first { it.id == "bk-k" }   // نفس المرآة القديمة
    // الجهاز اللي ساعته صح بيدوّر النهاردة (١/١)
    applyRollover(clockOkDev, rolloverDue(listOf(mClockOk), emptyList(), LocalDate.of(2027, 1, 1), rollAt))
    pcheck("roll.clock_case.first_device", FakeServer.docs["$CLINIC/bookings/bk-k"]?.get("date")?.toString() ?: "MISSING", "2027-01-01")
    // وجهاز ساعته مقدّمة يوم (فاكر النهاردة ٢/١) ومرآته لسه على ٣١/١٢
    applyRollover(clockAheadDev, rolloverDue(listOf(mClockAhead), emptyList(), LocalDate.of(2027, 1, 2), rollAt.plusSeconds(60)))
    val afterAhead = FakeServer.docs["$CLINIC/bookings/bk-k"]?.get("date")?.toString() ?: "MISSING"
    pcheck("roll.clock_case.money_kept", (FakeServer.docs["$CLINIC/bookings/bk-k"]?.get("price") as? Number)?.toInt().toString(), "300")
    // عدّاد النقل: كتابتين (واحدة من كل جهاز) — المستند واحد، والعدّاد بيحكي إن اتنقل مرتين.
    pcheck("roll.clock_case.roll_count", (FakeServer.docs["$CLINIC/bookings/bk-k"]?.get("rollCount") as? Number)?.toInt().toString(), "2")
    // **حد معروف، مش إنجاز**: جهاز ساعته مقدّمة يوم بيكتب بكره، لأن «النهاردة» عنده بكره،
    // والفرق بين «الحجز فات يومين» و«الساعة غلط» مش موجود في أي حاجة في المستند. الحل
    // الحقيقي: ترحيل من السيرفر (Apps Script مرة في اليوم) بتاريخ السيرفر — مش من العميل.
    println("ROLL-LIMIT|roll.clock_case.ahead_device_writes|app=" + afterAhead +
        "|want=2027-01-01|why=الجهاز اللي ساعته مقدّمة يوم بيكتب بكره — مفيش ساعة موثوقة على العميل")

    // ---------------------------------------------------------------- SRV
    // الترحيل من السيرفر (١/١): المفتاح في مستند العيادة، والعميل بيقرا بس. الفحص هنا
    // بيقيس حاجتين: المفتاح بيوصل من السحابة للمستودع، والحجز اللي السكريبت لسه مالحقهوش
    // (السيرفر متأخر) بيفضل ظاهر في الطابور بدل ما يختفي.
    hdr("SRV", "server rollover: the flag from the clinic doc, and a booking the script has not reached")
    FakeServer.reset(); Outbox.clear()
    FakeServer.docs["$CLINIC"] = mutableMapOf(
        "name" to "عيادة", "settings" to mutableMapOf("rolloverOnServer" to true)
    )
    FakeServer.docs["$CLINIC/bookings/bk-s"] = mutableMapOf(
        "patientId" to "p1", "patientName" to "سارة", "date" to "2026-12-30",
        "time" to "10:00", "at" to "2026-12-30T08:00:00Z", "price" to 300.0,
        "status" to "booked", "rollCount" to 0, "serviceName" to "حشو"
    )
    val srvRepo = FirestoreRepo("uid-doctor", readOnly = false)
    srvRepo.loadAll { _, _ -> }
    pcheck("srv.flag.from_cloud", srvRepo.clinicRolloverOnServer().toString(), "true")
    val srvQueue = queueBookings(LocalDate.of(2027, 1, 1), srvRepo.bookings(), srvRepo.clinicRolloverOnServer())
    pcheck("srv.queue.keeps_unrolled_booking", srvQueue.count { it.id == "bk-s" }.toString(), "1")
    pcheck("srv.no_client_write", FakeServer.docs["$CLINIC/bookings/bk-s"]?.get("date")?.toString() ?: "MISSING", "2026-12-30")
    // والسيرفر لما يشتغل: الحجز بيبقى على تاريخ النهاردة، والطابور فيه زي ما هو
    FakeServer.docs["$CLINIC/bookings/bk-s"]?.set("date", "2027-01-01")
    val srvRepo2 = FirestoreRepo("uid-doctor", readOnly = false)
    srvRepo2.loadAll { _, _ -> }
    val srvQueue2 = queueBookings(LocalDate.of(2027, 1, 1), srvRepo2.bookings(), true)
    pcheck("srv.queue.after_server_run", srvQueue2.count { it.id == "bk-s" }.toString(), "1")
    // والمفتاح مقفول = السلوك القديم بالحرف (الحجز الفايت مايتضافش)
    val offQueue = queueBookings(LocalDate.of(2027, 1, 1), srvRepo.bookings(), false)
    pcheck("srv.flag_off.old_behaviour", offQueue.count { it.id == "bk-s" }.toString(), "0")
    // ---------------------------------------------------------------- QUOTA
    // الفتح العادي بيقرا الشهر الحالي بس، والتاريخ القديم بالطلب — وإيه اللي بيتكسر
    // لو الشاشة عرضت رقم قبل ما التاريخ يوصل.
    hdr("QUOTA", "cold open reads the current month; old history comes on demand")
    FakeServer.reset(); Outbox.clear(); FakeServer.mode = FakeServer.Mode.ONLINE
    run {
        val today = LocalDate.now()
        val oldDay = today.minusMonths(2)
        val oldFrom = oldDay.withDayOfMonth(1)
        val oldTo = oldFrom.withDayOfMonth(oldFrom.lengthOfMonth())
        val oldStamp = oldDay.toString() + "T10:00:00Z"
        val curStamp = today.toString() + "T10:00:00Z"

        seed("patients/p-old-1", "name" to "فاطمة عبد الله", "phone" to "01000000001", "createdAt" to "2025-01-01T09:00:00Z")
        seed("patients/p-old-2", "name" to "منى سيد", "phone" to "01000000002", "createdAt" to "2025-02-01T09:00:00Z")
        seed("patients/p-old-3", "name" to "هدى كامل", "phone" to "01000000003", "createdAt" to "2025-03-01T09:00:00Z")
        seed("patients/p-new-1", "name" to "سارة فؤاد", "phone" to "01000000004", "createdAt" to curStamp)

        // الزيارات والدفعات: خمسة في شهر قديم واتنين النهاردة — الرصيد بيتحسب من الكل.
        for (i in 1..5) {
            seed("visits/v-old-$i", "patientId" to listOf("p-old-1", "p-old-2", "p-old-3")[i % 3],
                "date" to oldStamp, "price" to 200.0, "items" to emptyList<Any>())
            seed("payments/pay-old-$i", "patientId" to listOf("p-old-1", "p-old-2", "p-old-3")[i % 3],
                "amount" to 100.0, "method" to "كاش", "date" to oldStamp, "by" to "د/ إسلام")
        }
        for (i in 1..2) {
            seed("visits/v-cur-$i", "patientId" to "p-new-1", "date" to curStamp, "price" to 200.0,
                "items" to emptyList<Any>())
            seed("payments/pay-cur-$i", "patientId" to "p-new-1", "amount" to 200.0,
                "method" to "كاش", "date" to curStamp, "by" to "د/ إسلام")
        }
        for (i in 1..3) seed("bookings/bk-old-$i", "patientId" to "p-old-1", "patientName" to "فاطمة عبد الله",
            "date" to oldDay.toString(), "time" to "10:00", "status" to BookingStatus.DONE)
        seed("bookings/bk-cur-1", "patientId" to "p-new-1", "patientName" to "سارة فؤاد",
            "date" to today.toString(), "time" to "11:00", "status" to BookingStatus.BOOKED)
        for (i in 1..2) seed("prescriptions/rx-old-$i", "patientId" to "p-old-1",
            "patientName" to "فاطمة عبد الله", "date" to oldStamp,
            "items" to listOf(mapOf("name" to "Augmentin", "dose" to "قرص")))
        seed("prescriptions/rx-cur-1", "patientId" to "p-new-1", "patientName" to "سارة فؤاد",
            "date" to curStamp, "items" to listOf(mapOf("name" to "Brufen", "dose" to "قرص")))
        for (i in 1..3) seed("expenses/ex-old-$i", "category" to "خامات", "amount" to 50.0, "date" to oldStamp)
        seed("expenses/ex-cur-1", "category" to "خامات", "amount" to 70.0, "date" to curStamp)

        val r = FirestoreRepo("uid-doctor", readOnly = false, canBrowsePatients = true)
        FakeServer.log.clear()
        r.loadAll { _, _ -> }
        val openLog = FakeServer.log.toList()
        val mirrorRows = r.patients().size + r.visits().size + r.payments().size +
            r.bookings().size + r.prescriptions().size + r.expenses().size
        println("cold open: mirror rows = $mirrorRows | queries = " + openLog.count { it.startsWith("Q ") })

        // سجل المرضى كامل: البحث عن مريض قديم لازم يلاقيه (شرط ١).
        pcheck("quota.open.patients_registry_complete", r.patients().size.toString(), "4")
        pcheck("quota.open.search_old_patient",
            PatientSearch.patients(r.patients(), "فاطمة").map { it.id }.joinToString(","), "p-old-1")
        // الرصيد على كل التاريخ: الزيارات والدفعات كلها موجودة (شرط ٢).
        pcheck("quota.open.ledger_complete", r.visits().size.toString() + "|" + r.payments().size.toString(), "7|7")
        pcheck("quota.open.balance_old_patient", Money(r).balance("p-old-1").toString(), "10000")
        // الجداول اليومية: الشهر الحالي بس.
        pcheck("quota.open.bookings_month_only", r.bookings().size.toString(), "1")
        pcheck("quota.open.prescriptions_month_only", r.prescriptions().size.toString(), "1")
        pcheck("quota.open.expenses_month_only", r.expenses().size.toString(), "1")
        pcheck("quota.open.bookings_query_is_windowed",
            openLog.any { it.contains("Q $CLINIC/bookings") && it.contains("date >=") }.toString(), "true")
        pcheck("quota.open.expenses_query_is_windowed",
            openLog.any { it.contains("Q $CLINIC/expenses") && it.contains("date >=") }.toString(), "true")
        pcheck("quota.open.visits_query_not_windowed",
            openLog.filter { it.contains("Q $CLINIC/visits") }.none { it.contains("date >=") }.toString(), "true")

        // الشهر الحالي: محمّل، والأرقام صح من غير أي قراية زيادة.
        pcheck("quota.report.current_month_covered", r.coversRange(today, today).toString(), "true")
        val cur = Money(r).periodTotals(today, today)
        pcheck("quota.report.current_month_totals",
            cur.charged.toString() + "|" + cur.collected.toString() + "|" + cur.expenses.toString(),
            "40000|40000|7000")

        // شهر قديم: المصروف مش محمّل — الشاشة لازم تقول «بيتحمّل» مش صفر (شرط ٣).
        pcheck("quota.report.old_month_not_covered", r.coversRange(oldFrom, oldTo).toString(), "false")
        val oldBefore = Money(r).periodTotals(oldFrom, oldTo)
        pcheck("quota.report.old_month_flagged_not_zero",
            oldBefore.expenses.toString() + "|" + r.coversRange(oldFrom, oldTo).toString(), "0|false")

        // بالطلب: الفترة تتقرا، والأرقام تطلع بالظبط.
        FakeServer.log.clear()
        r.ensureRange(oldFrom, oldTo) { }
        pcheck("quota.report.old_month_covered_after", r.coversRange(oldFrom, oldTo).toString(), "true")
        val oldAfter = Money(r).periodTotals(oldFrom, oldTo)
        pcheck("quota.report.old_month_totals",
            oldAfter.charged.toString() + "|" + oldAfter.collected.toString() + "|" + oldAfter.expenses.toString(),
            "100000|50000|15000")
        pcheck("quota.report.old_month_movements",
            Money(r).periodMovements(oldFrom, oldTo).total.toString(), "13")
        // نفس الفترة تاني: مفيش قراية جديدة (الحارس اللي بيمنع القراية المكررة).
        FakeServer.log.clear()
        r.ensureRange(oldFrom, oldTo) { }
        pcheck("quota.report.no_second_read", FakeServer.log.count { it.startsWith("Q ") }.toString(), "0")

        // ملف مريض قديم: روشتاته القديمة بتيجي بالطلب، والفلوس محمّلة أصلًا.
        pcheck("quota.file.old_patient_not_ready", r.patientHistoryReady("p-old-1").toString(), "false")
        FakeServer.log.clear()
        r.ensurePatientHistory("p-old-1") { }
        pcheck("quota.file.old_prescriptions_loaded",
            r.prescriptions().count { it.patientId == "p-old-1" }.toString(), "2")
        pcheck("quota.file.old_bookings_loaded",
            r.bookings().count { it.patientId == "p-old-1" }.toString(), "3")
        pcheck("quota.file.query_by_patient",
            FakeServer.log.any { it.contains("prescriptions") && it.contains("patientId == p-old-1") }.toString(), "true")
        pcheck("quota.file.ready_after", r.patientHistoryReady("p-old-1").toString(), "true")
        pcheck("quota.file.visits_still_complete", r.visits().size.toString(), "7")
    }

    // ---------------------------------------------------------------- CROSS
    val crossFailures = crossFrontEnd()

    println("\n===== done =====")
    // A harness that prints and exits 0 is how a divergence reaches the doctor. If the two
    // front ends disagree about a record, this job is red.
    if (offlineFails > 0) {
        println("QUEUED-WORK: $offlineFails assertion(s) failed")
        kotlin.system.exitProcess(1)
    }
    if (crossFailures > 0) {
        println("CROSS-FRONT-END: $crossFailures assertion(s) failed")
        kotlin.system.exitProcess(1)
    }
}

// =====================================================================================
// CROSS — two front ends, one database (web page 3slambadr-svg/clinic-app + this app).
//
// The web page and the app write the same Firestore documents. Every fixture below is a
// document written EXACTLY the way clinic-app/app.js writes it, and every "web" value is
// produced by running that page's own code: cross/web-oracle.js loads the pinned app.js
// (sha256-checked) in a sandbox and answers the same question. A divergence fails this job.
// =====================================================================================

private var crossFails = 0

/**
 * فحوصات بلوك P: نفس شكل CROSS، وبتفشّل الشغل زيه. بلوك بيطبع من غير حكم هو بلوك
 * مايقيسش حاجة.
 */
private var offlineFails = 0

private fun pcheck(name: String, app: String, want: String) {
    val ok = app == want
    if (!ok) offlineFails++
    println("P|$name|app=$app|want=$want|" + if (ok) "PASS" else "FAIL")
}

/**
 * أوراكل مامتحملش ≠ خلاف بين الطرفين.
 *
 * لو الصفحة نفسها ماقرتش (fetch فشل، الصفحة فاضية، timeout)، كل فحص بيقارن معاها بيطلع
 * web=MISSING — وده بيتحسب «خلاف» وبيطلع عشرات الفحوص الحمرا على كود سليم. الفرق:
 * app=X|web=Y خلاف حقيقي، وweb=MISSING والأوراكل واقع يعني الفحص ماتقاش.
 */
private var oracleFailure: String? = null
private val oracleSkipped = mutableListOf<String>()

private fun check(name: String, app: String, web: String) {
    if (web == "MISSING" && oracleFailure != null) {
        oracleSkipped.add(name)
        println("CROSS|$name|app=$app|web=NOT_EVALUATED|SKIP")
        return
    }
    val ok = app == web
    if (!ok) crossFails++
    println("CROSS|$name|app=$app|web=$web|" + if (ok) "PASS" else "FAIL")
}

/**
 * مريض في المرآة قبل أي دفعة. `paymentRefusal` بترفض دفعة لمريض مش موجود، فالسيناريو اللي
 * بيسجّل دفعة على مريض مش محمّل بيقيس الرفض مش الكتابة — وده اللي كان بيخلّي خمس سيناريوهات
 * تطبع «queue = 0» وتبان كأن الدفعة ضاعت وهي مااتكتبتش أصلاً.
 */
private fun loadedRepoWithPatient(id: String = "p1"): FirestoreRepo {
    seed("patients/$id", "name" to "سارة", "phone" to "0100")
    val r = FirestoreRepo("uid-doctor", readOnly = false)
    FakeServer.mode = FakeServer.Mode.ONLINE
    r.loadAll { _, _ -> }
    return r
}

private fun seed(path: String, vararg fields: Pair<String, Any?>) {
    FakeServer.docs.getOrPut("$CLINIC/$path") { linkedMapOf() }.putAll(fields.toMap())
}

/** Every top-level document the fake cloud holds, shaped the way the web page's `db` holds it. */
private fun collectionsJson(pid: String): String {
    val byColl = linkedMapOf<String, MutableList<Any?>>()
    FakeServer.docs.forEach { (path, fields) ->
        val rel = path.removePrefix("$CLINIC/")
        if (rel.count { it == '/' } > 1) return@forEach    // subcollection, not a record
        if (!rel.contains('/')) return@forEach
        val coll = rel.substringBefore('/')
        val id = rel.substringAfter('/')
        val m = linkedMapOf<String, Any?>("id" to id)
        m.putAll(fields)
        byColl.getOrPut(coll) { mutableListOf() }.add(m)
    }
    val root = linkedMapOf<String, Any?>("pid" to pid, "collections" to byColl)
    return org.json.JSONObject(root).toString()
}

/** Run the web page's own code over the current cloud contents. */
private fun oracle(pid: String): Map<String, String> {
    val out = linkedMapOf<String, String>()
    val f = File.createTempFile("cross-", ".json")
    try {
        f.writeText(collectionsJson(pid))
        val pb = ProcessBuilder("node", "offline-harness/cross/web-oracle.js", f.absolutePath)
        pb.redirectErrorStream(true)
        val p = try { pb.start() } catch (e: Exception) {
            out["__error"] = "node not runnable here: ${e.message}"
            return out
        }
        val text = p.inputStream.bufferedReader(Charsets.UTF_8).readText()
        p.waitFor()
        text.lineSequence().forEach { line ->
            if (line.startsWith("WEB|")) {
                val parts = line.split("|")
                if (parts.size >= 3) out[parts[1]] = parts[2]
            } else if (line.isNotBlank()) {
                out["__noise"] = line
            }
        }
        out["__exit"] = p.exitValue().toString()
    } finally {
        f.delete()
    }
    val why = when {
        out["__error"] != null -> out["__error"]
        out["__exit"] != "0" -> "web-oracle exit=" + out["__exit"] +
            (out["__noise"]?.let { " — " + it.take(200) } ?: "")
        else -> null
    }
    if (why != null) {
        oracleFailure = why
        println("ORACLE|failed|$why")
    }
    return out
}

/** The web shows "5:30 م" with a non-breaking space; the app uses a plain one. Compare the words. */
private fun shown(s: String): String = s.replace('\u00A0', ' ').replace(Regex(" +"), " ").trim()

private fun pounds(piasters: Long): String = String.format(java.util.Locale.US, "%.2f", piasters / 100.0)

fun crossFrontEnd(): Int {
    crossFails = 0

    // بصمة الأوراكل في كل تشغيل. أي فحص بيقارن مع الصفحة لازم يقول أي نسخة من الصفحة
    // وأي نسخة من ملف الأوراكل — «MISSING» بتبقى معروفة المصدر بدل ما تبقى لغز، وده
    // اللي ضيّع صباح واحد على فحص تاني بيقارن بأوراكل محدش عرف يعرفه.
    run {
        val f = File("offline-harness/cross/web-oracle.js")
        if (!f.exists()) {
            println("ORACLE|missing|offline-harness/cross/web-oracle.js")
        } else {
            val bytes = f.readBytes()
            val sha = java.security.MessageDigest.getInstance("SHA-256").digest(bytes)
                .joinToString("") { "%02x".format(it) }
            val pin = Regex("const PIN_COMMIT = '([0-9a-f]+)'").find(f.readText())?.groupValues?.get(1) ?: "none"
            println("ORACLE|pin=$pin|sha256=$sha")
        }
    }

    // real/ is refreshed from core/ by CI for the files in its loop. Any core file the harness
    // compiles that the loop does not copy has to be proved to be today's code here — otherwise
    // the check runs against an older copy and reports PASS about code that is not in the app.
    // Ar.kt is the second such file: Fmt.relativeDay() calls into it, and a stale copy would
    // change every «متأخرة ٣ أيام» the checks read.
    fun copyState(name: String): String {
        val src = File("app/src/main/java/com/drbadr/myclinic/core/$name")
        val copy = File("offline-harness/real/$name")
        return when {
            !src.exists() || !copy.exists() -> "missing:$name"
            src.readText() == copy.readText() -> "same"
            else -> "stale:$name"
        }
    }
    val copies = listOf("Money.kt", "Ar.kt", "Identity.kt").map { copyState(it) }
    check("harness.money_is_todays_code",
        if (copies.all { it == "same" }) "same" else copies.first { it != "same" }, "same")
    val today = LocalDate.now()
    val zone = ZoneId.systemDefault()

    // ---------------------------------------------------------------- W1
    hdr("W1", "a booking the WEB PAGE created, read by the app")
    FakeServer.reset(); Outbox.clear()
    seed("bookings/bk-web", "patientId" to "p1", "patientName" to "سارة", "phone" to "0100",
        "date" to today.toString(), "time" to "17:30", "status" to "booked",
        "price" to 300.0, "serviceName" to "حشو", "discount" to 0.0, "notes" to "",
        "createdAt" to "2026-12-25T05:00:00.000Z", "by" to "د/ إسلام")
    var repo = FirestoreRepo("uid-doctor", readOnly = false)
    repo.loadAll { _, _ -> }
    var web = oracle("p1")
    println("web oracle exit=${web["__exit"]} ${web["__error"] ?: ""}")
    val bk = repo.bookings().first()
    check("booking.time.web_created", shown(Fmt.time(bk.at)), shown(web["booking.bk-web.shown"] ?: "MISSING"))

    // ---------------------------------------------------------------- W2
    hdr("W2", "a booking created in the app, then its time edited on the WEB PAGE")
    FakeServer.reset(); Outbox.clear()
    seed("bookings/bk-edit", "patientId" to "p1", "patientName" to "سارة",
        "date" to today.toString(), "time" to "18:45",
        "at" to today.atTime(16, 30).atZone(zone).toInstant().toString(),
        "status" to "booked", "price" to 300.0, "serviceName" to "حشو")
    repo = FirestoreRepo("uid-doctor", readOnly = false)
    repo.loadAll { _, _ -> }
    web = oracle("p1")
    val bk2 = repo.bookings().first()
    check("booking.time.edited_on_web", shown(Fmt.time(bk2.at)), shown(web["booking.bk-edit.shown"] ?: "MISSING"))

    // ---------------------------------------------------------------- W3
    hdr("W3", "a follow-up the WEB PAGE created, read by the app")
    FakeServer.reset(); Outbox.clear()
    seed("patients/p1", "name" to "سارة", "phone" to "0100", "address" to "", "notes" to "")
    seed("followups/fu-web", "patientId" to "p1", "date" to today.plusDays(2).toString(),
        "note" to "حشو", "everyDays" to 2, "done" to false, "cancelled" to false)
    repo = FirestoreRepo("uid-doctor", readOnly = false)
    repo.loadAll { _, _ -> }
    web = oracle("p1")
    check("followup.name.web_created", repo.followUps().first().patientName, web["followup.fu-web.name"] ?: "MISSING")

    // ---------------------------------------------------------------- W4
    hdr("W4", "a one-off follow-up created in the app, read by the WEB PAGE")
    FakeServer.reset(); Outbox.clear()
    seed("patients/p1", "name" to "سارة")
    repo = FirestoreRepo("uid-doctor", readOnly = false)
    repo.loadAll { _, _ -> }
    repo.addFollowUp(FollowUp("fu-app", "p1", "سارة", today.plusDays(3), everyDays = 0))
    web = oracle("p1")
    val written = FakeServer.docs["$CLINIC/followups/fu-app"]?.get("everyDays")?.toString() ?: "MISSING"
    check("followup.everyDays.one_off", written, web["followup.fu-app.everyDays"] ?: "MISSING")

    // ---------------------------------------------------------------- W5
    hdr("W5", "a booking deleted on the WEB PAGE, then marked «وصل» in the app")
    FakeServer.reset(); Outbox.clear()
    seed("bookings/bk-gone", "patientId" to "p1", "patientName" to "سارة",
        "date" to today.toString(), "time" to "16:00", "status" to "booked", "price" to 300.0)
    repo = FirestoreRepo("uid-doctor", readOnly = false)
    repo.loadAll { _, _ -> }
    FakeServer.docs.remove("$CLINIC/bookings/bk-gone")      // deleted on the web page
    repo.setBookingStatus("bk-gone", BookingStatus.ARRIVED)
    val ghost = FakeServer.docs["$CLINIC/bookings/bk-gone"]
    check("booking.deleted_on_web.stays_deleted", if (ghost == null) "absent" else "recreated:$ghost", "absent")

    // نفس الحالة في مسار الفلوس: زيارة اتمسحت على الصفحة، والدكتور يعدّل فلوسها هنا.
    // `write` = set(merge) كان بيعمل زيارة فيها سعر بس — من غير مريض ولا تاريخ — فالفلوس
    // تختفي من حساب المريض وتفضل مستند معلّق.
    seed("patients/p5b", "name" to "ريم")
    seed("visits/v-gone", "patientId" to "p5b", "price" to 200.0, "discount" to 0.0,
        "date" to today.toString(), "items" to listOf(mapOf("name" to "حشو", "price" to 200.0)))
    repo.loadAll { _, _ -> }
    FakeServer.docs.remove("$CLINIC/visits/v-gone")      // deleted on the web page
    repo.setVisitPrice("v-gone", 150.0, 0.0)
    val visitGhost = FakeServer.docs["$CLINIC/visits/v-gone"]
    check("visit.deleted_on_web.stays_deleted", if (visitGhost == null) "absent" else "recreated:$visitGhost", "absent")

    // ---------------------------------------------------------------- W6
    hdr("W6", "a visit the web wrote, its price edited by the app's «تعديل الفلوس»")
    FakeServer.reset(); Outbox.clear()
    seed("patients/p5", "name" to "ريم")
    seed("visits/v8", "patientId" to "p5", "price" to 200.0, "discount" to 100.0,
        "date" to today.toString(), "items" to listOf(mapOf("name" to "حشو", "price" to 300.0)))
    repo = FirestoreRepo("uid-doctor", readOnly = false)
    repo.loadAll { _, _ -> }
    repo.setVisitPrice("v8", 250.0, 100.0)
    web = oracle("p5")
    val m = Money(repo)
    check("visit.discount.after_money_edit", pounds(m.visitDiscount(repo.visitsOf("p5").first())),
        web["visit.v8.discount"] ?: "MISSING")

    // ---------------------------------------------------------------- W7
    hdr("W7", "a booking the web wrote with two services, its price changed in the app")
    FakeServer.reset(); Outbox.clear()
    seed("patients/p7", "name" to "أمل")
    seed("bookings/bk-two", "patientId" to "p7", "patientName" to "أمل",
        "date" to today.toString(), "time" to "16:00", "status" to "booked",
        "price" to 400.0, "discount" to 0.0, "serviceName" to "حشو + تنظيف",
        "items" to listOf(mapOf("name" to "حشو", "price" to 300.0), mapOf("name" to "تنظيف", "price" to 100.0)))
    repo = FirestoreRepo("uid-doctor", readOnly = false)
    repo.loadAll { _, _ -> }
    repo.updateBooking(repo.bookings().first().copy(price = 500.0))
    web = oracle("p7")
    val writtenPrice = (FakeServer.docs["$CLINIC/bookings/bk-two"]?.get("price") as? Number)?.toDouble() ?: 0.0
    check("booking.price_after_edit", pounds(Math.round(writtenPrice * 100)),
        web["booking.bk-two.price"] ?: "MISSING")

    // ---------------------------------------------------------------- W8
    hdr("W8", "how each side files a payment in the report's method buckets")
    FakeServer.reset(); Outbox.clear()
    seed("patients/p8", "name" to "سلمى")
    // «بطاقة» is a method only the app can record: the web page's list has eight methods and
    // no card. The app used to file it under BANK; the page's payMethodBucket has no rule for
    // it and returns `other:بطاقة`. The app now agrees (Money.methodBucket, CARD -> OTHER).
    seed("payments/pay-card", "patientId" to "p8", "amount" to 200.0, "method" to "بطاقة",
        "date" to today.toString())
    seed("payments/pay-cash", "patientId" to "p8", "amount" to 100.0, "method" to "كاش",
        "date" to today.toString())
    seed("payments/pay-vf", "patientId" to "p8", "amount" to 50.0, "method" to "فودافون كاش",
        "date" to today.toString())
    seed("payments/pay-insta", "patientId" to "p8", "amount" to 75.0, "method" to "إنستاباي",
        "date" to today.toString())
    seed("payments/pay-bank", "patientId" to "p8", "amount" to 125.0, "method" to "تحويل بنكي",
        "date" to today.toString())
    repo = FirestoreRepo("uid-doctor", readOnly = false)
    repo.loadAll { _, _ -> }
    web = oracle("p8")
    val money8 = Money(repo)
    // The two sides name the buckets differently (Arabic labels vs the page's internal keys),
    // so the comparison is the GROUP each payment lands in, not the word used for it.
    fun webKey(b: PayBucket, method: String): String = when (b) {
        PayBucket.CASH -> "cash"
        PayBucket.INSTAPAY -> "insta"
        PayBucket.WALLETS -> "wallet"
        PayBucket.BANK -> "bank"
        PayBucket.OTHER -> "other:" + method
    }
    fun appBucket(id: String): String {
        val method = repo.paymentsOf("p8").first { it.id == id }.method
        return webKey(money8.methodBucket(method), method.label)
    }
    // المفاتيح بأسماء الصفحة نفسها: cash · insta · wallet · bank. «فودافون كاش» مش خانة،
    // دي طريقة بتقع في wallet على الطرفين — والاسم القديم (report.bucket.vodafone) كان
    // سطر طريقة لابس اسم خانة، فمحدش عرف يقابله في حتة تانية.
    check("report.bucket.cash", appBucket("pay-cash"), web["payment.pay-cash.bucket"] ?: "MISSING")
    check("report.bucket.insta", appBucket("pay-insta"), web["payment.pay-insta.bucket"] ?: "MISSING")
    check("report.bucket.wallet", appBucket("pay-vf"), web["payment.pay-vf.bucket"] ?: "MISSING")
    check("report.bucket.bank", appBucket("pay-bank"), web["payment.pay-bank.bucket"] ?: "MISSING")
    // البطاقة مش خانة على الصفحة: `other:بطاقة`. الاسم بيقول ده.
    check("report.bucket.other_card", appBucket("pay-card"), web["payment.pay-card.bucket"] ?: "MISSING")

    // ---------------------------------------------------------------- W9
    hdr("W9", "the other four update paths: a record the web page deleted must not come back")
    // الأربعة دول مش من قايمة حد — لقيتهم وأنا بمشي على كل `write()` في المستودع.
    // كل واحد فيهم كان `set(merge)` على مستند ممكن يكون اتمسح على الصفحة، يعني بدل
    // «تعديل» كان بيكتب سجل ناقص: مريض باسم وتليفون بس، صنف مستلزمات من غير استور،
    // متابعة من غير مريض، وزيارة من غير سعر — كلهم مستندات الصفحة بتقراها وتعدّها.
    FakeServer.reset(); Outbox.clear()
    seed("patients/p9", "name" to "هدى", "phone" to "0111", "address" to "", "notes" to "")
    seed("supplies/s9", "name" to "قفازات", "qty" to 3, "minQty" to 1, "storeId" to "", "status" to "pending")
    seed("followups/f9", "patientId" to "p9", "date" to today.toString(), "note" to "",
        "everyDays" to 7, "done" to false, "cancelled" to false)
    seed("bookings/bk-clear", "patientId" to "p9", "patientName" to "هدى",
        "date" to today.toString(), "time" to "18:00", "status" to "done")
    seed("visits/v-clear", "patientId" to "p9", "price" to 200.0, "discount" to 0.0,
        "date" to today.toString(), "bookingId" to "bk-clear")
    repo = FirestoreRepo("uid-doctor", readOnly = false)
    repo.loadAll { _, _ -> }

    FakeServer.docs.remove("$CLINIC/patients/p9")        // deleted on the web page
    repo.updatePatient(repo.patient("p9")!!.copy(phone = "0100"))
    val pGhost = FakeServer.docs["$CLINIC/patients/p9"]
    check("patient.deleted_on_web.stays_deleted", if (pGhost == null) "absent" else "recreated:$pGhost", "absent")

    FakeServer.docs.remove("$CLINIC/supplies/s9")        // deleted on the web page
    repo.saveSupply(repo.supplies().first { it.id == "s9" }.copy(qty = 7))
    val sGhost = FakeServer.docs["$CLINIC/supplies/s9"]
    check("supply.deleted_on_web.stays_deleted", if (sGhost == null) "absent" else "recreated:$sGhost", "absent")

    FakeServer.docs.remove("$CLINIC/followups/f9")       // deleted on the web page
    repo.addFollowUp(repo.followUps().first { it.id == "f9" }.copy(note = "اتكلمنا في التليفون"))
    val fGhost = FakeServer.docs["$CLINIC/followups/f9"]
    check("followup.deleted_on_web.stays_deleted", if (fGhost == null) "absent" else "recreated:$fGhost", "absent")

    // مسح الحجز بيفكّ ربط الزيارة بيه (`bookingId` = "") — والزيارة ممكن تكون اتمسحت على
    // الصفحة، فالفك كان بيعمل زيارة من غير مريض ولا سعر ولا تاريخ.
    FakeServer.docs.remove("$CLINIC/visits/v-clear")     // deleted on the web page
    repo.deleteBooking("bk-clear")
    val vcGhost = FakeServer.docs["$CLINIC/visits/v-clear"]
    check("visit.booking_cleared_on_deleted_visit", if (vcGhost == null) "absent" else "recreated:$vcGhost", "absent")

    // ---------------------------------------------------------------- W10
    hdr("W10", "the three offline paths he named: does the write reach the cloud at all")
    // crossFrontEnd() بيتنادى من main بعد Outbox.init، فالطابور شغال — بس ctx وat محليين
    // هناك ومش موجودين هنا.
    val ctx = Context()
    val at = Instant.parse("2026-12-25T13:05:00Z")
    // كل واحدة بتقيس النهاية في السحابة بعد ما الشبكة ترجع — الحالة اللي الدكتور بيشوفها —
    // ومش شكل الشاشة وقت الغلط. وكلها بتحمّل المرآة الأول، لأن من غيرها البوابة بترفض
    // الكتابة والسيناريو بيقيس الرفض بدل الفشل.

    // (1) دفعة اتسجلت والشبكة واقعة، وبعدين الشبكة رجعت.
    FakeServer.reset(); Outbox.clear()
    val rp = loadedRepoWithPatient("p-pay")
    FakeServer.mode = FakeServer.Mode.ERROR
    rp.addPayment(Payment("pay-off", "p-pay", 150.0, PayMethod.CASH, at, "د/ إسلام"))
    val payQueue = Outbox.size()
    FakeServer.mode = FakeServer.Mode.ONLINE
    runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }
    val payDoc = FakeServer.docs["$CLINIC/payments/pay-off"]
    check("payment.offline.reaches_the_cloud",
        "queued=$payQueue|" + (if (payDoc == null) "missing" else
            "${payDoc["patientId"]}|${(payDoc["amount"] as? Number)?.toInt()}|${payDoc["method"]}|${payDoc["date"]}"),
        "queued=1|p-pay|150|كاش|2026-12-25")

    // (2) مسح مريض والشبكة واقعة، وبعدين الشبكة رجعت. «آمن» = الملف اتمسح فعلاً من السحابة
    // **هو وفلوسه**، أو المريض لسه على الشاشة (يعني الدكتور شايف إن المسح ماحصلش). «ضايع» =
    // الشاشة فاضية والسحابة لسه فيها حاجة من الملف: الدكتور شاف «اتمسح» وهو راجع، والفلوس
    // بتفضل في التقارير. وطابور فيه مستند واحد بس مش «آمن» — ده مسح نصّي، والدفعات بتفضل
    // يتيمة في السحابة.
    FakeServer.reset(); Outbox.clear()
    FakeServer.docs["$CLINIC/patients/p-del"] = linkedMapOf("name" to "هدى", "phone" to "0100")
    FakeServer.docs["$CLINIC/payments/pay-del"] = linkedMapOf("patientId" to "p-del", "amount" to 300.0, "date" to today.toString())
    val rd = FirestoreRepo("uid-doctor", readOnly = false)
    rd.loadAll { _, _ -> }
    FakeServer.mode = FakeServer.Mode.ERROR
    rd.deletePatient("p-del")
    val delQueue = Outbox.size()
    val delScreen = rd.patients().map { it.id }
    FakeServer.mode = FakeServer.Mode.ONLINE
    runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }
    val delCloudPatient = FakeServer.docs.containsKey("$CLINIC/patients/p-del")
    val delCloudPay = FakeServer.docs.containsKey("$CLINIC/payments/pay-del")
    val delState = when {
        !delCloudPatient && !delCloudPay -> "safe"
        delScreen.contains("p-del") -> "safe"
        else -> "lost:queue=$delQueue screen=${delScreen.size} cloudPatient=$delCloudPatient cloudPayment=$delCloudPay"
    }
    check("patient.delete_offline.is_queued_or_kept", delState, "safe")

    // (4) الطابور نفسه: التلات طرق اللي كان بيضيّع بيها الحقيقة.
    // (أ) تعديلين ورا بعض والشبكة واقعة: اللي بيوصل هو التعديل التاني، والبند يخرج من الطابور.
    FakeServer.reset(); Outbox.clear()
    FakeServer.mode = FakeServer.Mode.ERROR
    FakeServer.docs["$CLINIC/visits/v-a"] = linkedMapOf("price" to 100.0, "discount" to 0.0)
    Outbox.enqueue("visits", "v-a", mapOf("price" to 200.0), "uid-doctor", patch = true)
    // التعديل التاني بيبعت **حقل مختلف**: لو بعت نفس الحقل، الحقل القديم يتغطى في
    // الاختبار نفسه ومش بنقدر نفرّق بين «الدمج صح» و«الاستبدال غلط». هنا السعر لازم
    // يفضل 200 من التعديل الأول، والخصم 10 من التاني — أي استبدال بيطلّع السعر 100
    // (سعر المستند الأصلي) أو يمسح الخصم.
    Outbox.enqueue("visits", "v-a", mapOf("discount" to 10.0), "uid-doctor", patch = true)
    FakeServer.mode = FakeServer.Mode.ONLINE
    runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }
    val va = FakeServer.docs["$CLINIC/visits/v-a"]
    check("outbox.patch_twice_offline.keeps_the_second_edit",
        "price=${(va?.get("price") as? Number)?.toInt()}|discount=${(va?.get("discount") as? Number)?.toInt()}|queue=${Outbox.size()}",
        "price=200|discount=10|queue=0")

    // (ب) تعديل في الطابور والسجل اتمسح على جهاز تاني: ممنوع يرجع شبح.
    FakeServer.reset(); Outbox.clear()
    Outbox.enqueue("visits", "v-b", mapOf("price" to 300.0), "uid-doctor", patch = true)
    runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }
    check("outbox.patch_on_deleted_record.stays_deleted",
        if (FakeServer.docs.containsKey("$CLINIC/visits/v-b")) "ghost" else "gone", "gone")

    // (ج) مسح في الطابور وبعده كتابة على نفس المستند: الكتابة ممنوع تضيع.
    FakeServer.reset(); Outbox.clear()
    Outbox.enqueueDelete("visits", "v-c", "uid-doctor")
    Outbox.enqueue("visits", "v-c", mapOf("price" to 400.0), "uid-doctor", patch = true)
    runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }
    val vc = FakeServer.docs["$CLINIC/visits/v-c"]
    check("outbox.write_after_queued_delete.is_not_lost",
        if (vc == null) "lost:deleted" else "price=${(vc["price"] as? Number)?.toInt()}", "price=400")

    // (د) دفعة في الطابور والشبكة واقعة، والدكتور خرج من حسابه: ممنوع تضيع.
    FakeServer.reset(); Outbox.clear()
    val rs = loadedRepoWithPatient("p-out")
    FakeServer.mode = FakeServer.Mode.ERROR
    rs.addPayment(Payment("pay-out", "p-out", 150.0, PayMethod.CASH, at, "د/ إسلام"))
    val beforeSignOut = Outbox.size()
    Outbox.parkForSignOut()          // اللي بيتنادى من الخروج ومن «امسح البيانات»
    val afterSignOut = Outbox.size()
    FakeServer.mode = FakeServer.Mode.ONLINE
    runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }
    // اللي فضل في الطابور بيتطبع بالاسم: «queue=1» لوحدها مش بتقول أي بند.
    println("DEBUG leftover=" + Outbox.all().map { it.optString("collection") + "/" + it.optString("id") })
    // الحجم بيتقري هنا، مش جوّه check: البنود اللي بعده (و/ز) بتحط بندها في الطابور،
    // فالقراءة وقت الفحص كانت بتقرا بند حد تاني وتطبع queue=1 على شغل سليم.
    val outQueueAfter = Outbox.size()
    val outDoc = FakeServer.docs["$CLINIC/payments/pay-out"]
    // (و) تصنيف التومبستون: المسح اللي في الطابور ممنوع يتحسب كتابة، وإلا السجل
    // الممسوح يرجع في الليستة قبل ما العامل يمشي.
    FakeServer.reset(); Outbox.clear()
    Outbox.enqueueDelete("payments", "p-tomb", "uid-doctor")
    val tombDel = Outbox.pendingDeletes("payments").contains("p-tomb")
    val tombAsWrite = Outbox.pendingIds("payments").contains("p-tomb")
    check("outbox.new_tombstone_is_a_delete_not_a_write",
        "deletes=$tombDel|ids=$tombAsWrite", "deletes=true|ids=false")

    // (ز) نفس الفحص للشكل القديم (العَلم جوّه fields): جهاز قافل من قبل التغيير.
    FakeServer.reset(); Outbox.clear()
    Outbox.enqueue("payments", "p-old", mapOf("__delete" to true), "uid-doctor")
    val oldDel = Outbox.pendingDeletes("payments").contains("p-old")
    val oldAsWrite = Outbox.pendingIds("payments").contains("p-old")
    check("outbox.legacy_nested_tombstone_still_a_delete",
        "deletes=$oldDel|ids=$oldAsWrite", "deletes=true|ids=false")

    check("outbox.payment_survives_sign_out.replays_after_it",
        "before=$beforeSignOut|after=$afterSignOut|" + (if (outDoc == null) "missing" else
            "${outDoc["patientId"]}|${(outDoc["amount"] as? Number)?.toInt()}|queue=$outQueueAfter"),
        "before=1|after=1|p-out|150|queue=0")

    // (3) حجز اتعمل والشبكة واقعة، واتعلّم «حاضر»، وبعدين الشبكة رجعت.
    FakeServer.reset(); Outbox.clear()
    val rb = loadedRepoWithPatient("p-bk")
    FakeServer.mode = FakeServer.Mode.ERROR
    rb.addBooking(Booking("bk-off", "p-bk", "سارة", today, at, price = 300.0, serviceName = "حشو"))
    rb.setBookingStatus("bk-off", BookingStatus.ARRIVED, "")
    FakeServer.mode = FakeServer.Mode.ONLINE
    runBlocking { OutboxWorker(ctx, WorkerParameters()).doWork() }
    val bkDoc = FakeServer.docs["$CLINIC/bookings/bk-off"]
    check("booking.offline_arrived.replays_whole",
        if (bkDoc == null) "missing" else
            "${bkDoc["patientName"]}|${bkDoc["patientId"]}|${(bkDoc["price"] as? Number)?.toInt()}|${bkDoc["status"]}|timeBlank=${(bkDoc["time"] as? String).isNullOrBlank()}",
        "سارة|p-bk|300|arrived|timeBlank=false")

    // ---------------------------------------------------------------- W12
    hdr("W12", "الهوية: مفيش قراية للعيادة قبل ما تبقى Ready")
    // اللي بيحمي العيادة هو قرار الهوية نفسه: Identity.resolve (القرار) وIdentityReader.load
    // (القراءة من مستندين) وMembershipGate.active (بوابة الشغل اللي بيشتغل والتطبيق مقفول).
    fun stateName(s: IdentityState): String = when (s) {
        is IdentityState.Ready -> "ready:" + (if (s.role == Role.ADMIN) "admin" else "assistant")
        is IdentityState.Inactive -> "inactive"
        is IdentityState.Failed -> "failed"
        IdentityState.SignedOut -> "signedout"
        IdentityState.Unknown -> "unknown"
    }
    val owner = ClinicDoc(ownerUid = "uid-doctor", name = "عيادة")
    val otherClinic = ClinicDoc(ownerUid = "uid-other", name = "عيادة")
    fun member(uid: String, active: Boolean, role: Role?) =
        Membership(uid = uid, email = "x@y", role = role, active = active, perms = emptyMap())

    check("identity.owner_without_membership_doc.is_admin",
        stateName(Identity.resolve(owner, null, "uid-doctor")), "ready:admin")
    check("identity.stranger_without_membership_doc.is_refused",
        stateName(Identity.resolve(otherClinic, null, "uid-doctor")), "failed")
    check("identity.deactivated_assistant.is_not_ready",
        stateName(Identity.resolve(owner, member("uid-a", false, Role.ASSISTANT), "uid-a")), "inactive")
    check("identity.unknown_role.is_refused",
        stateName(Identity.resolve(owner, member("uid-a", true, null), "uid-a")), "failed")
    check("identity.owner_with_inactive_membership.stays_admin",
        stateName(Identity.resolve(owner, member("uid-doctor", false, Role.ASSISTANT), "uid-doctor")), "ready:admin")
    check("identity.active_assistant.is_ready",
        stateName(Identity.resolve(owner, member("uid-a", true, Role.ASSISTANT), "uid-a")), "ready:assistant")

    FakeServer.reset(); Outbox.clear()
    FakeServer.docs["$CLINIC"] = linkedMapOf("ownerUid" to "uid-doctor", "name" to "عيادة")
    fun readerState(uid: String): String = stateName(runBlocking { IdentityReader.load(uid, "x@y") })
    check("identity.reader.owner_without_membership_doc", readerState("uid-doctor"), "ready:admin")
    check("identity.reader.stranger_without_membership_doc", readerState("uid-stranger"), "failed")
    FakeServer.docs["$CLINIC/users/uid-a"] = linkedMapOf(
        "uid" to "uid-a", "email" to "a@y", "role" to "assistant", "active" to false)
    check("identity.reader.deactivated_assistant", readerState("uid-a"), "inactive")
    FakeServer.docs["$CLINIC/users/uid-a"]?.put("active", true)
    check("identity.reader.active_assistant", readerState("uid-a"), "ready:assistant")

    fun gate(uid: String): String = if (runBlocking { MembershipGate.active(uid) }) "active" else "blocked"
    check("identity.membership_gate.active_assistant", gate("uid-a"), "active")
    FakeServer.docs["$CLINIC/users/uid-a"]?.put("active", false)
    check("identity.membership_gate.deactivated_assistant", gate("uid-a"), "blocked")
    FakeServer.docs["$CLINIC/users/uid-admin"] = linkedMapOf("uid" to "uid-admin", "role" to "admin", "active" to false)
    check("identity.membership_gate.admin_without_active", gate("uid-admin"), "active")
    check("identity.membership_gate.no_membership_doc", gate("uid-nobody"), "blocked")
    FakeServer.mode = FakeServer.Mode.ERROR
    check("identity.membership_gate.read_error_is_blocked", gate("uid-a"), "blocked")
    FakeServer.mode = FakeServer.Mode.ONLINE

    val fiveStates = listOf<IdentityState>(
        IdentityState.Unknown, IdentityState.SignedOut, IdentityState.Inactive("x"),
        IdentityState.Failed("x"), IdentityState.Ready("uid-doctor", "", Role.ADMIN, emptyMap())
    ).joinToString(",") { if (shouldStartSession(it)) "read" else "no" }
    check("identity.gate.five_states", fiveStates, "no,no,no,no,read")

    // الدالة الصح من غير نداء مابتغطيش حاجة: `mayLoadClinic` كانت صح ومالهاش ولا نداء،
    // فالتطبيق ماكانش مقفول فعلاً. السطر ده بيقرا الربط نفسه — ومش هينفع يبقى أخضر
    // لو حد رجّع الشرط القديم جوّه App.kt.
    val appSrc = File("app/src/main/java/com/drbadr/myclinic/ui/App.kt")
        .let { if (it.exists()) it.readText() else "" }
    val wiring = listOf(
        "calls=" + Regex("shouldStartSession\\(").findAll(appSrc).count(),
        "import=" + if (appSrc.contains("import com.drbadr.myclinic.core.shouldStartSession")) 1 else 0,
        "inline=" + Regex("id is IdentityState\\.Ready").findAll(appSrc).count(),
        "cast=" + Regex("as\\? IdentityState\\.Ready \\?: return").findAll(appSrc).count()
    ).joinToString(",")
    // **العدد ٥ بقى حد أدنى، مش رقم ثابت:** تصليح المستمع (١/١) زوّد نداء
    // `shouldStartSession` في `App.kt` (بداية الجلسة عند تسجيل الدخول). اللي الفحص
    // بيحميه — إن البوابة متنادية من مكانها، ومفيش نسخة مكتوبة جوّه الملف — لسه
    // متحقق: `calls` لازم تفضل ≥ ٥، والاستيراد موجود، والـinline والـcast صفر.
    val callsN = Regex("calls=(\\d+)").find(wiring)?.groupValues?.get(1)?.toIntOrNull() ?: 0
    val wiringOk = callsN >= 5 &&
        wiring.contains("import=1") && wiring.contains("inline=0") && wiring.contains("cast=0")
    println("identity.gate.app_wiring.detail|" + wiring)
    check("identity.gate.app_wiring", wiringOk.toString(), "true")

    // ---------------------------------------------------------------- W14
    hdr("W14", "تعديل دفعة في مكانها: المبلغ والطريقة بس، والباقي مايتحركش")
    // الصفحة بتعدّل الدفعة على نفس المستند (patchRec('payments',{amount,method})).
    // التطبيق كان مابيعرفش يعدّل خالص، فالطريق الوحيد كان مسح وإعادة تسجيل، وده بيدّي
    // الدفعة id جديد وdate بتاع النهارده ويفكّ visitId — فلوس بتتنقل من يوم ليوم.
    FakeServer.reset(); Outbox.clear()
    seed("patients/p1", "name" to "سارة", "phone" to "0100", "address" to "", "notes" to "")
    seed("payments/pay-1", "patientId" to "p1", "amount" to 300.0, "method" to "كاش",
        "date" to "2026-12-20", "createdAt" to "2026-12-20T09:15:00Z",
        "visitId" to "v-77", "by" to "د/ إسلام")
    repo = FirestoreRepo("uid-doctor", readOnly = false)
    repo.loadAll { _, _ -> }
    val payBefore = FakeServer.docs["$CLINIC/payments/pay-1"]!!.toMap()
    repo.editPayment("pay-1", 350.0, PayMethod.CARD)
    val payAfter = FakeServer.docs["$CLINIC/payments/pay-1"]!!
    check("payment.edit.money", "${payAfter["amount"]}|${payAfter["method"]}", "350.0|بطاقة")
    // اللي مش فلوس مابيتحركش: اليوم، وقت التسجيل، الزيارة، ومين سجّلها.
    val moved = listOf("date", "createdAt", "visitId", "by").filter { payBefore[it] != payAfter[it] }
    check("payment.edit.other_fields_untouched",
        if (moved.isEmpty()) "same" else moved.joinToString(","), "same")
    // أثر التعديل: مين عدّل — الرقم مابيتغيّرش في سرّه.
    check("payment.edit.marker",
        "${if (payAfter["editedAt"] != null) "yes" else "no"}|${payAfter["editedBy"]}", "yes|uid-doctor")
    // تعديل على مستند موجود، مش مسح وخلق.
    val payUpd = FakeServer.log.count { it.startsWith("UPD ") && it.contains("payments/pay-1") }
    val payDel = FakeServer.log.count { it.startsWith("DEL ") && it.contains("payments/pay-1") }
    val paySet = FakeServer.log.count { it.startsWith("SET ") && it.contains("payments/pay-1") }
    check("payment.edit.is_an_update", "upd=$payUpd,del=$payDel,set=$paySet", "upd=1,del=0,set=0")
    // مبلغ صفر أو سالب مابيتكتبش، والمستند بيفضل زي ما هو.
    val beforeRefuse = FakeServer.docs["$CLINIC/payments/pay-1"]!!.toMap()
    repo.editPayment("pay-1", 0.0, PayMethod.CASH)
    check("payment.edit.refuses_zero",
        if (FakeServer.docs["$CLINIC/payments/pay-1"] == beforeRefuse) "unchanged" else "changed", "unchanged")

    // ---- نفس الحكاية للخصم: المبلغ بس، والسطر بيفضل مكانه.
    FakeServer.reset(); Outbox.clear()
    seed("patients/p1", "name" to "سارة", "phone" to "0100", "address" to "", "notes" to "")
    seed("discounts/d-1", "patientId" to "p1", "amount" to 100.0, "date" to "2026-12-18",
        "note" to "خصم أخوة", "createdAt" to "2026-12-18T10:00:00Z")
    repo = FirestoreRepo("uid-doctor", readOnly = false)
    repo.loadAll { _, _ -> }
    val discBefore = FakeServer.docs["$CLINIC/discounts/d-1"]!!.toMap()
    repo.editDiscount("d-1", 150.0)
    val discAfter = FakeServer.docs["$CLINIC/discounts/d-1"]!!
    // الرقم اللي الشاشة بتقراه من المستودع، مش المستند بس
    val shownDisc = String.format(java.util.Locale.US, "%.2f", repo.discountsOf("p1").first().amount)
    check("discount.edit.amount", "${discAfter["amount"]}|$shownDisc", "150.0|150.00")
    val discMoved = listOf("date", "note", "createdAt").filter { discBefore[it] != discAfter[it] }
    check("discount.edit.other_fields_untouched",
        if (discMoved.isEmpty()) "same" else discMoved.joinToString(","), "same")
    check("discount.edit.marker",
        "${if (discAfter["editedAt"] != null) "yes" else "no"}|${discAfter["editedBy"]}", "yes|uid-doctor")
    val discUpd = FakeServer.log.count { it.startsWith("UPD ") && it.contains("discounts/d-1") }
    val discDel = FakeServer.log.count { it.startsWith("DEL ") && it.contains("discounts/d-1") }
    val discSet = FakeServer.log.count { it.startsWith("SET ") && it.contains("discounts/d-1") }
    check("discount.edit.is_an_update", "upd=$discUpd,del=$discDel,set=$discSet", "upd=1,del=0,set=0")
    val discRefuse = FakeServer.docs["$CLINIC/discounts/d-1"]!!.toMap()
    repo.editDiscount("d-1", -5.0)
    check("discount.edit.refuses_negative",
        if (FakeServer.docs["$CLINIC/discounts/d-1"] == discRefuse) "unchanged" else "changed", "unchanged")

    // ---------------------------------------------------------------- W13
    hdr("W13", "الشغل والتطبيق مقفول: جلسة مش مفعّلة مابتقراش، وحساب موقوف مابيرفعش")
    // السؤال مش «الرفع فشل» — السؤال «مفيش رفع خالص». عشان كده البدايل بتعدّ:
    // DriveAuth لو اتعمل، BackupPayload لو اتبنى، DriveBackup لو اترفع. صفر في التلاتة
    // معناه إن الكود مامشاش من البوابة أصلاً.
    val wctx = Context()
    Outbox.init(wctx)
    FakeServer.reset(); Outbox.clear()
    FakeServer.docs["$CLINIC"] = linkedMapOf("ownerUid" to "uid-doctor")
    FakeServer.docs["$CLINIC/users/uid-active"] = linkedMapOf("uid" to "uid-active", "role" to "assistant", "active" to true)
    FakeServer.docs["$CLINIC/users/uid-dead"] = linkedMapOf("uid" to "uid-dead", "role" to "assistant", "active" to false)
    // الباكب بقى للدكتور بس (MembershipGate.isAdmin): المساعد المفعّل مابيرفعش،
    // عشان تليفون مساعد مايرفعش العيادة على درايف بتاعه.
    FakeServer.docs["$CLINIC/users/uid-admin"] = linkedMapOf("uid" to "uid-admin", "role" to "admin", "active" to true)
    FakeServer.docs["$CLINIC/bookings/bk-w"] = linkedMapOf("patientId" to "p1", "updatedAt" to "2026-12-25T00:00:00Z")

    fun clinicReads(): Int = FakeServer.log.count { l ->
        val path = l.substringAfter(' ')
        path.startsWith("$CLINIC/") && !path.startsWith("$CLINIC/users")
    }
    fun marksFor(uid: String) {
        for (c in SyncWorker.COLLECTIONS) SyncWorker.setLastSync(wctx, uid, c, "2026-01-01T00:00:00Z")
    }

    AuthGate.currentState = CloudAuth.SignedOut
    marksFor("uid-active")
    FakeServer.log.clear()
    val swOut = runBlocking { SyncWorker(wctx, WorkerParameters()).doWork() }
    check("syncworker.signedout.no_read",
        "reads=${clinicReads()}|retry=${swOut.wantsRetry}", "reads=0|retry=true")

    AuthGate.currentState = CloudAuth.SignedIn("uid-dead", "d@y")
    marksFor("uid-dead")
    FakeServer.log.clear()
    val swDead = runBlocking { SyncWorker(wctx, WorkerParameters()).doWork() }
    check("syncworker.deactivated_member.no_read",
        "reads=${clinicReads()}|retry=${swDead.wantsRetry}", "reads=0|retry=false")

    AuthGate.currentState = CloudAuth.SignedIn("uid-active", "a@y")
    marksFor("uid-active")
    FakeServer.log.clear()
    val swActive = runBlocking { SyncWorker(wctx, WorkerParameters()).doWork() }
    check("syncworker.active_member.reads",
        "some=${clinicReads() > 0}|retry=${swActive.wantsRetry}", "some=true|retry=false")

    val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    auth.currentUser = com.google.firebase.auth.FirebaseUser("uid-dead")
    Probe.reset()
    FakeServer.log.clear()
    val bwDead = runBlocking { BackupWorker(wctx, WorkerParameters()).doWork() }
    check("backupworker.deactivated.no_upload",
        "auth=${Probe.authConstructed}|payload=${Probe.payloads}|uploads=${Probe.uploads}|reads=${clinicReads()}|retry=${bwDead.wantsRetry}",
        "auth=0|payload=0|uploads=0|reads=0|retry=false")

    auth.currentUser = null
    Probe.reset()
    FakeServer.log.clear()
    val bwOut = runBlocking { BackupWorker(wctx, WorkerParameters()).doWork() }
    check("backupworker.signedout.no_upload",
        "auth=${Probe.authConstructed}|uploads=${Probe.uploads}|reads=${clinicReads()}|retry=${bwOut.wantsRetry}",
        "auth=0|uploads=0|reads=0|retry=true")

    // المساعد المفعّل: عضو، بس مش المدير — مفيش نسخة احتياطية على تليفونه.
    auth.currentUser = com.google.firebase.auth.FirebaseUser("uid-active")
    Probe.reset()
    FakeServer.log.clear()
    val bwAssist = runBlocking { BackupWorker(wctx, WorkerParameters()).doWork() }
    check("backupworker.assistant.no_upload",
        "auth=${Probe.authConstructed}|payload=${Probe.payloads}|uploads=${Probe.uploads}|reads=${clinicReads()}|retry=${bwAssist.wantsRetry}",
        "auth=0|payload=0|uploads=0|reads=0|retry=false")

    auth.currentUser = com.google.firebase.auth.FirebaseUser("uid-admin")
    Probe.reset()
    FakeServer.log.clear()
    val bwActive = runBlocking { BackupWorker(wctx, WorkerParameters()).doWork() }
    check("backupworker.admin.uploads",
        "auth=${Probe.authConstructed}|payload=${Probe.payloads}|uploads=${Probe.uploads}|reads=${clinicReads() > 0}",
        "auth=1|payload=1|uploads=1|reads=true")
    auth.currentUser = com.google.firebase.auth.FirebaseUser("uid-doctor")

    // ---------------------------------------------------------------- W15
    hdr("W15", "تذكيرات اليوم: حساب موقوف مابيقراش بيانات ولا بيبعت إشعار")
    // نفس السؤال بتاع المزامنة والباكب: مش «الإشعار فشل» — «مفيش قراية ومفيش إشعار
    // خالص». العدّادات: قراءات العيادة من السيرفر، و`NotificationCenter.sent`.
    AuthGate.currentState = CloudAuth.SignedOut
    NotificationCenter.reset(); ReminderLog.reset()
    FakeServer.log.clear()
    val rwOut = runBlocking { ReminderWorker(wctx, WorkerParameters()).doWork() }
    check("reminderworker.signedout.no_read",
        "reads=${clinicReads()}|sent=${NotificationCenter.sent.size}|retry=${rwOut.wantsRetry}",
        "reads=0|sent=0|retry=true")

    AuthGate.currentState = CloudAuth.SignedIn("uid-dead", "d@y")
    NotificationCenter.reset(); ReminderLog.reset()
    FakeServer.log.clear()
    val rwDead = runBlocking { ReminderWorker(wctx, WorkerParameters()).doWork() }
    check("reminderworker.deactivated_member.no_read",
        "reads=${clinicReads()}|sent=${NotificationCenter.sent.size}|retry=${rwDead.wantsRetry}",
        "reads=0|sent=0|retry=true")

    AuthGate.currentState = CloudAuth.SignedIn("uid-active", "a@y")
    NotificationCenter.reset(); ReminderLog.reset()
    FakeServer.log.clear()
    val rwActive = runBlocking { ReminderWorker(wctx, WorkerParameters()).doWork() }
    // الإشعار نفسه مش بيتأكد هنا: `Reminders` بيطلّع تذكير في ساعات معيّنة بس،
    // والساعة دي مش تحت إيد الفحص. اللي بيتأكد: القراية بتحصل والجولة بتنجح.
    check("reminderworker.active_member.reads",
        "reads=${clinicReads() > 0}|retry=${rwActive.wantsRetry}", "reads=true|retry=false")

    // ---- المستمع اللحظي: نفس البوابة، ونفس السؤال — «اتفتح مستمع ولا لأ».
    fun waitFor(ms: Long, cond: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + ms
        while (System.currentTimeMillis() < end) {
            if (cond()) return true
            Thread.sleep(10)
        }
        return cond()
    }
    EventFeed.stop()
    FakeServer.listeners.clear(); FakeServer.log.clear()
    EventFeed.start(wctx, "")
    check("eventfeed.no_uid.no_listener",
        "listeners=${FakeServer.listeners.size}|reads=${clinicReads()}", "listeners=0|reads=0")

    AuthGate.currentState = CloudAuth.SignedIn("uid-dead", "d@y")
    EventFeed.stop()
    FakeServer.listeners.clear(); FakeServer.log.clear()
    EventFeed.start(wctx, "uid-dead")
    val gateRead = waitFor(2000) { FakeServer.log.any { it.contains("users/uid-dead") } }
    Thread.sleep(200)
    check("eventfeed.deactivated.no_listener",
        "gate=$gateRead|listeners=${FakeServer.listeners.size}|reads=${clinicReads()}",
        "gate=true|listeners=0|reads=0")

    AuthGate.currentState = CloudAuth.SignedIn("uid-active", "a@y")
    EventFeed.stop()
    FakeServer.listeners.clear(); FakeServer.log.clear()
    EventFeed.start(wctx, "uid-active")
    val attached = waitFor(2000) { FakeServer.listeners.size >= 2 }
    // `uid-active` مساعد من غير «الحسابات» ⇒ `EventFeed` مابيتعلّقش على `payments` ولا
    // `discounts` خالص (`739084b`: المستمع بيسحب المستندات نفسها، مش بيعرض رقم — فإخفاء
    // الرقم في الشاشة ماكانش بيمنع إن الدفعات تبقى على تليفون المساعد). التوقع القديم هنا
    // كان ٨ تسجيلات (٤ مجموعات × حدث+تغيير) وكتب قبل `739084b`، فبقى بيقيس سلوك اتشال.
    // **بقت app-only عن قصد.** الصفحة هي العميل المالي، فبتفضل مشتركة على `bookings`
    // (`firebase-sync.js:157`)، والتطبيق على تليفون المساعد بقى بيسمع على `bookingBrief`
    // — النسخة اللي بلا `price` و`items[].price`. الاتنين صح، وكل واحد على مجموعة
    // مختلفة، فمقارنتهم ببعض بقيت بتقول «فشل» على سلوك مقصود.
    pcheck("eventfeed.active.attaches",
        "attached=$attached|paths=" + FakeServer.listeners.map { it.path.substringAfterLast('/') }.sorted().joinToString(","),
        // و`visits` كمان مابيتعلّقش: الحجز بيوصله السعر، والزيارة سعرها الفلوس.
        // التوقع القديم كان مكتوب قبل ما `visits` تدخل قايمة التخطي، فبقى بيقيس
        // سلوك اتشال — والصفحة الحية مابتفتحش `visits` لحساب من غير «الحسابات»
        // (`firebase-sync.js:157` بتفلتر `activeColls`، و192 هي الاشتراك الوحيد).
        "attached=true|paths=bookingBrief,bookingBrief")
    EventFeed.stop()

    // ونفس السؤال للمدير: لازم يشوف المجموعات الأربعة كلها. من غير الفحص ده، «مستمع
    // المساعد اتقصّ» و«المستمع اتقصّ للكل» كانوا هيبقوا نفس اللون الأخضر.
    AuthGate.currentState = CloudAuth.SignedIn("uid-admin", "d@y")
    FakeServer.listeners.clear(); FakeServer.log.clear()
    EventFeed.start(wctx, "uid-admin")
    val attachedAdmin = waitFor(2000) { FakeServer.listeners.size >= 8 }
    check("eventfeed.admin.attaches_money",
        "attached=$attachedAdmin|paths=" + FakeServer.listeners.map { it.path.substringAfterLast('/') }.sorted().joinToString(","),
        "attached=true|paths=bookings,bookings,discounts,discounts,payments,payments,visits,visits")
    EventFeed.stop()

    // ---------------------------------------------------------------- X
    hdr("X", "one patient's balance after a whole sequence: booking, visit, payment, discount, follow-up, follow-up removed")
    FakeServer.reset(); Outbox.clear()
    val pid = "p-seq"
    seed("patients/$pid", "name" to "منى", "phone" to "0100", "address" to "", "notes" to "")
    repo = FirestoreRepo("uid-doctor", readOnly = false)
    repo.loadAll { _, _ -> }
    repo.addBooking(Booking("bk-seq", pid, "منى", today,
        today.atTime(17, 30).atZone(zone).toInstant(), price = 300.0, serviceName = "حشو"))
    // the doctor checks the booking out: a visit + a payment for the whole price
    repo.addVisit(Visit("v-seq", pid, today.atTime(17, 40).atZone(zone).toInstant(),
        services = listOf(VisitLine("s1", "حشو", 300.0)), discount = 0.0, priceOverride = 300.0,
        bookingId = "bk-seq"))
    repo.addPayment(Payment("pay-seq", pid, 300.0, PayMethod.CASH,
        today.atTime(17, 40).atZone(zone).toInstant(), "د/ إسلام", note = "حساب الحجز", visitId = "v-seq"))
    web = oracle(pid)
    check("sequence.1.after_payment.balance", pounds(Money(repo).balance(pid)), web["balance"] ?: "MISSING")

    repo.addDiscount(Discount("d-seq", pid, 50.0, date = today.toString(), note = "خصم"))
    web = oracle(pid)
    check("sequence.2.after_discount.balance", pounds(Money(repo).balance(pid)), web["balance"] ?: "MISSING")

    repo.addFollowUp(FollowUp("fu-seq", pid, "منى", today.plusDays(7), everyDays = 7))
    web = oracle(pid)
    check("sequence.3.followup_open.balance", pounds(Money(repo).balance(pid)), web["balance"] ?: "MISSING")
    check("sequence.3.followup_open.debt", pounds(Money(repo).debt(pid, today)), web["debtOf"] ?: "MISSING")

    // the follow-up finishes, then the doctor removes it on the web page
    repo.addFollowUp(repo.followUps().first { it.id == "fu-seq" }.copy(cancelled = true))
    FakeServer.docs.remove("$CLINIC/followups/fu-seq")
    repo.loadAll { _, _ -> }
    web = oracle(pid)
    check("sequence.4.followup_removed.balance", pounds(Money(repo).balance(pid)), web["balance"] ?: "MISSING")
    check("sequence.4.followup_removed.debt", pounds(Money(repo).debt(pid, today)), web["debtOf"] ?: "MISSING")
    check("sequence.4.visit_paid", pounds(Money(repo).visitPaid(repo.visitsOf(pid).first())),
        web["visit.v-seq.paid"] ?: "MISSING")

    oracleFailure?.let { why ->
        // الشبكة مش الصفحة: الأوراكل بينزّل app.js من raw.githubusercontent، و503 بيرجّع صفر
        // قيم. «مش قادر أنزّل» مش نفس «الصفحة اتغيّرت» ولا نفس «التطبيق غلط» — الحالتين
        // التانيتين بيفضلوا أحمر. الحالة دي بتتطبع NOT-MEASURED ومابتتحسبش عيب تطبيق.
        if (why.contains("FATAL|NET|")) {
            println("CROSS|cross.oracle_loaded|app=NOT-MEASURED|web=oracle loaded|NOT-MEASURED|" +
                "not evaluated (" + oracleSkipped.size + "): " + oracleSkipped.joinToString(","))
        } else {
            check(
                "cross.oracle_loaded",
                "oracle did not load: $why | not evaluated (" + oracleSkipped.size + "): " + oracleSkipped.joinToString(","),
                "oracle loaded"
            )
        }
    }
    return crossFails
}
