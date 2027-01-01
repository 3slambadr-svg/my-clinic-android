package com.drbadr.myclinic.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drbadr.myclinic.core.Ar
import com.drbadr.myclinic.core.ClinicRepo
import com.drbadr.myclinic.core.Fmt
import com.drbadr.myclinic.core.IdentityState
import com.drbadr.myclinic.core.Money
import com.drbadr.myclinic.core.PayMethod
import com.drbadr.myclinic.core.Payment
import com.drbadr.myclinic.core.patientMatches
import com.drbadr.myclinic.core.newId
import com.drbadr.myclinic.core.paymentRefusal
import com.drbadr.myclinic.core.Role
import com.drbadr.myclinic.core.WriteReceipt
import com.drbadr.myclinic.core.WriteState
import com.drbadr.myclinic.core.can
import com.drbadr.myclinic.core.isReady
import com.drbadr.myclinic.core.loadError
import com.drbadr.myclinic.core.couldNotRead
import com.drbadr.myclinic.core.stampForEntry
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.delay

/** عدد الصفوف في الصفحة الواحدة من قايمة المدفوعات (٢/١). */
private const val PAGE_SIZE = 40

/**
 * المدفوعات — SPEC 4.6 و5.9.
 *
 * فوق: تحصيل النهاردة وتحصيل الشهر (مبلغ وعدد). تحت: قايمة المدفوعات: التاريخ، المريض،
 * المبلغ، الطريقة، الملاحظة، ومين سجّلها، وحالة الكتابة.
 *
 * الدفعة تتربط بخدمة (زيارة لسه عليها باقي) أو تتسجل على الحساب / متابعة من غير خدمة
 * جديدة — زي `PaymentsTab.payment`. المبلغ لازم أكبر من صفر، وممنوع دفعة صفر.
 * كل الأرقام من `Money` — الشاشة مابتجمعش مبالغ بنفسها.
 */
@Composable
fun PaymentsScreen(state: AppState) {
    // التطبيق القديم بيفتح الشاشة للمساعد ويكتب السطر ده، مابيرفضش من الباب:
    // نفس الأمان، ونفس اللي هو متعوّد عليه.
    if (!state.identity.can("accounts")) {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            PaymentBox {
                Text("الفلوس دي صلاحية المدير", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    "المدفوعات والمبالغ مش بتظهر للمساعدين — نفس قاعدة صفحة الويب.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        return
    }

    val money = Money(state.repo)
    val today = rememberToday()
    // فتح الحوار بيتحفظ مع الدوران: remember عادي كان بيقفل الحوار عند
    // تدوير الجهاز، والدكتور بيدوّر تليفونه وهو بيكتب مبلغ.
    var showNew by rememberSaveable { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableStateOf(0) }
    var checks by remember { mutableStateOf(0) }
    var deleting by remember { mutableStateOf<Pair<String, String>?>(null) }

    val ready = state.repo.isReady()
    val failed = state.repo.loadError()
    // «مفيش نت ومفيش حاجة محفوظة» مش «بيتم التحميل»: القايمة الفاضية في الحالة دي
    // معناها إننا ماقرأناش، مش إن العيادة فاضية.
    val couldNotRead = state.repo.couldNotRead()
    val todayTotals = remember(state.revision, refresh) { money.collectedOn(today) }
    val monthTotals = remember(state.revision, refresh) { money.collectedThisMonth(today) }
    // **السطور من الدفعات، مش من المرضى.** كانت `patients().flatMap { paymentsOf(...) }`،
    // و`patients()` بترجع فاضية لما القراية تفشل بكاش فاضي — فدفعة في الطابور مالهاش
    // سطر خالص وهي على الجهاز، والدكتور يسجلها تاني. الاسم بيتجاب من ملف المريض،
    // ولو الملف نفسه مش مقروء السطر بيقول «—» بدل ما يختفي.
    // **خريطة مرضى مرة واحدة** (١/١، نفس إصلاح الشاشة المتثيمة): `repo.patient(id)`
    // لفة كاملة على المرضى، وكانت بتتنادى مرة لكل دفعة على الـmain thread.
    val rows = remember(state.revision, refresh) {
        val byId = state.repo.patients().associateBy { it.id }
        state.repo.payments()
            .map { pay -> byId[pay.patientId] to pay }
            .sortedByDescending { (_, pay) -> pay.at }
    }

    // **حالة الكتابة لكل السطور بنداء واحد** (٢/١). كانت `writeStateOf` بتتنادى مرة لكل
    // صف **جوه الرسم**، وكل نداء بيفك تشفير الطابور مرتين (`pendingIds` + `pendingDeletes`):
    // ١٢٠ دفعة = ~٢٤٠ قراية و~٤٨٠ فك تشفير Keystore على الـmain thread وانت بتفتح
    // الشاشة، وبتتكرر مع كل رسمة. الخريطة بتتحسب مرة واحدة لكل تغيير، والصفوف بتقرا منها.
    val writeStates = remember(state.revision, refresh, checks) {
        writeStatesOf(state.repo, "payments", rows.map { it.second.id })
    }
    // كم صف معروض دلوقتي — ٤٠ في المرة.
    var shown by rememberSaveable { mutableStateOf(PAGE_SIZE) }

    // الكتابة اللي لسه في الطابور بتتراجع كام مرة محدودة بعد الحفظ، وبعدها الشاشة بتسيب
    // الحالة زي ما هي لحد «تحديث». ده مش poll في الخلفية: بيقف لوحده بعد 6 مرات.
    LaunchedEffect(refresh, checks) {
        val pending = rows.count { (_, pay) -> writeStates[pay.id] != WriteState.ACKED }
        if (pending > 0 && checks < 6) {
            delay(2500)
            checks++
            refresh++
        }
    }

    // علامة على الحاوية: الفحص بيسحب اللستة نفسها لحد الصف، مش الصف لوحده.
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberKeptScroll("paymentsscreen:1")).screenBottomInset()
            .padding(bottom = 12.dp).testTag("payments_list")
    ) {
        if (message != null) {
            PaymentBox {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(message ?: "", style = MaterialTheme.typography.bodyLarge)
                    TextButton(onClick = { message = null }) { Text("تمام") }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showNew = true }, modifier = Modifier.weight(1f)) { Text("+ دفعة") }
            OutlinedButton(onClick = { state.open(Route.Reports) }, modifier = Modifier.weight(1f)) { Text("التقرير") }
            OutlinedButton(onClick = { refresh++ }, modifier = Modifier.weight(1f)) { Text("تحديث") }
        }

        PaymentBox {
            Text("تحصيل النهاردة", style = MaterialTheme.typography.titleMedium)
            Text(
                if (ready) money.text(todayTotals.collected) else "…",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(if (ready) Ar.payments(todayTotals.payments) else "…", style = MaterialTheme.typography.bodyMedium)
        }
        PaymentBox {
            Text("تحصيل الشهر", style = MaterialTheme.typography.titleMedium)
            Text(
                if (ready) money.text(monthTotals.collected) else "…",
                style = MaterialTheme.typography.titleLarge
            )
            Text(if (ready) Ar.payments(monthTotals.payments) else "…", style = MaterialTheme.typography.bodyMedium)
        }

        PaymentBox {
            // العدّاد بيعدّ الدفعات اللي **فلوس** بس: الملغاة سطرها ظاهر تحت ومعلّم
            // «ملغاة»، ومابتدخلش في العدّاد ولا في المجموع (طلب ٢٩/١٢).
            Text(
                Ar.paymentsRecorded(rows.count { !it.second.isVoided }),
                style = MaterialTheme.typography.titleMedium
            )
            if (!ready || couldNotRead) {
                Text(
                    when {
                        failed != null -> "البيانات ما اتحمّلتش من السحابة.\nاتأكد من النت وجرّب تاني."
                        couldNotRead -> "مفيش نت ومفيش حاجة محفوظة على التليفون.\nاتأكد من النت وجرّب تاني."
                        else -> "بيتم التحميل…"
                    },
                    style = MaterialTheme.typography.bodyLarge
                )
                if (failed != null || couldNotRead) TextButton(onClick = { refresh++ }) { Text("جرّب تاني") }
                // الشغل اللي في الطابور بيتعرض **تحت** سطر الخطأ، مش بدله: السطر بيقول
                // الحقيقة الكاملة (الباقي ما وصلش)، والسطور هي اللي هو عمله فعلاً ولسه
                // على تليفونه. قبل كده التحميل الفاشل كان بيمسح الشاشة كلها، والدفعة
                // اللي في الطابور تختفي وهي على الجهاز — ويسجلها تاني.
                if (rows.isNotEmpty()) Text(
                    "اللي مستني يتبعت — لسه ما وصلش للسحابة",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                )
            } else if (rows.isEmpty()) {
                Text("مفيش دفعات مسجلة", style = MaterialTheme.typography.bodyLarge)
            }
            // السطور بتترسم في الحالتين: سطر التحميل الفاشل مابقاش بيبلعها.
            if (rows.isNotEmpty()) {
                // مجمّعة يوم بيوم زي القديم: سطر اليوم، وتحته دفعاته.
                // **٤٠ في المرة** (٢/١): نفس سبب الشاشة المتثيمة — ١٢٠ صف في أول فريم.
                var lastDay = ""
                rows.take(shown).forEach { (patient, pay) ->
                    val day = Fmt.date(pay.at)
                    if (day != lastDay) {
                        lastDay = day
                        Text(
                            day,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                    }
                    // **الصف لازم يبقى له حجم على أي شاشة.** الحد الأدنى 48dp بيخلّي
                    // الصف بأبعاد حقيقية على أصغر شاشة (ونفس مقاس أي سطر بيتداس).
                    // والعلامة جوه نفس بلوك الـsemantics: `Modifier.testTag` بلوك
                    // semantics لوحده على نفس الـlayout، و`onNodeWithTag` بيقرا الشجرة
                    // المدمجة — ففصلهم بيسيب سؤال «العلامة على العقدة اللي بتتقاس ولا
                    // على عقدة تانية». بلوك واحد بيقفل السؤال من غير أي تغيير في الرسم.
                    val queuedNow = (writeStates[pay.id] ?: writeStateOf(state.repo, "payments", pay.id)) != WriteState.ACKED
                    Column(
                        Modifier.fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(vertical = 5.dp)
                            .semantics(mergeDescendants = true) {
                                if (queuedNow) testTag = "queued_row"
                            }
                    ) {
                        // **المبلغ ليه مكانه على أي خط وأي عرض — والاسم هو اللي يتنازل.**
                        //
                        // `Row` بيقيس الأولاد بالترتيب: اللي مالوش `weight` بيتقاس الأول
                        // بالعرض اللي فاضل، واللي ليه `weight` بيتقاس بعده. الصف ده كان
                        // من غير `weight` خالص، فالاسم (اللي مالوش weight) بيتقاس الأول
                        // وياخد اللي هو عايزه، والمبلغ بيتقاس بـ**صفر** اللي فاضل —
                        // صف من غير فلوس، وده أسوأ حاجة على شاشة فلوس.
                        //
                        // `weight(1f)` على الاسم بيخلّي المبلغ يتقاس **الأول** بالعرض
                        // الكامل، فالاسم مايقدرش ياخد منه حاجة أبداً — مش «غالباً» ولا
                        // «على 2.0» بس.
                        //
                        // و`fill = false` مقصودة: الاسم بياخد قدّ اللي هو محتاجه لما
                        // يبقى فاضل مكان (نفس الشكل بالحرف على الخط العادي)، وبس يبقى
                        // هو اللي بيتقصّر (وبيلفّ سطر زيادة) لما مايفضلش.
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                patient?.name ?: "—",
                                Modifier.weight(1f, fill = false),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(8.dp))
                            // العلامة على صندوق حوالين المبلغ: الفحص بيقيس عرض المبلغ
                            // نفسه، مش عرض الصف. وبيقراها من الشجرة **غير المدمجة**
                            // (`useUnmergedTree`)، لأن الصف عنده `mergeDescendants` فالتاج
                            // ده بيختفي من الشجرة المدمجة و`onNodeWithTag` مابتلاقيهوش.
                            Box(Modifier.testTag("row_amount")) {
                                // الملغاة بلون خفيف: الرقم مكتوب ومعلّم، ومش داخل في
                                // «تحصيل النهاردة» ولا في مجموع الشهر.
                                MoneyText(
                                    money,
                                    money.piasters(pay.amount),
                                    if (pay.isVoided) MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Text(
                            Fmt.dateTime(pay.at) + " · " + pay.method.label +
                                " · سجّلها: " + pay.recordedBy.ifBlank { "—" } +
                                if (pay.isVoided) " · ملغاة" else "",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (pay.note.isNotBlank()) {
                            Text(pay.note, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            PaymentWriteLine(state, pay.id, onRetry = { state.bumpRevision(); refresh++ })
                            // المسح بصلاحية `delete`، وبيسأل الأول، وبيرجع المبلغ للحساب في نفس اللحظة.
                            if (state.identity.can("delete")) {
                                TextButton(onClick = { deleting = pay.id to (patient?.name ?: "—") }) {
                                    Text("مسح", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                    HorizontalDivider()
                }
                if (rows.size > shown) {
                    TextButton(onClick = { shown += PAGE_SIZE }, modifier = Modifier.fillMaxWidth()) {
                        Text("عرض دفعات أقدم (" + (rows.size - shown) + ")")
                    }
                }
            }
        }
    }

    val pendingDelete = deleting
    if (pendingDelete != null) {
        GlassAlertDialog(
            destructive = true,
            onDismissRequest = { deleting = null },
            title = { Text("مسح الدفعة") },
            text = {
                Text(
                    "الدفعة هتتشال من حساب " + pendingDelete.second + ". متأكد؟",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                Button(
                    shape = dialogButtonShape(), onClick = {
                    val receipt = state.repo.deletePayment(pendingDelete.first)
                    deleting = null
                    state.bumpRevision()
                    refresh++
                    // ممنوع نقول «اتمسحت» قبل ما السطر يختفي فعلًا من المرآة:
                    // مستودع مابيمسحش بيرجع إيصال، والسطر بيفضل مكانه.
                    val stillThere = state.repo.patients().any { p ->
                        state.repo.paymentsOf(p.id).any { it.id == pendingDelete.first }
                    }
                    message = when {
                        stillThere -> "الدفعة ماتمسحتش — المستودع مارجعش تأكيد المسح"
                        receipt.state == WriteState.ACKED -> "الدفعة اتمسحت"
                        else -> "اتمسحت من الجهاز — والمسح مستني يتبعت"
                    }
                }) { Text("احذف") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("إلغاء") } }
        )
    }

    if (showNew) {
        PaymentDialog(
            state = state,
            presetPatientId = null,
            onDismiss = { showNew = false },
            onSaved = { msg ->
                showNew = false
                refresh++
                message = msg
            }
        )
    }
}

@Composable
private fun PaymentBox(content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) { Column(Modifier.padding(14.dp)) { content() } }
}

/**
 * حالة كتابة الدفعة على السطر نفسه: «اتحفظ» / «هيتبعت لما النت يرجع» / «متحفظش، جرّب تاني».
 * ممنوع السطر يقول محفوظ قبل ما السحابة تأكد، وممنوع يختفي وهو لسه في الطابور.
 */
@Composable
internal fun PaymentWriteLine(state: AppState, paymentId: String, onRetry: () -> Unit = {}) {
    val write = writeStateOf(state.repo, "payments", paymentId)
    // **التعارض قبل أي حالة تانية** (قراره ٢٩/١٢): الدفعة اللي ليها تعارض مابتقولش
    // «هتتبعت» ولا «خلصت» — بتقول إن فيه سؤال مستني قراره، والصف بيفضل كده لحد ما يجاوب.
    // قراية `revision` بتخلي الصف يتمرّس لما الطابور يتغيّر — من غيرها العلم بيتغيّر
    // والصف بيفضل على كلامه القديم (ده اللي حصل على الجهاز).
    val rev = state.revision
    val conflicted = com.drbadr.myclinic.core.PaymentConflicts
        .all(androidx.compose.ui.platform.LocalContext.current)
        .any { it.paymentId == paymentId }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // **القرص رفض الكتابة**: ممنوع الصف يقول «مستني يتبعت» والطابور مش على الجهاز.
        // ده كان أسوأ حالة في التطبيق: الدكتور يقفل ويحسب الدفعة محفوظة وهي مش موجودة.
        val diskFailed = com.drbadr.myclinic.core.Outbox.lastPersistFailed &&
            write != WriteState.ACKED
        Text(
            when {
                conflicted -> "متعارضة — راجع"
                diskFailed -> "الكتابة على التليفون فشلت — راجع مساحة الجهاز"
                else -> writeLabel(write)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (conflicted || diskFailed) MaterialTheme.colorScheme.error else when (write) {
                WriteState.ACKED -> MaterialTheme.colorScheme.onSurface
                WriteState.QUEUED -> MaterialTheme.colorScheme.primary
                WriteState.FAILED -> MaterialTheme.colorScheme.error
            }
        )
        // «جرّب تاني» بيبعت نفس المعرّف، والمرآة بتستبدل بالسطر مش بتضيف سطر تاني.
        if (write == WriteState.FAILED) {
            TextButton(onClick = {
                state.repo.retryWrite("payments", paymentId)
                onRetry()
            }) { Text("جرّب تاني", style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

/**
 * حوار «+ دفعة»: المريض (بحث بالاسم أو الرقم)، المبلغ (بيبدأ بالباقي عليه، وفاضي لو مسدد)،
 * التاريخ، الطريقة، ملاحظة. المبلغ لازم أكبر من صفر، ومفيش دفعة من غير مريض (SPEC 4.6).
 */
@OptIn(ExperimentalLayoutApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
internal fun PaymentDialog(
    state: AppState,
    presetPatientId: String?,
    onDismiss: () -> Unit,
    onSaved: (String) -> Unit
) {
    val money = Money(state.repo)
    val focus = LocalFocusManager.current
    // الحوار بيقفل نفسه لما الحفظ ينجح، مش بس لما الشاشة اللي فوقه تقرر: الحفظ اللي رجع
    // «اتسجلت» أو «في الطابور» معناه إن شغل الحوار خلص، ومايفضلش مفتوح يخليه يدوس تاني.
    var closedAfterSave by rememberSaveable { mutableStateOf(false) }
    // حقول الحوار بتفضل مع الدوران. من غير rememberSaveable كان اللي بيكتبه
    // الدكتور بيضيع لما الشاشة تتدوّر أو الكيبورد يقلبها — في نص إدخال دفعة.
    var query by rememberSaveable { mutableStateOf("") }
    var patientId by rememberSaveable { mutableStateOf(presetPatientId) }
    var amountText by rememberSaveable { mutableStateOf("") }
    // اليوم اللي الحوار فتح عليه. الخانة بتتولد «النهاردة» وبتتحفظ مع الدوران،
    // فاليوم ده كمان بيتحفظ: لو الحفظ حصل بعد نص الليل والخانة لسه عليه، الحركة
    // بتتسجل على اليوم الجديد (`stampForEntry`) بدل ما ترجع ليوم فات.
    val openedOn = rememberSaveable { LocalDate.now().toString() }
    var dateText by rememberSaveable { mutableStateOf(Fmt.date(LocalDate.parse(openedOn))) }
    var method by remember { mutableStateOf(PayMethod.CASH) }
    var note by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    // الحفظ شغال: الضغطة التانية على «احفظ» وهي شغالة كانت بتسجل دفعة تانية،
    // لأن closedAfterSave بيتقرا وقت التركيب وبيتظبط في آخر save.
    // العلم بيتحفظ مع الدوران: remember عادي بيتبخر مع نفس الدوران اللي بيعيد
    // بناء الحوار، فيبقى الحارس اتشال في نص الكتابة.
    // المحاولة: معرّف الدفعة + الحارس، الاتنين مع الدوران. المعرّف كان بيتولد جوه
    // `recordPayment` وقت الضغط، فكل دوسة كانت بتاخد دفعة بمعرّف جديد.
    val attempt = rememberWriteAttempt("pay")
    var saving by rememberSaveable { mutableStateOf(false) }

    val patient = patientId?.let { state.repo.patient(it) }

    // «خدمة / متابعة» زي القديم (`PaymentsTab.java:441`): الدفعة تتربط بزيارة لسه عليها باقي،
    // أو تتسجل على الحساب. الافتراضي خدمة لو فيه زيارة عليها باقي، ومتابعة لو المريض في
    // متابعة أصلًا. كل الأرقام من `Money` — الشاشة مابتجمعش مبالغ بنفسها.
    val unpaidVisits = patientId?.let { money.unpaidVisits(it) } ?: emptyList()
    val inFollowup = patientId != null && state.repo.followUps()
        .any { it.patientId == patientId && !it.done && !it.cancelled }
    var serviceMode by remember(patientId) {
        mutableStateOf(patientId != null && !inFollowup && unpaidVisits.isNotEmpty())
    }
    var visitId by remember(patientId) { mutableStateOf(unpaidVisits.firstOrNull()?.id ?: "") }

    if (!state.identity.can("accounts")) {
        GlassAlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("دفعة جديدة") },
            text = { Text("الحساب ده مش مسموح له بتسجيل دفعة. الدكتور يقدر يفعّل «الحسابات» من الإعدادات ← المستخدمين والصلاحيات.") },
            confirmButton = { Button(shape = dialogButtonShape(), onClick = onDismiss) { Text("تمام") } }
        )
        return
    }

    if (closedAfterSave) return

    fun save() {
        if (saving) return
        // الترتيب زي ترتيب الخانات: المريض الأول، وبعدين التاريخ، وبعدين المبلغ.
        if (patientId == null) {
            error = "اختار المريض"
            return
        }
        val date = paymentDateOf(dateText)
        if (date == null) {
            error = "التاريخ مش مفهوم — اكتبه زي 16/12/2026"
            return
        }
        // كل حالة ليها جملتها: «مفيش مبلغ» ≠ «مبلغ صفر» ≠ «مبلغ بالسالب».
        val raw = amountText.trim()
        val amount = payAmountOf(raw)
        val problem = when {
            raw.isEmpty() -> "اكتب المبلغ"
            amount == 0.0 -> "المبلغ لازم أكبر من صفر"
            amount < 0.0 -> "المبلغ بالسالب مش دفعة — اكتب مبلغ موجب"
            !Money.isValidAmount(amount) -> "المبلغ أكبر من " + Money.textOf(Money.MAX_PIAASTERS) + " — راجع الرقم"
            else -> null
        }
        if (problem != null) {
            error = problem
            return
        }
        val at: Instant = stampForEntry(date, LocalDate.parse(openedOn), Instant.now())
        // الزيارة المختارة بتتربط بالدفعة، والملاحظة بتتكتب لوحدها لو المستخدم سايبها فاضية —
        // نفس القديم: «مع الزيارة» / «متابعة» (`PaymentsTab.java:500`).
        val chosenVisit = if (serviceMode) {
            unpaidVisits.firstOrNull { it.id == visitId } ?: unpaidVisits.firstOrNull()
        } else null
        val finalNote = when {
            chosenVisit != null -> note.trim().ifEmpty { "مع الزيارة" }
            note.trim().isEmpty() && inFollowup -> "متابعة"
            else -> note.trim()
        }
        if (!attempt.begin()) return
        saving = true
        when (val result = recordPayment(
            state, patientId, amount, method, at, finalNote, chosenVisit?.id ?: "",
            paymentId = attempt.id
        )) {
            is PaymentResult.Refused -> { error = result.cause; attempt.end(); saving = false }
            is PaymentResult.Recorded -> {
                focus.clearFocus()
                state.bumpRevision()
                closedAfterSave = true
                onSaved(
                    if (result.state == WriteState.ACKED) "الدفعة اتسجلت"
                    else "اتحفظ على الجهاز — مستني يتبعت للسحابة"
                )
            }
        }
    }

    // نفس مطابقة بحث المرضى (`patientMatches`) — الهمزة والتاء المربوطة و«ال» التعريف
    // والأرقام العربية. كان `contains` بالحرف، فاللي بيكتب «احمد» مش بيلاقي «أحمد»
    // وهو بيسجل دفعة.
    val matches = if (query.isBlank()) emptyList() else state.repo.patients()
        .filter { p -> patientMatches(query, p.name, p.phone) }
        .take(5)

    // «فيه بيانات مش محفوظة»: الشاشة دي بتقفل بمفتاح الرجوع وبـ«إلغاء» وترمي المبلغ
    // والمريض والملاحظة. الدكتور بياخد فلوس من مريض وبيتصل تليفون — الدوسة الغلط
    // مش المفروض ترجّع الصفحة فاضية.
    val guard = rememberDirtyGuard(
        (presetPatientId ?: "") to (patientId ?: ""),
        "" to query,
        "" to amountText,
        Fmt.date(LocalDate.parse(openedOn)) to dateText,
        PayMethod.CASH to method,
        "" to note,
    )

    // شاشة كاملة بدل كارت قصير: المحتوى بيتسحب، وزرار «احفظ» مثبت تحت فوق الكيبورد.
    // الكارت القديم كان أطول من المساحة فوق الكيبورد، فالكيبورد أو لوحة الحافظة بتغطي
    // «احفظ» — واللي مش شايف الزرار بيدوس عليه مرتين ومفيش حاجة بتحصل.
    // **حافة شريط التنقل بتتحسب من نافذة الأكتيفيتي، مش من نافذة الحوار.** على
    // أندرويد ١٥ `navigationBarsPadding()` جوّه الـDialog بترجع صفر، فزرار «احفظ»
    // نزل تحت شريط التنقل: قياسه على api35-pixel7 كان [321,2387][406,2400] على شاشة
    // ١٠٨٠×٢٤٠٠ — ١٣ بكسل في الحافة، والباقي برّه (C20b، رن 52613349892).
    // الحافة هنا بتتحسب بره الحوار (النافذة اللي فيها الأكتيفيتي) وبتتحط حشو صريح.
    val dialogNavBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Dialog(onDismissRequest = { guard.close(onDismiss) }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        // الشاشة الكاملة زجاج زي `EditMoneyDialog`: `Surface` شفاف و`GlassBackdrop` جواه.
        Surface(Modifier.fillMaxSize(), color = androidx.compose.ui.graphics.Color.Transparent) {
            GlassBackdrop {
            // **حافة الشريط + الكيبورد** (عيب أندرويد ١٥، ٢٩/١٢): على api35-pixel7
            // زرار «احفظ» كان مرسوم تحت شريط التنقل — أندرويد ١٥ بيفرض edge-to-edge
            // والحوار الكامل مابياخدش الحافة، فالزرار بيبقى مش بيتوصل له.
            Column(Modifier.fillMaxSize().imePadding().padding(bottom = dialogNavBottom + 8.dp)) {
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberKeptScroll("paymentsscreen:2")).screenEdgeInset()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .semantics { testTagsAsResourceId = true }
                ) {
                    Text("دفعة جديدة", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    // الرفض فوق خالص، فوق كل الخانات: الرسالة اللي تحت آخر خانة مش بتتشاف.
                    error?.let {
                        Text(it, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(8.dp))
                    }
                    if (patient == null) {
                        Text("الدفعة بتتسجل على الحساب من غير خدمة.", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            shape = dialogFieldShape(),
                            value = query,
                            onValueChange = { query = it },
                            label = { Text("ابحث بالاسم أو الموبايل") },
                            modifier = Modifier.fillMaxWidth().testTag("payment_patient")
                        )
                        matches.forEach { p ->
                            OutlinedButton(
                                shape = dialogButtonShape(),
                                onClick = {
                                    patientId = p.id
                                    amountText = ""
                                    query = ""
                                },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            ) { Text(p.name + " · " + p.phone + " · " + money.owed(money.balance(p.id)), style = MaterialTheme.typography.bodyMedium) }
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(patient.name, style = MaterialTheme.typography.bodyLarge)
                            Text(money.owed(money.balance(patient.id)), style = MaterialTheme.typography.bodyLarge)
                        }
                        TextButton(onClick = {
                            patientId = null
                            amountText = ""
                        }) { Text("تغيير المريض") }
                        Spacer(Modifier.height(6.dp))
                        // النوع الأول وبعده الزيارة — نفس ترتيب `dialog_payment.xml`.
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (serviceMode) Button(shape = dialogButtonShape(), onClick = { serviceMode = true; focus.clearFocus() }, modifier = Modifier.weight(1f)) {
                                Text("خدمة", style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                            } else OutlinedButton(shape = dialogButtonShape(), onClick = { serviceMode = true; focus.clearFocus() }, modifier = Modifier.weight(1f)) {
                                Text("خدمة", style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                            }
                            if (!serviceMode) Button(shape = dialogButtonShape(), onClick = { serviceMode = false; focus.clearFocus() }, modifier = Modifier.weight(1f)) {
                                Text("متابعة", style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                            } else OutlinedButton(shape = dialogButtonShape(), onClick = { serviceMode = false; focus.clearFocus() }, modifier = Modifier.weight(1f)) {
                                Text("متابعة", style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                            }
                        }
                        Text(
                            when {
                                serviceMode -> "الدفعة بتتربط بالزيارة اللي لسه عليها فلوس."
                                inFollowup -> "المريض في متابعة — الدفعة بتتسجل على الحساب من غير خدمة جديدة."
                                else -> "الدفعة بتتسجل على الحساب من غير خدمة."
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (serviceMode) {
                            Spacer(Modifier.height(4.dp))
                            if (unpaidVisits.isEmpty()) {
                                Text("مفيش زيارة عليها باقي", style = MaterialTheme.typography.bodyMedium)
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    unpaidVisits.forEach { v ->
                                        val label = v.services.joinToString(" + ") { it.name }.ifBlank { "خدمة" } +
                                            " — " + Fmt.date(v.at)
                                        val onClick = { visitId = v.id; focus.clearFocus() }
                                        if (v.id == visitId) Button(shape = dialogButtonShape(), onClick = onClick) {
                                            Text(label, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                                        } else OutlinedButton(shape = dialogButtonShape(), onClick = onClick) {
                                            Text(label, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // الرقمين جنب بعض لما يختلفوا: زيارة عليها باقي والحساب مسدد معناها إن الفلوس
                    // اتلمّت على الحساب قبل كده — الطبيب لازم يشوف ده قبل ما ياخد المبلغ تاني.
                    if (serviceMode) {
                        val chosen = unpaidVisits.firstOrNull { it.id == visitId }
                        val visitRemaining = chosen?.let { money.visitRemaining(it) } ?: 0L
                        val acct = patient?.let { money.balance(it.id) } ?: 0L
                        if (visitRemaining > 0L && acct != visitRemaining) {
                            Text(
                                "عليه في الزيارة " + money.text(visitRemaining) +
                                    " · على الحساب " + money.owed(acct),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    // الخانة بتبدأ فاضية والباقي عليه جنبها: الكتابة في خانة مليانة بتلزق في
                    // الرقم اللي فيها (٠ على ٢٠٠ بقت ٢٠٠٠)، وده مبلغ غلط في دفاتره.
                    val remaining = patient?.let { money.balance(it.id) } ?: 0L
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("المبلغ") },
                        modifier = Modifier.fillMaxWidth().testTag("payment_amount")
                    )
                    if (remaining > 0L) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("المتبقي عليه ${money.text(remaining)}", style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { amountText = money.plainText(remaining) }) { Text("دفع السعر كله") }
                        }
                    }
                    // الطريقة قبل التاريخ — نفس ترتيب القديم (`dialog_payment.xml`: المبلغ،
                    // الطريقة، التاريخ، الملاحظات).
                    Text("طريقة الدفع", style = MaterialTheme.typography.titleMedium)
                    // الأزرار بحجم كلامها وبتنزل سطر جديد لما تخلص المساحة — ممنوع تتقسم
                    // الكلمة نصين («محفظ» + «ة») في سطر الدكتور بيبص له كل دفعة.
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PayMethod.entries.forEach { m ->
                            if (m == method) Button(shape = dialogButtonShape(), onClick = { method = m; focus.clearFocus() }) {
                                Text(m.label, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                            }
                            else OutlinedButton(shape = dialogButtonShape(), onClick = { method = m; focus.clearFocus() }) {
                                Text(m.label, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = dateText,
                        onValueChange = { dateText = it },
                        label = { Text("التاريخ بالشكل ده: يوم/شهر/سنة مثال 16/12/2026") },
                        modifier = Modifier.fillMaxWidth().testTag("payment_date")
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        shape = dialogFieldShape(),
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("ملاحظات") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                // زرارين الحفظ والإلغاء مثبتين تحت، و`imePadding` بترفعهم فوق الكيبورد.
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = { guard.close(onDismiss) },
                        modifier = Modifier.weight(1f).testTag("payment_cancel")
                    ) { Text("إلغاء") }
                    Button(
                        shape = dialogButtonShape(),
                        onClick = { save() },
                        enabled = !saving,
                        modifier = Modifier.weight(2f)
                    ) { Text(if (saving) "بيتحفظ…" else "احفظ") }
                }
            }
            }
        }
    }

    // بعد الشاشة في الشجرة، فبيظهر فوقها.
    UnsavedChangesDialog(guard) { onDismiss() }
}

/** نتيجة تسجيل دفعة: اتسجلت بحالتها، أو مرفوضة بسبب حقيقي. */
internal sealed interface PaymentResult {
    data class Recorded(val id: String, val state: WriteState) : PaymentResult
    data class Refused(val cause: String) : PaymentResult
}

internal fun writeLabel(write: WriteState): String = when (write) {
    WriteState.ACKED -> "اتحفظ"
    // رجعت مكتوبة بإيد في الدمج: القفل على الحصة اليومية مش «النت واقف»، والجملة
    // القديمة بتدوّر الدكتور على عطل في الشبكة مش موجود.
    WriteState.QUEUED -> com.drbadr.myclinic.core.queuedLabel(com.drbadr.myclinic.core.Outbox.lastFailureCode)
    WriteState.FAILED -> "الدفعة متحفظتش"
}

/**
 * حالة الكتابة من المستودع: السجل لسه في الطابور، أو فشل، أو اتأكد من السحابة.
 * المصدر هو `ClinicRepo.writeState(collection, id)` — لكل سجل حالته، مش نص واحد عام.
 */
internal fun writeStateOf(repo: ClinicRepo, collection: String, id: String): WriteState =
    repo.writeState(collection, id)

/**
 * نفس [writeStateOf] لمجموعة سطور في نداء واحد: المستودع بيقرا الطابور **مرة واحدة**
 * بدل مرة لكل سطر. ده اللي بيخلّي فتح شاشة فيها ١٢٠ دفعة فتحة Keystore واحدة مش ٢٤٠.
 */
internal fun writeStatesOf(repo: ClinicRepo, collection: String, ids: List<String>): Map<String, WriteState> =
    repo.writeStatesOf(collection, ids)

/**
 * المسار الوحيد لتسجيل دفعة من الشاشات. ممنوع دفعة صفر، وممنوع دفعة من غير مريض،
 * وممنوع «اتحفظ» قبل تأكيد الكتابة. الكتابة بتظهر في الذاكرة والشاشة على طول
 * والسحابة بعد كده (SPEC 5.9).
 */
internal fun recordPayment(
    state: AppState,
    patientId: String?,
    amount: Double,
    method: PayMethod,
    at: Instant,
    note: String,
    visitId: String = "",
    paymentId: String = newId("pay")
): PaymentResult {
    val pid = patientId ?: return PaymentResult.Refused("اختار المريض")
    // الحاجز الأخير قبل الكتابة: مفيش دفعة من حساب مش عنده «الحسابات»، حتى لو
    // شاشة نسيت تسأل. نفس قاعدة `payments` في قواعد Firestore.
    if (!state.identity.can("accounts")) {
        return PaymentResult.Refused("الفلوس دي صلاحية المدير — الدكتور بيقدر يفعّلها من الإعدادات ← المستخدمين والصلاحيات")
    }
    if (state.repo.patient(pid) == null) return PaymentResult.Refused("المريض مش موجود — اختار مريض تاني")
    if (!Money.isValidAmount(amount)) {
        return PaymentResult.Refused(
            "المبلغ لازم يكون أكبر من صفر وأقل من " + Money.textOf(Money.MAX_PIAASTERS)
        )
    }
    val payment = Payment(
        id = paymentId,
        patientId = pid,
        amount = amount,
        method = method,
        at = at,
        recordedBy = paymentRecorder(state),
        note = note.trim(),
        visitId = visitId
    )
    // البوابة قبل الكتابة: نفس الحكم اللي المستودع بيطبقه، بس هنا بنقول السبب للدكتور.
    state.repo.paymentRefusal(payment)?.let { return PaymentResult.Refused(it) }
    val receipt: WriteReceipt = state.repo.addPayment(payment)
    return PaymentResult.Recorded(payment.id, receipt.state)
}

private fun payAmountOf(text: String): Double {
    val cleaned = text.trim()
        .replace("٫", ".")
        .replace(",", "")
        .map { c -> if (c in '٠'..'٩') ('0' + (c - '٠')) else c }
        .joinToString("")
    return cleaned.toDoubleOrNull() ?: 0.0
}

private fun paymentDateOf(text: String): LocalDate? = Fmt.day(text)

/**
 * مين سجّل الدفعة — الاسم الحقيقي لصاحب الحساب، مش نص ثابت.
 *
 * كان «د. محمود» مكتوب هنا، والقيمة دي بتتكتب في مستند الدفعة (`by`) وبتظهر في
 * الإشعار «سجّلها: …» — يعني أي حساب مدير تاني كان بيسجّل باسم الدكتور، والمساعد
 * بإيميله حتى لو مستنده فيه اسم.
 */
private fun paymentRecorder(state: AppState): String = when (val i = state.identity) {
    is IdentityState.Ready -> com.drbadr.myclinic.core.displayNameOf(i).ifBlank { "—" }
    else -> "—"
}
