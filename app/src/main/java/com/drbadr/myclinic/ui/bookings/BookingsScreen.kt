package com.drbadr.myclinic.ui.bookings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import com.drbadr.myclinic.core.patientMatches
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import com.drbadr.myclinic.ui.GlassAlertDialog
import com.drbadr.myclinic.ui.dialogButtonShape
import com.drbadr.myclinic.ui.dialogCardShape
import com.drbadr.myclinic.ui.dialogFieldShape
import com.drbadr.myclinic.ui.GlassBackdrop
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import com.drbadr.myclinic.ui.screenBottomInset
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drbadr.myclinic.ui.GlassPanel
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.drbadr.myclinic.R
import com.drbadr.myclinic.core.Booking
import com.drbadr.myclinic.core.BookingStatus
import com.drbadr.myclinic.core.Discount
import com.drbadr.myclinic.core.applyCheckoutFollowUp
import com.drbadr.myclinic.core.checkoutFollowUp
import com.drbadr.myclinic.core.checkoutFollowUpDays
import com.drbadr.myclinic.core.checkoutWrite
import com.drbadr.myclinic.core.openFollowUpOf
import com.drbadr.myclinic.core.newId
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.Guards
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Patient
import com.drbadr.myclinic.core.Visit
import com.drbadr.myclinic.core.VisitLine
import com.drbadr.myclinic.core.Wa
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.refuse
import com.drbadr.myclinic.ui.rememberToday
import com.drbadr.myclinic.ui.AppState
import com.drbadr.myclinic.ui.ClinicCard
import com.drbadr.myclinic.ui.LineIcon
import com.drbadr.myclinic.ui.LocalPalette
import com.drbadr.myclinic.ui.PaymentResult
import com.drbadr.myclinic.ui.Route
import com.drbadr.myclinic.ui.rememberShownDay
import com.drbadr.myclinic.ui.TS
import com.drbadr.myclinic.ui.recordPayment
import com.drbadr.myclinic.ui.rememberWriteAttemptFor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.delay
import com.drbadr.myclinic.ui.rememberKeptScroll
import com.drbadr.myclinic.ui.UnsavedChangesDialog
import com.drbadr.myclinic.ui.rememberDirtyGuard
import com.drbadr.myclinic.ui.screenEdgeInset

/**
 * تاب الحجوزات — مطابق للتطبيق القديم (BookingsTab.java وBookingFormActivity.java)
 * وللصفحة (`viewBookings` و`checkoutModal` و`bookingModal` في app.js).
 *
 * الترتيب زي القديم بالحرف: «الحجوزات» + «+ حجز جديد»، كارت اليوم والبحث والعدّادات،
 * وكارت القايمة. الصف: الوقت وحالته في عمود صغير، الاسم والسطر اللي تحته، والسعر.
 * الضغط على الصف بيفتح قائمة الأفعال، وكل فعل بيظهر في حالته بس.
 *
 * الفلوس كلها ورا صلاحية «الحسابات»: المساعد بيشوف الأسماء والمواعيد من غير أي رقم.
 * تحريك الحجز ورا «تسجيل حضور»، والحذف ورا «حذف»، والحجز الجديد والتعديل ورا «حجز».
 */

// ---------------------------------------------------------------- البحث

// تطبيع النص العربي ومطابقة الاسم/الرقم انتقلوا لـ`core/ArabicSearch.kt`: نفس المنطق
// كان هنا وبس، فبحث الهيدر (Shell.kt) كان بيقارن بالحرف ومابيعرفش «احمد» = «أحمد».


// ---------------------------------------------------------------- أدوات صغيرة

/** «النهاردة» / «بكرا» / «امبارح» / التاريخ — نفس U.dayLabel. */
private fun dayLabel(day: LocalDate, today: LocalDate): String = when (day) {
    today -> "النهاردة"
    today.plusDays(1) -> "بكرا"
    today.minusDays(1) -> "امبارح"
    else -> Fmt.date(day)
}

private fun zone(): ZoneId = ZoneId.systemDefault()

private fun atOf(day: LocalDate, hour: Int, minute: Int): Instant =
    day.atTime(hour, minute).atZone(zone()).toInstant()

/** مبلغ مكتوب بأرقام عربية أو لاتينية → رقم. */
private fun amountOf(text: String): Double {
    val cleaned = text.trim()
        .replace("٫", ".")
        .replace(",", "")
        .map { c -> if (c in '\u0660'..'\u0669') '0' + (c - '\u0660') else c }
        .joinToString("")
    return cleaned.toDoubleOrNull() ?: 0.0
}

private fun round2(value: Double): Double = Math.round(value * 100.0) / 100.0

// ---------------------------------------------------------------- الشاشة

@OptIn(ExperimentalLayoutApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun BookingsPage(state: AppState) {
    // «النهاردة» بتتحرك لوحدها: الدكتور بيشتغل بعد نص الليل، والشاشة كانت بتاخد اليوم
    // مرة واحدة عند أول رسم فطابور النهاردة يفضل على يوم فات. `rememberShownDay` بتحرّك
    // المعروض لو كان واقف على النهاردة، وبتحترم اليوم اللي الدكتور اختاره بنفسه.
    val shown = rememberShownDay()
    val day = shown.day
    val today = shown.today
    val setDay: (LocalDate) -> Unit = shown.pick
    val p = LocalPalette.current
    var query by rememberSaveable { mutableStateOf("") }
    var refresh by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }
    // فورم الحجز لازم يفضل مفتوح مع الدوران: remember عادي كان بيقفله ويرجع
    // للقائمة، والدكتور بيدوّر تليفونه وهو بيكتب موعد. ده اللي اتقاس على الجهاز:
    // «مفتوح في الأفقي=false، ورجع في الرأسي=false».
    var formOpen by rememberSaveable { mutableStateOf(false) }
    /**
     * رقم الفتحة. كل مرة الفورم بيتفتح بياخد رقم جديد، والفورم نفسه بيتلف في
     * `key(formSession)` — فحقول `rememberSaveable` بتتبني من أول وجديد في كل فتحة.
     *
     * ليه: `rememberSaveable` مصمم يفضل مع الدوران، بس نفس الخاصية بتخلي الفورم
     * اللي بيتقفل ويفتح تاني يستعيد نص المحاولة اللي اتلغت — «777» اللي اتكتب في
     * محاولة واتلغت بالرجوع كانت بترجع في الحجز اللي بعده، والحجز يتسجل على مريض
     * المستخدم ماختارهوش. وأسوأ من كده في التعديل: تفتح تعديل حجز، تقفله، تفتح تعديل
     * حجز تاني — الحقول بترجع نص الأول.
     *
     * والرقم نفسه `rememberSaveable` عشان الدوران في نص الكتابة يفضل نفس الفتحة،
     * والنص يفضل معاه (اختبار `rotationMidFormKeepsTheFormAndItsText`).
     */
    var formSession by rememberSaveable { mutableStateOf(0) }
    var editing by remember { mutableStateOf<Booking?>(null) }
    var actionsFor by remember { mutableStateOf<Booking?>(null) }
    var cancelFor by remember { mutableStateOf<Booking?>(null) }
    var deleteFor by remember { mutableStateOf<Booking?>(null) }
    var checkoutFor by remember { mutableStateOf<Booking?>(null) }
    /** حجز بندفع عليه **بعد** ما اتخلص: الدفعة تتعلّق بنفس زيارة الحجز. */
    var payFor by remember { mutableStateOf<Booking?>(null) }

    // «حجز جديد» من الرئيسية: المطلوب الفورم نفسه، مش القايمة. الرئيسية بتحط الطلب
    // في `state.newBooking` وبتفتح الحجوزات، وهنا بيتحوّل لفورم مفتوح ويتصفّر عشان
    // الرجوع للحجوزات بعد كده ما يفتحش فورم من غير ما حد يطلبه.
    LaunchedEffect(state.newBooking) {
        if (state.consumeNewBooking()) {
            editing = null
            formSession++
            formOpen = true
        }
    }

    val canBook = state.identity.can("book")
    val canCheckin = state.identity.can("checkin")
    val canMoney = state.identity.can("accounts")
    val canDelete = state.identity.can("delete")
    val money = Money(state.repo)

    // المرآة مش observable: أي كتابة بتزوّد `state.revision`، والشاشة بتتقرا بيها.
    val dayList = remember(state.revision, refresh, day) {
        state.repo.bookingsOn(day).sortedBy { it.at }
    }
    val searching = query.trim().isNotEmpty()
    // **البحث واليوم القديم بيتقروا بالطلب.** الفتح العادي بيقرا الشهر الحالي
    // (واللي قبله ٤٥ يوم للحجز، عشان الـrollover)، فحجز من سنة مش محمّل — والبحث
    // كان هيرجع «مفيش نتايج» وهو موجود. القراية دي بمدى تاريخ على `bookings` لوحدها،
    // ومرة واحدة: بعدها `coversCollection` بتمنع أي قراية تانية.
    val searchFloor = remember { LocalDate.of(2020, 1, 1) }
    LaunchedEffect(state.repo, searching) {
        if (searching) (state.repo as? com.drbadr.myclinic.core.FirestoreRepo)
            ?.ensureRangeFor("bookings", searchFloor, LocalDate.now()) { state.bumpRevision() }
    }
    // اليوم المعروض ممكن يكون أقدم من النافذة (التنقّل بين الأيام).
    LaunchedEffect(state.repo, day) {
        (state.repo as? com.drbadr.myclinic.core.FirestoreRepo)
            ?.ensureRangeFor("bookings", day, day) { state.bumpRevision() }
    }
    val bookingsLoaded = remember(state.repo, state.revision, searching, day) {
        val fs = state.repo as? com.drbadr.myclinic.core.FirestoreRepo
        if (fs == null) true
        else if (searching) fs.coversCollection("bookings", searchFloor, LocalDate.now())
        else fs.coversCollection("bookings", day, day)
    }
    // البحث في كل الأيام زي الصفحة، مش في اليوم المعروض بس.
    val found = remember(state.revision, refresh, query) {
        val q = query.trim()
        if (q.isEmpty()) emptyList()
        else state.repo.bookings()
            .filter { b ->
                val patient = state.repo.patient(b.patientId)
                patientMatches(q, b.patientName.ifBlank { patient?.name ?: "" }, patient?.phone ?: "")
            }
            .sortedWith(compareByDescending<Booking> { it.date }.thenBy { it.at })
    }

    val booked = dayList.count { it.status == BookingStatus.BOOKED }
    val waiting = dayList.count { BookingStatus.waiting(it.status) }
    val done = dayList.count { it.status == BookingStatus.DONE }
    val noShow = dayList.count { it.status == BookingStatus.CANCELLED && it.cancelKind == BookingStatus.NO_SHOW }
    val cancelled = dayList.count { it.status == BookingStatus.CANCELLED && it.cancelKind != BookingStatus.NO_SHOW }

    fun afterWrite(text: String) {
        state.bumpRevision()
        refresh++
        message = text
    }

    /**
     * الصف اللي على الشاشة ممكن يكون **اتشال من الصفحة** والمستمع لسه ماجاش (أو النت واقع).
     *
     * الضغطة عليه ممنوع تكتب أي حاجة: الكتابة `update()` بترفض، بس الرسالة «جرّب تاني»
     * بتخلي الدكتور يعيد الضغط وهو فاكر إنها مشكلة شبكة. الصح إنه يعرف إن الحجز اتشال،
     * والصف يتشال من المرآة قدامه. (المسار ده مقيس في الهارنس: سيناريو Z.)
     */
    fun goneFromCloud(id: String): Boolean {
        if (state.repo.bookings().any { it.id == id }) return false
        afterWrite("الحجز ده اتشال من الصفحة — اتشال من عندك")
        return true
    }

    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("bookingsscreen:1")).screenBottomInset().padding(bottom = 16.dp)
            .semantics { testTagsAsResourceId = true }
    ) {

        // عنوان الصفحة + «+ حجز جديد» — زي هيدر التطبيق القديم.
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("الحجوزات", style = TextStyle(fontSize = TS.pageTitle, fontWeight = FontWeight.Bold, color = p.text))
            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    if (!canBook) {
                        state.refusal = refuse(
                            Guards.PERMISSION,
                            "مش ضمن صلاحياتك — الحجز صلاحية المدير. الدكتور بيقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
                            "تمام",
                            state.diag
                        )
                    } else if (!formOpen) {
                        // الفورم مفتوح خلاص: دوسة تانية على الزرار مش فتحة جديدة.
                        // قبل كده كانت بتزوّد `formSession`، و`key(formSession)` بيعيد
                        // بناء الحوار من الأول — يعني اللي اتكتب في النص بين الدوستين
                        // بيتمسح، وعقدة `booking_patient_search` بتتدمر وتتبني تاني،
                        // فعدّاد الفورم في التست بيشوف صفر لحظة.
                        editing = null
                        formSession++
                        formOpen = true
                    }
                },
                modifier = Modifier.testTag("bookings_new")
            ) { Text("+ حجز جديد", style = TextStyle(fontSize = TS.button)) }
        }

        ClinicCard {
            if (!searching) {
                // شريط اليوم: «اليوم السابق» + التاريخ + «اليوم التالي».
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SmallButton("‹ اليوم السابق", "bookings_prev") { setDay(day.minusDays(1)) }
                    Text(
                        Fmt.date(day),
                        style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.text),
                        modifier = Modifier.weight(1f).clickable { setDay(today) }
                    )
                    SmallButton("اليوم التالي ›", "bookings_next") { setDay(day.plusDays(1)) }
                }
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = p.primaryWeak,
                        modifier = Modifier.clickable { setDay(today) }.testTag("bookings_today")
                    ) {
                        Text(
                            "النهاردة",
                            Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = TextStyle(fontSize = TS.pill, fontWeight = FontWeight.Bold, color = p.primaryDark)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        dayLabel(day, today) + " · " + Fmt.date(day),
                        style = TextStyle(fontSize = TS.secondary, color = p.muted)
                    )
                }
            }

            // حقل البحث: تسمية فوقه زي الصفحة والقديم.
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("بحث بالاسم أو رقم الموبايل", style = TextStyle(fontSize = TS.fieldLabel)) },
                placeholder = { Text("اسم المريض أو رقم الموبايل", style = TextStyle(fontSize = TS.input)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).testTag("bookings_search")
            )

            if (searching) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(shape = RoundedCornerShape(50), color = p.infoWeak, border = BorderStroke(1.dp, p.info)) {
                        Text(
                            "نتايج البحث في كل الأيام (${found.size})",
                            Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            style = TextStyle(fontSize = TS.pill, color = p.info)
                        )
                    }
                    SmallButton("مسح البحث", "bookings_clear") { query = "" }
                }
            } else {
                // عدّادات الحالة: محجوز / في الانتظار / خلص / لم يحضر / ملغي.
                FlowRow(
                    Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusCount("$booked محجوز", p.infoWeak, p.info)
                    StatusCount("$waiting في الانتظار", p.warnWeak, p.warn)
                    StatusCount("$done خلص", p.okWeak, p.ok)
                    if (noShow > 0) StatusCount("$noShow لم يحضر", p.dangerWeak, p.danger)
                    if (cancelled > 0) StatusCount("$cancelled ملغي", p.dangerWeak, p.danger)
                }
            }
        }

        ClinicCard {
            val rows = if (searching) found else dayList
            if (rows.isEmpty() && !bookingsLoaded) {
                // اليوم/البحث لسه بيتقرا: «مفيش حجوزات» هنا كذب، والصفر مش إجابة.
                Text(
                    "بيتحمّل…",
                    Modifier.fillMaxWidth().padding(vertical = 18.dp),
                    style = TextStyle(fontSize = TS.body, color = p.muted)
                )
            } else if (rows.isEmpty()) {
                Text(
                    if (searching) "مفيش حجز بالاسم أو الرقم ده." else "مفيش حجوزات في اليوم ده",
                    Modifier.fillMaxWidth().padding(vertical = 18.dp),
                    style = TextStyle(fontSize = TS.body, color = p.muted)
                )
            } else {
                rows.forEach { b ->
                    BookingRowCard(
                        state = state,
                        booking = b,
                        showDate = searching,
                        money = money,
                        canMoney = canMoney,
                        onTap = { actionsFor = b }
                    )
                }
            }
        }
    }

    // الرسالة فوق المحتوى مش جواه: لما كانت بتتحط في أول العمود، أي حفظ كان بيدز
    // الليستة لتحت والسطر اللي الدكتور لسه لامسه يختفي من الشاشة — على 768x1280
    // كان بيفضل منه «3:54» وبس. فوق المحتوى، مفيش حاجة بتتحرك.
    if (message != null) {
        ClinicCard(
            Modifier.align(Alignment.TopCenter).padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(message ?: "", style = TextStyle(fontSize = TS.body, color = p.text), modifier = Modifier.weight(1f))
                TextButton(onClick = { message = null }) { Text("تمام", style = TextStyle(fontSize = TS.secondary)) }
            }
        }
    }
    }

    if (formOpen) {
        // مفتاح الفتحة: فورم جديد = حالة جديدة. من غيره الحقول بترجع نص المحاولة
        // اللي قبلها (شبح)، وتعديل حجز بيرجع نص الحجز اللي اتعدل قبله.
        key(formSession) {
        BookingFormDialog(
            state = state,
            day = day,
            editing = editing,
            onClose = { formOpen = false; editing = null },
            onSaved = { text ->
                formOpen = false
                editing = null
                afterWrite(text)
            }
        )
        }
    }

    actionsFor?.let { b ->
        BookingActionSheet(
            state = state,
            booking = b,
            canCheckin = canCheckin,
            canDelete = canDelete,
            onClose = { actionsFor = null },
            onMove = { status, text ->
                actionsFor = null
                if (!goneFromCloud(b.id)) {
                    val receipt = state.repo.setBookingStatus(b.id, status)
                    afterWrite(if (receipt.state == WriteState.FAILED) "الحجز ماتحركش — جرّب تاني" else text)
                }
            },
            onCheckout = { actionsFor = null; checkoutFor = b },
            // دفعة تانية على نفس الحجز: بتتسجل على **نفس** الزيارة (`visitIdOf`)،
            // فبتبان سطر جوه حساب الحجز زي الصفحة. «خلص الحجز» نفسه مابيتفتحش تاني.
            onPayment = { actionsFor = null; payFor = b },
            onEdit = { actionsFor = null; editing = b; formSession++; formOpen = true },
            onCancel = { actionsFor = null; cancelFor = b },
            onDelete = { actionsFor = null; deleteFor = b }
        )
    }

    cancelFor?.let { b ->
        CancelBookingDialog(
            booking = b,
            onClose = { cancelFor = null },
            onConfirm = { kind, text ->
                cancelFor = null
                if (!goneFromCloud(b.id)) {
                    val receipt = state.repo.setBookingStatus(b.id, BookingStatus.CANCELLED, kind)
                    afterWrite(if (receipt.state == WriteState.FAILED) "الإلغاء ماتسجلش — جرّب تاني" else text)
                }
            }
        )
    }

    deleteFor?.let { b ->
        DeleteBookingDialog(
            state = state,
            booking = b,
            onClose = { deleteFor = null },
            onDeleted = { text -> deleteFor = null; afterWrite(text) }
        )
    }

    checkoutFor?.let { b ->
        CheckoutDialog(
            state = state,
            booking = b,
            onClose = { checkoutFor = null },
            onDone = { text -> checkoutFor = null; afterWrite(text) }
        )
    }

    payFor?.let { b ->
        val patient = state.repo.patient(b.patientId)
        if (patient == null) {
            payFor = null
        } else {
            com.drbadr.myclinic.ui.patients.AddPaymentDialog(
                repo = state.repo,
                patient = patient,
                recordedBy = (state.identity as? com.drbadr.myclinic.core.IdentityState.Ready)?.email ?: "—",
                onDone = { text -> payFor = null; afterWrite(text) },
                onClose = { payFor = null },
                allowed = state.identity.can("accounts"),
                visitId = com.drbadr.myclinic.core.visitIdOf(b.id)
            )
        }
    }

    state.refusal?.let { r ->
        GlassAlertDialog(
            onDismissRequest = { state.refusal = null },
            title = { Text("محتاج حاجة كمان") },
            text = { Text(r.cause, style = TextStyle(fontSize = TS.body)) },
            confirmButton = {
                Button(shape = dialogButtonShape(), onClick = { state.refusal = null }) { Text(r.fixLabel) }
            }
        )
    }
}

@Composable
private fun SmallButton(label: String, tag: String, onClick: () -> Unit) {
    val p = LocalPalette.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = p.surface2,
        border = BorderStroke(1.dp, p.line),
        modifier = Modifier.clickable { onClick() }.testTag(tag)
    ) {
        Text(
            label,
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = TextStyle(fontSize = TS.pill, color = p.text),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun StatusCount(label: String, fill: Color, ink: Color) {
    Surface(shape = RoundedCornerShape(50), color = fill, border = BorderStroke(1.dp, ink)) {
        Text(
            label,
            Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            style = TextStyle(fontSize = TS.pill, color = ink),
            maxLines = 1,
            softWrap = false
        )
    }
}

// ---------------------------------------------------------------- الصف

/**
 * صف الحجز زي `item_booking.xml`: الوقت وحالته في عمود صغير، خط فاصل، الاسم وتحته السطر
 * اللي فيه الخدمة والملاحظات والخصم، والسعر في الآخر. «خلص» و«ملغي» باهتين (alpha 0.78).
 */
@Composable
private fun BookingRowCard(
    state: AppState,
    booking: Booking,
    showDate: Boolean,
    money: Money,
    canMoney: Boolean,
    onTap: () -> Unit
) {
    val p = LocalPalette.current
    val context = LocalContext.current
    val dim = booking.status == BookingStatus.DONE || booking.status == BookingStatus.CANCELLED
    val phone = state.repo.patient(booking.patientId)?.phone ?: ""
    val noShow = booking.status == BookingStatus.CANCELLED && booking.cancelKind == BookingStatus.NO_SHOW
    val label = if (noShow) "لم يحضر" else BookingStatus.label(booking.status)
    val fill = when {
        noShow -> p.dangerWeak
        BookingStatus.waiting(booking.status) -> p.warnWeak
        booking.status == BookingStatus.DONE -> p.okWeak
        booking.status == BookingStatus.CANCELLED -> p.dangerWeak
        else -> p.primaryWeak
    }
    val ink = when {
        noShow -> p.danger
        BookingStatus.waiting(booking.status) -> p.warn
        booking.status == BookingStatus.DONE -> p.ok
        booking.status == BookingStatus.CANCELLED -> p.danger
        else -> p.primaryDark
    }

    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onTap() }
            .testTag("booking_row_" + booking.id),
        shape = RoundedCornerShape(16.dp),
        color = p.surface,
        border = BorderStroke(1.dp, p.line),
        shadowElevation = 1.dp
    ) {
        Row(
            Modifier.padding(12.dp).alpha(if (dim) 0.78f else 1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.widthIn(min = 62.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    Fmt.time(booking.at),
                    style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.primaryDark),
                    maxLines = 1,
                    softWrap = false
                )
                Surface(shape = RoundedCornerShape(50), color = fill) {
                    Text(
                        label,
                        Modifier.padding(horizontal = 9.dp, vertical = 2.dp),
                        style = TextStyle(fontSize = TS.meta, color = ink),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            Box(Modifier.padding(horizontal = 8.dp).width(1.dp).height(34.dp).background(p.line))
            Column(Modifier.weight(1f)) {
                Text(
                    booking.patientName,
                    style = TextStyle(fontSize = TS.input, fontWeight = FontWeight.Bold, color = p.text),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = buildList {
                    if (booking.serviceName.isNotBlank()) add(booking.serviceName)
                    if (booking.note.isNotBlank()) add(booking.note)
                    if (showDate) {
                        add(Fmt.date(booking.date))
                        if (phone.isNotBlank()) add(phone)
                    }
                    if (canMoney && booking.discount > 0.001) add("خصم " + Fmt.money(booking.discount))
                    if (noShow) add("لم يحضر")
                }.joinToString(" · ")
                if (meta.isNotBlank()) Text(
                    meta,
                    style = TextStyle(fontSize = TS.secondary, color = p.muted),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (canMoney && booking.pricePending) Text(
                "السعر لسه",
                Modifier.padding(start = 6.dp),
                style = TextStyle(fontSize = TS.secondary, fontWeight = FontWeight.Bold, color = p.warn),
                maxLines = 1,
                softWrap = false
            )
            if (canMoney && !booking.pricePending) Text(
                Fmt.money(booking.price),
                Modifier.padding(start = 6.dp),
                style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold, color = p.text),
                maxLines = 1,
                softWrap = false
            )
            // واتساب على رقم المريض برسالة تذكير بالموعد — نفس قاعدة الصفحة (bookingWaText).
            if (Wa.number(phone).isNotEmpty()) Box(
                Modifier.padding(start = 4.dp).clickable {
                    val text = "أهلاً " + booking.patientName + "، تذكير بموعدك في " +
                        (state.repo.clinicName() ?: "") + " يوم " + Fmt.date(booking.date) +
                        " الساعة " + Fmt.time(booking.at) + ". لو محتاج تغيّر الموعد كلمنا. شكراً 🙏"
                    Wa.intent(phone, text)?.let { intent ->
                        runCatching { context.startActivity(intent) }
                    }
                }.padding(4.dp)
            ) { LineIcon(R.drawable.ic_chat, 18, p.primaryDark, "واتساب") }
        }
    }
}

// ---------------------------------------------------------------- قائمة الأفعال

/**
 * قائمة أفعال الحجز — نفس ترتيب التطبيق القديم (BookingsTab.actions)، وكل فعل بيظهر
 * في حالته بس. تحريك الحجز ورا «تسجيل حضور»، والتعديل ورا «حجز»، والحذف ورا «حذف».
 */
@Composable
internal fun BookingActionSheet(
    state: AppState,
    booking: Booking,
    canCheckin: Boolean,
    canDelete: Boolean,
    onClose: () -> Unit,
    onMove: (String, String) -> Unit,
    onCheckout: () -> Unit,
    onPayment: () -> Unit,
    onEdit: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit
) {
    val p = LocalPalette.current
    val canBook = state.identity.can("book")
    val canMoney = state.identity.can("accounts")
    val open = booking.status != BookingStatus.DONE && booking.status != BookingStatus.CANCELLED
    // **زجاج، مش سطح مصمت** (طلبه 28/12 23:43: «الحوارات مش زجاجية»). نفس
    // `FrostedPanel` اللي الشريط السفلي شغال بيه — مفيش ستايل تاني.
    com.drbadr.myclinic.ui.GlassDialog(
        onDismiss = onClose,
        title = { Text(booking.patientName + " · " + Fmt.time(booking.at), style = TextStyle(fontSize = TS.h2)) },
        body = {
            Column {
                if (canCheckin && booking.status == BookingStatus.BOOKED) SheetItem("وصل (تسجيل حضور)") {
                    onMove(BookingStatus.ARRIVED, "اتسجل حضوره")
                }
                if (canCheckin && booking.status == BookingStatus.ARRIVED) SheetItem("دخل الكرسي") {
                    onMove(BookingStatus.IN_CHAIR, "دخل الكرسي")
                }
                if (canCheckin && open) SheetItem("خلص" + if (canMoney) " وحساب" else "") { onCheckout() }
                // دفعة تانية على حجز **اتخلص**: الحجز مالوش «خلص» تاني (سلوك مقصود)،
                // بس الفلوس اللي اتاخدت بعد كده لازم تتحسب على نفس الزيارة.
                if (canMoney && booking.status == BookingStatus.DONE) SheetItem("دفعة على الحساب") { onPayment() }
                if (canBook) SheetItem("تعديل الحجز") { onEdit() }
                // ملف المريض ورا مفتاح «المرضى»: اختيار المريض للحجز مسموح لكل عضو،
                // وقراية ملفه لأ. البند بيفضل ظاهر وبيقول السبب (SPEC 3.2).
                SheetItem("فتح ملف المريض") {
                    if (state.identity.can("patients")) {
                        onClose()
                        state.open(Route.PatientFile(booking.patientId))
                    } else {
                        onClose()
                        state.refusal = refuse(
                            Guards.PERMISSION,
                            "الحساب ده مش مسموح له بملف المريض. الدكتور يقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
                            "تمام",
                            state.diag
                        )
                    }
                }
                if (canCheckin && open) SheetItem("إلغاء الحجز") { onCancel() }
                if (canDelete) SheetItem("حذف", danger = true) { onDelete() }
            }
        },
        confirm = { TextButton(onClick = onClose) { Text("إغلاق") } }
    )
}

@Composable
private fun SheetItem(label: String, danger: Boolean = false, onClick: () -> Unit) {
    val p = LocalPalette.current
    Text(
        label,
        Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp),
        style = TextStyle(fontSize = TS.body, color = if (danger) p.danger else p.text)
    )
    HorizontalDivider(color = p.line)
}

// ---------------------------------------------------------------- إلغاء وحذف

/** إلغاء الحجز — كلام الصفحة بالحرف (`cancelBookingModal`). */
@Composable
internal fun CancelBookingDialog(
    booking: Booking,
    onClose: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    GlassAlertDialog(
        destructive = true,
        onDismissRequest = onClose,
        title = { Text("إلغاء الحجز") },
        text = {
            Column {
                Text(
                    booking.patientName + " — " + Fmt.date(booking.date) + " · " + Fmt.time(booking.at),
                    style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "الحجز هيفضل في سجل اليوم، بس هيخرج من طابور النهاردة.",
                    style = TextStyle(fontSize = TS.secondary)
                )
                Spacer(Modifier.height(10.dp))
                Text("«لم يحضر» = كان متوقع ومجاش. «ملغي» = اتلغى قبل الميعاد.", style = TextStyle(fontSize = TS.meta))
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(shape = dialogButtonShape(), onClick = { onConfirm(BookingStatus.NO_SHOW, "اتسجل «لم يحضر»") }) {
                    Text("لم يحضر", style = TextStyle(fontSize = TS.secondary))
                }
                Button(shape = dialogButtonShape(), onClick = { onConfirm("cancelled", "الحجز اتلغى") }) {
                    Text("ملغي", style = TextStyle(fontSize = TS.secondary))
                }
            }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("رجوع") } }
    )
}

/**
 * حذف الحجز — كلام الصفحة بالحرف (`deleteBookingModal`): الحجز الجاي من متابعة بيرجّعها،
 * والحجز الجديد بيتمسح خالص، والزيارة بتفضل في سجل المريض.
 */
@Composable
internal fun DeleteBookingDialog(
    state: AppState,
    booking: Booking,
    onClose: () -> Unit,
    onDeleted: (String) -> Unit
) {
    val visits = state.repo.visitsOf(booking.patientId).filter { it.bookingId == booking.id }
    val fromFollowUp = booking.isFollowUp || state.repo.followUps().any { it.bookingId == booking.id }
    GlassAlertDialog(
        destructive = true,
        onDismissRequest = onClose,
        title = { Text("حذف الحجز") },
        text = {
            Column {
                Text(
                    booking.patientName + " — " + Fmt.date(booking.date) + " · " + Fmt.time(booking.at),
                    style = TextStyle(fontSize = TS.body, fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (fromFollowUp)
                        // نفس القاعدة الجديدة (٢٩/١٢ 17:15): بترجع بتاريخ النهاردة والأصل جنبه.
                        "الصف ده جاي من متابعة — لو مسحته: الحجز يتمسح من الطابور والعدادات، والمتابعة ترجع لقايمة المتابعات بتاريخ النهاردة، وميعادها الأصلي يفضل مكتوب عليها."
                    else
                        "هيتمسح خالص: هيخرج من طابور النهاردة، ومن العدّادات، ومن التقارير.",
                    style = TextStyle(fontSize = TS.secondary)
                )
                if (visits.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "الزيارة اللي اتسجلت منه بتفضل في سجل المريض — هي حساب، مش ميعاد.",
                        style = TextStyle(fontSize = TS.secondary)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text("المريض ودفعاته ما بيتلمسوش.", style = TextStyle(fontSize = TS.secondary))
            }
        },
        confirmButton = {
            Button(
                shape = dialogButtonShape(), onClick = {
                val receipt = state.repo.deleteBooking(booking.id)
                // ممنوع نقول «اتمسح» قبل ما الصف يختفي فعلًا من المرآة.
                val stillThere = state.repo.bookings().any { it.id == booking.id }
                when {
                    stillThere || receipt.state == WriteState.FAILED -> onDeleted("الحجز ماتمسحش — جرّب تاني")
                    fromFollowUp -> onDeleted("الحجز اتحذف — والمتابعة رجعت للقايمة")
                    else -> onDeleted("الحجز اتحذف — " + booking.patientName)
                }
            }) { Text("امسح الحجز") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("رجوع") } }
    )
}

// ---------------------------------------------------------------- «خلص» والحساب

/**
 * «خلص وحساب» — نفس مسار التطبيق القديم (BookingsTab.checkout / saveVisit): زيارة بتاريخ
 * الحجز بخدماته، الحجز يبقى «خلص»، والدفعة تتسجل على الزيارة.
 *
 * قفل الحجز مرة واحدة: لو عنده زيارة مربوطة بيه، الضغط تاني بيقول «اتخلص قبل كده» ومش
 * بيسجل زيارة تانية. والمساعد من غير «الحسابات» مابيشوفش ولا رقم: الزيارة بتتسجل بالخدمات
 * والفلوس عند المدير.
 */
@OptIn(ExperimentalLayoutApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
internal fun CheckoutDialog(
    state: AppState,
    booking: Booking,
    onClose: () -> Unit,
    onDone: (String) -> Unit
) {
    val p = LocalPalette.current
    val money = Money(state.repo)
    val canMoney = state.identity.can("accounts")
    // **السعر والخصم بيتكتبوا من هنا** (طلبه 29/12 18:24). قبل كده الشاشة دي كانت بتقرا
    // الاتنين من الحجز وتطبعهم للقراءة بس: الإجمالي مكتوب فوقه «بعد الخصم» ومفيش خانة
    // تعمل خصم. السعر المعروض هو **الإجمالي قبل الخصم** — `booking.price` مخزّن صافي
    // (فورم الحجز بيحفظ `net`)، و`booking.serviceGross` هو الإجمالي.
    val grossStart = round2(
        if (booking.serviceGross > 0.001) booking.serviceGross
        else booking.price + booking.discount
    )
    var priceText by rememberSaveable { mutableStateOf(if (grossStart > 0) grossStart.toLong().toString() else "") }
    // الخانة بتتعبّى بالخصم الموجود على الحجز: رقم واحد، هو نفسه اللي في السطر — مش خصم
    // زيادة فوقه (قراره 29/12 18:26).
    var discountText by rememberSaveable {
        mutableStateOf(if (booking.discount > 0.001) booking.discount.toLong().toString() else "")
    }
    val price = round2(amountOf(priceText))
    val discount = round2(maxOf(0.0, amountOf(discountText)))
    var method by remember { mutableStateOf(PayMethod.CASH) }
    var error by remember { mutableStateOf<String?>(null) }
    // مع «الدوران»: الزيارة والدفعة معرّفهم من الحجز أصلاً (v…/pay…)، فالسجل واحد؛
    // اللي لازم يفضل محفوظ هو إن الحوار خلص، مش العلم في الذاكرة.
    var done by rememberSaveable { mutableStateOf(false) }
    // خدمات زيادة على الحجز. «خلص وحساب» كان بيبني الزيارة من خدمة الحجز وبس، فمفيش
    // طريقة تسجّل خدمة تانية اتعملت في نفس الزيارة — ودي نص «خلص وحساب» عند الدكتور.
    // النص بيتخزن سطر لكل خدمة («اسم\tسعر») عشان يفضل مع الدوران زي باقي الحقول.
    var extrasText by rememberSaveable { mutableStateOf("") }
    // سطر لكل خدمة: «المعرّف \t الاسم \t السعر». **المعرّف من قايمة الأسعار** —
    // قبل كده كان بيتكتب فاضي، فسطر الزيارة ماكانش مربوط بالخدمة اللي في القايمة.
    val extras = remember(extrasText) {
        extrasText.split('\n').mapNotNull { line ->
            val parts = line.split('\t')
            if (parts.size != 3) null
            else parts[1].trim().takeIf { it.isNotEmpty() }?.let { name ->
                // amountOf مش toDoubleOrNull: الدكتور بيكتب ٢٥ بأرقام عربية على تليفون
                // مصري، وtoDoubleOrNull بترجّع null عليها — الخدمة تبقى صفر في الحساب.
                Triple(parts[0].trim(), name, amountOf(parts[2]))
            }
        }
    }
    val extraTotal = round2(extras.sumOf { it.third })
    // الإجمالي المعروض = سعر الخدمة + الخدمات اللي اختارها هنا − الخصم. **الخصم بيغطي
    // الخدمات اللي في الشاشة دي كمان** — الدكتور بيختار الخدمة من القايمة هنا، فخصم
    // بيغطي سعر الحجز بس كان هيبقى خصم على حاجة مش موجودة.
    val totalDue = round2(maxOf(0.0, price + extraTotal - discount))
    // المدفوع بيبدأ بالإجمالي **بعد** الخصم.
    // الخانة بتفتح **متملّية** بالإجمالي (دوسة واحدة تحصّل الكل)، بس الكتابة فوقها كانت
    // **بتضيف**: الدكتور كتب ٥٠ على ٥٠٣٠ وطلع ٥٠٣٠ في الخانة، فالكارت قال «له ٥٬٠٠٠»
    // وهو بيطالب بفلوس (٣٠/١٢، من صورة api30). القيمة بتفضل زي ما هي، والتحديد بس هو
    // اللي بيتغيّر أول ما الخانة تاخد تركيز — فأول رقم بيمسح اللي قبلُه.
    var paidField by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(if (totalDue > 0) totalDue.toLong().toString() else ""))
    }
    val paidText = paidField.text
    // أول ما الدكتور يكتب في خانة المدفوع بإيده، الخانة مابقتش تتحرك لوحدها. قبل كده
    // القاعدة كانت «لو المدفوع مساوي الإجمالي القديم حرّكه» — وده بيقع مع الكتابة حرف
    // حرف: أول رقم في الخصم بيغيّر الإجمالي، فالسطر اللي بعده مش مساوي القديم،
    // والمدفوع يفضل أكبر من الإجمالي والزرار يرفض الحفظ.
    var paidTouched by rememberSaveable { mutableStateOf(false) }

    /** سعر الخدمة اللي اتضافت من القايمة، كنص خام عشان يتعدّل في خانته. */
    fun extraRawPrice(index: Int): String {
        val line = extrasText.split('\n').filter { it.isNotBlank() }.getOrNull(index) ?: return ""
        return line.split('\t').getOrElse(2) { "" }
    }

    /** المدفوع بيتحرك مع الإجمالي طول ما الدكتور مامسكش خانته بإيده. */
    fun syncPaid(newTotal: Double) {
        if (!paidTouched) paidField = TextFieldValue(if (newTotal > 0) newTotal.toLong().toString() else "")
    }

    /**
     * خدمة بتتضاف من قايمة الأسعار، بمعرّفها.
     *
     * **الكتابة الحرة اتشالت خلاص** (قراره 28/12 23:40: «مش المفروض اما بخلص اختار
     * خدمه»). الخدمة اللي مش في القايمة بتتضاف من الإعدادات، مش بتتكتب هنا.
     */
    fun addExtra(id: String, name: String, amount: Double) {
        val clean = round2(amount)
        extrasText = (extrasText.split('\n').filter { it.isNotBlank() } +
            (id + "\t" + name + "\t" + clean.toLong())).joinToString("\n")
        // الدكتور مش مطالب يجمع في دماغه: المدفوع بيتحرك مع الإجمالي الجديد.
        syncPaid(round2(maxOf(0.0, price + extraTotal + clean - discount)))
    }

    /**
     * تعديل السعر أو الخصم في الشاشة دي **للزيارة دي بس**: اللي بيتحفظ هو سطر الزيارة
     * (`Visit`)، وقايمة الأسعار (`repo.services()`) مابتتلمسش من هنا ولا مرة.
     */
    fun setPrice(typed: String) {
        val newTotal = round2(maxOf(0.0, round2(amountOf(typed)) + extraTotal - discount))
        syncPaid(newTotal)
        priceText = typed
        error = null
    }

    fun setDiscount(typed: String) {
        val newTotal = round2(maxOf(0.0, price + extraTotal - round2(maxOf(0.0, amountOf(typed)))))
        syncPaid(newTotal)
        discountText = typed
        error = null
    }

    fun setExtraPrice(index: Int, typed: String) {
        val lines = extrasText.split('\n').filter { it.isNotBlank() }.toMutableList()
        if (index !in lines.indices) return
        val parts = lines[index].split('\t')
        if (parts.size != 3) return
        lines[index] = parts[0] + "\t" + parts[1] + "\t" + typed.filter { ch -> ch.isDigit() || ch == '.' }
        val newExtras = lines.sumOf { l -> amountOf(l.split('\t').getOrElse(2) { "" }) }
        syncPaid(round2(maxOf(0.0, price + newExtras - discount)))
        extrasText = lines.joinToString("\n")
        error = null
    }
    // ---- «الميعاد الجاي (متابعة)»: نفس قسم شاشة «خلص الحساب» في الصفحة (`ckFollowupHTML`،
    // app.js:4089). الميعاد اللي في الخانة وقت «حفظ» هو اللي بيتحفظ، وفاضي = مفيش متابعة.
    // `openFu` هي المتابعة القايمة اللي بتظهر في الخانة وبيتغير ميعادها من هنا — لو فيه.
    // الحكم كله في `checkoutFollowUp` (core) عشان يتفحص من غير Compose.
    val today = rememberToday()
    // نفس شرط الصفحة: قسم المتابعة للي مسموح له يحجز — واللي مش مسموح له مايتكتبش له
    // متابعة من ورا شاشة مخبية.
    val canFu = state.identity.can("book")
    val openFu = if (canFu) openFollowUpOf(state.repo.followUps(), booking.patientId) else null
    var fuText by rememberSaveable { mutableStateOf(openFu?.let { Fmt.date(it.due) } ?: "") }
    var fuClear by rememberSaveable { mutableStateOf(false) }

    fun submit(hideMoney: Boolean) {
        if (done) return
        if (booking.status == BookingStatus.DONE ||
            state.repo.visitsOf(booking.patientId).any { it.bookingId == booking.id }
        ) {
            error = "الحجز ده اتخلص قبل كده — الزيارة متسجلة بالفعل"
            return
        }
        // صفر مخفي مش صفر: الحجز اللي اتكتب من جهاز مساعد سعره لسه مش معروف.
        // التحصيل بيتوقف لحد ما جهاز الدكتور يكتب السعر — أحسن من زيارة بحساب صفر.
        if (booking.pricePending && !hideMoney) {
            error = "السعر لسه مش معروف للحجز ده — الدكتور بيفتح التطبيق فيتحدد، وبعدها تحصّل"
            return
        }
        // الميعاد الجاي: بيتقرا ويتأكد قبل ما أي حاجة تتكتب — تاريخ غلط مايسجلش زيارة نصها
        val fuTyped = if (canFu) Fmt.day(fuText) else null
        if (canFu && fuText.isNotBlank() && fuTyped == null) {
            error = "تاريخ الميعاد الجاي بالشكل ده: يوم/شهر/سنة مثال 16/12/2026"
            return
        }
        val paid = if (hideMoney) 0.0 else round2(amountOf(paidText))
        // زي الصفحة: دفع أكتر من السعر مرفوض لو مفيش عليه فلوس قديمة.
        if (!hideMoney && totalDue > 0 && paid > totalDue && money.balance(booking.patientId) <= 0L) {
            error = "المبلغ أكبر من السعر — راجع الرقم"
            return
        }
        // كل حساب الحساب في دالة واحدة في core (SPEC 5.3): خصم أكبر من السعر بيطلع
        // سطر خصم على الحساب بدل ما يضيع.
        // السعر بقى الإجمالي اللي في الخانة، والخصم اللي في خانته: `checkoutWrite` بياخد
        // الصافي والخصم والإجمالي — فالصافي = max(0، الإجمالي − الخصم)، والإجمالي هنا
        // بيشمل الخدمات اللي اختارها في الشاشة دي، عشان الخصم يبقى على اللي قدامه.
        val grossTotal = round2(price + extraTotal)
        val w = checkoutWrite(round2(maxOf(0.0, grossTotal - discount)), discount, grossTotal, hideMoney)
        // **الخصم بقى على الإجمالي كله** (طلبه 29/12 18:24): سعر الخدمة + الخدمات اللي
        // اختارها في الشاشة دي. قبل كده الخصم كان على سعر الحجز بس والخدمات الزيادة
        // بتتضاف على الصافي — يعني خدمة بـ800 وخصم 100 كان المريض يدفع 800.
        val net = w.net
        val at = atOf(booking.date, 12, 0)
        // المعرّف من الحجز نفسه: جهازين بيخلصوا نفس الحجز بيكتبوا **نفس المستند**، مش
        // زيارة تانية. ده اللي بيمنع الزيادة المزدوجة من غير ما نستنى السحابة (SPEC M17).
        val visitId = com.drbadr.myclinic.core.visitIdOf(booking.id)
        // سطر الخدمة بياخد سعرها **قبل** الخصم، والخصم بيتسجل على الزيارة لوحده — الكشف
        // بيقرا الاتنين من نفس المستند (`gross − discount`).
        val lines = buildList {
            if (booking.serviceName.isNotBlank()) add(VisitLine(booking.serviceId, booking.serviceName, round2(price)))
            extras.forEach { (id, name, amount) -> add(VisitLine(id, name, round2(amount))) }
        }
        // خصم أكبر من سعر الحجز: الزيارة تتسجل بخصم قد سعرها، والزيادة سطر على حساب
        // المريض — من غيرها الـ200 الزيادة كانت بتختفي والرصيد يفضل صفر (SPEC 5.3/M2).
        val writtenDiscount = round2(w.visitDiscount)
        val excess = round2(w.accountDiscount)
        state.repo.addVisit(
            Visit(
                id = visitId,
                patientId = booking.patientId,
                at = at,
                services = lines,
                discount = writtenDiscount,
                priceOverride = net,
                isFollowUp = booking.isFollowUp,
                bookingId = booking.id
            )
        )
        if (state.repo.visitsOf(booking.patientId).none { it.id == visitId }) {
            error = "الزيارة متسجلتش — جرّب تاني"
            return
        }
        // **سعر الحجز بيتحدّث للسعر النهائي** — نفس اللي الصفحة بتعمله (`app.js:7655`).
        // من غيره حجز المتابعة (سعره ٠) بيتحاسب ٩٠٠ والكارت بيفضل يقول ٠ للأبد (٢/١).
        // المساعد اللي مش شايف فلوس مايكتبش سعر — نفس قاعدة الصفحة (`bookBlocked`).
        if (!hideMoney) state.repo.settleBookingMoney(booking.id, net, writtenDiscount, grossTotal)
        if (excess > 0.0) {
            state.repo.addDiscount(
                Discount(
                    id = "d" + booking.id,
                    patientId = booking.patientId,
                    amount = excess,
                    date = booking.date.toString(),
                    note = "خصم أكبر من سعر الحجز",
                    createdAt = at.toString()
                )
            )
        }
        val receipt = state.repo.setBookingStatus(booking.id, BookingStatus.DONE)
        var text = when {
            receipt.state == WriteState.FAILED -> "الزيارة اتسجلت بس الحجز ماتقفلش — جرّب تاني"
            hideMoney -> "الحجز خلص — الحساب عند المدير"
            paid > 0.0 -> "الحجز خلص والفلوس اتسجلت"
            else -> "الحجز خلص — اتسجل زيارة"
        }
        if (!hideMoney && paid > 0.0) {
            when (val result = recordPayment(
                state, booking.patientId, paid, method, at, "حساب الحجز", visitId,
                // **كل دفعة سجل لوحدها** — قرار الدكتور ٢٩/١٢. المعرّف الثابت
                // `"pay" + booking.id` كان بيخلي دفعتين على نفس الحجز يكتبوا نفس
                // المستند: التانية بتمسح الأولى في صمت (وكانت كمان سبب إن دفعة
                // اتاخدت مرتين تبان دفعة واحدة). `recordPayment` بيعمل معرّف فريد
                // افتراضيًا، فمابنمررش واحد ثابت.
                paymentId = com.drbadr.myclinic.core.newId("pay")
            )) {
                is PaymentResult.Refused -> text = "الزيارة اتسجلت بس الدفعة مرفوضة: " + result.cause
                is PaymentResult.Recorded -> if (result.state == WriteState.FAILED) {
                    text = "الزيارة اتسجلت بس الدفعة فشلت"
                }
            }
        }
        // الميعاد الجاي: بيتحدد من الشاشة دي بإيده — فاضي = مفيش متابعة جديدة. مريض عنده
        // متابعة قايمة ومحدش داس «إلغاء» بيفضل ميعاده زي ما هو (نفس حكم الصفحة).
        if (canFu) {
            text += applyCheckoutFollowUp(
                repo = state.repo,
                bookingId = booking.id,
                patientId = booking.patientId,
                patientName = booking.patientName,
                plan = checkoutFollowUp(openFu, fuTyped, fuClear),
                at = Instant.now()
            )
        }
        // «زيارة من غير دفع» مابيتجدولش من هنا: الإشعار بيطلع من فحص على جهاز المدير
        // ([com.drbadr.myclinic.core.SweepWorker])، عشان يوصل لما **المساعد** هو اللي
        // يسجّل الزيارة بصفر فلوس — وهي الحالة اللي بتخسّر فلوس كل يوم.
        done = true
        onDone(text)
    }

    if (!canMoney) {
        GlassAlertDialog(
            onDismissRequest = onClose,
            title = { Text("خلص الحجز") },
            text = { Text("هيتسجل زيارة بالخدمات. الفلوس والحساب عند المدير.", style = TextStyle(fontSize = TS.body)) },
            confirmButton = { Button(shape = dialogButtonShape(), onClick = { submit(true) }) { Text("خلص") } },
            dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
        )
        return
    }

    // **`decorFitsSystemWindows = false` مش تفصيلة**: التطبيق edge-to-edge، فالشباك
    // مابيصغّرش لوحده لما الكيبورد يفتح. نافذة الحوار كانت لسه «بتحجز حافات النظام»،
    // فـ`imePadding` جواها بيرجع صفر — و«حفظ» بيقعد **تحت الكيبورد** على api30.
    // رن `save-reach` (`52799061700`) على api30: `Assert failed: The component is not
    // displayed!`؛ وعلى api29 عدّى لأن المسار القديم لسه بيصغّر النافذة.
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        // شاشة كاملة زجاج زي `EditMoneyDialog`: `Surface` شفاف (بوابة S27 محتاجاه)
        // و`GlassBackdrop` جواه، والمحتوى والأزرار المثبتة زي ما هي بالحرف.
        Surface(Modifier.fillMaxSize(), color = Color.Transparent) {
            GlassBackdrop {
            // نفس عيب أندرويد ١٥: «حفظ» تحت شريط التنقل لو الحافة ماتاخدتش.
            Column(Modifier.fillMaxSize().imePadding().screenEdgeInset()) {
                Column(
                    Modifier.weight(1f).verticalScroll(rememberKeptScroll("bookingsscreen:2")).padding(16.dp)
                        .semantics { testTagsAsResourceId = true }
                ) {
                    Text("خلص — " + booking.patientName, style = TextStyle(fontSize = TS.h2, fontWeight = FontWeight.Bold, color = p.text))
                    Spacer(Modifier.height(8.dp))
                    error?.let {
                        Text(it, style = TextStyle(fontSize = TS.body, color = p.danger))
                        Spacer(Modifier.height(8.dp))
                    }
                    // سطر خدمة الحجز: بيتعرض كمان لو الحجز عليه سعر من غير اسم خدمة، عشان
                    // السعر مايفضلش محسوب في الإجمالي من غير خانة تشوفه وتعدّله.
                    if (booking.serviceName.isNotBlank() || grossStart > 0.001) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "• " + booking.serviceName.ifBlank { "خدمة الحجز" },
                                style = TextStyle(fontSize = TS.body, color = p.text),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                shape = dialogFieldShape(),
                                value = priceText,
                                onValueChange = { setPrice(it) },
                                label = { Text("السعر", style = TextStyle(fontSize = TS.fieldLabel)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(120.dp).testTag("checkout_price")
                            )
                        }
                    }
                    // الخدمات اللي اتضافت هنا — كل واحدة بسطرها وبسعرها، وبتتشال بـ«×»
                    extras.forEachIndexed { index, (_, name, _) ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "• " + name,
                                style = TextStyle(fontSize = TS.body, color = p.text),
                                modifier = Modifier.weight(1f)
                            )
                            // سعر الخدمة اللي اختارها من القايمة: بيتعدّل هنا **للزيارة دي بس** —
                            // اللي بيتحفظ سطر الزيارة، وقايمة الأسعار مابتتغيّرش.
                            OutlinedTextField(
                                shape = dialogFieldShape(),
                                value = extraRawPrice(index),
                                onValueChange = { setExtraPrice(index, it) },
                                label = { Text("السعر", style = TextStyle(fontSize = TS.fieldLabel)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(120.dp).testTag("checkout_extra_price_" + index)
                            )
                            TextButton(onClick = {
                                extrasText = extrasText.split('\n').filter { it.isNotBlank() }.filterIndexed { i, _ -> i != index }.joinToString("\n")
                                error = null
                            }) { Text("×") }
                        }
                    }
                    // قايمة الأسعار: دوسة على الخدمة بتضيفها بسعرها، وسعرها بيتعدّل من خانته
                    // في السطر اللي فوق.
                    val priceList = state.repo.services().filter { it.active }
                    if (priceList.isNotEmpty()) {
                        Text(
                            "اختار خدمة من قايمة الأسعار",
                            style = TextStyle(fontSize = TS.fieldLabel, color = p.muted),
                            modifier = Modifier.padding(top = 10.dp)
                        )
                        FlowRow(
                            Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            priceList.forEach { s ->
                                OutlinedButton(
                                    shape = dialogButtonShape(),
                                    onClick = { addExtra(s.id, s.name, s.price); error = null },
                                    modifier = Modifier.testTag("checkout_pick_" + s.id)
                                ) {
                                    Text(
                                        s.name + " · " + Fmt.money(s.price),
                                        style = TextStyle(fontSize = TS.secondary)
                                    )
                                }
                            }
                        }
                    }
                    // **مفيش كتابة حرة هنا** (قراره 28/12 23:40). الخدمة بتتاختار من
                    // قايمة الأسعار فوق بس، واللي مش في القايمة بيتضاف من الإعدادات.
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = discountText,
                        onValueChange = { setDiscount(it) },
                        label = { Text("خصم (اختياري)", style = TextStyle(fontSize = TS.fieldLabel)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("checkout_discount")
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "الإجمالي بعد الخصم: " + Fmt.money(totalDue),
                        style = TextStyle(fontSize = TS.h2, fontWeight = FontWeight.Bold, color = p.text)
                    )
                    Spacer(Modifier.height(10.dp))
                    // **الحساب قدامه وهو واقف، والرقم اللي بيطالب بيه هو البطل** (طلبه
                    // ٣٠/١٢ ١٧:٥٥: «أقدر أعرف عليه فلوس كام عشان أطالبه وأحاسبه، وتتكتب
                    // بخط واضح»). الرقم الكبير = الإجمالي بعد كده، وتحته «عليه من قبل»،
                    // والباقي (سعر/خصم/مطلوب/مدفوع) سطور صغيرة تحته.
                    if (canMoney) {
                        val before = money.balance(booking.patientId)
                        val paidNow = round2(amountOf(paidText))
                        val after = com.drbadr.myclinic.core.balanceAfter(before, totalDue, paidNow)
                        // **زجاج زي باقي الحوار، مش بلوك فاقع** (طلبه ٣٠/١٢ ١٩:١٠: «تكون
                        // زجاجية زي الباقي وشكلها كويس»). نفس `GlassPanel` اللي بيتبني
                        // عليه كل لوح في التطبيق: تدرّج من لون السطح وحد شعري — صفر لون
                        // جديد، والأرقام زي ما هي.
                        GlassPanel(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            shape = dialogCardShape()
                        ) {
                            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                Text(
                                    "الإجمالي عليه بعد كده",
                                    style = TextStyle(fontSize = TS.secondary, color = p.muted)
                                )
                                Text(
                                    money.owed(after),
                                    style = TextStyle(
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (after > 0) p.danger else p.ok
                                    ),
                                    modifier = Modifier.testTag("checkout_after")
                                )
                                Text(
                                    "عليه من قبل: " + money.owed(before),
                                    style = TextStyle(
                                        fontSize = TS.hero,
                                        fontWeight = FontWeight.Bold,
                                        color = p.text
                                    ),
                                    modifier = Modifier.testTag("checkout_before")
                                )
                                Spacer(Modifier.height(6.dp))
                                listOf(
                                    "السعر" to Fmt.money(round2(price + extraTotal)),
                                    "الخصم" to Fmt.money(discount),
                                    "المطلوب" to Fmt.money(totalDue),
                                    "المدفوع" to Fmt.money(paidNow)
                                ).forEach { (label, value) ->
                                    Row(
                                        Modifier.fillMaxWidth().padding(vertical = 1.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(label, style = TextStyle(fontSize = TS.meta, color = p.muted))
                                        Text(value, style = TextStyle(fontSize = TS.meta, color = p.text))
                                    }
                                }
                            }
                        }
                    }
                    Text("المبلغ المدفوع", style = TextStyle(fontSize = TS.fieldLabel, color = p.muted))
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = paidField,
                        onValueChange = { paidField = it; paidTouched = true; error = null },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                            .onFocusChanged { st ->
                                // تركيز على خانة متملّية = النص كله متحدد، فالكتابة تستبدل.
                                // ولو الدكتور مسحها، `paidTouched` خلاها مابترجعش تتملّى.
                                if (st.isFocused && !paidTouched && paidField.text.isNotEmpty()) {
                                    paidField = paidField.copy(selection = TextRange(0, paidField.text.length))
                                }
                            }
                            .testTag("checkout_paid")
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("طريقة الدفع", style = TextStyle(fontSize = TS.fieldLabel, color = p.muted))
                    FlowRow(
                        Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CheckoutMethods.forEach { m ->
                            if (m == method) Button(shape = dialogButtonShape(), onClick = { method = m }) {
                                Text(m.label, style = TextStyle(fontSize = TS.secondary), maxLines = 1, softWrap = false)
                            } else OutlinedButton(shape = dialogButtonShape(), onClick = { method = m }) {
                                Text(m.label, style = TextStyle(fontSize = TS.secondary), maxLines = 1, softWrap = false)
                            }
                        }
                    }
                    // ---- «الميعاد الجاي (متابعة)»: نفس قسم شاشة «خلص الحساب» في الصفحة
                    // (`ckFollowupHTML`، app.js:4089). فاضي = مفيش متابعة، والميعاد اللي في
                    // الخانة وقت «حفظ» هو اللي بيتحفظ.
                    if (canFu) {
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "الميعاد الجاي (متابعة)",
                            style = TextStyle(fontSize = TS.fieldLabel, fontWeight = FontWeight.Bold, color = p.text)
                        )
                        Text(
                            if (openFu != null)
                                "عنده متابعة قايمة يوم " + Fmt.date(openFu.due) + " — غيّرها من هنا أو سيبها زي ما هي."
                            else
                                "لو عايز متابعة، حدد الميعاد. لو سيبته فاضي، مفيش متابعة.",
                            style = TextStyle(fontSize = TS.secondary, color = p.muted)
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            shape = dialogFieldShape(),
                            value = fuText,
                            onValueChange = { fuText = it; fuClear = false; error = null },
                            singleLine = true,
                            label = { Text("تاريخ الميعاد الجاي", style = TextStyle(fontSize = TS.secondary)) },
                            placeholder = { Text("اختياري — يوم/شهر/سنة", style = TextStyle(fontSize = TS.secondary)) },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_followup_date")
                        )
                        FlowRow(
                            Modifier.padding(top = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            checkoutFollowUpDays.forEach { (days, label) ->
                                OutlinedButton(
                                    shape = dialogButtonShape(), onClick = {
                                    fuText = Fmt.date(today.plusDays(days.toLong()))
                                    fuClear = false
                                    error = null
                                }) {
                                    Text(label, style = TextStyle(fontSize = TS.secondary), maxLines = 1, softWrap = false)
                                }
                            }
                            OutlinedButton(
                                shape = dialogButtonShape(), onClick = {
                                fuText = ""
                                fuClear = openFu != null
                                error = null
                            }) {
                                Text(
                                    if (openFu != null) "إلغاء المتابعة القايمة" else "بدون متابعة",
                                    style = TextStyle(fontSize = TS.secondary), maxLines = 1, softWrap = false
                                )
                            }
                        }
                        val typedNow = Fmt.day(fuText)
                        Text(
                            when {
                                fuText.isNotBlank() && typedNow == null ->
                                    "التاريخ بالشكل ده: يوم/شهر/سنة مثال 16/12/2026"
                                typedNow != null -> "الميعاد الجاي " + Fmt.date(typedNow)
                                fuClear && openFu != null -> "المتابعة القايمة هتتلغي"
                                else -> "مفيش متابعة — الزيارة بتتسجل من غير ميعاد جديد"
                            },
                            style = TextStyle(fontSize = TS.secondary, color = p.muted)
                        )
                    }
                }
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onClose, modifier = Modifier.weight(1f)) { Text("إلغاء") }
                    Button(shape = dialogButtonShape(), onClick = { submit(false) }, modifier = Modifier.weight(2f)) { Text("حفظ") }
                }
            }
            }
        }
    }
}

/** LocalDate مش من أنواع الـ Bundle، فالـ saver بيديها تلات أرقام ويرجّعها. */
private val LocalDateSaver = androidx.compose.runtime.saveable.listSaver<LocalDate, Int>(
    save = { listOf(it.year, it.monthValue, it.dayOfMonth) },
    restore = { LocalDate.of(it[0], it[1], it[2]) }
)

/** طرق الدفع اللي شاشة «خلص» في التطبيق القديم بتعرضها (`BookingsTab.METHODS`). */
private val CheckoutMethods = listOf(
    PayMethod.CASH,
    PayMethod.INSTAPAY,
    PayMethod.VODAFONE_CASH,
    PayMethod.BANK
)

// ---------------------------------------------------------------- حجز جديد / تعديل

/**
 * فورم الحجز — نفس شاشة BookingFormActivity: مريض موجود أو جديد، خدمة اختيارية بسعرها
 * (وسعر خاص للمريض ده)، خصم، التاريخ والوقت، وملاحظات.
 *
 * «الحجز مش محتاج خدمة»: الفورم بيفتح من غير أي خدمة، ومكتوب مكانها إن من غير خدمة = كشف.
 * ولو اتحفظ من غير مريض ومن غير اسم، الرسالة «اختار مريض أو اكتب اسم مريض جديد» والفورم
 * بيفضل مكانه. زرار الحفظ بيتقفل أول ما يتضغط، فضغطتين ورا بعض مش بيعملوا حجزين.
 */
@OptIn(ExperimentalLayoutApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
internal fun BookingFormDialog(
    state: AppState,
    day: LocalDate,
    editing: Booking?,
    onClose: () -> Unit,
    onSaved: (String) -> Unit
) {
    val p = LocalPalette.current
    val context = LocalContext.current
    val canMoney = state.identity.can("accounts")
    val canBook = state.identity.can("book")
    val money = Money(state.repo)

    // الحقول بتفضل مع الدوران: الفورم ده اللي بيتكتب فيه اسم مريض جديد قدامه.
    // القيم اللي الفورم فتح عليها. الرجوع بيسأل بس لو الدكتور غيّر حاجة عنها —
    // فورم تعديل مفتوح ومش متلمس مش «بيانات مش محفوظة».
    val wasPatient = editing?.patientId
    val wasAddress = editing?.let { state.repo.patient(it.patientId)?.address } ?: ""
    val wasNotes = editing?.note ?: ""
    val wasService = editing?.serviceName ?: ""
    val wasPrice = editing?.let { if (it.price > 0) it.price.toLong().toString() else "" } ?: ""
    val wasDiscount = editing?.let { if (it.discount > 0) it.discount.toLong().toString() else "" } ?: ""
    val wasDate = editing?.date ?: day
    val wasHour = editing?.at?.atZone(zone())?.hour ?: 16
    val wasMinute = editing?.at?.atZone(zone())?.minute ?: 0
    var patientId by rememberSaveable { mutableStateOf(wasPatient) }
    var query by remember { mutableStateOf("") }
    var newName by rememberSaveable { mutableStateOf("") }
    var newPhone by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf(wasAddress) }
    var notes by rememberSaveable { mutableStateOf(wasNotes) }
    var serviceName by rememberSaveable { mutableStateOf(wasService) }
    var serviceId by rememberSaveable { mutableStateOf(editing?.serviceId ?: "") }
    var servicePrice by rememberSaveable { mutableStateOf(wasPrice) }
    var discountText by rememberSaveable { mutableStateOf(wasDiscount) }
    // التاريخ بيتحفظ مع الدوران برضه: الدكتور بيختار يوم، والشاشة تتدوّر، فيرجع
    // «النهاردة» من غير ما حاجة تقول إنه اتغير — ويأكد حجز في يوم تاني.
    var date by rememberSaveable(stateSaver = LocalDateSaver) { mutableStateOf(wasDate) }
    var hour by rememberSaveable { mutableStateOf(wasHour) }
    var minute by rememberSaveable { mutableStateOf(wasMinute) }
    var error by remember { mutableStateOf<String?>(null) }
    // المحاولة: معرّف السجل + الحارس. الاتنين بيتحفظوا مع الدوران، فدوسة تانية بعد
    // الدوران بتكتب نفس المستند بدل ما تعمل حجز تاني (المعرّف كان `newId` جوه الضغطة).
    val attempt = rememberWriteAttemptFor(editing?.id, "bk")

    // «فيه بيانات مش محفوظة»: مفتاح الرجوع و«إلغاء» مايرموش شغل الدكتور.
    // فورم فاضي بيقفل على طول، وفورم فيه أي إدخال بيسأل الأول: «قفل» ولا «كمّل».
    // قبل كده الرجوع كان بيمسح الفورم وكل اللي فيه من غير سؤال — مريض واقف
    // قدام الدكتور ومكتوب اسمه ورقمه، والدوسة الغلط بترجّع الصفحة.
    val guard = rememberDirtyGuard(
        wasPatient to patientId,
        "" to query,
        "" to newName,
        "" to newPhone,
        wasAddress to address,
        wasNotes to notes,
        wasService to serviceName,
        wasPrice to servicePrice,
        wasDiscount to discountText,
        wasDate to date,
        wasHour to hour,
        wasMinute to minute,
    )
    // **الرجوع بقى من مكان واحد.** الفورم بيسجّل نفسه مالك لمفتاح الرجوع وهو مفتوح،
    // فقرار التطبيق (`core/BackStep.kt`) مابينقلش الشاشة وهو على الشاشة — وده اللي كان
    // بيسيب الحوار فوق شاشة تانية (شبح). والنداء بيروح للحارس، مش لـ`onClose` مباشرة:
    // فورم فيه اسم ورقم بيسأل «فيه بيانات مش محفوظة» قبل ما يرمي اللي اتكتب.
    //
    // `rememberUpdatedState` مش رفاهية: `guard` بيتعمل من جديد مع كل إعادة رسم بقيمة
    // `dirty` الحالية، والقفل اللي بيمسك أول نسخة كان بيرد على فورم فاضي حتى بعد ما
    // يتكتب فيه — يعني يسأل غلط أو مايسألش خالص.
    val backOut by androidx.compose.runtime.rememberUpdatedState<() -> Unit> { guard.close(onClose) }
    androidx.compose.runtime.DisposableEffect(Unit) {
        state.modalBack = {
            backOut()
            true
        }
        onDispose { state.modalBack = null }
    }
    // ونفس الطريق لو الدوسة وصلت لنافذة الحوار نفسها (مش لنافذة النشاط).
    androidx.activity.compose.BackHandler(enabled = true) { backOut() }

    var saving by rememberSaveable { mutableStateOf(false) }
    var pickerOpen by rememberSaveable { mutableStateOf(false) }
    // منتقي التاريخ والوقت بتوعنا: منتقي أندرويد بيرسم اسم الشهر بلغة الجهاز
    // («26 ديسمبر 2026» / «Dec 26, 2026») و«PM» في منتقي الوقت — والشاشة اللي
    // بيقراها الدكتور لازم تكون أرقام + 12 ساعة بص/م.
    var dateOpen by rememberSaveable { mutableStateOf(false) }
    var timeOpen by rememberSaveable { mutableStateOf(false) }

    // الفورم بيفتح والمؤشر واقف في خانة اسم المريض: «حجز جديد» معناه ابدأ اكتب.
    // الاستنى إطار: الـFocusRequester بيرتبط بالخانة بعد أول رسم، والنداء قبله بيرمي
    // IllegalStateException ويطلع من غير تركيز.
    val nameFocus = remember { FocusRequester() }
    LaunchedEffect(editing?.id) {
        if (editing == null) {
            delay(120)
            runCatching { nameFocus.requestFocus() }
        }
    }

    val patient = patientId?.let { state.repo.patient(it) }
    val gross = amountOf(servicePrice)
    val discount = if (canMoney) maxOf(0.0, amountOf(discountText)) else 0.0
    val net = round2(maxOf(0.0, gross - discount))

    fun save() {
        if (saving) return
        if (!canBook) {
            state.refusal = refuse(
                Guards.PERMISSION,
                "مش ضمن صلاحياتك — الحجز صلاحية المدير. الدكتور بيقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات",
                "تمام",
                state.diag
            )
            return
        }
        val typedName = newName.trim()
        if (patientId == null && typedName.isEmpty()) {
            error = "اختار مريض أو اكتب اسم مريض جديد"
            return
        }
        // مريض جديد بالاسم: قبل ما نعمل ملف تاني، بندوّر على واحد موجود بنفس الاسم
        // المطبَّع (نفس المطابق اللي المنتقي بيستخدمه) أو بنفس الرقم.
        //
        // قبل كده `addPatient` كان بيتنادى على طول بمعرّف جديد، فكتابة اسم لمريض
        // موجود كانت بتعمل مستند مريض تاني: الزيارات والمدفوعات والدين بيتفرّقوا على
        // ملفين، والطابور يوري نفس الاسم مرتين. ده مش منع: بنختار الموجود ونقول له،
        // والحفظ التاني بيكمّل على نفس الملف — يعني لو فعلاً عايز مريض تاني بنفس
        // الاسم، الحفظ التاني بيعمله (بس بعد ما يقول له إن الاسم موجود).
        val typedPhone = newPhone.trim()
        val existing = if (typedName.isNotEmpty()) {
            state.repo.patientsForLookup().firstOrNull { cand ->
                patientMatches(typedName, cand.name, cand.phone) ||
                    (typedPhone.isNotEmpty() && cand.phone.trim() == typedPhone)
            }
        } else null
        if (existing != null && existing.id != patientId) {
            patientId = existing.id
            address = existing.address
            newName = ""
            newPhone = ""
            error = "المريض ده موجود: ${existing.name} — اتحدد بدل ما يتعمل ملف تاني. دوس حفظ تاني."
            return
        }
        if (!attempt.begin()) return
        saving = true
        // الاسم الجديد بيكسب على المريض المختار — مفيش حجز على المريض الغلط.
        val target: Patient? = if (typedName.isNotEmpty()) {
            state.repo.addPatient(
                Patient(
                    id = newId("pat"),
                    name = typedName,
                    phone = newPhone.trim(),
                    address = address.trim()
                )
            )
        } else {
            patient
        }
        if (target == null) {
            error = "المريض مش موجود — اختار مريض تاني"
            attempt.end()
            saving = false
            return
        }
        // العنوان اللي اتكتب في الحجز بيتحدّث في ملف المريض كمان — زي القديم.
        if (typedName.isEmpty() && address.trim().isNotEmpty() && address.trim() != target.address) {
            state.repo.updatePatient(target.copy(address = address.trim()))
        }
        val at = atOf(date, hour, minute)
        val booking = Booking(
            // معرّف المحاولة: كل كوميت للفورم ده بيكتب نفس الحجز.
            id = attempt.id,
            patientId = target.id,
            patientName = target.name,
            date = date,
            at = at,
            isFollowUp = editing?.isFollowUp ?: false,
            note = notes.trim(),
            serviceName = serviceName.trim(),
            serviceId = serviceId.trim(),
            price = net,
            discount = discount,
            serviceGross = gross,
            status = editing?.status ?: BookingStatus.BOOKED,
            cancelKind = editing?.cancelKind ?: ""
        )
        if (editing != null) {
            // **من غير صلاحية «الحسابات» الفلوس مابتتكتبش.** المساعد بياخد الحجز من نسخة
            // بلا فلوس (`BOOKING_BRIEF`)، فالسعر في إيده صفر — والحفظ العادي كان بيكتب
            // `price = 0` على الحجز الحقيقي ويشيل الخدمة من حساب المريض. `updateBooking`
            // بيبعت السعر والخصم والبنود؛ `updateBookingKeepingMoney` بيبعت اللي المساعد
            // شايفه بس (المريض، الميعاد، الخدمة، الملاحظات) وبيسيب فلوس المستند زي ما هي.
            val receipt = if (canMoney) state.repo.updateBooking(booking)
                else state.repo.updateBookingKeepingMoney(booking)
            if (receipt.state == WriteState.FAILED) {
                error = "التعديل متحفظش — جرّب تاني"
                attempt.end()
                saving = false
                return
            }
            onSaved("الحجز اتعدل")
        } else {
            state.repo.addBooking(booking)
            if (state.repo.bookings().none { it.id == booking.id }) {
                error = "الحجز متسجلش — جرّب تاني"
                attempt.end()
                saving = false
                return
            }
            onSaved("الحجز اتسجل")
        }
    }

    Dialog(onDismissRequest = { guard.close(onClose) }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        // نفس الزجاج: «حجز جديد» و«تعديل حجز» شاشة واحدة، والعنوان هو اللي بيتغيّر.
        Surface(Modifier.fillMaxSize(), color = Color.Transparent) {
            GlassBackdrop {
            // نفس عيب أندرويد ١٥: أزرار فورم الحجز تحت شريط التنقل.
            Column(Modifier.fillMaxSize().imePadding().screenEdgeInset()) {
                Column(
                    Modifier.weight(1f).verticalScroll(rememberKeptScroll("bookingsscreen:3")).padding(16.dp)
                        .semantics { testTagsAsResourceId = true }
                ) {
                    Text(
                        if (editing != null) "تعديل حجز" else "حجز جديد",
                        style = TextStyle(fontSize = TS.h2, fontWeight = FontWeight.Bold, color = p.text)
                    )
                    error?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, style = TextStyle(fontSize = TS.body, color = p.danger))
                    }
                    Spacer(Modifier.height(8.dp))

                    // ---------- المريض
                    Text("المريض", style = TextStyle(fontSize = TS.fieldLabel, color = p.muted))
                    Spacer(Modifier.height(6.dp))
                    if (patient != null) {
                        Text("المريض: " + patient.name, style = TextStyle(fontSize = TS.body, color = p.text))
                        val info = buildList {
                            if (patient.phone.isNotBlank()) add(patient.phone)
                            if (address.isNotBlank()) add(address)
                            if (canMoney) add(money.owed(money.balance(patient.id)))
                        }.joinToString(" · ")
                        if (info.isNotBlank()) Text(info, style = TextStyle(fontSize = TS.secondary, color = p.muted))
                        TextButton(onClick = { patientId = null; newName = ""; newPhone = "" }) {
                            Text("تغيير المريض", style = TextStyle(fontSize = TS.secondary))
                        }
                    } else {
                        OutlinedTextField(
                            shape = dialogFieldShape(),
                            value = query,
                            onValueChange = { query = it },
                            label = { Text("اختار مريض موجود", style = TextStyle(fontSize = TS.fieldLabel)) },
                            placeholder = { Text("ابحث بالاسم أو رقم الموبايل", style = TextStyle(fontSize = TS.input)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("booking_patient_search")
                        )
                        if (query.trim().isNotEmpty()) {
                            val q = query.trim()
                            // اختيار مريض للحجز: مش تصفح. اللي عنده «الحجز» بيحتاج
                            // يلاقي المريض بالاسم حتى لو معندوش «عرض المرضى».
                            val matches = state.repo.patientsForLookup()
                                .filter { patientMatches(q, it.name, it.phone) }
                                .take(5)
                            if (matches.isEmpty()) {
                                Text("مفيش مريض بالاسم ده — اكتبه تحت كمريض جديد", style = TextStyle(fontSize = TS.meta, color = p.muted))
                            }
                            matches.forEach { m ->
                                OutlinedButton(
                                    shape = dialogButtonShape(),
                                    onClick = {
                                        patientId = m.id
                                        address = m.address
                                        query = ""
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                ) {
                                    Text(
                                        m.name + " · " + m.phone + if (canMoney) " · " + money.owed(money.balance(m.id)) else "",
                                        style = TextStyle(fontSize = TS.secondary)
                                    )
                                }
                            }
                        }
                    }

                    // ---------- مريض جديد
                    // في التعديل والمريض متحدد، الحقول دي مش بتتقرا في الحفظ،
                    // فإظهارها كان بوعد إن الحجز هيتبدّل لمريض تاني وهو مش هيحصل.
                    if (editing == null || patientId == null) {
                    Spacer(Modifier.height(14.dp))
                    Text("أو مريض جديد", style = TextStyle(fontSize = TS.fieldLabel, color = p.muted))
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = newName,
                        onValueChange = { newName = it; error = null },
                        label = { Text("اسم المريض", style = TextStyle(fontSize = TS.fieldLabel)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().focusRequester(nameFocus).testTag("booking_new_name")
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = newPhone,
                        onValueChange = { newPhone = it },
                        label = { Text("الموبايل", style = TextStyle(fontSize = TS.fieldLabel)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("العنوان (اختياري)", style = TextStyle(fontSize = TS.fieldLabel)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (newName.trim().isNotEmpty() && patientId != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "الحجز هيتسجل لمريض جديد: " + newName.trim(),
                            style = TextStyle(fontSize = TS.secondary, fontWeight = FontWeight.Bold, color = p.warn)
                        )
                    }
                    }

                    // ---------- الخدمات
                    Spacer(Modifier.height(14.dp))
                    Text("الخدمات (اختياري)", style = TextStyle(fontSize = TS.fieldLabel, color = p.muted))
                    Spacer(Modifier.height(6.dp))
                    if (serviceName.isNotBlank()) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(serviceName, style = TextStyle(fontSize = TS.body, color = p.text), modifier = Modifier.weight(1f))
                            if (canMoney) OutlinedTextField(
                                shape = dialogFieldShape(),
                                value = servicePrice,
                                onValueChange = { servicePrice = it },
                                label = { Text("السعر", style = TextStyle(fontSize = TS.fieldLabel)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(110.dp)
                            )
                            TextButton(onClick = { serviceName = ""; serviceId = ""; servicePrice = "" }) {
                                Text("مسح", style = TextStyle(fontSize = TS.secondary, color = p.danger))
                            }
                        }
                    }
                    OutlinedButton(
                        shape = dialogButtonShape(),
                        onClick = { pickerOpen = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) {
                        Text(
                            "+ ضيف خدمة",
                            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = p.primaryDark)
                        )
                    }

                    // ---------- الخصم والإجمالي (لـ«الحسابات» بس)
                    if (canMoney) {
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(
                            shape = dialogFieldShape(),
                            value = discountText,
                            onValueChange = { discountText = it },
                            label = { Text("خصم (اختياري)", style = TextStyle(fontSize = TS.fieldLabel)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "الإجمالي بعد الخصم: " + Fmt.money(net),
                            style = TextStyle(fontSize = TS.h2, fontWeight = FontWeight.Bold, color = p.text)
                        )
                    }

                    // ---------- الميعاد
                    Spacer(Modifier.height(14.dp))
                    Text("الميعاد", style = TextStyle(fontSize = TS.fieldLabel, color = p.muted))
                    Spacer(Modifier.height(6.dp))
                    // زرارين التاريخ والوقت في صف ثابت: `SmallButton` بيكتب سطر واحد
                    // (`maxLines = 1, softWrap = false`)، فعند 2.0 الأول بياخد الصف كله
                    // والتاني بيتقصّ من غير نقط. `FlowRow` بينزل التاني سطر لوحده.
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SmallButton("التاريخ: " + Fmt.date(date), "booking_date") { dateOpen = true }
                        SmallButton("الوقت: " + Fmt.time(atOf(date, hour, minute)), "booking_time") { timeOpen = true }
                    }

                    // ---------- ملاحظات
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("ملاحظات (اختياري)", style = TextStyle(fontSize = TS.fieldLabel)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // «إلغاء» جنب «حفظ» بتتضرب بالغلط، واللي هيضيع اسم ورقم وموعد مريض
                    // واقف قدام الدكتور. نفس السؤال بتاع الرجوع.
                    TextButton(onClick = { guard.close(onClose) }, modifier = Modifier.weight(1f)) { Text("إلغاء") }
                    Button(shape = dialogButtonShape(), onClick = { save() }, modifier = Modifier.weight(2f), enabled = !saving) {
                        Text(if (editing != null) "حفظ التعديل" else "حفظ الحجز")
                    }
                }
            }
            }
        }
    }

    if (dateOpen) {
        NumericDateDialog(
            initial = date,
            onClose = { dateOpen = false },
            onPick = { picked -> date = picked; dateOpen = false }
        )
    }
    if (timeOpen) {
        TwelveHourTimeDialog(
            hour24 = hour,
            minute = minute,
            onClose = { timeOpen = false },
            onPick = { h, mm -> hour = h; minute = mm; timeOpen = false }
        )
    }

    // الحوار ده بعد الفورم في الشجرة، فبيظهر فوقه — مش تحته.
    UnsavedChangesDialog(guard) { onClose() }

    if (pickerOpen) {
        ServicePickerDialog(
            state = state,
            canMoney = canMoney,
            onClose = { pickerOpen = false },
            onPick = { id, name, price ->
                serviceId = id
                serviceName = name
                servicePrice = if (price > 0) price.toLong().toString() else ""
                pickerOpen = false
            }
        )
    }
}

/** اختيار الخدمة من قايمة الأسعار أو خدمة بسعر مخصص — زي «اختار الخدمة» في القديم. */
@Composable
internal fun ServicePickerDialog(
    state: AppState,
    canMoney: Boolean,
    onClose: () -> Unit,
    onPick: (String, String, Double) -> Unit
) {
    var customName by remember { mutableStateOf("") }
    var customPrice by remember { mutableStateOf("") }
    val services = state.repo.services().filter { it.active }
    GlassAlertDialog(
        onDismissRequest = onClose,
        title = { Text("اختار الخدمة") },
        text = {
            // **مفيش تمرير هنا** — نفس كراش حوار الصلاحيات: الحوار بيتحرك لوحده
            // (`Glass.kt:453`)، والتمرير جوه التمرير بيقفل التطبيق عند الفتح.
            Column {
                services.forEach { s ->
                    OutlinedButton(
                        shape = dialogButtonShape(),
                        onClick = { onPick(s.id, s.name, s.price) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    ) {
                        Text(
                            if (canMoney) s.name + " · " + Fmt.money(s.price) else s.name,
                            style = TextStyle(fontSize = TS.secondary)
                        )
                    }
                }
                if (services.isEmpty()) Text("مفيش خدمات في قايمة الأسعار لسه.", style = TextStyle(fontSize = TS.meta))
                Spacer(Modifier.height(8.dp))
                Text("خدمة بسعر مخصص (اكتب الاسم)", style = TextStyle(fontSize = TS.fieldLabel, color = LocalPalette.current.muted))
                OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = customName,
                    onValueChange = { customName = it },
                    label = { Text("اسم الخدمة", style = TextStyle(fontSize = TS.fieldLabel)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (canMoney) OutlinedTextField(
                    shape = dialogFieldShape(),
                    value = customPrice,
                    onValueChange = { customPrice = it },
                    label = { Text("السعر", style = TextStyle(fontSize = TS.fieldLabel)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                shape = dialogButtonShape(),
                enabled = customName.trim().isNotEmpty(),
                onClick = { onPick("", customName.trim(), if (canMoney) amountOf(customPrice) else 0.0) }
            ) { Text("إضافة") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}

/**
 * منتقي تاريخ بالأرقام: يوم / شهر / سنة، وتحته التاريخ اللي هيتحفظ مكتوب زي ما
 * هيظهر («26/12/2026»). مفيش أسماء شهور ومفيش لغة جهاز، ومفيش تقويم بيرسم الشهر.
 */
@Composable
internal fun NumericDateDialog(
    initial: LocalDate,
    onClose: () -> Unit,
    onPick: (LocalDate) -> Unit
) {
    val p = LocalPalette.current
    var d by remember { mutableStateOf(Fmt.two(initial.dayOfMonth)) }
    var m by remember { mutableStateOf(Fmt.two(initial.monthValue)) }
    var y by remember { mutableStateOf(initial.year.toString()) }
    val parsed = Fmt.day(d + "/" + m + "/" + y)
    GlassAlertDialog(
        onDismissRequest = onClose,
        title = { Text("التاريخ", style = TextStyle(fontSize = TS.h2, fontWeight = FontWeight.Bold, color = p.text)) },
        text = {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = d, onValueChange = { v -> d = v.filter { it.isDigit() }.take(2) },
                        label = { Text("يوم") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("pick_day")
                    )
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = m, onValueChange = { v -> m = v.filter { it.isDigit() }.take(2) },
                        label = { Text("شهر") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("pick_month")
                    )
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = y, onValueChange = { v -> y = v.filter { it.isDigit() }.take(4) },
                        label = { Text("سنة") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.4f).testTag("pick_year")
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    if (parsed != null) "التاريخ: " + Fmt.date(parsed)
                    else "التاريخ بالأرقام: يوم / شهر / سنة",
                    style = TextStyle(fontSize = TS.secondary, color = if (parsed != null) p.text else p.danger)
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(shape = dialogButtonShape(), onClick = { onPick(LocalDate.now()) }, modifier = Modifier.testTag("pick_today")) {
                        Text("النهاردة", style = TextStyle(fontSize = TS.secondary))
                    }
                    OutlinedButton(shape = dialogButtonShape(), onClick = { onPick(LocalDate.now().plusDays(1)) }, modifier = Modifier.testTag("pick_tomorrow")) {
                        Text("بكرة", style = TextStyle(fontSize = TS.secondary))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { parsed?.let(onPick) }, enabled = parsed != null, modifier = Modifier.testTag("pick_ok")) {
                Text("تم")
            }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}

/**
 * منتقي وقت 12 ساعة: ساعة 1..12 ودقيقة، وزرار ص/م. المعاينة تحت بتكتب الوقت
 * بنفس `Fmt.time` اللي الشاشة هتستخدمه، فاللي في المعاينة هو اللي هيتحفظ.
 */
@Composable
internal fun TwelveHourTimeDialog(
    hour24: Int,
    minute: Int,
    onClose: () -> Unit,
    onPick: (Int, Int) -> Unit
) {
    val p = LocalPalette.current
    var hh by remember { mutableStateOf((if (hour24 % 12 == 0) 12 else hour24 % 12).toString()) }
    var mm by remember { mutableStateOf(Fmt.two(minute)) }
    var pm by remember { mutableStateOf(hour24 >= 12) }
    // على تليفونه (ar-EG) الكيبورد بيكتب ٠-٩، و`toIntOrNull` على «٠٤» بيرجع null،
    // فالساعة تبقى غير صالحة وهو بيكتب رقم صحيح. التطبيع الأول، والقراية بعده.
    val hhLatin = Fmt.latinDigits(hh)
    val mmLatin = Fmt.latinDigits(mm)
    val h = hhLatin.toIntOrNull()
    val mi = mmLatin.toIntOrNull()
    val ok = h != null && h in 1..12 && mi != null && mi in 0..59
    val out24 = if (!ok) 0 else (if (h == 12) 0 else h!!) + (if (pm) 12 else 0)
    val preview = if (ok) Fmt.time(
        LocalDate.now().atTime(out24, mi!!).atZone(java.time.ZoneId.systemDefault()).toInstant()
    ) else ""
    GlassAlertDialog(
        onDismissRequest = onClose,
        title = { Text("الوقت", style = TextStyle(fontSize = TS.h2, fontWeight = FontWeight.Bold, color = p.text)) },
        text = {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = hh, onValueChange = { v -> hh = v.filter { it.isDigit() }.take(2) },
                        label = { Text("الساعة") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("pick_hour")
                    )
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = mm, onValueChange = { v -> mm = v.filter { it.isDigit() }.take(2) },
                        label = { Text("الدقيقة") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("pick_minute")
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(shape = dialogButtonShape(), onClick = { pm = false }, modifier = Modifier.testTag("pick_am")) {
                        Text("ص", style = TextStyle(fontWeight = if (!pm) FontWeight.Bold else FontWeight.Normal, color = if (!pm) p.primaryDark else p.muted))
                    }
                    OutlinedButton(shape = dialogButtonShape(), onClick = { pm = true }, modifier = Modifier.testTag("pick_pm")) {
                        Text("م", style = TextStyle(fontWeight = if (pm) FontWeight.Bold else FontWeight.Normal, color = if (pm) p.primaryDark else p.muted))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    if (ok) "الوقت: " + preview else "الساعة 1..12 والدقيقة 0..59",
                    style = TextStyle(fontSize = TS.secondary, color = if (ok) p.text else p.danger)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (ok) onPick(out24, mi!!) }, enabled = ok, modifier = Modifier.testTag("pick_ok")) {
                Text("تم")
            }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("إلغاء") } }
    )
}
